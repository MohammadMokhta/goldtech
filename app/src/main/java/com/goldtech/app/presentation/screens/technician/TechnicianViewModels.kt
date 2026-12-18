package com.goldtech.app.presentation.screens.technician

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldtech.app.domain.model.ServiceRequest
import com.goldtech.app.domain.model.ServiceStatus
import com.goldtech.app.domain.model.TechnicianDocument
import com.goldtech.app.domain.model.TechnicianProfile
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.domain.repository.ServiceRepository
import com.goldtech.app.domain.repository.TechnicianRepository
import com.goldtech.app.domain.usecase.AcceptServiceRequestUseCase
import com.goldtech.app.domain.usecase.SubmitTechnicianVerificationUseCase
import com.goldtech.app.domain.usecase.UpdateServiceStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DocDraft(val title: String, val uri: String)

data class TechnicianApplyState(
    val loaded: Boolean = false,
    val specialty: String = "",
    val experienceYears: String = "",
    val bio: String = "",
    val city: String = "",
    val nationalId: String = "",
    val licenseNumber: String = "",
    val documents: List<DocDraft> = emptyList(),
    val submitting: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TechnicianApplyViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val technicianRepository: TechnicianRepository,
    private val submitVerificationUseCase: SubmitTechnicianVerificationUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(TechnicianApplyState())
    val state: StateFlow<TechnicianApplyState> = _state.asStateFlow()

    val user: StateFlow<User?> = authRepository.session.map { it.user }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val profile: StateFlow<TechnicianProfile?> = authRepository.session.flatMapLatest { s ->
        if (s.user != null) technicianRepository.observeProfile(s.user.id) else flowOf(null)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val storedDocuments: StateFlow<List<TechnicianDocument>> = authRepository.session.flatMapLatest { s ->
        if (s.user != null) technicianRepository.observeDocuments(s.user.id) else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            val currentUser = authRepository.session.filter { it.initialized }.first().user
            if (currentUser == null) {
                _state.update { it.copy(loaded = true) }
                return@launch
            }
            val existing = technicianRepository.observeProfile(currentUser.id).first()
            val existingDocs = if (existing?.verificationStatus?.name == "REJECTED") {
                technicianRepository.observeDocuments(currentUser.id).first().map { DocDraft(it.title, it.fileUri) }
            } else emptyList()
            _state.value = TechnicianApplyState(
                loaded = true,
                specialty = existing?.specialty.orEmpty(),
                experienceYears = existing?.experienceYears?.toString().orEmpty(),
                bio = existing?.bio.orEmpty(),
                city = existing?.city.orEmpty(),
                nationalId = existing?.nationalId.orEmpty(),
                licenseNumber = existing?.licenseNumber.orEmpty(),
                documents = existingDocs
            )
        }
    }

    fun setSpecialty(v: String) = _state.update { it.copy(specialty = v, error = null) }
    fun setExperience(v: String) = _state.update { it.copy(experienceYears = v.filter { ch -> ch.isDigit() }.take(2), error = null) }
    fun setBio(v: String) = _state.update { it.copy(bio = v, error = null) }
    fun setCity(v: String) = _state.update { it.copy(city = v, error = null) }
    fun setNationalId(v: String) = _state.update { it.copy(nationalId = v.take(10), error = null) }
    fun setLicense(v: String) = _state.update { it.copy(licenseNumber = v, error = null) }
    fun clearError() = _state.update { it.copy(error = null) }
    fun consumeSuccess() = _state.update { it.copy(success = false) }

    fun addDocument(uri: String, title: String? = null) = _state.update {
        if (it.documents.size >= 4) {
            it.copy(error = "حداکثر ۴ مدرک می‌توانید بارگذاری کنید.")
        } else {
            val defaultTitle = when (it.documents.size) {
                0 -> "کارت ملی"
                1 -> "گواهی مهارت فنی"
                else -> "مدرک تکمیلی ${com.goldtech.app.core.utils.formatNumber(it.documents.size + 1)}"
            }
            it.copy(documents = it.documents + DocDraft(title ?: defaultTitle, uri), error = null)
        }
    }

    fun removeDocument(index: Int) = _state.update {
        if (index in it.documents.indices) it.copy(documents = it.documents.filterIndexed { i, _ -> i != index }) else it
    }

    fun submit() {
        val s = _state.value
        if (s.submitting) return
        _state.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            val currentUser = authRepository.session.first().user
            if (currentUser == null) {
                _state.update { it.copy(submitting = false, error = "برای ارسال مدارک ابتدا وارد حساب شوید.") }
                return@launch
            }
            submitVerificationUseCase(
                user = currentUser, specialty = s.specialty,
                experienceYears = s.experienceYears.toIntOrNull() ?: 0, bio = s.bio, city = s.city,
                nationalId = s.nationalId, licenseNumber = s.licenseNumber,
                documents = s.documents.map { it.title to it.uri }
            ).onSuccess {
                // Keep the in-memory session role in sync with the database after submitting documents.
                runCatching { authRepository.setRole(currentUser.id, UserRole.TECHNICIAN) }
                _state.update { it.copy(submitting = false, success = true) }
            }.onFailure { e ->
                _state.update { it.copy(submitting = false, error = e.message ?: "ارسال مدارک ناموفق بود.") }
            }
        }
    }
}

