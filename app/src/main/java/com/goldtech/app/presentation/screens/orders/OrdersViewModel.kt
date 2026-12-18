package com.goldtech.app.presentation.screens.orders

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldtech.app.domain.model.Order
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.domain.repository.OrderRepository
import com.goldtech.app.domain.usecase.AddToCartUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class OrdersViewModel @Inject constructor(
    orderRepository: OrderRepository,
    authRepository: AuthRepository
) : ViewModel() {
    val orders: StateFlow<List<Order>> = authRepository.session.flatMapLatest { s ->
        if (s.user != null) orderRepository.observeUserOrders(s.user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    orderRepository: OrderRepository,
    private val authRepository: AuthRepository,
    private val addToCartUseCase: AddToCartUseCase
) : ViewModel() {
    val orderId: String = savedStateHandle.get<String>("orderId").orEmpty()
    val order: StateFlow<Order?> = orderRepository.observeOrder(orderId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    private val _reordered = MutableStateFlow(false)
    val reordered: StateFlow<Boolean> = _reordered.asStateFlow()

    fun clearMessage() { _message.value = null }
    fun consumeReordered() { _reordered.value = false }

    fun reorder() {
        viewModelScope.launch {
            val user = authRepository.session.first().user ?: return@launch
            val current = order.value ?: return@launch
            var added = 0
            var failure: String? = null
            for (item in current.items) {
                addToCartUseCase(user.id, item.productId, item.quantity)
                    .onSuccess { added++ }
                    .onFailure { failure = it.message }
            }
            if (added > 0) {
                _message.value = if (failure == null) "همه اقلام به سبد خرید اضافه شدند." else "بعضی اقلام اضافه شدند: $failure"
                _reordered.value = true
            } else {
                _message.value = failure ?: "امکان افزودن اقلام به سبد خرید وجود ندارد."
            }
        }
    }
}
