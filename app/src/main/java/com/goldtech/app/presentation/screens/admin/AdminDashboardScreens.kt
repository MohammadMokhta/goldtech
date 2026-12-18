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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldtech.app.core.utils.formatNumber
import com.goldtech.app.core.utils.formatRating
import com.goldtech.app.core.utils.formatToman
import com.goldtech.app.core.utils.formatTomanShort
import com.goldtech.app.core.utils.initialsOf
import com.goldtech.app.core.utils.toPersianDigits
import com.goldtech.app.domain.model.Product
import com.goldtech.app.domain.model.TechnicianDocument
import com.goldtech.app.domain.model.TechnicianProfile
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.domain.model.VerificationStatus
import com.goldtech.app.presentation.components.EmptyState
import com.goldtech.app.presentation.components.ErrorBanner
import com.goldtech.app.presentation.components.GoldCard
import com.goldtech.app.presentation.components.GoldChip
import com.goldtech.app.presentation.components.GoldGradientButton
import com.goldtech.app.presentation.components.GoldImage
import com.goldtech.app.presentation.components.GoldOutlinedButton
import com.goldtech.app.presentation.components.GoldTextField
import com.goldtech.app.presentation.components.InfoBanner
import com.goldtech.app.presentation.components.LoadingView
import com.goldtech.app.presentation.components.ScreenHeader
import com.goldtech.app.presentation.components.StatusBadge
import com.goldtech.app.presentation.theme.CreamBackground
import com.goldtech.app.presentation.theme.ErrorRed
import com.goldtech.app.presentation.theme.ErrorSoft
import com.goldtech.app.presentation.theme.GoldDark
import com.goldtech.app.presentation.theme.GoldPrimary
import com.goldtech.app.presentation.theme.GoldSoft
import com.goldtech.app.presentation.theme.InkText
import com.goldtech.app.presentation.theme.MutedText
import com.goldtech.app.presentation.theme.SuccessGreen
import com.goldtech.app.presentation.theme.SurfaceWhite
import com.goldtech.app.presentation.theme.WarningAmber
import com.goldtech.app.presentation.theme.WarningSoft
import com.goldtech.app.presentation.theme.badgeColors

