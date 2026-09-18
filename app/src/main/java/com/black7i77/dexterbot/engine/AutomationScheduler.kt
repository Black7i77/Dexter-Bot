package com.black7i77.dexterbot.engine

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.black7i77.dexterbot.data.AutomationStore
import com.black7i77.dexterbot.model.AutomationFlow
import com.black7i77.dexterbot.model.TriggerType
import com.black7i77.dexterbot.worker.BatteryMonitorWorker
import java.util.Calendar
import java.util.concurrent.TimeUnit

object AutomationScheduler {
    private const val BATTERY_WORK = "dexter-battery-monitor"

    fun rescheduleAll(context: Context) {
        val flows = AutomationStore(context).loadFlows().filter { it.enabled }
        flows.filter { it.trigger.type == TriggerType.DAILY_TIME }.forEach { scheduleDaily(context, it) }
        scheduleBatteryMonitor(context, flows.any { it.trigger.type == TriggerType.BATTERY_BELOW })
    }

    fun scheduleDaily(context: Context, flow: AutomationFlow) {
        val hour = flow.trigger.hour ?: return
        val minute = flow.trigger.minute ?: return
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        val intent = Intent(context, DailyAlarmReceiver::class.java).putExtra("flow_id", flow.id)
        val pending = PendingIntent.getBroadcast(
            context,
            (flow.id and 0x7fffffff).toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarm = context.getSystemService(AlarmManager::class.java)
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pending)
    }

    fun cancelDaily(context: Context, flowId: Long) {
        val pending = PendingIntent.getBroadcast(
            context,
            (flowId and 0x7fffffff).toInt(),
            Intent(context, DailyAlarmReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        context.getSystemService(AlarmManager::class.java).cancel(pending)
        pending.cancel()
    }

    private fun scheduleBatteryMonitor(context: Context, needed: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!needed) {
            wm.cancelUniqueWork(BATTERY_WORK)
            return
        }
        val request = PeriodicWorkRequestBuilder<BatteryMonitorWorker>(15, TimeUnit.MINUTES).build()
        wm.enqueueUniquePeriodicWork(BATTERY_WORK, ExistingPeriodicWorkPolicy.UPDATE, request)
    }
}
