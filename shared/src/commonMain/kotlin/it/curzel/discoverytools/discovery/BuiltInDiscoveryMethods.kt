package it.curzel.discoverytools.discovery

import it.curzel.discoverytools.discovery.methods.BonjourDiscoveryMethod
import it.curzel.discoverytools.discovery.methods.HttpEndpointDiscoveryMethod
import it.curzel.discoverytools.discovery.methods.PingDiscoveryMethod
import it.curzel.discoverytools.discovery.methods.TcpConnectDiscoveryMethod
import it.curzel.discoverytools.discovery.methods.UdpBroadcastDiscoveryMethod
import it.curzel.discoverytools.discovery.methods.UdpProbeDiscoveryMethod

object BuiltInDiscoveryMethods {
    val all: List<DiscoveryMethod> = listOf(
        BonjourDiscoveryMethod(),
        UdpBroadcastDiscoveryMethod(),
        UdpProbeDiscoveryMethod(),
        PingDiscoveryMethod(),
        TcpConnectDiscoveryMethod(),
        HttpEndpointDiscoveryMethod(),
    )
}
