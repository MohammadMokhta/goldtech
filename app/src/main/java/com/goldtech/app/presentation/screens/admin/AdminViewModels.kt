package com.goldtech.app.presentation.screens.admin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldtech.app.domain.model.AuditLog
import com.goldtech.app.domain.model.Category
import com.goldtech.app.domain.model.DashboardStats
import com.goldtech.app.domain.model.Listing
import com.goldtech.app.domain.model.ListingStatus
import com.goldtech.app.domain.model.Order
import com.goldtech.app.domain.model.OrderStatus
import com.goldtech.app.domain.model.Payment
import com.goldtech.app.domain.model.Product
import com.goldtech.app.domain.model.ServiceRequest
import com.goldtech.app.domain.model.TechnicianProfile
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.domain.repository.AdminRepository
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.domain.repository.MarketplaceRepository
import com.goldtech.app.domain.repository.OrderRepository
import com.goldtech.app.domain.repository.ProductRepository
import com.goldtech.app.domain.repository.ServiceRepository
import com.goldtech.app.domain.repository.TechnicianRepository
import com.goldtech.app.domain.usecase.RejectServiceRequestUseCase
import com.goldtech.app.domain.usecase.ReviewListingUseCase
import com.goldtech.app.domain.usecase.ReviewTechnicianUseCase
import com.goldtech.app.domain.usecase.UpdateOrderStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AdminViewModel @Inject constructor(
    private val adminRepository: AdminRepository,
    private val productRepository: ProductRepository,
    private val orderRepository: OrderRepository,
    private val serviceRepository: ServiceRepository,
    private val marketplaceRepository: MarketplaceRepository,
    private val technicianRepository: TechnicianRepository,
    private val authRepository: AuthRepository,
    private val reviewTechnicianUseCase: ReviewTechnicianUseCase,
    private val reviewListingUseCase: ReviewListingUseCase,
    private val rejectServiceRequestUseCase: RejectServiceRequestUseCase,
    private val updateOrderStatusUseCase: UpdateOrderStatusUseCase
) : ViewModel() {

    val currentUser: StateFlow<User?> = authRepository.session.map { it.user }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _stats = MutableStateFlow(DashboardStats())
    val stats: StateFlow<DashboardStats> = _stats.asStateFlow()
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    val users: StateFlow<List<User>> = adminRepository.observeUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val auditLogs: StateFlow<List<AuditLog>> = adminRepository.observeAuditLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val pendingTechnicians: StateFlow<List<TechnicianProfile>> = technicianRepository.observePendingTechnicians()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allTechnicians: StateFlow<List<TechnicianProfile>> = technicianRepository.observeAllTechnicians()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val products: StateFlow<List<Product>> = productRepository.observeProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val categories: StateFlow<List<Category>> = productRepository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val orders: StateFlow<List<Order>> = orderRepository.observeAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val payments: StateFlow<List<Payment>> = orderRepository.observeAllPayments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val requests: StateFlow<List<ServiceRequest>> = serviceRepository.observeAllRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allListings: StateFlow<List<Listing>> = marketplaceRepository.observeAllListings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        refreshStats()
    }

    fun clearMessage() { _message.value = null }

    fun refreshStats() {
        viewModelScope.launch {
            runCatching { adminRepository.getDashboardStats() }.onSuccess { _stats.value = it }
        }
    }

    private fun isAdmin(): Boolean = currentUser.value?.role == UserRole.ADMIN

    suspend fun documentsOf(technicianId: String): List<com.goldtech.app.domain.model.TechnicianDocument> =
        runCatching { technicianRepository.observeDocuments(technicianId).first() }.getOrDefault(emptyList())

    fun setRole(userId: String, role: UserRole) {
        if (!isAdmin()) return
        viewModelScope.launch {
            adminRepository.setUserRole(userId, role, currentUser.value?.fullName.orEmpty())
                .onSuccess { _message.value = "نقش کاربر به «${role.title}» تغییر کرد." }
                .onFailure { _message.value = it.message ?: "تغییر نقش ناموفق بود." }
            refreshStats()
        }
    }

    fun reviewTechnician(technicianId: String, approve: Boolean, reason: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            reviewTechnicianUseCase(technicianId, approve, reason, admin)
                .onSuccess { _message.value = if (approve) "تکنسین تأیید شد و اکنون می‌تواند کار بپذیرد." else "مدارک تکنسین رد شد." }
                .onFailure { _message.value = it.message ?: "بررسی مدارک ناموفق بود." }
            refreshStats()
        }
    }

    fun reviewListing(listingId: String, approve: Boolean, reason: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            reviewListingUseCase(listingId, approve, reason, admin)
                .onSuccess { _message.value = if (approve) "آگهی تأیید و منتشر شد." else "آگهی رد شد." }
                .onFailure { _message.value = it.message ?: "بررسی آگهی ناموفق بود." }
            refreshStats()
        }
    }

    fun archiveListing(listingId: String) {
        if (!isAdmin()) return
        viewModelScope.launch {
            marketplaceRepository.updateListingStatus(listingId, ListingStatus.ARCHIVED)
                .onSuccess { _message.value = "آگهی بایگانی شد و دیگر در بازار نمایش داده نمی‌شود." }
                .onFailure { _message.value = it.message ?: "بایگانی آگهی ناموفق بود." }
            refreshStats()
        }
    }

    fun rejectRequest(request: ServiceRequest, reason: String) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            rejectServiceRequestUseCase(request, admin, reason)
                .onSuccess { _message.value = "درخواست خدمات رد شد." }
                .onFailure { _message.value = it.message ?: "رد درخواست ناموفق بود." }
            refreshStats()
        }
    }

    fun updateOrderStatus(order: Order, target: OrderStatus) {
        val admin = currentUser.value ?: return
        viewModelScope.launch {
            updateOrderStatusUseCase(order, target, admin)
                .onSuccess { _message.value = "وضعیت سفارش به «${target.title}» تغییر کرد." }
                .onFailure { _message.value = it.message ?: "تغییر وضعیت سفارش ناموفق بود." }
            refreshStats()
        }
    }

    fun adjustStock(productId: String, delta: Int) {
        if (!isAdmin()) return
        viewModelScope.launch {
            productRepository.adjustStock(productId, delta)
                .onSuccess { refreshStats() }
                .onFailure { _message.value = it.message ?: "تغییر موجودی ناموفق بود." }
        }
    }

    fun setProductActive(productId: String, active: Boolean) {
        if (!isAdmin()) return
        viewModelScope.launch {
            productRepository.setProductActive(productId, active)
                .onFailure { _message.value = it.message ?: "تغییر وضعیت محصول ناموفق بود." }
        }
    }
}

