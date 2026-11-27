package com.nokia.xpressmusic.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalPhoneColors = staticCompositionLocalOf { PhoneThemes[0] }

/** True for the touch interface (5800), false for the keypad one (Series 40). */
val LocalTouch = staticCompositionLocalOf { false }

@Composable
fun XpressTheme(theme: Int = 0, touch: Boolean = false, content: @Composable () -> Unit) {
    val colors = PhoneThemes.getOrElse(theme) { PhoneThemes[0] }
    val scheme = darkColorScheme(
        primary = colors.lcd,
        onPrimary = colors.lcdText,
        background = colors.body,
        onBackground = colors.keyText,
        surface = colors.body,
        onSurface = colors.keyText,
    )
    CompositionLocalProvider(LocalPhoneColors provides colors, LocalTouch provides touch) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
