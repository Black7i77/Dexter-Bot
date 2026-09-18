package com.black7i77.dexterbot.model

enum class TriggerType {
    MANUAL,
    POWER_CONNECTED,
    POWER_DISCONNECTED,
    BATTERY_BELOW,
    DAILY_TIME
}

enum class ActionType {
    NOTIFY,
    VIBRATE,
    MEDIA_VOLUME,
    OPEN_WIFI_SETTINGS,
    OPEN_BLUETOOTH_SETTINGS,
    OPEN_BATTERY_SAVER_SETTINGS
}

data class TriggerSpec(
    val type: TriggerType,
    val threshold: Int? = null,
    val hour: Int? = null,
    val minute: Int? = null
)

data class ActionSpec(
    val type: ActionType,
    val text: String = "",
    val value: Int? = null
)

data class AutomationFlow(
    val id: Long,
    val name: String,
    val trigger: TriggerSpec,
    val actions: List<ActionSpec>,
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class RunRecord(
    val id: Long,
    val flowId: Long?,
    val label: String,
    val timestamp: Long,
    val success: Boolean,
    val detail: String
)

data class ParsedAutomation(
    val name: String,
    val trigger: TriggerSpec,
    val actions: List<ActionSpec>,
    val summary: String
)
