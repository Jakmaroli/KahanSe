package com.jakmaroli.kahanse.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jakmaroli.kahanse.ui.components.BigAction
import com.jakmaroli.kahanse.ui.components.KsIcons
import com.jakmaroli.kahanse.ui.components.LanguageToggle
import com.jakmaroli.kahanse.ui.components.PaperCard
import com.jakmaroli.kahanse.ui.components.SampleTag
import com.jakmaroli.kahanse.ui.components.Seal
import com.jakmaroli.kahanse.ui.theme.Blue
import com.jakmaroli.kahanse.ui.theme.Card
import com.jakmaroli.kahanse.ui.theme.Chip
import com.jakmaroli.kahanse.ui.theme.Ink
import com.jakmaroli.kahanse.ui.theme.Ink2
import com.jakmaroli.kahanse.ui.theme.Ink3
import com.jakmaroli.kahanse.ui.theme.Line
import com.jakmaroli.kahanse.ui.theme.Line2
import com.jakmaroli.kahanse.ui.theme.Mute
import com.jakmaroli.kahanse.ui.theme.Orange
import com.jakmaroli.kahanse.ui.theme.OrangeDk
import com.jakmaroli.kahanse.ui.theme.OrangeTt
import com.jakmaroli.kahanse.ui.theme.Paper
import com.jakmaroli.kahanse.ui.theme.PlexCond
import com.jakmaroli.kahanse.ui.theme.PlexDeva
import com.jakmaroli.kahanse.ui.theme.PlexMono
import com.jakmaroli.kahanse.ui.theme.PlexSans
import com.jakmaroli.kahanse.ui.theme.Teal

@Composable
fun TopBar(title: String, onBack: () -> Unit, close: Boolean = false, font: FontFamily = PlexSans, trailing: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 16.dp, top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(if (close) KsIcons.Close else KsIcons.ChevronLeft, contentDescription = if (close) "Close" else "Back", tint = Ink)
        }
        Text(title, color = Ink, fontFamily = font, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, modifier = Modifier.weight(1f))
        trailing()
    }
}

/** Calls tab: every case, newest first. */
@Composable
fun CallsScreen(onOpenCase: (String) -> Unit, onTag: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Calls", color = Ink, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 40.sp)
            SampleTag()
        }
        Text("Spam calls you tagged, each with where it came from.", color = Ink3, fontFamily = PlexSans, fontSize = 15.sp, modifier = Modifier.padding(bottom = 16.dp))
        Samples.cases.forEach { c ->
            CallRow(c) { onOpenCase(c.id) }
            Spacer(Modifier.height(10.dp))
        }
        PaperCard(onClick = onTag, modifier = Modifier.padding(top = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Who called at 11:02?", color = Ink, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text("+91 98•• ••• 210 · not tagged yet", color = Ink3, fontFamily = PlexSans, fontSize = 14.sp)
                }
                Icon(KsIcons.ChevronRight, contentDescription = null, tint = Ink)
            }
        }
    }
}

private data class TagChoice(val label: String, val icon: ImageVector)

