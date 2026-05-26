package it.curzel.discoverytools.serial

import com.fazecast.jSerialComm.SerialPort as JSerialPort
import it.curzel.discoverytools.util.indexOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

class SerialPortProviderDesktop : SerialPortProvider {
    override fun list(): List<SerialPort> =
        JSerialPort.getCommPorts().map { jp ->
            SerialPort(
                systemName = jp.systemPortName,
                displayName = "${jp.systemPortName} — ${jp.descriptivePortName.ifBlank { jp.portDescription }}",
            )
        }

    override fun probe(
        ports: List<SerialPort>,
        configs: List<SerialConfig>,
        probe: SerialProbeConfig,
    ): Flow<SerialReply> = channelFlow {
        withContext(Dispatchers.IO) {
            for (port in ports) {
                for (config in configs) {
                    if (!isActive) return@withContext
                    val reply = tryProbe(port, config, probe)
                    if (reply != null) trySend(reply)
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    private fun tryProbe(port: SerialPort, config: SerialConfig, probe: SerialProbeConfig): SerialReply? {
        val jp = JSerialPort.getCommPort(port.systemName) ?: return null
        jp.setComPortParameters(config.baudRate, config.dataBits, jStopBits(config.stopBits), jParity(config.parity))
        jp.setComPortTimeouts(JSerialPort.TIMEOUT_READ_SEMI_BLOCKING, probe.timeoutMs, 0)
        if (!jp.openPort()) return null
        try {
            jp.writeBytes(probe.payload, probe.payload.size)
            val buf = ByteArray(4096)
            val deadline = System.currentTimeMillis() + probe.timeoutMs
            val collected = mutableListOf<Byte>()
            while (System.currentTimeMillis() < deadline) {
                val available = jp.bytesAvailable()
                if (available <= 0) {
                    Thread.sleep(20)
                    continue
                }
                val n = jp.readBytes(buf, available.coerceAtMost(buf.size))
                if (n > 0) collected += buf.take(n)
            }
            if (collected.isEmpty()) return null
            val data = collected.toByteArray()
            val expected = probe.expectedResponse
            if (expected != null && data.indexOf(expected) < 0) return null
            return SerialReply(port, config, data)
        } finally {
            jp.closePort()
        }
    }

    private fun jStopBits(stopBits: Int): Int = when (stopBits) {
        1 -> JSerialPort.ONE_STOP_BIT
        2 -> JSerialPort.TWO_STOP_BITS
        else -> JSerialPort.ONE_STOP_BIT
    }

    private fun jParity(parity: Parity): Int = when (parity) {
        Parity.NONE -> JSerialPort.NO_PARITY
        Parity.ODD -> JSerialPort.ODD_PARITY
        Parity.EVEN -> JSerialPort.EVEN_PARITY
    }
}
