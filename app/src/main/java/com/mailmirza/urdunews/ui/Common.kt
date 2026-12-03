package com.mailmirza.urdunews.ui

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

/** One of the bundled Urdu fonts (all SIL Open Font License, see FONT-LICENSE.txt). */
internal data class UrduFont(val id: String, val label: String, val family: FontFamily)

/**
 * Test build: four fonts to compare on the TV with the "حرف" button.
 * Android 9 lines up Nastaliq's dots and joins less precisely than a desktop browser,
 * so the final choice is made on the real screen.
 */
internal val UrduFonts = listOf(
    UrduFont(
        "nastaliq", "Noto Nastaliq",
        FontFamily(Font(R.font.nastaliq_regular, FontWeight.Normal), Font(R.font.nastaliq_bold, FontWeight.Bold)),
    ),
    UrduFont(
        // Same font with the regular weight only; the bold file may be what misaligns on Android 9.
        "nastaliq_regular", "Noto Nastaliq (no bold)",
        FontFamily(Font(R.font.nastaliq_regular, FontWeight.Normal), Font(R.font.nastaliq_regular, FontWeight.Bold)),
    ),
    UrduFont(
        // Gulzar has one weight; registering it for Bold too stops Android faking a bold.
        "gulzar", "Gulzar",
        FontFamily(Font(R.font.gulzar_regular, FontWeight.Normal), Font(R.font.gulzar_regular, FontWeight.Bold)),
    ),
    UrduFont(
        "naskh", "Noto Naskh",
        FontFamily(Font(R.font.naskh_regular, FontWeight.Normal), Font(R.font.naskh_bold, FontWeight.Bold)),
    ),
)

internal fun urduFont(id: String): UrduFont = UrduFonts.find { it.id == id } ?: UrduFonts.first()

/**
 * Base text style for every screen. Nastaliq is much taller than Latin script, so the font's own
 * padding is kept and lines are never trimmed; otherwise the tops and tails of letters get cut off.
 */
internal fun urduTextStyle(font: UrduFont) = TextStyle(
    fontFamily = font.family,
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

/** "ابھی", "5 منٹ پہلے", "2 گھنٹے پہلے", "3 دن پہلے". Only used for when a source was last updated. */
internal fun timeAgo(millis: Long): String {
    if (millis <= 0L) return "کبھی نہیں"
    val mins = ((System.currentTimeMillis() - millis) / 60_000L).coerceAtLeast(0)
    return when {
        mins < 1 -> "ابھی"
        mins < 60 -> "$mins منٹ پہلے"
        mins < 24 * 60 -> "${mins / 60} گھنٹے پہلے"
        else -> "${mins / (24 * 60)} دن پہلے"
    }
}

internal fun clockTime(millis: Long): String =
    SimpleDateFormat("h:mm a", Locale.ENGLISH).format(millis)

/** e.g. "جمعرات، 3 دسمبر · 1:45 PM" */
internal fun dateLine(millis: Long): String =
    SimpleDateFormat("EEEE، d MMMM", urdu).format(millis) + "  ·  " + clockTime(millis)

internal fun hostOf(link: String): String =
    runCatching { URI(link).host?.removePrefix("www.") }.getOrNull().orEmpty()
