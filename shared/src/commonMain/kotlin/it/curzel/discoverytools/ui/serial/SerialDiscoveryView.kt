package it.curzel.discoverytools.ui.serial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import it.curzel.discoverytools.serial.SerialConfig

@Composable
fun SerialDiscoveryView(
    vm: SerialDiscoveryViewModel = viewModel { SerialDiscoveryViewModel() },
) {
    val state by vm.state.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Ports", modifier = Modifier.weight(1f))
            OutlinedButton(onClick = vm::refreshPorts) { Text("Refresh") }
        }
        if (state.ports.isEmpty()) {
            Text("No serial ports detected.")
        } else {
            state.ports.forEach { port ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = port.systemName in state.selectedPorts,
                        onCheckedChange = { vm.togglePort(port) },
                    )
                    Text(port.displayName, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        OutlinedTextField(
            value = state.payloadText,
            onValueChange = vm::updatePayload,
            label = { Text("Probe payload (hex, e.g. AA BB CC)") },
            isError = state.payloadText.isNotBlank() && !state.payloadValid,
            supportingText = {
                if (state.payloadText.isNotBlank() && !state.payloadValid) Text("Invalid hex")
            },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = state.expectedText,
            onValueChange = vm::updateExpected,
            label = { Text("Expected response contains (hex, optional)") },
            isError = !state.expectedValid,
            supportingText = {
                if (!state.expectedValid) Text("Invalid hex")
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AutoPicker(
                label = "Baud",
                selected = state.baudRate?.toString(),
                options = SerialConfig.allBaudRates.map { it to it.toString() },
                onSelect = vm::setBaudRate,
                modifier = Modifier.weight(1f),
            )
            AutoPicker(
                label = "Data",
                selected = state.dataBits?.toString(),
                options = SerialConfig.allDataBits.map { it to it.toString() },
                onSelect = vm::setDataBits,
                modifier = Modifier.weight(1f),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AutoPicker(
                label = "Parity",
                selected = state.parity?.name,
                options = SerialConfig.allParities.map { it to it.name },
                onSelect = vm::setParity,
                modifier = Modifier.weight(1f),
            )
            AutoPicker(
                label = "Stop",
                selected = state.stopBits?.toString(),
                options = SerialConfig.allStopBits.map { it to it.toString() },
                onSelect = vm::setStopBits,
                modifier = Modifier.weight(1f),
            )
        }
        Text("Will try ${state.configs.size} configuration(s) per port")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = vm::scan,
                enabled = state.canScan,
                modifier = Modifier.weight(1f),
            ) { Text(if (state.running) "Scanning…" else "Scan") }
            OutlinedButton(
                onClick = vm::stop,
                enabled = state.running,
                modifier = Modifier.weight(1f),
            ) { Text("Stop") }
        }
        state.error?.let { Text("Error: $it") }
        Text("Replies (${state.replies.size})")
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(state.replies) { reply ->
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text("${reply.port.systemName}  @${reply.config}")
                    Text(reply.asHex().take(200))
                }
            }
        }
    }
}

@Composable
private fun <T> AutoPicker(
    label: String,
    selected: String?,
    options: List<Pair<T, String>>,
    onSelect: (T?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val text = selected ?: "Auto"
    Column(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("$label: $text")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Auto") },
                onClick = { onSelect(null); expanded = false },
            )
            options.forEach { (value, display) ->
                DropdownMenuItem(
                    text = { Text(display) },
                    onClick = { onSelect(value); expanded = false },
                )
            }
        }
    }
}
