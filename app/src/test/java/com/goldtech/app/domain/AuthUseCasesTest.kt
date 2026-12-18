package com.goldtech.app.domain

import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.domain.usecase.LoginUseCase
import com.goldtech.app.domain.usecase.RequestRegistrationOtpUseCase
import com.goldtech.app.domain.usecase.UpdateProfileUseCase
import com.goldtech.app.domain.usecase.VerifyRegistrationOtpUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthUseCasesTest {

    @Test
    fun login_rejects_invalid_phone_before_calling_repository() = runTest {
        val repo = FakeAuthRepository()
        val result = LoginUseCase(repo)("12345", "123456")
        assertTrue(result.isFailure)
        assertEquals(0, repo.loginCalls)
    }

    @Test
    fun login_rejects_short_password_before_calling_repository() = runTest {
        val repo = FakeAuthRepository()
        val result = LoginUseCase(repo)("09121234567", "123")
        assertTrue(result.isFailure)
        assertEquals(0, repo.loginCalls)
    }

    @Test
    fun login_normalizes_phone_and_returns_user() = runTest {
        val repo = FakeAuthRepository()
        val user = Samples.user(role = UserRole.CUSTOMER)
        repo.loginResult = Result.success(user)
        val result = LoginUseCase(repo)("+98 912 123 4567", "123456")
        assertTrue(result.isSuccess)
        assertEquals("09121234567", repo.lastLoginPhone)
        assertEquals(user, result.getOrNull())
    }

    @Test
    fun registration_otp_validates_fields_and_delegates() = runTest {
        val repo = FakeAuthRepository()
        val useCase = RequestRegistrationOtpUseCase(repo)

        assertTrue(useCase("", "09121234567", "123456").isFailure)
        assertTrue(useCase("سارا محمدی", "123", "123456").isFailure)
        assertTrue(useCase("سارا محمدی", "09121234567", "12").isFailure)
        assertEquals(0, repo.otpRequests)

        val result = useCase("  سارا محمدی  ", "۰۹۱۲۱۲۳۴۵۶۷", "123456")
        assertTrue(result.isSuccess)
        assertEquals("123456", result.getOrNull())
        assertEquals(1, repo.otpRequests)
        assertEquals("سارا محمدی", repo.lastOtpName)
        assertEquals("09121234567", repo.lastOtpPhone)
    }

    @Test
    fun verify_otp_requires_six_digits_and_normalizes_phone() = runTest {
        val repo = FakeAuthRepository()
        val useCase = VerifyRegistrationOtpUseCase(repo)

        assertTrue(useCase("09121234567", "12ab").isFailure)
        assertTrue(useCase("09121234567", "12345").isFailure)
        assertEquals(0, repo.verifyCalls)

        val user = Samples.user(name = "کاربر جدید")
        repo.verifyResult = Result.success(user)
        val result = useCase("+989121234567", " 123456 ")
        assertTrue(result.isSuccess)
        assertEquals(1, repo.verifyCalls)
        assertEquals("09121234567", repo.lastVerifyPhone)
        assertEquals("123456", repo.lastVerifyCode)
        assertEquals(user, result.getOrNull())
    }

    @Test
    fun update_profile_validates_name_and_email() = runTest {
        val repo = FakeAuthRepository()
        val useCase = UpdateProfileUseCase(repo)

        assertTrue(useCase("u1", "س", "a@b.co").isFailure)
        assertTrue(useCase("u1", "سارا محمدی", "not-an-email").isFailure)
        assertEquals(0, repo.updateCalls)

        assertTrue(useCase("u1", " سارا محمدی ", " sara@example.com ").isSuccess)
        assertEquals(Triple("u1", "سارا محمدی", "sara@example.com"), repo.lastUpdate)

        assertTrue(useCase("u1", "سارا محمدی", "").isSuccess)
        assertEquals("", repo.lastUpdate?.third)
    }
}
