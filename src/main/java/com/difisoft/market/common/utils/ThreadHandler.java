package com.difisoft.market.common.utils;

import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Slf4j
public class ThreadHandler<T> implements Runnable {

    private final int index;
    private final String name;
    private final LinkedBlockingQueue<T> blockingQueue;
    private final ConcurrentLinkedQueue<T> concurrentQueue;
    private final Consumer<T> handler;
    private volatile boolean pause = false;
    private final Object pauseLock = new Object();
    private final List<BiConsumer<ThreadHandler<T>, Throwable>> pauseCallbacks = new ArrayList<>();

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
    }

    public T take() throws InterruptedException {
        if (blockingQueue != null) {
            return blockingQueue.take();
        } else {
            return this.concurrentQueue.poll();
        }
    }

    @Override
    public void run() {
        Thread.currentThread().setName(this.name + "-handler-" + this.index);
        log.info("start a thread handler {}", Thread.currentThread().getName());
        int continueExceptionOnTaking = 0;
        while (true) {
            synchronized (this.pauseLock) {
                while (pause) {
                    this.pauseCallbacks.forEach(it -> it.accept(this, null));
                    this.pauseCallbacks.clear();
                    try {
                        pauseLock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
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
            try {
                this.handler.accept(packet);
            } catch (Exception e) {
                log.error("fail to handle packet {}", packet, e);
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


    public void pause(BiConsumer<ThreadHandler<T>, Throwable> pauseCallback) {
        synchronized (this.pauseLock) {
            this.pauseCallbacks.add(pauseCallback);
            this.pause = true;
        }
    }

    public void resume() {
        synchronized (this.pauseLock) {
            this.pauseCallbacks.forEach(it -> it.accept(null, new RuntimeException("Resumed")));
            this.pauseCallbacks.clear();
            this.pause = false;
            this.pauseLock.notifyAll();
        }
    }
}
