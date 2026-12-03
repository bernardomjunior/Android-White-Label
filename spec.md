# Sample app spec: D&D 5e companion

Status: **phases 0 to 8 done, phase 9 (polish) next.** This spec replaces the one-screen health sample with an app that looks like a real project, built on the D&D 5e API. It also exercises the white-label template (brand layer, mocks, Koin, KMP source sets).

## 1. Goals

1. Show the template's features in a realistic app: lists, search, detail navigation, images, offline data, settings, feature flags.
2. Look good on **mobile and desktop** with **Material 3 Expressive** and an adaptive layout.
3. Grow slowly: every phase ends with a working, tested, previewed app. Nothing in a later phase blocks an earlier one.

Out of scope for now: GraphQL (the API offers it, we use REST only), iOS and Web targets, accounts or sync, full books content (the API only has the SRD).

## 2. The API

- Free, open source, **no key and no authentication**. Plain GET requests, JSON responses. Fair-use rate limiting, so we cache.
- Content is the 5e **SRD only** (about 330 monsters, about 320 spells, classes, races, equipment, rules).
- Base URL: `https://www.dnd5eapi.co` with a versioned path. **Verified 2026-11-30:** `/api/2014/...` answers 200, and a `/api/2024/...` path also exists (we use 2014, the 2024 ruleset can be a later brand or settings option). The base URL lives in the app's `NetworkConfig`, never in feature code.
- Verified response facts (curl, 2026-11-30): `GET /api/2014/monsters?challenge_rating=1` returns `{count, results:[{index,name,url}]}` (25 results, so the `challenge_rating` filter works). A monster detail has `size`, `type`, `alignment`, `armor_class` (a list of `{type,value}`), `hit_points`, `hit_dice`, `speed` (map of strings like `"50 ft."`), six ability scores, `proficiencies`, `senses`, `challenge_rating` (a number, can be a fraction), `xp`, `special_abilities`, `actions`, `legendary_actions`, `reactions` and `image`. The image is a path without the ruleset segment (`/api/images/monsters/lion.png`), so the full URL is the host plus that path.
- Shape: a list endpoint returns `{ "count": n, "results": [ { "index", "name", "url" } ] }` (spells also carry `level`). A detail endpoint takes the `index` (`/monsters/aboleth`). Details link to related resources by `{ index, name, url }`.
- Filters on lists (to verify per endpoint): `name`, `level`, `challenge_rating`.
- Main resources: `monsters`, `spells`, `classes`, `subclasses`, `races`, `backgrounds`, `equipment`, `magic-items`, `conditions`, `skills`, `ability-scores`, `damage-types`, `features`, `traits`, `proficiencies`.
- Monster images are partial and spells have none. UI must work without an image.

Known limitation: list items have no type or challenge rating, only the detail does. Showing them on cards needs one request per visible item (see open question Q3).

## 3. Rules from CLAUDE.md that shape this work

- Only multiplatform libraries (Ktor, kotlinx.serialization, Koin, Room KMP or SQLDelight, DataStore, Coil 3, kotlinx-datetime, Kermit).
- Layers: `presentation` (Compose + ViewModel) → `domain` (pure Kotlin) → `data` (Ktor, database), as folders inside the feature module (section 4). One immutable `StateFlow<UiState>` per ViewModel, stateless screen composables.
- No hardcoded brand names, colors, fonts or strings in feature code. Colors and typography come from `MaterialTheme`. Every string is a Compose resource.
- Every screen gets `@PreviewLightDark` previews, one per meaningful state, in the same change as the screen.
- `:core:network` stays a reusable library. Mock files for this API live in `shared/mocks/`.
- `make test` before reporting work as done.

## 4. Module plan

Two structural rules (decided by the user):

1. **The D&D sample app is its own module**, `:sample:dnd`. `:shared` only holds the project's mock JSON files and starts the D&D app (`initKoin` loads its Koin module, `App()` shows its entry composable). `:shared` contains no D&D screens, models or API code.
2. **Clean architecture inside a module, not across modules.** A feature never gets one Gradle module per layer. Its `presentation`, `domain` and `data` layers are **folders (packages) inside the feature module**. The layer rules still apply and are checked in review: `domain` imports no Compose, Ktor or database code; `presentation` depends on `domain` only; `data` implements the `domain` interfaces.

| Module | Content |
|---|---|
| `:core:ui` | Expressive theme (`BrandTheme`), shapes, motion, adaptive scaffold, shared components (search bar, loading, error, empty state, image with placeholder). No feature knowledge. |
| `:core:brand` | `BrandConfig` (app name, color tokens, typography, feature flags, base URL). The single place a fork edits. |
| `:sample:dnd` | The whole D&D app: every feature below, one Koin module, one public entry composable. Depends on `:core:network`, `:core:ui`, `:core:brand`, `:core:common`. |
| `:shared` | Mocks (`shared/mocks/`), `ResourceMockFileSource`, `initKoin`, and the call that starts the D&D app. |

Folder layout inside `:sample:dnd` (source set `commonMain`, package `com.bernardo.whitelabel.sample.dnd`):

```
dnd/
  DndApp.kt              public entry composable (navigation, adaptive shell)
  DndModule.kt           public Koin module, the only thing :shared calls
  common/                code used by more than one feature (SrdApi, paging DTOs, error mapping)
  bestiary/
    presentation/        screens, ViewModels, UiState, previews
    domain/              Monster, MonsterRepository, use cases
    data/                DTOs, mappers, MonsterRepositoryImpl, cache
  spellbook/             same three folders
  favorites/             same three folders (phase 3)
  character/ encounter/ tracker/   later phases, same three folders
```

Rules for the features inside the module:

- A feature does not import another feature's folders. Anything two features need goes in `common/` (or a small `:core:*` module if it is not D&D specific).
- Cross-feature links (for example a spell opening from a monster) use navigation routes declared in `common/`.
- Each feature has a Koin module registered from `DndModule`.
- If a feature outgrows the module and needs to be replaceable on its own, moving its folder into its own module is a mechanical change because it already follows the same layout.

## 5. UI and design

### 5.1 Material 3 Expressive

