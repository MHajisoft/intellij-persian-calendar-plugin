package com.example.persiancalendar;

import com.example.persiancalendar.PersianCalendarConverter.GregorianDate;
import com.example.persiancalendar.PersianCalendarConverter.JalaliDate;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PersianCalendarConverterTest {

    @Test
    void knownReferenceDates() {
        assertJalali(1979, 2, 11, 1357, 11, 22);
        assertJalali(2024, 3, 20, 1403, 1, 1);
        assertJalali(2000, 1, 1, 1378, 10, 11);
    }

    @Test
    void roundTripOverManyDays() {
        LocalDate d = LocalDate.of(1900, 1, 1);
        for (int i = 0; i < 60000; i += 37) {
            LocalDate date = d.plusDays(i);
            JalaliDate j = PersianCalendarConverter.toJalali(date.getYear(), date.getMonthValue(), date.getDayOfMonth());
            GregorianDate back = PersianCalendarConverter.toGregorian(j.year, j.month, j.day);
            assertEquals(date.getYear(), back.year, "year mismatch at " + date);
            assertEquals(date.getMonthValue(), back.month, "month mismatch at " + date);
            assertEquals(date.getDayOfMonth(), back.day, "day mismatch at " + date);
        }
    }

    @Test
    void leapYearDetection() {
        // 1403 is a known Jalali leap year (Esfand has 30 days)
        assertEquals(30, PersianCalendarConverter.daysInJalaliMonth(1403, 12));
    }

    private void assertJalali(int gy, int gm, int gd, int jy, int jm, int jd) {
        JalaliDate j = PersianCalendarConverter.toJalali(gy, gm, gd);
        assertEquals(jy, j.year);
        assertEquals(jm, j.month);
        assertEquals(jd, j.day);
    }
}
