# Specification

Living specification for the Android White Label project. It complements `CLAUDE.md` (rules) and describes **what** we build and **in which order**.

## 1. Global principles

1. **CMP from day one.** The project is a Kotlin/Compose Multiplatform project from the first commit, not an Android project that will be migrated later. Shared code lives in `commonMain` and never imports `android.*`, `java.*` or Android-only libraries.
2. **Feature = module.** Every feature is one independent Gradle module. No feature module depends on another feature's internals.
3. **Replaceable features.** Each module exposes a small, stable public contract (interfaces + models, pure Kotlin) and keeps everything else `internal`. Replacing a feature means swapping the module for another one that implements the same contract, and changing one Koin binding in the app entry point. Consumers do not change.
4. **Implementations are selected by DI, not by build variants.** When a feature needs different behavior for a context (for example mocked vs. real network), the module ships both implementations of the same contract as separate Koin modules, and the app entry point chooses which one to load. No Android product flavors are used anywhere, because they do not exist outside the Android target.
5. **Brand-agnostic.** All rules from `CLAUDE.md` apply (Kotlin only, Koin, Ktor, kotlinx.serialization, versions only in `gradle/libs.versions.toml`).
6. **No XML-era dependencies.** The project is Compose only. `appcompat`, `material` (Views), `espresso` and similar View-based libraries are not used and must be removed from the current build files.

## 2. Project structure (target)

```
:app                  Android application: thin entry point (Application, MainActivity), reads useMockNetwork, calls the shared startup
:desktopApp           Desktop application (Windows and Linux): thin entry point (main function, window), reads useMockNetwork, calls the shared startup
:shared               KMP library: root `App()` composable, Koin startup (`initKoin(useMockNetwork)`), sample screen. Used by both entry points
:core:common          KMP library: `DataResult`, `DispatcherProvider`, `AppLogger` (Kermit-backed implementation), Koin `commonModule`
:core:network         KMP library: public contract + live implementation + mock implementation
:feature:<name>       KMP library, one per feature (added later)
```

- **Targets (initial):** `android` and `jvm` (Desktop, which covers **Windows and Linux**). iOS and Web are not targets for now. Adding one later means adding the target and its platform glue (engine binding), with no change to `commonMain`.
- **Library modules** use the Kotlin Multiplatform plugin with the AGP 9 KMP Android library plugin (`com.android.kotlin.multiplatform.library`) for the Android target.
- **`:app`** stays a pure Android application module (AGP 9 does not allow combining it with the KMP plugin). `:desktopApp` is a Compose Desktop (JVM) application that runs on **Windows and Linux** from the start. Both entry points stay thin: all UI and DI setup live in `:shared`, so a new platform entry point only adds a `main`/`Application` and the flag value.
- **Source sets:** `commonMain`, `commonTest`, plus `androidMain` and `jvmMain` only for platform glue. `commonTest` runs on the JVM target (`jvmTest`) and on the Android host (`testAndroidHostTest`).
- **Gradle DSL:** the KMP Android target is configured with the `android { }` block (the older `androidLibrary { }` name is deprecated).
- Inside every module, the contract package is public and the implementation package is `internal`.

## 3. Goal 1: Network module (`:core:network`)

### 3.1 Objective

One module that:

1. **Wraps an HTTP library** (Ktor Client). No other module imports Ktor types. The library can be replaced by changing only this module.
2. **Has a mock implementation.** It implements the same network contract but answers calls from JSON files stored in the module's resources instead of reaching the internet. Features run offline with realistic responses and no code changes.

### 3.2 Live vs. mock: Koin modules

The module exposes one shared Koin module and two interchangeable engine modules:

| Koin module | Binds | Contains |
|---|---|---|
| `networkModule` | `NetworkClient` (`KtorNetworkClient`) over an `HttpClientEngine` supplied by one of the two modules below | Client setup, plugins, error mapping |
| `liveNetworkEngineModule` | The platform engine (OkHttp on Android and JVM) | Real network calls only |
| `mockNetworkEngineModule` | A Ktor `MockEngine` driven by JSON mock files | Mock parser, matcher, scenario state, resource file source |

Selection happens in the app entry point, never inside feature code:

```kotlin
startKoin {
    modules(
        networkModule,
        if (useMockNetwork) mockNetworkEngineModule else liveNetworkEngineModule,
    )
}
```

