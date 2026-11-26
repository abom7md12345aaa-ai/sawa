package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.LocalAppLanguage

private val LightColorScheme = lightColorScheme(
    primary = SawaTechBlue,
    onPrimary = Color.White,
    primaryContainer = SawaBlueContainerLight,
    onPrimaryContainer = SawaOnBlueContainerLight,
    secondary = SawaCircuitGreen,
    onSecondary = Color(0xFF102600),
    secondaryContainer = SawaGreenContainerLight,
    onSecondaryContainer = SawaOnGreenContainerLight,
    tertiary = SawaAmberAccent,
    onTertiary = Color.White,
    tertiaryContainer = SawaAmberContainerLight,
    onTertiaryContainer = SawaOnAmberContainerLight,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceContainerLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,
    error = ErrorRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = SawaBlueDarkTheme,
    onPrimary = Color(0xFF002B5C),
    primaryContainer = SawaBlueContainerDark,
    onPrimaryContainer = SawaOnBlueContainerDark,
    secondary = SawaGreenDarkTheme,
    onSecondary = Color(0xFF183300),
    secondaryContainer = SawaGreenContainerDark,
    onSecondaryContainer = SawaOnGreenContainerDark,
    tertiary = Color(0xFFFFB77C),
    onTertiary = Color(0xFF472000),
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceContainerDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

val SawaSpaceShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SawaSpaceTheme(
    language: AppLanguage = AppLanguage.AR,
    themeMode: com.example.data.AppThemeMode = com.example.data.AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        com.example.data.AppThemeMode.LIGHT -> false
        com.example.data.AppThemeMode.DARK -> true
        com.example.data.AppThemeMode.SYSTEM -> systemDark
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val layoutDirection = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = sawaTypography(isArabic = language == AppLanguage.AR),
            shapes = SawaSpaceShapes,
            content = content
        )
    }
}
