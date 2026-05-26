package it.curzel.discoverytools

import androidx.compose.ui.window.ComposeUIViewController
import it.curzel.discoverytools.net.HttpClientProviderIos
import it.curzel.discoverytools.net.HttpClients
import it.curzel.discoverytools.net.NetworkInterfaceProviderIos
import it.curzel.discoverytools.net.NetworkInterfaces
import it.curzel.discoverytools.net.PingProviderIos
import it.curzel.discoverytools.net.Pings
import it.curzel.discoverytools.net.TcpConnectProviderIos
import it.curzel.discoverytools.net.TcpConnections
import it.curzel.discoverytools.net.UdpSocketProviderIos
import it.curzel.discoverytools.net.UdpSockets

fun MainViewController() = ComposeUIViewController {
    NetworkInterfaces.setProvider(NetworkInterfaceProviderIos())
    UdpSockets.setProvider(UdpSocketProviderIos())
    HttpClients.setProvider(HttpClientProviderIos())
    Pings.setProvider(PingProviderIos())
    TcpConnections.setProvider(TcpConnectProviderIos())
    App()
}