- `useMockNetwork` is a build-time value read by each **platform entry point** and passed to the shared `initKoin(useMockNetwork)`. It comes from the **environment variable `USE_MOCK_NETWORK`** (`true` enables mocks; unset, empty or any other value means `false`), read in the Gradle build with `providers.environmentVariable("USE_MOCK_NETWORK")`. **Default: `false` (live).** In this spec, `useMockNetwork` means the value of that variable.
  - Set it per shell (`export USE_MOCK_NETWORK=true` on Linux/macOS, `$env:USE_MOCK_NETWORK="true"` in PowerShell or `set USE_MOCK_NETWORK=true` in cmd on Windows) or in CI settings.
  - Android Studio only sees variables present in the environment it was started from, and the Gradle daemon keeps the environment it was started with. After changing the variable, restart Android Studio (or launch it from the shell where it is set) and stop the daemon (`./gradlew --stop`).
  - It is a build input, so the Gradle configuration cache invalidates when it changes.
  - `:app` (Android): exposed through the Android `BuildConfig`, which is allowed there because `:app` is platform code.
  - `:desktopApp` (Windows/Linux): exposed through a small generated Kotlin constant (build-generated, not hand-written) so the value is fixed at build time, not read from the user's machine at runtime.
- Platform engines are bound in `androidMain` and `jvmMain` through an `internal expect`/`actual` Koin module (`platformEngineModule`), included by the public `liveNetworkEngineModule`. The engine is closed when the Koin application closes. A new target (for example iOS with Darwin) only adds one `actual`.
- **Mock files never ship unless mocking is on.** The same `USE_MOCK_NETWORK` environment variable that selects the Koin module also decides whether mock JSON files are packaged:
  - Mock files live in a plain folder (`core/network/mocks/`), **not** in a resource folder, so nothing packages them by default.
  - Only when `useMockNetwork=true` does `:core:network`'s build copy them (plus the generated `index.json`) into a build directory and register it as a Compose resources directory (`compose.resources { customDirectory(...) }`). With the default `false`, the directory is never registered.
  - A build with `useMockNetwork=true` that includes a release build type or a Desktop distribution task fails (the `guardMockRelease` task runs before the release / distribution tasks and stops the build; it is a task, not a configuration-time check, so it only affects builds that actually request those tasks).
  - Verification task `verifyNoMockFiles` inspects the packaged release outputs (APK/AAB and Desktop distribution) and fails if any entry matches `files/mocks/` or `index.json`. It runs as part of release assembly.
- **Mock code:** the mock classes are still compiled into the module. In Android release builds, `useMockNetwork` is a constant `false` in `BuildConfig`, so R8 removes the mock branch and, with it, the mock classes. This is confirmed in the verification step, not assumed. Moving the mock code into its own source set is the fallback if R8 does not remove it.

### 3.3 Source layout

```
core/network/
  mocks/                                 Mock JSON files (plain folder, not packaged by default)
  src/
    commonMain/kotlin/                   Public contract, KtorNetworkClient, error mapping, Koin modules
    commonMain/kotlin/.../mock/          Mock parser, matcher, scenario state, MockEngineFactory (internal)
    androidMain/kotlin/                  OkHttp engine binding
    jvmMain/kotlin/                      OkHttp engine binding
    commonTest/kotlin/                   Unit tests (run on JVM and Android host)
  build/generated/mockResources/files/mocks/   Generated at build time (used only when useMockNetwork=true)
build-logic/                             Included Gradle build: plugin whitelabel.mock-resources (index + copy), with tests
```

### 3.4 Public contract (package `network`, `commonMain`)

Pure Kotlin, no Ktor or Android types.

