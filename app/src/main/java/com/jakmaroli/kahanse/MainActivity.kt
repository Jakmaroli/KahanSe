package com.jakmaroli.kahanse

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.jakmaroli.kahanse.data.SmsReader
import com.jakmaroli.kahanse.ui.theme.KahanSeTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KahanSeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(Modifier.padding(innerPadding)) {
                        SmsGate {
                            lifecycleScope.launch(Dispatchers.IO) {
                                val senders = SmsReader.readSenders(applicationContext)
                                Log.e("KahanSe", "Distinct senders: ${senders.size}")
                                senders.forEach { parsed ->
                                    Log.e("KahanSe", "${parsed.brand ?: "—"} · ${parsed.type}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun SmsGate(onGranted: () -> Unit) {
    val perm = rememberPermissionState(android.Manifest.permission.READ_SMS)
    if (perm.status.isGranted) {
        LaunchedEffect(Unit) {
            Log.e("KahanSe", "gate: granted branch, calling onGranted")
            onGranted()
        }
        Text("Reading your inbox…")
    } else {
        Column(Modifier.padding(24.dp)) {
            Text("KahanSe reads your SMS inbox on your phone to find which companies have your number. Nothing is uploaded.")
            Spacer(Modifier.height(16.dp))
            Button(onClick = { perm.launchPermissionRequest() }) { Text("Allow") }
        }
    }
}
