package com.nokia.xpressmusic.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nokia.xpressmusic.R
import com.nokia.xpressmusic.data.Notice
import com.nokia.xpressmusic.ui.theme.LocalPhoneColors
import com.nokia.xpressmusic.ui.theme.XpressTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val timeFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.US)

/** A shortcut with its icon, used by the shortcut bars. */
data class Shortcut(val glyph: Glyph, val label: String, val onClick: () -> Unit)

/** Notifications as the home screen shows them. */
data class HomeNotices(
    val list: List<Notice> = emptyList(),
    val onOpen: (Notice) -> Unit = {},
    val onDismiss: (Notice) -> Unit = {},
    val onClear: () -> Unit = {},
)

/** Everything that happens when the home screen is touched. */
data class HomeActions(
    val onStatus: () -> Unit = {},
    val onClock: () -> Unit = {},
    val onDate: () -> Unit = {},
    val onProfile: () -> Unit = {},
    val onMusic: () -> Unit = {},
    val onRadio: () -> Unit = {},
)

@Composable
private fun rememberNow(): LocalDateTime {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    WhileVisible(1_000) { now = LocalDateTime.now() }
    return now
}

@Composable
private fun rememberDate(now: LocalDateTime): String {
    val locale = LocalConfiguration.current.locales[0]
    val format = remember(locale) { DateTimeFormatter.ofPattern("EEE dd/MM/yyyy", locale) }
    return format.format(now)
}

@Composable
private fun ColumnScope.NoticeBlock(notices: HomeNotices) {
    NoticeList(notices.list, notices.onOpen, notices.onDismiss, Modifier.weight(1f).fillMaxWidth().padding(vertical = 4.dp))
    Row(Modifier.fillMaxWidth().padding(bottom = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        LcdText(stringResource(R.string.notices_count, notices.list.size), small = true)
        if (notices.list.any { it.clearable }) {
            LcdText(
                stringResource(R.string.notices_clear),
                Modifier.clickable(onClick = notices.onClear).padding(horizontal = 4.dp),
            )
        }
    }
}

/**
 * The Series 40 standby screen: status and clock on top, the operator name, a shortcut bar and,
 * below it, the music player, the radio and the date.
 */
@Composable
fun ColumnScope.StandbyContent(
    dialed: String,
    operator: String,
    shortcuts: List<Shortcut>,
    nowPlaying: String?,
    notices: HomeNotices = HomeNotices(),
    actions: HomeActions = HomeActions(),
) {
    val now = rememberNow()
    val colors = LocalPhoneColors.current
    StatusBar(rememberPhoneStatus(), actions.onStatus)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(
            operator, Modifier.weight(1f).padding(top = 6.dp), color = colors.softText,
            fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        Text(
            timeFormat.format(now), Modifier.clickable(onClick = actions.onClock),
            color = colors.lcdText, fontSize = 34.sp, fontWeight = FontWeight.Light,
        )
    }
    when {
        // While dialing, the number takes the whole middle.
        dialed.isNotEmpty() -> {
            Spacer(Modifier.weight(1f))
            Text(
                dialed, Modifier.fillMaxWidth(), color = colors.lcdText, fontSize = 30.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2,
                overflow = TextOverflow.StartEllipsis,
            )
            Spacer(Modifier.weight(1f))
        }
        notices.list.isNotEmpty() -> NoticeBlock(notices)
        else -> {
            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                shortcuts.forEach { ShortcutIcon(it, Modifier.weight(1f)) }
            }
            Spacer(Modifier.weight(1f))
            StandbyLine(Glyph.Music, nowPlaying ?: stringResource(R.string.music_player), actions.onMusic)
            StandbyLine(Glyph.Radio, stringResource(R.string.radio), actions.onRadio)
            StandbyLine(Glyph.Calendar, rememberDate(now), actions.onDate)
        }
    }
}

