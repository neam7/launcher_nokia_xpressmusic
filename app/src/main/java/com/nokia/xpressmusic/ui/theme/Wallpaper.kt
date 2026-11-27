package com.nokia.xpressmusic.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.nokia.xpressmusic.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Own drawings in the style of the phones' wallpapers. Order matters: `Prefs.wallpaper` is the index. */
enum class Wallpaper(val title: Int) {
    Waves(R.string.wallpaper_waves),
    Rays(R.string.wallpaper_rays),
    Swirl(R.string.wallpaper_swirl),
}

/** The chosen wallpaper or, until one is chosen, the one the real phone of each kind had. */
fun wallpaperFor(saved: Int, touch: Boolean): Wallpaper =
    Wallpaper.entries.getOrNull(saved) ?: if (touch) Wallpaper.Waves else Wallpaper.Swirl

/** `dim` is used behind menus, so the text stays easy to read. */
fun DrawScope.wallpaper(kind: Wallpaper, colors: PhoneColors, dim: Boolean = false) {
    drawRect(colors.lcd)
    val strength = if (dim) 0.35f else 1f
    val tint = colors.trim
    val width = size.width
    val height = size.height
    when (kind) {
        // Two crossing sound waves in thin lines, as on the black 5800.
        Wallpaper.Waves -> for (wave in 0..1) {
            for (line in 0..4) {
                val path = Path()
                for (step in 0..60) {
                    val x = width * step / 60f
                    val angle = step / 60f * 2.4f * PI.toFloat() + wave * 2.2f
                    val y = height * (0.52f + 0.17f * sin(angle)) + line * 5.dp.toPx()
                    if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                val color = lerp(tint, Color.White, wave * 0.3f)
                drawPath(path, color.copy(alpha = (0.7f - line * 0.13f) * strength), style = Stroke(1.4.dp.toPx()))
            }
        }
        // Rays opening from the bottom, as on the red 5530.
        Wallpaper.Rays -> {
            drawRect(tint.copy(alpha = 0.55f * strength))
            val origin = Offset(width * 0.15f, height * 1.05f)
            val reach = width + height
            for (ray in 0 until 14) {
                val from = -PI.toFloat() + ray * PI.toFloat() / 14f * 1.5f
                val to = from + PI.toFloat() / 28f * 1.5f
                val path = Path().apply {
                    moveTo(origin.x, origin.y)
                    lineTo(origin.x + reach * cos(from), origin.y + reach * sin(from))
                    lineTo(origin.x + reach * cos(to), origin.y + reach * sin(to))
                    close()
                }
                drawPath(path, lerp(tint, Color.White, 0.35f).copy(alpha = 0.45f * strength))
            }
        }
        // Soft glows crossed by curved streaks, as on the 5310.
        Wallpaper.Swirl -> {
            fun glow(x: Float, y: Float, radius: Float, color: Color, alpha: Float) {
                val center = Offset(width * x, height * y)
                drawCircle(
                    Brush.radialGradient(
                        listOf(color.copy(alpha = alpha * strength), Color.Transparent), center, width * radius,
                    ),
                    width * radius, center,
                )
            }
            glow(0.25f, 0.78f, 0.75f, tint, 0.75f)
            glow(0.85f, 0.5f, 0.6f, Color(0xFF4A4F9C), 0.55f)
            for (streak in 0..2) {
                val path = Path().apply {
                    moveTo(-width * 0.1f, height * (0.95f - streak * 0.09f))
                    cubicTo(
                        width * 0.3f, height * (0.5f - streak * 0.05f), width * 0.65f,
                        height * (0.95f - streak * 0.12f), width * 1.1f, height * (0.4f + streak * 0.07f),
                    )
                }
                drawPath(path, Color.White.copy(alpha = (0.22f - streak * 0.05f) * strength), style = Stroke(2.dp.toPx()))
            }
        }
    }
}
