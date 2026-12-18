package com.goldtech.app.presentation.screens.profile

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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Warning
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldtech.app.core.utils.formatJalaliDateTime
import com.goldtech.app.core.utils.formatToman
import com.goldtech.app.core.utils.initialsOf
import com.goldtech.app.core.utils.toPersianDigits
import com.goldtech.app.domain.model.Address
import com.goldtech.app.domain.model.NotificationType
import com.goldtech.app.domain.model.PaymentStatus
import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.presentation.components.EmptyState
import com.goldtech.app.presentation.components.ErrorBanner
import com.goldtech.app.presentation.components.GoldCard
import com.goldtech.app.presentation.components.GoldChip
import com.goldtech.app.presentation.components.GoldGradientButton
import com.goldtech.app.presentation.components.GoldOutlinedButton
import com.goldtech.app.presentation.components.GoldTextField
import com.goldtech.app.presentation.components.InfoBanner
import com.goldtech.app.presentation.components.LoadingView
import com.goldtech.app.presentation.components.ProductCard
import com.goldtech.app.presentation.components.ScreenHeader
import com.goldtech.app.presentation.components.StatusBadge
import com.goldtech.app.presentation.theme.CreamBackground
import com.goldtech.app.presentation.theme.CreamDeep
import com.goldtech.app.presentation.theme.ErrorRed
import com.goldtech.app.presentation.theme.ErrorSoft
import com.goldtech.app.presentation.theme.GoldDark
import com.goldtech.app.presentation.theme.GoldPrimary
import com.goldtech.app.presentation.theme.GoldSecondary
import com.goldtech.app.presentation.theme.GoldSoft
import com.goldtech.app.presentation.theme.InkText
import com.goldtech.app.presentation.theme.MutedText
import com.goldtech.app.presentation.theme.OutlineSoft
import com.goldtech.app.presentation.theme.SurfaceWhite
import com.goldtech.app.presentation.theme.badgeColors

