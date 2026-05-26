package it.curzel.discoverytools.net

import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.posix.AF_INET
import platform.posix.SOCK_DGRAM
import platform.posix.SOL_SOCKET
import platform.posix.SO_RCVTIMEO
import platform.posix.close
import platform.posix.inet_addr
import platform.posix.recvfrom
import platform.posix.sendto
import platform.posix.setsockopt
import platform.posix.sockaddr
import platform.posix.sockaddr_in
import platform.posix.socket
import platform.posix.timeval

@OptIn(ExperimentalForeignApi::class)
class PingProviderIos : PingProvider {
    override suspend fun ping(ip: String, timeoutMs: Int): Boolean = withContext(Dispatchers.IO) {
        var ok = false
        memScoped {
            val fd = socket(AF_INET, SOCK_DGRAM, IPPROTO_ICMP)
            if (fd < 0) return@memScoped
            try {
                val tv = alloc<timeval>().apply {
                    tv_sec = (timeoutMs / 1000).convert()
                    tv_usec = ((timeoutMs % 1000) * 1000).convert()
                }
                setsockopt(fd, SOL_SOCKET, SO_RCVTIMEO, tv.ptr, sizeOf<timeval>().convert())

                val dst = alloc<sockaddr_in>().apply {
                    sin_family = AF_INET.convert()
                    sin_port = 0u
                    sin_addr.s_addr = inet_addr(ip)
                }

                val packet = makeIcmpEchoRequest(seq = 1)
                val sent = packet.usePinned { pinned ->
                    sendto(
                        fd,
                        pinned.addressOf(0) as CPointer<ByteVar>,
                        packet.size.convert(),
                        0,
                        dst.ptr.reinterpret<sockaddr>(),
                        sizeOf<sockaddr_in>().convert(),
                    )
                }
                if (sent < 0) return@memScoped

                val buf = ByteArray(1500)
                val n = buf.usePinned { pinned ->
                    recvfrom(
                        fd,
                        pinned.addressOf(0) as CPointer<ByteVar>,
                        buf.size.convert(),
                        0,
                        null,
                        null,
                    )
                }
                if (n > 0) ok = true
            } finally {
                close(fd)
            }
        }
        ok
    }

    private companion object {
        const val IPPROTO_ICMP = 1
    }
}

private fun makeIcmpEchoRequest(seq: Int): ByteArray {
    val packet = ByteArray(8)
    packet[0] = 8
    packet[1] = 0
    packet[2] = 0
    packet[3] = 0
    packet[4] = 0
    packet[5] = 0
    packet[6] = ((seq shr 8) and 0xFF).toByte()
    packet[7] = (seq and 0xFF).toByte()
    val sum = icmpChecksum(packet)
    packet[2] = ((sum shr 8) and 0xFF).toByte()
    packet[3] = (sum and 0xFF).toByte()
    return packet
}

private fun icmpChecksum(data: ByteArray): Int {
    var sum = 0
    var i = 0
    while (i + 1 < data.size) {
        sum += ((data[i].toInt() and 0xFF) shl 8) or (data[i + 1].toInt() and 0xFF)
        i += 2
    }
    if (i < data.size) {
        sum += (data[i].toInt() and 0xFF) shl 8
    }
    while ((sum shr 16) != 0) {
        sum = (sum and 0xFFFF) + (sum shr 16)
    }
    return sum.inv() and 0xFFFF
}
