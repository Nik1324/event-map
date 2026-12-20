package ru.eventmap.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ru.eventmap.domain.Event
import ru.eventmap.domain.EventOrigin
import ru.eventmap.domain.EventSchedule
import ru.eventmap.domain.displayText
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MapTab(
    events: List<Event>,
    query: String,
    onQueryChange: (String) -> Unit,
    onlyFromApp: Boolean,
    onToggleAppFilter: () -> Unit,
    initialCenter: GeoPosition,
    focusRequest: MapFocusRequest?,
    onCenterChanged: (GeoPosition) -> Unit,
    onEventClick: (Event) -> Unit,
) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        SearchControls(
            query = query,
            onQueryChange = onQueryChange,
            onlyFromApp = onlyFromApp,
            onToggleAppFilter = onToggleAppFilter,
        )
        Box(Modifier.weight(1f).fillMaxWidth()) {
            OsmEventMap(
                events = events,
                initialCenter = initialCenter,
                focusRequest = focusRequest,
                onCenterChanged = onCenterChanged,
                onEventClick = onEventClick,
            )
            Surface(
                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shadowElevation = 3.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${events.size} событий", style = MaterialTheme.typography.labelMedium)
                }
            }
            Text(
                text = "© OpenStreetMap contributors",
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .background(Color.White.copy(alpha = 0.88f), RoundedCornerShape(6.dp))
                    .clickable {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.openstreetmap.org/copyright")))
                        }
                    }
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                color = Color(0xFF27312D),
                fontSize = 10.sp,
            )
        }
    }
}