data class TechnicianDashboardUiState(
    val loading: Boolean = true,
    val user: User? = null,
    val profile: TechnicianProfile? = null,
    val availableJobs: List<ServiceRequest> = emptyList(),
    val myJobs: List<ServiceRequest> = emptyList(),
    val historyJobs: List<ServiceRequest> = emptyList(),
    val busyJobId: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TechnicianDashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    serviceRepository: ServiceRepository,
    technicianRepository: TechnicianRepository,
    private val acceptServiceRequestUseCase: AcceptServiceRequestUseCase,
    private val updateServiceStatusUseCase: UpdateServiceStatusUseCase
) : ViewModel() {
    private val busyJobId = MutableStateFlow<String?>(null)
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val userFlow = authRepository.session.map { it.user }
    private val profileFlow = authRepository.session.flatMapLatest { s ->
        if (s.user != null) technicianRepository.observeProfile(s.user.id) else flowOf(null)
    }
    private val allMyJobsFlow = authRepository.session.flatMapLatest { s ->
        if (s.user?.role?.name == "TECHNICIAN") serviceRepository.observeTechnicianJobs(s.user.id) else flowOf(emptyList())
    }

    val state: StateFlow<TechnicianDashboardUiState> = kotlinx.coroutines.flow.combine(
        userFlow, profileFlow, serviceRepository.observeAvailableJobs(), allMyJobsFlow, busyJobId
    ) { user, profile, available, myJobs, busy ->
        val active = myJobs.filter { it.status == ServiceStatus.ACCEPTED || it.status == ServiceStatus.IN_PROGRESS }
        val history = myJobs.filter { it.status == ServiceStatus.COMPLETED || it.status == ServiceStatus.CANCELLED || it.status == ServiceStatus.REJECTED }
        TechnicianDashboardUiState(
            loading = false, user = user, profile = profile, availableJobs = available,
            myJobs = active, historyJobs = history, busyJobId = busy
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TechnicianDashboardUiState())

    fun clearMessage() { _message.value = null }

    fun accept(request: ServiceRequest) {
        val user = state.value.user ?: return
        busyJobId.value = request.id
        viewModelScope.launch {
            acceptServiceRequestUseCase(request, user)
                .onSuccess { _message.value = "درخواست پذیرفته شد و به کارهای شما اضافه شد." }
                .onFailure { _message.value = it.message ?: "پذیرش درخواست ناموفق بود." }
            busyJobId.value = null
        }
    }

    fun updateStatus(request: ServiceRequest, target: ServiceStatus) {
        val user = state.value.user ?: return
        busyJobId.value = request.id
        viewModelScope.launch {
            updateServiceStatusUseCase(request, target, user)
                .onSuccess { _message.value = if (target == ServiceStatus.COMPLETED) "کار تکمیل شد." else "وضعیت کار به «در حال انجام» تغییر کرد." }
                .onFailure { _message.value = it.message ?: "به‌روزرسانی وضعیت ناموفق بود." }
            busyJobId.value = null
        }
    }
}
