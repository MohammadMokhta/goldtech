package com.goldtech.app.data.repository

import androidx.room.withTransaction
import com.goldtech.app.data.local.GoldTechDao
import com.goldtech.app.data.local.GoldTechDatabase
import com.goldtech.app.data.local.entity.AuditLogEntity
import com.goldtech.app.data.local.entity.NotificationEntity
import com.goldtech.app.data.local.entity.OrderEntity
import com.goldtech.app.data.local.entity.PaymentEntity
import com.goldtech.app.data.model.toDomain
import com.goldtech.app.domain.model.Address
import com.goldtech.app.domain.model.CartItem
import com.goldtech.app.domain.model.Order
import com.goldtech.app.domain.model.OrderItem
import com.goldtech.app.domain.model.OrderStatus
import com.goldtech.app.domain.model.Payment
import com.goldtech.app.domain.model.PaymentStatus
import com.goldtech.app.domain.repository.OrderRepository
import com.goldtech.app.domain.repository.PaymentGateway
import com.goldtech.app.domain.usecase.OrderPricing
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepositoryImpl @Inject constructor(
    private val db: GoldTechDatabase,
    private val dao: GoldTechDao,
    private val paymentGateway: PaymentGateway
) : OrderRepository {

    override fun observeUserOrders(userId: String): Flow<List<Order>> =
        dao.observeUserOrders(userId).map { list -> list.map { it.toDomain() } }

    override fun observeAllOrders(): Flow<List<Order>> =
        dao.observeAllOrders().map { list -> list.map { it.toDomain() } }

    override fun observeOrder(orderId: String): Flow<Order?> =
        dao.observeOrder(orderId).map { it?.toDomain() }

    override fun observeUserPayments(userId: String): Flow<List<Payment>> =
        dao.observeUserPayments(userId).map { list -> list.map { it.toDomain() } }

    override fun observeAllPayments(): Flow<List<Payment>> =
        dao.observeAllPayments().map { list -> list.map { it.toDomain() } }

    override suspend fun placeOrder(
        userId: String,
        items: List<CartItem>,
        address: Address,
        simulateSuccess: Boolean,
        idempotencyKey: String
    ): Result<Order> = runCatching {
        db.withTransaction {
            // Idempotency guard: a repeated tap on the same checkout attempt returns the original order.
            dao.getOrderByIdempotencyKey(idempotencyKey)?.let { return@withTransaction it.toDomain() }
            val existingPayment = dao.getPaymentByIdempotencyKey(idempotencyKey)
            if (existingPayment != null) {
                dao.getOrder(existingPayment.orderId)?.let { return@withTransaction it.toDomain() }
            }

            data class PricedLine(val productId: String, val originalStock: Int, val item: OrderItem)
            val lines = mutableListOf<PricedLine>()
            for (cartItem in items) {
                if (cartItem.quantity <= 0) throw IllegalArgumentException("تعداد نامعتبر در سبد خرید.")
                val product = dao.getProduct(cartItem.product.id) ?: throw IllegalStateException("یکی از محصولات سبد خرید پیدا نشد.")
                if (!product.isActive) throw IllegalStateException("محصول «${product.name}» در حال حاضر فعال نیست.")
                val updated = dao.tryDecrementStock(product.id, cartItem.quantity)
                if (updated == 0) throw IllegalStateException("موجودی «${product.name}» کافی نیست.")
                lines += PricedLine(
                    productId = product.id,
                    originalStock = product.stock,
                    item = OrderItem(
                        productId = product.id,
                        name = product.name,
                        image = product.images.firstOrNull().orEmpty(),
                        unitPrice = product.priceToman,
                        quantity = cartItem.quantity
                    )
                )
            }

            val orderItems = lines.map { it.item }
            val subtotal = OrderPricing.subtotal(orderItems)
            val shipping = OrderPricing.shipping(subtotal)
            val total = subtotal + shipping
            val now = System.currentTimeMillis()
            val orderId = "ord_${UUID.randomUUID().toString().take(10)}"
            val paymentId = "pay_${UUID.randomUUID().toString().take(10)}"

            // Server-side (mock) gateway call happens inside the transaction. A real gateway should be
            // verified by webhook on the server before capturing the payment.
            val charge = paymentGateway.charge(total, idempotencyKey, simulateSuccess)

            if (charge.success) {
                val trackingCode = "GT-" + (100000..999999).random()
                val order = OrderEntity(
                    id = orderId, userId = userId, items = orderItems, address = address,
                    subtotal = subtotal, shipping = shipping, total = total,
                    status = OrderStatus.PAID.name, paymentStatus = PaymentStatus.SUCCESS.name,
                    trackingCode = trackingCode, idempotencyKey = idempotencyKey,
                    createdAt = now, updatedAt = now
                )
                dao.insertOrder(order)
                dao.insertPayment(
                    PaymentEntity(paymentId, orderId, userId, total, PaymentStatus.SUCCESS.name, paymentGateway.name, charge.referenceId, idempotencyKey, null, now)
                )
                dao.clearCart(userId)
                dao.insertNotification(
                    NotificationEntity(
                        "ntf_${UUID.randomUUID()}", userId, "پرداخت موفق و ثبت سفارش",
                        "سفارش شما با کد رهگیری $trackingCode ثبت شد و در حال آماده‌سازی است.",
                        "ORDER", false, orderId, now
                    )
                )
                dao.insertAuditLog(
                    AuditLogEntity("aud_${UUID.randomUUID()}", userId, "کاربر", "PLACE_ORDER", "order", orderId, "مبلغ ${total} تومان پرداخت شد.", now)
                )
                order.toDomain()
            } else {
                // Payment failed: release reserved stock atomically and keep a failed order/payment record.
                for (line in lines) {
                    dao.setProductStock(line.productId, line.originalStock)
                }
                val order = OrderEntity(
                    id = orderId, userId = userId, items = orderItems, address = address,
                    subtotal = subtotal, shipping = shipping, total = total,
                    status = OrderStatus.PAYMENT_FAILED.name, paymentStatus = PaymentStatus.FAILED.name,
                    trackingCode = "-", idempotencyKey = idempotencyKey,
                    createdAt = now, updatedAt = now
                )
                dao.insertOrder(order)
                dao.insertPayment(
                    PaymentEntity(paymentId, orderId, userId, total, PaymentStatus.FAILED.name, paymentGateway.name, charge.referenceId, idempotencyKey, charge.failureReason, now)
                )
                dao.insertNotification(
                    NotificationEntity(
                        "ntf_${UUID.randomUUID()}", userId, "پرداخت ناموفق",
                        "پرداخت سفارش انجام نشد: ${charge.failureReason ?: "خطای درگاه"}. مبلغی از حساب شما کسر نشده است.",
                        "PAYMENT", false, orderId, now
                    )
                )
                dao.insertAuditLog(
                    AuditLogEntity("aud_${UUID.randomUUID()}", userId, "کاربر", "PAYMENT_FAILED", "order", orderId, charge.failureReason.orEmpty(), now)
                )
                order.toDomain()
            }
        }
    }

    override suspend fun updateOrderStatus(orderId: String, from: OrderStatus, to: OrderStatus, actorName: String): Result<Unit> = runCatching {
        db.withTransaction {
            val order = dao.getOrder(orderId) ?: throw IllegalStateException("سفارش پیدا نشد.")
            if (order.status != from.name) throw IllegalStateException("وضعیت سفارش تغییر کرده است. صفحه را تازه کنید.")
            val now = System.currentTimeMillis()
            dao.updateOrderStatus(orderId, to.name, now)
            if (to == OrderStatus.CANCELLED) {
                // Cancelled orders release their reserved stock back to the catalog.
                order.items.forEach { item ->
                    dao.getProduct(item.productId)?.let { product ->
                        dao.setProductStock(product.id, product.stock + item.quantity)
                    }
                }
            }
            dao.insertNotification(
                NotificationEntity(
                    "ntf_${UUID.randomUUID()}", order.userId, "وضعیت سفارش تغییر کرد",
                    "سفارش ${order.trackingCode} اکنون «${to.title}» است.",
                    "ORDER", false, orderId, now
                )
            )
            dao.insertAuditLog(
                AuditLogEntity("aud_${UUID.randomUUID()}", "admin", actorName, "UPDATE_ORDER_STATUS", "order", orderId, "${from.name} -> ${to.name}", now)
            )
        }
    }
}
