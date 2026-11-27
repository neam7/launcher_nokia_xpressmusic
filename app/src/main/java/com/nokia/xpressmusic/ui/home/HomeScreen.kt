package com.nokia.xpressmusic.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nokia.xpressmusic.ui.theme.LocalPhoneColors
import com.nokia.xpressmusic.ui.theme.LocalTouch

/**
 * Screen and keypad go side by side in wide windows, and also in large almost square ones, such as
 * an unfolded phone: stacked, they would leave wide empty margins. Sizes are in dp.
 */
internal fun sideBySide(width: Float, height: Float): Boolean =
    width > height || width >= 600f && width > height * 0.75f

/** The header of the menus: the title on the left, as on the XpressMusic phones. */
@Composable
fun TitleBar(title: String, detail: String = "") {
    val ink = LocalPhoneColors.current.lcdText
    Column(Modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp)) {
            LcdText(title, Modifier.align(Alignment.CenterStart).padding(end = if (detail.isEmpty()) 0.dp else 64.dp), ink)
            LcdText(detail, Modifier.align(Alignment.CenterEnd), ink, small = true)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(ink.copy(alpha = 0.3f)))
    }
}

/** The color screen: content plus the soft keys. */
@Composable
fun Lcd(
    softLabels: List<Pair<String, () -> Unit>>,
    modifier: Modifier = Modifier,
    background: Color = LocalPhoneColors.current.lcd,
    textColor: Color = LocalPhoneColors.current.lcdText,
    padding: Dp = 8.dp,
    /** The wallpaper, when the screen shows one. */
    backdrop: (DrawScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = LocalPhoneColors.current
    val touch = LocalTouch.current
    Column(
        modifier.clip(RoundedCornerShape(if (touch) 6.dp else 10.dp)).background(background)
            .drawBehind { backdrop?.invoke(this) }.padding(padding),
    ) {
        Column(Modifier.weight(1f).fillMaxWidth(), content = content)
        if (softLabels.isNotEmpty()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (touch) 2.dp else 0.dp)) {
                softLabels.forEachIndexed { index, (label, onClick) ->
                    // The touch phones show real buttons; only the ones with something to do.
                    if (touch && label.isEmpty()) return@forEachIndexed
                    val button = if (touch) {
                        Modifier.weight(1f).clip(RoundedCornerShape(6.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF3B3538), Color(0xFF17151A))))
                            .clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 12.dp)
                    } else {
                        Modifier.weight(1f).clickable(onClick = onClick).padding(vertical = 8.dp)
                    }
                    Text(
                        label,
                        button,
                        color = if (touch) Color.White else colors.softText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = listOf(TextAlign.Start, TextAlign.Center, TextAlign.End)[index],
                    )
                }
            }
        }
    }
}

@Composable
fun LcdText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalPhoneColors.current.lcdText,
    maxLines: Int = 1,
    small: Boolean = false,
) {
    Text(
        text,
        modifier,
        color = color,
        fontWeight = if (small) FontWeight.Normal else FontWeight.Bold,
        fontSize = if (small) 13.sp else 16.sp,
        maxLines = maxLines,
        overflow = if (maxLines == 1) TextOverflow.StartEllipsis else TextOverflow.Clip,
    )
}
