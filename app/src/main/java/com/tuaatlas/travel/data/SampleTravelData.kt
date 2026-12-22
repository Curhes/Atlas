package com.tuaatlas.travel.data

import com.tuaatlas.travel.model.DiscoverPlace
import com.tuaatlas.travel.model.ItineraryStop
import com.tuaatlas.travel.model.PlaceCategory
import com.tuaatlas.travel.model.Trip
import com.tuaatlas.travel.model.TripDay

object SampleTravelData {

    val lisbonDays = listOf(
        TripDay(14, "CUM", "14 MAYIS CUMA", 1),
        TripDay(15, "CMT", "15 MAYIS CUMARTESİ", 2),
        TripDay(16, "PAZ", "16 MAYIS PAZAR", 3),
        TripDay(17, "PZT", "17 MAYIS PAZARTESİ", 4)
    )

    val defaultTrip = Trip(
        id = "trip_lisbon_2027",
        city = "Lizbon",
        country = "Portekiz",
        dateRangeLabel = "14 – 17 Mayıs 2027",
        monthTitle = "Mayıs 2027",
        year = 2027,
        totalStopsCount = 56,
        days = lisbonDays
    )

    val initialStops = listOf(
        // 14 Mayıs Cuma
        ItineraryStop(
            id = "stop_stay_14",
            dayOfMonth = 14,
            time = "08:30",
            title = "Konaklama noktasından güne başla",
            subtitle = "Belgeler bölümünden otel veya Airbnb konumunu haritaya ekle; başlangıç noktan burası olsun.",
            category = PlaceCategory.KONAKLAMA,
            city = "Lizbon",
            lat = 38.7139,
            lng = -9.1394,
            isAccommodationPrompt = true
        ),
        ItineraryStop(
            id = "stop_rua_augusta",
            dayOfMonth = 14,
            time = "09:30",
            title = "Rua Augusta Takı",
            subtitle = "Rua Augusta Takı · turistik nokta. Şehrin simgelerini ve çevresini keşfet.",
            category = PlaceCategory.SEHIR,
            city = "Lizbon",
            lat = 38.7084,
            lng = -9.1368
        ),
        ItineraryStop(
            id = "stop_sao_jorge",
            dayOfMonth = 14,
            time = "12:00",
            title = "São Jorge Kalesi",
            subtitle = "São Jorge Kalesi · turistik nokta. Sergiler, sanat veya yerel tarih için kısa bir mola.",
            category = PlaceCategory.MUZE,
            city = "Lizbon",
            lat = 38.7139,
            lng = -9.1335
        ),
        ItineraryStop(
            id = "stop_alfama_walk",
            dayOfMonth = 14,
            time = "15:00",
            title = "Miradouro de Santa Luzia",
            subtitle = "Tejo Nehri ve Alfama çatıları üzerinde sakin manzara terası.",
            category = PlaceCategory.DOGA,
            city = "Lizbon",
            lat = 38.7117,
            lng = -9.1304
        ),
        // 15 Mayıs Cumartesi
        ItineraryStop(
            id = "stop_jeronimos",
            dayOfMonth = 15,
            time = "09:30",
            title = "Jerónimos Manastırı",
            subtitle = "Manuelin mimarisinin en görkemli örneği ve Belém tarihî bölgesi.",
            category = PlaceCategory.MUZE,
            city = "Lizbon",
            lat = 38.6979,
            lng = -9.2067
        ),
        ItineraryStop(
            id = "stop_maat_day",
            dayOfMonth = 15,
            time = "13:00",
            title = "MAAT",
            subtitle = "Çağdaş sanat, mimari ve teknoloji sergileri; nehir kıyısında yürüyüş.",
            category = PlaceCategory.MUZE,
            city = "Lizbon",
            lat = 38.6959,
            lng = -9.1944
        ),
        ItineraryStop(
            id = "stop_lx_factory",
            dayOfMonth = 15,
            time = "16:30",
            title = "LX Factory",
            subtitle = "Bağımsız tasarım mağazaları, kitapçılar ve yerel atölyeler.",
            category = PlaceCategory.ALISVERIS,
            city = "Lizbon",
            lat = 38.7034,
            lng = -9.1788
        ),
        // 16 Mayıs Pazar
        ItineraryStop(
            id = "stop_azulejo",
            dayOfMonth = 16,
            time = "10:00",
            title = "Museu Nacional do Azulejo",
            subtitle = "Portekiz'in yüzyıllara yayılan çini ve seramik mirası.",
            category = PlaceCategory.MUZE,
            city = "Lizbon",
            lat = 38.7248,
            lng = -9.1136
        ),
        ItineraryStop(
            id = "stop_gulbenkian",
            dayOfMonth = 16,
            time = "13:30",
            title = "Museu Calouste Gulbenkian",
            subtitle = "Sanat koleksiyonu ve şehrin en huzurlu botanik bahçesi.",
            category = PlaceCategory.DOGA,
            city = "Lizbon",
            lat = 38.7372,
            lng = -9.1544
        ),
        // 17 Mayıs Pazartesi
        ItineraryStop(
            id = "stop_chiado",
            dayOfMonth = 17,
            time = "10:00",
            title = "Chiado & Carmo Rahibe Manastırı",
            subtitle = "Tarihî sokaklar, açık hava gotik kemerleri ve yerel butikler.",
            category = PlaceCategory.SEHIR,
            city = "Lizbon",
            lat = 38.7121,
            lng = -9.1402
        ),
        ItineraryStop(
            id = "stop_principe_real",
            dayOfMonth = 17,
            time = "14:00",
            title = "Príncipe Real Bahçesi",
            subtitle = "Asırlık sedir ağacı gölgesinde dinlenme ve çevre konsept mağazaları.",
            category = PlaceCategory.ALISVERIS,
            city = "Lizbon",
            lat = 38.7162,
            lng = -9.1489
        )
    )

