package it.curzel.discoverytools.discovery.methods

import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.discovery.ProbeEvent
import it.curzel.discoverytools.domain.DiscoveryTarget
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class BonjourDiscoveryMethod : DiscoveryMethod {
    override val id = "bonjour"
    override val displayName = "Bonjour / mDNS"
    override fun run(target: DiscoveryTarget): Flow<ProbeEvent> = flowOf(ProbeEvent.Probed(null))
}
