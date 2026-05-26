package it.curzel.discoverytools.discovery.methods

import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.discovery.ProbeEvent
import it.curzel.discoverytools.domain.DiscoveredHost
import it.curzel.discoverytools.domain.DiscoveryTarget
import it.curzel.discoverytools.net.Pings
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class PingDiscoveryMethod(
    private val timeoutMs: Int = 1000,
    private val concurrency: Int = 64,
) : DiscoveryMethod {
    override val id = "ping"
    override val displayName = "Ping (ICMP)"

    override fun unitCount(target: DiscoveryTarget): Int = target.range.expand().size

    override fun run(target: DiscoveryTarget): Flow<ProbeEvent> = channelFlow {
        val ips = target.range.expand()
        val gate = Semaphore(concurrency)
        coroutineScope {
            ips.forEach { ip ->
                launch {
                    gate.withPermit {
                        val reachable = Pings.provider.ping(ip, timeoutMs)
                        if (reachable) {
                            trySend(
                                ProbeEvent.Found(
                                    DiscoveredHost(
                                        ip = ip,
                                        port = null,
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
}
