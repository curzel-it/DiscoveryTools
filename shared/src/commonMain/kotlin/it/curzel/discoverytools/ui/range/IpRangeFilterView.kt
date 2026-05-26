package it.curzel.discoverytools.ui.range

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import it.curzel.discoverytools.domain.IpRange
import it.curzel.discoverytools.domain.NetInterface

@Composable
fun IpRangeFilterView(
    interfaces: List<NetInterface>,
    seed: Map<String, IpRange> = emptyMap(),
    onNext: (Map<String, IpRange>) -> Unit,
) {
    val key = interfaces.joinToString("|") { it.name }
    val vm: IpRangeFilterViewModel = viewModel(key = key) { IpRangeFilterViewModel(interfaces, seed) }
    val state by vm.state.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Set the IP range for each interface")
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(state.rows, key = { it.iface.name }) { row ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(row.iface.displayName, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${row.iface.ipv4}/${row.iface.prefixLength}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = row.startIp,
                            onValueChange = { vm.updateStart(row.iface.name, it) },
                            label = { Text("Start IP") },
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = row.endIp,
                            onValueChange = { vm.updateEnd(row.iface.name, it) },
                            label = { Text("End IP") },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        Button(
            onClick = { onNext(vm.current()) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Next") }
    }
}
