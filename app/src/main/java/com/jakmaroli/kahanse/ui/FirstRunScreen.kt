package com.jakmaroli.kahanse.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jakmaroli.kahanse.ui.components.AppMark
import com.jakmaroli.kahanse.ui.components.BigAction
import com.jakmaroli.kahanse.ui.components.PaperCard
import com.jakmaroli.kahanse.ui.components.Seal
import com.jakmaroli.kahanse.ui.components.Stamp
import com.jakmaroli.kahanse.ui.components.StampSize
import com.jakmaroli.kahanse.ui.components.Tag
import com.jakmaroli.kahanse.ui.theme.Blue
import com.jakmaroli.kahanse.ui.theme.Chip
import com.jakmaroli.kahanse.ui.theme.Dark
import com.jakmaroli.kahanse.ui.theme.Ink
import com.jakmaroli.kahanse.ui.theme.Ink2
import com.jakmaroli.kahanse.ui.theme.Ink3
import com.jakmaroli.kahanse.ui.theme.Orange
import com.jakmaroli.kahanse.ui.theme.Paper
import com.jakmaroli.kahanse.ui.theme.PlexCond
import com.jakmaroli.kahanse.ui.theme.PlexDeva
import com.jakmaroli.kahanse.ui.theme.PlexSans

/**
 * First run: three story cards (SPEC-ui §4, Task 6). Card 1 = how many companies have your number,
 * card 2 = how many never got it from you, card 3 = what happens next.
 */
@Composable
fun FirstRunScreen(companies: List<Company>, monthsOfSms: Int, onDone: () -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    val counts = countsOf(companies)
    val next: () -> Unit = { if (page < 2) page++ else onDone() }

    val ground = when (page) { 0 -> Dark; 1 -> Paper; else -> Blue }
    val onGround = if (page == 1) Ink else Color.White
    val muted = if (page == 1) Ink3 else Color.White.copy(alpha = 0.78f)

    Column(
        Modifier.fillMaxSize().background(ground).statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(3) { i ->
                Box(
                    Modifier.weight(1f).height(3.dp).background(
                        if (i <= page) onGround else onGround.copy(alpha = 0.2f), RoundedCornerShape(2.dp)
                    )
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            AppMark(color = onGround, modifier = Modifier.weight(1f))
            Text(
                "Skip", color = muted, fontFamily = PlexSans, fontSize = 16.sp,
                modifier = Modifier.clickable(role = Role.Button, onClick = onDone).padding(12.dp)
            )
        }

        Column(Modifier.weight(1f).clipToBounds().padding(top = 24.dp)) {
            when (page) {
                0 -> CardOne(counts.total, monthsOfSms, companies)
                1 -> CardTwo(counts, companies)
                else -> CardThree()
            }
        }

        Text(
            when (page) {
                0 -> "Counted on this phone from OTPs, bills and receipts. Nothing was uploaded."
                1 -> "Dashed stamps are companies you have no record of giving your number to."
                else -> "Your SMS, contacts and number stay on this phone."
            },
            color = muted, fontFamily = PlexSans, fontSize = 15.sp, lineHeight = 22.sp
        )
        Spacer(Modifier.height(16.dp))
        when (page) {
            0 -> BigAction("Next", next, container = Color(0xFFF2F1EE), content = Ink)
            1 -> BigAction("Next", next, container = Ink, content = Color.White)
            else -> BigAction("Open your passport", next, container = Color.White, content = Blue)
        }
    }
}

@Composable
private fun BigNumber(n: Int, color: Color) {
    Text(n.toString(), color = color, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 120.sp, lineHeight = 120.sp)
}

@Composable
private fun CardOne(total: Int, months: Int, companies: List<Company>) {
    Text("From $months months of SMS on this phone", color = Color.White.copy(alpha = 0.78f), fontFamily = PlexSans, fontSize = 16.sp)
    BigNumber(total, Color.White)
    Text(
        if (total == 1) "company has your phone number." else "companies have your phone number.",
        color = Color.White, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 36.sp
    )
    StampPile(companies.filter { it.style == StampStyle.Gave }.ifEmpty { companies }, filled = true)
}

@Composable
private fun CardTwo(counts: PassportCounts, companies: List<Company>) {
    Text("But of those ${counts.total},", color = Ink3, fontFamily = PlexSans, fontSize = 16.sp)
    BigNumber(counts.neverGiven, Orange)
    Text(
        "got your number without you giving it.",
        color = Ink, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 36.sp
    )
    Text("No OTP, no bill, no receipt from them. Only ads.", color = Ink3, fontFamily = PlexSans, fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp))
    StampPile(companies.filter { it.style != StampStyle.Gave }, filled = false)
}

@Composable
private fun CardThree() {
    Text("From now on", color = Color.White.copy(alpha = 0.78f), fontFamily = PlexSans, fontSize = 16.sp)
    Text(
        "Every spam call gets an answer: where it came from.",
        color = Color.White, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 38.sp, lineHeight = 42.sp
    )
    Spacer(Modifier.height(24.dp))
    PaperCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Tag("Example", Ink3, fill = Chip)
                Text("Property call · 11:02", color = Ink3, fontFamily = PlexSans, fontSize = 14.sp, modifier = Modifier.padding(top = 10.dp))
                Text("From Gharwala Homes", color = Ink, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 30.sp)
                Text("48 minutes after you gave them your number.", color = Ink2, fontFamily = PlexSans, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 6.dp))
            }
            Seal("48 MIN", "TRACED", "AFTER OTP", size = 96.dp)
        }
    }
    Spacer(Modifier.height(24.dp))
    Text("कहाँ से? जहाँ दिया, वहीं से।", color = Color.White, fontFamily = PlexDeva, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 40.sp)
    Text("Where from? From where you gave it.", color = Color.White.copy(alpha = 0.78f), fontFamily = PlexSans, fontSize = 15.sp)
}

/** A loose pile of up to six stamps under the headline. */
@Composable
private fun StampPile(companies: List<Company>, filled: Boolean) {
    if (companies.isEmpty()) return
    val shown = companies.take(6)
    BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 20.dp)) {
        val cellW = maxWidth / 2
        shown.forEachIndexed { i, c ->
            val slot = layoutStamps(listOf(c.brand), columns = 2).first()
            Stamp(
                company = c.brand,
                label = stampLabel(c.style),
                date = shortDate(c.firstSeen, withYear = true),
                style = c.style,
                size = StampSize.S,
                tilt = slot.tiltDeg * 0.8f,
                filled = filled,
                modifier = Modifier.offset(
                    x = cellW * (i % 2) + (if (i / 2 % 2 == 1) 20.dp else 0.dp),
                    y = 76.dp * (i / 2)
                )
            )
        }
    }
}
