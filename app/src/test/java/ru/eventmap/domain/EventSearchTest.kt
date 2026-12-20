package ru.eventmap.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class EventSearchTest {
    private val event = Event(
        id = "test-dance",
        title = "Вечер музыки",
        description = "Танцевальная площадка у канала",
        latitude = 52.0,
        longitude = 4.0,
        schedule = EventSchedule.OneTime(LocalDateTime.of(2026, 12, 20, 19, 0)),
        tags = listOf("дискотека", "танцы"),
    )

    @Test
    fun searchMatchesTagsAndIgnoresCase() {
        assertTrue(event.matchesSearch("ДИСКОТЕКА"))
        assertTrue(event.matchesSearch("#танцы"))
        assertTrue(event.matchesSearch("каналу"))
    }

    @Test
    fun searchDoesNotMatchUnrelatedText() {
        assertFalse(event.matchesSearch("театр"))
    }
}
