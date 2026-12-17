package com.jakmaroli.kahanse.data

import com.jakmaroli.kahanse.ui.Company
import com.jakmaroli.kahanse.ui.StampStyle

/**
 * The demo-data switch (SPEC.md: "Label simulated or demo-clock data in the UI and the video").
 *
 * You cannot reconstruct where you gave your number last November — that history doesn't exist.
 * So the demo seeds stamps, dated a few days before a handful of real never-given brands' first
 * ads, so the leak guess has something real to rank. Seeded rows are source = "demo" and the app
 * shows a "Demo data" banner whenever any exist, so a judge sees it is staged without being told.
 * The user's own tile/app logs are never touched.
 */
object DemoData {

    private const val DAY_MS = 24L * 60 * 60 * 1000

    /** One shop that reappears across several brands — the real pattern of a leaky counter. */
    private const val LEAKY = "Reliance Trends, Mysuru"

    private val places = listOf(
        "Croma, Forum Mall",
        "a property site enquiry",
        "Apollo Pharmacy, Saraswathipuram",
        "a loan comparison site",
        "More Supermarket billing",
        "an online insurance quote",
        "Lenskart, Mall of Mysore"
    )

    /**
     * Seed a realistic mix so the leak guess has something to choose, not just confirm:
     *  - some brands get 2–3 candidate stamps in the window, so "closest wins" visibly decides;
     *  - some get none, so the honest "no guess" state shows in the walkthrough too;
     *  - [LEAKY] recurs as the nearest candidate for several brands — one shop feeding many.
     * Dated relative to each brand's first ad (which spans the real inbox), so dates land across
     * November and December. Deterministic from the brand name, so re-seeding is stable.
     *
     * A stamp records a PLACE, not a company, so seeded rows carry brand = null: they can never
     * be mistaken for "you gave this company your number" (observeStampedBrands ignores them and
     * the company keeps its colour), while still counting as leak-guess candidates by date alone.
     * Never-given brands are seeded first, because they are the ones a leak guess explains.
     */
    fun seedStamps(companies: List<Company>, max: Int = 10): List<StampEntity> {
        val neverGiven = companies.filter { it.style == StampStyle.NeverGiven }.sortedByDescending { it.firstSeen }
        val unknown = companies.filter { it.style == StampStyle.Unknown }.sortedByDescending { it.firstSeen }
        val eligible = (neverGiven + unknown).take(max)

        val out = mutableListOf<StampEntity>()
        eligible.forEachIndexed { i, c ->
            val h = kotlin.math.abs(c.brand.hashCode())
            fun stamp(place: String, daysBefore: Long) = StampEntity(
                place = place,
                brand = null,
                givenAt = c.firstSeen - daysBefore * DAY_MS,
                source = "demo"
            )
            when (i % 3) {
                0 -> Unit // no candidate: the honest "we can't say" state
                1 -> out += stamp(LEAKY, 3L + h % 5)           // single clear source
                else -> {                                      // 2–3 candidates, closest wins
                    val nearIsLeaky = i % 2 == 0
                    out += stamp(if (nearIsLeaky) LEAKY else places[h % places.size], 2L + h % 3)
                    out += stamp(places[(h + 2) % places.size], 10L + h % 6)
                    if (h % 2 == 0) out += stamp(places[(h + 4) % places.size], 18L + h % 7)
                }
            }
        }
        return out
    }
}
