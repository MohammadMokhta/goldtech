package com.goldtech.app.presentation.screens.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldtech.app.core.utils.formatJalaliDateTime
import com.goldtech.app.core.utils.formatNumber
import com.goldtech.app.core.utils.formatToman
import com.goldtech.app.domain.model.Order
import com.goldtech.app.domain.model.OrderStatus
import com.goldtech.app.presentation.components.EmptyState
import com.goldtech.app.presentation.components.ErrorBanner
import com.goldtech.app.presentation.components.GoldCard
import com.goldtech.app.presentation.components.GoldGradientButton
import com.goldtech.app.presentation.components.GoldImage
import com.goldtech.app.presentation.components.LoadingView
import com.goldtech.app.presentation.components.ScreenHeader
import com.goldtech.app.presentation.components.StatusBadge
import com.goldtech.app.presentation.theme.CreamBackground
import com.goldtech.app.presentation.theme.GoldDark
import com.goldtech.app.presentation.theme.GoldPrimary
import com.goldtech.app.presentation.theme.GoldSoft
import com.goldtech.app.presentation.theme.InkText
import com.goldtech.app.presentation.theme.MutedText
import com.goldtech.app.presentation.theme.OutlineSoft
import com.goldtech.app.presentation.theme.SuccessGreen
import com.goldtech.app.presentation.theme.SuccessSoft
import com.goldtech.app.presentation.theme.SurfaceWhite
import com.goldtech.app.presentation.theme.badgeColors