```kotlin
interface NetworkClient {
    suspend fun <T> execute(request: NetworkRequest, responseType: KType): NetworkResult<T>
}
// plus: suspend inline fun <reified T> NetworkClient.execute(request: NetworkRequest): NetworkResult<T>

data class NetworkRequest(
    val method: HttpMethod,                 // GET, POST, PUT, PATCH, DELETE, HEAD, OPTIONS
    val path: String,                       // relative to base URL, or absolute URL
    val headers: Map<String, String> = emptyMap(),
    val queryParams: Map<String, String> = emptyMap(),
    val body: NetworkBody? = null,          // Json(value + serializer) | Text(content, contentType) | Empty
    val timeoutMillis: Long? = null,
)

sealed interface NetworkResult<out T> {
    data class Success<out T>(val data: T, val statusCode: Int, val headers: Map<String, List<String>>) : NetworkResult<T>
    sealed interface Failure : NetworkResult<Nothing> {
        data class Http(val statusCode: Int, val body: String?, val headers: Map<String, List<String>>) : Failure
        data class Generic(val cause: Throwable) : Failure      // anything not covered above: no connectivity, DNS, TLS, no mock found, unexpected errors
        data class Timeout(val cause: Throwable) : Failure
        data class Serialization(val cause: Throwable) : Failure
    }
}

interface NetworkConfig {          // implemented by the brand config layer
    val baseUrl: String
    val defaultHeaders: Map<String, String>
    val connectTimeoutMillis: Long
    val requestTimeoutMillis: Long
    val loggingEnabled: Boolean
}

fun interface RequestInterceptor { suspend fun intercept(request: NetworkRequest): NetworkRequest }

// helper: inline fun <reified T> jsonBody(value: T): NetworkBody   (picks the serializer of T)
```

`NetworkBody.Json` holds the value together with its `KSerializer`, so encoding needs no reflection. `kotlinx-serialization-json` is exposed as `api` by `:core:network` because of this.

Rules:
- Errors are returned as `NetworkResult.Failure`, never thrown to feature code (except `CancellationException`).
- `NetworkConfig` values come from the brand config. The module never hardcodes URLs or keys.
- The mock choice is not part of `NetworkConfig`: it is decided by which Koin engine module is loaded.

### 3.5 Shared implementation (`commonMain`, `internal`)

- `KtorNetworkClient` implements `NetworkClient` over an injected `HttpClientEngine`.
- Plugins: `HttpTimeout` and Ktor `Logging` (forwarded to `AppLogger` from `:core:common`, with the `Authorization` header hidden). `ContentNegotiation` is **not** used: the client decodes the response text itself with kotlinx.serialization, which lets it accept any `KType` (`Unit` and `String` skip decoding).
- Request building: relative paths are joined to `baseUrl` (absolute URLs are kept), default headers are merged with per-request headers (request wins, case-insensitive), query params are appended, a per-call timeout overrides the default.
- Interceptors (`getAll<RequestInterceptor>()` from Koin) run in registration order before the call.
- Maps Ktor exceptions and status codes to `NetworkResult.Failure` (timeouts, serialization, other IO errors, non-2xx as `Http` with the body). `CancellationException` is rethrown.
- `networkModule` needs three bindings from elsewhere: an `HttpClientEngine` (live or mock engine module), a `NetworkConfig` (app / brand layer) and an `AppLogger` (`commonModule`).

### 3.6 Mock implementation

`mockNetworkEngineModule` binds a Ktor `MockEngine` (multiplatform) that answers from mock definitions. It is all `commonMain` code: no Android APIs.

#### 3.6.1 Where mocks live

One JSON file per mock, organized by folders, in the plain source folder `core/network/mocks/` (the multiplatform replacement for the Android `assets` folder, since `AssetManager` is not available in common code):

```
core/network/mocks/
  <mock-name>.json                      (files directly in the root are fine too)
  <folder>/
    <mock-name>.json
    <subfolder>/
      <mock-name>.json
      <sub-subfolder>/                  (any depth)
        <mock-name>.json
```

Example:

```
mocks/users/get-user-200.json
mocks/users/get-user-404.json
mocks/orders/history/2024/list-orders.json
mocks/folder1/folder1-1/folder1-1-1/some-mock.json
```

Rules for folders:
- **Any depth:** developers can nest folders freely to organize mocks. The scan is fully recursive (folder1 -> folder1-1 -> folder1-1-1 -> ...).
- **Only `.json` files** are read as mocks. Other files (README, notes) and empty folders are ignored.
- **Body files:** large response payloads referenced by `response.bodyFile` must be named `*.body.json` (for example `user-list.body.json`). They live anywhere under `mocks/`, are included in the index so they can be read, but are not parsed as mock definitions.
- **Folder and file names are only for organization:** matching uses file content, never the path or name. The same file name in different folders is allowed.
- **Relative paths:** the generated index stores each file as a path relative to `mocks/` with forward slashes on every OS (for example `folder1/folder1-1/folder1-1-1/some-mock.json`), so Windows and Linux builds produce the same index.
- **`response.bodyFile`** is resolved relative to the mock file's own folder, and may point into subfolders (`bodies/user.json`) or up with `../`, but never outside `mocks/`. A path that escapes `mocks/` is a validation error.
- **Hidden files and folders** (name starting with `.`) are ignored.

