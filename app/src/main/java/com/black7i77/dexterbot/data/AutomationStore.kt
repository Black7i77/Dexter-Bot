package com.black7i77.dexterbot.data

import android.content.Context
import com.black7i77.dexterbot.model.ActionSpec
import com.black7i77.dexterbot.model.ActionType
import com.black7i77.dexterbot.model.AutomationFlow
import com.black7i77.dexterbot.model.RunRecord
import com.black7i77.dexterbot.model.TriggerSpec
import com.black7i77.dexterbot.model.TriggerType
import org.json.JSONArray
import org.json.JSONObject

class AutomationStore(context: Context) {
    private val prefs = context.getSharedPreferences("dexter_bot", Context.MODE_PRIVATE)

    fun loadFlows(): List<AutomationFlow> = runCatching {
        val raw = prefs.getString("flows", "[]") ?: "[]"
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) add(flowFromJson(arr.getJSONObject(i)))
        }
    }.getOrDefault(emptyList())

    fun saveFlows(flows: List<AutomationFlow>) {
        val arr = JSONArray()
        flows.forEach { arr.put(flowToJson(it)) }
        prefs.edit().putString("flows", arr.toString()).apply()
    }

    fun loadHistory(): List<RunRecord> = runCatching {
        val raw = prefs.getString("history", "[]") ?: "[]"
        val arr = JSONArray(raw)
        buildList {
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(
                    RunRecord(
                        id = o.getLong("id"),
                        flowId = if (o.isNull("flowId")) null else o.getLong("flowId"),
                        label = o.getString("label"),
                        timestamp = o.getLong("timestamp"),
                        success = o.getBoolean("success"),
                        detail = o.getString("detail")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())

    fun saveHistory(history: List<RunRecord>) {
        val arr = JSONArray()
        history.take(100).forEach { r ->
            arr.put(JSONObject().apply {
                put("id", r.id)
                if (r.flowId == null) put("flowId", JSONObject.NULL) else put("flowId", r.flowId)
                put("label", r.label)
                put("timestamp", r.timestamp)
                put("success", r.success)
                put("detail", r.detail)
            })
        }
        prefs.edit().putString("history", arr.toString()).apply()
    }

    fun appendHistory(record: RunRecord) {
        saveHistory(listOf(record) + loadHistory())
    }

    fun getBatteryWasBelow(flowId: Long): Boolean = prefs.getBoolean("battery_below_$flowId", false)

    fun setBatteryWasBelow(flowId: Long, value: Boolean) {
        prefs.edit().putBoolean("battery_below_$flowId", value).apply()
    }

    private fun flowToJson(flow: AutomationFlow): JSONObject = JSONObject().apply {
        put("id", flow.id)
        put("name", flow.name)
        put("enabled", flow.enabled)
        put("createdAt", flow.createdAt)
        put("trigger", JSONObject().apply {
            put("type", flow.trigger.type.name)
            put("threshold", flow.trigger.threshold ?: JSONObject.NULL)
            put("hour", flow.trigger.hour ?: JSONObject.NULL)
            put("minute", flow.trigger.minute ?: JSONObject.NULL)
        })
        put("actions", JSONArray().apply {
            flow.actions.forEach { a ->
                put(JSONObject().apply {
                    put("type", a.type.name)
                    put("text", a.text)
                    put("value", a.value ?: JSONObject.NULL)
                })
            }
        })
    }

    private fun flowFromJson(o: JSONObject): AutomationFlow {
        val t = o.getJSONObject("trigger")
        val actions = o.getJSONArray("actions")
        return AutomationFlow(
            id = o.getLong("id"),
            name = o.getString("name"),
            enabled = o.optBoolean("enabled", true),
            createdAt = o.optLong("createdAt", 0L),
            trigger = TriggerSpec(
                type = TriggerType.valueOf(t.getString("type")),
                threshold = t.optIntOrNull("threshold"),
                hour = t.optIntOrNull("hour"),
                minute = t.optIntOrNull("minute")
            ),
            actions = buildList {
                for (i in 0 until actions.length()) {
                    val a = actions.getJSONObject(i)
                    add(ActionSpec(ActionType.valueOf(a.getString("type")), a.optString("text", ""), a.optIntOrNull("value")))
                }
            }
        )
    }
}

private fun JSONObject.optIntOrNull(key: String): Int? = if (!has(key) || isNull(key)) null else getInt(key)
