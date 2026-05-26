package it.curzel.discoverytools.domain

data class NetInterface(
    val name: String,
    val displayName: String,
    val ipv4: String,
    val prefixLength: Int,
    val broadcast: String?,
    val isUp: Boolean,
    val isLoopback: Boolean,
)
