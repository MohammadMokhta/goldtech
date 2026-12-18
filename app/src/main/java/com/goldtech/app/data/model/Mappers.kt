package com.goldtech.app.data.model

import com.goldtech.app.data.local.entity.AddressEntity
import com.goldtech.app.data.local.entity.AuditLogEntity
import com.goldtech.app.data.local.entity.CategoryEntity
import com.goldtech.app.data.local.entity.ListingEntity
import com.goldtech.app.data.local.entity.NotificationEntity
import com.goldtech.app.data.local.entity.OrderEntity
import com.goldtech.app.data.local.entity.PaymentEntity
import com.goldtech.app.data.local.entity.ProductEntity
import com.goldtech.app.data.local.entity.ReviewEntity
import com.goldtech.app.data.local.entity.ServiceCategoryEntity
import com.goldtech.app.data.local.entity.ServiceRequestEntity
import com.goldtech.app.data.local.entity.TechnicianDocumentEntity
import com.goldtech.app.data.local.entity.TechnicianProfileEntity
import com.goldtech.app.data.local.entity.UserEntity
import com.goldtech.app.domain.model.Address
import com.goldtech.app.domain.model.AuditLog
import com.goldtech.app.domain.model.Category
import com.goldtech.app.domain.model.Listing
import com.goldtech.app.domain.model.ListingStatus
import com.goldtech.app.domain.model.NotificationItem
import com.goldtech.app.domain.model.NotificationType
import com.goldtech.app.domain.model.Order
import com.goldtech.app.domain.model.OrderStatus
import com.goldtech.app.domain.model.Payment
import com.goldtech.app.domain.model.PaymentStatus
import com.goldtech.app.domain.model.Product
import com.goldtech.app.domain.model.Review
import com.goldtech.app.domain.model.ServiceCategory
import com.goldtech.app.domain.model.ServiceRequest
import com.goldtech.app.domain.model.ServiceStatus
import com.goldtech.app.domain.model.TechnicianDocument
import com.goldtech.app.domain.model.TechnicianProfile
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.domain.model.VerificationStatus

private inline fun <reified T : Enum<T>> enumOrDefault(name: String, default: T): T =
    runCatching { enumValueOf<T>(name) }.getOrDefault(default)

fun UserEntity.toDomain(): User = User(
    id = id, fullName = fullName, phone = phone, email = email,
    role = enumOrDefault(role, UserRole.CUSTOMER), avatarUrl = avatarUrl,
    isActive = isActive, createdAt = createdAt
)

fun CategoryEntity.toDomain(): Category = Category(id, name, slug, icon, sortOrder, isActive)

fun ProductEntity.toDomain(): Product = Product(
    id = id, categoryId = categoryId, categoryName = categoryName, name = name,
    brand = brand, model = model, description = description, specifications = specifications,
    priceToman = priceToman, stock = stock, images = images, rating = rating,
    reviewCount = reviewCount, isFeatured = isFeatured, isActive = isActive,
    salesCount = salesCount, createdAt = createdAt
)

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id, categoryId = categoryId, categoryName = categoryName, name = name,
    brand = brand, model = model, description = description, specifications = specifications,
    priceToman = priceToman, stock = stock, images = images, rating = rating,
    reviewCount = reviewCount, isFeatured = isFeatured, isActive = isActive,
    salesCount = salesCount, createdAt = createdAt
)

fun AddressEntity.toDomain(): Address = Address(
    id = id, userId = userId, title = title, recipientName = recipientName, phone = phone,
    province = province, city = city, street = street, postalCode = postalCode, isDefault = isDefault
)

fun Address.toEntity(): AddressEntity = AddressEntity(
    id = id, userId = userId, title = title, recipientName = recipientName, phone = phone,
    province = province, city = city, street = street, postalCode = postalCode, isDefault = isDefault
)

fun OrderEntity.toDomain(): Order = Order(
    id = id, userId = userId, items = items, address = address, subtotal = subtotal,
    shipping = shipping, total = total, status = enumOrDefault(status, OrderStatus.PAID),
    paymentStatus = enumOrDefault(paymentStatus, PaymentStatus.SUCCESS), trackingCode = trackingCode,
    idempotencyKey = idempotencyKey, createdAt = createdAt, updatedAt = updatedAt
)

