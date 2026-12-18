package com.goldtech.app.presentation.screens.services

import android.app.DatePickerDialog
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Verified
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
import com.goldtech.app.core.utils.formatJalaliDateTime
import com.goldtech.app.core.utils.formatNumber
import com.goldtech.app.core.utils.formatToman
import com.goldtech.app.core.utils.toPersianDigits
import com.goldtech.app.domain.model.ServiceRequest
import com.goldtech.app.domain.model.ServiceStatus
import com.goldtech.app.domain.model.User
import com.goldtech.app.domain.model.UserRole
import com.goldtech.app.domain.model.VerificationStatus
import com.goldtech.app.domain.usecase.ServiceWorkflow
import com.goldtech.app.presentation.components.EmptyState
import com.goldtech.app.presentation.components.ErrorBanner
import com.goldtech.app.presentation.components.GoldCard
import com.goldtech.app.presentation.components.GoldChip
import com.goldtech.app.presentation.components.GoldGradientButton
import com.goldtech.app.presentation.components.GoldImage
import com.goldtech.app.presentation.components.GoldOutlinedButton
import com.goldtech.app.presentation.components.GoldTextField
import com.goldtech.app.presentation.components.InfoBanner
import com.goldtech.app.presentation.components.ScreenHeader
import com.goldtech.app.presentation.components.ServiceCategoryCard
import com.goldtech.app.presentation.components.StatusBadge
import com.goldtech.app.presentation.components.rememberMultipleImagePicker
import com.goldtech.app.presentation.theme.CreamBackground
import com.goldtech.app.presentation.theme.CreamDeep
import com.goldtech.app.presentation.theme.ErrorRed
import com.goldtech.app.presentation.theme.ErrorSoft
import com.goldtech.app.presentation.theme.GoldDark
import com.goldtech.app.presentation.theme.GoldPrimary
import com.goldtech.app.presentation.theme.GoldSoft
import com.goldtech.app.presentation.theme.InkText
import com.goldtech.app.presentation.theme.MutedText
import com.goldtech.app.presentation.theme.OutlineSoft
import com.goldtech.app.presentation.theme.SuccessGreen
import com.goldtech.app.presentation.theme.SuccessSoft
import com.goldtech.app.presentation.theme.SurfaceWhite
import com.goldtech.app.presentation.theme.WarningAmber
import com.goldtech.app.presentation.theme.WarningSoft
import com.goldtech.app.presentation.theme.badgeColors
import java.util.Calendar

