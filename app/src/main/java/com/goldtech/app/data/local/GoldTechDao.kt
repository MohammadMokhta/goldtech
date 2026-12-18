package com.goldtech.app.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.goldtech.app.data.local.entity.AddressEntity
import com.goldtech.app.data.local.entity.AuditLogEntity
import com.goldtech.app.data.local.entity.CartItemEntity
import com.goldtech.app.data.local.entity.CategoryEntity
import com.goldtech.app.data.local.entity.FavoriteEntity
import com.goldtech.app.data.local.entity.ListingEntity
import com.goldtech.app.data.local.entity.NotificationEntity
import com.goldtech.app.data.local.entity.OrderEntity
import com.goldtech.app.data.local.entity.PaymentEntity
import com.goldtech.app.data.local.entity.ProductEntity
import com.goldtech.app.data.local.entity.RecentlyViewedEntity
import com.goldtech.app.data.local.entity.ReviewEntity
import com.goldtech.app.data.local.entity.ServiceAssignmentEntity
import com.goldtech.app.data.local.entity.ServiceCategoryEntity
import com.goldtech.app.data.local.entity.ServiceRequestEntity
import com.goldtech.app.data.local.entity.TechnicianDocumentEntity
import com.goldtech.app.data.local.entity.TechnicianProfileEntity
import com.goldtech.app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

data class CartRow(
    @Embedded val product: ProductEntity,
    val cartQuantity: Int
)

data class ProductWithQuantityRow(
    @Embedded val product: ProductEntity,
    val cartQuantity: Int
)

@Dao
interface GoldTechDao {

