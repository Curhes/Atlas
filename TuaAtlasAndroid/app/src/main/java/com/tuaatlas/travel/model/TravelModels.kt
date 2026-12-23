package com.tuaatlas.travel.model

import androidx.compose.ui.graphics.Color
import com.tuaatlas.travel.ui.theme.CatCity
import com.tuaatlas.travel.ui.theme.CatFood
import com.tuaatlas.travel.ui.theme.CatFun
import com.tuaatlas.travel.ui.theme.CatMuseum
import com.tuaatlas.travel.ui.theme.CatNature
import com.tuaatlas.travel.ui.theme.CatShopping
import com.tuaatlas.travel.ui.theme.CatStay
import com.tuaatlas.travel.ui.theme.CatTransport

enum class PlaceCategory(val label: String, val accentColor: Color) {
    MUZE("Müze", CatMuseum),
    ALISVERIS("Alışveriş", CatShopping),
    YEMEK("Yemek", CatFood),
    DOGA("Doğa", CatNature),
    EGLENCE("Eğlence", CatFun),
    SEHIR("Şehir", CatCity),
    KONAKLAMA("Konaklama", CatStay),
    ULASIM("Ulaşım", CatTransport);

    companion object {
        val selectableInterests = listOf(MUZE, ALISVERIS, YEMEK, DOGA, EGLENCE, SEHIR)

        fun fromRawName(raw: String): PlaceCategory {
            val normalized = raw.trim().lowercase()
            return when {
                "müze" in normalized || "muze" in normalized || "museum" in normalized -> MUZE
                "alışveriş" in normalized || "alisveris" in normalized || "shop" in normalized -> ALISVERIS
                "yemek" in normalized || "food" in normalized || "restoran" in normalized -> YEMEK
                "doğa" in normalized || "doga" in normalized || "park" in normalized || "nature" in normalized -> DOGA
                "eğlence" in normalized || "eglence" in normalized || "fun" in normalized -> EGLENCE
                else -> SEHIR
            }
        }
    }
}

enum class DocumentType(val label: String) {
    BILET("Bilet"),
    ULASIM("Ulaşım"),
    KONAKLAMA("Konaklama"),
    PASAPORT("Pasaport"),
    SEYAHAT_SIGORTASI("Seyahat sigortası"),
    DIGER("Diğer")
}

enum class TransportMode(val label: String) {
    UCAK("Uçak"),
    TREN("Tren"),
    OTOBUS("Otobüs"),
    FERIBOT("Feribot"),
    TRANSFER("Transfer")
}

enum class ReminderLeadOption(val label: String, val minutesBefore: Int) {
    MIN_30("30 dk önce", 30),
    HOUR_1("1 saat önce", 60),
    HOUR_2("2 saat önce", 120),
    HOUR_3("3 saat önce", 180),
    DAY_1("1 gün önce", 1440)
}

data class TransportEntry(
    val id: String,
    val mode: TransportMode,
    val routeTitle: String,
    val dayOfMonth: Int,
    val departureTime: String,
    val arrivalTime: String,
    val notes: String,
    val reminderEnabled: Boolean,
    val reminderLead: ReminderLeadOption
)

data class TripDay(
    val dayOfMonth: Int,
    val shortWeekday: String,
    val fullDateTitle: String,
    val dayIndex: Int
)

data class ItineraryStop(
    val id: String,
    val dayOfMonth: Int,
    val time: String,
    val title: String,
    val subtitle: String,
    val category: PlaceCategory,
    val city: String,
    val lat: Double,
    val lng: Double,
    val isAccommodationPrompt: Boolean = false,
    val hasReminder: Boolean = false,
    val transportEntryId: String? = null
)

data class DiscoverPlace(
    val id: String,
    val name: String,
    val description: String,
    val address: String,
    val category: PlaceCategory,
    val lat: Double,
    val lng: Double,
    val isSaved: Boolean = true,
    val isFromGemini: Boolean = false,
    val thumbnailUrl: String? = null
)

data class TravelDocument(
    val id: String,
    val title: String,
    val type: DocumentType,
    val uriString: String,
    val linkedPlaceName: String? = null
)

data class Trip(
    val id: String,
    val city: String,
    val country: String,
    val dateRangeLabel: String,
    val monthTitle: String,
    val year: Int,
    val totalStopsCount: Int,
    val days: List<TripDay>,
    val accommodationName: String? = null
)