@Composable
fun AdminAccessDenied(onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        ScreenHeader(title = "پنل مدیریت", onBack = onBack)
        EmptyState(
            icon = Icons.Rounded.Lock,
            title = "دسترسی غیرمجاز",
            subtitle = "این بخش فقط برای مدیر سیستم قابل دسترسی است.",
            actionText = "بازگشت", onAction = onBack, modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun AdminDashboardScreen(
    onBack: () -> Unit,
    onUsers: () -> Unit,
    onTechnicians: () -> Unit,
    onProducts: () -> Unit,
    onOrders: () -> Unit,
    onServices: () -> Unit,
    onListings: () -> Unit,
    onAnalytics: () -> Unit,
    onReports: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    if (currentUser?.role != UserRole.ADMIN) {
        if (currentUser != null) AdminAccessDenied(onBack)
        return
    }
    LaunchedEffect(Unit) { viewModel.refreshStats() }

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        ScreenHeader(title = "پنل مدیریت گلدتک", subtitle = "${currentUser?.fullName.orEmpty()} • مدیر سیستم", onBack = onBack)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminMetricCard("درآمد کل", formatTomanShort(stats.totalRevenue), Icons.Rounded.Analytics, Modifier.weight(1f))
                    AdminMetricCard("سفارش‌های موفق", formatNumber(stats.paidOrders), Icons.Rounded.ReceiptLong, Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminMetricCard("کاربران", formatNumber(stats.totalUsers), Icons.Rounded.Group, Modifier.weight(1f))
                    AdminMetricCard("درخواست‌های خدمات", formatNumber(stats.totalServiceRequests), Icons.Rounded.Engineering, Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AdminMetricCard("محصولات فعال", formatNumber(stats.totalProducts), Icons.Rounded.Inventory2, Modifier.weight(1f))
                    AdminMetricCard("آگهی‌های بازار", formatNumber(stats.totalListings), Icons.Rounded.Sell, Modifier.weight(1f))
                }
            }
            if (stats.pendingTechnicians > 0 || stats.pendingListings > 0 || stats.pendingServiceRequests > 0) {
                item {
                    GoldCard(modifier = Modifier.fillMaxWidth(), containerColor = WarningSoft) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("موارد در انتظار بررسی", style = MaterialTheme.typography.titleMedium, color = WarningAmber)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "تکنسین در انتظار تأیید: ${formatNumber(stats.pendingTechnicians)} • آگهی در انتظار تأیید: ${formatNumber(stats.pendingListings)} • درخواست خدمات در انتظار: ${formatNumber(stats.pendingServiceRequests)}",
                                style = MaterialTheme.typography.bodySmall, color = InkText
                            )
                        }
                    }
                }
            }
            item { Text("مدیریت بخش‌ها", style = MaterialTheme.typography.titleLarge) }
            item {
                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        AdminMenuRow("کاربران و نقش‌ها", "مشاهده کاربران و تغییر نقش دسترسی", Icons.Rounded.Group, onUsers)
                        AdminMenuRow("تکنسین‌ها و احراز هویت", "بررسی مدارک و تأیید یا رد تکنسین‌ها", Icons.Rounded.Engineering, onTechnicians, badge = stats.pendingTechnicians)
                        AdminMenuRow("محصولات و موجودی", "مدیریت کاتالوگ، قیمت، موجودی و فعال‌بودن", Icons.Rounded.Inventory2, onProducts, badge = stats.lowStockProducts.takeIf { it > 0 })
                        AdminMenuRow("سفارش‌ها", "تغییر وضعیت پردازش، ارسال و تحویل", Icons.Rounded.ReceiptLong, onOrders)
                        AdminMenuRow("درخواست‌های خدمات", "بررسی درخواست‌ها و رد موارد نامعتبر", Icons.Rounded.Engineering, onServices, badge = stats.pendingServiceRequests)
                        AdminMenuRow("آگهی‌های دست‌دوم", "تأیید یا رد آگهی‌های در انتظار انتشار", Icons.Rounded.Sell, onListings, badge = stats.pendingListings)
                    }
                }
            }
            item {
                GoldCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        AdminMenuRow("تحلیل‌های کسب‌وکار", "نمودار فروش، وضعیت سفارش‌ها و خدمات", Icons.Rounded.Analytics, onAnalytics)
                        AdminMenuRow("گزارش‌ها و لاگ عملیات", "خلاصه گزارش‌ها و ثبت رویدادهای حساس", Icons.Rounded.Description, onReports)
                    }
                }
            }
            item {
                InfoBanner("پرداخت‌ها در نسخه نمایشی شبیه‌سازی می‌شوند. در نسخه تولید، تأیید پرداخت باید فقط از طریق وب‌هوک سرور و توابع امن Supabase انجام شود.")
            }
            item { Spacer(Modifier.height(18.dp)) }
        }
    }
}

@Composable
private fun AdminMetricCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    GoldCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(GoldSoft), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = GoldDark, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = MutedText)
            }
            Spacer(Modifier.height(10.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = GoldDark, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun AdminMenuRow(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit, badge: Int? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(CreamBackground), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = GoldDark, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedText)
        }
        if (badge != null && badge > 0) {
            Surface(color = GoldPrimary, shape = RoundedCornerShape(50)) {
                Text(toPersianDigits(badge.toString()), color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
            }
        }
        Text("‹", style = MaterialTheme.typography.titleLarge, color = GoldPrimary, modifier = Modifier.padding(start = 6.dp))
    }
}