**Packaging (mocks only when requested):** the source folder is not a resource directory, so it is never packaged by itself. When `useMockNetwork=true`, a Gradle task copies it to `build/generated/mockResources/files/mocks/` and generates `index.json` there (a list of relative paths), and that directory is registered as a Compose resources directory. At runtime the files are read as `files/mocks/...`. When the variable is not `true` (default), nothing is copied or registered, so no mock file can end up in an APK, AAB or Desktop distribution.

**Directory listing problem:** Compose resources can read a file by known path (`Res.readBytes("files/mocks/...")`) but cannot list a folder. The generated `index.json` solves this. Adding a JSON file under `mocks/` is still enough: the index is regenerated automatically and is never edited by hand.

Files are read through an interface so the parser and matcher are testable without resources:

```kotlin
internal interface MockFileSource {
    suspend fun listMockFiles(): List<String>   // reads index.json
    suspend fun read(path: String): String
}
```

- `ResourceMockFileSource` is the production implementation (Compose resources, `commonMain`).
- Tests use an in-memory fake.

#### 3.6.2 Mock file format (v1)

```json
{
  "schemaVersion": 1,
  "name": "Get user - success",
  "description": "Returns a user by id",
  "request": {
    "method": "GET",
    "url": "/users/{id}",
    "urlMatch": "template",
    "headers": { "Authorization": "Bearer .*" },
    "headersMatch": "regex",
    "queryParams": { "expand": "profile" },
    "body": null,
    "bodyMatch": "none"
  },
  "response": {
    "statusCode": 200,
    "headers": { "Content-Type": "application/json" },
    "body": { "id": "{{path.id}}", "name": "Jane" },
    "bodyFile": null,
    "delayMillis": 300
  },
  "scenario": { "name": null, "requiredState": null, "newState": null },
  "failure": null,
  "enabled": true
}
```

| Field | Required | Description |
|---|---|---|
| `schemaVersion` | yes | Starts at 1. Unknown versions are rejected with a clear error. |
| `name` | yes | Human readable, used in logs and errors. |
| `description` | no | Free text. |
| `request.method` | yes | HTTP verb. |
| `request.url` | yes | Path (starts with `/`, relative to base URL) or full URL. |
| `request.urlMatch` | no | `exact` (default), `prefix`, `regex`, `template` (e.g. `/users/{id}`). |
| `request.headers` | no | Headers that must be present. Names are case-insensitive. |
| `request.headersMatch` | no | `exact` (default) or `regex` for header values. |
| `request.queryParams` | no | Query params that must be present. Extra params are ignored. |
| `request.body` | no | Expected request body (JSON value or string). |
| `request.bodyMatch` | no | `none` (default), `exact`, `json-subset` (all given fields must match), `regex`. |
| `response.statusCode` | yes | Any HTTP status code. |
| `response.headers` | no | Response headers. |
| `response.body` | no | Inline JSON value or string. |
| `response.bodyFile` | no | Path, relative to this mock file's folder, to a `*.body.json` file under `mocks/` for large payloads. Mutually exclusive with `body`. |
| `response.delayMillis` | no | Simulated latency. |
| `scenario` | no | Stateful sequences (first call 401, next call 200). Every scenario starts in state `Started`. A mock with `requiredState` matches only in that state; after a mock answers, its `newState` (if any) becomes the scenario's state. `name` is required when a state is set. |
| `failure` | no | Simulates transport failures instead of a response: `timeout` (`Failure.Timeout`), `no-connection` (`Failure.Generic`), `malformed-response` (invalid JSON body, so `Failure.Serialization` for typed calls). `response` may be omitted when `failure` is set. |

Other rules: unknown keys are rejected (catches typos). Without a `Content-Type` response header, string bodies are sent as `text/plain` and JSON bodies or `bodyFile` as `application/json`. `delayMillis` also applies before a simulated failure.
| `enabled` | no | `false` skips the file. Default `true`. |

