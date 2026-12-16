package com.marrdev.fracasometro

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF0F0A1A)
val Surface1 = Color(0xFF1A1228)
val Purple = Color(0xFF9D6BFF)
val PurpleLight = Color(0xFFD2B8FF)
val PurpleDark = Color(0xFF5B2EBF)
val TextDim = Color(0xFFA99BC4)

private val Scheme = darkColorScheme(
    primary = Purple,
    onPrimary = Color.White,
    background = Bg,
    surface = Surface1,
    onBackground = Color(0xFFF1EAFF),
    onSurface = Color(0xFFF1EAFF)
)

@Composable
fun FracasometroTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
