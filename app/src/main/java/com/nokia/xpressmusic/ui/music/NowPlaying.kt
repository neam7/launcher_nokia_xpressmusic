package com.nokia.xpressmusic.ui.music

import android.util.Size
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.nokia.xpressmusic.R
import com.nokia.xpressmusic.music.MusicKey
import com.nokia.xpressmusic.music.Repeat
import com.nokia.xpressmusic.music.Track
import com.nokia.xpressmusic.music.clock
import com.nokia.xpressmusic.ui.home.Glyph
import com.nokia.xpressmusic.ui.home.Lcd
import com.nokia.xpressmusic.ui.home.LcdText
import com.nokia.xpressmusic.ui.home.TitleBar
import com.nokia.xpressmusic.ui.home.WhileVisible
import com.nokia.xpressmusic.ui.home.XmIcon
import com.nokia.xpressmusic.ui.theme.LocalPhoneColors
import com.nokia.xpressmusic.ui.theme.XpressTheme
import kotlin.math.abs
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val BARS_MS = 160L

/** What the player screen shows, from our player or from another app. */
data class NowPlayingState(
    val title: String,
    val artist: String,
    val playing: Boolean,
    /** Null for another app's song, whose position and cover are not read. */
    val track: Track? = null,
    val shuffle: Boolean = false,
    val repeat: Repeat = Repeat.Off,
    val muted: Boolean = false,
)

@Composable
fun ColumnScope.NowPlayingContent(
    header: String,
    state: NowPlayingState,
    position: () -> Long,
    onSeek: (Long) -> Unit,
    onKey: (MusicKey) -> Unit,
) {
    val colors = LocalPhoneColors.current
    val modes = buildList {
        if (state.shuffle) add("⤮")
        if (state.repeat == Repeat.All) add("↻")
        if (state.repeat == Repeat.One) add("↻1")
        if (state.muted) add("🔇")
    }.joinToString(" ")
    TitleBar(header, modes)
    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        val side = min(maxHeight * 0.92f, maxWidth * 0.7f)
        Cover(state.track, side)
    }
    LcdText(state.title, Modifier.fillMaxWidth())
    LcdText(state.artist.ifEmpty { stringResource(R.string.music_unknown) }, Modifier.fillMaxWidth(), small = true)
    Equalizer(state.playing, Modifier.fillMaxWidth().height(34.dp).padding(vertical = 4.dp))
    state.track?.let { Progress(it, state.playing, position, onSeek) }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        Control("⏮︎", R.string.music_previous) { onKey(MusicKey.Previous) }
        Control(
            if (state.playing) "❚❚" else "▶︎",
            if (state.playing) R.string.music_pause else R.string.music_play,
        ) { onKey(MusicKey.PlayPause) }
        Control("⏭︎", R.string.music_next) { onKey(MusicKey.Next) }
    }
}

@Composable
private fun Control(symbol: String, label: Int, onClick: () -> Unit) {
    val description = stringResource(label)
    Box(
        Modifier.size(64.dp, 44.dp).clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { Text(symbol, color = LocalPhoneColors.current.lcdText, fontSize = 26.sp) }
}

/** The album cover saved with the song, or a drawn note. */
@Composable
private fun Cover(track: Track?, side: androidx.compose.ui.unit.Dp) {
    val context = LocalContext.current
    val cover by produceState<ImageBitmap?>(null, track?.id) {
        value = track?.let { wanted ->
            withContext(Dispatchers.IO) {
                runCatching { context.contentResolver.loadThumbnail(wanted.uri, Size(600, 600), null).asImageBitmap() }.getOrNull()
            }
        }
    }
    val colors = LocalPhoneColors.current
    val shape = RoundedCornerShape(8.dp)
    val image = cover
    if (image != null) {
        Image(image, null, Modifier.size(side).clip(shape), contentScale = ContentScale.Crop)
    } else {
        Box(
            Modifier.size(side).clip(shape).background(Brush.linearGradient(listOf(colors.selectBottom, Color(0xFF15151C)))),
            contentAlignment = Alignment.Center,
        ) { XmIcon(Glyph.Music, side * 0.6f) }
    }
}

/**
 * Decorative bars that move while there is sound. They do not measure the audio: that would need
 * the microphone permission.
 */
@Composable
private fun Equalizer(playing: Boolean, modifier: Modifier) {
    var tick by remember { mutableIntStateOf(0) }
    if (playing) WhileVisible(BARS_MS) { tick++ }
    val colors = LocalPhoneColors.current
    Canvas(modifier) {
        val count = 24
        val width = size.width / count
        for (bar in 0 until count) {
            val level = if (playing) 0.15f + 0.85f * abs(sin(tick * 0.55f + bar * 1.7f) * sin(tick * 0.23f + bar * 0.6f)) else 0.08f
            val blocks = (level * 6).toInt().coerceAtLeast(1)
            val block = size.height / 6
            for (i in 0 until blocks) {
                drawRect(
                    colors.softText.copy(alpha = 0.55f + i * 0.09f),
                    Offset(bar * width + 1f, size.height - (i + 1) * block),
                    androidx.compose.ui.geometry.Size(width - 3f, block - 2f),
                )
            }
        }
    }
}

@Composable
private fun Progress(track: Track, playing: Boolean, position: () -> Long, onSeek: (Long) -> Unit) {
    var at by remember(track.id) { mutableLongStateOf(position()) }
    // Read only while this screen is visible.
    WhileVisible(500, track.id, playing) { at = position() }
    val colors = LocalPhoneColors.current
    val seek by rememberUpdatedState(onSeek)
    Canvas(
        Modifier.fillMaxWidth().height(18.dp).pointerInput(track.id) {
            detectTapGestures { tap ->
                val target = (tap.x / size.width * track.durationMs).toLong()
                seek(target)
                at = target
            }
        },
    ) {
        val middle = size.height / 2
        val done = if (track.durationMs > 0) (at.toFloat() / track.durationMs).coerceIn(0f, 1f) else 0f
        drawLine(colors.lcdText.copy(alpha = 0.25f), Offset(0f, middle), Offset(size.width, middle), 4.dp.toPx())
        drawLine(colors.softText, Offset(0f, middle), Offset(size.width * done, middle), 4.dp.toPx())
        drawCircle(colors.lcdText, 5.dp.toPx(), Offset(size.width * done, middle))
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        LcdText(clock(at), small = true)
        Text(clock(track.durationMs), color = colors.lcdText, fontSize = 13.sp, textAlign = TextAlign.End)
    }
}

@Preview(widthDp = 340, heightDp = 480)
@Composable
private fun NowPlayingPreview() {
    XpressTheme {
        Lcd(listOf("Options" to {}, "Pause" to {}, "Back" to {})) {
            NowPlayingContent(
                "Now playing",
                NowPlayingState("A song", "An artist", false, Track(1, "A song", "An artist", "", 200_000), shuffle = true),
                { 61_000 }, {}, {},
            )
        }
    }
}
