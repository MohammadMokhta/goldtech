package com.goldtech.app.presentation.screens.technician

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Work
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldtech.app.core.utils.AppConstants
import com.goldtech.app.core.utils.formatJalaliDate
import com.goldtech.app.core.utils.formatRating
import com.goldtech.app.core.utils.formatToman
import com.goldtech.app.core.utils.toPersianDigits
import com.goldtech.app.domain.model.ServiceRequest
import com.goldtech.app.domain.model.ServiceStatus
import com.goldtech.app.domain.model.VerificationStatus
import com.goldtech.app.domain.model.VerificationStatus.APPROVED
import com.goldtech.app.domain.model.VerificationStatus.NOT_SUBMITTED
import com.goldtech.app.domain.model.VerificationStatus.PENDING
import com.goldtech.app.domain.model.VerificationStatus.REJECTED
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
import com.goldtech.app.presentation.components.rememberSingleImagePicker
import com.goldtech.app.presentation.theme.CreamBackground
import com.goldtech.app.presentation.theme.ErrorRed
import com.goldtech.app.presentation.theme.GoldDark
import com.goldtech.app.presentation.theme.GoldPrimary
import com.goldtech.app.presentation.theme.GoldSoft
import com.goldtech.app.presentation.theme.InkText
import com.goldtech.app.presentation.theme.MutedText
import com.goldtech.app.presentation.theme.SuccessGreen
import com.goldtech.app.presentation.theme.SuccessSoft
import com.goldtech.app.presentation.theme.SurfaceWhite
import com.goldtech.app.presentation.theme.WarningAmber
import com.goldtech.app.presentation.theme.WarningSoft
import com.goldtech.app.presentation.theme.badgeColors

