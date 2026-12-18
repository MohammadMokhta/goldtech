package com.goldtech.app.domain

import com.goldtech.app.domain.model.Address
import com.goldtech.app.domain.model.AuthSession
import com.goldtech.app.domain.model.CartItem
import com.goldtech.app.domain.model.Listing
import com.goldtech.app.domain.model.ListingStatus
import com.goldtech.app.domain.model.Order
import com.goldtech.app.domain.model.OrderItem
import com.goldtech.app.domain.model.OrderStatus
import com.goldtech.app.domain.model.Payment
import com.goldtech.app.domain.model.PaymentStatus
import com.goldtech.app.domain.model.ServiceCategory
import com.goldtech.app.domain.model.ServiceRequest
import com.goldtech.app.domain.model.ServiceStatus
import com.goldtech.app.domain.model.TechnicianDocument
import com.goldtech.app.domain.model.TechnicianProfile
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.domain.model.VerificationStatus
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.domain.repository.MarketplaceRepository
import com.goldtech.app.domain.repository.OrderRepository
import com.goldtech.app.domain.repository.ServiceRepository
import com.goldtech.app.domain.repository.TechnicianRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

object Samples {
    fun user(
        id: String = "u1",
        role: UserRole = UserRole.CUSTOMER,
        name: String = "سارا محمدی",
        phone: String = "09120000002"
    ) = User(id = id, fullName = name, phone = phone, role = role, createdAt = 1_760_000_000_000L)

    fun profile(
        userId: String = "u1",
        status: VerificationStatus = VerificationStatus.APPROVED
    ) = TechnicianProfile(
        userId = userId, fullName = "مهدی کریمی", phone = "09120000003",
        specialty = "تعمیر کمپرسور", experienceYears = 8,
        bio = "۸ سال سابقه تعمیر کمپرسورهای صنعتی و نصب خطوط هوای فشرده",
        city = "تهران", nationalId = "0012345678", licenseNumber = "TH-4521",
        verificationStatus = status, rating = 4.8, completedJobs = 12,
        submittedAt = 1_760_000_000_000L
    )

    fun request(
        id: String = "srv_1",
        userId: String = "u1",
        status: ServiceStatus = ServiceStatus.PENDING,
        technicianId: String? = null
    ) = ServiceRequest(
        id = id, userId = userId, serviceCategoryId = "svc_repair", serviceCategoryName = "تعمیر",
        equipmentType = "کمپرسور اسکرو", brand = "Atlas Copco", model = "GA 7.5",
        problemDescription = "کمپرسور روشن می‌شود اما فشار لازم را تولید نمی‌کند و نشتی هوا وجود دارد.",
        addressText = "تهران، خیابان ولیعصر، کارگاه شماره ۱۲",
        preferredDate = 1_760_000_000_000L, preferredTime = "۹ تا ۱۲", status = status,
        technicianId = technicianId,
        technicianName = if (technicianId != null) "مهدی کریمی" else null,
        priceEstimate = 1_500_000L, createdAt = 1_760_000_000_000L, updatedAt = 1_760_000_000_000L
    )

    fun listing(
        id: String = "lst_1",
        sellerId: String = "u1",
        status: ListingStatus = ListingStatus.PENDING
    ) = Listing(
        id = id, sellerId = sellerId, sellerName = "سارا محمدی", sellerPhone = "09120000002",
        title = "کمپرسور اسکرو دست دوم", category = "کمپرسور", brand = "Atlas Copco",
        model = "GA 7.5", year = 2019, condition = "در حد نو",
        description = "یک توضیح کامل و کافی درباره وضعیت دستگاه برای آگهی",
        priceToman = 180_000_000L, city = "تهران", images = listOf("file:///a.jpg"),
        status = status, createdAt = 1_760_000_000_000L, updatedAt = 1_760_000_000_000L
    )

    fun order(id: String = "ord_1", status: OrderStatus = OrderStatus.PAID) = Order(
        id = id, userId = "u1",
        items = listOf(OrderItem("prod_1", "کمپرسور", "img", 10_000_000L, 1)),
        address = null, subtotal = 10_000_000L, shipping = 350_000L, total = 10_350_000L,
        status = status, paymentStatus = PaymentStatus.SUCCESS, trackingCode = "GT-123456",
        idempotencyKey = "idem-1", createdAt = 1_760_000_000_000L, updatedAt = 1_760_000_000_000L
    )

