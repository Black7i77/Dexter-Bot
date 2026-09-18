package com.black7i77.dexterbot.engine

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.black7i77.dexterbot.data.AutomationStore
import com.black7i77.dexterbot.model.TriggerType

class AutomationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            AutomationScheduler.rescheduleAll(context)
            return
        }
        val trigger = when (intent.action) {
            Intent.ACTION_POWER_CONNECTED -> TriggerType.POWER_CONNECTED
            Intent.ACTION_POWER_DISCONNECTED -> TriggerType.POWER_DISCONNECTED
            else -> return
        }
        AutomationStore(context).loadFlows()
            .filter { it.enabled && it.trigger.type == trigger }
            .forEach { ActionExecutor.runFlow(context, it, allowUi = false) }
    }
}