- Use the Compose Multiplatform Material 3 artifact already in the catalog (`compose-material3`). Expressive APIs are experimental there (`@ExperimentalMaterial3ExpressiveApi`), so opt in per module with a compiler option rather than per call site. **Verified in phase 0:** `compose-material3` 1.9.0 keeps `MaterialExpressiveTheme`, `MotionScheme` and `LoadingIndicator` internal. They are public in 1.13.0-rc01, so the catalog now uses Compose Multiplatform and Material 3 `1.13.0-rc01`, which requires `compileSdk` 37.1 (all modules use `release(37) { minorApiLevel = 1 }`; `minSdk` stays 30, `targetSdk` 37). The opt-in is a compiler option in `:core:ui` only; other modules use its `BrandTheme` and `PreviewTheme`.
- Theme: `BrandTheme` wraps `MaterialExpressiveTheme` with a color scheme, typography and shapes built from `BrandConfig` tokens, plus the expressive motion scheme. Light and dark, dynamic color on Android 12+ only if the brand enables it.
- Components to use where they fit: `LargeFlexibleTopAppBar`, `ButtonGroup` / connected button groups for filters, `FloatingToolbar`, `LoadingIndicator` (wavy), expressive `FloatingActionButton` variants, `SearchBar`, `AssistChip` / `FilterChip`, expressive list items, shape morphing on selection.
- Typography: emphasized styles for titles and numbers (stat blocks, spell levels). Typography is a brand token, never a literal font size in a feature.
- Motion: spatial springs for navigation and pane changes, effects springs for color and alpha. No custom hardcoded durations.

### 5.2 Adaptive layout (mobile and desktop)

Driven by the window size class, not by platform checks.

| Window width | Navigation | Content |
|---|---|---|
| Compact (phones) | Bottom navigation bar | Single pane, list then detail screen |
| Medium (small tablets, narrow desktop window) | Navigation rail | List and detail side by side when the detail is open |
| Expanded (desktop, large tablets) | Permanent or expanded rail with labels | List-detail with a persistent detail pane, optional third pane for related items |

- Use the multiplatform Material 3 adaptive artifacts (`adaptive`, `adaptive-layout`, `adaptive-navigation-suite`) for the navigation suite and list-detail scaffold. **Verified in phase 0:** the navigation suite is `org.jetbrains.compose.material3:material3-adaptive-navigation-suite` (same version as `compose-material3`, package `androidx.compose.material3.adaptive.navigationsuite`) and builds for `android` and `jvm`. The list-detail scaffold (`org.jetbrains.compose.material3.adaptive:adaptive-layout`, own version line, 1.3.0 stable) is added in phase 1.
- Desktop specifics: resizable window with a sensible minimum size, hover and focus states, visible scrollbars, keyboard support (arrow keys in lists, Enter to open, `Ctrl+K` to focus search, Esc to go back), tooltips on icon buttons, right-click optional later.
- Content width is capped on very wide windows (detail text is not stretched across 1900 px).
- Previews cover compact, medium and expanded widths for each screen where the layout differs (each is still `@PreviewLightDark`).

### 5.3 Screen states

Every list and detail screen defines: loading (skeleton or `LoadingIndicator`), content, empty (no results), error with retry, and offline (once caching exists).

## 6. Phased plan

Start slow: phases 0 and 1 deliver one polished vertical slice. Later phases only start when the previous one is merged and green.

### Phase 0: foundations (no new features)

1. Verify the API facts listed in section 2 and the Expressive and adaptive artifact availability in section 5. Record the results here.
2. Add `:core:brand` with a minimal `BrandConfig` and the first brand tokens (the template currently has no brand layer, see the fork notes in `README.md`).
3. Add `:core:ui` with `BrandTheme` (Expressive), the adaptive app scaffold (navigation suite with one destination for now) and the shared state components. Previews for each component.
4. Create the `:sample:dnd` module (build file, registration in `settings.gradle.kts`, `commonMain` and tests) with an empty `DndApp` (the themed adaptive shell) and `DndModule`, following the folder layout in section 4.
5. `:shared` starts the D&D app: `initKoin` loads `DndModule`, `App()` shows `DndApp`. Replace `PlaceholderNetworkConfig` with a config that reads the base URL from `BrandConfig`. The health sample is already removed (files deleted, `App()` is empty until `DndApp` exists).
6. Add `shared/mocks/` files for the endpoints used in phase 1 (a monster list, two or three monster details, one failure, one slow response). Check them in both mock and live mode.

Done when: the app launches on Android and Desktop with the themed adaptive shell from `:sample:dnd`, light and dark, and `make test` passes.

**Progress (2026-11-30):** steps 1 to 6 done. `make test`, `:app:assembleDebug`, `:app:assembleRelease` (with `verifyNoMockFiles`: no mock files) and the mock end-to-end tests (`USE_MOCK_NETWORK=true`, 7 of 7, including the new D&D mocks) pass. What exists:

- `:core:brand`: `BrandConfig` (`appName`, `apiBaseUrl`, `colors`), `BrandColors`, `BrandColorScheme` (ARGB tokens). Feature flags come in phase 3.
- `:core:ui`: `BrandTheme` (Material Expressive + expressive motion), `PreviewTheme`, `AppScaffold` (navigation suite: bottom bar on compact, rail on wider windows), `LoadingState`, `EmptyState`, `ErrorState`, `Modifier.contentMaxWidth()`, previews, mapping tests.
- `:sample:dnd`: `DndApp` (reads the brand from Koin, applies the theme, one Bestiary destination with a placeholder empty state), `DndModule` (empty), strings and icon as Compose resources, preview.
- `:shared`: `SampleBrand` (placeholder name and colors, base URL `https://www.dnd5eapi.co/api/2014`), `BrandNetworkConfig`, Koin bindings, `App()` shows `DndApp`. Mocks in `shared/mocks/dnd/monsters/` (list, filtered list, lion and goblin details from real payloads, a 404 template, a timeout).

Still open: **launching both apps to look at the shell** (not done: needs a device or an interactive desktop window), and deleting the now unused `shared/.../di/PlaceholderNetworkConfig.kt` (user).

### Phase 1: bestiary, read only (first real slice)

1. In `:sample:dnd`, `common/` holds `SrdApi` (`monsters()`, `monster(index)`) and the error mapping from `NetworkResult`. In `bestiary/domain`: `Monster` and `MonsterRepository`. In `bestiary/data`: DTOs, mappers and `MonsterRepositoryImpl`. Unit tests with the mock engine.
2. `bestiary/presentation`: `BestiaryViewModel` (query, challenge rating filter, list state) and `MonsterDetailViewModel`. Stateless `BestiaryScreen` and `MonsterDetailScreen`.
3. UI: search with debounce, challenge rating filter chips, list, detail "stat block" (abilities, AC, HP, speeds, senses, actions). Compact: list then detail. Expanded: list-detail.
4. Previews: loading, content, empty, error, and compact/expanded for the list and the detail.
5. Register the bestiary Koin module in `DndModule` and its routes (type-safe) in `DndApp`.

