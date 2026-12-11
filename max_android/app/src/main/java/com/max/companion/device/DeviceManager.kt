package com.max.companion.device

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.util.Log

class DeviceManager(private val context: Context) {

    fun executeAction(action: String, params: Map<String, String>) {
        try {
            when (action) {
                "set_alarm" -> {
                    val hour = params["hour"]?.toIntOrNull() ?: return
                    val minute = params["minute"]?.toIntOrNull() ?: 0
                    val message = params["message"] ?: "Max Alarm"
                    
                    val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                        putExtra(AlarmClock.EXTRA_HOUR, hour)
                        putExtra(AlarmClock.EXTRA_MINUTES, minute)
                        putExtra(AlarmClock.EXTRA_MESSAGE, message)
                        putExtra(AlarmClock.EXTRA_SKIP_UI, true)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                }
                "open_app" -> {
                    val packageName = params["package_name"] ?: return
                    val intent = context.packageManager.getLaunchIntentForPackage(packageName)
                    if (intent != null) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                    } else {
                        Log.e("DeviceManager", "App not found: $packageName")
                    }
                }
                "send_sms" -> {
                    val phoneNumber = params["phone_number"] ?: return
                    val message = params["message"] ?: return
                    
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("smsto:$phoneNumber")
                        putExtra("sms_body", message)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                }
                else -> {
                    Log.w("DeviceManager", "Unknown action: $action")
                }
            }
        } catch (e: Exception) {
            Log.e("DeviceManager", "Failed to execute action: $action", e)
        }
    }
}
