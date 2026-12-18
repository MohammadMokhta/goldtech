package com.goldtech.app.data.remote

import com.goldtech.app.domain.repository.PaymentGateway
import com.goldtech.app.domain.repository.PaymentGatewayResult
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Portfolio payment gateway simulation. The contract mirrors a real PSP: amount, idempotency key,
 * success/failure result and a reference id. Swap this class in PaymentModule when connecting a
 * real gateway; server-side verification is still required for production payments.
 */
@Singleton
class MockPaymentGateway @Inject constructor() : PaymentGateway {
    override val name: String = "mock"

    override suspend fun charge(amount: Long, idempotencyKey: String, simulateSuccess: Boolean): PaymentGatewayResult {
        delay(650)
        if (amount <= 0) {
            return PaymentGatewayResult(false, "MOCK-INVALID", "مبلغ تراکنش نامعتبر است.")
        }
        return if (simulateSuccess) {
            PaymentGatewayResult(true, "MOCK-" + (100000..999999).random())
        } else {
            PaymentGatewayResult(false, "MOCK-FAILED-" + idempotencyKey.takeLast(4).uppercase(), "تراکنش توسط بانک تأیید نشد (شبیه‌سازی پرداخت ناموفق).")
        }
    }
}
