package it.curzel.discoverytools.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import it.curzel.discoverytools.discovery.DiscoveryMethod
import it.curzel.discoverytools.domain.DiscoveryTarget
import it.curzel.discoverytools.domain.IpRange
import it.curzel.discoverytools.domain.NetInterface
import it.curzel.discoverytools.serial.SerialPorts

enum class Mode { Network, Serial }

sealed interface Screen {
    data object Onboarding : Screen
    data object PermissionsAlert : Screen
    data object ModePicker : Screen
    data object InterfacePicker : Screen
    data class IpRangeFilter(val interfaces: List<NetInterface>) : Screen
    data class Methods(val targets: List<DiscoveryTarget>) : Screen
    data class Run(val targets: List<DiscoveryTarget>, val methods: List<DiscoveryMethod>) : Screen
    data object SerialScan : Screen
}

class AppNavigator(initial: Screen = Screen.Onboarding) {
    var current by mutableStateOf(initial)
        private set

    var pickedInterfaces: List<NetInterface> = emptyList()
        private set
    var pickedRanges: Map<String, IpRange> = emptyMap()
        private set

    private val modeStepAvailable: Boolean get() = SerialPorts.isAvailable

    fun goOnboardingDone() {
        current = if (modeStepAvailable) Screen.ModePicker else Screen.InterfacePicker
    }

    fun showPermissionsAlert() {
        current = Screen.PermissionsAlert
    }

    fun retryPermissions() {
        current = if (modeStepAvailable) Screen.ModePicker else Screen.InterfacePicker
    }

    fun pickMode(mode: Mode) {
        current = when (mode) {
            Mode.Network -> Screen.InterfacePicker
            Mode.Serial -> Screen.SerialScan
        }
    }

    fun goToInterfacePicker() {
        current = Screen.InterfacePicker
    }

    fun goToRangeFilter(interfaces: List<NetInterface>) {
        pickedInterfaces = interfaces
        pickedRanges = pickedRanges.filterKeys { name -> interfaces.any { it.name == name } }
        current = Screen.IpRangeFilter(interfaces)
    }

    fun submitRanges(ranges: Map<String, IpRange>) {
        pickedRanges = ranges
        val targets = pickedInterfaces.map { i ->
            DiscoveryTarget(i, ranges[i.name] ?: IpRange.fromInterface(i))
        }
        current = Screen.Methods(targets)
    }

    fun goToMethods() {
        if (pickedInterfaces.isEmpty()) {
            current = Screen.InterfacePicker
            return
        }
        val targets = pickedInterfaces.map { i ->
            DiscoveryTarget(i, pickedRanges[i.name] ?: IpRange.fromInterface(i))
        }
        current = Screen.Methods(targets)
    }

    fun startRun(targets: List<DiscoveryTarget>, methods: List<DiscoveryMethod>) {
        current = Screen.Run(targets, methods)
    }

    fun reset() {
        current = Screen.InterfacePicker
    }

    fun breadcrumbsFor(screen: Screen): Pair<List<BreadcrumbStep>, Int> {
        val steps = mutableListOf<BreadcrumbStep>()
        var currentIndex = -1

        if (modeStepAvailable) {
            steps += BreadcrumbStep("Mode", onClick = { current = Screen.ModePicker })
        }

        when (screen) {
            Screen.ModePicker -> {
                currentIndex = if (modeStepAvailable) 0 else -1
            }
            Screen.InterfacePicker -> {
                steps += BreadcrumbStep("Interfaces", onClick = ::goToInterfacePicker)
                currentIndex = steps.lastIndex
            }
            is Screen.IpRangeFilter -> {
                steps += BreadcrumbStep("Interfaces", onClick = ::goToInterfacePicker)
                steps += BreadcrumbStep("Ranges", onClick = { goToRangeFilter(pickedInterfaces) })
                currentIndex = steps.lastIndex
            }
            is Screen.Methods -> {
                steps += BreadcrumbStep("Interfaces", onClick = ::goToInterfacePicker)
                steps += BreadcrumbStep("Ranges", onClick = { goToRangeFilter(pickedInterfaces) })
                steps += BreadcrumbStep("Methods", onClick = ::goToMethods)
                currentIndex = steps.lastIndex
            }
            is Screen.Run -> {
                steps += BreadcrumbStep("Interfaces", onClick = ::goToInterfacePicker)
                steps += BreadcrumbStep("Ranges", onClick = { goToRangeFilter(pickedInterfaces) })
                steps += BreadcrumbStep("Methods", onClick = ::goToMethods)
                steps += BreadcrumbStep("Run")
                currentIndex = steps.lastIndex
            }
            Screen.SerialScan -> {
                steps += BreadcrumbStep("Serial scan")
                currentIndex = steps.lastIndex
            }
            Screen.Onboarding,
            Screen.PermissionsAlert -> return emptyList<BreadcrumbStep>() to -1
        }

        return steps to currentIndex
    }
}
