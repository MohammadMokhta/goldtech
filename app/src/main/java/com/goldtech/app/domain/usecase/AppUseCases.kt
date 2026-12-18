package com.goldtech.app.domain.usecase

import com.goldtech.app.domain.model.Address
import com.goldtech.app.domain.model.CartItem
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
import com.goldtech.app.core.utils.toEnglishDigits
import com.goldtech.app.domain.repository.AddressRepository
import com.goldtech.app.domain.repository.CartRepository
import com.goldtech.app.domain.repository.MarketplaceRepository
import com.goldtech.app.domain.repository.OrderRepository
import com.goldtech.app.domain.repository.ProductRepository
import com.goldtech.app.domain.repository.ServiceRepository
import com.goldtech.app.domain.repository.TechnicianRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AddToCartUseCase @Inject constructor(
    private val cartRepository: CartRepository,
    private val productRepository: ProductRepository
) {
    suspend operator fun invoke(userId: String, productId: String, quantity: Int = 1): Result<Unit> {
        if (quantity <= 0) return Result.failure(IllegalArgumentException("تعداد باید حداقل ۱ باشد."))
        val product = productRepository.observeProduct(productId).first()
            ?: return Result.failure(IllegalStateException("محصول پیدا نشد."))
        if (!product.isActive) return Result.failure(IllegalStateException("این محصول در حال حاضر فعال نیست."))
        if (product.stock < quantity) return Result.failure(IllegalStateException("موجودی کافی نیست."))
        return cartRepository.addToCart(userId, productId, quantity)
    }
}

class PlaceOrderUseCase @Inject constructor(private val orderRepository: OrderRepository) {
    suspend operator fun invoke(
        userId: String,
        items: List<CartItem>,
        address: Address,
        simulateSuccess: Boolean,
        idempotencyKey: String
    ): Result<Order> {
        if (items.isEmpty()) return Result.failure(IllegalStateException("سبد خرید خالی است."))
        if (address.recipientName.isBlank() || address.phone.isBlank() || address.city.isBlank() || address.street.isBlank()) {
            return Result.failure(IllegalArgumentException("نشانی انتخاب‌شده کامل نیست."))
        }
        if (idempotencyKey.isBlank()) return Result.failure(IllegalArgumentException("شناسه پرداخت معتبر نیست."))
        return orderRepository.placeOrder(userId, items, address, simulateSuccess, idempotencyKey)
    }
}

class UpdateOrderStatusUseCase @Inject constructor(
    private val orderRepository: OrderRepository
) {
    suspend operator fun invoke(order: Order, target: OrderStatus, actor: User): Result<Unit> {
        if (actor.role != UserRole.ADMIN) return Result.failure(SecurityException("فقط مدیر می‌تواند وضعیت سفارش را تغییر دهد."))
        if (!OrderWorkflow.canAdminTransition(order.status, target)) {
            return Result.failure(IllegalStateException("تغییر وضعیت از «${order.status.title}» به «${target.title}» مجاز نیست."))
        }
        return orderRepository.updateOrderStatus(order.id, order.status, target, actor.fullName)
    }
}

class SubmitServiceRequestUseCase @Inject constructor(
    private val serviceRepository: ServiceRepository
) {
    suspend operator fun invoke(
        user: User,
        serviceCategoryId: String,
        equipmentType: String,
        brand: String,
        model: String,
        problemDescription: String,
        images: List<String>,
        addressText: String,
        preferredDate: Long,
        preferredTime: String,
        basePrice: Long
    ): Result<String> {
        if (!AccessPolicy.canRequestService(user)) {
            return Result.failure(SecurityException("برای ثبت درخواست خدمات باید وارد حساب شوید."))
        }
        if (serviceCategoryId.isBlank()) return Result.failure(IllegalArgumentException("نوع خدمت را انتخاب کنید."))
        if (equipmentType.isBlank() || brand.isBlank() || model.isBlank()) {
            return Result.failure(IllegalArgumentException("نوع دستگاه، برند و مدل را کامل وارد کنید."))
        }
        if (problemDescription.trim().length < 10) {
            return Result.failure(IllegalArgumentException("توضیح مشکل باید حداقل ۱۰ کاراکتر باشد."))
        }
        if (addressText.trim().length < 10) return Result.failure(IllegalArgumentException("نشانی را کامل وارد کنید."))
        if (preferredDate <= 0L) return Result.failure(IllegalArgumentException("تاریخ مراجعه را انتخاب کنید."))
        if (preferredTime.isBlank()) return Result.failure(IllegalArgumentException("بازه ساعت مراجعه را انتخاب کنید."))
        val now = System.currentTimeMillis()
        val request = ServiceRequest(
            id = "srv_${System.currentTimeMillis()}_${(1000..9999).random()}",
            userId = user.id,
            serviceCategoryId = serviceCategoryId,
            equipmentType = equipmentType.trim(),
            brand = brand.trim(),
            model = model.trim(),
            problemDescription = problemDescription.trim(),
            images = images.take(com.goldtech.app.core.utils.AppConstants.MAX_SERVICE_IMAGES),
            addressText = addressText.trim(),
            preferredDate = preferredDate,
            preferredTime = preferredTime,
            status = ServiceStatus.PENDING,
            priceEstimate = basePrice,
            createdAt = now,
            updatedAt = now
        )
        return serviceRepository.submitRequest(request)
    }
}

