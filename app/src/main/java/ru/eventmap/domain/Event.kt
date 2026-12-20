package ru.eventmap.domain

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

/** Источник записи нужен для будущей фильтрации своего контента и импорта с агрегаторов. */
enum class EventOrigin(val label: String) {
    IN_APP("Добавлено в приложении"),
    AGGREGATOR("Партнёр / агрегатор"),
}

/** Типизированное расписание, чтобы не хранить все варианты в одном наборе nullable-полей. */
sealed interface EventSchedule {
    data class OneTime(
        val startsAt: LocalDateTime,
        val endsAt: LocalDateTime? = null,
    ) : EventSchedule

    data class DateRange(
        val startsOn: LocalDate,
        val endsOn: LocalDate,
    ) : EventSchedule

    data class MonthPeriod(val month: YearMonth) : EventSchedule

    data class Recurring(
        val daysOfWeek: Set<DayOfWeek>,
        val startsAt: LocalTime,
        val endsAt: LocalTime,
        val validFrom: LocalDate? = null,
        val validUntil: LocalDate? = null,
    ) : EventSchedule
}

data class Event(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val venue: String = "",
    val latitude: Double,
    val longitude: Double,
    val schedule: EventSchedule,
    val tags: List<String> = emptyList(),
    /** Для реального API сервер должен назначать origin сам, не доверяя полю клиента. */
    val origin: EventOrigin = EventOrigin.IN_APP,
    val createdAt: Instant = Instant.now(),
    /** Локальные даты/время интерпретируются в часовом поясе места проведения. */
    val timeZoneId: String = ZoneId.systemDefault().id,
    val createdByUserId: String? = null,
) {
    val isAddedInApp: Boolean get() = origin == EventOrigin.IN_APP
}

private val russianLocale = Locale.forLanguageTag("ru-RU")
private val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", russianLocale)
private val dateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", russianLocale)
private val monthFormatter = DateTimeFormatter.ofPattern("LLLL yyyy", russianLocale)
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", russianLocale)

fun EventSchedule.displayText(): String = when (this) {
    is EventSchedule.OneTime -> startsAt.format(dateTimeFormatter) +
        (endsAt?.let { " – ${it.format(timeFormatter)}" } ?: "")

    is EventSchedule.DateRange ->
        "${startsOn.format(dateFormatter)} — ${endsOn.format(dateFormatter)}"

    is EventSchedule.MonthPeriod -> month.atDay(1).format(monthFormatter)
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(russianLocale) else it.toString() }

    is EventSchedule.Recurring -> {
        val days = when {
            daysOfWeek == setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY) -> "Каждые выходные"
            daysOfWeek.size == 1 -> "По ${daysOfWeek.first().russianName()}"
            else -> "По " + daysOfWeek.sortedBy { it.value }.joinToString(", ") { it.russianName() }
        }
        buildString {
            append(days)
            append(" · ")
            append(startsAt.format(timeFormatter))
            append("–")
            append(endsAt.format(timeFormatter))
            if (validFrom != null || validUntil != null) {
                append(" · ")
                append(validFrom?.format(dateFormatter) ?: "без даты начала")
                append(" — ")
                append(validUntil?.format(dateFormatter) ?: "без даты окончания")
            }
        }
    }
}

private fun DayOfWeek.russianName(): String = when (this) {
    DayOfWeek.MONDAY -> "понедельникам"
    DayOfWeek.TUESDAY -> "вторникам"
    DayOfWeek.WEDNESDAY -> "средам"
    DayOfWeek.THURSDAY -> "четвергам"
    DayOfWeek.FRIDAY -> "пятницам"
    DayOfWeek.SATURDAY -> "субботам"
    DayOfWeek.SUNDAY -> "воскресеньям"
}

/** Поиск выполняется по названию, описанию, месту и пользовательским тегам. */
fun Event.matchesSearch(query: String): Boolean {
    val normalizedQuery = query.trim().lowercase(russianLocale).removePrefix("#")
    if (normalizedQuery.isBlank()) return true
    return sequenceOf(title, description, venue)
        .plus(tags.asSequence())
        .any { it.lowercase(russianLocale).contains(normalizedQuery) }
}
