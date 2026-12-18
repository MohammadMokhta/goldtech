package com.goldtech.app.presentation.screens.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldtech.app.core.utils.AppConstants
import com.goldtech.app.core.utils.formatToman
import com.goldtech.app.presentation.components.EmptyState
import com.goldtech.app.presentation.components.ErrorBanner
import com.goldtech.app.presentation.components.GoldCard
import com.goldtech.app.presentation.components.GoldChip
import com.goldtech.app.presentation.components.GoldGradientButton
import com.goldtech.app.presentation.components.GoldImage
import com.goldtech.app.presentation.components.LoadingView
import com.goldtech.app.presentation.components.QuantityStepper
import com.goldtech.app.presentation.components.ScreenHeader
import com.goldtech.app.presentation.theme.CreamBackground
import com.goldtech.app.presentation.theme.ErrorRed
import com.goldtech.app.presentation.theme.GoldDark
import com.goldtech.app.presentation.theme.GoldPrimary
import com.goldtech.app.presentation.theme.GoldSecondary
import com.goldtech.app.presentation.theme.GoldSoft
import com.goldtech.app.presentation.theme.InkText
import com.goldtech.app.presentation.theme.MutedText
import com.goldtech.app.presentation.theme.OutlineSoft
import com.goldtech.app.presentation.theme.SuccessGreen
import com.goldtech.app.presentation.theme.SuccessSoft
import com.goldtech.app.presentation.theme.SurfaceWhite

