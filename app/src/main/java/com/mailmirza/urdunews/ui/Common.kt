package com.mailmirza.urdunews.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.mailmirza.urdunews.R
import com.mailmirza.urdunews.data.Region
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Locale

internal val Bg = Color(0xFF141414)
internal val Red = Color(0xFFE50914)
internal val Green = Color(0xFF46D369)
internal val Amber = Color(0xFFF5A524)
internal val White = Color.White
internal val Light = Color(0xFFE5E5E5)
internal val Muted = Color(0xFFAAAAAA)
internal val Dim = Color(0xFF8A8A8A)
internal val ErrorText = Color(0xFFFF8A80)

internal val Side = 42.dp

/** One of the bundled Urdu fonts (SIL Open Font License, see FONT-LICENSE.txt). */
internal data class UrduFont(val id: String, val label: String, val family: FontFamily)

internal val UrduFonts = listOf(
    // Default. A Nastaliq designed for screens. One weight; registered for Bold too so Android never fakes a bold.
    UrduFont(
        "gulzar", "Gulzar",
        FontFamily(Font(R.font.gulzar_regular, FontWeight.Normal), Font(R.font.gulzar_regular, FontWeight.Bold)),
    ),
    // The simpler upright Naskh style (as on BBC Urdu).
    UrduFont(
        "naskh", "Noto Naskh",
        FontFamily(Font(R.font.naskh_regular, FontWeight.Normal), Font(R.font.naskh_bold, FontWeight.Bold)),
    ),
)

internal fun urduFont(id: String): UrduFont = UrduFonts.find { it.id == id } ?: UrduFonts.first()

/** Text size setting. Scales every text on screen together. */
internal enum class TextSize(val id: String, val label: String, val scale: Float) {
    SMALL("small", "Small", 0.85f),
    MEDIUM("medium", "Medium", 1f),
    LARGE("large", "Large", 1.15f);

    companion object {
        fun of(id: String): TextSize = entries.find { it.id == id } ?: MEDIUM
    }
}

/** The Urdu font in use. Urdu text (news, source names, date) uses it; English labels use the system font. */
internal val LocalUrdu = staticCompositionLocalOf { UrduFonts.first().family }

@Composable
@ReadOnlyComposable
internal fun urdu(): FontFamily = LocalUrdu.current

/**
 * Base text style for every screen. Urdu script is taller than Latin, so the font's own padding is
 * kept and lines are never trimmed; otherwise the tops and tails of letters get cut off.
 */
internal val BaseText = TextStyle(
    fontSynthesis = FontSynthesis.None,
    textDirection = TextDirection.ContentOrRtl,
    platformStyle = PlatformTextStyle(includeFontPadding = true),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.None,
    ),
)

private val urdu = Locale("ur", "PK")

internal fun regionColor(r: Region) = Color(r.color)
internal fun tint(r: Region) = lerp(regionColor(r), White, 0.55f)

/** "just now", "5 minutes ago", "2 hours ago", "3 days ago". Only used for when a source was last updated. */
internal fun timeAgo(millis: Long): String {
    if (millis <= 0L) return "never"
    val mins = ((System.currentTimeMillis() - millis) / 60_000L).coerceAtLeast(0)
    fun plural(n: Long, unit: String) = if (n == 1L) "1 $unit ago" else "$n ${unit}s ago"
    return when {
        mins < 1 -> "just now"
        mins < 60 -> plural(mins, "minute")
        mins < 24 * 60 -> plural(mins / 60, "hour")
        else -> plural(mins / (24 * 60), "day")
    }
}

internal fun clockTime(millis: Long): String =
    SimpleDateFormat("h:mm a", Locale.ENGLISH).format(millis)

/** e.g. "جمعرات، 3 دسمبر · 1:45 PM" */
internal fun dateLine(millis: Long): String =
    SimpleDateFormat("EEEE، d MMMM", urdu).format(millis) + "  ·  " + clockTime(millis)

internal fun hostOf(link: String): String =
    runCatching { URI(link).host?.removePrefix("www.") }.getOrNull().orEmpty()
