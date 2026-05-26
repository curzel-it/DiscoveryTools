package it.curzel.discoverytools.discovery.methods

import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.discovery.ProbeEvent
import it.curzel.discoverytools.domain.DiscoveryTarget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

enum class ProbeProtocol { UDP, TCP, HTTP }

data class ConfigurableProbeConfig(
    val name: String,
    val protocol: ProbeProtocol,
    val port: Int,
    val payload: ByteArray? = null,
    val httpPath: String? = null,
    val expectedResponseSubstring: String? = null,
    val timeoutMs: Int = 1500,
)

class ConfigurableProbeMethod(
    private val config: ConfigurableProbeConfig,
) : DiscoveryMethod {
    override val id = "configurable:${config.name}"
    override val displayName = config.name
    override fun unitCount(target: DiscoveryTarget): Int = target.range.expand().size
    override fun run(target: DiscoveryTarget): Flow<ProbeEvent> = flow {
        target.range.expand().forEach { ip -> emit(ProbeEvent.Probed(ip)) }
    }
}