@Composable
fun AdminUsersScreen(onBack: () -> Unit, viewModel: AdminViewModel = hiltViewModel()) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val users by viewModel.users.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(message) { val m = message; if (m != null) { snackbarHostState.showSnackbar(m); viewModel.clearMessage() } }
    if (currentUser?.role != UserRole.ADMIN) { if (currentUser != null) AdminAccessDenied(onBack); return }

    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)) {
            ScreenHeader(title = "کاربران و نقش‌ها", subtitle = "${toPersianDigits(users.size.toString())} کاربر ثبت‌شده", onBack = onBack)
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(users, key = { it.id }) { user ->
                    UserAdminCard(user = user, isSelf = user.id == currentUser?.id, onRole = { viewModel.setRole(user.id, it) })
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun UserAdminCard(user: User, isSelf: Boolean, onRole: (UserRole) -> Unit) {
    GoldCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(GoldSoft), contentAlignment = Alignment.Center) {
                    Text(initialsOf(user.fullName), style = MaterialTheme.typography.titleSmall, color = GoldDark, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(user.fullName, style = MaterialTheme.typography.titleMedium)
                        if (isSelf) {
                            Spacer(Modifier.width(6.dp))
                            Text("(شما)", style = MaterialTheme.typography.labelSmall, color = MutedText)
                        }
                    }
                    Text("${user.phone.toPersianDigits()}${if (user.email.isNotBlank()) " • ${user.email}" else ""}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                }
                StatusBadge(user.role.title, user.role.adminBadgeColors())
            }
            Spacer(Modifier.height(10.dp))
            Text("تغییر نقش دسترسی", style = MaterialTheme.typography.labelSmall, color = MutedText)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(UserRole.CUSTOMER, UserRole.TECHNICIAN, UserRole.ADMIN).forEach { role ->
                    GoldChip(role.title, user.role == role, { if (!isSelf && user.role != role) onRole(role) })
                }
            }
            if (user.role == UserRole.TECHNICIAN) {
                Spacer(Modifier.height(6.dp))
                Text("توجه: تکنسین فقط پس از تأیید مدارک می‌تواند درخواست خدمات بپذیرد.", style = MaterialTheme.typography.labelSmall, color = MutedText)
            }
        }
    }
}

private fun UserRole.adminBadgeColors(): com.goldtech.app.presentation.theme.BadgeColors = when (this) {
    UserRole.ADMIN -> com.goldtech.app.presentation.theme.BadgeColors(GoldDark, GoldSoft)
    UserRole.TECHNICIAN -> com.goldtech.app.presentation.theme.BadgeColors(com.goldtech.app.presentation.theme.InfoBlue, com.goldtech.app.presentation.theme.InfoSoft)
    UserRole.CUSTOMER -> com.goldtech.app.presentation.theme.BadgeColors(SuccessGreen, com.goldtech.app.presentation.theme.SuccessSoft)
    UserRole.GUEST -> com.goldtech.app.presentation.theme.BadgeColors(MutedText, CreamBackground)
}

