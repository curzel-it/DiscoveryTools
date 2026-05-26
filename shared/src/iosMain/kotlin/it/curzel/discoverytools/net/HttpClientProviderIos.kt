package it.curzel.discoverytools.net

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import platform.Foundation.NSError
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSURL
import platform.Foundation.NSURLResponse
import platform.Foundation.NSURLSession
import platform.Foundation.dataTaskWithURL
import kotlin.coroutines.resume

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
class HttpClientProviderIos : HttpClientProvider {
    override suspend fun get(url: String, timeoutMs: Int): Int? =
        withTimeoutOrNull(timeoutMs.toLong()) {
            suspendCancellableCoroutine<Int?> { cont ->
                val nsUrl = NSURL.URLWithString(url) ?: run {
                    cont.resume(null); return@suspendCancellableCoroutine
                }
                val task = NSURLSession.sharedSession.dataTaskWithURL(nsUrl) { _, response: NSURLResponse?, error: NSError? ->
                    if (error != null) {
                        cont.resume(null)
                    } else {
                        val code = (response as? NSHTTPURLResponse)?.statusCode?.toInt()
                        cont.resume(code)
                    }
                }
                cont.invokeOnCancellation { task.cancel() }
                task.resume()
            }
        }
}
