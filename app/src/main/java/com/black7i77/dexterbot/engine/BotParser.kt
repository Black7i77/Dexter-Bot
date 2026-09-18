package com.black7i77.dexterbot.engine

import com.black7i77.dexterbot.model.ActionSpec
import com.black7i77.dexterbot.model.ActionType
import com.black7i77.dexterbot.model.ParsedAutomation
import com.black7i77.dexterbot.model.TriggerSpec
import com.black7i77.dexterbot.model.TriggerType

object BotParser {
    fun parse(input: String): ParsedAutomation? {
        val original = input.trim()
        if (original.isBlank()) return null
        val lower = original.lowercase()

        val trigger = parseTrigger(lower)
        val actions = parseActions(original, lower)
        if (actions.isEmpty()) return null

        val name = when (trigger.type) {
            TriggerType.POWER_CONNECTED -> "Charging routine"
            TriggerType.POWER_DISCONNECTED -> "Unplugged routine"
            TriggerType.BATTERY_BELOW -> "Battery guard"
            TriggerType.DAILY_TIME -> "Daily routine"
            TriggerType.MANUAL -> "Manual routine"
        }

        return ParsedAutomation(name, trigger, actions, buildSummary(trigger, actions))
    }

    private fun parseTrigger(lower: String): TriggerSpec {
        if (Regex("(when|if).*(charging|plugged in|charger connected)").containsMatchIn(lower)) {
            return TriggerSpec(TriggerType.POWER_CONNECTED)
        }
        if (Regex("(when|if).*(unplugged|charging stops|charger disconnected)").containsMatchIn(lower)) {
            return TriggerSpec(TriggerType.POWER_DISCONNECTED)
        }
        val battery = Regex("battery.*(?:below|under|drops? to|less than)\\s*(\\d{1,3})").find(lower)
            ?: Regex("(?:below|under)\\s*(\\d{1,3})%?.*battery").find(lower)
        if (battery != null) {
            val value = battery.groupValues[1].toInt().coerceIn(1, 100)
            return TriggerSpec(TriggerType.BATTERY_BELOW, threshold = value)
        }
        parseTime(lower)?.let { (h, m) -> return TriggerSpec(TriggerType.DAILY_TIME, hour = h, minute = m) }
        return TriggerSpec(TriggerType.MANUAL)
    }

    private fun parseActions(original: String, lower: String): List<ActionSpec> {
        val actions = mutableListOf<ActionSpec>()

        val volume = Regex("(?:media )?volume(?: to| at)?\\s*(\\d{1,3})%?").find(lower)
        if (volume != null) {
            actions += ActionSpec(ActionType.MEDIA_VOLUME, value = volume.groupValues[1].toInt().coerceIn(0, 100))
        }
        if ("vibrate" in lower) actions += ActionSpec(ActionType.VIBRATE)
        if (Regex("open (?:the )?wi[- ]?fi").containsMatchIn(lower)) actions += ActionSpec(ActionType.OPEN_WIFI_SETTINGS)
        if (Regex("open (?:the )?bluetooth").containsMatchIn(lower)) actions += ActionSpec(ActionType.OPEN_BLUETOOTH_SETTINGS)
        if ("battery saver" in lower || "power saver" in lower) actions += ActionSpec(ActionType.OPEN_BATTERY_SAVER_SETTINGS)

        val reminder = Regex("remind me(?: to)?\\s+(.+)", RegexOption.IGNORE_CASE).find(original)
        val notify = Regex("notify me(?: that| to)?\\s+(.+)", RegexOption.IGNORE_CASE).find(original)
        val message = reminder?.groupValues?.getOrNull(1)?.trim()?.trimEnd('.')
            ?: notify?.groupValues?.getOrNull(1)?.trim()?.trimEnd('.')
        if (!message.isNullOrBlank()) actions += ActionSpec(ActionType.NOTIFY, text = message)

        if (actions.isEmpty()) {
            actions += ActionSpec(ActionType.NOTIFY, text = original)
        }
        return actions.distinctBy { Triple(it.type, it.text, it.value) }
    }

    private fun parseTime(lower: String): Pair<Int, Int>? {
        val match = Regex("(?:every day |daily )?at\\s+(\\d{1,2})(?::(\\d{2}))?\\s*(am|pm)?").find(lower) ?: return null
        var hour = match.groupValues[1].toInt()
        val minute = match.groupValues[2].ifBlank { "0" }.toInt().coerceIn(0, 59)
        when (match.groupValues[3]) {
            "pm" -> if (hour in 1..11) hour += 12
            "am" -> if (hour == 12) hour = 0
        }
        if (hour !in 0..23) return null
        return hour to minute
    }

    private fun buildSummary(trigger: TriggerSpec, actions: List<ActionSpec>): String {
        val whenText = when (trigger.type) {
            TriggerType.MANUAL -> "When you press Run"
            TriggerType.POWER_CONNECTED -> "When power is connected"
            TriggerType.POWER_DISCONNECTED -> "When power is disconnected"
            TriggerType.BATTERY_BELOW -> "When battery drops to ${trigger.threshold}% or lower (checked about every 15 minutes)"
            TriggerType.DAILY_TIME -> "Every day at %02d:%02d".format(trigger.hour ?: 0, trigger.minute ?: 0)
        }
        val actionText = actions.joinToString(" → ") { actionLabel(it) }
        return "$whenText → $actionText"
    }

    fun actionLabel(action: ActionSpec): String = when (action.type) {
        ActionType.NOTIFY -> "Notify: ${action.text}"
        ActionType.VIBRATE -> "Vibrate"
        ActionType.MEDIA_VOLUME -> "Media volume ${action.value}%"
        ActionType.OPEN_WIFI_SETTINGS -> "Open Wi-Fi settings"
        ActionType.OPEN_BLUETOOTH_SETTINGS -> "Open Bluetooth settings"
        ActionType.OPEN_BATTERY_SAVER_SETTINGS -> "Open battery saver settings"
    }
}
