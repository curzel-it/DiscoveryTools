package it.curzel.discoverytools.net

interface TcpConnectProvider {
    suspend fun connect(ip: String, port: Int, timeoutMs: Int): Boolean
}

object TcpConnections {
    private var _provider: TcpConnectProvider? = null
    val provider: TcpConnectProvider
        get() = _provider ?: error("TcpConnectProvider not initialized. Call TcpConnections.setProvider() in the platform entry point.")

    fun setProvider(p: TcpConnectProvider) {
        _provider = p
    }
}
