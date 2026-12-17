package com.jakmaroli.kahanse

import com.jakmaroli.kahanse.data.SenderEntity
import com.jakmaroli.kahanse.data.SenderType
import com.jakmaroli.kahanse.ui.StampStyle
import com.jakmaroli.kahanse.ui.companiesFrom
import com.jakmaroli.kahanse.ui.countsOf
import com.jakmaroli.kahanse.ui.layoutStamps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PassportModelTest {

    private fun row(raw: String, brand: String?, type: SenderType, first: Long, last: Long = first) =
        SenderEntity(raw, brand, type.name, isShortcode = false, isPhoneNumber = false, messageCount = 1, firstSeen = first, lastSeen = last)

    @Test fun groupsHeadersByBrandAndPicksStyle() {
        val companies = companiesFrom(
            listOf(
                row("VM-SWIGGY-P", "SWIGGY", SenderType.PROMOTIONAL, 10, 50),
                row("JD-SWIGGY-S", "SWIGGY", SenderType.SERVICE, 20, 40),
                row("AD-LOANZY-P", "LOANZY", SenderType.PROMOTIONAL, 30),
                row("VM-XQTRPL", "XQTRPL", SenderType.UNKNOWN, 5),
                row("+919800000000", null, SenderType.UNKNOWN, 1)
            )
        )
        assertEquals(3, companies.size)
        val swiggy = companies.first { it.brand == "SWIGGY" }
        assertEquals(StampStyle.Gave, swiggy.style)
        assertEquals("VM-SWIGGY-P", swiggy.latestHeader)
        assertEquals(10L, swiggy.firstSeen)
        assertEquals(StampStyle.NeverGiven, companies.first { it.brand == "LOANZY" }.style)
        assertEquals(StampStyle.Unknown, companies.first { it.brand == "XQTRPL" }.style)
        // newest first by the day the company first appeared
        assertEquals(listOf("LOANZY", "SWIGGY", "XQTRPL"), companies.map { it.brand })

        val counts = countsOf(companies)
        assertEquals(3, counts.total)
        assertEquals(1, counts.gave)
        assertEquals(1, counts.neverGiven)
        assertEquals(1, counts.unknown)
    }

    @Test fun layoutIsStable() {
        val keys = (1..10).map { "BRAND$it" }
        assertEquals(layoutStamps(keys), layoutStamps(keys))
    }

    @Test fun layoutKeepsEveryStampOnThePage() {
        for (n in 1..12) {
            val slots = layoutStamps((1..n).map { "B$it" }, columns = 3, max = 8)
            assertEquals(minOf(n, 8), slots.size)
            slots.forEach { assertTrue("slot $it out of page", it.col >= 0 && it.col + it.colSpan <= 3) }
            val cells = slots.flatMap { s -> (s.col until s.col + s.colSpan).map { s.row to it } }
            assertEquals("stamps overlap for n=$n", cells.size, cells.toSet().size)
        }
    }

    @Test fun newestIsLargeAndDrawnLast() {
        val slots = layoutStamps(listOf("NEW", "A", "B", "C"))
        assertEquals(0, slots.last().index)
        assertEquals(2, slots.last().colSpan)
    }
}