@Composable
fun ServicesScreen(
    onBack: (() -> Unit)? = null,
    onNewRequest: (String?) -> Unit,
    onRequestDetail: (String) -> Unit,
    onTechnicianDashboard: () -> Unit,
    onRequireLogin: () -> Unit,
    isGuest: Boolean = false,
    viewModel: ServicesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        if (onBack != null) {
            ScreenHeader(title = "خدمات تخصصی", subtitle = "تعمیر، نصب، کالیبراسیون و نگهداری تجهیزات", onBack = onBack)
        } else {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                Text("خدمات تخصصی", style = MaterialTheme.typography.titleLarge, color = InkText)
                Text("تعمیر، نصب، کالیبراسیون و نگهداری تجهیزات", style = MaterialTheme.typography.bodySmall, color = MutedText)
            }
        }
        if (state.loading) {
            com.goldtech.app.presentation.components.LoadingView(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(state.categories, key = { it.id }) { category ->
                            ServiceCategoryCard(
                                category = category,
                                onClick = { if (isGuest) onRequireLogin() else onNewRequest(category.id) },
                                modifier = Modifier.width(142.dp)
                            )
                        }
                    }
                }
                if (state.user?.role == UserRole.TECHNICIAN) {
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth(), onClick = onTechnicianDashboard) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(GoldSoft), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Engineering, null, tint = GoldDark)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("میز کار تکنسین", style = MaterialTheme.typography.titleMedium)
                                    Text("مشاهده کارهای موجود، کارهای تخصیص‌یافته و تاریخچه", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                }
                                Text("ورود", style = MaterialTheme.typography.labelMedium, color = GoldDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item {
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("تجهیزات شما مشکل دارد؟", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "درخواست خود را ثبت کنید؛ پس از پذیرش توسط تکنسین مجاز، وضعیت کار را مرحله‌به‌مرحله پیگیری کنید.",
                                style = MaterialTheme.typography.bodySmall, color = MutedText
                            )
                            Spacer(Modifier.height(12.dp))
                            GoldGradientButton(
                                text = "ثبت درخواست خدمات جدید",
                                onClick = { if (isGuest) onRequireLogin() else onNewRequest(null) },
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Rounded.Add
                            )
                        }
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("درخواست‌های من", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        if (state.requests.isNotEmpty()) {
                            Text("${formatNumber(state.requests.size)} درخواست", style = MaterialTheme.typography.bodySmall, color = MutedText)
                        }
                    }
                }
                if (isGuest) {
                    item {
                        EmptyState(
                            icon = Icons.Rounded.Build,
                            title = "برای ثبت و پیگیری درخواست وارد شوید",
                            subtitle = "پس از ورود می‌توانید درخواست تعمیر یا نصب ثبت کنید و وضعیت آن را ببینید.",
                            actionText = "ورود به حساب",
                            onAction = onRequireLogin
                        )
                    }
                } else if (state.requests.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Rounded.Build,
                            title = "هنوز درخواستی ثبت نکرده‌اید",
                            subtitle = "یکی از دسته‌های خدمات بالا را انتخاب کنید یا درخواست جدید ثبت کنید."
                        )
                    }
                } else {
                    items(state.requests, key = { it.id }) { request ->
                        ServiceRequestCard(request = request, onClick = { onRequestDetail(request.id) })
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun ServiceRequestCard(request: ServiceRequest, onClick: () -> Unit) {
    GoldCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(request.serviceCategoryName.ifBlank { "خدمات" }, style = MaterialTheme.typography.labelMedium, color = GoldDark, modifier = Modifier.weight(1f))
                StatusBadge(request.status.title, request.status.badgeColors())
            }
            Spacer(Modifier.height(6.dp))
            Text("${request.equipmentType} • ${request.brand} ${request.model}", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(request.problemDescription, style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 2)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CalendarMonth, null, tint = MutedText, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(formatJalaliDate(request.preferredDate), style = MaterialTheme.typography.bodySmall, color = MutedText)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, null, tint = MutedText, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(request.preferredTime, style = MaterialTheme.typography.bodySmall, color = MutedText)
                }
            }
            if (request.technicianName != null) {
                Spacer(Modifier.height(6.dp))
                Text("تکنسین: ${request.technicianName}", style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServiceRequestFormScreen(
    onBack: () -> Unit,
    onCreated: (String) -> Unit,
    viewModel: ServiceRequestFormViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val pickImages = rememberMultipleImagePicker { viewModel.addImage(it) }

    LaunchedEffect(state.createdRequestId) {
        val id = state.createdRequestId
        if (id != null) {
            viewModel.consumeCreated()
            onCreated(id)
        }
    }

    val timeOptions = listOf("۹ تا ۱۲", "۱۲ تا ۱۵", "۱۵ تا ۱۸")

    Scaffold(containerColor = CreamBackground) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(CreamBackground)
        ) {
            ScreenHeader(title = "ثبت درخواست خدمات", subtitle = "مشخصات دستگاه و زمان مراجعه را وارد کنید", onBack = onBack)
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (state.error != null) {
                    item { ErrorBanner(message = state.error ?: "", onDismiss = viewModel::clearError) }
                }
                item {
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("۱. نوع خدمت", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.categories.forEach { category ->
                                    GoldChip(category.name, state.selectedCategoryId == category.id, { viewModel.selectCategory(category.id) })
                                }
                            }
                            state.categories.firstOrNull { it.id == state.selectedCategoryId }?.let { selected ->
                                Spacer(Modifier.height(8.dp))
                                Text("${selected.description} • هزینه پایه: ${formatToman(selected.basePrice)}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                            }
                        }
                    }
                }
                item {
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("۲. مشخصات دستگاه", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            GoldTextField(value = state.equipmentType, onValueChange = viewModel::setEquipmentType, label = "نوع دستگاه", placeholder = "مثلاً کمپرسور اسکرو")
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GoldTextField(value = state.brand, onValueChange = viewModel::setBrand, label = "برند", placeholder = "Atlas Copco", modifier = Modifier.weight(1f))
                                GoldTextField(value = state.model, onValueChange = viewModel::setModel, label = "مدل", placeholder = "GA 7.5", modifier = Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(8.dp))
                            GoldTextField(
                                value = state.description, onValueChange = viewModel::setDescription,
                                label = "توضیح مشکل", placeholder = "علائم، کد خطا و شرایط بروز مشکل را بنویسید",
                                singleLine = false, minLines = 3
                            )
                        }
                    }
                }
                item {
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("۳. تصاویر دستگاه (اختیاری)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                Text("${formatNumber(state.images.size)} از ۴", style = MaterialTheme.typography.bodySmall, color = MutedText)
                            }
                            Spacer(Modifier.height(8.dp))
                            if (state.images.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(state.images) { uri ->
                                        Box {
                                            GoldImage(model = uri, contentDescription = "تصویر دستگاه", modifier = Modifier.size(92.dp), shape = RoundedCornerShape(14.dp))
                                            Surface(
                                                color = ErrorRed, shape = CircleShape,
                                                modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(22.dp).clickable { viewModel.removeImage(uri) }
                                            ) {
                                                Icon(Icons.Rounded.Close, "حذف تصویر", tint = Color.White, modifier = Modifier.padding(4.dp))
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                            GoldOutlinedButton(
                                text = if (state.images.isEmpty()) "انتخاب تصویر از گالری" else "افزودن تصویر بیشتر",
                                onClick = { pickImages.launch(arrayOf("image/*")) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = state.images.size < 4,
                                icon = Icons.Rounded.Image
                            )
                        }
                    }
                }
                item {
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("۴. نشانی و زمان مراجعه", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            GoldTextField(
                                value = state.addressText, onValueChange = viewModel::setAddress,
                                label = "نشانی کامل محل دستگاه", placeholder = "استان، شهر، خیابان، پلاک و واحد",
                                singleLine = false, minLines = 2
                            )
                            Spacer(Modifier.height(10.dp))
                            Text("تاریخ مراجعه", style = MaterialTheme.typography.labelMedium, color = MutedText)
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                color = CreamBackground, shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, OutlineSoft),
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable {
                                    val calendar = Calendar.getInstance()
                                    DatePickerDialog(
                                        context,
                                        { _, year, month, day ->
                                            val chosen = Calendar.getInstance().apply {
                                                set(year, month, day, 12, 0, 0)
                                                set(Calendar.MILLISECOND, 0)
                                            }
                                            viewModel.setDate(chosen.timeInMillis)
                                        },
                                        calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
                                    ).apply { datePicker.minDate = System.currentTimeMillis() - 60_000L }.show()
                                }
                            ) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CalendarMonth, null, tint = GoldDark)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        state.preferredDate?.let { formatJalaliDate(it) } ?: "برای انتخاب تاریخ لمس کنید",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (state.preferredDate != null) InkText else MutedText
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("بازه ساعت مراجعه", style = MaterialTheme.typography.labelMedium, color = MutedText)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                timeOptions.forEach { time ->
                                    GoldChip(time, state.preferredTime == time, { viewModel.setTime(time) }, icon = Icons.Rounded.Schedule)
                                }
                            }
                        }
                    }
                }
                item {
                    InfoBanner("پس از ثبت، درخواست شما برای تکنسین‌های تأییدشده نمایش داده می‌شود. پذیرش درخواست به‌صورت اتمیک انجام می‌شود تا فقط یک تکنسین مسئول شود.")
                }
                item {
                    GoldGradientButton(
                        text = "ثبت درخواست خدمات", onClick = viewModel::submit,
                        modifier = Modifier.fillMaxWidth(), loading = state.submitting, icon = Icons.Rounded.Verified
                    )
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
fun ServiceDetailScreen(
    onBack: () -> Unit,
    onRequireLogin: () -> Unit,
    viewModel: ServiceDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showRejectDialog by rememberSaveable { mutableStateOf(false) }
    var rejectReason by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(message) {
        val m = message
        if (m != null) {
            snackbarHostState.showSnackbar(m)
            viewModel.clearMessage()
        }
    }

    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(CreamBackground)
        ) {
            ScreenHeader(title = "پیگیری درخواست خدمات", subtitle = state.request?.serviceCategoryName.orEmpty().ifBlank { "جزئیات درخواست" }, onBack = onBack)
            val request = state.request
            val user = state.user
            if (state.loading) {
                com.goldtech.app.presentation.components.LoadingView(modifier = Modifier.weight(1f))
            } else if (request == null) {
                EmptyState(
                    icon = Icons.Rounded.Build,
                    title = "درخواست پیدا نشد",
                    subtitle = "ممکن است این درخواست حذف شده باشد.",
                    modifier = Modifier.weight(1f)
                )
            } else if (user == null) {
                EmptyState(
                    icon = Icons.Rounded.Build,
                    title = "برای مشاهده جزئیات وارد شوید",
                    subtitle = "جزئیات درخواست خدمات فقط برای کاربران واردشده نمایش داده می‌شود.",
                    actionText = "ورود به حساب",
                    onAction = onRequireLogin,
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${request.equipmentType}", style = MaterialTheme.typography.titleLarge)
                                        Text("${request.brand} ${request.model}", style = MaterialTheme.typography.bodyMedium, color = MutedText)
                                    }
                                    StatusBadge(request.status.title, request.status.badgeColors())
                                }
                                Spacer(Modifier.height(8.dp))
                                Text("کد پیگیری: ${request.id}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                Text("ثبت شده در ${formatJalaliDateTime(request.createdAt)}", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                if (request.status == ServiceStatus.REJECTED && !request.rejectionReason.isNullOrBlank()) {
                                    Spacer(Modifier.height(10.dp))
                                    ErrorBanner("دلیل رد درخواست: ${request.rejectionReason}")
                                }
                                if (request.status == ServiceStatus.CANCELLED) {
                                    Spacer(Modifier.height(10.dp))
                                    InfoBanner("این درخواست توسط مشتری لغو شده است.", positive = false)
                                }
                            }
                        }
                    }

                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("مراحل انجام کار", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(12.dp))
                                if (request.status == ServiceStatus.REJECTED || request.status == ServiceStatus.CANCELLED) {
                                    Text(
                                        if (request.status == ServiceStatus.REJECTED) "درخواست در مرحله بررسی رد شد." else "درخواست پیش از تکمیل لغو شد.",
                                        style = MaterialTheme.typography.bodyMedium, color = MutedText
                                    )
                                } else {
                                    val steps = listOf(
                                        Triple(ServiceStatus.PENDING, "ثبت درخواست", "درخواست شما در سیستم ثبت شد"),
                                        Triple(ServiceStatus.ACCEPTED, "پذیرش تکنسین", "تکنسین مجاز مسئولیت کار را پذیرفت"),
                                        Triple(ServiceStatus.IN_PROGRESS, "شروع کار", "تکنسین کار روی دستگاه را آغاز کرد"),
                                        Triple(ServiceStatus.COMPLETED, "تکمیل کار", "خدمات با موفقیت به پایان رسید")
                                    )
                                    val currentIndex = steps.indexOfFirst { it.first == request.status }
                                    steps.forEachIndexed { index, step ->
                                        val done = index <= currentIndex
                                        val active = index == currentIndex
                                        Row(verticalAlignment = Alignment.Top) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Box(
                                                    modifier = Modifier.size(30.dp).clip(CircleShape)
                                                        .background(if (done) GoldPrimary else CreamDeep),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (done) Icon(Icons.Rounded.CheckCircle, null, tint = Color.White, modifier = Modifier.size(18.dp))
                                                    else Text(formatNumber(index + 1), style = MaterialTheme.typography.labelSmall, color = MutedText)
                                                }
                                                if (index < steps.lastIndex) {
                                                    Box(modifier = Modifier.width(2.dp).height(34.dp).background(if (index < currentIndex) GoldPrimary else OutlineSoft))
                                                }
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.padding(top = 3.dp)) {
                                                Text(step.second, style = MaterialTheme.typography.titleSmall, color = if (active) GoldDark else if (done) InkText else MutedText, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                                                Text(step.third, style = MaterialTheme.typography.bodySmall, color = MutedText)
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
                                Text("جزئیات درخواست", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                DetailRow("نوع خدمت", request.serviceCategoryName)
                                DetailRow("توضیح مشکل", request.problemDescription)
                                DetailRow("نشانی مراجعه", request.addressText)
                                DetailRow("تاریخ مراجعه", formatJalaliDate(request.preferredDate))
                                DetailRow("ساعت مراجعه", request.preferredTime)
                                if (request.priceEstimate > 0) DetailRow("برآورد هزینه پایه", formatToman(request.priceEstimate))
                                DetailRow("آخرین به‌روزرسانی", formatJalaliDateTime(request.updatedAt))
                            }
                        }
                    }

                    if (request.images.isNotEmpty()) {
                        item {
                            GoldCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("تصاویر ارسال‌شده", style = MaterialTheme.typography.titleMedium)
                                    Spacer(Modifier.height(8.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(request.images) { uri ->
                                            GoldImage(model = uri, contentDescription = "تصویر درخواست", modifier = Modifier.size(100.dp), shape = RoundedCornerShape(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (request.technicianName != null) {
                        item {
                            GoldCard(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(GoldSoft), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Engineering, null, tint = GoldDark)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("تکنسین مسئول", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                        Text(request.technicianName ?: "", style = MaterialTheme.typography.titleMedium)
                                    }
                                    if (request.status == ServiceStatus.COMPLETED) {
                                        Icon(Icons.Rounded.Verified, null, tint = SuccessGreen)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (user.role == UserRole.TECHNICIAN && request.userId != user.id) {
                                val profile = state.technicianProfile
                                if (request.status == ServiceStatus.PENDING && request.technicianId == null) {
                                    if (profile?.verificationStatus == VerificationStatus.APPROVED) {
                                        GoldGradientButton(
                                            text = "پذیرش این درخواست",
                                            onClick = viewModel::accept,
                                            modifier = Modifier.fillMaxWidth(),
                                            enabled = state.request?.status == ServiceStatus.PENDING,
                                            icon = Icons.Rounded.CheckCircle
                                        )
                                    } else {
                                        InfoBanner("حساب تکنسینی شما هنوز تأیید نشده است. پس از تأیید مدارک توسط مدیر می‌توانید درخواست‌ها را بپذیرید.", positive = false)
                                    }
                                }
                                if (request.technicianId == user.id) {
                                    if (request.status == ServiceStatus.ACCEPTED) {
                                        GoldGradientButton(text = "شروع کار", onClick = { viewModel.updateStatus(ServiceStatus.IN_PROGRESS) }, modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.Schedule)
                                    } else if (request.status == ServiceStatus.IN_PROGRESS) {
                                        GoldGradientButton(text = "تکمیل کار", onClick = { viewModel.updateStatus(ServiceStatus.COMPLETED) }, modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.CheckCircle)
                                    } else if (request.status == ServiceStatus.COMPLETED) {
                                        InfoBanner("این کار با موفقیت توسط شما تکمیل شده است.")
                                    }
                                }
                            }
                            if (request.userId == user.id && ServiceWorkflow.canCustomerCancel(request.status)) {
                                GoldOutlinedButton(text = "لغو درخواست", onClick = viewModel::cancel, modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.Close)
                            }
                            if (user.role == UserRole.ADMIN && ServiceWorkflow.canAdminReject(request.status)) {
                                GoldOutlinedButton(text = "رد درخواست", onClick = { showRejectDialog = true }, modifier = Modifier.fillMaxWidth(), icon = Icons.Rounded.Close)
                            }
                        }
                    }
                    item { Spacer(Modifier.height(18.dp)) }
                }
            }
        }
    }

    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("رد درخواست خدمات") },
            text = {
                Column {
                    Text("دلیل رد را برای اطلاع مشتری بنویسید.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    Spacer(Modifier.height(8.dp))
                    GoldTextField(value = rejectReason, onValueChange = { rejectReason = it }, label = "دلیل رد", singleLine = false, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.reject(rejectReason)
                    showRejectDialog = false
                    rejectReason = ""
                }) { Text("رد درخواست", color = ErrorRed) }
            },
            dismissButton = { TextButton(onClick = { showRejectDialog = false }) { Text("انصراف", color = MutedText) } }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MutedText, modifier = Modifier.width(110.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = InkText, modifier = Modifier.weight(1f))
    }
}
