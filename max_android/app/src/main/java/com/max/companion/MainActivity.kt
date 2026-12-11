package com.max.companion

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.max.companion.ui.MaxCompanionTheme
import com.max.companion.voice.VoiceManager
import com.max.companion.device.DeviceManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.max.companion.brain.MaxDatabase
import com.max.companion.brain.LLMEngine
import io.github.sceneview.node.ModelNode
import io.github.sceneview.node.Node
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberNodes
import io.github.sceneview.Scene

class MainActivity : ComponentActivity() {

    private lateinit var voiceManager: VoiceManager
    private lateinit var deviceManager: DeviceManager
    private lateinit var llmEngine: LLMEngine
    
    // UI States
    private val recognizedText = mutableStateOf("Listening...")
    private val maxResponseText = mutableStateOf("Ready.")
    private val isRecording = mutableStateOf(false)
    private val isSpeaking = mutableStateOf(false)

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (isGranted) {
                // Permission granted
            } else {
                maxResponseText.value = "Microphone permission is required."
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Managers
        deviceManager = DeviceManager(this)
        val database = MaxDatabase.getDatabase(this)
        llmEngine = LLMEngine(this, database)
        
        voiceManager = VoiceManager(
            context = this,
            onTextRecognized = { text ->
                recognizedText.value = text
                isRecording.value = false
                processInputWithBrain(text)
            },
            onSpeechStarted = {
                isSpeaking.value = true
            },
            onSpeechEnded = {
                isSpeaking.value = false
            }
        )

        // Request audio permissions
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }

        setContent {
            MaxCompanionTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MaxScreen()
                }
            }
        }
    }

    private fun processInputWithBrain(input: String) {
        maxResponseText.value = "Thinking..."
        
        CoroutineScope(Dispatchers.Main).launch {
            // Run offline LLM
            val aiResponse = llmEngine.generateResponse(input)
            
            // Basic JSON parser to extract actions from the end of the text
            val jsonStart = aiResponse.indexOf("{")
            val spokenText = if (jsonStart != -1) aiResponse.substring(0, jsonStart).trim() else aiResponse
            
            maxResponseText.value = spokenText
            voiceManager.speak(spokenText)
            
            // Execute Action if JSON exists
            if (jsonStart != -1) {
                try {
                    val jsonString = aiResponse.substring(jsonStart)
                    // In a real app, use Gson/Moshi to parse the JSON string
                    // This is a naive extraction for demonstration
                    if (jsonString.contains("set_alarm")) {
                         deviceManager.executeAction("set_alarm", mapOf("hour" to "7", "minute" to "0", "message" to "Max Alarm"))
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    @Composable
    fun MaxScreen() {
        val recording by isRecording
        val speaking by isSpeaking

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 3D Avatar Rendering Space (Phase 3)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                // We use AndroidView to embed standard Sceneview if sceneview-compose is tricky,
                // but assuming sceneview-compose is imported correctly:
                val engine = rememberEngine()
                val modelLoader = rememberModelLoader(engine)
                val modelNode = remember {
                    try {
                        ModelNode(
                            modelInstance = modelLoader.createModelInstance(
                                assetFileLocation = "Max_model.glb.glb"
                            ),
                            scaleToUnits = 1.0f
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }
                Scene(
                    modifier = Modifier.fillMaxSize(),
                    engine = engine,
                    modelLoader = modelLoader,
                    childNodes = rememberNodes {
                        if (modelNode != null) {
                            add(modelNode)
                        }
                    },
                    onViewUpdated = {
                        cameraNode.position = io.github.sceneview.math.Position(x = 0.0f, y = 1.0f, z = 3.0f)
                    }
                )

                if (speaking) {
                    Text(
                        text = "Max is speaking (LipSync Active)",
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.TopCenter).padding(16.dp)
                    )
                }
            }

            // Subtitles / Response text
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (recording) recognizedText.value else maxResponseText.value,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Voice Control Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                FloatingActionButton(
                    onClick = {
                        if (recording) {
                            voiceManager.stopListening()
                            isRecording.value = false
                        } else {
                            recognizedText.value = "Listening..."
                            isRecording.value = true
                            voiceManager.startListening()
                        }
                    },
                    modifier = Modifier.size(72.dp).clip(CircleShape),
                    containerColor = if (recording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Speak to Max",
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        voiceManager.destroy()
    }
}
