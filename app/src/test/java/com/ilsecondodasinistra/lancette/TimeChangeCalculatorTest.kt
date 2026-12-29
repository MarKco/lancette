package com.ilsecondodasinistra.lancette

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class TimeChangeCalculatorTest {
    @Test
    fun `calcola i prossimi 5 cambi dell'ora a partire da una data qualsiasi`() {
        val calculator = TimeChangeCalculator()
        val baseDate = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, 2) // Marzo: 0-based
            set(Calendar.DAY_OF_MONTH, 27)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val events = calculator.getTimeChanges(baseDate)
        // Verifica che i primi eventi siano i prossimi cambi
        assertEquals(5, events.next.size)
        // Primo evento: 29 marzo 2026 (ultima domenica di marzo)
        assertCalendarEquals(2026, 3, 29, events.next[0].date)
        assertEquals(TimeChangeType.LEGALE, events.next[0].type)
        assertEquals(TimeChangeDirection.AVANTI, events.next[0].direction)
        // Secondo evento: 25 ottobre 2026 (ultima domenica di ottobre)
        assertCalendarEquals(2026, 10, 25, events.next[1].date)
        assertEquals(TimeChangeType.SOLARE, events.next[1].type)
        assertEquals(TimeChangeDirection.INDIETRO, events.next[1].direction)
        // Terzo evento: 28 marzo 2027
        assertCalendarEquals(2027, 3, 28, events.next[2].date)
        // Quarto evento: 31 ottobre 2027
        assertCalendarEquals(2027, 10, 31, events.next[3].date)
        // Quinto evento: 26 marzo 2028
        assertCalendarEquals(2028, 3, 26, events.next[4].date)
    }

    private fun assertCalendarEquals(year: Int, month: Int, day: Int, cal: Calendar) {
        assertEquals(year, cal.get(Calendar.YEAR))
        assertEquals(month, cal.get(Calendar.MONTH) + 1) // Calendar.MONTH is 0-based
        assertEquals(day, cal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun `calcola gli ultimi 5 cambi dell'ora rispetto a una data`() {
        val calculator = TimeChangeCalculator()
        val baseDate = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, 2) // Marzo: 0-based
            set(Calendar.DAY_OF_MONTH, 27)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val events = calculator.getTimeChanges(baseDate)
        // Verifica che gli ultimi eventi siano corretti
        assertEquals(5, events.previous.size)
        // Ultimo evento: 26 ottobre 2025
        assertCalendarEquals(2025, 10, 26, events.previous[4].date)
        // Penultimo evento: 30 marzo 2025
        assertCalendarEquals(2025, 3, 30, events.previous[3].date)
    }

    @Test
    fun `verifica edge case per anni bisestili`() {
        val calculator = TimeChangeCalculator()
        val baseDate = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2024)
            set(Calendar.MONTH, 2) // Marzo: 0-based
            set(Calendar.DAY_OF_MONTH, 25)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val events = calculator.getTimeChanges(baseDate)
        // Primo evento: 31 marzo 2024 (ultima domenica di marzo)
        assertCalendarEquals(2024, 3, 31, events.next[0].date)
        // Secondo evento: 27 ottobre 2024
        assertCalendarEquals(2024, 10, 27, events.next[1].date)
    }
}
