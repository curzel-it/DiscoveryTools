package it.curzel.discoverytools.ui.interfaces

import androidx.lifecycle.ViewModel
import it.curzel.discoverytools.domain.NetInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class InterfacePickerState(
    val interfaces: List<NetInterface> = emptyList(),
    val selected: Set<String> = emptySet(),
)

class InterfacePickerViewModel(
    private val listInterfaces: ListNetworkInterfacesUseCase = ListNetworkInterfacesUseCase(),
) : ViewModel() {
    private val _state = MutableStateFlow(InterfacePickerState())
    val state: StateFlow<InterfacePickerState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update { current ->
            val ifaces = listInterfaces()
            val nextSelected = if (current.interfaces.isEmpty()) {
                ifaces.filter(::isLikelyUseful).map { it.name }.toSet()
            } else {
                current.selected.filter { name -> ifaces.any { it.name == name } }.toSet()
            }
            current.copy(interfaces = ifaces, selected = nextSelected)
        }
    }

    fun toggle(iface: NetInterface) {
        _state.update {
            val next = if (iface.name in it.selected) it.selected - iface.name else it.selected + iface.name
            it.copy(selected = next)
        }
    }

    fun selectedInterfaces(): List<NetInterface> =
        _state.value.interfaces.filter { it.name in _state.value.selected }
}

private val VIRTUAL_NAME_MARKERS = listOf(
    "docker", "vethernet", "virtualbox", "vboxnet", "vmware", "vmnet",
    "virbr", "br-", "tap", "tun", "utun", "awdl", "ppp", "hyper-v",
    "wsl", "zerotier", "tailscale",
)

private fun isLikelyUseful(iface: NetInterface): Boolean {
    if (iface.ipv4.startsWith("169.254.")) return false
    if (iface.prefixLength >= 32) return false
    val haystack = (iface.name + " " + iface.displayName).lowercase()
    return VIRTUAL_NAME_MARKERS.none { it in haystack }
}
