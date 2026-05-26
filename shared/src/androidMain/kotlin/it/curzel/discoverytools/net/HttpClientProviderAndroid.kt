package it.curzel.discoverytools.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URI

class HttpClientProviderAndroid : HttpClientProvider {
    override suspend fun get(url: String, timeoutMs: Int): Int? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = URI(url).toURL().openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = timeoutMs
            conn.readTimeout = timeoutMs
            conn.instanceFollowRedirects = false
            try {
                conn.responseCode
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }
}
