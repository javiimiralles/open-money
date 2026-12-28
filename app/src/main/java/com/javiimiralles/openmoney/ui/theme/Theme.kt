package com.javiimiralles.openmoney.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

val LocalOpenMoneyColors = staticCompositionLocalOf { LightOpenMoneyColors }
val LocalOpenMoneyTypography = staticCompositionLocalOf { DefaultOpenMoneyTypography }

private val MaterialLightColors = lightColorScheme(
    primary = LightOpenMoneyColors.ink,
    onPrimary = LightOpenMoneyColors.white,
    secondary = LightOpenMoneyColors.graphite,
    onSecondary = LightOpenMoneyColors.white,
    tertiary = LightOpenMoneyColors.actionBlue,
    onTertiary = LightOpenMoneyColors.white,
    background = LightOpenMoneyColors.paper,
    onBackground = LightOpenMoneyColors.ink,
    surface = LightOpenMoneyColors.white,
    onSurface = LightOpenMoneyColors.ink,
    surfaceVariant = LightOpenMoneyColors.paper,
    onSurfaceVariant = LightOpenMoneyColors.slate,
    outline = LightOpenMoneyColors.silver,
    error = LightOpenMoneyColors.negative,
    onError = LightOpenMoneyColors.white,
)

private val MaterialTypography = Typography(
    displayMedium = DefaultOpenMoneyTypography.displayMd,
    displaySmall = DefaultOpenMoneyTypography.displaySm,
    headlineSmall = DefaultOpenMoneyTypography.displayXs,
    titleMedium = DefaultOpenMoneyTypography.bodyMdStrong,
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
fun OpenMoneyTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalOpenMoneyColors provides LightOpenMoneyColors,
        LocalOpenMoneyTypography provides DefaultOpenMoneyTypography,
    ) {
        MaterialTheme(
            colorScheme = MaterialLightColors,
            typography = MaterialTypography,
            content = content,
        )
    }
}
