package com.goldtech.app.presentation.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldtech.app.core.utils.AppConstants
import com.goldtech.app.core.utils.toPersianDigits
import com.goldtech.app.presentation.components.ErrorBanner
import com.goldtech.app.presentation.components.GoldCard
import com.goldtech.app.presentation.components.GoldGradientButton
import com.goldtech.app.presentation.components.GoldLogoMark
import com.goldtech.app.presentation.components.GoldTextField
import com.goldtech.app.presentation.components.GoldWordmark
import com.goldtech.app.presentation.components.InfoBanner
import com.goldtech.app.presentation.theme.CreamBackground
import com.goldtech.app.presentation.theme.CreamDeep
import com.goldtech.app.presentation.theme.GoldDark
import com.goldtech.app.presentation.theme.GoldPrimary
import com.goldtech.app.presentation.theme.GoldSecondary
import com.goldtech.app.presentation.theme.GoldSoft
import com.goldtech.app.presentation.theme.InkText
import com.goldtech.app.presentation.theme.MutedText
import com.goldtech.app.presentation.theme.OutlineSoft
import com.goldtech.app.presentation.theme.SurfaceWhite

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CreamBackground, GoldSoft))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            GoldLogoMark(86.dp)
            Spacer(Modifier.height(14.dp))
            Text("گلدتک", style = MaterialTheme.typography.headlineLarge, color = GoldDark)
            Spacer(Modifier.height(6.dp))
            Text("تجارت و خدمات تجهیزات صنعتی", style = MaterialTheme.typography.bodyMedium, color = MutedText)
        }
    }
}

