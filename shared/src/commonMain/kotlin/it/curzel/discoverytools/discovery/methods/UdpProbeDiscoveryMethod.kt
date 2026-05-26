package it.curzel.discoverytools.discovery.methods

import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.discovery.ProbeEvent
import it.curzel.discoverytools.domain.DiscoveryTarget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class UdpProbeDiscoveryMethod : DiscoveryMethod {
    override val id = "udp-probe"
    override val displayName = "UDP probe (every IP in range)"
    override fun unitCount(target: DiscoveryTarget): Int = target.range.expand().size
    override fun run(target: DiscoveryTarget): Flow<ProbeEvent> = flow {
        target.range.expand().forEach { ip -> emit(ProbeEvent.Probed(ip)) }
    }
}
