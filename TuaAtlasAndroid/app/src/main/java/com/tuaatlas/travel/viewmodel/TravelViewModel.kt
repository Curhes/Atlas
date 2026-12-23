package com.tuaatlas.travel.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tuaatlas.travel.BuildConfig
import com.tuaatlas.travel.data.GeminiTravelService
import com.tuaatlas.travel.data.PlaceMediaService
import com.tuaatlas.travel.data.SampleTravelData
import com.tuaatlas.travel.model.DiscoverPlace
import com.tuaatlas.travel.model.DocumentType
import com.tuaatlas.travel.model.ItineraryStop
import com.tuaatlas.travel.model.PlaceCategory
import com.tuaatlas.travel.model.ReminderLeadOption
import com.tuaatlas.travel.model.TransportEntry
import com.tuaatlas.travel.model.TransportMode
import com.tuaatlas.travel.model.TravelDocument
import com.tuaatlas.travel.model.Trip
import com.tuaatlas.travel.model.TripDay
import com.tuaatlas.travel.ui.components.PlaceDetailUiState
import com.tuaatlas.travel.ui.navigation.AppTab
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class TravelUiState(
    val currentTab: AppTab = AppTab.GEZI,
    val trips: List<Trip> = listOf(SampleTravelData.defaultTrip),
    val activeTripId: String = SampleTravelData.defaultTrip.id,
    val selectedDayOfMonth: Int = 14,
    val dailyStepGoal: Int = 20000,
    val selectedCategories: Set<PlaceCategory> = setOf(
        PlaceCategory.MUZE,
        PlaceCategory.ALISVERIS,
        PlaceCategory.DOGA,
        PlaceCategory.SEHIR
    ),
    val geminiApiKey: String = BuildConfig.GEMINI_API_KEY,
    val geminiTestStatus: String? = null,
    val isTestingGemini: Boolean = false,
    val aiPromptText: String = "",
    val isAiPlanning: Boolean = false,
    val aiStatusMessage: String? = null,
    val isLoadingGeminiPlaces: Boolean = false,
    val geminiPlacesStatus: String? = null,
    val walkingOptimizeMessage: String? = null,
    val stops: List<ItineraryStop> = SampleTravelData.initialStops,
    val discoverPlaces: List<DiscoverPlace> = SampleTravelData.discoverPlaces,
    val selectedDocumentType: DocumentType = DocumentType.BILET,
    val documents: List<TravelDocument> = emptyList(),
    val transportEntries: List<TransportEntry> = emptyList(),
    val selectedPlaceDetail: PlaceDetailUiState? = null,
    val focusedStopId: String? = null,
    val snackbarMessage: String? = null
) {
    val activeTrip: Trip
        get() = trips.firstOrNull { it.id == activeTripId } ?: trips.first()

    val selectedTripDay: TripDay
        get() = activeTrip.days.firstOrNull { it.dayOfMonth == selectedDayOfMonth }
            ?: activeTrip.days.first()

    val stopsForSelectedDay: List<ItineraryStop>
        get() = stops
            .filter { it.dayOfMonth == selectedDayOfMonth }
            .sortedBy { it.time }

    val filteredDiscoverPlaces: List<DiscoverPlace>
        get() = if (selectedCategories.isEmpty()) {
            emptyList()
        } else {
            discoverPlaces.filter { it.category in selectedCategories }
        }

    val estimatedDailyKm: Int
        get() = (dailyStepGoal * 0.7 / 1000.0).roundToInt().coerceAtLeast(1)

    val hasGeminiKey: Boolean
        get() = geminiApiKey.trim().isNotEmpty()

    fun isPlaceInSelectedDay(placeName: String): Boolean =
        stopsForSelectedDay.any { it.title.equals(placeName, ignoreCase = true) }
}

class TravelViewModel(application: Application) : AndroidViewModel(application) {

    private val geminiService = GeminiTravelService()
    private val mediaService = PlaceMediaService()
    private val prefs = application.getSharedPreferences("tua_atlas_prefs", Context.MODE_PRIVATE)

    var uiState by mutableStateOf(
        TravelUiState(
            geminiApiKey = prefs.getString("gemini_api_key", null)
                ?.takeIf { it.isNotBlank() }
                ?: BuildConfig.GEMINI_API_KEY
        )
    )
        private set

