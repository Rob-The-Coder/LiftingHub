package com.liftinghub.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LiftsTest {

    @Test
    fun `catalog has entries`() {
        assertTrue(Lifts.catalog.isNotEmpty())
    }

    @Test
    fun `names and monograms are unique and trimmed`() {
        val names = Lifts.catalog.map { it.name }
        val monograms = Lifts.catalog.map { it.monogram }

        assertEquals(names.size, names.toSet().size)
        assertEquals(monograms.size, monograms.toSet().size)
        names.forEach { assertEquals(it, it.trim()) }
        monograms.forEach { assertEquals(it, it.trim()) }
    }

    @Test
    fun `every lift is complete`() {
        Lifts.catalog.forEach { lift ->
            assertTrue("blank name", lift.name.isNotBlank())
            assertTrue("blank monogram", lift.monogram.isNotBlank())
            assertTrue("blank summary", lift.summary.isNotBlank())
            assertTrue("blank kind", lift.kind.isNotBlank())
        }
    }

    @Test
    fun `monograms stay short and upper case`() {
        Lifts.catalog.forEach { lift ->
            assertTrue(lift.monogram, lift.monogram.length in 1..3)
            assertEquals(lift.monogram, lift.monogram.uppercase())
        }
    }

    @Test
    fun `both kinds of lift are present`() {
        val kinds = Lifts.catalog.map { it.kind }.toSet()
        assertTrue(kinds.contains("Competition lift"))
        assertTrue(kinds.contains("Assistance lift"))
    }
}
