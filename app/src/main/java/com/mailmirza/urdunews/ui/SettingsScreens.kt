@file:OptIn(ExperimentalTvMaterial3Api::class)

package com.mailmirza.urdunews.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.mailmirza.urdunews.data.Regions
import kotlinx.coroutines.delay

@Composable
private fun focusCardBorder(radius: Int = 6) = CardDefaults.border(
    focusedBorder = Border(BorderStroke(2.dp, White), shape = RoundedCornerShape(radius.dp)),
)

@Composable
private fun SectionHeading(text: String) {
    Text(
        text,
        color = Dim,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.14.em,
        modifier = Modifier.padding(top = 10.dp),
    )
}

/** A selectable card for the Font and Text size rows. */
@Composable
private fun ChoiceCard(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        shape = CardDefaults.shape(RoundedCornerShape(6.dp)),
        colors = CardDefaults.colors(
            containerColor = if (selected) Color(0xFF3A3A3A) else Color(0xFF242424),
            focusedContainerColor = Color(0xFF4A4A4A),
        ),
        border = CardDefaults.border(
            border = if (selected) Border(BorderStroke(2.dp, Green), shape = RoundedCornerShape(6.dp)) else Border.None,
            focusedBorder = Border(BorderStroke(2.dp, White), shape = RoundedCornerShape(6.dp)),
        ),
        scale = CardDefaults.scale(focusedScale = 1.03f),
    ) {
        Box(Modifier.fillMaxSize().padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
            content()
        }
    }
}

// ---- Settings: sources, font, text size ----------------------------------------------------------

@Composable
internal fun SettingsScreen(state: NewsUiState, vm: NewsViewModel) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60)
        runCatching { firstFocus.requestFocus() }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(start = Side, end = Side, top = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("اردو", color = Red, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = urdu())
            Text(" خبریں", color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = urdu())
            Text("  ·  Settings", color = Muted, fontSize = 14.sp, modifier = Modifier.padding(start = 6.dp))
            Box(Modifier.weight(1f))
            Text("OK Select  ·  BACK Done", color = Dim, fontSize = 10.sp)
        }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(top = 6.dp, bottom = 60.dp, start = 4.dp, end = 4.dp),
        ) {
            // ---- Font ----
            item(key = "font-heading") { SectionHeading("FONT") }
            item(key = "fonts") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    UrduFonts.forEachIndexed { i, f ->
                        val selected = f.id == state.fontId
                        ChoiceCard(
                            selected = selected,
                            onClick = { vm.setFont(f.id) },
                            modifier = Modifier
                                .weight(1f)
                                .then(if (i == 0) Modifier.focusRequester(firstFocus) else Modifier),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "اردو خبریں",
                                    fontFamily = f.family,
                                    color = White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Box(Modifier.weight(1f))
                                Text(
                                    (if (selected) "✓  " else "") + f.label + if (i == 0) " (default)" else "",
                                    color = if (selected) Green else Light,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            // ---- Text size ----
            item(key = "size-heading") { SectionHeading("TEXT SIZE") }
            item(key = "sizes") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TextSize.entries.forEach { t ->
                        val selected = t.id == state.textSizeId
                        ChoiceCard(selected = selected, onClick = { vm.setTextSize(t.id) }, modifier = Modifier.weight(1f)) {
                            Text(
                                (if (selected) "✓  " else "") + t.label,
                                color = if (selected) Green else Light,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // ---- Sources ----
            item(key = "sources-heading") { SectionHeading("SOURCES  ·  OK switches on / off") }
            items(state.feeds, key = { it.id }) { f ->
                val region = state.region(f.regionId) ?: Regions.ALL
                val row = state.rows.find { it.feed.id == f.id }
                val status = when {
                    !f.enabled -> "Switched off"
                    row == null -> ""
                    row.error != null && row.articles.isNotEmpty() ->
                        "Problem: ${row.error} · showing ${row.articles.size} saved stories"
                    row.error != null -> "Problem: ${row.error}"
                    row.fetchedAt == 0L -> "Loading…"
                    else -> "${row.articles.size} stories · updated ${timeAgo(row.fetchedAt)}"
                }
                Card(
                    onClick = { vm.toggleSource(f.id) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardDefaults.shape(RoundedCornerShape(5.dp)),
                    colors = CardDefaults.colors(containerColor = Color(0xFF242424), focusedContainerColor = Color(0xFF363636)),
                    border = focusCardBorder(5),
                    scale = CardDefaults.scale(focusedScale = 1.01f),
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(end = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .width(7.dp)
                                .height(50.dp)
                                .background(
                                    if (f.enabled) regionColor(region) else Color(0xFF444444),
                                    RoundedCornerShape(topStart = 5.dp, bottomStart = 5.dp),
                                )
                        )
                        Column(
                            Modifier
                                .weight(1f)
                                .padding(start = 14.dp, top = 2.dp, bottom = 2.dp)
                        ) {
                            Text(f.name, fontFamily = urdu(), color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(
                                status,
                                color = if (f.enabled && row?.error != null) ErrorText else Muted,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(hostOf(f.url), color = Dim, fontSize = 9.sp, maxLines = 1, modifier = Modifier.padding(end = 16.dp))
                        Text(
                            if (f.enabled) "ON" else "OFF",
                            color = if (f.enabled) Green else Dim,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(36.dp),
                        )
                    }
                }
            }
        }
    }
}
