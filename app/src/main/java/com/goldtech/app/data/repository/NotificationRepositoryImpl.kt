package com.goldtech.app.data.repository

import com.goldtech.app.data.local.GoldTechDao
import com.goldtech.app.data.model.toDomain
import com.goldtech.app.domain.model.NotificationItem
import com.goldtech.app.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val dao: GoldTechDao
) : NotificationRepository {
    override fun observeNotifications(userId: String): Flow<List<NotificationItem>> =
        dao.observeNotifications(userId).map { list -> list.map { it.toDomain() } }

    override fun observeUnreadCount(userId: String): Flow<Int> =
        dao.observeUnreadNotificationCount(userId)

    override suspend fun markRead(notificationId: String) {
        dao.markNotificationRead(notificationId)
    }

    override suspend fun markAllRead(userId: String) {
        dao.markAllNotificationsRead(userId)
    }
}
