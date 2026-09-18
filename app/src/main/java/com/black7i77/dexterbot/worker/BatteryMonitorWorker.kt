package com.black7i77.dexterbot.worker

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.black7i77.dexterbot.data.AutomationStore
import com.black7i77.dexterbot.engine.ActionExecutor
import com.black7i77.dexterbot.model.TriggerType

class BatteryMonitorWorker(appContext: Context, params: WorkerParameters) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val battery = applicationContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return Result.retry()
        val level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        if (level < 0 || scale <= 0) return Result.retry()
        val percent = (level * 100 / scale).coerceIn(0, 100)

        val store = AutomationStore(applicationContext)
        store.loadFlows().filter { it.enabled && it.trigger.type == TriggerType.BATTERY_BELOW }.forEach { flow ->
            val threshold = flow.trigger.threshold ?: 20
            val below = percent <= threshold
            val wasBelow = store.getBatteryWasBelow(flow.id)
            if (below && !wasBelow) ActionExecutor.runFlow(applicationContext, flow, allowUi = false)
            store.setBatteryWasBelow(flow.id, below)
        }
        return Result.success()
    }
}