@Composable
fun TechnicianApplyScreen(
    onBack: () -> Unit,
    viewModel: TechnicianApplyViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val user by viewModel.user.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val storedDocs by viewModel.storedDocuments.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val pickDocument = rememberSingleImagePicker { viewModel.addDocument(it) }

    LaunchedEffect(state.success) {
        if (state.success) {
            snackbarHostState.showSnackbar("مدارک شما با موفقیت ارسال شد و در انتظار تأیید مدیر است.")
            viewModel.consumeSuccess()
        }
    }

    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)) {
            ScreenHeader(
                title = "پروفایل حرفه‌ای تکنسین",
                subtitle = "برای پذیرش درخواست‌های خدمات، مدارک شما باید تأیید شود",
                onBack = onBack
            )
            if (!state.loaded) {
                LoadingView(modifier = Modifier.weight(1f))
            } else if (user == null) {
                EmptyState(
                    icon = Icons.Rounded.Engineering, title = "وارد حساب خود شوید",
                    subtitle = "برای ثبت درخواست تکنسین باید با حساب کاربری وارد شوید.",
                    modifier = Modifier.weight(1f)
                )
            } else if (profile != null && (profile?.verificationStatus == PENDING || profile?.verificationStatus == APPROVED)) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        val currentProfile = profile!!
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(52.dp).clip(CircleShape).background(if (currentProfile.verificationStatus == APPROVED) SuccessSoft else WarningSoft), contentAlignment = Alignment.Center) {
                                        Icon(
                                            if (currentProfile.verificationStatus == APPROVED) Icons.Rounded.Verified else Icons.Rounded.HourglassEmpty,
                                            null, tint = if (currentProfile.verificationStatus == APPROVED) SuccessGreen else WarningAmber
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("وضعیت احراز هویت", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                        Text(currentProfile.verificationStatus.title, style = MaterialTheme.typography.titleLarge, color = if (currentProfile.verificationStatus == APPROVED) SuccessGreen else WarningAmber)
                                    }
                                    StatusBadge(currentProfile.verificationStatus.title, currentProfile.verificationStatus.badgeColors())
                                }
                                Spacer(Modifier.height(12.dp))
                                if (currentProfile.verificationStatus == APPROVED) {
                                    InfoBanner("حساب تکنسینی شما تأیید شده است. اکنون می‌توانید درخواست‌های خدمات را بپذیرید و وضعیت کارها را به‌روزرسانی کنید.")
                                } else {
                                    InfoBanner("مدارک شما در صف بررسی مدیر سیستم است. نتیجه تأیید یا رد از طریق اعلان‌ها به شما اطلاع داده می‌شود.", positive = false)
                                }
                                Spacer(Modifier.height(12.dp))
                                ProfileInfoRow("تخصص", currentProfile.specialty)
                                ProfileInfoRow("سابقه کار", "${toPersianDigits(currentProfile.experienceYears.toString())} سال")
                                ProfileInfoRow("شهر فعالیت", currentProfile.city)
                                ProfileInfoRow("کد ملی", currentProfile.nationalId.toPersianDigits())
                                ProfileInfoRow("شماره پروانه / گواهی", currentProfile.licenseNumber)
                                ProfileInfoRow("امتیاز", if (currentProfile.completedJobs > 0) "${formatRating(currentProfile.rating)} از ۵ (${toPersianDigits(currentProfile.completedJobs.toString())} کار تکمیل‌شده)" else "هنوز امتیازی ثبت نشده")
                                if (currentProfile.bio.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text("درباره من", style = MaterialTheme.typography.labelMedium, color = MutedText)
                                    Text(currentProfile.bio, style = MaterialTheme.typography.bodyMedium, color = InkText)
                                }
                            }
                        }
                    }
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("مدارک بارگذاری‌شده", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                if (storedDocs.isEmpty()) {
                                    Text("مدرکی ثبت نشده است.", style = MaterialTheme.typography.bodyMedium, color = MutedText)
                                } else {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        items(storedDocs, key = { it.id }) { doc ->
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                GoldImage(model = doc.fileUri, contentDescription = doc.title, modifier = Modifier.size(110.dp), shape = RoundedCornerShape(16.dp))
                                                Spacer(Modifier.height(4.dp))
                                                Text(doc.title, style = MaterialTheme.typography.labelSmall)
                                                StatusBadge(doc.status.title, doc.status.badgeColors())
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (profile?.verificationStatus == REJECTED) {
                        item { InfoBanner("مدارک شما رد شده است. لطفاً اطلاعات را اصلاح و دوباره ارسال کنید.", positive = false) }
                    }
                    item { Spacer(Modifier.height(18.dp)) }
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (profile?.verificationStatus == REJECTED) {
                        ErrorBanner("مدارک قبلی شما رد شد: ${profile?.rejectionReason ?: "اطلاعات ناقص است."}\nمی‌توانید اطلاعات را اصلاح و دوباره ارسال کنید.")
                    }
                    if (state.error != null) ErrorBanner(state.error ?: "", onDismiss = viewModel::clearError)
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("اطلاعات حرفه‌ای", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            GoldTextField(state.specialty, viewModel::setSpecialty, "تخصص اصلی", placeholder = "مثلاً تعمیر کمپرسور و هوای فشرده")
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GoldTextField(state.experienceYears, viewModel::setExperience, "سابقه کار (سال)", keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                                GoldTextField(state.city, viewModel::setCity, "شهر فعالیت", modifier = Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(8.dp))
                            GoldTextField(state.bio, viewModel::setBio, "درباره تخصص و سوابق", singleLine = false, minLines = 3, placeholder = "حداقل ۲۰ کاراکتر درباره مهارت‌ها و پروژه‌های خود بنویسید")
                        }
                    }
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("اطلاعات هویتی", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(8.dp))
                            GoldTextField(state.nationalId, viewModel::setNationalId, "کد ملی (۱۰ رقم)", keyboardType = KeyboardType.Number)
                            Spacer(Modifier.height(8.dp))
                            GoldTextField(state.licenseNumber, viewModel::setLicense, "شماره پروانه یا گواهی مهارت", placeholder = "مثلاً TH-4521")
                        }
                    }
                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("مدارک احراز هویت", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                Text("${toPersianDigits(state.documents.size.toString())} از ۴", style = MaterialTheme.typography.bodySmall, color = MutedText)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("بارگذاری کارت ملی و گواهی مهارت فنی الزامی است.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                            Spacer(Modifier.height(8.dp))
                            if (state.documents.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(state.documents.size) { index ->
                                        val doc = state.documents[index]
                                        Box {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                GoldImage(model = doc.uri, contentDescription = doc.title, modifier = Modifier.size(96.dp), shape = RoundedCornerShape(14.dp))
                                                Text(doc.title, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 3.dp))
                                            }
                                            Surface(color = ErrorRed, shape = CircleShape, modifier = Modifier.align(Alignment.TopEnd).size(22.dp).clickable { viewModel.removeDocument(index) }) {
                                                Icon(Icons.Rounded.Close, "حذف مدرک", tint = Color.White, modifier = Modifier.padding(4.dp))
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                            }
                            GoldOutlinedButton(
                                text = "انتخاب تصویر مدرک",
                                onClick = { pickDocument.launch(arrayOf("image/*")) },
                                modifier = Modifier.fillMaxWidth(), enabled = state.documents.size < 4, icon = Icons.Rounded.UploadFile
                            )
                            Spacer(Modifier.height(8.dp))
                            GoldOutlinedButton(
                                text = "افزودن نمونه آزمایشی مدرک",
                                onClick = {
                                    val sampleIndex = state.documents.size
                                    val asset = if (sampleIndex % 2 == 0) "calibration_device.jpg" else "generator.jpg"
                                    viewModel.addDocument(AppConstants.ASSET_BASE + asset)
                                },
                                modifier = Modifier.fillMaxWidth(), enabled = state.documents.size < 4, icon = Icons.Rounded.Image
                            )
                        }
                    }
                    InfoBanner("اطلاعات و مدارک شما فقط توسط مدیر سیستم بررسی می‌شود. تا زمان تأیید، امکان پذیرش درخواست خدمات وجود ندارد.")
                    GoldGradientButton(
                        text = "ارسال مدارک برای بررسی", onClick = viewModel::submit,
                        modifier = Modifier.fillMaxWidth(), loading = state.submitting, icon = Icons.Rounded.Verified
                    )
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MutedText, modifier = Modifier.width(130.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = InkText, modifier = Modifier.weight(1f))
    }
}

