package com.jakmaroli.kahanse.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jakmaroli.kahanse.ui.components.KsIcons
import com.jakmaroli.kahanse.ui.components.PaperCard
import com.jakmaroli.kahanse.ui.components.SampleTag
import com.jakmaroli.kahanse.ui.components.Tag
import com.jakmaroli.kahanse.ui.theme.Blue
import com.jakmaroli.kahanse.ui.theme.BlueTt
import com.jakmaroli.kahanse.ui.theme.Ink
import com.jakmaroli.kahanse.ui.theme.Ink2
import com.jakmaroli.kahanse.ui.theme.Ink3
import com.jakmaroli.kahanse.ui.theme.Line2
import com.jakmaroli.kahanse.ui.theme.Mute
import com.jakmaroli.kahanse.ui.theme.Orange
import com.jakmaroli.kahanse.ui.theme.OrangeDk
import com.jakmaroli.kahanse.ui.theme.OrangeTt
import com.jakmaroli.kahanse.ui.theme.Paper
import com.jakmaroli.kahanse.ui.theme.PlexCond
import com.jakmaroli.kahanse.ui.theme.PlexMono
import com.jakmaroli.kahanse.ui.theme.PlexSans
import com.jakmaroli.kahanse.ui.theme.Teal

/** Reports tab: complaints you sent, each opening its Journey. */
@Composable
fun ReportsScreen(onOpen: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Reports", color = Ink, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 40.sp)
            SampleTag()
        }
        Text("Complaints you sent to 1909, and what your operator did.", color = Ink3, fontFamily = PlexSans, fontSize = 15.sp, modifier = Modifier.padding(bottom = 16.dp))
        Samples.complaints.forEach { c ->
            PaperCard(onClick = { onOpen(c.caseId) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Day ${c.day} of ${c.of}", color = Ink, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text("${c.title} · sent ${c.sent}", color = Ink3, fontFamily = PlexSans, fontSize = 14.sp)
                    }
                    Icon(KsIcons.ChevronRight, contentDescription = null, tint = Ink)
                }
            }
        }
    }
}

private val steps = listOf("Sent", "With operator", "Day 5 check", "Result", "Closed")
private val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Today")
private val callsPerDay = listOf(3, 2, 4, 3, 1, 0, 0)
private const val COMPLAINT_DAY = 3 // Thursday

/** Journey (Task 17): day X of 5, the step track, calls going quiet, and the event log. */
@Composable
fun JourneyScreen(onBack: () -> Unit) {
    val current = 2
    Column(Modifier.fillMaxSize()) {
        TopBar("Your complaint", onBack) { Tag("Demo clock · 1 day = 1 min", Blue, fill = BlueTt) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                Text("PROPERTY CALL · 98XXXXX210 · SENT 10 DEC", color = Mute, fontFamily = PlexMono, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 1.2.sp, modifier = Modifier.weight(1f))
                SampleTag()
            }
            Text("Day 3 of 5", color = Ink, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 48.sp, lineHeight = 52.sp)
            Text("Your operator is looking into this number. KahanSe checks again on day 5.", color = Ink2, fontFamily = PlexSans, fontSize = 16.sp, lineHeight = 23.sp)

            StepTrack(current, Modifier.padding(vertical = 20.dp))

            PaperCard {
                Column {
                    Text("Calls from this number", color = Ink, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    QuietBars(Modifier.fillMaxWidth().height(120.dp).padding(top = 16.dp))
                    Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        days.forEachIndexed { i, d ->
                            Text(
                                d, color = if (i == COMPLAINT_DAY || i == days.lastIndex) Ink else Ink3,
                                fontWeight = if (i == COMPLAINT_DAY || i == days.lastIndex) FontWeight.SemiBold else FontWeight.Normal,
                                fontFamily = PlexSans, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Text("Quiet since Saturday", color = Teal, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 22.sp, modifier = Modifier.padding(top = 14.dp))
                    Text("About 3 calls a day before your complaint on Thursday. None in the last 2 days.", color = Ink3, fontFamily = PlexSans, fontSize = 15.sp, lineHeight = 21.sp)
                }
            }

            Text("What has happened", color = Ink, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
            listOf(
                "10 Dec" to "You sent the complaint to 1909 at 11:20.",
                "10 Dec" to "Tracking started on AWS Step Functions.",
                "11 Dec" to "One more call from this number, then none."
            ).forEach { (d, line) ->
                Row(Modifier.padding(bottom = 10.dp)) {
                    Text(d, color = Mute, fontFamily = PlexMono, fontSize = 13.sp, modifier = Modifier.width(76.dp))
                    Text(line, color = Ink, fontFamily = PlexSans, fontSize = 15.sp, lineHeight = 21.sp)
                }
            }
            Text(
                "Still calling after day 5? You have 15 days to appeal. KahanSe will remind you.",
                color = Ink3, fontFamily = PlexSans, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(vertical = 20.dp)
            )
        }
    }
}

@Composable
private fun StepTrack(current: Int, modifier: Modifier = Modifier) {
    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().height(32.dp)) {
            val step = size.width / steps.size
            val cy = size.height / 2
            for (i in 0 until steps.lastIndex) {
                val x1 = step * (i + 0.5f)
                drawLine(if (i < current) Ink else Line2, Offset(x1, cy), Offset(x1 + step, cy), 2.dp.toPx())
            }
            steps.indices.forEach { i ->
                val c = Offset(step * (i + 0.5f), cy)
                when {
                    i < current -> drawCircle(Ink, 7.dp.toPx(), c)
                    i == current -> {
                        drawCircle(OrangeTt, 15.dp.toPx(), c)
                        drawCircle(Orange, 9.dp.toPx(), c)
                        drawCircle(Color.White, 4.dp.toPx(), c)
                    }
                    else -> {
                        drawCircle(Paper, 9.dp.toPx(), c)
                        drawCircle(Mute, 9.dp.toPx(), c, style = Stroke(1.5.dp.toPx()))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            steps.forEachIndexed { i, s ->
                Text(
                    s, textAlign = TextAlign.Center, fontFamily = PlexSans, fontSize = 13.sp, lineHeight = 17.sp,
                    fontWeight = if (i <= current) FontWeight.SemiBold else FontWeight.Normal,
                    color = when { i == current -> OrangeDk; i < current -> Ink; else -> Ink3 },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** Calls per day: orange before the complaint, teal after, a dashed line on the day it was sent. */
@Composable
private fun QuietBars(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val slot = size.width / callsPerDay.size
        val barW = slot * 0.8f
        val max = (callsPerDay.maxOrNull() ?: 1).coerceAtLeast(1)
        callsPerDay.forEachIndexed { i, n ->
            val h = if (n == 0) 3.dp.toPx() else size.height * n / max
            drawRoundRect(
                color = if (i <= COMPLAINT_DAY) Orange else Teal,
                topLeft = Offset(slot * i + (slot - barW) / 2, size.height - h),
                size = Size(barW, h),
                cornerRadius = CornerRadius(6.dp.toPx())
            )
        }
        val x = slot * (COMPLAINT_DAY + 1)
        drawLine(Ink3, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f)))
    }
}
