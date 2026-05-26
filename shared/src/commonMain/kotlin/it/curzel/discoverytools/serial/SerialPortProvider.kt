package it.curzel.discoverytools.serial

import kotlinx.coroutines.flow.Flow

interface SerialPortProvider {
    fun list(): List<SerialPort>
    fun probe(
        ports: List<SerialPort>,
        configs: List<SerialConfig>,
        probe: SerialProbeConfig,
    ): Flow<SerialReply>
}

object SerialPorts {
    private var _provider: SerialPortProvider? = null
    val isAvailable: Boolean get() = _provider != null
    val provider: SerialPortProvider
        get() = _provider ?: error("SerialPortProvider not initialized.")

    fun setProvider(p: SerialPortProvider) {
        _provider = p
    }
}
