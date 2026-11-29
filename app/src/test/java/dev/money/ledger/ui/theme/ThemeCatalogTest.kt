package dev.money.ledger.ui.theme

import dev.money.ledger.data.settings.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ThemeCatalogTest {
    @Test
    fun `offers every theme with distinct light and dark surfaces`() {
        assertEquals(
            AppTheme.entries.toSet(),
            availableThemeOptions.map { it.theme }.toSet(),
        )

        availableThemeOptions.forEach { option ->
            assertNotEquals(option.lightBackground, option.darkBackground)
            assertNotEquals(option.lightPrimary, option.darkPrimary)
            assertNotEquals(
                colorSchemeFor(option.theme, darkTheme = false).primary,
                colorSchemeFor(option.theme, darkTheme = true).primary,
            )
        }
    }
}
