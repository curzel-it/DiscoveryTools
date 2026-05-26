package it.curzel.discoverytools.net

import it.curzel.discoverytools.domain.NetInterface
import java.net.Inet4Address
import java.net.NetworkInterface as JvmNetworkInterface

class NetworkInterfaceProviderAndroid : NetworkInterfaceProvider {
    override fun list(): List<NetInterface> {
        return JvmNetworkInterface.getNetworkInterfaces().toList().flatMap { iface ->
            iface.interfaceAddresses.mapNotNull { addr ->
                val inet = addr.address as? Inet4Address ?: return@mapNotNull null
                NetInterface(
                    name = iface.name,
                    displayName = iface.displayName ?: iface.name,
                    ipv4 = inet.hostAddress ?: return@mapNotNull null,
                    prefixLength = addr.networkPrefixLength.toInt(),
                    broadcast = addr.broadcast?.hostAddress,
                    isUp = iface.isUp,
                    isLoopback = iface.isLoopback,
                )
            }
        }
    }
}