Template variables (`{{path.id}}`, `{{query.page}}`, `{{request.body.field}}`) in `response.body` are a phase 2 feature.

#### 3.6.3 Matching rules

1. Load and validate all files once (lazily on first request) and cache them in memory.
2. A request matches when method, URL, and every declared header, query param and body rule match.
3. If several mocks match, the most specific wins (exact > template > prefix > regex; more constraints > fewer). A tie is a configuration error reported with both file names (the call returns `NetworkResult.Failure.Generic`).
4. If none match, return `NetworkResult.Failure.Generic` with a message like "No mock found for GET /x" and log the request.
5. Invalid files never crash the app: they are skipped and logged with path and reason. A strict mode (for tests / CI) makes them throw.

#### 3.6.4 Components (all `internal`, `commonMain`)

- `MockDefinition` (`@Serializable` model) and `MockParser`.
- `MockRepository`: loads, validates and caches through `MockFileSource`.
- `MockMatcher`: pure function `(request snapshot, definitions) -> definition?`.
- `ScenarioStateStore`: in-memory state per scenario, resettable.
- `MockEngineFactory`: builds the `MockEngine` from the above.

### 3.7 Testing

- Tests live in `commonTest` and use `kotlin.test`, `kotlinx-coroutines-test` and Turbine. They run on the JVM target and the Android host test.
- Cover:
  - `MockParser`: valid files, missing fields, unknown schema version, bad JSON.
  - `MockMatcher`: each match mode, specificity ordering, ties, no match.
  - `ScenarioStateStore`: transitions and reset.
  - `KtorNetworkClient` over a Ktor `MockEngine`: success, HTTP error, timeout, serialization error.
  - The generated `index.json` lists every `.json` file under `mocks/` at any depth (including 3+ nested levels and the root), with forward-slash relative paths, ignoring hidden and non-JSON files.
  - Mock definitions in nested folders are all loaded; `*.body.json` files are readable through `bodyFile` but not parsed as mocks; same file name in different folders does not clash; a `bodyFile` path escaping `mocks/` is rejected.
- Tests use an in-memory `MockFileSource` fake, with no platform dependency.

### 3.8 Acceptance criteria

1. Exactly one network module (`:core:network`) exists. Mock and live are two Koin engine modules inside it.
2. All code in `:core:network` except the engine bindings is in `commonMain`, with no `android.*` or `java.*` imports.
3. No module other than `:core:network` imports `io.ktor.*`.
4. Switching between real and mocked network is a change of the `USE_MOCK_NETWORK` environment variable, which both entry points read at build time. No feature code changes and no product flavors.
5. The default is live. A release build with `useMockNetwork=true` fails.
6. **Release outputs contain no mock files:** the packaged release APK/AAB and Desktop distribution have no `files/mocks/` entries and no `index.json`, enforced by the `verifyNoMockFiles` task, not just by convention.
7. Adding a JSON file under `mocks/` is enough to mock a new endpoint.
8. The mock format is documented and covered by tests.
9. The same shared code runs on Android and on Desktop (Windows and Linux): `:app` installs and launches on Android, and `:desktopApp` launches on Linux (`make run desktop`) and on Windows. The sample call works on both.
10. No forbidden technology from `CLAUDE.md` section 2.3 is introduced, and no XML-era dependency remains in the build.

## 4. Implementation steps (Goal 1)

Each step ends in a compiling, tested state. Per `CLAUDE.md`, one terminal command at a time; files are created with the Write/Edit tools.

Status: steps 1 to 11 are **done**; step 12 is next.

