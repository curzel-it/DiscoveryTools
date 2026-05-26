package it.curzel.discoverytools.domain

data class DiscoveryTarget(
    val iface: NetInterface,
    val range: IpRange,
)
