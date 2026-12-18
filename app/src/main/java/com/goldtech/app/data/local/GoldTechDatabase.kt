package com.goldtech.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.goldtech.app.data.local.entity.AddressEntity
import com.goldtech.app.data.local.entity.AuditLogEntity
import com.goldtech.app.data.local.entity.CartItemEntity
import com.goldtech.app.data.local.entity.CategoryEntity
import com.goldtech.app.data.local.entity.FavoriteEntity
import com.goldtech.app.data.local.entity.ListingEntity
import com.goldtech.app.data.local.entity.NotificationEntity
import com.goldtech.app.data.local.entity.OrderEntity
import com.goldtech.app.data.local.entity.PaymentEntity
import com.goldtech.app.data.local.entity.ProductEntity
import com.goldtech.app.data.local.entity.RecentlyViewedEntity
import com.goldtech.app.data.local.entity.ReviewEntity
import com.goldtech.app.data.local.entity.ServiceAssignmentEntity
import com.goldtech.app.data.local.entity.ServiceCategoryEntity
import com.goldtech.app.data.local.entity.ServiceRequestEntity
import com.goldtech.app.data.local.entity.TechnicianDocumentEntity
import com.goldtech.app.data.local.entity.TechnicianProfileEntity
import com.goldtech.app.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        TechnicianProfileEntity::class,
        TechnicianDocumentEntity::class,
        CategoryEntity::class,
        ProductEntity::class,
        FavoriteEntity::class,
        RecentlyViewedEntity::class,
        CartItemEntity::class,
        OrderEntity::class,
        PaymentEntity::class,
        ServiceCategoryEntity::class,
        ServiceRequestEntity::class,
        ServiceAssignmentEntity::class,
        ListingEntity::class,
        AddressEntity::class,
        ReviewEntity::class,
        NotificationEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class GoldTechDatabase : RoomDatabase() {
    abstract fun goldTechDao(): GoldTechDao
}
