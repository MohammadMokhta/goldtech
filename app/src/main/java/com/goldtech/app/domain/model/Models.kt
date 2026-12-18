package com.goldtech.app.domain.model

import kotlinx.serialization.Serializable

enum class UserRole(val title: String) {
    GUEST("مهمان"),
    CUSTOMER("مشتری"),
    TECHNICIAN("تکنسین"),
    ADMIN("مدیر سیستم")
}

enum class OrderStatus(val title: String) {
    PAYMENT_FAILED("پرداخت ناموفق"),
    PAID("پرداخت شده"),
    PROCESSING("در حال پردازش"),
    SHIPPED("ارسال شده"),
    DELIVERED("تحویل شده"),
    CANCELLED("لغو شده")
}

enum class PaymentStatus(val title: String) {
    PENDING("در انتظار"),
    SUCCESS("موفق"),
    FAILED("ناموفق")
}

enum class ServiceStatus(val title: String) {
    PENDING("در انتظار تکنسین"),
    ACCEPTED("پذیرفته شده"),
    IN_PROGRESS("در حال انجام"),
    COMPLETED("تکمیل شده"),
    REJECTED("رد شده"),
    CANCELLED("لغو شده")
}

enum class VerificationStatus(val title: String) {
    NOT_SUBMITTED("ثبت نشده"),
    PENDING("در انتظار تأیید"),
    APPROVED("تأیید شده"),
    REJECTED("رد شده")
}

enum class ListingStatus(val title: String) {
    PENDING("در انتظار تأیید"),
    APPROVED("منتشر شده"),
    REJECTED("رد شده"),
    SOLD("فروخته شده"),
    ARCHIVED("بایگانی")
}

enum class NotificationType(val title: String) {
    ORDER("سفارش"),
    SERVICE("درخواست خدمات"),
    SERVICE_STATUS("وضعیت خدمات"),
    LISTING("آگهی"),
    PAYMENT("پرداخت"),
    TECHNICIAN("تأیید تکنسین"),
    SYSTEM("سیستم")
}

data class User(
    val id: String,
    val fullName: String,
    val phone: String,
    val email: String = "",
    val role: UserRole = UserRole.CUSTOMER,
    val avatarUrl: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = 0L
)

data class AuthSession(
    val user: User? = null,
    val isGuest: Boolean = false,
    val initialized: Boolean = false
)

data class Category(
    val id: String,
    val name: String,
    val slug: String = "",
    val icon: String = "category",
    val sortOrder: Int = 0,
    val isActive: Boolean = true
)

data class Product(
    val id: String,
    val categoryId: String,
    val categoryName: String = "",
    val name: String,
    val brand: String,
    val model: String,
    val description: String,
    val specifications: Map<String, String> = emptyMap(),
    val priceToman: Long,
    val stock: Int,
    val images: List<String> = emptyList(),
    val rating: Double = 4.5,
    val reviewCount: Int = 0,
    val isFeatured: Boolean = false,
    val isActive: Boolean = true,
    val salesCount: Int = 0,
    val createdAt: Long = 0L
) {
    val inStock: Boolean get() = stock > 0
    val mainImage: String get() = images.firstOrNull().orEmpty()
}

data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val lineTotal: Long get() = product.priceToman * quantity
}

@Serializable
data class Address(
    val id: String,
    val userId: String,
    val title: String,
    val recipientName: String,
    val phone: String,
    val province: String,
    val city: String,
    val street: String,
    val postalCode: String = "",
    val isDefault: Boolean = false
) {
    val fullText: String
        get() = listOf(province, city, street).filter { it.isNotBlank() }.joinToString("، ")
}

@Serializable
data class OrderItem(
    val productId: String,
    val name: String,
    val image: String,
    val unitPrice: Long,
    val quantity: Int
) {
    val lineTotal: Long get() = unitPrice * quantity
}

