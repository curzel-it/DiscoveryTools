package it.curzel.discoverytools.net

import it.curzel.discoverytools.domain.NetInterface
import kotlinx.cinterop.CPointerVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.pointed
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.toKString
import kotlinx.cinterop.value
import platform.posix.AF_INET
import platform.posix.IFF_LOOPBACK
import platform.posix.IFF_UP
import platform.posix.freeifaddrs
import platform.posix.getifaddrs
import platform.posix.ifaddrs
import platform.posix.inet_ntoa
import platform.posix.sockaddr_in

@OptIn(ExperimentalForeignApi::class)
class NetworkInterfaceProviderIos : NetworkInterfaceProvider {
    override fun list(): List<NetInterface> = memScoped {
        val head = alloc<CPointerVar<ifaddrs>>()
        if (getifaddrs(head.ptr) != 0) return emptyList()
        try {
            val result = mutableListOf<NetInterface>()
            var cur = head.value
            while (cur != null) {
                val ifa = cur.pointed
                val sa = ifa.ifa_addr?.pointed
                if (sa != null && sa.sa_family.toInt() == AF_INET) {
                    val addr = ifa.ifa_addr!!.reinterpret<sockaddr_in>().pointed
                    val ip = inet_ntoa(addr.sin_addr.readValue())?.toKString() ?: ""
                    val name = ifa.ifa_name?.toKString() ?: ""
                    val flags = ifa.ifa_flags.toInt()
                    val mask = ifa.ifa_netmask
                        ?.reinterpret<sockaddr_in>()?.pointed?.sin_addr?.s_addr ?: 0u
                    val prefix = mask.toInt().countOneBits()
                    val br = ifa.ifa_dstaddr?.reinterpret<sockaddr_in>()?.pointed
                    val broadcast = br?.takeIf { it.sin_addr.s_addr != 0u }
                        ?.let { inet_ntoa(it.sin_addr.readValue())?.toKString() }
                    result.add(
                        NetInterface(
                            name = name,
                            displayName = name,
                            ipv4 = ip,
                            prefixLength = prefix,
                            broadcast = broadcast,
                            isUp = (flags and IFF_UP) != 0,
                            isLoopback = (flags and IFF_LOOPBACK) != 0,
                        )
                    )
                }
                cur = ifa.ifa_next
            }
            result
        } finally {
            freeifaddrs(head.value)
        }
    }
}
