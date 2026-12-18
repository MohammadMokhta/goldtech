package com.goldtech.app.core.network

import com.goldtech.app.core.utils.AppConstants
import javax.inject.Inject

/**
 * OTP delivery abstraction. The default development sender returns the fixed demo code and the
 * UI displays it on the verification screen. To use a real SMS provider or Supabase Phone Auth,
 * bind another implementation in NetworkModule and keep your provider keys on the server.
 */
interface OtpSender {
    suspend fun sendCode(phone: String): Result<String>
}

class DevelopmentOtpSender @Inject constructor() : OtpSender {
    override suspend fun sendCode(phone: String): Result<String> = Result.success(AppConstants.DEMO_OTP)
}
