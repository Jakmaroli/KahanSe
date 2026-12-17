package com.jakmaroli.kahanse

import com.jakmaroli.kahanse.data.StampEntity
import com.jakmaroli.kahanse.linker.WINDOW_DAYS
import com.jakmaroli.kahanse.linker.leakGuess
import com.jakmaroli.kahanse.linker.leakGuesses
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkerTest {

    private val day = 24L * 60 * 60 * 1000
    private val firstAd = 1_000_000_000_000L // the never-given brand's first ad

    private fun stamp(place: String, daysBefore: Long, brand: String? = null) =
        StampEntity(place = place, brand = brand, givenAt = firstAd - daysBefore * day, source = "demo")

    @Test fun picksTheClosestDisclosureInTheWindow() {
        val guess = leakGuess(
            "PLOTWALA", firstAd,
            listOf(stamp("Old fair", 25), stamp("Reliance Trends", 3), stamp("Croma", 10))
        )!!
        assertEquals("Reliance Trends", guess.place)
        assertEquals(3L, guess.daysBefore)
        assertEquals(1.0 / 4, guess.score, 1e-9)
    }

    @Test fun ignoresStampsAfterTheAd() {
        // A disclosure made after the first ad cannot explain it.
        assertNull(leakGuess("X", firstAd, listOf(stamp("Later", -5))))
    }

    @Test fun thirtyDayBoundaryIsInclusive() {
        val inside = leakGuess("X", firstAd, listOf(stamp("Edge", WINDOW_DAYS)))
        assertEquals(WINDOW_DAYS, inside!!.daysBefore)
        val outside = leakGuess("X", firstAd, listOf(stamp("Too old", WINDOW_DAYS + 1)))
        assertNull(outside)
    }

    @Test fun noStampsMeansNoGuess() {
        assertNull(leakGuess("X", firstAd, emptyList()))
    }

    @Test fun sameDayScoresHighest() {
        val guess = leakGuess("X", firstAd, listOf(stamp("At the counter", 0)))!!
        assertEquals(0L, guess.daysBefore)
        assertEquals(1.0, guess.score, 1e-9)
    }

    @Test fun ranksBrandsByConfidence() {
        val stamps = listOf(stamp("Near", 1), stamp("Far", 20))
        val ranked = leakGuesses(
            listOf("A" to firstAd, "B" to firstAd + 19 * day),
            stamps
        )
        assertEquals(2, ranked.size)
        assertTrue("strongest guess first", ranked[0].score >= ranked[1].score)
    }
}
