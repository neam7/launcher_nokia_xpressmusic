package com.nokia.xpressmusic.ui.lock

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nokia.xpressmusic.R
import com.nokia.xpressmusic.ui.home.Lcd
import com.nokia.xpressmusic.ui.home.LcdText
import com.nokia.xpressmusic.ui.home.WhileVisible
import com.nokia.xpressmusic.ui.theme.XpressTheme
import com.nokia.xpressmusic.ui.theme.LocalPhoneColors
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** Time allowed between the Menu key and `*`. */
const val UNLOCK_WINDOW_MS = 3_000L

/**
 * The classic two-key unlock: Menu, then `*`. It only guards against accidental presses;
 * security is the job of Android's own lock screen, which is asked for right after.
 */
fun unlocks(menuPressedAt: Long, key: Char, now: Long): Boolean =
    key == '*' && menuPressedAt > 0 && now - menuPressedAt in 0..UNLOCK_WINDOW_MS

@Composable
fun ColumnScope.LockedContent(
    armed: Boolean,
    /** Set on the touch phone, which is unlocked by sliding. */
    onSlide: (() -> Unit)? = null,
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    WhileVisible(1_000) { now = LocalDateTime.now() }
    val ink = LocalPhoneColors.current.lcdText
    Spacer(Modifier.weight(1f))
    Text(
        DateTimeFormatter.ofPattern("HH:mm").format(now),
        Modifier.align(Alignment.CenterHorizontally),
        color = ink, fontWeight = FontWeight.Bold, fontSize = 52.sp,
    )
    Text("🔒", Modifier.align(Alignment.CenterHorizontally).padding(top = 12.dp), fontSize = 28.sp)
    LcdText(stringResource(R.string.locked_title), Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp))
    Spacer(Modifier.weight(1f))
    if (onSlide != null) {
        UnlockSlider(onSlide)
    } else Text(
        stringResource(if (armed) R.string.locked_press_star else R.string.locked_hint),
        Modifier.fillMaxWidth(), color = ink,
        fontSize = 14.sp, textAlign = TextAlign.Center,
    )
}

/** Drag the knob to the other end, like the lock switch on the side of the phone. */
@Composable
private fun UnlockSlider(onSlide: () -> Unit) {
    var dragged by remember { mutableFloatStateOf(0f) }
    val label = stringResource(R.string.slide_unlock)
    BoxWithConstraints(
        Modifier.fillMaxWidth().padding(12.dp).height(56.dp).clip(RoundedCornerShape(28.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            // Screen readers cannot drag, so they get a plain action.
            .semantics { onClick(label) { onSlide(); true } },
    ) {
        val travel = with(LocalDensity.current) { (maxWidth - 56.dp).toPx() }
        Text(label, Modifier.align(Alignment.Center), color = Color.White, fontSize = 14.sp)
        Box(
            Modifier.offset { IntOffset(dragged.toInt(), 0) }.size(56.dp).padding(4.dp)
                .background(Color(0xFFDDE1E8), CircleShape)
                .draggable(
                    rememberDraggableState { dragged = (dragged + it).coerceIn(0f, travel) },
                    Orientation.Horizontal,
                    onDragStopped = {
                        if (dragged > travel * 0.85f) onSlide()
                        dragged = 0f
                    },
                ),
            contentAlignment = Alignment.Center,
        ) { Text("🔒", fontSize = 20.sp) }
    }
}

@Preview(widthDp = 380, heightDp = 440)
@Composable
private fun LockedPreview() {
    XpressTheme { Lcd(emptyList()) { LockedContent(false) } }
}
