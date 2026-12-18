package com.goldtech.app.presentation.screens.marketplace

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldtech.app.core.utils.formatJalaliDate
import com.goldtech.app.core.utils.formatNumber
import com.goldtech.app.core.utils.formatToman
import com.goldtech.app.core.utils.toPersianDigits
import com.goldtech.app.domain.model.ListingStatus
import com.goldtech.app.domain.usecase.AccessPolicy
import com.goldtech.app.presentation.components.EmptyState
import com.goldtech.app.presentation.components.ErrorBanner
import com.goldtech.app.presentation.components.GoldCard
import com.goldtech.app.presentation.components.GoldChip
import com.goldtech.app.presentation.components.GoldGradientButton
import com.goldtech.app.presentation.components.GoldImage
import com.goldtech.app.presentation.components.GoldOutlinedButton
import com.goldtech.app.presentation.components.GoldTextField
import com.goldtech.app.presentation.components.InfoBanner
import com.goldtech.app.presentation.components.ListingCard
import com.goldtech.app.presentation.components.LoadingView
import com.goldtech.app.presentation.components.ScreenHeader
import com.goldtech.app.presentation.components.SearchInput
import com.goldtech.app.presentation.components.StatusBadge
import com.goldtech.app.presentation.components.rememberMultipleImagePicker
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
import com.goldtech.app.presentation.theme.badgeColors

