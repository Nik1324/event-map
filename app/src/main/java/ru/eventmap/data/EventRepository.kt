package ru.eventmap.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.eventmap.domain.Event
import ru.eventmap.domain.EventOrigin
import ru.eventmap.domain.EventSchedule
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId

/** Интерфейс не привязан к сети: позже его можно заменить REST/GraphQL реализацией. */
interface EventRepository {
    val events: StateFlow<List<Event>>
    fun add(event: Event)
}

class InMemoryEventRepository(initial: List<Event>) : EventRepository {
    private val mutableEvents = MutableStateFlow(initial)
    override val events: StateFlow<List<Event>> = mutableEvents.asStateFlow()

    override fun add(event: Event) {
        mutableEvents.value = listOf(event) + mutableEvents.value
    }
}

object DemoEvents {
    private val zone = ZoneId.of("Europe/Amsterdam")
    private val today = LocalDate.now(zone)

    fun create(): List<Event> = listOf(
        Event(
            id = "demo-disco",
            title = "Дискотека на набережной",
            description = "Вечер танцевальной музыки и открытый танцпол. Приходите с друзьями — вход свободный.",
            venue = "NDSM Wharf, Amsterdam",
            latitude = 52.4013,
            longitude = 4.8992,
            schedule = EventSchedule.Recurring(
                daysOfWeek = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY),
                startsAt = LocalTime.of(12, 0),
                endsAt = LocalTime.of(13, 0),
                validFrom = today,
            ),
            tags = listOf("дискотека", "вечеринка", "танцы", "музыка"),
            origin = EventOrigin.IN_APP,
            timeZoneId = zone.id,
        ),
        Event(
            id = "demo-jazz",
            title = "Джаз во дворе",
            description = "Живой джазовый сет, небольшая сцена и летняя веранда. Можно приходить без брони.",
            venue = "Jordaan, Amsterdam",
            latitude = 52.3750,
            longitude = 4.8830,
            schedule = EventSchedule.OneTime(
                startsAt = today.plusDays(2).atTime(19, 30),
                endsAt = today.plusDays(2).atTime(22, 0),
            ),
            tags = listOf("джаз", "музыка", "концерт"),
            origin = EventOrigin.AGGREGATOR,
            timeZoneId = zone.id,
        ),
        Event(
            id = "demo-art",
            title = "Месяц современного искусства",
            description = "Выставки, инсталляции и встречи с художниками в нескольких пространствах города.",
            venue = "Museumplein, Amsterdam",
            latitude = 52.3580,
            longitude = 4.8810,
            schedule = EventSchedule.MonthPeriod(YearMonth.from(today.plusMonths(1))),
            tags = listOf("искусство", "выставка", "культура"),
            origin = EventOrigin.IN_APP,
            timeZoneId = zone.id,
        ),
        Event(
            id = "demo-market",
            title = "Выходной маркет у каналов",
            description = "Локальные дизайнеры, винтаж, кофе и небольшие гастрономические проекты.",
            venue = "De Hallen, Amsterdam",
            latitude = 52.3666,
            longitude = 4.8680,
            schedule = EventSchedule.Recurring(
                daysOfWeek = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY),
                startsAt = LocalTime.of(10, 0),
                endsAt = LocalTime.of(17, 0),
            ),
            tags = listOf("маркет", "еда", "винтаж", "дизайн"),
            origin = EventOrigin.AGGREGATOR,
            timeZoneId = zone.id,
        ),
        Event(
            id = "demo-film",
            title = "Кино под открытым небом",
            description = "Показ европейского кино с субтитрами. Возьмите плед; места ограничены.",
            venue = "Westerpark, Amsterdam",
            latitude = 52.3860,
            longitude = 4.8680,
            schedule = EventSchedule.DateRange(
                startsOn = today.plusDays(5),
                endsOn = today.plusDays(8),
            ),
            tags = listOf("кино", "фильм", "вечер", "культура"),
            origin = EventOrigin.IN_APP,
            timeZoneId = zone.id,
        ),
    )
}
