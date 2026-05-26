# Discovery Tools

A cross-platform app for discovering devices on your local network.

Built with Kotlin Multiplatform and Compose Multiplatform — runs on **Android**, **iOS**, and **Desktop** (Windows / macOS / Linux).

## What it does

1. Lists the network interfaces on your machine — pick one or more.
2. For each interface, filter or narrow down the IP range you want to scan.
3. Pick one or more discovery methods and run them.

### Built-in discovery methods

- **Bonjour / mDNS** — JmDNS on desktop, `NsdManager` on Android, `NWBrowser` on iOS.
- **UDP broadcast** — send a custom payload to the subnet broadcast address.
- **UDP probe** — send a custom payload to every IP in the selected range.
- **Ping** — TCP-connect "ping" (raw ICMP isn't available without root on mobile).
- **HTTP endpoint call** — hit a configurable endpoint on each host and match on the response.

### Custom discovery

Custom methods are **configuration, not code**. You describe *what packet to send over which protocol* (UDP/TCP/HTTP), the payload, and a match rule for the reply. There is no dynamic code loading — iOS forbids it, and configuration is enough for the vast majority of real-world probes.

### Serial-port discovery (desktop only)

The desktop build also scans serial ports: you provide a packet to send, and it tries each available port with common baud-rate / framing combinations to see what responds. Hidden on mobile.

## User flow

1. Launch the app.
2. First-run onboarding asks for the permissions each platform needs.
3. Pick network interfaces.
4. For each interface, pick an IP range.
5. Pick discovery methods (built-in or custom).
6. Run the scan and watch results stream in.

## Building

### Desktop (JVM)

```bash
./gradlew :desktopApp:run
```

### Android

```bash
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:installDebug
```

Or open the project in Android Studio.

### iOS

Open `iosApp/iosApp.xcodeproj` in Xcode and run, or run the shared tests:

```bash
./gradlew :shared:iosSimulatorArm64Test
```

### Tests

```bash
./gradlew :shared:allTests
```

## Project structure

```
discoverytools/
├── shared/                 # KMP shared module
│   └── src/
│       ├── commonMain      # Shared logic, Compose UI, discovery contracts
│       ├── androidMain     # NsdManager, DatagramSocket, etc.
│       ├── iosMain         # NWBrowser, NWConnection, getifaddrs
│       └── jvmMain         # JmDNS, java.net.*, jSerialComm
├── androidApp/             # Android entry point + manifest
├── desktopApp/             # Desktop (JVM) entry point
└── iosApp/                 # Xcode project + Info.plist
```

Package root: `it.curzel.discoverytools`.

## Architecture

- **No `actual`/`expect`.** Platform behavior is wired through simple DI: an interface lives in `commonMain` (e.g. `NetworkInterfaceProvider`), each platform module implements it, and the platform entry point calls `setProvider(...)` at startup.
- **One feature, one file.** Views, view-models, and use-cases each live in their own file (e.g. `InterfacePickerView`, `InterfacePickerViewModel`, `ListNetworkInterfacesUseCase`).
- **All discovery methods share one contract** — `DiscoveryMethod` in `shared/commonMain/.../discovery/`. Built-in methods are individual classes; custom methods are instances of a generic `ConfigurableProbeMethod`.

## Platform notes

- **iOS** — `NSLocalNetworkUsageDescription` and `NSBonjourServices` must be declared in `Info.plist`. The local-network prompt only fires after the first multicast / Bonjour call.
- **Android** — needs `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `CHANGE_WIFI_MULTICAST_STATE` (for mDNS), and `NEARBY_WIFI_DEVICES` on API 33+.
- **Ping** — userland ICMP is restricted on Android and iOS, so "ping" is a TCP-connect probe by default. The UI surfaces this so users aren't surprised.

## Contributing

PRs are welcome. Before opening one:

- Keep changes small and focused — one feature per file where possible.
- Build for every target you've touched (desktop is fastest for shared-logic iteration; verify Android + iOS for anything network- or permission-related).
- Run `./gradlew :shared:allTests`.

See [`CLAUDE.md`](CLAUDE.md) for the design principles the codebase follows.

## License

TBD.
