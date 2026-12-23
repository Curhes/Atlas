package com.tuaatlas.travel.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class PlaceMediaResult(
    val imageUrls: List<String>,
    val wikiSummary: String?
)

class PlaceMediaService {

    suspend fun fetchPlaceMedia(placeName: String, city: String): PlaceMediaResult =
        withContext(Dispatchers.IO) {
            val urls = linkedSetOf<String>()
            var summary: String? = null

            // 1. Try Turkish & English Wikipedia summaries for lead photo + description
            for (lang in listOf("tr", "en")) {
                val wiki = fetchWikipediaSummary(lang, placeName, city)
                if (wiki != null) {
                    wiki.first?.let { urls.add(it) }
                    if (summary.isNullOrBlank() && !wiki.second.isNullOrBlank()) {
                        summary = wiki.second
                    }
                }
            }

            // 2. Fetch additional large photos from Wikimedia Commons search
            val commonsImages = fetchWikimediaCommonsPhotos("$placeName $city", limit = 6)
            urls.addAll(commonsImages)

            if (urls.isEmpty()) {
                urls.addAll(fetchWikimediaCommonsPhotos(placeName, limit = 4))
            }

            PlaceMediaResult(
                imageUrls = urls.take(6).toList(),
                wikiSummary = summary
            )
        }

    private fun fetchWikipediaSummary(lang: String, placeName: String, city: String): Pair<String?, String?>? {
        return runCatching {
            val query = URLEncoder.encode("$placeName $city", "UTF-8")
            val searchUrl =
                "https://$lang.wikipedia.org/w/api.php?action=query&list=search&srsearch=$query&srlimit=1&format=json"
            val searchJson = JSONObject(httpGet(searchUrl))
            val hits = searchJson.optJSONObject("query")?.optJSONArray("search") ?: return null
            if (hits.length() == 0) return null
            val pageTitle = hits.getJSONObject(0).getString("title")
            val encodedTitle = URLEncoder.encode(pageTitle.replace(" ", "_"), "UTF-8")
            val summaryUrl = "https://$lang.wikipedia.org/api/rest_v1/page/summary/$encodedTitle"
            val summaryJson = JSONObject(httpGet(summaryUrl))
            val imageUrl = summaryJson.optJSONObject("originalimage")?.optString("source")
                ?.takeIf { it.isNotBlank() }
                ?: summaryJson.optJSONObject("thumbnail")?.optString("source")
                    ?.takeIf { it.isNotBlank() }
            val extract = summaryJson.optString("extract").takeIf { it.isNotBlank() }
            imageUrl to extract
        }.getOrNull()
    }

    private fun fetchWikimediaCommonsPhotos(queryText: String, limit: Int): List<String> {
        return runCatching {
            val encoded = URLEncoder.encode(queryText, "UTF-8")
            val url = "https://commons.wikimedia.org/w/api.php" +
                "?action=query&generator=search&gsrsearch=$encoded&gsrnamespace=6&gsrlimit=$limit" +
                "&prop=imageinfo&iiprop=url|mime&iiurlwidth=1000&format=json"
            val json = JSONObject(httpGet(url))
            val pages = json.optJSONObject("query")?.optJSONObject("pages") ?: return emptyList()
            val results = mutableListOf<String>()
            val keys = pages.keys()
            while (keys.hasNext()) {
                val page = pages.getJSONObject(keys.next())
                val infoArr = page.optJSONArray("imageinfo") ?: continue
                if (infoArr.length() == 0) continue
                val info = infoArr.getJSONObject(0)
                val mime = info.optString("mime")
                if (mime.startsWith("image/jpeg") || mime.startsWith("image/png") || mime.startsWith("image/webp")) {
                    val thumbUrl = info.optString("thumburl").ifBlank { info.optString("url") }
                    if (thumbUrl.startsWith("https://")) {
                        results.add(thumbUrl)
                    }
                }
            }
            results
        }.getOrDefault(emptyList())
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10000
            readTimeout = 12000
            setRequestProperty("User-Agent", "TuaAtlasAndroid/1.2 (travel-planner)")
        }
        val text = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
        conn.disconnect()
        return text
    }
}
