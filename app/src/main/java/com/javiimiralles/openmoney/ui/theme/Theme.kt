package com.javiimiralles.openmoney.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalOpenMoneyColors = staticCompositionLocalOf { LightOpenMoneyColors }
val LocalOpenMoneyTypography = staticCompositionLocalOf { DefaultOpenMoneyTypography }

private val MaterialLightColors = lightColorScheme(
    primary = LightOpenMoneyColors.ink,
    onPrimary = LightOpenMoneyColors.onInk,
    primaryContainer = LightOpenMoneyColors.surfaceSubtle,
    onPrimaryContainer = LightOpenMoneyColors.ink,
    secondary = LightOpenMoneyColors.textSecondary,
    onSecondary = LightOpenMoneyColors.onInk,
    secondaryContainer = LightOpenMoneyColors.surfaceSubtle,
    onSecondaryContainer = LightOpenMoneyColors.ink,
    tertiary = LightOpenMoneyColors.investment,
    onTertiary = LightOpenMoneyColors.onInk,
    background = LightOpenMoneyColors.canvas,
    onBackground = LightOpenMoneyColors.ink,
    surface = LightOpenMoneyColors.surface,
    onSurface = LightOpenMoneyColors.ink,
    surfaceVariant = LightOpenMoneyColors.surfaceSubtle,
    onSurfaceVariant = LightOpenMoneyColors.textSecondary,
    surfaceContainerLowest = LightOpenMoneyColors.canvas,
    surfaceContainerLow = LightOpenMoneyColors.surfaceElevated,
    surfaceContainer = LightOpenMoneyColors.surfaceSubtle,
    surfaceContainerHigh = LightOpenMoneyColors.surfaceSubtle,
    surfaceContainerHighest = LightOpenMoneyColors.border,
    outline = LightOpenMoneyColors.border,
    outlineVariant = LightOpenMoneyColors.borderSubtle,
    error = LightOpenMoneyColors.negative,
    onError = LightOpenMoneyColors.onInk,
)

private val MaterialDarkColors = darkColorScheme(
    primary = DarkOpenMoneyColors.ink,
    onPrimary = DarkOpenMoneyColors.onInk,
    primaryContainer = DarkOpenMoneyColors.surfaceSubtle,
    onPrimaryContainer = DarkOpenMoneyColors.ink,
    secondary = DarkOpenMoneyColors.textSecondary,
    onSecondary = DarkOpenMoneyColors.onInk,
    secondaryContainer = DarkOpenMoneyColors.surfaceSubtle,
    onSecondaryContainer = DarkOpenMoneyColors.ink,
    tertiary = DarkOpenMoneyColors.investment,
    onTertiary = DarkOpenMoneyColors.onInk,
    background = DarkOpenMoneyColors.canvas,
    onBackground = DarkOpenMoneyColors.ink,
    surface = DarkOpenMoneyColors.surface,
    onSurface = DarkOpenMoneyColors.ink,
    surfaceVariant = DarkOpenMoneyColors.surfaceSubtle,
    onSurfaceVariant = DarkOpenMoneyColors.textSecondary,
    surfaceContainerLowest = DarkOpenMoneyColors.canvas,
    surfaceContainerLow = DarkOpenMoneyColors.surfaceElevated,
    surfaceContainer = DarkOpenMoneyColors.surfaceSubtle,
    surfaceContainerHigh = DarkOpenMoneyColors.surfaceSubtle,
    surfaceContainerHighest = DarkOpenMoneyColors.border,
    outline = DarkOpenMoneyColors.border,
    outlineVariant = DarkOpenMoneyColors.borderSubtle,
    error = DarkOpenMoneyColors.negative,
    onError = DarkOpenMoneyColors.onInk,
)

private val MaterialTypography = Typography(
    displayMedium = DefaultOpenMoneyTypography.displayAmount,
    headlineSmall = DefaultOpenMoneyTypography.screenTitle,
    titleMedium = DefaultOpenMoneyTypography.topBarTitle,
    titleSmall = DefaultOpenMoneyTypography.sectionTitle,
    bodyLarge = DefaultOpenMoneyTypography.bodyLg,
    bodyMedium = DefaultOpenMoneyTypography.bodyMd,
    bodySmall = DefaultOpenMoneyTypography.bodySm,
    labelLarge = DefaultOpenMoneyTypography.buttonMd,
    labelMedium = DefaultOpenMoneyTypography.bodySmStrong,
    labelSmall = DefaultOpenMoneyTypography.caption,
)

object OpenMoneyTheme {
    val colors: OpenMoneyColors
        @Composable
        @ReadOnlyComposable
        get() = LocalOpenMoneyColors.current

    val typography: OpenMoneyTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalOpenMoneyTypography.current
}

@Composable
fun OpenMoneyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val openMoneyColors = if (darkTheme) DarkOpenMoneyColors else LightOpenMoneyColors
    val materialColors = if (darkTheme) MaterialDarkColors else MaterialLightColors

    CompositionLocalProvider(
        LocalOpenMoneyColors provides openMoneyColors,
        LocalOpenMoneyTypography provides DefaultOpenMoneyTypography,
    ) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = MaterialTypography,
            content = content,
        )
    }
}
