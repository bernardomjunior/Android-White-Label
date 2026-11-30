# Ideas to think about later

**Status update:** a combination of both ideas was implemented as step 14 of `spec.md`, in the variant you proposed: the mock engine is a separate module (`:core:network-mock`) used only inside `:core:network` and only in mock builds, and the project (`:shared`) keeps its own mock JSON files and hands them over through a public `MockFileSource`. The text below is the original discussion and is kept for reference; where it says "not started" it is out of date.

Two ways to restructure the network and mock code, discussed after step 11 of the spec. At the time neither was started.

## Idea A: separate mock module (`:core:network-mock`)

**What:** move all mock code out of `:core:network` into its own module that depends on `:core:network`.

| Module | Contains |
|---|---|
| `:core:network` | Contract, `KtorNetworkClient`, error mapping, `networkModule`, `liveNetworkEngineModule`, OkHttp engines. No Compose resources, no mock code. |
| `:core:network-mock` | `mockNetworkEngineModule`, parser, matcher, scenarios, `MockEngineFactory`, `mocks/` folder, the `whitelabel.mock-resources` plugin and the Compose resources setup. |

**Choosing mock or live:** `initKoin` would take the engine module as a parameter (`initKoin(networkEngine: Module = liveNetworkEngineModule)`) and the entry point supplies it.
- `:app`: `:core:network-mock` as `debugImplementation`, engine picked from a debug-only source set. The release APK has no mock classes at all.
- `:desktopApp`: add the `:core:network-mock` dependency only when `USE_MOCK_NETWORK=true`.

**Pros**
- `:core:network` becomes a plain Ktor wrapper that could be published as is; no Compose plugin.
- Mock classes are absent from release builds by construction. No reliance on R8, and the Desktop caveat (mock classes stay in the distribution) disappears.
- `verifyNoMockFiles` stays as a second safety net.

**Cons / cost**
- Moderate refactor: about 9 mock source files, their tests and the `mocks/` folder move; Compose resources setup moves.
- `initKoin`, both entry points and `InitKoinTest` change.
- Mock tests need their own copies of the shared test fakes (`TestNetworkConfig`, `RecordingLogger`).
- Spec sections 2, 3.2, 3.3 and the steps need rewriting.
- One more module to maintain.

## Idea B: mock logic stays in `:core:network`, the project supplies the files

**What:** `:core:network` keeps all the mock logic, but the `mocks/` folder and the resource reading move to `:shared` (or any consumer). "Folder path" can only mean a build-time path: at runtime Android cannot read a folder from disk and Compose resources are readable only by the module that owns them.

| Piece | Where it lives |
|---|---|
| Parser, matcher, scenarios, `MockEngineFactory`, `mockNetworkEngineModule` | `:core:network`, as now |
| `mocks/` JSON folder | `:shared` (`shared/mocks/`), so each project keeps its own files |
| `whitelabel.mock-resources` plugin application | `:shared`, pointing at `shared/mocks/` |
| Reading files at runtime | `:shared`, through its own `Res.readBytes("files/mocks/...")` |

**Hand-off:** make the current internal `MockFileSource` public (list files, read one by path). `:shared` implements it and binds it in Koin. `mockNetworkEngineModule` uses whatever is bound instead of its own `ResourceMockFileSource`, which is deleted.

**Pros**
- `:core:network` loses the Compose plugin, `components-resources` and the generated `Res`.
- A project's mocks live with the project; nothing mock-related is copied or registered in `:core:network`.
- Packaging, `verifyNoMockFiles` and the release guard keep working (files still end up under `files/mocks/`).
- Smaller change than Idea A.

**Cons / cost**
- Mock classes stay compiled into `:core:network`: still relies on R8 for release (step 13 checks this) and Desktop distributions still carry them unused.
- `MockFileSource` becomes public API.
- Plugin and Compose resources setup move to `:shared`; sample `mocks/` folder moves.
- Spec sections 3.2, 3.3 and the steps need rewriting.

## Can they be combined?
Yes. Idea B's hand-off (a public `MockFileSource` bound by the project) also fits inside Idea A: the mock module would read files from whatever source the project provides. Doing both gives a library network module, a library mock module and project-owned mock files, at the cost of the most work.

## Suggested moment to decide
Before step 12 (README) would be cheapest, so the docs describe the final layout. If not decided by then, the README is written for the current layout and updated if one of the ideas is adopted.
