package com.goldtech.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.goldtech.app.domain.model.Address
import com.goldtech.app.domain.model.OrderItem

@Entity(tableName = "users", indices = [Index(value = ["phone"], unique = true)])
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val phone: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val role: String,
    val avatarUrl: String,
    val isActive: Boolean,
    val createdAt: Long
)

@Entity(tableName = "technician_profiles")
data class TechnicianProfileEntity(
    @PrimaryKey val userId: String,
    val fullName: String,
    val phone: String,
    val specialty: String,
    val experienceYears: Int,
    val bio: String,
    val city: String,
    val nationalId: String,
    val licenseNumber: String,
    val verificationStatus: String,
    val rejectionReason: String?,
    val rating: Double,
    val completedJobs: Int,
    val submittedAt: Long,
    val reviewedAt: Long?
)

@Entity(tableName = "technician_documents", indices = [Index(value = ["technicianId"])])
data class TechnicianDocumentEntity(
    @PrimaryKey val id: String,
    val technicianId: String,
    val title: String,
    val documentType: String,
    val fileUri: String,
    val status: String,
    val uploadedAt: Long
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val slug: String,
    val icon: String,
    val sortOrder: Int,
    val isActive: Boolean
)

@Entity(tableName = "products", indices = [Index(value = ["categoryId"]), Index(value = ["isFeatured"])])
data class ProductEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val categoryName: String,
    val name: String,
    val brand: String,
    val model: String,
    val description: String,
    val specifications: Map<String, String>,
    val priceToman: Long,
    val stock: Int,
    val images: List<String>,
    val rating: Double,
    val reviewCount: Int,
    val isFeatured: Boolean,
    val isActive: Boolean,
    val salesCount: Int,
    val createdAt: Long
)

@Entity(tableName = "favorites", primaryKeys = ["userId", "productId"])
data class FavoriteEntity(
    val userId: String,
    val productId: String,
    val createdAt: Long
)

@Entity(tableName = "recently_viewed", primaryKeys = ["userKey", "productId"])
data class RecentlyViewedEntity(
    val userKey: String,
    val productId: String,
    val viewedAt: Long
)

@Entity(tableName = "cart_items", primaryKeys = ["userId", "productId"])
data class CartItemEntity(
    val userId: String,
    val productId: String,
    val quantity: Int,
    val addedAt: Long
)

@Entity(tableName = "orders", indices = [Index(value = ["userId"]), Index(value = ["idempotencyKey"], unique = true)])
data class OrderEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val items: List<OrderItem>,
    val address: Address?,
    val subtotal: Long,
    val shipping: Long,
    val total: Long,
    val status: String,
    val paymentStatus: String,
    val trackingCode: String,
    val idempotencyKey: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "payments", indices = [Index(value = ["orderId"]), Index(value = ["userId"]), Index(value = ["idempotencyKey"], unique = true)])
data class PaymentEntity(
    @PrimaryKey val id: String,
    val orderId: String,
    val userId: String,
    val amount: Long,
    val status: String,
    val gateway: String,
    val referenceId: String,
    val idempotencyKey: String,
    val failureReason: String?,
    val createdAt: Long
)

@Entity(tableName = "service_categories")
data class ServiceCategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val slug: String,
    val icon: String,
    val description: String,
    val basePrice: Long,
    val isActive: Boolean
)

@Entity(tableName = "service_requests", indices = [Index(value = ["userId"]), Index(value = ["technicianId"]), Index(value = ["status"])])
data class ServiceRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val serviceCategoryId: String,
    val serviceCategoryName: String,
    val equipmentType: String,
    val brand: String,
    val model: String,
    val problemDescription: String,
    val images: List<String>,
    val addressText: String,
    val preferredDate: Long,
    val preferredTime: String,
    val status: String,
    val technicianId: String?,
    val technicianName: String?,
    val priceEstimate: Long,
    val rejectionReason: String?,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "service_assignments", indices = [Index(value = ["requestId"], unique = true), Index(value = ["technicianId"])])
data class ServiceAssignmentEntity(
    @PrimaryKey val id: String,
    val requestId: String,
    val technicianId: String,
    val assignedAt: Long,
    val completedAt: Long?
)

@Entity(tableName = "listings", indices = [Index(value = ["sellerId"]), Index(value = ["status"])])
data class ListingEntity(
    @PrimaryKey val id: String,
    val sellerId: String,
    val sellerName: String,
    val sellerPhone: String,
    val title: String,
    val category: String,
    val brand: String,
    val model: String,
    val year: Int,
    val condition: String,
    val description: String,
    val priceToman: Long,
    val city: String,
    val images: List<String>,
    val status: String,
    val rejectionReason: String?,
    val viewsCount: Int,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "addresses", indices = [Index(value = ["userId"])])
data class AddressEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val recipientName: String,
    val phone: String,
    val province: String,
    val city: String,
    val street: String,
    val postalCode: String,
    val isDefault: Boolean
)

@Entity(tableName = "reviews", indices = [Index(value = ["productId"])])
data class ReviewEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val userId: String,
    val userName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long
)

@Entity(tableName = "notifications", indices = [Index(value = ["userId"])])
data class NotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val body: String,
    val type: String,
    val isRead: Boolean,
    val relatedId: String?,
    val createdAt: Long
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val actorId: String,
    val actorName: String,
    val action: String,
    val entityType: String,
    val entityId: String,
    val metadata: String,
    val createdAt: Long
)