@Composable
fun AuthScreen(
    onGuest: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(scroll)
            .imePadding()
            .navigationBarsPadding()
    ) {
        // ---------- Hero ----------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                .background(Brush.linearGradient(listOf(GoldPrimary, GoldSecondary)))
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 26.dp)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Verified, null, tint = Color.White, modifier = Modifier.size(34.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("گلدتک", color = Color.White, style = MaterialTheme.typography.headlineLarge)
                        Text("GoldTech Industrial", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    "تجهیزات صنعتی مطمئن،\nخدمات تخصصی در محل شما",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    lineHeight = MaterialTheme.typography.headlineMedium.lineHeight
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "خرید تجهیزات نو، بازار دست دوم تأییدشده و تکنسین‌های احراز هویت‌شده؛ همه در یک اپلیکیشن.",
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("تأیید اصالت", "پرداخت امن", "تکنسین مجاز").forEach { label ->
                        Surface(color = Color.White.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                            Text(
                                label,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 20.dp)) {
            GoldCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    if (state.step != AuthStep.OTP) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CreamDeep)
                                .padding(4.dp)
                        ) {
                            AuthTab("ورود", state.step == AuthStep.LOGIN, Modifier.weight(1f)) { viewModel.switchMode(AuthStep.LOGIN) }
                            AuthTab("ثبت‌نام", state.step == AuthStep.REGISTER, Modifier.weight(1f)) { viewModel.switchMode(AuthStep.REGISTER) }
                        }
                        Spacer(Modifier.height(16.dp))
                    }

                    if (state.error != null) {
                        ErrorBanner(message = state.error ?: "", onDismiss = viewModel::clearError)
                        Spacer(Modifier.height(12.dp))
                    }
                    if (state.info != null) {
                        InfoBanner(message = state.info ?: "")
                        Spacer(Modifier.height(12.dp))
                    }

                    when (state.step) {
                        AuthStep.LOGIN -> {
                            Text("ورود به حساب کاربری", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(4.dp))
                            Text("شماره موبایل و رمز عبور خود را وارد کنید.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                            Spacer(Modifier.height(14.dp))
                            GoldTextField(
                                value = state.phone, onValueChange = viewModel::setPhone,
                                label = "شماره موبایل", placeholder = "۰۹۱۲۱۲۳۴۵۶۷",
                                keyboardType = KeyboardType.Phone, leadingIcon = Icons.Rounded.PhoneAndroid
                            )
                            Spacer(Modifier.height(10.dp))
                            GoldTextField(
                                value = state.password, onValueChange = viewModel::setPassword,
                                label = "رمز عبور", placeholder = "حداقل ۶ کاراکتر",
                                keyboardType = KeyboardType.Password, leadingIcon = Icons.Rounded.Lock
                            )
                            Spacer(Modifier.height(16.dp))
                            GoldGradientButton(
                                text = "ورود به گلدتک", onClick = viewModel::login,
                                modifier = Modifier.fillMaxWidth(), loading = state.loading
                            )
                            Spacer(Modifier.height(10.dp))
                            GoldGradientButton(
                                text = "ادامه به عنوان مهمان", onClick = onGuest,
                                modifier = Modifier.fillMaxWidth(), enabled = !state.loading
                            )
                        }

                        AuthStep.REGISTER -> {
                            Text("ساخت حساب جدید", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(4.dp))
                            Text("پس از ثبت‌نام، کد تأیید پیامک‌شده را وارد می‌کنید.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                            Spacer(Modifier.height(14.dp))
                            GoldTextField(
                                value = state.fullName, onValueChange = viewModel::setFullName,
                                label = "نام و نام خانوادگی", leadingIcon = Icons.Rounded.Person
                            )
                            Spacer(Modifier.height(10.dp))
                            GoldTextField(
                                value = state.phone, onValueChange = viewModel::setPhone,
                                label = "شماره موبایل", placeholder = "۰۹۱۲۱۲۳۴۵۶۷",
                                keyboardType = KeyboardType.Phone, leadingIcon = Icons.Rounded.PhoneAndroid
                            )
                            Spacer(Modifier.height(10.dp))
                            GoldTextField(
                                value = state.password, onValueChange = viewModel::setPassword,
                                label = "رمز عبور", placeholder = "حداقل ۶ کاراکتر",
                                keyboardType = KeyboardType.Password, leadingIcon = Icons.Rounded.Lock
                            )
                            Spacer(Modifier.height(16.dp))
                            GoldGradientButton(
                                text = "دریافت کد تأیید", onClick = viewModel::requestOtp,
                                modifier = Modifier.fillMaxWidth(), loading = state.loading
                            )
                        }

                        AuthStep.OTP -> {
                            Text("تأیید شماره موبایل", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(4.dp))
                            Text("کد ۶ رقمی ارسال‌شده را وارد کنید.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                            Spacer(Modifier.height(14.dp))
                            if (!state.devCode.isNullOrBlank()) {
                                Surface(
                                    color = GoldSoft, shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.setOtp(state.devCode.orEmpty()) }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text("حالت توسعه — کد تأیید آزمایشی", style = MaterialTheme.typography.labelSmall, color = GoldDark)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            state.devCode.orEmpty().toPersianDigits(),
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = GoldDark,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text("برای پر کردن خودکار لمس کنید.", style = MaterialTheme.typography.labelSmall, color = MutedText)
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                            }
                            GoldTextField(
                                value = state.otp, onValueChange = viewModel::setOtp,
                                label = "کد تأیید ۶ رقمی", keyboardType = KeyboardType.Number,
                                placeholder = "۱۲۳۴۵۶", leadingIcon = Icons.Rounded.Lock
                            )
                            Spacer(Modifier.height(16.dp))
                            GoldGradientButton(
                                text = "تأیید و ساخت حساب", onClick = viewModel::verifyOtp,
                                modifier = Modifier.fillMaxWidth(), loading = state.loading
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    "ارسال مجدد کد", style = MaterialTheme.typography.labelMedium, color = GoldDark,
                                    modifier = Modifier.clickable(enabled = !state.loading) { viewModel.resendOtp() }.padding(8.dp)
                                )
                                Text(
                                    "ویرایش اطلاعات", style = MaterialTheme.typography.labelMedium, color = MutedText,
                                    modifier = Modifier.clickable { viewModel.switchMode(AuthStep.REGISTER) }.padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            Text("ورود سریع با حساب‌های نمونه", style = MaterialTheme.typography.titleMedium, color = InkText)
            Spacer(Modifier.height(4.dp))
            Text("رمز عبور همه حساب‌های نمونه: ${AppConstants.DEMO_PASSWORD.toPersianDigits()}", style = MaterialTheme.typography.bodySmall, color = MutedText)
            Spacer(Modifier.height(10.dp))

            DemoAccountCard(
                title = "مدیر سیستم", name = "امیرحسین نادری", phone = AppConstants.DEMO_ADMIN_PHONE,
                description = "مدیریت کاربران، تکنسین‌ها، محصولات، سفارش‌ها و آگهی‌ها",
                icon = Icons.Rounded.AdminPanelSettings, onClick = { viewModel.quickLogin(AppConstants.DEMO_ADMIN_PHONE) }
            )
            Spacer(Modifier.height(8.dp))
            DemoAccountCard(
                title = "مشتری", name = "سارا محمدی", phone = AppConstants.DEMO_CUSTOMER_PHONE,
                description = "خرید، پیگیری سفارش، درخواست خدمات و ثبت آگهی",
                icon = Icons.Rounded.Person, onClick = { viewModel.quickLogin(AppConstants.DEMO_CUSTOMER_PHONE) }
            )
            Spacer(Modifier.height(8.dp))
            DemoAccountCard(
                title = "تکنسین تأییدشده", name = "مهدی کریمی", phone = AppConstants.DEMO_TECHNICIAN_PHONE,
                description = "مشاهده و پذیرش کارهای Available و مدیریت کارهای تخصیص‌یافته",
                icon = Icons.Rounded.Engineering, onClick = { viewModel.quickLogin(AppConstants.DEMO_TECHNICIAN_PHONE) }
            )
            Spacer(Modifier.height(8.dp))
            DemoAccountCard(
                title = "تکنسین در انتظار تأیید", name = "رضا احمدی", phone = AppConstants.DEMO_TECHNICIAN_PENDING_PHONE,
                description = "برای آزمایش جریان تأیید مدارک توسط مدیر سیستم",
                icon = Icons.Rounded.Verified, onClick = { viewModel.quickLogin(AppConstants.DEMO_TECHNICIAN_PENDING_PHONE) }
            )
            Spacer(Modifier.height(18.dp))
            Text(
                "با ورود یا ثبت‌نام، قوانین استفاده و سیاست حفظ حریم خصوصی گلدتک را می‌پذیرید.",
                style = MaterialTheme.typography.bodySmall, color = MutedText, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun AuthTab(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(if (selected) SurfaceWhite else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) GoldDark else MutedText,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun DemoAccountCard(
    title: String,
    name: String,
    phone: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    GoldCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GoldSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = GoldDark, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = InkText)
                    Spacer(Modifier.width(8.dp))
                    Text("• $name", style = MaterialTheme.typography.labelSmall, color = MutedText)
                }
                Spacer(Modifier.height(2.dp))
                Text(description, style = MaterialTheme.typography.bodySmall, color = MutedText)
                Spacer(Modifier.height(3.dp))
                Text(phone.toPersianDigits(), style = MaterialTheme.typography.labelSmall, color = GoldDark)
            }
            Text("ورود سریع", style = MaterialTheme.typography.labelMedium, color = GoldDark, fontWeight = FontWeight.Bold)
        }
    }
}
