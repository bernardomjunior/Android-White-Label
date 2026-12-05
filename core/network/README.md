# :core:network

Kotlin Multiplatform network module (targets: `android`, `jvm`). It wraps Ktor Client behind a small contract and has a mock mode that answers calls from JSON files. The mock engine lives in its own module, `:core:network-mock`, which is used only by this module and only in mock builds. The JSON files belong to the project that uses the network module (in this repository, `:shared`). Apart from those two modules, nothing imports `io.ktor.*`.

## Contract

Package `com.bernardo.whitelabel.core.network`, pure Kotlin, no Ktor or Android types.

```kotlin
val result: NetworkResult<User> = networkClient.execute(
    NetworkRequest(method = HttpMethod.GET, path = "/users/1"),
)

when (result) {
    is NetworkResult.Success -> result.data
    is NetworkResult.Failure.Http -> result.statusCode      // non-2xx
    is NetworkResult.Failure.Timeout -> result.cause
    is NetworkResult.Failure.Serialization -> result.cause
    is NetworkResult.Failure.Generic -> result.cause        // no connectivity, DNS, TLS, no mock found, ...
}
```

| Type | Purpose |
|---|---|
| `NetworkClient` | `suspend fun <T> execute(request, responseType: KType): NetworkResult<T>`, plus the inline `execute<T>(request)` helper |
| `NetworkRequest` | `method`, `path` (relative to the base URL, or absolute), `headers`, `queryParams`, `body`, `timeoutMillis` |
| `NetworkBody` | `Json` (value + serializer), `Text`, `Empty`. Use `jsonBody(value)` to build a JSON body |
| `NetworkResult` | `Success` or one of `Failure.Http`, `Generic`, `Timeout`, `Serialization`. Failures are returned, never thrown (except `CancellationException`) |
| `NetworkConfig` | `baseUrl`, `defaultHeaders`, timeouts, `loggingEnabled`. Implemented by the app or brand layer |
| `RequestInterceptor` | Changes a request before it is sent. Every interceptor bound in Koin runs, in registration order |

`Unit` and `String` response types skip decoding. Other types are decoded with kotlinx.serialization (unknown keys are ignored in responses).

## Koin modules

| Module | Binds |
|---|---|
| `networkModule` | `NetworkClient`, over an `HttpClientEngine` supplied by one of the two modules below |
| `liveNetworkEngineModule` | The real engine (OkHttp on Android and JVM) |
| `mockNetworkEngineModule` | A Ktor `MockEngine` driven by the project's JSON mock files (real only in mock builds, see below) |

