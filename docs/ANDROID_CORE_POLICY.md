# Hamrahang Android Core — Shared Architecture & Data Policy

This document is the canonical policy for the shared Android library module, `:core`, in `android/core/`.

It explains why Core exists, which responsibilities belong there, how the Android applications consume it, how the shared Room database is created and migrated, and how shared API data is cached, updated, and resolved. It records both architectural rules and the implementation contracts verified in the repository. Where a behavior is described as current implementation, do not assume it is automatically a permanent product requirement unless it is also stated as a rule.

## 1. Scope and relationship to the Android applications

The Android project contains three Gradle modules:

| Module | Kind | Main responsibility |
|---|---|---|
| `:core` — `android/core/` | Android library | Shared data, persistence, API/network, repositories, account/session infrastructure, playback engine and queue logic, media utilities, shared resources and contracts. |
| `:app-mobile` — `android/app-mobile/` | Android application | Phone/tablet product: touch UI, mobile navigation, screens, mobile-specific presentation, and integration with shared Core services. |
| `:app-tv` — `android/app-tv/` | Android application | Android TV product: Leanback/D-pad UI, remote navigation, TV screens, focus behavior, TV player presentation and TV-specific integration. |

Both applications depend on Core. The dependency direction is one-way:

```text
:app-mobile ─────┐
                 ├──────> :core
:app-tv ─────────┘
```

Core is shared infrastructure, not a third user-facing application. It has no independent navigation or screen experience. It provides common capabilities so that Mobile and TV do not maintain separate implementations of the same data, database, API contract, playback ownership, or domain rules.

### 1.1 Policy hierarchy

Use the three Android policy documents together according to the code being changed:

- `docs/ANDROID_CORE_POLICY.md` — this document: shared Core architecture, database, API/data, cache/update, and playback contracts.
- `docs/ANDROID_GLOBAL_POLICY.md` — Mobile-specific product behavior, touch UI, navigation, and mobile integration.
- `docs/ANDROID_TV_GLOBAL_POLICY.md` — TV-specific product behavior, D-pad/Leanback, remote control, focus, and TV integration.

For a Core-only change, this document is mandatory. If the change is consumed by one app, read this document and that app's policy. If it can affect both apps, read all three before editing. App-specific UI rules remain in their own policy; the Core policy does not authorize copying TV behavior into Mobile or Mobile behavior into TV.

### 1.2 Core's architectural purpose

Core exists to:

- Keep shared business/data rules in one place.
- Provide one API client and one set of API request/response contracts.
- Provide one Room database and shared DAOs, entities, mappers, and update mechanisms.
- Keep shared repositories independent of app-specific screens and presentation models.
- Own shared playback infrastructure and queue behavior where both apps use the same contract.
- Provide common media metadata, source selection, lyrics, artwork URL resolution, localization helpers, and shared Android resources.
- Allow the two applications to evolve their interfaces independently while retaining consistent data and playback behavior.

Do not duplicate a Core responsibility in an app module merely because that app needs to display or trigger it. The app owns the user interaction; Core owns the shared operation and data contract.

## 2. Module boundaries and dependency rules

### 2.1 Core may own

- API DTOs, domain/data models, repositories, request contracts and response mapping.
- Room database, entities, DAOs, converters, migrations and data update/merge logic.
- Shared authentication/session storage and account synchronization.
- Shared network monitoring/events and API client configuration.
- Shared playback engine ownership, playback state, queue/session rules, source selection and remote queue protocol.
- Lyrics parsing/synchronization and shared media utilities.
- Shared artwork URL resolution, semantic content placeholder keys, icons/placeholders, common dialog resources and shared strings.
- Shared home-feed data groups and taxonomy/cache data contracts.

### 2.2 Core must not own

- Mobile Activities, Fragments, Compose/View layouts, touch navigation, or mobile-only presentation state.
- TV Activities/Fragments, Leanback widgets, D-pad focus/navigation, remote-specific screens, or TV-only presentation state.
- App-specific card/row/adapter presentation models.
- App-owned image-loading adapters or UI rendering decisions such as crop, tint, dimensions, focus border and placement.
- Direct references to either application's Views, Activities, Fragments, resources, or UI classes.

Shared repositories return domain/data models, not UI models. Each app maps those models into its own presentation layer.

### 2.3 App integration points

Core can notify or interact with an app UI only through explicit shared interfaces, callbacks or hooks supplied by the consuming application. Existing examples include:

