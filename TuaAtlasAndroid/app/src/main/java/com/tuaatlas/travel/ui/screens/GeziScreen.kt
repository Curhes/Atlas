package com.tuaatlas.travel.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuaatlas.travel.model.ItineraryStop
import com.tuaatlas.travel.model.TripDay
import com.tuaatlas.travel.ui.components.CategoryDot
import com.tuaatlas.travel.ui.components.LimePrimaryButton
import com.tuaatlas.travel.ui.theme.CardBorder
import com.tuaatlas.travel.ui.theme.CardSurface
import com.tuaatlas.travel.ui.theme.CreamBackground
import com.tuaatlas.travel.ui.theme.ForestGreen
import com.tuaatlas.travel.ui.theme.LimeAccent
import com.tuaatlas.travel.ui.theme.OnLimeDark
import com.tuaatlas.travel.ui.theme.SageCheck
import com.tuaatlas.travel.ui.theme.SageHighlight
import com.tuaatlas.travel.ui.theme.TextPrimary
import com.tuaatlas.travel.ui.theme.TextSecondary
import com.tuaatlas.travel.ui.theme.TextTertiary
import com.tuaatlas.travel.viewmodel.TravelUiState

@Composable
fun GeziScreen(
    uiState: TravelUiState,
    onSelectDay: (Int) -> Unit,
    onOpenCalendar: () -> Unit,
    onAiPromptChange: (String) -> Unit,
    onPlanWithAi: () -> Unit,
    onOpenStopDetail: (ItineraryStop) -> Unit
) {
    val trip = uiState.activeTrip
    val selectedDay = uiState.selectedTripDay

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 20.dp),
                shape = RoundedCornerShape(bottomEnd = 32.dp, bottomStart = 32.dp),
                color = ForestGreen
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 26.dp)
                ) {
                    Text(
                        text = trip.city,
                        style = MaterialTheme.typography.displaySmall.copy(color = Color.White)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${trip.country}  ·  ${trip.dateRangeLabel}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 15.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.WbSunny,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${trip.days.size} gün",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.9f))
                        )
                        Text(
                            text = "   |   ",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.45f))
                        )
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${uiState.stops.size} durak",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.9f))
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Gün gün, senin ritminde",
                    style = MaterialTheme.typography.headlineSmall.copy(color = TextPrimary)
                )
                Text(
                    text = "Takvimi aç",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = SageCheck,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenCalendar)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                trip.days.forEach { day ->
                    DayPillCard(
                        day = day,
                        selected = day.dayOfMonth == uiState.selectedDayOfMonth,
                        onClick = { onSelectDay(day.dayOfMonth) }
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Surface(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenCalendar),
                    shape = RoundedCornerShape(18.dp),
                    color = LimeAccent
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = "Takvimi aç",
                            tint = OnLimeDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(22.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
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
                                text = if (uiState.hasGeminiKey) "DOĞAL DİLDE ROTA · GEMINI AKTİF" else "DOĞAL DİLDE ROTA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (uiState.hasGeminiKey) SageCheck else TextSecondary,
                                    letterSpacing = 1.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Nasıl bir gezi hayal ediyorsun?",
                                style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = SageCheck,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = uiState.aiPromptText,
                        onValueChange = onAiPromptChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp),
                        placeholder = {
                            Text(
                                text = "Örn. tarihî müzeler, sakin parklar ve iyi yerel yemekler; çok yorucu olmasın.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextTertiary)
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreen,
                            unfocusedBorderColor = CardBorder,
                            focusedContainerColor = CardSurface,
                            unfocusedContainerColor = CardSurface
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "AI, seçtiğin kategorileri, her şehirdeki gün sayısını ve yaklaşık ${uiState.dailyStepGoal} adım hedefini dikkate alır. İstek yalnızca bu düğmeye bastığında gönderilir.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )

                    if (!uiState.aiStatusMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SageHighlight
                        ) {
                            Text(
                                text = uiState.aiStatusMessage,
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
                        text = if (uiState.isAiPlanning) "Gemini planlıyor..." else "AI ile günlerimi planla",
                        trailingIcon = Icons.Outlined.AutoAwesome,
                        enabled = !uiState.isAiPlanning,
                        onClick = onPlanWithAi
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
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
                        text = "Günün akışı",
                        style = MaterialTheme.typography.headlineSmall.copy(color = TextPrimary)
                    )
                }
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenCalendar),
                    shape = CircleShape,
                    color = CardSurface,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Takvime git",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        items(uiState.stopsForSelectedDay, key = { it.id }) { stop ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 5.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        if (stop.isAccommodationPrompt) onOpenCalendar() else onOpenStopDetail(stop)
                    },
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stop.time,
                        style = MaterialTheme.typography.labelMedium.copy(color = TextSecondary),
                        modifier = Modifier.width(48.dp)
                    )
                    CategoryDot(color = stop.category.accentColor)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stop.title,
                            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${stop.category.label} · ${stop.city}",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                    if (stop.hasReminder) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = "Hatırlatıcı aktif",
                            tint = SageCheck,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayPillCard(
    day: TripDay,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (selected) ForestGreen else CardSurface
    val labelColor = if (selected) Color.White.copy(alpha = 0.8f) else TextSecondary
    val numColor = if (selected) Color.White else TextPrimary
    val border = if (selected) null else BorderStroke(1.dp, CardBorder)

    Surface(
        modifier = Modifier
            .width(66.dp)
            .height(88.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        border = border
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = day.shortWeekday,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = labelColor,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = day.dayOfMonth.toString(),
                style = MaterialTheme.typography.headlineSmall.copy(color = numColor)
            )
            if (selected) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(LimeAccent)
                )
            }
        }
    }
}
