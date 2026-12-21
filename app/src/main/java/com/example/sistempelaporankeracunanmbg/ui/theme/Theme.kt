package com.example.sistempelaporankeracunanmbg.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = ClinicalCyanLight,
    onPrimary = OnClinicalCyanLight,
    primaryContainer = ClinicalCyanContainerLight,
    onPrimaryContainer = OnClinicalCyanContainerLight,
    secondary = HealthEmeraldLight,
    onSecondary = OnHealthEmeraldLight,
    secondaryContainer = HealthEmeraldContainerLight,
    onSecondaryContainer = OnHealthEmeraldContainerLight,
    tertiary = ClinicalTealLight,
    onTertiary = OnClinicalTealLight,
    tertiaryContainer = ClinicalTealContainerLight,
    onTertiaryContainer = OnClinicalTealContainerLight,
    background = ClinicalBackgroundLight,
    onBackground = ClinicalOnSurfaceLight,
    surface = ClinicalSurfaceLight,
    onSurface = ClinicalOnSurfaceLight,
    surfaceVariant = ClinicalSurfaceVariantLight,
    onSurfaceVariant = ClinicalOnSurfaceVariantLight,
    outline = ClinicalOutlineLight,
    outlineVariant = ClinicalOutlineVariantLight,
    error = ClinicalErrorLight,
    onError = OnClinicalErrorLight,
    errorContainer = ClinicalErrorContainerLight,
    onErrorContainer = OnClinicalErrorContainerLight,
)

private val DarkColorScheme = darkColorScheme(
    primary = ClinicalCyanDark,
    onPrimary = OnClinicalCyanDark,
    primaryContainer = ClinicalCyanContainerDark,
    onPrimaryContainer = OnClinicalCyanContainerDark,
    secondary = HealthEmeraldDark,
    onSecondary = OnHealthEmeraldDark,
    secondaryContainer = HealthEmeraldContainerDark,
    onSecondaryContainer = OnHealthEmeraldContainerDark,
    tertiary = ClinicalTealDark,
    onTertiary = OnClinicalTealDark,
    tertiaryContainer = ClinicalTealContainerDark,
    onTertiaryContainer = OnClinicalTealContainerDark,
    background = ClinicalBackgroundDark,
    onBackground = ClinicalOnSurfaceDark,
    surface = ClinicalSurfaceDark,
    onSurface = ClinicalOnSurfaceDark,
    surfaceVariant = ClinicalSurfaceVariantDark,
    onSurfaceVariant = ClinicalOnSurfaceVariantDark,
    outline = ClinicalOutlineDark,
    outlineVariant = ClinicalOutlineVariantDark,
    error = ClinicalErrorDark,
    onError = OnClinicalErrorDark,
    errorContainer = ClinicalErrorContainerDark,
    onErrorContainer = OnClinicalErrorContainerDark,
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

object MbgTheme {
    val extendedColors: ExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedColors.current
}

@Composable
fun SistemPelaporanKeracunanMBGTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep healthcare palette consistent across Android 12+ devices during clinical reporting
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MbgTypography,
            shapes = MbgShapes,
            content = content,
        )
    }
}
