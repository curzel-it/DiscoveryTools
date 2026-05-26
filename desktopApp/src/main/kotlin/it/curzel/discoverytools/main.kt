package it.curzel.discoverytools

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import it.curzel.discoverytools.net.HttpClientProviderDesktop
import it.curzel.discoverytools.net.HttpClients
import it.curzel.discoverytools.net.NetworkInterfaceProviderDesktop
import it.curzel.discoverytools.net.NetworkInterfaces
import it.curzel.discoverytools.net.PingProviderDesktop
import it.curzel.discoverytools.net.Pings
import it.curzel.discoverytools.net.TcpConnectProviderDesktop
import it.curzel.discoverytools.net.TcpConnections
import it.curzel.discoverytools.net.UdpSocketProviderDesktop
import it.curzel.discoverytools.net.UdpSockets
import it.curzel.discoverytools.serial.SerialPortProviderDesktop
import it.curzel.discoverytools.serial.SerialPorts

fun main() = application {
    NetworkInterfaces.setProvider(NetworkInterfaceProviderDesktop())
    UdpSockets.setProvider(UdpSocketProviderDesktop())
    HttpClients.setProvider(HttpClientProviderDesktop())
    Pings.setProvider(PingProviderDesktop())
    TcpConnections.setProvider(TcpConnectProviderDesktop())
    SerialPorts.setProvider(SerialPortProviderDesktop())
    Window(
        onCloseRequest = ::exitApplication,
        title = "DiscoveryTools",
    ) {
        App()
    }
}