@Composable
fun AdminTechniciansScreen(onBack: () -> Unit, viewModel: AdminViewModel = hiltViewModel()) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val pending by viewModel.pendingTechnicians.collectAsStateWithLifecycle()
    val all by viewModel.allTechnicians.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var rejectTarget by remember { mutableStateOf<TechnicianProfile?>(null) }
    var rejectReason by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(message) { val m = message; if (m != null) { snackbarHostState.showSnackbar(m); viewModel.clearMessage() } }
    if (currentUser?.role != UserRole.ADMIN) { if (currentUser != null) AdminAccessDenied(onBack); return }

    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)) {
            ScreenHeader(title = "تکنسین‌ها و احراز هویت", subtitle = "بررسی مدارک و تأیید صلاحیت حرفه‌ای", onBack = onBack)
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { Text("در انتظار بررسی (${toPersianDigits(pending.size.toString())})", style = MaterialTheme.typography.titleLarge) }
                if (pending.isEmpty()) {
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text("در حال حاضر درخواست تأیید تکنسینی وجود ندارد.", style = MaterialTheme.typography.bodyMedium, color = MutedText, modifier = Modifier.padding(16.dp))
                        }
                    }
                } else {
                    items(pending, key = { it.userId }) { profile ->
                        val docs by produceState(initialValue = emptyList<TechnicianDocument>(), key1 = profile.userId) {
                            value = viewModel.documentsOf(profile.userId)
                        }
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(46.dp).clip(CircleShape).background(GoldSoft), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Engineering, null, tint = GoldDark)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(profile.fullName, style = MaterialTheme.typography.titleMedium)
                                        Text("${profile.specialty} • ${profile.city}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    }
                                    StatusBadge(profile.verificationStatus.title, profile.verificationStatus.badgeColors())
                                }
                                Spacer(Modifier.height(10.dp))
                                TechInfoRow("سابقه کار", "${toPersianDigits(profile.experienceYears.toString())} سال")
                                TechInfoRow("کد ملی", profile.nationalId.toPersianDigits())
                                TechInfoRow("شماره پروانه / گواهی", profile.licenseNumber)
                                TechInfoRow("تلفن", profile.phone.toPersianDigits())
                                if (profile.bio.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(profile.bio, style = MaterialTheme.typography.bodySmall, color = MutedText)
                                }
                                Spacer(Modifier.height(10.dp))
                                Text("مدارک بارگذاری‌شده (${toPersianDigits(docs.size.toString())})", style = MaterialTheme.typography.labelMedium, color = MutedText)
                                Spacer(Modifier.height(6.dp))
                                if (docs.isEmpty()) {
                                    Text("مدرکی برای نمایش وجود ندارد.", style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                                } else {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(docs, key = { it.id }) { doc ->
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                GoldImage(model = doc.fileUri, contentDescription = doc.title, modifier = Modifier.size(108.dp), shape = RoundedCornerShape(14.dp))
                                                Text(doc.title, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 3.dp))
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GoldGradientButton(
                                        text = "تأیید تکنسین", onClick = { viewModel.reviewTechnician(profile.userId, true, "") },
                                        modifier = Modifier.weight(1f), icon = Icons.Rounded.CheckCircle
                                    )
                                    GoldOutlinedButton(
                                        text = "رد مدارک", onClick = { rejectTarget = profile; rejectReason = "" },
                                        modifier = Modifier.weight(1f), icon = Icons.Rounded.Close
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(6.dp)) }
                item { Text("همه تکنسین‌ها (${toPersianDigits(all.size.toString())})", style = MaterialTheme.typography.titleLarge) }
                if (all.isEmpty()) {
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Text("هنوز تکنسینی ثبت‌نام نکرده است.", style = MaterialTheme.typography.bodyMedium, color = MutedText, modifier = Modifier.padding(16.dp))
                        }
                    }
                } else {
                    items(all, key = { it.userId }) { profile ->
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(profile.fullName, style = MaterialTheme.typography.titleSmall)
                                        Text("${profile.specialty} • ${profile.city} • ${toPersianDigits(profile.completedJobs.toString())} کار تکمیل‌شده", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    }
                                    StatusBadge(profile.verificationStatus.title, profile.verificationStatus.badgeColors())
                                }
                                if (profile.verificationStatus == VerificationStatus.REJECTED && !profile.rejectionReason.isNullOrBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    ErrorBanner("دلیل رد: ${profile.rejectionReason}")
                                }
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
            title = { Text("رد مدارک ${target.fullName}") },
            text = {
                Column {
                    Text("دلیل رد را بنویسید تا برای تکنسین نمایش داده شود.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Spacer(Modifier.height(8.dp))
                    GoldTextField(rejectReason, { rejectReason = it }, "دلیل رد مدارک", singleLine = false, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.reviewTechnician(target.userId, false, rejectReason)
                    rejectTarget = null
                }) { Text("رد مدارک", color = ErrorRed) }
            },
            dismissButton = { TextButton(onClick = { rejectTarget = null }) { Text("انصراف", color = MutedText) } }
        )
    }
}

@Composable
private fun TechInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MutedText, modifier = Modifier.width(130.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, color = InkText, modifier = Modifier.weight(1f))
    }
}

