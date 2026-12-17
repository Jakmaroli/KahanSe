package com.jakmaroli.kahanse.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jakmaroli.kahanse.ui.components.AppMark
import com.jakmaroli.kahanse.ui.components.KsIcons
import com.jakmaroli.kahanse.ui.components.PaperCard
import com.jakmaroli.kahanse.ui.components.SampleTag
import com.jakmaroli.kahanse.ui.components.Stamp
import com.jakmaroli.kahanse.ui.components.StampSize
import com.jakmaroli.kahanse.ui.components.Tag
import com.jakmaroli.kahanse.ui.theme.Blue
import com.jakmaroli.kahanse.ui.theme.Card
import com.jakmaroli.kahanse.ui.theme.Ink
import com.jakmaroli.kahanse.ui.theme.Ink2
import com.jakmaroli.kahanse.ui.theme.Ink3
import com.jakmaroli.kahanse.ui.theme.Line
import com.jakmaroli.kahanse.ui.theme.Line2
import com.jakmaroli.kahanse.ui.theme.Mute
import com.jakmaroli.kahanse.ui.theme.Orange
import com.jakmaroli.kahanse.ui.theme.OrangeDk
import com.jakmaroli.kahanse.ui.theme.PlexCond
import com.jakmaroli.kahanse.ui.theme.PlexMono
import com.jakmaroli.kahanse.ui.theme.PlexSans

private const val OLDER = -1

