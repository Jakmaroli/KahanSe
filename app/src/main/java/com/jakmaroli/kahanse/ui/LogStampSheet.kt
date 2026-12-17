package com.jakmaroli.kahanse.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jakmaroli.kahanse.ui.components.BigAction
import com.jakmaroli.kahanse.ui.theme.Blue
import com.jakmaroli.kahanse.ui.theme.Card
import com.jakmaroli.kahanse.ui.theme.Ink
import com.jakmaroli.kahanse.ui.theme.Ink2
import com.jakmaroli.kahanse.ui.theme.Ink3
import com.jakmaroli.kahanse.ui.theme.Line2
import com.jakmaroli.kahanse.ui.theme.Mute
import com.jakmaroli.kahanse.ui.theme.Paper
import com.jakmaroli.kahanse.ui.theme.PlexCond
import com.jakmaroli.kahanse.ui.theme.PlexSans

/**
 * "I gave my number" — logs a disclosure to the Stamp table. Place is free text, because at a
 * billing counter you log where fast and often don't know the brand code. Picking the company
 * is optional; when picked, that brand turns blue on the passport. Nothing is sent anywhere.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogStampSheet(
    companies: List<Company>,
    onDismiss: () -> Unit,
    onSave: (place: String, brand: String?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var place by rememberSaveable { mutableStateOf("") }
    var brand by rememberSaveable { mutableStateOf<String?>(null) }
    // Companies not already blue are the ones worth logging a disclosure for.
    val options = remember(companies) { companies.filter { it.style != StampStyle.Gave }.map { it.brand } }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = Card) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            Text("I gave my number", color = Ink, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 36.sp)
            Text(
                "Log where you gave it, so a later spam call can be traced back. Stays on this phone.",
                color = Ink3, fontFamily = PlexSans, fontSize = 15.sp, lineHeight = 22.sp
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = place,
                onValueChange = { place = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Where? e.g. Reliance Trends, Mysuru", fontFamily = PlexSans) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Paper, unfocusedContainerColor = Paper,
                    focusedIndicatorColor = Blue, cursorColor = Blue
                )
            )
            if (options.isNotEmpty()) {
                Text("Which company? (optional)", color = Ink2, fontFamily = PlexSans, fontWeight = FontWeight.Medium, fontSize = 14.sp, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.take(20).forEach { b ->
                        val on = b == brand
                        Box(
                            Modifier.height(40.dp)
                                .background(if (on) Blue else Paper, CircleShape)
                                .border(1.dp, if (on) Blue else Line2, CircleShape)
                                .clickable { brand = if (on) null else b }
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(b, color = if (on) Card else Ink, fontFamily = PlexSans, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            BigAction(
                text = if (brand != null) "Log and stamp $brand" else "Log it",
                onClick = { if (place.isNotBlank()) onSave(place.trim(), brand) },
                container = if (place.isBlank()) Mute else Blue
            )
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Cancel", color = Ink, fontFamily = PlexSans, fontSize = 16.sp)
            }
        }
    }
}
