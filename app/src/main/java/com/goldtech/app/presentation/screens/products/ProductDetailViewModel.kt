package com.goldtech.app.presentation.screens.products

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldtech.app.core.utils.AppConstants
import com.goldtech.app.domain.model.Product
import com.goldtech.app.domain.model.Review
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.domain.repository.ProductRepository
import com.goldtech.app.domain.usecase.AddToCartUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    private val addToCartUseCase: AddToCartUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    val productId: String = savedStateHandle.get<String>("productId").orEmpty()

    val product: StateFlow<Product?> = productRepository.observeProduct(productId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val reviews: StateFlow<List<Review>> = productRepository.observeReviews(productId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val isFavorite: StateFlow<Boolean> = authRepository.session.flatMapLatest { s ->
        if (s.user != null) productRepository.observeFavoriteIds(s.user.id).map { productId in it } else flowOf(false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val related: StateFlow<List<Product>> = combine(
        productRepository.observeProducts(),
        productRepository.observeProduct(productId)
    ) { all, current ->
        all.filter { it.isActive && it.id != productId && (current == null || it.categoryId == current.categoryId || it.brand == current.brand) }.take(6)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    private val _loginRequired = MutableStateFlow(false)
    val loginRequired: StateFlow<Boolean> = _loginRequired.asStateFlow()

    init {
        viewModelScope.launch {
            val session = authRepository.session.filter { it.initialized }.first()
            productRepository.addRecentlyViewed(session.user?.id ?: AppConstants.GUEST_USER_ID, productId)
        }
    }

    fun clearMessage() { _message.value = null }
    fun consumeLoginRequired() { _loginRequired.value = false }

    fun toggleFavorite() {
        viewModelScope.launch {
            val user = authRepository.session.first().user
            if (user == null) {
                requireLogin("برای ذخیره علاقه‌مندی‌ها ابتدا وارد حساب شوید.")
            } else {
                productRepository.toggleFavorite(user.id, productId)
                _message.value = if (isFavorite.value) "از علاقه‌مندی‌ها حذف شد." else "به علاقه‌مندی‌ها اضافه شد."
            }
        }
    }

    fun addToCart(quantity: Int, openCart: Boolean = false, onAdded: () -> Unit = {}) {
        viewModelScope.launch {
            val user = authRepository.session.first().user
            if (user == null) {
                requireLogin("برای افزودن به سبد خرید ابتدا وارد حساب شوید.")
                return@launch
            }
            addToCartUseCase(user.id, productId, quantity)
                .onSuccess {
                    _message.value = "به سبد خرید اضافه شد."
                    onAdded()
                }
                .onFailure { _message.value = it.message ?: "خطا در افزودن به سبد خرید." }
        }
    }

    fun addReview(rating: Int, comment: String) {
        viewModelScope.launch {
            val user = authRepository.session.first().user
            if (user == null) {
                requireLogin("برای ثبت نظر ابتدا وارد حساب شوید.")
                return@launch
            }
            productRepository.addReview(productId, user.id, user.fullName, rating, comment)
                .onSuccess { _message.value = "نظر شما ثبت شد. سپاسگزاریم!" }
                .onFailure { _message.value = it.message ?: "ثبت نظر ناموفق بود." }
        }
    }

    private fun requireLogin(message: String) {
        _message.value = message
        _loginRequired.value = true
    }
}
