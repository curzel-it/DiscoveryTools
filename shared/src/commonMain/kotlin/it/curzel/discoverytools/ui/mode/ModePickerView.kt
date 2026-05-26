package it.curzel.discoverytools.ui.mode

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.curzel.discoverytools.ui.Mode

@Composable
fun ModePickerView(onPick: (Mode) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("What do you want to discover?", style = MaterialTheme.typography.titleLarge)
        Button(
            onClick = { onPick(Mode.Network) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
        ) { Text("Network discovery") }
        Button(
            onClick = { onPick(Mode.Serial) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
        ) { Text("Serial discovery") }
    }
}
