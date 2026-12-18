package com.goldtech.app.core.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FormattersAndValidatorsTest {

    @Test
    fun persian_and_english_digit_conversion_works_both_ways() {
        assertEquals("۰۹۱۲۳۴۵۶۷۸۹", "09123456789".toPersianDigits())
        assertEquals("hello 123", "hello ۱۲۳".toEnglishDigits())
        assertEquals("42", "٤٢".toEnglishDigits())
        assertEquals("۷", toPersianDigits(7))
    }

    @Test
    fun number_and_price_formatting_uses_persian_digits_and_toman() {
        assertEquals("۱٬۲۳۴٬۵۰۰", formatNumber(1_234_500))
        assertEquals("۱٬۲۳۴٬۵۰۰ تومان", formatToman(1_234_500))
        assertEquals("۲ میلیون تومان", formatTomanShort(2_000_000))
        assertEquals("۱ میلیارد تومان", formatTomanShort(1_000_000_000))
        assertEquals("۰ تومان", formatToman(0))
    }

    @Test
    fun gregorian_to_jalali_conversion_matches_known_dates() {
        assertEquals(Triple(1403, 1, 1), gregorianToJalali(2024, 3, 20))
        assertEquals(Triple(1398, 10, 20), gregorianToJalali(2020, 1, 10))
        assertEquals(Triple(1402, 12, 29), gregorianToJalali(2024, 3, 19))
    }

    @Test
    fun phone_normalization_accepts_persian_and_international_formats() {
        assertEquals("09121234567", Validators.normalizePhone("+98 912 123 4567"))
        assertEquals("09121234567", Validators.normalizePhone("۰۹۱۲۱۲۳۴۵۶۷"))
        assertEquals("09121234567", Validators.normalizePhone("9121234567"))
        assertEquals("09121234567", Validators.normalizePhone("989121234567"))
        assertNull(Validators.phoneError("09121234567"))
        assertNull(Validators.phoneError("+989121234567"))
        assertNotNull(Validators.phoneError("12345"))
        assertNotNull(Validators.phoneError("08121234567"))
    }

    @Test
    fun password_name_and_price_validation_rules() {
        assertNull(Validators.passwordError("123456"))
        assertNotNull(Validators.passwordError("12345"))
        assertNull(Validators.nameError("سارا محمدی"))
        assertNotNull(Validators.nameError("س"))
        assertNull(Validators.priceError("۱۲٬۵۰۰"))
        assertEquals(12500L, Validators.parsePrice("۱۲٬۵۰۰"))
        assertNotNull(Validators.priceError("0"))
        assertNotNull(Validators.priceError("abc"))
    }

    @Test
    fun password_hashing_is_salted_and_verifiable() {
        val salt = "unit-test-salt"
        val hash = PasswordHasher.hash("secret123", salt)
        assertTrue(hash.isNotEmpty())
        assertFalse(hash == "secret123")
        assertTrue(PasswordHasher.verify("secret123", salt, hash))
        assertFalse(PasswordHasher.verify("wrong-pass", salt, hash))
        assertFalse(PasswordHasher.verify("secret123", "other-salt", hash))
    }

    @Test
    fun rating_initials_and_phone_masking_helpers() {
        assertEquals("۴.۵", formatRating(4.5))
        assertEquals("سم", initialsOf("سارا محمدی"))
        assertEquals("گ", initialsOf("   "))
        assertEquals("۰۹۱۲***۶۷", maskPhone("09121234567"))
        assertTrue(Validators.isApprovedTechnician("TECHNICIAN", "APPROVED"))
        assertFalse(Validators.isApprovedTechnician("TECHNICIAN", "PENDING"))
        assertFalse(Validators.isApprovedTechnician("CUSTOMER", "APPROVED"))
    }
}