@Composable
fun TechnicianDashboardScreen(
    onBack: () -> Unit,
    onRequestDetail: (String) -> Unit,
    onApply: () -> Unit,
    viewModel: TechnicianDashboardViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var tab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(message) {
        val m = message
        if (m != null) { snackbarHostState.showSnackbar(m); viewModel.clearMessage() }
    }

    Scaffold(containerColor = CreamBackground, snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(CreamBackground)) {
            ScreenHeader(title = "میز کار تکنسین", subtitle = state.profile?.specialty ?: "مدیریت کارهای خدمات", onBack = onBack)
            if (state.loading) {
                LoadingView(modifier = Modifier.weight(1f))
            } else if (state.user == null) {
                EmptyState(icon = Icons.Rounded.Engineering, title = "وارد حساب شوید", subtitle = "برای مشاهده میز کار تکنسین وارد حساب کاربری خود شوید.", modifier = Modifier.weight(1f))
            } else {
                val profile = state.profile
                val approved = profile?.verificationStatus == APPROVED
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        GoldCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(GoldSoft), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Engineering, null, tint = GoldDark)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(state.user?.fullName.orEmpty(), style = MaterialTheme.typography.titleMedium)
                                        Text(profile?.specialty ?: "تخصص هنوز ثبت نشده", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    }
                                    StatusBadge(profile?.verificationStatus?.title ?: NOT_SUBMITTED.title, profile?.verificationStatus?.badgeColors() ?: NOT_SUBMITTED.badgeColors())
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DashStat("امتیاز", if (approved) formatRating(profile?.rating ?: 0.0) else "—", Modifier.weight(1f))
                                    DashStat("کارهای تکمیل‌شده", toPersianDigits((profile?.completedJobs ?: 0).toString()), Modifier.weight(1f))
                                    DashStat("کارهای فعال", toPersianDigits(state.myJobs.size.toString()), Modifier.weight(1f))
                                }
                                if (!approved) {
                                    Spacer(Modifier.height(10.dp))
                                    InfoBanner(
                                        when (profile?.verificationStatus) {
                                            PENDING -> "مدارک شما در انتظار تأیید مدیر است. تا زمان تأیید، امکان پذیرش درخواست وجود ندارد."
                                            REJECTED -> "مدارک شما رد شده است: ${profile?.rejectionReason ?: "اطلاعات ناقص"}. لطفاً مدارک را اصلاح و دوباره ارسال کنید."
                                            else -> "برای پذیرش درخواست‌ها ابتدا اطلاعات حرفه‌ای و مدارک خود را ارسال کنید."
                                        },
                                        positive = false
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    GoldGradientButton(
                                        text = if (profile?.verificationStatus == REJECTED) "اصلاح و ارسال مجدد مدارک" else "تکمیل پروفایل حرفه‌ای",
                                        onClick = onApply, modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            GoldChip("کارهای موجود (${toPersianDigits(state.availableJobs.size.toString())})", tab == 0, { tab = 0 }, modifier = Modifier.weight(1f))
                            GoldChip("کارهای من (${toPersianDigits(state.myJobs.size.toString())})", tab == 1, { tab = 1 }, modifier = Modifier.weight(1f))
                            GoldChip("تاریخچه", tab == 2, { tab = 2 }, modifier = Modifier.weight(1f))
                        }
                    }
                    when (tab) {
                        0 -> {
                            if (state.availableJobs.isEmpty()) {
                                item {
                                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                                        Text("در حال حاضر درخواست خدمات جدیدی در صف پذیرش نیست.", style = MaterialTheme.typography.bodyMedium, color = MutedText, modifier = Modifier.padding(18.dp))
                                    }
                                }
                            } else {
                                items(state.availableJobs, key = { it.id }) { job ->
                                    JobCard(
                                        job = job, approved = approved, busy = state.busyJobId == job.id,
                                        primaryText = "پذیرش درخواست", onPrimary = { viewModel.accept(job) },
                                        onClick = { onRequestDetail(job.id) }
                                    )
                                }
                            }
                        }
                        1 -> {
                            if (state.myJobs.isEmpty()) {
                                item {
                                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                                        Text("کار فعالی ندارید. از تب «کارهای موجود» یک درخواست را بپذیرید.", style = MaterialTheme.typography.bodyMedium, color = MutedText, modifier = Modifier.padding(18.dp))
                                    }
                                }
                            } else {
                                items(state.myJobs, key = { it.id }) { job ->
                                    JobCard(
                                        job = job, approved = approved, busy = state.busyJobId == job.id,
                                        primaryText = if (job.status == ServiceStatus.ACCEPTED) "شروع کار" else "تکمیل کار",
                                        onPrimary = {
                                            viewModel.updateStatus(
                                                job,
                                                if (job.status == ServiceStatus.ACCEPTED) ServiceStatus.IN_PROGRESS else ServiceStatus.COMPLETED
                                            )
                                        },
                                        onClick = { onRequestDetail(job.id) }
                                    )
                                }
                            }
                        }
                        else -> {
                            if (state.historyJobs.isEmpty()) {
                                item {
                                    GoldCard(modifier = Modifier.fillMaxWidth()) {
                                        Text("هنوز کار تکمیل‌شده‌ای ندارید.", style = MaterialTheme.typography.bodyMedium, color = MutedText, modifier = Modifier.padding(18.dp))
                                    }
                                }
                            } else {
                                items(state.historyJobs, key = { it.id }) { job ->
                                    JobCard(job = job, approved = approved, busy = false, primaryText = null, onPrimary = {}, onClick = { onRequestDetail(job.id) })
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
private fun DashStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = CreamBackground, shape = RoundedCornerShape(14.dp)) {
        Column(modifier = Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = GoldDark, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MutedText, maxLines = 1)
        }
    }
}

@Composable
private fun JobCard(
    job: ServiceRequest,
    approved: Boolean,
    busy: Boolean,
    primaryText: String?,
    onPrimary: () -> Unit,
    onClick: () -> Unit
) {
    GoldCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = GoldSoft, shape = RoundedCornerShape(50)) {
                    Text(job.serviceCategoryName.ifBlank { "خدمات" }, style = MaterialTheme.typography.labelSmall, color = GoldDark, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                }
                Spacer(Modifier.weight(1f))
                StatusBadge(job.status.title, job.status.badgeColors())
            }
            Spacer(Modifier.height(8.dp))
            Text("${job.equipmentType} • ${job.brand} ${job.model}", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(job.problemDescription, style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 2)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CalendarMonth, null, tint = MutedText, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(formatJalaliDate(job.preferredDate), style = MaterialTheme.typography.bodySmall, color = MutedText)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, null, tint = MutedText, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(job.preferredTime, style = MaterialTheme.typography.bodySmall, color = MutedText)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.LocationOn, null, tint = MutedText, modifier = Modifier.size(15.dp).padding(top = 2.dp))
                Spacer(Modifier.width(4.dp))
                Text(job.addressText, style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 2)
            }
            if (job.priceEstimate > 0) {
                Spacer(Modifier.height(6.dp))
                Text("برآورد هزینه پایه: ${formatToman(job.priceEstimate)}", style = MaterialTheme.typography.labelMedium, color = GoldDark)
            }
            if (primaryText != null) {
                Spacer(Modifier.height(10.dp))
                GoldGradientButton(
                    text = if (busy) "در حال انجام..." else primaryText,
                    onClick = onPrimary,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !busy && approved,
                    loading = busy,
                    icon = when (primaryText) {
                        "پذیرش درخواست" -> Icons.Rounded.CheckCircle
                        "شروع کار" -> Icons.Rounded.PlayArrow
                        else -> Icons.Rounded.CheckCircle
                    }
                )
                if (job.status == ServiceStatus.PENDING && !approved) {
                    Spacer(Modifier.height(4.dp))
                    Text("پس از تأیید مدارک توسط مدیر، دکمه پذیرش فعال می‌شود.", style = MaterialTheme.typography.labelSmall, color = WarningAmber)
                }
            }
        }
    }
}
