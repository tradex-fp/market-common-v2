package com.difisoft.market.common.utils;

import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Consumer;

@Slf4j
public class ThreadHandler<T> implements Runnable {

    private final int index;
    private final String name;
    private final LinkedBlockingQueue<T> queue;
    private final Consumer<T> handler;

    public ThreadHandler(
            int index,
            String name,
            LinkedBlockingQueue<T> queue,
            Consumer<T> handler
    ) {
        this.index = index;
        this.name = name;
        this.queue = queue;
        this.handler = handler;
    }

    @Override
    public void run() {
        Thread.currentThread().setName(this.name + "-handler-" + this.index);
        log.info("start a thread handler {}", Thread.currentThread().getName());
        int continueExceptionOnTaking = 0;
        while (true) {
            T packet;
            try {
                packet = queue.take();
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

    public void add(T message) {
        this.queue.offer(message);
    }
}
