package com.difisoft.market.common;

public interface KafkaSender {
    void send(String topic, String uri, Object data);
}
