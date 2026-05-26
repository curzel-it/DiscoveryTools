package it.curzel.discoverytools.discovery.methods

import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.discovery.ProbeEvent
import it.curzel.discoverytools.domain.DiscoveredHost
import it.curzel.discoverytools.domain.DiscoveryTarget
import it.curzel.discoverytools.net.UdpSockets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onCompletion

class UdpBroadcastDiscoveryMethod(
    private val port: Int = 1900,
    private val payload: ByteArray = SSDP_M_SEARCH.encodeToByteArray(),
    private val timeoutMs: Int = 3000,
) : DiscoveryMethod {
    override val id = "udp-broadcast"
    override val displayName = "UDP broadcast (SSDP)"

    override fun run(target: DiscoveryTarget): Flow<ProbeEvent> {
        val broadcastIp = target.iface.broadcast ?: "255.255.255.255"
        return flow<ProbeEvent> {
            UdpSockets.provider.broadcast(
                bindIp = target.iface.ipv4,
                broadcastIp = broadcastIp,
                port = port,
                payload = payload,
                timeoutMs = timeoutMs,
            ).collect { reply ->
                emit(
                    ProbeEvent.Found(
                        DiscoveredHost(
                            ip = reply.fromIp,
                            port = reply.fromPort,
                            source = id,
                            payload = reply.asText().take(200),
                        )
                    )
                )
            }
        }.onCompletion { cause ->
            if (cause == null) emit(ProbeEvent.Probed(null))
        }
    }

    companion object {
        private val SSDP_M_SEARCH = """
            M-SEARCH * HTTP/1.1${'\r'}
            HOST: 239.255.255.250:1900${'\r'}
            MAN: "ssdp:discover"${'\r'}
            MX: 2${'\r'}
            ST: ssdp:all${'\r'}
            ${'\r'}

        """.trimIndent()
    }
}
