package com.goldtech.app.data.repository

import androidx.room.withTransaction
import com.goldtech.app.data.local.GoldTechDao
import com.goldtech.app.data.local.GoldTechDatabase
import com.goldtech.app.data.local.entity.AuditLogEntity
import com.goldtech.app.data.local.entity.NotificationEntity
import com.goldtech.app.data.model.toDomain
import com.goldtech.app.data.model.toEntity
import com.goldtech.app.domain.model.Listing
import com.goldtech.app.domain.model.ListingStatus
import com.goldtech.app.domain.repository.MarketplaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MarketplaceRepositoryImpl @Inject constructor(
    private val db: GoldTechDatabase,
    private val dao: GoldTechDao
) : MarketplaceRepository {

    override fun observeApprovedListings(): Flow<List<Listing>> =
        dao.observeApprovedListings().map { list -> list.map { it.toDomain() } }

    override fun observeAllListings(): Flow<List<Listing>> =
        dao.observeAllListings().map { list -> list.map { it.toDomain() } }

    override fun observeUserListings(userId: String): Flow<List<Listing>> =
        dao.observeUserListings(userId).map { list -> list.map { it.toDomain() } }

    override fun observeListing(listingId: String): Flow<Listing?> =
        dao.observeListing(listingId).map { it?.toDomain() }

    override suspend fun saveListing(listing: Listing, isEdit: Boolean): Result<String> = runCatching {
        db.withTransaction {
            val existing = dao.getListing(listing.id)
            if (existing != null && existing.sellerId != listing.sellerId) {
                throw SecurityException("شما اجازه ویرایش این آگهی را ندارید.")
            }
            val now = System.currentTimeMillis()
            val prepared = if (existing != null) {
                listing.copy(
                    status = ListingStatus.PENDING,
                    rejectionReason = null,
                    viewsCount = existing.viewsCount,
                    createdAt = existing.createdAt,
                    updatedAt = now
                )
            } else {
                listing.copy(
                    status = ListingStatus.PENDING,
                    rejectionReason = null,
                    viewsCount = 0,
                    createdAt = if (listing.createdAt > 0) listing.createdAt else now,
                    updatedAt = now
                )
            }
            dao.upsertListing(prepared.toEntity())
            dao.insertNotification(
                NotificationEntity(
                    "ntf_${UUID.randomUUID()}", listing.sellerId,
                    if (existing != null) "آگهی ویرایش شد" else "آگهی ثبت شد",
                    "آگهی «${listing.title}» ثبت شد و پس از تأیید مدیر منتشر می‌شود.",
                    "LISTING", false, listing.id, now
                )
            )
            dao.getUsersByRole("ADMIN").forEach { admin ->
                dao.insertNotification(
                    NotificationEntity(
                        "ntf_${UUID.randomUUID()}", admin.id, "آگهی در انتظار تأیید",
                        "آگهی «${listing.title}» برای انتشار نیاز به تأیید دارد.", "LISTING", false, listing.id, now
                    )
                )
            }
            dao.insertAuditLog(
                AuditLogEntity("aud_${UUID.randomUUID()}", listing.sellerId, listing.sellerName, if (existing != null) "EDIT_LISTING" else "CREATE_LISTING", "listing", listing.id, listing.title, now)
            )
            prepared.id
        }
    }

    override suspend fun deleteListing(listingId: String, actorId: String): Result<Unit> = runCatching {
        db.withTransaction {
            val listing = dao.getListing(listingId) ?: throw IllegalStateException("آگهی پیدا نشد.")
            dao.deleteListing(listingId)
            dao.insertAuditLog(AuditLogEntity("aud_${UUID.randomUUID()}", actorId, "کاربر", "DELETE_LISTING", "listing", listingId, listing.title, System.currentTimeMillis()))
        }
    }

    override suspend fun incrementViews(listingId: String) {
        dao.incrementListingViews(listingId)
    }

    override suspend fun reviewListing(listingId: String, approve: Boolean, reason: String, adminName: String): Result<Unit> = runCatching {
        db.withTransaction {
            val listing = dao.getListing(listingId) ?: throw IllegalStateException("آگهی پیدا نشد.")
            if (listing.status != "PENDING") throw IllegalStateException("این آگهی در وضعیت بررسی نیست.")
            val now = System.currentTimeMillis()
            val newStatus = if (approve) ListingStatus.APPROVED else ListingStatus.REJECTED
            dao.reviewListing(listingId, newStatus.name, if (approve) null else reason, now)
            dao.insertNotification(
                NotificationEntity(
                    "ntf_${UUID.randomUUID()}", listing.sellerId,
                    if (approve) "آگهی شما منتشر شد" else "آگهی شما رد شد",
                    if (approve) "آگهی «${listing.title}» با موفقیت منتشر شد."
                    else "آگهی «${listing.title}» رد شد. دلیل: $reason",
                    "LISTING", false, listingId, now
                )
            )
            dao.insertAuditLog(
                AuditLogEntity("aud_${UUID.randomUUID()}", "admin", adminName, if (approve) "APPROVE_LISTING" else "REJECT_LISTING", "listing", listingId, reason, now)
            )
        }
    }

    override suspend fun updateListingStatus(listingId: String, status: ListingStatus): Result<Unit> = runCatching {
        db.withTransaction {
            val listing = dao.getListing(listingId) ?: throw IllegalStateException("آگهی پیدا نشد.")
            if (status == ListingStatus.SOLD && listing.status != "APPROVED") {
                throw IllegalStateException("فقط آگهی منتشرشده را می‌توان فروخته‌شده علامت زد.")
            }
            val now = System.currentTimeMillis()
            dao.updateListingStatus(listingId, status.name, now)
            dao.insertAuditLog(AuditLogEntity("aud_${UUID.randomUUID()}", "user", "کاربر", "UPDATE_LISTING_STATUS", "listing", listingId, status.name, now))
        }
    }
}
