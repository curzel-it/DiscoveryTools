package it.curzel.discoverytools.discovery

import it.curzel.discoverytools.domain.DiscoveredHost
import it.curzel.discoverytools.domain.DiscoveryTarget
import kotlinx.coroutines.flow.Flow

sealed interface ProbeEvent {
    data class Probed(val ip: String?) : ProbeEvent
    data class Found(val host: DiscoveredHost) : ProbeEvent
}

interface DiscoveryMethod {
    val id: String
    val displayName: String
    fun unitCount(target: DiscoveryTarget): Int = 1
    fun run(target: DiscoveryTarget): Flow<ProbeEvent>
}
