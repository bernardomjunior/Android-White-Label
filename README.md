# Android White Label

A white-label baseline for apps: Compose Multiplatform (Android and Desktop today, iOS and Web later), Koin, Ktor and kotlinx.serialization. Future projects are forked from it. See `CLAUDE.md` for the rules every change must follow.

## Modules

| Module | Purpose |
|---|---|
| `:app` | Android entry point (application class, manifest, release mock guard). |
| `:desktopApp` | Desktop (JVM) entry point. |
| `:shared` | Shared UI, Koin startup (`initKoin`), sample health screen and the project's mock JSON files (`shared/mocks/`). |
| `:core:common` | Small shared utilities (logging abstraction). |
| `:core:network` | Network library: contract, Ktor implementation, Koin module. See `core/network/README.md`. |
| `:core:network-mock` | Mock engine, used only by `:core:network` and only in mock builds. |
| `build-logic` | Gradle plugins that package the mock files and keep them out of release builds. |

## Commands

```
make run desktop    # run the Desktop app
make run android    # install and launch on a connected device or emulator
make test           # all unit tests (JVM and Android host)
```

Use `gradlew.bat` instead of `./gradlew` on Windows. The `make` targets already pick the right one.

## Mock network

By default the app calls the real network configuration. The placeholder base URL (`api.example.com`) does not exist, so the sample screen shows "The request failed" until you set a real URL or use mocks.

To answer requests from the JSON files in `shared/mocks/`, set `USE_MOCK_NETWORK=true` before Gradle or Android Studio starts:

```
USE_MOCK_NETWORK=true make run desktop
```

On Windows PowerShell: `$env:USE_MOCK_NETWORK="true"`, then `make run desktop`. After changing the variable, stop running daemons with `./gradlew --stop` and restart Android Studio.

Release builds never accept the flag: with it set, `assembleRelease` fails on purpose, and `verifyNoMockFiles` checks that no mock file or mock class is packaged.

The mock file format is documented in `core/network/README.md`.

## Using this project as a fork

1. Replace `PlaceholderNetworkConfig` in `:shared` with the real base URL and settings.
2. Replace the sample `shared/mocks/` files with mocks for your API.
3. Replace the sample health screen with your own features, each with `@PreviewLightDark` previews (see `CLAUDE.md`).
