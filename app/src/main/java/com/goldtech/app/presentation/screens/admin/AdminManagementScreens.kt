package com.goldtech.app.presentation.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.goldtech.app.core.utils.formatTomanShort
import com.goldtech.app.core.utils.toPersianDigits
import com.goldtech.app.domain.model.Listing
import com.goldtech.app.domain.model.ListingStatus
import com.goldtech.app.domain.model.Order
import com.goldtech.app.domain.model.OrderStatus
import com.goldtech.app.domain.model.ServiceRequest
import com.goldtech.app.domain.model.ServiceStatus
import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.domain.usecase.OrderWorkflow
import com.goldtech.app.presentation.components.EmptyState
import com.goldtech.app.presentation.components.ErrorBanner
import com.goldtech.app.presentation.components.GoldCard
import com.goldtech.app.presentation.components.GoldChip
import com.goldtech.app.presentation.components.GoldImage
import com.goldtech.app.presentation.components.GoldOutlinedButton
import com.goldtech.app.presentation.components.GoldTextField
import com.goldtech.app.presentation.components.InfoBanner
import com.goldtech.app.presentation.components.ScreenHeader
import com.goldtech.app.presentation.components.StatusBadge
import com.goldtech.app.presentation.theme.CreamBackground
import com.goldtech.app.presentation.theme.CreamDeep
import com.goldtech.app.presentation.theme.ErrorRed
import com.goldtech.app.presentation.theme.GoldDark
import com.goldtech.app.presentation.theme.GoldPrimary
import com.goldtech.app.presentation.theme.GoldSoft
import com.goldtech.app.presentation.theme.InkText
import com.goldtech.app.presentation.theme.MutedText
import com.goldtech.app.presentation.theme.SuccessGreen
import com.goldtech.app.presentation.theme.badgeColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminOrdersScreen(onBack: () -> Unit, viewModel: AdminViewModel = hiltViewModel()) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(message) { val m = message; if (m != null) { snackbarHostState.showSnackbar(m); viewModel.clearMessage() } }
    if (currentUser?.role != UserRole.ADMIN) { if (currentUser != null) AdminAccessDenied(onBack); return }

    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)) {
            ScreenHeader(title = "مدیریت سفارش‌ها", subtitle = "پردازش، ارسال و تحویل سفارش‌های مشتریان", onBack = onBack)
            if (orders.isEmpty()) {
                EmptyState(icon = Icons.Rounded.Description, title = "سفارشی ثبت نشده است", subtitle = "سفارش‌های جدید مشتریان در این بخش نمایش داده می‌شوند.", modifier = Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(orders, key = { it.id }) { order ->
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("سفارش ${order.trackingCode}", style = MaterialTheme.typography.titleMedium)
                                        Text(formatJalaliDateTime(order.createdAt), style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    }
                                    StatusBadge(order.status.title, order.status.badgeColors())
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("${formatNumber(order.items.sumOf { it.quantity })} قلم کالا • ${formatToman(order.total)}", style = MaterialTheme.typography.bodyMedium, color = InkText)
                                order.items.take(2).forEach { item ->
                                    Text("• ${item.name} (${formatNumber(item.quantity)} عدد)", style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 1)
                                }
                                if (order.address != null) {
                                    Spacer(Modifier.height(4.dp))
                                    Text("تحویل به: ${order.address?.recipientName.orEmpty()} • ${order.address?.city.orEmpty()}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                }
                                Spacer(Modifier.height(8.dp))
                                StatusBadge("پرداخت: ${order.paymentStatus.title}", order.paymentStatus.badgeColors())
                                Spacer(Modifier.height(8.dp))
                                val targets = when (order.status) {
                                    OrderStatus.PAID -> listOf(OrderStatus.PROCESSING, OrderStatus.CANCELLED)
                                    OrderStatus.PROCESSING -> listOf(OrderStatus.SHIPPED, OrderStatus.CANCELLED)
                                    OrderStatus.SHIPPED -> listOf(OrderStatus.DELIVERED)
                                    else -> emptyList()
                                }
                                if (targets.isEmpty()) {
                                    Text(
                                        when (order.status) {
                                            OrderStatus.PAYMENT_FAILED -> "این سفارش پرداخت ناموفق دارد و قابل پردازش نیست."
                                            OrderStatus.DELIVERED -> "این سفارش تحویل شده است."
                                            OrderStatus.CANCELLED -> "این سفارش لغو شده است."
                                            else -> "وضعیت نهایی است."
                                        },
                                        style = MaterialTheme.typography.bodySmall, color = MutedText
                                    )
                                } else {
                                    Text("تغییر وضعیت:", style = MaterialTheme.typography.labelSmall, color = MutedText)
                                    Spacer(Modifier.height(4.dp))
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        targets.forEach { target ->
                                            GoldChip(
                                                label = when (target) {
                                                    OrderStatus.PROCESSING -> "شروع پردازش"
                                                    OrderStatus.SHIPPED -> "ارسال شد"
                                                    OrderStatus.DELIVERED -> "تحویل شد"
                                                    OrderStatus.CANCELLED -> "لغو سفارش"
                                                    else -> target.title
                                                },
                                                selected = false,
                                                onClick = { if (OrderWorkflow.canAdminTransition(order.status, target)) viewModel.updateOrderStatus(order, target) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(18.dp)) }
                }
            }
        }
    }
}

@Composable
fun AdminServicesScreen(
    onBack: () -> Unit,
    onServiceDetail: (String) -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val requests by viewModel.requests.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var rejectTarget by remember { mutableStateOf<ServiceRequest?>(null) }
    var rejectReason by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(message) { val m = message; if (m != null) { snackbarHostState.showSnackbar(m); viewModel.clearMessage() } }
    if (currentUser?.role != UserRole.ADMIN) { if (currentUser != null) AdminAccessDenied(onBack); return }

    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)) {
            ScreenHeader(title = "همه درخواست‌های خدمات", subtitle = "نظارت بر گردش کار خدمات و رد موارد نامعتبر", onBack = onBack)
            if (requests.isEmpty()) {
                EmptyState(icon = Icons.Rounded.Description, title = "درخواستی ثبت نشده است", subtitle = "درخواست‌های ثبت‌شده مشتریان در این بخش نمایش داده می‌شوند.", modifier = Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(requests, key = { it.id }) { request ->
                        GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { onServiceDetail(request.id) }) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(color = GoldSoft, shape = RoundedCornerShape(50)) {
                                        Text(request.serviceCategoryName.ifBlank { "خدمات" }, style = MaterialTheme.typography.labelSmall, color = GoldDark, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                                    }
                                    Spacer(Modifier.weight(1f))
                                    StatusBadge(request.status.title, request.status.badgeColors())
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("${request.equipmentType} • ${request.brand} ${request.model}", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(3.dp))
                                Text(request.problemDescription, style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 2)
                                Spacer(Modifier.height(6.dp))
                                Text("ثبت: ${formatJalaliDateTime(request.createdAt)}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                if (request.technicianName != null) {
                                    Text("تکنسین: ${request.technicianName}", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                                }
                                if (request.rejectionReason != null) {
                                    Spacer(Modifier.height(6.dp))
                                    ErrorBanner("دلیل رد: ${request.rejectionReason}")
                                }
                                if (request.status == ServiceStatus.PENDING) {
                                    Spacer(Modifier.height(8.dp))
                                    GoldOutlinedButton(
                                        text = "رد درخواست", onClick = { rejectTarget = request; rejectReason = "" },
                                        modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.Close
                                    )
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(18.dp)) }
                }
            }
        }
    }

    rejectTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            title = { Text("رد درخواست خدمات") },
            text = {
                Column {
                    Text("دلیل رد برای مشتری ارسال می‌شود.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Spacer(Modifier.height(8.dp))
                    GoldTextField(rejectReason, { rejectReason = it }, "دلیل رد", singleLine = false, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.rejectRequest(target, rejectReason); rejectTarget = null }) { Text("رد درخواست", color = ErrorRed) }
            },
            dismissButton = { TextButton(onClick = { rejectTarget = null }) { Text("انصراف", color = MutedText) } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminListingsScreen(onBack: () -> Unit, viewModel: AdminViewModel = hiltViewModel()) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allListings by viewModel.allListings.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var rejectTarget by remember { mutableStateOf<Listing?>(null) }
    var rejectReason by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(message) { val m = message; if (m != null) { snackbarHostState.showSnackbar(m); viewModel.clearMessage() } }
    if (currentUser?.role != UserRole.ADMIN) { if (currentUser != null) AdminAccessDenied(onBack); return }
    val pending = allListings.filter { it.status == ListingStatus.PENDING }

    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)) {
            ScreenHeader(title = "مدیریت آگهی‌های دست‌دوم", subtitle = "بررسی و تأیید آگهی‌ها پیش از انتشار عمومی", onBack = onBack)
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Text("در انتظار تأیید (${toPersianDigits(pending.size.toString())})", style = MaterialTheme.typography.titleLarge) }
                if (pending.isEmpty()) {
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text("آگهی جدیدی در انتظار تأیید نیست.", style = MaterialTheme.typography.bodyMedium, color = MutedText, modifier = Modifier.padding(16.dp))
                        }
                    }
                } else {
                    items(pending, key = { it.id }) { listing ->
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    GoldImage(model = listing.mainImage, contentDescription = listing.title, modifier = Modifier.size(88.dp), shape = RoundedCornerShape(14.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(listing.title, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                                        Text("${listing.sellerName} • ${listing.sellerPhone.toPersianDigits()}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                        Text("${listing.category} • ${listing.brand} ${listing.model} • ${toPersianDigits(listing.year.toString())}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                        Text("${listing.city} • وضعیت کالا: ${listing.condition}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                        Text(formatToman(listing.priceToman), style = MaterialTheme.typography.labelMedium, color = GoldDark, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(listing.description, style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 3)
                                if (listing.images.size > 1) {
                                    Spacer(Modifier.height(6.dp))
                                    Text("${formatNumber(listing.images.size)} تصویر بارگذاری شده است.", style = MaterialTheme.typography.labelSmall, color = GoldDark)
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GoldChip("تأیید و انتشار", false, { viewModel.reviewListing(listing.id, true, "") }, modifier = Modifier.weight(1f), icon = Icons.Rounded.CheckCircle)
                                    GoldChip("رد آگهی", false, { rejectTarget = listing; rejectReason = "" }, modifier = Modifier.weight(1f), icon = Icons.Rounded.Close)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(6.dp)) }
                item { Text("همه آگهی‌ها (${toPersianDigits(allListings.size.toString())})", style = MaterialTheme.typography.titleLarge) }
                items(allListings, key = { "all_${it.id}" }) { listing ->
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GoldImage(model = listing.mainImage, contentDescription = listing.title, modifier = Modifier.size(64.dp), shape = RoundedCornerShape(12.dp))
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(listing.title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text("${listing.sellerName} • ${formatToman(listing.priceToman)}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    Text("${formatNumber(listing.viewsCount)} بازدید • ${formatJalaliDateTime(listing.createdAt)}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                }
                                StatusBadge(listing.status.title, listing.status.badgeColors())
                            }
                            if (listing.status == ListingStatus.REJECTED && !listing.rejectionReason.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                ErrorBanner("دلیل رد: ${listing.rejectionReason}")
                            }
                            if (listing.status == ListingStatus.APPROVED) {
                                Spacer(Modifier.height(8.dp))
                                GoldOutlinedButton(text = "بایگانی آگهی", onClick = { viewModel.archiveListing(listing.id) }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(18.dp)) }
            }
        }
    }

    rejectTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { rejectTarget = null },
            title = { Text("رد آگهی «${target.title}»") },
            text = {
                Column {
                    Text("دلیل رد برای فروشنده نمایش داده می‌شود.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Spacer(Modifier.height(8.dp))
                    GoldTextField(rejectReason, { rejectReason = it }, "دلیل رد آگهی", singleLine = false, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.reviewListing(target.id, false, rejectReason); rejectTarget = null }) { Text("رد آگهی", color = ErrorRed) }
            },
            dismissButton = { TextButton(onClick = { rejectTarget = null }) { Text("انصراف", color = MutedText) } }
        )
    }
}

@Composable
fun AdminAnalyticsScreen(onBack: () -> Unit, viewModel: AdminViewModel = hiltViewModel()) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val requests by viewModel.requests.collectAsStateWithLifecycle()
    val listings by viewModel.allListings.collectAsStateWithLifecycle()
    if (currentUser?.role != UserRole.ADMIN) { if (currentUser != null) AdminAccessDenied(onBack); return }
    LaunchedEffect(Unit) { viewModel.refreshStats() }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        ScreenHeader(title = "تحلیل‌های کسب‌وکار", subtitle = "نمای کلی فروش، خدمات و بازار دست‌دوم", onBack = onBack)
        val avgOrder = if (stats.paidOrders > 0) stats.totalRevenue / stats.paidOrders else 0L
        val completionRate = if (stats.totalServiceRequests > 0) stats.completedServiceRequests * 100 / stats.totalServiceRequests else 0
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnalyticsKpi("درآمد کل", formatTomanShort(stats.totalRevenue), Modifier.weight(1f))
                    AnalyticsKpi("میانگین هر سفارش", formatTomanShort(avgOrder), Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnalyticsKpi("نرخ تکمیل خدمات", "${toPersianDigits(completionRate.toString())}٪", Modifier.weight(1f))
                    AnalyticsKpi("کاربران فعال", formatNumber(stats.totalUsers), Modifier.weight(1f))
                }
            }
            item {
                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("سفارش‌ها بر اساس وضعیت", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        val maxCount = (OrderStatus.entries.maxOfOrNull { status -> orders.count { it.status == status } } ?: 0).coerceAtLeast(1)
                        OrderStatus.entries.forEach { status ->
                            val count = orders.count { it.status == status }
                            BarRow(label = status.title, value = count, max = maxCount, valueText = formatNumber(count), color = status.badgeColors().content)
                        }
                    }
                }
            }
            item {
                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("ارزش فروش بر اساس دسته‌بندی", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text("تخمین بر پایه قیمت فعلی × تعداد فروش هر محصول", style = MaterialTheme.typography.bodySmall, color = MutedText)
                        Spacer(Modifier.height(10.dp))
                        val byCategory = products.groupBy { it.categoryName.ifBlank { "سایر" } }
                            .map { (name, list) -> name to list.sumOf { it.priceToman * it.salesCount } }
                            .sortedByDescending { it.second }.take(6)
                        val maxValue = (byCategory.maxOfOrNull { it.second } ?: 1L).coerceAtLeast(1L)
                        byCategory.forEach { (name, value) ->
                            BarRowLong(label = name, value = value, max = maxValue, valueText = formatTomanShort(value), color = GoldPrimary)
                        }
                    }
                }
            }
            item {
                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("درخواست‌های خدمات بر اساس وضعیت", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        val maxCount = (ServiceStatus.entries.maxOfOrNull { status -> requests.count { it.status == status } } ?: 0).coerceAtLeast(1)
                        ServiceStatus.entries.forEach { status ->
                            val count = requests.count { it.status == status }
                            BarRow(label = status.title, value = count, max = maxCount, valueText = formatNumber(count), color = status.badgeColors().content)
                        }
                    }
                }
            }
            item {
                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("وضعیت آگهی‌های بازار دست‌دوم", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(10.dp))
                        val maxCount = (ListingStatus.entries.maxOfOrNull { status -> listings.count { it.status == status } } ?: 0).coerceAtLeast(1)
                        ListingStatus.entries.forEach { status ->
                            val count = listings.count { it.status == status }
                            BarRow(label = status.title, value = count, max = maxCount, valueText = formatNumber(count), color = status.badgeColors().content)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(18.dp)) }
        }
    }
}

