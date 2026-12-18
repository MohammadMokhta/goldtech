package com.goldtech.app.data.repository

import androidx.room.withTransaction
import com.goldtech.app.data.local.GoldTechDao
import com.goldtech.app.data.local.GoldTechDatabase
import com.goldtech.app.data.local.entity.CartItemEntity
import com.goldtech.app.data.model.toDomain
import com.goldtech.app.domain.model.CartItem
import com.goldtech.app.domain.repository.CartRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepositoryImpl @Inject constructor(
    private val db: GoldTechDatabase,
    private val dao: GoldTechDao
) : CartRepository {

    override fun observeCart(userId: String): Flow<List<CartItem>> =
        dao.observeCart(userId).map { rows -> rows.map { CartItem(it.product.toDomain(), it.cartQuantity) } }

    override suspend fun addToCart(userId: String, productId: String, quantity: Int): Result<Unit> = runCatching {
        db.withTransaction {
            val product = dao.getProduct(productId) ?: throw IllegalStateException("محصول پیدا نشد.")
            if (!product.isActive) throw IllegalStateException("این محصول در حال حاضر فعال نیست.")
            val currentQty = dao.getCartRow(userId, productId)?.cartQuantity ?: 0
            val newQty = currentQty + quantity
            if (newQty <= 0) throw IllegalArgumentException("تعداد نامعتبر است.")
            if (newQty > product.stock) {
                throw IllegalStateException("بیشتر از موجودی انبار (${product.stock} عدد) نمی‌توانید انتخاب کنید.")
            }
            dao.upsertCartItem(CartItemEntity(userId, productId, newQty, System.currentTimeMillis()))
        }
    }

    override suspend fun updateQuantity(userId: String, productId: String, quantity: Int): Result<Unit> = runCatching {
        db.withTransaction {
            if (quantity <= 0) {
                dao.deleteCartItem(userId, productId)
                return@withTransaction
            }
            val product = dao.getProduct(productId) ?: throw IllegalStateException("محصول پیدا نشد.")
            if (quantity > product.stock) {
                throw IllegalStateException("موجودی کافی نیست. حداکثر ${product.stock} عدد قابل سفارش است.")
            }
            dao.upsertCartItem(CartItemEntity(userId, productId, quantity, System.currentTimeMillis()))
        }
    }

    override suspend fun removeFromCart(userId: String, productId: String): Result<Unit> = runCatching {
        dao.deleteCartItem(userId, productId)
    }

    override suspend fun clearCart(userId: String): Result<Unit> = runCatching {
        dao.clearCart(userId)
    }
}
