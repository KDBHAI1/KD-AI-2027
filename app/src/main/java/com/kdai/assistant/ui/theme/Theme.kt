package com.kdai.assistant.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val KdBlack = Color(0xFF05060A)
val KdSurface = Color(0xFF0E1018)
val ElectricBlue = Color(0xFF2D9CFF)
val NeonPurple = Color(0xFFA855F7)

private val Dark = darkColorScheme(
    primary = ElectricBlue, secondary = NeonPurple,
    background = KdBlack, surface = KdSurface,
    onPrimary = Color.Black, onBackground = Color(0xFFF2F4FF), onSurface = Color(0xFFF2F4FF)
)
private val Light = lightColorScheme(
    primary = Color(0xFF1677D6), secondary = Color(0xFF7E22CE),
    background = Color(0xFFF6F7FB), surface = Color.White
)

@Composable
fun KdAiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
