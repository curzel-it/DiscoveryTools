package it.curzel.discoverytools.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import it.curzel.discoverytools.ui.interfaces.InterfacePickerView
import it.curzel.discoverytools.ui.methods.DiscoveryMethodsView
import it.curzel.discoverytools.ui.mode.ModePickerView
import it.curzel.discoverytools.ui.onboarding.OnboardingView
import it.curzel.discoverytools.ui.permissions.PermissionsAlertView
import it.curzel.discoverytools.ui.range.IpRangeFilterView
import it.curzel.discoverytools.ui.run.DiscoveryRunView
import it.curzel.discoverytools.ui.serial.SerialDiscoveryView

@Composable
fun AppHost() {
    val navigator = remember { AppNavigator() }
    val screen = navigator.current
    val (steps, currentIndex) = navigator.breadcrumbsFor(screen)

    Column(modifier = Modifier.fillMaxSize()) {
        if (steps.isNotEmpty()) {
            Breadcrumbs(steps = steps, currentIndex = currentIndex)
        }
        when (screen) {
            Screen.Onboarding -> OnboardingView(onDone = navigator::goOnboardingDone)
            Screen.PermissionsAlert -> PermissionsAlertView(onRetry = navigator::retryPermissions)
            Screen.ModePicker -> ModePickerView(onPick = navigator::pickMode)
            Screen.InterfacePicker -> InterfacePickerView(onNext = navigator::goToRangeFilter)
            is Screen.IpRangeFilter -> IpRangeFilterView(
                interfaces = screen.interfaces,
                seed = navigator.pickedRanges,
                onNext = navigator::submitRanges,
            )
            is Screen.Methods -> DiscoveryMethodsView(
                targets = screen.targets,
                onNext = { methods -> navigator.startRun(screen.targets, methods) },
            )
            is Screen.Run -> DiscoveryRunView(
                targets = screen.targets,
                methods = screen.methods,
                onRestart = navigator::reset,
            )
            Screen.SerialScan -> SerialDiscoveryView()
        }
    }
}
