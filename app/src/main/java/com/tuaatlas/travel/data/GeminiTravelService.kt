package com.tuaatlas.travel.data

import com.tuaatlas.travel.model.DiscoverPlace
import com.tuaatlas.travel.model.ItineraryStop
import com.tuaatlas.travel.model.PlaceCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class GeminiTravelService {

    companion object {
        private const val MODEL_NAME = "gemini-2.5-flash"
        private const val BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"
    }

    suspend fun generateDailyItinerary(
        apiKey: String,
        city: String,
        country: String,
        dayOfMonth: Int,
        dayLabel: String,
        userPrompt: String,
        categories: Set<PlaceCategory>,
        dailyStepGoal: Int
    ): Result<List<ItineraryStop>> = withContext(Dispatchers.IO) {
        runCatching {
            val categoryText = categories.joinToString(", ") { it.label }
            val prompt = buildString {
                appendLine("Sen bir Türkçe seyahat planlama asistanısın.")
                appendLine("Şehir: $city, $country. Gün: $dayLabel.")
                appendLine("Seçili kategoriler: $categoryText.")
                appendLine("Günlük yürüyüş hedefi: yaklaşık $dailyStepGoal adım.")
                if (userPrompt.isNotBlank()) {
                    appendLine("Kullanıcının özel isteği: $userPrompt")
                }
                appendLine("Bu gün için gerçek mekanlardan oluşan 4 duraklı bir gezi planı oluştur.")
                appendLine("Sadece aşağıdaki JSON formatında yanıt ver, başka açıklama yazma:")
                appendLine("""{"stops":[{"time":"09:30","title":"Mekan Adı","subtitle":"Kısa Türkçe açıklama","category":"Müze","lat":38.71,"lng":-9.13}]}""")
            }

            val rawJson = callGeminiJson(apiKey, prompt)
            val root = JSONObject(extractJsonObject(rawJson))
            val arr = root.optJSONArray("stops") ?: JSONArray()
            val result = mutableListOf<ItineraryStop>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                result.add(
                    ItineraryStop(
                        id = "gemini_stop_${dayOfMonth}_${i}_${System.currentTimeMillis()}",
                        dayOfMonth = dayOfMonth,
                        time = obj.optString("time", "10:00"),
                        title = obj.optString("title", "Önerilen Durak"),
                        subtitle = obj.optString("subtitle", ""),
                        category = PlaceCategory.fromRawName(obj.optString("category", "Şehir")),
                        city = city,
                        lat = obj.optDouble("lat", 38.7139),
                        lng = obj.optDouble("lng", -9.1394)
                    )
                )
            }
            require(result.isNotEmpty()) { "Gemini boş rota döndürdü." }
            result
        }
    }

    suspend fun fetchDiscoverPlaces(
        apiKey: String,
        city: String,
        country: String,
        categories: Set<PlaceCategory>
    ): Result<List<DiscoverPlace>> = withContext(Dispatchers.IO) {
        runCatching {
            val categoryText = categories.joinToString(", ") { it.label }
            val prompt = buildString {
                appendLine("Sen bir Türkçe seyahat rehberisin.")
                appendLine("$city ($country) şehrinde şu kategorilere uygun 6 gerçek gezilecek yer öner: $categoryText.")
                appendLine("Her yer için Türkçe kısa açıklama, gerçek semt/adres ve yaklaşık enlem/boylam ver.")
                appendLine("Sadece aşağıdaki JSON formatında yanıt ver, başka açıklama yazma:")
                appendLine("""{"places":[{"name":"Mekan Adı","description":"Kısa Türkçe açıklama","address":"Cadde / Semt","category":"Müze","lat":38.71,"lng":-9.13}]}""")
            }

            val rawJson = callGeminiJson(apiKey, prompt)
            val root = JSONObject(extractJsonObject(rawJson))
            val arr = root.optJSONArray("places") ?: JSONArray()
            val result = mutableListOf<DiscoverPlace>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                result.add(
                    DiscoverPlace(
                        id = "gemini_place_${i}_${System.currentTimeMillis()}",
                        name = obj.optString("name", "Önerilen Yer"),
                        description = obj.optString("description", ""),
                        address = obj.optString("address", city),
                        category = PlaceCategory.fromRawName(obj.optString("category", "Şehir")),
                        lat = obj.optDouble("lat", 38.7139),
                        lng = obj.optDouble("lng", -9.1394),
                        isSaved = true,
                        isFromGemini = true
                    )
                )
            }
            require(result.isNotEmpty()) { "Gemini boş mekan listesi döndürdü." }
            result
        }
    }

    private fun callGeminiJson(apiKey: String, prompt: String): String {
        val url = URL("$BASE_URL?key=$apiKey")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 25000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }

        val requestBody = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", prompt))
                    )
                )
            )
            put(
                "generationConfig",
                JSONObject().put("responseMimeType", "application/json")
            )
        }

        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
            writer.write(requestBody.toString())
        }

        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val responseText = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
        conn.disconnect()

        if (code !in 200..299) {
            throw IllegalStateException("Gemini API hatası ($code)")
        }

        val responseJson = JSONObject(responseText)
        val candidates = responseJson.optJSONArray("candidates")
            ?: throw IllegalStateException("Gemini yanıtı alınamadı.")
        val firstContent = candidates.getJSONObject(0).getJSONObject("content")
        val firstPart = firstContent.getJSONArray("parts").getJSONObject(0)
        return firstPart.getString("text")
    }

    private fun extractJsonObject(raw: String): String {
        val trimmed = raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = trimmed.indexOf('{')
        val end = trimmed.lastIndexOf('}')
        return if (start >= 0 && end > start) trimmed.substring(start, end + 1) else trimmed
    }
}
