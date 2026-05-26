package it.curzel.discoverytools.ui.methods

import androidx.lifecycle.ViewModel
import it.curzel.discoverytools.discovery.BuiltInDiscoveryMethods
import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.discovery.methods.HttpEndpointDiscoveryMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DiscoveryMethodsState(
    val available: List<DiscoveryMethod> = BuiltInDiscoveryMethods.all,
    val selectedIds: Set<String> = setOf("udp-broadcast", "tcp-connect"),
    val httpPortText: String = "80",
    val httpPath: String = "/",
) {
    val httpPort: Int? get() = httpPortText.toIntOrNull()?.takeIf { it in 1..65535 }
    val httpValid: Boolean get() = httpPort != null && httpPath.isNotBlank()
    val canProceed: Boolean
        get() = selectedIds.isNotEmpty() && (HTTP_ID !in selectedIds || httpValid)
}

private const val HTTP_ID = "http-endpoint"

class DiscoveryMethodsViewModel : ViewModel() {
    private val _state = MutableStateFlow(DiscoveryMethodsState())
    val state: StateFlow<DiscoveryMethodsState> = _state.asStateFlow()

    fun toggle(method: DiscoveryMethod) {
        _state.update {
            val next = if (method.id in it.selectedIds) it.selectedIds - method.id else it.selectedIds + method.id
            it.copy(selectedIds = next)
        }
    }

    fun updateHttpPort(value: String) = _state.update { it.copy(httpPortText = value) }
    fun updateHttpPath(value: String) = _state.update { it.copy(httpPath = value) }

    fun selectedMethods(): List<DiscoveryMethod> {
        val s = _state.value
        return s.available.filter { it.id in s.selectedIds }.map { m ->
            if (m.id == HTTP_ID) {
                HttpEndpointDiscoveryMethod(
                    port = s.httpPort ?: 80,
                    path = s.httpPath.ifBlank { "/" },
                )
            } else m
        }
    }
}
