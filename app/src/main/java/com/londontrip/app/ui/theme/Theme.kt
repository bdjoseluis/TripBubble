package com.londontrip.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Accent      = Color(0xFFFFD93D)
val AccentDark  = Color(0xFFc9a900)
val Green       = Color(0xFF3DDC84)
val GreenDark   = Color(0xFF1e8048)
val Red         = Color(0xFFFF5C5C)
val BgColor     = Color(0xFF080909)
val Surface     = Color(0xFF111314)
val CardColor   = Color(0xFF181b1c)
val BorderColor = Color(0xFF252829)
val TextPrimary = Color(0xFFEEF0F2)
val TextMuted   = Color(0xFF6B7280)
val TextMutedLight = Color(0xFF9CA3AF)
val NavBlue     = Color(0xFF60A5FA)
val NavBlueDark = Color(0xFF1a2a4a)

private val DarkColorScheme = darkColorScheme(
    primary         = Accent,
    secondary       = Green,
    background      = BgColor,
    surface         = Surface,
    onPrimary       = Color.Black,
    onSecondary     = Color.Black,
    onBackground    = TextPrimary,
    onSurface       = TextPrimary,
    error           = Red,
)

@Composable
fun LondonTripTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content     = content
    )
}
