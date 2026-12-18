package com.goldtech.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.HomeRepairService
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.StarHalf
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.goldtech.app.domain.model.Listing
import com.goldtech.app.domain.model.Product
import com.goldtech.app.domain.model.ServiceCategory
import com.goldtech.app.presentation.theme.BadgeColors
import com.goldtech.app.presentation.theme.CreamBackground
import com.goldtech.app.presentation.theme.CreamDeep
import com.goldtech.app.presentation.theme.ErrorRed
import com.goldtech.app.presentation.theme.GoldDark
import com.goldtech.app.presentation.theme.GoldPrimary
import com.goldtech.app.presentation.theme.GoldSecondary
import com.goldtech.app.presentation.theme.GoldSoft
import com.goldtech.app.presentation.theme.InkText
import com.goldtech.app.presentation.theme.MutedText
import com.goldtech.app.presentation.theme.OutlineSoft
import com.goldtech.app.presentation.theme.SurfaceWhite

fun categoryIcon(name: String): ImageVector = when (name.lowercase()) {
    "air", "compressor" -> Icons.Rounded.Air
    "welding" -> Icons.Rounded.Whatshot
    "power" -> Icons.Rounded.Bolt
    "cnc" -> Icons.Rounded.PrecisionManufacturing
    "hydraulic" -> Icons.Rounded.Compress
    "lifting" -> Icons.Rounded.LocalShipping
    "tools" -> Icons.Rounded.Handyman
    "repair" -> Icons.Rounded.Build
    "install" -> Icons.Rounded.HomeRepairService
    "calibrate" -> Icons.Rounded.Tune
    "maintain" -> Icons.Rounded.SettingsSuggest
    else -> Icons.Rounded.Construction
}

@Composable
fun GoldLogoMark(size: Dp = 46.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.3f))
            .background(Brush.linearGradient(listOf(GoldPrimary, GoldSecondary))),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Bolt,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.6f)
        )
    }
}

@Composable
fun GoldWordmark(compact: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        GoldLogoMark(if (compact) 38.dp else 46.dp)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = "گلدتک",
                style = MaterialTheme.typography.headlineMedium,
                color = GoldDark,
                fontWeight = FontWeight.Bold
            )
            if (!compact) {
                Text(
                    text = "تجارت و خدمات تجهیزات صنعتی",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedText
                )
            }
        }
    }
}

@Composable
fun GoldGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .height(54.dp)
            .clip(shape)
            .background(
                if (enabled && !loading) Brush.linearGradient(listOf(GoldPrimary, GoldSecondary))
                else Brush.linearGradient(listOf(OutlineSoft, OutlineSoft))
            )
            .clickable(enabled = enabled && !loading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (loading) {
            CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(24.dp))
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (icon != null) {
                    Icon(icon, null, tint = if (enabled) Color.White else MutedText, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) Color.White else MutedText,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun GoldOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (enabled) GoldPrimary.copy(alpha = 0.55f) else OutlineSoft)
    ) {
        if (icon != null) {
            Icon(icon, null, tint = if (enabled) GoldDark else MutedText, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, color = if (enabled) GoldDark else MutedText, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = InkText)
        if (actionText != null && onAction != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelMedium,
                color = GoldDark,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun StatusBadge(text: String, colors: BadgeColors, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = colors.background,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = text,
            color = colors.content,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
fun GoldCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = SurfaceWhite,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Card(
        modifier = if (onClick != null) modifier.clip(shape).clickable(onClick = onClick) else modifier,
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        content()
    }
}

@Composable
fun GoldTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
    isError: Boolean = false,
    supportingText: String? = null,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        placeholder = if (placeholder.isNotBlank()) ({ Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = MutedText.copy(alpha = 0.6f)) }) else null,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = singleLine,
        minLines = minLines,
        isError = isError,
        supportingText = supportingText?.let { { Text(it, color = if (isError) ErrorRed else MutedText, style = MaterialTheme.typography.bodySmall) } },
        leadingIcon = leadingIcon?.let { { Icon(it, null, tint = GoldDark.copy(alpha = 0.8f)) } },
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = InkText),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = GoldPrimary,
            unfocusedBorderColor = OutlineSoft,
            focusedLabelColor = GoldDark,
            unfocusedLabelColor = MutedText,
            cursorColor = GoldPrimary,
            focusedContainerColor = SurfaceWhite,
            unfocusedContainerColor = SurfaceWhite,
            disabledContainerColor = CreamDeep
        )
    )
}

@Composable
fun SearchInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "جستجو در گلدتک...",
    onSearch: (() -> Unit)? = null
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        GoldTextField(
            value = value,
            onValueChange = onValueChange,
            label = placeholder,
            modifier = Modifier.weight(1f),
            leadingIcon = Icons.Rounded.Search,
            keyboardType = KeyboardType.Text
        )
        if (onSearch != null) {
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(GoldPrimary, GoldSecondary)))
                    .clickable(onClick = onSearch),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Search, "جستجو", tint = Color.White)
            }
        }
    }
}

@Composable
fun GoldChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        color = if (selected) GoldPrimary else SurfaceWhite,
        shape = RoundedCornerShape(50),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (selected) GoldPrimary else OutlineSoft)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            if (icon != null) {
                Icon(icon, null, tint = if (selected) Color.White else GoldDark, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else InkText
            )
        }
    }
}

