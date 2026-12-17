package com.jakmaroli.kahanse

import com.jakmaroli.kahanse.data.DemoData
import com.jakmaroli.kahanse.data.SenderEntity
import com.jakmaroli.kahanse.data.SenderType
import com.jakmaroli.kahanse.data.StampEntity
import com.jakmaroli.kahanse.linker.WINDOW_DAYS
import com.jakmaroli.kahanse.linker.leakGuess
import com.jakmaroli.kahanse.ui.Company
import com.jakmaroli.kahanse.ui.StampStyle
import com.jakmaroli.kahanse.ui.companiesFrom
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoDataTest {

    private val day = 24L * 60 * 60 * 1000
    private val base = 1_700_000_000_000L

    // Never-given brands, first-seen 60 days apart so each 30-day window holds only its own seeds.
    private val companies = (0 until 8).map { i ->
        Company(
            brand = "BRAND$i",
            latestHeader = "AD-BRAND$i-P",
            types = listOf(SenderType.PROMOTIONAL),
            firstSeen = base - i * 60 * day,
            lastSeen = base
        )
    }

    /** Candidate stamps for a company: those inside its leak-guess window. */
    private fun candidatesFor(c: Company, stamps: List<StampEntity>) =
        stamps.filter { (c.firstSeen - it.givenAt) in 0..(WINDOW_DAYS * day) }

    @Test fun seededStampsCarryNoBrandSoTheyCannotTurnCompaniesBlue() {
        val stamps = DemoData.seedStamps(companies)
        assertTrue("a seeded stamp must record a place, not a company", stamps.all { it.brand == null })

        // What observeStampedBrands would return (brand IS NOT NULL) is empty for demo rows,
        // so every seeded company keeps its colour.
        val stampedBrands = stamps.mapNotNull { it.brand }.toSet()
        assertTrue(stampedBrands.isEmpty())
        val rows = companies.map {
            SenderEntity(it.latestHeader, it.brand, SenderType.PROMOTIONAL.name, false, false, 1, it.firstSeen, it.lastSeen)
        }
        assertTrue(
            "seeded stamps must not turn any company blue",
            companiesFrom(rows, stampedBrands).none { it.style == StampStyle.Gave }
        )
    }

    @Test fun aRealStampWithACompanyStillTurnsThatCompanyBlue() {
        val rows = companies.map {
            SenderEntity(it.latestHeader, it.brand, SenderType.PROMOTIONAL.name, false, false, 1, it.firstSeen, it.lastSeen)
        }
        // A tile-logged stamp carries the chosen company, so it does count.
        val real = StampEntity(place = "Reliance Trends, Mysuru", brand = "BRAND1", givenAt = base, source = "tile")
        val stamped = listOfNotNull(real.brand).toSet()
        val result = companiesFrom(rows, stamped)
        assertEquals(StampStyle.Gave, result.first { it.brand == "BRAND1" }.style)
        assertEquals(StampStyle.NeverGiven, result.first { it.brand == "BRAND2" }.style)
    }

    @Test fun aNeverGivenCompanyWithCandidatesProducesALeakGuess() {
        val stamps = DemoData.seedStamps(companies)
        val seeded = companies.filter { candidatesFor(it, stamps).isNotEmpty() }
        assertTrue("expected some never-given companies to be seeded", seeded.isNotEmpty())
        seeded.forEach { c ->
            assertNotNull(
                "a never-given company with candidates must produce a guess",
                leakGuess(c.brand, c.firstSeen, stamps)
            )
        }
    }

    @Test fun aCompanyWithNoCandidatesHasNoGuess() {
        val stamps = DemoData.seedStamps(companies)
        val bare = companies.filter { candidatesFor(it, stamps).isEmpty() }
        assertTrue("expected the honest no-guess state for some company", bare.isNotEmpty())
        bare.forEach { assertNull(leakGuess(it.brand, it.firstSeen, stamps)) }
    }

    @Test fun seedsARealisticMixNotOnePerCompany() {
        val stamps = DemoData.seedStamps(companies)
        val counts = companies.map { candidatesFor(it, stamps).size }
        assertTrue("expected a company with no candidate", counts.any { it == 0 })
        assertTrue("expected a company the ranking must choose among", counts.any { it >= 2 })
        assertTrue(stamps.all { it.source == "demo" })
    }

    @Test fun oneLeakyPlaceRecursAcrossCompanies() {
        val stamps = DemoData.seedStamps(companies)
        assertTrue(stamps.groupBy { it.place }.any { it.value.size >= 2 })
    }

    @Test fun whenMultipleCandidatesTheClosestIsNamed() {
        val stamps = DemoData.seedStamps(companies)
        val multi = companies.first { candidatesFor(it, stamps).size >= 2 }
        val guess = leakGuess(multi.brand, multi.firstSeen, stamps)!!
        val nearest = candidatesFor(multi, stamps).maxByOrNull { it.givenAt }!!
        assertEquals(nearest.givenAt, guess.givenAt)
        assertEquals(nearest.place, guess.place)
    }
}
