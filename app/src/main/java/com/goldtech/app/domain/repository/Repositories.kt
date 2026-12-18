package com.goldtech.app.domain.repository

import com.goldtech.app.domain.model.Address
import com.goldtech.app.domain.model.AuditLog
import com.goldtech.app.domain.model.AuthSession
import com.goldtech.app.domain.model.CartItem
import com.goldtech.app.domain.model.Category
import com.goldtech.app.domain.model.DashboardStats
import com.goldtech.app.domain.model.Listing
import com.goldtech.app.domain.model.NotificationItem
import com.goldtech.app.domain.model.Order
import com.goldtech.app.domain.model.OrderStatus
import com.goldtech.app.domain.model.Payment
import com.goldtech.app.domain.model.Product
import com.goldtech.app.domain.model.Review
import com.goldtech.app.domain.model.ServiceCategory
import com.goldtech.app.domain.model.ServiceRequest
import com.goldtech.app.domain.model.TechnicianDocument
import com.goldtech.app.domain.model.TechnicianProfile
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val session: Flow<AuthSession>
    suspend fun initialize()
    suspend fun login(phone: String, password: String): Result<User>
    suspend fun requestRegistrationOtp(fullName: String, phone: String, password: String): Result<String>
    suspend fun verifyRegistrationOtp(phone: String, code: String): Result<User>
    suspend fun continueAsGuest()
    suspend fun logout()
    suspend fun updateProfile(userId: String, fullName: String, email: String): Result<Unit>
    suspend fun getUser(userId: String): User?
    suspend fun setRole(userId: String, role: UserRole)
}

interface ProductRepository {
    fun observeCategories(): Flow<List<Category>>
    fun observeProducts(): Flow<List<Product>>
    fun observeProduct(productId: String): Flow<Product?>
    fun observeReviews(productId: String): Flow<List<Review>>
    fun observeFavoriteProducts(userId: String): Flow<List<Product>>
    fun observeFavoriteIds(userId: String): Flow<Set<String>>
    fun observeRecentlyViewed(userKey: String): Flow<List<Product>>
    suspend fun toggleFavorite(userId: String, productId: String)
    suspend fun addRecentlyViewed(userKey: String, productId: String)
    suspend fun addReview(productId: String, userId: String, userName: String, rating: Int, comment: String): Result<Unit>
    suspend fun saveProduct(product: Product): Result<Unit>
    suspend fun adjustStock(productId: String, delta: Int): Result<Unit>
    suspend fun setProductActive(productId: String, active: Boolean): Result<Unit>
}

interface CartRepository {
    fun observeCart(userId: String): Flow<List<CartItem>>
    suspend fun addToCart(userId: String, productId: String, quantity: Int = 1): Result<Unit>
    suspend fun updateQuantity(userId: String, productId: String, quantity: Int): Result<Unit>
    suspend fun removeFromCart(userId: String, productId: String): Result<Unit>
    suspend fun clearCart(userId: String): Result<Unit>
}

interface OrderRepository {
    fun observeUserOrders(userId: String): Flow<List<Order>>
    fun observeAllOrders(): Flow<List<Order>>
    fun observeOrder(orderId: String): Flow<Order?>
    fun observeUserPayments(userId: String): Flow<List<Payment>>
    fun observeAllPayments(): Flow<List<Payment>>
    suspend fun placeOrder(
        userId: String,
        items: List<CartItem>,
        address: Address,
        simulateSuccess: Boolean,
        idempotencyKey: String
    ): Result<Order>
    suspend fun updateOrderStatus(orderId: String, from: OrderStatus, to: OrderStatus, actorName: String): Result<Unit>
}

interface ServiceRepository {
    fun observeServiceCategories(): Flow<List<ServiceCategory>>
    fun observeUserRequests(userId: String): Flow<List<ServiceRequest>>
    fun observeAllRequests(): Flow<List<ServiceRequest>>
    fun observeRequest(requestId: String): Flow<ServiceRequest?>
    fun observeAvailableJobs(): Flow<List<ServiceRequest>>
    fun observeTechnicianJobs(technicianId: String): Flow<List<ServiceRequest>>
    suspend fun submitRequest(request: ServiceRequest): Result<String>
    suspend fun cancelRequest(requestId: String, userId: String): Result<Unit>
    suspend fun rejectRequest(requestId: String, reason: String, actorName: String): Result<Unit>
    suspend fun acceptRequest(requestId: String, technicianId: String, technicianName: String): Result<Unit>
    suspend fun updateRequestStatus(requestId: String, technicianId: String, newStatus: com.goldtech.app.domain.model.ServiceStatus): Result<Unit>
}

interface TechnicianRepository {
    fun observeProfile(userId: String): Flow<TechnicianProfile?>
    fun observeDocuments(userId: String): Flow<List<TechnicianDocument>>
    fun observePendingTechnicians(): Flow<List<TechnicianProfile>>
    fun observeAllTechnicians(): Flow<List<TechnicianProfile>>
    suspend fun submitVerification(
        userId: String,
        fullName: String,
        phone: String,
        specialty: String,
        experienceYears: Int,
        bio: String,
        city: String,
        nationalId: String,
        licenseNumber: String,
        documents: List<Pair<String, String>>
    ): Result<Unit>
    suspend fun reviewTechnician(technicianId: String, approve: Boolean, reason: String, adminName: String): Result<Unit>
    suspend fun technicianName(userId: String): String?
}

interface MarketplaceRepository {
    fun observeApprovedListings(): Flow<List<Listing>>
    fun observeAllListings(): Flow<List<Listing>>
    fun observeUserListings(userId: String): Flow<List<Listing>>
    fun observeListing(listingId: String): Flow<Listing?>
    suspend fun saveListing(listing: Listing, isEdit: Boolean): Result<String>
    suspend fun deleteListing(listingId: String, actorId: String): Result<Unit>
    suspend fun incrementViews(listingId: String)
    suspend fun reviewListing(listingId: String, approve: Boolean, reason: String, adminName: String): Result<Unit>
    suspend fun updateListingStatus(listingId: String, status: com.goldtech.app.domain.model.ListingStatus): Result<Unit>
}

interface AddressRepository {
    fun observeAddresses(userId: String): Flow<List<Address>>
    suspend fun saveAddress(address: Address): Result<Unit>
    suspend fun deleteAddress(addressId: String, userId: String): Result<Unit>
    suspend fun setDefault(addressId: String, userId: String): Result<Unit>
    suspend fun getDefault(userId: String): Address?
}

interface NotificationRepository {
    fun observeNotifications(userId: String): Flow<List<NotificationItem>>
    fun observeUnreadCount(userId: String): Flow<Int>
    suspend fun markRead(notificationId: String)
    suspend fun markAllRead(userId: String)
}

interface AdminRepository {
    fun observeUsers(): Flow<List<User>>
    fun observeAuditLogs(): Flow<List<AuditLog>>
    suspend fun getDashboardStats(): DashboardStats
    suspend fun setUserRole(userId: String, role: UserRole, actorName: String): Result<Unit>
}

interface PaymentGateway {
    val name: String
    suspend fun charge(amount: Long, idempotencyKey: String, simulateSuccess: Boolean): PaymentGatewayResult
}

data class PaymentGatewayResult(
    val success: Boolean,
    val referenceId: String,
    val failureReason: String? = null
)

interface RemoteBackend {
    val isConfigured: Boolean
    suspend fun signOut()
    suspend fun uploadImage(bucket: String, path: String, bytes: ByteArray): Result<String>
    suspend fun ping(): Boolean
}
