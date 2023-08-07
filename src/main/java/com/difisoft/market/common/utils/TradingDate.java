package com.difisoft.market.common.utils;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.DayOfWeek;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class TradingDate extends HolidayChecker {

    public TradingDate(ObjectMapper objectMapper, String url, String localFile) {
        super(objectMapper, url, localFile);
    }

    public boolean isSATURDAY(final ZonedDateTime zdt) {
        DayOfWeek day = zdt.getDayOfWeek();
        return day == DayOfWeek.SATURDAY;
    }

    public boolean isSUNDAY(final ZonedDateTime zdt) {
        DayOfWeek day = zdt.getDayOfWeek();
        return day == DayOfWeek.SUNDAY;
    }

    public ZonedDateTime adjustHolidayDown(ZonedDateTime dateTime) {
        ZonedDateTime adjustedDateTime = dateTime;
        while (super.isHoliday(adjustedDateTime)) {
            adjustedDateTime = adjustedDateTime.minusDays(1);
            if (isSATURDAY(adjustedDateTime)) {
                adjustedDateTime = adjustedDateTime.minusDays(1);
            } else if (isSUNDAY(adjustedDateTime)) {
                adjustedDateTime = adjustedDateTime.minusDays(2);
            }
        }
        return adjustedDateTime;
    }

    public ZonedDateTime adjustHolidayTo(ZonedDateTime dateTime) {
        ZonedDateTime adjustedDateTime = dateTime;
        while (super.isHoliday(adjustedDateTime)) {
            adjustedDateTime = adjustedDateTime.plusDays(1);
            if (isSATURDAY(adjustedDateTime)) {
                adjustedDateTime = adjustedDateTime.plusDays(2);
            } else if (isSUNDAY(adjustedDateTime)) {
                adjustedDateTime = adjustedDateTime.plusDays(1);
            }
        }
        return adjustedDateTime;
    }

    public ZonedDateTime adjustHolidayToIntervel(ZonedDateTime dateTime, int day) {
        ZonedDateTime adjustedDateTime = dateTime;
        while (day > 0) {
            adjustedDateTime = adjustedDateTime.plusDays(1);
            if (!isSATURDAY(adjustedDateTime) && !isSUNDAY(adjustedDateTime) && !super.isHoliday(adjustedDateTime)) {
                day--;
            }
        }
        return adjustedDateTime;
    }


    public ZonedDateTime adjustHolidayDownIntervel(ZonedDateTime dateTime, int day) {
        ZonedDateTime adjustedDateTime = dateTime;
        while (day > 0) {
            adjustedDateTime = adjustedDateTime.minusDays(1);
            if (!isSATURDAY(adjustedDateTime) && !isSUNDAY(adjustedDateTime) && !super.isHoliday(adjustedDateTime)) {
                day--;
            }
        }
        return adjustedDateTime;
    }

    public ZonedDateTime adjustDown(ZonedDateTime dateTime) {
        ZonedDateTime adjustedDateTime = dateTime;
        adjustedDateTime = adjustHolidayDown(adjustedDateTime);
        if (isSATURDAY(adjustedDateTime)) {
            adjustedDateTime = adjustedDateTime.minusDays(1);
        } else if (isSUNDAY(adjustedDateTime)) {
            adjustedDateTime = adjustedDateTime.minusDays(2);
        }
        adjustedDateTime = adjustHolidayDown(adjustedDateTime);

        return adjustedDateTime;
    }

    public ZonedDateTime adjustTo(ZonedDateTime dateTime) {
        ZonedDateTime adjustedDateTime = dateTime;
        adjustedDateTime = adjustHolidayTo(adjustedDateTime);
        if (isSATURDAY(adjustedDateTime)) {
            adjustedDateTime = adjustedDateTime.plusDays(2); // MONDAY
        } else if (isSUNDAY(adjustedDateTime)) {
            adjustedDateTime = adjustedDateTime.plusDays(1); // MONDAY
        }
        adjustedDateTime = adjustHolidayTo(adjustedDateTime);

        return adjustedDateTime;
    }

    public ZonedDateTime minusOne(ZonedDateTime dateTime) {
        ZonedDateTime tradingDateTime = adjustDown(dateTime.minusDays(1));
        return tradingDateTime;
    }

    public ZonedDateTime minusTwo(ZonedDateTime dateTime) {
        ZonedDateTime tradingDateTime = minusOne(dateTime);
        return minusOne(tradingDateTime);
    }

    public ZonedDateTime minusDays(ZonedDateTime dateTime, long daysToSubtract) {
        ZonedDateTime tradingDateTime = dateTime;
        for (int i = 0; i < daysToSubtract; i++) {
            tradingDateTime = minusOne(tradingDateTime);
        }
        return tradingDateTime;
    }

    public ZonedDateTime plusOne(ZonedDateTime dateTime) {
        ZonedDateTime tradingDateTime = adjustTo(dateTime.plusDays(1));
        return tradingDateTime;
    }

    public ZonedDateTime plusTwo(ZonedDateTime dateTime) {
        ZonedDateTime tradingDateTime = plusOne(dateTime);
        return plusOne(tradingDateTime);
    }

    public ZonedDateTime plusDays(ZonedDateTime dateTime, long daysToAdd) {
        ZonedDateTime tradingDateTime = dateTime;
        for (int i = 0; i < daysToAdd; i++) {
            tradingDateTime = plusOne(tradingDateTime);
        }
        return tradingDateTime;
    }


    public ZonedDateTime now() {
        return adjustDown(ZonedDateTime.now());
    }

    public ZonedDateTime parse(String input, String format) {
        ZonedDateTime dateTime = ZonedDateTime.parse(input, DateTimeFormatter.ofPattern(format));
        return adjustDown(dateTime);
    }

    public ZonedDateTime minusOne() {
        ZonedDateTime tradingDateTime = now();
        return minusDays(tradingDateTime, 1);
    }

    public ZonedDateTime minusOneWeek() {
        ZonedDateTime tradingDateTime = now();
        return minusWeeks(tradingDateTime, 1);
    }

    public ZonedDateTime minusWeeks(ZonedDateTime dateTime, long weeksToSubtract) {
        ZonedDateTime _dateTime = adjustDown(dateTime);
        return adjustDown(_dateTime.minusWeeks(weeksToSubtract));
    }

    public ZonedDateTime minusOneMonth() {
        ZonedDateTime tradingDateTime = now();
        return minusMonths(tradingDateTime, 1);
    }

    public ZonedDateTime minusMonths(ZonedDateTime dateTime, long monthsToSubtract) {
        ZonedDateTime _dateTime = adjustDown(dateTime);
        return adjustDown(_dateTime.minusMonths(monthsToSubtract));
    }

    public ZonedDateTime minusOneYear() {
        ZonedDateTime tradingDateTime = now();
        return minusYears(tradingDateTime, 1);
    }

    public ZonedDateTime minusYears(ZonedDateTime dateTime, long yearsToSubtract) {
        ZonedDateTime _dateTime = adjustDown(dateTime);
        return adjustDown(_dateTime.minusYears(yearsToSubtract));
    }

    public Long between(ZonedDateTime from, ZonedDateTime to) {
        ZonedDateTime holdingDays = from;
        Long count = 0L;
        while (!holdingDays.isAfter(to)) {
            holdingDays = plusOne(holdingDays);
            count++;
        }
        return count;
    }
}
