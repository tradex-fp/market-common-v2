package com.difisoft.market.common.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;

@Slf4j
public abstract class MonitorThreadHandler<T, H extends ThreadHandler<T>> extends MonitorService<T> {
    protected final ConcurrentHashMap<String, H> threadHandlerMap = new ConcurrentHashMap<>();
    protected final AtomicInteger threadIndex = new AtomicInteger(0);
    protected final List<H> threads = new ArrayList<>();

    public MonitorThreadHandler(ObjectMapper objectMapper, Function<T, String> getCode, String monitorDataFile) {
        super(objectMapper, getCode, monitorDataFile);
    }

    protected abstract H createThread(int index);

    protected H getNextThread() {
        int realIndex = threadIndex.getAndIncrement();
        if (realIndex >= threads.size()) {
            realIndex = 0;
            threadIndex.set(1);
        }
        return threads.get(realIndex);
    }

    public void createAllThread(int noOfThreads) {
        for (int i = 0; i < noOfThreads; i++) {
            threads.add(i, this.createThread(i));
        }
        this.getOrderSymbols().forEach(it -> putToThreadMap(it, this.getNextThread()));
        threads.forEach(t -> new Thread(t).start());
    }

    public void divideSymbolToThread(Collection<String> symbols) {
        symbols.forEach(symbol -> putToThreadMap(symbol, this.getNextThread()));
    }

    private void putToThreadMap(String code, H thread) {
        this.threadHandlerMap.computeIfAbsent(code, s -> {
            thread.getItems().computeIfAbsent(code, l -> true);
            return thread;
        });
    }

    public void rcv(T item) {
        this.rcvRealtimeMsg(item);
        String code = this.getCode.apply(item);
        H thread = this.threadHandlerMap.get(code);
        if (thread == null) {
            thread = this.getNextThread();
            this.putToThreadMap(code, thread);
        }
        try {
            thread.add(item);
        } catch (Exception e) {
            log.error("fail to add item to queue {}", item, e);
        }
    }

    public void pauseAll(Consumer<MonitorThreadHandler<T, H>> finishCallback) {
        AtomicInteger totalFinished = new AtomicInteger(0);
        int totalWait = this.threads.size();
        if (totalWait == 0) {
            finishCallback.accept(this);
        }
        final MonitorThreadHandler<T, H> self = this;
        this.threads.forEach(it -> {
            it.pause(th -> {
                if (totalFinished.incrementAndGet() == totalWait) {
                    finishCallback.accept(self);
                }
            });
        });
    }

    public void resumeAll(Consumer<MonitorThreadHandler<T, H>> finishCallback) {
        AtomicInteger totalFinished = new AtomicInteger(0);
        int totalWait = this.threads.size();
        final MonitorThreadHandler<T, H> self = this;
        this.threads.forEach(it -> {
            it.resume(th -> {
                if (totalFinished.incrementAndGet() == totalWait) {
                    finishCallback.accept(self);
                }
            });
        });
    }

    public void resumeAllNoCb() {
        this.threads.forEach(ThreadHandler::resumeNoCb);
    }
}
