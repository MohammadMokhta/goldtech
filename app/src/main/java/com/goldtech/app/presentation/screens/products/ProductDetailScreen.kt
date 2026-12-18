package com.goldtech.app.presentation.screens.products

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.runtime.mutableIntStateOf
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
import com.goldtech.app.core.utils.formatJalaliDate
import com.goldtech.app.core.utils.formatNumber
import com.goldtech.app.core.utils.formatRating
import com.goldtech.app.core.utils.formatToman
import com.goldtech.app.presentation.components.ErrorBanner
import com.goldtech.app.presentation.components.GoldCard
import com.goldtech.app.presentation.components.GoldChip
import com.goldtech.app.presentation.components.GoldGradientButton
import com.goldtech.app.presentation.components.GoldImage
import com.goldtech.app.presentation.components.GoldTextField
import com.goldtech.app.presentation.components.LoadingView
import com.goldtech.app.presentation.components.ProductCard
import com.goldtech.app.presentation.components.QuantityStepper
import com.goldtech.app.presentation.components.RatingStars
import com.goldtech.app.presentation.components.ScreenHeader
import com.goldtech.app.presentation.components.SectionHeader
import com.goldtech.app.presentation.theme.CreamBackground
import com.goldtech.app.presentation.theme.ErrorRed
import com.goldtech.app.presentation.theme.GoldDark
import com.goldtech.app.presentation.theme.GoldSecondary
import com.goldtech.app.presentation.theme.GoldSoft
import com.goldtech.app.presentation.theme.InkText
import com.goldtech.app.presentation.theme.MutedText
import com.goldtech.app.presentation.theme.SuccessGreen
import com.goldtech.app.presentation.theme.SurfaceWhite

