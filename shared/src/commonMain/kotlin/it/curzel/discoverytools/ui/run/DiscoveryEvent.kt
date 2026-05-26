package it.curzel.discoverytools.ui.run

import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.domain.DiscoveredHost
import it.curzel.discoverytools.domain.DiscoveryTarget

sealed interface DiscoveryEvent {
    data class Started(val method: DiscoveryMethod, val target: DiscoveryTarget) : DiscoveryEvent
    data class Finished(val method: DiscoveryMethod, val target: DiscoveryTarget, val foundCount: Int) : DiscoveryEvent
    data class Found(val method: DiscoveryMethod, val target: DiscoveryTarget, val host: DiscoveredHost) : DiscoveryEvent
    data class Progressed(val method: DiscoveryMethod, val target: DiscoveryTarget) : DiscoveryEvent
}
