package com.example.a0178_wardrobee.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Skema warna terang dengan warna utama biru
private val LightColors = lightColorScheme(
    primary = Blue500,
    onPrimary = Color.White,
    primaryContainer = Blue100,
    onPrimaryContainer = Blue700,
    secondary = Blue700,
    onSecondary = Color.White,
    background = Blue50,
    onBackground = TextDark,
    surface = Color.White,
    onSurface = TextDark,
    surfaceVariant = Blue50,
    onSurfaceVariant = TextGray,
    outline = Blue200,
    error = ErrorRed,
    onError = Color.White
)

// Tema aplikasi Wardrobee. Typography diambil dari file Type.kt bawaan project.
@Composable
fun WardrobeeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}