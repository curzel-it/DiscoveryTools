package it.curzel.discoverytools.discovery.methods

import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.discovery.ProbeEvent
import it.curzel.discoverytools.domain.DiscoveredHost
import it.curzel.discoverytools.domain.DiscoveryTarget
import it.curzel.discoverytools.net.HttpClients
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class HttpEndpointDiscoveryMethod(
    private val port: Int = 80,
    private val path: String = "/",
    private val timeoutMs: Int = 1500,
    private val parallelism: Int = 32,
) : DiscoveryMethod {
    override val id = "http-endpoint"
    override val displayName = "HTTP endpoint call"

    override fun unitCount(target: DiscoveryTarget): Int = target.range.expand().size

    override fun run(target: DiscoveryTarget): Flow<ProbeEvent> = channelFlow {
        val safePath = if (path.startsWith("/")) path else "/$path"
        if (!HttpClients.isAvailable) {
            target.range.expand().forEach { ip -> trySend(ProbeEvent.Probed(ip)) }
            return@channelFlow
        }
        val client = HttpClients.provider
        val sem = Semaphore(parallelism)
        coroutineScope {
            target.range.expand().forEach { ip ->
                launch {
                    sem.withPermit {
                        val code = client.get("http://$ip:$port$safePath", timeoutMs)
                        if (code != null && code < 500) {
                            send(
                                ProbeEvent.Found(
                                    DiscoveredHost(
                                        ip = ip,
                                        port = port,
                                        source = id,
                                        payload = "HTTP $code",
                                    )
                                )
                            )
                        }
                        send(ProbeEvent.Probed(ip))
                    }
                }
            }
        }
    }.flowOn(Dispatchers.Default)
}
