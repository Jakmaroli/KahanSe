package com.jakmaroli.kahanse

import com.jakmaroli.kahanse.data.DemoData
import com.jakmaroli.kahanse.linker.leakGuess
import com.jakmaroli.kahanse.ui.Company
import com.jakmaroli.kahanse.ui.StampStyle
import com.jakmaroli.kahanse.data.SenderType
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoDataTest {

    private val day = 24L * 60 * 60 * 1000
    private val base = 1_700_000_000_000L

    // Ten never-given brands, first-seen spread across weeks.
    private val companies = (0 until 10).map { i ->
        Company(
            brand = "BRAND$i",
            latestHeader = "AD-BRAND$i-P",
            types = listOf(SenderType.PROMOTIONAL),
            firstSeen = base - i * 5 * day,
            lastSeen = base
        )
    }

    @Test fun seedsARealisticMixNotOnePerBrand() {
        val stamps = DemoData.seedStamps(companies)
        val byBrand = stamps.groupBy { it.brand }

        // Some brands have no candidate (honest "no guess"), some have 2+.
        val counts = companies.map { byBrand[it.brand]?.size ?: 0 }
        assertTrue("expected a brand with no candidate", counts.any { it == 0 })
        assertTrue("expected a brand the ranking must choose among", counts.any { it >= 2 })

        // Every seeded stamp lands inside its brand's 30-day window.
        companies.forEach { c ->
            byBrand[c.brand].orEmpty().forEach { s ->
                val days = (c.firstSeen - s.givenAt) / day
                assertTrue("stamp out of window for ${c.brand}: $days", days in 0..30)
            }
        }
        // All seeded rows are labelled demo, so clearDemo can remove exactly them.
        assertTrue(stamps.all { it.source == "demo" })
    }

    @Test fun oneLeakyPlaceRecursAcrossBrands() {
        val stamps = DemoData.seedStamps(companies)
        val repeated = stamps.groupBy { it.place }.filterValues { it.size >= 2 }
        assertTrue("expected a place shared across brands", repeated.isNotEmpty())
    }

    @Test fun whenMultipleCandidatesTheClosestIsNamed() {
        val stamps = DemoData.seedStamps(companies)
        val multi = companies.firstOrNull { c -> stamps.count { it.brand == c.brand } >= 2 }!!
        val brandStamps = stamps.filter { it.brand == multi.brand }
        val guess = leakGuess(multi.brand, multi.firstSeen, brandStamps)!!
        val nearest = brandStamps.maxByOrNull { it.givenAt }!!
        assertTrue("guess should name the closest disclosure", guess.givenAt == nearest.givenAt)
    }
}