@Composable
fun ProfileScreen(
    isGuest: Boolean,
    onRequireLogin: () -> Unit,
    onEditProfile: () -> Unit,
    onOrders: () -> Unit,
    onPayments: () -> Unit,
    onFavorites: () -> Unit,
    onAddresses: () -> Unit,
    onNotifications: () -> Unit,
    onServices: () -> Unit,
    onMyListings: () -> Unit,
    onTechnicianApply: () -> Unit,
    onTechnicianDashboard: () -> Unit,
    onAdmin: () -> Unit,
    onProduct: (String) -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    if (isGuest || (!state.loading && state.user == null)) {
        Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                Text("حساب کاربری", style = MaterialTheme.typography.titleLarge, color = InkText)
                Text("ورود به حساب برای دسترسی به سفارش‌ها، خدمات و آگهی‌ها", style = MaterialTheme.typography.bodySmall, color = MutedText)
            }
            EmptyState(
                icon = Icons.Rounded.AccountCircle,
                title = "شما به عنوان مهمان وارد شده‌اید",
                subtitle = "برای ثبت سفارش، درخواست خدمات، ثبت آگهی و مدیریت حساب وارد شوید یا ثبت‌نام کنید.",
                actionText = "ورود / ثبت‌نام",
                onAction = onRequireLogin,
                modifier = Modifier.weight(1f)
            )
        }
        return
    }
    if (state.loading) { LoadingView(); return }
    val user = state.user ?: return

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(GoldDark, GoldPrimary, GoldSecondary)))
                    .padding(18.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(64.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(initialsOf(user.fullName), style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.fullName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text(user.phone.toPersianDigits(), style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                            if (user.email.isNotBlank()) Text(user.email, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        }
                        Surface(color = Color.White.copy(alpha = 0.22f), shape = RoundedCornerShape(50)) {
                            Text(user.role.title, color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Surface(color = Color.White.copy(alpha = 0.16f), shape = RoundedCornerShape(14.dp)) {
                        Text(
                            "عضو گلدتک از ${formatJalaliDateTime(user.createdAt)}",
                            style = MaterialTheme.typography.labelSmall, color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileStat("سفارش‌ها", state.ordersCount, Icons.Rounded.ReceiptLong, Modifier.weight(1f), onOrders)
                ProfileStat("خدمات", state.servicesCount, Icons.Rounded.Build, Modifier.weight(1f), onServices)
                ProfileStat("علاقه‌مندی", state.favoritesCount, Icons.Rounded.Favorite, Modifier.weight(1f), onFavorites)
                ProfileStat("آگهی‌ها", state.listingsCount, Icons.Rounded.Sell, Modifier.weight(1f), onMyListings)
            }
        }

        item {
            GoldCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("خرید و سفارش‌ها", style = MaterialTheme.typography.labelMedium, color = MutedText, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    ProfileMenuRow("سفارش‌های من", "پیگیری خریدها و کد رهگیری", Icons.Rounded.ReceiptLong, onOrders)
                    ProfileMenuRow("تاریخچه پرداخت‌ها", "تراکنش‌های موفق و ناموفق", Icons.Rounded.Payments, onPayments)
                    ProfileMenuRow("علاقه‌مندی‌ها", "محصولات ذخیره‌شده", Icons.Rounded.Favorite, onFavorites)
                }
            }
        }

        item {
            GoldCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("خدمات و بازار دست‌دوم", style = MaterialTheme.typography.labelMedium, color = MutedText, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    ProfileMenuRow("درخواست‌های خدمات", "پیگیری تعمیر، نصب و کالیبراسیون", Icons.Rounded.Build, onServices)
                    ProfileMenuRow("آگهی‌های من", "مدیریت آگهی‌های دست‌دوم", Icons.Rounded.Sell, onMyListings)
                }
            }
        }

        item {
            GoldCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("همکاری با گلدتک", style = MaterialTheme.typography.labelMedium, color = MutedText, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    if (user.role == UserRole.CUSTOMER) {
                        ProfileMenuRow("درخواست حساب تکنسین", "ارسال اطلاعات حرفه‌ای و مدارک احراز هویت", Icons.Rounded.Engineering, onTechnicianApply)
                    }
                    if (user.role == UserRole.TECHNICIAN || user.role == UserRole.ADMIN) {
                        ProfileMenuRow("میز کار تکنسین", "کارهای موجود، کارهای من و تاریخچه", Icons.Rounded.Engineering, onTechnicianDashboard)
                        if (user.role == UserRole.TECHNICIAN) {
                            ProfileMenuRow("پروفایل حرفه‌ای و مدارک", "مشاهده وضعیت تأیید و ویرایش مدارک", Icons.Rounded.Verified, onTechnicianApply)
                        }
                    }
                    if (user.role == UserRole.ADMIN) {
                        ProfileMenuRow("پنل مدیریت", "کاربران، محصولات، سفارش‌ها، تحلیل‌ها و گزارش‌ها", Icons.Rounded.AdminPanelSettings, onAdmin, highlight = true)
                    }
                }
            }
        }

        item {
            GoldCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text("تنظیمات حساب", style = MaterialTheme.typography.labelMedium, color = MutedText, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    ProfileMenuRow("ویرایش اطلاعات حساب", "نام و ایمیل", Icons.Rounded.Edit, onEditProfile)
                    ProfileMenuRow(
                        "اعلان‌ها",
                        if (state.unreadCount > 0) "${toPersianDigitsSafe(state.unreadCount)} اعلان خوانده‌نشده" else "همه اعلان‌ها خوانده شده‌اند",
                        Icons.Rounded.Notifications, onNotifications
                    )
                    ProfileMenuRow("آدرس‌های من", "نشانی‌های تحویل و محل دستگاه", Icons.Rounded.LocationOn, onAddresses)
                }
            }
        }

        item {
            GoldOutlinedButton(text = "خروج از حساب", onClick = onLogout, modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.Logout)
        }
        item { Spacer(Modifier.height(18.dp)) }
    }
}

private fun toPersianDigitsSafe(value: Int): String = value.toString().toPersianDigits()