data class AdminProductFormState(
    val editingId: String? = null,
    val loaded: Boolean = true,
    val name: String = "",
    val categoryId: String = "",
    val brand: String = "",
    val model: String = "",
    val description: String = "",
    val priceText: String = "",
    val stockText: String = "",
    val image: String = "",
    val featured: Boolean = false,
    val active: Boolean = true,
    val specificationsText: String = "",
    val saving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

@HiltViewModel
class AdminProductFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val editId: String? = savedStateHandle.get<String>("productId")?.takeIf { it.isNotBlank() && it != "new" }
    private val _state = MutableStateFlow(AdminProductFormState(editingId = editId, loaded = editId == null))
    val state: StateFlow<AdminProductFormState> = _state.asStateFlow()
    val categories: StateFlow<List<Category>> = productRepository.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    companion object {
        val PRESET_IMAGES = listOf(
            "air_compressor.jpg" to "کمپرسور", "welding_machine.jpg" to "جوشکاری", "generator.jpg" to "ژنراتور",
            "cnc_lathe.jpg" to "تراش CNC", "forklift.jpg" to "لیفتراک", "hydraulic_press.jpg" to "پرس هیدرولیک",
            "torque_wrench.jpg" to "ابزار بادی", "calibration_device.jpg" to "کالیبراسیون"
        )
    }

    init {
        viewModelScope.launch {
            if (editId != null) {
                val product = productRepository.observeProduct(editId).filter { it != null }.first()
                if (product != null) {
                    _state.value = AdminProductFormState(
                        editingId = editId, loaded = true, name = product.name, categoryId = product.categoryId,
                        brand = product.brand, model = product.model, description = product.description,
                        priceText = product.priceToman.toString(), stockText = product.stock.toString(),
                        image = product.images.firstOrNull().orEmpty(), featured = product.isFeatured,
                        active = product.isActive,
                        specificationsText = product.specifications.entries.joinToString("\n") { "${it.key}: ${it.value}" }
                    )
                } else {
                    _state.update { it.copy(loaded = true, error = "محصول پیدا نشد.") }
                }
            }
        }
    }

    fun setName(v: String) = _state.update { it.copy(name = v, error = null) }
    fun setCategory(v: String) = _state.update { it.copy(categoryId = v, error = null) }
    fun setBrand(v: String) = _state.update { it.copy(brand = v, error = null) }
    fun setModel(v: String) = _state.update { it.copy(model = v, error = null) }
    fun setDescription(v: String) = _state.update { it.copy(description = v, error = null) }
    fun setPrice(v: String) = _state.update { it.copy(priceText = v.take(14), error = null) }
    fun setStock(v: String) = _state.update { it.copy(stockText = v.filter { ch -> ch.isDigit() }.take(6), error = null) }
    fun setImage(v: String) = _state.update { it.copy(image = v, error = null) }
    fun setFeatured(v: Boolean) = _state.update { it.copy(featured = v) }
    fun setActive(v: Boolean) = _state.update { it.copy(active = v) }
    fun setSpecs(v: String) = _state.update { it.copy(specificationsText = v) }
    fun clearError() = _state.update { it.copy(error = null) }
    fun consumeSaved() = _state.update { it.copy(saved = false) }

    fun save() {
        val s = _state.value
        if (s.saving) return
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            val user = authRepository.session.first().user
            if (user?.role != UserRole.ADMIN) {
                _state.update { it.copy(saving = false, error = "فقط مدیر سیستم می‌تواند محصول را ذخیره کند.") }
                return@launch
            }
            val specLines = s.specificationsText.lines().mapNotNull { line ->
                val parts = line.split(":", limit = 2)
                if (parts.size == 2 && parts[0].isNotBlank() && parts[1].isNotBlank()) parts[0].trim() to parts[1].trim() else null
            }.toMap()
            val existing = s.editingId?.let { runCatching { productRepository.observeProduct(it).first() }.getOrNull() }
            val catName = categories.value.firstOrNull { it.id == s.categoryId }?.name.orEmpty()
            val product = Product(
                id = s.editingId ?: "prod_${UUID.randomUUID().toString().take(8)}",
                categoryId = s.categoryId, categoryName = catName, name = s.name.trim(), brand = s.brand.trim(),
                model = s.model.trim(), description = s.description.trim(), specifications = specLines,
                priceToman = s.priceText.filter { it.isDigit() }.toLongOrNull() ?: 0L,
                stock = s.stockText.toIntOrNull() ?: 0, images = if (s.image.isNotBlank()) listOf(s.image) else emptyList(),
                rating = existing?.rating ?: 4.5, reviewCount = existing?.reviewCount ?: 0,
                isFeatured = s.featured, isActive = s.active, salesCount = existing?.salesCount ?: 0,
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            productRepository.saveProduct(product)
                .onSuccess { _state.update { it.copy(saving = false, saved = true) } }
                .onFailure { e -> _state.update { it.copy(saving = false, error = e.message ?: "ذخیره محصول ناموفق بود.") } }
        }
    }
}
