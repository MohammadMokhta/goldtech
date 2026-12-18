package com.goldtech.app.presentation.screens.marketplace

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldtech.app.data.remote.ImageUploader
import com.goldtech.app.domain.model.Listing
import com.goldtech.app.domain.model.ListingStatus
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.domain.repository.MarketplaceRepository
import com.goldtech.app.domain.usecase.DeleteListingUseCase
import com.goldtech.app.domain.usecase.SaveListingUseCase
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

data class MarketplaceUiState(
    val loading: Boolean = true,
    val listings: List<Listing> = emptyList(),
    val query: String = "",
    val condition: String? = null
)

@HiltViewModel
class MarketplaceViewModel @Inject constructor(
    marketplaceRepository: MarketplaceRepository
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val condition = MutableStateFlow<String?>(null)

    val state: StateFlow<MarketplaceUiState> = combine(
        marketplaceRepository.observeApprovedListings(), query, condition
    ) { listings, q, cond ->
        MarketplaceUiState(
            loading = false,
            listings = listings.filter { l ->
                (cond == null || l.condition == cond) &&
                    (q.isBlank() || listOf(l.title, l.brand, l.model, l.city, l.category).any { it.contains(q.trim(), ignoreCase = true) })
            },
            query = q, condition = cond
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MarketplaceUiState())

    fun setQuery(v: String) { query.value = v }
    fun setCondition(v: String?) { condition.value = v }
}

data class ListingDetailUiState(
    val loading: Boolean = true,
    val listing: Listing? = null,
    val user: User? = null,
    val related: List<Listing> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ListingDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val marketplaceRepository: MarketplaceRepository,
    authRepository: AuthRepository,
    private val deleteListingUseCase: DeleteListingUseCase
) : ViewModel() {
    val listingId: String = savedStateHandle.get<String>("listingId").orEmpty()
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    private val _deleted = MutableStateFlow(false)
    val deleted: StateFlow<Boolean> = _deleted.asStateFlow()

    val state: StateFlow<ListingDetailUiState> = combine(
        marketplaceRepository.observeListing(listingId),
        authRepository.session.map { it.user },
        marketplaceRepository.observeApprovedListings()
    ) { listing, user, approved ->
        ListingDetailUiState(
            loading = false, listing = listing, user = user,
            related = approved.filter { it.id != listingId && it.category == listing?.category }.take(4)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListingDetailUiState())

    init {
        viewModelScope.launch {
            marketplaceRepository.incrementViews(listingId)
        }
    }

    fun clearMessage() { _message.value = null }
    fun consumeDeleted() { _deleted.value = false }

    fun delete() {
        val user = state.value.user ?: return
        viewModelScope.launch {
            deleteListingUseCase(listingId, user)
                .onSuccess { _deleted.value = true }
                .onFailure { _message.value = it.message ?: "حذف آگهی ناموفق بود." }
        }
    }

    fun markSold() {
        viewModelScope.launch {
            marketplaceRepository.updateListingStatus(listingId, ListingStatus.SOLD)
                .onSuccess { _message.value = "آگهی به وضعیت فروخته‌شده تغییر کرد." }
                .onFailure { _message.value = it.message ?: "تغییر وضعیت ناموفق بود." }
        }
    }
}

data class ListingFormState(
    val editingId: String? = null,
    val loaded: Boolean = false,
    val title: String = "",
    val category: String = "",
    val brand: String = "",
    val model: String = "",
    val year: String = "",
    val condition: String = "سالم",
    val description: String = "",
    val priceText: String = "",
    val city: String = "",
    val images: List<String> = emptyList(),
    val originalCreatedAt: Long = 0L,
    val submitting: Boolean = false,
    val error: String? = null,
    val savedId: String? = null,
    val notAllowed: Boolean = false
)

@HiltViewModel
class ListingFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val marketplaceRepository: MarketplaceRepository,
    private val authRepository: AuthRepository,
    private val saveListingUseCase: SaveListingUseCase,
    private val imageUploader: ImageUploader
) : ViewModel() {
    private val editId: String? = savedStateHandle.get<String>("listingId")?.takeIf { it.isNotBlank() && it != "new" }
    private val _state = MutableStateFlow(ListingFormState(editingId = editId, loaded = editId == null))
    val state: StateFlow<ListingFormState> = _state.asStateFlow()

    companion object {
        val CATEGORIES = listOf(
            "کمپرسور و هوای فشرده", "جوشکاری و برش", "تولید برق و ژنراتور", "ماشین‌کاری CNC",
            "هیدرولیک و پرس", "بالابر و لیفتراک", "ابزار صنعتی و اندازه‌گیری", "سایر تجهیزات"
        )
        val CONDITIONS = listOf("در حد نو", "سالم", "نیاز به تعمیر", "برای قطعات")
    }

    init {
        viewModelScope.launch {
            if (editId != null) {
                val listing = marketplaceRepository.observeListing(editId).first()
                val session = authRepository.session.filter { it.initialized }.first()
                val user = session.user
                val allowed = listing != null && user != null && (listing.sellerId == user.id || user.role.name == "ADMIN") && listing.status != ListingStatus.ARCHIVED && listing.status != ListingStatus.SOLD
                if (listing != null && allowed) {
                    _state.value = ListingFormState(
                        editingId = listing.id, loaded = true, title = listing.title, category = listing.category,
                        brand = listing.brand, model = listing.model, year = listing.year.toString(),
                        condition = listing.condition, description = listing.description,
                        priceText = listing.priceToman.toString(), city = listing.city,
                        images = listing.images, originalCreatedAt = listing.createdAt
                    )
                } else {
                    _state.update { it.copy(loaded = true, notAllowed = true, error = "ویرایش این آگهی برای شما مجاز نیست.") }
                }
            }
        }
    }

    fun setTitle(v: String) = _state.update { it.copy(title = v, error = null) }
    fun setCategory(v: String) = _state.update { it.copy(category = v, error = null) }
    fun setBrand(v: String) = _state.update { it.copy(brand = v, error = null) }
    fun setModel(v: String) = _state.update { it.copy(model = v, error = null) }
    fun setYear(v: String) = _state.update { it.copy(year = v.filter { ch -> ch.isDigit() }.take(4), error = null) }
    fun setCondition(v: String) = _state.update { it.copy(condition = v, error = null) }
    fun setDescription(v: String) = _state.update { it.copy(description = v, error = null) }
    fun setPrice(v: String) = _state.update { it.copy(priceText = v.take(16), error = null) }
    fun setCity(v: String) = _state.update { it.copy(city = v, error = null) }
    fun clearError() = _state.update { it.copy(error = null) }
    fun addImage(uri: String) = _state.update {
        if (it.images.size >= 5) it.copy(error = "حداکثر ۵ تصویر می‌توانید اضافه کنید.") else it.copy(images = it.images + uri, error = null)
    }
    fun removeImage(uri: String) = _state.update { it.copy(images = it.images - uri) }

    fun save() {
        val s = _state.value
        if (s.submitting) return
        _state.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            val user = authRepository.session.first().user
            if (user == null) {
                _state.update { it.copy(submitting = false, error = "برای ثبت آگهی ابتدا وارد حساب شوید.") }
                return@launch
            }
            val uploaded = imageUploader.uploadAll(s.images, "listings")
            val listing = Listing(
                id = s.editingId ?: "lst_${UUID.randomUUID().toString().take(8)}",
                sellerId = user.id, sellerName = user.fullName, sellerPhone = user.phone,
                title = s.title.trim(), category = s.category, brand = s.brand.trim(), model = s.model.trim(),
                year = s.year.toIntOrNull() ?: 0, condition = s.condition, description = s.description.trim(),
                priceToman = s.priceText.filter { it.isDigit() }.toLongOrNull() ?: 0L,
                city = s.city.trim(), images = uploaded, status = ListingStatus.PENDING,
                createdAt = s.originalCreatedAt, updatedAt = System.currentTimeMillis()
            )
            saveListingUseCase(listing, user, isEdit = s.editingId != null)
                .onSuccess { id -> _state.update { it.copy(submitting = false, savedId = id) } }
                .onFailure { e -> _state.update { it.copy(submitting = false, error = e.message ?: "ذخیره آگهی ناموفق بود.") } }
        }
    }

    fun consumeSaved() = _state.update { it.copy(savedId = null) }
}

data class MyListingsUiState(
    val loading: Boolean = true,
    val listings: List<Listing> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MyListingsViewModel @Inject constructor(
    marketplaceRepository: MarketplaceRepository,
    authRepository: AuthRepository
) : ViewModel() {
    val state: StateFlow<MyListingsUiState> = authRepository.session.flatMapLatest { s ->
        if (s.user != null) marketplaceRepository.observeUserListings(s.user.id).map { MyListingsUiState(false, it) }
        else flowOf(MyListingsUiState(false, emptyList()))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MyListingsUiState())
}
