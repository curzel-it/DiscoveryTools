package it.curzel.discoverytools.net

import kotlinx.coroutines.flow.Flow

data class UdpReply(
    val fromIp: String,
    val fromPort: Int,
    val data: ByteArray,
) {
    fun asText(): String = data.decodeToString()
}

interface UdpSocketProvider {
    fun broadcast(
        bindIp: String,
        broadcastIp: String,
        port: Int,
        payload: ByteArray,
        timeoutMs: Int,
    ): Flow<UdpReply>
}

object UdpSockets {
    private var _provider: UdpSocketProvider? = null
    val provider: UdpSocketProvider
        get() = _provider ?: error("UdpSocketProvider not initialized. Call UdpSockets.setProvider() in the platform entry point.")

    fun setProvider(p: UdpSocketProvider) {
        _provider = p
    }
}