@Composable
fun MarketplaceScreen(
    onNewListing: () -> Unit,
    onMyListings: () -> Unit,
    onListing: (String) -> Unit,
    onRequireLogin: () -> Unit,
    isGuest: Boolean = false,
    viewModel: MarketplaceViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val conditions = listOf("در حد نو", "سالم", "نیاز به تعمیر", "برای قطعات")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
            Text("بازار دست‌دوم گلدتک", style = MaterialTheme.typography.titleLarge, color = InkText)
            Text("خرید و فروش تجهیزات کارکرده با تأیید کارشناسان", style = MaterialTheme.typography.bodySmall, color = MutedText)
        }
        SearchInput(
            value = state.query, onValueChange = viewModel::setQuery,
            placeholder = "جستجوی آگهی، برند یا شهر...",
            modifier = Modifier.padding(horizontal = 18.dp)
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { GoldChip("همه", state.condition == null, { viewModel.setCondition(null) }) }
            items(conditions) { condition ->
                GoldChip(condition, state.condition == condition, { viewModel.setCondition(condition) })
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GoldGradientButton(
                text = "ثبت آگهی جدید",
                onClick = { if (isGuest) onRequireLogin() else onNewListing() },
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Add
            )
            GoldOutlinedButton(
                text = "آگهی‌های من",
                onClick = { if (isGuest) onRequireLogin() else onMyListings() },
                modifier = Modifier.weight(1f),
                icon = Icons.Rounded.Storefront
            )
        }
        if (state.loading) {
            LoadingView(modifier = Modifier.weight(1f))
        } else if (state.listings.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.Sell,
                title = "آگهی‌ای پیدا نشد",
                subtitle = "عبارت جستجو یا فیلتر وضعیت را تغییر دهید. آگهی‌های جدید پس از تأیید مدیر منتشر می‌شوند.",
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.listings, key = { it.id }) { listing ->
                    ListingCard(listing = listing, onClick = { onListing(listing.id) })
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListingDetailScreen(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onListing: (String) -> Unit,
    onDeleted: () -> Unit,
    onRequireLogin: () -> Unit,
    viewModel: ListingDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val deleted by viewModel.deleted.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(message) {
        val m = message
        if (m != null) {
            snackbarHostState.showSnackbar(m)
            viewModel.clearMessage()
        }
    }
    LaunchedEffect(deleted) {
        if (deleted) {
            viewModel.consumeDeleted()
            onDeleted()
        }
    }

    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)
        ) {
            ScreenHeader(title = "جزئیات آگهی", subtitle = "بازار دست‌دوم گلدتک", onBack = onBack)
            val listing = state.listing
            val user = state.user
            if (state.loading) {
                LoadingView(modifier = Modifier.weight(1f))
            } else if (listing == null) {
                EmptyState(
                    icon = Icons.Rounded.Sell, title = "آگهی پیدا نشد",
                    subtitle = "ممکن است این آگهی حذف شده باشد یا هنوز منتشر نشده باشد.",
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GoldImage(
                            model = listing.mainImage, contentDescription = listing.title,
                            modifier = Modifier.fillMaxWidth().height(250.dp), shape = RoundedCornerShape(26.dp)
                        )
                    }
                    if (listing.images.size > 1) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listing.images) { uri ->
                                    GoldImage(model = uri, contentDescription = "تصویر آگهی", modifier = Modifier.size(84.dp), shape = RoundedCornerShape(14.dp))
                                }
                            }
                        }
                    }
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StatusBadge(listing.status.title, listing.status.badgeColors())
                                    Spacer(Modifier.width(8.dp))
                                    StatusBadge(listing.condition, com.goldtech.app.presentation.theme.BadgeColors(GoldDark, GoldSoft))
                                    Spacer(Modifier.weight(1f))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Visibility, null, tint = MutedText, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(formatNumber(listing.viewsCount), style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(listing.title, style = MaterialTheme.typography.headlineMedium)
                                Spacer(Modifier.height(6.dp))
                                Text(formatToman(listing.priceToman), style = MaterialTheme.typography.headlineSmall, color = GoldDark, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(10.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GoldChip(listing.brand, false, {})
                                    GoldChip(listing.model, false, {})
                                    GoldChip("سال ${listing.year.toString().toPersianDigits()}", false, {})
                                    GoldChip(listing.city, false, {}, icon = Icons.Rounded.LocationOn)
                                }
                            }
                        }
                    }
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("توضیحات فروشنده", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                Text(listing.description, style = MaterialTheme.typography.bodyMedium, color = MutedText)
                                Spacer(Modifier.height(10.dp))
                                Text("دسته‌بندی: ${listing.category}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                Text("تاریخ ثبت: ${formatJalaliDate(listing.createdAt)} • آخرین ویرایش: ${formatJalaliDate(listing.updatedAt)}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                if (listing.status == ListingStatus.REJECTED && !listing.rejectionReason.isNullOrBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    ErrorBanner("دلیل رد آگهی: ${listing.rejectionReason}")
                                }
                            }
                        }
                    }
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("اطلاعات فروشنده", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(GoldSoft), contentAlignment = Alignment.Center) {
                                        Text(com.goldtech.app.core.utils.initialsOf(listing.sellerName), style = MaterialTheme.typography.titleMedium, color = GoldDark)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(listing.sellerName, style = MaterialTheme.typography.titleMedium)
                                        Text(listing.sellerPhone.toPersianDigits(), style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    }
                                    Surface(color = SuccessGreen.copy(alpha = 0.12f), shape = RoundedCornerShape(50)) {
                                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Verified, null, tint = SuccessGreen, modifier = Modifier.size(13.dp))
                                            Spacer(Modifier.width(3.dp))
                                            Text("عضو گلدتک", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                                        }
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                                GoldGradientButton(
                                    text = "تماس با فروشنده",
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${listing.sellerPhone}")))
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    icon = Icons.Rounded.Call
                                )
                            }
                        }
                    }

                    if (user == null && (AccessPolicy.isAdmin(user) || listing.status == ListingStatus.APPROVED)) {
                        item {
                            GoldOutlinedButton(
                                text = "برای ثبت آگهی یا گفتگو وارد حساب شوید",
                                onClick = onRequireLogin, modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    val canEdit = AccessPolicy.canEditListing(user, listing) && listing.status != ListingStatus.ARCHIVED
                    if (canEdit) {
                        item {
                            GoldOutlinedButton(text = "ویرایش آگهی", onClick = { onEdit(listing.id) }, modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.Edit)
                        }
                    }
                    if (user != null && listing.sellerId == user.id && listing.status == ListingStatus.APPROVED) {
                        item {
                            GoldGradientButton(text = "علامت‌گذاری به عنوان فروخته‌شده", onClick = viewModel::markSold, modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.Sell)
                        }
                    }
                    if (AccessPolicy.canDeleteListing(user, listing)) {
                        item {
                            GoldOutlinedButton(
                                text = "حذف آگهی", onClick = { showDeleteDialog = true },
                                modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.DeleteOutline
                            )
                        }
                    }
                    if (state.related.isNotEmpty()) {
                        item {
                            Text("آگهی‌های مشابه", style = MaterialTheme.typography.titleLarge)
                        }
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                items(state.related, key = { it.id }) { related ->
                                    ListingCard(listing = related, onClick = { onListing(related.id) }, modifier = Modifier.width(200.dp))
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(18.dp)) }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("حذف آگهی") },
            text = { Text("آیا از حذف این آگهی مطمئن هستید؟ این عملیات قابل بازگشت نیست.") },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; viewModel.delete() }) { Text("حذف آگهی", color = ErrorRed) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("انصراف", color = MutedText) } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ListingFormScreen(
    onBack: () -> Unit,
    onSaved: (String) -> Unit,
    viewModel: ListingFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val pickImages = rememberMultipleImagePicker { viewModel.addImage(it) }

    LaunchedEffect(state.savedId) {
        val id = state.savedId
        if (id != null) {
            viewModel.consumeSaved()
            onSaved(id)
        }
    }

    Scaffold(containerColor = CreamBackground) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)) {
            ScreenHeader(
                title = if (state.editingId == null) "ثبت آگهی دست‌دوم" else "ویرایش آگهی",
                subtitle = "آگهی پس از تأیید مدیر در بازار عمومی منتشر می‌شود",
                onBack = onBack
            )
            if (!state.loaded) {
                LoadingView(modifier = Modifier.weight(1f))
            } else if (state.notAllowed) {
                EmptyState(
                    icon = Icons.Rounded.Sell, title = "ویرایش آگهی مجاز نیست",
                    subtitle = state.error ?: "فقط فروشنده می‌تواند آگهی را ویرایش کند.",
                    modifier = Modifier.weight(1f), actionText = "بازگشت", onAction = onBack
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (state.error != null) item { ErrorBanner(state.error ?: "", onDismiss = viewModel::clearError) }
                    if (state.editingId != null) {
                        item { InfoBanner("با ویرایش آگهی، وضعیت آن برای بازبینی مجدد به «در انتظار تأیید» تغییر می‌کند.", positive = false) }
                    }
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("اطلاعات اصلی", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                GoldTextField(value = state.title, onValueChange = viewModel::setTitle, label = "عنوان آگهی", placeholder = "مثلاً لیفتراک دیزلی تویوتا ۳ تن")
                                Spacer(Modifier.height(8.dp))
                                Text("دسته‌بندی", style = MaterialTheme.typography.labelMedium, color = MutedText)
                                Spacer(Modifier.height(6.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ListingFormViewModel.CATEGORIES.forEach { cat ->
                                        GoldChip(cat, state.category == cat, { viewModel.setCategory(cat) })
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GoldTextField(value = state.brand, onValueChange = viewModel::setBrand, label = "برند", placeholder = "Toyota", modifier = Modifier.weight(1f))
                                    GoldTextField(value = state.model, onValueChange = viewModel::setModel, label = "مدل", placeholder = "FD30", modifier = Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GoldTextField(value = state.year, onValueChange = viewModel::setYear, label = "سال ساخت", placeholder = "۲۰۱۸", modifier = Modifier.weight(1f))
                                    GoldTextField(value = state.priceText, onValueChange = viewModel::setPrice, label = "قیمت (تومان)", placeholder = "۸۵۰۰۰۰۰۰۰", modifier = Modifier.weight(1.4f))
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("وضعیت دستگاه", style = MaterialTheme.typography.labelMedium, color = MutedText)
                                Spacer(Modifier.height(6.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ListingFormViewModel.CONDITIONS.forEach { cond ->
                                        GoldChip(cond, state.condition == cond, { viewModel.setCondition(cond) })
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                GoldTextField(value = state.city, onValueChange = viewModel::setCity, label = "شهر", placeholder = "تهران")
                                Spacer(Modifier.height(8.dp))
                                GoldTextField(
                                    value = state.description, onValueChange = viewModel::setDescription,
                                    label = "شرح وضعیت دستگاه", placeholder = "سابقه کارکرد، سرویس‌های انجام‌شده، ایرادهای احتمالی و شرایط بازدید را بنویسید",
                                    singleLine = false, minLines = 4
                                )
                            }
                        }
                    }
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("تصاویر دستگاه", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    Text("${formatNumber(state.images.size)} از ۵", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text("تصویر واضح از دستگاه و پلاک مشخصات، شانس تأیید آگهی را بیشتر می‌کند.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                Spacer(Modifier.height(8.dp))
                                if (state.images.isNotEmpty()) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(state.images) { uri ->
                                            Box {
                                                GoldImage(model = uri, contentDescription = "تصویر آگهی", modifier = Modifier.size(92.dp), shape = RoundedCornerShape(14.dp))
                                                Surface(color = ErrorRed, shape = CircleShape, modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(22.dp).clickable { viewModel.removeImage(uri) }) {
                                                    Icon(Icons.Rounded.Close, "حذف تصویر", tint = Color.White, modifier = Modifier.padding(4.dp))
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                }
                                GoldOutlinedButton(
                                    text = if (state.images.isEmpty()) "انتخاب تصاویر از گالری" else "افزودن تصویر بیشتر",
                                    onClick = { pickImages.launch(arrayOf("image/*")) },
                                    modifier = Modifier.fillMaxWidth(), enabled = state.images.size < 5, icon = Icons.Rounded.Image
                                )
                            }
                        }
                    }
                    item {
                        GoldGradientButton(
                            text = if (state.editingId == null) "ثبت آگهی برای بررسی" else "ذخیره ویرایش و ارسال برای بررسی",
                            onClick = viewModel::save, modifier = Modifier.fillMaxWidth(), loading = state.submitting
                        )
                    }
                    item { Spacer(Modifier.height(20.dp)) }
                }
            }
        }
    }
}

@Composable
fun MyListingsScreen(
    onBack: () -> Unit,
    onListing: (String) -> Unit,
    onEdit: (String) -> Unit,
    onNewListing: () -> Unit,
    viewModel: MyListingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize().background(CreamBackground)) {
        ScreenHeader(title = "آگهی‌های من", subtitle = "مدیریت و پیگیری وضعیت انتشار آگهی‌ها", onBack = onBack)
        if (state.loading) {
            LoadingView(modifier = Modifier.weight(1f))
        } else if (state.listings.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.Sell, title = "هنوز آگهی‌ای ثبت نکرده‌اید",
                subtitle = "تجهیزات بلااستفاده خود را ثبت کنید تا پس از تأیید مدیر در بازار دست‌دوم منتشر شود.",
                actionText = "ثبت آگهی جدید", onAction = onNewListing, modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.listings, key = { it.id }) { listing ->
                    GoldCard(modifier = Modifier.fillMaxWidth(), onClick = { onListing(listing.id) }) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GoldImage(model = listing.mainImage, contentDescription = listing.title, modifier = Modifier.size(86.dp), shape = RoundedCornerShape(16.dp))
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(listing.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f), maxLines = 2)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    StatusBadge(listing.status.title, listing.status.badgeColors())
                                    Spacer(Modifier.height(4.dp))
                                    Text(formatToman(listing.priceToman), style = MaterialTheme.typography.labelMedium, color = GoldDark, fontWeight = FontWeight.Bold)
                                    Text("${formatNumber(listing.viewsCount)} بازدید • ${formatJalaliDate(listing.createdAt)}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                }
                            }
                            if (listing.status == ListingStatus.REJECTED && !listing.rejectionReason.isNullOrBlank()) {
                                Spacer(Modifier.height(8.dp))
                                ErrorBanner("دلیل رد: ${listing.rejectionReason}")
                            }
                            if (listing.status == ListingStatus.PENDING) {
                                Spacer(Modifier.height(8.dp))
                                InfoBanner("آگهی شما در صف بررسی مدیر است و پس از تأیید منتشر می‌شود.", positive = false)
                            }
                            if (listing.status == ListingStatus.PENDING || listing.status == ListingStatus.REJECTED || listing.status == ListingStatus.APPROVED) {
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        if (listing.status == ListingStatus.REJECTED) "اصلاح و ارسال مجدد" else "ویرایش آگهی",
                                        style = MaterialTheme.typography.labelMedium, color = GoldDark, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onEdit(listing.id) }.padding(6.dp)
                                    )
                                    Text(
                                        "مشاهده جزئیات",
                                        style = MaterialTheme.typography.labelMedium, color = MutedText,
                                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onListing(listing.id) }.padding(6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
