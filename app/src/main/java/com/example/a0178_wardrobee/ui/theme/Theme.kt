package com.example.a0178_wardrobee.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Skema warna terang dengan warna utama biru lembut
private val LightColors = lightColorScheme(
    primary = Blue600,
    onPrimary = White,
    primaryContainer = Blue100,
    onPrimaryContainer = Blue700,
    secondary = Blue700,
    onSecondary = White,
    background = Blue50,
    onBackground = TextDark,
    surface = White,
    onSurface = TextDark,
    surfaceVariant = FieldFill,
    onSurfaceVariant = TextGray,
    surfaceContainerHigh = White,   // warna dasar dialog kalender
    outline = BorderSoft,
    outlineVariant = BorderSoft,
    error = ErrorRed,
    onError = White,
    errorContainer = ErrorRedLight,
    onErrorContainer = ErrorRed
)

// Bentuk sudut bawaan untuk komponen Material (menu dropdown, kartu, dan lain-lain)
private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

// Tema aplikasi Wardrobee: warna, ukuran huruf, dan bentuk sudut
@Composable
fun WardrobeeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}