@Composable
fun ProductDetailScreen(
    onBack: () -> Unit,
    onCart: () -> Unit,
    onProduct: (String) -> Unit,
    onRequireLogin: () -> Unit,
    viewModel: ProductDetailViewModel = hiltViewModel()
) {
    val product by viewModel.product.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    val related by viewModel.related.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val loginRequired by viewModel.loginRequired.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var quantity by rememberSaveable { mutableIntStateOf(1) }
    var reviewRating by rememberSaveable { mutableIntStateOf(5) }
    var reviewComment by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(message) {
        val m = message
        if (m != null) {
            snackbarHostState.showSnackbar(m)
            viewModel.clearMessage()
        }
    }
    LaunchedEffect(loginRequired) {
        if (loginRequired) {
            viewModel.consumeLoginRequired()
            onRequireLogin()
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
            ScreenHeader(
                title = "جزئیات محصول",
                onBack = onBack,
                actions = {
                    Surface(shape = CircleShape, color = SurfaceWhite, shadowElevation = 1.dp, modifier = Modifier.size(42.dp).clickable { onCart() }) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.ShoppingCart, "سبد خرید", tint = GoldDark, modifier = Modifier.size(21.dp))
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(shape = CircleShape, color = SurfaceWhite, shadowElevation = 1.dp, modifier = Modifier.size(42.dp).clickable { viewModel.toggleFavorite() }) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, "علاقه‌مندی", tint = if (isFavorite) ErrorRed else GoldDark, modifier = Modifier.size(21.dp))
                        }
                    }
                }
            )

            val item = product
            if (item == null) {
                LoadingView(modifier = Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item {
                        GoldImage(
                            model = item.mainImage,
                            contentDescription = item.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .padding(horizontal = 18.dp),
                            shape = RoundedCornerShape(26.dp)
                        )
                    }
                    item {
                        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = GoldSoft, shape = RoundedCornerShape(50)) {
                                    Text(item.categoryName, style = MaterialTheme.typography.labelSmall, color = GoldDark, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                }
                                if (item.isFeatured) {
                                    Spacer(Modifier.width(8.dp))
                                    Surface(color = GoldDark, shape = RoundedCornerShape(50)) {
                                        Text("پیشنهاد ویژه", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(item.name, style = MaterialTheme.typography.headlineMedium, color = InkText)
                            Spacer(Modifier.height(4.dp))
                            Text("${item.brand} • ${item.model}", style = MaterialTheme.typography.bodyMedium, color = MutedText)
                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RatingStars(item.rating, size = 18.dp)
                                Spacer(Modifier.width(6.dp))
                                Text(formatRating(item.rating), style = MaterialTheme.typography.labelMedium)
                                Spacer(Modifier.width(6.dp))
                                Text("(${formatNumber(item.reviewCount)} نظر)", style = MaterialTheme.typography.bodySmall, color = MutedText)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    if (item.inStock) "موجود در انبار: ${formatNumber(item.stock)} عدد" else "ناموجود",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.inStock) SuccessGreen else ErrorRed
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    formatToman(item.priceToman),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = GoldDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    item {
                        GoldCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("درباره این محصول", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                Text(item.description, style = MaterialTheme.typography.bodyMedium, color = MutedText)
                                Spacer(Modifier.height(12.dp))
                                HorizontalDivider(color = com.goldtech.app.presentation.theme.OutlineSoft)
                                Spacer(Modifier.height(12.dp))
                                Text("مشخصات فنی", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                item.specifications.forEach { (key, value) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 5.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(key, style = MaterialTheme.typography.bodySmall, color = MutedText, modifier = Modifier.weight(1f))
                                        Text(value, style = MaterialTheme.typography.bodyMedium, color = InkText, modifier = Modifier.weight(1.2f))
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Spacer(Modifier.height(14.dp))
                        SectionHeader(
                            title = "دیدگاه مشتریان (${formatNumber(reviews.size)})",
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    }
                    if (reviews.isEmpty()) {
                        item {
                            GoldCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp)) {
                                Text(
                                    "هنوز دیدگاهی برای این محصول ثبت نشده است. اولین نفر باشید!",
                                    style = MaterialTheme.typography.bodyMedium, color = MutedText,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(reviews, key = { it.id }) { review ->
                            GoldCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 5.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(review.userName, style = MaterialTheme.typography.titleSmall)
                                        Text(formatJalaliDate(review.createdAt), style = MaterialTheme.typography.bodySmall, color = MutedText)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    RatingStars(review.rating.toDouble(), size = 14.dp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(review.comment, style = MaterialTheme.typography.bodyMedium, color = MutedText)
                                }
                            }
                        }
                    }
                    item {
                        GoldCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("ثبت دیدگاه شما", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    for (star in 1..5) {
                                        Icon(
                                            Icons.Rounded.Star,
                                            contentDescription = "امتیاز $star",
                                            tint = if (star <= reviewRating) GoldSecondary else GoldSoft,
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clickable { reviewRating = star }
                                                .padding(2.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                GoldTextField(
                                    value = reviewComment, onValueChange = { reviewComment = it },
                                    label = "تجربه خود از این محصول را بنویسید",
                                    singleLine = false, minLines = 2
                                )
                                Spacer(Modifier.height(10.dp))
                                GoldGradientButton(
                                    text = "ثبت دیدگاه",
                                    onClick = {
                                        viewModel.addReview(reviewRating, reviewComment)
                                        if (reviewComment.trim().length >= 3) reviewComment = ""
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    if (related.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(8.dp))
                            SectionHeader("محصولات مرتبط", modifier = Modifier.padding(horizontal = 18.dp))
                            Spacer(Modifier.height(8.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 18.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(related, key = { it.id }) { relatedProduct ->
                                    ProductCard(
                                        product = relatedProduct,
                                        onClick = { onProduct(relatedProduct.id) },
                                        modifier = Modifier.width(170.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(color = SurfaceWhite, shadowElevation = 10.dp, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            QuantityStepper(
                                quantity = quantity,
                                onDecrease = { if (quantity > 1) quantity-- },
                                onIncrease = { if (quantity < item.stock) quantity++ },
                                canIncrease = quantity < item.stock
                            )
                            Spacer(Modifier.width(10.dp))
                            GoldGradientButton(
                                text = if (item.inStock) "افزودن به سبد" else "ناموجود",
                                onClick = { viewModel.addToCart(quantity) },
                                enabled = item.inStock,
                                modifier = Modifier.weight(1f),
                                icon = Icons.Rounded.ShoppingCart
                            )
                        }
                        if (item.inStock) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "خرید فوری و پرداخت امن",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldDark,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.addToCart(quantity) { onCart() } }
                                    .padding(vertical = 5.dp, horizontal = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
