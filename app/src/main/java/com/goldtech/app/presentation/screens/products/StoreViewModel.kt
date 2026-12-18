package com.goldtech.app.presentation.screens.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldtech.app.domain.model.Category
import com.goldtech.app.domain.model.Product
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class StoreSort(val title: String) {
    POPULAR("محبوب‌ترین"),
    CHEAPEST("ارزان‌ترین"),
    EXPENSIVE("گران‌ترین"),
    TOP_RATED("بیشترین امتیاز")
}

enum class PriceFilter(val title: String, val min: Long, val max: Long?) {
    ALL("همه قیمت‌ها", 0L, null),
    UNDER_20M("زیر ۲۰ میلیون", 0L, 20_000_000L),
    FROM_20_TO_100M("۲۰ تا ۱۰۰ میلیون", 20_000_000L, 100_000_000L),
    FROM_100_TO_500M("۱۰۰ تا ۵۰۰ میلیون", 100_000_000L, 500_000_000L),
    ABOVE_500M("بالای ۵۰۰ میلیون", 500_000_000L, null)
}

data class StoreFilters(
    val query: String = "",
    val categoryId: String? = null,
    val sort: StoreSort = StoreSort.POPULAR,
    val onlyInStock: Boolean = false,
    val priceFilter: PriceFilter = PriceFilter.ALL,
    val brand: String? = null
)

data class StoreUiState(
    val loading: Boolean = true,
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val brands: List<String> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val filters: StoreFilters = StoreFilters(),
    val totalActiveCount: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StoreViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val addToCartUseCase: AddToCartUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val filters = MutableStateFlow(StoreFilters())
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    private val _loginRequired = MutableStateFlow(false)
    val loginRequired: StateFlow<Boolean> = _loginRequired.asStateFlow()

    private val favoritesFlow = authRepository.session.flatMapLatest { s ->
        if (s.user != null) productRepository.observeFavoriteIds(s.user.id) else flowOf(emptySet())
    }

    val state: StateFlow<StoreUiState> = combine(
        productRepository.observeProducts(),
        productRepository.observeCategories(),
        favoritesFlow,
        filters
    ) { allProducts, categories, favorites, f ->
        val active = allProducts.filter { it.isActive }
        val brands = active.map { it.brand }.distinct().sorted()
        val filtered = active.filter { p ->
            (f.categoryId == null || p.categoryId == f.categoryId) &&
                (f.query.isBlank() || listOf(p.name, p.brand, p.model, p.categoryName).any { it.contains(f.query.trim(), ignoreCase = true) }) &&
                (!f.onlyInStock || p.stock > 0) &&
                (p.priceToman >= f.priceFilter.min) &&
                (f.priceFilter.max == null || p.priceToman <= f.priceFilter.max!!) &&
                (f.brand == null || p.brand == f.brand)
        }.let { list ->
            when (f.sort) {
                StoreSort.POPULAR -> list.sortedByDescending { it.salesCount }
                StoreSort.CHEAPEST -> list.sortedBy { it.priceToman }
                StoreSort.EXPENSIVE -> list.sortedByDescending { it.priceToman }
                StoreSort.TOP_RATED -> list.sortedByDescending { it.rating }
            }
        }
        StoreUiState(
            loading = false, products = filtered, categories = categories, brands = brands,
            favoriteIds = favorites, filters = f, totalActiveCount = active.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StoreUiState())

    fun setQuery(value: String) = filters.value.let { filters.value = it.copy(query = value) }
    fun selectCategory(categoryId: String?) = filters.value.let { filters.value = it.copy(categoryId = categoryId) }
    fun setSort(sort: StoreSort) = filters.value.let { filters.value = it.copy(sort = sort) }
    fun toggleOnlyInStock() = filters.value.let { filters.value = it.copy(onlyInStock = !it.onlyInStock) }
    fun setPriceFilter(price: PriceFilter) = filters.value.let { filters.value = it.copy(priceFilter = price) }
    fun selectBrand(brand: String?) = filters.value.let { filters.value = it.copy(brand = brand) }
    fun clearFilters() = filters.value.let { filters.value = StoreFilters(query = it.query) }
    fun clearMessage() { _message.value = null }
    fun consumeLoginRequired() { _loginRequired.value = false }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            val user = authRepository.session.first().user
            if (user == null) {
                _message.value = "برای ذخیره علاقه‌مندی‌ها ابتدا وارد حساب شوید."
                _loginRequired.value = true
            } else {
                productRepository.toggleFavorite(user.id, productId)
            }
        }
    }

    fun addToCart(productId: String) {
        viewModelScope.launch {
            val user = authRepository.session.first().user
            if (user == null) {
                _message.value = "برای افزودن به سبد خرید ابتدا وارد حساب شوید."
                _loginRequired.value = true
            } else {
                addToCartUseCase(user.id, productId, 1)
                    .onSuccess { _message.value = "محصول به سبد خرید اضافه شد." }
                    .onFailure { _message.value = it.message ?: "خطا در افزودن به سبد خرید." }
            }
        }
    }
}
