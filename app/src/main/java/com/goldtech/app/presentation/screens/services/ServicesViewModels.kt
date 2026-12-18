package com.goldtech.app.presentation.screens.services

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldtech.app.data.remote.ImageUploader
import com.goldtech.app.domain.model.ServiceCategory
import com.goldtech.app.domain.model.ServiceRequest
import com.goldtech.app.domain.model.ServiceStatus
import com.goldtech.app.domain.model.TechnicianProfile
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.repository.AddressRepository
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.domain.repository.ServiceRepository
import com.goldtech.app.domain.repository.TechnicianRepository
import com.goldtech.app.domain.usecase.AcceptServiceRequestUseCase
import com.goldtech.app.domain.usecase.CancelServiceRequestUseCase
import com.goldtech.app.domain.usecase.RejectServiceRequestUseCase
import com.goldtech.app.domain.usecase.SubmitServiceRequestUseCase
import com.goldtech.app.domain.usecase.UpdateServiceStatusUseCase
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
import javax.inject.Inject

data class ServicesUiState(
    val loading: Boolean = true,
    val categories: List<ServiceCategory> = emptyList(),
    val requests: List<ServiceRequest> = emptyList(),
    val user: User? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ServicesViewModel @Inject constructor(
    serviceRepository: ServiceRepository,
    authRepository: AuthRepository
) : ViewModel() {
    val state: StateFlow<ServicesUiState> = combine(
        serviceRepository.observeServiceCategories(),
        authRepository.session.flatMapLatest { s ->
            if (s.user != null) serviceRepository.observeUserRequests(s.user.id) else flowOf(emptyList())
        },
        authRepository.session.map { it.user }
    ) { categories, requests, user ->
        ServicesUiState(loading = false, categories = categories, requests = requests, user = user)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ServicesUiState())
}

data class ServiceFormState(
    val categories: List<ServiceCategory> = emptyList(),
    val selectedCategoryId: String = "",
    val equipmentType: String = "",
    val brand: String = "",
    val model: String = "",
    val description: String = "",
    val images: List<String> = emptyList(),
    val addressText: String = "",
    val preferredDate: Long? = null,
    val preferredTime: String = "",
    val submitting: Boolean = false,
    val error: String? = null,
    val createdRequestId: String? = null
)

@HiltViewModel
class ServiceRequestFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val serviceRepository: ServiceRepository,
    private val addressRepository: AddressRepository,
    private val authRepository: AuthRepository,
    private val submitServiceRequestUseCase: SubmitServiceRequestUseCase,
    private val imageUploader: ImageUploader
) : ViewModel() {
    private val _state = MutableStateFlow(ServiceFormState())
    val state: StateFlow<ServiceFormState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val session = authRepository.session.filter { it.initialized }.first()
            val defaultAddress = session.user?.let { addressRepository.getDefault(it.id)?.fullText }.orEmpty()
            val preCategory = savedStateHandle.get<String>("categoryId").orEmpty()
            val categories = runCatching { serviceRepository.observeServiceCategories().first() }.getOrDefault(emptyList())
            _state.update {
                it.copy(
                    categories = categories,
                    selectedCategoryId = preCategory.ifBlank { categories.firstOrNull()?.id.orEmpty() },
                    addressText = defaultAddress
                )
            }
        }
    }

    fun selectCategory(id: String) = _state.update { it.copy(selectedCategoryId = id, error = null) }
    fun setEquipmentType(v: String) = _state.update { it.copy(equipmentType = v, error = null) }
    fun setBrand(v: String) = _state.update { it.copy(brand = v, error = null) }
    fun setModel(v: String) = _state.update { it.copy(model = v, error = null) }
    fun setDescription(v: String) = _state.update { it.copy(description = v, error = null) }
    fun setAddress(v: String) = _state.update { it.copy(addressText = v, error = null) }
    fun setDate(v: Long?) = _state.update { it.copy(preferredDate = v, error = null) }
    fun setTime(v: String) = _state.update { it.copy(preferredTime = v, error = null) }
    fun addImage(uri: String) = _state.update {
        if (it.images.size >= 4) it.copy(error = "حداکثر ۴ تصویر می‌توانید اضافه کنید.") else it.copy(images = it.images + uri, error = null)
    }
    fun removeImage(uri: String) = _state.update { it.copy(images = it.images - uri) }
    fun clearError() = _state.update { it.copy(error = null) }

    fun submit() {
        val s = _state.value
        if (s.submitting) return
        _state.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            val user = authRepository.session.first().user
            if (user == null) {
                _state.update { it.copy(submitting = false, error = "برای ثبت درخواست ابتدا وارد حساب شوید.") }
                return@launch
            }
            val uploaded = imageUploader.uploadAll(s.images, "services")
            val category = s.categories.firstOrNull { it.id == s.selectedCategoryId }
            submitServiceRequestUseCase(
                user = user, serviceCategoryId = s.selectedCategoryId, equipmentType = s.equipmentType,
                brand = s.brand, model = s.model, problemDescription = s.description, images = uploaded,
                addressText = s.addressText, preferredDate = s.preferredDate ?: 0L,
                preferredTime = s.preferredTime, basePrice = category?.basePrice ?: 0L
            ).onSuccess { id ->
                _state.update { it.copy(submitting = false, createdRequestId = id) }
            }.onFailure { e ->
                _state.update { it.copy(submitting = false, error = e.message ?: "ثبت درخواست ناموفق بود.") }
            }
        }
    }

    fun consumeCreated() = _state.update { it.copy(createdRequestId = null) }
}

