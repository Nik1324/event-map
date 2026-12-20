package ru.eventmap.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import ru.eventmap.domain.Event
import ru.eventmap.domain.matchesSearch

private enum class AppTab(val label: String) {
    MAP("Карта"),
    LIST("Список"),
    PROFILE("Профиль"),
}

private const val AMSTERDAM_LATITUDE = 52.3676
private const val AMSTERDAM_LONGITUDE = 4.9041

@Composable
fun EventMapApp(eventViewModel: EventViewModel = viewModel()) {
    val allEvents by eventViewModel.events.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by rememberSaveable { mutableStateOf(AppTab.MAP) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var onlyFromApp by rememberSaveable { mutableStateOf(false) }
    var selectedEventId by remember { mutableStateOf<String?>(null) }
    var showEventEditor by remember { mutableStateOf(false) }
    var mapCenter by remember { mutableStateOf(GeoPosition(AMSTERDAM_LATITUDE, AMSTERDAM_LONGITUDE)) }
    var focusRequest by remember { mutableStateOf<MapFocusRequest?>(null) }
    var nextFocusToken by remember { mutableStateOf(0L) }
    var pendingRouteEventId by remember { mutableStateOf<String?>(null) }

    val requestLocationPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ ->
        val event = allEvents.firstOrNull { it.id == pendingRouteEventId }
        if (event != null) openOsmRoute(context, event)
        pendingRouteEventId = null
    }

    val routeToEvent: (Event) -> Unit = { event ->
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            openOsmRoute(context, event)
        } else {
            pendingRouteEventId = event.id
            requestLocationPermission.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    val visibleEvents = remember(allEvents, searchQuery, onlyFromApp) {
        allEvents.filter { event ->
            event.matchesSearch(searchQuery) && (!onlyFromApp || event.isAddedInApp)
        }
    }
    val selectedEvent = allEvents.firstOrNull { it.id == selectedEventId }

    fun focusOnMap(event: Event) {
        nextFocusToken += 1
        focusRequest = MapFocusRequest(event, nextFocusToken)
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        AppTab.MAP -> Icons.Default.Map
                        AppTab.LIST -> Icons.Default.List
                        AppTab.PROFILE -> Icons.Default.Person
                    }
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab != AppTab.PROFILE) {
                ExtendedFloatingActionButton(
                    onClick = { showEventEditor = true },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Добавить событие") },
                )
            }
        },
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                AppTab.MAP -> MapTab(
                    events = visibleEvents,
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onlyFromApp = onlyFromApp,
                    onToggleAppFilter = { onlyFromApp = !onlyFromApp },
                    initialCenter = mapCenter,
                    focusRequest = focusRequest,
                    onCenterChanged = { mapCenter = it },
                    onEventClick = { selectedEventId = it.id },
                )

                AppTab.LIST -> EventListTab(
                    events = visibleEvents,
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onlyFromApp = onlyFromApp,
                    onToggleAppFilter = { onlyFromApp = !onlyFromApp },
                    onEventClick = { selectedEventId = it.id },
                    onOpenMap = { event ->
                        selectedEventId = null
                        selectedTab = AppTab.MAP
                        focusOnMap(event)
                    },
                )

                AppTab.PROFILE -> ProfileTab()
            }
        }
    }

    if (selectedEvent != null) {
        EventDetailsSheet(
            event = selectedEvent,
            onDismiss = { selectedEventId = null },
            onRoute = { routeToEvent(selectedEvent) },
            onOpenMap = {
                val event = selectedEvent
                selectedEventId = null
                if (event != null) {
                    selectedTab = AppTab.MAP
                    focusOnMap(event)
                }
            },
        )
    }

    if (showEventEditor) {
        EventEditorSheet(
            initialLocation = mapCenter,
            onDismiss = { showEventEditor = false },
            onSave = { event ->
                eventViewModel.addEvent(event)
                showEventEditor = false
                selectedTab = AppTab.MAP
                focusOnMap(event)
                scope.launch { snackbarHostState.showSnackbar("Событие добавлено на карту") }
            },
        )
    }
}