1. **Clean the baseline and add all dependencies up front** (done)
   - Remove `appcompat`, `material`, `espresso`, `core-ktx` and other View-based dependencies from `app/build.gradle.kts` and `gradle/libs.versions.toml`. The XML themes were reduced to a bare platform theme (all styling comes from the Compose theme).
   - Add to `gradle/libs.versions.toml` (latest stable versions, looked up at implementation time; verify each publishes KMP artifacts for android and jvm):
     - **Plugins:** Kotlin Multiplatform, Kotlin Compose compiler, Compose Multiplatform (`org.jetbrains.compose`), kotlinx.serialization, AGP KMP library (`com.android.kotlin.multiplatform.library`), AGP application.
     - **Compose:** runtime, foundation, material3, ui, components-resources, plus `androidx.activity:activity-compose` for `:app` and `compose.desktop.currentOs` for `:desktopApp`.
     - **Koin:** `koin-core`, `koin-compose`, `koin-compose-viewmodel`, and `koin-android` for `:app`.
     - **Ktor client:** core, logging, `ktor-client-mock`, and the engine `ktor-client-okhttp` (android, jvm). (`content-negotiation` and `serialization-kotlinx-json` are in the catalog but unused; see 3.5.)
     - **Other:** kotlinx-serialization-json, kotlinx-coroutines (core, test, `kotlinx-coroutines-android` for `:app`, `kotlinx-coroutines-swing` for `:desktopApp`), Kermit, kotlin-test, Turbine.
   - Do not add libraries for later goals (Room, DataStore, Coil, Navigation) yet.
2. **Create the build structure** (done)
   - Register `:core:common`, `:core:network`, `:shared` and `:desktopApp` in `settings.gradle.kts`.
   - Configure the first three as KMP library modules with the targets from section 2.
   - Convert `:app` to a thin Compose Android application using the new catalog (no XML layouts or themes).
   - Create `:desktopApp` as a Compose Desktop JVM application (main class, window, native distribution formats: Deb/Rpm/AppImage for Linux, Msi/Exe for Windows).
3. **`:core:common`** (done): `DataResult` with helpers, `DispatcherProvider`, `AppLogger` + `KermitAppLogger`, `commonModule`, with tests.
4. **Contract** (done): the public types from 3.4 in `:core:network` with KDoc and tests.
5. **Shared implementation** (done): `KtorNetworkClient`, `HttpClientFactory`, error mapping, `networkModule`. Unit tests with a Ktor `MockEngine` (success, URL and header building, bodies, interceptors, HTTP / serialization / timeout / network failures, cancellation, Koin resolution).
6. **Live engine** (done): `internal expect val platformEngineModule` with `actual`s in `androidMain` and `jvmMain` (both `OkHttp.create()`, closed when Koin closes), and the public `liveNetworkEngineModule` in `commonMain` that includes it. Tests check it binds a real (non-mock) engine and that `networkModule` resolves with it, on JVM and Android host.
7. **Mock implementation** (done), each with tests:
   1. `MockDefinition` + `MockParser` (plus `MockPaths` for `bodyFile` resolution).
   2. `MockMatcher`.
   3. `ScenarioStateStore`.
   4. `MockRepository` + `MockFileSource` (in-memory fake for tests, `ResourceMockFileSource` for production).
   5. Gradle logic in the `build-logic` included build (plugin `whitelabel.mock-resources`): the `generateMockResources` task recursively copies `mocks/` (all subfolders, any depth) to `build/generated/mockResources/files/mocks/` and generates `index.json`; `core/network/build.gradle.kts` registers that directory with `compose.resources { customDirectory(...) }` only when `useMockNetwork=true`. Tested by `MockResourcesTest` (`:build-logic:test`). The plugin also clears the output of the Compose Android asset copy before each run, because that task keeps files from earlier runs (without this, mock files from a mock build stayed in the next live AAR).
   6. `MockEngineFactory` and `mockNetworkEngineModule`. Tested end to end through `KtorNetworkClient` with an in-memory file source.
   - Checked: a `USE_MOCK_NETWORK=true` build packages `files/mocks/index.json` in the JVM resources and the AAR assets; the next default build packages neither.
8. **Sample mocks** (done): 8 files under `core/network/mocks/`, in nested folders to prove recursive discovery:
   - `health/get-health-200.json`: `GET /health` (used by the sample screen in step 11).
   - `users/get-user-200.json` (`GET /users/1`) and `users/get-user-404.json` (`GET /users/{id}` template, so any other id is a 404; the exact mock wins for id 1).
   - `users/list/active/get-active-users.json`: `GET /users?status=active`, body from `users/list/active/bodies/active-users.body.json` through `bodyFile` (the body file sits 5 folders deep).
   - `auth/session/get-session-unauthorized.json` and `get-session-ok.json`: scenario `session` (first `GET /session` is 401, later calls are 200).
   - `errors/transport/get-timeout.json`: `GET /slow` with `failure: timeout`.
   - Checked: `USE_MOCK_NETWORK=true ./gradlew :core:network:generateMockResources` copies all of them and generates `index.json`.