@Composable
private fun ProfileStat(label: String, count: Int, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    GoldCard(modifier = modifier, onClick = onClick) {
        Column(modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = GoldDark, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(toPersianDigitsSafe(count), style = MaterialTheme.typography.titleMedium, color = InkText, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedText, maxLines = 1)
        }
    }
}

@Composable
private fun ProfileMenuRow(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit, highlight: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(if (highlight) GoldSoft else CreamBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = GoldDark, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = if (highlight) GoldDark else InkText)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedText)
        }
        Text("‹", style = MaterialTheme.typography.titleLarge, color = GoldPrimary)
    }
}

@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onProduct: (String) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        val m = message
        if (m != null) { snackbarHostState.showSnackbar(m); viewModel.clearMessage() }
    }
    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)) {
            ScreenHeader(title = "علاقه‌مندی‌ها", subtitle = "محصولات ذخیره‌شده شما", onBack = onBack)
            if (favorites.isEmpty()) {
                EmptyState(
                    icon = Icons.Rounded.Favorite, title = "لیست علاقه‌مندی‌ها خالی است",
                    subtitle = "با لمس آیکن قلب روی محصولات، آن‌ها را برای خرید بعدی ذخیره کنید.",
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favorites, key = { it.id }) { product ->
                        ProductCard(
                            product = product, onClick = { onProduct(product.id) },
                            isFavorite = true, onFavorite = { viewModel.remove(product.id) },
                            onAddToCart = { viewModel.addToCart(product.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AddressesScreen(onBack: () -> Unit, viewModel: AddressesViewModel = hiltViewModel()) {
    val addresses by viewModel.addresses.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var editing by remember { mutableStateOf<Address?>(null) }
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Address?>(null) }

    LaunchedEffect(message) {
        val m = message
        if (m != null) { snackbarHostState.showSnackbar(m); viewModel.clearMessage() }
    }

    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)) {
            ScreenHeader(title = "آدرس‌های من", subtitle = "نشانی‌های تحویل سفارش و محل دستگاه", onBack = onBack)
            if (addresses.isEmpty()) {
                EmptyState(
                    icon = Icons.Rounded.LocationOn, title = "هنوز نشانی ثبت نکرده‌اید",
                    subtitle = "برای تسریع ثبت سفارش و درخواست خدمات، نشانی اصلی خود را ذخیره کنید.",
                    actionText = "افزودن نشانی جدید", onAction = { editing = null; showDialog = true },
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        GoldGradientButton(text = "افزودن نشانی جدید", onClick = { editing = null; showDialog = true }, modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.LocationOn)
                    }
                    items(addresses, key = { it.id }) { address ->
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(GoldSoft), contentAlignment = Alignment.Center) {
                                        Icon(if (address.title == "خانه") Icons.Rounded.Home else Icons.Rounded.LocationOn, null, tint = GoldDark, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(address.title, style = MaterialTheme.typography.titleMedium)
                                            if (address.isDefault) {
                                                Spacer(Modifier.width(6.dp))
                                                Surface(color = GoldPrimary, shape = RoundedCornerShape(50)) {
                                                    Text("پیش‌فرض", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                                }
                                            }
                                        }
                                        Text("${address.recipientName} • ${address.phone.toPersianDigits()}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text("${address.province}، ${address.city}، ${address.street}", style = MaterialTheme.typography.bodyMedium)
                                if (address.postalCode.isNotBlank()) Text("کد پستی: ${address.postalCode.toPersianDigits()}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("ویرایش", style = MaterialTheme.typography.labelMedium, color = GoldDark, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { editing = address; showDialog = true }.padding(6.dp))
                                    if (!address.isDefault) {
                                        Text("انتخاب به عنوان پیش‌فرض", style = MaterialTheme.typography.labelMedium, color = MutedText, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { viewModel.setDefault(address.id) }.padding(6.dp))
                                    }
                                    Text("حذف", style = MaterialTheme.typography.labelMedium, color = ErrorRed, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { deleteTarget = address }.padding(6.dp))
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(18.dp)) }
                }
            }
        }
    }

    if (showDialog) {
        AddressDialog(
            initial = editing,
            onDismiss = { showDialog = false },
            onSave = { id, title, recipient, phone, province, city, street, postal, isDefault ->
                viewModel.save(id, title, recipient, phone, province, city, street, postal, isDefault)
                showDialog = false
            }
        )
    }
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("حذف نشانی") },
            text = { Text("نشانی «${target.title}» حذف شود؟") },
            confirmButton = { TextButton(onClick = { viewModel.delete(target.id); deleteTarget = null }) { Text("حذف", color = ErrorRed) } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("انصراف", color = MutedText) } }
        )
    }
}

