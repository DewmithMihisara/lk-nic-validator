package com.github.dewmithmihisara.lknicvalidator;

import java.time.LocalDate;

/**
 * Immutable result of parsing a Sri Lankan NIC number.
 */
public final class NicInfo {

    private final int year;
    private final int month;
    private final int day;
    private final String gender;
    private final NicFormat format;
    private final LocalDate birthDate;

    NicInfo(int year, int month, int day, String gender, NicFormat format, LocalDate birthDate) {
        this.year = year;
        this.month = month;
        this.day = day;
        this.gender = gender;
        this.format = format;
        this.birthDate = birthDate;
    }

    /** Birth year (e.g. 1982). */
    public int getYear() { return year; }

    /** Birth month, 1-based (1 = January, 12 = December). */
    public int getMonth() { return month; }

    /** Day of month (1–31). */
    public int getDay() { return day; }

    /** {@code "Male"} or {@code "Female"}. */
    public String getGender() { return gender; }

    /** Whether this was an {@link NicFormat#OLD} or {@link NicFormat#NEW} NIC. */
    public NicFormat getFormat() { return format; }

    /** Full date of birth as a {@link LocalDate}. */
    public LocalDate getBirthDate() { return birthDate; }

    @Override
    public String toString() {
        return "NicInfo{birthDate=" + birthDate + ", gender='" + gender + "', format=" + format + '}';
    }
}
