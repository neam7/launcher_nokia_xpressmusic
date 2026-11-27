package com.nokia.xpressmusic.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.Row

/** The launcher's own glossy color icons. They are original drawings, not Nokia artwork. */
enum class Glyph {
    Messaging, Contacts, CallLog, Settings, Gallery, Media, Web, Organiser, Applications,
    Music, Radio, Clock, Calendar, Games, Camera, Phone, Connections, Codes, Notices, Keypad,
}

private val Blue = Color(0xFF3F86E0)
private val Yellow = Color(0xFFF2B134)
private val Pink = Color(0xFFE6329B)
private val Green = Color(0xFF37B05A)
private val Red = Color(0xFFE0443C)
private val Silver = Color(0xFFC9D2DE)
private val Ink = Color(0xFF1A2438)

@Composable
fun XmIcon(glyph: Glyph, size: Dp, modifier: Modifier = Modifier) {
    // Drawn on a 100 x 100 board and scaled to the size asked for.
    Canvas(modifier.size(size)) {
        val unit = this.size.width / 100f
        scale(unit, unit, Offset.Zero) { draw(glyph) }
    }
}

/** A vertical light-to-dark fill, which gives the glossy look of the time. */
private fun gloss(color: Color, top: Float = 0f, bottom: Float = 100f) =
    Brush.verticalGradient(listOf(lerp(color, Color.White, 0.45f), color, lerp(color, Color.Black, 0.25f)), top, bottom)

private fun DrawScope.box(color: Color, x: Float, y: Float, w: Float, h: Float, round: Float = 8f) =
    drawRoundRect(gloss(color, y, y + h), Offset(x, y), Size(w, h), CornerRadius(round))

private fun DrawScope.ball(color: Color, x: Float = 50f, y: Float = 50f, radius: Float = 38f) =
    drawCircle(gloss(color, y - radius, y + radius), radius, Offset(x, y))

private fun DrawScope.shape(brush: Brush, vararg points: Float) {
    val path = Path()
    path.moveTo(points[0], points[1])
    for (i in 2 until points.size step 2) path.lineTo(points[i], points[i + 1])
    path.close()
    drawPath(path, brush)
}

private fun DrawScope.line(color: Color, x1: Float, y1: Float, x2: Float, y2: Float, width: Float = 6f) =
    drawLine(color, Offset(x1, y1), Offset(x2, y2), width, StrokeCap.Round)

private fun DrawScope.note(color: Color, dx: Float = 0f, dy: Float = 0f) {
    drawOval(color, Offset(28f + dx, 60f + dy), Size(20f, 15f))
    drawOval(color, Offset(58f + dx, 54f + dy), Size(20f, 15f))
    line(color, 46f + dx, 67f + dy, 46f + dx, 30f + dy)
    line(color, 76f + dx, 61f + dy, 76f + dx, 24f + dy)
    shape(Brush.linearGradient(listOf(color, color)), 43f + dx, 28f + dy, 79f + dx, 21f + dy, 79f + dx, 32f + dy, 43f + dx, 39f + dy)
}

