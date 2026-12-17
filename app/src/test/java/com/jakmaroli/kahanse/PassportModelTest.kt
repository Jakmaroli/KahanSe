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

    private val rows = listOf(
        row("VM-SWIGGY-P", "SWIGGY", SenderType.PROMOTIONAL, 10, 50),
        row("JD-SWIGGY-S", "SWIGGY", SenderType.SERVICE, 20, 40),
        row("AD-LOANZY-P", "LOANZY", SenderType.PROMOTIONAL, 30),
        row("VM-XQTRPL", "XQTRPL", SenderType.UNKNOWN, 5),
        row("+919800000000", null, SenderType.UNKNOWN, 1)
    )

    @Test fun groupsHeadersByBrand() {
        val companies = companiesFrom(rows)
        assertEquals(3, companies.size)
        val swiggy = companies.first { it.brand == "SWIGGY" }
        assertEquals("VM-SWIGGY-P", swiggy.latestHeader)
        assertEquals(10L, swiggy.firstSeen)
        // newest first by the day the company first appeared
        assertEquals(listOf("LOANZY", "SWIGGY", "XQTRPL"), companies.map { it.brand })
    }

    @Test fun styleFollowsHeadersAndStampTable() {
        val plain = companiesFrom(rows)
        // SWIGGY has a promotional AND a service header -> not all-promotional -> Unknown (grey), never blue by inference.
        assertEquals(StampStyle.Unknown, plain.first { it.brand == "SWIGGY" }.style)
        assertEquals(StampStyle.NeverGiven, plain.first { it.brand == "LOANZY" }.style)
        assertEquals(StampStyle.Unknown, plain.first { it.brand == "XQTRPL" }.style)
        assertEquals(0, countsOf(plain).gave)

        // Only a real logged stamp turns a company blue.
        val stamped = companiesFrom(rows, stampedBrands = setOf("SWIGGY"))
        assertEquals(StampStyle.Gave, stamped.first { it.brand == "SWIGGY" }.style)
        assertEquals(1, countsOf(stamped).gave)
    }

    @Test fun countsAddUp() {
        val counts = countsOf(companiesFrom(rows))
        assertEquals(3, counts.total)
        assertEquals(0, counts.gave)
        assertEquals(1, counts.neverGiven)
        assertEquals(2, counts.unknown)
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
