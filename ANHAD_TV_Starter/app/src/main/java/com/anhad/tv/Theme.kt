package com.anhad.tv

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF101116)
val SurfaceDark = Color(0xFF191A20)
val SurfaceRaised = Color(0xFF22232B)
val Ivory = Color(0xFFF5F4F1)
val Muted = Color(0xFF96969F)
val Accent = Color(0xFFB9A8E8)

private val AnhadColors = darkColorScheme(
    primary = Accent,
    onPrimary = Ink,
    background = Ink,
    onBackground = Ivory,
    surface = SurfaceDark,
    onSurface = Ivory,
    secondary = Muted
)

@Composable
fun AnhadTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AnhadColors,
        typography = MaterialTheme.typography,
        content = content
    )
}