/** Tag a call (Task 9): six big categories, Not spam, and the scam route. */
@Composable
fun TagScreen(onClose: () -> Unit, onTagged: (String) -> Unit) {
    val choices = listOf(
        TagChoice("Property", KsIcons.Home), TagChoice("Loan or card", KsIcons.Card),
        TagChoice("Insurance", KsIcons.Shield), TagChoice("Education", KsIcons.Cap),
        TagChoice("Health", KsIcons.Health), TagChoice("Other ad", KsIcons.Megaphone)
    )
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        TopBar("Tag a call", onClose, close = true) { SampleTag() }
        Column(Modifier.padding(horizontal = 16.dp)) {
            Text("Who called at 11:02?", color = Ink, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 38.sp, lineHeight = 42.sp, modifier = Modifier.padding(top = 8.dp))
            Text("+91 98•• ••• 210 · 1 min 12 s · not in your contacts", color = Ink3, fontFamily = PlexSans, fontSize = 15.sp)
            Spacer(Modifier.height(20.dp))
            choices.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                    pair.forEach { c ->
                        val shape = RoundedCornerShape(20.dp)
                        Column(
                            Modifier.weight(1f).heightIn(min = 84.dp)
                                .background(Card, shape).border(1.dp, Line2, shape)
                                .clickable(role = Role.Button) { onTagged(c.label) }
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(c.icon, contentDescription = null, tint = Blue, modifier = Modifier.size(26.dp))
                            Text(c.label, color = Ink, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
                        }
                    }
                }
            }
            Box(
                Modifier.fillMaxWidth().height(56.dp).border(1.dp, Ink, CircleShape).clickable(role = Role.Button, onClick = onClose),
                contentAlignment = Alignment.Center
            ) { Text("Not spam", color = Ink, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 17.sp) }
            Row(
                Modifier.padding(top = 10.dp).fillMaxWidth().background(Chip, RoundedCornerShape(16.dp)).padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(KsIcons.Warning, contentDescription = null, tint = OrangeDk)
                Text("Scam or fraud? Report it on Chakshu, or call 1930.", color = Ink, fontFamily = PlexSans, fontWeight = FontWeight.Medium, fontSize = 15.sp)
            }
            Text(
                "What goes to the cloud: this caller's number, the hour and the category, so reports can be counted. The number is stored only as a code.",
                color = Ink3, fontFamily = PlexSans, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(vertical = 24.dp)
            )
        }
    }
}

/** Copy for the Case screen in both languages (SPEC-ui §4; Hindi is Task 19). */
private class CaseCopy(val hindi: Boolean, c: SampleCase) {
    val font = if (hindi) PlexDeva else PlexSans
    val title = if (hindi) "${c.time} बजे की कॉल" else "Call at ${c.time}"
    val question = if (hindi) "यह कॉल कहाँ से आई?" else "WHERE DID IT COME FROM? · कहाँ से?"
    private val hiCategory = when (c.category) { "Property" -> "प्रॉपर्टी"; "Loan" -> "लोन"; else -> "विज्ञापन" }
    val cameFrom = if (hindi) "यह $hiCategory कॉल यहाँ से आई:" else "This ${c.category.lowercase()} call came from"
    val because = when {
        c.verdict == CaseVerdict.NeverGiven && hindi -> "आपने इन्हें कभी अपना नंबर नहीं दिया। इनसे सिर्फ़ विज्ञापन आए हैं।"
        c.verdict == CaseVerdict.NeverGiven -> "You never gave them your number. They have only ever sent you ads."
        hindi -> "फ़ोन बजने से ${c.minutesAfter} मिनट पहले आपने इन्हें अपना नंबर दिया था।"
        else -> "You gave them your number ${c.minutesAfter} minutes before it rang."
    }
    val sealTop = if (hindi) "${c.minutesAfter} मिनट" else "${c.minutesAfter} MIN"
    val sealWord = if (hindi) "पता चला" else "TRACED"
    val sealBottom = if (hindi) "OTP के बाद" else "AFTER OTP"
    val how = if (hindi) "कैसे हुआ" else "How it happened"
    val honest = if (hindi) "यह सिर्फ़ समय का मेल है। इससे साबित नहीं होता कि ${c.company} ने आपका नंबर आगे दिया।"
        else "This shows timing. It does not prove that ${c.company} passed your number on."
    val reporters = if (hindi) "पिछले 10 दिनों में ${c.reporters} और लोगों ने इस नंबर की शिकायत की।" else null
    val report = if (hindi) "1909 पर शिकायत करें" else "Report on 1909"
    val notSpam = if (hindi) "यह स्पैम नहीं था" else "It wasn't spam"
}

