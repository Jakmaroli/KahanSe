package com.jakmaroli.kahanse.linker

import com.jakmaroli.kahanse.data.StampEntity

/**
 * The leak guess, worded "most likely", never as fact (SPEC-linker §6; keeps us honest and safe).
 * [brand] is the never-given company whose first ad we are explaining; [place] and [givenAt] are
 * the disclosure the evidence points to; [daysBefore] is how long before the first ad it happened;
 * [score] ranks candidates, higher = closer in time.
 */
data class LeakGuess(
    val brand: String,
    val place: String,
    val givenAt: Long,
    val daysBefore: Long,
    val score: Double
)

/**
 * For a never-given brand, find the logged disclosure most likely to explain its first ad.
 *
 * Pure Kotlin, no Android, no network, no model — code decides (SPEC-linker). A candidate is a
 * stamp in the [windowDays] before [brandFirstSeen]; each scores 1 / (1 + days between), so the
 * closest disclosure wins. Returns null when nothing falls in the window — an honest "we don't know".
 */
fun leakGuess(
    brand: String,
    brandFirstSeen: Long,
    stamps: List<StampEntity>,
    windowDays: Long = WINDOW_DAYS
): LeakGuess? {
    val window = windowDays * DAY_MS
    return stamps
        .mapNotNull { s ->
            val gap = brandFirstSeen - s.givenAt
            if (gap in 0..window) {
                val days = gap / DAY_MS
                LeakGuess(brand, s.place, s.givenAt, days, 1.0 / (1 + days))
            } else null
        }
        .maxByOrNull { it.score }
}

/** Leak guesses for many brands, strongest first. Each brand pairs its code with its first-ad time. */
fun leakGuesses(brands: List<Pair<String, Long>>, stamps: List<StampEntity>): List<LeakGuess> =
    brands.mapNotNull { (brand, firstSeen) -> leakGuess(brand, firstSeen, stamps) }
        .sortedByDescending { it.score }

const val WINDOW_DAYS = 30L
private const val DAY_MS = 24L * 60 * 60 * 1000
