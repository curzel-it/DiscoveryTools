package it.curzel.discoverytools

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import it.curzel.discoverytools.net.HttpClientProviderAndroid
import it.curzel.discoverytools.net.HttpClients
import it.curzel.discoverytools.net.NetworkInterfaceProviderAndroid
import it.curzel.discoverytools.net.NetworkInterfaces
import it.curzel.discoverytools.net.PingProviderAndroid
import it.curzel.discoverytools.net.Pings
import it.curzel.discoverytools.net.TcpConnectProviderAndroid
import it.curzel.discoverytools.net.TcpConnections
import it.curzel.discoverytools.net.UdpSocketProviderAndroid
import it.curzel.discoverytools.net.UdpSockets

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        NetworkInterfaces.setProvider(NetworkInterfaceProviderAndroid())
        UdpSockets.setProvider(UdpSocketProviderAndroid())
        HttpClients.setProvider(HttpClientProviderAndroid())
        Pings.setProvider(PingProviderAndroid())
        TcpConnections.setProvider(TcpConnectProviderAndroid())

        setContent {
            App()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
