package dev.money.ledger.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryDisplayNameTest {
    @Test
    fun `limits category labels to five characters`() {
        assertEquals("餐饮", categoryDisplayName("餐饮"))
        assertEquals("一二三四五", categoryDisplayName("一二三四五"))
        assertEquals("一二三四五…", categoryDisplayName("一二三四五六七"))
    }
}
