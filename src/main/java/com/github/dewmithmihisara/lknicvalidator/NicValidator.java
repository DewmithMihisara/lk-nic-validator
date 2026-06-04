package com.github.dewmithmihisara.lknicvalidator;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validates and parses Sri Lankan National Identity Card (NIC) numbers.
 *
 * <p>Supports two formats:
 * <ul>
 *   <li><b>Old (pre-2016):</b> 9 digits followed by {@code V} or {@code X} — e.g. {@code 820149894V}</li>
 *   <li><b>New (2016+):</b> 12 digits — e.g. {@code 198201409894}</li>
 * </ul>
 *
 * <p>Example usage:
 * <pre>{@code
 * NicInfo info = NicValidator.parse("820149894V");
 * info.getBirthDate();  // 1982-01-14
 * info.getGender();     // "Male"
 * }</pre>
 */
public final class NicValidator {

    // Old NIC: 9 digits + optional V/X (case-insensitive)
    private static final Pattern OLD_PATTERN = Pattern.compile("^(\\d{9})[VvXx]$");
    // New NIC: exactly 12 digits
    private static final Pattern NEW_PATTERN = Pattern.compile("^\\d{12}$");

    // Days in each month for a non-leap year (index 0 = January)
    private static final int[] DAYS_IN_MONTH = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};

    private NicValidator() {}

    /**
     * Returns {@code true} if the NIC has a valid format and encodes a real calendar date.
     * Never throws.
     */
    public static boolean isValid(String nic) {
        try {
            parse(nic);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns the detected {@link NicFormat} without fully parsing.
     *
     * @throws NicValidationException if the string matches neither format
     */
    public static NicFormat getFormat(String nic) {
        String cleaned = clean(nic);
        if (OLD_PATTERN.matcher(cleaned).matches()) return NicFormat.OLD;
        if (NEW_PATTERN.matcher(cleaned).matches()) return NicFormat.NEW;
        throw new NicValidationException("Invalid NIC format: '" + nic + "'");
    }

    /**
     * Parses a NIC string and returns all encoded information.
     *
     * @throws NicValidationException if the format is invalid or the encoded date is impossible
     */
    public static NicInfo parse(String nic) {
        if (nic == null) throw new NicValidationException("NIC must not be null");

        String cleaned = clean(nic);

        NicFormat format;
        String digits;
        Matcher oldMatcher = OLD_PATTERN.matcher(cleaned);

        if (oldMatcher.matches()) {
            format = NicFormat.OLD;
            digits = oldMatcher.group(1); // 9 digits without the letter
        } else if (NEW_PATTERN.matcher(cleaned).matches()) {
            format = NicFormat.NEW;
            digits = cleaned;
        } else {
            throw new NicValidationException("Invalid NIC format: '" + nic + "'");
        }

        int year;
        int rawDoy;

        if (format == NicFormat.OLD) {
            year = 1900 + Integer.parseInt(digits.substring(0, 2));
            rawDoy = Integer.parseInt(digits.substring(2, 5));
        } else {
            year = Integer.parseInt(digits.substring(0, 4));
            rawDoy = Integer.parseInt(digits.substring(4, 7));
        }

        String gender;
        int doy;
        if (rawDoy > 500) {
            gender = "Female";
            doy = rawDoy - 500;
        } else {
            gender = "Male";
            doy = rawDoy;
        }

        if (doy < 1 || doy > 366) {
            throw new NicValidationException("Day-of-year value out of range: " + doy + " (from NIC '" + nic + "')");
        }

        int[] daysInMonth = daysInMonth(year);
        int month = 0;
        int remaining = doy;
        for (int i = 0; i < 12; i++) {
            if (remaining <= daysInMonth[i]) {
                month = i + 1;
                break;
            }
            remaining -= daysInMonth[i];
        }

        if (month == 0) {
            throw new NicValidationException("Day-of-year " + doy + " exceeds days in year " + year);
        }

        int day = remaining;

        LocalDate birthDate;
        try {
            birthDate = LocalDate.of(year, month, day);
        } catch (DateTimeException e) {
            throw new NicValidationException(
                    "NIC encodes an impossible date: year=" + year + " month=" + month + " day=" + day, e);
        }

        return new NicInfo(year, month, day, gender, format, birthDate);
    }

    /**
     * Convenience method — returns the gender string ({@code "Male"} or {@code "Female"}).
     *
     * @throws NicValidationException if the NIC is invalid
     */
    public static String getGender(String nic) {
        return parse(nic).getGender();
    }

    /**
     * Convenience method — returns the date of birth.
     *
     * @throws NicValidationException if the NIC is invalid
     */
    public static LocalDate getBirthDate(String nic) {
        return parse(nic).getBirthDate();
    }

    // -------------------------------------------------------------------------

    private static String clean(String nic) {
        return nic.trim().toUpperCase().replaceAll("\\s+", "");
    }

    private static int[] daysInMonth(int year) {
        int[] dims = DAYS_IN_MONTH.clone();
        if (isLeapYear(year)) dims[1] = 29;
        return dims;
    }

    private static boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }
}
