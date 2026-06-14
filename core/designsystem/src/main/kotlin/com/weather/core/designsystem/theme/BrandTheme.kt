package com.weather.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

data class BrandTheme(
    val lightColors: ColorScheme,
    val darkColors: ColorScheme,
    val typography: Typography,
)

val DefaultBrandTheme = BrandTheme(
    lightColors = lightColorScheme(
        primary = Color(0xFF6650A4),
        secondary = Color(0xFF625B71),
        tertiary = Color(0xFF7D5260),
    ),
    darkColors = darkColorScheme(
        primary = Color(0xFFD0BCFF),
        secondary = Color(0xFFCCC2DC),
        tertiary = Color(0xFFEFB8C8),
    ),
    typography = Typography(
        bodyLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp,
        ),
    ),
)
