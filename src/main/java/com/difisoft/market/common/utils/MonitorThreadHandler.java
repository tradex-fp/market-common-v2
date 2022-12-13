package com.difisoft.market.common.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

@Slf4j
public abstract class MonitorThreadHandler<T, H extends ThreadHandler<T>> extends MonitorService<T> {
    private final ConcurrentHashMap<String, H> threadHandlerMap = new ConcurrentHashMap<>();
    private final AtomicInteger threadIndex = new AtomicInteger(0);
    private final List<H> threads = new ArrayList<>();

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
        AtomicInteger index = new AtomicInteger(0);
        this.getOrderSymbols().forEach(it -> this.threadHandlerMap.put(it, this.getNextThread()));
        threads.forEach(t -> new Thread(t).start());
    }

    public void rcv(T item) {
        this.rcvRealtimeMsg(item);
        String code = this.getCode.apply(item);
        H thread = this.threadHandlerMap.get(code);
        if (thread == null) {
            thread = this.getNextThread();
            this.threadHandlerMap.put(code, thread);
        }
        try {
            thread.add(item);
        } catch (Exception e) {
            log.error("fail to add item to queue {}", item, e);
        }
    }
}
