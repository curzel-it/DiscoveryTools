package it.curzel.discoverytools.net

import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.IntVar
import kotlinx.cinterop.UIntVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.toKString
import kotlinx.cinterop.usePinned
import kotlinx.cinterop.value
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import platform.posix.AF_INET
import platform.posix.SOCK_DGRAM
import platform.posix.SOL_SOCKET
import platform.posix.SO_BROADCAST
import platform.posix.SO_RCVTIMEO
import platform.posix.bind
import platform.posix.close
import platform.posix.gettimeofday
import platform.posix.htons
import platform.posix.inet_addr
import platform.posix.inet_ntoa
import platform.posix.ntohs
import platform.posix.recvfrom
import platform.posix.sendto
import platform.posix.setsockopt
import platform.posix.sockaddr
import platform.posix.sockaddr_in
import platform.posix.socket
import platform.posix.timeval

@OptIn(ExperimentalForeignApi::class)
class UdpSocketProviderIos : UdpSocketProvider {
    override fun broadcast(
        bindIp: String,
        broadcastIp: String,
        port: Int,
        payload: ByteArray,
        timeoutMs: Int,
    ): Flow<UdpReply> = channelFlow {
        withContext(Dispatchers.IO) {
            val fd = socket(AF_INET, SOCK_DGRAM, 0)
            if (fd < 0) error("socket() failed")
            try {
                memScoped {
                    val yes = alloc<IntVar>().apply { value = 1 }
                    setsockopt(fd, SOL_SOCKET, SO_BROADCAST, yes.ptr, sizeOf<IntVar>().convert())

                    val tv = alloc<timeval>().apply {
                        tv_sec = 0
                        tv_usec = 250_000
                    }
                    setsockopt(fd, SOL_SOCKET, SO_RCVTIMEO, tv.ptr, sizeOf<timeval>().convert())

                    val bindAddr = alloc<sockaddr_in>().apply {
                        sin_family = AF_INET.convert()
                        sin_port = 0u
                        sin_addr.s_addr = inet_addr(bindIp)
                    }
                    bind(fd, bindAddr.ptr.reinterpret<sockaddr>(), sizeOf<sockaddr_in>().convert())

                    val dst = alloc<sockaddr_in>().apply {
                        sin_family = AF_INET.convert()
                        sin_port = htons(port.toUShort())
                        sin_addr.s_addr = inet_addr(broadcastIp)
                    }
                    payload.usePinned { pinned ->
                        sendto(
                            fd,
                            pinned.addressOf(0) as CPointer<ByteVar>,
                            payload.size.convert(),
                            0,
                            dst.ptr.reinterpret<sockaddr>(),
                            sizeOf<sockaddr_in>().convert(),
                        )
                    }

                    val buf = ByteArray(65_507)
                    val deadline = nowMs() + timeoutMs
                    while (isActive && nowMs() < deadline) {
                        val src = alloc<sockaddr_in>()
                        val srcLen = alloc<UIntVar>().apply { value = sizeOf<sockaddr_in>().convert() }
                        val n = buf.usePinned { pinned ->
                            recvfrom(
                                fd,
                                pinned.addressOf(0) as CPointer<ByteVar>,
                                buf.size.convert(),
                                0,
                                src.ptr.reinterpret<sockaddr>(),
                                srcLen.ptr,
                            )
                        }
                        if (n > 0) {
                            val fromIp = inet_ntoa(src.sin_addr.readValue())?.toKString() ?: continue
                            val fromPort = ntohs(src.sin_port).toInt()
                            trySend(UdpReply(fromIp, fromPort, buf.copyOf(n.toInt())))
                        }
                    }
                }
            } finally {
                close(fd)
            }
        }
    }.flowOn(Dispatchers.IO)
}

@OptIn(ExperimentalForeignApi::class)
private fun nowMs(): Long = memScoped {
    val tv = alloc<timeval>()
    gettimeofday(tv.ptr, null)
    tv.tv_sec * 1000L + tv.tv_usec / 1000L
}
