# Android White Label

A white-label baseline for apps: Compose Multiplatform (Android and Desktop today, iOS and Web later), Material 3 Expressive, Koin, Ktor and kotlinx.serialization. Future projects are forked from it. See `CLAUDE.md` for the rules every change must follow, and `spec.md` for the sample app plan.

## Modules

| Module | Purpose |
|---|---|
| `:app` | Android entry point (application class, manifest, release mock guard). |
| `:desktopApp` | Desktop (JVM) entry point. |
| `:shared` | Root composable (`App()`, which starts the sample app), Koin startup (`initKoin`), the brand instance (`SampleBrand`) and the project's mock JSON files (`shared/mocks/`). |
| `:sample:dnd` | The sample app: a D&D 5e companion on the free D&D 5e API (bestiary, spellbook, reference for classes, races, equipment, conditions and rules, a level 1 character builder, an encounter builder that works out XP and difficulty, a combat tracker (initiative, hit points, conditions, saved between launches), favorites, settings). Each feature is a package with `presentation`, `domain` and `data` folders. Favorites, saved characters and a response cache are stored with Room, settings with DataStore (Android: app storage; Desktop: `~/.white-label-sample/`). Images load with Coil. In mock builds nothing is cached. |
| `:core:brand` | `BrandConfig`: app name, API base URL, color tokens and `BrandFeatures` (which tabs the brand ships). Pure Kotlin. |
| `:core:ui` | `BrandTheme` (Material 3 Expressive from the brand tokens), the adaptive app shell (bottom bar on phones, navigation rail on wider windows) and shared state components. |
| `:core:common` | Small shared utilities (logging abstraction). |
| `:core:network` | Network library: contract, Ktor implementation, Koin module. See `core/network/README.md`. |
| `:core:network-mock` | Mock engine, used only by `:core:network` and only in mock builds. |
| `build-logic` | Gradle plugins that package the mock files and keep them out of release builds. |

Compose Multiplatform and Material 3 are on `1.13.0-rc01` (public Expressive APIs), which needs Android SDK platform **37.1** installed (`compileSdk`). `minSdk` is 30.

## Commands

```
make run desktop    # run the Desktop app
make run android    # install and launch on a connected device or emulator
make test           # all unit tests (JVM and Android host)
```

Use `gradlew.bat` instead of `./gradlew` on Windows. The `make` targets already pick the right one.

## Mock network

By default the app calls the real API configured in the brand (`SampleBrand.apiBaseUrl`, the D&D 5e API).

To answer requests from the JSON files in `shared/mocks/` instead, set `USE_MOCK_NETWORK=true` before Gradle or Android Studio starts:

```
USE_MOCK_NETWORK=true make run desktop
```

On Windows PowerShell: `$env:USE_MOCK_NETWORK="true"`, then `make run desktop`. After changing the variable, stop running daemons with `./gradlew --stop` and restart Android Studio.

Release builds never accept the flag: with it set, `assembleRelease` fails on purpose, and `verifyNoMockFiles` checks that no mock file or mock class is packaged.

The mock file format is documented in `core/network/README.md`.

## Using this project as a fork

1. Replace `SampleBrand` in `:shared` with your brand (name, API base URL, colors, and the `BrandFeatures` you ship).
2. Replace the sample `shared/mocks/` files with mocks for your API.
3. Replace `:sample:dnd` with your own feature modules (and the call in `App()` and `initKoin`), each screen with `@PreviewLightDark` previews (see `CLAUDE.md`).