/** Passport home (SPEC-ui §4, Task 7): year pages of stamps and "Calls, answered". */
@Composable
fun PassportScreen(
    companies: List<Company>,
    onSeeAll: () -> Unit,
    onOpenCase: (String) -> Unit,
    onAddStamp: () -> Unit = {},
    demoOn: Boolean = false,
    onToggleDemo: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val counts = countsOf(companies)
    val years = remember(companies) { companies.map { yearOf(it.firstSeen) }.distinct().sortedDescending() }
    val tabs = remember(years) { years.take(3) + if (years.size > 3) listOf(OLDER) else emptyList() }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    val year = selected?.takeIf { it in tabs } ?: tabs.firstOrNull()
    val onPage = remember(companies, year, tabs) {
        companies.filter {
            val y = yearOf(it.firstSeen)
            if (year == OLDER) tabs.none { t -> t == y } else y == year
        }
    }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            AppMark(modifier = Modifier.weight(1f))
            Row(
                Modifier.clickable(role = Role.Switch) { onToggleDemo(!demoOn) }.padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Demo data", color = Ink3, fontFamily = PlexSans, fontSize = 13.sp)
                Box(
                    Modifier.size(width = 40.dp, height = 24.dp)
                        .background(if (demoOn) Blue else Line2, CircleShape), contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        Modifier.padding(horizontal = 3.dp).size(18.dp)
                            .background(Card, CircleShape)
                            .offset(x = if (demoOn) 16.dp else 0.dp)
                    )
                }
            }
        }
        Text("YOUR NUMBER'S PASSPORT", color = Mute, fontFamily = PlexMono, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 2.sp)
        Text(
            "${counts.total} ${if (counts.total == 1) "stamp" else "stamps"} on your number",
            color = Ink, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 42.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
        Row(Modifier.padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LegendKey("${counts.gave} you gave", Blue, null)
            LegendKey("${counts.neverGiven} never given", Orange, PathEffect.dashPathEffect(floatArrayOf(10f, 7f)))
            LegendKey("${counts.unknown} unknown", Mute, PathEffect.dashPathEffect(floatArrayOf(2f, 6f)))
        }

        Box(
            Modifier.padding(top = 14.dp).height(44.dp).border(1.dp, Blue, CircleShape)
                .clickable(role = Role.Button, onClick = onAddStamp).padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("+  I gave my number", color = Blue, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }

        if (companies.isEmpty()) {
            PaperCard(Modifier.padding(top = 20.dp)) {
                Text(
                    "No company sender IDs in your inbox yet. Stamps appear here when companies text you OTPs, bills or ads.",
                    color = Ink2, fontFamily = PlexSans, fontSize = 15.sp, lineHeight = 22.sp
                )
            }
        } else {
            Row(
                Modifier.padding(top = 16.dp).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEach { t ->
                    val on = t == year
                    Box(
                        Modifier.height(44.dp)
                            .background(if (on) Ink else Color.Transparent, CircleShape)
                            .border(1.dp, if (on) Ink else Line2, CircleShape)
                            .clickable(role = Role.Tab) { selected = t }
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (t == OLDER) "Older" else t.toString(), color = if (on) Color.White else Ink, fontFamily = PlexSans, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                    }
                }
            }
            StampPage(
                title = if (year == OLDER) "OLDER" else "PAGE $year",
                stamps = onPage,
                onSeeAll = onSeeAll,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        Row(Modifier.padding(top = 24.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Calls, answered", color = Ink, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            SampleTag()
        }
        Samples.cases.forEach { c ->
            CallRow(c, onClick = { onOpenCase(c.id) })
            Spacer(Modifier.height(10.dp))
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun StampPage(title: String, stamps: List<Company>, onSeeAll: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    val slots = remember(stamps) { layoutStamps(stamps.map { it.brand }, columns = 3, max = 8) }
    Column(modifier.fillMaxWidth().background(Card, shape).border(1.dp, Line, shape).padding(16.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Text(title, color = Ink3, fontFamily = PlexMono, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 1.2.sp, modifier = Modifier.weight(1f))
            Text("${stamps.size} STAMPS", color = Ink3, fontFamily = PlexMono, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 1.2.sp)
        }
        val bigRow = slots.lastOrNull()?.row ?: 0
        val rows = (slots.maxOfOrNull { it.row } ?: -1) + 1
        val rowH = { r: Int -> if (r == bigRow) 128.dp else 96.dp }
        val pageH = (0 until rows).fold(0.dp) { acc, r -> acc + rowH(r) }
        BoxWithConstraints(Modifier.fillMaxWidth().height(pageH).padding(top = 8.dp)) {
            val cell = maxWidth / 3
            slots.forEach { s ->
                val c = stamps[s.index]
                val y = (0 until s.row).fold(0.dp) { acc, r -> acc + rowH(r) }
                val w = cell * s.colSpan - 10.dp
                val h = if (s.colSpan > 1) 116.dp else 80.dp
                Stamp(
                    company = c.brand,
                    label = if (s.colSpan > 1) stampLabel(c.style) + " · new" else stampLabel(c.style),
                    date = stampDate(c),
                    style = c.style,
                    size = if (s.colSpan > 1) StampSize.M else StampSize.S,
                    tilt = s.tiltDeg,
                    modifier = Modifier
                        .offset(x = cell * s.col + 5.dp + (3 * s.jitterX).dp, y = y + (3 * s.jitterY).dp)
                        .size(w, h)
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("${slots.size} of ${stamps.size} on this page", color = Ink3, fontFamily = PlexSans, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Row(
                Modifier.clickable(role = Role.Button, onClick = onSeeAll).padding(vertical = 12.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("See all", color = Blue, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Icon(KsIcons.ChevronRight, contentDescription = null, tint = Blue, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun CallRow(c: SampleCase, onClick: () -> Unit) {
    PaperCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${c.whenLabel} · ${c.category} call", color = Ink, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    when (c.verdict) {
                        CaseVerdict.Traced -> Tag("Traced", Blue)
                        CaseVerdict.NeverGiven -> Tag("Never given", OrangeDk, dashed = true)
                    }
                }
                Text(c.summary, color = Ink3, fontFamily = PlexSans, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 4.dp))
            }
            Icon(KsIcons.ChevronRight, contentDescription = null, tint = if (c.verdict == CaseVerdict.Traced) Blue else OrangeDk, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun LegendKey(label: String, color: Color, effect: PathEffect?) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier.size(width = 14.dp, height = 10.dp).drawBehind {
                drawRoundRect(color = color, cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = 2.dp.toPx(), pathEffect = effect))
            }
        )
        Text(label, fontFamily = PlexSans, fontSize = 13.sp, color = Ink3)
    }
}
