package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val QBotLightColorScheme = lightColorScheme(
    primary = RoyalBlue,
    onPrimary = PureWhite,
    primaryContainer = SoftSlateSurface,
    onPrimaryContainer = DeepNavy,
    secondary = TurquoiseAccent,
    onSecondary = PureWhite,
    secondaryContainer = TurquoiseSoft,
    onSecondaryContainer = DeepNavy,
    tertiary = GoldAccent,
    onTertiary = DeepNavy,
    tertiaryContainer = GoldSoft,
    onTertiaryContainer = DeepNavy,
    background = IceBackground,
    onBackground = TextPrimaryDark,
    surface = PureWhite,
    onSurface = TextPrimaryDark,
    surfaceVariant = SoftSlateSurface,
    onSurfaceVariant = TextSecondaryMuted,
    outline = OutlineBlue,
    error = ErrorCrimson,
    onError = PureWhite,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorCrimson
)

private val QBotDarkColorScheme = darkColorScheme(
    primary = RoyalBlueLight,
    onPrimary = DeepNavy,
    primaryContainer = DeepNavyLight,
    onPrimaryContainer = PureWhite,
    secondary = TurquoiseAccent,
    onSecondary = DeepNavy,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = TurquoiseSoft,
    tertiary = GoldBright,
    onTertiary = DeepNavy,
    tertiaryContainer = DeepNavyLight,
    onTertiaryContainer = GoldSoft,
    background = DarkBg,
    onBackground = PureWhite,
    surface = DarkSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = SoftSlateSurface,
    outline = DeepNavyLight,
    error = ErrorSoft,
    onError = ErrorCrimson
)

val QBotShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun QBotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) QBotDarkColorScheme else QBotLightColorScheme

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = QBotTypography,
            shapes = QBotShapes,
            content = content
        )
    }
}
