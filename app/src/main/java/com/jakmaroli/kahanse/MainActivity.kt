package com.jakmaroli.kahanse

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.jakmaroli.kahanse.data.DemoData
import com.jakmaroli.kahanse.data.KahanSeDatabase
import com.jakmaroli.kahanse.data.SmsReader
import com.jakmaroli.kahanse.data.StampEntity
import com.jakmaroli.kahanse.linker.leakGuesses
import com.jakmaroli.kahanse.ui.FirstRunScreen
import com.jakmaroli.kahanse.ui.KahanSeApp
import com.jakmaroli.kahanse.ui.StampStyle
import com.jakmaroli.kahanse.ui.companiesFrom
import com.jakmaroli.kahanse.ui.components.AppMark
import com.jakmaroli.kahanse.ui.components.BigAction
import com.jakmaroli.kahanse.ui.theme.Ink
import com.jakmaroli.kahanse.ui.theme.Ink3
import com.jakmaroli.kahanse.ui.theme.KahanSeTheme
import com.jakmaroli.kahanse.ui.theme.Paper
import com.jakmaroli.kahanse.ui.theme.PlexCond
import com.jakmaroli.kahanse.ui.theme.PlexSans
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    // Bumped each time the Quick Settings tile asks to log, so repeated taps re-open the sheet.
    private val logRequest = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (intent?.getStringExtra(EXTRA_ACTION) == ACTION_LOG_STAMP) logRequest.intValue++
        setContent {
            KahanSeTheme {
                Box(Modifier.fillMaxSize().background(Paper)) {
                    SmsGate(logRequest.intValue)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getStringExtra(EXTRA_ACTION) == ACTION_LOG_STAMP) logRequest.intValue++
    }

    companion object {
        const val EXTRA_ACTION = "com.jakmaroli.kahanse.ACTION"
        const val ACTION_LOG_STAMP = "log_stamp"
    }
}

private const val PREFS = "kahanse"
private const val FIRST_RUN_DONE = "first_run_done"
private const val DEMO_DATA_ON = "demo_data_on"
private const val MONTH_MS = 30L * 24 * 60 * 60 * 1000

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun SmsGate(logRequest: Int = 0) {
    val perm = rememberPermissionState(android.Manifest.permission.READ_SMS)
    if (perm.status.isGranted) {
        Home(logRequest)
    } else {
        Onboarding(onAllow = { perm.launchPermissionRequest() })
    }
}

@Composable
private fun Home(logRequest: Int = 0) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    val db = remember { KahanSeDatabase.get(context) }
    val rows by db.senderDao().observeAll().collectAsState(initial = emptyList())
    val stampedBrands by db.stampDao().observeStampedBrands().collectAsState(initial = emptyList())
    val stamps by db.stampDao().observeAll().collectAsState(initial = emptyList())
    // A logged stamp (its brand) is the only thing that turns a company blue.
    val companies = remember(rows, stampedBrands) { companiesFrom(rows, stampedBrands.toSet()) }
    var imported by remember { mutableStateOf(false) }
    var firstRunDone by remember { mutableStateOf(prefs.getBoolean(FIRST_RUN_DONE, false)) }
    var demoOn by remember { mutableStateOf(prefs.getBoolean(DEMO_DATA_ON, false)) }

    // The leak guess: for each never-given brand, the logged disclosure most likely behind its ads.
    val guesses = remember(companies, stamps) {
        leakGuesses(
            companies.filter { it.style == StampStyle.NeverGiven }.map { it.brand to it.firstSeen },
            stamps
        )
    }

    val logStamp: (String, String?) -> Unit = { place, brand ->
        scope.launch(Dispatchers.IO) {
            db.stampDao().insert(
                StampEntity(place = place, brand = brand, givenAt = System.currentTimeMillis(), source = "tile")
            )
        }
    }
    val toggleDemo: (Boolean) -> Unit = { on ->
        demoOn = on
        prefs.edit().putBoolean(DEMO_DATA_ON, on).apply()
        scope.launch(Dispatchers.IO) {
            if (on) db.stampDao().insertAll(DemoData.seedStamps(companies)) else db.stampDao().clearDemo()
        }
    }

    // Read the inbox once per launch; the passport updates from Room as rows land.
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) { SmsReader.readAndPersist(context.applicationContext) }
        imported = true
    }

    when {
        firstRunDone -> KahanSeApp(
            companies,
            onLogStamp = logStamp,
            logRequest = logRequest,
            leakGuesses = guesses,
            demoOn = demoOn,
            onToggleDemo = toggleDemo
        )
        !imported -> Reading()
        else -> {
            val oldest = rows.minOfOrNull { it.firstSeen } ?: System.currentTimeMillis()
            val months = ((System.currentTimeMillis() - oldest) / MONTH_MS).toInt().coerceAtLeast(1)
            FirstRunScreen(companies, months, onDone = {
                prefs.edit().putBoolean(FIRST_RUN_DONE, true).apply()
                firstRunDone = true
            })
        }
    }
}

@Composable
private fun Reading() {
    Box(Modifier.fillMaxSize().statusBarsPadding().padding(24.dp), contentAlignment = Alignment.Center) {
        Text("Reading your inbox…", color = Ink3, fontFamily = PlexSans, fontSize = 17.sp)
    }
}

/** SMS permission (Task 4), in the V3 colours: what KahanSe reads and what stays on the phone. */
@Composable
private fun Onboarding(onAllow: () -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp)) {
        AppMark()
        Spacer(Modifier.height(40.dp))
        Text("कहाँ से?", color = Ink3, fontFamily = com.jakmaroli.kahanse.ui.theme.PlexDeva, fontSize = 20.sp)
        Text(
            "Find out which companies have your number.",
            color = Ink, fontFamily = PlexCond, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 44.sp
        )
        Spacer(Modifier.height(16.dp))
        Text(
            "KahanSe reads the sender names in your SMS inbox, on this phone, to see which companies have texted you. Nothing is uploaded.",
            color = Ink3, fontFamily = PlexSans, fontSize = 17.sp, lineHeight = 25.sp
        )
        Spacer(Modifier.weight(1f))
        BigAction("Allow SMS access", onAllow)
    }
}
