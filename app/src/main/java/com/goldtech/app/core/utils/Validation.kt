package com.goldtech.app.core.utils

object Validators {
    const val PASSWORD_MIN_LENGTH = 6

    fun normalizePhone(input: String): String {
        var value = input.toEnglishDigits().filter { it.isDigit() || it == '+' }
        if (value.startsWith("+98")) value = "0" + value.removePrefix("+98")
        if (value.startsWith("98") && value.length == 12) value = "0" + value.drop(2)
        if (value.startsWith("9") && value.length == 10) value = "0$value"
        return value
    }

    fun phoneError(input: String): String? {
        val phone = normalizePhone(input)
        return if (Regex("^09\\d{9}$").matches(phone)) null else "شماره موبایل باید ۱۱ رقم و با ۰۹ شروع شود."
    }

    fun passwordError(input: String): String? =
        if (input.length >= PASSWORD_MIN_LENGTH) null else "رمز عبور باید حداقل ۶ کاراکتر باشد."

    fun nameError(input: String): String? =
        if (input.trim().length >= 3) null else "نام و نام خانوادگی را کامل وارد کنید."

    fun requiredError(input: String, fieldTitle: String): String? =
        if (input.trim().isNotEmpty()) null else "فیلد $fieldTitle الزامی است."

    fun priceError(input: String): String? {
        val value = input.toEnglishDigits().replace(",", "").replace("٬", "").trim()
        val number = value.toLongOrNull()
        return if (number != null && number > 0) null else "قیمت را به تومان و بزرگ‌تر از صفر وارد کنید."
    }

    fun parsePrice(input: String): Long =
        input.toEnglishDigits().replace(",", "").replace("٬", "").trim().toLongOrNull() ?: 0L

    fun isApprovedTechnician(roleName: String, verificationName: String): Boolean =
        roleName == "TECHNICIAN" && verificationName == "APPROVED"
}
