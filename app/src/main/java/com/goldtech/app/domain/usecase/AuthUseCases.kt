package com.goldtech.app.domain.usecase

import com.goldtech.app.core.utils.Validators
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(phone: String, password: String): Result<User> {
        Validators.phoneError(phone)?.let { return Result.failure(IllegalArgumentException(it)) }
        Validators.passwordError(password)?.let { return Result.failure(IllegalArgumentException(it)) }
        return repository.login(Validators.normalizePhone(phone), password)
    }
}

class RequestRegistrationOtpUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(fullName: String, phone: String, password: String): Result<String> {
        Validators.nameError(fullName)?.let { return Result.failure(IllegalArgumentException(it)) }
        Validators.phoneError(phone)?.let { return Result.failure(IllegalArgumentException(it)) }
        Validators.passwordError(password)?.let { return Result.failure(IllegalArgumentException(it)) }
        return repository.requestRegistrationOtp(fullName.trim(), Validators.normalizePhone(phone), password)
    }
}

class VerifyRegistrationOtpUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(phone: String, code: String): Result<User> {
        val normalizedCode = code.trim()
        if (!Regex("^\\d{6}$").matches(normalizedCode)) {
            return Result.failure(IllegalArgumentException("کد تأیید باید ۶ رقم باشد."))
        }
        return repository.verifyRegistrationOtp(Validators.normalizePhone(phone), normalizedCode)
    }
}

class LogoutUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.logout()
}

class ContinueAsGuestUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.continueAsGuest()
}

class UpdateProfileUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(userId: String, fullName: String, email: String): Result<Unit> {
        Validators.nameError(fullName)?.let { return Result.failure(IllegalArgumentException(it)) }
        if (email.isNotBlank() && !Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(email.trim())) {
            return Result.failure(IllegalArgumentException("فرمت ایمیل درست نیست."))
        }
        return repository.updateProfile(userId, fullName.trim(), email.trim())
    }
}