data class ServiceDetailUiState(
    val loading: Boolean = true,
    val request: ServiceRequest? = null,
    val user: User? = null,
    val technicianProfile: TechnicianProfile? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ServiceDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    serviceRepository: ServiceRepository,
    authRepository: AuthRepository,
    technicianRepository: TechnicianRepository,
    private val acceptServiceRequestUseCase: AcceptServiceRequestUseCase,
    private val updateServiceStatusUseCase: UpdateServiceStatusUseCase,
    private val cancelServiceRequestUseCase: CancelServiceRequestUseCase,
    private val rejectServiceRequestUseCase: RejectServiceRequestUseCase
) : ViewModel() {
    val requestId: String = savedStateHandle.get<String>("requestId").orEmpty()
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val userFlow = authRepository.session.map { it.user }
    private val profileFlow = authRepository.session.flatMapLatest { s ->
        if (s.user?.role?.name == "TECHNICIAN") technicianRepository.observeProfile(s.user.id) else flowOf(null)
    }

    val state: StateFlow<ServiceDetailUiState> = combine(
        serviceRepository.observeRequest(requestId),
        userFlow,
        profileFlow
    ) { request, user, profile ->
        ServiceDetailUiState(loading = false, request = request, user = user, technicianProfile = profile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ServiceDetailUiState())

    fun clearMessage() { _message.value = null }

    fun accept() {
        val request = state.value.request ?: return
        val user = state.value.user ?: return
        viewModelScope.launch {
            acceptServiceRequestUseCase(request, user)
                .onSuccess { _message.value = "درخواست با موفقیت پذیرفته شد." }
                .onFailure { _message.value = it.message ?: "پذیرش درخواست ناموفق بود." }
        }
    }

    fun updateStatus(target: ServiceStatus) {
        val request = state.value.request ?: return
        val user = state.value.user ?: return
        viewModelScope.launch {
            updateServiceStatusUseCase(request, target, user)
                .onSuccess { _message.value = if (target == ServiceStatus.COMPLETED) "کار با موفقیت تکمیل شد." else "وضعیت درخواست به‌روزرسانی شد." }
                .onFailure { _message.value = it.message ?: "به‌روزرسانی وضعیت ناموفق بود." }
        }
    }

    fun cancel() {
        val request = state.value.request ?: return
        val user = state.value.user ?: return
        viewModelScope.launch {
            cancelServiceRequestUseCase(request, user)
                .onSuccess { _message.value = "درخواست لغو شد." }
                .onFailure { _message.value = it.message ?: "لغو درخواست ناموفق بود." }
        }
    }

    fun reject(reason: String) {
        val request = state.value.request ?: return
        val user = state.value.user ?: return
        viewModelScope.launch {
            rejectServiceRequestUseCase(request, user, reason)
                .onSuccess { _message.value = "درخواست رد شد." }
                .onFailure { _message.value = it.message ?: "رد درخواست ناموفق بود." }
        }
    }
}
