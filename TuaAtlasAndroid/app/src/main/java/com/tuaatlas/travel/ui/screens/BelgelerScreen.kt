package com.tuaatlas.travel.ui.screens

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DirectionsTransit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tuaatlas.travel.model.DocumentType
import com.tuaatlas.travel.model.ReminderLeadOption
import com.tuaatlas.travel.model.TransportEntry
import com.tuaatlas.travel.model.TransportMode
import com.tuaatlas.travel.notifications.TransportReminderScheduler
import com.tuaatlas.travel.ui.components.LimePrimaryButton
import com.tuaatlas.travel.ui.theme.CardBorder
import com.tuaatlas.travel.ui.theme.CardSurface
import com.tuaatlas.travel.ui.theme.CreamBackground
import com.tuaatlas.travel.ui.theme.DangerRed
import com.tuaatlas.travel.ui.theme.DashedBorderColor
import com.tuaatlas.travel.ui.theme.ForestGreen
import com.tuaatlas.travel.ui.theme.LimeAccent
import com.tuaatlas.travel.ui.theme.OnLimeDark
import com.tuaatlas.travel.ui.theme.SageCheck
import com.tuaatlas.travel.ui.theme.SageHighlight
import com.tuaatlas.travel.ui.theme.SoftPillSurface
import com.tuaatlas.travel.ui.theme.TextPrimary
import com.tuaatlas.travel.ui.theme.TextSecondary
import com.tuaatlas.travel.ui.theme.TextTertiary
import com.tuaatlas.travel.viewmodel.TravelUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BelgelerScreen(
    uiState: TravelUiState,
    onSelectDocumentType: (DocumentType) -> Unit,
    onAddDocument: (title: String, uriString: String, linkedPlace: String?) -> Unit,
    onRemoveDocument: (String) -> Unit,
    onAddTransportEntry: (
        mode: TransportMode,
        routeTitle: String,
        dayOfMonth: Int,
        departureTime: String,
        arrivalTime: String,
        notes: String,
        reminderEnabled: Boolean,
        reminderLead: ReminderLeadOption
    ) -> TransportEntry?,
    onRemoveTransportEntry: (String) -> Unit
) {
    val context = LocalContext.current
    var pendingUri by remember { mutableStateOf<Uri?>(null) }

    var selectedMode by remember { mutableStateOf(TransportMode.UCAK) }
    var routeTitle by remember { mutableStateOf("") }
    var selectedDay by remember(uiState.selectedDayOfMonth) { mutableIntStateOf(uiState.selectedDayOfMonth) }
    var departureTime by remember { mutableStateOf("08:15") }
    var arrivalTime by remember { mutableStateOf("12:40") }
    var transportNotes by remember { mutableStateOf("") }
    var reminderEnabled by remember { mutableStateOf(true) }
    var reminderLead by remember { mutableStateOf(ReminderLeadOption.HOUR_2) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingUri = uri
        }
    }

    val openPicker = {
        documentPicker.launch(arrayOf("application/pdf", "image/*"))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column {
                Text(
                    text = "PDF veya görsel ekle",
                    style = MaterialTheme.typography.headlineSmall.copy(color = TextPrimary)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Dosyanı seçmeden önce türünü belirle. Ardından havaalanı, otel/Airbnb veya başka bir yeri arayıp haritaya bağlayabilirsin.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )

                Spacer(modifier = Modifier.height(16.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DocumentType.entries.forEach { docType ->
                        val selected = docType == uiState.selectedDocumentType
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectDocumentType(docType) },
                            shape = RoundedCornerShape(50),
                            color = if (selected) LimeAccent else CardSurface,
                            border = if (selected) null else BorderStroke(1.dp, CardBorder)
                        ) {
                            Text(
                                text = docType.label,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (selected) OnLimeDark else TextSecondary,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(CardSurface)
                    .clickable(onClick = openPicker)
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawRoundRect(
                        color = DashedBorderColor,
                        cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                        )
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = SoftPillSurface
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.AttachFile,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PDF veya görsel seç",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                        )
                        Text(
                            text = "Dosya cihazında kalır; içeriği okunmaz",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Seç",
                        tint = TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ULAŞIM SAATİ VE HATIRLATICI",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = SageCheck,
                                    letterSpacing = 0.8.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Ulaşım bilgilerini takvime aktar",
                                style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.DirectionsTransit,
                            contentDescription = null,
                            tint = SageCheck,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TransportMode.entries.forEach { mode ->
                            val selected = mode == selectedMode
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedMode = mode },
                                shape = RoundedCornerShape(50),
                                color = if (selected) LimeAccent else SoftPillSurface
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (selected) OnLimeDark else TextSecondary,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = routeTitle,
                        onValueChange = { routeTitle = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Güzergâh / Başlık") },
                        placeholder = { Text("Örn. Ankara ESB → Lizbon LIS") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Gün:",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                        uiState.activeTrip.days.forEach { day ->
                            val selected = day.dayOfMonth == selectedDay
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedDay = day.dayOfMonth },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) ForestGreen else SoftPillSurface
                            ) {
                                Text(
                                    text = "${day.dayOfMonth} ${day.shortWeekday}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (selected) CardSurface else TextPrimary
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = departureTime,
                            onValueChange = { departureTime = it },
                            modifier = Modifier.weight(1f),
                            label = { Text("Kalkış saati") },
                            placeholder = { Text("08:15") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedTextField(
                            value = arrivalTime,
                            onValueChange = { arrivalTime = it },
                            modifier = Modifier.weight(1f),
                            label = { Text("Varış (opsiyonel)") },
                            placeholder = { Text("12:40") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    OutlinedTextField(
                        value = transportNotes,
                        onValueChange = { transportNotes = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Not (Terminal, peron, PNR)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.NotificationsActive,
                                contentDescription = null,
                                tint = SageCheck,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Cihaz bildirimi ile hatırlat",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                        Switch(
                            checked = reminderEnabled,
                            onCheckedChange = { reminderEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OnLimeDark,
                                checkedTrackColor = LimeAccent
                            )
                        )
                    }

                    if (reminderEnabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ReminderLeadOption.entries.forEach { option ->
                                val selected = option == reminderLead
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { reminderLead = option },
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) ForestGreen else SoftPillSurface
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = if (selected) CardSurface else TextSecondary,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    LimePrimaryButton(
                        text = if (reminderEnabled) "Takvime aktar ve hatırlatıcı kur" else "Ulaşımı takvime aktar",
                        trailingIcon = Icons.Outlined.NotificationsActive,
                        onClick = {
                            if (reminderEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            val saved = onAddTransportEntry(
                                selectedMode,
                                routeTitle,
                                selectedDay,
                                departureTime,
                                arrivalTime,
                                transportNotes,
                                reminderEnabled,
                                reminderLead
                            )
                            if (saved != null) {
                                if (saved.reminderEnabled) {
                                    TransportReminderScheduler.scheduleReminder(
                                        context = context,
                                        entry = saved,
                                        year = uiState.activeTrip.year
                                    )
                                }
                                routeTitle = ""
                                transportNotes = ""
                            }
                        }
                    )
                }
            }
        }

        if (uiState.transportEntries.isNotEmpty()) {
            item {
                Text(
                    text = "Planlanan ulaşımlar",
                    style = MaterialTheme.typography.headlineSmall.copy(color = TextPrimary)
                )
            }
            items(uiState.transportEntries, key = { it.id }) { entry ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = SageHighlight
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.DirectionsTransit,
                                    contentDescription = null,
                                    tint = ForestGreen
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.routeTitle,
                                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                            )
                            Text(
                                text = "${entry.dayOfMonth} Mayıs · ${entry.departureTime}" +
                                    if (entry.arrivalTime.isNotBlank()) " → ${entry.arrivalTime}" else "",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                            if (entry.reminderEnabled) {
                                Text(
                                    text = "Hatırlatıcı aktif · ${entry.reminderLead.label}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = SageCheck)
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable {
                                    TransportReminderScheduler.cancelReminder(context, entry.id)
                                    onRemoveTransportEntry(entry.id)
                                },
                            shape = CircleShape,
                            color = SoftPillSurface
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Sil",
                                    tint = DangerRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Kaydedilen belgeler",
                style = MaterialTheme.typography.headlineSmall.copy(color = TextPrimary)
            )
        }

        if (uiState.documents.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 34.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            modifier = Modifier.size(60.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = LimeAccent
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = OnLimeDark,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Henüz belge yok",
                            style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Uçuş, konaklama ya da başka bir PDF veya görseli bu seyahatle birlikte sakla.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = openPicker,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LimeAccent,
                                contentColor = OnLimeDark
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
                        ) {
                            Text(
                                text = "İlk belgeyi ekle",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        } else {
            items(uiState.documents, key = { it.id }) { doc ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(44.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = LimeAccent
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = OnLimeDark
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = doc.title,
                                style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                            )
                            Text(
                                text = buildString {
                                    append(doc.type.label)
                                    if (!doc.linkedPlaceName.isNullOrBlank()) {
                                        append(" · ")
                                        append(doc.linkedPlaceName)
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable { onRemoveDocument(doc.id) },
                            shape = CircleShape,
                            color = SoftPillSurface
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Sil",
                                    tint = DangerRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = TextTertiary,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(16.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "PDF ve görseller cihazında kalır; içerikleri otomatik okunmaz ve OCR yapılmaz. Konaklama belgesine harita yerini bir kez bağla; plan bu adresi gezi tarih aralığındaki her günün başlangıç/bitiş noktası yapar. Yalnızca harita yer araması için yazdığın sorgu gönderilir.",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        }
    }

    if (pendingUri != null) {
        val uri = pendingUri!!
        var docTitle by remember(uri) {
            mutableStateOf(uri.lastPathSegment?.substringAfterLast('/') ?: "${uiState.selectedDocumentType.label} Belgesi")
        }
        var linkedPlace by remember(uri) { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { pendingUri = null },
            title = { Text("Belgeyi kaydet (${uiState.selectedDocumentType.label})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = docTitle,
                        onValueChange = { docTitle = it },
                        label = { Text("Belge adı") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = linkedPlace,
                        onValueChange = { linkedPlace = it },
                        label = { Text("Harita yeri bağla (isteğe bağlı)") },
                        placeholder = { Text("Örn. Hotel Chiado, Lizbon") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddDocument(docTitle, uri.toString(), linkedPlace)
                        pendingUri = null
                    }
                ) {
                    Text("Kaydet", color = ForestGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingUri = null }) {
                    Text("Vazgeç")
                }
            }
        )
    }
}