@Composable
private fun AnalyticsKpi(label: String, value: String, modifier: Modifier = Modifier) {
    GoldCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedText)
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = GoldDark, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun BarRow(label: String, value: Int, max: Int, valueText: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MutedText, modifier = Modifier.width(112.dp), maxLines = 1)
        Box(modifier = Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(50)).background(CreamDeep)) {
            if (value > 0) {
                Box(modifier = Modifier.fillMaxWidth((value.toFloat() / max).coerceIn(0.04f, 1f)).height(12.dp).clip(RoundedCornerShape(50)).background(color))
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(valueText, style = MaterialTheme.typography.labelSmall, color = InkText, modifier = Modifier.width(44.dp))
    }
}

@Composable
private fun BarRowLong(label: String, value: Long, max: Long, valueText: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MutedText, modifier = Modifier.width(100.dp), maxLines = 1)
        Box(modifier = Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(50)).background(CreamDeep)) {
            if (value > 0) {
                Box(modifier = Modifier.fillMaxWidth((value.toFloat() / max).coerceIn(0.04f, 1f)).height(12.dp).clip(RoundedCornerShape(50)).background(color))
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(valueText, style = MaterialTheme.typography.labelSmall, color = InkText, modifier = Modifier.width(88.dp))
    }
}

@Composable
fun AdminReportsScreen(onBack: () -> Unit, viewModel: AdminViewModel = hiltViewModel()) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    if (currentUser?.role != UserRole.ADMIN) { if (currentUser != null) AdminAccessDenied(onBack); return }
    LaunchedEffect(Unit) { viewModel.refreshStats() }
    val failedPayments = payments.count { it.status.name == "FAILED" }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        ScreenHeader(title = "گزارش‌ها و لاگ عملیات", subtitle = "خلاصه عملکرد فروش، خدمات و بازار", onBack = onBack)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                ReportCard("گزارش فروش و پرداخت", listOf(
                    "کل سفارش‌ها" to formatNumber(stats.totalOrders),
                    "سفارش‌های پرداخت‌شده" to formatNumber(stats.paidOrders),
                    "تراکنش‌های ناموفق" to formatNumber(failedPayments),
                    "درآمد کل" to formatToman(stats.totalRevenue)
                ))
            }
            item {
                ReportCard("گزارش خدمات", listOf(
                    "کل درخواست‌ها" to formatNumber(stats.totalServiceRequests),
                    "در انتظار تکنسین" to formatNumber(stats.pendingServiceRequests),
                    "در حال انجام" to formatNumber(stats.activeServiceRequests),
                    "تکمیل‌شده" to formatNumber(stats.completedServiceRequests)
                ))
            }
            item {
                ReportCard("گزارش بازار دست‌دوم", listOf(
                    "کل آگهی‌ها" to formatNumber(stats.totalListings),
                    "در انتظار تأیید" to formatNumber(stats.pendingListings),
                    "منتشرشده" to formatNumber(stats.approvedListings)
                ))
            }
            item {
                ReportCard("گزارش کاربران و تکنسین‌ها", listOf(
                    "کل کاربران" to formatNumber(stats.totalUsers),
                    "مشتریان" to formatNumber(stats.totalCustomers),
                    "تکنسین‌ها" to formatNumber(stats.totalTechnicians),
                    "تکنسین در انتظار تأیید" to formatNumber(stats.pendingTechnicians),
                    "محصولات با موجودی کم" to formatNumber(stats.lowStockProducts)
                ))
            }
            item {
                InfoBanner("گزارش‌های بالا از داده‌های محلی اپلیکیشن محاسبه می‌شوند. در حالت متصل به Supabase، همین شاخص‌ها از نماها و توابع امن پایگاه داده خوانده می‌شوند.")
            }
            item { Text("ثبت رویدادهای حساس (Audit Log)", style = MaterialTheme.typography.titleLarge) }
            if (auditLogs.isEmpty()) {
                item {
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Text("رویدادی ثبت نشده است.", style = MaterialTheme.typography.bodyMedium, color = MutedText, modifier = Modifier.padding(16.dp))
                    }
                }
            } else {
                items(auditLogs, key = { it.id }) { log ->
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(34.dp).clip(CircleShape).background(GoldSoft), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Description, null, tint = GoldDark, modifier = Modifier.size(17.dp))
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(log.action, style = MaterialTheme.typography.labelMedium, color = GoldDark, fontWeight = FontWeight.Bold)
                                    Text("${log.actorName} • ${log.entityType} / ${log.entityId}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                }
                                Text(formatJalaliDateTime(log.createdAt), style = MaterialTheme.typography.labelSmall, color = MutedText)
                            }
                            if (log.metadata.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(log.metadata, style = MaterialTheme.typography.bodySmall, color = InkText)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(18.dp)) }
        }
    }
}

@Composable
private fun ReportCard(title: String, rows: List<Pair<String, String>>) {
    GoldCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            rows.forEach { (label, value) ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, style = MaterialTheme.typography.bodyMedium, color = MutedText)
                    Text(value, style = MaterialTheme.typography.labelMedium, color = InkText, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