class AcceptServiceRequestUseCase @Inject constructor(
    private val serviceRepository: ServiceRepository,
    private val technicianRepository: TechnicianRepository
) {
    suspend operator fun invoke(request: ServiceRequest, technician: User): Result<Unit> {
        val profile = technicianRepository.observeProfile(technician.id).first()
        if (!AccessPolicy.canAcceptJobs(technician, profile)) {
            return Result.failure(SecurityException("حساب تکنسینی شما هنوز تأیید نشده است."))
        }
        if (!ServiceWorkflow.canTechnicianAccept(request.status, request.technicianId)) {
            return Result.failure(IllegalStateException("این درخواست قبلاً پذیرفته شده یا قابل قبول نیست."))
        }
        if (request.userId == technician.id) {
            return Result.failure(IllegalStateException("نمی‌توانید درخواست خودتان را بپذیرید."))
        }
        return serviceRepository.acceptRequest(request.id, technician.id, technician.fullName)
    }
}

class UpdateServiceStatusUseCase @Inject constructor(
    private val serviceRepository: ServiceRepository
) {
    suspend operator fun invoke(request: ServiceRequest, target: ServiceStatus, technician: User): Result<Unit> {
        if (technician.role != UserRole.TECHNICIAN || request.technicianId != technician.id) {
            return Result.failure(SecurityException("فقط تکنسین مسئول این درخواست می‌تواند وضعیت را تغییر دهد."))
        }
        if (!ServiceWorkflow.canTechnicianTransition(request.status, target)) {
            return Result.failure(IllegalStateException("تغییر وضعیت از «${request.status.title}» به «${target.title}» مجاز نیست."))
        }
        return serviceRepository.updateRequestStatus(request.id, technician.id, target)
    }
}

class CancelServiceRequestUseCase @Inject constructor(
    private val serviceRepository: ServiceRepository
) {
    suspend operator fun invoke(request: ServiceRequest, user: User): Result<Unit> {
        if (request.userId != user.id && user.role != UserRole.ADMIN) {
            return Result.failure(SecurityException("فقط ثبت‌کننده درخواست می‌تواند آن را لغو کند."))
        }
        if (!ServiceWorkflow.canCustomerCancel(request.status)) {
            return Result.failure(IllegalStateException("این درخواست در وضعیت فعلی قابل لغو نیست."))
        }
        return serviceRepository.cancelRequest(request.id, user.id)
    }
}

class RejectServiceRequestUseCase @Inject constructor(
    private val serviceRepository: ServiceRepository
) {
    suspend operator fun invoke(request: ServiceRequest, user: User, reason: String): Result<Unit> {
        if (!AccessPolicy.isAdmin(user)) return Result.failure(SecurityException("فقط مدیر می‌تواند درخواست را رد کند."))
        if (!ServiceWorkflow.canAdminReject(request.status)) {
            return Result.failure(IllegalStateException("فقط درخواست‌های در انتظار قابل رد هستند."))
        }
        if (reason.trim().length < 3) return Result.failure(IllegalArgumentException("دلیل رد درخواست را وارد کنید."))
        return serviceRepository.rejectRequest(request.id, reason.trim(), user.fullName)
    }
}

class SaveListingUseCase @Inject constructor(
    private val marketplaceRepository: MarketplaceRepository
) {
    suspend operator fun invoke(listing: Listing, user: User, isEdit: Boolean): Result<String> {
        if (!AccessPolicy.canPublishListing(user)) {
            return Result.failure(SecurityException("برای ثبت آگهی باید وارد حساب شوید."))
        }
        ListingRules.validate(listing)?.let { return Result.failure(IllegalArgumentException(it)) }
        if (isEdit) {
            val existing = marketplaceRepository.observeListing(listing.id).first()
                ?: return Result.failure(IllegalStateException("آگهی پیدا نشد."))
            if (!AccessPolicy.canEditListing(user, existing)) {
                return Result.failure(SecurityException("شما اجازه ویرایش این آگهی را ندارید."))
            }
            if (existing.status == ListingStatus.ARCHIVED) {
                return Result.failure(IllegalStateException("آگهی بایگانی‌شده قابل ویرایش نیست."))
            }
        }
        val now = System.currentTimeMillis()
        val prepared = listing.copy(
            sellerId = user.id,
            sellerName = user.fullName,
            sellerPhone = user.phone,
            status = ListingStatus.PENDING,
            rejectionReason = null,
            createdAt = if (isEdit) listing.createdAt else now,
            updatedAt = now
        )
        return marketplaceRepository.saveListing(prepared, isEdit)
    }
}

