package com.difisoft.market.common.utils;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Function;
import java.util.stream.Collectors;

@Data
class Info<T> {
    private int count;
    private T first;
    private T last;
    private long firstTime;
    private long lastTime;

    public void rcv(T data) {
        if (count == 0) {
            first = data;
            firstTime = System.currentTimeMillis();
        }
        last = data;
        lastTime = System.currentTimeMillis();
        count++;
    }
}

class CodeInfo {
    int count;

    public void rcv() {
        count++;
    }

    public void reset() {
        this.count = 0;
    }
}

@Data
class Db {
    private List<String> orders = new ArrayList<>();
}

public class MonitorService<T> {
    private static final Logger log = LoggerFactory.getLogger(MonitorService.class);

    protected ConcurrentHashMap<Class, Info> realtimeMsgInfo = new ConcurrentHashMap<>();
    protected ConcurrentHashMap<String, CodeInfo> codeMsgInfo = new ConcurrentHashMap<>();
    protected Db db = new Db();
    protected LinkedBlockingQueue<T> messageQueue = new LinkedBlockingQueue<>();

    protected final String monitorDataFile;
    protected final ObjectMapper objectMapper;
    protected final Function<T, String> getCode;

    public MonitorService(
            ObjectMapper objectMapper,
            Function<T, String> getCode,
            String monitorDataFile
    ) {
        this.objectMapper = objectMapper;
        this.getCode = getCode;
        this.monitorDataFile = monitorDataFile;
    }

    public void init() {
        this.readDataFromFile();
        new Thread(() -> {
            while (true) {
                try {
                    T t = messageQueue.take();
                    realtimeMsgInfo.computeIfAbsent(t.getClass(), k -> new Info()).rcv(t);
                    String code = this.getCode.apply(t);
                    if (code != null) {
                        codeMsgInfo.computeIfAbsent(code, k -> new CodeInfo()).rcv();
                    }
                } catch (InterruptedException ie) {
                    // swallow
                } catch (Exception e) {
                    log.error("fail to handle monitor message", e);
                }
            }
        }).start();
    }

    @Scheduled(cron = "${app.schedulers.saveMonitorData}")
    public void scheduleSavingData() {
        this.writeDataToFile();
    }

    @Scheduled(cron = "${app.schedulers.resetMonitorData}")
    public void resetMonitorData() {
        this.codeMsgInfo.forEach((k, v) -> v.reset());
    }

    public void rcvRealtimeMsg(T msg) {
        try {
            messageQueue.put(msg);
        } catch (InterruptedException ie) {
            // swallow
        }
    }

    public Map<Class, Info> queryRealtimeMsg() {
        Map<Class, Info> result = new HashMap<>();
        this.realtimeMsgInfo.forEach((k, v) -> result.put(k, v));
        return result;
    }

    public void writeDataToFile() {
        db.setOrders(codeMsgInfo.entrySet().stream().sorted((v1, v2) -> v2.getValue().count - v1.getValue().count)
                .map(v -> v.getKey()).collect(Collectors.toList()));
        try {
            this.objectMapper.writeValue(new File(monitorDataFile), this.db);
        } catch (Exception e) {
            log.error("fail to write data to file {}", monitorDataFile, e);
        }
    }

    public void readDataFromFile() {
        try {
            this.db = this.objectMapper.readValue(new File(monitorDataFile), Db.class);
        } catch (Exception e) {
            log.error("fail to read data from file {}", monitorDataFile, e);
        }
    }

    public List<String> getOrderSymbols() {
        return this.db.getOrders();
    }
}
