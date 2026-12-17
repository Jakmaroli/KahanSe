package com.jakmaroli.kahanse.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jakmaroli.kahanse.ui.theme.Ink
import com.jakmaroli.kahanse.ui.theme.Line2
import com.jakmaroli.kahanse.ui.theme.PlexSans

/** Every stamp in one list, with filters (SPEC-ui §4, Task 8). */
@Composable
fun AllStampsScreen(companies: List<Company>, onBack: () -> Unit, onAddStamp: () -> Unit = {}) {
    var filter by rememberSaveable { mutableStateOf<StampStyle?>(null) }
    val shown = companies.filter { filter == null || it.style == filter }
    Column(Modifier.fillMaxSize()) {
        TopBar("Every stamp", onBack) {
            Text(
                "+ I gave my number",
                color = com.jakmaroli.kahanse.ui.theme.Blue,
                fontFamily = PlexSans,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                modifier = Modifier.clickable(onClick = onAddStamp).padding(8.dp)
            )
        }
        Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf<Pair<StampStyle?, String>>(null to "All", StampStyle.NeverGiven to "Never given", StampStyle.Unknown to "Unknown").forEach { (f, label) ->
                val on = f == filter
                Box(
                    Modifier.height(44.dp)
                        .background(if (on) Ink else Color.Transparent, CircleShape)
                        .border(1.dp, if (on) Ink else Line2, CircleShape)
                        .clickable(role = Role.Tab) { filter = f }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (on) Color.White else Ink, fontFamily = PlexSans, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                }
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(shown, key = { it.brand }) { c ->
                StampCard(brand = c.brand, header = c.latestHeader, style = c.style)
            }
        }
    }
}