`networkModule` also needs a `NetworkConfig` (app or brand layer) and an `AppLogger` (`:core:common`'s `commonModule`). The shared startup is `initKoin(useMockNetwork)` in `:sample:dnd`; it loads `networkModule` and the chosen engine module. Feature code never chooses.

## Live or mock: `USE_MOCK_NETWORK`

An environment variable read at build time by both entry points. `true` means mock; unset, empty or anything else means live (default).

```
export USE_MOCK_NETWORK=true     # Linux / macOS
$env:USE_MOCK_NETWORK="true"     # PowerShell
set USE_MOCK_NETWORK=true        # cmd
```

Android Studio only sees variables present in the environment it was started from, and the Gradle daemon keeps the environment it was started with. After changing the variable, restart Android Studio (or start it from that shell) and run `./gradlew --stop`.

- `:app` reads it through `BuildConfig.USE_MOCK_NETWORK` (always `false` in release). `:desktopApp` reads a generated `BuildFlags.USE_MOCK_NETWORK` constant.
- Mock code and mock files are part of the build only when it is `true`:
  - `:core:network` depends on `:core:network-mock` only then. In every other build that module is not a dependency, so default and release builds contain no mock code. `mockNetworkEngineModule` still exists (same public name), but it is a stub that fails with a clear message when something asks for the engine. The choice is made in `core/network/build.gradle.kts` by compiling `src/mockEnabled` or `src/mockDisabled`.
  - The project packages its mock files only then (see below).
- Release and distribution builds fail when it is `true` (`guardMockRelease`), and `verifyNoMockFiles` fails if a packaged APK, AAB or Desktop jar contains `files/mocks/` entries.

## Who owns the mock files

The project that uses this module owns the `mocks/` folder and gives it to the network module through the public `MockFileSource` interface (`listMockFiles()` and `read(path)`, paths relative to `mocks/`). In this repository `:sample:dnd` does it:

- `sample/dnd/mocks/` holds the JSON files.
- `sample/dnd/build.gradle.kts` applies the `whitelabel.mock-resources` plugin, which copies the folder and generates `index.json`, and registers it as a Compose resources directory only when `USE_MOCK_NETWORK=true`.
- `ResourceMockFileSource` (in `:sample:dnd`) implements `MockFileSource` with its own `Res` and is bound in Koin (`appModule`).

Another project does the same with its own folder, or implements `MockFileSource` differently (for example reading from disk on Desktop).

## How to add a mock

Put a `.json` file anywhere under `sample/dnd/mocks/` (the project's mocks folder). That is all: the build copies the folder and generates `index.json`, which is never edited by hand or committed.

- Folders can be nested at any depth; they are only for organization. Matching uses file content, never the path or file name.
- Only `.json` files are read. Hidden files and folders (name starting with `.`), other file types and empty folders are ignored.
- Large payloads go in a `*.body.json` file next to the mock (or in a subfolder) and are referenced with `response.bodyFile`. They are not parsed as mocks.
- `mocks/index.json` is reserved for the generated index.

### Mock file format (v1)

```json
{
  "schemaVersion": 1,
  "name": "Get user - success",
  "description": "Returns user 1",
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
    "body": { "id": "1", "name": "Jane" },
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
| `schemaVersion` | yes | Currently `1`. Other versions are rejected. |
| `name` | yes | Used in logs and errors. |
| `description` | no | Free text. |
| `request.method` | yes | HTTP verb. |
| `request.url` | yes | Path starting with `/` (relative to the base URL) or a full URL. |
| `request.urlMatch` | no | `exact` (default), `prefix`, `regex`, `template` (`/users/{id}`). |
| `request.headers` | no | Headers that must be present (names are case-insensitive). |
| `request.headersMatch` | no | `exact` (default) or `regex` for header values. |
| `request.queryParams` | no | Query params that must be present. Extra params are ignored. |
| `request.body` | no | Expected request body (JSON value or string). |
| `request.bodyMatch` | no | `none` (default), `exact`, `json-subset`, `regex`. |
| `response.statusCode` | yes* | Any HTTP status, 100 to 599. *The whole `response` block can be left out when `failure` is set; if `response` is present (for example to add `delayMillis` before a failure), `statusCode` is still required. |
| `response.headers` | no | Response headers. |
| `response.body` | no | Inline JSON value or string. |
| `response.bodyFile` | no | Path relative to this file's folder, to a `*.body.json` file under `mocks/` (`../` is allowed, leaving `mocks/` is not). Exclusive with `body`. |
| `response.delayMillis` | no | Simulated latency (also applied before a simulated failure). |
| `scenario` | no | Stateful sequences. Every scenario starts in state `Started`. A mock with `requiredState` matches only in that state; after it answers, `newState` becomes the state. `name` is required when a state is set. |
| `failure` | no | `timeout` (`Failure.Timeout`), `no-connection` (`Failure.Generic`), `malformed-response` (`Failure.Serialization` for typed calls). |
| `enabled` | no | `false` skips the file. Default `true`. |

Unknown keys are rejected, so typos are reported. Without a `Content-Type` response header, string bodies are sent as `text/plain` and JSON bodies as `application/json`.

### Matching rules

1. All files are loaded and validated once (on the first request) and cached.
2. A request matches when method, URL and every declared header, query param and body rule match.
3. If several mocks match, the most specific wins (`exact` > `template` > `prefix` > `regex`; more constraints beat fewer). A tie is a configuration error naming both files, and the call returns `Failure.Generic`.
4. If none match, the call returns `Failure.Generic` ("No mock found for GET /x") and the request is logged.
5. Invalid files are skipped and logged with path and reason; they never crash the app.

Not supported yet: response templating (`{{path.id}}`), GraphQL, recording real responses into mock files.

## Source layout

```
core/network/
  src/main/                       commonMain: contract (incl. MockFileSource), KtorNetworkClient, error mapping, Koin modules
  src/mockEnabled/                Real mockNetworkEngineModule (compiled only when USE_MOCK_NETWORK=true)
  src/mockDisabled/               Stub mockNetworkEngineModule (compiled in every other build)
  src/android/, src/jvm/          OkHttp engine binding (internal expect/actual platformEngineModule)
  src/test/                       commonTest: tests (run on JVM and the Android host)
core/network-mock/                Mock engine: parser, matcher, scenarios, createMockEngine(). Never depends on :core:network.
sample/dnd/mocks/                 This project's mock JSON files (packaged only when USE_MOCK_NETWORK=true)
```

Build logic for the mock files (`whitelabel.mock-resources`, applied in `:sample:dnd`) and the release guard (`whitelabel.mock-guard`) lives in the `build-logic` included build, with its own tests.

## How to swap the HTTP library

Only this module knows Ktor. To use another library:

1. Write a new implementation of `NetworkClient` that maps your library's results to `NetworkResult` (see `KtorNetworkClient` and `ErrorMapping`).
2. Bind it in a Koin module in place of `networkModule`. The engine modules are Ktor specific and are not needed.
3. Feature code does not change: it only knows `NetworkClient`, `NetworkRequest` and `NetworkResult`.
4. The mock mode would need a new engine for that library. The matching and parsing code in `:core:network-mock` is independent of Ktor (only the engine factory uses it) and can be reused.

To add a platform (for example iOS), add the target and one `actual` for `platformEngineModule` (for iOS, the Darwin engine). `commonMain` does not change.
