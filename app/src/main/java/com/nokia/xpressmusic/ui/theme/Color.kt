package com.nokia.xpressmusic.ui.theme

import androidx.compose.ui.graphics.Color
import com.nokia.xpressmusic.R

data class PhoneColors(
    val name: Int,
    val body: Color,
    val lcd: Color,
    val lcdText: Color,
    val key: Color,
    val keyText: Color,
    /** The colored sides of the phone, with the music keys. */
    val trim: Color,
    /** Soft key names and operator name on the keypad phones. */
    val softText: Color,
    /** The highlighted row, a vertical gradient. */
    val selectTop: Color,
    val selectBottom: Color,
    val accent: Color = softText,
)

private val White = Color(0xFFF4F4F6)

/** The black body with a colored trim, as the XpressMusic phones were sold. */
private fun xpress(name: Int, trim: Long, soft: Long, top: Long, bottom: Long) = PhoneColors(
    name = name, body = Color(0xFF0C0C0E), lcd = Color(0xFF000000), lcdText = White,
    key = Color(0xFF1A1A1E), keyText = White, trim = Color(trim), softText = Color(soft),
    selectTop = Color(top), selectBottom = Color(bottom),
)

/** Order matters: `Prefs.theme` is the index, so new themes go at the end. */
val PhoneThemes = listOf(
    // Sampled from RESOURCES/xpressmusic_referencias: red 5310, blue list of the 5800.
    xpress(R.string.theme_red, 0xFFC4161C, 0xFFFF5A63, 0xFFB01E28, 0xFFE0434B),
    xpress(R.string.theme_blue, 0xFF2467C9, 0xFF7FB8F5, 0xFF395FB2, 0xFF4B86CA),
    xpress(R.string.theme_pink, 0xFFD63384, 0xFFFF7AC0, 0xFFA82468, 0xFFDB4A95),
    xpress(R.string.theme_orange, 0xFFE8680C, 0xFFFF9A45, 0xFFB5520A, 0xFFE87B22),
    xpress(R.string.theme_purple, 0xFF7B3FC0, 0xFFC09AF0, 0xFF5B2E94, 0xFF8A55C8),
    xpress(R.string.theme_green, 0xFF3C9B35, 0xFF8ADB6E, 0xFF2D7428, 0xFF4FA640),
    PhoneColors(
        name = R.string.theme_silver,
        body = Color(0xFFB9BCC2), lcd = Color(0xFFEDEEF1), lcdText = Color(0xFF15171B),
        key = Color(0xFFDFE1E6), keyText = Color(0xFF17191D),
        trim = Color(0xFF8A9099), softText = Color(0xFF1B4F9C),
        selectTop = Color(0xFF395FB2), selectBottom = Color(0xFF4B86CA),
    ),
)

val CallKey = Color(0xFF1FAF4B)
val EndKey = Color(0xFFE52222)
