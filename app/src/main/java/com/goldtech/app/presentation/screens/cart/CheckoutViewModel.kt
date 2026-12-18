package com.goldtech.app.presentation.screens.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldtech.app.domain.model.Address
import com.goldtech.app.domain.model.CartItem
import com.goldtech.app.domain.model.Order
import com.goldtech.app.domain.model.OrderStatus
import com.goldtech.app.domain.repository.AddressRepository
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.domain.repository.CartRepository
import com.goldtech.app.domain.usecase.OrderPricing
import com.goldtech.app.domain.usecase.PlaceOrderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class CheckoutUiState(
    val loading: Boolean = true,
    val items: List<CartItem> = emptyList(),
    val addresses: List<Address> = emptyList(),
    val selectedAddress: Address? = null,
    val simulateSuccess: Boolean = true,
    val placing: Boolean = false,
    val subtotal: Long = 0L,
    val shipping: Long = 0L,
    val total: Long = 0L
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val addressRepository: AddressRepository,
    private val authRepository: AuthRepository,
    private val placeOrderUseCase: PlaceOrderUseCase
) : ViewModel() {

    private val selectedAddressId = MutableStateFlow<String?>(null)
    private val simulateSuccess = MutableStateFlow(true)
    private val placing = MutableStateFlow(false)
    private var idempotencyKey: String = UUID.randomUUID().toString()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    private val _completedOrder = MutableStateFlow<Order?>(null)
    val completedOrder: StateFlow<Order?> = _completedOrder.asStateFlow()

    private val cartFlow = authRepository.session.flatMapLatest { s ->
        if (s.user != null) cartRepository.observeCart(s.user.id) else flowOf(emptyList())
    }
    private val addressFlow = authRepository.session.flatMapLatest { s ->
        if (s.user != null) addressRepository.observeAddresses(s.user.id) else flowOf(emptyList())
    }

    val state: StateFlow<CheckoutUiState> = combine(
        cartFlow, addressFlow, selectedAddressId, simulateSuccess, placing
    ) { items, addresses, selectedId, simulate, isPlacing ->
        val selected = addresses.firstOrNull { it.id == selectedId }
            ?: addresses.firstOrNull { it.isDefault }
            ?: addresses.firstOrNull()
        val subtotal = items.sumOf { it.lineTotal }
        val shipping = OrderPricing.shipping(subtotal)
        CheckoutUiState(
            loading = false, items = items, addresses = addresses, selectedAddress = selected,
            simulateSuccess = simulate, placing = isPlacing, subtotal = subtotal,
            shipping = shipping, total = subtotal + shipping
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CheckoutUiState())

    fun selectAddress(addressId: String) { selectedAddressId.value = addressId }
    fun setSimulateSuccess(value: Boolean) { simulateSuccess.value = value }
    fun clearError() { _error.value = null }
    fun consumeCompletedOrder() { _completedOrder.value = null }

    fun placeOrder() {
        val current = state.value
        if (current.placing) return
        val address = current.selectedAddress
        if (address == null) {
            _error.value = "لطفاً ابتدا نشانی تحویل را ثبت و انتخاب کنید."
            return
        }
        if (current.items.isEmpty()) {
            _error.value = "سبد خرید شما خالی است."
            return
        }
        placing.value = true
        _error.value = null
        viewModelScope.launch {
            val user = authRepository.session.first().user
            if (user == null) {
                placing.value = false
                _error.value = "برای ثبت سفارش ابتدا وارد حساب شوید."
                return@launch
            }
            placeOrderUseCase(user.id, current.items, address, current.simulateSuccess, idempotencyKey)
                .onSuccess { order ->
                    placing.value = false
                    if (order.status == OrderStatus.PAID || order.status == OrderStatus.PROCESSING) {
                        _completedOrder.value = order
                        idempotencyKey = UUID.randomUUID().toString()
                    } else {
                        _error.value = "پرداخت ناموفق بود. مبلغی از حساب شما کسر نشد. سبد خرید شما حفظ شده و می‌توانید دوباره تلاش کنید."
                        idempotencyKey = UUID.randomUUID().toString()
                    }
                }
                .onFailure { e ->
                    placing.value = false
                    _error.value = e.message ?: "ثبت سفارش ناموفق بود."
                    idempotencyKey = UUID.randomUUID().toString()
                }
        }
    }
}
