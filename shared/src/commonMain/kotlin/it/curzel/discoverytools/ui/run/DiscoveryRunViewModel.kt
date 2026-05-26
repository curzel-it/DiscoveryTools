package it.curzel.discoverytools.ui.run

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.domain.DiscoveryTarget
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LogLine(val text: String)

data class MethodBreakdown(val id: String, val displayName: String, val count: Int)

data class FoundDevice(
    val ifaceId: String,
    val ifaceName: String,
    val ip: String,
    val port: Int?,
    val methodDisplayName: String,
    val payload: String?,
) {
    val nameLabel: String get() = if (port != null) "$ip:$port" else ip
}

data class InterfaceGroup(
    val ifaceId: String,
    val ifaceName: String,
    val devices: List<FoundDevice>,
)

data class DiscoveryRunState(
    val running: Boolean = false,
    val totalUnits: Int = 0,
    val completedUnits: Int = 0,
    val results: List<FoundDevice> = emptyList(),
    val countsBySource: Map<String, Int> = emptyMap(),
    val methodNames: Map<String, String> = emptyMap(),
    val logs: List<LogLine> = emptyList(),
    val error: String? = null,
) {
    val progress: Float
        get() = if (totalUnits == 0) 0f else (completedUnits.toFloat() / totalUnits).coerceIn(0f, 1f)
    val breakdown: List<MethodBreakdown>
        get() = countsBySource.entries
            .map { (id, c) -> MethodBreakdown(id, methodNames[id] ?: id, c) }
            .sortedByDescending { it.count }
    val groupedResults: List<InterfaceGroup>
        get() = results
            .groupBy { it.ifaceId to it.ifaceName }
            .map { (key, devices) -> InterfaceGroup(key.first, key.second, devices) }
}

class DiscoveryRunViewModel(
    private val runDiscovery: RunDiscoveryUseCase = RunDiscoveryUseCase(),
) : ViewModel() {
    private val _state = MutableStateFlow(DiscoveryRunState())
    val state: StateFlow<DiscoveryRunState> = _state.asStateFlow()
    private var job: Job? = null

    fun start(targets: List<DiscoveryTarget>, methods: List<DiscoveryMethod>) {
        if (_state.value.running) return
        val total = targets.sumOf { target -> methods.sumOf { it.unitCount(target) } }
        val methodNames = methods.associate { it.id to it.displayName }
        val zeroCounts = methods.associate { it.id to 0 }
        _state.update {
            DiscoveryRunState(
                running = true,
                totalUnits = total,
                methodNames = methodNames,
                countsBySource = zeroCounts,
                logs = listOf(LogLine("Starting discovery — ${methods.size} method(s) × ${targets.size} target(s)")),
            )
        }
        job = viewModelScope.launch {
            try {
                runDiscovery(targets, methods).collect { event ->
                    when (event) {
                        is DiscoveryEvent.Started -> _state.update {
                            it.copy(logs = it.logs + LogLine("▶ ${event.method.displayName} on ${event.target.iface.displayName}"))
                        }
                        is DiscoveryEvent.Found -> _state.update {
                            val counts = it.countsBySource.toMutableMap()
                            counts[event.method.id] = (counts[event.method.id] ?: 0) + 1
                            val device = FoundDevice(
                                ifaceId = event.target.iface.name,
                                ifaceName = event.target.iface.displayName,
                                ip = event.host.ip,
                                port = event.host.port,
                                methodDisplayName = event.method.displayName,
                                payload = event.host.payload,
                            )
                            it.copy(
                                results = it.results + device,
                                countsBySource = counts,
                            )
                        }
                        is DiscoveryEvent.Progressed -> _state.update {
                            it.copy(completedUnits = it.completedUnits + 1)
                        }
                        is DiscoveryEvent.Finished -> _state.update {
                            it.copy(
                                logs = it.logs + LogLine("✓ ${event.method.displayName} on ${event.target.iface.displayName} — ${event.foundCount} found"),
                            )
                        }
                    }
                }
            } catch (t: Throwable) {
                _state.update { it.copy(error = t.message ?: t::class.simpleName) }
            } finally {
                _state.update {
                    val tail = if (it.error == null) LogLine("Done — ${it.results.size} host(s) total") else LogLine("Stopped")
                    it.copy(
                        running = false,
                        completedUnits = if (it.error == null) it.totalUnits else it.completedUnits,
                        logs = it.logs + tail,
                    )
                }
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        _state.update { it.copy(running = false) }
    }

    override fun onCleared() {
        stop()
    }
}
