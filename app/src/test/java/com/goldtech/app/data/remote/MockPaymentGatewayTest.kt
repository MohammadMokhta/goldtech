package com.goldtech.app.data.remote

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MockPaymentGatewayTest {

    private val gateway = MockPaymentGateway()

    @Test
    fun successful_charge_returns_success_with_mock_reference() = runTest {
        val result = gateway.charge(10_350_000L, "idem-123456", simulateSuccess = true)
        assertTrue(result.success)
        assertNull(result.failureReason)
        assertTrue(result.referenceId.startsWith("MOCK-"))
    }

    @Test
    fun failed_charge_returns_failure_reason_and_no_success() = runTest {
        val result = gateway.charge(10_350_000L, "idem-abcd", simulateSuccess = false)
        assertFalse(result.success)
        assertNotNull(result.failureReason)
        assertTrue(result.referenceId.startsWith("MOCK-FAILED-"))
        assertTrue(result.failureReason?.contains("ناموفق") == true)
    }

    @Test
    fun non_positive_amount_is_rejected() = runTest {
        val zero = gateway.charge(0L, "idem-zero", simulateSuccess = true)
        assertFalse(zero.success)
        assertNotNull(zero.failureReason)
        val negative = gateway.charge(-500L, "idem-neg", simulateSuccess = true)
        assertFalse(negative.success)
    }

    @Test
    fun same_idempotency_key_produces_deterministic_failure_reference() = runTest {
        val first = gateway.charge(1_000L, "key-9876", simulateSuccess = false)
        val second = gateway.charge(1_000L, "key-9876", simulateSuccess = false)
        assertFalse(first.success)
        assertFalse(second.success)
        // Failure references are deterministic for a given idempotency key; success references are random.
        assertTrue(first.referenceId.startsWith("MOCK-FAILED-9876"))
        assertTrue(second.referenceId.startsWith("MOCK-FAILED-9876"))
    }
}
