package it.curzel.discoverytools.discovery.methods

import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.discovery.ProbeEvent
import it.curzel.discoverytools.domain.DiscoveredHost
import it.curzel.discoverytools.domain.DiscoveryTarget
import it.curzel.discoverytools.net.TcpConnections
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class TcpConnectDiscoveryMethod(
    private val ports: List<Int> = DEFAULT_PORTS,
    private val timeoutMs: Int = 500,
    private val concurrency: Int = 64,
) : DiscoveryMethod {
    override val id = "tcp-connect"
    override val displayName = "TCP connect (common ports)"

    override fun unitCount(target: DiscoveryTarget): Int = target.range.expand().size

    override fun run(target: DiscoveryTarget): Flow<ProbeEvent> = channelFlow {
        val ips = target.range.expand()
        val gate = Semaphore(concurrency)
        coroutineScope {
            ips.forEach { ip ->
                launch {
                    gate.withPermit {
                        val openPort = ports.firstOrNull { port ->
                            TcpConnections.provider.connect(ip, port, timeoutMs)
                        }
                        if (openPort != null) {
                            trySend(
                                ProbeEvent.Found(
                                    DiscoveredHost(
                                        ip = ip,
                                        port = openPort,
                                        source = id,
                                        payload = null,
                                    )
                                )
                            )
                        }
                        trySend(ProbeEvent.Probed(ip))
                    }
                }
            }
        }
    }

    companion object {
        val DEFAULT_PORTS = listOf(80, 443, 22, 8080, 7)
    }
}