/** Case (Task 12): the answer card, how it happened, the honest note, co-reporters, Report. */
@Composable
fun CaseScreen(
    caseId: String,
    onBack: () -> Unit,
    onReport: () -> Unit,
    leakGuess: com.jakmaroli.kahanse.linker.LeakGuess? = null
) {
    val c = Samples.case(caseId)
    var hindi by rememberSaveable { mutableStateOf(false) }
    val t = CaseCopy(hindi, c)
    Column(Modifier.fillMaxSize()) {
        TopBar(t.title, onBack, font = t.font) { LanguageToggle(hindi, { hindi = it }) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 8.dp, bottom = 10.dp)) {
                Text(
                    t.question, color = OrangeDk,
                    fontFamily = if (hindi) PlexDeva else PlexMono, fontWeight = FontWeight.SemiBold,
                    fontSize = if (hindi) 18.sp else 13.sp, letterSpacing = if (hindi) 0.sp else 1.5.sp,
                    modifier = Modifier.weight(1f)
                )
                SampleTag()
            }
            PaperCard {
                Column {
                    Text(t.cameFrom, color = Ink3, fontFamily = t.font, fontSize = 16.sp)
                    Text(c.company, color = Ink, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 44.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(t.because, color = Ink2, fontFamily = t.font, fontSize = 16.sp, lineHeight = if (hindi) 26.sp else 22.sp, modifier = Modifier.weight(1f).padding(end = 8.dp))
                        if (c.verdict == CaseVerdict.Traced) {
                            Seal(t.sealTop, t.sealWord, t.sealBottom, size = 104.dp)
                        }
                    }
                }
            }
            if (leakGuess != null) {
                LeakGuessCard(leakGuess, hindi, t.font, Modifier.padding(top = 16.dp))
            }
            Text(t.how, color = Ink, fontFamily = t.font, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
            CaseTimeline(c.timeline)
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(KsIcons.Info, contentDescription = null, tint = Ink3, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                Text(t.honest, color = Ink3, fontFamily = t.font, fontSize = 14.sp, lineHeight = 20.sp)
            }
            ReporterStrip(c.reporters, t.reporters, t.font, Modifier.padding(top = 16.dp))
            Spacer(Modifier.height(16.dp))
        }
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            BigAction(t.report, onReport)
            TextButton(onClick = onBack) { Text(t.notSpam, color = Ink, fontFamily = t.font, fontSize = 16.sp) }
        }
    }
}

/** Beat 4: the real computed leak guess. Worded "most likely", never as fact (SPEC-linker §6). */
@Composable
private fun LeakGuessCard(
    guess: com.jakmaroli.kahanse.linker.LeakGuess,
    hindi: Boolean,
    font: androidx.compose.ui.text.font.FontFamily,
    modifier: Modifier = Modifier
) {
    val date = shortDate(guess.givenAt, withYear = true)
    Column(
        modifier.fillMaxWidth()
            .background(OrangeTt, androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Text(
            if (hindi) "सबसे संभावित स्रोत" else "MOST LIKELY LEAKED BY",
            color = OrangeDk, fontFamily = if (hindi) PlexDeva else PlexMono, fontWeight = FontWeight.SemiBold,
            fontSize = if (hindi) 15.sp else 12.sp, letterSpacing = if (hindi) 0.sp else 1.4.sp
        )
        Text(
            guess.place,
            color = Ink, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 30.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            if (hindi) "आपने यहाँ $date को नंबर दिया, पहले विज्ञापन से ${guess.daysBefore} दिन पहले।"
            else "You gave your number here on $date, ${guess.daysBefore} ${if (guess.daysBefore == 1L) "day" else "days"} before the first ad.",
            color = Ink2, fontFamily = font, fontSize = 15.sp, lineHeight = 21.sp, modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            if (hindi) "यह सबसे संभावित अनुमान है, तथ्य नहीं।" else "This is the most likely source, not proof.",
            color = Ink3, fontFamily = font, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun CaseTimeline(events: List<TimelineEvent>) {
    events.forEachIndexed { i, e ->
        Row(Modifier.fillMaxWidth()) {
            Box(
                Modifier.width(28.dp).height(if (i == events.lastIndex) 48.dp else 64.dp).drawBehind {
                    val cx = 8.dp.toPx()
                    val cy = 12.dp.toPx()
                    if (i < events.lastIndex) drawLine(Line2, Offset(cx, cy), Offset(cx, size.height + cy), 2.dp.toPx())
                    val r = 7.dp.toPx()
                    when (e.kind) {
                        TimelineEvent.Kind.Disclosure -> drawCircle(Blue, r, Offset(cx, cy))
                        TimelineEvent.Kind.ThisCall -> drawCircle(Orange, r, Offset(cx, cy))
                        TimelineEvent.Kind.OtherCall -> {
                            drawCircle(Paper, r, Offset(cx, cy))
                            drawCircle(Orange, r - 1.dp.toPx(), Offset(cx, cy), style = Stroke(2.5.dp.toPx()))
                        }
                    }
                }
            )
            Column {
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontFamily = PlexMono, color = Mute)) { append(e.time + " ") }
                        append(e.title)
                    },
                    color = Ink, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold, fontSize = 16.sp
                )
                Text(e.detail, color = Ink3, fontFamily = PlexSans, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun ReporterStrip(count: Int, hindiLine: String?, font: FontFamily, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().background(Chip.copy(alpha = 0.6f), RoundedCornerShape(20.dp)).padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(12) { i ->
                Box(Modifier.weight(1f).height(22.dp).background(if (i < count) Orange else Line2, RoundedCornerShape(5.dp)))
            }
        }
        Spacer(Modifier.height(10.dp))
        if (hindiLine != null) {
            Text(hindiLine, color = Ink, fontFamily = font, fontSize = 15.sp, lineHeight = 24.sp)
        } else if (count == 0) {
            Text("No other reports yet.", color = Ink, fontFamily = PlexSans, fontSize = 15.sp)
        } else {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("$count other ${if (count == 1) "person" else "people"}") }
                    append(" reported this number in the last 10 days.")
                },
                color = Ink, fontFamily = PlexSans, fontSize = 15.sp, lineHeight = 21.sp
            )
        }
    }
}

