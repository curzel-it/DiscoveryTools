package it.curzel.discoverytools.ui.run

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.domain.DiscoveryTarget

@Composable
fun DiscoveryRunView(
    targets: List<DiscoveryTarget>,
    methods: List<DiscoveryMethod>,
    onRestart: () -> Unit,
    vm: DiscoveryRunViewModel = viewModel { DiscoveryRunViewModel() },
) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(targets, methods) { vm.start(targets, methods) }

    var showStopConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val statusText = when {
            state.running -> "Discovering… ${state.completedUnits}/${state.totalUnits}"
            state.error != null -> "Error: ${state.error}"
            else -> "Done — ${state.results.size} host(s) total"
        }
        Text(statusText, style = MaterialTheme.typography.titleMedium)

        if (state.totalUnits > 0) {
            LinearProgressIndicator(
                progress = { if (state.running) state.progress else 1f },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (state.breakdown.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                state.breakdown.forEach { row ->
                    AssistChip(
                        onClick = {},
                        label = { Text("${row.displayName}: ${row.count}") },
                    )
                }
            }
        }

        Text("Activity", style = MaterialTheme.typography.titleSmall)
        ActivityLog(state.logs, modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp, max = 180.dp))

        Text("Found (${state.results.size})", style = MaterialTheme.typography.titleSmall)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            state.groupedResults.forEach { group ->
                item(key = "header-${group.ifaceId}") {
                    Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 2.dp)) {
                        Text(
                            "${group.ifaceName} (${group.devices.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                "Name",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                "Method",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                itemsIndexed(
                    group.devices,
                    key = { _, d -> "${group.ifaceId}-${d.ip}-${d.port ?: ""}-${d.methodDisplayName}" },
                ) { index, d ->
                    val rowBg = if (index % 2 == 0) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(rowBg)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                d.nameLabel,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = FontFamily.Monospace,
                            )
                            Text(
                                d.methodDisplayName,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        d.payload?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.running) {
                OutlinedButton(
                    onClick = { showStopConfirm = true },
                    modifier = Modifier.weight(1f),
                ) { Text("Stop") }
            } else {
                Button(
                    onClick = onRestart,
                    modifier = Modifier.weight(1f),
                ) { Text("Try again") }
            }
        }
    }

    if (showStopConfirm) {
        AlertDialog(
            onDismissRequest = { showStopConfirm = false },
            title = { Text("Stop discovery?") },
            text = { Text("The current scan will be cancelled. Results found so far will be kept.") },
            confirmButton = {
                TextButton(onClick = {
                    showStopConfirm = false
                    vm.stop()
                }) { Text("Stop") }
            },
            dismissButton = {
                TextButton(onClick = { showStopConfirm = false }) { Text("Keep running") }
            },
        )
    }
}

@Composable
private fun ActivityLog(logs: List<LogLine>, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) listState.animateScrollToItem(logs.lastIndex)
    }
    Box(modifier = modifier) {
        LazyColumn(state = listState) {
            items(logs) { line ->
                Text(
                    line.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 1.dp),
                )
            }
        }
    }
}