- `PlayerManager.notifier` / `PlayerNotifier` for player messages.
- `PlaybackArtwork.listener` for current playback artwork.
- App initialization that wires these hooks before shared playback initialization.

Do not introduce a direct dependency from Core to an app to simplify a callback. Add or reuse a shared interface instead.

### 2.4 Package naming

The Core Gradle namespace is `ir.hamrahang.core`, but existing Kotlin source packages intentionally retain the historical `ir.hamrahang.tv.*` package names. Do not rename those packages as part of unrelated work. App code accesses Core resources through `ir.hamrahang.core.R`.

## 3. Core functional areas

The current source tree is organized around these areas. The list describes responsibility boundaries, not a requirement that every new feature must create a new package.

| Area | Main source path | Responsibility |
|---|---|---|
| Content models and repositories | `data/{song,podcast,video,musicvideo,album,artist,live}` | Content-specific DTO/domain mapping, cache access, API detail/list retrieval and repository rules. |
| Local persistence | `data/local/` | Room entities, DAOs, converters, database provider, migrations, update/merge logic, favorites, playback history and local cache. |
| Search | `data/search/` | Shared search request contract, category/page definitions and response handling. |
| Home feed | `data/home/`, `domain/home/` | Shared home-feed data and feed caching contracts. |
| Taxonomy | `data/taxonomy/` | Shared taxonomy models, cache and retrieval. |
| Playlists and account data | `data/playlist/`, `data/favorite/`, `data/auth/`, `data/user/` | Playlist persistence/sync, favorites/history/account sync and session state. |
| Network/API | `network/` | Retrofit service/client, network observation/events, interceptors and API health response models. |
| Playback | `player/`, `ui/playback/` | Shared player ownership/state, playback session and queue, source selection, metadata and app callbacks. |
| Phone-to-TV protocol | `remote/` | Queue serialization and shared remote protocol contracts. |
| App-link routing | `navigation/` | Validates supported Hamrahang website routes and maps them to typed Song or Album destinations shared by both Android applications. |
| Lyrics | `lyrics/` | Lyrics parsing, models, synchronization and time alignment. |
| Shared utilities | `util/` | Artwork resolution, cover binding, URL/date/number/localization helpers and safe launch utilities. |
| Shared UI resources | `src/main/res/` | Common strings, colors, dimensions, styles and drawables; not app-specific screens. |

The exact source files may move. Recheck the current tree and Gradle ownership before editing.

### 3.1 Shared Android App Link contract

- `HamrahangAppLinkParser` is the single Core implementation for validating canonical HTTPS Song and Album routes on `hamrahang.ir`.
- It returns a typed destination only; it must not depend on either application's Activities, Fragments, or navigation UI.
- Both apps must use this parser rather than duplicating URL parsing or accepting arbitrary website paths.
- Route semantics, intent-filter scope, and the website's `assetlinks.json` signing requirements are specified in `docs/ANDROID_APP_LINKS.md`.

## 4. Shared database policy

### 4.1 Database ownership and initialization

The shared database is Room and is owned exclusively by Core.

- Database class: `android/core/src/main/java/ir/hamrahang/tv/data/local/AppDatabase.kt`
- Provider/initialization and migrations: `android/core/src/main/java/ir/hamrahang/tv/data/local/DatabaseProvider.kt`
- Shared update/merge entry points: `android/core/src/main/java/ir/hamrahang/tv/data/local/DatabaseUpdater.kt`
- Updater contract: `android/core/src/main/java/ir/hamrahang/tv/data/local/EntityUpdater.kt`

The database file is currently named `hamrahang.db`. The current Room schema version on the inspected main branch is **41**. `AppDatabase` declares the registered entities and DAOs; `DatabaseProvider.init(context)` constructs the database using the application context and registers explicit migrations.

Each application must initialize the shared provider through its existing Application startup path. Do not create another Room database, another database filename, or a second provider in an Activity, Fragment, screen, or feature.

### 4.2 Current Room entity groups

The current `AppDatabase` registers these entity groups:

- Content: Song, Podcast, Artist, Album, Video, MusicVideo and Live.
- Ownership/account: User, Owner and Favorite.
- Playback: PlaybackHistory.
- Playlists: Playlist and PlaylistItem.
- Cached feeds and taxonomy: HomeFeedItem, HomeFeedCache and TaxonomyCache.

The exact table/column definition is owned by each Room entity. Do not infer the schema from a domain model or API DTO.