    val discoverPlaces = listOf(
        DiscoverPlace(
            id = "place_maat",
            name = "MAAT",
            description = "Çağdaş sanat ve mimari sergileri",
            address = "Av. Brasília, Belém",
            category = PlaceCategory.MUZE,
            lat = 38.6959,
            lng = -9.1944
        ),
        DiscoverPlace(
            id = "place_azulejo",
            name = "Museu Nacional do Azulejo",
            description = "Portekiz'in çini ve seramik mirası",
            address = "Rua da Madre de Deus, Lisboa",
            category = PlaceCategory.MUZE,
            lat = 38.7248,
            lng = -9.1136
        ),
        DiscoverPlace(
            id = "place_gulbenkian",
            name = "Museu Calouste Gulbenkian",
            description = "Sanat koleksiyonu ve sakin bahçe",
            address = "Av. de Berna, Lisboa",
            category = PlaceCategory.MUZE,
            lat = 38.7372,
            lng = -9.1544
        ),
        DiscoverPlace(
            id = "place_lx_factory",
            name = "LX Factory",
            description = "Tasarım butikleri ve bağımsız kitapçılar",
            address = "Rua Rodrigues de Faria 103, Alcântara",
            category = PlaceCategory.ALISVERIS,
            lat = 38.7034,
            lng = -9.1788
        ),
        DiscoverPlace(
            id = "place_timeout",
            name = "Time Out Market Lisboa",
            description = "Yerel şeflerin seçkin Portekiz mutfağı",
            address = "Av. 24 de Julho 49, Cais do Sodré",
            category = PlaceCategory.YEMEK,
            lat = 38.7071,
            lng = -9.1459
        ),
        DiscoverPlace(
            id = "place_eduardo_park",
            name = "Parque Eduardo VII",
            description = "Panoramik şehir manzaralı geniş park",
            address = "Alameda Cardeal Cerejeira, Lisboa",
            category = PlaceCategory.DOGA,
            lat = 38.7280,
            lng = -9.1526
        ),
        DiscoverPlace(
            id = "place_fado",
            name = "Clube de Fado",
            description = "Alfama'da akşam canlı Fado dinletisi",
            address = "Rua de São João da Praça 86, Alfama",
            category = PlaceCategory.EGLENCE,
            lat = 38.7103,
            lng = -9.1312
        ),
        DiscoverPlace(
            id = "place_elevador",
            name = "Santa Justa Asansörü",
            description = "Baixa'yı yukarıdan izleyen tarihî demir kule",
            address = "Rua do Ouro, Baixa",
            category = PlaceCategory.SEHIR,
            lat = 38.7121,
            lng = -9.1394
        )
    )
}
