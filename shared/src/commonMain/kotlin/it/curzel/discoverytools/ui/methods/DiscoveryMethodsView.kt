package it.curzel.discoverytools.ui.methods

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.domain.DiscoveryTarget

private const val HTTP_ID = "http-endpoint"

@Composable
fun DiscoveryMethodsView(
    targets: List<DiscoveryTarget>,
    onNext: (List<DiscoveryMethod>) -> Unit,
    vm: DiscoveryMethodsViewModel = viewModel { DiscoveryMethodsViewModel() },
) {
    val state by vm.state.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Pick one or more discovery methods")
        Text("${targets.size} target(s) selected")
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(state.available, key = { it.id }) { method ->
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = method.id in state.selectedIds,
                            onCheckedChange = { vm.toggle(method) },
                        )
                        Text(method.displayName, modifier = Modifier.padding(start = 8.dp))
                    }
                    if (method.id == HTTP_ID && method.id in state.selectedIds) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 48.dp, top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = state.httpPortText,
                                onValueChange = vm::updateHttpPort,
                                label = { Text("Port") },
                                isError = state.httpPort == null,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = state.httpPath,
                                onValueChange = vm::updateHttpPath,
                                label = { Text("Path (GET)") },
                                isError = state.httpPath.isBlank(),
                                modifier = Modifier.weight(2f),
                            )
                        }
                    }
                }
            }
        }
        Button(
            onClick = { onNext(vm.selectedMethods()) },
            enabled = state.canProceed,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Run discovery") }
    }
}