fun PaymentEntity.toDomain(): Payment = Payment(
    id = id, orderId = orderId, userId = userId, amount = amount,
    status = enumOrDefault(status, PaymentStatus.PENDING), gateway = gateway,
    referenceId = referenceId, idempotencyKey = idempotencyKey,
    failureReason = failureReason, createdAt = createdAt
)

fun ServiceCategoryEntity.toDomain(): ServiceCategory = ServiceCategory(
    id = id, name = name, slug = slug, icon = icon, description = description,
    basePrice = basePrice, isActive = isActive
)

fun ServiceRequestEntity.toDomain(): ServiceRequest = ServiceRequest(
    id = id, userId = userId, serviceCategoryId = serviceCategoryId,
    serviceCategoryName = serviceCategoryName, equipmentType = equipmentType, brand = brand,
    model = model, problemDescription = problemDescription, images = images,
    addressText = addressText, preferredDate = preferredDate, preferredTime = preferredTime,
    status = enumOrDefault(status, ServiceStatus.PENDING), technicianId = technicianId,
    technicianName = technicianName, priceEstimate = priceEstimate,
    rejectionReason = rejectionReason, createdAt = createdAt, updatedAt = updatedAt
)

fun ServiceRequest.toEntity(): ServiceRequestEntity = ServiceRequestEntity(
    id = id, userId = userId, serviceCategoryId = serviceCategoryId,
    serviceCategoryName = serviceCategoryName, equipmentType = equipmentType, brand = brand,
    model = model, problemDescription = problemDescription, images = images,
    addressText = addressText, preferredDate = preferredDate, preferredTime = preferredTime,
    status = status.name, technicianId = technicianId, technicianName = technicianName,
    priceEstimate = priceEstimate, rejectionReason = rejectionReason,
    createdAt = createdAt, updatedAt = updatedAt
)

fun TechnicianProfileEntity.toDomain(): TechnicianProfile = TechnicianProfile(
    userId = userId, fullName = fullName, phone = phone, specialty = specialty,
    experienceYears = experienceYears, bio = bio, city = city, nationalId = nationalId,
    licenseNumber = licenseNumber,
    verificationStatus = enumOrDefault(verificationStatus, VerificationStatus.NOT_SUBMITTED),
    rejectionReason = rejectionReason, rating = rating, completedJobs = completedJobs,
    submittedAt = submittedAt, reviewedAt = reviewedAt
)

fun TechnicianDocumentEntity.toDomain(): TechnicianDocument = TechnicianDocument(
    id = id, technicianId = technicianId, title = title, documentType = documentType,
    fileUri = fileUri, status = enumOrDefault(status, VerificationStatus.PENDING),
    uploadedAt = uploadedAt
)

fun ListingEntity.toDomain(): Listing = Listing(
    id = id, sellerId = sellerId, sellerName = sellerName, sellerPhone = sellerPhone,
    title = title, category = category, brand = brand, model = model, year = year,
    condition = condition, description = description, priceToman = priceToman, city = city,
    images = images, status = enumOrDefault(status, ListingStatus.PENDING),
    rejectionReason = rejectionReason, viewsCount = viewsCount,
    createdAt = createdAt, updatedAt = updatedAt
)

fun Listing.toEntity(): ListingEntity = ListingEntity(
    id = id, sellerId = sellerId, sellerName = sellerName, sellerPhone = sellerPhone,
    title = title, category = category, brand = brand, model = model, year = year,
    condition = condition, description = description, priceToman = priceToman, city = city,
    images = images, status = status.name, rejectionReason = rejectionReason,
    viewsCount = viewsCount, createdAt = createdAt, updatedAt = updatedAt
)

fun ReviewEntity.toDomain(): Review = Review(id, productId, userId, userName, rating, comment, createdAt)

fun NotificationEntity.toDomain(): NotificationItem = NotificationItem(
    id = id, userId = userId, title = title, body = body,
    type = enumOrDefault(type, NotificationType.SYSTEM), isRead = isRead,
    relatedId = relatedId, createdAt = createdAt
)

fun AuditLogEntity.toDomain(): AuditLog = AuditLog(
    id = id, actorId = actorId, actorName = actorName, action = action,
    entityType = entityType, entityId = entityId, metadata = metadata, createdAt = createdAt
)
