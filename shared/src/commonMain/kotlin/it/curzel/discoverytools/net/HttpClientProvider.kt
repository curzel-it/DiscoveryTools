package it.curzel.discoverytools.net

interface HttpClientProvider {
    suspend fun get(url: String, timeoutMs: Int): Int?
}

object HttpClients {
    private var _provider: HttpClientProvider? = null
    val isAvailable: Boolean get() = _provider != null
    val provider: HttpClientProvider
        get() = _provider ?: error("HttpClientProvider not initialized.")

    fun setProvider(p: HttpClientProvider) {
        _provider = p
    }
}