### 4.3 Rules for creating or changing database structures

1. Inspect `AppDatabase`, the affected Entity, DAO, Mapper and all repository call sites before changing persistence.
2. Keep API DTOs, Room entities and domain models separate where the current architecture separates them. Do not serialize an entire API response into an unrelated table as a shortcut.
3. Register a new entity in `AppDatabase.entities` and expose its DAO through `AppDatabase` when required.
4. Every schema change that affects an existing installation must have a matching explicit Room migration registered in `DatabaseProvider`.
5. Increment the Room database version for a schema change. Do not reuse a version or silently edit a released schema.
6. A migration must preserve unrelated user data, cache rows, IDs, relationships and indexes. Delete or transform data only when the migration has a documented compatibility reason and the affected scope is explicit.
7. Do not add `fallbackToDestructiveMigration` or another automatic database wipe as a recovery shortcut. The current provider intentionally has no destructive fallback; an unknown/missing migration path must fail visibly rather than erase the user's local library.
8. Keep foreign keys, indexes, primary keys, converters and default values consistent with the entity definitions and migration SQL.
9. Validate migrations against an existing database, not only a fresh install. A fresh database does not exercise upgrade SQL.
10. Update the relevant Android policy documentation when a deliberate schema or data-retention rule changes.

Current source registers explicit migrations from versions 28→29 through 40→41. This does not imply that every possible historical version is supported; verify the actual migration path from the user's installed version before promising an upgrade.

### 4.4 Data preservation

Room is not merely a disposable response cache. It also stores user-owned and offline state.

- API/network failure must not clear Room data.
- Logout must not be treated as a command to erase local favorites, follows, bookmarks, playlists, or playback history.
- Local deletion must happen only through an explicit user-facing destructive action or a narrowly documented schema-compatibility migration.
- A server response for one content category must not accidentally delete unrelated categories.
- Refreshing a list must not remove detail records or locally owned records unless the repository's documented contract explicitly requires it.

## 5. API and network ownership

### 5.1 One shared API client

The Android API client and Retrofit declarations live in Core:

- `network/ApiClient.kt`
- `network/ApiService.kt`

The canonical Android API host is `https://hamrahang.ir/`. Do not add a second API host or automatic fallback domain without explicit approval. Image/media CDN URLs are separate and must follow their existing verified resolution rules.

Before changing an API request, inspect the matching server contract in the repository's `h_api.php` and, where applicable, its caller in `ha.php` or `index.html`. Reuse the existing route, method, parameters, authentication and response shape. Do not invent endpoint names or fields.

### 5.2 Network state is not API health

The shared NetworkMonitor observes device network connectivity. A Wi-Fi/mobile network being available does not prove that the Hamrahang API is reachable. Keep device-network events and actual API request results distinct.

- Do not interpret every failed request as proof that the entire device is offline.
- Handle failures in the context of the operation being performed.
- Do not add frequent health-check loops or duplicate requests without a verified requirement.
- A recovery or refresh operation must not stop or restart current playback.

## 6. Shared content data: Mini and Full

This section documents the current shared content-data contract and the policy to preserve when extending it.

### 6.1 Meaning of Mini and Full

- **Mini** is a lightweight catalog/list/search representation intended to populate cards, rows, lists and queue identity/metadata without requiring every detail field.
- **Full** is the detail representation needed by operations that require the complete content record, such as the full playback metadata and its associated sources/relationships.
- The API DTOs, Room entities and domain models remain distinct. A Mini DTO must not be treated as a Full DTO merely because it has been stored in Room.

### 6.2 Repository contract for Song, Podcast, Video and Music Video

The current repositories expose:

`getByIds(ids, requireFull = false)`

for Song, Podcast, Video and MusicVideo.

- Default `requireFull = false`: read available Room records and return the cached content where present. This is the Mini-friendly path used by catalog/list/queue metadata flows.
- `requireFull = true`: for each requested ID, use the local entity only if it is marked Full; otherwise request the matching detail API, sync the Full DTO into Room, reread the entity, and return only a Full record.
- If the detail request fails and no Full local copy exists, fail explicitly. Never silently substitute a Mini entity for a required Full entity.
- If the request fails but a Full local copy already exists, that Full copy can be used as the offline fallback.
- Cancellation must propagate; do not convert coroutine cancellation into an ordinary API fallback.
- Preserve the caller's requested order and repeated IDs in the Full path.
- Keep content-type routing strict: Podcast is not Song; MusicVideo is not regular Video. Reject a mismatched detail response instead of storing it in the wrong table.