@Composable
private fun StandbyLine(glyph: Glyph, text: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        XmIcon(glyph, 24.dp)
        LcdText(text, Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun ShortcutIcon(shortcut: Shortcut, modifier: Modifier) {
    Box(
        modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = shortcut.onClick)
            .semantics { contentDescription = shortcut.label }.padding(vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) { XmIcon(shortcut.glyph, 40.dp) }
}

/** What the middle of the touch home screen shows. Order matters: it is saved as an index. */
enum class HomeStyle(val title: Int) {
    ContactsBar(R.string.home_contacts),
    ShortcutsBar(R.string.home_shortcuts),
    Basic(R.string.home_basic),
}

data class HomeContact(val name: String, val onClick: () -> Unit)

/**
 * The home screen of the touch phones: an analog clock with the profile and date, then the
 * contacts bar, the shortcuts or nothing, and the player while it has a song.
 */
@Composable
fun ColumnScope.TouchHomeContent(
    style: HomeStyle,
    profile: String,
    contacts: List<HomeContact>,
    onAddContact: () -> Unit,
    shortcuts: List<Shortcut>,
    nowPlaying: String?,
    notices: HomeNotices = HomeNotices(),
    actions: HomeActions = HomeActions(),
) {
    val now = rememberNow()
    val colors = LocalPhoneColors.current
    Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        AnalogClock(now, actions.onClock)
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            LcdText(profile, Modifier.clickable(onClick = actions.onProfile))
            LcdText(rememberDate(now), Modifier.clickable(onClick = actions.onDate), small = true)
            LcdText(timeFormat.format(now), Modifier.clickable(onClick = actions.onClock), small = true)
        }
    }
    StatusBar(rememberPhoneStatus(), actions.onStatus)
    if (notices.list.isNotEmpty()) {
        NoticeBlock(notices)
    } else {
        if (style == HomeStyle.ContactsBar) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                contacts.take(4).forEach {
                    ContactTile(it.name.take(1).uppercase(), it.name, it.onClick, Modifier.weight(1f))
                }
                if (contacts.size < 4) {
                    ContactTile("+", stringResource(R.string.home_add), onAddContact, Modifier.weight(1f))
                    repeat(3 - contacts.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        Spacer(Modifier.weight(1f))
    }
    if (nowPlaying != null) StandbyLine(Glyph.Music, nowPlaying, actions.onMusic)
    if (style != HomeStyle.Basic) {
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            shortcuts.take(4).forEach { ShortcutIcon(it, Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun ContactTile(initial: String, name: String, onClick: () -> Unit, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(alpha = 0.55f))
            .clickable(onClick = onClick).padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(46.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF454C59)),
            contentAlignment = Alignment.Center,
        ) { Text(initial, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        Text(
            name, Modifier.padding(top = 4.dp), color = Color.White, fontSize = 12.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AnalogClock(now: LocalDateTime, onClick: () -> Unit) {
    val ink = LocalPhoneColors.current.lcdText
    val face = LocalPhoneColors.current.lcd
    val label = timeFormat.format(now)
    Canvas(
        Modifier.size(58.dp).clip(CircleShape).background(face.copy(alpha = 0.6f))
            .clickable(onClick = onClick).semantics { contentDescription = label },
    ) {
        val radius = size.width / 2
        val center = Offset(radius, radius)
        fun hand(turn: Float, length: Float, width: Float, color: Color = ink) {
            val angle = turn * 2 * PI.toFloat() - PI.toFloat() / 2
            drawLine(
                color, center, Offset(radius + cos(angle) * length, radius + sin(angle) * length),
                width, StrokeCap.Round,
            )
        }
        for (mark in 0 until 12) {
            val angle = mark / 12f * 2 * PI.toFloat()
            val direction = Offset(cos(angle), sin(angle))
            drawLine(ink.copy(alpha = 0.6f), center + direction * (radius * 0.82f), center + direction * (radius * 0.94f), 2.dp.toPx())
        }
        hand((now.hour % 12 + now.minute / 60f) / 12f, radius * 0.48f, 3.5.dp.toPx())
        hand(now.minute / 60f, radius * 0.72f, 2.5.dp.toPx())
        hand(now.second / 60f, radius * 0.78f, 1.dp.toPx(), Color(0xFFFF5A63))
        drawCircle(ink, 3.dp.toPx(), center)
    }
}

private val sampleShortcuts = listOf(Glyph.Camera, Glyph.Messaging, Glyph.Gallery, Glyph.Music)
    .map { Shortcut(it, it.name) {} }

@Preview(widthDp = 340, heightDp = 460)
@Composable
private fun StandbyPreview() {
    XpressTheme {
        Lcd(listOf("Go to" to {}, "Menu" to {}, "Names" to {})) {
            StandbyContent("", "XpressMusic", sampleShortcuts, null)
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun TouchHomePreview() {
    XpressTheme(1, touch = true) {
        Lcd(listOf("Telephone" to {}, "" to {}, "Contacts" to {})) {
            TouchHomeContent(HomeStyle.ContactsBar, "General", listOf(HomeContact("Ana") {}), {}, sampleShortcuts, null)
        }
    }
}
