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
import java.time.zone.ZoneRules;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.stream.Collectors;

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
        this.start(null);
    }

    public void start(Long downloadInterval) {
        if (!StringUtils.hasText(this.url)) {
            return;
        }
        if (!this.loadFromCache()) {
            this.loadFromUrl();
        }
        new Timer().schedule(this, 0L, downloadInterval == null ? 300000 : downloadInterval);
    }

    public void startWithoutScheduler() {
        if (!StringUtils.hasText(this.url)) {
            return;
        }
        if (!this.loadFromCache()) {
            this.loadFromUrl();
        }
    }

    public boolean isWeekend() {
        return isWeekend(DefaultUtils.VIETNAM_ID);
    }

    public boolean isWeekend(ZoneId zone) {
        ZonedDateTime zoneTime = ZonedDateTime.now(zone);
        DayOfWeek dayOfWeek = zoneTime.getDayOfWeek();
        return dayOfWeek == DayOfWeek.SATURDAY || dayOfWeek == DayOfWeek.SUNDAY;
    }

    public boolean isHoliday() {
        ZonedDateTime now = ZonedDateTime.now();
        return isHoliday(now);
    }

    public boolean isHoliday(ZonedDateTime now) {
        this.checkAndLog(this.holidays);
        System.out.println(now);
        for (HolidayItem item : this.holidays) {
            if ((now.isAfter(item.startTime) || now.isEqual(item.startTime)) && (now.isBefore(item.endTime) || now.isEqual(item.endTime))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void run() {
        this.loadFromUrl();
    }

    private void loadFromUrl() {
        while (true) {
            try {
                this.checkAndLog(this.downloadFile());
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
            this.checkAndLog(this.objectMapper.readValue(file, new TypeReference<List<HolidayItem>>() {
            }));
        } catch (IOException e) {
            return false;
        }
        return true;
    }

    private void checkAndLog(List<HolidayItem> newHolidays) {
        if (newHolidays == null) {
            log.warn("new holidays is null");
            return;
        }
        this.reUpdateHolidays(newHolidays);
        boolean allSame = true;
        if (this.holidays != null && !this.holidays.isEmpty() && this.holidays.size() == newHolidays.size()) {
            for (int i = 0; i < this.holidays.size(); i++) {
                HolidayItem oldItem = this.holidays.get(i);
                HolidayItem newItem = newHolidays.get(i);
                if (!oldItem.startTime.equals(newItem.getStartTime()) || !oldItem.endTime.equals(newItem.getEndTime())) {
                    allSame = false;
                    break;
                }
            }
        }
        this.holidays = newHolidays;
        if (!allSame) {
            log.info("holiday list are: {}", this.holidays.stream().map(it -> String.format("%s -> %s", it.startTime.toString(), it.endTime.toString())).collect(Collectors.joining(" | ")));
        }
        System.out.println(this.holidays.stream().map(it -> String.format("%s -> %s", it.startTime.toString(), it.endTime.toString())).collect(Collectors.joining(" | ")));
    }

    private void reUpdateHolidays(List<HolidayItem> holidays) {
        holidays.forEach(it -> {
            if (StringUtils.hasText(it.getZoneId())) {
                ZoneId zone = ZoneId.of(it.getZoneId());
                it.startTime = parseDate(it.startDate, true, zone);
                it.endTime = parseDate(it.endDate, false, zone);
            } else {
                it.startTime = parseVnDate(it.startDate, true);
                it.endTime = parseVnDate(it.startDate, false);
            }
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
        return parseDate(date, startElseEnd, DefaultUtils.VIETNAM_ID);
    }

    private ZonedDateTime parseDate(String date, boolean startElseEnd, ZoneId zone) { // firmat yyyy-MM-dd
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(zone);
        return ZonedDateTime.of(
                LocalDate.parse(date, formatter),
                startElseEnd ?
                        LocalTime.of(0, 0, 0, 0) :
                        LocalTime.of(23, 59, 59, 999),
                zone
        );
    }

    @Data
    public static class HolidayItem {
        private Integer year; // 2022,
        private String eventHoliday; // "LUNAR_NEW_YEAR",
        private String startDate; // "2022-01-31",
        private String endDate; // "2022-02-04"
        /**
         * Obtains an instance of {@code ZoneId} from an ID ensuring that the
         * ID is valid and available for use.
         * <p>
         * This method parses the ID producing a {@code ZoneId} or {@code ZoneOffset}.
         * A {@code ZoneOffset} is returned if the ID is 'Z', or starts with '+' or '-'.
         * The result will always be a valid ID for which {@link ZoneRules} can be obtained.
         * <p>
         * Parsing matches the zone ID step by step as follows.
         * <ul>
         * <li>If the zone ID equals 'Z', the result is {@code ZoneOffset.UTC}.
         * <li>If the zone ID consists of a single letter, the zone ID is invalid
         *  and {@code DateTimeException} is thrown.
         * <li>If the zone ID starts with '+' or '-', the ID is parsed as a
         *  {@code ZoneOffset} using {@link ZoneOffset#of(String)}.
         * <li>If the zone ID equals 'GMT', 'UTC' or 'UT' then the result is a {@code ZoneId}
         *  with the same ID and rules equivalent to {@code ZoneOffset.UTC}.
         * <li>If the zone ID starts with 'UTC+', 'UTC-', 'GMT+', 'GMT-', 'UT+' or 'UT-'
         *  then the ID is a prefixed offset-based ID. The ID is split in two, with
         *  a two or three letter prefix and a suffix starting with the sign.
         *  The suffix is parsed as a {@link ZoneOffset#of(String) ZoneOffset}.
         *  The result will be a {@code ZoneId} with the specified UTC/GMT/UT prefix
         *  and the normalized offset ID as per {@link ZoneOffset#getId()}.
         *  The rules of the returned {@code ZoneId} will be equivalent to the
         *  parsed {@code ZoneOffset}.
         * <li>All other IDs are parsed as region-based zone IDs. Region IDs must
         *  match the regular expression {@code [A-Za-z][A-Za-z0-9~/._+-]+}
         *  otherwise a {@code DateTimeException} is thrown. If the zone ID is not
         *  in the configured set of IDs, {@code ZoneRulesException} is thrown.
         *  The detailed format of the region ID depends on the group supplying the data.
         *  The default set of data is supplied by the IANA Time Zone Database (TZDB).
         *  This has region IDs of the form '{area}/{city}', such as 'Europe/Paris' or 'America/New_York'.
         *  This is compatible with most IDs from {@link java.util.TimeZone}.
         * </ul>         *
         */
        private String zoneId;
        @JsonIgnore
        private ZonedDateTime startTime;
        @JsonIgnore
        private ZonedDateTime endTime;
    }

    public static void main(String[] args) {
        HolidayChecker checker = new HolidayChecker(new ObjectMapper(), "http://localhost:8000/holidays.json", "ho.json");
        checker.start();
//        checker.startWithoutScheduler();
        System.out.println(checker.isHoliday());
        try {
            Thread.sleep(40000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        System.out.println(checker.isHoliday());
    }
}