    fun address() = Address(
        id = "addr_1", userId = "u1", title = "کارگاه", recipientName = "سارا محمدی",
        phone = "09120000002", province = "تهران", city = "تهران", street = "خیابان ولیعصر، پلاک ۱۲"
    )
}

class FakeAuthRepository : AuthRepository {
    private val sessionFlow = MutableStateFlow(AuthSession(initialized = true))
    override val session: Flow<AuthSession> = sessionFlow
    var loginCalls = 0
    var lastLoginPhone: String? = null
    var loginResult: Result<User> = Result.failure(IllegalStateException("not configured"))
    var otpRequests = 0
    var lastOtpName: String? = null
    var lastOtpPhone: String? = null
    var otpResult: Result<String> = Result.success("123456")
    var verifyCalls = 0
    var lastVerifyPhone: String? = null
    var lastVerifyCode: String? = null
    var verifyResult: Result<User> = Result.failure(IllegalStateException("not configured"))
    var updateCalls = 0
    var lastUpdate: Triple<String, String, String>? = null

    override suspend fun initialize() {}
    override suspend fun login(phone: String, password: String): Result<User> {
        loginCalls++; lastLoginPhone = phone; return loginResult
    }

    override suspend fun requestRegistrationOtp(fullName: String, phone: String, password: String): Result<String> {
        otpRequests++; lastOtpName = fullName; lastOtpPhone = phone; return otpResult
    }

    override suspend fun verifyRegistrationOtp(phone: String, code: String): Result<User> {
        verifyCalls++; lastVerifyPhone = phone; lastVerifyCode = code; return verifyResult
    }

    override suspend fun continueAsGuest() {}
    override suspend fun logout() {}
    override suspend fun updateProfile(userId: String, fullName: String, email: String): Result<Unit> {
        updateCalls++; lastUpdate = Triple(userId, fullName, email); return Result.success(Unit)
    }

    override suspend fun getUser(userId: String): User? = null
    override suspend fun setRole(userId: String, role: UserRole) {}
}

class FakeTechnicianRepository(
    var profile: TechnicianProfile? = null
) : TechnicianRepository {
    var submitCalls = 0
    var lastDocs: List<Pair<String, String>>? = null
    var lastNationalId: String? = null
    var reviewCalls = 0
    var lastReview: Triple<String, Boolean, String>? = null

    override fun observeProfile(userId: String): Flow<TechnicianProfile?> = flowOf(profile)
    override fun observeDocuments(userId: String): Flow<List<TechnicianDocument>> = flowOf(emptyList())
    override fun observePendingTechnicians(): Flow<List<TechnicianProfile>> = flowOf(emptyList())
    override fun observeAllTechnicians(): Flow<List<TechnicianProfile>> = flowOf(emptyList())

    override suspend fun submitVerification(
        userId: String, fullName: String, phone: String, specialty: String, experienceYears: Int,
        bio: String, city: String, nationalId: String, licenseNumber: String, documents: List<Pair<String, String>>
    ): Result<Unit> {
        submitCalls++; lastDocs = documents; lastNationalId = nationalId; return Result.success(Unit)
    }

    override suspend fun reviewTechnician(technicianId: String, approve: Boolean, reason: String, adminName: String): Result<Unit> {
        reviewCalls++; lastReview = Triple(technicianId, approve, reason); return Result.success(Unit)
    }

    override suspend fun technicianName(userId: String): String? = profile?.fullName
}

class FakeServiceRepository : ServiceRepository {
    var acceptedBy: String? = null
    var acceptCalls = 0
    var submitCalls = 0
    var lastSubmitted: ServiceRequest? = null
    var updateCalls = 0
    var cancelCalls = 0
    var rejectCalls = 0
    var lastRejectReason: String? = null

    override fun observeServiceCategories(): Flow<List<ServiceCategory>> = flowOf(emptyList())
    override fun observeUserRequests(userId: String): Flow<List<ServiceRequest>> = flowOf(emptyList())
    override fun observeAllRequests(): Flow<List<ServiceRequest>> = flowOf(emptyList())
    override fun observeRequest(requestId: String): Flow<ServiceRequest?> = flowOf(null)
    override fun observeAvailableJobs(): Flow<List<ServiceRequest>> = flowOf(emptyList())
    override fun observeTechnicianJobs(technicianId: String): Flow<List<ServiceRequest>> = flowOf(emptyList())

