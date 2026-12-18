package com.goldtech.app.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val GoldColors = lightColorScheme(
    primary = GoldPrimary,
    onPrimary = SurfaceWhite,
    primaryContainer = GoldSoft,
    onPrimaryContainer = GoldDark,
    secondary = GoldSecondary,
    onSecondary = InkText,
    secondaryContainer = CreamDeep,
    onSecondaryContainer = InkText,
    tertiary = InfoBlue,
    onTertiary = SurfaceWhite,
    background = CreamBackground,
    onBackground = InkText,
    surface = SurfaceWhite,
    onSurface = InkText,
    surfaceVariant = CreamDeep,
    onSurfaceVariant = MutedText,
    outline = OutlineSoft,
    outlineVariant = OutlineSoft,
    error = ErrorRed,
    onError = SurfaceWhite,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorRed
)

private val GoldShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun GoldTechTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = GoldColors,
            typography = GoldTypography,
            shapes = GoldShapes,
            content = content
        )
    }
}
