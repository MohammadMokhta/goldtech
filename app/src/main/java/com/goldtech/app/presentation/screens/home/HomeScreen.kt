package com.goldtech.app.presentation.screens.home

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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldtech.app.core.utils.formatNumber
import com.goldtech.app.domain.model.Listing
import com.goldtech.app.domain.model.Product
import com.goldtech.app.domain.model.ServiceCategory
import com.goldtech.app.presentation.components.GoldCard
import com.goldtech.app.presentation.components.GoldWordmark
import com.goldtech.app.presentation.components.ListingCard
import com.goldtech.app.presentation.components.LoadingView
import com.goldtech.app.presentation.components.ProductCard
import com.goldtech.app.presentation.components.SearchInput
import com.goldtech.app.presentation.components.SectionHeader
import com.goldtech.app.presentation.components.ServiceCategoryCard
import com.goldtech.app.presentation.theme.CreamBackground
import com.goldtech.app.presentation.theme.GoldDark
import com.goldtech.app.presentation.theme.GoldPrimary
import com.goldtech.app.presentation.theme.GoldSecondary
import com.goldtech.app.presentation.theme.GoldSoft
import com.goldtech.app.presentation.theme.InkText
import com.goldtech.app.presentation.theme.MutedText
import com.goldtech.app.presentation.theme.SurfaceWhite

@Composable
fun HomeScreen(
    onSearch: (String) -> Unit,
    onNotifications: () -> Unit,
    onCart: () -> Unit,
    onStore: () -> Unit,
    onServices: () -> Unit,
    onServiceCategory: (String) -> Unit,
    onMarketplace: () -> Unit,
    onProduct: (String) -> Unit,
    onListing: (String) -> Unit,
    onRequireLogin: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }

    if (state.loading) {
        LoadingView()
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GoldWordmark(compact = true)
                Spacer(Modifier.weight(1f))
                Surface(
                    shape = CircleShape,
                    color = SurfaceWhite,
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .size(42.dp)
                        .clickable { onCart() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.ShoppingCart, "سبد خرید", tint = GoldDark, modifier = Modifier.size(21.dp))
                    }
                }
                Spacer(Modifier.width(8.dp))
                Box {
                    Surface(
                        shape = CircleShape,
                        color = SurfaceWhite,
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .size(42.dp)
                            .clickable { onNotifications() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Notifications, "اعلان‌ها", tint = GoldDark, modifier = Modifier.size(21.dp))
                        }
                    }
                    if (state.unreadCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                formatNumber(state.unreadCount.coerceAtMost(9)),
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            SearchInput(
                value = query,
                onValueChange = { query = it },
                placeholder = "جستجوی تجهیزات، برند یا مدل...",
                onSearch = { onSearch(query) },
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
            )
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    PromoBanner(
                        title = "راه‌اندازی حرفه‌ای خط تولید",
                        subtitle = "نصب و آموزش توسط تکنسین‌های تأییدشده گلدتک",
                        action = "درخواست نصب",
                        icon = Icons.Rounded.Verified,
                        colors = listOf(GoldDark, GoldPrimary),
                        onClick = { onServiceCategory("svc_install") }
                    )
                }
                item {
                    PromoBanner(
                        title = "بازار مطمئن دست‌دوم",
                        subtitle = "هر آگهی پیش از انتشار توسط کارشناسان بررسی می‌شود",
                        action = "مشاهده آگهی‌ها",
                        icon = Icons.Rounded.EditNote,
                        colors = listOf(InkText, Color(0xFF4B3D2B)),
                        onClick = onMarketplace
                    )
                }
                item {
                    PromoBanner(
                        title = "فروش ویژه تجهیزات جوشکاری",
                        subtitle = "دستگاه‌های منتخب با قیمت ویژه کارگاهی",
                        action = "خرید از فروشگاه",
                        icon = Icons.Rounded.Whatshot,
                        colors = listOf(GoldPrimary, GoldSecondary),
                        onClick = onStore
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "خدمات تخصصی",
                actionText = "مشاهده همه",
                onAction = onServices,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.serviceCategories, key = { it.id }) { category: ServiceCategory ->
                    ServiceCategoryCard(
                        category = category,
                        onClick = { onServiceCategory(category.id) },
                        modifier = Modifier.width(136.dp)
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(18.dp))
            SectionHeader(
                title = "محصولات ویژه",
                actionText = "فروشگاه",
                onAction = onStore,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.featuredProducts, key = { it.id }) { product: Product ->
                    ProductCard(
                        product = product,
                        onClick = { onProduct(product.id) },
                        modifier = Modifier.width(184.dp)
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(20.dp))
            SectionHeader(
                title = "بازار دست‌دوم",
                actionText = "مشاهده همه",
                onAction = onMarketplace,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.listings, key = { it.id }) { listing: Listing ->
                    ListingCard(
                        listing = listing,
                        onClick = { onListing(listing.id) },
                        modifier = Modifier.width(204.dp)
                    )
                }
            }
        }

        if (state.recentlyViewed.isNotEmpty()) {
            item {
                Spacer(Modifier.height(20.dp))
                SectionHeader(
                    title = "بازدیدهای اخیر",
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.recentlyViewed, key = { it.id }) { product: Product ->
                        ProductCard(
                            product = product,
                            onClick = { onProduct(product.id) },
                            modifier = Modifier.width(170.dp)
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(18.dp))
            GoldCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .clickable { onServices() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(GoldSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Bolt, null, tint = GoldDark, modifier = Modifier.size(26.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("هر سوالی درباره تجهیزات دارید؟", style = MaterialTheme.typography.titleMedium)
                        Text("درخواست خدمات ثبت کنید تا تکنسین مجاز با شما تماس بگیرد.", style = MaterialTheme.typography.bodySmall, color = MutedText)
                    }
                    Text("ثبت درخواست", color = GoldDark, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PromoBanner(
    title: String,
    subtitle: String,
    action: String,
    icon: ImageVector,
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(304.dp)
            .height(154.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(colors))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(82.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(38.dp))
        }
        Column(modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(0.76f)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 2)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall, maxLines = 2)
            Spacer(Modifier.height(10.dp))
            Surface(color = Color.White.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                Text(
                    action,
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                )
            }
        }
    }
}
