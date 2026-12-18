package com.goldtech.app.presentation.screens.products

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Tune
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.goldtech.app.core.utils.formatNumber
import com.goldtech.app.core.utils.toPersianDigits
import com.goldtech.app.presentation.components.EmptyState
import com.goldtech.app.presentation.components.GoldCard
import com.goldtech.app.presentation.components.GoldChip
import com.goldtech.app.presentation.components.LoadingView
import com.goldtech.app.presentation.components.ProductCard
import com.goldtech.app.presentation.components.SearchInput
import com.goldtech.app.presentation.theme.CreamBackground
import com.goldtech.app.presentation.theme.GoldDark
import com.goldtech.app.presentation.theme.GoldPrimary
import com.goldtech.app.presentation.theme.InkText
import com.goldtech.app.presentation.theme.MutedText
import com.goldtech.app.presentation.theme.SurfaceWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreScreen(
    initialQuery: String,
    onBack: (() -> Unit)? = null,
    onCart: () -> Unit,
    onProduct: (String) -> Unit,
    onRequireLogin: () -> Unit,
    viewModel: StoreViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val loginRequired by viewModel.loginRequired.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showFilters by remember { mutableStateOf(false) }

    LaunchedEffect(initialQuery) {
        if (initialQuery.isNotBlank()) viewModel.setQuery(initialQuery)
    }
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("فروشگاه تجهیزات", style = MaterialTheme.typography.titleLarge, color = InkText)
                    Text(
                        "${formatNumber(state.products.size)} محصول از ${formatNumber(state.totalActiveCount)} محصول فعال",
                        style = MaterialTheme.typography.bodySmall, color = MutedText
                    )
                }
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
            }

            SearchInput(
                value = state.filters.query,
                onValueChange = viewModel::setQuery,
                placeholder = "نام محصول، برند یا مدل...",
                modifier = Modifier.padding(horizontal = 18.dp)
            )
            Spacer(Modifier.height(8.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    GoldChip("همه دسته‌ها", state.filters.categoryId == null, { viewModel.selectCategory(null) })
                }
                items(state.categories, key = { it.id }) { category ->
                    GoldChip(category.name, state.filters.categoryId == category.id, { viewModel.selectCategory(category.id) })
                }
            }
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GoldChip(
                    label = if (showFilters) "بستن فیلترها" else "فیلترها",
                    selected = showFilters || state.filters.onlyInStock || state.filters.priceFilter != PriceFilter.ALL || state.filters.brand != null,
                    onClick = { showFilters = !showFilters },
                    icon = Icons.Rounded.Tune
                )
                StoreSort.entries.forEach { sort ->
                    GoldChip(sort.title, state.filters.sort == sort, { viewModel.setSort(sort) }, icon = if (sort == StoreSort.POPULAR) Icons.Rounded.FilterList else null)
                }
                GoldChip("فقط موجود", state.filters.onlyInStock, { viewModel.toggleOnlyInStock() })
            }

            if (showFilters) {
                GoldCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("محدوده قیمت", style = MaterialTheme.typography.titleSmall, color = InkText)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PriceFilter.entries.forEach { price ->
                                GoldChip(price.title, state.filters.priceFilter == price, { viewModel.setPriceFilter(price) })
                            }
                        }
                        if (state.brands.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Text("برند", style = MaterialTheme.typography.titleSmall, color = InkText)
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                GoldChip("همه برندها", state.filters.brand == null, { viewModel.selectBrand(null) })
                                state.brands.forEach { brand ->
                                    GoldChip(brand, state.filters.brand == brand, { viewModel.selectBrand(brand) })
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "پاک کردن فیلترها",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldDark,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.clearFilters() }
                                    .padding(6.dp)
                            )
                            Text(
                                "بستن",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedText,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showFilters = false }
                                    .padding(6.dp)
                            )
                        }
                    }
                }
            }

            if (state.loading) {
                LoadingView(modifier = Modifier.weight(1f))
            } else if (state.products.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    EmptyState(
                        icon = Icons.Rounded.SearchOff,
                        title = "محصولی پیدا نشد",
                        subtitle = "فیلترها یا عبارت جستجو را تغییر دهید تا نتایج بیشتری ببینید.",
                        actionText = "پاک کردن فیلترها",
                        onAction = { viewModel.clearFilters() }
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.products, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            onClick = { onProduct(product.id) },
                            isFavorite = product.id in state.favoriteIds,
                            onFavorite = { viewModel.toggleFavorite(product.id) },
                            onAddToCart = { viewModel.addToCart(product.id) }
                        )
                    }
                }
            }
        }
    }
}
