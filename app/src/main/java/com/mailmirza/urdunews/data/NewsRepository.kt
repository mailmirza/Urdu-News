package com.mailmirza.urdunews.data

import android.content.Context
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Result of the last fetch for one feed, kept on disk so the app opens instantly. */
data class FeedSnapshot(
    val sourceId: String,
    val articles: List<Article>,
    val fetchedAt: Long,
    val error: String?,
)

class NewsRepository(context: Context) {

    private val appContext = context.applicationContext
    private val cacheFile = File(appContext.filesDir, "feeds-cache.json")

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    // ---- Fetching -------------------------------------------------------------------

    suspend fun fetch(feed: FeedEntry): Result<List<Article>> = withContext(Dispatchers.IO) {
        runCatching {
            val (bytes, _) = download(feed.url)
            val result = FeedParser.parseFeed(bytes, Xml.newPullParser(), feed.id, feed.name, System.currentTimeMillis())
            if (result.articles.isEmpty()) throw IOException("No stories found in feed")
            result.articles
        }
    }

    private fun download(url: String): Pair<ByteArray, String> {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml;q=0.9, text/html;q=0.8, */*;q=0.5")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            val bytes = response.body?.bytes() ?: throw IOException("Empty response")
            return bytes to response.request.url.toString()
        }
    }

    // ---- Disk cache ----------------------------------------------------------------

    suspend fun loadCache(): Map<String, FeedSnapshot> = withContext(Dispatchers.IO) {
        runCatching<Map<String, FeedSnapshot>> {
            if (!cacheFile.exists()) return@runCatching emptyMap()
            val root = JSONObject(cacheFile.readText())
            val result = mutableMapOf<String, FeedSnapshot>()
            for (key in root.keys()) {
                val o = root.getJSONObject(key)
                val arr = o.getJSONArray("articles")
                val list = (0 until arr.length()).map { i ->
                    val a = arr.getJSONObject(i)
                    Article(
                        id = a.getString("id"),
                        sourceId = a.getString("sourceId"),
                        sourceName = a.getString("sourceName"),
                        title = a.getString("title"),
                        summary = a.optString("summary"),
                        link = a.getString("link"),
                        published = a.getLong("published"),
                        image = a.optString("image").takeIf { it.isNotBlank() },
                    )
                }
                result[key] = FeedSnapshot(key, list, o.optLong("fetchedAt"), null)
            }
            result
        }.getOrDefault(emptyMap())
    }

    suspend fun saveCache(snapshots: Collection<FeedSnapshot>) = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject()
            for (s in snapshots) {
                if (s.articles.isEmpty()) continue
                val arr = JSONArray()
                for (a in s.articles) {
                    val o = JSONObject()
                        .put("id", a.id)
                        .put("sourceId", a.sourceId)
                        .put("sourceName", a.sourceName)
                        .put("title", a.title)
                        .put("summary", a.summary)
                        .put("link", a.link)
                        .put("published", a.published)
                    if (a.image != null) o.put("image", a.image)
                    arr.put(o)
                }
                root.put(s.sourceId, JSONObject().put("fetchedAt", s.fetchedAt).put("articles", arr))
            }
            val tmp = File(cacheFile.parentFile, cacheFile.name + ".tmp")
            tmp.writeText(root.toString())
            tmp.renameTo(cacheFile)
        }
    }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 9; Android TV) AppleWebKit/537.36 (KHTML, like Gecko) " +
                "Chrome/120.0 Safari/537.36 UrduNewsTV/1.0"
    }
}
