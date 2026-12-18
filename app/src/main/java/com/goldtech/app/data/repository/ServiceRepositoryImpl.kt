package com.goldtech.app.data.repository

import androidx.room.withTransaction
import com.goldtech.app.data.local.GoldTechDao
import com.goldtech.app.data.local.GoldTechDatabase
import com.goldtech.app.data.local.entity.AuditLogEntity
import com.goldtech.app.data.local.entity.NotificationEntity
import com.goldtech.app.data.local.entity.ServiceAssignmentEntity
import com.goldtech.app.data.model.toDomain
import com.goldtech.app.data.model.toEntity
import com.goldtech.app.domain.model.ServiceCategory
import com.goldtech.app.domain.model.ServiceRequest
import com.goldtech.app.domain.model.ServiceStatus
import com.goldtech.app.domain.repository.ServiceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServiceRepositoryImpl @Inject constructor(
    private val db: GoldTechDatabase,
    private val dao: GoldTechDao
) : ServiceRepository {

    override fun observeServiceCategories(): Flow<List<ServiceCategory>> =
        dao.observeServiceCategories().map { list -> list.map { it.toDomain() } }

    override fun observeUserRequests(userId: String): Flow<List<ServiceRequest>> =
        dao.observeUserRequests(userId).map { list -> list.map { it.toDomain() } }

    override fun observeAllRequests(): Flow<List<ServiceRequest>> =
        dao.observeAllRequests().map { list -> list.map { it.toDomain() } }

    override fun observeRequest(requestId: String): Flow<ServiceRequest?> =
        dao.observeRequest(requestId).map { it?.toDomain() }

    override fun observeAvailableJobs(): Flow<List<ServiceRequest>> =
        dao.observeAvailableJobs().map { list -> list.map { it.toDomain() } }

    override fun observeTechnicianJobs(technicianId: String): Flow<List<ServiceRequest>> =
        dao.observeTechnicianJobs(technicianId).map { list -> list.map { it.toDomain() } }

    override suspend fun submitRequest(request: ServiceRequest): Result<String> = runCatching {
        db.withTransaction {
            val categoryName = dao.getServiceCategoryName(request.serviceCategoryId)
                ?: throw IllegalArgumentException("دسته خدمات انتخاب‌شده معتبر نیست.")
            val prepared = request.copy(serviceCategoryName = categoryName)
            dao.insertServiceRequest(prepared.toEntity())
            val now = System.currentTimeMillis()
            dao.insertNotification(
                NotificationEntity(
                    "ntf_${UUID.randomUUID()}", request.userId, "درخواست خدمات ثبت شد",
                    "درخواست «${categoryName}» برای ${prepared.equipmentType} ثبت شد و در انتظار پذیرش تکنسین است.",
                    "SERVICE", false, prepared.id, now
                )
            )
            dao.getApprovedTechnicianIds().forEach { technicianId ->
                dao.insertNotification(
                    NotificationEntity(
                        "ntf_${UUID.randomUUID()}", technicianId, "کار جدید در گلدتک",
                        "درخواست ${categoryName} برای ${prepared.brand} ${prepared.model} در ${prepared.addressText.take(30)}… ثبت شد.",
                        "SERVICE", false, prepared.id, now
                    )
                )
            }
            dao.insertAuditLog(
                AuditLogEntity("aud_${UUID.randomUUID()}", request.userId, "مشتری", "SUBMIT_SERVICE_REQUEST", "service_request", prepared.id, categoryName, now)
            )
            prepared.id
        }
    }

    override suspend fun cancelRequest(requestId: String, userId: String): Result<Unit> = runCatching {
        db.withTransaction {
            val request = dao.getServiceRequest(requestId) ?: throw IllegalStateException("درخواست پیدا نشد.")
            if (request.userId != userId) throw SecurityException("فقط ثبت‌کننده درخواست می‌تواند آن را لغو کند.")
            val now = System.currentTimeMillis()
            val changed = dao.cancelRequest(requestId, now)
            if (changed == 0) throw IllegalStateException("این درخواست در وضعیت فعلی قابل لغو نیست.")
            dao.deleteAssignmentForRequest(requestId)
            dao.insertNotification(
                NotificationEntity(
                    "ntf_${UUID.randomUUID()}", request.userId, "درخواست خدمات لغو شد",
                    "درخواست ${request.equipmentType} با موفقیت لغو شد.", "SERVICE_STATUS", false, requestId, now
                )
            )
            dao.insertAuditLog(AuditLogEntity("aud_${UUID.randomUUID()}", userId, "مشتری", "CANCEL_SERVICE_REQUEST", "service_request", requestId, "", now))
        }
    }

    override suspend fun rejectRequest(requestId: String, reason: String, actorName: String): Result<Unit> = runCatching {
        db.withTransaction {
            val request = dao.getServiceRequest(requestId) ?: throw IllegalStateException("درخواست پیدا نشد.")
            val now = System.currentTimeMillis()
            val changed = dao.rejectRequest(requestId, reason, now)
            if (changed == 0) throw IllegalStateException("فقط درخواست‌های در انتظار قابل رد هستند.")
            dao.insertNotification(
                NotificationEntity(
                    "ntf_${UUID.randomUUID()}", request.userId, "درخواست خدمات رد شد",
                    "درخواست ${request.equipmentType} رد شد. دلیل: $reason", "SERVICE_STATUS", false, requestId, now
                )
            )
            dao.insertAuditLog(AuditLogEntity("aud_${UUID.randomUUID()}", "admin", actorName, "REJECT_SERVICE_REQUEST", "service_request", requestId, reason, now))
        }
    }

    override suspend fun acceptRequest(requestId: String, technicianId: String, technicianName: String): Result<Unit> = runCatching {
        db.withTransaction {
            val request = dao.getServiceRequest(requestId) ?: throw IllegalStateException("درخواست پیدا نشد.")
            val profile = dao.getTechnicianProfile(technicianId)
                ?: throw SecurityException("پروفایل تکنسین پیدا نشد.")
            if (profile.verificationStatus != "APPROVED") {
                throw SecurityException("حساب تکنسینی شما هنوز تأیید نشده است.")
            }
            if (request.status != "PENDING" || request.technicianId != null) {
                throw IllegalStateException("این درخواست قبلاً پذیرفته شده یا قابل قبول نیست.")
            }
            val now = System.currentTimeMillis()
            // Atomic compare-and-set: only one technician can move PENDING + NULL technician to ACCEPTED.
            val changed = dao.tryAcceptRequest(requestId, technicianId, technicianName, now)
            if (changed == 0) throw IllegalStateException("این درخواست هم‌اکنون توسط تکنسین دیگری پذیرفته شده است.")
            try {
                dao.insertAssignment(ServiceAssignmentEntity("asg_${UUID.randomUUID()}", requestId, technicianId, now, null))
            } catch (e: Exception) {
                throw IllegalStateException("این درخواست هم‌اکنون توسط تکنسین دیگری پذیرفته شده است.")
            }
            dao.insertNotification(
                NotificationEntity(
                    "ntf_${UUID.randomUUID()}", request.userId, "درخواست خدمات شما پذیرفته شد",
                    "$technicianName درخواست ${request.equipmentType} شما را پذیرفت و به‌زودی با شما تماس می‌گیرد.",
                    "SERVICE_STATUS", false, requestId, now
                )
            )
            dao.insertAuditLog(AuditLogEntity("aud_${UUID.randomUUID()}", technicianId, technicianName, "ACCEPT_SERVICE_REQUEST", "service_request", requestId, "", now))
        }
    }

    override suspend fun updateRequestStatus(requestId: String, technicianId: String, newStatus: ServiceStatus): Result<Unit> = runCatching {
        db.withTransaction {
            val request = dao.getServiceRequest(requestId) ?: throw IllegalStateException("درخواست پیدا نشد.")
            if (request.technicianId != technicianId) throw SecurityException("این درخواست به شما تخصیص داده نشده است.")
            val expected = when (newStatus) {
                ServiceStatus.IN_PROGRESS -> ServiceStatus.ACCEPTED
                ServiceStatus.COMPLETED -> ServiceStatus.IN_PROGRESS
                else -> throw IllegalArgumentException("تغییر وضعیت درخواستی مجاز نیست.")
            }
            val now = System.currentTimeMillis()
            val changed = dao.updateTechnicianStatus(requestId, technicianId, expected.name, newStatus.name, now)
            if (changed == 0) throw IllegalStateException("وضعیت درخواست تغییر کرده است. صفحه را تازه کنید.")
            if (newStatus == ServiceStatus.COMPLETED) {
                dao.completeAssignment(requestId, now)
                dao.incrementTechnicianCompletedJobs(technicianId)
                dao.insertNotification(
                    NotificationEntity(
                        "ntf_${UUID.randomUUID()}", request.userId, "خدمات مورد نظر تکمیل شد",
                        "درخواست ${request.equipmentType} تکمیل شد. می‌توانید جزئیات را در بخش خدمات مشاهده کنید.",
                        "SERVICE_STATUS", false, requestId, now
                    )
                )
            } else {
                dao.insertNotification(
                    NotificationEntity(
                        "ntf_${UUID.randomUUID()}", request.userId, "کار روی درخواست شما آغاز شد",
                        "${request.technicianName ?: "تکنسین"} کار روی ${request.equipmentType} را شروع کرد.",
                        "SERVICE_STATUS", false, requestId, now
                    )
                )
            }
            dao.insertAuditLog(AuditLogEntity("aud_${UUID.randomUUID()}", technicianId, request.technicianName.orEmpty(), "UPDATE_SERVICE_STATUS", "service_request", requestId, "to=${newStatus.name}", now))
        }
    }
}
