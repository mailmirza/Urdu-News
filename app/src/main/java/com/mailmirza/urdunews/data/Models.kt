package com.mailmirza.urdunews.data

/** One headline as shown on screen. */
data class Article(
    val id: String,
    val sourceId: String,
    val sourceName: String,
    val title: String,
    val summary: String,
    val link: String,
    /** Publish time from the feed (falls back to the time it was fetched). Not used for ordering. */
    val published: Long,
    /** Photo from the feed, if it has one. */
    val image: String? = null,
)

/**
 * A tab the player can play. In this app every news source is its own tab,
 * and "all" plays every source in turn.
 */
data class Region(
    val id: String,
    val label: String,
    val color: Long,
)

object Regions {
    val ALL = Region("all", "سب", 0xFF7A1018)

    val EXPRESS = Region("express", "ایکسپریس", 0xFFB71C1C)
    val JANG = Region("jang", "جنگ", 0xFF14803F)
    val ARY = Region("ary", "اے آر وائی", 0xFF1B4F8A)
    val BBC = Region("bbc", "بی بی سی اردو", 0xFF5B2A86)
    val NEWS24 = Region("news24", "24 نیوز", 0xFF8A6412)
    val DAWN = Region("dawn", "ڈان نیوز", 0xFF0E5E5A)

    /** One tab per source, in the order they play. */
    val defaults = listOf(EXPRESS, JANG, ARY, BBC, NEWS24, DAWN)
}

/** A news source and its feed. The source id is also its tab (region) id. */
data class FeedEntry(
    val id: String,
    val name: String,
    val url: String,
    val regionId: String,
    val enabled: Boolean = true,
    val builtIn: Boolean = true,
)

/**
 * The six sources. Every address was checked on 3 Dec 2026 (see claude/urdu-news-sources.md
 * in the project): all are Urdu RSS with current stories.
 */
object Feeds {
    val builtIn = listOf(
        FeedEntry("express", Regions.EXPRESS.label, "https://www.express.pk/feed", "express"),
        // اہم خبریں (top stories)
        FeedEntry("jang", Regions.JANG.label, "https://jang.com.pk/rss/2/22", "jang"),
        FeedEntry("ary", Regions.ARY.label, "https://urdu.arynews.tv/feed", "ary"),
        FeedEntry("bbc", Regions.BBC.label, "https://feeds.bbci.co.uk/urdu/rss.xml", "bbc"),
        FeedEntry("news24", Regions.NEWS24.label, "https://www.24urdu.com/rss/latest", "news24"),
        // Dawn News publishes wrong dates (Jan 2026) but current stories; dates aren't used here.
        FeedEntry("dawn", Regions.DAWN.label, "https://www.dawnnews.tv/feeds/latest-news", "dawn"),
    )
}