The default path is intentionally not a guarantee that every requested ID exists locally; it may return only the cached subset. Detail screens use the separate Mini-first `observeForDetail(id)` stream described below. Callers that require a playable item must opt into `requireFull = true`.

### 6.3 Detail resolution: Mini first, Full as an upgrade

Song, Podcast, Video and MusicVideo repositories expose `observeForDetail(id)`; Live exposes the same detail contract through its dedicated repository.

- If a local Mini or Full entity exists, emit it immediately so the Detail screen can render without waiting for the network.
- If the local entity is already Full, finish without another detail request.
- If the local entity is Mini, attempt the matching Full detail endpoint/resolver. On success, sync Full into Room and emit the upgraded entity so the same screen can refresh its displayed metadata.
- If the Full request fails, retain the already emitted Mini and complete the stream normally. Do not turn a recoverable Full-upgrade failure into a Detail-screen error.
- If no local entity exists, request the server detail. Emit the Full result when successfully synchronized; if the request fails and no local data exists, propagate the error because there is nothing available to render offline.
- Cancellation always propagates.
- This is a Detail-only contract. Do not replace the ordinary Mini-friendly card/list/queue APIs with this stream, and do not weaken the Full-required playback contract.
- Live detail uses its own resolver endpoint and must not call the playback-only `resolveByIds` contract, because that method intentionally rejects Mini-only records.

The stream is intentionally allowed to emit twice: first the cached record, then the Full upgrade. Consumers must bind both emissions to the existing screen and must not restart playback, change queue identity/revision, or navigate away when the second emission arrives.

### 6.4 Where Full is required

Use Full resolution at the operation boundary, not for every card render.

- Browsing, Home rows, search cards, catalog lists and ordinary queue metadata should remain Mini-friendly unless the feature needs more.
- A Play action or another operation that requires full sources/detail data must request Full.
- Detail rendering itself is Mini-first and may receive a later Full upgrade through `observeForDetail(id)`.
- More actions that need complete source lists or other Full-only fields must request Full for that operation; metadata-only actions can use the current Mini/Full PlaybackItem.
- Queue insertion itself should not force Full metadata for every item. The current item is resolved when it is actually played.
- Do not fetch Full details repeatedly if a Full local entity already satisfies the operation.

Do not broaden Full resolution to all queue rows or all cards without a measured and approved reason; doing so creates unnecessary API traffic and slows browsing.

#### 6.4.1 More actions: do not assume both apps resolve Full the same way

The More UI is app-owned, so its current loading behavior is not identical across Mobile and TV. Keep the distinction explicit when changing either app:

- **Android TV:** `MoreOptionsPanel` currently receives a `PlaybackItem` and uses its available identity/metadata for bookmark/favorite, queue insertion, playlist insertion and navigation actions. It does not call a Full-required repository method or resolve the item to Full merely to open the panel. Navigation to a Detail screen follows the Detail contract in §6.3; actual Play still follows the Full-required playback contract in §6.4 and §6.6.
- **Mobile:** `MoreSheetDialogFragment` resolves Full selectively for operations that need complete source data. For example, loading download/playback sources calls the relevant repository with `requireFull = true`. Other actions should be evaluated individually; do not make the entire More sheet Full-dependent just because one action needs Full.
- A metadata-only action should use the available `PlaybackItem`/cached data when that is sufficient. An action that needs sources or another Full-only field must resolve Full at the point that action is invoked, handle failure locally, and must not silently treat Mini as Full.
- Do not force Full resolution simply to display/open More, and do not infer from one app's implementation that the other app has the same behavior. App-specific menu contents and interaction details remain governed by the corresponding app policy.

Current implementation references:
- TV: `android/app-tv/src/main/java/ir/hamrahang/tv/ui/MoreOptionsPanel.kt`
- Mobile: `android/app-mobile/src/main/java/ir/hamrahang/app/ui/MoreSheetDialogFragment.kt`

## 6.5 Database update/merge behavior

`DatabaseUpdater` exposes the shared `EntityUpdater` contract with `syncMini` and `syncFull` operations for supported content types.

Current merge behavior for Song, Podcast, Artist, Album, Video and MusicVideo preserves an existing Full marker when a later Mini response is merged. A Mini refresh must not downgrade an existing Full entity to Mini. The updater also synchronizes related lightweight records (for example artists, parents and source owners) where the repository's current mapper/update path requires it.