class DeleteListingUseCase @Inject constructor(
    private val marketplaceRepository: MarketplaceRepository
) {
    suspend operator fun invoke(listingId: String, user: User): Result<Unit> {
        val listing = marketplaceRepository.observeListing(listingId).first()
            ?: return Result.failure(IllegalStateException("آگهی پیدا نشد."))
        if (!AccessPolicy.canDeleteListing(user, listing)) {
            return Result.failure(SecurityException("شما اجازه حذف این آگهی را ندارید."))
        }
        return marketplaceRepository.deleteListing(listingId, user.id)
    }
}

class ReviewListingUseCase @Inject constructor(
    private val marketplaceRepository: MarketplaceRepository
) {
    suspend operator fun invoke(listingId: String, approve: Boolean, reason: String, admin: User): Result<Unit> {
        if (!AccessPolicy.canModerateListing(admin)) return Result.failure(SecurityException("فقط مدیر می‌تواند آگهی را بررسی کند."))
        if (!approve && reason.trim().length < 3) return Result.failure(IllegalArgumentException("دلیل رد آگهی را وارد کنید."))
        return marketplaceRepository.reviewListing(listingId, approve, reason.trim(), admin.fullName)
    }
}

class SubmitTechnicianVerificationUseCase @Inject constructor(
    private val technicianRepository: TechnicianRepository
) {
    suspend operator fun invoke(
        user: User,
        specialty: String,
        experienceYears: Int,
        bio: String,
        city: String,
        nationalId: String,
        licenseNumber: String,
        documents: List<Pair<String, String>>
    ): Result<Unit> {
        if (user.role == UserRole.ADMIN) return Result.failure(IllegalStateException("حساب مدیر نیازی به احراز هویت تکنسین ندارد."))
        val nationalIdNormalized = nationalId.toEnglishDigits().filter { it.isDigit() }
        TechnicianRules.validate(
            specialty = specialty,
            experienceYears = experienceYears,
            city = city,
            nationalId = nationalIdNormalized,
            licenseNumber = licenseNumber,
            documentCount = documents.size,
            bio = bio
        )?.let { return Result.failure(IllegalArgumentException(it)) }
        return technicianRepository.submitVerification(
            userId = user.id,
            fullName = user.fullName,
            phone = user.phone,
            specialty = specialty.trim(),
            experienceYears = experienceYears,
            bio = bio.trim(),
            city = city.trim(),
            nationalId = nationalIdNormalized,
            licenseNumber = licenseNumber.trim(),
            documents = documents
        )
    }
}

class ReviewTechnicianUseCase @Inject constructor(
    private val technicianRepository: TechnicianRepository
) {
    suspend operator fun invoke(technicianId: String, approve: Boolean, reason: String, admin: User): Result<Unit> {
        if (!AccessPolicy.isAdmin(admin)) return Result.failure(SecurityException("فقط مدیر می‌تواند مدارک تکنسین را تأیید کند."))
        if (!approve && reason.trim().length < 3) return Result.failure(IllegalArgumentException("دلیل رد مدارک را وارد کنید."))
        return technicianRepository.reviewTechnician(technicianId, approve, reason.trim(), admin.fullName)
    }
}

class SaveAddressUseCase @Inject constructor(private val addressRepository: AddressRepository) {
    suspend operator fun invoke(address: Address): Result<Unit> {
        if (address.title.isBlank()) return Result.failure(IllegalArgumentException("عنوان نشانی را وارد کنید."))
        if (address.recipientName.trim().length < 3) return Result.failure(IllegalArgumentException("نام گیرنده را کامل وارد کنید."))
        if (com.goldtech.app.core.utils.Validators.phoneError(address.phone) != null) {
            return Result.failure(IllegalArgumentException("شماره تماس گیرنده درست نیست."))
        }
        if (address.province.isBlank() || address.city.isBlank() || address.street.trim().length < 5) {
            return Result.failure(IllegalArgumentException("استان، شهر و نشست کامل را وارد کنید."))
        }
        return addressRepository.saveAddress(address)
    }
}
