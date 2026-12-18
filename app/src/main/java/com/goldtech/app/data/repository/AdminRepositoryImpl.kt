package com.goldtech.app.data.repository

import androidx.room.withTransaction
import com.goldtech.app.data.local.GoldTechDao
import com.goldtech.app.data.local.GoldTechDatabase
import com.goldtech.app.data.local.entity.AuditLogEntity
import com.goldtech.app.data.local.entity.NotificationEntity
import com.goldtech.app.data.model.toDomain
import com.goldtech.app.domain.model.AuditLog
import com.goldtech.app.domain.model.DashboardStats
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.domain.repository.AdminRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdminRepositoryImpl @Inject constructor(
    private val db: GoldTechDatabase,
    private val dao: GoldTechDao
) : AdminRepository {

    override fun observeUsers(): Flow<List<User>> =
        dao.observeUsers().map { list -> list.map { it.toDomain() } }

    override fun observeAuditLogs(): Flow<List<AuditLog>> =
        dao.observeAuditLogs().map { list -> list.map { it.toDomain() } }

    override suspend fun getDashboardStats(): DashboardStats = DashboardStats(
        totalUsers = dao.countUsers(),
        totalCustomers = dao.countUsersByRole(UserRole.CUSTOMER.name),
        totalTechnicians = dao.countUsersByRole(UserRole.TECHNICIAN.name),
        pendingTechnicians = dao.countPendingTechnicians(),
        totalProducts = dao.countProducts(),
        lowStockProducts = dao.countLowStockProducts(),
        totalOrders = dao.countOrders(),
        paidOrders = dao.countPaidOrders(),
        totalRevenue = dao.sumRevenue(),
        totalServiceRequests = dao.countServiceRequests(),
        pendingServiceRequests = dao.countServiceRequestsByStatus("PENDING"),
        activeServiceRequests = dao.countServiceRequestsByStatus("ACCEPTED") + dao.countServiceRequestsByStatus("IN_PROGRESS"),
        completedServiceRequests = dao.countServiceRequestsByStatus("COMPLETED"),
        totalListings = dao.countListings(),
        pendingListings = dao.countListingsByStatus("PENDING"),
        approvedListings = dao.countListingsByStatus("APPROVED")
    )

    override suspend fun setUserRole(userId: String, role: UserRole, actorName: String): Result<Unit> = runCatching {
        db.withTransaction {
            val user = dao.getUser(userId) ?: throw IllegalStateException("کاربر پیدا نشد.")
            if (user.role == UserRole.ADMIN.name && role != UserRole.ADMIN && dao.countUsersByRole(UserRole.ADMIN.name) <= 1) {
                throw IllegalStateException("نمی‌توان نقش آخرین مدیر سیستم را تغییر داد.")
            }
            val now = System.currentTimeMillis()
            dao.updateUserRole(userId, role.name)
            if (user.role != role.name) {
                dao.insertNotification(
                    NotificationEntity(
                        "ntf_${UUID.randomUUID()}", userId, "نقش حساب شما تغییر کرد",
                        "نقش حساب شما از «${UserRole.valueOf(user.role).title}» به «${role.title}» تغییر یافت.",
                        "SYSTEM", false, null, now
                    )
                )
            }
            dao.insertAuditLog(
                AuditLogEntity("aud_${UUID.randomUUID()}", "admin", actorName, "UPDATE_USER_ROLE", "user", userId, "${user.role} -> ${role.name}", now)
            )
        }
    }
}
