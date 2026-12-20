package ru.eventmap.ui

import androidx.lifecycle.ViewModel
import ru.eventmap.data.DemoEvents
import ru.eventmap.data.EventRepository
import ru.eventmap.data.InMemoryEventRepository
import ru.eventmap.domain.Event

class EventViewModel : ViewModel() {
    // Демоданные сейчас; при появлении backend сюда подставляется сетевой EventRepository.
    private val repository: EventRepository = InMemoryEventRepository(DemoEvents.create())
    val events = repository.events

    fun addEvent(event: Event) = repository.add(event)
}
