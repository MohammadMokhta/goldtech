package com.goldtech.app.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldtech.app.domain.model.Address
import com.goldtech.app.domain.model.NotificationItem
import com.goldtech.app.domain.model.Payment
import com.goldtech.app.domain.model.Product
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.repository.AddressRepository
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.domain.repository.MarketplaceRepository
import com.goldtech.app.domain.repository.NotificationRepository
import com.goldtech.app.domain.repository.OrderRepository
import com.goldtech.app.domain.repository.ProductRepository
import com.goldtech.app.domain.repository.ServiceRepository
import com.goldtech.app.domain.usecase.AddToCartUseCase
import com.goldtech.app.domain.usecase.LogoutUseCase
import com.goldtech.app.domain.usecase.SaveAddressUseCase
import com.goldtech.app.domain.usecase.UpdateProfileUseCase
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class ProfileUiState(
    val loading: Boolean = true,
    val user: User? = null,
    val ordersCount: Int = 0,
    val servicesCount: Int = 0,
    val favoritesCount: Int = 0,
    val listingsCount: Int = 0,
    val unreadCount: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val logoutUseCase: LogoutUseCase,
    orderRepository: OrderRepository,
    serviceRepository: ServiceRepository,
    productRepository: ProductRepository,
    marketplaceRepository: MarketplaceRepository,
    notificationRepository: NotificationRepository
) : ViewModel() {
    val state: StateFlow<ProfileUiState> = authRepository.session.flatMapLatest { s ->
        val user = s.user
        if (user == null) {
            flowOf(ProfileUiState(loading = false, user = null))
        } else {
            combine(
                orderRepository.observeUserOrders(user.id).map { it.size },
                serviceRepository.observeUserRequests(user.id).map { it.size },
                productRepository.observeFavoriteIds(user.id).map { it.size },
                marketplaceRepository.observeUserListings(user.id).map { it.size },
                notificationRepository.observeUnreadCount(user.id)
            ) { orders, services, favorites, listings, unread ->
                ProfileUiState(false, user, orders, services, favorites, listings, unread)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun logout() {
        viewModelScope.launch { logoutUseCase() }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val authRepository: AuthRepository,
    private val addToCartUseCase: AddToCartUseCase
) : ViewModel() {
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val favorites: StateFlow<List<Product>> = authRepository.session.flatMapLatest { s ->
        if (s.user != null) productRepository.observeFavoriteProducts(s.user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun clearMessage() { _message.value = null }

    fun remove(productId: String) {
        viewModelScope.launch {
            val user = authRepository.session.first().user ?: return@launch
            productRepository.toggleFavorite(user.id, productId)
            _message.value = "از علاقه‌مندی‌ها حذف شد."
        }
    }

    fun addToCart(productId: String) {
        viewModelScope.launch {
            val user = authRepository.session.first().user ?: return@launch
            addToCartUseCase(user.id, productId, 1)
                .onSuccess { _message.value = "به سبد خرید اضافه شد." }
                .onFailure { _message.value = it.message ?: "خطا در افزودن به سبد خرید." }
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AddressesViewModel @Inject constructor(
    private val addressRepository: AddressRepository,
    private val authRepository: AuthRepository,
    private val saveAddressUseCase: SaveAddressUseCase
) : ViewModel() {
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val addresses: StateFlow<List<Address>> = authRepository.session.flatMapLatest { s ->
        if (s.user != null) addressRepository.observeAddresses(s.user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun clearMessage() { _message.value = null }

    fun save(
        id: String?, title: String, recipientName: String, phone: String, province: String,
        city: String, street: String, postalCode: String, isDefault: Boolean
    ) {
        viewModelScope.launch {
            val user = authRepository.session.first().user ?: return@launch
            val address = Address(
                id = id ?: "addr_${UUID.randomUUID().toString().take(8)}",
                userId = user.id, title = title.trim(), recipientName = recipientName.trim(),
                phone = com.goldtech.app.core.utils.Validators.normalizePhone(phone),
                province = province.trim(), city = city.trim(), street = street.trim(),
                postalCode = postalCode.trim(), isDefault = isDefault
            )
            saveAddressUseCase(address)
                .onSuccess { _message.value = if (id == null) "نشانی جدید ثبت شد." else "نشانی ویرایش شد." }
                .onFailure { e -> _message.value = e.message ?: "ذخیره نشانی ناموفق بود." }
        }
    }

    fun delete(addressId: String) {
        viewModelScope.launch {
            val user = authRepository.session.first().user ?: return@launch
            addressRepository.deleteAddress(addressId, user.id)
                .onSuccess { _message.value = "نشانی حذف شد." }
                .onFailure { e -> _message.value = e.message ?: "حذف نشانی ناموفق بود." }
        }
    }

    fun setDefault(addressId: String) {
        viewModelScope.launch {
            val user = authRepository.session.first().user ?: return@launch
            addressRepository.setDefault(addressId, user.id)
                .onSuccess { _message.value = "نشانی پیش‌فرض تغییر کرد." }
                .onFailure { e -> _message.value = e.message ?: "خطا در تغییر نشانی پیش‌فرض." }
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    authRepository: AuthRepository
) : ViewModel() {
    private val _userId = MutableStateFlow("")
    val notifications: StateFlow<List<NotificationItem>> = authRepository.session.flatMapLatest { s ->
        val userId = s.user?.id.orEmpty()
        _userId.value = userId
        if (userId.isNotBlank()) notificationRepository.observeNotifications(userId) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun markRead(id: String) {
        viewModelScope.launch { notificationRepository.markRead(id) }
    }

    fun markAllRead() {
        val userId = _userId.value
        if (userId.isNotBlank()) viewModelScope.launch { notificationRepository.markAllRead(userId) }
    }
}

data class EditProfileState(
    val fullName: String = "",
    val email: String = "",
    val initialized: Boolean = false,
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val updateProfileUseCase: UpdateProfileUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(EditProfileState())
    val state: StateFlow<EditProfileState> = _state.asStateFlow()
    val user: StateFlow<User?> = authRepository.session.map { it.user }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        viewModelScope.launch {
            val current = authRepository.session.filter { it.initialized }.first().user
            if (current != null) {
                _state.update { it.copy(fullName = current.fullName, email = current.email, initialized = true) }
            } else {
                _state.update { it.copy(initialized = true) }
            }
        }
    }

    fun setFullName(v: String) = _state.update { it.copy(fullName = v, error = null, saved = false) }
    fun setEmail(v: String) = _state.update { it.copy(email = v, error = null, saved = false) }
    fun clearError() = _state.update { it.copy(error = null) }
    fun consumeSaved() = _state.update { it.copy(saved = false) }

    fun save() {
        val s = _state.value
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            val user = authRepository.session.first().user
            if (user == null) {
                _state.update { it.copy(saving = false, error = "کاربر وارد نشده است.") }
                return@launch
            }
            updateProfileUseCase(user.id, s.fullName, s.email)
                .onSuccess { _state.update { it.copy(saving = false, saved = true) } }
                .onFailure { e -> _state.update { it.copy(saving = false, error = e.message ?: "ذخیره تغییرات ناموفق بود.") } }
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PaymentsViewModel @Inject constructor(
    orderRepository: OrderRepository,
    authRepository: AuthRepository
) : ViewModel() {
    val payments: StateFlow<List<Payment>> = authRepository.session.flatMapLatest { s ->
        if (s.user != null) orderRepository.observeUserPayments(s.user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
