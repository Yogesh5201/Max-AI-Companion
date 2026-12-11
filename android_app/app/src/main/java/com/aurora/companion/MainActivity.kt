package com.aurora.companion

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AuroraCompanionTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AuroraScreen()
                }
            }
        }
    }
}

@Composable
fun AuroraScreen() {
    var isRecording by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Placeholder for Unity View (Unity as a Library)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Text("Unity 3D Character View Here")
        }

        // Controls
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Button(
                onClick = { isRecording = !isRecording },
                modifier = Modifier.size(80.dp)
            ) {
                Text(if (isRecording) "Stop" else "Speak")
            }
        }
    }
}

@Composable
fun AuroraCompanionTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        content = content
    )
}
