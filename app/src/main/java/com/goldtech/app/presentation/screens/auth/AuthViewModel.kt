package com.goldtech.app.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldtech.app.core.utils.AppConstants
import com.goldtech.app.core.utils.Validators
import com.goldtech.app.core.utils.toEnglishDigits
import com.goldtech.app.core.utils.toPersianDigits
import com.goldtech.app.domain.usecase.LoginUseCase
import com.goldtech.app.domain.usecase.RequestRegistrationOtpUseCase
import com.goldtech.app.domain.usecase.VerifyRegistrationOtpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AuthStep { LOGIN, REGISTER, OTP }

data class AuthUiState(
    val step: AuthStep = AuthStep.LOGIN,
    val fullName: String = "",
    val phone: String = "",
    val password: String = "",
    val otp: String = "",
    val pendingPhone: String = "",
    val devCode: String? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val info: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val requestOtpUseCase: RequestRegistrationOtpUseCase,
    private val verifyOtpUseCase: VerifyRegistrationOtpUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun setFullName(value: String) = _state.update { it.copy(fullName = value, error = null) }
    fun setPhone(value: String) = _state.update { it.copy(phone = value.take(15), error = null) }
    fun setPassword(value: String) = _state.update { it.copy(password = value, error = null) }
    fun setOtp(value: String) = _state.update { it.copy(otp = value.toEnglishDigits().filter { ch -> ch.isDigit() }.take(6), error = null) }

    fun switchMode(step: AuthStep) {
        _state.update { it.copy(step = step, error = null, info = null) }
    }

    fun clearError() = _state.update { it.copy(error = null) }

    fun login() {
        val s = _state.value
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            loginUseCase(s.phone, s.password)
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message ?: "ورود ناموفق بود.") } }
                .onSuccess { _state.update { it.copy(loading = false) } }
        }
    }

    fun quickLogin(phone: String) {
        _state.update { it.copy(loading = true, error = null, step = AuthStep.LOGIN, phone = phone) }
        viewModelScope.launch {
            loginUseCase(phone, AppConstants.DEMO_PASSWORD)
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message ?: "ورود آزمایشی ناموفق بود.") } }
                .onSuccess { _state.update { it.copy(loading = false) } }
        }
    }

    fun requestOtp() {
        val s = _state.value
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            requestOtpUseCase(s.fullName, s.phone, s.password)
                .onSuccess { code ->
                    _state.update {
                        it.copy(
                            loading = false, step = AuthStep.OTP, otp = "",
                            pendingPhone = Validators.normalizePhone(s.phone), devCode = code,
                            info = "کد تأیید ۶ رقمی به شماره ${Validators.normalizePhone(s.phone).toPersianDigits()} فرستاده شد."
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message ?: "ارسال کد ناموفق بود.") } }
        }
    }

    fun resendOtp() {
        val s = _state.value
        if (s.fullName.isBlank() || s.pendingPhone.isBlank()) {
            switchMode(AuthStep.REGISTER); return
        }
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            requestOtpUseCase(s.fullName, s.pendingPhone, s.password)
                .onSuccess { code ->
                    _state.update { it.copy(loading = false, devCode = code, otp = "", info = "کد تأیید جدید ارسال شد.") }
                }
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message ?: "ارسال مجدد ناموفق بود.") } }
        }
    }

    fun verifyOtp() {
        val s = _state.value
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            verifyOtpUseCase(s.pendingPhone, s.otp)
                .onFailure { e -> _state.update { it.copy(loading = false, error = e.message ?: "کد تأیید نامعتبر است.") } }
                .onSuccess { _state.update { it.copy(loading = false) } }
        }
    }
}