@Composable
fun GoldImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp)
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(GoldSoft, CreamDeep))),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.PrecisionManufacturing,
            contentDescription = null,
            tint = GoldPrimary.copy(alpha = 0.4f),
            modifier = Modifier.size(40.dp)
        )
        if (model != null && model.toString().isNotBlank()) {
            AsyncImage(
                model = model,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        }
    }
}

@Composable
fun QuantityStepper(
    quantity: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
    canIncrease: Boolean = true
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CreamBackground)
            .border(1.dp, OutlineSoft, RoundedCornerShape(14.dp))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onIncrease, enabled = canIncrease, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Rounded.Add, "افزایش", tint = if (canIncrease) GoldDark else MutedText.copy(alpha = 0.4f))
        }
        Text(
            text = com.goldtech.app.core.utils.formatNumber(quantity),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        IconButton(onClick = onDecrease, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Rounded.Remove, "کاهش", tint = GoldDark)
        }
    }
}

@Composable
fun RatingStars(rating: Double, modifier: Modifier = Modifier, size: Dp = 16.dp) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        for (index in 1..5) {
            val icon = when {
                rating >= index -> Icons.Rounded.Star
                rating >= index - 0.5 -> Icons.Rounded.StarHalf
                else -> Icons.Rounded.StarBorder
            }
            Icon(icon, null, tint = GoldSecondary, modifier = Modifier.size(size))
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(82.dp)
                .clip(CircleShape)
                .background(GoldSoft.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = GoldPrimary, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MutedText, textAlign = TextAlign.Center)
        if (actionText != null && onAction != null) {
            Spacer(Modifier.height(18.dp))
            GoldGradientButton(text = actionText, onClick = onAction, modifier = Modifier.width(200.dp))
        }
    }
}

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = GoldPrimary, strokeWidth = 3.dp)
            Spacer(Modifier.height(12.dp))
            Text("در حال بارگذاری...", style = MaterialTheme.typography.bodyMedium, color = MutedText)
        }
    }
}

@Composable
fun ErrorBanner(message: String, modifier: Modifier = Modifier, onDismiss: (() -> Unit)? = null) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = com.goldtech.app.presentation.theme.ErrorSoft,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                color = ErrorRed,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            if (onDismiss != null) {
                Text(
                    "بستن",
                    color = ErrorRed,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable(onClick = onDismiss).padding(6.dp)
                )
            }
        }
    }
}

@Composable
fun InfoBanner(message: String, modifier: Modifier = Modifier, positive: Boolean = true) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = if (positive) com.goldtech.app.presentation.theme.SuccessSoft else com.goldtech.app.presentation.theme.WarningSoft,
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text = message,
            color = if (positive) com.goldtech.app.presentation.theme.SuccessGreen else com.goldtech.app.presentation.theme.WarningAmber,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Surface(
                shape = CircleShape,
                color = SurfaceWhite,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .size(42.dp)
                    .clickable(onClick = onBack)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "بازگشت", tint = InkText)
                }
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = InkText)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        actions()
    }
}

@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = false,
    onFavorite: (() -> Unit)? = null,
    onAddToCart: (() -> Unit)? = null
) {
    GoldCard(modifier = modifier, onClick = onClick) {
        Column {
            Box {
                GoldImage(
                    model = product.mainImage,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.15f),
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
                )
                if (product.isFeatured) {
                    Surface(
                        color = GoldDark,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.Verified, null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("ویژه", color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                if (onFavorite != null) {
                    Surface(
                        shape = CircleShape,
                        color = SurfaceWhite.copy(alpha = 0.92f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .size(34.dp)
                            .clickable(onClick = onFavorite)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "علاقه‌مندی",
                                tint = if (isFavorite) ErrorRed else GoldDark,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
                if (!product.inStock) {
                    Surface(
                        color = InkText.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            "ناموجود",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = product.categoryName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedText,
                    maxLines = 1
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, null, tint = GoldSecondary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(
                        com.goldtech.app.core.utils.formatRating(product.rating),
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = com.goldtech.app.core.utils.formatToman(product.priceToman),
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldDark,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    if (onAddToCart != null) {
                        Surface(
                            shape = CircleShape,
                            color = if (product.inStock) GoldPrimary else OutlineSoft,
                            modifier = Modifier
                                .size(32.dp)
                                .clickable(enabled = product.inStock, onClick = onAddToCart)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.ShoppingCart, "افزودن به سبد", tint = Color.White, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ListingCard(
    listing: Listing,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GoldCard(modifier = modifier, onClick = onClick) {
        Column {
            Box {
                GoldImage(
                    model = listing.mainImage,
                    contentDescription = listing.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.25f),
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                )
                Surface(
                    color = SurfaceWhite.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        listing.condition,
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldDark,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(11.dp)) {
                Text(
                    listing.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    com.goldtech.app.core.utils.formatToman(listing.priceToman),
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldDark,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${listing.city} • ${listing.brand} ${listing.model}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ServiceCategoryCard(
    category: ServiceCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GoldCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(GoldSoft, CreamDeep))),
                contentAlignment = Alignment.Center
            ) {
                Icon(categoryIcon(category.icon), category.name, tint = GoldDark, modifier = Modifier.size(27.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                category.name,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
                minLines = 2
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "از ${com.goldtech.app.core.utils.formatToman(category.basePrice)}",
                style = MaterialTheme.typography.labelSmall,
                color = GoldDark,
                textAlign = TextAlign.Center
            )
        }
    }
}
