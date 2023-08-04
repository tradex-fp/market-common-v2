package com.difisoft.market.common.utils;

import com.difisoft.file.FileFromUrlUtil;
import com.difisoft.model.utils.DefaultUtils;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.IOException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
public class HolidayChecker extends TimerTask {
    private final ObjectMapper objectMapper;
    private final String url;
    private final String localFile;
    private List<HolidayItem> holidays = new ArrayList<>();
    private int delay = 1000;

    public HolidayChecker(ObjectMapper objectMapper, String url, String localFile) {
        this.objectMapper = objectMapper;
        this.url = url;
        this.localFile = localFile;
    }

    public void start() {
        if (!StringUtils.hasText(this.url)) {
            return;
        }
        if (!this.loadFromCache()) {
            this.loadFromUrl();
        }
        new Timer().schedule(this, 0L, 300000); // 5 minutes
    }

    public boolean isWeekend() {
        ZonedDateTime vietnamTime = ZonedDateTime.now(DefaultUtils.VIETNAM_ID);
        return vietnamTime.getDayOfWeek() == DayOfWeek.SATURDAY || vietnamTime.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    public boolean isHoliday() {
        ZonedDateTime now = ZonedDateTime.now();
        for (HolidayItem item : this.holidays) {
            if ((now.isAfter(item.startTime) || now.isEqual(item.startTime)) && (now.isBefore(item.endTime) || now.isEqual(item.endTime))) {
                return true;
            }
        }
        return now.getDayOfWeek() == DayOfWeek.SATURDAY || now.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    public boolean isHoliday(LocalDate date) {
        ZonedDateTime now = date.atStartOfDay(ZoneId.systemDefault());
        for (HolidayItem item : this.holidays) {
            if ((now.isAfter(item.startTime) || now.isEqual(item.startTime)) && (now.isBefore(item.endTime) || now.isEqual(item.endTime))) {
                return true;
            }
        }
        return now.getDayOfWeek() == DayOfWeek.SATURDAY || now.getDayOfWeek() == DayOfWeek.SUNDAY;
    }

    @Override
    public void run() {
        this.loadFromUrl();
    }

    private void loadFromUrl() {
        while (true) {
            try {
                this.holidays = this.downloadFile();
                this.reUpdateHolidays();
                break;
            } catch (IOException e) {
                log.error("fail to download holiday file", e);
                try {
                    Thread.sleep(this.delay);
                } catch (InterruptedException ex) {
                    // swallow
                }
                if (this.delay < 30000) {
                    this.delay += 1000;
                }
            }
        }
    }

    private boolean loadFromCache() {
        File file = new File(this.localFile);
        if (!file.exists()) {
            return false;
        }
        try {
            this.holidays = this.objectMapper.readValue(file, new TypeReference<List<HolidayItem>>() {
            });
            this.reUpdateHolidays();
        } catch (IOException e) {
            return false;
        }
        return true;
    }

    private void reUpdateHolidays() {
        this.holidays.forEach(it -> {
            it.startTime = parseVnDate(it.startDate, true);
            it.endTime = parseVnDate(it.startDate, false);
        });
    }

    private List<HolidayItem> downloadFile() throws IOException {
        List<HolidayItem> result = FileFromUrlUtil.downloadFile(this.url, this.objectMapper, new TypeReference<List<HolidayItem>>() {
        }, requestConfig -> {
            // no need to conigure anything
        });
        try {
            this.objectMapper.writeValue(new File(this.localFile), result);
        } catch (Exception e) {
            log.error("fail to save to local file {}", localFile, e);
        }
        return result;
    }

    private ZonedDateTime parseVnDate(String date, boolean startElseEnd) { // firmat yyyy-MM-dd
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(DefaultUtils.VIETNAM_ID);
        return ZonedDateTime.of(
                LocalDate.parse(date, formatter),
                startElseEnd ?
                        LocalTime.of(0, 0, 0, 0) :
                        LocalTime.of(23, 59, 59, 999),
                DefaultUtils.VIETNAM_ID
        );
    }

    @Data
    public static class HolidayItem {
        private int year; // 2022,
        private String eventHoliday; // "LUNAR_NEW_YEAR",
        private String startDate; // "2022-01-31",
        private String endDate; // "2022-02-04"
        @JsonIgnore
        private ZonedDateTime startTime;
        @JsonIgnore
        private ZonedDateTime endTime;
    }
}
