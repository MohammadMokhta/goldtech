package com.goldtech.app.core.network

/**
 * Extension point for Firebase Cloud Messaging.
 *
 * The current portfolio build stores notifications locally/in Supabase and shows them in-app.
 * To add push delivery later:
 *   1. Add the Firebase Messaging dependency and google-services.json.
 *   2. Implement this interface with a MessagingService-backed sender or a Supabase Edge Function.
 *   3. Trigger it from the same server-side RPCs/triggers that insert into public.notifications.
 * UI code only depends on NotificationRepository, so no screen changes are required.
 */
interface PushNotificationSender {
    suspend fun sendToUser(userId: String, title: String, body: String, type: String, relatedId: String? = null): Result<Unit>
}

/** No-op implementation used until FCM is configured. */
class NoOpPushNotificationSender : PushNotificationSender {
    override suspend fun sendToUser(userId: String, title: String, body: String, type: String, relatedId: String?): Result<Unit> =
        Result.success(Unit)
}