9. **Shared startup in `:shared`** (done): `initKoin(useMockNetwork = false, extraModules = emptyList())` in `shared/.../di/InitKoin.kt` starts Koin with `commonModule`, a `NetworkConfig`, `networkModule` and the chosen engine module, then any extra modules from the entry point (this is where the brand layer will later override `NetworkConfig`). `PlaceholderNetworkConfig` (internal, `https://api.example.com`) stands in until the brand layer exists. The root `App()` composable already existed (still a placeholder; the sample screen comes in step 11). `:shared` now has `commonTest` and the Android host test; `InitKoinTest` (3 tests) checks `NetworkClient` resolves in live and mock mode, passing on JVM and Android host.
10. **Wire both entry points** (done):
    - `:app`: `WhiteLabelApplication` (registered in the manifest) starts Koin through `initKoin(BuildConfig.USE_MOCK_NETWORK)`; `MainActivity` shows `App()`. `BuildConfig.USE_MOCK_NETWORK` comes from the environment variable in debug and is a constant `false` in release. The manifest now declares the `INTERNET` permission (needed by the live engine).
    - `:desktopApp`: `main` calls `initKoin(BuildFlags.USE_MOCK_NETWORK)` and shows `App()`. `BuildFlags.kt` is generated by the `generateBuildFlags` task (build directory only, not committed).
    - `:shared` now exposes `koin-core` as `api`, because `initKoin` has Koin types in its signature.
    - Build logic (new plugin `whitelabel.mock-guard` in `build-logic`, package `...buildlogic.guard`, applied to both entry points), tested by `MockFileVerifierTest`:
      - `guardMockRelease` fails when `USE_MOCK_NETWORK=true`. Android: required by `preReleaseBuild`. Desktop: required by every `package*`, `create*Distributable`, `run*Distributable` and `*UberJar` task.
      - `verifyNoMockFiles` fails when an inspected archive has any entry under `files/mocks/` (this covers `index.json`, which lives in that folder) or when there is nothing to inspect. Android: inspects `outputs/apk/release/*.apk` and `outputs/bundle/release/*.aab`, and runs right after `assembleRelease` / `bundleRelease`. Desktop: inspects the runtime classpath jars (the distribution is built from them) and runs before every distribution task. Deb/Rpm/Msi/Exe packages are not opened.
    - Checked: `USE_MOCK_NETWORK=true` makes `:app:assembleRelease` and `:desktopApp:createDistributable` fail at the guard; the default release APK and AAB pass `verifyNoMockFiles`; the Desktop runtime jars pass it too (84 jars).
11. **Sample call** (done, but not yet run on a device or window; that is step 13): the sample screen lives in `shared/.../health/`. `HealthViewModel` (Koin `viewModelOf`, bound in the internal `sharedModule` that `initKoin` loads) calls `GET /health` through `NetworkClient` on creation and on `HealthAction.Refresh`, and exposes one `StateFlow<HealthUiState>` (`Loading`, `Success(statusCode, body)`, `Failure(kind, statusCode, detail)`). `HealthRoute` is the only composable that touches the ViewModel; `HealthScreen` is stateless. `App()` now shows `HealthRoute`. Texts are Compose resources (`shared/src/commonMain/composeResources/values/strings.xml`, `Res` class package `com.bernardo.whitelabel.shared.generated.resources`, internal). With `USE_MOCK_NETWORK=true` the call is answered by `mocks/health/get-health-200.json`; with the default it goes to the placeholder `https://api.example.com` and shows the failure. `HealthViewModelTest` (3 tests) passes on JVM and Android host. `:app` also got `kotlinx-coroutines-android`.
12. **Docs**: `core/network/README.md` with the contract, the Koin modules, the mock format, how to add a mock, how to swap the HTTP library.
13. **Verification**: run unit tests (JVM and Android host), then confirm:
    - **Android:** the release guard fails with `useMockNetwork=true`; with the default (`false`), the release APK has no `files/mocks/` or `index.json` entries (inspect the APK and run `verifyNoMockFiles`); R8 removed the mock classes (inspect the APK/mapping), otherwise apply the fallback from 3.2; with `useMockNetwork=true` in debug, the mock files are packaged and the sample call works.
    - **Desktop on Linux:** `:desktopApp` runs and the sample call works in both modes; the Linux distribution (Deb/Rpm/AppImage) has no mock entries by default and `verifyNoMockFiles` passes.
    - **Desktop on Windows:** the same checks on a Windows machine or CI runner. Windows installers (Msi/Exe) can only be built on Windows, so they are not built from Linux. The shared code is identical, so the Linux run plus a Windows run covers both.
    - Desktop has no R8 step, so mock *classes* stay in the Desktop distribution (unused unless `useMockNetwork=true`). Only the mock *files* are guaranteed absent. ProGuard for the distribution, or moving the mock code to its own source set, is the fallback if that is not acceptable.