@Composable
fun CartScreen(
    onBack: () -> Unit,
    onContinueShopping: () -> Unit,
    onCheckout: () -> Unit,
    onRequireLogin: () -> Unit,
    viewModel: CartViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        val m = message
        if (m != null) {
            snackbarHostState.showSnackbar(m)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = CreamBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(CreamBackground)
        ) {
            ScreenHeader(title = "سبد خرید", subtitle = "مرور و ویرایش اقلام سفارش", onBack = onBack)
            if (state.loading) {
                LoadingView(modifier = Modifier.weight(1f))
            } else if (state.items.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    EmptyState(
                        icon = Icons.Rounded.ShoppingCart,
                        title = "سبد خرید شما خالی است",
                        subtitle = "از فروشگاه گلدتک تجهیزات مورد نیاز خود را انتخاب کنید.",
                        actionText = "رفتن به فروشگاه",
                        onAction = onContinueShopping
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Text(
                                "خالی کردن سبد",
                                style = MaterialTheme.typography.labelMedium,
                                color = ErrorRed,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.clearCart() }
                                    .padding(6.dp)
                            )
                        }
                    }
                    items(state.items, key = { it.product.id }) { item ->
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                GoldImage(
                                    model = item.product.mainImage, contentDescription = item.product.name,
                                    modifier = Modifier.size(82.dp), shape = RoundedCornerShape(16.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.product.name, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                                    Spacer(Modifier.height(2.dp))
                                    Text("${item.product.brand} • ${item.product.model}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    Spacer(Modifier.height(4.dp))
                                    Text(formatToman(item.product.priceToman), style = MaterialTheme.typography.labelMedium, color = GoldDark, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        QuantityStepper(
                                            quantity = item.quantity,
                                            onDecrease = { viewModel.updateQuantity(item.product.id, item.quantity - 1) },
                                            onIncrease = { viewModel.updateQuantity(item.product.id, item.quantity + 1) },
                                            canIncrease = item.quantity < item.product.stock
                                        )
                                        IconButton(onClick = { viewModel.remove(item.product.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, "حذف", tint = ErrorRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                SummaryRow("جمع اقلام", formatToman(state.subtotal))
                                Spacer(Modifier.height(6.dp))
                                SummaryRow("هزینه ارسال", if (state.shipping == 0L) "رایگان" else formatToman(state.shipping))
                                Spacer(Modifier.height(8.dp))
                                HorizontalDivider(color = OutlineSoft)
                                Spacer(Modifier.height(8.dp))
                                SummaryRow("مبلغ قابل پرداخت", formatToman(state.total), emphasize = true)
                                if (state.subtotal < AppConstants.FREE_SHIPPING_THRESHOLD) {
                                    Spacer(Modifier.height(8.dp))
                                    Surface(color = GoldSoft, shape = RoundedCornerShape(12.dp)) {
                                        Text(
                                            "با ${formatToman(AppConstants.FREE_SHIPPING_THRESHOLD - state.subtotal)} خرید بیشتر، ارسال رایگان می‌شود.",
                                            style = MaterialTheme.typography.bodySmall, color = GoldDark,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(4.dp)) }
                }
                Surface(color = SurfaceWhite, shadowElevation = 10.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                        GoldGradientButton(
                            text = if (user == null) "ورود و تکمیل خرید" else "ادامه و پرداخت (${formatToman(state.total)})",
                            onClick = { if (user == null) onRequireLogin() else onCheckout() },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "ادامه خرید",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldDark,
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onContinueShopping)
                                .padding(6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, emphasize: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium, color = if (emphasize) InkText else MutedText)
        Text(
            value,
            style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (emphasize) GoldDark else InkText,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun CheckoutScreen(
    onBack: () -> Unit,
    onManageAddresses: () -> Unit,
    onOrderPlaced: (String) -> Unit,
    viewModel: CheckoutViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val completedOrder by viewModel.completedOrder.collectAsStateWithLifecycle()

    LaunchedEffect(completedOrder) {
        val order = completedOrder
        if (order != null) {
            viewModel.consumeCompletedOrder()
            onOrderPlaced(order.id)
        }
    }

    Scaffold(containerColor = CreamBackground) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(CreamBackground)
        ) {
            ScreenHeader(title = "تکمیل سفارش و پرداخت", subtitle = "نشانی تحویل و روش پرداخت را انتخاب کنید", onBack = onBack)
            if (state.loading) {
                LoadingView(modifier = Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Rounded.LocationOn, null, tint = GoldDark, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("نشانی تحویل", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    Text(
                                        "مدیریت نشانی‌ها",
                                        style = MaterialTheme.typography.labelMedium, color = GoldDark,
                                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onManageAddresses).padding(4.dp)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                if (state.addresses.isEmpty()) {
                                    Text("هنوز نشانی ثبت نکرده‌اید. برای تکمیل سفارش یک نشانی اضافه کنید.", style = MaterialTheme.typography.bodyMedium, color = MutedText)
                                    Spacer(Modifier.height(10.dp))
                                    GoldGradientButton(text = "افزودن نشانی", onClick = onManageAddresses, modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.AddLocationAlt)
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        state.addresses.forEach { address ->
                                            val selected = state.selectedAddress?.id == address.id
                                            Surface(
                                                color = if (selected) GoldSoft.copy(alpha = 0.65f) else CreamBackground,
                                                shape = RoundedCornerShape(16.dp),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) GoldPrimary else OutlineSoft),
                                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { viewModel.selectAddress(address.id) }
                                            ) {
                                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                                                    Icon(
                                                        if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.LocationOn,
                                                        null, tint = if (selected) GoldPrimary else MutedText, modifier = Modifier.size(20.dp)
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(address.title, style = MaterialTheme.typography.titleSmall)
                                                            if (address.isDefault) {
                                                                Spacer(Modifier.width(6.dp))
                                                                Surface(color = GoldPrimary, shape = RoundedCornerShape(50)) {
                                                                    Text("پیش‌فرض", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                                                }
                                                            }
                                                        }
                                                        Text("${address.recipientName} • ${address.phone}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                                        Text(address.fullText, style = MaterialTheme.typography.bodySmall, color = MutedText)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("اقلام سفارش (${state.items.size})", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                state.items.forEach { item ->
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                        GoldImage(model = item.product.mainImage, contentDescription = item.product.name, modifier = Modifier.size(48.dp), shape = RoundedCornerShape(10.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(item.product.name, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), maxLines = 2)
                                        Text("${com.goldtech.app.core.utils.formatNumber(item.quantity)} × ${formatToman(item.product.priceToman)}", style = MaterialTheme.typography.labelSmall, color = GoldDark)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                HorizontalDivider(color = OutlineSoft)
                                Spacer(Modifier.height(8.dp))
                                SummaryRow("جمع اقلام", formatToman(state.subtotal))
                                Spacer(Modifier.height(4.dp))
                                SummaryRow("ارسال", if (state.shipping == 0L) "رایگان" else formatToman(state.shipping))
                                Spacer(Modifier.height(4.dp))
                                SummaryRow("قابل پرداخت", formatToman(state.total), emphasize = true)
                            }
                        }
                    }

                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Verified, null, tint = GoldDark, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("درگاه پرداخت آزمایشی", style = MaterialTheme.typography.titleMedium)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "این نسخه از درگاه شبیه‌سازی‌شده استفاده می‌کند و هیچ مبلغ واقعی کسر نمی‌شود. برای آزمایش هر دو مسیر، نتیجه پرداخت را انتخاب کنید.",
                                    style = MaterialTheme.typography.bodySmall, color = MutedText
                                )
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GoldChip(
                                        label = "پرداخت موفق (شبیه‌سازی)", selected = state.simulateSuccess,
                                        onClick = { viewModel.setSimulateSuccess(true) }, icon = Icons.Rounded.CheckCircle
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GoldChip(
                                        label = "پرداخت ناموفق (شبیه‌سازی)", selected = !state.simulateSuccess,
                                        onClick = { viewModel.setSimulateSuccess(false) }, icon = Icons.Rounded.ErrorOutline
                                    )
                                }
                            }
                        }
                    }

                    if (error != null) {
                        item { ErrorBanner(message = error ?: "", onDismiss = viewModel::clearError) }
                    }
                    item { Spacer(Modifier.height(6.dp)) }
                }

                Surface(color = SurfaceWhite, shadowElevation = 10.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("مبلغ قابل پرداخت", style = MaterialTheme.typography.bodyMedium, color = MutedText)
                            Text(formatToman(state.total), style = MaterialTheme.typography.titleLarge, color = GoldDark, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        GoldGradientButton(
                            text = if (state.simulateSuccess) "پرداخت و ثبت سفارش" else "آزمایش پرداخت ناموفق",
                            onClick = viewModel::placeOrder,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = state.items.isNotEmpty() && state.selectedAddress != null,
                            loading = state.placing
                        )
                    }
                }
            }
        }
    }
}
