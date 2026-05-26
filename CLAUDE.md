# Hello Claude!
I hope you're doing great buddy! And welcome back for this new session!

## What this project is

**Discovery Tools** is a Kotlin Multiplatform app (Android / iOS / Desktop) for network discovery on the local network. See `README.md` for the user-facing flow. In short:

1. List the machine's network interfaces, let the user pick one or more.
2. For each picked interface, let the user filter / select an IP range.
3. Let the user pick one or more discovery methods (Bonjour, UDP broadcast, per-IP UDP probe, ping, HTTP endpoint call) and run them.
4. "Custom" discovery is **parameter-driven**, not user-supplied code: the user configures *what packet to send over which protocol*, or *which API to call and what response shape to expect*. There is no dynamic code loading (iOS forbids it).

## Handling a Task
1. If the task is not too simple, use Claude Code's built-in plan mode to create a comprehensive plan of what needs to change, where, with code links and code snippets (especially of data structures).
2. Ask me any questions about things that are uncertain in the plan (as a numbered list).
3. Update the plan with my answers.
4. Implement and test frequently.
5. Review and cleanup, remove unnecessary comments.
6. Enjoy!

## Core Principles

### Keep It Simple Stupid (KISS)
- Write the simplest code that works
- Avoid over-engineering
- Don't add features that aren't requested
- Prefer clarity over cleverness
- Remove unnecessary abstractions

### One Feature = One File
When adding a new feature, create a new file for that feature. Ideally, new features are "wired up" with just a few lines of code for configuration and setup.

### Clean Architecture
Have dedicated files for `SomethingView`, `SomethingViewModel` and `SomethingUseCase` where applicable.

**Example:** For the interface picker screen:
- `InterfacePickerView.kt`
- `InterfacePickerViewModel.kt`
- `ListNetworkInterfacesUseCase.kt`

### Discovery Method Abstraction
All discovery methods (built-in or custom) implement a single shared contract in `shared/commonMain`, e.g.:

```kotlin
interface DiscoveryMethod {
    val id: String
    fun run(target: DiscoveryTarget): Flow<DiscoveryResult>
}
```

A new built-in method = one file in `shared/commonMain/.../discovery/` implementing this interface. Custom user-configured methods are *instances* of a generic `ConfigurableProbeMethod` (UDP/TCP/HTTP + payload + match rule), not new classes.

## Platform-Specific Code

**NEVER use actual/expect.**

Use simple dependency injection with static providers.

### Pattern Example

In `shared/src/commonMain/.../net/NetworkInterfaceProvider.kt`:
```kotlin
interface NetworkInterfaceProvider {
    fun list(): List<NetInterface>
}

object NetworkInterfaces {
    lateinit var provider: NetworkInterfaceProvider
        private set

    fun setProvider(p: NetworkInterfaceProvider) {
        provider = p
    }
}
```

In `shared/src/androidMain/.../net/NetworkInterfaceProviderAndroid.kt`,
`shared/src/iosMain/.../net/NetworkInterfaceProviderIos.kt`,
`shared/src/jvmMain/.../net/NetworkInterfaceProviderDesktop.kt`:
implement `NetworkInterfaceProvider` with the platform API
(`java.net.NetworkInterface` on JVM/Android, `getifaddrs` on iOS).

Wire up in platform entry points (`MainActivity`, `iOSApp`, `desktopApp/main.kt`).

## Serial-port Discovery (desktop only)

A second top-level tab. The `SerialPortProvider` interface lives in `shared/commonMain`, but is only implemented in `jvmMain` (via **jSerialComm**) and only wired in `desktopApp/main.kt`. The `MainTabs` composable hides the Serial tab when `SerialPorts.isAvailable` is false, so Android and iOS never see it. Do not attempt to wire a serial provider on mobile targets — it's deliberately desktop-only.

## Platform Notes (network-discovery specific)

These are the parts where each platform actually differs — keep them in mind when implementing or reviewing.

