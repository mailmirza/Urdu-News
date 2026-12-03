package com.mailmirza.urdunews.data

import android.content.Context

/** The sources and which of them are switched on. */
data class FeedConfig(
    val feeds: List<FeedEntry>,
    val regions: List<Region>,
)

/** Saves only which sources the user switched off; the sources themselves are built in. */
class ConfigStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("urdu_news", Context.MODE_PRIVATE)

    @Synchronized
    fun load(): FeedConfig {
        val off = prefs.getStringSet(KEY_OFF, emptySet()).orEmpty()
        return FeedConfig(
            feeds = Feeds.builtIn.map { it.copy(enabled = it.id !in off) },
            regions = Regions.defaults,
        )
    }

    @Synchronized
    fun save(config: FeedConfig) {
        prefs.edit()
            .putStringSet(KEY_OFF, config.feeds.filterNot { it.enabled }.map { it.id }.toSet())
            .apply()
    }

    var fontId: String
        get() = prefs.getString(KEY_FONT, null).orEmpty()
        set(value) = prefs.edit().putString(KEY_FONT, value).apply()

    var textSizeId: String
        get() = prefs.getString(KEY_SIZE, null).orEmpty()
        set(value) = prefs.edit().putString(KEY_SIZE, value).apply()

    private companion object {
        const val KEY_OFF = "switched_off_sources"
        const val KEY_FONT = "font"
        const val KEY_SIZE = "text_size"
    }
}