Done when: the user can search, filter and open monsters on Android and Desktop, using either mocks or the live API, with all states reachable, and the ViewModels are covered by tests (Turbine).

**Progress (2026-12-01):** code complete, tests and builds pass; not yet run by hand on a device or desktop window.

- `:core:ui`: `ListDetailLayout` (Material `ListDetailPaneScaffold` + `rememberListDetailPaneScaffoldNavigator`, keyed by String; one pane on compact windows with a back button and system back through `NavigationBackHandler`, two panes on wider windows with an empty-detail placeholder) and `AppTopBar` (`LargeFlexibleTopAppBar`).
- `:sample:dnd` `common/`: `SrdApi` (generic GET), `ResourceListDto`, `DataError`, network-to-data error mapping, `DataError.message()`.
- `bestiary/domain`: `Monster`, `MonsterSummary`, `AbilityScores`, `abilityModifier`, `ChallengeRatings`, `formatChallengeRating`, `MonsterRepository`.
- `bestiary/data`: `MonsterDto` (speed and senses as JSON maps, boolean flags dropped), mappers, `MonsterRepositoryImpl` (`name` and `challenge_rating` query params).
- `bestiary/presentation`: `BestiaryViewModel` (300 ms debounced search, challenge rating filter, retry), `MonsterDetailViewModel` (per index, retry), `BestiaryScreen` (expressive single-selection `ListItem`, monogram avatar, search field, challenge rating chip with menu; 4 previews), `MonsterDetailScreen` (core stats, ability scores, senses, languages, traits, actions, legendary actions, reactions, width capped; 3 previews), `BestiaryRoute`, `bestiaryModule`.
- Tests: 14 in `:sample:dnd` (challenge rating and modifiers, repository mapping and errors with a fake `NetworkClient`, both ViewModels; Turbine in the detail tests). `make test`, `:app:assembleDebug`, `:app:assembleRelease` (`verifyNoMockFiles`), `:desktopApp:jvmJar` and the mock end-to-end tests pass.
- Known gaps: in mock mode the name search returns the full mock list (extra query params are ignored by the matcher); a detail ViewModel is kept per opened monster until the window closes; Esc and `Ctrl+K` keyboard shortcuts are not done yet (phase 9 polish).

### Phase 2: spellbook

Same structure as phase 1 for spells: filter by level, class and school, detail with description, components and the classes that can cast it. Adds the second navigation destination, which exercises the navigation suite.

