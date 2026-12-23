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
import java.net.URLEncoder

class GeminiTravelService {

    companion object {
        private val PREFERRED_MODELS = listOf(
            "gemini-2.5-flash",
            "gemini-2.0-flash",
            "gemini-2.5-flash-lite",
            "gemini-2.0-flash-lite",
            "gemini-1.5-flash-latest",
            "gemini-1.5-flash"
        )
    }

    @Volatile
    private var cachedWorkingModel: String? = null

    suspend fun testConnection(apiKey: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanKey = apiKey.replace("\\s".toRegex(), "")
            require(cleanKey.isNotEmpty()) { "API anahtarı boş." }
            callGeminiWithAutoModel(cleanKey, "Sadece 'OK' yaz.", expectJson = false)
            cachedWorkingModel ?: "gemini"
        }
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
                appendLine("Sadece geçerli JSON döndür, başka açıklama yazma:")
                appendLine("""{"stops":[{"time":"09:30","title":"Mekan Adı","subtitle":"Kısa Türkçe açıklama","category":"Müze","lat":38.71,"lng":-9.13}]}""")
            }

            val rawJson = callGeminiWithAutoModel(apiKey.trim(), prompt, expectJson = true)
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
                appendLine("Sadece geçerli JSON döndür, başka açıklama yazma:")
                appendLine("""{"places":[{"name":"Mekan Adı","description":"Kısa Türkçe açıklama","address":"Cadde / Semt","category":"Müze","lat":38.71,"lng":-9.13}]}""")
            }

            val rawJson = callGeminiWithAutoModel(apiKey.trim(), prompt, expectJson = true)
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

    suspend fun fetchPlaceGuideDescription(
        apiKey: String,
        placeName: String,
        city: String,
        country: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val prompt = """
                $city ($country) şehrindeki "$placeName" hakkında Türkçe, akıcı ve bilgilendirici tam 2 veya 3 cümlelik detaylı bir açıklama yaz.
                Mekanın öne çıkan özelliğini, atmosferini ve ziyaret için kısa bir ipucunu doğal biçimde anlat.
                Başlık, madde işareti veya yıldız kullanma; yalnızca 2-3 cümlelik düz metin ver.
            """.trimIndent()
            callGeminiWithAutoModel(apiKey.trim(), prompt, expectJson = false).trim()
        }
    }

    private fun callGeminiWithAutoModel(apiKey: String, prompt: String, expectJson: Boolean): String {
        val cleanKey = apiKey.replace("\\s".toRegex(), "")
        val candidates = buildList {
            cachedWorkingModel?.let { add(it) }
            addAll(PREFERRED_MODELS)
        }.distinct()

        var lastError: Exception? = null
        for (model in candidates) {
            try {
                val text = executeGenerateContent(cleanKey, model, prompt, expectJson)
                cachedWorkingModel = model
                return text
            } catch (e: HttpStatusException) {
                lastError = e
                if (e.code != 404) {
                    throw e
                }
            }
        }

        val discoveredModel = discoverAvailableModel(cleanKey)
            ?: throw (lastError ?: IllegalStateException("Uygun Gemini modeli bulunamadı (404)."))

        val text = executeGenerateContent(cleanKey, discoveredModel, prompt, expectJson)
        cachedWorkingModel = discoveredModel
        return text
    }

    private fun discoverAvailableModel(apiKey: String): String? {
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models?key=$encodedKey")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12000
            readTimeout = 15000
        }
        val code = conn.responseCode
        if (code !in 200..299) {
            conn.disconnect()
            return null
        }
        val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
        conn.disconnect()

        val models = JSONObject(body).optJSONArray("models") ?: return null
        val supported = mutableListOf<String>()
        for (i in 0 until models.length()) {
            val item = models.getJSONObject(i)
            val methods = item.optJSONArray("supportedGenerationMethods") ?: continue
            var canGenerate = false
            for (m in 0 until methods.length()) {
                if (methods.optString(m) == "generateContent") {
                    canGenerate = true
                    break
                }
            }
            if (canGenerate) {
                val name = item.optString("name").removePrefix("models/")
                if (name.startsWith("gemini")) {
                    supported.add(name)
                }
            }
        }
        return supported.firstOrNull { "flash" in it && "lite" !in it && "exp" !in it }
            ?: supported.firstOrNull { "flash" in it }
            ?: supported.firstOrNull()
    }

    private fun executeGenerateContent(
        apiKey: String,
        modelName: String,
        prompt: String,
        expectJson: Boolean
    ): String {
        val encodedKey = URLEncoder.encode(apiKey, "UTF-8")
        val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$encodedKey")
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
            if (expectJson) {
                put(
                    "generationConfig",
                    JSONObject().put("responseMimeType", "application/json")
                )
            }
        }

        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
            writer.write(requestBody.toString())
        }

        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val responseText = stream?.let {
            BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { reader -> reader.readText() }
        }.orEmpty()
        conn.disconnect()

        if (code !in 200..299) {
            val apiMsg = runCatching {
                JSONObject(responseText).optJSONObject("error")?.optString("message")
            }.getOrNull().orEmpty()
            throw HttpStatusException(code, if (apiMsg.isNotBlank()) "$code: $apiMsg" else "HTTP $code")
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

    private class HttpStatusException(val code: Int, message: String) : IllegalStateException(message)
}
