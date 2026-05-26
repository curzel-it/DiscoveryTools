package it.curzel.discoverytools.ui.interfaces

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import it.curzel.discoverytools.domain.NetInterface

@Composable
fun InterfacePickerView(
    onNext: (List<NetInterface>) -> Unit,
    vm: InterfacePickerViewModel = viewModel { InterfacePickerViewModel() },
) {
    val state by vm.state.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Pick one or more network interfaces")
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(state.interfaces, key = { it.name }) { iface ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = iface.name in state.selected,
                        onCheckedChange = { vm.toggle(iface) },
                    )
                    Column(modifier = Modifier.padding(start = 8.dp)) {
                        Text(iface.displayName)
                        Text("${iface.ipv4}/${iface.prefixLength}")
                    }
                }
            }
        }
        Button(
            onClick = { onNext(vm.selectedInterfaces()) },
            enabled = state.selected.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Next") }
    }
}