    // ---------- Users ----------
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUser(id: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun observeUsers(): Flow<List<UserEntity>>

    @Query("UPDATE users SET fullName = :fullName, email = :email WHERE id = :userId")
    suspend fun updateUserProfile(userId: String, fullName: String, email: String)

    @Query("UPDATE users SET role = :role WHERE id = :userId")
    suspend fun updateUserRole(userId: String, role: String)

    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Query("SELECT COUNT(*) FROM users WHERE role = :role")
    suspend fun countUsersByRole(role: String): Int

    @Query("SELECT * FROM users WHERE role = :role")
    suspend fun getUsersByRole(role: String): List<UserEntity>

    // ---------- Technicians ----------
    @Upsert
    suspend fun upsertTechnicianProfile(profile: TechnicianProfileEntity)

    @Query("SELECT * FROM technician_profiles WHERE userId = :userId LIMIT 1")
    fun observeTechnicianProfile(userId: String): Flow<TechnicianProfileEntity?>

    @Query("SELECT * FROM technician_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getTechnicianProfile(userId: String): TechnicianProfileEntity?

    @Query("SELECT * FROM technician_profiles WHERE verificationStatus = 'PENDING' ORDER BY submittedAt ASC")
    fun observePendingTechnicians(): Flow<List<TechnicianProfileEntity>>

    @Query("SELECT * FROM technician_profiles ORDER BY submittedAt DESC")
    fun observeAllTechnicians(): Flow<List<TechnicianProfileEntity>>

    @Query("SELECT COUNT(*) FROM technician_profiles WHERE verificationStatus = 'PENDING'")
    suspend fun countPendingTechnicians(): Int

    @Query("UPDATE technician_profiles SET verificationStatus = :status, rejectionReason = :reason, reviewedAt = :reviewedAt WHERE userId = :userId")
    suspend fun reviewTechnician(userId: String, status: String, reason: String?, reviewedAt: Long)

    @Query("UPDATE technician_profiles SET completedJobs = completedJobs + 1 WHERE userId = :userId")
    suspend fun incrementTechnicianCompletedJobs(userId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTechnicianDocument(document: TechnicianDocumentEntity)

    @Query("DELETE FROM technician_documents WHERE technicianId = :technicianId")
    suspend fun deleteTechnicianDocuments(technicianId: String)

    @Query("SELECT * FROM technician_documents WHERE technicianId = :technicianId ORDER BY uploadedAt ASC")
    fun observeTechnicianDocuments(technicianId: String): Flow<List<TechnicianDocumentEntity>>

    @Query("UPDATE technician_documents SET status = :status WHERE technicianId = :technicianId")
    suspend fun updateTechnicianDocumentsStatus(technicianId: String, status: String)

    @Query("SELECT userId FROM technician_profiles WHERE verificationStatus = 'APPROVED'")
    suspend fun getApprovedTechnicianIds(): List<String>

    // ---------- Catalog ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Query("SELECT * FROM categories WHERE isActive = 1 ORDER BY sortOrder ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM products WHERE isActive = 1 AND categoryId = :categoryId ORDER BY id ASC")
    fun observeProductsByCategory(categoryId: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY salesCount DESC, createdAt DESC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    fun observeProduct(productId: String): Flow<ProductEntity?>

    @Query("SELECT * FROM products WHERE id = :productId LIMIT 1")
    suspend fun getProduct(productId: String): ProductEntity?

    @Query("UPDATE products SET stock = stock - :quantity, salesCount = salesCount + :quantity WHERE id = :productId AND stock >= :quantity AND isActive = 1")
    suspend fun tryDecrementStock(productId: String, quantity: Int): Int

    @Query("UPDATE products SET stock = :stock WHERE id = :productId")
    suspend fun setProductStock(productId: String, stock: Int)

    @Query("UPDATE products SET isActive = :active WHERE id = :productId")
    suspend fun setProductActive(productId: String, active: Boolean)

    @Query("UPDATE products SET rating = :rating, reviewCount = :reviewCount WHERE id = :productId")
    suspend fun updateProductReviewSummary(productId: String, rating: Double, reviewCount: Int)

    @Query("SELECT COUNT(*) FROM products")
    suspend fun countProducts(): Int

    @Query("SELECT COUNT(*) FROM products WHERE stock <= 2")
    suspend fun countLowStockProducts(): Int

    // ---------- Favorites ----------
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND productId = :productId")
    suspend fun deleteFavorite(userId: String, productId: String)

    @Query("SELECT productId FROM favorites WHERE userId = :userId")
    fun observeFavoriteIds(userId: String): Flow<List<String>>

    @Query("SELECT p.* FROM products p INNER JOIN favorites f ON p.id = f.productId WHERE f.userId = :userId AND p.isActive = 1 ORDER BY f.createdAt DESC")
    fun observeFavoriteProducts(userId: String): Flow<List<ProductEntity>>

    // ---------- Recently viewed ----------
    @Upsert
    suspend fun upsertRecentlyViewed(item: RecentlyViewedEntity)

    @Query("SELECT p.* FROM products p INNER JOIN recently_viewed r ON p.id = r.productId WHERE r.userKey = :userKey AND p.isActive = 1 ORDER BY r.viewedAt DESC LIMIT 10")
    fun observeRecentlyViewed(userKey: String): Flow<List<ProductEntity>>

    // ---------- Cart ----------
    @Query("SELECT p.*, c.quantity AS cartQuantity FROM cart_items c INNER JOIN products p ON p.id = c.productId WHERE c.userId = :userId ORDER BY c.addedAt DESC")
    fun observeCart(userId: String): Flow<List<CartRow>>

    @Query("SELECT p.*, c.quantity AS cartQuantity FROM cart_items c INNER JOIN products p ON p.id = c.productId WHERE c.userId = :userId AND c.productId = :productId LIMIT 1")
    suspend fun getCartRow(userId: String, productId: String): ProductWithQuantityRow?

    @Upsert
    suspend fun upsertCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE userId = :userId AND productId = :productId")
    suspend fun deleteCartItem(userId: String, productId: String)

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    suspend fun clearCart(userId: String)

    // ---------- Reviews ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    @Query("SELECT * FROM reviews WHERE productId = :productId ORDER BY createdAt DESC")
    fun observeReviews(productId: String): Flow<List<ReviewEntity>>

    @Query("SELECT * FROM reviews WHERE productId = :productId")
    suspend fun getReviews(productId: String): List<ReviewEntity>

    // ---------- Orders & payments ----------
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertOrder(order: OrderEntity)

    @Query("UPDATE orders SET status = :status, updatedAt = :now WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: String, now: Long)

    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeUserOrders(userId: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    fun observeOrder(orderId: String): Flow<OrderEntity?>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrder(orderId: String): OrderEntity?

    @Query("SELECT * FROM orders WHERE idempotencyKey = :idempotencyKey LIMIT 1")
    suspend fun getOrderByIdempotencyKey(idempotencyKey: String): OrderEntity?

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun countOrders(): Int

    @Query("SELECT COUNT(*) FROM orders WHERE status NOT IN ('PAYMENT_FAILED', 'CANCELLED')")
    suspend fun countPaidOrders(): Int

    @Query("SELECT COALESCE(SUM(total), 0) FROM orders WHERE status NOT IN ('PAYMENT_FAILED', 'CANCELLED')")
    suspend fun sumRevenue(): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPayment(payment: PaymentEntity)

    @Query("SELECT * FROM payments WHERE idempotencyKey = :idempotencyKey LIMIT 1")
    suspend fun getPaymentByIdempotencyKey(idempotencyKey: String): PaymentEntity?

    @Query("SELECT * FROM payments WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeUserPayments(userId: String): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments ORDER BY createdAt DESC")
    fun observeAllPayments(): Flow<List<PaymentEntity>>

    // ---------- Services ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceCategories(categories: List<ServiceCategoryEntity>)

    @Query("SELECT * FROM service_categories WHERE isActive = 1")
    fun observeServiceCategories(): Flow<List<ServiceCategoryEntity>>

    @Query("SELECT name FROM service_categories WHERE id = :categoryId LIMIT 1")
    suspend fun getServiceCategoryName(categoryId: String): String?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertServiceRequest(request: ServiceRequestEntity)

    @Query("SELECT * FROM service_requests WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeUserRequests(userId: String): Flow<List<ServiceRequestEntity>>

    @Query("SELECT * FROM service_requests ORDER BY createdAt DESC")
    fun observeAllRequests(): Flow<List<ServiceRequestEntity>>

    @Query("SELECT * FROM service_requests WHERE id = :requestId LIMIT 1")
    fun observeRequest(requestId: String): Flow<ServiceRequestEntity?>

    @Query("SELECT * FROM service_requests WHERE id = :requestId LIMIT 1")
    suspend fun getServiceRequest(requestId: String): ServiceRequestEntity?

    @Query("SELECT * FROM service_requests WHERE status = 'PENDING' AND technicianId IS NULL ORDER BY createdAt ASC")
    fun observeAvailableJobs(): Flow<List<ServiceRequestEntity>>

    @Query("SELECT * FROM service_requests WHERE technicianId = :technicianId ORDER BY updatedAt DESC")
    fun observeTechnicianJobs(technicianId: String): Flow<List<ServiceRequestEntity>>

    @Query("UPDATE service_requests SET status = 'ACCEPTED', technicianId = :technicianId, technicianName = :technicianName, updatedAt = :now WHERE id = :requestId AND status = 'PENDING' AND technicianId IS NULL")
    suspend fun tryAcceptRequest(requestId: String, technicianId: String, technicianName: String, now: Long): Int

    @Query("UPDATE service_requests SET status = :newStatus, updatedAt = :now WHERE id = :requestId AND technicianId = :technicianId AND status = :expectedStatus")
    suspend fun updateTechnicianStatus(requestId: String, technicianId: String, expectedStatus: String, newStatus: String, now: Long): Int

    @Query("UPDATE service_requests SET status = 'CANCELLED', updatedAt = :now WHERE id = :requestId AND status IN ('PENDING', 'ACCEPTED')")
    suspend fun cancelRequest(requestId: String, now: Long): Int

    @Query("UPDATE service_requests SET status = 'REJECTED', rejectionReason = :reason, updatedAt = :now WHERE id = :requestId AND status = 'PENDING'")
    suspend fun rejectRequest(requestId: String, reason: String, now: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAssignment(assignment: ServiceAssignmentEntity)

    @Query("DELETE FROM service_assignments WHERE requestId = :requestId")
    suspend fun deleteAssignmentForRequest(requestId: String)

    @Query("SELECT * FROM service_assignments WHERE requestId = :requestId LIMIT 1")
    suspend fun getAssignmentForRequest(requestId: String): ServiceAssignmentEntity?

    @Query("UPDATE service_assignments SET completedAt = :completedAt WHERE requestId = :requestId")
    suspend fun completeAssignment(requestId: String, completedAt: Long)

    @Query("SELECT COUNT(*) FROM service_requests")
    suspend fun countServiceRequests(): Int

    @Query("SELECT COUNT(*) FROM service_requests WHERE status = :status")
    suspend fun countServiceRequestsByStatus(status: String): Int

    // ---------- Listings ----------
    @Upsert
    suspend fun upsertListing(listing: ListingEntity)

    @Query("DELETE FROM listings WHERE id = :listingId")
    suspend fun deleteListing(listingId: String)

    @Query("SELECT * FROM listings WHERE status = 'APPROVED' ORDER BY createdAt DESC")
    fun observeApprovedListings(): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings ORDER BY createdAt DESC")
    fun observeAllListings(): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE sellerId = :userId ORDER BY createdAt DESC")
    fun observeUserListings(userId: String): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE id = :listingId LIMIT 1")
    fun observeListing(listingId: String): Flow<ListingEntity?>

    @Query("SELECT * FROM listings WHERE id = :listingId LIMIT 1")
    suspend fun getListing(listingId: String): ListingEntity?

    @Query("UPDATE listings SET viewsCount = viewsCount + 1 WHERE id = :listingId")
    suspend fun incrementListingViews(listingId: String)

    @Query("UPDATE listings SET status = :status, rejectionReason = :reason, updatedAt = :now WHERE id = :listingId")
    suspend fun reviewListing(listingId: String, status: String, reason: String?, now: Long)

    @Query("UPDATE listings SET status = :status, updatedAt = :now WHERE id = :listingId")
    suspend fun updateListingStatus(listingId: String, status: String, now: Long)

    @Query("SELECT COUNT(*) FROM listings")
    suspend fun countListings(): Int

    @Query("SELECT COUNT(*) FROM listings WHERE status = :status")
    suspend fun countListingsByStatus(status: String): Int

    // ---------- Addresses ----------
    @Query("SELECT * FROM addresses WHERE userId = :userId ORDER BY isDefault DESC, title ASC")
    fun observeAddresses(userId: String): Flow<List<AddressEntity>>

    @Query("SELECT * FROM addresses WHERE userId = :userId AND isDefault = 1 LIMIT 1")
    suspend fun getDefaultAddress(userId: String): AddressEntity?

    @Query("SELECT * FROM addresses WHERE id = :addressId LIMIT 1")
    suspend fun getAddress(addressId: String): AddressEntity?

    @Query("SELECT * FROM addresses WHERE userId = :userId LIMIT 1")
    suspend fun getFirstAddress(userId: String): AddressEntity?

    @Upsert
    suspend fun upsertAddress(address: AddressEntity)

    @Query("DELETE FROM addresses WHERE id = :addressId AND userId = :userId")
    suspend fun deleteAddress(addressId: String, userId: String)

    @Query("UPDATE addresses SET isDefault = 0 WHERE userId = :userId")
    suspend fun clearDefaultAddresses(userId: String)

    @Query("UPDATE addresses SET isDefault = 1 WHERE id = :addressId AND userId = :userId")
    suspend fun markAddressDefault(addressId: String, userId: String)

    // ---------- Notifications ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeNotifications(userId: String): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND isRead = 0")
    fun observeUnreadNotificationCount(userId: String): Flow<Int>

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :notificationId")
    suspend fun markNotificationRead(notificationId: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllNotificationsRead(userId: String)

    // ---------- Audit ----------
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)

    @Query("SELECT * FROM audit_logs ORDER BY createdAt DESC LIMIT 100")
    fun observeAuditLogs(): Flow<List<AuditLogEntity>>
}
