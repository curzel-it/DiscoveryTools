package it.curzel.discoverytools.ui.serial

import it.curzel.discoverytools.serial.SerialConfig
import it.curzel.discoverytools.serial.SerialPort
import it.curzel.discoverytools.serial.SerialPorts
import it.curzel.discoverytools.serial.SerialProbeConfig
import it.curzel.discoverytools.serial.SerialReply
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

class SerialScanUseCase {
    fun listPorts(): List<SerialPort> =
        if (SerialPorts.isAvailable) SerialPorts.provider.list() else emptyList()

    operator fun invoke(
        ports: List<SerialPort>,
        configs: List<SerialConfig>,
        probe: SerialProbeConfig,
    ): Flow<SerialReply> =
        if (SerialPorts.isAvailable) SerialPorts.provider.probe(ports, configs, probe) else emptyFlow()
}