@Composable
private fun AddressDialog(
    initial: Address?,
    onDismiss: () -> Unit,
    onSave: (String?, String, String, String, String, String, String, String, Boolean) -> Unit
) {
    var title by rememberSaveable { mutableStateOf(initial?.title ?: "") }
    var recipient by rememberSaveable { mutableStateOf(initial?.recipientName ?: "") }
    var phone by rememberSaveable { mutableStateOf(initial?.phone ?: "") }
    var province by rememberSaveable { mutableStateOf(initial?.province ?: "") }
    var city by rememberSaveable { mutableStateOf(initial?.city ?: "") }
    var street by rememberSaveable { mutableStateOf(initial?.street ?: "") }
    var postal by rememberSaveable { mutableStateOf(initial?.postalCode ?: "") }
    var isDefault by rememberSaveable { mutableStateOf(initial?.isDefault ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "افزودن نشانی جدید" else "ویرایش نشانی") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldTextField(title, { title = it }, "عنوان نشانی", placeholder = "خانه یا کارگاه")
                GoldTextField(recipient, { recipient = it }, "نام گیرنده")
                GoldTextField(phone, { phone = it }, "شماره تماس", keyboardType = KeyboardType.Phone)
                GoldTextField(province, { province = it }, "استان")
                GoldTextField(city, { city = it }, "شهر")
                GoldTextField(street, { street = it }, "نشانی کامل", singleLine = false, minLines = 2)
                GoldTextField(postal, { postal = it }, "کد پستی (اختیاری)", keyboardType = KeyboardType.Number)
                GoldChip("نشانی پیش‌فرض", isDefault, { isDefault = !isDefault })
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(initial?.id, title, recipient, phone, province, city, street, postal, isDefault) }) {
                Text(if (initial == null) "ثبت نشانی" else "ذخیره تغییرات", color = GoldDark, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("انصراف", color = MutedText) } }
    )
}