Important distinction:

- `isFull` describes completeness, not freshness.
- `updatedAt` is present in relevant cache entities, but the current model does not provide a separate independent Full-detail freshness timestamp for every content type.
- Do not claim that a Full entity is necessarily the latest server version merely because `isFull == true`.
- Do not change freshness policy or introduce a new timestamp as part of an unrelated Mini/Full fix. A deliberate freshness redesign needs its own review, migration and tests.

### 6.6 Live has a dedicated Full resolver

Live does not use the same generic `getByIds(ids, requireFull)` contract. It has a dedicated `LiveRepository.resolveByIds(ids)` path.

Current behavior:

- Identity-only Live queue items on the TV are resolved through the shared Live repository and the `resolveLives` API contract.
- A cached Full Live entity can be used without another resolve request.
- A Mini/missing Live entity must be resolved to Full before this identity-only playback path can proceed.
- If the API fails, only an already cached Full Live entity is an acceptable offline fallback. A Mini Live card must not be returned as if it were playable Full data.
- Requested order and repeated IDs are preserved by the resolver.
- Local mobile Live items that already carry `liveMedia` with their playback sources use that ready-made media path directly; they do not need an unnecessary identity-to-Full API resolution.
- Do not remove or bypass this distinction when changing queue serialization, phone-to-TV handoff or Live playback.

### 6.7 Album and Artist

Album and Artist have their own repositories and detail-fetch/update flows. Their current `getByIds` methods are not the same `requireFull` contract described for Song, Podcast, Video and MusicVideo. Do not assume that adding or passing a Full flag is supported for them. Inspect their detail methods, entity completeness behavior and consumers before changing their loading contract.

## 7. List refresh, search, home feed and taxonomy caches

- Use the existing content repository for each category. Do not create a second API/cache path in an app module.
- List/search endpoints may return Mini cards. Sync those through the existing Mini update path and resolve detail data only when required.
- Keep content categories distinct even when they share backend host tables or endpoints. Podcast remains a distinct Android category from Song; MusicVideo remains distinct from regular Video.
- Preserve server ordering, pagination and category-specific cursors as defined by the shared API contract. Do not sort a ranked server response again unless the feature explicitly requires a different ordering.
- Keep Home feed group/cache behavior in the shared Core home repository/cache layer; app modules own only their presentation.
- Taxonomy cache persistence and taxonomy API/data contracts belong in Core. A screen must not create its own competing taxonomy cache.
- A refresh for one feed/category must not wipe unrelated Room content.
- Follow the existing screen/feature refresh behavior. Do not add a global full-catalog download whenever a user opens a screen.

## 8. Favorites, history, playlists and account synchronization

These are shared data responsibilities. Reuse the existing repositories and session/account sync services.

- Favorites and playback history are local Room data and must remain usable for local/guest use where supported.
- Local-first favorite changes must be persisted locally before optional server synchronization.
- Login/session restoration and API failures must not clear local user data.
- The existing account synchronization flow pulls account data and merges it into Room before offering eligible guest-local data for upload.
- The current sync behavior is add-only for the relevant favorites/history merge operations; do not implement a destructive mirror that deletes server rows merely because they are absent locally.
- Playlist synchronization must follow the existing PlaylistRepository contract, including its local pending/synced state. Do not invent a separate playlist sync path.
- A failed or partial sync must preserve local data and permit retry.
- A schema migration that intentionally removes incompatible legacy rows must document the exact tables, reason and repopulation path. The current 40→41 migration is a narrowly scoped compatibility exception for legacy Favorites and PlaybackHistory content-type IDs; it is not a general synchronization rule.

For exact login/logout screens, prompts and mobile/TV UX, also follow the corresponding app policy.

## 9. Shared playback and remote queue

Core owns shared playback infrastructure and queue/session behavior. The apps provide their own playback UI and platform integration.

- Do not create a second player owner or independent queue in an app screen.
- Keep playback state, active media, selected source, queue order/index, repeat and shuffle behavior in the existing shared player/queue architecture.
- A metadata refresh must not stop, clear, prepare again, replace or seek the active media.
- A queue item may remain Mini/identity-only until it becomes the current item; resolve the required Full data at the playback boundary.
- Keep local-file/ready-made media paths separate from online identity-only resolution. A phone-local file or Live item with ready-made sources must not be treated as a server catalog identity.
- Phone-to-TV queue serialization and protocol contracts live in Core's `remote/` package. Preserve the distinction between identity-only online items and local media payloads.
- TV playback must resolve identity-only items against its own available API/Room data. The phone remains the logical queue owner according to the shared session/protocol rules; do not silently create competing ownership.

