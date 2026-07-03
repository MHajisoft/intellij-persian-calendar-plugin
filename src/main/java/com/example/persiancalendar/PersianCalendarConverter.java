package com.example.persiancalendar;

/**
 * Converts between the Gregorian calendar and the Iranian (Jalali / Persian / Shamsi) calendar.
 * <p>
 * This is a pure, self-contained mathematical implementation. It does NOT rely on
 * {@code java.util.Calendar}, the JVM default locale, or any operating-system calendar
 * setting - it only needs a plain (year, month, day) Gregorian triple, which the caller
 * obtains from {@link java.time.LocalDate#now()} (i.e. the actual instant in time), not
 * from any locale-dependent calendar system. This guarantees the Persian date shown is
 * always computed the same way regardless of the host OS/IDE locale or calendar settings.
 * <p>
 * Algorithm: proleptic Julian Day Number bridging with the 33-year subcycle / grand-cycle
 * break-point leap rule for the Jalali calendar, valid for Jalali years roughly
 * -61 to 3177 (i.e. far beyond any practical use).
 */
public final class PersianCalendarConverter {

    private PersianCalendarConverter() {
    }

    public static final String[] PERSIAN_MONTH_NAMES = {
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    };

    public static final String[] PERSIAN_WEEKDAY_NAMES = {
            "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    };

    private static final int[] BREAKS = {
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181, 1210,
            1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    };

    public static final class JalaliDate {
        public final int year;
        public final int month; // 1-12
        public final int day;   // 1-31

        public JalaliDate(int year, int month, int day) {
            this.year = year;
            this.month = month;
            this.day = day;
        }

        public String monthName() {
            return PERSIAN_MONTH_NAMES[month - 1];
        }

        @Override
        public String toString() {
            return String.format("%04d-%02d-%02d", year, month, day);
        }
    }

    public static final class GregorianDate {
        public final int year;
        public final int month;
        public final int day;

        public GregorianDate(int year, int month, int day) {
            this.year = year;
            this.month = month;
            this.day = day;
        }
    }

    // ---- low level integer helpers (truncating division, matches the reference algorithm) ----

    private static int div(int a, int b) {
        return a / b;
    }

    private static int mod(int a, int b) {
        return a - (a / b) * b;
    }

    /** Gregorian (y, m, d) -> Julian Day Number. */
    private static long gregorianToJdn(int gy, int gm, int gd) {
        long d = div((gy + div(gm - 8, 6) + 100100) * 1461, 4)
                + div(153 * mod(gm + 9, 12) + 2, 5)
                + gd - 34840408;
        d = d - div(div(gy + 100100 + div(gm - 8, 6), 100) * 3, 4) + 752;
        return d;
    }

    /** Julian Day Number -> Gregorian (y, m, d). */
    private static GregorianDate jdnToGregorian(long jdnLong) {
        int jdn = (int) jdnLong;
        int j = 4 * jdn + 139361631;
        j = j + div(div(4 * jdn + 183187720, 146097) * 3, 4) * 4 - 3908;
        int i = div(mod(j, 1461), 4) * 5 + 308;
        int gd = div(mod(i, 153), 5) + 1;
        int gm = mod(div(i, 153), 12) + 1;
        int gy = div(j, 1461) - 100100 + div(8 - gm, 6);
        return new GregorianDate(gy, gm, gd);
    }

    /** Returns {leap(0/1), gregorianYearOfFarvardin1, marchDayOfFarvardin1}. */
    private static int[] jalCal(int jy) {
        int bl = BREAKS.length;
        int gy = jy + 621;
        int leapJ = -14;
        int jp = BREAKS[0];

        if (jy < jp || jy >= BREAKS[bl - 1]) {
            throw new IllegalArgumentException("Jalali year " + jy + " is out of supported range");
        }

        int jump = 0;
        int i;
        for (i = 1; i < bl; i++) {
            int jm = BREAKS[i];
            jump = jm - jp;
            if (jy < jm) {
                break;
            }
            leapJ = leapJ + div(jump, 33) * 8 + div(mod(jump, 33), 4);
            jp = jm;
        }

        int n = jy - jp;

        leapJ = leapJ + div(n, 33) * 8 + div(mod(n, 33) + 3, 4);
        if (mod(jump, 33) == 4 && jump - n == 4) {
            leapJ += 1;
        }

        int leapG = div(gy, 4) - div((div(gy, 100) + 1) * 3, 4) - 150;
        int march = 20 + leapJ - leapG;

        if (jump - n < 6) {
            n = n - jump + div(jump, 33) * 33;
        }

        int leap = mod(mod(n + 1, 33) - 1, 4);
        if (leap == -1) {
            leap = 4;
        }

        return new int[]{leap == 0 ? 1 : 0, gy, march};
    }

    private static boolean isLeapJalaliYear(int jy) {
        return jalCal(jy)[0] == 1;
    }

    /** Jalali (y, m, d) -> Julian Day Number. */
    private static long jalaliToJdn(int jy, int jm, int jd) {
        int[] r = jalCal(jy);
        return gregorianToJdn(r[1], 3, r[2]) + (jm - 1) * 31 - div(jm, 7) * (jm - 7) + jd - 1;
    }

    /** Julian Day Number -> Jalali (y, m, d). */
    private static JalaliDate jdnToJalali(long jdn) {
        GregorianDate approx = jdnToGregorian(jdn);
        int jy = approx.year - 621;
        int[] r = jalCal(jy);
        long jdn1f = gregorianToJdn(r[1], 3, r[2]);
        long k = jdn - jdn1f;

        int jm;
        int jd;
        if (k >= 0) {
            if (k <= 185) {
                jm = 1 + (int) div((int) k, 31);
                jd = mod((int) k, 31) + 1;
                return new JalaliDate(jy, jm, jd);
            } else {
                k -= 186;
            }
        } else {
            jy -= 1;
            k += 179;
            if (isLeapJalaliYear(jy)) {
                k += 1;
            }
        }
        jm = 7 + (int) div((int) k, 30);
        jd = mod((int) k, 30) + 1;
        return new JalaliDate(jy, jm, jd);
    }

    // ---- public API ----

    public static JalaliDate toJalali(int gy, int gm, int gd) {
        return jdnToJalali(gregorianToJdn(gy, gm, gd));
    }

    public static JalaliDate toJalali(java.time.LocalDate date) {
        return toJalali(date.getYear(), date.getMonthValue(), date.getDayOfMonth());
    }

    public static GregorianDate toGregorian(int jy, int jm, int jd) {
        return jdnToGregorian(jalaliToJdn(jy, jm, jd));
    }

    public static java.time.LocalDate toLocalDate(int jy, int jm, int jd) {
        GregorianDate g = toGregorian(jy, jm, jd);
        return java.time.LocalDate.of(g.year, g.month, g.day);
    }

    public static int daysInJalaliMonth(int jy, int jm) {
        if (jm <= 6) return 31;
        if (jm <= 11) return 30;
        return isLeapJalaliYear(jy) ? 30 : 29;
    }

    public static boolean isLeapYear(int jy) {
        return isLeapJalaliYear(jy);
    }

    /** 0=Saturday .. 6=Friday, matching the Iranian week (week starts Saturday). */
    public static int dayOfWeek(int jy, int jm, int jd) {
        java.time.LocalDate ld = toLocalDate(jy, jm, jd);
        int javaDow = ld.getDayOfWeek().getValue(); // 1=Mon .. 7=Sun
        return (javaDow + 1) % 7; // 0=Sat, 1=Sun, 2=Mon, ... 6=Fri
    }
}