data class Order(
    val id: String,
    val userId: String,
    val items: List<OrderItem>,
    val address: Address?,
    val subtotal: Long,
    val shipping: Long,
    val total: Long,
    val status: OrderStatus,
    val paymentStatus: PaymentStatus,
    val trackingCode: String,
    val idempotencyKey: String,
    val createdAt: Long,
    val updatedAt: Long
)

data class Payment(
    val id: String,
    val orderId: String,
    val userId: String,
    val amount: Long,
    val status: PaymentStatus,
    val gateway: String = "mock",
    val referenceId: String,
    val idempotencyKey: String,
    val failureReason: String? = null,
    val createdAt: Long
)

data class ServiceCategory(
    val id: String,
    val name: String,
    val slug: String = "",
    val icon: String = "build",
    val description: String,
    val basePrice: Long = 0L,
    val isActive: Boolean = true
)

data class ServiceRequest(
    val id: String,
    val userId: String,
    val serviceCategoryId: String,
    val serviceCategoryName: String = "",
    val equipmentType: String,
    val brand: String,
    val model: String,
    val problemDescription: String,
    val images: List<String> = emptyList(),
    val addressText: String,
    val preferredDate: Long,
    val preferredTime: String,
    val status: ServiceStatus = ServiceStatus.PENDING,
    val technicianId: String? = null,
    val technicianName: String? = null,
    val priceEstimate: Long = 0L,
    val rejectionReason: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

data class ServiceAssignment(
    val id: String,
    val requestId: String,
    val technicianId: String,
    val assignedAt: Long,
    val completedAt: Long? = null
)

data class TechnicianProfile(
    val userId: String,
    val fullName: String = "",
    val phone: String = "",
    val specialty: String,
    val experienceYears: Int,
    val bio: String,
    val city: String,
    val nationalId: String,
    val licenseNumber: String,
    val verificationStatus: VerificationStatus = VerificationStatus.NOT_SUBMITTED,
    val rejectionReason: String? = null,
    val rating: Double = 0.0,
    val completedJobs: Int = 0,
    val submittedAt: Long = 0L,
    val reviewedAt: Long? = null
)

data class TechnicianDocument(
    val id: String,
    val technicianId: String,
    val title: String,
    val documentType: String,
    val fileUri: String,
    val status: VerificationStatus = VerificationStatus.PENDING,
    val uploadedAt: Long
)

data class Listing(
    val id: String,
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
    val images: List<String> = emptyList(),
    val status: ListingStatus = ListingStatus.PENDING,
    val rejectionReason: String? = null,
    val viewsCount: Int = 0,
    val createdAt: Long,
    val updatedAt: Long
) {
    val mainImage: String get() = images.firstOrNull().orEmpty()
}

data class Review(
    val id: String,
    val productId: String,
    val userId: String,
    val userName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long
)

data class NotificationItem(
    val id: String,
    val userId: String,
    val title: String,
    val body: String,
    val type: NotificationType,
    val isRead: Boolean = false,
    val relatedId: String? = null,
    val createdAt: Long
)

data class AuditLog(
    val id: String,
    val actorId: String,
    val actorName: String,
    val action: String,
    val entityType: String,
    val entityId: String,
    val metadata: String = "",
    val createdAt: Long
)

data class DashboardStats(
    val totalUsers: Int = 0,
    val totalCustomers: Int = 0,
    val totalTechnicians: Int = 0,
    val pendingTechnicians: Int = 0,
    val totalProducts: Int = 0,
    val lowStockProducts: Int = 0,
    val totalOrders: Int = 0,
    val paidOrders: Int = 0,
    val totalRevenue: Long = 0L,
    val totalServiceRequests: Int = 0,
    val pendingServiceRequests: Int = 0,
    val activeServiceRequests: Int = 0,
    val completedServiceRequests: Int = 0,
    val totalListings: Int = 0,
    val pendingListings: Int = 0,
    val approvedListings: Int = 0,
    val unreadNotifications: Int = 0
)
