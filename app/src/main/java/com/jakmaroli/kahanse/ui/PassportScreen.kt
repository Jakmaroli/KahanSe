package com.jakmaroli.kahanse.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.jakmaroli.kahanse.data.KahanSeDatabase
import com.jakmaroli.kahanse.data.SenderType
import com.jakmaroli.kahanse.ui.theme.Blue
import com.jakmaroli.kahanse.ui.theme.Ink
import com.jakmaroli.kahanse.ui.theme.Ink3
import com.jakmaroli.kahanse.ui.theme.Mute
import com.jakmaroli.kahanse.ui.theme.Orange

@Composable
fun PassportScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val dao = remember { KahanSeDatabase.get(context).senderDao() }
    val all by dao.observeAll().collectAsState(initial = emptyList())

    // One stamp per brand: rows are newest-first, so the first row of each group is the latest header.
    val companies = remember(all) {
        all.filter { it.brand != null }
            .groupBy { it.brand!! }
            .map { (brand, rows) ->
                Company(brand, rows.first().raw, rows.map { SenderType.valueOf(it.type) })
            }
    }

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {

        Spacer(Modifier.height(8.dp))
        Text("Your passport", style = MaterialTheme.typography.displaySmall, color = Ink)
        Text(
            "${companies.size} companies have your number",
            style = MaterialTheme.typography.bodyMedium,
            color = Ink3
        )

        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LegendKey("You gave", Blue, null)
            LegendKey("Never given", Orange, PathEffect.dashPathEffect(floatArrayOf(10f, 7f)))
            LegendKey("Unknown", Mute, PathEffect.dashPathEffect(floatArrayOf(2f, 7f)))
        }

        Spacer(Modifier.height(14.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(companies, key = { it.brand }) { company ->
                StampCard(
                    brand = company.brand,
                    header = company.latestHeader,
                    style = styleForBrand(hasStamp = false, types = company.types)
                )
            }
        }
    }
}

private data class Company(val brand: String, val latestHeader: String, val types: List<SenderType>)

@Composable
private fun LegendKey(label: String, color: Color, effect: PathEffect?) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier.size(width = 14.dp, height = 10.dp).drawBehind {
                drawRoundRect(
                    color = color,
                    cornerRadius = CornerRadius(2.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx(), pathEffect = effect)
                )
            }
        )
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Ink3)
    }
}
