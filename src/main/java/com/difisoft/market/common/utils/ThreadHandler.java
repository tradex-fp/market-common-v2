package com.difisoft.market.common.utils;

import lombok.Getter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Slf4j
public class ThreadHandler<T> implements Runnable {

    private final int index;
    private final String name;
    private final LinkedBlockingQueue<T> blockingQueue;
    private final ConcurrentLinkedQueue<T> concurrentQueue;
    private final Consumer<T> handler;
    private final Consumer<ThreadHandler<T>> scheduler;
    private final ConcurrentLinkedQueue<Consumer<ThreadHandler<T>>> executionQueue = new ConcurrentLinkedQueue<>();
    private final Long schedulerInterval;
    @Getter
    private Long lastScheduledAt;
    private volatile boolean pause = false;
    private final Object pauseLock = new Object();
    private final List<Consumer<ThreadHandler<T>>> pauseCallbacks = new ArrayList<>();
    private final List<Consumer<ThreadHandler<T>>> resumeCallbacks = new ArrayList<>();

    @Getter
    private final ConcurrentHashMap<String, Boolean> items = new ConcurrentHashMap<>();


    public ThreadHandler(
            int index,
            String name,
            LinkedBlockingQueue<T> queue,
            Consumer<T> handler
    ) {
        this.index = index;
        this.name = name;
        this.blockingQueue = queue;
        this.concurrentQueue = null;
        this.handler = handler;
        this.scheduler = null;
        this.schedulerInterval = null;
    }

    public ThreadHandler(
            int index,
            String name,
            LinkedBlockingQueue<T> queue,
            Consumer<T> handler,
            Consumer<ThreadHandler<T>> scheduler,
            Long schedulerIntervalInSecond
    ) {
        this.index = index;
        this.name = name;
        this.blockingQueue = queue;
        this.concurrentQueue = null;
        this.handler = handler;
        this.scheduler = scheduler;
        this.schedulerInterval = schedulerIntervalInSecond == null ? null : schedulerIntervalInSecond * 1000;
    }

    public ThreadHandler(
            int index,
            String name,
            ConcurrentLinkedQueue<T> queue,
            Consumer<T> handler
    ) {
        this.index = index;
        this.name = name;
        this.concurrentQueue = queue;
        blockingQueue = null;
        this.handler = handler;
        this.scheduler = null;
        this.schedulerInterval = null;
    }

    public ThreadHandler(
            int index,
            String name,
            ConcurrentLinkedQueue<T> queue,
            Consumer<T> handler,
            Consumer<ThreadHandler<T>> scheduler,
            Long schedulerIntervalInSecond
    ) {
        this.index = index;
        this.name = name;
        this.concurrentQueue = queue;
        blockingQueue = null;
        this.handler = handler;
        this.scheduler = scheduler;
        this.schedulerInterval = schedulerIntervalInSecond == null ? null : schedulerIntervalInSecond * 1000;
    }

    public T take() throws InterruptedException {
        if (blockingQueue != null) {
            return blockingQueue.poll(1, TimeUnit.SECONDS);
        } else {
            return this.concurrentQueue.poll();
        }
    }

    @Override
    public void run() {
        Thread.currentThread().setName(this.name + "-" + this.index);
        log.info("start a thread handler {}", Thread.currentThread().getName());
        int continueExceptionOnTaking = 0;
        while (true) {
            synchronized (this.pauseLock) {
                while (pause) { // wait can be wakeup because of some reasons
                    this.pauseCallbacks.forEach(it -> it.accept(this));
                    this.pauseCallbacks.clear();
                    try {
                        pauseLock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                if (!pause) {
                    this.resumeCallbacks.forEach(it -> it.accept(this));
                    this.resumeCallbacks.clear();
                }
            }
            T packet;
            try {
                packet = this.take();
            } catch (InterruptedException ie) {
                log.error("got interrupted exception");
                throw new RuntimeException(ie);
            } catch (Exception e) {
                if (continueExceptionOnTaking % 1000 == 0) {
                    log.error("fail to take packet", e);
                    continueExceptionOnTaking = 0;
                }
                try {
                    Thread.sleep(100);
                } catch (InterruptedException ie2) {
                    // swallow
                }
                continueExceptionOnTaking++;
                continue;
            }
            if (packet != null) {
                try {
                    this.handler.accept(packet);
                } catch (Exception e) {
                    log.error("fail to handle packet {}", packet, e);
                }
            }
            // run maximum 3 execution to not interrupt main function
            for (int i = 0; i < 3; i++) {
                try {
                    Consumer<ThreadHandler<T>> execution = this.executionQueue.poll();
                    if (execution != null) {
                        execution.accept(this);
                    } else {
                        break;
                    }
                } catch (Exception e) {
                    log.info("fail to run execution", e);
                }
            }
            Long time = System.currentTimeMillis();
            if (schedulerInterval != null && scheduler != null) {
                if (this.lastScheduledAt == null || time - schedulerInterval >= this.lastScheduledAt) {
                    try {
                        scheduler.accept(this);
                    } catch (Exception e) {
                        log.error("fail to execute scheduler {}-{}", this.lastScheduledAt, time, e);
                    }
                    this.lastScheduledAt = time;
                }
            }

        }
    }

    public void add(@NonNull T message) {
        if (this.blockingQueue != null) {
            this.blockingQueue.offer(message);
        } else {
            this.concurrentQueue.offer(message);
        }
    }


    public void pause(Consumer<ThreadHandler<T>> pauseCallback) {
        synchronized (this.pauseLock) {
            this.pauseCallbacks.add(pauseCallback);
            this.pause = true;
        }
    }

    public void resume(Consumer<ThreadHandler<T>> cb) {
        this.resumeCallbacks.add(cb);
        new Thread(() -> {
            synchronized (this.pauseLock) {
                this.pause = false;
                this.pauseLock.notifyAll();
            }
        }).start();
    }

    public void resumeNoCb() {
        new Thread(() -> {
            synchronized (this.pauseLock) {
                this.pause = false;
                this.pauseLock.notifyAll();
            }
        }).start();
    }

    public void registerExecution(Consumer<ThreadHandler<T>> executor) {
        this.executionQueue.add(executor);
    }
}
