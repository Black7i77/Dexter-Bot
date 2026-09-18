package com.black7i77.dexterbot.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.ToggleOff
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.black7i77.dexterbot.engine.BotParser
import com.black7i77.dexterbot.model.AutomationFlow
import com.black7i77.dexterbot.model.RunRecord
import com.black7i77.dexterbot.model.TriggerType
import java.text.DateFormat
import java.util.Date

@Composable
fun DexterBotApp(vm: DexterBotViewModel = viewModel()) {
    val flows by vm.flows.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val preview by vm.preview.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(tab == 0, { tab = 0 }, { Icon(Icons.Default.SmartToy, null) }, label = { Text("Bot") })
                NavigationBarItem(tab == 1, { tab = 1 }, { Icon(Icons.Default.Bolt, null) }, label = { Text("Automations") })
                NavigationBarItem(tab == 2, { tab = 2; vm.refreshHistory() }, { Icon(Icons.Default.History, null) }, label = { Text("History") })
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                0 -> BotScreen(message, preview, vm::parse, vm::savePreview)
                1 -> AutomationsScreen(flows, vm::runNow, vm::toggle, vm::delete)
                else -> HistoryScreen(history, vm::clearHistory)
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.SmartToy, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(10.dp))
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        Text(subtitle, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .68f))
    }
}

@Composable
private fun BotScreen(
    message: String,
    preview: com.black7i77.dexterbot.model.ParsedAutomation?,
    onParse: (String) -> Unit,
    onSave: (String) -> Unit
) {
    var command by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Header("DEXTER BOT", "Tell Dexter what you want the phone to automate.") }
        item {
            Column(Modifier.padding(horizontal = 20.dp)) {
                OutlinedTextField(
                    value = command,
                    onValueChange = { command = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    label = { Text("What do you want to automate?") },
                    placeholder = { Text("When my battery drops below 20%, remind me to charge the phone") }
                )
                Spacer(Modifier.height(10.dp))
                Button(onClick = { onParse(command) }, enabled = command.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Add, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Build automation")
                }
                Spacer(Modifier.height(8.dp))
                Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
            }
        }
        if (preview != null) {
            item {
                Card(
                    modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text("Automation preview", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(preview.summary)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(name, { name = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Name (optional)") })
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { onSave(name); name = "" }, modifier = Modifier.fillMaxWidth()) { Text("Save automation") }
                    }
                }
            }
        }
        item {
            Column(Modifier.padding(20.dp)) {
                Text("Try these", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("• When I plug in the charger, set media volume to 40% and vibrate\n• Every day at 11 pm remind me to charge the phone\n• When battery drops below 20%, notify me to charge it\n• Open Wi-Fi settings", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .7f))
                Spacer(Modifier.height(10.dp))
                Text("Battery thresholds are checked approximately every 15 minutes. Android may require a tap for settings screens when a workflow runs in the background.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .55f))
            }
        }
    }
}

@Composable
private fun AutomationsScreen(
    flows: List<AutomationFlow>,
    onRun: (AutomationFlow) -> Unit,
    onToggle: (AutomationFlow) -> Unit,
    onDelete: (AutomationFlow) -> Unit
) {
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Header("AUTOMATIONS", "Saved workflows run on this phone. No PC bridge required.") }
        if (flows.isEmpty()) item { Text("No automations yet. Create one from the Bot tab.", modifier = Modifier.padding(20.dp)) }
        items(flows, key = { it.id }) { flow ->
            Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(flow.name, fontWeight = FontWeight.Bold)
                            Text(triggerLabel(flow), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        IconButton(onClick = { onToggle(flow) }) {
                            Icon(if (flow.enabled) Icons.Default.ToggleOn else Icons.Default.ToggleOff, null, tint = if (flow.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                        }
                    }
                    HorizontalDivider(Modifier.padding(vertical = 10.dp))
                    flow.actions.forEach { Text("• ${BotParser.actionLabel(it)}", style = MaterialTheme.typography.bodyMedium) }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { onRun(flow) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.PlayArrow, null)
                            Text("Run now")
                        }
                        IconButton(onClick = { onDelete(flow) }) { Icon(Icons.Default.Delete, null) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun HistoryScreen(history: List<RunRecord>, onClear: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Column {
                Header("RUN HISTORY", "See exactly what Dexter did and whether it worked.")
                if (history.isNotEmpty()) {
                    FilledTonalButton(onClick = onClear, modifier = Modifier.padding(horizontal = 20.dp)) { Text("Clear history") }
                }
            }
        }
        if (history.isEmpty()) item { Text("Nothing has run yet.", modifier = Modifier.padding(20.dp)) }
        items(history, key = { it.id }) { item ->
            Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(item.label, fontWeight = FontWeight.Bold)
                    Text(if (item.success) "SUCCESS" else "FAILED", color = if (item.success) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                    Text(DateFormat.getDateTimeInstance().format(Date(item.timestamp)), style = MaterialTheme.typography.bodySmall)
                    if (item.detail.isNotBlank()) Text(item.detail, modifier = Modifier.padding(top = 6.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

private fun triggerLabel(flow: AutomationFlow): String = when (flow.trigger.type) {
    TriggerType.MANUAL -> "Manual"
    TriggerType.POWER_CONNECTED -> "When charger connects"
    TriggerType.POWER_DISCONNECTED -> "When charger disconnects"
    TriggerType.BATTERY_BELOW -> "Battery ≤ ${flow.trigger.threshold}%"
    TriggerType.DAILY_TIME -> "Daily at %02d:%02d".format(flow.trigger.hour ?: 0, flow.trigger.minute ?: 0)
}
