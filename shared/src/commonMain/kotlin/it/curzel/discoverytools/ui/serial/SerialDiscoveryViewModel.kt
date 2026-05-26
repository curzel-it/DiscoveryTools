package it.curzel.discoverytools.ui.serial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import it.curzel.discoverytools.serial.Parity
import it.curzel.discoverytools.serial.SerialConfig
import it.curzel.discoverytools.serial.SerialPort
import it.curzel.discoverytools.serial.SerialProbeConfig
import it.curzel.discoverytools.serial.SerialReply
import it.curzel.discoverytools.util.parseHexBytes
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SerialDiscoveryState(
    val ports: List<SerialPort> = emptyList(),
    val selectedPorts: Set<String> = emptySet(),
    val payloadText: String = "",
    val expectedText: String = "",
    val timeoutMs: Int = 500,
    val baudRate: Int? = null,
    val dataBits: Int? = null,
    val parity: Parity? = null,
    val stopBits: Int? = null,
    val running: Boolean = false,
    val replies: List<SerialReply> = emptyList(),
    val error: String? = null,
) {
    val payloadBytes: ByteArray? get() = parseHexBytes(payloadText)
    val expectedBytes: ByteArray? get() = if (expectedText.isBlank()) null else parseHexBytes(expectedText)
    val payloadValid: Boolean get() = payloadBytes != null
    val expectedValid: Boolean get() = expectedText.isBlank() || parseHexBytes(expectedText) != null
    val configs: List<SerialConfig>
        get() = SerialConfig.expand(baudRate, dataBits, parity, stopBits)
    val canScan: Boolean
        get() = !running && selectedPorts.isNotEmpty() && payloadValid && expectedValid
}

class SerialDiscoveryViewModel(
    private val scanUseCase: SerialScanUseCase = SerialScanUseCase(),
) : ViewModel() {
    private val _state = MutableStateFlow(SerialDiscoveryState())
    val state: StateFlow<SerialDiscoveryState> = _state.asStateFlow()
    private var job: Job? = null

    init {
        refreshPorts()
    }

    fun refreshPorts() {
        val ports = scanUseCase.listPorts()
        _state.update {
            it.copy(
                ports = ports,
                selectedPorts = if (it.selectedPorts.isEmpty()) ports.map { p -> p.systemName }.toSet() else it.selectedPorts,
            )
        }
    }

    fun togglePort(port: SerialPort) {
        _state.update {
            val next = if (port.systemName in it.selectedPorts) it.selectedPorts - port.systemName else it.selectedPorts + port.systemName
            it.copy(selectedPorts = next)
        }
    }

    fun updatePayload(value: String) {
        _state.update { it.copy(payloadText = value) }
    }

    fun updateExpected(value: String) {
        _state.update { it.copy(expectedText = value) }
    }

    fun setBaudRate(value: Int?) = _state.update { it.copy(baudRate = value) }
    fun setDataBits(value: Int?) = _state.update { it.copy(dataBits = value) }
    fun setParity(value: Parity?) = _state.update { it.copy(parity = value) }
    fun setStopBits(value: Int?) = _state.update { it.copy(stopBits = value) }

    fun scan() {
        val s = _state.value
        if (!s.canScan) return
        val ports = s.ports.filter { it.systemName in s.selectedPorts }
        val payload = s.payloadBytes ?: return
        val probe = SerialProbeConfig(
            payload = payload,
            timeoutMs = s.timeoutMs,
            expectedResponse = s.expectedBytes,
        )
        val configs = s.configs
        _state.update { it.copy(running = true, replies = emptyList(), error = null) }
        job = viewModelScope.launch {
            try {
                scanUseCase(ports, configs, probe).collect { reply ->
                    _state.update { it.copy(replies = it.replies + reply) }
                }
            } catch (t: Throwable) {
                _state.update { it.copy(error = t.message ?: t::class.simpleName) }
            } finally {
                _state.update { it.copy(running = false) }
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
