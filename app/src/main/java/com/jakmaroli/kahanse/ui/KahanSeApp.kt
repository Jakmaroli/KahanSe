package com.jakmaroli.kahanse.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jakmaroli.kahanse.ui.components.KsIcons
import com.jakmaroli.kahanse.ui.theme.Card
import com.jakmaroli.kahanse.ui.theme.Ink
import com.jakmaroli.kahanse.ui.theme.Ink3
import com.jakmaroli.kahanse.ui.theme.OrangeDk
import com.jakmaroli.kahanse.ui.theme.OrangeTt
import com.jakmaroli.kahanse.ui.theme.Paper
import com.jakmaroli.kahanse.ui.theme.PlexSans

private data class TopTab(val route: String, val label: String, val icon: ImageVector)

private val topTabs = listOf(
    TopTab("passport", "Passport", KsIcons.Passport),
    TopTab("calls", "Calls", KsIcons.Phone),
    TopTab("reports", "Reports", KsIcons.Flag)
)

/**
 * The app after first run: three tabs (Passport, Calls, Reports) and the screens they open.
 * [onLogStamp] persists a disclosure (place, matched brand or null) to the Stamp table; the
 * matched brand then turns blue on the passport.
 */
@Composable
fun KahanSeApp(
    companies: List<Company>,
    onLogStamp: (String, String?) -> Unit = { _, _ -> },
    logRequest: Int = 0
) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    var reportFor by rememberSaveable { mutableStateOf<String?>(null) }
    var logging by rememberSaveable { mutableStateOf(false) }

    // The Quick Settings tile bumps logRequest; open the log sheet when it changes.
    LaunchedEffect(logRequest) { if (logRequest > 0) logging = true }

    Scaffold(
        containerColor = Paper,
        bottomBar = {
            if (topTabs.any { it.route == route }) {
                NavigationBar(containerColor = Card) {
                    topTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label, fontFamily = PlexSans, fontWeight = FontWeight.SemiBold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = OrangeDk, selectedTextColor = Ink,
                                unselectedIconColor = Ink3, unselectedTextColor = Ink3,
                                indicatorColor = OrangeTt
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = "passport", modifier = Modifier.padding(padding)) {
            composable("passport") {
                PassportScreen(
                    companies,
                    onSeeAll = { nav.navigate("all") },
                    onOpenCase = { nav.navigate("case/$it") },
                    onAddStamp = { logging = true }
                )
            }
            composable("calls") {
                CallsScreen(onOpenCase = { nav.navigate("case/$it") }, onTag = { nav.navigate("tag") })
            }
            composable("reports") { ReportsScreen(onOpen = { nav.navigate("journey/$it") }) }
            composable("all") { AllStampsScreen(companies, onBack = { nav.popBackStack() }, onAddStamp = { logging = true }) }
            composable("tag") {
                TagScreen(
                    onClose = { nav.popBackStack() },
                    onTagged = { nav.navigate("case/gharwala") { popUpTo("tag") { inclusive = true } } }
                )
            }
            composable("case/{id}") { e ->
                val id = e.arguments?.getString("id") ?: "gharwala"
                CaseScreen(id, onBack = { nav.popBackStack() }, onReport = { reportFor = id })
            }
            composable("journey/{id}") { JourneyScreen(onBack = { nav.popBackStack() }) }
        }
        reportFor?.let { id -> ReportSheet(id, onDismiss = { reportFor = null }) }
        if (logging) {
            LogStampSheet(
                companies = companies,
                onDismiss = { logging = false },
                onSave = { place, brand -> onLogStamp(place, brand); logging = false }
            )
        }
    }
}
