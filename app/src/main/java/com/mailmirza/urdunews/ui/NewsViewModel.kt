package com.mailmirza.urdunews.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mailmirza.urdunews.data.Article
import com.mailmirza.urdunews.data.ConfigStore
import com.mailmirza.urdunews.data.FeedConfig
import com.mailmirza.urdunews.data.FeedEntry
import com.mailmirza.urdunews.data.FeedSnapshot
import com.mailmirza.urdunews.data.NewsRepository
import com.mailmirza.urdunews.data.Region
import com.mailmirza.urdunews.data.Regions
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SourceRow(
    val feed: FeedEntry,
    val articles: List<Article>,
    val error: String?,
    val fetchedAt: Long,
)

data class NewsUiState(
    /** Every source, on or off. */
    val feeds: List<FeedEntry> = emptyList(),
    /** One tab per source (not including ALL). */
    val regions: List<Region> = Regions.defaults,
    /** Status of each switched-on source. */
    val rows: List<SourceRow> = emptyList(),
    val refreshing: Boolean = false,
    val lastRefresh: Long = 0L,
    val loadedCache: Boolean = false,
    /** Stories to play for each tab id ("all" included). */
    val playlists: Map<String, List<Article>> = emptyMap(),
    /** Short message shown for a few seconds. */
    val toast: String? = null,
    /** Which bundled Urdu font is in use (Settings). */
    val fontId: String = "",
    /** Text size: small, medium or large (Settings). */
    val textSizeId: String = "medium",
) {
    val allRegions: List<Region> get() = listOf(Regions.ALL) + regions
    fun region(id: String): Region? = allRegions.find { it.id == id }
    fun regionOfFeed(feedId: String): Region? = feeds.find { it.id == feedId }?.let { region(it.regionId) }
}

class NewsViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = NewsRepository(app)
    private val store = ConfigStore(app)
    private var config: FeedConfig = store.load()
    private val snapshots = mutableMapOf<String, FeedSnapshot>()

    private val _state = MutableStateFlow(
        NewsUiState(
            feeds = config.feeds,
            regions = config.regions,
            fontId = urduFont(store.fontId).id,
            textSizeId = TextSize.of(store.textSizeId).id,
        )
    )
    val state: StateFlow<NewsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            snapshots.putAll(repo.loadCache())
            val newest = snapshots.values.maxOfOrNull { it.fetchedAt } ?: 0L
            _state.update { it.copy(lastRefresh = newest, loadedCache = true) }
            publish()
            refresh()
        }
    }

    // ---- Refreshing ---------------------------------------------------------------------------

    /** Refreshes only if the data is older than [maxAgeMillis]. Called on app start and periodically. */
    fun refreshIfStale(maxAgeMillis: Long = REFRESH_INTERVAL_MS) {
        val s = _state.value
        if (!s.loadedCache || s.refreshing) return
        if (System.currentTimeMillis() - s.lastRefresh >= maxAgeMillis) refresh()
    }

    fun refresh(onlyIds: Set<String>? = null) {
        if (_state.value.refreshing && onlyIds == null) return
        if (onlyIds == null) _state.update { it.copy(refreshing = true) }
        viewModelScope.launch {
            val targets = config.feeds.filter { it.enabled && (onlyIds == null || it.id in onlyIds) }
            val now = System.currentTimeMillis()
            val results = targets.map { f -> async { f to repo.fetch(f) } }.awaitAll()
            for ((f, result) in results) {
                val old = snapshots[f.id]
                snapshots[f.id] = result.fold(
                    onSuccess = { FeedSnapshot(f.id, it.take(PER_SOURCE), now, null) },
                    // Keep the last good stories on screen if a source is down.
                    onFailure = { e ->
                        FeedSnapshot(
                            sourceId = f.id,
                            articles = old?.articles.orEmpty(),
                            fetchedAt = old?.fetchedAt ?: 0L,
                            error = e.message ?: e.javaClass.simpleName,
                        )
                    },
                )
            }
            snapshots.keys.retainAll(config.feeds.map { it.id }.toSet())
            repo.saveCache(snapshots.values.toList())
            if (onlyIds == null) _state.update { it.copy(refreshing = false, lastRefresh = now) }
            publish()
        }
    }

    // ---- Sources ------------------------------------------------------------------------------

    fun toggleSource(id: String) {
        val f = config.feeds.find { it.id == id } ?: return
        val next = config.copy(feeds = config.feeds.map { if (it.id == id) it.copy(enabled = !it.enabled) else it })
        config = next
        store.save(next)
        _state.update { it.copy(feeds = next.feeds) }
        publish()
        // A newly switched-on source with nothing saved gets fetched straight away.
        if (!f.enabled && snapshots[id]?.articles.isNullOrEmpty()) refresh(setOf(id))
    }

    fun setFont(id: String) {
        val f = urduFont(id)
        store.fontId = f.id
        _state.update { it.copy(fontId = f.id) }
    }

    fun setTextSize(id: String) {
        val t = TextSize.of(id)
        store.textSizeId = t.id
        _state.update { it.copy(textSizeId = t.id) }
    }

    fun showToast(message: String) {
        _state.update { it.copy(toast = message) }
        viewModelScope.launch {
            delay(4500)
            _state.update { if (it.toast == message) it.copy(toast = null) else it }
        }
    }

    // ---- Building what the screens show -------------------------------------------------------

    /**
     * Each source plays its top [PER_SOURCE] stories in the order the publisher lists them.
     * No date sorting or age filter: some sources publish wrong dates (Dawn News).
     * "All" takes one story from each source in turn.
     */
    private fun publish() {
        val rows = config.feeds.filter { it.enabled }.map { f ->
            val snap = snapshots[f.id]
            SourceRow(
                feed = f,
                articles = snap?.articles.orEmpty()
                    .take(PER_SOURCE)
                    .map { if (it.sourceName != f.name) it.copy(sourceName = f.name) else it },
                error = snap?.error,
                fetchedAt = snap?.fetchedAt ?: 0L,
            )
        }
        val playlists = mutableMapOf<String, List<Article>>()
        playlists[Regions.ALL.id] = interleave(rows.map { it.articles })
        for (r in config.regions) {
            playlists[r.id] = rows.filter { it.feed.regionId == r.id }.flatMap { it.articles }.distinctBy { it.id }
        }
        _state.update { it.copy(rows = rows, playlists = playlists) }
    }

    companion object {
        const val REFRESH_INTERVAL_MS = 30 * 60 * 1000L
        const val PER_SOURCE = 10

        /** [a1, a2], [b1], [c1, c2] -> a1, b1, c1, a2, c2 */
        fun <T> interleave(lists: List<List<T>>): List<T> {
            val out = mutableListOf<T>()
            val longest = lists.maxOfOrNull { it.size } ?: 0
            for (i in 0 until longest) for (l in lists) l.getOrNull(i)?.let { out += it }
            return out
        }
    }
}
