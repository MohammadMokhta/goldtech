package com.goldtech.app.data.repository

import androidx.room.withTransaction
import com.goldtech.app.data.local.GoldTechDao
import com.goldtech.app.data.local.GoldTechDatabase
import com.goldtech.app.data.model.toDomain
import com.goldtech.app.data.model.toEntity
import com.goldtech.app.domain.model.Address
import com.goldtech.app.domain.repository.AddressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AddressRepositoryImpl @Inject constructor(
    private val db: GoldTechDatabase,
    private val dao: GoldTechDao
) : AddressRepository {

    override fun observeAddresses(userId: String): Flow<List<Address>> =
        dao.observeAddresses(userId).map { list -> list.map { it.toDomain() } }

    override suspend fun saveAddress(address: Address): Result<Unit> = runCatching {
        db.withTransaction {
            val existing = dao.getAddress(address.id)
            if (existing != null && existing.userId != address.userId) throw SecurityException("دسترسی غیرمجاز به نشانی.")
            val currentDefault = dao.getDefaultAddress(address.userId)
            val mustBeDefault = address.isDefault || currentDefault == null || existing?.id == currentDefault.id
            if (mustBeDefault) dao.clearDefaultAddresses(address.userId)
            dao.upsertAddress(address.copy(isDefault = mustBeDefault).toEntity())
        }
    }

    override suspend fun deleteAddress(addressId: String, userId: String): Result<Unit> = runCatching {
        db.withTransaction {
            val address = dao.getAddress(addressId) ?: return@withTransaction
            if (address.userId != userId) throw SecurityException("دسترسی غیرمجاز به نشانی.")
            dao.deleteAddress(addressId, userId)
            if (address.isDefault) {
                dao.getFirstAddress(userId)?.let { dao.markAddressDefault(it.id, userId) }
            }
        }
    }

    override suspend fun setDefault(addressId: String, userId: String): Result<Unit> = runCatching {
        db.withTransaction {
            val address = dao.getAddress(addressId) ?: throw IllegalStateException("نشانی پیدا نشد.")
            if (address.userId != userId) throw SecurityException("دسترسی غیرمجاز به نشانی.")
            dao.clearDefaultAddresses(userId)
            dao.markAddressDefault(addressId, userId)
        }
    }

    override suspend fun getDefault(userId: String): Address? = dao.getDefaultAddress(userId)?.toDomain()
}
