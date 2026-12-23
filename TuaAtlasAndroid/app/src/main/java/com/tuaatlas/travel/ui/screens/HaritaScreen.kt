package com.tuaatlas.travel.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.tuaatlas.travel.model.DiscoverPlace
import com.tuaatlas.travel.model.ItineraryStop
import com.tuaatlas.travel.model.PlaceCategory
import com.tuaatlas.travel.ui.components.CategoryDot
import com.tuaatlas.travel.ui.components.CategoryPillChip
import com.tuaatlas.travel.ui.components.LimePrimaryButton
import com.tuaatlas.travel.ui.components.categoryIcon
import com.tuaatlas.travel.ui.theme.CardBorder
import com.tuaatlas.travel.ui.theme.CardSurface
import com.tuaatlas.travel.ui.theme.CreamBackground
import com.tuaatlas.travel.ui.theme.ForestGreen
import com.tuaatlas.travel.ui.theme.LimeAccent
import com.tuaatlas.travel.ui.theme.MapLand
import com.tuaatlas.travel.ui.theme.MapPinCluster
import com.tuaatlas.travel.ui.theme.MapPinPrimary
import com.tuaatlas.travel.ui.theme.MapRoad
import com.tuaatlas.travel.ui.theme.MapWater
import com.tuaatlas.travel.ui.theme.OnLimeDark
import com.tuaatlas.travel.ui.theme.SageCheck
import com.tuaatlas.travel.ui.theme.SageHighlight
import com.tuaatlas.travel.ui.theme.SoftPillSurface
import com.tuaatlas.travel.ui.theme.TextPrimary
import com.tuaatlas.travel.ui.theme.TextSecondary
import com.tuaatlas.travel.ui.theme.TextTertiary
import com.tuaatlas.travel.util.GoogleMapsExporter
import com.tuaatlas.travel.viewmodel.TravelUiState

