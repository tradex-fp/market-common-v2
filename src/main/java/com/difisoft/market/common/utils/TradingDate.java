package com.difisoft.market.common.utils;


import java.time.DayOfWeek;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class TradingDate {

    private static HolidayChecker holidayService;

    private TradingDate() {
        holidayService = ApplicationContextProvider.getBean(HolidayChecker.class);
    }

    private static void create() {
        if (holidayService == null) {
            new TradingDate();
        }
    }

    public static boolean isSATURDAY(final ZonedDateTime zdt) {
        DayOfWeek day = zdt.getDayOfWeek();
        return day == DayOfWeek.SATURDAY;
    }

    public static boolean isSUNDAY(final ZonedDateTime zdt) {
        DayOfWeek day = zdt.getDayOfWeek();
        return day == DayOfWeek.SUNDAY;
    }

    public static ZonedDateTime adjustHolidayDown(ZonedDateTime dateTime) {
        ZonedDateTime adjustedDateTime = dateTime;
        while (holidayService.isHoliday(adjustedDateTime)) {
            adjustedDateTime = adjustedDateTime.minusDays(1);
            if (isSATURDAY(adjustedDateTime)) {
                adjustedDateTime = adjustedDateTime.minusDays(1);
            } else if (isSUNDAY(adjustedDateTime)) {
                adjustedDateTime = adjustedDateTime.minusDays(2);
            }
        }
        return adjustedDateTime;
    }

    public static ZonedDateTime adjustHolidayTo(ZonedDateTime dateTime) {
        ZonedDateTime adjustedDateTime = dateTime;
        while (holidayService.isHoliday(adjustedDateTime)) {
            adjustedDateTime = adjustedDateTime.plusDays(1);
            if (isSATURDAY(adjustedDateTime)) {
                adjustedDateTime = adjustedDateTime.plusDays(2);
            } else if (isSUNDAY(adjustedDateTime)) {
                adjustedDateTime = adjustedDateTime.plusDays(1);
            }
        }
        return adjustedDateTime;
    }

    public static ZonedDateTime adjustHolidayToIntervel(ZonedDateTime dateTime, int day) {
        ZonedDateTime adjustedDateTime = dateTime;
        create();
        while (day > 0) {
            adjustedDateTime = adjustedDateTime.plusDays(1);
            if (!isSATURDAY(adjustedDateTime) && !isSUNDAY(adjustedDateTime) && !holidayService.isHoliday(adjustedDateTime)) {
                day--;
            }
        }
        return adjustedDateTime;
    }


    public static ZonedDateTime adjustHolidayDownIntervel(ZonedDateTime dateTime, int day) {
        ZonedDateTime adjustedDateTime = dateTime;
        create();
        while (day > 0) {
            adjustedDateTime = adjustedDateTime.minusDays(1);
            if (!isSATURDAY(adjustedDateTime) && !isSUNDAY(adjustedDateTime) && !holidayService.isHoliday(adjustedDateTime)) {
                day--;
            }
        }
        return adjustedDateTime;
    }

    public static ZonedDateTime adjustDown(ZonedDateTime dateTime) {
        ZonedDateTime adjustedDateTime = dateTime;
        create();
        adjustedDateTime = adjustHolidayDown(adjustedDateTime);
        if (isSATURDAY(adjustedDateTime)) {
            adjustedDateTime = adjustedDateTime.minusDays(1);
        } else if (isSUNDAY(adjustedDateTime)) {
            adjustedDateTime = adjustedDateTime.minusDays(2);
        }
        adjustedDateTime = adjustHolidayDown(adjustedDateTime);

        return adjustedDateTime;
    }

    public static ZonedDateTime adjustTo(ZonedDateTime dateTime) {
        ZonedDateTime adjustedDateTime = dateTime;
        create();
        adjustedDateTime = adjustHolidayTo(adjustedDateTime);
        if (isSATURDAY(adjustedDateTime)) {
            adjustedDateTime = adjustedDateTime.plusDays(2); // MONDAY
        } else if (isSUNDAY(adjustedDateTime)) {
            adjustedDateTime = adjustedDateTime.plusDays(1); // MONDAY
        }
        adjustedDateTime = adjustHolidayTo(adjustedDateTime);

        return adjustedDateTime;
    }

    public static ZonedDateTime minusOne(ZonedDateTime dateTime) {
        ZonedDateTime tradingDateTime = adjustDown(dateTime.minusDays(1));
        return tradingDateTime;
    }

    public static ZonedDateTime minusTwo(ZonedDateTime dateTime) {
        ZonedDateTime tradingDateTime = minusOne(dateTime);
        return minusOne(tradingDateTime);
    }

    public static ZonedDateTime minusDays(ZonedDateTime dateTime, long daysToSubtract) {
        ZonedDateTime tradingDateTime = dateTime;
        for (int i = 0; i < daysToSubtract; i++) {
            tradingDateTime = minusOne(tradingDateTime);
        }
        return tradingDateTime;
    }

    public static ZonedDateTime plusOne(ZonedDateTime dateTime) {
        ZonedDateTime tradingDateTime = adjustTo(dateTime.plusDays(1));
        return tradingDateTime;
    }

    public static ZonedDateTime plusTwo(ZonedDateTime dateTime) {
        ZonedDateTime tradingDateTime = plusOne(dateTime);
        return plusOne(tradingDateTime);
    }

    public static ZonedDateTime plusDays(ZonedDateTime dateTime, long daysToAdd) {
        ZonedDateTime tradingDateTime = dateTime;
        for (int i = 0; i < daysToAdd; i++) {
            tradingDateTime = plusOne(tradingDateTime);
        }
        return tradingDateTime;
    }


    public static ZonedDateTime now() {
        return adjustDown(ZonedDateTime.now());
    }

    public static ZonedDateTime parse(String input, String format) {
        ZonedDateTime dateTime = ZonedDateTime.parse(input, DateTimeFormatter.ofPattern(format));
        return adjustDown(dateTime);
    }

    public static ZonedDateTime minusOne() {
        ZonedDateTime tradingDateTime = now();
        return TradingDate.minusDays(tradingDateTime, 1);
    }

    public static ZonedDateTime minusOneWeek() {
        ZonedDateTime tradingDateTime = now();
        return TradingDate.minusWeeks(tradingDateTime, 1);
    }

    public static ZonedDateTime minusWeeks(ZonedDateTime dateTime, long weeksToSubtract) {
        ZonedDateTime _dateTime = adjustDown(dateTime);
        return adjustDown(_dateTime.minusWeeks(weeksToSubtract));
    }

    public static ZonedDateTime minusOneMonth() {
        ZonedDateTime tradingDateTime = now();
        return TradingDate.minusMonths(tradingDateTime, 1);
    }

    public static ZonedDateTime minusMonths(ZonedDateTime dateTime, long monthsToSubtract) {
        ZonedDateTime _dateTime = adjustDown(dateTime);
        return adjustDown(_dateTime.minusMonths(monthsToSubtract));
    }

    public static ZonedDateTime minusOneYear() {
        ZonedDateTime tradingDateTime = now();
        return TradingDate.minusYears(tradingDateTime, 1);
    }

    public static ZonedDateTime minusYears(ZonedDateTime dateTime, long yearsToSubtract) {
        ZonedDateTime _dateTime = adjustDown(dateTime);
        return adjustDown(_dateTime.minusYears(yearsToSubtract));
    }

    public static Long between(ZonedDateTime from, ZonedDateTime to) {
        ZonedDateTime holdingDays = from;
        Long count = 0L;
        while (!holdingDays.isAfter(to)) {
            holdingDays = plusOne(holdingDays);
            count++;
        }
        return count;
    }

    public static boolean isHoliday(ZonedDateTime dateTime) {
        create();
        return holidayService.isHoliday(dateTime);
    }
}