    init {
        preloadDiscoverThumbnails()
    }

    private fun preloadDiscoverThumbnails() {
        val city = uiState.activeTrip.city
        val places = uiState.discoverPlaces.filter { it.thumbnailUrl.isNullOrBlank() }
        places.forEach { place ->
            viewModelScope.launch {
                val media = mediaService.fetchPlaceMedia(place.name, city)
                val thumb = media.imageUrls.firstOrNull()
                if (!thumb.isNullOrBlank()) {
                    uiState = uiState.copy(
                        discoverPlaces = uiState.discoverPlaces.map { item ->
                            if (item.id == place.id) item.copy(thumbnailUrl = thumb) else item
                        }
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        uiState = uiState.copy(currentTab = tab)
    }

    fun selectDay(dayOfMonth: Int) {
        if (uiState.activeTrip.days.any { it.dayOfMonth == dayOfMonth }) {
            uiState = uiState.copy(selectedDayOfMonth = dayOfMonth)
        }
    }

    fun updateGeminiApiKey(key: String) {
        val cleaned = key.trim()
        prefs.edit().putString("gemini_api_key", cleaned).apply()
        uiState = uiState.copy(geminiApiKey = cleaned, geminiTestStatus = null)
    }

    fun testGeminiConnection() {
        val key = uiState.geminiApiKey.trim()
        if (key.isEmpty()) {
            uiState = uiState.copy(geminiTestStatus = "Önce Gemini API anahtarını gir.")
            return
        }
        uiState = uiState.copy(isTestingGemini = true, geminiTestStatus = "Bağlantı test ediliyor...")
        viewModelScope.launch {
            val result = geminiService.testConnection(key)
            result.onSuccess { modelName ->
                uiState = uiState.copy(
                    isTestingGemini = false,
                    geminiTestStatus = "✓ Bağlantı başarılı ($modelName)"
                )
            }.onFailure { err ->
                uiState = uiState.copy(
                    isTestingGemini = false,
                    geminiTestStatus = "Hata: ${err.message ?: "Bağlantı kurulamadı"}"
                )
            }
        }
    }

    fun updateAiPrompt(text: String) {
        uiState = uiState.copy(aiPromptText = text)
    }

    fun generateAiPlan() {
        val activeCats = uiState.selectedCategories
        if (activeCats.isEmpty()) {
            uiState = uiState.copy(
                aiStatusMessage = "Plan oluşturmak için en az bir kategori seçmelisin."
            )
            return
        }

        val day = uiState.selectedDayOfMonth
        val dayLabel = uiState.selectedTripDay.fullDateTitle
        val trip = uiState.activeTrip
        val key = uiState.geminiApiKey.trim()

        if (key.isNotEmpty()) {
            uiState = uiState.copy(isAiPlanning = true, aiStatusMessage = "Gemini rota hazırlıyor...")
            viewModelScope.launch {
                val result = geminiService.generateDailyItinerary(
                    apiKey = key,
                    city = trip.city,
                    country = trip.country,
                    dayOfMonth = day,
                    dayLabel = dayLabel,
                    userPrompt = uiState.aiPromptText,
                    categories = activeCats,
                    dailyStepGoal = uiState.dailyStepGoal
                )
                result.onSuccess { generatedStops ->
                    val otherStops = uiState.stops.filter { it.dayOfMonth != day }
                    val preserved = uiState.stops.filter {
                        it.dayOfMonth == day && (it.isAccommodationPrompt || it.transportEntryId != null)
                    }
                    uiState = uiState.copy(
                        isAiPlanning = false,
                        stops = otherStops + preserved + generatedStops,
                        aiStatusMessage = "Gemini ile $dayLabel için ${generatedStops.size} duraklı rota oluşturuldu."
                    )
                }.onFailure { err ->
                    applyOfflineAiPlan(
                        fallbackReason = "Gemini bağlantısı alınamadı (${err.message ?: "hata"}); yerel önerilerle planlandı."
                    )
                }
            }
        } else {
            applyOfflineAiPlan(
                fallbackReason = "Gemini API anahtarı girilmediği için yerel önerilerle planlandı (Ben sekmesinden anahtar ekleyebilirsin)."
            )
        }
    }

    private fun applyOfflineAiPlan(fallbackReason: String) {
        val activeCats = uiState.selectedCategories
        val matchingPlaces = uiState.discoverPlaces.filter { it.category in activeCats }
        val day = uiState.selectedDayOfMonth
        val baseStops = uiState.stops.filter { it.dayOfMonth != day }
        val preserved = uiState.stops.filter {
            it.dayOfMonth == day && (it.isAccommodationPrompt || it.transportEntryId != null)
        }
        val newDayStops = preserved.toMutableList()

        val times = listOf("09:30", "12:00", "14:45", "17:15")
        val maxStops = if (uiState.dailyStepGoal < 12000) 2 else if (uiState.dailyStepGoal < 18000) 3 else 4
        matchingPlaces.take(maxStops).forEachIndexed { idx, place ->
            newDayStops.add(
                ItineraryStop(
                    id = "ai_${day}_${place.id}",
                    dayOfMonth = day,
                    time = times.getOrElse(idx) { "18:00" },
                    title = place.name,
                    subtitle = "${place.description} · ${place.address}",
                    category = place.category,
                    city = uiState.activeTrip.city,
                    lat = place.lat,
                    lng = place.lng
                )
            )
        }

        uiState = uiState.copy(
            isAiPlanning = false,
            stops = baseStops + newDayStops,
            aiStatusMessage = fallbackReason
        )
    }

    fun refreshDiscoverPlacesWithGemini() {
        val activeCats = uiState.selectedCategories
        if (activeCats.isEmpty()) {
            uiState = uiState.copy(geminiPlacesStatus = "Öneri almak için en az bir kategori seçmelisin.")
            return
        }
        val key = uiState.geminiApiKey.trim()
        if (key.isEmpty()) {
            uiState = uiState.copy(
                geminiPlacesStatus = "Canlı Gemini önerileri için Ben sekmesinden Gemini API anahtarını ekle."
            )
            return
        }

        val trip = uiState.activeTrip
        uiState = uiState.copy(
            isLoadingGeminiPlaces = true,
            geminiPlacesStatus = "Gemini ${trip.city} için gezilecek yerleri getiriyor..."
        )
        viewModelScope.launch {
            val result = geminiService.fetchDiscoverPlaces(
                apiKey = key,
                city = trip.city,
                country = trip.country,
                categories = activeCats
            )
            result.onSuccess { places ->
                uiState = uiState.copy(
                    isLoadingGeminiPlaces = false,
                    discoverPlaces = places,
                    geminiPlacesStatus = "Gemini tarafından ${trip.city} için ${places.size} canlı yer önerisi getirildi."
                )
                preloadDiscoverThumbnails()
            }.onFailure { err ->
                uiState = uiState.copy(
                    isLoadingGeminiPlaces = false,
                    geminiPlacesStatus = "Canlı Gemini sonuçları alınamadı (${err.message ?: "hata"}); mevcut yerler gösteriliyor."
                )
            }
        }
    }

    fun openStopDetail(stop: ItineraryStop) {
        openPlaceDetail(
            title = stop.title,
            subtitle = stop.subtitle,
            address = stop.city,
            category = stop.category,
            lat = stop.lat,
            lng = stop.lng,
            initialThumb = null
        )
    }

    fun openDiscoverPlaceDetail(place: DiscoverPlace) {
        openPlaceDetail(
            title = place.name,
            subtitle = place.description,
            address = place.address,
            category = place.category,
            lat = place.lat,
            lng = place.lng,
            initialThumb = place.thumbnailUrl
        )
    }

    private fun openPlaceDetail(
        title: String,
        subtitle: String,
        address: String,
        category: PlaceCategory,
        lat: Double,
        lng: Double,
        initialThumb: String?
    ) {
        val trip = uiState.activeTrip
        val initial = PlaceDetailUiState(
            title = title,
            subtitle = subtitle,
            address = address,
            category = category,
            city = trip.city,
            lat = lat,
            lng = lng,
            isInSelectedDayPlan = uiState.isPlaceInSelectedDay(title),
            isLoading = true,
            imageUrls = listOfNotNull(initialThumb),
            richDescription = subtitle
        )
        uiState = uiState.copy(selectedPlaceDetail = initial)

        viewModelScope.launch {
            val mediaDeferred = async { mediaService.fetchPlaceMedia(title, trip.city) }
            val geminiDeferred = async {
                val key = uiState.geminiApiKey.trim()
                if (key.isNotEmpty()) {
                    geminiService.fetchPlaceGuideDescription(key, title, trip.city, trip.country).getOrNull()
                } else null
            }

            val media = mediaDeferred.await()
            val geminiDesc = geminiDeferred.await()
            val finalDescription = geminiDesc?.takeIf { it.isNotBlank() }
                ?: media.wikiSummary?.takeIf { it.isNotBlank() }
                ?: subtitle
            val mergedImages = (listOfNotNull(initialThumb) + media.imageUrls).distinct()

            val current = uiState.selectedPlaceDetail
            if (current != null && current.title == title) {
                uiState = uiState.copy(
                    selectedPlaceDetail = current.copy(
                        isLoading = false,
                        imageUrls = mergedImages,
                        richDescription = finalDescription
                    )
                )
            }
        }
    }

    fun dismissPlaceDetail() {
        uiState = uiState.copy(selectedPlaceDetail = null)
    }

    fun toggleSelectedDetailInPlan() {
        val detail = uiState.selectedPlaceDetail ?: return
        val day = uiState.selectedDayOfMonth
        val existing = uiState.stops.firstOrNull {
            it.dayOfMonth == day && it.title.equals(detail.title, ignoreCase = true)
        }
        if (existing != null) {
            removeStopFromDay(existing.id)
            uiState = uiState.copy(
                selectedPlaceDetail = detail.copy(isInSelectedDayPlan = false)
            )
        } else {
            val place = DiscoverPlace(
                id = "detail_${System.currentTimeMillis()}",
                name = detail.title,
                description = detail.subtitle,
                address = detail.address,
                category = detail.category,
                lat = detail.lat,
                lng = detail.lng
            )
            addPlaceToSelectedDay(place)
            uiState = uiState.copy(
                selectedPlaceDetail = detail.copy(isInSelectedDayPlan = true)
            )
        }
    }

    fun toggleCategory(category: PlaceCategory) {
        val updated = uiState.selectedCategories.toMutableSet()
        if (category in updated) updated.remove(category) else updated.add(category)
        uiState = uiState.copy(
            selectedCategories = updated,
            aiStatusMessage = null
        )
    }

    fun updateDailyStepGoal(rawValue: String) {
        val parsed = rawValue.filter { it.isDigit() }.toIntOrNull() ?: return
        uiState = uiState.copy(dailyStepGoal = parsed.coerceIn(1000, 60000))
    }

    fun optimizeWalkingOrder() {
        val day = uiState.selectedDayOfMonth
        val dayStops = uiState.stopsForSelectedDay
        val fixedStops = dayStops.filter { it.isAccommodationPrompt || it.transportEntryId != null }
        val walkable = dayStops.filterNot { it.isAccommodationPrompt || it.transportEntryId != null }

        if (walkable.size <= 1) {
            uiState = uiState.copy(
                walkingOptimizeMessage = "Bu gün için sıralama zaten en kısa yürüyüş düzeninde."
            )
            return
        }

        val start = walkable.first()
        val remaining = walkable.drop(1).toMutableList()
        val ordered = mutableListOf(start)
        var current = start
        var totalMeters = 0.0

        while (remaining.isNotEmpty()) {
            val next = remaining.minBy { haversineMeters(current.lat, current.lng, it.lat, it.lng) }
            totalMeters += haversineMeters(current.lat, current.lng, next.lat, next.lng)
            ordered.add(next)
            remaining.remove(next)
            current = next
        }

        val times = walkable.map { it.time }
        val reTimed = ordered.mapIndexed { idx, stop ->
            stop.copy(time = times.getOrElse(idx) { stop.time })
        }
        val otherStops = uiState.stops.filter { it.dayOfMonth != day }
        val estSteps = (totalMeters / 0.7).roundToInt()
        val km = String.format("%.1f", totalMeters / 1000.0)

        uiState = uiState.copy(
            stops = otherStops + fixedStops + reTimed,
            walkingOptimizeMessage = "Duraklar en az yürüyüşe göre sıralandı (~$km km · yaklaşık $estSteps adım)."
        )
    }

    fun toggleDiscoverPlaceInSelectedDay(place: DiscoverPlace) {
        val day = uiState.selectedDayOfMonth
        val existing = uiState.stops.firstOrNull {
            it.dayOfMonth == day && it.title.equals(place.name, ignoreCase = true)
        }
        if (existing != null) {
            removeStopFromDay(existing.id)
        } else {
            addPlaceToSelectedDay(place)
        }
    }

    fun addPlaceToSelectedDay(place: DiscoverPlace) {
        val day = uiState.selectedDayOfMonth
        val dayStops = uiState.stops.filter { it.dayOfMonth == day }
        if (dayStops.any { it.title.equals(place.name, ignoreCase = true) }) {
            uiState = uiState.copy(snackbarMessage = "${place.name} zaten bu günün planında.")
            return
        }
        val nextHour = (9 + dayStops.size * 2).coerceAtMost(21)
        val newStop = ItineraryStop(
            id = "added_${day}_${place.id}_${System.currentTimeMillis()}",
            dayOfMonth = day,
            time = String.format("%02d:30", nextHour),
            title = place.name,
            subtitle = "${place.description} · ${place.address}",
            category = place.category,
            city = uiState.activeTrip.city,
            lat = place.lat,
            lng = place.lng
        )
        uiState = uiState.copy(
            stops = uiState.stops + newStop,
            snackbarMessage = "${place.name}, ${uiState.selectedTripDay.fullDateTitle} planına eklendi."
        )
    }

    fun removeStopFromDay(stopId: String) {
        val target = uiState.stops.firstOrNull { it.id == stopId } ?: return
        uiState = uiState.copy(
            stops = uiState.stops.filterNot { it.id == stopId },
            snackbarMessage = "${target.title} günün planından çıkarıldı."
        )
    }

    fun addCustomPlace(name: String, description: String, address: String, category: PlaceCategory) {
        if (name.isBlank()) return
        val newPlace = DiscoverPlace(
            id = "custom_${System.currentTimeMillis()}",
            name = name.trim(),
            description = description.trim().ifEmpty { "Kullanıcı tarafından eklenen durak" },
            address = address.trim().ifEmpty { uiState.activeTrip.city },
            category = category,
            lat = 38.715 + (uiState.discoverPlaces.size % 5) * 0.004,
            lng = -9.142 + (uiState.discoverPlaces.size % 4) * 0.005
        )
        uiState = uiState.copy(
            discoverPlaces = listOf(newPlace) + uiState.discoverPlaces,
            selectedCategories = uiState.selectedCategories + category,
            snackbarMessage = "${newPlace.name} haritaya kaydedildi."
        )
        preloadDiscoverThumbnails()
    }

    fun selectDocumentType(type: DocumentType) {
        uiState = uiState.copy(selectedDocumentType = type)
    }

    fun openAccommodationDocuments() {
        uiState = uiState.copy(
            selectedDocumentType = DocumentType.KONAKLAMA,
            currentTab = AppTab.BELGELER
        )
    }

    fun addTransportEntry(
        mode: TransportMode,
        routeTitle: String,
        dayOfMonth: Int,
        departureTime: String,
        arrivalTime: String,
        notes: String,
        reminderEnabled: Boolean,
        reminderLead: ReminderLeadOption
    ): TransportEntry? {
        if (routeTitle.isBlank() || departureTime.isBlank()) return null

        val entry = TransportEntry(
            id = "transport_${System.currentTimeMillis()}",
            mode = mode,
            routeTitle = routeTitle.trim(),
            dayOfMonth = dayOfMonth,
            departureTime = departureTime.trim(),
            arrivalTime = arrivalTime.trim(),
            notes = notes.trim(),
            reminderEnabled = reminderEnabled,
            reminderLead = reminderLead
        )

        val subtitleParts = buildList {
            add(mode.label)
            if (entry.arrivalTime.isNotBlank()) add("Varış ${entry.arrivalTime}")
            if (entry.notes.isNotBlank()) add(entry.notes)
            if (entry.reminderEnabled) add("Hatırlatıcı: ${entry.reminderLead.label}")
        }

        val syncedStop = ItineraryStop(
            id = "stop_${entry.id}",
            dayOfMonth = entry.dayOfMonth,
            time = entry.departureTime,
            title = entry.routeTitle,
            subtitle = subtitleParts.joinToString(" · "),
            category = PlaceCategory.ULASIM,
            city = uiState.activeTrip.city,
            lat = 38.7742,
            lng = -9.1342,
            hasReminder = entry.reminderEnabled,
            transportEntryId = entry.id
        )

        uiState = uiState.copy(
            transportEntries = listOf(entry) + uiState.transportEntries,
            stops = uiState.stops + syncedStop,
            snackbarMessage = if (entry.reminderEnabled) {
                "${entry.routeTitle} takvime eklendi ve hatırlatıcı kuruldu."
            } else {
                "${entry.routeTitle} takvime eklendi."
            }
        )
        return entry
    }

    fun removeTransportEntry(entryId: String) {
        uiState = uiState.copy(
            transportEntries = uiState.transportEntries.filterNot { it.id == entryId },
            stops = uiState.stops.filterNot { it.transportEntryId == entryId },
            snackbarMessage = "Ulaşım kaydı ve takvim durağı kaldırıldı."
        )
    }

    fun addDocument(title: String, uriString: String, linkedPlaceName: String?) {
        val doc = TravelDocument(
            id = "doc_${System.currentTimeMillis()}",
            title = title.ifBlank { "${uiState.selectedDocumentType.label} Belgesi" },
            type = uiState.selectedDocumentType,
            uriString = uriString,
            linkedPlaceName = linkedPlaceName?.takeIf { it.isNotBlank() }
        )

        var updatedTrips = uiState.trips
        var updatedStops = uiState.stops
        if (doc.type == DocumentType.KONAKLAMA && !doc.linkedPlaceName.isNullOrBlank()) {
            updatedTrips = uiState.trips.map { trip ->
                if (trip.id == uiState.activeTripId) trip.copy(accommodationName = doc.linkedPlaceName) else trip
            }
            updatedStops = uiState.stops.map { stop ->
                if (stop.isAccommodationPrompt) {
                    stop.copy(
                        title = doc.linkedPlaceName,
                        subtitle = "Bağlı konaklama noktası · Günlük rotanın başlangıç ve bitiş adresi.",
                        isAccommodationPrompt = false
                    )
                } else stop
            }
        }

        uiState = uiState.copy(
            documents = listOf(doc) + uiState.documents,
            trips = updatedTrips,
            stops = updatedStops,
            snackbarMessage = "${doc.title} cihazına kaydedildi."
        )
    }

    fun removeDocument(documentId: String) {
        uiState = uiState.copy(
            documents = uiState.documents.filterNot { it.id == documentId }
        )
    }

    fun addTrip(city: String, country: String, dateRange: String) {
        if (city.isBlank()) return
        val newTrip = Trip(
            id = "trip_${System.currentTimeMillis()}",
            city = city.trim(),
            country = country.trim().ifEmpty { "Seyahat" },
            dateRangeLabel = dateRange.trim().ifEmpty { "1 – 4 Haziran 2027" },
            monthTitle = "Haziran 2027",
            year = 2027,
            totalStopsCount = 12,
            days = listOf(
                TripDay(1, "SAL", "1 HAZİRAN SALI", 1),
                TripDay(2, "ÇAR", "2 HAZİRAN ÇARŞAMBA", 2),
                TripDay(3, "PER", "3 HAZİRAN PERŞEMBE", 3),
                TripDay(4, "CUM", "4 HAZİRAN CUMA", 4)
            )
        )
        uiState = uiState.copy(
            trips = uiState.trips + newTrip,
            activeTripId = newTrip.id,
            selectedDayOfMonth = newTrip.days.first().dayOfMonth,
            snackbarMessage = "${newTrip.city} gezisi eklendi."
        )
    }

    fun selectTrip(tripId: String) {
        val trip = uiState.trips.firstOrNull { it.id == tripId } ?: return
        uiState = uiState.copy(
            activeTripId = trip.id,
            selectedDayOfMonth = trip.days.first().dayOfMonth
        )
    }

    fun deleteTrip(tripId: String) {
        if (uiState.trips.size <= 1) {
            uiState = uiState.copy(snackbarMessage = "En az bir aktif seyahat kalmalıdır.")
            return
        }
        val remaining = uiState.trips.filterNot { it.id == tripId }
        val nextActive = if (uiState.activeTripId == tripId) remaining.first() else uiState.activeTrip
        uiState = uiState.copy(
            trips = remaining,
            activeTripId = nextActive.id,
            selectedDayOfMonth = nextActive.days.first().dayOfMonth
        )
    }

    fun consumeSnackbar() {
        uiState = uiState.copy(snackbarMessage = null)
    }

    private fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }
}
