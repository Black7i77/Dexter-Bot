package com.black7i77.dexterbot.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.black7i77.dexterbot.data.AutomationStore
import com.black7i77.dexterbot.engine.ActionExecutor
import com.black7i77.dexterbot.engine.AutomationScheduler
import com.black7i77.dexterbot.engine.BotParser
import com.black7i77.dexterbot.model.AutomationFlow
import com.black7i77.dexterbot.model.ParsedAutomation
import com.black7i77.dexterbot.model.RunRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DexterBotViewModel(application: Application) : AndroidViewModel(application) {
    private val store = AutomationStore(application)

    private val _flows = MutableStateFlow(store.loadFlows())
    val flows: StateFlow<List<AutomationFlow>> = _flows.asStateFlow()

    private val _history = MutableStateFlow(store.loadHistory())
    val history: StateFlow<List<RunRecord>> = _history.asStateFlow()

    private val _preview = MutableStateFlow<ParsedAutomation?>(null)
    val preview: StateFlow<ParsedAutomation?> = _preview.asStateFlow()

    private val _message = MutableStateFlow("Ready")
    val message: StateFlow<String> = _message.asStateFlow()

    init { AutomationScheduler.rescheduleAll(application) }

    fun parse(command: String) {
        _preview.value = BotParser.parse(command)
        _message.value = if (_preview.value == null) "I couldn't turn that into an automation yet." else "Automation ready to review"
    }

    fun savePreview(nameOverride: String = "") {
        val p = _preview.value ?: return
        val flow = AutomationFlow(
            id = System.currentTimeMillis(),
            name = nameOverride.trim().ifBlank { p.name },
            trigger = p.trigger,
            actions = p.actions
        )
        _flows.value = listOf(flow) + _flows.value
        store.saveFlows(_flows.value)
        AutomationScheduler.rescheduleAll(getApplication())
        _preview.value = null
        _message.value = "${flow.name} saved"
    }

    fun runNow(flow: AutomationFlow) {
        val record = ActionExecutor.runFlow(getApplication(), flow, allowUi = true)
        _history.value = listOf(record) + _history.value
        _message.value = if (record.success) "${flow.name} ran" else "${flow.name} had an error"
    }

    fun toggle(flow: AutomationFlow) {
        _flows.value = _flows.value.map { if (it.id == flow.id) it.copy(enabled = !it.enabled) else it }
        store.saveFlows(_flows.value)
        AutomationScheduler.rescheduleAll(getApplication())
    }

    fun delete(flow: AutomationFlow) {
        AutomationScheduler.cancelDaily(getApplication(), flow.id)
        _flows.value = _flows.value.filterNot { it.id == flow.id }
        store.saveFlows(_flows.value)
        AutomationScheduler.rescheduleAll(getApplication())
    }

    fun clearHistory() {
        _history.value = emptyList()
        store.saveHistory(emptyList())
    }

    fun refreshHistory() { _history.value = store.loadHistory() }
}