@Composable
fun HaritaScreen(
    uiState: TravelUiState,
    onOptimizeWalking: () -> Unit,
    onToggleCategory: (PlaceCategory) -> Unit,
    onRefreshPlacesWithGemini: () -> Unit,
    onTogglePlaceInDay: (DiscoverPlace) -> Unit,
    onRemoveStop: (String) -> Unit,
    onOpenDiscoverPlaceDetail: (DiscoverPlace) -> Unit,
    onOpenStopDetail: (ItineraryStop) -> Unit,
    onAddCustomPlace: (name: String, description: String, address: String, category: PlaceCategory) -> Unit
) {
    val context = LocalContext.current
    val trip = uiState.activeTrip
    val filteredPlaces = uiState.filteredDiscoverPlaces
    val plannedStops = uiState.stopsForSelectedDay.filterNot { it.isAccommodationPrompt }
    var showAddPlaceDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Stylized Interactive Map Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MapLand)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val waterPath = Path().apply {
                                moveTo(0f, size.height * 0.78f)
                                cubicTo(
                                    size.width * 0.35f, size.height * 0.68f,
                                    size.width * 0.65f, size.height * 0.90f,
                                    size.width, size.height * 0.76f
                                )
                                lineTo(size.width, size.height)
                                lineTo(0f, size.height)
                                close()
                            }
                            drawPath(waterPath, color = MapWater)

                            drawLine(
                                color = MapRoad,
                                start = Offset(0f, size.height * 0.45f),
                                end = Offset(size.width, size.height * 0.25f),
                                strokeWidth = 10f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = MapRoad,
                                start = Offset(size.width * 0.28f, 0f),
                                end = Offset(size.width * 0.42f, size.height * 0.75f),
                                strokeWidth = 8f,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = MapRoad,
                                start = Offset(size.width * 0.62f, 0f),
                                end = Offset(size.width * 0.78f, size.height * 0.80f),
                                strokeWidth = 6f,
                                cap = StrokeCap.Round
                            )
                            drawPath(
                                path = Path().apply {
                                    moveTo(size.width * 0.20f, size.height * 0.56f)
                                    lineTo(size.width * 0.26f, size.height * 0.42f)
                                    lineTo(size.width * 0.52f, size.height * 0.32f)
                                    lineTo(size.width * 0.74f, size.height * 0.46f)
                                },
                                color = ForestGreen.copy(alpha = 0.45f),
                                style = Stroke(width = 4f, cap = StrokeCap.Round)
                            )
                        }

                        val pinOffsets = listOf(
                            46.dp to 78.dp,
                            96.dp to 48.dp,
                            165.dp to 38.dp,
                            235.dp to 64.dp,
                            140.dp to 96.dp
                        )
                        plannedStops.take(pinOffsets.size).forEachIndexed { idx, stop ->
                            val (xOff, yOff) = pinOffsets[idx]
                            MapPinBadge(
                                number = (idx + 1).toString(),
                                color = if (idx == 0) ForestGreen else if (idx % 2 == 1) MapPinPrimary else MapPinCluster,
                                modifier = Modifier
                                    .offset(x = xOff, y = yOff)
                                    .clickable { onOpenStopDetail(stop) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CategoryDot(color = TextPrimary, sizeDp = 8)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${plannedStops.size} durak · ${uiState.selectedTripDay.dayOfMonth} Mayıs",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    GoogleMapsExporter.openDailyWalkingRoute(
                                        context,
                                        uiState.stopsForSelectedDay
                                    )
                                },
                            shape = RoundedCornerShape(50),
                            color = SageHighlight
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NearMe,
                                    contentDescription = null,
                                    tint = ForestGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Rotayı Maps'te aç",
                                    style = MaterialTheme.typography.labelMedium.copy(color = ForestGreen)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Visible list of selected day's planned stops directly on Harita tab
        if (plannedStops.isNotEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${uiState.selectedTripDay.fullDateTitle} · PLANDAKİ DURAKLAR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = SageCheck,
                                letterSpacing = 0.8.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        plannedStops.forEachIndexed { idx, stop ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onOpenStopDetail(stop) }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier.size(26.dp),
                                    shape = CircleShape,
                                    color = ForestGreen
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${idx + 1}",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stop.title,
                                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${stop.time} · ${stop.category.label}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                    )
                                }
                                Surface(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable { GoogleMapsExporter.openSingleStop(context, stop) },
                                    shape = CircleShape,
                                    color = SageHighlight
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.NearMe,
                                            contentDescription = "Google Maps'te aç",
                                            tint = ForestGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .clickable { onRemoveStop(stop.id) },
                                    shape = CircleShape,
                                    color = SoftPillSurface
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Çıkar",
                                            tint = TextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            if (idx < plannedStops.lastIndex) {
                                HorizontalDivider(color = CardBorder)
                            }
                        }
                    }
                }
            }
        }

        // Daily Walking Goal Optimization Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GÜNLÜK YÜRÜYÜŞ HEDEFİ · ${uiState.dailyStepGoal} ADIM",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextSecondary,
                                    letterSpacing = 0.8.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Duraklarını daha az yürüyüşle sırala",
                                style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.DirectionsWalk,
                            contentDescription = null,
                            tint = SageCheck,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Mesafeler yürüyüş rotalarından tahmin edilir. Yaklaşık 0,7 m/adım; yokuş ve arazi hesaba katılmaz.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )

                    if (!uiState.walkingOptimizeMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SageHighlight
                        ) {
                            Text(
                                text = uiState.walkingOptimizeMessage,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = ForestGreen,
                                    fontWeight = FontWeight.Medium
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    LimePrimaryButton(
                        text = "Durak sırasını en az yürüyüşe göre düzenle",
                        trailingIcon = Icons.Outlined.AutoAwesome,
                        onClick = onOptimizeWalking
                    )
                }
            }
        }

        // Discover Section Header & Category Chips
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Keşfedilecek güzel yerler",
                        style = MaterialTheme.typography.headlineSmall.copy(color = TextPrimary)
                    )
                    Text(
                        text = "Yer ekle",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = SageCheck,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showAddPlaceDialog = true }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LimePrimaryButton(
                    text = if (uiState.isLoadingGeminiPlaces) {
                        "Gemini yerleri getiriyor..."
                    } else {
                        "Gemini ile gezilecek yerleri getir"
                    },
                    trailingIcon = Icons.Outlined.AutoAwesome,
                    enabled = !uiState.isLoadingGeminiPlaces,
                    onClick = onRefreshPlacesWithGemini
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "KATEGORİLER · DOKUNARAK DEĞİŞTİR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextTertiary,
                        letterSpacing = 0.8.sp
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlaceCategory.selectableInterests.forEach { category ->
                        CategoryPillChip(
                            category = category,
                            selected = category in uiState.selectedCategories,
                            onClick = { onToggleCategory(category) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                val activeListText = if (uiState.selectedCategories.isEmpty()) {
                    "Hiçbir kategori seçili değil."
                } else {
                    "Öneriler yalnızca seçtiklerinden: ${uiState.selectedCategories.joinToString(" · ") { it.label }}."
                }
                Text(
                    text = activeListText,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )

                if (!uiState.geminiPlacesStatus.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = uiState.geminiPlacesStatus,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = ForestGreen,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }

        // Grouped Discover Places Card with real thumbnail, Maps button, and +/✓ toggle
        item {
            if (filteredPlaces.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text(
                        text = "Öneri görmek için yukarıdan en az bir kategori seç.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                        modifier = Modifier.padding(20.dp)
                    )
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column {
                        filteredPlaces.forEachIndexed { idx, place ->
                            val isAdded = uiState.isPlaceInSelectedDay(place.name)
                            DiscoverPlaceRow(
                                place = place,
                                isInSelectedDay = isAdded,
                                onCardClick = { onOpenDiscoverPlaceDetail(place) },
                                onOpenInMaps = {
                                    GoogleMapsExporter.openSingleLocation(
                                        context = context,
                                        name = place.name,
                                        city = trip.city,
                                        lat = place.lat,
                                        lng = place.lng
                                    )
                                },
                                onToggleClick = { onTogglePlaceInDay(place) }
                            )
                            if (idx < filteredPlaces.lastIndex) {
                                HorizontalDivider(
                                    color = CardBorder,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddPlaceDialog) {
        AddPlaceDialog(
            onDismiss = { showAddPlaceDialog = false },
            onConfirm = { name, desc, addr ->
                onAddCustomPlace(name, desc, addr, PlaceCategory.SEHIR)
                showAddPlaceDialog = false
            }
        )
    }
}

@Composable
private fun MapPinBadge(
    number: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(34.dp),
        shape = CircleShape,
        color = color,
        border = BorderStroke(2.dp, Color.White),
        shadowElevation = 3.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = number,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun DiscoverPlaceRow(
    place: DiscoverPlace,
    isInSelectedDay: Boolean,
    onCardClick: () -> Unit,
    onOpenInMaps: () -> Unit,
    onToggleClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Real thumbnail photo on the left with category icon fallback
        Surface(
            modifier = Modifier
                .size(66.dp)
                .clip(RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            color = place.category.accentColor.copy(alpha = 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = categoryIcon(place.category),
                    contentDescription = place.category.label,
                    tint = place.category.accentColor,
                    modifier = Modifier.size(24.dp)
                )
                if (!place.thumbnailUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = place.thumbnailUrl,
                        contentDescription = place.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = place.name,
                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = place.description,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = place.address,
                style = MaterialTheme.typography.bodySmall.copy(color = TextTertiary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(5.dp))
            val statusText = if (isInSelectedDay) {
                "BU GÜNÜN PLANINDA ✓ · DETAY İÇİN DOKUN"
            } else {
                val tag = if (place.isFromGemini) "GEMINI ÖNERİSİ" else "KAYITLI"
                "${place.category.label.uppercase()} · $tag · DETAY İÇİN DOKUN"
            }
            Text(
                text = statusText,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isInSelectedDay || place.isFromGemini) SageCheck else TextTertiary,
                    fontSize = 10.sp
                )
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Direct Google Maps button for every place
            Surface(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenInMaps),
                shape = CircleShape,
                color = SageHighlight
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.NearMe,
                        contentDescription = "Google Maps'te aç",
                        tint = ForestGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Add / In-Plan toggle button
            Surface(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleClick),
                shape = CircleShape,
                color = if (isInSelectedDay) ForestGreen else LimeAccent
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isInSelectedDay) Icons.Outlined.Check else Icons.Outlined.Add,
                        contentDescription = if (isInSelectedDay) "Plandan çıkar" else "Güne ekle",
                        tint = if (isInSelectedDay) Color.White else OnLimeDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AddPlaceDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, description: String, address: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var addr by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni yer ekle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Yer adı") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Kısa not") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = addr,
                    onValueChange = { addr = it },
                    label = { Text("Adres veya semt") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, desc, addr) }) {
                Text("Kaydet", color = ForestGreen, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Vazgeç")
            }
        }
    )
}