### Bonjour / mDNS
- **Desktop (JVM):** JmDNS.
- **Android:** `NsdManager` + hold a `WifiManager.MulticastLock` while scanning.
- **iOS:** `NWBrowser` (preferred) or `NetService`.

### Ping
- ICMP from userland is restricted on Android (no root) and iOS. Default to a TCP-connect "ping" on a configurable port, or `InetAddress.isReachable` (which also falls back to TCP 7) on JVM/Android. Surface this in the UI so users know it's not raw ICMP.

### UDP broadcast / per-IP UDP probe
- `DatagramSocket` on JVM/Android.
- `NWConnection` (UDP) on iOS.
- Remember to set `setBroadcast(true)` for the broadcast case.

### iOS local-network permission
- Add `NSLocalNetworkUsageDescription` and `NSBonjourServices` to `iosApp/iosApp/Info.plist`.
- The system prompt only fires after the first multicast / Bonjour call — the onboarding step in the README is the right moment to trigger it.

### Android permissions
Required in `androidApp/src/main/AndroidManifest.xml`:
- `INTERNET`
- `ACCESS_NETWORK_STATE`
- `ACCESS_WIFI_STATE`
- `CHANGE_WIFI_MULTICAST_STATE` (mDNS)
- `NEARBY_WIFI_DEVICES` on API 33+ for local network scans

## Building & Testing

### Desktop (JVM)
```bash
./gradlew :desktopApp:run
```

### Android
```bash
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:installDebug
```

Or open the project in Android Studio and run on a device/emulator.

### iOS
```bash
./gradlew :shared:iosSimulatorArm64Test
```

Or open `iosApp/iosApp.xcodeproj` in Xcode and run from there.

### Testing
- All shared code should be unit-testable from `commonTest`.
- Test frequently to catch compilation errors.
- Build after every significant change.
- Desktop is the fastest target for iterating on shared logic.

## Project Structure

```
discoverytools/
├── shared/                 # KMP shared module
│   └── src/
│       ├── commonMain      # Shared logic, UI (Compose Multiplatform), discovery contracts
│       ├── androidMain     # Android-specific providers (NsdManager, etc.)
│       ├── iosMain         # iOS-specific providers (NWBrowser, getifaddrs, etc.)
│       ├── jvmMain         # Desktop-specific providers (JmDNS, java.net.*)
│       ├── commonTest / androidHostTest / iosTest / jvmTest
├── androidApp/             # Android app entry point + manifest + resources
├── desktopApp/             # Desktop (JVM) app entry point
└── iosApp/                 # iOS app wrapper (Xcode project, Info.plist)
```

Package root: `it.curzel.discoverytools`.

## Key Technologies

- Kotlin Multiplatform, Compose Multiplatform
- Targets: Desktop (JVM), Android, iOS
- Networking: `java.net` / `kotlinx.coroutines` on JVM+Android, `Network.framework` on iOS, Ktor client for HTTP
- mDNS: JmDNS (desktop), `NsdManager` (Android), `NWBrowser` (iOS)

## Style Guidelines

- Stick to style and preferences existing in the current codebase
- After implementing changes, run a code review on all edited files
- Before marking tasks as completed, remove all unnecessary comments
- Implement the cleanest and simplest possible version of features

## Development Workflow

1. **Make changes**: Edit code in the appropriate source set (`commonMain`, `androidMain`, `iosMain`, `jvmMain`) or app module.
2. **Build**: Run the gradle build for the target you touched.
3. **Test**: Run on the target platform (desktop is fastest for iteration on shared logic; verify mDNS / permissions on Android + iOS).
4. **Review**: Clean up and remove unnecessary code/comments.
5. **Commit**: Commit frequently with clear messages.

## Remember

- Keep it simple
- One feature = one file
- No actual/expect — use DI with static providers
- Custom discovery is configuration, not code
- Test frequently
- Build on all platforms before considering a task complete
