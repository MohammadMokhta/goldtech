package com.goldtech.app.data.repository

import android.content.Context
import com.goldtech.app.core.network.OtpSender
import com.goldtech.app.core.utils.PasswordHasher
import com.goldtech.app.core.utils.SessionStore
import com.goldtech.app.data.local.DatabaseSeeder
import com.goldtech.app.data.local.GoldTechDao
import com.goldtech.app.data.local.entity.AuditLogEntity
import com.goldtech.app.data.local.entity.NotificationEntity
import com.goldtech.app.data.local.entity.UserEntity
import com.goldtech.app.data.model.toDomain
import com.goldtech.app.domain.model.AuthSession
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.domain.repository.AuthRepository
import com.goldtech.app.domain.repository.RemoteBackend
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context,
    private val dao: GoldTechDao,
    private val seeder: DatabaseSeeder,
    private val otpSender: OtpSender,
    private val remoteBackend: RemoteBackend
) : AuthRepository {

    private val sessionStore = SessionStore(context)
    private val _session = MutableStateFlow(AuthSession())
    override val session: Flow<AuthSession> = _session.asStateFlow()
    private val pendingRegistrations = ConcurrentHashMap<String, PendingRegistration>()

    private data class PendingRegistration(
        val fullName: String,
        val phone: String,
        val password: String,
        val code: String,
        val expiresAt: Long
    )

    override suspend fun initialize() {
        try {
            seeder.seedIfNeeded()
            val (userId, isGuest) = sessionStore.read()
            _session.value = when {
                isGuest -> AuthSession(null, isGuest = true, initialized = true)
                userId != null -> {
                    val user = dao.getUser(userId)?.takeIf { it.isActive }?.toDomain()
                    AuthSession(user = user, isGuest = false, initialized = true)
                }
                else -> AuthSession(initialized = true)
            }
        } catch (e: Exception) {
            _session.value = AuthSession(initialized = true)
        }
    }

    override suspend fun login(phone: String, password: String): Result<User> = runCatching {
        val entity = dao.getUserByPhone(phone.trim()) ?: throw IllegalStateException("کاربری با این شماره پیدا نشد.")
        if (!entity.isActive) throw IllegalStateException("حساب شما غیرفعال شده است. با پشتیبانی تماس بگیرید.")
        if (!PasswordHasher.verify(password, entity.passwordSalt, entity.passwordHash)) {
            throw IllegalStateException("رمز عبور اشتباه است.")
        }
        val user = entity.toDomain()
        sessionStore.saveUser(user.id)
        _session.value = AuthSession(user = user, isGuest = false, initialized = true)
        user
    }

    override suspend fun requestRegistrationOtp(fullName: String, phone: String, password: String): Result<String> = runCatching {
        if (dao.getUserByPhone(phone) != null) throw IllegalStateException("این شماره قبلاً ثبت‌نام کرده است. وارد شوید.")
        val code = otpSender.sendCode(phone).getOrThrow()
        pendingRegistrations[phone] = PendingRegistration(
            fullName = fullName,
            phone = phone,
            password = password,
            code = code,
            expiresAt = System.currentTimeMillis() + 5 * 60_000L
        )
        code
    }

    override suspend fun verifyRegistrationOtp(phone: String, code: String): Result<User> = runCatching {
        val pending = pendingRegistrations[phone] ?: throw IllegalStateException("درخواست تأیید پیدا نشد. دوباره کد را دریافت کنید.")
        if (System.currentTimeMillis() > pending.expiresAt) {
            pendingRegistrations.remove(phone)
            throw IllegalStateException("کد تأیید منقضی شده است. کد جدید دریافت کنید.")
        }
        if (pending.code.isNotBlank() && pending.code != code) throw IllegalStateException("کد تأیید اشتباه است.")
        if (dao.getUserByPhone(phone) != null) throw IllegalStateException("این شماره قبلاً ثبت‌نام کرده است.")

        val salt = PasswordHasher.generateSalt()
        val now = System.currentTimeMillis()
        val entity = UserEntity(
            id = "user_${UUID.randomUUID().toString().take(8)}",
            fullName = pending.fullName,
            phone = phone,
            email = "",
            passwordHash = PasswordHasher.hash(pending.password, salt),
            passwordSalt = salt,
            role = UserRole.CUSTOMER.name,
            avatarUrl = "",
            isActive = true,
            createdAt = now
        )
        dao.insertUser(entity)
        dao.insertNotification(
            NotificationEntity(
                id = "ntf_${UUID.randomUUID()}", userId = entity.id,
                title = "به گلدتک خوش آمدید",
                body = "حساب شما با موفقیت ساخته شد. از فروشگاه، خدمات تخصصی و بازار دست دوم دیدن کنید.",
                type = "SYSTEM", isRead = false, relatedId = null, createdAt = now
            )
        )
        pendingRegistrations.remove(phone)
        val user = entity.toDomain()
        sessionStore.saveUser(user.id)
        _session.value = AuthSession(user = user, isGuest = false, initialized = true)
        user
    }

    override suspend fun continueAsGuest() {
        sessionStore.saveGuest()
        _session.value = AuthSession(user = null, isGuest = true, initialized = true)
    }

    override suspend fun logout() {
        runCatching { remoteBackend.signOut() }
        sessionStore.clear()
        pendingRegistrations.clear()
        _session.value = AuthSession(initialized = true)
    }

    override suspend fun updateProfile(userId: String, fullName: String, email: String): Result<Unit> = runCatching {
        val current = dao.getUser(userId) ?: throw IllegalStateException("کاربر پیدا نشد.")
        dao.updateUserProfile(userId, fullName, email)
        dao.insertAuditLog(
            AuditLogEntity("aud_${UUID.randomUUID()}", userId, fullName, "UPDATE_PROFILE", "profile", userId, "اطلاعات حساب به‌روزرسانی شد.", System.currentTimeMillis())
        )
        val updated = current.copy(fullName = fullName, email = email).toDomain()
        if (_session.value.user?.id == userId) {
            _session.value = _session.value.copy(user = updated)
        }
    }

    override suspend fun getUser(userId: String): User? = dao.getUser(userId)?.toDomain()

    override suspend fun setRole(userId: String, role: UserRole) {
        dao.updateUserRole(userId, role.name)
        val current = _session.value.user
        if (current?.id == userId) {
            _session.value = _session.value.copy(user = current.copy(role = role))
        }
    }
}
