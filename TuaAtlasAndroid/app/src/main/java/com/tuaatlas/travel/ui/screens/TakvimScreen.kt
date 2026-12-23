package com.tuaatlas.travel.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuaatlas.travel.model.ItineraryStop
import com.tuaatlas.travel.ui.components.CategoryDot
import com.tuaatlas.travel.ui.components.LimePrimaryButton
import com.tuaatlas.travel.ui.theme.CardBorder
import com.tuaatlas.travel.ui.theme.CardSurface
import com.tuaatlas.travel.ui.theme.CatMuseum
import com.tuaatlas.travel.ui.theme.CreamBackground
import com.tuaatlas.travel.ui.theme.ForestGreen
import com.tuaatlas.travel.ui.theme.SageCheck
import com.tuaatlas.travel.ui.theme.SageHighlight
import com.tuaatlas.travel.ui.theme.SoftPillSurface
import com.tuaatlas.travel.ui.theme.TextPrimary
import com.tuaatlas.travel.ui.theme.TextSecondary
import com.tuaatlas.travel.ui.theme.TextTertiary
import com.tuaatlas.travel.util.GoogleMapsExporter
import com.tuaatlas.travel.viewmodel.TravelUiState

@Composable
fun TakvimScreen(
    uiState: TravelUiState,
    onSelectDay: (Int) -> Unit,
    onOpenAccommodation: () -> Unit,
    onOpenStopDetail: (ItineraryStop) -> Unit,
    onRemoveStop: (String) -> Unit,
    onAddTrip: (city: String, country: String, dateRange: String) -> Unit
) {
    val context = LocalContext.current
    val trip = uiState.activeTrip
    val tripDayNumbers = trip.days.map { it.dayOfMonth }.toSet()
    val selectedDay = uiState.selectedTripDay
    val stops = uiState.stopsForSelectedDay
    var showNewTripDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = trip.monthTitle,
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    val weekdays = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekdays.forEach { wd ->
                            Text(
                                text = wd,
                                style = MaterialTheme.typography.labelSmall.copy(color = TextTertiary),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val cells = List(5) { null } + (1..31).toList()
                    val rows = cells.chunked(7)
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 0 until 7) {
                                val dayNum = week.getOrNull(i)
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (dayNum != null) {
                                        val isSelected = dayNum == uiState.selectedDayOfMonth
                                        val isTripDay = dayNum in tripDayNumbers
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable(enabled = isTripDay) { onSelectDay(dayNum) }
                                                .padding(vertical = 2.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isSelected -> ForestGreen
                                                            isTripDay -> SageHighlight
                                                            else -> Color.Transparent
                                                        }
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        color = if (isSelected) Color.White else TextPrimary,
                                                        fontWeight = if (isSelected || isTripDay) FontWeight.SemiBold else FontWeight.Normal
                                                    )
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isSelected -> ForestGreen
                                                            isTripDay -> CatMuseum.copy(alpha = 0.75f)
                                                            else -> Color.Transparent
                                                        }
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = CardBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CategoryDot(color = SageCheck, sizeDp = 8)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${trip.city} · ${trip.dateRangeLabel}",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                        Text(
                            text = "+ Gezi ekle",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = SageCheck,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showNewTripDialog = true }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(22.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = selectedDay.fullDateTitle,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            letterSpacing = 1.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "O gün için planın",
                        style = MaterialTheme.typography.headlineSmall.copy(color = TextPrimary)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SoftPillSurface,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text(
                        text = "${selectedDay.dayIndex} / ${trip.days.size} GÜN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            LimePrimaryButton(
                text = trip.accommodationName?.let { "Konaklama: $it" }
                    ?: "Konaklama ekle, günlük rotanı aç",
                leadingIcon = Icons.Outlined.Map,
                trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
                onClick = onOpenAccommodation
            )
            Spacer(modifier = Modifier.height(10.dp))
            val routeCount = stops.count { !it.isAccommodationPrompt }
            OutlinedButton(
                onClick = { GoogleMapsExporter.openDailyWalkingRoute(context, stops) },
                enabled = routeCount > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Icon(
                    imageVector = Icons.Outlined.NearMe,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Tüm rotayı Google Maps'te aç ($routeCount durak)",
                    color = ForestGreen,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        itemsIndexed(stops, key = { _, item -> item.id }) { index, stop ->
            TimelineStopRow(
                stop = stop,
                showBottomLine = index < stops.lastIndex,
                onCardClick = {
                    if (stop.isAccommodationPrompt) onOpenAccommodation() else onOpenStopDetail(stop)
                },
                onRemoveClick = { onRemoveStop(stop.id) },
                onNavigateClick = { GoogleMapsExporter.openSingleStop(context, stop) }
            )
        }
    }

    if (showNewTripDialog) {
        NewTripDialog(
            onDismiss = { showNewTripDialog = false },
            onConfirm = { city, country, dates ->
                onAddTrip(city, country, dates)
                showNewTripDialog = false
            }
        )
    }
}

@Composable
private fun TimelineStopRow(
    stop: ItineraryStop,
    showBottomLine: Boolean,
    onCardClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onNavigateClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = stop.time,
            style = MaterialTheme.typography.bodySmall.copy(
                color = TextSecondary,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier
                .width(46.dp)
                .padding(top = 18.dp)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(20.dp)
        ) {
            Spacer(modifier = Modifier.height(21.dp))
            CategoryDot(color = stop.category.accentColor, sizeDp = 8)
            if (showBottomLine) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(92.dp)
                        .background(CardBorder)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(22.dp))
                .clickable(onClick = onCardClick),
            shape = RoundedCornerShape(22.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, CardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stop.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextPrimary,
                                fontSize = 16.sp
                            ),
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (stop.hasReminder) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = "Hatırlatıcı aktif",
                                tint = SageCheck,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stop.subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CategoryDot(color = stop.category.accentColor, sizeDp = 7)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${stop.category.label}  ·  ${stop.city}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!stop.isAccommodationPrompt) {
                        Surface(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onNavigateClick),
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
                        Surface(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onRemoveClick),
                            shape = CircleShape,
                            color = SoftPillSurface,
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Plandan çıkar",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewTripDialog(
    onDismiss: () -> Unit,
    onConfirm: (city: String, country: String, dateRange: String) -> Unit
) {
    var city by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var dates by remember { mutableStateOf("1 – 4 Haziran 2027") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni gezi ekle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text("Şehir (örn. Roma)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Ülke (örn. İtalya)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = dates,
                    onValueChange = { dates = it },
                    label = { Text("Tarih aralığı") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(city, country, dates) }) {
                Text("Ekle", color = ForestGreen, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Vazgeç")
            }
        }
    )
}
