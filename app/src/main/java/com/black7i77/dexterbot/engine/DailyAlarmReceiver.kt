package com.black7i77.dexterbot.engine

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.black7i77.dexterbot.data.AutomationStore

class DailyAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("flow_id", -1L)
        if (id == -1L) return
        val flow = AutomationStore(context).loadFlows().firstOrNull { it.id == id && it.enabled } ?: return
        ActionExecutor.runFlow(context, flow, allowUi = false)
        AutomationScheduler.scheduleDaily(context, flow)
    }
}
