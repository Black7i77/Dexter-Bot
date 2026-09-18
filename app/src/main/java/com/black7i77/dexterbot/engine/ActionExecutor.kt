package com.black7i77.dexterbot.engine

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import com.black7i77.dexterbot.data.AutomationStore
import com.black7i77.dexterbot.model.ActionSpec
import com.black7i77.dexterbot.model.ActionType
import com.black7i77.dexterbot.model.AutomationFlow
import com.black7i77.dexterbot.model.RunRecord

object ActionExecutor {
    fun runFlow(context: Context, flow: AutomationFlow, allowUi: Boolean): RunRecord {
        val details = mutableListOf<String>()
        var success = true
        flow.actions.forEach { action ->
            runCatching { execute(context, flow.name, action, allowUi) }
                .onSuccess { details += it }
                .onFailure {
                    success = false
                    details += "${action.type}: ${it.message ?: "failed"}"
                }
        }
        val record = RunRecord(
            id = System.currentTimeMillis(),
            flowId = flow.id,
            label = flow.name,
            timestamp = System.currentTimeMillis(),
            success = success,
            detail = details.joinToString("\n")
        )
        AutomationStore(context).appendHistory(record)
        return record
    }

    private fun execute(context: Context, flowName: String, action: ActionSpec, allowUi: Boolean): String {
        return when (action.type) {
            ActionType.NOTIFY -> {
                NotificationHelper.notify(context, flowName, action.text.ifBlank { "Dexter Bot automation ran" })
                "Notification sent"
            }
            ActionType.VIBRATE -> {
                val vibrator = if (Build.VERSION.SDK_INT >= 31) {
                    context.getSystemService(VibratorManager::class.java).defaultVibrator
                } else {
                    @Suppress("DEPRECATION") context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                }
                if (Build.VERSION.SDK_INT >= 26) vibrator.vibrate(VibrationEffect.createOneShot(350, VibrationEffect.DEFAULT_AMPLITUDE))
                else @Suppress("DEPRECATION") vibrator.vibrate(350)
                "Vibrated"
            }
            ActionType.MEDIA_VOLUME -> {
                val audio = context.getSystemService(AudioManager::class.java)
                val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                val percent = (action.value ?: 50).coerceIn(0, 100)
                val target = ((max * percent) / 100.0).toInt().coerceIn(0, max)
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
                "Media volume set to $percent%"
            }
            ActionType.OPEN_WIFI_SETTINGS -> handleSettings(context, flowName, "Wi-Fi settings", Intent(Settings.ACTION_WIFI_SETTINGS), allowUi)
            ActionType.OPEN_BLUETOOTH_SETTINGS -> handleSettings(context, flowName, "Bluetooth settings", Intent(Settings.ACTION_BLUETOOTH_SETTINGS), allowUi)
            ActionType.OPEN_BATTERY_SAVER_SETTINGS -> handleSettings(context, flowName, "Battery saver settings", Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS), allowUi)
        }
    }

    private fun handleSettings(context: Context, flowName: String, label: String, intent: Intent, allowUi: Boolean): String {
        return if (allowUi) {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            "Opened $label"
        } else {
            NotificationHelper.notify(context, flowName, "Tap to open $label", intent)
            "$label requires a tap; notification posted"
        }
    }
}