@Composable
fun NotificationsScreen(
    onBack: () -> Unit,
    onOpenRelated: (NotificationType, String) -> Unit,
    viewModel: NotificationsViewModel = hiltViewModel()
) {
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        ScreenHeader(
            title = "اعلان‌ها", subtitle = "سفارش‌ها، خدمات، آگهی‌ها و پرداخت‌ها", onBack = onBack,
            actions = {
                if (notifications.any { !it.isRead }) {
                    Text(
                        "خواندن همه", style = MaterialTheme.typography.labelMedium, color = GoldDark,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { viewModel.markAllRead() }.padding(6.dp)
                    )
                }
            }
        )
        if (notifications.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.Notifications, title = "اعلانی ندارید",
                subtitle = "وضعیت سفارش‌ها، درخواست‌های خدمات و آگهی‌های شما از این‌جا اطلاع‌رسانی می‌شود.",
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notifications, key = { it.id }) { item ->
                    val icon = when (item.type) {
                        NotificationType.ORDER -> Icons.Rounded.ReceiptLong
                        NotificationType.PAYMENT -> Icons.Rounded.Payments
                        NotificationType.SERVICE, NotificationType.SERVICE_STATUS -> Icons.Rounded.Build
                        NotificationType.LISTING -> Icons.Rounded.Sell
                        NotificationType.TECHNICIAN -> Icons.Rounded.Engineering
                        NotificationType.SYSTEM -> Icons.Rounded.Notifications
                    }
                    Surface(
                        color = if (item.isRead) SurfaceWhite else GoldSoft.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = if (item.isRead) 0.5.dp else 1.5.dp,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable {
                            viewModel.markRead(item.id)
                            if (item.relatedId != null) onOpenRelated(item.type, item.relatedId)
                        }
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                            Box(modifier = Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(if (item.isRead) CreamBackground else SurfaceWhite), contentAlignment = Alignment.Center) {
                                Icon(icon, null, tint = GoldDark, modifier = Modifier.size(21.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    if (!item.isRead) Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(GoldPrimary))
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(item.body, style = MaterialTheme.typography.bodySmall, color = MutedText)
                                Spacer(Modifier.height(5.dp))
                                Text("${item.type.title} • ${formatJalaliDateTime(item.createdAt)}", style = MaterialTheme.typography.labelSmall, color = GoldDark)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
fun EditProfileScreen(onBack: () -> Unit, viewModel: EditProfileViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.saved) {
        if (state.saved) {
            snackbarHostState.showSnackbar("اطلاعات حساب به‌روزرسانی شد.")
            viewModel.consumeSaved()
        }
    }

    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)) {
            ScreenHeader(title = "ویرایش اطلاعات حساب", subtitle = "نام و ایمیل خود را به‌روز کنید", onBack = onBack)
            if (!state.initialized) {
                LoadingView(modifier = Modifier.weight(1f))
            } else {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (state.error != null) ErrorBanner(state.error ?: "", onDismiss = viewModel::clearError)
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            GoldTextField(value = state.fullName, onValueChange = viewModel::setFullName, label = "نام و نام خانوادگی", leadingIcon = Icons.Rounded.Person)
                            GoldTextField(value = state.email, onValueChange = viewModel::setEmail, label = "ایمیل (اختیاری)", keyboardType = KeyboardType.Email)
                            GoldTextField(value = user?.phone.orEmpty().toPersianDigits(), onValueChange = {}, label = "شماره موبایل (غیرقابل تغییر)", enabled = false)
                            Surface(color = CreamBackground, shape = RoundedCornerShape(12.dp)) {
                                Text(
                                    "شماره موبایل به عنوان شناسه ورود شما استفاده می‌شود و از این صفحه قابل تغییر نیست.",
                                    style = MaterialTheme.typography.bodySmall, color = MutedText,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                    GoldGradientButton(text = "ذخیره تغییرات", onClick = viewModel::save, modifier = Modifier.fillMaxWidth(), loading = state.saving)
                }
            }
        }
    }
}

@Composable
fun PaymentsScreen(onBack: () -> Unit, viewModel: PaymentsViewModel = hiltViewModel()) {
    val payments by viewModel.payments.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        ScreenHeader(title = "تاریخچه پرداخت‌ها", subtitle = "تراکنش‌های موفق و ناموفق شما", onBack = onBack)
        if (payments.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.AccountBalanceWallet, title = "تراکنشی ثبت نشده است",
                subtitle = "پس از پرداخت سفارش‌ها، سوابق تراکنش‌ها در این بخش نمایش داده می‌شود.",
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(payments, key = { it.id }) { payment ->
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(42.dp).clip(CircleShape).background(if (payment.status == PaymentStatus.SUCCESS) GoldSoft else ErrorSoft), contentAlignment = Alignment.Center) {
                                    Icon(if (payment.status == PaymentStatus.SUCCESS) Icons.Rounded.Payments else Icons.Rounded.Warning, null, tint = if (payment.status == PaymentStatus.SUCCESS) GoldDark else ErrorRed)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(formatToman(payment.amount), style = MaterialTheme.typography.titleMedium, color = GoldDark, fontWeight = FontWeight.Bold)
                                    Text("سفارش: ${payment.orderId}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                }
                                StatusBadge(payment.status.title, payment.status.badgeColors())
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("شماره مرجع: ${payment.referenceId}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                            Text("درگاه: ${if (payment.gateway == "mock") "پرداخت آزمایشی گلدتک" else payment.gateway}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                            Text(formatJalaliDateTime(payment.createdAt), style = MaterialTheme.typography.bodySmall, color = MutedText)
                            if (!payment.failureReason.isNullOrBlank()) {
                                Spacer(Modifier.height(6.dp))
                                InfoBanner("دلیل ناموفق بودن: ${payment.failureReason}", positive = false)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