@Composable
fun OrdersScreen(
    onOrder: (String) -> Unit,
    onContinueShopping: () -> Unit,
    onRequireLogin: () -> Unit,
    isGuest: Boolean = false,
    viewModel: OrdersViewModel = hiltViewModel()
) {
    val orders by viewModel.orders.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
            Text("سفارش‌های من", style = MaterialTheme.typography.titleLarge, color = InkText)
            Text("پیگیری خریدها، پرداخت‌ها و کدهای رهگیری", style = MaterialTheme.typography.bodySmall, color = MutedText)
        }
        if (isGuest) {
            EmptyState(
                icon = Icons.Rounded.ReceiptLong,
                title = "برای مشاهده سفارش‌ها وارد شوید",
                subtitle = "سفارش‌های شما پس از ورود به حساب، در این بخش نمایش داده می‌شوند.",
                actionText = "ورود به حساب",
                onAction = onRequireLogin,
                modifier = Modifier.weight(1f)
            )
        } else if (orders.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.ReceiptLong,
                title = "هنوز سفارشی ثبت نکرده‌اید",
                subtitle = "از فروشگاه گلدتک تجهیزات صنعتی مورد نیاز خود را سفارش دهید.",
                actionText = "رفتن به فروشگاه",
                onAction = onContinueShopping,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(orders, key = { it.id }) { order ->
                    OrderCard(order = order, onClick = { onOrder(order.id) })
                }
                item { Spacer(Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun OrderCard(order: Order, onClick: () -> Unit) {
    GoldCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("سفارش ${order.trackingCode}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                StatusBadge(order.status.title, order.status.badgeColors())
            }
            Spacer(Modifier.height(4.dp))
            Text(formatJalaliDateTime(order.createdAt), style = MaterialTheme.typography.bodySmall, color = MutedText)
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                order.items.take(3).forEach { item ->
                    GoldImage(model = item.image, contentDescription = item.name, modifier = Modifier.size(52.dp), shape = RoundedCornerShape(12.dp))
                    Spacer(Modifier.width(6.dp))
                }
                if (order.items.size > 3) {
                    Text("+${formatNumber(order.items.size - 3)}", style = MaterialTheme.typography.labelMedium, color = MutedText)
                }
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.End) {
                    Text("${formatNumber(order.items.sumOf { it.quantity })} قلم", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Text(formatToman(order.total), style = MaterialTheme.typography.titleMedium, color = GoldDark, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun OrderDetailScreen(
    onBack: () -> Unit,
    onCart: () -> Unit,
    viewModel: OrderDetailViewModel = hiltViewModel()
) {
    val order by viewModel.order.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val reordered by viewModel.reordered.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        val m = message
        if (m != null) {
            snackbarHostState.showSnackbar(m)
            viewModel.clearMessage()
        }
    }
    LaunchedEffect(reordered) {
        if (reordered) {
            viewModel.consumeReordered()
            onCart()
        }
    }

    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(CreamBackground)
        ) {
            ScreenHeader(title = "جزئیات سفارش", subtitle = "کد رهگیری و وضعیت پرداخت", onBack = onBack)
            val current = order
            if (current == null) {
                LoadingView(modifier = Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(48.dp).clip(CircleShape).background(GoldSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (current.status) {
                                                OrderStatus.DELIVERED -> Icons.Rounded.CheckCircle
                                                OrderStatus.SHIPPED -> Icons.Rounded.LocalShipping
                                                else -> Icons.Rounded.Payments
                                            },
                                            contentDescription = null, tint = GoldDark
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("سفارش ${current.trackingCode}", style = MaterialTheme.typography.titleMedium)
                                        Text(formatJalaliDateTime(current.createdAt), style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    }
                                    StatusBadge(current.status.title, current.status.badgeColors())
                                }
                                if (current.status == OrderStatus.PAYMENT_FAILED) {
                                    Spacer(Modifier.height(10.dp))
                                    ErrorBanner("پرداخت این سفارش ناموفق بود و مبلغی کسر نشد. می‌توانید اقلام را دوباره به سبد اضافه کنید.")
                                }
                                if (current.status == OrderStatus.DELIVERED) {
                                    Spacer(Modifier.height(10.dp))
                                    Surface(color = SuccessSoft, shape = RoundedCornerShape(14.dp)) {
                                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(20.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("این سفارش با موفقیت تحویل شده است. از خرید شما سپاسگزاریم.", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("اقلام سفارش", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                current.items.forEach { item ->
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        GoldImage(model = item.image, contentDescription = item.name, modifier = Modifier.size(56.dp), shape = RoundedCornerShape(12.dp))
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.name, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                                            Text("${formatNumber(item.quantity)} عدد × ${formatToman(item.unitPrice)}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                        }
                                        Text(formatToman(item.lineTotal), style = MaterialTheme.typography.labelMedium, color = GoldDark, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                HorizontalDivider(color = OutlineSoft)
                                Spacer(Modifier.height(8.dp))
                                OrderSummaryRow("جمع اقلام", formatToman(current.subtotal))
                                Spacer(Modifier.height(4.dp))
                                OrderSummaryRow("هزینه ارسال", if (current.shipping == 0L) "رایگان" else formatToman(current.shipping))
                                Spacer(Modifier.height(4.dp))
                                OrderSummaryRow("مبلغ کل", formatToman(current.total), emphasize = true)
                            }
                        }
                    }

                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("نشانی تحویل", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(6.dp))
                                current.address?.let { address ->
                                    Text("${address.title} — ${address.recipientName}", style = MaterialTheme.typography.titleSmall)
                                    Text("${address.phone} • ${address.fullText}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                }
                            }
                        }
                    }

                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("اطلاعات پرداخت", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(6.dp))
                                OrderSummaryRow("وضعیت پرداخت", current.paymentStatus.title)
                                Spacer(Modifier.height(4.dp))
                                OrderSummaryRow("درگاه", "پرداخت آزمایشی گلدتک (Mock)")
                                Spacer(Modifier.height(4.dp))
                                OrderSummaryRow("شناسه پیگیری پرداخت", current.idempotencyKey.take(12))
                            }
                        }
                    }

                    item {
                        GoldGradientButton(
                            text = "سفارش مجدد (افزودن به سبد خرید)",
                            onClick = viewModel::reorder,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item { Spacer(Modifier.height(14.dp)) }
                }
            }
        }
    }
}

@Composable
private fun OrderSummaryRow(label: String, value: String, emphasize: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium, color = if (emphasize) InkText else MutedText)
        Text(
            value,
            style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (emphasize) GoldDark else InkText,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Normal
        )
    }
}
