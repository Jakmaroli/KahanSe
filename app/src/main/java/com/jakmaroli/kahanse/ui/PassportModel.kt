package com.jakmaroli.kahanse.ui

import com.jakmaroli.kahanse.data.SenderEntity
import com.jakmaroli.kahanse.data.SenderType
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

/** One company that has your number, built from every sender header that carries its brand. */
data class Company(
    val brand: String,
    val latestHeader: String,
    val types: List<SenderType>,
    val firstSeen: Long,
    val lastSeen: Long,
    /**
     * True only when the user logged a disclosure for this brand in the Stamp table
     * (the tile at a counter, or a detected OTP). Never inferred from the header type:
     * blue means "I gave this", not "this company texted me". Empty until the Stamp
     * table exists, so nothing is blue yet — an honest empty state.
     */
    val hasStamp: Boolean = false
) {
    val style: StampStyle get() = styleForBrand(hasStamp, types)
}

/**
 * Rows come newest-first; one Company per brand, newest first.
 * [stampedBrands] are the brands the user has a real logged stamp for; those alone turn blue.
 */
fun companiesFrom(rows: List<SenderEntity>, stampedBrands: Set<String> = emptySet()): List<Company> =
    rows.filter { it.brand != null }
        .groupBy { it.brand!! }
        .map { (brand, group) ->
            Company(
                brand = brand,
                latestHeader = group.maxBy { it.lastSeen }.raw,
                types = group.map { runCatching { SenderType.valueOf(it.type) }.getOrDefault(SenderType.UNKNOWN) },
                firstSeen = group.minOf { it.firstSeen },
                lastSeen = group.maxOf { it.lastSeen },
                hasStamp = brand in stampedBrands
            )
        }
        .sortedByDescending { it.firstSeen }

data class PassportCounts(val total: Int, val gave: Int, val neverGiven: Int, val unknown: Int)

fun countsOf(companies: List<Company>) = PassportCounts(
    total = companies.size,
    gave = companies.count { it.style == StampStyle.Gave },
    neverGiven = companies.count { it.style == StampStyle.NeverGiven },
    unknown = companies.count { it.style == StampStyle.Unknown }
)

fun yearOf(millis: Long, zone: ZoneId = ZoneId.systemDefault()): Int =
    Instant.ofEpochMilli(millis).atZone(zone).year

private val dayMonth = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
private val dayMonthYear = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

fun shortDate(millis: Long, withYear: Boolean = false, zone: ZoneId = ZoneId.systemDefault()): String =
    Instant.ofEpochMilli(millis).atZone(zone).format(if (withYear) dayMonthYear else dayMonth)

/** The small mono line on a stamp. */
fun stampLabel(style: StampStyle) = when (style) {
    StampStyle.Gave -> "You gave"
    StampStyle.NeverGiven -> "Never given"
    StampStyle.Unknown -> "Unknown"
}

fun stampDate(c: Company, withYear: Boolean = false) = when (c.style) {
    StampStyle.Gave -> shortDate(c.firstSeen, withYear)
    StampStyle.NeverGiven -> "First ad " + shortDate(c.firstSeen, withYear)
    StampStyle.Unknown -> "Since " + shortDate(c.firstSeen, withYear)
}

/** Where one stamp sits on a passport page: a cell in a loose grid, a tilt and a small jitter. */
data class StampSlot(
    val index: Int,
    val col: Int,
    val row: Int,
    val colSpan: Int,
    val tiltDeg: Float,
    val jitterX: Float,
    val jitterY: Float
)

/**
 * Places up to [max] stamps on a page in a loose [columns]-column grid (SPEC-ui §5, StampLayout).
 * [keys] are newest first. The newest stamp spans two columns and comes last so it is drawn on top.
 * Pure and stable: the same keys always give the same layout.
 */
fun layoutStamps(keys: List<String>, columns: Int = 3, max: Int = 8): List<StampSlot> {
    require(columns >= 2)
    if (keys.isEmpty()) return emptyList()
    val shown = keys.take(max)
    val slots = mutableListOf<StampSlot>()
    var col = 0
    var row = 0
    for (i in 1 until shown.size) {
        slots += slot(i, col, row, 1, shown[i])
        col++
        if (col == columns) { col = 0; row++ }
    }
    if (col > columns - 2) { col = 0; row++ }
    slots += slot(0, col, row, 2, shown[0])
    return slots
}

private fun slot(index: Int, col: Int, row: Int, span: Int, key: String): StampSlot {
    val h = abs(key.hashCode())
    val tilt = if (span > 1) ((h % 5) - 2) * 0.8f else ((h % 13) - 6).toFloat()
    val jx = ((h / 13) % 9 - 4) / 4f
    val jy = ((h / 117) % 9 - 4) / 4f
    return StampSlot(index, col, row, span, tilt, jx, jy)
}
