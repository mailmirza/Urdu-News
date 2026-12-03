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
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Border
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import com.mailmirza.urdunews.data.Regions
import kotlinx.coroutines.delay

@Composable
private fun ScreenTitle(subtitle: String, hint: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("اردو", color = Red, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(" خبریں", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("  ·  $subtitle", color = Muted, fontSize = 18.sp, modifier = Modifier.padding(start = 6.dp))
        Box(Modifier.weight(1f))
        Text(hint, color = Dim, fontSize = 12.sp)
    }
}

@Composable
private fun focusCardBorder(radius: Int = 6) = CardDefaults.border(
    focusedBorder = Border(BorderStroke(2.dp, White), shape = RoundedCornerShape(radius.dp)),
)

// ---- Sources: switch each news source on or off --------------------------------------------------

@Composable
internal fun SourcesScreen(state: NewsUiState, vm: NewsViewModel) {
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        delay(60)
        runCatching { firstFocus.requestFocus() }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(start = Side, end = Side, top = 20.dp)
    ) {
        ScreenTitle("ذرائع", "OK آن / آف  ·  BACK واپس")
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 60.dp, start = 4.dp, end = 4.dp),
        ) {
            itemsIndexed(state.feeds, key = { _, f -> f.id }) { i, f ->
                val region = state.region(f.regionId) ?: Regions.ALL
                val row = state.rows.find { it.feed.id == f.id }
                val status = when {
                    !f.enabled -> "بند ہے"
                    row == null -> ""
                    row.error != null && row.articles.isNotEmpty() ->
                        "مسئلہ: ${row.error} · محفوظ شدہ ${row.articles.size} خبریں دکھائی جا رہی ہیں"
                    row.error != null -> "مسئلہ: ${row.error}"
                    row.fetchedAt == 0L -> "لوڈ ہو رہا ہے…"
                    else -> "${row.articles.size} خبریں · ${timeAgo(row.fetchedAt)} اپ ڈیٹ ہوا"
                }
                Card(
                    onClick = { vm.toggleSource(f.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (i == 0) Modifier.focusRequester(firstFocus) else Modifier),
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
                                .height(62.dp)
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
                            Text(f.name, color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(
                                status,
                                color = if (f.enabled && row?.error != null) ErrorText else Muted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            hostOf(f.url),
                            color = Dim,
                            fontSize = 11.sp,
                            maxLines = 1,
                            modifier = Modifier.padding(end = 16.dp),
                        )
                        Text(
                            if (f.enabled) "آن" else "آف",
                            color = if (f.enabled) Green else Dim,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(36.dp),
                        )
                    }
                }
            }
        }
    }
}