For UI, D-pad, mobile service, lifecycle and platform-specific playback presentation, follow the consuming app's policy as well.

## 10. Shared resources and media identity

- Core owns shared colors, dimensions, styles, common strings and semantic media identity resources where both apps use the same meaning.
- Shared media type/placeholder semantics belong in `MediaPlaceholderKey` and `ContentType.toMediaPlaceholderKey()`.
- Shared icon and placeholder drawables belong in `android/core/src/main/res/drawable/`.
- Each app owns how it renders the shared semantic key: loading library integration, crop, tint, size, placement, focus state and card/player layout.
- Do not duplicate shared icons, placeholder assets, dialog styles or common strings in app modules.
- A new content type or a changed Live audio/video classification must update the shared semantic contract first, then both app renderers and affected consumers.

## 11. Build, test and change workflow

### 11.1 Before editing Core

1. Refresh the current `main` source and inspect the exact current implementation; do not rely only on a previous chat, diff or remembered file content.
2. Read this Core policy and the relevant consuming app policy or policies.
3. Identify the owner of the behavior: Core data/logic, Mobile UI, TV UI, or an explicit integration boundary.
4. Inspect the API/server contract before changing requests or response mapping.
5. Inspect all consumers of a shared public method before changing its signature or semantics.
6. For Room work, inspect entity, DAO, mapper, updater, database registration, migration and existing user-data implications together.
7. Keep the diff small and avoid unrelated refactors.

### 11.2 Verification

A Core change can affect both applications even if only one app exposed the bug. Unless a verified build setup prevents it, verify both:

```powershell
.\gradlew :core:testDebugUnitTest
.\gradlew :app-mobile:assembleDebug
.\gradlew :app-tv:assembleDebug
```

For database changes, additionally test a fresh install and an upgrade from a representative existing schema. For API/cache changes, test successful response, partial response, API failure with Full cache, API failure with Mini-only cache, and cancellation where applicable. For queue/playback changes, test both apps and local/online paths.

Do not report a build, migration test or device test as successful unless it was actually run. Record untested verification explicitly.

## 12. Current source-of-truth files

| Responsibility | Current source |
|---|---|
| Core Gradle library configuration | `android/core/build.gradle.kts` |
| Gradle module inclusion | `android/settings.gradle.kts` |
| Room entity registration and schema version | `android/core/src/main/java/ir/hamrahang/tv/data/local/AppDatabase.kt` |
| Room database construction and migrations | `android/core/src/main/java/ir/hamrahang/tv/data/local/DatabaseProvider.kt` |
| Shared Mini/Full updater | `android/core/src/main/java/ir/hamrahang/tv/data/local/DatabaseUpdater.kt` |
| Updater interface | `android/core/src/main/java/ir/hamrahang/tv/data/local/EntityUpdater.kt` |
| API client and routes | `android/core/src/main/java/ir/hamrahang/tv/network/ApiClient.kt`, `ApiService.kt` |
| Song repository | `android/core/src/main/java/ir/hamrahang/tv/data/song/SongRepository.kt` |
| Podcast repository | `android/core/src/main/java/ir/hamrahang/tv/data/podcast/PodcastRepository.kt` |
| Video repository | `android/core/src/main/java/ir/hamrahang/tv/data/video/VideoRepository.kt` |
| MusicVideo repository | `android/core/src/main/java/ir/hamrahang/tv/data/musicvideo/MusicVideoRepository.kt` |
| Live resolver/repository | `android/core/src/main/java/ir/hamrahang/tv/data/live/LiveRepository.kt` |
| Playback engine/state | `android/core/src/main/java/ir/hamrahang/tv/player/` |
| Queue/playback orchestration | `android/core/src/main/java/ir/hamrahang/tv/ui/playback/` |
| Phone-to-TV queue protocol | `android/core/src/main/java/ir/hamrahang/tv/remote/` |
| Shared artwork resolver | `android/core/src/main/java/ir/hamrahang/tv/util/ImageResolver.kt` |

This file is an evolving policy. When the architecture or a user-approved shared contract changes, update this document and the relevant Mobile/TV policy references in the same change.
