package dev.money.ledger.ui.components

import dev.money.ledger.data.db.DEFAULT_CATEGORY_ICON
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryIconCatalogTest {
    @Test
    fun `icon keys are unique and common icons are available`() {
        val keys = categoryIconOptions.map { it.key }

        assertEquals(keys.size, keys.distinct().size)
        assertTrue("restaurant" in keys)
        assertTrue("directions_bus" in keys)
        assertTrue("shopping_bag" in keys)
        assertTrue("local_hospital" in keys)
        assertTrue("savings" in keys)
    }

    @Test
    fun `unknown icon falls back to the generic material icon`() {
        assertSame(
            categoryIconFor(DEFAULT_CATEGORY_ICON),
            categoryIconFor("missing_icon"),
        )
    }
}
