package com.goldtech.app.presentation.screens.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldtech.app.domain.model.CartItem
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.domain.repository.CartRepository
import com.goldtech.app.domain.usecase.OrderPricing
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartUiState(
    val loading: Boolean = true,
    val items: List<CartItem> = emptyList(),
    val subtotal: Long = 0L,
    val shipping: Long = 0L,
    val total: Long = 0L
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val user: StateFlow<User?> = authRepository.session.map { it.user }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val state: StateFlow<CartUiState> = authRepository.session.flatMapLatest { s ->
        if (s.user != null) cartRepository.observeCart(s.user.id) else flowOf(emptyList())
    }.map { items ->
        val subtotal = items.sumOf { it.lineTotal }
        val shipping = OrderPricing.shipping(subtotal)
        CartUiState(loading = false, items = items, subtotal = subtotal, shipping = shipping, total = subtotal + shipping)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CartUiState())

    fun clearMessage() { _message.value = null }

    fun updateQuantity(productId: String, quantity: Int) {
        viewModelScope.launch {
            val userId = authRepository.session.first().user?.id ?: return@launch
            cartRepository.updateQuantity(userId, productId, quantity)
                .onFailure { _message.value = it.message ?: "خطا در تغییر تعداد." }
        }
    }

    fun remove(productId: String) {
        viewModelScope.launch {
            val userId = authRepository.session.first().user?.id ?: return@launch
            cartRepository.removeFromCart(userId, productId)
                .onSuccess { _message.value = "محصول از سبد خرید حذف شد." }
                .onFailure { _message.value = it.message ?: "خطا در حذف محصول." }
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            val userId = authRepository.session.first().user?.id ?: return@launch
            cartRepository.clearCart(userId)
            _message.value = "سبد خرید خالی شد."
        }
    }
}
