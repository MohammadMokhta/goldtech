package com.goldtech.app.domain.usecase

import com.goldtech.app.domain.model.Listing
import com.goldtech.app.domain.model.ListingStatus
import com.goldtech.app.domain.model.Order
import com.goldtech.app.domain.model.OrderItem
import com.goldtech.app.domain.model.OrderStatus
import com.goldtech.app.domain.model.ServiceRequest
import com.goldtech.app.domain.model.ServiceStatus
import com.goldtech.app.domain.model.TechnicianProfile
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.domain.model.VerificationStatus
import com.goldtech.app.core.utils.AppConstants
import com.goldtech.app.core.utils.Validators
import java.util.UUID

/**
 * Pure business rules for role access, service workflow, pricing and technician verification.
 * Keeping these functions pure makes them easy to unit-test and reuse on both client and server.
 */
object AccessPolicy {
    fun isAdmin(user: User?): Boolean = user?.role == UserRole.ADMIN

    fun canManageCatalog(user: User?): Boolean = isAdmin(user)

    fun canRequestService(user: User?): Boolean =
        user != null && user.role in setOf(UserRole.CUSTOMER, UserRole.TECHNICIAN, UserRole.ADMIN)

    fun canPublishListing(user: User?): Boolean =
        user != null && user.role in setOf(UserRole.CUSTOMER, UserRole.TECHNICIAN, UserRole.ADMIN)

    fun canAcceptJobs(user: User?, profile: TechnicianProfile?): Boolean =
        user?.role == UserRole.TECHNICIAN && profile?.verificationStatus == VerificationStatus.APPROVED

    fun canModerateListing(user: User?): Boolean = isAdmin(user)

    fun canEditListing(user: User?, listing: Listing): Boolean =
        user != null && (isAdmin(user) || listing.sellerId == user.id) && listing.status != ListingStatus.SOLD

    fun canDeleteListing(user: User?, listing: Listing): Boolean =
        user != null && (isAdmin(user) || listing.sellerId == user.id)

    fun canViewAdminDashboard(user: User?): Boolean = isAdmin(user)
}

object ServiceWorkflow {
    fun canTechnicianTransition(current: ServiceStatus, target: ServiceStatus): Boolean =
        (current == ServiceStatus.ACCEPTED && target == ServiceStatus.IN_PROGRESS) ||
            (current == ServiceStatus.IN_PROGRESS && target == ServiceStatus.COMPLETED)

    fun canCustomerCancel(status: ServiceStatus): Boolean =
        status == ServiceStatus.PENDING || status == ServiceStatus.ACCEPTED

    fun canAdminReject(status: ServiceStatus): Boolean = status == ServiceStatus.PENDING

    fun canTechnicianAccept(status: ServiceStatus, technicianId: String?): Boolean =
        status == ServiceStatus.PENDING && technicianId == null

    fun isTerminal(status: ServiceStatus): Boolean =
        status in setOf(ServiceStatus.COMPLETED, ServiceStatus.REJECTED, ServiceStatus.CANCELLED)
}

object OrderWorkflow {
    private val adminTransitions = mapOf(
        OrderStatus.PAID to setOf(OrderStatus.PROCESSING, OrderStatus.CANCELLED),
        OrderStatus.PROCESSING to setOf(OrderStatus.SHIPPED, OrderStatus.CANCELLED),
        OrderStatus.SHIPPED to setOf(OrderStatus.DELIVERED),
        OrderStatus.PAYMENT_FAILED to emptySet(),
        OrderStatus.DELIVERED to emptySet(),
        OrderStatus.CANCELLED to emptySet()
    )

    fun canAdminTransition(from: OrderStatus, to: OrderStatus): Boolean =
        adminTransitions[from]?.contains(to) == true
}

object OrderPricing {
    fun subtotal(items: List<OrderItem>): Long = items.sumOf { it.lineTotal }

    fun shipping(subtotal: Long): Long = when {
        subtotal <= 0L -> 0L
        subtotal >= AppConstants.FREE_SHIPPING_THRESHOLD -> 0L
        else -> AppConstants.SHIPPING_COST
    }

    fun total(items: List<OrderItem>): Long {
        val sub = subtotal(items)
        return sub + shipping(sub)
    }
}

object ListingRules {
    fun validate(listing: Listing): String? = when {
        listing.title.trim().length < 5 -> "عنوان آگهی باید حداقل ۵ کاراکتر باشد."
        listing.brand.isBlank() || listing.model.isBlank() -> "برند و مدل دستگاه را وارد کنید."
        listing.description.trim().length < 20 -> "توضیحات باید حداقل ۲۰ کاراکتر باشد."
        listing.priceToman <= 0 -> "قیمت را به تومان و بزرگ‌تر از صفر وارد کنید."
        listing.year !in 1980..2030 -> "سال ساخت را درست وارد کنید."
        listing.city.isBlank() -> "شهر را وارد کنید."
        else -> null
    }

    fun editableStatuses(): Set<ListingStatus> = setOf(ListingStatus.PENDING, ListingStatus.REJECTED, ListingStatus.APPROVED)

    fun statusAfterOwnerEdit(): ListingStatus = ListingStatus.PENDING
}

object TechnicianRules {
    const val MIN_EXPERIENCE = 0
    const val MAX_EXPERIENCE = 60
    const val MAX_DOCUMENTS = 4
    const val REQUIRED_DOCUMENT_TYPES = 2

    fun validate(
        specialty: String,
        experienceYears: Int,
        city: String,
        nationalId: String,
        licenseNumber: String,
        documentCount: Int,
        bio: String
    ): String? = when {
        specialty.trim().length < 3 -> "تخصص را وارد کنید."
        experienceYears !in MIN_EXPERIENCE..MAX_EXPERIENCE -> "سابقه کار را درست وارد کنید."
        city.trim().length < 2 -> "شهر فعالیت را وارد کنید."
        !Regex("^\\d{10}$").matches(nationalId) -> "کد ملی باید ۱۰ رقم باشد."
        licenseNumber.trim().length < 4 -> "شماره پروانه یا گواهی مهارت را وارد کنید."
        bio.trim().length < 20 -> "توضیح درباره تخصص و سوابق باید حداقل ۲۰ کاراکتر باشد."
        documentCount < REQUIRED_DOCUMENT_TYPES -> "حداقل دو مدرک (کارت ملی و گواهی مهارت) بارگذاری کنید."
        documentCount > MAX_DOCUMENTS -> "حداکثر چهار مدرک قابل بارگذاری است."
        else -> null
    }
}

object Ids {
    fun newId(prefix: String = ""): String =
        if (prefix.isBlank()) UUID.randomUUID().toString() else "${prefix}_${UUID.randomUUID().toString().take(8)}"
}
