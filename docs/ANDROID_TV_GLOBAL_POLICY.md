# Hamrahang Android TV — Global Behavior & Media Policy

This document is the evolving, canonical behavior reference for the Hamrahang Android TV application.

It is intentionally broader than image selection. New, verified product scenarios are added here as separate policy sections so that developers and collaborators can find the expected behavior and the related source files without reconstructing decisions from chat history.

## Document rules

- Product behavior and user-approved scenarios are normative requirements.
- The implementation audit records what the current source code actually does; it must not be mistaken for the desired behavior.
- Do not introduce a new behavior merely because it is common in other applications.
- Before changing code, reopen the current source files listed in the relevant section and check whether paths or implementation have changed.
- Keep Android TV native, D-pad-friendly, and compatible with the project's existing Gradle, Kotlin, and Android SDK constraints.
- Respect the module boundaries in [Project structure and module rules](#project-structure-and-module-rules).
- All API requests must use the main API host `https://hamrahang.ir`. Do not add another API host or fallback API domain without explicit approval.
- Image/media CDN URLs are a separate concern from API endpoints; preserve the currently verified image host unless a deliberate, verified policy change is approved.
- Prefer small, architecture-aligned changes. Preserve local data, current screen state, focus, scroll, playback queue, and active playback unless a scenario explicitly requires otherwise.

## Policy selection and precedence

- For work limited to the Android TV application (`android/app-tv/`), use this document: `docs/ANDROID_TV_GLOBAL_POLICY.md`. Mobile-only touch UI, phone layouts, and mobile navigation rules do not apply to TV-only work.
- For work limited to the Android mobile application (`android/app-mobile/`), use `docs/ANDROID_GLOBAL_POLICY.md`. Android TV-specific Leanback, D-pad, remote-control, and TV presentation rules do not apply to mobile-only work.
- For any change to `:core`, read `docs/ANDROID_CORE_POLICY.md` first. The Core policy is the canonical reference for shared architecture, database/schema ownership, API/data synchronization, and shared playback/data contracts.
- If a Core change affects an app, also read and reconcile that app's policy: this document for `:app-tv`, and `docs/ANDROID_GLOBAL_POLICY.md` for `:app-mobile`. For shared behavior that can affect both apps, read all three Android policies before editing.
- Preserve each consuming app's requirements; build both `:app-tv` and `:app-mobile` when shared Core code changes.
- When a task spans modules, each policy governs its own app-specific behavior; neither document overrides or silently extends the other application's UI rules.
- These policies are complementary, not interchangeable. If the task's module ownership is unclear, inspect the Gradle module and source ownership before deciding which policy applies.


## Mandatory development workflow

Before implementing or changing Android TV behavior, follow this sequence:

1. **Compare the product scenarios first.** Inspect the relevant behavior in the current Web TV reference, especially `index.html` on the repository's `main` branch, and inspect the corresponding Android implementation. Record the actual differences between Web and Android before deciding what needs to change.
2. **Audit existing APIs before API work.** Before creating, changing, or adding an API request/endpoint, inspect the existing Web implementation and API behavior (including the relevant code in `index.html` and the API implementation such as `h_api.php`). Reuse the existing contract where appropriate; do not assume a new endpoint, parameter, response field, or behavior exists.
3. **Inspect the current source.** Re-fetch/read all relevant files before editing. Do not rely solely on an old chat excerpt, a previous patch, or an earlier source snapshot.
4. **Keep Android native.** Match the Web product scenario and user-visible behavior, but implement it with the existing native Android TV architecture and D-pad interaction patterns. Do not port the Web UI or its browser-specific implementation into Android.
5. **Make minimal, architecture-aligned changes.** Avoid unnecessary rewrites, broad refactors, duplicate infrastructure, and unapproved behavior changes. Preserve existing data, focus, scroll, navigation, and playback state.
6. **Explain substantial changes before editing.** For a significant behavior or architecture change, first describe the observed Web/Android difference, the proposed approach, affected files, and relevant risks; wait for approval when the change goes beyond the user's explicit request.
7. **Preserve the toolchain constraints.** Do not raise or otherwise change the established Gradle, Android Gradle Plugin, Kotlin, JDK, compileSdk, minSdk, or targetSdk versions, or add dependencies that violate them, unless explicitly approved.
8. **Report changes precisely.** When presenting a code change, identify each exact repository-relative file path and provide the complete corrected function/block (not an ambiguous partial snippet). State what was and was not build-tested or device-tested.

### API host and contract requirements

- Every API request made by Android TV must target `https://hamrahang.ir`.
- Do not use another domain as an API host or fallback unless the user explicitly authorizes it.
- This restriction concerns API requests; it does not automatically prohibit separately verified image/media CDN URLs where the existing media policy permits them.
- The Web implementation is the first place to inspect for an existing API contract. Do not create or modify API behavior until the relevant Web behavior and server-side API implementation have been reviewed.


## Project structure and module rules

The Android project root is `android/` (formerly `android-tv/`). Open this directory in Android Studio. It contains three Gradle modules that share one toolchain.

| Module | Application ID / namespace | Contents |
|---|---|---|
| `:core` (`android/core/`) | namespace `ir.hamrahang.core` (library) | Shared data models, repositories, Room database, account session, network, ExoPlayer ownership, playback queue, source selection, lyrics parsing and sync, settings and image URL resolution. |
| `:app-mobile` (`android/app-mobile/`) | namespace `ir.hamrahang.app`; application ID `app.hamrahang.ir` | Android phone/tablet application: touch-first screens, mobile navigation, Home and mobile playback UI. Its UI rules are defined only in `docs/ANDROID_GLOBAL_POLICY.md`. |
| `:app-tv` (`android/app-tv/`) | `ir.hamrahang.tv` | The Android TV application: screens, adapters, Leanback and D-pad behavior, Hero, remote navigation, fullscreen player UI, messages, backgrounds and Home Channel. |

This document governs `:app-tv`, and the shared behavior of `:core` as the TV application uses it. It does not define mobile UI behavior.

### Module rules

- `:core` must not depend on `:app-tv` or `:app-mobile`, or on their screens, widgets, Android Views, image-loading adapters or app-owned resources. The apps depend on `:core`; shared Android library resources may be owned by Core and consumed by both apps.
- `:core` owns shared artwork URL resolution, the semantic content-to-placeholder contract (`MediaPlaceholderKey` and `ContentType.toMediaPlaceholderKey()`), and the actual shared media icon/placeholder drawable assets. Each consuming app owns its UI renderer: mapping the shared semantic key to a Core drawable, image loading, tint, crop, size, and placement. Shared code must not depend on either app's Views or rendering classes.
- Shared repositories return domain/data models, never app-specific presentation models. Home-feed content groups belong in `:core`; TV row/adapter models such as `ContentRow` belong in `:app-tv`, and mobile maps the shared feed to its own presentation model.
- Leanback, Hero and D-pad/remote navigation stay in `:app-tv`; the mobile application does not use them.
- A change in `:core` affects both applications. Build both, and preserve existing TV behavior. The shared `PlaybackSession.autoPlay` flag defaults to `true`; Android TV playback must retain that default unless a TV feature explicitly requires otherwise.
- `:core` reaches app UI only through app-provided hooks: `PlayerManager.notifier` (`PlayerNotifier`) for player messages and `PlaybackArtwork.listener` for current artwork. `App.kt` in `:app-tv` connects them to `MessageManager` and `BackgroundManager` before `PlaybackManager.init()`.
- Kotlin packages in `:core` keep their existing `ir.hamrahang.tv.*` names even though the module is shared.
- Kotlin cannot smart-cast a public property declared in another module. Copy it to a local `val` or use safe calls.

### Shared dialog appearance

- Core is the single source of truth for shared dialog presentation resources: colors in `android/core/src/main/res/values/colors.xml`, dimensions in `values/dimens.xml`, text styles in `values/styles.xml`, and the common dialog background drawable in `drawable/bg_dialog.xml`.
- Shared dialog wording belongs in Core's English and Persian `strings.xml` files when the same concept is used by both apps. Keep TV-only wording (such as remote pairing and lyrics-specific controls) in `:app-tv`, and mobile-only wording in `:app-mobile`.
- Mobile renders the shared resources through `AppDialogStyle`; TV renders them through `TvDialogStyle`. Keep touch presentation in Mobile and D-pad focusability, visible focus feedback, and initial button focus in TV.
- Dialog content, actions, cancellation behavior, and lifecycle remain owned by the screen or feature that creates the dialog. Core resources must not introduce dependencies on either app's Views, Activities, Fragments, or interaction model.
- Standard dialogs must consume Core resources rather than duplicating shared colors, dimensions, text styles, or background definitions in app modules.

### Build

For a TV-only change, build the TV application from `android/`:

```
.\gradlew :app-tv:assembleDebug
```

If the change modifies `:core` or another shared component, follow the cross-module rule above and build both applications.


## Contents

1. [Network, Offline Mode & Recovery Policy](#1-network-offline-mode--recovery-policy)
2. [Image & Media Policy](#2-image--media-policy)
3. [Code Reference Index](#3-code-reference-index)
   - [Shared TV presentation components](#36-shared-tv-presentation-components)
4. [Live — Audio & Video Behavior](#4-live--audio--video-behavior)
5. [Android TV Home Channel — Promoted and Latest Content](#android-tv-home-channel--promoted-and-latest-content)
6. [Future Policy Sections](#5-future-policy-sections)

---

# 1. Network, Offline Mode & Recovery Policy

## 1.1 Scope and core principles

Network behavior has two separate responsibilities:

1. **NetworkMonitor** observes device network connectivity and reports connectivity changes.
2. **API health validation** determines whether the Hamrahang API is actually reachable by making a real request to `https://hamrahang.ir`.

A Wi-Fi/network connection is not proof that the API is available. NetworkMonitor must never be treated as the authority for API health.

Offline mode is a supported application mode, not an exceptional state that should force the user out of the app.

### Non-negotiable rules

- API calls use `https://hamrahang.ir` only, unless the user explicitly authorizes another API domain.
- Do not use a secondary API host as an automatic fallback.
- Do not show the startup Retry screen during normal app use.
- Do not reload/recreate the app or current screen after runtime reconnection.
- Do not interrupt or restart audio/video playback for network recovery, metadata sync, or image-cache completion.
- Failed API requests must not prevent use of available Room/local/cache data.
- Do not add mandatory periodic Ping requests. Avoid unnecessary health checks and duplicate resource requests.

## 1.2 Scenario A — Initial startup check

This is the only scenario in which the full Retry/Offline decision screen is allowed.

1. The app starts and displays the Splash screen.
2. After the Splash animation, send a Ping request to:
   `https://hamrahang.ir/app/ping`
3. The complete startup Ping attempt must have a maximum timeout of **15 seconds**.
4. If the Ping succeeds and the response is valid, continue to the main application.
5. If the Ping fails or times out, show the startup decision screen with exactly these choices:
   - **Retry:** the user manually starts another Ping attempt.
   - **Offline:** enter the main application without requiring an internet connection.
6. Do not automatically retry after a failed startup Ping.
7. Choosing Offline must set/retain the app's offline mode and allow locally cached data to be used.

The Retry screen belongs to Splash/startup only. It must not be reused for runtime network loss.

## 1.3 Scenario B — Network loss while the app is running

When the app has already entered its main UI:

1. Do not display the full Retry screen or a blocking network overlay.
2. Show only a small, non-blocking status message, such as **Connection lost**.
3. Keep the current screen and all locally available content usable.
4. Continue local interactions and playback where their required data is already available.
5. Do not close the app, navigate away, reload the current screen, or clear cached data.
6. A failed individual API request must be handled locally; it must not automatically be interpreted as proof that all network connectivity is lost.

## 1.4 Scenario C — Device network becomes available again

When NetworkMonitor reports that the device network has become available:

1. Show a small, non-blocking message such as **Network connected**.
2. Do not assume that the Hamrahang API is healthy just because Android reports an available network.
3. Validate the API by making a real request to the main API host, `https://hamrahang.ir`.
4. If that request fails, remain in runtime/offline behavior:
   - no Retry screen;
   - no full-screen blocking overlay;
   - no app reload;
   - no forced navigation;
   - no interruption to playback.
5. Recovery work may be attempted again on a meaningful subsequent connectivity/request event, but do not introduce an unnecessary periodic Ping loop.

A successful device connectivity callback and a successful API health check are different events and must remain separate in the architecture.

## 1.5 Scenario D — API becomes reachable: background recovery

After a real request confirms that the main API is reachable, start non-blocking recovery work.

### A. Background data synchronization

- Synchronize missing or stale data from the main API.
- Reuse existing repositories, Room entities, DAOs, and merge/update mechanisms where possible.
- Preserve locally available data if a request fails.
- Do not overwrite useful/full cached records with incomplete responses.
- Handle partial failures independently; one failed content type must not cancel unrelated synchronization.
- Avoid duplicate requests for data that is already current.

### B. Refresh the currently visible screen

- Determine which screen/fragment is currently visible.
- Refresh only the data that is missing or stale for that screen.
- Apply updated data to the existing screen where possible.
- Do not replace/recreate the whole fragment or reload the application just to refresh content.
- Preserve D-pad focus, selected item, scroll position, navigation state, menus, dialogs, and other active interaction state.
- If the current screen does not need an update, leave it untouched.

### C. Complete image and media cache independently

- Missing images, covers, thumbnails, and other cacheable media resources may be fetched after connectivity/API recovery.
- Image/media completion is independent of the primary metadata/data synchronization.
- A failed image or media resource must not block other images, metadata synchronization, or normal app use.
- Do not re-fetch resources that are already successfully cached unless an explicit freshness policy requires it.
- Keep image loading asynchronous and non-blocking.

### D. Playback continuity

Throughout recovery and cache completion, preserve:

- the current audio/video item;
- the active ExoPlayer instance and playback state;
- current playback position;
- play/pause intent;
- playback queue and queue index;
- selected source where possible;
- current player UI and its visibility.

Background sync and image loading must not stop, clear, prepare again, or replace the active media item.

If a stream itself failed because its source became unreachable, recovery behavior must be designed separately and must use the saved media identity, source and playback position. It must not silently restart or switch the user's playback during unrelated background synchronization.

## 1.6 Scenario E — User continues using the app in Offline mode

- All available Room/local/cache data remains usable.
- A request failure must fall back to local data wherever the relevant repository supports it.
- Offline mode must not be treated as a reason to clear data or disable local functionality.
- Pending local changes, such as playlist operations, must remain available for later synchronization according to their existing repository rules.
- When the API becomes reachable, use the recovery flow in Sections 1.4–1.5 without forcing the user to restart the app.

## 1.7 Runtime state model

The intended runtime flow is:

```text
Splash
  |
  v
Startup Ping (hamrahang.ir/app/ping, max 15 seconds)
  |
  +-- success ------------------------------> Main App
  |
  +-- failure --> Startup Retry / Offline
                    |
                    +-- Retry (manual) -----> Startup Ping
                    |
                    +-- Offline ------------> Main App (local data)

Main App
  |
  +-- device network lost ------------------> small status message
  |                                           continue local use
  |
  +-- device network available -------------> small connected message
                                              |
                                              v
                                    Real request to hamrahang.ir
                                              |
                          +-------------------+-------------------+
                          |                                       |
                       API fails                              API succeeds
                          |                                       |
                          v                                       v
                  remain in runtime                         background recovery
                  offline behavior                           |
                  no Retry screen                             +-- data sync
                  no reload                                   +-- current-screen
                  no playback interruption                        data refresh
                                                                  +-- image/media
                                                                      cache completion
                                                                  +-- preserve player
```

## 1.8 Current implementation audit — verified against the current main branch

This subsection records the implementation that exists in the source snapshot inspected for this update. It distinguishes implemented behavior from the remaining requirements. A source change is not considered build- or device-tested unless that test is explicitly recorded.

| Area | Current implementation and exact path | Status against the required scenario |
|---|---|---|
| Startup Ping endpoint | `android/core/src/main/java/ir/hamrahang/tv/network/ApiService.kt` declares `GET app/ping`. `ApiClient.kt` uses the base URL `https://hamrahang.ir/`. | Matches the approved API host and endpoint. |
| Startup Ping deadline | `android/core/src/main/java/ir/hamrahang/tv/network/ApiClient.kt` creates `pingClient` with `callTimeout(15, SECONDS)` and `retryOnConnectionFailure(false)`. `SplashActivity.kt` injects `ApiClient.pingApi` into `AppRepository`; `SplashViewModel.kt` calls `repo.ping()`. | The total call deadline is now configured to 15 seconds, rather than relying only on connect/read/write timeouts. Manual Retry creates a new attempt. Build/runtime verification is still pending. |
| Startup decision | `SplashActivity.kt` observes `SplashViewModel.state`. `SplashViewModel.kt` moves to Error on unsuccessful HTTP response or exception; Retry calls `viewModel.retry()`; Offline sets `AppState.offlineMode = true` and opens MainActivity. | Manual Retry and Offline choices exist. No automatic retry loop is present in this state flow. |
| Successful startup | In `SplashActivity.kt`, Success clears `AppState.offlineMode` and opens MainActivity. | Prevents a previous Offline selection from leaking into a later successful startup. |
| Device network observation | `android/core/src/main/java/ir/hamrahang/tv/network/NetworkMonitor.kt` registers Android connectivity callbacks and checks `NET_CAPABILITY_INTERNET`. `App.kt` initializes NetworkMonitor. | This observes device network capability only; it does not establish API health. |
| Network permission | `android/app-tv/src/main/AndroidManifest.xml` and `android/core/src/main/AndroidManifest.xml` declare `INTERNET` and `ACCESS_NETWORK_STATE`. The TV manifest also declares `ACCESS_WIFI_STATE` and `CHANGE_WIFI_MULTICAST_STATE` and sets `usesCleartextTraffic` for the phone remote receiver (section 8). | The required connectivity-state permission is now declared. |
| Runtime request timeout | `NetworkInterceptor.kt` emits `NetworkEvents.Event.Timeout` for a `SocketTimeoutException`. `MainActivity.kt` currently handles this event as `Unit`. | A single request timeout no longer opens a blocking overlay or reloads the screen through this MainActivity event handler. The interceptor still emits the event; other collectors/call sites must be checked before removing the event type. |
| Runtime network loss | `MainActivity.kt` handles `InternetLost` by setting `apiReachable = false` and showing a non-blocking message through `MessageManager.warning`. | The current screen is not replaced by this handler. Local data/playback continuity still requires end-to-end testing. |
| Device network recovery | `MainActivity.kt` handles `InternetAvailable` by showing a connected message and calling `HomeChannelPublisher.publish()`. If `apiReachable` is false and no recovery job is active, it launches a health check using `ApiClient.pingApi.ping()`. | Device connectivity and API health are now treated as separate checks. The connected message means device network available, not that the API is healthy. |
| API health result | In `MainActivity.kt`, recovery proceeds only when the Ping response is successful and its body has `status == "ok"`. A failed check logs a warning and returns without showing the startup Retry UI. | No blocking UI or reload is performed on failed runtime health validation. A later device-network-available event can start another check; there is no periodic Ping loop. |
| Recovery work currently performed | After a successful reconnect Ping, `MainActivity.kt` calls `AuthSessionManager.refreshSession()` and `PlaylistRepository.refreshAndSync()`. | Session and Playlist are the only explicit recovery tasks in this flow. This is not yet a complete background sync for every content repository. |
| Current-screen update | After Playlist sync succeeds, `MainActivity.kt` calls `HomeFragment.refreshPlaylists()` only if the fragment in `R.id.contentContainer` is a `HomeFragment`. | This is a Home/Playlist-specific refresh, not a general refresh contract for whichever screen is visible. Other screens are not yet refreshed by this recovery path. |
| Image/media cache completion | `android/core/src/main/java/ir/hamrahang/tv/util/ImageResolver.kt` resolves artwork and uses asynchronous Glide loading. | No independent reconnect-triggered queue or retry pass for missing image/media cache entries has been implemented in the inspected flow. |
| Player continuity | `PlayerManager.kt` owns the reusable ExoPlayer; `PlayerState.kt` stores shared player UI state. The current reconnect handler does not call PlayerManager to stop or prepare media. | General recovery does not explicitly manipulate the player, but preservation of active playback during real network loss/recovery has not yet been verified on a device. Stream-source recovery is not implemented by this reconnect flow. |
| Database/cache preservation | `AppDatabase.kt` declares the current schema version. `DatabaseProvider.kt` registers explicit migrations and does not use a destructive fallback, so a missing migration path fails visibly instead of deleting data. | Every schema change needs a matching registered migration. Upgrades from existing installations still need runtime verification. |

### Important runtime limitations and edge cases

- `NetworkEvents` uses a `MutableSharedFlow` with `replay = 0`. `NetworkMonitor.init()` runs from `App.onCreate()`, while `MainActivity` starts collecting later. A connectivity event emitted before the collector subscribes can be missed. The initial network state is available through `NetworkMonitor.isConnected`, but the current MainActivity recovery code does not use that StateFlow to trigger an initial API health check when the app was entered Offline and the device is already connected.
- `NetworkMonitor` checks `NET_CAPABILITY_INTERNET`, not API reachability and not necessarily validated public internet access. The explicit Ping remains the API-health check.
- `apiReachable` is initialized to true when MainActivity is entered after a successful startup Ping, and false when entered through Offline. It is reset to false on `InternetLost`. If the API becomes unavailable while the device network remains continuously available, a request timeout is ignored by MainActivity and no automatic health check is triggered until another device-network-available event occurs. This is a remaining recovery gap; do not add periodic Ping without approval.
- The reconnect Ping uses `pingApi`, which has a 15-second total call timeout and disables OkHttp connection retry. The ordinary `api` client still has `retryOnConnectionFailure(true)`; that setting is separate from the startup/reconnect Ping client.
- `HomeChannelPublisher.publish()` is invoked on the device-network-available event before the API Ping. This is a separate Home Channel operation and must not be interpreted as proof that API recovery succeeded.
- `NetworkOverlay.kt` and `ReloadManager.kt` remain in the repository. The current MainActivity event handler no longer invokes the timeout overlay/reload path, but these files must not be deleted until all registration and call sites are checked.
- After the module split, the project owner reported on 2026-11-28 that `:app-tv` and `:app-mobile` built and ran. No per-scenario TV or device test results are recorded for the behaviors in this document.

## 1.9 Current code paths — startup and reconnect

### Startup path

```text
App.onCreate()
  └─ NetworkMonitor.init()
       └─ observes Android device connectivity

SplashActivity
  └─ plays splash animation
       └─ SplashViewModel.checkServer()
            └─ AppRepository.ping()
                 └─ ApiClient.pingApi
                      └─ GET https://hamrahang.ir/app/ping
                           ├─ HTTP/response status valid + body.status == "ok"
                           │    └─ SplashState.Success
                           │         └─ AppState.offlineMode = false
                           │              └─ MainActivity
                           └─ failure / timeout / invalid response
                                └─ SplashState.Error
                                     ├─ Retry → SplashViewModel.retry() → new manual Ping
                                     └─ Offline → AppState.offlineMode = true → MainActivity
```

### Runtime reconnect path currently implemented

```text
NetworkMonitor callback
  └─ NetworkEvents.InternetAvailable
       └─ MainActivity collector
            ├─ show non-blocking "Internet Connected" message
            ├─ HomeChannelPublisher.publish()
            └─ if apiReachable == false and no recovery job is active:
                 └─ ApiClient.pingApi.ping()
                      ├─ failed / body.status != "ok"
                      │    └─ log and return; no Retry screen, no reload
                      └─ successful
                           ├─ apiReachable = true
                           ├─ AuthSessionManager.refreshSession()
                           └─ PlaylistRepository.refreshAndSync()
                                └─ if sync succeeded and current fragment is HomeFragment:
                                     └─ HomeFragment.refreshPlaylists()
```

### Still-required recovery work

The current path above does **not** yet implement:

1. A reliable initial recovery check when the app entered Offline but the device already had network connectivity before MainActivity began collecting events.
2. A controlled API re-check after API-only outages where Android device connectivity never changes (without introducing an unapproved periodic Ping).
3. General background synchronization for all relevant content repositories.
4. In-place stale/missing-data refresh for every supported current screen, preserving focus and scroll.
5. An independent image/media cache completion queue after reconnect.
6. Device-tested guarantees for uninterrupted playback and preservation of current item/position/queue.
7. A verified Room migration path that protects existing local cache.


---

# 2. Image & Media Policy

This section preserves the existing media-artwork selection policy. Its priority order is intentional: use the first non-empty metadata key in each row. Do not silently fall back to another media type's image or to an unrelated artist image.

## 2.1 Shared card-artwork selection contract

All Hamrahang clients use the same card-artwork priority contract. Selection is based on the **actual rendered image-area aspect ratio**, never on the media type. Android TV adapters and layouts may differ from Web and Mobile renderers, but they must request artwork using the shape of the image viewport.

| Image area | Artwork priority |
|---|---|
| Square (`1:1`) | `meta.tmb` → the item's own preview/placeholder icon |
| Round | Same as square: `meta.tmb` → the item's own preview/placeholder icon |
| Landscape (`16:9`) | `meta.tmv` → `meta.tmb` → other available artwork fields → the item's own preview/placeholder icon |
| Portrait (`9:16`) | `meta.cvr` → `meta.tmv` → `meta.tmp` → other available artwork fields → the item's own preview/placeholder icon |

Rules:
- The image-area ratio wins for selecting artwork fields. MusicVideo and Video cards with the same landscape viewport use the same landscape priority; do not give Video `cvr` priority merely because it is a Video.
- Try fields in order and use the first usable image. Treat null, empty, whitespace-only, and failed image resources as unavailable and continue to the next field where the resolver supports failure fallback.
- The fallback identity is selected by the item's actual content type, not by the image-area ratio. Never borrow unrelated artist artwork. Android Mobile and TV use the shared Core resources: Song (`ic_song`), Podcast (`ic_podcast`), MusicVideo (`ic_music_video`), Video (`ic_video`), Album (`ic_album`), Playlist (`ic_playlist`), Artist (`ic_artist`), Live Audio (`ic_radio`), and Live Video (`ic_tv`). The semantic mapping is defined by `MediaPlaceholderKey`; app-specific renderers choose the appropriate shared drawable.
- Live is classified by the Live item's actual `media_type` (or equivalent domain classification), independently of image ratio: Live Video always uses a TV icon, and Live Audio always uses a Radio icon. A missing/unrecognized Live media type follows the existing audio fallback and therefore uses the Radio icon. Do not use one generic Live icon for both media types.
- Track-line rows, where present, use a square image area with their explicit order: `meta.tmb` → `meta.tmv` → `meta.cvr` → the item's own type-specific preview/placeholder icon. The track-line rule changes artwork-field priority only; it does not change the fallback icon identity.
- The UI supplies the image-area shape; shared `ImageResolver` remains responsible for resolving the metadata key/URL. Do not duplicate URL construction in adapters.

Player artwork, Hero/background artwork, and owner/source logos are separate image roles and retain their dedicated policies below. Do not apply the card-ratio table to them automatically.

## 2.2 Owner and User artwork

Owner/provider and User profile images are separate artwork categories. Both use the user/profile SVG fallback when their own image is unavailable.

| Entity | Priority 1 | Priority 2 | Priority 3 | SVG fallback |
|---|---|---|---|---|
| Owner / Provider | `owner.meta.ico` | `owner.meta.tmb` | Source icon, only when the source payload provides one | User icon (`svg_usr`) |
| User | `user.meta.tmb` | — | — | User icon (`svg_usr`) |

### Owner image-key rules

- The owner `ico` key follows the web convention: if it has no dot, its last three characters encode the extension (for example, `u11210725ipng` becomes `u11210725i.png`).
- An owner `tmb` key always receives `.jpg`.
- The source/provider icon is distinct from the owner's profile artwork. Do not store a source icon as the owner's profile icon.
- Current Android `MediaSource` does not declare a source-icon field, so this optional fallback is only usable when the API payload/model actually provides one.
- If no applicable image/source icon exists, show `svg_usr` rather than leaving the owner/user artwork area without a fallback.


## 2.4 Hero wide background

For the wide Hero background only:

1. `meta.art`
2. `meta.tmv`
3. No background image.

Do not use `tmb`, `cvr`, owner artwork, or generic type icons as Hero background fallbacks.

## 2.5 Resolution and display requirements

- Treat null, empty, and whitespace-only keys as missing.
- Preserve the exact priority order above.
- Resolve thumbnail keys using the existing Android convention documented here: `https://cdn.hamrahang.ir/thumb/{key}.jpg`.
- For Hero backgrounds, both `meta.art` and `meta.tmv` use the thumbnail URL builder, matching the web reference's `resolveHeroBgUrl()` behavior.
- A missing/broken artwork image uses the matching full-surface `bg_placeholder_*` drawable and must not break the card, list, or playback UI. Standalone type badges use the corresponding `ic_*` drawable; keep these two resource roles separate.
- Keep artwork-key/URL selection in the shared `ImageResolver`. The shared `MediaPlaceholderKey` contract determines content identity; the TV renderer (`TvMediaPlaceholders`) supplies the matching Core placeholder resource for loading, error, and null-source fallback.
- Hero resolution is separate because its priority differs from thumbnails.
- Playlist artwork resolution is available in `ImageResolver`, but the current Android TV tree has no Playlist domain model/card adapter; the fallback is ready for the point where Playlist UI is introduced.
- Image loading remains asynchronous and independent of playback.

### Image host

The verified Android image base URL is `https://cdn.hamrahang.ir/thumb/`, matching `THUMB_BASE` in `ImageResolver.kt`. This is an image CDN, not an API endpoint; API requests remain restricted to `https://hamrahang.ir`.

## 2.8 Android TV card thumbnail area and missing-image fallback

This section defines the visual treatment for content cards when the entity has no thumbnail key or the requested image fails to load. The thumbnail surface and focus border are separate visual layers. The dark surface must occupy only the actual image viewport; it must not appear as an extra frame around a successfully loaded image.

### Required visual behavior

- The image viewport has a **`#222222`** base surface, matching the default unselected Settings category-card color in `bg_setting_category.xml`.
- The base surface is drawn directly behind the image/placeholder, at the same bounds as the image viewport. A real opaque thumbnail covers it completely; only a missing/error/transparent image reveals it.
- The red focus border is a separate outer frame. The space between the red border and the image viewport remains transparent, not dark gray.
- The square and landscape card layouts currently inset the image viewport by 6dp inside the outer focus frame. This preserves the visual breathing room between the artwork and red focus border without creating a gray band.
- Artist cards use the same layering principle with a circular dark surface inset 4dp inside the transparent outer focus frame.
- The type-specific fallback icon is centered within the image viewport and must not be enlarged to fill it.
- Successfully loaded thumbnails continue to use their existing Glide transformations (for example `CenterCrop()`, `RoundedCorners(7)`, or `circleCrop()`). Do not remove those transformations.
- Card dimensions, titles/subtitles, D-pad navigation, focus callbacks, click behavior, image metadata priority and Hero behavior must remain unchanged.

### Current resource and layout implementation

| Resource | Responsibility / current rule |
|---|---|
| `android/app-tv/src/main/res/drawable/card_bg.xml` | Transparent outer focus frame for rectangular cards. Only the selected state draws the 3dp red border; it does not paint a dark fill. |
| `android/app-tv/src/main/res/drawable/card_thumbnail_surface.xml` | Rounded `#222222` surface behind the square/landscape image viewport. |
| `android/app-tv/src/main/res/drawable/art_focus_border.xml` | Transparent outer circular artist focus frame; selected state draws the 3dp red border. |
| `android/app-tv/src/main/res/drawable/artist_thumbnail_surface.xml` | Circular `#222222` surface behind the artist image viewport. |
| `android/app-tv/src/main/res/layout/item_content.xml` | Shared square card layout. `coverFrame` owns the outer focus border; `itemCover` is inset 6dp and owns the dark image surface. |
| `android/app-tv/src/main/res/layout/item_musicvideo.xml` | Shared landscape Video/MusicVideo layout. `coverFrame` owns the outer focus border; `cover` is inset 6dp and owns the dark image surface. |
| `android/app-tv/src/main/res/layout/item_artist.xml` | Artist image layout. `artistContainer` owns the outer circular focus border; `artistImage` is inset 4dp and owns the circular dark surface. |

### Adapter focus ownership

The focus state must be applied to the outer frame, not the image view:

- Song, Podcast, Album, Playlist and PlaylistMedia adapters set `coverFrame.isSelected`.
- Video and MusicVideo adapters set `coverFrame.isSelected`.
- ArtistAdapter sets `artistContainer.isSelected`.

This keeps the red border outside the artwork and leaves the inset gap transparent. Do not move the selected state back onto the ImageView.

### Acceptance criteria

1. A missing/broken Song, Podcast, Album or Playlist thumbnail shows its type-specific icon over the dark surface, within the image viewport.
2. A missing/broken Video or MusicVideo thumbnail shows the video icon over the dark surface, within the landscape image viewport.
3. With a valid opaque image, no dark gray strip or frame is visible around the artwork; only the intentional transparent gap and red focus border remain.
4. When focused, the red border is drawn by the outer frame and does not overlay or shrink the image itself.
5. When not focused, the outer frame is transparent and does not add a visible gray outline.
6. Artist cards retain their circular crop, dark fallback surface and separate red focus border.
7. Existing Glide transformations, card dimensions, focus navigation, titles, subtitles and click behavior remain unchanged.
8. The Hero wide background remains independent and continues to use its own `art → tmv` policy.
9. Confirm all criteria in an Android build and on a TV/device; source changes alone are not a device-test result.


## 2.7 API JSON image metadata and six media roles

### Where image keys appear in API JSON

Image keys are exposed in the `meta` object of the relevant JSON entity. For a playback source's owner/provider, the image metadata is nested one level deeper under `source.owner.meta`. The exact keys depend on the entity and the media role; the API does not promise that every entity contains all six keys.

Examples of the JSON shape:

```json
{
  "id": 123,
  "name": "Example content",
  "meta": {
    "tmb": "s123t",
    "tmv": "s123v",
    "cvr": "s123c",
    "art": "s123a",
    "gal": ["s123g0", "s123g1"]
  },
  "sources": [
    {
      "url": "https://example.invalid/stream",
      "owner": {
        "id": 456,
        "name": "Example provider",
        "meta": {
          "tmb": "u456t",
          "ico": "u456i"
        }
      }
    }
  ]
}
```

This is a structural example, not a literal API response. Keys are optional and are returned only when the corresponding data exists. The example stream URL is illustrative only; Android API requests must still use `https://hamrahang.ir`.

### The six API media roles

The API helper `MediaRoleToAct()` in `h_api.php` defines exactly six stored media roles:

| Role | Meaning / use | JSON location when exposed |
|---|---|---|
| `tmb` | Standard thumbnail | `entity.meta.tmb`; owner/user profile card may expose `meta.tmb` |
| `tmv` | Music-video artwork | `entity.meta.tmv` |
| `cvr` | Cover artwork | `entity.meta.cvr` |
| `art` | Artwork / wide art | `entity.meta.art` where the entity exposes it |
| `gal` | Gallery images; this is a collection, not one thumbnail | `entity.meta.gal[]` |
| `ico` | Owner/provider icon | `source.owner.meta.ico` (or the corresponding owner card's `meta.ico`) |

The six roles above are confirmed by the API's role-to-action map. They are six **media roles**, not six guaranteed fields on every JSON object. In particular:

- `gal` is an array/collection when multiple gallery images are returned.
- `ico` belongs to the owner/provider profile metadata; it is not a generic content thumbnail.
- `art` has legacy behavior in some content records. For example, the song card builder can expose `meta.art` as a numeric value, so clients must not assume every `art` value is an image key without checking the entity contract.
- Owner cards expose `meta.tmb`, `meta.ico`, and may expose `meta.photo`. The `photo` value is an external URL and is not a seventh stored media role.
- `photo` and `off` map to action `0` in `MediaRoleToAct()`; they are not part of the six stored media roles.

### Supported image file formats

The API ingestion helper `IngestThumbFromSource()` accepts these image formats: **JPG/JPEG, PNG, SVG, WEBP, and GIF**. Therefore, there are five supported file formats, while there are six semantic media roles in the API. Do not confuse the number of roles with the number of file formats.

### Media-role flow

```text
API entity JSON
      |
      +-- entity.meta
      |      |
      |      +-- tmb  : standard thumbnail
      |      +-- tmv  : music-video artwork
      |      +-- cvr  : cover artwork
      |      +-- art  : artwork (check entity/legacy value type)
      |      +-- gal[]: gallery image collection
      |
      +-- source.owner.meta
             |
             +-- tmb : owner profile thumbnail
             +-- ico : owner/provider icon

Media upload / ingestion
      |
      +-- six stored roles: tmb, tmv, cvr, art, gal, ico
      |
      +-- image file format: JPG / PNG / SVG / WEBP / GIF
      |
      +-- photo: external URL only (not a stored role)
      +-- off  : disabled (not an image role)
```

### Verified source references

- `h_api.php`: `MediaRoleToAct()`, `MediaPlanBKey()`, `IngestThumbFromSource()`, `OwnerCard()`, and the `SONG_CARD()`, `ARTIST_CARD()`, `ALBUM_CARD()`, and `VIDEO_CARD()` builders.
- `index.html`: web image-key resolution and owner image fallback behavior.
- `android/core/src/main/java/ir/hamrahang/tv/util/ImageResolver.kt`: Android image URL construction and artwork resolution.

## 2.6 Web reference

The reference `index.html` contains these SVG variables:

- Song icon: `svg_sng`
- Artist/user icon: `svg_usr`
- Album disk icon: `svg_dsk`
- Video icon: `svg_vdo`
- Playlist icon: `svg_pls`

The existing web thumbnail helper currently uses `tmv → tmb` for generic video-like content. The Android policy intentionally distinguishes Video (`cvr → tmb`) from MusicVideo (`tmv → tmb`), as specified above.

---

## 2.10 Shared Hero artwork layer

- All Hero types share one wide artwork view: `heroArt`, declared once in `layout_hero.xml` behind the Hero content layouts.
- Any Hero backed by media metadata should use the shared artwork resolver (`ImageResolver.hero(meta)`), which prefers `meta.art` and then `meta.tmv`. The content-specific cover/thumbnail remains a separate view and keeps its existing sizing and crop behavior.
- MusicVideo retains its existing thumbnail fallback when neither wide artwork key is available. Other media Hero types show the shared wide layer only when a wide artwork URL resolves; do not promote a square cover to wide artwork automatically.
- Artist uses the same shared artwork layer and resolver. Its circular `artistCover` remains the portrait from `meta.tmb`.
- The shared artwork view uses the common 70%-width, full-height, center-crop layout and `fadeStart = 0.4f`. Its placement is defined in XML, not changed by per-Hero Kotlin layout code.
- The shared layer is anchored with `endToEnd` and inherits the locale layout direction, so it automatically mirrors between LTR and RTL. Do not add runtime positioning functions for individual Hero types.
- When a Hero has no wide artwork, hide and clear the shared image so the previous Hero's artwork cannot remain visible. Playlist currently exposes only its local thumbnail field and has no `meta.art`/`meta.tmv` metadata; keep that thumbnail in its existing cover position unless the data model is extended with wide artwork.

## 2.11 Shared media icon and content-placeholder system

Android Mobile and Android TV use one shared media-icon asset set and one semantic content-to-placeholder contract. This is a shared resource/identity layer; it does not make the two apps share their View renderers or presentation rules.

**Single source of truth**

- All shared media icon and artwork-placeholder drawables live in android/core/src/main/res/drawable/ and are referenced from app code through ir.hamrahang.core.R.drawable.
- Standalone type icons use the ic_* family: ic_song, ic_podcast, ic_music_video, ic_video, ic_album, ic_artist, ic_playlist, ic_radio, and ic_tv.
- Full artwork fallback surfaces use the bg_placeholder_* family: bg_placeholder_song, bg_placeholder_podcast, bg_placeholder_music_video, bg_placeholder_video, bg_placeholder_album, bg_placeholder_artist, bg_placeholder_playlist, bg_placeholder_live_radio, and bg_placeholder_live_tv.
- The shared semantic mapping is MediaPlaceholderKey plus ContentType.toMediaPlaceholderKey() in android/core/src/main/java/ir/hamrahang/tv/data/local/MediaPlaceholderKey.kt. It distinguishes LIVE_AUDIO from LIVE_VIDEO; never collapse both into one generic Live key.
- Resource names intentionally have no shared_ prefix. Do not reintroduce that prefix, duplicate these assets in app modules, or add aliases that create multiple sources of truth.

**Renderer and usage rules**

- :core owns the semantic key and drawable assets only. It must not depend on app-specific Views, Fragments, Glide requests, layouts, focus handling, tinting, sizing, or placement.
- :app-tv maps the shared key to full artwork placeholders through TvMediaPlaceholders. It may separately map the same key to an ic_* drawable when a surface needs a compact type badge.
- :app-mobile maps the shared key to Core resources through CardPlaceholders. Its crop, tint, card style, dimensions, and loading behavior remain mobile-specific and are governed by the mobile policy.
- A content artwork surface uses bg_placeholder_*; a standalone type indicator uses ic_*. Do not substitute one family for the other.
- Live classification must come from the actual Live media type. Live Video uses the TV identity; Live Audio and an absent/unrecognized Live media type use the Radio identity, as defined by the shared mapping contract.
- Keep app-specific image-loading/error handling in the consuming app. Missing or failed artwork must show the correct content fallback and must never change playback identity, queue item type, or media type.

**Current source map**

| Responsibility | Source |
|---|---|
| Shared semantic content mapping | android/core/src/main/java/ir/hamrahang/tv/data/local/MediaPlaceholderKey.kt |
| Shared icons and artwork placeholders | android/core/src/main/res/drawable/ic_*.xml and bg_placeholder_*.xml |
| TV placeholder renderer | android/app-tv/src/main/java/ir/hamrahang/tv/util/TvMediaPlaceholders.kt |
| Mobile placeholder renderer | android/app-mobile/src/main/java/ir/hamrahang/app/ui/home/CardPlaceholders.kt |

## 2.12 TV playback artwork and background fallback

Playback surfaces have different image roles and must not all use the same fallback:

- The compact artwork cover in Playback (PlaybackFragment) uses TvMediaPlaceholders.forContent() based on the current item's ContentType. The same content-aware drawable is applied for loading, missing source, and image-load failure. For Live, use the actual stream media type to distinguish Live Audio from Live Video.
- The small cover in the main Player header (PlayerFragment) also uses the content-aware placeholder returned by placeholderFor(). Keep this behavior separate from the large backdrop.
- The large blurred/full player backdrop uses the app background resource R.drawable.bg_default as its missing/failed-image fallback, not a content-specific bg_placeholder_* asset. bg_default is #1B1B1B. This keeps the backdrop as a neutral app surface while the small header cover retains its content identity.
- The playback queue artwork uses the content-specific bg_placeholder_* resource. Its compact type badge is a separate ic_* resource selected from the same shared MediaPlaceholderKey; do not use the badge icon as the full artwork placeholder.
- The Hero wide background is a separate role governed by sections 2.4 and 2.10. Do not automatically apply card or player-cover placeholders to that wide layer.

Relevant source files:

- android/app-tv/src/main/java/ir/hamrahang/tv/ui/PlaybackFragment.kt
- android/app-tv/src/main/java/ir/hamrahang/tv/player/PlayerFragment.kt
- android/app-tv/src/main/java/ir/hamrahang/tv/playback/PlaybackQueueAdapter.kt
- android/app-tv/src/main/java/ir/hamrahang/tv/player/BackgroundManager.kt
- android/app-tv/src/main/res/drawable/bg_default.xml

# 3. Code Reference Index

Paths below are repository-relative and were checked against the current `main` branch while this document was updated. Kotlin package declarations do not always mirror directory names exactly; use the exact paths shown here.


## 2.9 Artist Hero behavior

- The Artist detail screen keeps the selected artist as its Hero identity while the user moves through its content rows. Row focus must not replace the Artist Hero with a Song, Album, Video, or MusicVideo Hero.
- The artist portrait remains the circular thumbnail from `meta.tmb`, displayed in the existing `artistCover` position.
- The wide artwork is rendered by the single shared `heroArt` layer in `layout_hero.xml`, not by an Artist-specific image view. When `meta.art` exists, the Artist Hero uses the same artwork placement, 70%-width sizing, locale-aware alignment, and fade behavior as every other Hero type. This is separate from the portrait thumbnail.
- The Artist detail page background uses `meta.art` first. If `meta.art` is absent or blank, it falls back to the artist's `meta.tmb`. Both are resolved through the existing thumbnail CDN URL helper.
- The Artist detail background is set when the artist is loaded and remains fixed while browsing its rows. The detail page's row-focus background callback must not replace it with a focused card's background.
- Home may continue to update the Hero/background when an Artist card receives focus; the fixed-background rule above applies to the dedicated Artist detail page.
- The Artist Hero actions are placed together in one horizontal row below the artist details. Play remains the existing icon action; Follow is a text-only, focusable MaterialButton beside it.
- Follow uses localized resources: `follow` and `following`. Its selected state is read from and toggled through the existing `FavoriteManager` with `ContentType.ARTIST`; do not introduce a new API endpoint for this control.
- On Home, an Artist Hero exposes Follow only. Other Hero types hide that action. On the Artist detail page, Play and Follow are both shown.
- Both actions support D-pad focus. Moving down from either action enters the first artist content row; horizontal navigation moves between Play and Follow on the Artist detail page.
- The Artist detail Hero and background remain stable while its Videos, Music Videos, Top Songs, and Albums rows are browsed. The rows remain interactive and continue to dispatch their normal item-click actions.

## 3.1 Startup and API

| File | Responsibility |
|---|---|
| `android/app-tv/src/main/java/ir/hamrahang/tv/SplashActivity.kt` | Splash animation, observing startup state, startup Retry/Offline UI, transition to MainActivity. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/SplashViewModel.kt` | Startup Ping state machine and manual retry. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/AppRepository.kt` | Startup repository wrapper for Ping. |
| `android/core/src/main/java/ir/hamrahang/tv/network/ApiService.kt` | Retrofit API routes, including `GET app/ping`. |
| `android/core/src/main/java/ir/hamrahang/tv/network/ApiClient.kt` | Main API client plus a dedicated Ping client with a 15-second total call timeout and no connection retry. |
| `android/core/src/main/java/ir/hamrahang/tv/network/PingResponse.kt` | Startup Ping response model. |
| `android/app-tv/src/main/AndroidManifest.xml` | Declared Android permissions and activities; check network permissions here. |

## 3.2 Runtime network and recovery

| File | Responsibility |
|---|---|
| `android/app-tv/src/main/java/ir/hamrahang/tv/App.kt` | Application initialization; initializes DatabaseProvider, NetworkMonitor and other app-wide components. |
| `android/core/src/main/java/ir/hamrahang/tv/network/NetworkMonitor.kt` | Observes Android device network callbacks. Must remain a connectivity observer, not an API-health checker. |
| `android/core/src/main/java/ir/hamrahang/tv/network/NetworkEvents.kt` | Shared network event stream (timeout, available, lost). |
| `android/core/src/main/java/ir/hamrahang/tv/network/NetworkInterceptor.kt` | Converts request socket timeouts into network events. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/network/NetworkOverlay.kt` | Existing network overlay wrapper; its Kotlin package is `ir.hamrahang.tv.ui.network`. MainActivity's current Timeout handler does not invoke it; inspect all other call sites before removal. |
| `android/core/src/main/java/ir/hamrahang/tv/network/ReloadManager.kt` | Callback holder for reload actions; it is not invoked by the current MainActivity Timeout handler. Inspect all registration/call sites before removal. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/MainActivity.kt` | Ignores individual timeout events for UI purposes; handles device network loss/availability, validates API health on reconnect, then refreshes session and Playlist; applies Playlist changes only to HomeFragment. |

## 3.3 Data, local cache and synchronization

| File / area | Responsibility |
|---|---|
| `android/core/src/main/java/ir/hamrahang/tv/data/local/AppDatabase.kt` | Room database schema and current database version (38 in the inspected source). |
| `android/core/src/main/java/ir/hamrahang/tv/data/local/DatabaseProvider.kt` | Room construction and registered schema migrations, including Live media-type migration 37→38. |
| `android/core/src/main/java/ir/hamrahang/tv/data/local/DatabaseUpdater.kt` | Maps/merges received DTO data into local Room entities. |
| `android/core/src/main/java/ir/hamrahang/tv/data/auth/AuthSessionManager.kt` | Account/session restoration used by MainActivity during startup/recovery. |
| `android/core/src/main/java/ir/hamrahang/tv/data/playlist/PlaylistRepository.kt` | Playlist refresh and synchronization used by the current reconnect flow. |
| `android/core/src/main/java/ir/hamrahang/tv/data/` | Content DTOs, repositories, Room entities and DAOs; inspect the specific repository before changing a content type's offline behavior. Hero code and search UI state remain under `android/app-tv/src/main/java/ir/hamrahang/tv/data/`. |
| `android/core/src/main/java/ir/hamrahang/tv/data/live/` | Live DTO/domain models, repository, Room mapper and latest/search/resolve data flow. |

## 3.4 Images and playback

| File | Responsibility |
|---|---|
| `android/app-tv/src/main/res/drawable/card_bg.xml` | Transparent outer rectangular focus frame; red border only when selected. |
| `android/app-tv/src/main/res/drawable/art_focus_border.xml` | Transparent outer circular artist focus frame; red border only when selected. |
| `android/app-tv/src/main/res/layout/item_content.xml` | Shared square content card image area and centered fallback display. |
| `android/app-tv/src/main/res/layout/item_musicvideo.xml` | Shared landscape 16:9 card layout and image area for Home Video, Music Video, and Live Video items. |
| `android/app-tv/src/main/res/layout/item_artist.xml` | Circular artist image card layout. |
| `android/app-tv/src/main/res/drawable/card_thumbnail_surface.xml` | Dark rounded background directly behind square/landscape thumbnail content. |
| `android/app-tv/src/main/res/drawable/artist_thumbnail_surface.xml` | Dark circular background directly behind artist artwork/fallback. |
| `android/core/src/main/java/ir/hamrahang/tv/util/ImageResolver.kt` | Artwork-key priority, thumbnail URL construction, Hero/owner resolution, shared Glide request helper. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/LiveFragment.kt` | Live page loading/search, owner and media-type grouping, and Audio/Video playback entry points. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/rows/ContentRowsAdapter.kt` | Shared Home and Live section headers and horizontal content rows. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/LiveAdapter.kt` | Live card binding, thumbnail fallback, D-pad focus and square/landscape layout selection. |
| `android/core/src/main/java/ir/hamrahang/tv/player/PlayerManager.kt` | ExoPlayer ownership, current media/source, playback position and player controls. |
| `android/core/src/main/java/ir/hamrahang/tv/player/PlayerState.kt` | Shared player UI/playback state (verify exact path before editing if the source is moved). |
| `android/app-tv/src/main/java/ir/hamrahang/tv/channel/HomeChannelPublisher.kt` | Publishes Android TV Home Channel content; currently called during app initialization and reconnect. |

## 3.5 Web reference

| File | Responsibility |
|---|---|
| `index.html` | Primary web reference for product scenarios, API behavior, and image-selection conventions. Compare behavior with Android, but do not copy web-specific implementation or alternate API hosts into Android without approval. |

---

## 3.6 Shared TV presentation components

This section is the single reference for reusable TV row, card and Grid presentation infrastructure. Screen-specific sections must describe only their content, ordering, density, interaction and intentional exceptions; refer here instead of repeating adapter and layout ownership.

### A. Section rows and row headers

- `ContentRowsAdapter` (`android/app-tv/src/main/java/ir/hamrahang/tv/ui/rows/ContentRowsAdapter.kt`) owns the shared vertical list of horizontal content rows and their header container.
- `item_row.xml` is the shared row/header layout. Header title and optional icon visibility are data-driven through the row model; do not create parallel Home- or Live-specific row/header layouts.
- `ContentRowsAdapter` selects the inner card adapter and layout according to the row model/content type. Concrete media adapters remain responsible for binding their own card content and interactions.
- Home and Live consume this shared row infrastructure. Search's All tab also uses `ContentRowsAdapter` for independent preview rows; its category tabs use the Grid contract below.
- Live-specific grouping, owner/system header data, Live card behavior and playback queues remain owned by Live. Reuse of the row container does not make Live data or behavior generic.

### B. TV media card and Grid

- `TvLibraryGridAdapter` (`android/app-tv/src/main/java/ir/hamrahang/tv/ui/library/TvLibraryGridAdapter.kt`) owns the reusable vertical TV Grid adapter and delegates card binding to `TvMediaCard`.
- `TvMediaCard` (`android/app-tv/src/main/java/ir/hamrahang/tv/ui/library/TvMediaCard.kt`) is the shared TV-native card renderer for Library and Search category grids. It owns content-type-specific artwork shape/ratio, placeholders, card text, focus treatment and card binding.
- The consuming screen supplies category data, click/focus callbacks, column count and available Grid width. Grid density and screen-specific navigation/paging remain owned by that screen.
- Do not create another screen-specific card renderer or duplicate card artwork/focus rules when the existing `TvLibraryGridAdapter` / `TvMediaCard` contract applies. Do not reuse mobile View classes in TV.

### C. Screen-to-component ownership

| TV screen / mode | Shared presentation component | Screen-owned responsibilities |
|---|---|---|
| Home rows | `ContentRowsAdapter` + `item_row.xml`; content-type-specific inner adapters | Feed order, row composition, Promoted behavior, Home focus/Hero behavior |
| Live rows | `ContentRowsAdapter` + `item_row.xml`; Live card adapter for Live cards | Owner grouping, Audio/Video separation, header data, Live queues and actions |
| Search — All | `ContentRowsAdapter` + `item_row.xml`; content-type-specific inner adapters | Search preview rows, result limits and query lifecycle |
| Library Grid | `TvLibraryGridAdapter` + `TvMediaCard` | Tabs, source collections, category-to-Grid mapping, column count and empty state |
| Search category Grid | `TvLibraryGridAdapter` + `TvMediaCard` | Search category mapping, result data, paging item, query-scoped state and focus restoration |

### D. Maintenance rule

- If a shared adapter, card renderer or shared layout changes, update this section once and verify every listed consumer.
- A screen section may refer to this contract and document only its deviations; do not copy the shared adapter/layout description into each screen section.
- A screen-specific difference must remain explicit in that screen's section and must not be generalized to other consumers without approval.

### E. Library and Settings tab icon focus animation

- `TvIconFocusAnimator` (`android/app-tv/src/main/java/ir/hamrahang/tv/ui/TvIconFocusAnimator.kt`) is the single shared implementation for tab-icon focus animation. Both `LibraryTabAdapter` and `SettingsCategoryAdapter` must use it; do not add screen-specific or duplicate animators.
- Both tab types use the existing `item_setting_category.xml` layout. Keep the `ImageView` at **42×42dp**, keep the root tab dimensions, spacing, text placement and drawable intrinsic dimensions unchanged. Core icons remain 24×24dp assets; do not create enlarged duplicate drawable resources.
- Enlarge only the drawable's available drawing area by animating equal padding on all four sides of the fixed `ImageView`: **6dp when unfocused** (30×30dp drawable area) and **1dp when focused** (40×40dp drawable area). Focus loss animates back to the normal padding.
- Use one **240ms** `ValueAnimator.ofFloat` transition with `PathInterpolator(0.4f, 0f, 0.2f, 1f)`. Animate padding in pixel space and round each frame to the nearest pixel before applying it. Convert the final target padding from dp using the view's display density.
- Never use `scaleX`/`scaleY`, `View` scaling, animated `LayoutParams`, or parent/layout resizing to enlarge the icon. The tab's measured size and D-pad focus bounds must remain stable throughout the animation.
- Keep at most one active animator per `ImageView`: cancel its previous animator before starting a new focus transition and remove completed animators from the weak-keyed animator map. A rapid focus change must continue smoothly from the current padding rather than running competing animations.
- RecyclerView binding must synchronously restore the correct focused/unfocused padding with `animate = false`, based on the holder root's current focus state. Do not animate recycled holders during bind or allow a recycled icon to retain another tab's focus size.
- The root tab remains the focusable/clickable target. Preserve existing D-pad navigation, selection callbacks, selected background/accent colors and screen-specific selection behavior; this policy changes only the icon's drawable drawing area.

Implementation ownership:

| File | Responsibility |
|---|---|
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/TvIconFocusAnimator.kt` | Shared padding animation, timing/interpolator, per-ImageView animator cancellation and cleanup. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/library/LibraryTabAdapter.kt` | Library tab focus events and non-animated holder-bind reset through the shared helper. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/settings/SettingsCategoryAdapter.kt` | Settings category focus events and non-animated holder-bind reset through the shared helper. |
| `android/app-tv/src/main/res/layout/item_setting_category.xml` | Shared fixed 42×42dp icon viewport and stable tab layout used by both adapters. |

Acceptance:
1. Library and Settings use the same `TvIconFocusAnimator`; no duplicate animation implementation exists.
2. The icon's drawable area changes from 30×30dp to 40×40dp inside the unchanged 42×42dp `ImageView`.
3. Focus-in and focus-out use the 240ms float animation and the documented `PathInterpolator`; rapid focus changes cancel the prior animator cleanly.
4. Neither the `ImageView`, root tab, nor parent layout scales or changes measured dimensions during focus transitions.
5. Recycled holders immediately restore the correct padding without an animation on bind.
6. Existing selected backgrounds, Core accent colors, D-pad focus targets, navigation and selection callbacks remain unchanged.

## 3.7 External website App Links

- Android TV receives supported HTTPS Song and Album links through the exported `SplashActivity`, then forwards the original URI to `MainActivity` after the existing startup flow.
- `MainActivity` uses Core's `HamrahangAppLinkParser` and the existing `UiNavigator.openMediaDetail()` path. Song and Album details remain native TV screens with the existing D-pad behavior.
- Do not parse or route arbitrary Hamrahang website URLs in the TV app. The supported routes and verified-domain association requirements are documented in `docs/ANDROID_APP_LINKS.md`.

# 4. Live — Audio & Video Behavior

## 4.1 Scope and relationship to Web TV

This section defines the Android TV behavior for Live audio and Live video. The Web TV implementation in the current `index.html` is the product-scenario reference; Android must reproduce the user-visible scenario through native Fragments, Leanback rows, D-pad navigation and the existing playback architecture.

This policy covers Live card data, grouping, artwork, card presentation, incomplete-card resolution, playback entry points, and Live player controls, including the `LIVE` duration label and preservation of the active ExoPlayer timeline/seek window.

### Core rules

- Read the top-level API field `media_type` to distinguish Live video from Live audio.
- A missing or unrecognized `media_type` is treated as audio for backward compatibility.
- Do not infer media type from the source URL, file extension, or optional source metadata.
- Do not change the existing API host or create a new Live API contract. Android uses the existing API at `https://hamrahang.ir`.
- Keep Live data in the existing Live repository and Room cache; do not create a parallel cache or new API storage model for presentation-only behavior.
- Keep Android native and D-pad friendly. Web routes and browser-specific UI are reference behavior, not implementation instructions for Android.
- Source `protocol` metadata, where available, is descriptive metadata only. It does not by itself guarantee that a particular streaming protocol is supported by the player.

## 4.2 Required Live page scenarios

### A. System-owned or ownerless Live cards

- Cards with no owner and cards whose owner ID is `0` belong to the system-owned Live sections.
- Show separate fixed sections:
  1. **Live Video**
  2. **Live Audio**
- Show the shared `ic_live` icon in the row header immediately beside each system section title (not inside the card artwork).
- Do not show an empty/unknown owner title for these system sections.
- Keep the two media types in separate horizontal rows, in Video-then-Audio order; do not mix audio and video cards in one row.
- Both system rows show their own heading and Live icon, even when both rows belong to the same system group.

### B. Live cards belonging to other owners

- Group cards by their owner.
- Preserve the owner's display name and owner artwork.
- If an owner has both media types, show separate Video and Audio rows under that owner, with Video first and Audio second.
- Show the owner's artwork and display name in the first row header only. Suppress the repeated header on the following Audio row; if the owner has only Audio, that Audio row must show the owner header.
- Keep each owner's rows adjacent and preserve the source owner order. Do not merge different owners into one queue or one visual group.

### C. Card artwork and aspect ratio

- Live Audio cards use the existing square content-card presentation.
- Live Video cards use a landscape **16:9** presentation.
- For Live Video artwork, prefer `meta.tmv`, then fall back to `meta.tmb`.
- For Live Audio artwork, use `meta.tmb`.
- If a card has no usable thumbnail or image loading fails, show a media-type-specific fallback icon centered in the image viewport: TV icon for Live Video and Radio icon for Live Audio. This choice is independent of the square/16:9 viewport ratio; never substitute one generic Live icon for both.
- The thumbnail fallback must not remove or alter the card's outer focus border, D-pad focus behavior, title, or click handling.

### D. Selecting and playing a Live card

- Selecting a Live Audio card starts an audio Live session using the existing internal playback entry point.
- Selecting a Live Video card starts a video Live session and opens the main fullscreen player directly.
- Audio queues contain only Live Audio cards from the selected owner/system section.
- Video queues contain only Live Video cards from the selected owner/system section.
- Preserve the selected card as the queue's current item; do not silently start from the first item when the selected item is available.
- Keep the existing shared player/session architecture. Do not create a second ExoPlayer solely for Live video.
- The fullscreen player must continue to support the application's existing minimize/return-to-mini-player behavior where that behavior is already supported by the shared player architecture.

### E. Incomplete Live cards and offline cache

- The latest Live response may contain summary cards without all metadata or playable sources.
- Reuse the existing Live resolve operation to complete incomplete cards; do not invent a new endpoint or response shape.
- Resolve only cards that are incomplete and do not already have a complete cached copy.
- If resolving a card fails, retain and use its complete local Room copy when one exists.
- A search failure must not make cached Live cards unusable; local search/filtering remains available.
- Do not overwrite a complete local Live record with an incomplete summary response.
- Preserve existing owner data, card ordering and unrelated cached Live records when merging results.

### Shared row presentation reference

- Live uses the shared row/header contract in [Section 3.6](#36-shared-tv-presentation-components). Its owner/system header data, Audio/Video grouping, Live card behavior and playback queues remain Live-specific.
- For system-owned Live rows, the header icon is the shared `ic_live` drawable. For owner rows, use the owner's artwork. This header treatment does not replace per-card artwork or its media-type-specific placeholder.
- Live rows do not show a See All action.

## 4.3 Current Android implementation — source audit

The following implementation was re-opened on the `main` branch while this section was added. This is a source audit, not a claim that the app has passed a Gradle build or TV/device test.

| Area | Current source implementation | Status |
|---|---|---|
| API model | `data/live/LiveDto.kt` maps the top-level JSON `media_type` field. A missing value is treated as audio by the domain model. | Implemented. |
| Domain model and artwork | `data/live/LiveItem.kt` exposes `isVideo`; video thumbnail priority is `tmv → tmb`, while audio uses `tmb`. | Implemented. |
| Room persistence | `data/local/entity/LiveEntity.kt` stores `mediaType`. `DatabaseProvider.kt` adds migration 37→38 with an audio default for existing rows. | Implemented in source; migration still needs runtime verification against an existing database. |
| DTO/entity mapping | `data/live/LiveEntityMapper.kt` maps media type and preserves the existing value when an update omits it. A complete cached card is retained when a partial response arrives. | Implemented in source. |
| Latest list and resolve | `data/live/LiveRepository.kt` resolves incomplete latest cards when no complete local copy exists; a resolver failure falls back to the cached complete record. | Implemented in source. |
| Search and offline fallback | The same repository resolves incomplete search results. `LiveFragment.kt` falls back to filtering cached Live items if the remote search fails. | Implemented in source. |
| Owner/media grouping | `ui/LiveFragment.kt` groups owner ID 0 and missing owners as system-owned, then splits each owner group into Video and Audio rows. | Implemented in source. |
| Section header | `ui/rows/ContentRowsAdapter.kt` renders Live system/owner headings through the shared `item_row.xml` header; Home hides the optional icon while Live displays it. | Implemented in source. |
| Card layout | `ui/LiveAdapter.kt` selects the shared `item_musicvideo.xml` layout for Live Video and `item_content.xml` for Live Audio. | Shared wide-card sizing is used; visual sizing should still be checked on TV. |
| Playback routing | `ui/LiveFragment.kt` creates type-specific Live queue items, opens the fullscreen player for video and the internal playback screen for audio. `playback/PlaybackManager.kt` uses the Live media type when preparing playback. | Implemented in source; playback and minimize behavior need device testing. |
| Player LIVE controls | `player/PlayerFragment.kt` keeps the seek bar visible, preserves the current ExoPlayer timeline/seek window and reported elapsed position, and replaces only the duration label with `LIVE`. `ui/PlaybackFragment.kt` follows the same display behavior and forwards seek requests to `PlayerManager`. | Implemented in source; actual seekability depends on the active stream timeline and still requires TV/device testing. |

## 4.4 Relevant Android source paths

| File | Responsibility |
|---|---|
| `android/core/src/main/java/ir/hamrahang/tv/data/live/LiveDto.kt` | Deserializes Live API cards, including top-level `media_type`. |
| `android/core/src/main/java/ir/hamrahang/tv/data/live/LiveItem.kt` | Live domain model, audio/video classification and thumbnail priority. |
| `android/core/src/main/java/ir/hamrahang/tv/data/live/LiveRepository.kt` | Latest list, search, resolve, owner synchronization and offline fallback. |
| `android/core/src/main/java/ir/hamrahang/tv/data/live/LiveEntityMapper.kt` | Converts and merges Live DTOs and Room entities without replacing complete cached cards with partial responses. |
| `android/core/src/main/java/ir/hamrahang/tv/data/local/entity/LiveEntity.kt` | Persists Live metadata, owner, sources and media type. |
| `android/core/src/main/java/ir/hamrahang/tv/data/local/AppDatabase.kt` | Room schema declaration and Live entity registration. |
| `android/core/src/main/java/ir/hamrahang/tv/data/local/DatabaseProvider.kt` | Live schema migrations, including 37→38. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/LiveFragment.kt` | Loads and groups Live cards, handles search and starts type-specific Live sessions. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/rows/ContentRowsAdapter.kt` | Renders Home and Live headers and horizontal rows. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/LiveAdapter.kt` | Renders Live cards, selects the card layout and handles D-pad focus/clicks. |
| `android/app-tv/src/main/res/layout/item_live_video.xml` | Landscape Live Video card layout. |
| `android/app-tv/src/main/res/layout/item_content.xml` | Square Live Audio card layout. |
| `android/core/src/main/java/ir/hamrahang/tv/ui/playback/PlaybackManager.kt` | Shared playback manager; selects the media type for Live playback. |
| `android/core/src/main/java/ir/hamrahang/tv/player/PlayerManager.kt` | Shared ExoPlayer ownership and player controls. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/player/PlayerFragment.kt` | Main fullscreen player UI, including the Live duration label and seek-bar presentation. |

## 4.5 State preservation and regression risks

- Preserve the selected Live card and the correct queue index when starting playback.
- Keep Audio and Video queues separate, including for owners that publish both types.
- Preserve the existing D-pad focus path between search controls, rows and cards.
- Do not clear or replace cached Live data merely because a resolve or search request failed.
- Keep the Room 37→38 migration non-destructive; existing Live rows must receive the backward-compatible audio default.
- Do not let a card without a thumbnail display stale artwork recycled from another card/owner.
- Do not assume source protocol metadata automatically enables HLS, DASH or another playback implementation.
- Do not interrupt an already playing item while loading or refreshing Live metadata.

## 4.6 Acceptance criteria

1. A Live item with `media_type = "video"` appears in a Video row and a Live item with `media_type = "audio"` (or no media type) appears in an Audio row.
2. Ownerless and owner-ID-0 cards appear under the fixed Live Video/Live Audio headings, never under Unknown Owner.
3. An owner with both types has separate Video and Audio rows, with the owner's identity retained.
4. Audio cards are square; video cards are landscape 16:9.
5. Video thumbnails prefer `tmv` then `tmb`; audio thumbnails use `tmb`; missing artwork shows the TV icon for Live Video and the Radio icon for Live Audio, regardless of image ratio.
6. Selecting audio opens the internal audio playback flow; selecting video opens the main fullscreen player.
7. The selected Live item is the current queue item, and queue contents do not mix audio and video.
8. An incomplete latest/search card is resolved through the existing API contract where needed; a complete local card remains usable if resolution fails.
9. Existing Room data survives schema upgrades, including migration 37→38.
10. D-pad focus, row navigation, back navigation and the existing shared player/minimize behavior work on the target TV.
11. The app builds with the established project toolchain and is tested on an Android TV device/emulator.
12. During Live playback, the seek bar remains visible, the duration label reads `LIVE`, the current ExoPlayer timeline/seek window is preserved, and seek requests are not blocked merely because the item is Live.

### 4.8 Live duration label and seek-bar presentation

- Keep the seek bar visible during Live playback; do not hide the seek-bar container.
- Preserve the active ExoPlayer timeline and its actual seek window. When the current Live timeline exposes a seekable window, retain its duration/progress range and allow seek requests through the existing player controls.
- Replace only the finite-media duration label with the literal text `LIVE`; keep the current elapsed position visible where ExoPlayer reports one.
- Do not force every Live item to `max = 1`, reset its seek progress, or block seek requests solely because the item is Live. ExoPlayer/the active timeline remains authoritative for whether a seek can take effect.
- For finite media, preserve the existing elapsed/duration formatting and seek-bar progress behavior.
- Do not invent a finite duration when the Live timeline reports no duration.

### 4.7 Live bookmarks and More menu

- A Live station is a distinct `LIVE` content type for account actions. Do not represent Live audio as `SONG` or Live video as `VIDEO` when bookmarking.
- Preserve the public Live API ID separately from the namespaced playback queue ID (for example, `live_...`). Queue identity and account identity serve different purposes and must not be parsed interchangeably.
- Bookmark operations use the public Live ID and the `live` API type. Local favorites use the dedicated Live content-type value; account pull/push synchronization must retain Live entries.
- Do not show Add to Playlist, Add to Queue, or catalog-detail navigation for Live until those operations have an explicit Live contract. The Bookmark action remains available.
- Do not change the existing song, podcast, video, music-video, artist, album or playlist bookmark identifiers or behavior.

---

# 5. Future Policy Sections

Add new policies here as they are discussed and confirmed. Keep each topic separate and include:

1. Scope and non-negotiable rules.
2. User scenarios and expected outcomes.
3. Current implementation audit (what exists today).
4. Gaps between expected behavior and current implementation.
5. Exact repository-relative code paths and each file's responsibility.
6. Dependencies, state that must be preserved, and regression risks.
7. Acceptance criteria that can be checked after implementation.

Planned topics are placeholders only; they do not authorize new behavior:

- Authentication, account/session lifecycle and offline identity.
- Repository/cache freshness and data consistency.
- Favorites and playlist offline mutation/synchronization.
- Search and detail-page loading.
- Player source failures and playback recovery.
- Focus, navigation and screen-state preservation.
- Background jobs, retries, cancellation and app lifecycle.
- Error handling, user messages and observability.


## 5.1 Shared authentication DTO compatibility

- The shared `AuthRequest` and `AuthResponse` models may expose additive fields needed by another client, including registration email and registration-result metadata.
- Keep Android TV's existing password-login and QR device-pairing flows unchanged when adding fields or API methods. Do not move mobile-only login screens or touch navigation into `:app-tv`.
- Shared device DTO/API additions for the mobile Devices panel are additive; they must not alter TV authentication, session, or profile behavior.


## 5.2 Authentication, guest use, TV QR pairing and account synchronization

### 5.2.1 Guest mode and local data

- Signing in is optional for normal Android TV use. Do not add a global authentication gate to browsing, playback, or supported local Library actions.
- Supported favorites, artist follows, bookmarks, and playback history are stored in local Room data. The shared favorite repository defaults to the guest/local profile `userId = 0`.
- `FavoriteManager` performs the local Room mutation first. Server `fav_add`/`fav_remove` requests are optional and skipped when no access token exists.
- Local favorites, follows, bookmarks, and history must survive login, logout, session refresh, API failure, and app restart.
- Do not conflate local favorites/bookmarks with account-owned playlists. Playlist create/rename and owner-scoped operations retain their existing login/ownership requirements.

### 5.2.2 Android TV login methods

The native Android TV Profile screen supports two login methods:

1. **Password login on TV:** username/email and password use the existing `login_password` action. Send the persistent installation ID from `AuthSessionStore.deviceId(context)` as `did` and `device_type = "tv_webapp"`.
2. **QR device pairing:** request a short-lived code with `request_code`, display the returned QR image and six-digit code, then poll `check_code`. Each poll sends the code, the TV installation's persistent `did`, and `device_type = "tv_webapp"`. Accept the session only after `status = "confirmed"` and an access token are returned.

- QR is device pairing, not a native TV account-creation form.
- The QR opens `https://hamrahang.ir/pair/{code}`. The person confirming the TV code authenticates on that separate web/mobile surface. If they do not already have an account, the pairing page can expose the web registration flow; registration is not performed on the TV.
- The web pairing page calls `confirm_device` only after authentication. The TV's `check_code` exchange then creates the TV's own device session. The browser's device ID/session and the TV's `did` are distinct.
- The native TV Profile screen supports password login but must not add a native registration form.
- The backend `IssueSessionForDevice()` creates/updates a device record when password login succeeds or a confirmed TV pairing is exchanged through `check_code`.

### 5.2.3 Device identity and session lifecycle

- `AuthSessionStore.deviceId(context)` creates a random persistent per-install ID and reuses it; do not generate a new ID for each login attempt.
- Send the TV ID for password login and QR-confirmed TV session creation, using the current client type `tv_webapp`.
- Save access/refresh tokens and account profile through `AuthSessionStore`; set the shared `FavoriteManager` access token after authentication.
- `AuthSessionStore.clear()` clears account session/profile values but preserves the installation ID.
- Use `AuthSessionManager.refreshSession()` during startup/recovery. Transient network failure retains the cached session and local data; explicit invalid-session/account-disabled responses clear account session state only.
- Cancel QR polling when leaving/replacing Profile or after password login. Expired/failed codes must not authenticate the TV.

### 5.2.4 Post-login merge and sync

- After password login or QR pairing, unconditionally pull the authenticated account's server Favorites and History and merge them into Room, even when local Favorites/History tables are empty. For QR pairing, refresh the session first when required to obtain the authenticated token, then perform this pull. Empty local tables must never suppress server-to-local recovery.
- The one-time Room 40→41 migration intentionally deletes only legacy `favorites` and `playback_history` rows because their old numeric content-type values may conflict with the canonical API contract. The post-authentication pull must repopulate account data. This migration exception does not change the normal rule that login, logout, reconnect, API failure, and sync failure preserve local data.
- QR confirmation returns basic account fields; refresh the session to obtain full profile information and perform the existing server-data pull.
- After the unconditional server pull/merge, offer the existing add-only sync confirmation only when eligible guest-local Favorites, History, or pending playlist data remain to upload. Declining preserves those local-only entries and never blocks the server pull.
- On acceptance, use `AccountSyncRepository.syncLocalData()`:
  - Favorites: pull, merge into Room, push merged set through add-only `sync_favorites`, and merge response.
  - History: merge server history and send local history through `sync_history`.
  - Playlists: use the existing account-owned playlist synchronization path.
- Backend `sync_favorites` uses add-only `INSERT IGNORE`; it does not delete server favorites absent from the TV. Never implement a destructive mirror as part of ordinary sync. The narrowly scoped 40→41 local cleanup is a one-time migration exception, not a server-sync operation.
- Manual profile sync and reconnect/background sync must reuse the same repositories and preserve player, queue, focus, and current screen.

### 5.2.5 Logout and offline recovery

- Logout calls `logout` with the current refresh token and persistent TV `did`, then clears only account session and access-token state.
- Preserve local Room favorites, follows, bookmarks, history, cached content, and installation ID after logout.
- On reconnect, refresh an existing account session if present. If authenticated, use the existing account sync path; otherwise continue in guest mode.
- Network/API failure is not logout and must not erase local data.

### 5.2.6 Source map and implementation audit

| Source | Responsibility |
|---|---|
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/settings/SettingsFragment.kt` | Native TV Profile UI, password login, QR request/polling, login success, sync prompt, manual sync, and logout. |
| `android/app-tv/src/main/res/layout/view_profile_info.xml` | TV Profile login/account layout with QR and password controls. |
| `android/core/src/main/java/ir/hamrahang/tv/data/auth/AuthModels.kt` | Shared authentication DTOs. |
| `android/core/src/main/java/ir/hamrahang/tv/data/auth/AuthSessionStore.kt` | Persistent TV installation ID and account session/profile storage. |
| `android/core/src/main/java/ir/hamrahang/tv/data/auth/AuthSessionManager.kt` | Refresh-token/session recovery. |
| `android/core/src/main/java/ir/hamrahang/tv/favorite/FavoriteManager.kt` | Local-first favorites and optional authenticated server actions. |
| `android/core/src/main/java/ir/hamrahang/tv/data/local/FavoriteRepository.kt` | Room persistence for local favorites/bookmarks/follows. |
| `android/core/src/main/java/ir/hamrahang/tv/data/favorite/AccountSyncRepository.kt` | Account favorites/history/playlist pull and synchronization. |
| `android/core/src/main/java/ir/hamrahang/tv/data/favorite/FavoriteSyncRepository.kt` | Add-only favorite synchronization. |
| `android/core/src/main/java/ir/hamrahang/tv/data/playlist/PlaylistRepository.kt` | Account-owned playlist persistence/sync. |
| `android/core/src/main/java/ir/hamrahang/tv/network/ApiService.kt` | Existing authentication/account API declarations; additive authenticated device-list/revocation method is shared and must not alter TV login/QR behavior. |
| `h_api.php` | Backend actions: `login_password`, `request_code`, `check_code`, `confirm_device`, `logout`, `IssueSessionForDevice()`, favorites/history sync. |
| `ha.php` | Web pairing route and login/registration UI used to confirm the TV code. |

### 5.2.7 Acceptance criteria

1. TV supports guest browsing/playback/local Library actions.
2. Guest favorite/follow/bookmark actions persist locally without an account/token.
3. TV password login sends stable `did` and `device_type = "tv_webapp"`.
4. QR login requests/displays a code, polls using the same stable TV `did`, and accepts only confirmed status with an access token.
5. QR pairing requires authentication/registration on the separate web/mobile page; native TV has no account-registration form.
6. Both TV login methods save the TV session and merge account data without deleting local-only data.
7. Add-only favorite sync does not delete local or server favorites; declining/failing sync preserves local data.
8. Logout clears account session only and preserves installation ID and local Room data.
9. Startup/session refresh and network recovery do not clear guest data or interrupt playback.
10. Build both apps after shared auth/session/sync changes; test guest favorites, password login, QR pairing, registration on pairing page, sync acceptance/decline, logout, and offline recovery.

## Shared playback session auto-play

- `PlaybackSession.autoPlay` defaults to `true`, preserving the existing Android TV playback behavior for all existing session constructors.
- The shared player must honor this flag when preparing the selected item. When false, prepare the media without setting `playWhenReady`; do not briefly start and then pause it.
- Explicit user Play/Resume actions enable playback normally. Source fallback and source switching must preserve the current play/pause intent.
- The Android mobile app may set this flag to false for its Video auto-play-off inline detail flow. This does not change the default behavior of Android TV.

## 5.3 Lyrics preview and full lyrics page

### 5.3.1 Item-detail preview

- Song, Podcast, Video and Music Video detail screens show a lyric preview only when the selected language contains usable lyric lines.
- The preview is placed before the About content and shows at most the first 6 non-intro lines. Hide it when no lyric content exists.
- Selecting the preview opens a dedicated full-page lyrics screen. Its header contains Back and the current item's title.
- Item-detail mode is a static view: it does not observe player position, auto-scroll, seek, prepare media, or change the current playback/queue. The user scrolls the complete lyrics manually with the TV remote.

### 5.3.2 Player lyrics page

- The player Lyrics shortcut and the lyrics display area both open the same full-page lyrics screen.
- Player mode uses the active item's lyrics and the shared LyricsEngine, follows PlayerState position and automatically keeps the active line visible.
- Selecting a timestamped line seeks the existing player to that timestamp plus the parsed LRC offset. Untimed lines are not seekable.
- The player remains alive underneath the lyrics page. Back returns to the same player without creating a new player, changing the queue, or interrupting playback.
- The Lyrics shortcut opens the full page on click. Its existing language/style/font controls remain available through a long-press on the shortcut.
- Static detail mode and synchronized player mode must remain separate; detail lyrics never inherit the currently playing item's timing.

### 5.3.3 Implementation paths

| File | Responsibility |
|---|---|
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/MediaDetailFragment.kt` | Ten-line item-detail preview and static-page navigation. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/LyricsDetailFragment.kt` | Shared static/player full-page screen. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/LyricsDetailAdapter.kt` | Full-line rendering, active-line styling and timestamp selection. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/UiNavigator.kt` | Navigation from item detail to the static lyrics page. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/player/PlayerFragment.kt` | Player shortcut, lyrics-area entry, synchronized overlay and Back handling. |
| `android/core/src/main/java/ir/hamrahang/tv/lyrics/LyricsEngine.kt` | Shared LRC parsing and playback synchronization. |

### 5.3.4 Acceptance criteria

1. Song, Podcast, Video and Music Video previews show no more than 6 lines, appear before About, and are hidden if lyrics are absent.
2. The static full page displays all lyric lines and scrolls only by user navigation; playback time changes do not move it.
3. Both player entry points open the same synchronized page and follow queue/item changes.
4. The active line is highlighted and kept visible while the player advances.
5. Selecting a timestamped line seeks the current player to the exact LRC time including offset; plain lines do not seek.
6. Back returns to the same detail or player surface with playback and queue intact.
7. D-pad focus and scroll work on the TV target; the TV module builds and is device-tested.

## 6. Lyrics typography on Android TV

- The full lyrics page opened from the six-line detail preview uses script-aware typography when the lyrics font setting is left at its default.
- Default Arabic-script lines, including Persian, use the app's bundled Yekan font family (`@font/font_family`).
- Default non-Arabic lines use Android's `sans-serif` family. Mixed Arabic-script and Latin lines use Yekan, with Android font fallback for other glyphs.
- Explicit user-selected lyrics font settings (Vazir, Serif, Sans-serif, or Monospace) remain respected and override automatic script selection. Font size and active-line bold styling remain unchanged.
- Apply the same default script-selection behavior in both static detail mode and synchronized player mode through `LyricsDetailAdapter.kt`.

## 6.1 Transparent lyrics page background

- The full lyrics page must not draw its own opaque or dark page background.
- Its root container and lyrics list background remain transparent so the existing global artwork/background layer supplied by `BackgroundManager` remains visible underneath.
- Do not clear, reload, dim, or replace the active background when navigating from item details to static lyrics. The same transparent page is also used over the player; it must reveal the background already owned by that host surface.

## 7. Audio and Video Auto Play preferences — Android TV

### 7.1 User-facing settings

- Android TV exposes two independent persisted settings: **Audio auto-play** and **Video auto-play**.
- Each setting is a separate switch row in its own Audio or Video settings category. Place the switch row before the quality choices (Highest, Medium, Lowest).
- Both settings default to enabled for installations that do not yet have a saved value. A user's saved value must always take precedence over the default.
- Store the settings independently. Changing Audio auto-play must not change Video auto-play, and vice versa.
- Localize both labels using Android string resources; do not hard-code user-facing labels in Kotlin.
- The current TV preference implementation belongs in `android/core/src/main/java/ir/hamrahang/tv/ui/settings/SettingsManager.kt`; the TV settings presentation belongs in `android/app-tv/src/main/java/ir/hamrahang/tv/ui/settings/SettingsFragment.kt`, `SettingsOptionAdapter.kt`, and `android/app-tv/src/main/res/layout/item_setting_option.xml`.

### 7.2 Which cards each setting controls

- Audio auto-play controls audio content cards, including Song, Podcast, and **Live Audio** cards.
- Video auto-play controls video content cards, including Video, Music Video, and **Live Video** cards.
- Determine the applicable preference from the selected playback session's actual media type when the content type alone is ambiguous (especially for Live, whose content type is shared by audio and video).
- Do not let a Live Audio card be controlled by Video auto-play or a Live Video card by Audio auto-play.

### 7.3 Enabled and disabled behavior

- When the applicable setting is enabled, selecting a supported card starts playback directly using the Android TV playback flow.
- Audio playback uses the TV audio playback surface. Video playback opens the TV fullscreen video player.
- When the applicable setting is disabled, selecting the card opens its detail surface without starting playback. The detail surface must provide an explicit Play action.
- Pressing Play from a detail surface is an explicit user command and must start playback even while that media type's auto-play preference is disabled.
- Disabling auto-play must not disable manual playback, source selection, queue navigation, or explicit Play/Resume controls.
- For Live cards, preserve the selected Live item, owner context, media type, and same-type queue when opening details or starting playback. Live Audio and Live Video must retain their respective TV playback surfaces.
- Do not briefly start and then pause media to simulate disabled auto-play. Prepare without automatic playback; only an explicit Play action may start it.

### 7.3.1 Detail metadata resolution: Mini first, Full as an upgrade

- TV media Detail screens must use the shared Core `observeForDetail(id)` contract for Song, Podcast, Video, Music Video, and Live. The TV screen must not require a Full record merely to open or render item details.
- If Room contains a Mini or Full record, render that record immediately. When the record is Mini, Core may resolve the matching Full detail record, synchronize it to Room, and emit the upgraded model. Update the same visible Detail screen in place; do not navigate again, recreate the screen unnecessarily, restart playback, or change the current queue/session identity or revision.
- If the Full upgrade fails but a cached Mini exists, keep the Mini details visible and do not replace them with a blocking error. If no cached record exists and the initial server detail request fails, use the normal detail-load failure handling.
- Song, Podcast, Video, and Music Video use their corresponding Core repository streams. Live detail uses `LiveRepository.observeForDetail(id)` and its dedicated Live detail resolver; do not substitute the playback-only Live `resolveByIds` contract for rendering details.
- Detail metadata resolution is not playback preparation. It must not prepare/select a media source, start or pause playback, create/replace a PlaybackSession, mutate queue contents/index/revision, or attach a new player output. The detail page's explicit Play action remains the boundary to the existing Full-required playback path.
- Keep this contract aligned with `docs/ANDROID_CORE_POLICY.md` §6.3–§6.4. The Core policy owns Mini/Full resolution semantics; this TV policy owns the TV screen behavior.

Implementation reference: `android/app-tv/src/main/java/ir/hamrahang/tv/ui/MediaDetailFragment.kt`.

Acceptance:
1. Offline with a cached Mini record: the matching Detail screen opens and renders its metadata.
2. Online with a cached Mini record: Mini appears first; a later Full emission updates that same screen without a second navigation or playback/queue side effect.
3. With a cached Full record: Detail renders it without an unnecessary Full request.
4. If the Full upgrade fails, cached Mini remains visible; if no cached record exists and the initial request fails, the normal load-error state is shown.
5. Explicit Play still follows the Full-required playback contract and does not treat Mini as playable Full data.

### 7.4 Playback session compatibility

- Preserve the existing `PlaybackSession.autoPlay` contract and its default behavior for existing session constructors.
- Resolve the TV Audio/Video auto-play preference before starting a new card session, and pass the resulting intent through the TV playback path consistently.
- Source fallback, source switching, queue changes, and player-surface navigation must preserve the current play/pause intent.
- Do not apply a new card's auto-play preference retroactively to media that is already playing. The preference governs entry into playback from a newly selected card.
- Keep Android TV's playback policy independent from Android mobile's inline video-detail behavior. Shared playback infrastructure may honor an explicit session flag, but TV settings and TV navigation remain owned by `:app-tv`.

### 7.5 Regression and acceptance checks

1. A fresh install shows both switches enabled.
2. Changing either switch persists after process restart and does not change the other switch.
3. Audio auto-play controls Song, Podcast, and Live Audio cards only.
4. Video auto-play controls Video, Music Video, and Live Video cards only.
5. With a switch disabled, selecting a matching card opens details and does not start playback.
6. The detail Play action starts playback even when auto-play is disabled.
7. Live Audio keeps its audio queue and audio playback surface; Live Video keeps its video queue and fullscreen player.
8. Switching between cards, detail screens, and player surfaces does not unexpectedly stop or restart already-playing media.
9. Existing network, API-host, image/CDN, Live, authentication, QR pairing, offline-data, and lyrics policies in this document remain in force; this section supplements rather than replaces them.


## 6. Shared playlist data — Live Audio and Live Video

- Shared `:core` playlist persistence and API synchronization support Live items using `itemType = "live"` in Room and `item_type = 7` in the server's `playlist_items` table.
- Live Audio and Live Video are not separate playlist item types. Resolve their media kind from the Live card's `media_type` field.
- The existing SQL schema supports this value; keep the mapping documented in `hamrahang.sql` and do not create a duplicate Live playlist table.
- Shared repositories must preserve Live metadata, playable sources, and playlist positions when loading or syncing. Resolving a playlist must not count as playback.
- Do not introduce mobile-only UI or autoplay behavior into Android TV. TV presentation and remote interaction remain governed by this document's existing rules.
- Because this behavior is implemented in shared `:core`, validate both `:app-tv` and `:app-mobile` builds after changes.

Acceptance:
1. Shared Room and API models can persist, sync, and resolve Live playlist items.
2. Live Audio and Live Video retain their media type and sources after a remote playlist reload.
3. Existing Song, Podcast, Music Video, and Video playlist behavior remains unchanged.


## 8. Phone remote receiver (Hamrahang TV target)

The Android TV app can be a playback target for the Hamrahang mobile app. The controller side is documented in section 35 of `docs/ANDROID_GLOBAL_POLICY.md`. Product detail and the device test table live in `docs/CAST_AND_REMOTE_PLAYBACK.md`. Status: implemented in source; device testing is recorded in the CAST document.

### 8.1 Behavior

- Discovery and accept: `TvRemoteReceiver` advertises the TV on the local network (NSD `_hamrahang-tv._tcp`, TXT `id` and `name`) and accepts one phone connection at a time; a new authenticated phone replaces the previous one.
- **Keep-alive (no UI required after start):** `TvRemoteKeepAliveService` is a connected-device foreground service that keeps NSD and the TCP receiver up without leaving the TV app UI in the foreground (ongoing low-priority notification: ready for phone). `App.onCreate` starts this service (which starts the receiver).
- **Boot / update (service only):** `TvRemoteBootReceiver` handles `BOOT_COMPLETED` and `MY_PACKAGE_REPLACED`. After a short delay for Wi-Fi it starts **only** `TvRemoteKeepAliveService` — it must never start an Activity. The launcher stays visible. A user Force stop may require opening the app once again on some devices before boot delivery resumes.
- Pairing: on a pairing request the TV shows a 6-digit code in a dialog (or a message when no activity is visible), valid for 2 minutes with 3 attempts. A paired phone stores a secret on the TV (`tv_remote_trust` preferences) and later connects without a code. `forgetAllDevices()` clears all pairings; no settings screen exists for it yet.
- **Queue handoff:** the phone remains the authoritative logical queue owner; TV is the playback executor and native queue presentation. The phone sends a complete `queue_load` snapshot and keeps its own queue state current while forwarding queue commands. The TV applies only commands whose `sessionId` matches the active queue and whose base `queueRevision` is current. TV `now` / `order` / `mode` reports include that session ID and revision; the phone ignores reports from another session or an older revision and does not mirror pre-acknowledgement reports from the previous TV queue. When the phone reconnects, it re-sends its current queue snapshot under a fresh `sessionId` (starting a new revision sequence), replacing any TV-only changes made while disconnected.
- Every queue session carries a stable `sessionId` and monotonically increasing `queueRevision`. The shared wire protocol is version 2; mobile and TV must be upgraded together. A delayed command from an earlier queue revision must never mutate the current queue. The TV sends `queue_ready` only after accepting `queue_load`, echoing the transfer's handoff generation; the phone ignores `now` / `order` / `mode` reports received before that exact acknowledgement or from an earlier handoff generation. A rejected stale command is reported with `queue_conflict`, causing the phone to re-send its full authoritative snapshot under a fresh session ID.
- **Online items (Song, Podcast, Video, Music Video, Live)** arrive identity-only (`id` + `contentType`, and `pid` when the queue ID is namespaced, e.g. Live `live_<id>`). The TV resolves metadata for every row through the shared Core repositories: reuse a fresh Room record and fetch through the existing API when the cache is absent or stale. The current row is resolved by the normal playback path; the rest of the queue is enriched asynchronously without starting playback. A failed lookup leaves the row present with its ID fallback and content placeholder; it must not clear or reorder the queue.
- **Phone-local files** (`device:…` or non-http sources) still carry a mapped `live` block with `http://<phone-ip>:<port>/m/<token>` URLs. They play only while the phone is connected and serving; those IDs must not be sent to the server for likes, favorites or play counts.
- **Volume and mute:** authenticated commands `volume` (0–100) and `mute` adjust the TV **system media stream** (`AudioManager` / `STREAM_MUSIC`). After auth the TV sends `volume_state`; after each change it sends `volume_state` again so the phone UI can mirror.
- **Single item:** when the phone cannot hand off the queue, it sends one item at a time. The TV plays without a queue; end of item, skip, and source failure go to the phone (`PlayerManager.receiverEvents`), and the TV's next/previous buttons are forwarded to the phone.
- A single-item load after a handoff clears the TV's own session first so the two modes never mix.
- When the phone disconnects, the receiver clears controller-only hooks (`receiverEvents`). The handed-off TV queue remains available locally: online streams may continue on the TV, while phone-local streams stop when the phone's LAN file server becomes unavailable. TV-side queue changes made while disconnected remain temporary; after reconnect, the phone re-sends its authoritative queue snapshot and replaces them.
- Account-bound features on the TV (favorites, likes) use the TV app's own sign-in; the phone does not transfer authentication.

### 8.2 Security and platform notes

- The link is plain TCP on the local network without TLS; pairing and per-session HMAC authentication prevent casual control, but traffic can be observed by a device on the same network. Do not describe it as encrypted.

- **Future security hardening — deferred, not in the current implementation scope:** do not change the receiver's current protocol as part of unrelated work. A future coordinated controller/receiver upgrade is expected to add TLS with a local trust/bootstrap design; replace six-digit-code masking with a reviewed PAKE or equivalent that resists offline guessing; protect stored per-device secrets with Android Keystore-backed key material; support revoking one trusted device; and preserve receiver-enforced pairing rate limits. The current initial pairing exchange derives a mask from a six-digit code, so a captured exchange may permit offline code-guessing; HMAC login on later sessions does not encrypt TCP. Do not implement a one-sided or custom crypto change. See section 35.3 of `docs/ANDROID_GLOBAL_POLICY.md` and `docs/CAST_AND_REMOTE_PLAYBACK.md` for the full deferred scope.
- `android:usesCleartextTraffic="true"` is set on the TV application so the TV can stream phone-local files over HTTP from the phone's LAN address. This also allows other cleartext HTTP traffic from the TV app; remove it (and use pinned TLS to the phone) if the store review or security policy requires.
- Permissions related to this feature include: `ACCESS_WIFI_STATE`, `CHANGE_WIFI_MULTICAST_STATE`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_CONNECTED_DEVICE`, `WAKE_LOCK`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED`.
- Do not change the protocol on one side only; `RemoteProtocol`, `QueueCodec`, and the message types are shared through `:core`.

### 8.3 Code reference

| File | Role |
|---|---|
| `android/app-tv/src/main/java/ir/hamrahang/tv/remote/TvRemoteReceiver.kt` | NSD, pairing, commands, playback, state and volume reporting. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/remote/TvRemoteKeepAliveService.kt` | Foreground keep-alive for discovery/receiver without UI. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/remote/TvRemoteBootReceiver.kt` | Boot / package-replaced start of keep-alive only (no Activity). |
| `android/app-tv/src/main/java/ir/hamrahang/tv/ui/UiNavigator.kt` | `currentActivity()` and `openRemotePlayer()`. |
| `android/app-tv/src/main/java/ir/hamrahang/tv/App.kt` | Starts keep-alive (and thus the receiver). |
| `android/app-tv/src/main/AndroidManifest.xml` | Service, boot receiver, Wi-Fi / FGS / boot permissions, cleartext. |
| `android/core/src/main/java/ir/hamrahang/tv/remote/RemoteProtocol.kt`, `QueueCodec.kt` | Shared protocol (including volume) and identity-only queue serialization. |
| `android/core/src/main/java/ir/hamrahang/tv/player/PlayerManager.kt`, `RemotePlayback.kt` | `receiverEvents`, start position, remote routing hooks. |
| `android/core/src/main/java/ir/hamrahang/tv/ui/playback/PlaybackSession.kt` | Stable queue `sessionId` and `queueRevision`. |
| `android/core/src/main/java/ir/hamrahang/tv/ui/playback/PlaybackManager.kt` | Queue revision updates and asynchronous resolution of all queue-row metadata. |
| `android/core/src/main/java/ir/hamrahang/tv/ui/playback/PlaybackManager.kt` | Queue play paths, Live resolve (`playLiveStation`), skip forwarding. |

### 8.4 Acceptance criteria

1. A paired phone starts a queue on the TV and the TV queue, More menu, shuffle, repeat, removal and reordering work.
2. Online catalog and Live items play after identity-only handoff (TV resolves from its own API/DB); lyrics and artwork come from the TV path, not from the phone wire.
3. A queue with phone-local items plays on the TV with the TV queue list, More menu, shuffle and repeat working; in single-item mode the TV's next/previous buttons move the phone's queue.
4. While connected, the phone can change system media volume and mute on the TV; the phone UI reflects `volume_state`.
5. After reboot, keep-alive starts without opening the app UI; the phone can discover the TV once the network is up (Force stop may still require one open on some devices).
6. When the phone disconnects, the TV clears controller hooks; online items may continue on TV, while phone-local streams stop when the phone server disappears. The queue remains available for a later phone snapshot to replace.
7. A stale or cross-session `qcmd` is rejected; `now`, `order`, and `mode` reports always include the active `sessionId` and `queueRevision`.
8. Reconnecting the phone replaces TV-only queue changes with the phone's current queue snapshot, including the correct current item, order, shuffle and repeat state.
9. Every identity-only online queue row resolves title, artists and artwork from Room/API without requiring a prior visit to that item; a failed metadata lookup preserves the row and its placeholder.

## Shared Android localization and section-title resources

- `:core` is the single source of truth for localized strings that represent shared Android concepts, especially Home, Library, favorites, playback-history, playlist, and shared content-section titles.
- Store shared translations in `android/core/src/main/res/values/strings.xml` and `android/core/src/main/res/values-fa/strings.xml`. Every new shared key must be added to both supported locale files in the same change; do not leave one locale missing or add app-local fallback duplicates.
- Both `:app-mobile` and `:app-tv` consume shared resources from Core. In Kotlin, reference them through `ir.hamrahang.core.R.string.<key>`; in XML, use the merged Android resource name `@string/<key>`.
- Do not copy shared keys or translations into `android/app-mobile/src/main/res/values*/strings.xml` or `android/app-tv/src/main/res/values*/strings.xml`. App modules may keep only labels genuinely specific to their own UI and behavior (for example, mobile-only controls or TV-only navigation, remote-pairing, and D-pad guidance).
- Shared section-title keys use the approved title vocabulary and exact spelling/capitalization, such as `Latest_albums`, `Latest_podcasts`, `Top_songs`, and `Promoted`. Do not add a `section_` prefix or create a second alias for an existing shared title.
- When a title is needed by both apps, add or reuse its Core key first, then update both consumers to reference that key. Do not introduce parallel mobile and TV title definitions.
- Keep non-title, app-specific strings in the owning app unless the same concept is demonstrably shared by both apps. This policy does not require moving every app string into Core.
- Shared dialog action/content strings used by both apps (for example, clearing Search history and the common Cancel action) belong in Core's English and Persian resources. Reference them from Kotlin through `ir.hamrahang.core.R.string` and from XML through the merged `@string` name; do not keep duplicate app-local copies.
- Shared dialog colors, dimensions, text styles and background drawable belong in Core resources. App modules retain only their interaction-specific renderers; TV-only dialog labels remain in TV resources.
- Before adding a title, inspect the existing Core English and Persian resources for a semantically equivalent key and reuse it where possible. Preserve the established displayed wording unless the product requirement explicitly changes it.

### TV-specific localization boundary

- TV-only labels outside the shared side-menu vocabulary, such as remote pairing and D-pad guidance, remain in `:app-tv` resources. Side-menu labels use the shared Core `Menu_*` resources.
- TV Home section titles that belong to the shared Home/Library vocabulary must use the Core resources; do not recreate TV-local title keys.
- The TV side-menu labels use the shared `Menu_*` resources from `:core` for both English and Persian; do not restore TV-local copies. The former Categories entry is named Library and uses the shared `ic_library` drawable.
- Library shortcut labels and their icon-panel background colors are shared Core resources. Use the Core generic shortcut title keys and `library_shortcut_*` colors; do not define TV-local copies when TV reuses these shortcuts.
- Shared navigation icons `ic_library`, `ic_live`, and `ic_search` are owned by `:core`. Use `ir.hamrahang.core.R.drawable` in Kotlin or the merged `@drawable/...` names in XML; do not duplicate them in `:app-tv`.


## Android TV Home — Feed order, row headers and Promoted

- The Home feed starts with the mixed-media **Promoted** row, followed by the regular content rows.
- Promoted has no section header and no See All action. Its cards use a landscape 16:9 artwork frame and show the actual content-type icon beside the card text, matching the approved Promoted card treatment.
- Promoted supports Song, Podcast, Video, Music Video, and Album entries. Preserve each entry's real subtype for its placeholder/icon and detail navigation; do not infer subtype from the grouped API response array.
- Display the first four valid Promoted entries in the TV Home preview, following the established Web TV Promoted preview window. Audio cards share an audio queue and video/music-video cards share a video queue, preserving each item's actual content subtype; do not mix audio and video in one session. Album cards remain navigable but are not converted into playable queue entries.
- After Promoted, keep the current Home row order. Empty sections are omitted, but the relative order of the remaining rows must not change:
  1. Music Videos
  2. Top Songs
  3. Latest Songs
  4. Latest Podcasts
  5. Latest Music Videos
  6. Artists
  7. Videos
  8. Latest Albums
  9. Recently Played Songs
  10. Recently Played Music Videos
  11. Recently Played Videos
  12. Your Playlists
  13. Favorite Music Videos
  14. Favorite Songs
  15. Favorite Podcasts
  16. Favorite Artists
  17. Favorite Videos
  18. Favorite Albums
  19. Bookmarked Playlists
- Every non-Promoted Home row must display a section title. Resolve shared Home titles from `:core` resources; in particular, Top Music Videos uses `Music_videos` and Latest Podcasts uses `Latest_podcasts`. If a domain title is absent, use the row's session title; never hide a non-Promoted heading merely because one title field is missing.
- Home uses the shared row/header contract in [Section 3.6](#36-shared-tv-presentation-components): bold localized headings with the optional row icon hidden. Do not show Live owner/system icons on Home rows.
- The Promoted row is a TV presentation model in `:app-tv`; keep the mixed feed data and canonical records in `:core`. Do not change API contracts, shared playback, Cast, or mobile UI for this TV-only presentation change.

Acceptance:
1. Promoted is the first visible Home row and has no section header.
2. Promoted cards show a type icon beside their text and use the correct subtype-specific placeholder when artwork is missing.
3. The remaining non-empty Home rows retain the documented order and show bold localized headings without row icons.
4. Promoted card focus updates the existing Hero/background, and selecting a card opens its matching detail type.
5. Home and Live continue to use one shared row/header renderer without changing their different header presentation.
6. Existing D-pad focus, playback, favorites, playlist rows and Home scroll behavior remain intact.


## Android TV system Home Channel — Preview Programs

This section governs the row published by Android TV / Google TV on the operating system's Home screen. It is separate from the in-app Home feed defined above.

### Required content and ordering

- The system Home Channel must place all valid **Promoted** entries first.
- Promoted entries retain exactly the order supplied by the Promoted feed/API. Do not sort, shuffle, or otherwise reorder this group by release date, title, popularity, or content type.
- After the Promoted group, append the latest **Music Videos** and **Songs** in one combined group.
- Sort that combined latest-content group by release date (`meta.rls`) in descending order: newest first. The sort applies only within this group and must never move an item ahead of a Promoted entry.
- Exclude ordinary Videos from the system Home Channel. A Video-shaped feed item is eligible only when its Promoted feed entry explicitly identifies it as a Music Video; preserve the Music Video subtype for its content identity and navigation.
- Do not add Top Songs, latest ordinary Videos, or other non-requested content groups to this channel.
- Do not show the same content twice. If a content item is already present in Promoted, omit its duplicate from the latest Music Videos / Songs group. Deduplication must use the canonical content subtype and item ID, so distinct subtypes sharing an ID are not accidentally merged.
- Preserve each item's real content type, title, artist/credit text, artwork, and detail-navigation identity when creating its Preview Program.

### Android TV presentation and lifecycle

- Publish the row through AndroidX TV Provider as a `TYPE_PREVIEW` channel with `PreviewProgram` entries; this is not an Android notification.
- Keep the channel title localized using the app name and retain the existing channel identity so updates replace the existing channel's programs rather than creating duplicate channels.
- The row must remain D-pad/remote selectable through the platform's normal Android TV Home experience. Selecting a program opens the matching Hamrahang content detail/playback entry; the fallback item opens the app.
- Preserve the existing asynchronous publication, serialization, refresh throttling, channel-browsable request behavior, poster fallback, and app-link handling unless a separately approved change requires otherwise.
- This policy concerns the OS-level Home Channel only. It must not silently change the in-app Home feed, its row ordering, or mobile behavior.

### Current implementation reference

- Publisher: `android/app-tv/src/main/java/ir/hamrahang/tv/channel/HomeChannelPublisher.kt`
- Channel entry activity: `android/app-tv/src/main/java/ir/hamrahang/tv/channel/HomeChannelActivity.kt`
- Channel constants/helpers: `android/app-tv/src/main/java/ir/hamrahang/tv/channel/HomeChannel.kt`
- Startup publication: `android/app-tv/src/main/java/ir/hamrahang/tv/App.kt`
- Reconnect publication: `android/app-tv/src/main/java/ir/hamrahang/tv/MainActivity.kt`
- Manifest registration: `android/app-tv/src/main/AndroidManifest.xml`

The inspected publisher currently reads Promoted entries from `HomeFeedRepository.getPromotedFeed()`, then loads up to eight latest Music Videos and eight latest Songs, merges those latest items and sorts them by `meta.rls` descending. It removes latest-group duplicates already represented in Promoted and does not include ordinary Videos in the latest group. Keep this implementation audit synchronized with source changes; the required ordering above remains authoritative.

### Acceptance criteria

1. Every valid Promoted item appears before every non-Promoted item, in the exact feed order.
2. The post-Promoted group contains only latest Music Videos and Songs, sorted together by release date descending.
3. No ordinary Video appears in the channel.
4. An item present in Promoted is not repeated in the latest group.
5. Selecting each Preview Program resolves to its correct content subtype and item; the fallback opens the app.
6. The channel updates in place and does not create duplicate system Home rows.


## Android TV Library screen

- The side-menu Library entry opens the native `LibraryFragment`; it must not fall back to Home.
- Library is a dedicated tab-and-grid screen, not a Home/Live section-row page. It does not use `item_row.xml` or the Home/Live `ContentRowsAdapter` header. Its tabs have their own icon-above-label presentation.
- The screen uses a fixed horizontal tab strip at the top, visually based on the Settings category tabs: icon above label, the shared drawable-padding focus animation, and a rounded selected background. The selected tab background uses its corresponding shared Core `library_shortcut_*` color; it does not use Settings' red selection color. The icon animation is defined in [Section 3.6.E](#e-library-and-settings-tab-icon-focus-animation); do not scale the `ImageView` or change tab dimensions.
- The tab strip remains fixed while navigating and scrolling the content. Only the content grid below the tabs may scroll vertically; TV Library has no list presentation mode.
- Tabs appear in this order: Playlists, Songs, Podcasts, Live Radio, Live TV, Music Videos, Videos, Artists, and Albums. Shared tab labels, icons and accent colors use Core resources.
- The selected tab controls only the grid content below it. Switching tabs keeps the tab strip and selected tab in place, updates the grid, and returns the grid to its first item. The initial selected tab is Playlists.
- Library uses the shared `TvLibraryGridAdapter` / `TvMediaCard` Grid contract in [Section 3.6](#36-shared-tv-presentation-components). Its category-specific artwork mapping is: square for Songs, Podcasts, Albums, Playlists and Live Radio; landscape 16:9 for Videos, Music Videos and Live TV; circular for Artists.
- Grid density is category-specific: five columns for Playlists, Songs, Podcasts, Live Radio, Artists and Albums; four columns for Live TV, Music Videos and Videos. Wide-card width must be calculated from the actual available grid width and spacing, not copied from a fixed screen-width assumption.
- The initial Library data comes from existing local favorites and playlist storage: favorited Songs, Podcasts, Music Videos, Videos, Artists and Albums; bookmarked Playlists; and followed Live channels. The Playlists tab represents bookmarked playlists, not an unrestricted list of every playlist owned by the account. Do not create a parallel API or persistence model.
- D-pad navigation is explicit: DPAD_DOWN from a tab enters the first grid card; DPAD_UP from any card in the first grid row returns focus to the currently selected tab. Horizontal/vertical grid movement remains native to the Leanback grid.
- Empty categories show the Library empty-state message instead of an empty grid. A category switch must not move or recreate the tab strip.
- Preserve the existing detail, playback, auto-play, playlist and artist navigation paths. Live Radio and Live TV retain their actual Live media type; do not convert them to Song or Video for convenience. Do not modify shared playback, Cast, or Mobile behavior for this TV-only screen.

Acceptance:
1. Selecting Library in the side menu opens the Library page.
2. The tab strip remains visible and stationary while the grid scrolls.
3. Focused tabs use their own shared Core accent colors; icons use the shared drawable-padding animation in Section 3.6.E without scaling the View or changing tab dimensions.
4. Each tab shows only its matching content in a vertically scrolling grid, with the documented five/four-column density.
5. The reusable TV card renders the correct crop, ratio, placeholder and circular Artist shape by content type.
6. D-pad navigation works between tabs and the first grid row; cards open the correct details or playback flow.
7. Playlist, favorite and followed-Live contents come from the existing repositories without duplicate persistence.


## Android TV Search

This section defines the Android TV Search screen, result rows/grids, remote navigation, pagination and focus restoration. Keep these rules TV-specific; mobile Search presentation is defined in section 34 of `docs/ANDROID_GLOBAL_POLICY.md`.

### Search entry, history and query lifecycle

- Search uses the Core `SearchRepository`, `SearchApiContract` and `SearchCoordinator` with the server contract `?_qjs=ep&p=search&q1=<query>&t=<type>&page=<number>`. The canonical contract defines 20 visible cards per type/page; PHP reads one additional row only to calculate `has_more` and does not return that look-ahead row. Do not reintroduce the legacy `/search/{query}` path or a parallel TV-only content search API.
- The search input receives initial focus. Before the user submits a query, do not show the All or category tabs and do not render an empty All result page. The area directly below the input is the idle Search discovery area.
- In the idle state, show the locally stored `SearchHistoryStore` terms in a horizontal chip/tab-like strip, followed by separate Genre and Mode discovery sections. Each section displays up to 10 active server-owned options in a five-column, two-row grid. TV owns the taller rectangular card styling and D-pad focus treatment in `android/app-tv/src/main/java/ir/hamrahang/tv/ui/search/TvTaxonomyDiscoveryView.kt`; the option IDs, localized names and stable colors come from Core. Each term has its own separately focusable remove action; selecting the term fills/submits that query. Provide a clear-all action and an explicit empty-history hint.
- Search requests forward the stored Bearer token. For authenticated users, Backend ranking uses combined account Favorites + History: text relevance groups remain primary, with Genre affinity inside each group; Genre-only browsing uses affinity first and date order second. Mode stays exact-ID and receives no Genre propagation.
- For guests, Core reads the Room profile locally and ranks the already-loaded Search results without sending profile IDs or scores to the server. Text relevance groups are preserved, and Genre browse uses the maximum affinity among matching tags in the selected tree. When another page is loaded, the cumulative results are re-ranked; unseen pages cannot be globally reordered until loaded.
- Selecting a Genre or Mode card starts the existing Search result flow with `tax=genre|mode` and its positive `tax_id`; Genre additionally sends `tax_scope=tree` so all recursive descendants are included, while Mode remains exact-ID. It must not add a search-history entry or send the visible title as a text query. The existing All/category rows, paging, playback and reset behavior remain in use.
- Both Android apps use the same Core `SearchHistoryStore`: it stores only submitted, trimmed, non-empty queries locally, newest first, with case-insensitive duplicate suppression (a repeated query moves to the top) and a maximum of 30 terms. Typing, filtering, selecting a term for editing, and clearing the search input must not add a history entry; only submitting a non-empty query does.
- TV history presentation must reuse its existing chip Views while the user types. Keep chip and label Views cached by query; filtering changes only each cached chip's visibility. Do not remove all children and inflate the strip again on every TextWatcher callback. Create, remove or reorder chip Views only when the stored history list itself changes. If filtering hides the currently focused chip/action, move D-pad focus to the first visible query action when one exists.
- Search-history chip focus is split by action: focusing the query text highlights only the text action in red, and focusing remove highlights only the remove action in red. The chip container keeps a constant dark fill and neutral gray outline; its border must not change when either child receives or loses focus. Typing filters the local history only; it must not start a server request until submission.
- Show a clear (×) action at the trailing end of the search input only while it contains text. Its physical position and D-pad navigation must follow the current layout direction.
- Activating clear cancels the active query and all in-flight pagination, clears every result, category/tab selection, loading/error state and paging cursor, empties the input, and restores the complete idle Search discovery area. Keep Search history and its stored terms unchanged, make the full history visible again, issue no new API request, and return focus to the input. This is a screen reset, not a history deletion.
- The reset contract also applies to future mood, genre and discovery controls: restore their initial/default state and remove all search-result-derived content or selections. Do not retain any result, selected filter, tab, or page state from the previous query.
- Keep the idle discovery area structurally separate from the result tabs so future genre, mood and other discovery/filter boxes can be added there without changing the result-tab contract. Do not invent or enable those future filters in this change.
- DPAD Down from the input moves to the first history term when the idle history has entries; after a query is active it moves to the All tab. DPAD Down from a tab focuses the first result. DPAD Left from the input returns to the navigation menu.
- Submitting a non-empty query trims it, stores it through `SearchHistoryStore`, switches from the idle discovery area to the result tabs, selects All and starts the search. Tabs are ordered: All, Tracks, Artists, Music Videos, Podcasts, Videos, Albums, TV, Radio. Hide category tabs without results. The All tab remains available after submission as the combined preview.
- Content results and Live results load independently through Core `SearchRepository` and `LiveRepository`; a failure in one must not discard the successful result set from the other. A new query cancels the previous search and stale page responses must not overwrite the current query. Core `SearchCoordinator` owns request lifecycle, independent initial failure/retry, per-type page loading/failure, pagination cursors and ID-based merging. Retrying initial search reruns only failed source(s) and preserves successful data.
- Expose independent initial loading and failure states for content and Live. Show a loading message while either initial request is pending; distinguish a successful empty result from a failed request. If one source succeeds and the other fails, preserve the successful data and offer retry for only the failed source. If both succeed with no results, show the localized no-results state.
- For category continuation, expose loading and failure per type. Keep already loaded cards when a page fails, preserve `has_more` and the next-page cursor, and show a retry affordance for that category; retry must request the same next page rather than restarting the full search.

### All-tab presentation

- All is preview-only. Show at most 4 results in wide-card rows (Music Videos, Videos, Live TV) and at most 5 results in standard-card rows (Songs, Artists, Podcasts, Albums, Live Radio).
- Preserve independent titled rows and their existing TV renderers. Podcast must never be inserted into the Songs row; Music Video must never be inserted into the Videos row. Live TV and Live Radio are separate rows.
- Do not append a More card to All and do not paginate All. All is a first-page preview even when Search auto-pagination is enabled.

### Category-tab presentation and actions

- Category tabs use the shared `TvLibraryGridAdapter` / `TvMediaCard` Grid contract in [Section 3.6](#36-shared-tv-presentation-components). Standard/audio categories use 5 columns; wide/video categories use 4 columns. Search owns these category-specific column counts and must preserve the shared card dimensions, artwork treatment, focus outline and spacing.
- Each category tab contains only its matching result type: Tracks, Artists, Music Videos, Podcasts, Videos, Albums, Live TV or Live Radio. Never merge Podcast with Song or Music Video with Video.
- Selecting an Artist opens Artist detail; selecting an Album opens Album detail. Other content opens its existing media detail route with the selected category's playback session/queue. Live TV and Radio use separate filtered playback queues even though they share the Live API type.
- D-pad navigation between tabs and results must remain usable. DPAD Up from the first grid row returns to the selected tab. Switching to a different category starts that category at its first item; re-rendering the currently selected category should preserve its current selection/position where possible.

### Search pagination and focus contract

- The initial `all` request loads page 1 independently for each content type. The canonical Core/PHP page size is 20 returned cards; PHP reads one extra row (21 rows total) solely to calculate `has_more`, and that extra row is not returned. Read `search.pagination.<type>.has_more` and the returned page before requesting another page. Category continuation requests use the exact type key (`song`, `artist`, `musicvideo`, `podcast`, `video`, or `album`); Live TV and Radio share `live` and are split by `LiveItem.isVideo`.
- Append results by stable content ID, prevent duplicate requests while a type is loading, and ignore results from an older query. Podcast and Music Video remain independent API arrays, Android models and UI categories even though the backend stores them alongside Song and Video data.
- Manual paging is the default. When a category has `has_more=true` and is not loading, append one final card using the same TV grid card renderer, with the shared Core `ic_plus` and localized `More` label. Selecting it with the remote requests the next page for that category only. Do not append this item to All.
- The optional Search auto-pagination setting defaults OFF. When enabled, near-end scrolling requests the next page and the manual More card is hidden. All remains preview-only in either mode.
- **After the user selects More, remember the index of the first item that will be appended. Once the new page is rendered, move both the grid's selected position and actual View focus to that first newly loaded item in the same category.** Do not leave focus on the removed More card, lose focus, or jump to the beginning/another category. This applies to manual category paging; normal category re-rendering must also preserve the existing selection where possible.
- If the requested page contains no new IDs, do not fabricate a focus target or an extra More item. When `has_more=false`, remove the pagination item and do not request another page.

### Live search and implementation ownership

- Live search and paging continue through Core `LiveRepository`, which resolves incomplete cards and upserts only returned records. Paging must not clear unrelated cached Live rows or alter the default Live-page order.
- Main screen implementation: `android/app-tv/src/main/java/ir/hamrahang/tv/ui/SearchFragment.kt`.
- All preview row limits and row composition: `android/app-tv/src/main/java/ir/hamrahang/tv/data/search/SearchRow.kt`.
- Shared query lifecycle, independent Content/Live requests and failures, per-type pagination, stale-response protection and ID-based page merging: Core `android/core/src/main/java/ir/hamrahang/tv/data/search/SearchCoordinator.kt`.
- Guest result affinity ordering is implemented by Core `android/core/src/main/java/ir/hamrahang/tv/data/search/SearchResultRanker.kt`; authenticated ranking is applied by the Backend before pagination.
- TV-specific ViewModel state adaptation and DTO-to-TV-domain mapping only: `android/app-tv/src/main/java/ir/hamrahang/tv/data/search/SearchViewModel.kt`; it must not duplicate request orchestration, pagination or merge logic.
- Search's All row and category Grid component ownership is documented centrally in [Section 3.6](#36-shared-tv-presentation-components); the Search screen implementation remains `android/app-tv/src/main/java/ir/hamrahang/tv/ui/SearchFragment.kt`.
- Shared repositories, DTOs and API contract remain in `:core`. Do not duplicate them in `:app-tv`.

### Acceptance criteria

1. All shows the available independent content rows with wide4/standard5 preview limits and never paginates.
2. Each category tab shows only its matching type and appends the next page without duplicates.
3. Live TV and Radio remain separate in the UI and playback queues while sharing the paginated Live API type.
4. Manual paging is the default; the More item uses the existing TV card renderer and Core plus icon.
5. Selecting More moves focus to the first newly appended item after rendering; focus is not lost and does not remain on the removed More card.
6. Enabling auto-pagination hides More and loads near the end without changing All's preview-only behavior.
7. A new search cannot be overwritten by a late response from the previous query.
8. Before submission, only the idle discovery/history area is shown; it includes Genre and Mode cards below history. All and category tabs appear only after a text query or taxonomy card is selected.
10. Search history is local, filterable while typing, individually removable and clearable; each term and its remove action are separately D-pad focusable.
11. Initial content and Live loading/failure states are independent. Empty results are distinct from request failures, and retrying one failed source preserves the successful source.
12. Category page loading and failure are visible; retry requests the same failed page and preserves previously loaded cards.
13. The input clear action is visible only for non-empty text; activating it returns to the idle discovery/history state, preserves all stored history, cancels stale work, clears every result/filter/tab/page state, sends no request, and restores input focus.


## Android TV Library — Return focus from tabs to the side menu

- The Library tab strip participates in the same side-menu navigation loop as the Settings category strip.
- From the first tab (the tab at the logical start edge), pressing the physical direction toward the side menu returns focus to the **Library** menu item. Use DPAD_LEFT in LTR and DPAD_RIGHT in RTL.
- The return action must request focus on `menuLibrary`, not the Home item, and must allow the existing NavFragment focus listener to expand the side menu naturally.
- DPAD_DOWN from any Library tab continues to enter the first grid card. Horizontal movement between tabs remains native to Leanback. No other tab should intercept the outward direction.
- This is TV-only navigation behavior. Do not change Settings navigation, tab dimensions, selection behavior, or the shared icon focus animation.

Implementation ownership:
- `LibraryTabAdapter.kt` handles the first-tab outward D-pad key and delegates the action.
- `LibraryFragment.kt` connects that action to the Library menu destination.
- `MainActivity.onReturnToMenu(menuId)` focuses the requested menu item; its default remains Home for existing callers.

Acceptance:
1. From the first Library tab, the remote direction toward the side menu focuses and expands the Library menu item.
2. In RTL, the physical key direction is mirrored correctly.
3. DPAD_DOWN still enters the first card; horizontal tab navigation and Settings focus behavior remain unchanged.


## Android TV Settings — General option order

- In the General category, **Keep Playing** must appear immediately after **Exit App**.
- The following options retain their existing relative order: Search Auto Pagination, Clear Recent, Clear Search History, and Clear Favorites.
- This is an ordering-only presentation change. Do not change option IDs, toggle values, persistence, actions, or focus behavior.


## Shared Genre, Mode and content-language taxonomy cache

- Follow the shared taxonomy contract in `docs/ANDROID_GLOBAL_POLICY.md`, section 37. The implementation is owned by Core and is not duplicated in the TV module.
- Android TV startup may refresh expired Genre, Mode and Language datasets in the background. Cached data remains available during refresh and API failures must not block Home, local Library, playback, or D-pad navigation.
- Do not confuse the TV interface language setting with the separate content-language preference.
- A TV Clear Cache action must clear only taxonomy cache through `TaxonomyRepository.clearCache()` when taxonomy cache is included in that action's scope; preserve local media, favorites, playlists, history and playback state.


- Settings → General includes `clean_taxonomy`, which calls `TaxonomyRepository.clearCacheAndRefresh()`. It clears only Genre, Mode and Language metadata, then refreshes them immediately; it must not clear user or offline media data.

- The idle Search discovery area (history, Genre and Mode cards) is vertically scrollable as one region below the fixed search input. Keep all taxonomy cards reachable by D-pad/remote even when their rows extend beyond the visible viewport; do not place the full discovery content in a non-scrollable header.
- Genre and Mode section headings in the TV discovery view must have enough vertical space for their full text line and vertical padding; do not constrain a 17sp heading to a 32dp fixed row. Keep the heading fully visible without clipping across supported display densities.
- Pressing Back while Search has an active text or taxonomy query resets Search to its idle discovery state before the Activity's double-Back exit behavior can run. Clearing the search input to an empty value performs the same full reset, preserving stored search history and issuing no new request.
- In the default Search state, keep the Search History section fixed directly below the search input. Only the Genre/Mode taxonomy card area scrolls vertically; history chips/title must not move with taxonomy scrolling. Search result tabs remain fixed as before.


## Android TV — Shared section header component

- All standard section headings across Home, Live, Search and other TV screens must use the reusable `TvSectionHeader` component in `android/app-tv/src/main/java/ir/hamrahang/tv/ui/rows/TvSectionHeader.kt`.
- `TvSectionHeader` is the single source of truth for the standard TV section-header appearance: vertically centered horizontal content, optional 34dp icon, white bold 20sp title, 16dp logical-start inset and 10dp bottom padding. The icon is optional; when present, the title follows it with the standard spacing.
- `item_row.xml` embeds this component for `ContentRowsAdapter`, so Home and Live retain their existing shared row-header behavior. Search idle Genre/Mode headings must use the same component rather than defining a parallel TextView style. Search may control section-to-section spacing, but must not override the shared typography, icon sizing or internal padding.
- New TV screens and section-based layouts must reuse this component instead of copying its child Views or styling. Keep TV-specific card styling separate from the shared heading.

## Android TV — Shared Genre relationship data

- Follow section 37.3 of `docs/ANDROID_GLOBAL_POLICY.md` for the shared Core Genre graph and language metadata contract.
- TV must use `TaxonomyRelations` from Core for parent/child and family queries. Do not add a TV-owned Genre hierarchy or hardcoded ID mapping.
- Genre/Mode card inclusion, administrator priority, global baseline, Locale tie-breaker, combined Favorites + History personalization, the maximum 3 visible cards per top-level Genre branch and the 10% ordering hysteresis follow [Web App Policy — Genre Discovery and Search Ranking](webapp_policy.md#genre-discovery-and-search-ranking), with shared Android ranking owned by Core. The Genre branch cap includes pinned cards; Mode remains flat. Preserve the current TV card layout, 10-card limit per section, D-pad behavior, focus handling and scrolling. A selected Genre searches its recursive descendants in one result flow; do not introduce family or subgenre navigation UI.


## Android TV — Shared Genre discovery ranking

- The canonical reason and priority for Genre/Mode Discover cards, including global popularity, Locale tie-breaking, administrator pinning and combined Favorites + History personalization, are defined in [Web App Policy — Genre Discovery and Search Ranking](webapp_policy.md#genre-discovery-and-search-ranking).
- TV uses the shared Core ranking output; it must not calculate a TV-specific recommendation score or maintain a TV-only Genre list.
- Search loads both ordered sections through `TaxonomyRepository.discovery()`; authenticated affinity and global popularity are resolved in Core/Backend. Signed-out local profile ranking follows the Android Global Policy and must not be replaced by TV-specific logic. A favorited Playlist contributes once using the union of Genre/Mode tags from its supported media items available in Room; unavailable cached playlist contents contribute no signal and must never be uploaded as guest profile data.
- The account affinity request/response must follow [Web App Policy — Authenticated discovery-affinity API contract](webapp_policy.md#authenticated-discovery-affinity-api-contract), through the shared Core `UacRequest` / `UacResponse`; TV must not define a separate endpoint, payload, score format or DTO. Authentication/session isolation and failure fallback follow Android Global Policy section 37.4.
- Keep the existing 10-card limit per section, TV-owned rectangular cards, D-pad focus and scroll behavior. No family/subgenre browser is added. Selecting a Genre includes all recursive descendants in the same Search results flow.


## Android TV — Canonical API content-type IDs

- Follow the canonical numeric content-type contract in `docs/ANDROID_GLOBAL_POLICY.md`. TV uses the shared Core `ContentType.value` IDs exactly as defined by `h_api.php` and the database; it must not define a TV-specific mapping or rely on enum ordinals.
- Room Favorite and History rows use those same server IDs. The approved 40→41 migration deletes only legacy Favorite and History rows rather than remapping values whose old meaning may be incompatible; authenticated account data is then pulled again from the API. Future mapping changes require a reviewed, explicit migration that preserves compatible data or documents a narrowly scoped rebuild and recovery path.


## Android TV Home Channel — Promoted and Latest Content

### Product behavior

The Android TV Home Channel is the app-published Preview Programs row shown on the Android TV / Google TV system Home screen. It is not an Android notification.

The published program order is composed of two consecutive groups:

1. **Promoted** — publish eligible entries from the Promoted feed first, preserving the exact order returned by that feed. Never sort or otherwise reorder this group by release date, title, content type, or popularity.
2. **Latest music content** — after all Promoted entries, publish the latest Music Videos and Songs together in one date-sorted group:
   - Include Music Videos from the latest Music Videos source.
   - Include Songs from the latest Songs source.
   - Sort the combined group by release date, newest first, rather than sorting each content type into a separate subsection.
   - Items with a missing release date follow items with a valid date. Preserve a deterministic source order when release dates are equal.

Additional rules:

- Do not publish ordinary Videos in this Home Channel list. A Video-shaped Promoted feed item is eligible only when the feed explicitly identifies it as a Music Video; ordinary Video entries are excluded.
- Podcast or Album entries are not part of the latest-content group. They may appear only if they are explicitly supplied as eligible Promoted entries by the Promoted feed.
- An item already present in Promoted must not appear a second time in the latest-content group. Deduplicate by the canonical content type and item ID; do not collapse distinct content types that happen to share a numeric ID.
- Keep the Promoted group ahead of every latest item even when a latest item's release date is newer than any Promoted item.
- If both groups are empty, retain the existing fallback program that opens the Hamrahang app.
- Preserve the existing Preview Program presentation, poster aspect ratios, item intents, channel identity, and D-pad/remote activation behavior. This policy changes feed composition and ordering, not the Home Channel interaction model.

### Implementation ownership

- Feed composition and final program ordering: `android/app-tv/src/main/java/ir/hamrahang/tv/channel/HomeChannelPublisher.kt`.
- Shared Promoted feed retrieval: Core `HomeFeedRepository.getPromotedFeed()`.
- Latest Music Video retrieval: `MusicVideoRepository.getLatestMusicVideos()`.
- Latest Song retrieval: `SongRepository.getLatestSongs()`.
- Program selection/launch routing: `HomeChannelActivity.kt` and `HomeChannel.kt`.
- Channel publication remains owned by `HomeChannelPublisher`; do not create a second channel publisher or move TV-provider presentation code into Core.

### Acceptance criteria

1. Every eligible Promoted entry appears before every latest Song or Music Video.
2. Promoted entries retain the exact order returned by the Promoted feed; release dates do not reorder them.
3. Latest Songs and Music Videos are merged into one group and sorted newest-first by release date.
4. Ordinary Videos never appear in the channel, including when returned by a general Video source.
5. A Music Video explicitly identified in the Promoted feed remains eligible; a regular Video does not.
6. Promoted items are not duplicated in the latest group.
7. Podcast and Album do not enter the latest group; they appear only when explicitly supplied as eligible Promoted entries.
8. An empty feed still produces the existing app-opening fallback program.

