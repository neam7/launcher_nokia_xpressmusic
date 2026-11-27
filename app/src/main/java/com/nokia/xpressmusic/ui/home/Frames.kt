package com.nokia.xpressmusic.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.nokia.xpressmusic.R
import com.nokia.xpressmusic.music.MusicKey
import com.nokia.xpressmusic.ui.theme.CallKey
import com.nokia.xpressmusic.ui.theme.EndKey
import com.nokia.xpressmusic.ui.theme.LocalPhoneColors
import com.nokia.xpressmusic.ui.theme.LocalTouch
import com.nokia.xpressmusic.ui.theme.PhoneThemes
import com.nokia.xpressmusic.ui.theme.XpressTheme
import kotlinx.coroutines.delay

private const val HOLD_MS = 500L
private const val REPEAT_MS = 300L

/** What the parts of the phone around the screen do. */
data class PhoneButtons(
    val onMusic: (MusicKey) -> Unit = {},
    /** Called repeatedly while rewind or fast forward is held. */
    val onMusicHold: (MusicKey) -> Unit = {},
    val onKey: (PhoneKey) -> Unit = {},
    val onLongKey: (PhoneKey) -> Unit = {},
    val onMediaKey: () -> Unit = {},
    val onLock: () -> Unit = {},
)

/**
 * The phone shell. Its layout depends only on the window size. The keypad phone has its music keys
 * on the left side; the touch one has the media key on top and three keys under the screen.
 */
@Composable
fun PhoneFrame(
    keyboard: (@Composable (Modifier) -> Unit)?,
    modifier: Modifier = Modifier,
    buttons: PhoneButtons = PhoneButtons(),
    showName: Boolean = true,
    /** Games need the keys of the phone, which then replace the three touch keys. */
    showHardKeys: Boolean = true,
    keyboardWeight: Float = 1.1f,
    screen: @Composable (Modifier) -> Unit,
) {
    val touch = LocalTouch.current
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val wide = sideBySide(maxWidth.value, maxHeight.value)
        val hardKeys: @Composable () -> Unit = {
            if (touch && showHardKeys) HardKeys(buttons, Modifier.fillMaxWidth().height(44.dp))
        }
        val body: @Composable (Modifier) -> Unit = { bodyModifier ->
            Column(bodyModifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (showName) Brand(buttons)
                Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!touch) MusicKeys(buttons, Modifier.width(34.dp).fillMaxHeight())
                    screen(Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
        if (wide) {
            // Two halves, but in long windows the keypad stops growing, to keep the shape of its
            // keys, and the screen takes the rest. Nothing is left empty at the sides.
            val keyboardWidth = min(maxWidth / 2 - 20.dp, maxHeight * 0.8f)
            Row(Modifier.fillMaxSize().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    body(Modifier.weight(1f).fillMaxWidth())
                    hardKeys()
                }
                if (keyboard != null) keyboard(Modifier.width(keyboardWidth).fillMaxHeight())
            }
        } else {
            Column(
                Modifier.widthIn(max = maxHeight * 0.65f).fillMaxSize().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                body(Modifier.weight(1f).fillMaxWidth())
                if (keyboard != null) keyboard(Modifier.weight(keyboardWeight).fillMaxWidth())
                // Under the keyboard too: on the phone it is part of the screen above these keys.
                hardKeys()
            }
        }
    }
}

/** The two names on the front of the phone, plus the media key and lock switch of the touch one. */
@Composable
private fun Brand(buttons: PhoneButtons) {
    val color = LocalPhoneColors.current.keyText
    Row(
        Modifier.fillMaxWidth().height(32.dp).padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(R.string.brand), color = color, fontSize = 19.sp,
            fontWeight = FontWeight.Black, letterSpacing = 1.sp, maxLines = 1,
        )
        Spacer(Modifier.weight(1f))
        Text(
            stringResource(R.string.brand_line), color = color, fontSize = 14.sp,
            fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        if (LocalTouch.current) {
            SideButton("♫", stringResource(R.string.media_key), buttons.onMediaKey)
            SideButton("🔒", stringResource(R.string.lock_switch), buttons.onLock)
        }
    }
}

