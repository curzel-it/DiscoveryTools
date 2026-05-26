package it.curzel.discoverytools.domain

data class DiscoveredHost(
    val ip: String,
    val port: Int?,
    val source: String,
    val payload: String?,
)