## 5. Out of scope for Goal 1

- Real backend endpoints, authentication flows, caching, retry/backoff, offline sync, certificate pinning (the `RequestInterceptor` hook leaves room).
- The brand configuration layer itself (only the `NetworkConfig` interface is consumed).
- Building Windows installers from Linux (not possible); Windows is verified on a Windows machine or CI.
- iOS and Web targets (not needed for now).
- **GraphQL support** (the network module and the mock format are REST only for now; GraphQL is a later goal).
- **Recording real responses into mock files** (a later goal). The mock format in 3.6.2 is the target format for recorded files, so it must stay stable and versioned through `schemaVersion`.

## 6. Developer commands (`Makefile`)

Common commands are stored in the root `Makefile` (it picks `gradlew.bat` on Windows and `./gradlew` elsewhere). New common commands are added there.

| Command | What it does |
|---|---|
| `make run desktop` | Runs the Desktop app (`:desktopApp:run`) |
| `make run android` | Installs the debug app (`:app:installDebug`) and launches `MainActivity` with `adb` on a connected device or emulator |
| `make test` | Runs `jvmTest` and `testAndroidHostTest` in all modules, plus the `build-logic` tests (`:build-logic:test`) |

`make run android` reads `ADB`, `APP_ID` and `MAIN_ACTIVITY` variables (defaults: `adb`, the current application ID, `.MainActivity`); override them on the command line when the brand changes.

## 7. Decisions log

- **Logging:** modules log through the `AppLogger` interface (`:core:common`), never directly through Kermit, so the logging library lives in one class.
- **Response decoding:** done in `KtorNetworkClient` from the response text, not with the Ktor `ContentNegotiation` plugin, so any `KType` can be requested.
- **Build logic:** custom Gradle code lives in the `build-logic` included build (`pluginManagement { includeBuild("build-logic") }`) as plain Kotlin with unit tests, not inline in module build scripts. The release guard and `verifyNoMockFiles` (step 10) go there too.
- **Compose resources in `:core:network`:** the module applies the Compose plugins only to read packaged mock files (`Res.readBytes`). The `Res` class is internal (`publicResClass = false`, package `...core.network.mock.resources`) and always generated (`generateResClass = always`) so the mock code compiles in both modes. `ktor-client-mock` is a main (not test) dependency because the mock engine is production code of this module.
- **Mock parsing is strict:** unknown keys are errors, so a typo such as `statuscode` is reported instead of silently ignored.
- **Mock discovery:** the `mocks/` folder is all a developer touches. The `index.json` needed at runtime (Compose resources cannot list folders) is generated at build time from the folder contents and is never written or edited by hand, never committed, and only exists in the build directory.

- **Previews are mandatory for every screen** (rule in `CLAUDE.md` section 5): `@PreviewLightDark` (`androidx.compose.ui.tooling.preview`, from artifact `org.jetbrains.compose.ui:ui-tooling-preview` in `:shared`; light and dark in one annotation) on the stateless screen, one per meaningful state. `HealthScreen` has 4 (loading, success, HTTP error, timeout). The JetBrains `org.jetbrains.compose.ui.tooling.preview.Preview` (artifact `components-ui-tooling-preview`) is deprecated since Compose Multiplatform 1.10 and is not used. `:shared` adds `ui-tooling` to `androidRuntimeClasspath` and `:app` as `debugImplementation` so Android Studio can render them. Catalog aliases are `compose-tooling` and `compose-tooling-preview` (an alias such as `compose-ui-tooling` clashes with the existing `compose-ui`).

## 8. Open questions

None at the moment.