    override suspend fun submitRequest(request: ServiceRequest): Result<String> {
        submitCalls++; lastSubmitted = request; return Result.success("srv_new")
    }

    override suspend fun cancelRequest(requestId: String, userId: String): Result<Unit> {
        cancelCalls++; return Result.success(Unit)
    }

    override suspend fun rejectRequest(requestId: String, reason: String, actorName: String): Result<Unit> {
        rejectCalls++; lastRejectReason = reason; return Result.success(Unit)
    }

    override suspend fun acceptRequest(requestId: String, technicianId: String, technicianName: String): Result<Unit> {
        acceptCalls++
        return if (acceptedBy == null) {
            acceptedBy = technicianId
            Result.success(Unit)
        } else {
            Result.failure(IllegalStateException("already accepted"))
        }
    }

    override suspend fun updateRequestStatus(requestId: String, technicianId: String, newStatus: ServiceStatus): Result<Unit> {
        updateCalls++; return Result.success(Unit)
    }
}

class FakeMarketplaceRepository : MarketplaceRepository {
    val listingsFlow = MutableStateFlow<List<Listing>>(emptyList())
    var saved: Listing? = null
    var savedIsEdit: Boolean? = null
    var deleteCalls = 0
    var reviewCalls = 0
    var lastReview: Triple<String, Boolean, String>? = null
    var statusUpdates = 0

    override fun observeApprovedListings(): Flow<List<Listing>> = listingsFlow
    override fun observeAllListings(): Flow<List<Listing>> = listingsFlow
    override fun observeUserListings(userId: String): Flow<List<Listing>> = listingsFlow
    override fun observeListing(listingId: String): Flow<Listing?> =
        listingsFlow.map { list -> list.firstOrNull { it.id == listingId } }

    override suspend fun saveListing(listing: Listing, isEdit: Boolean): Result<String> {
        saved = listing; savedIsEdit = isEdit; return Result.success(listing.id)
    }

    override suspend fun deleteListing(listingId: String, actorId: String): Result<Unit> {
        deleteCalls++; return Result.success(Unit)
    }

    override suspend fun incrementViews(listingId: String) {}
    override suspend fun reviewListing(listingId: String, approve: Boolean, reason: String, adminName: String): Result<Unit> {
        reviewCalls++; lastReview = Triple(listingId, approve, reason); return Result.success(Unit)
    }

    override suspend fun updateListingStatus(listingId: String, status: ListingStatus): Result<Unit> {
        statusUpdates++; return Result.success(Unit)
    }
}

class FakeOrderRepository : OrderRepository {
    var placeCalls = 0
    var lastUser: String? = null
    var lastItems: List<CartItem>? = null
    var lastAddress: Address? = null
    var lastSimulate: Boolean? = null
    var lastKey: String? = null
    var updateStatusCalls = 0
    var lastTransition: Triple<String, OrderStatus, OrderStatus>? = null
    var placeResult: Result<Order>? = null

    override fun observeUserOrders(userId: String): Flow<List<Order>> = flowOf(emptyList())
    override fun observeAllOrders(): Flow<List<Order>> = flowOf(emptyList())
    override fun observeOrder(orderId: String): Flow<Order?> = flowOf(null)
    override fun observeUserPayments(userId: String): Flow<List<Payment>> = flowOf(emptyList())
    override fun observeAllPayments(): Flow<List<Payment>> = flowOf(emptyList())

    override suspend fun placeOrder(
        userId: String, items: List<CartItem>, address: Address, simulateSuccess: Boolean, idempotencyKey: String
    ): Result<Order> {
        placeCalls++; lastUser = userId; lastItems = items; lastAddress = address
        lastSimulate = simulateSuccess; lastKey = idempotencyKey
        return placeResult ?: Result.success(
            Samples.order(status = if (simulateSuccess) OrderStatus.PAID else OrderStatus.PAYMENT_FAILED)
        )
    }

    override suspend fun updateOrderStatus(orderId: String, from: OrderStatus, to: OrderStatus, actorName: String): Result<Unit> {
        updateStatusCalls++; lastTransition = Triple(orderId, from, to); return Result.success(Unit)
    }
}
