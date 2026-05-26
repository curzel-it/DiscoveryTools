package it.curzel.discoverytools.ui.range

import androidx.lifecycle.ViewModel
import it.curzel.discoverytools.domain.IpRange
import it.curzel.discoverytools.domain.NetInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class IpRangeRow(
    val iface: NetInterface,
    val startIp: String,
    val endIp: String,
)

data class IpRangeFilterState(
    val rows: List<IpRangeRow> = emptyList(),
)

class IpRangeFilterViewModel(
    interfaces: List<NetInterface>,
    seed: Map<String, IpRange> = emptyMap(),
) : ViewModel() {
    private val _state = MutableStateFlow(
        IpRangeFilterState(
            rows = interfaces.map { iface ->
                val initial = seed[iface.name] ?: IpRange.fromInterface(iface)
                IpRangeRow(iface, initial.startIp, initial.endIp)
            },
        ),
    )
    val state: StateFlow<IpRangeFilterState> = _state.asStateFlow()

    fun updateStart(ifaceName: String, value: String) {
        _state.update { s ->
            s.copy(rows = s.rows.map { if (it.iface.name == ifaceName) it.copy(startIp = value) else it })
        }
    }

    fun updateEnd(ifaceName: String, value: String) {
        _state.update { s ->
            s.copy(rows = s.rows.map { if (it.iface.name == ifaceName) it.copy(endIp = value) else it })
        }
    }

    fun current(): Map<String, IpRange> =
        _state.value.rows.associate { it.iface.name to IpRange(it.startIp, it.endIp) }
}
