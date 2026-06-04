package com.github.dewmithmihisara.lknicvalidator;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class NicValidatorTest {

    // -------------------------------------------------------------------------
    // isValid
    // -------------------------------------------------------------------------

    @Test
    void isValid_oldNicWithV_returnsTrue() {
        assertTrue(NicValidator.isValid("820149894V"));
    }

    @Test
    void isValid_oldNicWithX_returnsTrue() {
        assertTrue(NicValidator.isValid("820149894X"));
    }

    @Test
    void isValid_newNic_returnsTrue() {
        assertTrue(NicValidator.isValid("198201409894"));
    }

    @Test
    void isValid_lowercase_returnsTrue() {
        assertTrue(NicValidator.isValid("820149894v"));
    }

    @Test
    void isValid_withSpaces_returnsTrue() {
        assertTrue(NicValidator.isValid(" 820149894V "));
    }

    @Test
    void isValid_null_returnsFalse() {
        assertFalse(NicValidator.isValid(null));
    }

    @Test
    void isValid_empty_returnsFalse() {
        assertFalse(NicValidator.isValid(""));
    }

    @Test
    void isValid_garbage_returnsFalse() {
        assertFalse(NicValidator.isValid("ABC123"));
    }

    @Test
    void isValid_tenDigitsNoLetter_returnsFalse() {
        assertFalse(NicValidator.isValid("8201498940"));
    }

    // -------------------------------------------------------------------------
    // getFormat
    // -------------------------------------------------------------------------

    @Test
    void getFormat_oldNic_returnsOld() {
        assertEquals(NicFormat.OLD, NicValidator.getFormat("820149894V"));
    }

    @Test
    void getFormat_newNic_returnsNew() {
        assertEquals(NicFormat.NEW, NicValidator.getFormat("198201409894"));
    }

    @Test
    void getFormat_invalid_throwsException() {
        assertThrows(NicValidationException.class, () -> NicValidator.getFormat("INVALID"));
    }

    // -------------------------------------------------------------------------
    // Gender — documented examples
    // -------------------------------------------------------------------------

    @Test
    void gender_oldNic_male() {
        assertEquals("Male", NicValidator.getGender("820149894V"));
    }

    @Test
    void gender_oldNic_female() {
        // 817659871V → doy=765 → female
        assertEquals("Female", NicValidator.getGender("817659871V"));
    }

    @Test
    void gender_newNic_male() {
        assertEquals("Male", NicValidator.getGender("198201409894"));
    }

    @Test
    void gender_newNic_female() {
        // 198176509871 → doy=765 → female
        assertEquals("Female", NicValidator.getGender("198176509871"));
    }

    // -------------------------------------------------------------------------
    // Birth date — documented examples
    // -------------------------------------------------------------------------

    @Test
    void birthDate_oldNic_male_14Jan1982() {
        // 820149894V → doy=014 → 14 Jan 1982
        assertEquals(LocalDate.of(1982, 1, 14), NicValidator.getBirthDate("820149894V"));
    }

    @Test
    void birthDate_oldNic_female_22Sep1981() {
        // 817659871V → doy=765-500=265 → 22 Sep 1981
        assertEquals(LocalDate.of(1981, 9, 22), NicValidator.getBirthDate("817659871V"));
    }

    @Test
    void birthDate_newNic_male_14Jan1982() {
        assertEquals(LocalDate.of(1982, 1, 14), NicValidator.getBirthDate("198201409894"));
    }

    @Test
    void birthDate_newNic_female_22Sep1981() {
        assertEquals(LocalDate.of(1981, 9, 22), NicValidator.getBirthDate("198176509871"));
    }

    @Test
    void birthDate_oldNic_male_2Jan1979() {
        // 790029871V → doy=002 → 2 Jan 1979
        assertEquals(LocalDate.of(1979, 1, 2), NicValidator.getBirthDate("790029871V"));
    }

    @Test
    void birthDate_newNic_male_2Jan1979() {
        assertEquals(LocalDate.of(1979, 1, 2), NicValidator.getBirthDate("197900209871"));
    }

    // -------------------------------------------------------------------------
    // Leap year handling
    // -------------------------------------------------------------------------

    @Test
    void birthDate_leapYear_feb29() {
        // 2000 is a leap year. Day 60 = Feb 29.
        // New NIC format: 2000 + 060 + serial
        // "200006012345" → year=2000, doy=060 → Feb 29
        assertEquals(LocalDate.of(2000, 2, 29), NicValidator.getBirthDate("200006012345"));
    }

    @Test
    void birthDate_nonLeapYear_day60_isMar1() {
        // 1982 is not a leap year. Day 60 = Mar 1.
        // "198206012345" → year=1982, doy=060 → Mar 1
        assertEquals(LocalDate.of(1982, 3, 1), NicValidator.getBirthDate("198206012345"));
    }

    // -------------------------------------------------------------------------
    // Full parse result
    // -------------------------------------------------------------------------

    @Test
    void parse_oldNic_allFieldsCorrect() {
        NicInfo info = NicValidator.parse("820149894V");
        assertAll(
                () -> assertEquals(1982, info.getYear()),
                () -> assertEquals(1,    info.getMonth()),
                () -> assertEquals(14,   info.getDay()),
                () -> assertEquals("Male", info.getGender()),
                () -> assertEquals(NicFormat.OLD, info.getFormat()),
                () -> assertEquals(LocalDate.of(1982, 1, 14), info.getBirthDate())
        );
    }

    @Test
    void parse_newNic_allFieldsCorrect() {
        NicInfo info = NicValidator.parse("198201409894");
        assertAll(
                () -> assertEquals(1982, info.getYear()),
                () -> assertEquals(1,    info.getMonth()),
                () -> assertEquals(14,   info.getDay()),
                () -> assertEquals("Male", info.getGender()),
                () -> assertEquals(NicFormat.NEW, info.getFormat()),
                () -> assertEquals(LocalDate.of(1982, 1, 14), info.getBirthDate())
        );
    }

    // -------------------------------------------------------------------------
    // Invalid input throws
    // -------------------------------------------------------------------------

    @Test
    void parse_null_throws() {
        assertThrows(NicValidationException.class, () -> NicValidator.parse(null));
    }

    @Test
    void parse_invalidFormat_throws() {
        assertThrows(NicValidationException.class, () -> NicValidator.parse("NOTANIC"));
    }

    @Test
    void parse_doyZero_throws() {
        // doy=000 is invalid
        assertThrows(NicValidationException.class, () -> NicValidator.parse("820009894V"));
    }
}
