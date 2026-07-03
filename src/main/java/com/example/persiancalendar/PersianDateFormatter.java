package com.example.persiancalendar;

import com.example.persiancalendar.PersianCalendarConverter.JalaliDate;
import com.example.persiancalendar.settings.PersianCalendarSettings;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Formats Jalali dates as text, honoring the user's chosen digit style
 * (Persian/Farsi digits vs. plain Latin digits) and separators. Formatting
 * is entirely self-contained and does not consult the JVM/OS locale.
 */
public final class PersianDateFormatter {

    private static final char[] PERSIAN_DIGITS = {
            '۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹'
    };

    private PersianDateFormatter() {
    }

    public static String digits(long number, PersianCalendarSettings settings) {
        String s = Long.toString(number);
        if (!settings.usePersianDigits) {
            return s;
        }
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(PERSIAN_DIGITS[c - '0']);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String pad2(int n, PersianCalendarSettings settings) {
        String s = String.format("%02d", n);
        if (!settings.usePersianDigits) return s;
        StringBuilder sb = new StringBuilder(2);
        for (char c : s.toCharArray()) {
            sb.append(c >= '0' && c <= '9' ? PERSIAN_DIGITS[c - '0'] : c);
        }
        return sb.toString();
    }

    /** e.g. 1403/04/11 or ۱۴۰۳/۰۴/۱۱ */
    public static String formatNumeric(JalaliDate d, PersianCalendarSettings settings) {
        return digits(d.year, settings) + settings.dateSeparator
                + pad2(d.month, settings) + settings.dateSeparator
                + pad2(d.day, settings);
    }

    /** e.g. 11 تیر 1403 */
    public static String formatLong(JalaliDate d, PersianCalendarSettings settings) {
        return digits(d.day, settings) + " " + d.monthName() + " " + digits(d.year, settings);
    }

    /** e.g. سه‌شنبه 11 تیر 1403 */
    public static String formatFull(JalaliDate d, PersianCalendarSettings settings) {
        int dow = PersianCalendarConverter.dayOfWeek(d.year, d.month, d.day);
        return PersianCalendarConverter.PERSIAN_WEEKDAY_NAMES[dow] + "، " + formatLong(d, settings);
    }

    public static String formatDateTime(LocalDateTime dt, PersianCalendarSettings settings) {
        JalaliDate jd = PersianCalendarConverter.toJalali(dt.toLocalDate());
        String time = pad2(dt.getHour(), settings) + ":" + pad2(dt.getMinute(), settings) + ":" + pad2(dt.getSecond(), settings);
        return formatNumeric(jd, settings) + "  " + time;
    }

    public static String format(LocalDate date, PersianCalendarSettings settings) {
        JalaliDate jd = PersianCalendarConverter.toJalali(date);
        switch (settings.displayStyle) {
            case FULL:
                return formatFull(jd, settings);
            case LONG:
                return formatLong(jd, settings);
            case NUMERIC:
            default:
                return formatNumeric(jd, settings);
        }
    }
}