@Composable
private fun SideButton(label: String, description: String, onClick: () -> Unit) {
    val colors = LocalPhoneColors.current
    Box(
        Modifier.padding(start = 8.dp).size(38.dp, 30.dp).clip(RoundedCornerShape(8.dp)).background(colors.key)
            .clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { Text(label, color = colors.keyText, fontSize = 15.sp) }
}

/** Forward, play/pause and rewind on the colored side, in the order they have on the phone. */
@Composable
private fun MusicKeys(buttons: PhoneButtons, modifier: Modifier) {
    val trim = LocalPhoneColors.current.trim
    Column(
        modifier.clip(RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(listOf(lerp(trim, Color.Black, 0.35f), trim, lerp(trim, Color.White, 0.18f)))),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Spacer(Modifier.weight(0.5f))
        listOf(
            Triple(MusicKey.Next, "⏭", R.string.music_next),
            Triple(MusicKey.PlayPause, "⏯", R.string.music_play_pause),
            Triple(MusicKey.Previous, "⏮", R.string.music_previous),
        ).forEach { (key, symbol, label) ->
            HoldKey(
                // U+FE0E keeps the symbol as text instead of an emoji.
                "$symbol︎", stringResource(label), Modifier.weight(1f).fillMaxWidth(),
                holds = key != MusicKey.PlayPause, onHold = { buttons.onMusicHold(key) },
            ) { buttons.onMusic(key) }
        }
        Spacer(Modifier.weight(0.5f))
    }
}

@Composable
private fun HoldKey(
    label: String,
    description: String,
    modifier: Modifier,
    holds: Boolean,
    onHold: () -> Unit,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    var held by remember { mutableStateOf(false) }
    val currentHold by rememberUpdatedState(onHold)
    LaunchedEffect(pressed) {
        if (pressed && holds) {
            held = false
            delay(HOLD_MS)
            while (true) {
                held = true
                currentHold()
                delay(REPEAT_MS)
            }
        }
    }
    Box(
        modifier.background(Color.Black.copy(alpha = if (pressed) 0.35f else 0.12f))
            // Releasing after holding must not also count as a press.
            .clickable(source, indication = null, role = Role.Button) { if (!held) onClick(); held = false }
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { Text(label, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold) }
}

/** The three keys under the touch screen, colored bars as on the 5800: call, menu and end. */
@Composable
private fun HardKeys(buttons: PhoneButtons, modifier: Modifier) {
    val colors = LocalPhoneColors.current
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val key = Modifier.weight(1f).fillMaxHeight()
        Key("▬▬", stringResource(R.string.key_call), 22.dp, key, CallKey) { buttons.onKey(PhoneKey.Call) }
        Key("▬▬", stringResource(R.string.soft_menu), 22.dp, key, colors.keyText) { buttons.onKey(PhoneKey.Menu) }
        Key(
            "▬▬", stringResource(R.string.key_end), 22.dp, key, EndKey,
            onLongClick = { buttons.onLongKey(PhoneKey.End) },
        ) { buttons.onKey(PhoneKey.End) }
    }
}

@Preview(name = "Fold cover", widthDp = 411, heightDp = 960)
@Preview(name = "Fold inner portrait", widthDp = 750, heightDp = 832)
@Preview(name = "Fold inner landscape", widthDp = 832, heightDp = 750)
@Preview(name = "Phone landscape", widthDp = 891, heightDp = 411)
@Composable
private fun KeypadFramePreview() {
    XpressTheme {
        PhoneFrame({ Keypad({}, {}, it) }, Modifier.background(PhoneThemes[0].body)) { modifier ->
            Lcd(listOf("Go to" to {}, "Menu" to {}, "Names" to {}), modifier) { LcdText("XpressMusic") }
        }
    }
}

@Preview(name = "Touch", widthDp = 411, heightDp = 914)
@Composable
private fun TouchFramePreview() {
    XpressTheme(1, touch = true) {
        PhoneFrame(null, Modifier.background(PhoneThemes[1].body)) { modifier ->
            Lcd(listOf("Telephone" to {}, "" to {}, "Contacts" to {}), modifier) { LcdText("General") }
        }
    }
}