@Composable
fun EventListTab(
    events: List<Event>,
    query: String,
    onQueryChange: (String) -> Unit,
    onlyFromApp: Boolean,
    onToggleAppFilter: () -> Unit,
    onEventClick: (Event) -> Unit,
    onOpenMap: (Event) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        SearchControls(
            query = query,
            onQueryChange = onQueryChange,
            onlyFromApp = onlyFromApp,
            onToggleAppFilter = onToggleAppFilter,
        )
        Text(
            text = if (events.isEmpty()) "Ничего не найдено" else "Найдено: ${events.size}",
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 8.dp),
            color = MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.labelLarge,
        )
        if (events.isEmpty()) {
            EmptySearchState(query = query, modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(events, key = { it.id }) { event ->
                    EventCard(
                        event = event,
                        onOpen = { onEventClick(event) },
                        onOpenMap = { onOpenMap(event) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchControls(
    query: String,
    onQueryChange: (String) -> Unit,
    onlyFromApp: Boolean,
    onToggleAppFilter: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                placeholder = { Text("Событие, место или тег") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = if (query.isNotEmpty()) {
                    { IconButton(onClick = { onQueryChange("") }) { Icon(Icons.Default.Close, contentDescription = "Очистить поиск") } }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            )
            if (onlyFromApp) {
                FilledIconButton(onClick = onToggleAppFilter, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.FilterList, contentDescription = "Сбросить фильтр источника")
                }
            } else {
                IconButton(onClick = onToggleAppFilter, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.FilterList, contentDescription = "Фильтр источника")
                }
            }
        }
        if (onlyFromApp) {
            FilterChip(
                selected = true,
                onClick = onToggleAppFilter,
                label = { Text("Добавлено в приложении") },
                leadingIcon = { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(17.dp)) },
                modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
            )
        }
    }
}

@Composable
private fun EmptySearchState(query: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(36.dp))
        Spacer(Modifier.height(12.dp))
        Text("Пока нет подходящих событий", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Text(
            text = if (query.isBlank()) "Добавьте первую метку на карте." else "Попробуйте другое название или тег, например «дискотека». ",
            modifier = Modifier.padding(top = 6.dp),
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

@Composable
private fun EventCard(
    event: Event,
    onOpen: () -> Unit,
    onOpenMap: () -> Unit,
) {
    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(event.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (event.venue.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(3.dp))
                            Text(event.venue, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
                SourceBadge(event.origin)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(17.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(7.dp))
                Text(event.schedule.displayText(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }
            if (event.description.isNotBlank()) {
                Text(
                    text = event.description,
                    maxLines = 2,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            if (event.tags.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    event.tags.take(8).forEach { tag ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape) {
                            Text("#$tag", modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onOpenMap) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Открыть на карте")
                }
            }
        }
    }
}

@Composable
private fun SourceBadge(origin: EventOrigin) {
    val isInApp = origin == EventOrigin.IN_APP
    Surface(
        color = if (isInApp) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(20.dp),
    ) {
        Text(
            text = if (isInApp) "В приложении" else "Партнёр",
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            color = if (isInApp) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.secondary,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsSheet(
    event: Event,
    onDismiss: () -> Unit,
    onRoute: () -> Unit,
    onOpenMap: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 22.dp, end = 22.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(event.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                SourceBadge(event.origin)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(event.schedule.displayText(), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
            }
            if (event.venue.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(8.dp))
                    Text(event.venue, style = MaterialTheme.typography.bodyLarge)
                }
            }
            if (event.description.isNotBlank()) {
                HorizontalDivider()
                Text(event.description, style = MaterialTheme.typography.bodyLarge)
            }
            if (event.tags.isNotEmpty()) {
                Text("Теги", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    event.tags.forEach { tag ->
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape) {
                            Text("#$tag", modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onRoute, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Directions, contentDescription = null)
                    Spacer(Modifier.width(7.dp))
                    Text("Маршрут")
                }
                OutlinedButton(onClick = onOpenMap, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.LocationOn, contentDescription = null)
                    Spacer(Modifier.width(5.dp))
                    Text("На карте")
                }
            }
        }
    }
}

private enum class ScheduleKind(val label: String) {
    ONE_TIME("Дата и время"),
    DATE_RANGE("Промежуток дат"),
    MONTH("Весь месяц"),
    WEEKENDS("Повторяется по выходным"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditorSheet(
    initialLocation: GeoPosition,
    onDismiss: () -> Unit,
    onSave: (Event) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val tomorrow = LocalDate.now().plusDays(1)
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var venue by rememberSaveable { mutableStateOf("") }
    var tagInput by rememberSaveable { mutableStateOf("") }
    var latitude by rememberSaveable { mutableStateOf(String.format(Locale.US, "%.5f", initialLocation.latitude)) }
    var longitude by rememberSaveable { mutableStateOf(String.format(Locale.US, "%.5f", initialLocation.longitude)) }
    var scheduleKind by rememberSaveable { mutableStateOf(ScheduleKind.ONE_TIME) }
    var dateTime by rememberSaveable { mutableStateOf("${tomorrow.format(DateTimeFormatter.ISO_LOCAL_DATE)} 19:00") }
    var rangeStart by rememberSaveable { mutableStateOf(tomorrow.format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var rangeEnd by rememberSaveable { mutableStateOf(tomorrow.plusDays(7).format(DateTimeFormatter.ISO_LOCAL_DATE)) }
    var month by rememberSaveable { mutableStateOf(YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))) }
    var recurringStart by rememberSaveable { mutableStateOf("12:00") }
    var recurringEnd by rememberSaveable { mutableStateOf("13:00") }
    var scheduleMenuExpanded by remember { mutableStateOf(false) }
    var showLocationPicker by remember { mutableStateOf(false) }
    var pickerCenter by remember { mutableStateOf(initialLocation) }
    var errorText by rememberSaveable { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 780.dp)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Новая метка", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Событие будет помечено как добавленное из приложения.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            EditorField("Название события", title, { title = it }, singleLine = true)
            EditorField("Описание", description, { description = it }, singleLine = false)
            EditorField("Место / адрес (необязательно)", venue, { venue = it }, singleLine = true)
            EditorField("Теги через запятую", tagInput, { tagInput = it }, singleLine = true)

            Text("Расписание", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Box {
                OutlinedButton(onClick = { scheduleMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(scheduleKind.label, modifier = Modifier.weight(1f))
                    Text("⌄", style = MaterialTheme.typography.titleMedium)
                }
                DropdownMenu(expanded = scheduleMenuExpanded, onDismissRequest = { scheduleMenuExpanded = false }) {
                    ScheduleKind.entries.forEach { kind ->
                        DropdownMenuItem(
                            text = { Text(kind.label) },
                            onClick = {
                                scheduleKind = kind
                                scheduleMenuExpanded = false
                            },
                        )
                    }
                }
            }
            when (scheduleKind) {
                ScheduleKind.ONE_TIME -> EditorField(
                    "Дата и время (ГГГГ-ММ-ДД ЧЧ:ММ)", dateTime, { dateTime = it }, singleLine = true,
                )
                ScheduleKind.DATE_RANGE -> {
                    EditorField("Начало (ГГГГ-ММ-ДД)", rangeStart, { rangeStart = it }, singleLine = true)
                    EditorField("Окончание (ГГГГ-ММ-ДД)", rangeEnd, { rangeEnd = it }, singleLine = true)
                }
                ScheduleKind.MONTH -> EditorField("Месяц (ГГГГ-ММ)", month, { month = it }, singleLine = true)
                ScheduleKind.WEEKENDS -> {
                    Text("Каждую субботу и воскресенье", color = MaterialTheme.colorScheme.secondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        EditorField("С", recurringStart, { recurringStart = it }, Modifier.weight(1f), singleLine = true)
                        EditorField("До", recurringEnd, { recurringEnd = it }, Modifier.weight(1f), singleLine = true)
                    }
                }
            }

            Text("Точка на карте", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorField("Широта", latitude, { latitude = it }, Modifier.weight(1f), singleLine = true, keyboardType = KeyboardType.Decimal)
                EditorField("Долгота", longitude, { longitude = it }, Modifier.weight(1f), singleLine = true, keyboardType = KeyboardType.Decimal)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = {
                        latitude = String.format(Locale.US, "%.5f", initialLocation.latitude)
                        longitude = String.format(Locale.US, "%.5f", initialLocation.longitude)
                    },
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Центр карты")
                }
                TextButton(
                    onClick = {
                        pickerCenter = GeoPosition(
                            latitude.trim().replace(',', '.').toDoubleOrNull() ?: initialLocation.latitude,
                            longitude.trim().replace(',', '.').toDoubleOrNull() ?: initialLocation.longitude,
                        )
                        showLocationPicker = true
                    },
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Выбрать на карте")
                }
            }
            if (errorText != null) {
                Text(errorText.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            Button(
                onClick = {
                    val result = runCatching {
                        require(title.isNotBlank()) { "Укажите название события." }
                        val lat = latitude.trim().replace(',', '.').toDouble()
                        val lon = longitude.trim().replace(',', '.').toDouble()
                        require(lat in -90.0..90.0 && lon in -180.0..180.0) { "Проверьте координаты: широта −90…90, долгота −180…180." }
                        val schedule = when (scheduleKind) {
                            ScheduleKind.ONE_TIME -> EventSchedule.OneTime(
                                startsAt = LocalDateTime.parse(dateTime.trim().replace(' ', 'T')),
                            )
                            ScheduleKind.DATE_RANGE -> {
                                val start = LocalDate.parse(rangeStart.trim())
                                val end = LocalDate.parse(rangeEnd.trim())
                                require(!end.isBefore(start)) { "Дата окончания должна быть не раньше начала." }
                                EventSchedule.DateRange(start, end)
                            }
                            ScheduleKind.MONTH -> EventSchedule.MonthPeriod(YearMonth.parse(month.trim()))
                            ScheduleKind.WEEKENDS -> {
                                val start = LocalTime.parse(recurringStart.trim())
                                val end = LocalTime.parse(recurringEnd.trim())
                                require(end.isAfter(start)) { "Время окончания должно быть позже начала." }
                                EventSchedule.Recurring(
                                    daysOfWeek = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY),
                                    startsAt = start,
                                    endsAt = end,
                                )
                            }
                        }
                        Event(
                            title = title.trim(),
                            description = description.trim(),
                            venue = venue.trim(),
                            latitude = lat,
                            longitude = lon,
                            schedule = schedule,
                            tags = tagInput.split(',')
                                .map { it.trim().removePrefix("#").lowercase(Locale.ROOT) }
                                .filter { it.isNotBlank() }
                                .distinct(),
                            origin = EventOrigin.IN_APP,
                            timeZoneId = ZoneId.systemDefault().id,
                        )
                    }
                    result.onSuccess {
                        errorText = null
                        onSave(it)
                    }.onFailure { error ->
                        errorText = error.message ?: "Проверьте заполненные поля."
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Добавить событие")
            }
            Spacer(Modifier.height(4.dp))
        }
    }

    if (showLocationPicker) {
        LocationPickerDialog(
            initialCenter = pickerCenter,
            onCenterChanged = { pickerCenter = it },
            onDismiss = { showLocationPicker = false },
            onChoose = {
                latitude = String.format(Locale.US, "%.5f", it.latitude)
                longitude = String.format(Locale.US, "%.5f", it.longitude)
                showLocationPicker = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LocationPickerDialog(
    initialCenter: GeoPosition,
    onCenterChanged: (GeoPosition) -> Unit,
    onDismiss: () -> Unit,
    onChoose: (GeoPosition) -> Unit,
) {
    var currentCenter by remember(initialCenter) { mutableStateOf(initialCenter) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).heightIn(max = 560.dp),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Выберите место", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Переместите карту так, чтобы нужная точка оказалась под маркером.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                Box(Modifier.fillMaxWidth().height(300.dp)) {
                    OsmEventMap(
                        events = emptyList(),
                        initialCenter = initialCenter,
                        focusRequest = null,
                        onCenterChanged = {
                            currentCenter = it
                            onCenterChanged(it)
                        },
                        onEventClick = {},
                        modifier = Modifier.fillMaxSize(),
                    )
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = "Выбранная точка",
                        modifier = Modifier.align(Alignment.Center).size(38.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Surface(
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(
                            String.format(Locale.US, "%.5f, %.5f", currentCenter.latitude, currentCenter.longitude),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
                Text("© OpenStreetMap contributors", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss) { Text("Отмена") }
                    Button(onClick = { onChoose(currentCenter) }) { Text("Выбрать это место") }
                }
            }
        }
    }
}

@Composable
private fun EditorField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(16.dp),
    )
}
