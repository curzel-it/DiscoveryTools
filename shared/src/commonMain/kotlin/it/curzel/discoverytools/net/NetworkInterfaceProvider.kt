package it.curzel.discoverytools.net

import it.curzel.discoverytools.domain.NetInterface

interface NetworkInterfaceProvider {
    fun list(): List<NetInterface>
}

object NetworkInterfaces {
    private var _provider: NetworkInterfaceProvider? = null
    val provider: NetworkInterfaceProvider
        get() = _provider ?: error("NetworkInterfaceProvider not initialized. Call NetworkInterfaces.setProvider() in the platform entry point.")

    fun setProvider(p: NetworkInterfaceProvider) {
        _provider = p
    }
}