@Composable
fun AdminProductsScreen(
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (String) -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(message) { val m = message; if (m != null) { snackbarHostState.showSnackbar(m); viewModel.clearMessage() } }
    if (currentUser?.role != UserRole.ADMIN) { if (currentUser != null) AdminAccessDenied(onBack); return }

    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)) {
            ScreenHeader(title = "مدیریت محصولات", subtitle = "موجودی، قیمت و وضعیت نمایش محصولات", onBack = onBack)
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    GoldGradientButton(text = "افزودن محصول جدید", onClick = onAdd, modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.Add)
                }
                items(products, key = { it.id }) { product ->
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GoldImage(model = product.mainImage, contentDescription = product.name, modifier = Modifier.size(78.dp), shape = RoundedCornerShape(14.dp))
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(product.name, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                                    Text("${product.categoryName} • ${product.brand} ${product.model}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    Text(formatToman(product.priceToman), style = MaterialTheme.typography.labelMedium, color = GoldDark, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        StatusBadge(if (product.isActive) "فعال" else "غیرفعال", if (product.isActive) com.goldtech.app.presentation.theme.BadgeColors(SuccessGreen, com.goldtech.app.presentation.theme.SuccessSoft) else com.goldtech.app.presentation.theme.BadgeColors(MutedText, CreamBackground))
                                        if (product.stock <= 2) {
                                            Spacer(Modifier.width(6.dp))
                                            StatusBadge(if (product.stock == 0) "ناموجود" else "موجودی کم", com.goldtech.app.presentation.theme.BadgeColors(ErrorRed, ErrorSoft))
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text("موجودی:", style = MaterialTheme.typography.labelMedium, color = MutedText)
                                Spacer(Modifier.width(4.dp))
                                IconButton(onClick = { viewModel.adjustStock(product.id, -1) }, enabled = product.stock > 0) {
                                    Icon(Icons.Rounded.Remove, "کاهش موجودی", tint = if (product.stock > 0) GoldDark else MutedText.copy(alpha = 0.4f))
                                }
                                Text(toPersianDigits(product.stock.toString()), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                IconButton(onClick = { viewModel.adjustStock(product.id, 1) }) {
                                    Icon(Icons.Rounded.Add, "افزایش موجودی", tint = GoldDark)
                                }
                                Spacer(Modifier.weight(1f))
                                GoldChip(if (product.isActive) "نمایش فعال" else "نمایش غیرفعال", product.isActive, { viewModel.setProductActive(product.id, !product.isActive) })
                            }
                            Spacer(Modifier.height(4.dp))
                            GoldOutlinedButton(text = "ویرایش محصول", onClick = { onEdit(product.id) }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                item { Spacer(Modifier.height(18.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminProductFormScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AdminProductFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) {
        if (state.saved) {
            viewModel.consumeSaved()
            onSaved()
        }
    }

    Scaffold(containerColor = CreamBackground) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)) {
            ScreenHeader(title = if (state.editingId == null) "افزودن محصول" else "ویرایش محصول", subtitle = "اطلاعات کاتالوگ فروشگاه گلدتک", onBack = onBack)
            if (!state.loaded) {
                LoadingView(modifier = Modifier.weight(1f))
            } else {
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.error != null) ErrorBanner(state.error ?: "", onDismiss = viewModel::clearError)
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("اطلاعات پایه", style = MaterialTheme.typography.titleMedium)
                            GoldTextField(state.name, viewModel::setName, "نام محصول")
                            Text("دسته‌بندی", style = MaterialTheme.typography.labelMedium, color = MutedText)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                categories.forEach { cat -> GoldChip(cat.name, state.categoryId == cat.id, { viewModel.setCategory(cat.id) }) }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GoldTextField(state.brand, viewModel::setBrand, "برند", modifier = Modifier.weight(1f))
                                GoldTextField(state.model, viewModel::setModel, "مدل", modifier = Modifier.weight(1f))
                            }
                            GoldTextField(state.description, viewModel::setDescription, "توضیحات محصول", singleLine = false, minLines = 3)
                        }
                    }
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("قیمت و موجودی", style = MaterialTheme.typography.titleMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GoldTextField(state.priceText, viewModel::setPrice, "قیمت (تومان)", modifier = Modifier.weight(1.4f))
                                GoldTextField(state.stockText, viewModel::setStock, "موجودی انبار", modifier = Modifier.weight(1f))
                            }
                            GoldTextField(state.specificationsText, viewModel::setSpecs, "مشخصات فنی (هر خط: کلید: مقدار)", placeholder = "توان موتور: ۷.۵ کیلووات\nفشار کاری: ۸ بار", singleLine = false, minLines = 3)
                        }
                    }
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("تصویر محصول", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text("یکی از تصاویر استاندارد گلدتک را انتخاب کنید.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                            Spacer(Modifier.height(8.dp))
                            if (state.image.isNotBlank()) {
                                GoldImage(model = state.image, contentDescription = "تصویر محصول", modifier = Modifier.fillMaxWidth().height(150.dp), shape = RoundedCornerShape(18.dp))
                                Spacer(Modifier.height(8.dp))
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                AdminProductFormViewModel.PRESET_IMAGES.forEach { (file, label) ->
                                    val uri = com.goldtech.app.core.utils.AppConstants.ASSET_BASE + file
                                    GoldChip(label, state.image == uri, { viewModel.setImage(uri) })
                                }
                            }
                        }
                    }
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GoldChip("پیشنهاد ویژه", state.featured, { viewModel.setFeatured(!state.featured) }, modifier = Modifier.weight(1f))
                            GoldChip("فعال در فروشگاه", state.active, { viewModel.setActive(!state.active) }, modifier = Modifier.weight(1f))
                        }
                    }
                    GoldGradientButton(
                        text = if (state.editingId == null) "ثبت محصول" else "ذخیره تغییرات",
                        onClick = viewModel::save, modifier = Modifier.fillMaxWidth(), loading = state.saving
                    )
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}
