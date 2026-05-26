package it.curzel.discoverytools.net

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.IntVar
import kotlinx.cinterop.UIntVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.value
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.posix.AF_INET
import platform.posix.EINPROGRESS
import platform.posix.F_GETFL
import platform.posix.F_SETFL
import platform.posix.O_NONBLOCK
import platform.posix.POLLOUT
import platform.posix.SOCK_STREAM
import platform.posix.SOL_SOCKET
import platform.posix.SO_ERROR
import platform.posix.close
import platform.posix.connect
import platform.posix.errno
import platform.posix.fcntl
import platform.posix.getsockopt
import platform.posix.htons
import platform.posix.inet_addr
import platform.posix.poll
import platform.posix.pollfd
import platform.posix.sockaddr
import platform.posix.sockaddr_in
import platform.posix.socket

@OptIn(ExperimentalForeignApi::class)
class TcpConnectProviderIos : TcpConnectProvider {
    override suspend fun connect(ip: String, port: Int, timeoutMs: Int): Boolean = withContext(Dispatchers.IO) {
        var ok = false
        memScoped {
            val fd = socket(AF_INET, SOCK_STREAM, 0)
            if (fd < 0) return@memScoped
            try {
                val flags = fcntl(fd, F_GETFL, 0)
                fcntl(fd, F_SETFL, flags or O_NONBLOCK)

                val addr = alloc<sockaddr_in>().apply {
                    sin_family = AF_INET.convert()
                    sin_port = htons(port.toUShort())
                    sin_addr.s_addr = inet_addr(ip)
                }

                val rc = connect(fd, addr.ptr.reinterpret<sockaddr>(), sizeOf<sockaddr_in>().convert())
                if (rc == 0) {
                    ok = true
                    return@memScoped
                }
                if (errno != EINPROGRESS) return@memScoped

                val pfd = alloc<pollfd>().apply {
                    this.fd = fd
                    events = POLLOUT.toShort()
                    revents = 0
                }
                val ready = poll(pfd.ptr, 1u, timeoutMs)
                if (ready <= 0) return@memScoped
                if ((pfd.revents.toInt() and POLLOUT) == 0) return@memScoped

                val soError = alloc<IntVar>()
                val len = alloc<UIntVar>().apply { value = sizeOf<IntVar>().convert() }
                getsockopt(fd, SOL_SOCKET, SO_ERROR, soError.ptr, len.ptr)
                if (soError.value == 0) ok = true
            } finally {
                close(fd)
            }
        }
        ok
    }
}
