package dev.money.ledger.ui.components

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class MaterialDatePickerDialogTest {
    @Test
    fun `converts local dates through date picker utc millis`() {
        val date = LocalDate.of(2026, 11, 29)

        assertEquals(date, date.toUtcEpochMillis().toUtcLocalDate())
    }

    @Test
    fun `handles leap day`() {
        val date = LocalDate.of(2028, 2, 29)

        assertEquals(date, date.toUtcEpochMillis().toUtcLocalDate())
    }
}
