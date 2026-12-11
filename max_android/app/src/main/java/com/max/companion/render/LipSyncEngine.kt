package com.max.companion.render

import kotlinx.coroutines.delay
import kotlin.random.Random

class LipSyncEngine(private val filamentEngine: FilamentEngine) {

    private var isSpeaking = false

    fun startSpeaking() {
        isSpeaking = true
        // In a real implementation, you would extract audio amplitude from the TTS audio stream.
        // For demonstration, we simulate random mouth movements while speaking.
        simulateMouthMovement()
    }

    fun stopSpeaking() {
        isSpeaking = false
        // Reset mouth to closed position
        filamentEngine.setBlendshapeWeight("jawOpen", 0.0f)
    }

    private fun simulateMouthMovement() {
        Thread {
            while (isSpeaking) {
                // Simulate volume amplitude (0.0 to 1.0)
                val simulatedAmplitude = Random.nextFloat()
                
                // Map amplitude to jaw open weight
                filamentEngine.setBlendshapeWeight("jawOpen", simulatedAmplitude * 0.8f) // max 80% open
                
                try {
                    Thread.sleep(100) // Update every 100ms
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }
            filamentEngine.setBlendshapeWeight("jawOpen", 0.0f)
        }.start()
    }
}
