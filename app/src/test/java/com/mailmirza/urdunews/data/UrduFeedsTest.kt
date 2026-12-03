package com.mailmirza.urdunews.data

import com.mailmirza.urdunews.ui.NewsViewModel
import org.junit.Assert.assertEquals
import org.junit.Test
import org.kxml2.io.KXmlParser

/** Quirks of the six Urdu feeds (checked 3 Dec 2026). */
class UrduFeedsTest {

    private val now = 1_800_000_000_000L

    private fun parse(xml: String) =
        FeedParser.parseFeed(xml.toByteArray(Charsets.UTF_8), KXmlParser(), "t", "T", now).articles

    @Test
    fun jangStyle_photoInsideDescription_urduTitleKept() {
        val xml = """<?xml version="1.0" encoding="UTF-8"?>
<rss version="2.0"><channel><title>اہم خبریں</title><language>en-US</language>
<item>
  <title><![CDATA[روس کو پاکستانی بندرگاہوں کی پیشکش]]></title>
  <link>https://jang.com.pk/news/1638958</link>
  <description><![CDATA[<img src="https://jang.com.pk/assets/uploads/updates/2026-12-03/1638958_updates.jpg" /> کراچی سے ماسکو کیلئے پہل]]></description>
  <pubDate>Thu, 03 Dec 2026 00:12:00 +0500</pubDate>
</item>
</channel></rss>"""
        val a = parse(xml).single()
        assertEquals("روس کو پاکستانی بندرگاہوں کی پیشکش", a.title)
        assertEquals("https://jang.com.pk/assets/uploads/updates/2026-12-03/1638958_updates.jpg", a.image)
        assertEquals("کراچی سے ماسکو کیلئے پہل", a.summary)
    }

    @Test
    fun feedOrderIsKept_evenWithWrongDates() {
        // Dawn News lists current stories with January dates; the app must keep the publisher's order.
        val xml = """<?xml version="1.0" encoding="UTF-8"?>
<rss version="2.0"><channel><title>Dawn News</title>
<item><title>پہلی خبر</title><link>https://www.dawnnews.tv/news/3</link><pubDate>Tue, 13 Jan 2026 13:06:20 +0500</pubDate></item>
<item><title>دوسری خبر</title><link>https://www.dawnnews.tv/news/2</link><pubDate>Tue, 13 Jan 2026 13:42:28 +0500</pubDate></item>
<item><title>تیسری خبر</title><link>https://www.dawnnews.tv/news/1</link><pubDate>Mon, 12 Jan 2026 16:00:00 +0500</pubDate></item>
</channel></rss>"""
        assertEquals(listOf("پہلی خبر", "دوسری خبر", "تیسری خبر"), parse(xml).map { it.title })
    }

    @Test
    fun allTab_takesOneStoryFromEachSourceInTurn() {
        val out = NewsViewModel.interleave(listOf(listOf("a1", "a2", "a3"), listOf("b1"), listOf("c1", "c2")))
        assertEquals(listOf("a1", "b1", "c1", "a2", "c2", "a3"), out)
    }

    @Test
    fun sixSources_eachWithItsOwnTab() {
        assertEquals(6, Feeds.builtIn.size)
        assertEquals(Regions.defaults.map { it.id }, Feeds.builtIn.map { it.regionId })
    }
}