/**
 * Report sheet (Task 15): shows the exact 1909 SMS and opens the user's SMS app with it ready.
 * KahanSe never sends the SMS itself; the user presses send.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportSheet(caseId: String, onDismiss: () -> Unit) {
    val c = Samples.case(caseId)
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = Card) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("STEP 2 OF 2", color = Mute, fontFamily = PlexMono, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 2.sp, modifier = Modifier.weight(1f))
                SampleTag()
            }
            Text("Report this call to TRAI", color = Ink, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 36.sp)
            Text("Your SMS app opens with this message ready. You press send.", color = Ink3, fontFamily = PlexSans, fontSize = 15.sp, lineHeight = 22.sp)
            Column(
                Modifier.padding(vertical = 16.dp).fillMaxWidth()
                    .background(Paper, RoundedCornerShape(16.dp))
                    .drawBehind {
                        drawRoundRect(Mute, cornerRadius = CornerRadius(16.dp.toPx()), style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))))
                    }
                    .padding(16.dp)
            ) {
                Row {
                    Text("To: 1909", color = Ink3, fontFamily = PlexMono, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text("SMS", color = Ink3, fontFamily = PlexMono, fontSize = 13.sp)
                }
                Text(c.smsBody, color = Ink, fontFamily = PlexMono, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 26.sp, modifier = Modifier.padding(top = 8.dp))
            }
            listOf(
                "An ordinary 10-digit number made this sales call, so you can report it with or without DND.",
                "The call was today. Complaints count up to 7 days later.",
                "KahanSe then tracks the operator's 5 days for you."
            ).forEach { line ->
                Row(Modifier.padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(KsIcons.Check, contentDescription = null, tint = Teal, modifier = Modifier.size(20.dp))
                    Text(line, color = Ink2, fontFamily = PlexSans, fontSize = 15.sp, lineHeight = 21.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            BigAction(
                "Open Messages",
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:1909")).putExtra("sms_body", c.smsBody)
                    try { context.startActivity(intent) } catch (_: ActivityNotFoundException) { }
                    onDismiss()
                },
                leading = { Icon(KsIcons.Message, contentDescription = null, tint = Color.White) }
            )
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Not now", color = Ink, fontFamily = PlexSans, fontSize = 16.sp)
            }
            Text(
                "KahanSe never sends an SMS for you.", color = Ink3, fontFamily = PlexSans, fontSize = 13.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}
