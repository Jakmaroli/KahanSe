package com.jakmaroli.kahanse

import android.os.Bundle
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.jakmaroli.kahanse.data.SmsReader
import com.jakmaroli.kahanse.ui.PassportScreen
import com.jakmaroli.kahanse.ui.theme.KahanSeTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KahanSeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(Modifier.padding(innerPadding)) {
                        SmsGate()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun SmsGate() {
    val perm = rememberPermissionState(android.Manifest.permission.READ_SMS)
    if (perm.status.isGranted) {
        val context = LocalContext.current
        var ready by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            withContext(Dispatchers.IO) { SmsReader.readAndPersist(context.applicationContext) }
            ready = true
        }
        if (ready) PassportScreen() else Text("Reading your inbox…", Modifier.padding(24.dp))
    } else {
        Column(Modifier.padding(24.dp)) {
            Text("KahanSe reads your SMS inbox on your phone to find which companies have your number. Nothing is uploaded.")
            Spacer(Modifier.height(16.dp))
            Button(onClick = { perm.launchPermissionRequest() }) { Text("Allow") }
        }
    }
}
