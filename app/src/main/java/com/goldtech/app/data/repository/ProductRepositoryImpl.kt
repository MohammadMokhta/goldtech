package com.goldtech.app.data.repository

import android.content.Context
import com.goldtech.app.data.local.GoldTechDao
import com.goldtech.app.data.local.entity.AuditLogEntity
import com.goldtech.app.data.local.entity.FavoriteEntity
import com.goldtech.app.data.local.entity.RecentlyViewedEntity
import com.goldtech.app.data.local.entity.ReviewEntity
import com.goldtech.app.data.model.toDomain
import com.goldtech.app.data.model.toEntity
import com.goldtech.app.domain.model.Category
import com.goldtech.app.domain.model.Product
import com.goldtech.app.domain.model.Review
import com.goldtech.app.domain.repository.ProductRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dao: GoldTechDao
) : ProductRepository {

    override fun observeCategories(): Flow<List<Category>> =
        dao.observeCategories().map { list -> list.map { it.toDomain() } }

    override fun observeProducts(): Flow<List<Product>> =
        dao.observeAllProducts().map { list -> list.map { it.toDomain() } }

    override fun observeProduct(productId: String): Flow<Product?> =
        dao.observeProduct(productId).map { it?.toDomain() }

    override fun observeReviews(productId: String): Flow<List<Review>> =
        dao.observeReviews(productId).map { list -> list.map { it.toDomain() } }

    override fun observeFavoriteProducts(userId: String): Flow<List<Product>> =
        dao.observeFavoriteProducts(userId).map { list -> list.map { it.toDomain() } }

    override fun observeFavoriteIds(userId: String): Flow<Set<String>> =
        dao.observeFavoriteIds(userId).map { it.toSet() }

    override fun observeRecentlyViewed(userKey: String): Flow<List<Product>> =
        dao.observeRecentlyViewed(userKey).map { list -> list.map { it.toDomain() } }

    override suspend fun toggleFavorite(userId: String, productId: String) {
        val existing = dao.observeFavoriteIds(userId).first().toSet()
        if (existing.contains(productId)) {
            dao.deleteFavorite(userId, productId)
        } else {
            dao.insertFavorite(FavoriteEntity(userId, productId, System.currentTimeMillis()))
        }
    }

    override suspend fun addRecentlyViewed(userKey: String, productId: String) {
        dao.upsertRecentlyViewed(RecentlyViewedEntity(userKey, productId, System.currentTimeMillis()))
    }

    override suspend fun addReview(productId: String, userId: String, userName: String, rating: Int, comment: String): Result<Unit> = runCatching {
        if (rating !in 1..5) throw IllegalArgumentException("امتیاز باید بین ۱ تا ۵ باشد.")
        if (comment.trim().length < 3) throw IllegalArgumentException("متن نظر را کامل‌تر بنویسید.")
        val product = dao.getProduct(productId) ?: throw IllegalStateException("محصول پیدا نشد.")
        dao.insertReview(
            ReviewEntity("rev_${UUID.randomUUID()}", productId, userId, userName, rating, comment.trim(), System.currentTimeMillis())
        )
        val reviews = dao.getReviews(productId)
        val average = reviews.map { it.rating }.average().takeIf { !it.isNaN() } ?: product.rating
        dao.updateProductReviewSummary(productId, average, product.reviewCount + 1)
    }

    override suspend fun saveProduct(product: Product): Result<Unit> = runCatching {
        if (product.name.trim().length < 3) throw IllegalArgumentException("نام محصول را کامل وارد کنید.")
        if (product.priceToman <= 0) throw IllegalArgumentException("قیمت محصول باید بزرگ‌تر از صفر باشد.")
        if (product.stock < 0) throw IllegalArgumentException("موجودی نمی‌تواند منفی باشد.")
        dao.insertProducts(listOf(product.toEntity()))
        dao.insertAuditLog(
            AuditLogEntity("aud_${UUID.randomUUID()}", "admin", "مدیر", if (product.createdAt == 0L) "CREATE_PRODUCT" else "UPDATE_PRODUCT", "product", product.id, product.name, System.currentTimeMillis())
        )
    }

    override suspend fun adjustStock(productId: String, delta: Int): Result<Unit> = runCatching {
        val product = dao.getProduct(productId) ?: throw IllegalStateException("محصول پیدا نشد.")
        val newStock = product.stock + delta
        if (newStock < 0) throw IllegalStateException("موجودی نمی‌تواند منفی باشد.")
        dao.setProductStock(productId, newStock)
    }

    override suspend fun setProductActive(productId: String, active: Boolean): Result<Unit> = runCatching {
        dao.setProductActive(productId, active)
    }
}
