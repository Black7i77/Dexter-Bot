package com.black7i77.dexterbot.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DexterColors = darkColorScheme(
    primary = Color(0xFFD4143C),
    onPrimary = Color.White,
    secondary = Color(0xFFFF5A76),
    background = Color(0xFF08090B),
    surface = Color(0xFF111318),
    surfaceVariant = Color(0xFF191C22),
    onBackground = Color(0xFFF2F3F5),
    onSurface = Color(0xFFF2F3F5),
    outline = Color(0xFF3B3F48)
)

@Composable
fun DexterBotTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DexterColors, content = content)
}
