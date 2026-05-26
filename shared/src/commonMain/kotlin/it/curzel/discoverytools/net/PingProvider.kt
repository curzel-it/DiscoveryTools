package it.curzel.discoverytools.net

interface PingProvider {
    suspend fun ping(ip: String, timeoutMs: Int): Boolean
}

object Pings {
    private var _provider: PingProvider? = null
    val provider: PingProvider
        get() = _provider ?: error("PingProvider not initialized. Call Pings.setProvider() in the platform entry point.")

    fun setProvider(p: PingProvider) {
        _provider = p
    }
}
