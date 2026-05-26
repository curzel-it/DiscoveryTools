package it.curzel.discoverytools.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.SocketTimeoutException

class UdpSocketProviderAndroid : UdpSocketProvider {
    override fun broadcast(
        bindIp: String,
        broadcastIp: String,
        port: Int,
        payload: ByteArray,
        timeoutMs: Int,
    ): Flow<UdpReply> = channelFlow {
        withContext(Dispatchers.IO) {
            DatagramSocket(InetSocketAddress(InetAddress.getByName(bindIp), 0)).use { socket ->
                socket.broadcast = true
                socket.soTimeout = 250
                socket.send(
                    DatagramPacket(
                        payload, payload.size,
                        InetAddress.getByName(broadcastIp), port
                    )
                )
                val deadline = System.currentTimeMillis() + timeoutMs
                val buf = ByteArray(65_507)
                while (isActive && System.currentTimeMillis() < deadline) {
                    val packet = DatagramPacket(buf, buf.size)
                    try {
                        socket.receive(packet)
                        val from = packet.address.hostAddress ?: continue
                        val data = packet.data.copyOfRange(packet.offset, packet.offset + packet.length)
                        trySend(
                            UdpReply(
                                fromIp = from,
                                fromPort = packet.port,
                                data = data,
                            )
                        )
                    } catch (_: SocketTimeoutException) {
                        // keep looping until deadline
                    }
                }
            }
        }
    }.flowOn(Dispatchers.IO)
}