private fun DrawScope.draw(glyph: Glyph) {
    when (glyph) {
        Glyph.Messaging -> {
            box(Yellow, 12f, 28f, 76f, 50f)
            shape(gloss(Color(0xFFFFD36A), 28f, 60f), 14f, 30f, 86f, 30f, 50f, 60f)
            box(Blue, 62f, 18f, 16f, 18f, 3f)
        }
        Glyph.Contacts -> {
            box(Blue, 22f, 12f, 60f, 76f)
            for (tab in 0..2) box(Silver, 14f, 22f + tab * 22f, 14f, 10f, 4f)
            ball(Color.White, 54f, 40f, 12f)
            drawArc(Color.White, 180f, 180f, true, Offset(34f, 56f), Size(40f, 36f))
        }
        Glyph.CallLog -> {
            shape(gloss(Green, 14f, 70f), 34f, 10f, 56f, 36f, 43f, 36f, 43f, 70f, 25f, 70f, 25f, 36f, 12f, 36f)
            shape(gloss(Blue, 30f, 90f), 66f, 90f, 44f, 64f, 57f, 64f, 57f, 30f, 75f, 30f, 75f, 64f, 88f, 64f)
        }
        Glyph.Settings -> rotate(-40f, Offset(50f, 50f)) {
            box(Silver, 42f, 38f, 16f, 54f, 7f)
            drawArc(gloss(Silver, 6f, 48f), -60f, 300f, false, Offset(31f, 8f), Size(38f, 38f), style = Stroke(14f))
        }
        Glyph.Gallery -> {
            box(Color(0xFF3A4254), 10f, 20f, 80f, 60f, 6f)
            for (hole in 0..5) {
                drawRect(Silver, Offset(15f + hole * 13f, 24f), Size(6f, 6f))
                drawRect(Silver, Offset(15f + hole * 13f, 70f), Size(6f, 6f))
            }
            drawRect(gloss(Color(0xFF6FC4F0), 34f, 66f), Offset(18f, 35f), Size(64f, 30f))
            shape(gloss(Green, 44f, 66f), 18f, 65f, 40f, 43f, 54f, 57f, 64f, 49f, 82f, 65f)
        }
        Glyph.Media -> {
            box(Color(0xFF404A5E), 12f, 36f, 76f, 50f, 6f)
            rotate(-12f, Offset(14f, 34f)) {
                box(Silver, 12f, 18f, 76f, 16f, 3f)
                for (stripe in 0..3) {
                    shape(Brush.linearGradient(listOf(Ink, Ink)), 20f + stripe * 18f, 18f, 30f + stripe * 18f, 18f, 22f + stripe * 18f, 34f, 12f + stripe * 18f, 34f)
                }
            }
            shape(gloss(Pink, 48f, 76f), 40f, 48f, 66f, 61f, 40f, 74f)
        }
        Glyph.Web -> {
            ball(Blue)
            val land = gloss(Green, 20f, 80f)
            shape(land, 28f, 28f, 46f, 22f, 52f, 34f, 40f, 46f, 48f, 54f, 38f, 74f, 28f, 54f, 18f, 46f)
            shape(land, 62f, 34f, 80f, 40f, 82f, 58f, 66f, 72f, 60f, 56f)
        }
        Glyph.Organiser, Glyph.Calendar -> {
            box(Color(0xFFEDF1F7), 16f, 18f, 68f, 70f, 7f)
            box(Red, 16f, 18f, 68f, 22f, 7f)
            for (ring in 0..2) box(Silver, 28f + ring * 19f, 9f, 7f, 18f, 3f)
            for (row in 0..2) for (column in 0..3) {
                val today = row == 1 && column == 2
                drawRect(if (today) Blue else Color(0xFF8A94A8), Offset(25f + column * 14f, 49f + row * 12f), Size(8f, 7f))
            }
        }
        Glyph.Applications -> {
            box(Blue, 14f, 14f, 32f, 32f, 7f)
            box(Color(0xFF7FB8F5), 54f, 20f, 32f, 32f, 7f)
            box(Color(0xFF7FB8F5), 18f, 56f, 32f, 32f, 7f)
            box(Blue, 56f, 56f, 32f, 32f, 7f)
        }
        Glyph.Music -> {
            ball(Pink)
            note(Color.White, -3f, 0f)
        }
        Glyph.Radio -> {
            box(Color(0xFF4B5468), 14f, 44f, 72f, 42f, 8f)
            line(Silver, 30f, 44f, 72f, 14f, 4f)
            ball(Silver, 33f, 65f, 13f)
            box(Color(0xFF7FE0B0), 54f, 54f, 24f, 9f, 2f)
            for (knob in 0..2) ball(Yellow, 57f + knob * 10f, 74f, 3.5f)
        }
        Glyph.Clock -> {
            ball(Silver)
            ball(Color(0xFFF6F8FC), radius = 31f)
            line(Ink, 50f, 50f, 50f, 28f)
            line(Ink, 50f, 50f, 66f, 58f)
            ball(Red, radius = 4f)
        }
        Glyph.Games -> {
            box(Color(0xFF6A56C8), 8f, 32f, 84f, 44f, 22f)
            box(Color.White, 25f, 49f, 24f, 8f, 2f)
            box(Color.White, 33f, 41f, 8f, 24f, 2f)
            ball(Yellow, 68f, 48f, 6f)
            ball(Green, 78f, 60f, 6f)
        }
        Glyph.Camera -> {
            box(Silver, 10f, 28f, 80f, 54f, 10f)
            box(Silver, 30f, 18f, 30f, 16f, 5f)
            ball(Color(0xFF39445A), 50f, 55f, 21f)
            ball(Blue, 50f, 55f, 12f)
            ball(Color.White, 45f, 50f, 4f)
        }
        Glyph.Phone -> {
            ball(Green)
            drawArc(Color.White, 200f, 140f, false, Offset(25f, 34f), Size(50f, 44f), style = Stroke(11f, cap = StrokeCap.Round))
            box(Color.White, 20f, 48f, 18f, 13f, 5f)
            box(Color.White, 62f, 48f, 18f, 13f, 5f)
        }
        Glyph.Connections -> {
            ball(Blue)
            for (ring in 1..3) {
                val radius = ring * 13f
                drawArc(Color.White, 225f, 90f, false, Offset(50f - radius, 70f - radius), Size(radius * 2, radius * 2), style = Stroke(6f, cap = StrokeCap.Round))
            }
            ball(Color.White, 50f, 70f, 5f)
        }
        Glyph.Codes -> {
            box(Color(0xFF39445A), 14f, 18f, 72f, 64f, 10f)
            val green = Color(0xFF7CFF8B)
            line(green, 40f, 32f, 34f, 68f)
            line(green, 62f, 32f, 56f, 68f)
            line(green, 28f, 43f, 70f, 43f)
            line(green, 26f, 57f, 68f, 57f)
        }
        Glyph.Notices -> {
            drawArc(gloss(Yellow, 20f, 90f), 180f, 180f, true, Offset(24f, 18f), Size(52f, 72f))
            box(Yellow, 24f, 52f, 52f, 20f, 2f)
            box(Yellow, 14f, 68f, 72f, 10f, 4f)
            ball(Red, 50f, 84f, 8f)
        }
        Glyph.Keypad -> for (row in 0..2) for (column in 0..2) {
            box(Silver, 20f + column * 22f, 20f + row * 22f, 16f, 16f, 4f)
        }
    }
}

@Preview(widthDp = 800)
@Composable
private fun GlyphsPreview() {
    Row { Glyph.entries.forEach { XmIcon(it, androidx.compose.ui.unit.Dp(40f)) } }
}
