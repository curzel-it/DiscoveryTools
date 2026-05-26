package it.curzel.discoverytools.ui.interfaces

import it.curzel.discoverytools.domain.NetInterface
import it.curzel.discoverytools.net.NetworkInterfaces

class ListNetworkInterfacesUseCase {
    operator fun invoke(): List<NetInterface> =
        NetworkInterfaces.provider.list()
            .filter { it.isUp && !it.isLoopback }
            .sortedBy { it.displayName }
}
