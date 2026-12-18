package com.goldtech.app.data.repository

import androidx.room.withTransaction
import com.goldtech.app.data.local.GoldTechDao
import com.goldtech.app.data.local.GoldTechDatabase
import com.goldtech.app.data.local.entity.AuditLogEntity
import com.goldtech.app.data.local.entity.NotificationEntity
import com.goldtech.app.data.local.entity.TechnicianDocumentEntity
import com.goldtech.app.data.local.entity.TechnicianProfileEntity
import com.goldtech.app.data.model.toDomain
import com.goldtech.app.domain.model.TechnicianDocument
import com.goldtech.app.domain.model.TechnicianProfile
import com.goldtech.app.domain.repository.TechnicianRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TechnicianRepositoryImpl @Inject constructor(
    private val db: GoldTechDatabase,
    private val dao: GoldTechDao
) : TechnicianRepository {

    override fun observeProfile(userId: String): Flow<TechnicianProfile?> =
        dao.observeTechnicianProfile(userId).map { it?.toDomain() }

    override fun observeDocuments(userId: String): Flow<List<TechnicianDocument>> =
        dao.observeTechnicianDocuments(userId).map { list -> list.map { it.toDomain() } }

    override fun observePendingTechnicians(): Flow<List<TechnicianProfile>> =
        dao.observePendingTechnicians().map { list -> list.map { it.toDomain() } }

    override fun observeAllTechnicians(): Flow<List<TechnicianProfile>> =
        dao.observeAllTechnicians().map { list -> list.map { it.toDomain() } }

    override suspend fun submitVerification(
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
    ): Result<Unit> = runCatching {
        db.withTransaction {
            val existing = dao.getTechnicianProfile(userId)
            if (existing?.verificationStatus == "APPROVED") {
                throw IllegalStateException("حساب تکنسینی شما قبلاً تأیید شده است.")
            }
            val now = System.currentTimeMillis()
            dao.upsertTechnicianProfile(
                TechnicianProfileEntity(
                    userId = userId, fullName = fullName, phone = phone, specialty = specialty,
                    experienceYears = experienceYears, bio = bio, city = city, nationalId = nationalId,
                    licenseNumber = licenseNumber, verificationStatus = "PENDING", rejectionReason = null,
                    rating = existing?.rating ?: 0.0, completedJobs = existing?.completedJobs ?: 0,
                    submittedAt = now, reviewedAt = null
                )
            )
            dao.deleteTechnicianDocuments(userId)
            documents.forEachIndexed { index, (title, uri) ->
                dao.insertTechnicianDocument(
                    TechnicianDocumentEntity(
                        id = "doc_${UUID.randomUUID()}", technicianId = userId, title = title,
                        documentType = if (index == 0) "national_id" else "certificate",
                        fileUri = uri, status = "PENDING", uploadedAt = now
                    )
                )
            }
            dao.updateUserRole(userId, "TECHNICIAN")
            dao.insertNotification(
                NotificationEntity(
                    "ntf_${UUID.randomUUID()}", userId, "مدارک شما دریافت شد",
                    "مدارک احراز هویت شما ثبت شد و پس از بررسی مدیر، نتیجه به شما اطلاع داده می‌شود.",
                    "TECHNICIAN", false, null, now
                )
            )
            dao.getUsersByRole("ADMIN").forEach { admin ->
                dao.insertNotification(
                    NotificationEntity(
                        "ntf_${UUID.randomUUID()}", admin.id, "درخواست تأیید تکنسین",
                        "$fullName مدارک احراز هویت خود را ارسال کرده و در انتظار بررسی است.",
                        "TECHNICIAN", false, userId, now
                    )
                )
            }
            dao.insertAuditLog(AuditLogEntity("aud_${UUID.randomUUID()}", userId, fullName, "SUBMIT_TECHNICIAN_VERIFICATION", "technician", userId, specialty, now))
        }
    }

    override suspend fun reviewTechnician(technicianId: String, approve: Boolean, reason: String, adminName: String): Result<Unit> = runCatching {
        db.withTransaction {
            val profile = dao.getTechnicianProfile(technicianId) ?: throw IllegalStateException("پروفایل تکنسین پیدا نشد.")
            if (profile.verificationStatus != "PENDING") throw IllegalStateException("این درخواست تأیید در وضعیت بررسی نیست.")
            val now = System.currentTimeMillis()
            val newStatus = if (approve) "APPROVED" else "REJECTED"
            dao.reviewTechnician(technicianId, newStatus, if (approve) null else reason, now)
            dao.updateTechnicianDocumentsStatus(technicianId, newStatus)
            dao.insertNotification(
                NotificationEntity(
                    "ntf_${UUID.randomUUID()}", technicianId,
                    if (approve) "حساب تکنسینی شما تأیید شد" else "مدارک تکنسینی شما رد شد",
                    if (approve) "اکنون می‌توانید درخواست‌های خدمات را بپذیرید و وضعیت کارها را به‌روزرسانی کنید."
                    else "دلیل رد مدارک: $reason. می‌توانید مدارک را اصلاح و دوباره ارسال کنید.",
                    "TECHNICIAN", false, technicianId, now
                )
            )
            dao.insertAuditLog(
                AuditLogEntity(
                    "aud_${UUID.randomUUID()}", "admin", adminName,
                    if (approve) "APPROVE_TECHNICIAN" else "REJECT_TECHNICIAN",
                    "technician", technicianId, reason, now
                )
            )
        }
    }

    override suspend fun technicianName(userId: String): String? =
        dao.getTechnicianProfile(userId)?.fullName ?: dao.getUser(userId)?.fullName
}
