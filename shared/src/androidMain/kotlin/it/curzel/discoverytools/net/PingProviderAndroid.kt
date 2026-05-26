package it.curzel.discoverytools.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress

class PingProviderAndroid : PingProvider {
    override suspend fun ping(ip: String, timeoutMs: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            InetAddress.getByName(ip).isReachable(timeoutMs)
        } catch (_: Throwable) {
            false
        }
    }
}