**Progress (2026-12-01):** done, except filtering by class (left out: the API's `/spells` has no class filter; classes are listed in the detail) and a hand check on device and desktop.

- `spellbook/domain`: `SpellSummary` (with level), `Spell`, `SpellLevels` (0 to 9), `SpellSchool` (enum of the eight schools, API index), `SpellRepository`.
- `spellbook/data`: `SpellDto`, mappers, `SpellRepositoryImpl` (`name`, `level` and `school` query params; level 0 is a real filter).
- `spellbook/presentation`: `SpellbookViewModel` (debounced search, level and school filters, retry), `SpellDetailViewModel`, `SpellbookScreen` (search, two filter chips; 4 previews), `SpellDetailScreen` (casting time, range, components, duration cards, concentration and ritual chips, material, description, at higher levels, classes; 3 previews), `SpellbookRoute`, `spellbookModule`.
- Shared building blocks extracted to `common/presentation` and used by both features: `SearchField`, `FilterMenuChip` (generic), `Monogram`, `StatCard`, `BackNavigationIcon`.
- `:core:ui`: `AppTopBar` became `AppTopBarLayout`, which collapses the large bar on scroll (`exitUntilCollapsedScrollBehavior` + nested scroll), fixing the always-large bar seen on the device. Both features use it.
- `DndShell`: second destination (Spellbook), with `rememberSaveableStateHolder` so each tab keeps its selection and scroll when switching.
- Mocks in `shared/mocks/dnd/spells/`: list, level 3 filter, Fireball and Fire Bolt details (real payloads), 404 template (`forgotten-spell`).
- Tests: 12 new (repository mapping and errors, both ViewModels), 26 in `:sample:dnd`; 8 mock end-to-end tests (one new for spells). `make test`, `assembleRelease` (with `verifyNoMockFiles`), `desktopApp:jvmJar` pass. The install failed only because the phone was not connected.

### Phase 3: favorites and settings

- Favorites for monsters and spells, stored locally (Room KMP with the bundled SQLite driver, see Q2). Favorites screen and a favorite toggle on lists and details.
- Settings screen with DataStore Preferences: theme mode (system, light, dark), and a brand-flag-controlled option or two.
- Feature flags from `BrandConfig` decide which destinations are visible (this is the white-label demonstration).

**Progress (2026-12-01):** code complete, tests and builds pass; installed on the phone (starts, Room's native library loads, no crash), but the phone screen was locked, so the new tabs were not looked at yet.

- Build: Room 2.8.5 (KMP, bundled SQLite driver 2.6.2) with KSP 2.3.14 (`kspAndroid` and `kspJvm`, schema exported to `sample/dnd/schemas/`, to be committed), DataStore Preferences 1.3.0. Verified that this combination works with Kotlin 2.4.21 and AGP 9.5.3 on both targets.
- Storage per platform: `platformStorageModule` (`expect`/`actual`, like the network engine). Android uses `androidContext()` (so `WhiteLabelApplication` calls `initKoin(...).androidContext(this)` and `:app` depends on `koin-android`); Desktop uses `~/.white-label-sample/` (`dnd.db`, `dnd_settings.preferences_pb`).
- `:core:brand`: new `BrandFeatures` (`bestiary`, `spellbook`, `favorites`, `settings`, all on by default); `BrandConfig.features`; `SampleBrand` sets them explicitly.
- `common/` (shared by features): `Favorite`, `FavoriteKind`, `FavoriteRepository` (+ `observeIndexes`, `toggle`), `ThemeMode`, `SettingsRepository`; Room `DndDatabase`, `FavoriteEntity` (key = kind + `apiIndex`), `FavoriteDao`; `FavoriteRepositoryImpl`, `SettingsRepositoryImpl`; shared UI `FavoriteToggle`.
- Bestiary and spellbook: a star on every list row and in the detail top bar; their ViewModels observe favorites (`favorites` set in the list state, `isFavorite` in the detail state). `MonsterDetailRoute` and `SpellDetailRoute` are now public.
- `favorites/` feature: list grouped into Monsters and Spells with a remove star, adaptive list-detail whose detail pane shows `MonsterDetailRoute` or `SpellDetailRoute` (a deliberate exception to "features do not import each other": this feature composes the others' public routes). Keys are `Monster/goblin`.
- `settings/` feature: theme mode (System, Light, Dark) as one radio button row per theme (first a switch, changed to radio buttons at the user's request, 2026-12-01), one below the other, exactly one selected (choosing another moves the choice, choosing the selected one does nothing; the whole row is the tap target), each with a one-line description of what changes (System follows the device setting, Light and Dark are fixed), and a snackbar "Theme changed to Dark" after a change (user request, 2026-12-01; it was a horizontal segmented button row), stored in DataStore. `AppViewModel` feeds `DndApp`, which passes `darkTheme` to `BrandTheme`.
- `DndShell` builds its destinations from `BrandFeatures` (a disabled tab is hidden, a hidden selected tab falls back to the first). `AppTopBarLayout` got an `actions` slot.
- Tests: 49 in `:sample:dnd` (24 new or updated): ViewModels with an in-memory `FakeFavoriteRepository` and `FakeSettingsRepository`, `SettingsRepositoryImplTest` (in-memory DataStore), and `FavoriteRepositoryImplTest` on the real Room database in memory (JVM only). `make test`, mock end-to-end, `assembleDebug`, `assembleRelease` (`verifyNoMockFiles`) and `desktopApp:jvmJar` pass.
- Known gaps: the saved theme is read asynchronously, so a user with a saved non-system theme may see one frame of the system theme at startup; the JVM prints a native-access warning from the bundled SQLite loader; Room migrations are not needed yet (schema version 1); the favorites row stores name and level only, so a favorite opened offline still needs the network for its detail until phase 4 caching.

### Phase 4: caching and offline

- Cache list and detail responses in the database with a freshness policy. Show cached data first, refresh in the background, show an offline indicator.
- Resolve the list-item enrichment problem (Q3), probably by loading details lazily for visible rows and caching them.
- Image caching through Coil 3 (`coil-network-ktor`), with monster images where the API has them and a themed placeholder otherwise.

**Progress (2026-12-01):** code complete, tests and builds pass; not yet seen running (the phone was not connected), so the offline banner, the row details and the images are unchecked by eye.

Decisions that differ from the bullets above:

- **Time to live plus stale fallback, not stale-while-revalidate.** The SRD almost never changes, so a cached response younger than 7 days (`DndCacheConfig.timeToLive`) is used without asking the API; an older one is refreshed, and kept as a fallback if the API cannot be reached. This avoids a second emission (and a flicker) in every ViewModel. A 404 is never replaced by cached data.
- **One global offline banner**, not one per screen: `OfflineTracker` (behind the `OfflineStatus` interface) turns true when a request fails for lack of connection and false on the next success; `AppViewModel` exposes it and `DndShell` shows `OfflineBanner` at the bottom of the content (so it never sits under the status bar or a screen's top bar).
- **Cache lives in the existing Room database**, version 2, with an automatic migration (`AutoMigration(1, 2)`; schemas `1.json` and `2.json` in `sample/dnd/schemas/`). Table `cached_responses` (`cacheKey`, raw JSON `body`, `fetchedAt`). The key is the path plus the query in alphabetical order. Raw JSON is cached, so cached and live data go through the same decoding.
- **Mock builds never cache** (`DndCacheConfig(enabled = !useMockNetwork)` in `initKoin`), so mock data cannot shadow the real API later. `dndModule` is therefore a function: `dndModule(cache = DndCacheConfig())`.

What exists:

- `common/data`: `SrdApi` is now the caching layer (constructor: client, `CachedResponseDao`, `OfflineTracker`, `origin`, config, clock); `get<T>(path, query)` returns `DataResult<T, DataError>`; `origin` is the API host, used to build image URLs; helpers `cacheKey`, `originOf`.
- Q3 resolved: list rows show "Type · CR n" (for example "Beast · CR 1"). The list only has names, so each row's detail is loaded as the row is composed (`BestiaryAction.RowShown`, at most 4 at a time via a semaphore, each at most once, retried after a failure). Because the detail is cached, opening the monster later is instant and works offline. `MonsterBrief` (type, challenge rating, image URL) is kept in `BestiaryUiState.briefs`.
- Images: Coil 3.6.3 (`coil-compose`, `coil-network-ktor3`) with the OkHttp Ktor engine on Android and JVM. `Monster.imageUrl` = API origin + the `image` path. `AvatarImage` (round, the monogram stays underneath until the picture loads or if it fails) on list rows once the brief is known; `HeroImage` at the top of the stat block, which takes no space when there is no picture or it fails to load. Coil's default caches apply (memory on every platform, disk on Android).
- Tests: 72 in `:sample:dnd` (23 new or updated): `SrdApiTest` (fresh hit, stale refresh, stale fallback when offline, server error fallback, 404 is final, unreadable response not cached, unreadable cache entry replaced, caching off, key and origin helpers), image URL mapping, row brief loading (once per row, retry, at most 4 in parallel), `AppViewModelTest`, and `CachedResponseDaoTest` on real Room. `make test`, mock end-to-end, `assembleDebug`, `assembleRelease` (R8 with Coil, Ktor and Room, `verifyNoMockFiles`) and `desktopApp:jvmJar` pass.
- Known gaps: the room migration 1 to 2 is generated but not run against a real version 1 database (Room's migration test helper needs an instrumented test); images are not loaded in mock mode (the mock files serve no images, so rows keep their monogram); spells have no pictures (the API has none); the favorites list still shows saved name and level only; no cache clearing in settings yet; Desktop has no disk image cache (Coil default).

### Phase 5: reference browsers

Classes, races, equipment, conditions and rules as simple searchable reference lists, reusing the list-detail scaffold. Mostly data work, almost no new UI.

**Progress (2026-12-01):** done. Seen running on the phone (live API): the Reference tab, the kind selector, the class list and a class detail. Not seen: races, equipment, conditions and rules on a device, the wide-window layout, and Desktop.

- **One generic feature, not five.** `reference/` has one list screen and one detail screen for all kinds. Each kind has a DTO and a mapper that turns it into a `ReferenceDocument`: a title, optional subtitle, **facts** (label and value, shown as cards) and **sections** (a localized or API-given heading plus paragraphs). Labels and section titles are enums (`FactLabel`, `SectionTitle`) mapped to Compose resource strings in the UI, so the domain stays free of text. Adding a kind is one DTO, one mapper, one `when` branch and enum entries.
- **Lists are fetched once and searched on the device** (the lists are short: 12 classes, 137 rules, a few hundred equipment items), so typing makes no requests, the search works offline from the cache, and the search text survives switching kind.
- Kinds: Classes (hit die, saving throws, spellcasting ability; proficiencies, skill choices, starting equipment, the spellcasting rules under the API's own headings, subclasses), Races (speed, size, signed ability bonuses, languages; age, alignment, size and language text, traits, subraces), Equipment (category, weapon type, cost, weight, damage, two-handed damage, range, armor class, properties; description and pack contents), Conditions (the API's "- " lines become bullets), Rules (text split into paragraphs with the API's `**bold**` marks removed; the parent rule as the subtitle; top-level rules list their children, since they have no text of their own).
- `reference/presentation`: `ReferenceViewModel` (kind, query, retry; clears the old kind's entries before loading the new one), `ReferenceDetailViewModel`, `ReferenceScreen` (4 previews: kind chips that wrap onto more lines when they do not fit the width (changed from a sideways-scrolling row at the user's request, 2026-12-01), a search button at the top right that opens the search field above the chips with the keyboard up and turns into a close button that hides it and clears the search (user request, 2026-12-01; open state in `ReferenceUiState.isSearchOpen`), list), `ReferenceDetailScreen` (3 previews), `ReferenceRoute` (adaptive list-detail, keys like `Classes/wizard`), `referenceModule`.
- Fifth tab: `BrandFeatures.reference` (on by default), icon `ic_reference`, `DndShell` and `dndModule` updated.
- Mocks in `shared/mocks/dnd/reference/`: a list and a detail per kind (real payloads for elf, longsword, blinded, time and adventuring; the wizard class trimmed to the fields the app reads) and a 404 template per kind, so bard, barbarian, dwarf, dagger, prone and traps show the error state in mock mode.
- Tests: 93 in `:sample:dnd` (21 new): every mapper through the repository (including signed bonuses, armor, pack contents, bullets, paragraph splitting, top-level rules, empty sections left out), both ViewModels (on-device search, case-insensitive, search kept across kinds, old entries never shown under the new kind, retry); 9 mock end-to-end tests (one new, covering every kind). `make test`, mock end-to-end, `assembleDebug`, `assembleRelease` (`verifyNoMockFiles`) and `desktopApp:jvmJar` pass.
- Known gaps: the facts' units are English text from the data layer ("ft.", "lb"); equipment and rule cross-links are plain text, not tappable (a class's subclasses and a rule's children cannot be opened from the detail yet); no spells-for-this-class link; rules are one flat list of 137 (no tree).

### Phase 6: character builder

Multi-step form: race, class, background, ability scores (standard array, point buy, manual), derived modifiers, proficiencies and starting equipment. Characters saved locally. Pure domain logic in `character/domain` with unit tests; stepper UI with expressive buttons.

**Progress (2026-12-01):** code complete, tests and builds pass. Installed on the phone (starts, no crash, so the database migration from version 2 to 3 ran on real data), but the screen was locked, so the new tab was not looked at.

- **Level 1 only, saved as a snapshot.** A character stores everything its sheet needs (racial bonuses, speed, hit die, saving throws, skills, equipment), so the sheet works offline and does not change if the API does. Derived values (scores with bonuses, modifiers, hit points = hit die + CON, armor class = 10 + DEX without armor, initiative, proficiency +2, saves, skill bonuses, passive perception) are computed in `Character`, never stored.
- `character/domain` (pure Kotlin): `Skill` (the 18 SRD skills with their ability and API index), `ScoreMethod`, `AbilityScoreRules` (standard array as a permutation, point buy 8 to 15 with the cost table and 27 points, manual 3 to 18; `assignStandard` swaps values so the array always stays valid, `adjust`/`canRaise`/`canLower` never leave a valid state), `SkillRules` (background skills are given and not choosable again; the class count drops if fewer skills are open), `buildCharacter`, option models, `CharacterRepository`, `CharacterOptionsRepository`. `Ability` and `abilityModifier` moved to `common/domain` and `formatModifier` to `common/presentation`, since the bestiary uses them too.
- `character/data`: own DTOs for `/races`, `/classes`, `/backgrounds` and their details (the reference feature keeps its own). The skill choice is the first proficiency choice whose `from.options` are skills (monk's instrument choice is skipped). Racial bonuses for the same ability add up. Equipment choices are kept as the API's text. `CharacterRepositoryImpl` stores rows in a new Room table `characters` (database version 3, `AutoMigration(2, 3)`, `3.json` exported); lists are text columns, and damaged values fall back to defaults instead of failing. The entity and DAO live in `common/data/db` next to the database, because `common/` never imports a feature.
- `character/presentation`: `CharactersScreen` (list, extended FAB "New character"; 3 previews), `CharacterBuilderScreen` (six steps: race, class, background, ability scores, skills, review with the name and the finished sheet; a row of numbered step chips instead of a progress bar and Previous/Next buttons (user request, 2026-12-01): a chip opens its step once every step before it is complete, shows the choice made ("2. Class: Wizard") and a check when done, and the row scrolls itself so the current step is the first chip (the last steps cannot get there: a row stops at its last item); picking a race, class or background moves to the next step after a 300 ms pause (the picked row shows highlighted, and the tap cannot also land on the next list, which happened on the phone without the pause); ability scores and skills move on through the chips; Save only on the review step; every option row shows its details (speed and bonuses, hit die and saves, skills), loaded for the whole list as soon as it arrives, at most 4 requests at a time, so picking is instant (user request, 2026-12-01; before, only the picked row loaded them); a row whose details failed shows a retry when picked; 6 previews), `CharacterSheetScreen` (core numbers, ability cards with saves, all skills with proficient ones marked, equipment and the choices to settle at the table, delete with a confirmation dialog; 3 previews), `CharactersRoute`, three ViewModels.
- `:core:ui` `ListDetailLayout`: the detail lambda now also gets `replace(key?)`, which swaps the detail without keeping the old one in the back history, or closes it. Saving replaces the builder with the new sheet; deleting closes the sheet. The other four routes ignore it.
- Sixth tab: `BrandFeatures.characters` (on by default), icon `ic_character`, `SampleBrand` sets it.
- Mocks: `shared/mocks/dnd/backgrounds/` (list, acolyte from the real payload, 404 template); the wizard class mock now has its real skill options. In mock mode the builder works with elf, wizard and acolyte; dwarf, halfling and the other classes show the inline error.
- Tests: 130 in `:sample:dnd` (37 new: ability score rules, derived numbers, skill rules, option mapping, entity mapping, Room round trip on JVM, builder, list and sheet ViewModels, detail keys); 10 mock end-to-end tests (one new). `make test`, mock end-to-end, `assembleDebug`, `assembleRelease` (`verifyNoMockFiles`) and `desktopApp:jvmJar` pass.
- Known gaps: no subraces (high elf's +1 INT is missing) and no tool or instrument choices; equipment choices are text, not picked; no armor in the armor class; characters cannot be edited, only created and deleted; the builder keeps its state only while the app runs (not across process death); six tabs in a phone's bottom bar is more than Material's guideline of five, so the brand flags or a "more" menu may be needed later (fixed right after, see below).

**Navigation change (2026-12-01, user request):** the bottom bar was too crowded on phones. Characters is now the first tab, so the app opens on it, and Settings left the bar: it opens from a gear button at the top right of the characters list, shown over the current tab (the tabs keep their state underneath), and closes with its back arrow, Android system back or by tapping any tab. If a brand turns characters off, Settings comes back as a tab so it stays reachable. The bar now has five tabs: Characters, Bestiary, Spellbook, Reference, Favorites. New in `:core:ui`: `SystemBackHandler` (wraps the multiplatform back API). Checked on the phone: opens on Characters, five tabs, gear opens Settings, system back returns to the list.

### Phase 7: encounter builder

Choose party size and level and monsters, compute XP budget and difficulty. Domain rules in pure Kotlin, covered by tests.

**Progress (2026-12-02):** code complete, `make test`, `assembleDebug`, `assembleRelease` and `desktopApp:jvmJar` pass. Not seen on a device or in Desktop yet, so the layout and the back behavior below are unchecked.

- **Not a tab.** The bar already has five tabs, so the builder opens from an encounter button in the Bestiary top bar and is shown as an overlay over the tabs, the same way Settings is (back arrow, system back or any tab closes it). `BrandFeatures.encounters` (on by default, in `SampleBrand`) turns it off; it needs the bestiary, since that is where the button is.
- `encounter/domain` (pure Kotlin): `EncounterRules` has the DMG tables (XP thresholds for levels 1 to 20, multiplier by number of monsters, one step up for a party under 3 and one step down for 6 or more, difficulty from the adjusted XP), `assessEncounter(party, entries)` returns total XP, adjusted XP, multiplier, party thresholds, difficulty (trivial to deadly) and XP per character. The 2014 DMG rules are used because the app is on the 2014 API.
- `encounter/presentation`: `EncounterViewModel` (party size 1 to 10 and level 1 to 20 kept in range, add monster, count up to 20 per monster, remove, clear, error dismiss), `EncounterScreen` (party card with steppers, difficulty card with the XP figures and thresholds, monster rows with count buttons; 3 previews), `EncounterRoute`. A monster's XP comes from its bestiary detail (cached, so usually instant); a row with a spinner shows while it loads, and a failed load shows the error with a dismiss button.
- **The picker is the bestiary list.** "Add monster" shows `BestiaryScreen` with its own `BestiaryViewModel` instance (key `encounter-picker`, so its search is separate from the Bestiary tab), a back arrow and a different title; picking one returns to the builder. `BestiaryScreen` got three optional parameters for this (`title`, `onBack`, `onOpenEncounter`).
- **Recommended monsters (2026-12-02, user request).** The picker has an "Up to Easy / Medium / Hard / Deadly" chip (default "Any difficulty"). It keeps only monsters of which one more copy keeps the encounter at that difficulty or easier (weaker and trivial monsters stay in the list; first version matched the difficulty exactly, changed at the user's request the same day), counting the monsters already chosen (so it changes as the encounter or the party changes). Done by challenge rating, not per monster: `xpForChallengeRating` is the DMG table and `fittingChallengeRatings(party, entries, target)` returns the fitting ratings. The list API only filters one rating per request, so `BestiaryViewModel` got `BestiaryAction.OnlyChallengeRatings`: one request per rating (4 at a time), merged by name. While a difficulty is picked the plain challenge rating chip is hidden (`BestiaryScreen` got `extraFilters` and `showChallengeRatingFilter`). Limits: the picker may fire up to about 30 requests for "Deadly" with a weak party (cached after the first time); a monster whose real XP differs from the table (a few have 0 XP or odd values) is judged by its rating; in mock mode every rating returns the full mock list, so the filter changes nothing; no preview of the picker with the chip yet.
- Tests: 20 new in `:sample:dnd` (9 rules: tables, multiplier steps, party shifts, each threshold edge, worked examples; 11 ViewModel: limits, loading, copies, failure, count limit, remove and clear, assessment follows the inputs). No mock end-to-end test and no new mock files: the builder uses the existing monster mocks.
- Known gaps: the plan is not saved (it lives while the app runs, and is lost on process death); every party member has the same level; the party cannot be filled from saved characters; no custom monsters; the builder does not warn about monsters of very different challenge rating; the multiplier rules are the DMG's, not the 2024 ones; whether the picker's system back wins over the builder's was not checked on a device.

### Phase 8: combat tracker

Offline-first initiative tracker with HP, conditions and turn order, using monsters from the bestiary and saved characters.

**Progress (2026-12-02):** code complete, `make test`, `assembleRelease` and `desktopApp:jvmJar` pass. Not installed or seen on a device or Desktop, so the layout, the dialogs and the back behavior are unchecked.

- **Not a tab, and not a new flag.** It is the second screen of the encounter feature: the encounter builder has "Add to tracker" (adds the encounter's monsters to the fight and opens the tracker) and "Open tracker". So it follows `BrandFeatures.encounters`, and the bar stays at five tabs. It is the first link between two features (encounter to tracker), done through a shared ViewModel, not Navigation Compose; Q5 stays open.
- `tracker/domain` (pure Kotlin): `Combat` is immutable and every change returns a new one. Order is highest initiative first, then highest Dexterity modifier, then who was added first; no initiative goes last. Damage and healing stay between 0 and the maximum (no temporary hit points). `start` gives the first turn, `nextTurn` goes round and adds a round after the last; defeated monsters are skipped, characters at 0 are not (death saves), and if everyone is a defeated monster it still moves on. `remove` of the active creature passes the turn on. `end` keeps the creatures, `clear` removes them. `CombatCondition` has the 15 SRD conditions. `numberedNames` gives `Goblin`, or `Goblin 1`, `Goblin 2`, continuing after the highest number in use.
- `tracker/data`: the whole fight is one JSON text in the existing DataStore (key `combat`), not Room, so no database migration. Loading repairs bad data: unknown kinds fall back to monster, unknown conditions are dropped, hit points are clamped, the active id must exist or the fight is not started, and `nextId` cannot collide with a saved id. Damaged text gives an empty fight.
- `tracker/presentation`: `TrackerViewModel` reads the saved fight first (changes wait for it) and saves after every change; monsters come from `MonsterRepository.monster` (hit points, Dexterity modifier, armor class; cached), characters from `CharacterRepository` (maximum hit points, Dexterity modifier, armor class; level 1 sheet). Starting rolls `d20 + Dexterity modifier` for whoever has no initiative; "Roll initiative" does only that. `TrackerScreen` (4 previews): turn controls, add monster and add character buttons, one card per creature in turn order (initiative badge, name, HP, AC, defeated and conditions, the active one highlighted), a dialog per creature (damage, heal, initiative, condition chips, remove) and a character picker dialog. The monster picker is `BestiaryScreen` again, with its own ViewModel instance (key `tracker-picker`). `TrackerRoute` hosts it.
- Tests: 33 new in `:sample:dnd` (19 rules, 4 saving and repair, 10 ViewModel including changes sent before the saved fight loaded).
- Known gaps: "Add to tracker" adds to the current fight (it does not replace it), so adding the same encounter twice gives more copies; no temporary hit points, death saves, concentration, legendary actions or per-creature notes; no custom creatures (only bestiary monsters and saved characters); initiative of monsters is rolled one by one, not as a group; characters added to the fight are a copy of their hit points at that moment; the dialog's number fields are text fields with a number keyboard (no stepper); whether the tracker's system back wins over the builder's was not checked on a device.

### Phase 9: polish

**Progress (2026-12-02):** partly done. Done and checked by build and unit tests only (not by a screen reader or on a device): the audit below, headings, decorative avatars, font scaling of the avatar, Desktop packaging. Open: Esc and `Ctrl+K`, a second language, Compose UI tests, a scroll and payload performance measurement, and a contrast check.

- **Audit.** No user-visible string is hardcoded in feature code (the only literals are the "•" bullets and previews); no `Color(0x...)` or font size outside tests and `:core:ui` theming; every `contentDescription = null` is an icon beside its own text (tabs, buttons with labels, search and filter chips, images); icon-only buttons all have descriptions; every lazy list has stable keys except two small spinner lists.
- **Screen readers.** `Modifier.heading()` (in `common/presentation/Semantics.kt`) marks the section titles on the monster, spell, reference, character sheet, settings, encounter, tracker and favorites screens. `Monogram` (the letter or number in a circle) is hidden from screen readers unless it has its own meaning, because the row text says the same; the tracker's initiative circle reads "Initiative N". Difficulty, active turn, defeated and conditions are text, not only color.
- **Font scaling.** `Monogram` has a minimum size instead of a fixed one, so large fonts do not clip it. Other layouts were not tested at large font sizes.
- **Desktop packaging.** `:desktopApp:packageUberJarForCurrentOS` builds a 51 MB jar and `:desktopApp:createDistributable` a 154 MB native app image on Linux. The `.deb`, `.rpm`, `.msi` and `.exe` formats were not built (they need `dpkg`, `rpmbuild`, and Windows tools).
- **Localization.** Every string is in Compose resources, so a language is one more `values-xx/strings.xml`. Only English exists; the API's own texts are English, and the unit abbreviations from the data layer (`ft.`, `lb`) are not translated (known gap).
- **Not done, and why.** Esc and `Ctrl+K` need a key handler that reaches the adaptive back stack and the search field of the current screen; skipped rather than half done. Compose UI tests need the multiplatform UI test dependency and a Skiko setup on the JVM, which is not in the catalog yet. Scroll performance needs a device profile; only code-level checks (keys, at most 4 parallel requests, cached details) were done. No contrast measurement was done; colors come from the brand tokens.

Accessibility pass (content descriptions, contrast, font scaling, keyboard focus order), localization of all strings, performance check (list scrolling, large payloads), desktop packaging check, README and `core/network/README.md` kept current.

## 7. Testing and quality

- Unit tests: mappers, repositories (with the mock engine), use cases, ViewModels (Turbine and `kotlinx-coroutines-test`).
- Mock files cover every endpoint the app calls, including failure and slow cases, so the whole app runs in mock mode without internet.
- Screens: previews are the visual check. Add a few `runComposeUiTest` tests for the flows that matter (search, open detail, back).
- Every phase: `make test` passes, `:app:assembleDebug` and `:desktopApp:jvmJar` build, `verifyNoMockFiles` still passes on release.

## 8. Risks

- **Expressive APIs are experimental** and can change between releases. Contain the opt-in inside `:core:ui` so fixes are in one place.
- **Release candidate dependencies.** Compose Multiplatform and Material 3 are on `1.13.0-rc01` (needed for public Expressive APIs). Move to `1.13.0` stable when it ships.
- **Adaptive versions must match Compose Multiplatform.** The CMP what's-new pages list the paired `org.jetbrains.compose.material3.adaptive` version (1.12.2 uses 1.3.0, 1.13.0-rc01 uses 1.4.0-alpha01). With the wrong one, `NavigableListDetailPaneScaffold` and `AnimatedPane` did not resolve on JVM. `ListDetailLayout` therefore uses the plain `ListDetailPaneScaffold` and `NavigationBackHandler` (`org.jetbrains.androidx.navigationevent:navigationevent-compose`), the documented multiplatform back API. Pane animations can be added later with `AnimatedPane` once confirmed for JVM.
- **N+1 requests** for list enrichment (section 2). Mitigated by lazy loading, caching and at most 4 parallel requests (done in phase 4).
- **API changes or downtime.** The API is community-run, so everything must degrade to cached data and clear error states.
- **Room KMP on Desktop** needs the bundled SQLite driver and a database file location per OS. Solved with `~/.white-label-sample/` (works on Linux, macOS and Windows); not yet run in a real Desktop window.
- **Payload size**: monster details are large. Parse only the fields the UI uses (`ignoreUnknownKeys`) and keep DTOs separate from domain models.

## 9. Open questions

- **Q1. Module granularity. Resolved by the user:** the D&D app is one module (`:sample:dnd`), `:shared` only holds mocks and starts it, and layers are folders, not modules. Remaining assumption to confirm: bestiary, spellbook and the other features are packages inside `:sample:dnd` (section 4), not separate Gradle modules. Say so if you want each feature in its own module, with the layer folders inside it.
- **Q2. Local database. Resolved (2026-11-30):** Room KMP, confirmed at the start of phase 3.
- **Q3. List card detail. Resolved:** names only in phase 1, type and challenge rating added in phase 4.
- **Q4. App name and brand. Resolved:** placeholder name and tokens, kept in `BrandConfig`.
- **Q5. Navigation library. Partly resolved (phase 1):** inside a destination, list to detail uses the adaptive list-detail navigator (keys are API indexes), not a NavHost. Top-level destinations are local state in `DndShell`. Phase 2 added the second top-level destination and it still works as local state in `DndShell`. Navigation Compose with `@Serializable` routes is deferred to the first real cross-feature link (for example a spell opened from a monster's description), or phase 3.

## 10. Decisions log

| Decision | Reason |
|---|---|
| D&D 5e API as the sample data source | No key, rich data, fits list/detail/search/offline well. |
| REST only | GraphQL is out of scope for now. |
| The D&D app is its own module, `:sample:dnd`; `:shared` only holds mocks and starts it | User decision. Keeps `:shared` free of sample code so a fork can drop the sample by removing one module. |
| Clean architecture layers are folders inside the feature module, never one Gradle module per layer | User decision. Layer boundaries are kept by package rules and review, with less build overhead. |
| Material 3 Expressive, adaptive by window size class | Requested. One layout logic for mobile and desktop. |
| Start with a read-only bestiary | Smallest slice that proves theme, adaptive layout, network, mocks and previews together. |
| Compose Multiplatform and Material 3 `1.13.0-rc01`, `compileSdk` 37.1 | Expressive APIs are internal in Material 3 1.9.0. The user installed SDK 37.1 for this. |
| Brand colors are ARGB `Long` tokens in pure Kotlin (`:core:brand`); `:core:ui` maps them to a Material color scheme | Keeps the brand layer free of Compose so any module can read it. |
| The concrete brand (`SampleBrand`) lives in `:shared` | A fork replaces one object; feature modules only see `BrandConfig`. |
| Characters are level 1 snapshots; derived numbers are computed, not stored | The sheet works offline and stays the same if the API changes; formulas live in one tested place. |
| Characters is the start tab; Settings opens from its top bar, not from the bottom bar | User decision: six tabs did not fit a phone's bottom bar. |
| Room entities live in `common/data/db`, repositories in the feature | The database must list every entity, and `common/` never imports a feature. |
| The sample brand has an old spellbook theme (parchment, dark red and leather in light; dark leather, antique gold and ruby in dark); brands also define surface container, outline variant and inverse color roles | User asked for the colors of the D&D 3rd edition book. Without the extra roles, bars and cards kept the lavender Material defaults. |
| Screen backgrounds look like paper (old papyrus in light, carbon paper in dark): a brand may set `BrandPaper` tints and `PageBackground` draws stains, fibers, specks and darker edges in code; top bars and list rows are transparent | User request. Drawn instead of an image, so it works on every platform, fits any window size and stays a brand token. |
| List rows show a circle only where there can be a picture or a meaningful value: reference, character builder, spellbook and favorite spell rows have none; favorite monsters show their picture, looked up from the cached monster detail as the row comes into view (the favorites feature uses the bestiary's `MonsterRepository`) | User request: circles with only initials added nothing. Favorites store just the name, so no database change is needed. |
| Drop-down menus are at most 500dp high and scroll beyond that; features use `AppDropdownMenu` from `:core:ui` instead of the Material menu | User request. One component keeps the limit the same everywhere. |
| Opening a reference entry while the search is open hides the keyboard, closes the search and clears the filter first | User request. An empty field left open would take focus again, and reopen the keyboard, on the way back. |
| Every list, scrolling column, drop-down menu and dialog list can be dragged with the mouse: features use `AppLazyColumn`, `AppLazyRow` or `AppScrollColumn` from `:core:ui`, never a bare `LazyColumn`, `LazyRow` or `verticalScroll`. A drag keeps moving after release, a press stops it without clicking, and the collapsing top bar follows. Covered by Compose UI tests in `:core:ui`'s `jvmTest` | User request. Compose scrolls by touch and wheel only. Compose Desktop has no real touch support (Windows, Linux), where a finger commonly arrives as a mouse, so this is also what makes swiping work there. Not yet tried on touch hardware. |
| Android draws edge to edge with transparent system bars: the paper background runs behind the status bar, `App()` reports the shown theme (`onDarkThemeChange`) so `MainActivity` picks matching bar icons, and the shell applies side and keyboard insets | User request: transparent status bar. Installed on the phone 2026-12-02, the look and the keyboard behaviour not yet confirmed by eye. |
| The navigation bar and rail keep the Material default colors, with no brand color or texture | A leather color and texture were tried on 2026-12-02 and the user had them reverted. |
| The Android system navigation bar is fully transparent (`SystemBarStyle.light`/`dark`, not `auto`), so the system buttons sit on the app's navigation bar color | User screenshot showed a white strip: `auto` makes Android add a contrast shade with three-button navigation. Fix installed 2026-12-02, not yet confirmed by eye. |
| Desktop shows scrollbars on lists, scrolling columns and the builder's step row (not in drop-down menus); Android draws none (`expect`/`actual` in `:core:ui`). The Desktop window opens centered at 1200 x 800 dp and cannot be made smaller than 400 x 600 dp | User request. Dragging a scrollbar does not collapse or expand the large top bar. The window values are not yet seen in a real window. |
| Open desktop and touch risks (checked 2026-12-02, not fixed): no on-screen keyboard is requested for text fields on Desktop; no pinch zoom; the Desktop window has an empty title; none of it was tried on a Windows or Linux touch screen | Needs touch hardware or a separate request. |
| The sample brand uses the Alegreya family (Alegreya SC for display, headline and title styles, Alegreya for body, Alegreya Sans for labels). Fonts are Compose resources in `shared/composeResources/font/`, described by `SampleBrandFonts` and passed to `BrandTheme` through `LocalBrandFonts` (`:core:ui`), because `:core:brand` has no Compose. Status (2026-12-02): font files downloaded; `make test`, `:app:assembleRelease` (`verifyNoMockFiles`) and `:desktopApp:jvmJar` pass; installed and started on the phone, the look not yet confirmed by eye. Licenses are in `shared/licenses/fonts/` | User asked for a font close to the D&D books. The books' fonts are commercial, and the user chose open (SIL OFL) lookalikes over the closer CC BY-SA fan fonts. |
