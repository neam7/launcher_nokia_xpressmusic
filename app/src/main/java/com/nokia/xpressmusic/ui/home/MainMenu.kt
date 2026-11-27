package com.nokia.xpressmusic.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.nokia.xpressmusic.ui.theme.LocalPhoneColors
import com.nokia.xpressmusic.ui.theme.LocalTouch
import com.nokia.xpressmusic.ui.theme.XpressTheme

data class MenuItem(val glyph: Glyph, val label: String, val onClick: () -> Unit)

/** The three-column main menu of both interfaces; the number keys open the same items. */
@Composable
fun ColumnScope.MainMenu(items: List<MenuItem>) {
    val colors = LocalPhoneColors.current
    val touch = LocalTouch.current
    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
        // Wide screens get more columns instead of huge gaps.
        // 3 x 3 as on the phones; only very wide screens get a fourth column.
        val columns = if (maxWidth > maxHeight * 1.7f) 4 else 3
        val lines = (items.size + columns - 1) / columns
        val cell = max(maxHeight / lines, 76.dp)
        val icon = min(min(cell * 0.55f, maxWidth / columns * 0.6f), 72.dp)
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            items.chunked(columns).forEachIndexed { line, row ->
                Row(Modifier.fillMaxWidth().height(cell)) {
                    row.forEachIndexed { index, item ->
                        // The keypad phone boxes the item that `Select` opens.
                        val selected = !touch && line == 0 && index == 0
                        Column(
                            Modifier.weight(1f).height(cell).padding(3.dp).clip(RoundedCornerShape(8.dp))
                                .background(colors.lcdText.copy(alpha = if (selected) 0.18f else 0f))
                                .clickable(onClick = item.onClick),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            XmIcon(item.glyph, icon)
                            Text(
                                item.label, Modifier.padding(top = 4.dp), color = colors.lcdText, fontSize = 13.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                            )
                        }
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 440)
@Composable
private fun MainMenuPreview() {
    XpressTheme {
        Lcd(emptyList()) {
            TitleBar("Menu")
            MainMenu(Glyph.entries.take(9).map { MenuItem(it, it.name) {} })
        }
    }
}
