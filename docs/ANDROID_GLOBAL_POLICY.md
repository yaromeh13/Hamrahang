# Hamrahang Android Mobile — Global Behavior & Development Policy

This document is the evolving, canonical policy for the Hamrahang Android mobile application.

It records the mobile app's verified architecture, technical constraints, API dependencies, and user-approved behavior. New product rules should be added as separate sections so future changes can follow established decisions instead of relying on assumptions or chat history.

## Document rules

- This policy governs the Android mobile application in `android/app-mobile/`. It does not define Android TV UI behavior.
- Treat explicitly approved product behavior in this document as normative.
- Keep implementation notes separate from desired behavior. An implementation audit describes what the source currently does; it does not automatically define what the product should do.
- Before changing behavior, reopen the current source files listed in the relevant section. Do not rely only on old snippets, previous commits, or conversation summaries.
- Keep the app mobile-first: touch interaction, scrolling, and phone/tablet layouts. Do not introduce Android TV D-pad, Leanback, or remote-control behavior into the mobile module.
- Respect the module boundaries described below. Mobile-specific screens and presentation code belong in `:app-mobile`; shared data and playback infrastructure belongs in `:core` where appropriate.
- Use the existing Hamrahang API contract. Do not invent endpoints, request parameters, response fields, or alternate API hosts.
- Prefer small, architecture-aligned changes. Preserve user data, navigation state, scroll position, current playback, queue, and active screen state unless the requested behavior explicitly requires otherwise.
- Do not change Gradle, Android Gradle Plugin, Kotlin, JDK, SDK levels, or dependency versions without explicit approval.
- Never commit API keys, access tokens, passwords, signing credentials, or other secrets to the repository. Server-side configuration and secrets must remain outside Android source and public documentation.

## Policy selection and precedence

- For work limited to the Android mobile application (`android/app-mobile/`), use this document: `docs/ANDROID_GLOBAL_POLICY.md`. Android TV-specific UI, D-pad, Leanback, remote-control, and TV presentation rules do not apply to mobile-only work.
- For work limited to the Android TV application (`android/app-tv/`), use `docs/ANDROID_TV_GLOBAL_POLICY.md`. Mobile-only touch UI and navigation rules do not apply to TV-only work.
- For any change to `:core`, read `docs/ANDROID_CORE_POLICY.md` first. The Core policy is the canonical reference for shared architecture, database/schema ownership, API/data synchronization, and shared playback/data contracts.
- If a Core change affects an app, also read and reconcile that app's policy: this document for `:app-mobile`, and `docs/ANDROID_TV_GLOBAL_POLICY.md` for `:app-tv`. For shared behavior that can affect both apps, read all three Android policies before editing.
- Preserve each consuming app's requirements; build both `:app-mobile` and `:app-tv` when shared Core code changes.
- When a task spans modules, each policy governs its own app-specific behavior; neither document overrides or silently extends the other application's UI rules.
- These policies are complementary, not interchangeable. If the task's module ownership is unclear, inspect the Gradle module and source ownership before deciding which policy applies.

## 1. Application identity and dependencies

### 1.1 Android project location

The Android project root is:

```text
android/
```

Open this directory in Android Studio.

### 1.2 Mobile application module

The Android mobile application is located at:

```text
android/app-mobile/
```

Current application identity:

| Property | Current value |
|---|---|
| Gradle module | `:app-mobile` |
| Namespace | `ir.hamrahang.app` |
| Application ID | `app.hamrahang.ir` |
| Minimum SDK | 23 |
| Compile SDK | 36 |
| Target SDK | 36 |
| Java source/target | 17 |
| Kotlin JVM target | 17 |
| View binding | Enabled |

### 1.3 Required project dependencies

The mobile module depends directly on the shared project module:

```kotlin
implementation(project(":core"))
```

The dependency direction is:

```text
:app-mobile  ──────>  :core
:app-tv      ──────>  :core
```

The mobile app must not copy shared repositories, database infrastructure, API clients, or playback ownership into its own module when those responsibilities already belong to `:core`.

### 1.4 Backend/API dependency

The mobile app depends on the Hamrahang backend API hosted at:

```text
https://hamrahang.ir
```

The server-side API implementation is maintained in the repository's root-level `h_api.php`. The web entry point `ha.php` includes that implementation. Android does not execute or bundle this PHP file; it communicates with the deployed backend through HTTP requests using the API routes and request contract implemented by the server.

The Android API client currently uses the base URL `https://hamrahang.ir/` in:

- `android/core/src/main/java/ir/hamrahang/tv/network/ApiClient.kt`
- `android/core/src/main/java/ir/hamrahang/tv/network/ApiService.kt`

**API contract rule:** before adding or changing an API call, inspect the corresponding behavior in `h_api.php` and, where relevant, the web caller in `ha.php` or `index.html`. Reuse the existing contract. Do not assume that a route or parameter exists just because it would be convenient for Android.

All Android API requests must use the main API host `https://hamrahang.ir`. Do not add another API host or automatic fallback domain without explicit approval. Image and media CDN URLs are a separate concern; preserve their existing verified behavior.

## Project structure and module rules

The Android project root is `android/`. Open this directory in Android Studio. It contains three Gradle modules that share one toolchain.

| Module | Application ID / namespace | Contents |
|---|---|---|
| `:core` (`android/core/`) | namespace `ir.hamrahang.core` (library) | Shared data models, repositories, Room database, account session, network, ExoPlayer ownership, playback queue, source selection, lyrics parsing and sync, settings and image URL resolution. |
| `:app-tv` (`android/app-tv/`) | `ir.hamrahang.tv` | Android TV screens, adapters, Leanback, D-pad/remote navigation, Hero, fullscreen TV player UI and Home Channel. Its UI rules are defined only in `docs/ANDROID_TV_GLOBAL_POLICY.md`. |
| `:app-mobile` (`android/app-mobile/`) | namespace `ir.hamrahang.app`; application ID `ir.hamrahang.app` | The phone application: bottom navigation (portrait: Home, Live, Search, Files, Settings; the landscape bar also provides Library and Files), Home feed with "See all", Live, Library and device-files screens, a mini player and full player, video screens and fa/en language selection. Search is an input with local history; its results open in the shared See All screen (section 34). |

This document governs `:app-mobile` and the shared behavior of `:core` as used by the mobile application. It does not define Android TV UI behavior.

### Module rules

- `:core` must not depend on `:app-mobile` or `:app-tv`, or on their screens, widgets, Android Views, image-loading adapters, or app-owned resources. The applications depend on `:core`; shared Android library resources may be owned by Core and consumed by both apps.
- `:core` owns shared artwork URL resolution, the semantic content-to-placeholder contract (`MediaPlaceholderKey` and `ContentType.toMediaPlaceholderKey()`), and the actual shared media icon/placeholder drawable assets. Each consuming app owns its UI renderer: mapping the shared semantic key to a Core drawable, image loading, tint, crop, size, and placement. Shared code must not depend on either app's Views or rendering classes.
- Shared repositories return domain/data models, never app-specific presentation models. Shared home-feed content groups belong in `:core`; TV row/adapter models belong in `:app-tv`, and mobile maps the shared feed to its own presentation model in `:app-mobile`.
- Leanback, Hero, and D-pad/remote navigation stay in `:app-tv`. The mobile application is touch-first and must not use TV navigation components.
- A change in `:core` affects both applications. Build both, and preserve existing TV behavior.
- `:core` reaches application UI only through application-provided hooks and interfaces. Do not add direct dependencies from shared code to mobile Activities, Fragments, Views, or resources.
- Kotlin packages in `:core` keep their existing `ir.hamrahang.tv.*` names even though the module is shared. Do not rename packages as part of unrelated mobile work.
- Kotlin cannot smart-cast a public property declared in another module. Copy it to a local `val` or use safe calls.

### Shared dialog appearance

- Core is the single source of truth for shared dialog presentation resources: colors in `android/core/src/main/res/values/colors.xml`, dimensions in `values/dimens.xml`, text styles in `values/styles.xml`, and the common dialog background drawable in `drawable/bg_dialog.xml`.
- Shared dialog wording belongs in Core's English and Persian `strings.xml` files when the same concept is used by both apps. Keep TV-only wording (such as remote pairing and lyrics-specific controls) in `:app-tv`, and mobile-only wording in `:app-mobile`.
- Mobile renders the shared resources through `AppDialogStyle`; TV renders them through `TvDialogStyle`. Keep touch presentation in Mobile and D-pad focusability, visible focus feedback, and initial button focus in TV.
- Dialog content, actions, cancellation behavior, and lifecycle remain owned by the screen or feature that creates the dialog. Core resources must not introduce dependencies on either app's Views, Activities, Fragments, or interaction model.
- Standard dialogs must consume Core resources rather than duplicating shared colors, dimensions, text styles, or background definitions in app modules.

### Build

For a mobile-only change, build the mobile application from `android/` (Windows):

```powershell
.\gradlew :app-mobile:assembleDebug
```

If the change modifies `:core` or another shared component, follow the cross-module rule above and build both applications.

## 3. Technical baseline and version catalog

The following versions are the current repository baseline. The version catalog is authoritative; update this table whenever the catalog is deliberately changed.

| Component | Current version / setting |
|---|---|
| Gradle wrapper | 8.11.1 |
| Android Gradle Plugin | 8.9.1 |
| Kotlin | 2.2.10 |
| KSP | 2.2.10-2.0.2 |
| JDK | 17 |
| Mobile compile SDK | 36 |
| Mobile min SDK | 23 |
| Mobile target SDK | 36 |
| Core compile SDK | 34 |
| Core min SDK | 21 |
| Media3 mobile artifacts | 1.11.1 |
| Retrofit | 2.11.0 |
| OkHttp | 4.12.0 |
| Room | 2.7.2 |
| Glide | 4.16.0 |
| Material Components | 1.13.0 |
| AndroidX Fragment | 1.8.8 |
| AndroidX Lifecycle | 2.8.7 |
| RecyclerView | 1.3.2 |

Version sources:

- `android/gradle/wrapper/gradle-wrapper.properties`
- `android/gradle/libs.versions.toml`
- `android/app-mobile/build.gradle.kts`
- `android/core/build.gradle.kts`

### Toolchain rules

- Keep Java and Kotlin JVM targets at 17 unless explicitly approved.
- Keep all mobile Media3 artifacts on the same version. Do not mix the mobile Media3 version with the separate version used by the TV/core playback stack.
- Add dependencies through the version catalog where that is the established project convention.
- Before adding a dependency, check its minSdk, compileSdk, Kotlin, AGP, and transitive dependency requirements against the current project baseline.
- Do not raise minSdk or SDK levels merely to satisfy a newly added library without explicit approval.

## 4. Application architecture

### 4.1 Application initialization

The mobile Application class is:

`android/app-mobile/src/main/java/ir/hamrahang/app/App.kt`

It currently initializes shared database access, network monitoring, settings, player notifications, and playback management.

Keep process-wide initialization in the Application or the existing owning component. Do not initialize duplicate database, network, or playback singletons from individual Fragments or Activities.

### 4.2 Main activity and navigation

The main mobile activity is:

`android/app-mobile/src/main/java/ir/hamrahang/app/MainActivity.kt`

It owns the main mobile navigation and activity-level UI coordination, including the bottom navigation, orientation-dependent navigation presentation, fragment container, and mini-player integration.

Rules:

- Keep screen-specific content inside its screen/Fragment.
- Keep activity-wide navigation and shared chrome in the existing activity/navigation layer.
- Preserve back-stack behavior when changing tabs, opening detail screens, or handling orientation changes.
- Do not recreate the whole activity or replace the current screen to perform a small data refresh.
- Preserve current navigation state and scroll position when a change does not require resetting them.

### 4.2.1 Website App Links

- The mobile `MainActivity` receives verified HTTPS links for `/song/{numeric-id}` and `/album/{numeric-id}` on `hamrahang.ir`.
- Core's `HamrahangAppLinkParser` is the shared source of truth for validating and interpreting these routes. The Activity performs only app-specific native navigation.
- The website's `adu` metadata value is a Song or Album page route, not a direct audio-file URL. Open the corresponding native detail screen; do not send the page URL directly to ExoPlayer.
- Keep the filters limited to the supported Song and Album routes. The website association and signing-certificate requirements are documented in `docs/ANDROID_APP_LINKS.md`.

### 4.3 Shared data and persistence

Room, shared repositories, API models, and domain-level data are owned by `:core`.

- Reuse existing repositories and DAOs before adding new data-access paths.
- Keep API DTOs, database entities, and domain models distinct where the existing architecture separates them.
- Keep mobile-only display formatting and presentation mapping in `:app-mobile`.
- Do not put Android View or Fragment references into shared repositories.

## 5. API and network policy

### 5.1 API ownership and contract

- The production API host is `https://hamrahang.ir`.
- The backend implementation is root-level `h_api.php`; `ha.php` includes it.
- Android's Retrofit interface is `ApiService.kt`; its client and base URL are in `ApiClient.kt`.
- Search uses the root endpoint with the explicit contract `?_qjs=ep&p=search&q1=<query>&t=<type>&page=<number>`; do not use the legacy `/search/{query}` path.
- Valid search types are `all`, `artist`, `album`, `song`, `podcast`, `video`, `musicvideo`, `live`, and `playlist`. The initial `all` request returns page 1 for each category; a category continuation requests its own type and page.
- The canonical Android contract is `android/core/src/main/java/ir/hamrahang/tv/data/search/SearchApiContract.kt`: valid types, root endpoint/query names, 20 visible cards per page and one look-ahead database row used only for `has_more`. The PHP implementation reads `LIMIT 21` but returns only the first 20 cards; `search.pagination.<type>` reports `page`, `per_page=20` and `has_more`. Each type has its own response array and independent cursor. Podcast shares the Song host table and Music Video shares the Video host table, but their API arrays, Android DTOs and UI categories remain separate.
- Existing routes include content, artist, album, song, video, live, playlist, owner, favorite, and account-related operations. Verify each route's HTTP method, query parameters, request body, authentication requirements, and response shape against the current server implementation before use.
- Preserve existing query conventions such as `_qjs` where the current endpoint requires them.
- Do not create a parallel API implementation in the mobile module.
- Do not silently change server response expectations or database-backed field meanings.

### 5.2 Network connectivity versus API availability

The shared `NetworkMonitor` reports device network connectivity. A connected Wi-Fi/mobile network does not prove that the Hamrahang API is reachable.

The shared `NetworkEvents` distinguishes device-network events from API-availability events. Preserve that distinction:

- Network available is not the same as API available.
- API availability must be based on a real HTTP response from the main API host.
- A failed individual request must be handled in the context of that request; do not automatically treat every request failure as proof that the entire device is offline.

### 5.3 Offline and recovery behavior

The shared data layer may provide locally stored data when remote requests fail. Mobile screens should use the existing repository behavior rather than adding independent network fallbacks.

General requirements:

- Do not clear Room data because a request failed.
- Do not block the entire app because the API is temporarily unavailable.
- Keep locally available content usable where the relevant repository supports it.
- Do not reload the application or force navigation after connectivity returns.
- Refresh only the data needed by the current screen, using existing repository and UI state mechanisms.
- Do not interrupt playback for metadata refresh, network status changes, or image-cache completion.
- Avoid adding periodic health-check loops or duplicate requests without a verified product requirement.

The exact mobile startup, offline-entry, and recovery UX should be documented as a dedicated scenario after it is reviewed and approved. Do not assume that every Android TV startup-screen rule automatically applies to mobile.

## 6. Mobile UI and interaction principles

- The mobile application is touch-first. Use normal touch targets, taps, scrolling, and mobile navigation.
- Do not introduce Leanback widgets, TV focus navigation, remote-key handling, or D-pad-only interaction into this module.
- Keep touch feedback consistent with the existing Material theme and selectable/ripple backgrounds.
- Keep clickable rows and controls accessible, with meaningful content descriptions for icon-only actions.
- Avoid making non-interactive text or decorative images focusable/clickable.
- Preserve existing RTL/LTR behavior. Use start/end-aware layout attributes and margins instead of hard-coded left/right assumptions where possible.
- Do not make global theme, typography, spacing, or color changes to solve a problem that belongs to one screen or component.
- Prefer local layout or component changes over broad styling changes.
- In a horizontal row of equally weighted Settings action buttons, apply spacing margins only between adjacent buttons; the final button must not have a trailing margin that makes its outer edge farther from the screen edge than other Settings rows.
- Keep phone layouts responsive to portrait and landscape sizes. Do not assume that every mobile screen has a fixed width or height.
- When handling configuration changes, preserve the current screen, playback, and meaningful scroll/navigation state.

## 7. Playback policy

### 7.1 Ownership

Mobile background playback is provided by:

`android/app-mobile/src/main/java/ir/hamrahang/app/playback/MobilePlaybackService.kt`

The service is a Media3 `MediaSessionService`. It obtains the shared player from `PlayerManager` and exposes it through a `MediaSession`.

The shared `PlaybackManager` remains the owner of playback queue behavior, including queue navigation, repeat, and shuffle. Do not create a second independent queue or competing player owner in a screen.

### 7.2 Playback continuity

- Playback must continue when the user navigates between mobile screens.
- Closing or replacing a Fragment must not release the shared player.
- Keep player ownership in the existing service/player architecture.
- Do not prepare, stop, clear, or replace the current media item for unrelated UI refreshes.
- Preserve current item, playback position, play/pause state, queue, queue index, repeat/shuffle state, and selected source unless the user's action explicitly changes them.
- Connect UI controls to the existing MediaController/player state rather than maintaining a conflicting UI-only playback state.
- Release the MediaSession and player only through their existing lifecycle owner.

### 7.3 Mini-player and full player

The mini-player is part of the activity-level mobile chrome. The full player is a separate screen/presentation layer.

- Keep mini-player state synchronized with the shared player.
- Opening or closing the full player must not create a second playback engine.
- Preserve the active item and playback position while switching between mini-player and full-player presentation.
- A UI visibility change must not be treated as a playback command.


### 7.4 Playback preferences and initial source selection

- Playback behavior must follow the user's currently saved choices in the mobile Settings screen. Do not silently substitute hard-coded defaults when a saved preference exists.
- Before preparing a new item for playback, resolve the applicable player/playback mode and initial media source from the current Settings preferences and the sources actually provided for that item.
- The initial source must be selected only from the selected item's available, usable sources. Never fabricate a source URL, infer that every item has the same source set, or reuse a source belonging to the previously playing item.
- Apply the user's configured source-selection preference consistently to the playback entry points that support that media type, including Home cards, See All cards, detail-page Play, Live playback, and queue-driven starts. A screen must not implement a competing source-selection rule.
- Keep source selection distinct from the Auto Play preference: Auto Play decides whether a card tap starts playback; source preferences decide how a playback request is resolved once playback is actually requested.
- A detail-page visit while Auto Play is disabled is browsing, not a playback request. It must not resolve/prepare a playback source, create a playback session, or change the current item's selected source.
- If the configured source preference cannot be satisfied by the selected item's available sources, use only an explicitly defined existing fallback policy. Do not silently choose an unrelated source or alter the current playback. Report unavailable choices clearly where the UI exposes source selection.

### 7.5 Manual source and quality changes

- The user may change playback quality/source from the choices available for the current media item. The options shown must come from that item's actual source list and metadata; do not show unsupported quality levels or invent source variants.
- A manual choice applies to the currently selected/playing item only. Do not change the source of a different item merely because it was playing before the current detail page was opened.
- Changing quality/source is a playback reconfiguration of the same media item, not a request to navigate to another item. Preserve the current media identity, queue and queue index, repeat/shuffle settings, and the user's play/pause intent.
- Where the selected source supports it, preserve the current playback position across the source switch. Do not restart from the beginning unless the source/stream makes position restoration impossible; handle that limitation without changing the queue or selected content.
- If a requested source is unavailable or fails to load, keep the current item and provide a recoverable error/fallback according to the existing source policy. Never clear the queue or stop unrelated playback as a side effect of browsing source options.
- The selected source/quality shown in the UI must reflect the source actually active in the player, not merely the last option tapped. Keep the displayed selection synchronized with player state and source-switch success/failure.

### 7.6 Auto Play: shared card-tap contract

- Audio auto-play and Video auto-play are independent mobile Settings preferences. Their defaults, persistence, reset behavior, and content scope are specified in sections 21–23. Do not couple the two switches.
- Apply the relevant preference when a user taps a playable card. The same content type must have consistent behavior across Home, See All, favorites, and the corresponding Live entry points.
- With Auto Play enabled, a card tap is an explicit playback request: start the selected item through the existing playback owner/session and the appropriate content queue, using the configured initial source. Open the appropriate playback presentation for that media type.
- With Auto Play disabled, a card tap is navigation/browsing only: open the correct detail page for the selected content type, show its artwork/poster and metadata, and leave the currently playing item completely undisturbed.
- In the disabled state, do not call playback-start helpers with an `autoPlay = false` argument as a substitute for browsing. Do not create or replace a PlaybackSession, prepare a media item, mutate the queue/index, select or prepare a source for the newly viewed item, attach a detail PlayerView/MediaSession output, or change the existing player's play/pause state, position, source, or output attachment.
- The no-side-effects rule applies whether the current item is audio or video and whether the newly opened card is audio or video. For example, while item A is playing, tapping item B with its applicable Auto Play disabled must leave A playing exactly as before while B's detail page is displayed.
- The detail page's explicit Play action is the boundary between browsing and playback. Only then may the app start/replace the current item with the selected detail item, create/update the normal session and queue, apply the configured initial source, and connect the appropriate player output.
- For video, keep the selected poster visible until the selected item is confirmed as current and its video frame is ready. Do not expose a stale frame from the previously playing video. For audio, do not restart or replace the current audio until explicit Play.
- A detail page must always be bound to the content selected by the user, not inferred from the current player item. Settings, source/quality selection, Play/Pause, and Fullscreen actions must target that selected detail item only after it has become the active playback item.
- Non-playback UI operations (opening/closing details, loading metadata/artwork, refreshing a screen, returning from another screen, or showing source choices) must not issue playback commands.

### 7.7 Auto Play: enabled/disabled scenarios by media type

| Selected card type | Auto Play enabled | Auto Play disabled |
|---|---|---|
| Song / Podcast | Start the selected item immediately through the existing audio playback path and applicable section queue. | Open its single-item detail page; keep any current audio or video playing unchanged. Detail Play starts the selected item. |
| Live audio / radio | Start the selected station through the existing Live audio path and sibling-station queue. | Open the audio channel detail page; do not start or replace playback. Detail Play starts the selected station. |
| Video / Music Video | Start the selected video through the existing video playback path and open the defined video playback presentation. | Open inline video detail with its poster only; do not prepare or attach the new video. Detail Play starts it, then connects the video output after it is confirmed current. |
| Live video | Start the selected channel through the Live video path and its sibling-channel queue, using the video presentation. | Open the Live video detail/poster only; preserve any current audio/video playback. Detail Play starts the selected channel. |

- When Auto Play is enabled, tapping a card is the user's explicit instruction to replace the current item; the existing playback owner remains authoritative and must perform the replacement. Do not create a second player or parallel queue.
- When Auto Play is disabled, opening a detail page must not pause an existing item, even if the existing item has the same content type as the newly selected card. If the selected item is already the active item, browsing it still must not toggle playback or alter its position.
- After explicit Play, use the normal playback path for the selected type and the queue rules defined for that type. Do not accidentally inherit the previous item's queue or Live/audio/video mode.
- Returning from fullscreen or recreating a detail view must preserve the active item and playback state. A presentation/lifecycle transition alone is not a new card tap or Play command.

### 7.8 Playback policy source map

The detailed mobile preference and screen rules are maintained in:
- Section 21: Song/Podcast detail and Audio auto-play.
- Section 22: Live audio auto-play and channel detail.
- Section 23: Video auto-play and inline video playback.
- Section 24: More-menu content navigation.

When implementation details in a source file appear to conflict with these approved behavior rules, treat the policy as the intended product behavior and inspect/update the implementation deliberately. Do not weaken the no-side-effects browsing contract to accommodate an implementation shortcut.

## 8. Images and media artwork

The following artwork-selection contract is shared by every Hamrahang client. Artwork-field selection is based on the **rendered image area's aspect ratio**, not the media/content type. The fallback icon is a separate decision: it is selected from the item's actual content type, and Live items are classified by their actual audio/video media type. The mobile app may use different Fragments, adapters, or image-loading helpers, but those implementation details must not change either rule.

| Image area | Artwork priority |
|---|---|
| Square (`1:1`) | `meta.tmb` → the item's own preview/placeholder icon |
| Round | Same as square: `meta.tmb` → the item's own preview/placeholder icon |
| Landscape (`16:9`) | `meta.tmv` → `meta.tmb` → other available artwork fields → the item's own preview/placeholder icon |
| Portrait (`9:16`) | `meta.cvr` → `meta.tmv` → `meta.tmp` → other available artwork fields → the item's own preview/placeholder icon |

Rules:
- The requested image-area ratio determines artwork-field priority, even when the content type is usually displayed in another shape. For example, a Song in a landscape card follows the landscape order.
- Every Home/See All/Live content section must explicitly select the `CardStyle` that defines the intended card presentation (for example, `WIDE`, `SQUARE`, or `CIRCLE`). The section's selected style is the source of truth for the card image area's actual dimensions and aspect ratio; do not infer the image ratio from the media type, section title, artwork file, or the item's usual/default presentation.
- The shared card renderer must use that selected `CardStyle` consistently for the image area's dimensions, aspect ratio, artwork-field priority, image crop/scale behavior, and fallback presentation. Artwork selection and rendering must follow the actual image box displayed by the card, not merely the content type or the section that contains it.
- Example: the **Last Music Videos** section uses `CardStyle.WIDE` (16:9). Its cards must therefore use the landscape artwork priority (`meta.tmv` → `meta.tmb` → other available artwork fields → the item's own content-specific fallback icon) and render/crop the selected image for that 16:9 image area, even if the same Music Video appears as a square card in another section. A square-card section must instead follow the square priority and square image presentation for that same item.
- The same content item may appear in sections with different card styles. Each occurrence must independently follow its own section's selected `CardStyle`; do not cache or reuse an artwork choice/crop that was selected for a different card ratio when that would violate the current card's ratio rules.
- A section must not implement a private image-selection, crop, or placeholder rule that conflicts with the shared card pipeline. If a genuinely different card presentation is required, document it as an explicit card variant and define its image-ratio contract rather than silently bypassing `CardStyle`.
- Try each field in order and use the first usable image. If no usable image exists, show the fallback icon for the item's actual content type; never borrow unrelated artist artwork.
- The fallback icon is never derived from the aspect ratio. For Live items, read the item's actual `media_type` (or equivalent domain classification). Live Video always uses the TV icon (`ic_tv` in mobile); Live Audio, including a missing/unrecognized media type treated as audio, always uses the Radio icon (`ic_radio` in mobile). This remains true in square, round, landscape, and portrait image areas.
- For other content types, use the shared Core icon resources: Song `ic_song`, Podcast `ic_podcast`, Music Video `ic_music_video`, Video `ic_video`, Album `ic_album`, Playlist `ic_playlist`, and Artist `ic_artist`. Live Audio uses `ic_radio`; Live Video uses `ic_tv`. The app-specific renderer maps the shared semantic key to these Core resources; do not create a second set of mobile-only or TV-only copies.
- Track-line rows, where present, use a square image area with their explicit order: `meta.tmb` → `meta.tmv` → `meta.cvr` → the item's own preview/placeholder icon. The track-line rule changes only artwork-field priority, not the content-type-specific fallback icon.
- This is a shared selection and rendering contract for ordinary content cards in the Android mobile app. The standard card UI must use the shared `item_card.xml` layout through `CardAdapter`; screens should provide the card data, `HomeSection`/style configuration, and their own click callback rather than creating a parallel card layout or duplicating image/title/subtitle rendering.
- Keep the shared card's visual rules centralized in `item_card.xml` and `CardAdapter`: image-area dimensions come from the selected `CardStyle` and its aspect ratio; image loading, crop/rounding transformations, title and subtitle placement, and optional trailing type icon are handled by the shared renderer. Do not locally override these rules for an individual screen unless a documented card variant genuinely requires a different presentation.
- The mobile card renderer (`CardPlaceholders`) maps the shared `MediaPlaceholderKey` to the shared Core `bg_placeholder_*` resources. It must preserve the Live Audio/Live Video distinction. When a card presentation displays the small preview/type glyph (currently the Promoted presentation), reuse the icon layer from that same `bg_placeholder_*` LayerDrawable; do not introduce a second content-type mapping for it. Keep the glyph hidden in card presentations that do not request it, including Live rows.
- The shared renderer owns card presentation only. The screen/feature that creates the section continues to own navigation, click handling, Auto Play decisions, playback/session behavior, and queue selection. Reusing `CardAdapter` must not move or alter those feature-level policies.
- Apply this shared-card rule to Home, See All, and Live station cards, and to other ordinary content-card collections as they are migrated. It does not force detail pages, owner/header rows, player surfaces, or the separately specified Track-line presentation to use `item_card.xml`; those remain distinct UI roles unless explicitly migrated.
- Shared image URL resolution, semantic content-to-placeholder mapping, and the common icon/placeholder drawable files belong in `:core`. `CardPlaceholders` in `:app-mobile` remains the mobile-specific renderer and chooses how those shared resources are loaded, tinted, cropped, and displayed. Keep URL construction centralized and do not duplicate it in individual screens.
- The adaptive See All list (section 33) is a documented card variant, not a Track-line row: its frame is square, round, or 16:9, and it uses the card's artwork already selected by the section's `CardStyle`. Current limitation: Song and Podcast rows are always square, so in a section whose style is `WIDE` the wide-priority artwork is cropped to a square.
- Keep image loading asynchronous and lifecycle-aware through the existing image-loading library.
- A missing or failed image must not change content identity or block metadata, navigation, or playback.
- Do not change the image/media CDN host or URL format without verifying the existing contract and obtaining approval.

Player artwork, Hero/background artwork, owner/source logos, and other non-card image roles retain their own explicitly documented rules; do not apply the card-ratio table to them automatically.

### 8.1 Shared media icon and placeholder system

The media icon artwork and the semantic content classification are shared by Android Mobile and Android TV. This is a shared asset/contract layer, not a shared View renderer.

**Single source of truth**

- Drawable assets live in android/core/src/main/res/drawable/; applications must reference them through ir.hamrahang.core.R.drawable.
- Standalone content/type icons use the ic_* family: ic_song, ic_podcast, ic_music_video, ic_video, ic_album, ic_artist, ic_playlist, ic_radio, and ic_tv.
- Full artwork fallback surfaces use the bg_placeholder_* family: bg_placeholder_song, bg_placeholder_podcast, bg_placeholder_music_video, bg_placeholder_video, bg_placeholder_album, bg_placeholder_artist, bg_placeholder_playlist, bg_placeholder_live_radio, and bg_placeholder_live_tv.
- The shared semantic contract is MediaPlaceholderKey plus ContentType.toMediaPlaceholderKey() in android/core/src/main/java/ir/hamrahang/tv/data/local/MediaPlaceholderKey.kt. It defines the content identity once, including separate LIVE_AUDIO and LIVE_VIDEO keys.
- Resource names do not use a shared_ prefix. Do not restore that prefix, add app-local duplicate drawable copies, or create aliases to imitate a second source of truth.

**Renderer ownership**

- :core owns the semantic key and drawable assets; it does not own Android Views, Glide requests, card layouts, tinting, sizing, or placement.
- :app-mobile maps the key to Core drawables through CardPlaceholders and owns the mobile card/list rendering details.
- :app-tv maps the same key to Core drawables through TvMediaPlaceholders for artwork placeholders. A TV surface that also displays a small content-type badge uses the corresponding Core ic_* drawable separately from its full bg_placeholder_* artwork fallback.
- The two app renderers may differ in crop, shape, tint, dimensions, transitions, focus behavior, and layout. Do not force visual or implementation parity merely because they share assets and semantic keys.
- Any new content type or change to Live classification must first update the shared key contract, then update both app renderers and their uses. Do not independently infer Live Video from the generic LIVE type; use its actual media type.
- Use bg_placeholder_* for a missing/broken artwork surface and ic_* for a standalone icon/badge. Do not interchange the two resource roles.
- Missing, blank, or failed artwork must use the matching content placeholder without changing the item's content identity or playback type.

**Current source map**

| Responsibility | Source |
|---|---|
| Shared content-to-placeholder key | android/core/src/main/java/ir/hamrahang/tv/data/local/MediaPlaceholderKey.kt |
| Shared icon and placeholder assets | android/core/src/main/res/drawable/ic_*.xml and bg_placeholder_*.xml |
| Mobile card/list resource renderer | android/app-mobile/src/main/java/ir/hamrahang/app/ui/home/CardPlaceholders.kt |
| TV artwork-placeholder renderer | android/app-tv/src/main/java/ir/hamrahang/tv/util/TvMediaPlaceholders.kt |

## 9. Localization and layout direction

The mobile app currently supports Persian and English language selection.

- Use Android string resources for user-visible text. Do not hard-code new UI strings in Kotlin when a resource is appropriate.
- Keep translations in the corresponding resource directories and preserve matching resource keys across supported languages.
- Use locale-aware formatting for dates, numbers, and other localized values.
- Use start/end layout attributes so the UI adapts correctly to RTL and LTR.
- Do not force the entire application into one layout direction to fix a local alignment issue.
- When adding a new user-visible feature, include its required translations before considering the feature complete.

## 10. Permissions, privacy, and security

- Request only permissions required by an implemented feature.
- Preserve the existing media/storage permission strategy and Android-version-specific behavior.
- Do not request broad storage access as a shortcut when a narrower platform API is available.
- Do not log passwords, authorization headers, access tokens, private account data, or other secrets.
- Do not store credentials in source code, resources, BuildConfig literals committed to Git, or this policy document.
- Keep authentication and account operations aligned with the existing shared session and API implementation.
- Do not weaken manifest component export rules or permission requirements without a clear security review.
- Remote playback (section 35) declares `ACCESS_WIFI_STATE` and `CHANGE_WIFI_MULTICAST_STATE`, runs a `mediaPlayback` foreground service while a remote target is active, and opens a LAN HTTP server for phone-local files. Keep those limited to the behavior in section 35 and do not log pairing codes, secrets, or file URLs.

## 11. Build and verification

From the Android project root `android/`, build the mobile app with:

```powershell
.\gradlew :app-mobile:assembleDebug
```

When a change affects `:core`, build both applications:

```powershell
.\gradlew :app-mobile:assembleDebug :app-tv:assembleDebug
```

Verification requirements:

- Report whether the build actually ran and whether it passed.
- Do not claim device/emulator testing unless it was performed.
- For UI changes, verify relevant portrait and landscape layouts when practical.
- For navigation changes, verify back-stack and tab behavior.
- For playback changes, verify navigation during active playback, background playback, and return to the app.
- For API changes, verify the request against the existing server contract and test success, error, and offline behavior where practical.
- A successful compile does not prove correct runtime behavior.

## 12. Mandatory development workflow

Before implementing a mobile feature or changing existing behavior:

1. Read this policy and identify the relevant product scenario.
2. Re-fetch the current source files and inspect the actual implementation.
3. For API work, inspect `h_api.php`, the relevant web caller (`ha.php` or `index.html`), and the Android `ApiService` contract before changing requests or response models.
4. For shared data or playback work, inspect the corresponding `:core` implementation before adding mobile-specific duplicates.
5. Identify whether the change belongs in `:app-mobile` or `:core`; avoid modifying `:app-tv` unless the shared behavior or an explicitly requested TV feature requires it.
6. Make the smallest architecture-aligned change that satisfies the approved requirement.
7. Preserve existing navigation, local data, playback, and user state unless the requested behavior explicitly changes them.
8. Build the affected module(s), and test the relevant behavior when the environment permits.
9. Report exact repository-relative file paths, the behavior changed, the commit (if committed), and what was or was not tested.

For substantial behavior or architecture changes that go beyond the explicit request, describe the observed behavior, proposed change, affected files, and risks before editing, then wait for approval.

## 13. Code reference index

| Area | Current source |
|---|---|
| Mobile Gradle configuration | `android/app-mobile/build.gradle.kts` |
| Shared module configuration | `android/core/build.gradle.kts` |
| Version catalog | `android/gradle/libs.versions.toml` |
| Gradle wrapper | `android/gradle/wrapper/gradle-wrapper.properties` |
| Mobile manifest | `android/app-mobile/src/main/AndroidManifest.xml` |
| Application initialization | `android/app-mobile/src/main/java/ir/hamrahang/app/App.kt` |
| Main activity/navigation | `android/app-mobile/src/main/java/ir/hamrahang/app/MainActivity.kt` |
| API client | `android/core/src/main/java/ir/hamrahang/tv/network/ApiClient.kt` |
| API interface | `android/core/src/main/java/ir/hamrahang/tv/network/ApiService.kt` |
| Network monitor | `android/core/src/main/java/ir/hamrahang/tv/network/NetworkMonitor.kt` |
| Network events | `android/core/src/main/java/ir/hamrahang/tv/network/NetworkEvents.kt` |
| Mobile playback service | `android/app-mobile/src/main/java/ir/hamrahang/app/playback/MobilePlaybackService.kt` |
| Remote playback (Cast, Hamrahang TV, local file server) | `android/app-mobile/src/main/java/ir/hamrahang/app/cast/` and `.../remote/` (section 35) |
| Server API implementation | `h_api.php` |
| Web entry point | `ha.php` |
| Web client/reference | `index.html` |

## 14. Future policy sections

Add verified, user-approved scenarios here as the mobile application evolves. Potential topics include:

- Startup flow and first-run experience.
- Detailed offline mode and runtime API recovery UX.
- Library, favorites, and account synchronization.
- Download behavior and local media management.
- Player controls, queue editing, lyrics, and audio focus.
- Video playback and orientation behavior.
- Accessibility and tablet-specific layouts.
- Error, empty, loading, and retry states.

Do not fill these sections with assumed behavior. Document each scenario after reviewing the current implementation and confirming the intended product behavior.

### 14.1 Download flow and Settings

- Downloading is a separate user flow from streaming playback. Do not expose a download-quality preference in the mobile Settings screen.
- Any download-specific choices and behavior belong to the dedicated download flow and must be implemented there, not by reusing the audio/video streaming-quality controls.

## 15. Mobile Home favorites previews and shared See All

- Each saved Library category has one canonical section ID, defined by `LibraryCategory.sectionId` in `:app-mobile`.
- `HomeData.toUi()` builds full section models for favorite songs, podcasts, music videos, videos, artists, albums, playlists, and followed live channels. It is the single mapping used by both Home and See All, including empty destinations.
- Home previews show at most 10 cards in every section, including each Library collection and every other Home feed row. Favorite records are ordered by `createdAt DESC` in the shared favorites DAO, and repository `getByIds` methods preserve the requested ID order, so a Library preview is the 10 newest items. Other rows keep their existing order and show only the first 10 cards. Apply the preview limit only in the mobile Home presentation mapping (`HomeData.toHomePreview`); do not truncate repository results or the Library tab. See All applies the source-specific pagination contract in section 36.
- See All uses the requested canonical section ID and its localized title. The API-backed Home rows Top Songs, Latest Songs, Top Music Videos, Latest Music Videos, Artists, Videos, and Latest Albums use independent 20-item API pages and the global Auto/Manual preference. Latest Podcasts remains Room-backed; playback history, favorites, playlists, and followed Live sections retain their existing local data sources and are not sent to unrelated remote endpoints. Followed live channels use the two live section IDs and the tabbed screen defined in section 16. See All also shows search results (section 34).
- See All offers both list and grid layouts; defaults, the toggle button, list rows, and the More button are defined in section 33.
- On Home, the Library shortcuts follow the Promoted section. Portrait shows 6 boxes in 2 columns (Albums and Channels are omitted); landscape shows all 8 boxes in 4 columns. Settings shows all 8 boxes in both orientations.
- Library shortcuts remain visible in both Home and Settings. They are navigation shortcuts only: clicking one passes its `LibraryCategory.sectionId` to the same `MainActivity.openSection()` path used by Home's See All action.
- `SeeAllFragment` accepts only the `section_id` argument. Do not maintain a separate category argument, category-to-data mapper, fragment constructor, or parallel Activity navigation method.
- Keep English and Persian section titles in the mobile string resources. Do not copy Android TV labels or behavior into this flow.


### 15.1. Home section order, dynamic rows, and independent card styles

- Home section order is flexible; there is no mandatory fixed sequence for its rows. The feed may reorder existing sections as the product evolves.
- Home may include additional sections driven by the user's usage and activity, such as Recently Played and Bookmarks. These are valid Home feed sections and must follow the same shared section/card presentation rules.
- Every Home section must explicitly choose its own `CardStyle` according to the content and the intended visual presentation. A section's position, title, source, or content category alone does not determine its card style.
- The same content type may appear in different Home sections with different card styles when the presentation calls for it. Examples: Recently Played Music Videos may use `WIDE` (16:9), Bookmarked Artists may use `CIRCLE`, and Bookmarked Live Audio may use `SQUARE` (1:1).
- The selected `CardStyle` is authoritative for the card image area's dimensions and aspect ratio. Artwork selection, crop/scale behavior, and fallback must follow the global artwork contract in section 8 for that style. Do not reuse artwork selection solely because another section displays the same content item.
- Adding or reordering Home sections must not change the data contract, card behavior, or style of unrelated sections. Keep section-specific data mapping and presentation decisions explicit.


### 15.2. Current Home row-to-CardStyle registry and Library counterparts

This registry documents the **current mobile implementation**. It is an implementation snapshot for developers and reviewers, not a permanent restriction on future Home design. Section 15.1 remains authoritative: new or reorganized sections may choose a different CardStyle when their intended presentation requires it.

| Content family | Current Home row(s) | Favorite / bookmarked Home row and canonical ID | Library counterpart | Current CardStyle |
|---|---|---|---|---|
| Promoted mixed content | Promoted (`home_promoted`) | None | None | `WIDE` (16:9) |
| Songs | Song feed rows, such as Top Songs, Latest Songs, and History Songs; the feed supplies each row's session ID | Favorite Songs (`home_favorite_songs`) | Songs | `SQUARE` (1:1) |
| Podcasts | Podcast feed rows, such as Latest Podcasts | Favorite Podcasts (`home_favorite_podcasts`) | Podcasts | `SQUARE` (1:1) |
| Videos | Video feed rows, including Videos and History Videos | Favorite Videos (`home_favorite_videos`) | Videos | `WIDE` (16:9) |
| Music Videos | Music-video feed rows, such as Top Music Videos, Latest Music Videos, and History Music Videos | Favorite Music Videos (`home_favorite_musicvideos`) | Music Videos | `WIDE` (16:9) |
| Artists | Artist feed rows | Favorite Artists (`home_favorite_artists`) | Artists | `CIRCLE` |
| Albums | Album feed rows, such as Latest Albums | Favorite Albums (`home_favorite_albums`) | Albums | `SQUARE` (1:1) |
| Playlists | Your Playlists (`home_playlists`) | Favorite / Bookmarked Playlists (`home_favorite_playlists`) | Playlists | `SQUARE` (1:1) |
| Live Video | Favorite Live TV (`home_favorite_live_tv`) | The followed TV/video channels are this row | Library Live screen, TV tab | `WIDE` (16:9) |
| Live Audio | Favorite Live Radio (`home_favorite_live_radio`) | The followed audio channels are this row | Library Live screen, Radio tab | `SQUARE` (1:1) |

- The Home feed rows for ordinary content are created from their corresponding typed `HomeFeedSection` models. Their current CardStyle mapping is: Songs and Podcasts → `SQUARE`; Videos and MusicVideos → `WIDE`; Artists → `CIRCLE`; Albums → `SQUARE`. Feed-provided section IDs and titles may vary; do not assume every feed row has one fixed ID or title.
- The canonical IDs shown for saved collections are defined by `LibraryCategory.sectionId`, except the two followed-live sections, whose IDs are `home_favorite_live_tv` and `home_favorite_live_radio`. Preserve these IDs when routing Home See All and Library to the shared section data path.
- For each current saved/favorite collection, use the same CardStyle as its matching content family in the registry. This includes favorite/bookmarked Songs, Podcasts, Videos, Music Videos, Artists, Albums, and Playlists. Followed live channels are split by actual media type: TV/video uses `WIDE`; Radio/audio uses `SQUARE`.
- The Library counterparts are not separate visual categories with independent card-style rules. They reuse the corresponding Home section model and its CardStyle; the Library Live destination exposes TV and Radio tabs for the two live section types.
- Promoted is a mixed-content presentation row without a section header (no title or See All) and currently uses `WIDE` for all supported promoted item types. It has no matching saved-collection row in the current Library mapping.
- This registry records the current mapping only. If a future activity-based or bookmarked section intentionally needs a different presentation (for example, Recently Played Music Videos as `WIDE`, Bookmarked Artists as `CIRCLE`, or Bookmarked Live Audio as `SQUARE`), define that section's CardStyle explicitly under section 15.1 rather than treating this table as an immutable content-type rule.
- The selected CardStyle controls the card artwork area and its image-selection behavior. Apply the artwork priorities, crop/scale behavior, and content-specific fallback rules in section 8; do not infer artwork behavior from a row title or copy another row's image choice without checking its CardStyle.


## 16. Favorite live channels: separate Home sections and shared See All

- Followed live channels are separated by their existing `LiveItem.isVideo` value; do not add API fields or another repository.
- Home displays two independent favorite sections: TV (wide/video cards) and Radio (square/audio cards). Each section has its own See All action and the same Home preview limit of 10 items defined in section 15.
- Both actions open the same `SeeAllFragment`. The screen exposes TV and Radio tabs (the same Material `TabLayout` that search results use) and displays the complete followed-channel list for the selected type; the initial tab matches the Home section that was tapped.
- The Library Live shortcut continues to open the same shared screen, with TV selected initially.
- Playback uses the existing `LivePlayback` path and existing filtered queue behavior. Do not change playback ownership, API contracts, or `:core` for this presentation-only feature.
- Keep English and Persian labels in `:app-mobile` string resources. Android TV is outside this behavior.


## 17. Settings cleanup actions in the shared More sheet

- The Settings cleanup action opens the existing shared `MoreSheetDialogFragment`; do not use a separate AlertDialog for the cleanup choices.
- The shared More sheet presents the three local cleanup actions: recently played history, search history, and favorites.
- Preserve the existing cleanup operations and their result messages. Clearing local favorites must not imply deletion of server-side data.

## 18. Reset settings confirmation dialog

- Keep Reset as a confirmation dialog; it is a consequential action and must not run immediately when the Settings action is tapped.
- Style the dialog to match the mobile dark UI: dark rounded surface, light title, muted message text, neutral Cancel action, and the app's red accent for the Reset action.
- Reset restores app preferences to their defaults. It must not delete the user's account or saved content; keep the confirmation message explicit about this boundary.


## 19. Mobile password login and account creation

- When signed out, Settings places a dark-green Login action above the Library shortcuts. It opens the dedicated mobile login screen with the shared Back affordance; do not add QR-code login or device-pairing polling to this screen.
- When signed in, replace the Login action with the account display name, username, email, user ID, and circular profile photo at the top of Settings and show a dark-red Logout action at the bottom. Render the avatar from `AuthSessionStore.avatarUrl()` with the existing Glide dependency and a local profile placeholder.
- Login is opened by hiding the existing Settings fragment. Since a hidden fragment may not receive a new `onResume()` when Login is popped, `LoginFragment` must explicitly call `SettingsFragment.refreshAccountState()` after a successful login and back-stack pop. Keep `onResume()` refresh as a secondary recovery path.
- Logout requires an explicit confirmation dialog styled with `AppDialogStyle`. Send the existing `logout` action with the persistent `did` and refresh token, then clear the local account session and `FavoriteManager` access token. A network failure must not prevent local sign-out.
- After logout, show an informational dialog explaining that local favorites/likes, follows, bookmarks, playback history and recent activity remain on the device. Direct users to Data & local storage > Clear to remove local items. Logout must never invoke Clear or delete Room data.
- Password login uses the existing shared API contract: `_qjs=ual`, action `login_password`, username-or-email, password, a persistent per-install device ID from `AuthSessionStore.deviceId()`, and `device_type=mobile_app`. Save the returned session through `AuthSessionStore` and set the shared `FavoriteManager` access token.
- Account creation uses the existing `register_email` action. Collect email, password, confirmation, and an optional username. Validate the email, six-character minimum password, and confirmation in the client; the server remains authoritative. A new account is pending email verification and must not be treated as a logged-in session.
- Reuse the shared `ApiService.authAction`, `AuthRequest`, `AuthResponse`, `AuthSessionStore`, and `AccountSyncRepository`. Keep credentials out of persistent storage and logs.
- After successful password login, pull existing server account data first. If local data remains to sync, show the web flow's add-only sync confirmation: only new items are added; nothing is deleted. If accepted, use `AccountSyncRepository.syncLocalData()`; if it fails, offer retry.
- Reuse the rounded dark dialog style for account/sync feedback. The Reset dialog keeps its red destructive action; account/sync confirmation uses the dark-green primary action.
- Keep the login UI in `:app-mobile`. Changes to shared auth DTOs must be additive and must not change Android TV's existing password-login or QR device-pairing behavior.


## 20. Authentication, guest use, local data and account synchronization

### 20.1 Guest mode

- A Hamrahang account is optional for normal app use. Do not add a global login wall to browsing, playback, or supported local Library actions.
- Supported favorites, artist follows, bookmarks, and playback history are stored locally in Room. The unauthenticated/local profile uses `userId = 0` in the shared favorite repository.
- Favorite actions are local-first: persist the Room change before attempting any optional server request. Without an access token, the local action must still work.
- Login, logout, session refresh, API failure, or failed synchronization must not clear local favorites, follows, bookmarks, or playback history.
- Do not conflate local favorites/bookmarks with account-owned playlists. Playlist creation and owner-scoped playlist management retain their separate login/ownership requirements.

### 20.2 Mobile password login

- Mobile login uses the existing `_qjs=ual` action `login_password` with username-or-email and password.
- Obtain the persistent per-install device ID from `AuthSessionStore.deviceId(context)`; send it as `did` and send `device_type = "mobile_app"`.
- The backend `IssueSessionForDevice()` creates or updates the device's `user_devices` record and issues the access/refresh session. Save the returned session using `AuthSessionStore` and set `FavoriteManager`'s access token.
- The device ID identifies this installation, not the user. Keep it stable across login/logout; `AuthSessionStore.clear()` must preserve it.
- Handle invalid credentials, unverified email, disabled account, rate limiting, and network failures without deleting local data.

### 20.3 Mobile account creation and email verification

- Account creation is supported in the mobile app. The native Android TV Profile screen does not have a registration form.
- Use the existing `register_email` action with email, password, and optional username. The server enforces a valid email, a password of at least six characters, and username validation/default generation (minimum three characters after generation).
- Registration creates a pending-verification account. A successful registration response is not an authenticated session: do not save an access token, set `logged_in`, or treat the device as signed in.
- **Current device-ID behavior:** the mobile registration request does not send `did` or `device_type`, and the current `h_api.php` registration handler does not create a `user_devices` record. Device registration occurs on the subsequent successful `login_password` request. Do not describe registration itself as registering the device unless the backend contract is deliberately changed and verified.
- After email verification, the user signs in normally. Keep registration distinct from login and device pairing.

### 20.4 Post-login merge and synchronization

- After successful login, unconditionally request the authenticated account's server Favorites and History, regardless of whether local Room collections are empty. Merge the returned account data into the local profile (`userId = 0`) before evaluating whether local guest data needs an upload/sync prompt. Empty local tables must never be treated as proof that the account has no saved data.
- The one-time Room 40→41 migration is an explicit exception to normal local-data preservation: it deletes only legacy `favorites` and `playback_history` rows because their numeric content-type IDs may be incompatible with the canonical API IDs. After authentication, server Favorites and History must be pulled again and repopulated locally. Do not extend this deletion to playlists, follows/bookmarks outside those tables, cached content, search history, or any other local data.
- Only after the unconditional server pull/merge, if eligible guest-local Favorites, History, or pending playlist data remain to be uploaded, offer the explicit add-only synchronization choice. Declining preserves those local-only entries; it does not undo or suppress the server-to-local pull.
- On acceptance, use `AccountSyncRepository.syncLocalData()` and the existing contracts:
  1. Favorites: pull server favorites, merge into Room, push the merged set with `sync_favorites`, then merge the response.
  2. Playback history: merge server history and send local history with `sync_history`.
  3. Playlists: use the existing `PlaylistRepository` synchronization path for eligible account-owned/pending data.
- Server `sync_favorites` is add-only (`INSERT IGNORE` in `h_api.php`); it adds missing records and does not delete remote records missing locally. Never clear either side during ordinary synchronization. The 40→41 migration cleanup is a one-time local schema-compatibility exception, not part of the sync algorithm.
- A failed/partial pull or sync preserves local data and allows retry. Network failure is not logout and is not a reason to reset local data.

### 20.5 Logout and session lifecycle

- Logout uses the existing `logout` action with the installation `did` and refresh token, then clears account session/profile credentials.
- Preserve the installation device ID and all local Room data on logout. The mobile Settings screen must explain this after logout and direct users to its existing Clear action for deliberate local deletion.
- Session refresh uses `AuthSessionManager`. Transient network failure retains the cached session and local data; explicit invalid-session/account-disabled responses may clear account session state only.
- Logging in on another device must not implicitly delete local-only data on this installation.

### 20.6 Source map and implementation audit

| Source | Responsibility |
|---|---|
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/LoginFragment.kt` | Mobile password login, email registration, validation, session save, and post-login sync prompt. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/SettingsFragment.kt` | Signed-in/signed-out account presentation, logout confirmation, API logout, local session clearing, and data-retention explanation. |
| `android/app-mobile/src/main/res/layout/fragment_settings.xml` | Account summary card and conditional Login/Devices/Logout actions in Settings. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/MoreSheetDialogFragment.kt` | Shared More bottom sheet's Devices mode, authenticated device list/refresh, current-device badge, and revocation of other devices. |
| `android/core/src/main/java/ir/hamrahang/tv/data/auth/AuthModels.kt` | Shared authentication request/response DTOs. |
| `android/core/src/main/java/ir/hamrahang/tv/data/auth/AuthSessionStore.kt` | Persistent per-install device ID and account session/profile storage. |
| `android/core/src/main/java/ir/hamrahang/tv/data/auth/AuthSessionManager.kt` | Refresh-token rotation and session recovery. |
| `android/core/src/main/java/ir/hamrahang/tv/data/local/FavoriteRepository.kt` | Room favorite mutations; local profile defaults to `userId = 0`. |
| `android/core/src/main/java/ir/hamrahang/tv/favorite/FavoriteManager.kt` | Local-first favorite actions and optional authenticated server actions. |
| `android/core/src/main/java/ir/hamrahang/tv/data/favorite/AccountSyncRepository.kt` | Account favorites/history/playlist pull, merge, and sync. |
| `android/core/src/main/java/ir/hamrahang/tv/data/favorite/FavoriteSyncRepository.kt` | Add-only favorite pull/merge/push. |
| `android/core/src/main/java/ir/hamrahang/tv/data/playlist/PlaylistRepository.kt` | Account-owned playlist persistence and synchronization. |
| `android/core/src/main/java/ir/hamrahang/tv/network/ApiService.kt` | Existing authentication/account API declarations plus authenticated `list_devices` and `revoke_device` actions used by mobile Devices panel. |
| `h_api.php` | Backend contract for `login_password`, `register_email`, `IssueSessionForDevice()`, favorites/history sync, and `logout`. |
| `ha.php` | Web reference for login, registration, local-first data, and post-login sync. |

### 20.7 Acceptance criteria

1. Supported mobile browsing/playback/local Library actions remain usable without signing in.
2. Guest favorite/follow/bookmark actions persist locally even without an access token.
3. Local favorites and playback history survive restart, API failure, login, logout, and session refresh.
4. Password login sends stable `did` and `device_type = "mobile_app"`; the backend creates/updates the installation's device session.
5. Registration creates a pending-verification account only; under the current contract it does not register a device or create a session.
6. After verification, normal login registers the installation and can merge server data with existing local data.
7. Server-to-local merge preserves local-only records; favorite sync is add-only.
8. Declining or failing sync preserves local data; retry remains possible.
9. Mobile has no QR device-pairing flow.
10. Build both apps after shared `:core` auth/session/sync changes and verify TV password/QR behavior for regressions.
11. After mobile login, Settings shows the account name/email and Logout instead of Login; returning to Settings refreshes this state.
12. Logout requires confirmation, attempts server revocation, clears only account credentials/token locally, and preserves the device ID and Room data.
13. The post-logout message explicitly directs users to Data & local storage > Clear for deliberate local cleanup.
14. When signed in, Settings shows Devices immediately above Logout. Devices opens the existing More bottom sheet and loads the current account's device list using authenticated `list_devices` with the persistent installation `did`.
15. Device rows show a type-appropriate icon, label, type, IP, and last-active time. The current installation is marked Current and has no revoke action.
16. Other device rows offer Sign out, which confirms and calls authenticated `revoke_device`; successful revocation removes only that device from the displayed list. The current installation can only be logged out through Settings > Logout.
17. Refresh devices re-requests the list from the server. API errors show a retryable error state and do not change the account session or local data.

### 20.8 Signed-in device management (Android Mobile)

- Device management is a mobile Settings feature and is available only while an authenticated account session is active. Place the **Devices** action immediately above **Logout**; do not show it in guest mode.
- Open the existing `MoreSheetDialogFragment` in its dedicated Devices mode. Do not create a separate Activity, route, or unrelated dialog for this feature.
- Load the signed-in account's device sessions from the existing authenticated `_qjs=ual` action `list_devices`. Send the persistent installation ID from `AuthSessionStore.deviceId(context)` as `did` together with the authenticated session. The backend derives the account from the access token.
- Render each returned device with a type-appropriate icon and its available `device_label`, `device_type`, IP address, and last-active timestamp. Missing optional values need safe fallbacks; never fabricate device metadata.
- Device-row layout direction and text alignment follow the system-resolved locale layout direction, not the language/script of individual device names or metadata. In RTL systems, row content flows from right to left and text aligns to the right; in LTR systems, content flows left to right and text aligns to the left. Use locale-aware layout direction and logical start/end positioning.
- The signed-in account summary card at the top of Settings follows the same system-resolved locale layout direction: the avatar and account details exchange logical sides in RTL/LTR, and the name, username, email, and user ID align to the logical start regardless of their text language.
- The backend's `is_current` value is authoritative for the Current badge. The current installation must never show a Sign out/revoke action. It can be signed out only through Settings > Logout on that installation.
- Other devices may expose **Sign out**. Require confirmation, then call authenticated `revoke_device` with that row's `did`. Remove the row only after server-confirmed success. On failure, retain the row and show a recoverable error.
- Style the device Sign out confirmation with the shared `AppDialogStyle`, matching the app's standard dark rounded dialog and destructive-action color.
- Provide **Refresh devices** at the bottom of the sheet. It re-requests `list_devices`, keeps the panel open, and supports loading, empty, and retryable error states without clearing the session or local data.
- Revoking another device removes only that device's server-side `user_devices` session. It must not log out this installation, clear Room data, alter local favorites/history, or change the persistent local `did`.
- Keep this implementation mobile-specific. Do not impose its bottom-sheet presentation or touch interaction on Android TV; shared API/DTO changes must preserve the TV app's independent device-management UX.

## 21. Global audio/video auto-play routing and audio detail pages

### 21.1 Global rule: auto-play follows the selected card's media type

- Auto-play behavior is determined by the media type of the card the user tapped, not by the screen or section that displays the card. The same rule must be applied consistently in **Home**, the **Live tab/screen**, **See All** lists, favorite lists, and any other mobile card collection or feed.
- **Video auto-play** is the single preference for every visual/video item: **Video**, **Music Video**, and **Live Video**. It applies to their cards wherever they appear, including Home, See All, Live favorites, and the Live screen.
- **Audio auto-play** is the single preference for every audio item: **Song**, **Podcast**, and **Live Audio / Radio station**. It applies to their cards wherever they appear, including Home, See All, audio favorites, and the Live screen. Live radio does not have a separate autoplay preference; it uses the same Audio auto-play switch as Song and Podcast.
- When the matching preference is **enabled**, tapping a card follows the existing playback path for that media type and its applicable section/sibling queue.
- When the matching preference is **disabled**, tapping a card opens that selected item's own detail page and must not start playback or change/replace the current playback item, player state, playback session, queue, queue index, or selected source. Merely opening a detail page must not prepare media or resolve a playback source.
- Preserve the exact originating row/section as the detail page's playback-queue context, including its ordered items and the selected item's index. The detail page's explicit Play action must start that originating queue at the selected item, not silently replace it with a one-item queue. This applies when entering by tapping a card or through the item's **More > Go to ...** action, including Home rows, See All/favorites, Album/Playlist track lists, Artist song rows, and Live rows.
- The preference for one media type must never control another type: Audio auto-play does not control Video, Music Video, or Live Video; Video auto-play does not control Song, Podcast, or Live Audio/Radio.
- The detail page's explicit **Play** action remains available and starts the selected item through its normal existing playback path. Disabling auto-play affects card taps only; it does not disable deliberate playback initiated from the detail page.
- These are mobile-app rules. Keep the preferences and routing mobile-specific; do not change Android TV behavior or shared `:core` settings.

### 21.2 Audio auto-play preference and Song/Podcast detail
- The mobile Settings > Auto-play > **Audio auto-play** switch controls **Song**, **Podcast**, and **Live Audio / Radio station** cards everywhere in the mobile app, as defined in section 21.1.
- Default is enabled. Persist the preference in `:app-mobile` only; do not change shared `:core` settings or Android TV.
- For Song and Podcast cards, enabled uses the existing PlaybackStarter path and the current section queue. Disabled opens the selected Song or Podcast detail page without starting or replacing playback.
- The Audio auto-play row is functional and toggles/persists the switch. Reset settings restores the default enabled state. Do not add a separate Live-radio autoplay switch.
- Keep Video auto-play independent; its complete item coverage and routing are defined in section 23. Do not change automatic queue advancement.

### 21.3 Song and Podcast detail
- Reuse the mobile collection-detail visual surface as a single-media detail page: artwork, title, artist names, Play, bookmark, More, and available release date, genres, and description.
- Do not show track count, Tracks heading, or track list for Song/Podcast. When the detail was opened from a row or More > Go to ..., Play starts the preserved originating row queue at the selected Song/Podcast index through existing PlaybackStarter/PlaybackManager. Use a one-item session only when no originating queue context exists.
- Load Song and Podcast detail through the Core `SongRepository.observeForDetail(id)` and `PodcastRepository.observeForDetail(id)` streams, not through a one-shot detail getter.
- **Mini-first rendering:** if Room has a Mini or Full record, render it immediately. If it is Mini, Core may request the matching Full detail record in the background, synchronize it to Room, and emit the upgraded model. Update the already-open detail screen in place; do not navigate again, restart playback, replace the queue, or change the selected item when the second emission arrives.
- If the Full upgrade fails while a cached Mini exists, keep displaying the Mini record and do not turn the detail page into an error state. If there is no cached record and the server request fails, show the normal detail-load failure state.
- The same rule applies to Live audio detail through `LiveRepository.observeForDetail(id)` and to Video, Music Video, and Live Video detail through their matching Core detail streams in `VideoDetailFragment`. Preserve the exact content subtype; Live uses its dedicated detail resolver.
- This is metadata/detail resolution only. It must not prepare a playback source, create or replace a playback session, mutate queue identity/revision, or attach a player output. The explicit Play action remains the only browsing-to-playback boundary and must use the existing Full-required playback path.
- The shared contract and failure/offline semantics are defined in `docs/ANDROID_CORE_POLICY.md`, section 6.3. Do not duplicate or weaken that Core contract in the mobile layer.
- Keep Album and Playlist pages, their track lists and Play all behavior unchanged. Do not change track-row behavior inside Album/Playlist detail pages.

### 21.4 Source map and acceptance
| Source | Responsibility |
|---|---|
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/AudioAutoPlayPreferences.kt` | Mobile-only persisted Audio auto-play preference shared by Song, Podcast, and Live Audio/Radio card taps. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/SettingsFragment.kt` | Audio auto-play switch and reset behavior. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/home/HomeFragment.kt` | Home Song/Podcast/Live Audio card routing according to the selected card's media type. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/home/SeeAllFragment.kt` | Apply the same preference to Song/Podcast items and relevant audio/video items in full-list and favorite views. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/MainActivity.kt` | Song/Podcast and Live Audio detail navigation. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/collection/CollectionDetailFragment.kt` | Single Song/Podcast detail rendering. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/video/VideoDetailFragment.kt` | Video, Music Video, and Live Video/Live Audio detail metadata streams and inline detail rendering. |

Acceptance:
1. Fresh install defaults Audio auto-play and Video auto-play to enabled.
2. The Audio auto-play setting persists after leaving and reopening Settings; Reset restores enabled.
3. With Audio auto-play enabled, Song and Podcast cards play using the existing section queue; Live Audio/Radio cards use LivePlayback and the existing sibling-station queue.
4. With Audio auto-play disabled, Song, Podcast, and Live Audio/Radio cards open the selected item's matching detail page without starting or replacing playback or changing the active session/queue/source.
5. The Audio auto-play behavior is identical in Home, Live, See All, and favorite lists; the screen containing a card does not change which preference applies.
6. Detail-page Play starts the preserved originating row queue at the selected Song/Podcast or Live station when queue context exists; otherwise it starts the selected item through its existing playback path.
7. Album/Playlist behavior and all visual/video card behavior remain governed by their own existing rules.
8. No shared `:core` or Android TV behavior changes.

## 22. Live tab cards and media-type auto-play behavior

- The **Live tab/screen must obey the same global media-type auto-play rule as every other mobile screen**. The fact that a card is displayed inside the Live section does not create an exception or a separate autoplay policy.
- For **Live Audio / Radio station** cards in the Live screen, use the shared Settings > Auto-play > **Audio auto-play** preference:
  - Enabled: tapping a station starts that selected station immediately through the existing `LivePlayback` path and the sibling audio-station queue for the same owner.
  - Disabled: tapping a station opens that selected station's dedicated channel detail page. It must not start playback or alter the current player/session/queue/source. The detail shows the station artwork, localized name, owner, and available description/genre/language metadata. Its explicit Play action starts that station through the same `LivePlayback` path and sibling queue.
  - The detail page must retain the exact originating Live row's ordered station queue and selected index. Its explicit Play action starts that queue at the selected station.
- A Live Audio detail is a single-station page, not an Album or Playlist collection. Hide the track-count label/number and the Tracks heading/list; never render the selected station again as a duplicate track beneath its own detail header.
- For **Live Video** cards in the Live screen, use the shared Settings > Auto-play > **Video auto-play** preference:
  - Enabled: tapping a Live Video card starts the selected live video through the existing video playback path and preserves its applicable sibling-channel queue.
  - Disabled: tapping it opens the selected Live Video's inline video detail page; it must not start playback or alter the current player/session/queue/source. Never route Live Video to the audio/radio channel detail page.
- Apply these same rules to Live cards wherever they are surfaced, including Home Live cards, Live favorites, See All Live lists, and the dedicated Live screen. Audio stations always use Audio auto-play; Live Video always uses Video auto-play.
- Do not add a separate Live-only or radio-only autoplay preference. Keep this behavior mobile-only; do not change shared `:core` playback, API/data contracts, or Android TV.

## 23. Video auto-play and inline video playback

- The mobile Settings > Auto-play > **Video auto-play** preference is the single preference for all visual/video cards: **Video**, **Music Video**, and **Live Video**. It is independent of Audio auto-play, defaults to enabled, persists in `:app-mobile`, and resets to enabled with Settings reset.
- Apply this preference consistently wherever these cards appear: Home, See All, video favorites, Live favorites, and the Live screen. The Live screen must not bypass or replace the global Video auto-play rule.
- When enabled, tapping a Video or Music Video card starts the selected item through the existing playback session and opens `VideoActivity` fullscreen. A Live Video card follows the existing live-video playback path and retains its sibling-channel queue.
- When disabled, tapping a Video, Music Video, or Live Video card opens an inline detail surface for that exact selected item in the mobile fragment container without creating or changing a playback session, queue, media item, player state, selected source, or attached video output. Any currently playing audio or video must continue unchanged. The detail initially shows only the selected item's artwork. Do not prepare the selected media or attach the detail PlayerView to the shared MediaSession while the user is only viewing the page.
- The inline surface displays the selected artwork as the initial poster at the top edge of its video frame. The Play action is the first point at which the selected video may replace the active media: start it through the existing queue/session path with auto-play enabled, then attach the shared MediaSession surface only after the selected item is current. Keep the poster visible until that item has a ready video frame. After playback has started, pausing keeps the last video frame visible. Preserve this explicit-play state across normal view recreation and fullscreen return. Settings/source selection and Fullscreen must not act on a different item that was already playing before the user pressed Play.
- The detail uses the same detail-page structure as Song: a top app header with back and More actions, a Play/Pause action beside Bookmark, and an About section populated from available Video, Music Video, or Live metadata. Playback/pause, Settings/source selection, and Fullscreen actions are provided.
- Load Video, Music Video, and Live Video detail metadata through the corresponding Core `observeForDetail(id)` stream. Render the cached Mini/Full model immediately when available, then apply a Full upgrade to the same inline detail screen when Core emits it. A failed Full upgrade must not discard a cached Mini or show a blocking detail error.
- Detail metadata upgrades must not prepare media or alter the active player/session/queue/source/output. The separate explicit Play action resolves the playable Full item through the existing playback contract.
- Fullscreen opens `VideoActivity` on the same MediaSession item and position. Returning from fullscreen must not pause or restart playback; leaving the app normally may still pause according to the existing VideoActivity lifecycle.
- Audio cards (Song, Podcast, and Live Audio/Radio) remain controlled only by Audio auto-play as defined in section 21. Do not use `PlaybackSession.autoPlay = false` as a substitute for this detail-only state: opening the detail must not call `PlaybackStarter` or `LivePlayback` at all. On explicit Play, use the normal auto-playing session path.
- Keep this behavior mobile-only; do not change shared `:core` or Android TV.

## 24. More menu content navigation

- The shared mobile More sheet must expose a type-specific **Go to ...** action for supported content items before the **Go to Artists** action.
- Route Song and Podcast to their existing single-item detail pages; Video and Music Video to the inline video detail page with the selected content type preserved; Live audio to its channel detail page and Live video to the video detail page with Live metadata; Album, Playlist, and Artist to their existing detail pages.
- Do not infer the selected item's content type from whichever item happens to be playing. Carry the selected type through navigation explicitly.
- Keep existing Like/Follow, queue, download, source, share, and report actions intact. The More sheet's navigation action must dismiss the sheet and use the existing MainActivity navigation/back-stack path.
- Keep this behavior mobile-only. Do not change shared `:core` behavior or Android TV.

## 25. Mobile global theme accent colors

- Use pure white (`#FFFFFF`) for the global Material 3 `colorPrimary` accent.
- Use pure white (`#FFFFFF`) for `colorOnSurfaceVariant`, including secondary/supporting text that inherits this theme attribute.
- Keep existing per-view alpha values, including the 70% alpha on Home card subtitles; those elements should now blend white with the dark surface rather than inheriting a pink/lavender tint.
- Apply these values in `Theme.HamrahangMobile.Base` so both English and Persian mobile themes inherit them.
- This is an Android Mobile-only theme rule. Do not change Android TV or shared `:core` styling.

## 26. Lyrics and subtitles on mobile detail and player pages

- Song and Podcast detail pages show a lyric preview before the About section only when the selected item's lyrics contain visible lines. The preview displays at most the first 10 non-intro lines.
- Video and Music Video detail pages follow the same preview rule for their item lyrics/subtitles. Live detail does not invent or infer lyrics when the Live API model does not provide a lyrics field.
- Selecting a detail-page preview opens a dedicated full lyrics page with a Back action and the selected item's title. This mode is a static snapshot of the selected detail item's lyrics: it does not observe player position, auto-scroll, seek, prepare media, or alter the active playback/queue. The user scrolls the complete text manually.
- The full-player Lyrics shortcut and the compact lyrics box open the same full lyrics page in player mode. Player mode observes the current `PlayerState`, uses the shared `LyricsEngine` with `LyricsScope.PLAYER`, follows item/queue transitions, highlights the active line, and scrolls it into view.
- Selecting a timestamped line in player mode seeks the existing player to the line timestamp plus the parsed LRC offset. Untimed lines are not seekable.
- Returning with Back reveals the previous detail/player screen without creating a new player, changing the queue, or interrupting playback.
- Static detail mode and synchronized player mode are distinct modes of the same page. Never bind a detail page to the currently playing item's lyrics merely because another item is playing.

### 26.1 Source map and acceptance

| Source | Responsibility |
|---|---|
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/collection/CollectionDetailFragment.kt` | Song/Podcast lyric source selection and 10-line detail preview. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/video/VideoDetailFragment.kt` | Video/Music Video subtitle/lyric preview; Live remains hidden without API lyrics. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/player/LyricsDetailFragment.kt` | Shared static/player full-page screen. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/player/LyricsDetailAdapter.kt` | Full-line rendering, active-line styling and timestamp selection. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/MainActivity.kt` | Navigation while preserving the previous detail/player fragment. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/ui/player/NowPlayingFragment.kt` | Player shortcut and compact lyrics-box entry points. |
| `android/core/src/main/java/ir/hamrahang/tv/lyrics/LyricsEngine.kt` | Shared LRC parsing and playback synchronization, reused without modification. |

Acceptance:
1. Song, Podcast, Video and Music Video previews appear before About, show no more than 10 lines, and are hidden if no lyrics are available.
2. The static full page shows all available lines, is manually scrollable, and does not follow playback time.
3. Player shortcut and compact lyrics box open the same synchronized page and follow the current player item/position.
4. The active line is highlighted and automatically kept visible during playback.
5. Selecting a timestamped player line seeks the existing player to that LRC timestamp including offset; plain lines do not seek.
6. Back returns to the previous screen without interrupting playback or changing the queue.
7. Existing Audio/Video autoplay and detail browsing behavior remain unchanged.
8. Build `:app-mobile` and test portrait/landscape, static scrolling, player synchronization and line seeking.

## 27. Lyrics typography on Android Mobile

- All mobile lyric and subtitle text must use script-aware typography rather than forcing the default typeface.
- For Arabic-script text, including Persian, use the app's bundled Yekan font family (the font resource @font/font_family) so lyric typography matches the Persian UI.
- For other scripts, use Android's native sans-serif family. Android's font fallback handles glyphs not present in the selected family; do not force Yekan for Latin, Cyrillic, CJK, or other non-Arabic scripts.
- For mixed Arabic-script and Latin text on the same lyric line, prefer Yekan for visual consistency; system fallback supplies any missing glyphs.
- Apply the same rule to the full lyrics page, the compact lyrics display in Now Playing, and the 10-line previews on Song/Podcast and Video/Music Video detail pages. Keep active-line emphasis (bold) without changing the selected script family.
- Detail-page lyric preview TextViews use a modest 4dp lineSpacingExtra to improve readability without making the 10-line box excessively tall.
- Do not change the app-wide theme typography or unrelated UI text to solve lyric-specific font rendering.


## 28. Mobile back-header surface color

- The background of standard mobile page headers that expose a Back action must use the same Material 3 `?attr/colorSurface` as the activity navigation chrome.
- Apply this to the Collection/Song/Podcast detail, Live detail, Video detail, full Lyrics page, See All (also reused by Artist Songs), Settings, and Login headers.
- Keep this rule limited to the header surface. Do not recolor content artwork, video surfaces, cards, or other screen-specific backgrounds.
- The Artist detail header is intentionally transparent over its hero artwork and transitions to the existing `colorSurface` overlay as the page scrolls; preserve that behavior.

## 29. Mobile screen root surface color

- The root container of the Collection detail, Video detail, full Lyrics detail, and Now Playing screens must use the Material 3 `?attr/colorSurface`, matching the activity navigation chrome and standard mobile Back headers.
- Keep this rule limited to each screen's root background. Preserve intentional child surfaces such as video playback black areas, artwork, lyric boxes, cards, controls, and other component-specific backgrounds.

## 30. Mobile detail-page 10-line lyrics preview surface

- The 10-line lyrics preview on Song/Podcast detail and Video/Music Video detail must use the same opaque Material 3 `?attr/colorSurface` as the mobile screen root, navigation chrome, and standard Back headers.
- Preserve the existing rounded `bg_lyrics_box` shape; apply `?attr/colorSurface` as its background tint without adding alpha, dimming, or a translucent overlay.
- Apply the same opaque `?attr/colorSurface` tint to the compact Now Playing lyrics box as well, preserving the shared rounded `bg_lyrics_box` shape. All three mobile lyric boxes (Song/Podcast preview, Video/Music Video preview, and compact Now Playing) must follow this one surface-color rule.

## 31. Mobile bottom navigation top divider

- Separate the portrait bottom navigation from the content above it with a subtle 1dp top divider using the Material 3 `?attr/colorOutlineVariant` color.
- Keep the BottomNavigationView surface itself on `?attr/colorSurface`; do not add alpha overlays, elevation shadows, or change the independent playback progress strip.
- This divider belongs directly above the portrait BottomNavigationView and does not alter the landscape navigation bar.

### 31.1 Tabs without a portrait icon

- When the current tab has no item in the portrait bottom navigation (currently Library, reached from the landscape bar), rotating to portrait keeps that screen and shows no item as selected.
- Tapping any portrait item then opens that tab and highlights it, including the item that was selected before. Tapping the current tab again still returns it to its root.
- Rotating back to landscape highlights the current tab in the landscape bar.


## 32. Playlist support for Live Audio and Live Video

- User playlists support Song, Podcast, Music Video, Video, and Live items.
- Live Audio and Live Video are stored as one content type, `live`; the distinction is read from the Live item's `media_type` (`audio` or `video`). Do not create separate database item types for Live Audio and Live Video.
- The server's `playlist_items.item_type` value for Live is `7`. Room stores the same item as `itemType = "live"`. The public Live ID is stored as `item_id` / `itemId`.
- The existing SQL `playlist_items` schema is sufficient; do not add a separate Live relation table or alter the key. Keep the type mapping documented in `hamrahang.sql`.
- The playlist API must accept Live in create, sync, add, replace, remove, and reorder operations. The full playlist response returns Live cards in a `lives` array with their original playlist positions.
- `:core` resolves Live playlist rows through `LiveRepository`, caches full Live cards for offline use, and preserves their playlist ordering. Do not increment Live play counts merely by resolving a playlist.
- Mobile Playlist detail displays Live Audio in the Audio count and Live Video in the Video count. Both use the corresponding existing Audio/Video autoplay preference.
- Playlist playback must retain Live stream metadata in each queue item so mixed Song/Podcast/Video/Live playlists can play the selected item and continue through the originating playlist queue.
- The More sheet exposes Add to Playlist for Live items and sends the public Live ID with type `live`.
- Shared `:core` changes affect Android TV as well as mobile. Preserve existing TV behavior and build both applications after shared changes.

Acceptance:
1. A Live Audio item can be added to a local or remote playlist, synced, fetched, and resolved from Room.
2. A Live Video item follows the same path; its `media_type` remains `video` after sync and reload.
3. Playlist API create/sync/add/replace/remove paths accept item type `7`; other unsupported types remain rejected.
4. Playlist detail counts Live Audio as Audio and Live Video as Video, and preserves the order of mixed content.
5. Selecting Play on a mixed playlist retains the Live stream source and media type in the queue.
6. Existing playlist data and the SQL schema remain backward compatible.

## 33. Mobile orientation-based card density and grid policy

- Mobile Home card density and See All grid columns are selected by screen orientation only: portrait or landscape. Do not branch these rules by phone/tablet classification, `smallestScreenWidthDp`, or a tablet qualifier.
- Portrait uses the phone baseline for every Android mobile device, including phones and tablets. Landscape uses the shared landscape baseline for every device, including phones, tablets, and independently running Android automotive displays.
- The following values are the canonical visible-card counts and grid-column counts. Keep Home and See All aligned with this table unless the user explicitly approves a new policy.

### Home — visible cards per horizontal row

| Orientation | Square cards | Circle cards | Wide cards |
|---|---:|---:|---:|
| Portrait | 2.3 | 2.3 | 1.2 |
| Landscape | 5.3 | 5.3 | 2.6 |

The fractional values intentionally allow part of the next card to remain visible as a horizontal-scroll cue.

### See All — grid columns

| Orientation | Square cards | Circle cards | Wide cards |
|---|---:|---:|---:|
| Portrait | 3 | 3 | 2 |
| Landscape | 4 | 5 | 3 |

- **See All list or grid:** every See All section supports both layouts. A toolbar button opposite Back switches between them; its icon shows the layout it switches to. Implement it as a real `AppCompatImageButton` added directly to the Toolbar (not a `MenuItem` or `actionView`), with a 48dp touch target and `Gravity.END` placement. Set the icon with `setImageResource()` and let the View/Drawable handle RTL direction naturally; do not manually rotate the icon, rebuild/mirror the Drawable, or set its layout direction. Keep its content description aligned with the layout it will switch to. The grid column counts above apply to the grid layout.
- The default is a grid. Only the section IDs in `LIST_BY_DEFAULT` (`ui/home/SeeAllLayout.kt`) open as a list: `home_song`, `home_latest_songs`, `home_history_songs`, `home_favorite_songs`, `home_latest_podcasts`, `home_favorite_podcasts`, `mobile_search_song`, `mobile_search_podcast`. The layout is chosen by section ID, not by content.
- The user's choice is never saved. It lasts while that See All screen stays open (including rotation, returning from a detail or player screen, and switching the TV/Radio or search category tabs); opening the screen again uses the default. Keep the first visible item when switching.
- List rows use the shared `MediaListAdapter` and `item_media_list.xml`. In See All (`adaptive = true`) the artwork follows the section style: square, circle (title only), or 16:9 for wide non-audio items. Songs and Podcasts are always square. Artwork priority and placeholders follow section 8, and cards and rows share `CardPlaceholders.loadArtwork`. Every list row shows the More button by default, for all content types. A section hides it only when its ID is added to `SECTIONS_WITHOUT_MORE` in `MediaListAdapter.kt` (currently empty). Build the More item with `PlaybackStarter.toPlaybackItem`.
- List and grid use the same click and auto-play handling.
- The orientation-only source of truth is `android/app-mobile/src/main/java/ir/hamrahang/app/ui/home/CardMetrics.kt`.
- Device/window width naturally affects physical card size through the configuration-driven formula in section 33.1; it must not select a separate phone/tablet card-count or column-count profile.

### 33.1. Configuration-driven Home card sizing and row stability

- Home is a full-width mobile page. Calculate each horizontal Home card width directly from the current window configuration, not from a measured nested RecyclerView width:
  - Start with `Configuration.screenWidthDp × displayMetrics.density`.
  - Reserve a fixed total of `16dp + 20dp` for the page inset and the horizontal card-row padding.
  - Divide the remaining pixel width by the unchanged `CardMetrics.visibleCards(configuration, style)` value.
- Do not wait for `RecyclerView.width`, a layout callback, or a non-zero measured width to create or size Home cards. The configuration width is available at initial binding and after an orientation change.
- Ignore calculated width changes smaller than 2dp. This prevents tiny rounding/layout changes from repeatedly updating card dimensions.
- Section and card updates are applied with `DiffUtil`, not `notifyDataSetChanged`. A page or row resting at its start stays there when items are inserted before the first one.
- Section rows are identified by section ID; cards by item ID and content type. A changed section updates its existing row through a change payload.
- The vertical section lists on Home and Library, and the horizontal card rows, have `itemAnimator` disabled.
- Each horizontal row keeps one `CardAdapter` while its section ID and `CardStyle` remain the same. A width change is sent through the width-only `PAYLOAD_WIDTH` path and updates only item/card/image layout parameters. It must not rebind content, restart Glide requests, recreate the adapter, or reset horizontal scroll.
- Rotation, including repeated rapid rotation, must not rebuild existing Home sections or cards, and their appearance must not depend on the user scrolling. Preserve both vertical page scroll and horizontal row scroll.
- Coalesce orientation refreshes in `HomeFragment`: remove the previously posted refresh callback and post only the latest one. `MainActivity.onConfigurationChanged` is the single configuration-forwarding path to `HomeFragment.onHostConfigurationChanged`; do not add a second Home fragment configuration callback.
- `MainActivity` forwards orientation changes to Home and Library even while they are hidden (another tab or a screen on top), so both return with correct card sizes.
- See All sizes its grid cells from the grid's own width and rebinds when that width changes. Do not rely only on the configuration callback, which can run before the new layout pass.
- Keep each horizontal card strip at a deterministic height derived from the computed artwork height (`card width × CardStyle.heightRatio`) plus the fixed information-row height and card padding. The information row is 36dp, with its existing 6dp top gap.
- Set each nested horizontal card RecyclerView's `isNestedScrollingEnabled` to false and `setHasFixedSize(true)`.
- Use one `RecyclerView.RecycledViewPool` per screen, shared by its section rows (on Home, by both the Promoted and regular `SectionAdapter`). Do not keep a static or app-wide pool. `CardAdapter` must return a distinct view type per `CardStyle`, so a card holder is never reused across styles. Assign the pool once when a row is created; do not swap a row's pool while it holds cards.
- Card artwork requests must pass the current image-box size to Glide (`override`), not rely on the recycled view's measured size.
- When a card holder is recycled, clear its Glide request and drawable before it can be reused by another row. A full bind must always start from the current card's artwork and placeholder; an old request must never be allowed to update a recycled holder.
- Home preview data is capped at 10 cards per section by `HomeData.toHomePreview`. This is a presentation-only limit; See All and the Library tab must continue to receive the complete lists.
- The Library tab reuses `SectionAdapter` and `CardAdapter`, so the `DiffUtil`, view-type, per-screen pool, artwork `override`, and recycling rules above apply to it as well. The Home preview cap does not apply to Library. Library receives rotation through `LibraryFragment.onHostConfigurationChanged` and refreshes card widths with the same width-only path.
- These rules cover only physical card sizing, row measurement, list updates, and recycling. Keep the canonical Home visible-card targets and See All column counts in section 33 unchanged. Do not change card styles, artwork ratios, navigation, click behavior, autoplay, playback, or repository data.
- Keep this policy mobile-only; Android TV layout rules remain governed by `docs/ANDROID_TV_GLOBAL_POLICY.md`.

## 34. Mobile search

This section defines the mobile Search input, result screen, presentation, paging and interaction contract. Search is mobile touch UI; do not copy Android TV's D-pad, tab-focus or grid rules into this module.

### 34.1 Search entry and query lifecycle

- The Search tab initially shows the search input and local search history (newest first, at most 30 unique terms). Both Android apps use the same Core `SearchHistoryStore`: it stores only submitted, trimmed, non-empty queries locally; repeated terms are deduplicated case-insensitively and moved to the top. Typing filters the local history only; it does not send a request or write to history. Submit with the keyboard Search/Done action or select a history row.
- Keep one `HistoryAdapter` attached for the lifetime of the Search view. Submit the filtered local list to that adapter and avoid recreating the adapter or rebuilding row Views for every keystroke; unchanged lists should produce no adapter update. TV uses its own cached chip Views and D-pad focus behavior as defined in `docs/ANDROID_TV_GLOBAL_POLICY.md`; neither app may rebuild its history presentation on every keystroke. Each history row has an X action that removes only that term without confirmation. Clear all requires confirmation.
- A submitted query is trimmed, added to history (a repeated term moves to the top), and opens `SeeAllFragment` with the query as the toolbar title and no search input. Back returns to Search with the typed text retained. Selecting a history row fills and submits that query.
- The result tabs are ordered: All, Tracks, Artists, Music videos, Podcasts, Videos, Albums, TV, Radio. Hide categories that have no results. The All tab is the initial selection.
- Content search and Live search run independently and concurrently. A failure in one request must not discard successful results from the other. Initial retry targets only the failed source and preserves the successful source's data. Keep query state in the mobile ViewModel adapter so tab changes, configuration changes and returning from a detail screen do not trigger duplicate initial searches. The shared Core `SearchCoordinator` owns request lifecycle and state; the mobile ViewModel only adapts its state. Show loading, empty/no-result, partial-failure and retry states as appropriate; ignore late page responses belonging to an older query.

### 34.2 Result presentation

- All is a compact preview: show at most 5 results from each available category as separate titled list rows, using `MediaListAdapter`. Tapping a category header selects that category's tab. Hide the layout-switch control on All. Do not add a continuation More card to All and do not paginate All.
- In a category tab, Tracks and Podcasts default to list presentation. Artists use circular cards; Music videos and Videos use wide cards; Albums use square cards; Live TV uses wide cards and Radio uses square cards. Grid column counts and card sizing follow section 33's orientation-based See All metrics and the actual available parent width.
- Category tabs expose the list/grid switch. It changes only the current category's presentation, keeps the first visible item in place, and must not change the result set, pagination state or playback queue. Preserve the selected presentation for each category while the current results screen remains active.
- All and category tabs use the same result models and content identity. Do not merge Podcast into Tracks or Music Video into Videos. Artists and Albums open their detail screens; other content follows the existing audio/video auto-play and detail-navigation rules. A Live TV queue contains only matching TV channels; a Radio queue contains only matching Radio channels.
- The regular More action on a media result remains the item's action sheet. The synthetic pagination item is a separate final card/row, labelled with the localized Core `More` string and rendered with the shared Core `ic_plus`; do not confuse it with the regular result More action.

### 34.3 Search pagination

- Use the Search API contract in section 5.1: the initial `all` request loads page 1 independently for each content type; every page returns 20 cards, with one additional database row used only to calculate `has_more`. Track `page`, `has_more` and loading state independently by type. Category continuation requests use only that category's exact type key: `song`, `artist`, `musicvideo`, `podcast`, `video`, or `album`. Do not request another category's page or combine Podcast/Song or Music Video/Video data.
- Live TV and Radio share the `live` API type and `LiveRepository`, but remain separate UI categories filtered by `LiveItem.isVideo`. A Live continuation page appends unique Live IDs; keep TV and Radio presentation and playback queues separated.
- Manual paging is the default. When a category has `has_more=true` and is not currently loading, append one final item using that category's normal list/card renderer, with the shared plus icon and localized `More` label. Selecting it requests only that category's next page. Append by stable ID, prevent duplicate concurrent requests for the same type, and preserve the category's scroll position.
- The mobile-wide auto-pagination preference defaults OFF and is shared by Search and Home See All. When enabled, near-end scrolling requests the next page and the manual pagination item is hidden; when disabled, the user requests the next page through the final More item. Changing this preference must not alter Search All's preview-only behavior.
- Keep `pageLoading` and `pageFailed` independently for every type. A failed page request leaves existing results, `has_more` and the next-page cursor unchanged; retry requests that exact same page. In manual mode the category's final pagination card changes to the localized Retry action. If auto-pagination is enabled, the retry card remains available for a failed page. When `has_more=false`, do not show a pagination item and do not issue another request.

### 34.4 Implementation ownership

- Search entry, local history and Genre/Mode discovery UI: `android/app-mobile/src/main/java/ir/hamrahang/app/ui/search/SearchFragment.kt` and `TaxonomyDiscoveryView.kt`.
- Genre/Mode option identity, localized labels and stable color assignment are shared Core data; Mobile owns only its rectangular card layout and responsive 2-column portrait / 5-column landscape grid.
- Search category mapping and the exact tab order/content styles: `android/app-mobile/src/main/java/ir/hamrahang/app/ui/search/SearchSections.kt`.
- Shared query lifecycle, independent Content/Live requests and failures, per-type paging, stale-response protection and ID-based page merging: Core `android/core/src/main/java/ir/hamrahang/tv/data/search/SearchCoordinator.kt`.
- Shared guest result ranking by Genre affinity, with text relevance grouping and stable API-order ties: Core `android/core/src/main/java/ir/hamrahang/tv/data/search/SearchResultRanker.kt`; the authenticated equivalent is applied before pagination in `h_api.php`.
- Mobile ViewModel state adaptation only: `android/app-mobile/src/main/java/ir/hamrahang/app/ui/search/SearchViewModel.kt`; it must not duplicate request orchestration, pagination or merge logic.
- All preview, category tabs, list/grid rendering, pagination item and item actions: `android/app-mobile/src/main/java/ir/hamrahang/app/ui/home/SeeAllFragment.kt`.
- Shared mobile paging preference (default OFF; 20 cards per page): `android/app-mobile/src/main/java/ir/hamrahang/app/ui/SearchPaginationPreferences.kt` (`PaginationPreferences`).
- Shared search DTOs, repositories and API contract remain in `:core`; do not add a second mobile-only search API or copy shared repository logic into `:app-mobile`.
- Selecting a Genre or Mode opens this same See All screen using the existing search result tabs, pagination, list/grid controls and item actions. Pass the taxonomy kind and numeric ID; never search by the display label.
## 35. Remote playback: Google Cast, Hamrahang TV, and phone-local streaming

This section records the remote-playback capability of the mobile app. It is the controller side; the TV receiver side is documented in section 8 of `docs/ANDROID_TV_GLOBAL_POLICY.md`. Status: implemented in source; tried only on the devices recorded in `docs/CAST_AND_REMOTE_PLAYBACK.md`, which also explains each system (Cast, Hamrahang TV, DLNA) and holds the table of tested devices with model, firmware and year. Add every newly tested device there.

### 35.1 Behavior

- The Now Playing screen has one cast button (portrait and landscape). It opens a single "Play on" list (`RemotePicker`) with four parts: the currently connected target with a disconnect row, **Hamrahang TV** devices found on the local network, **Other TVs (DLNA)**, and **Cast devices**. Selecting a row connects to it; selecting the connected row's disconnect action ends the session.
- Exactly one remote target is active at a time. `RemotePlaybackRouter` (in `ui/../cast/`) is the only `PlayerManager.remote`. A target calls `activate` when its session is ready, which silently ends the previous target (the previous TV is stopped; local playback is not resumed), and `deactivate` when it ends.
- While a target is active the phone's own ExoPlayer stays silent for items routed to it. When the user disconnects, or the connection ends unexpectedly, playback resumes on the phone from the remote's last known item and position.
- The cast button is tinted with the accent color while a target is connected. Remote state (playing, paused, loading, position, duration) is shown in the existing mini player and Now Playing UI.
- Devices without Google Play services keep working: Cast stays unavailable and only Hamrahang TV targets are offered.

### 35.2 Targets

| Target | Class | How the item is played |
|---|---|---|
| Google Cast | `cast/CastBridge.kt` | Cast SDK `RemoteMediaClient.load` with the Default Media Receiver. The receiver streams the item URL itself. Cast Connect (launching the Android TV app) is **not** used because it needs a registered receiver ID. |
| Hamrahang TV | `remote/TvLink.kt` + `remote/TvDiscovery.kt` | Own LAN protocol (section 35.3). The TV app plays the item with its own player and UI. |
| DLNA / UPnP renderer | `remote/DlnaLink.kt` + `remote/DlnaDiscovery.kt` | Standard MediaRenderer control for non-Android TVs (section 35.10). One item at a time, no queue on the TV. |

### 35.3 Hamrahang TV link

- Discovery: NSD service type `_hamrahang-tv._tcp` with TXT attributes `id` (stable TV identifier) and `name` (display name). `TvDiscovery` is reference-counted and runs only while the picker is open.
- Transport: one TCP connection per controller, one JSON object per line (UTF-8). The shared protocol and crypto live in `core` (`remote/RemoteProtocol.kt`, `RemoteCrypto.kt`); the controller and the receiver must always use the same file.
- Pairing happens once per TV: the TV shows a 6-digit code (valid 2 minutes, 3 wrong attempts), the phone proves knowledge of the code with an HMAC and receives a 32-byte secret, stored in `SharedPreferences` (`tv_link`). Later sessions authenticate with an HMAC challenge-response using that secret and need no code. A TV that no longer knows the phone makes the phone pair again.
- Security limits to keep in mind: the link is plain TCP on the local network (no TLS). The pairing secret is protected by a mask derived from the on-screen code, so it is exposed to an attacker who can capture the pairing exchange. Do not describe the link as encrypted in store listings or privacy text.


#### Future security hardening — deferred, not in the current implementation scope

This is a recorded future-upgrade item only. **It is not part of the current implementation plan or an instruction to change the existing protocol now.** Developers working on unrelated features must leave the current pairing and transport implementation unchanged unless this item is explicitly approved and scheduled.

The current pairing exchange derives a mask from the six-digit TV code and transfers the 32-byte pairing secret by XOR with that mask. Because the code has only one million possible values, a party that records the initial pairing traffic may be able to test code candidates offline. The link also uses plain TCP without TLS. HMAC challenge-response on later sessions authenticates a paired phone, but does not make the transport encrypted and does not remove the offline-guessing risk in the initial pairing exchange. Do not describe the current link as encrypted or resistant to an active network eavesdropper.

When this upgrade is deliberately taken into scope, design and implement it as a coordinated, versioned change on both the mobile controller and TV receiver. The future work should cover:

1. TLS for the phone-to-TV TCP connection, with a practical certificate identity and trust/bootstrap strategy for a local network without a central server.
2. Replacement of the six-digit-code masking exchange with a reviewed, standard PAKE or equivalent authenticated key-establishment protocol designed to resist offline dictionary attacks; do not invent a custom cryptographic handshake.
3. Protection of the stored per-device pairing secret using Android Keystore-backed key material on each Android side, with a migration or re-pairing plan for existing stored secrets.
4. A user-accessible way to revoke one specific trusted device on both sides, rather than only clearing all pairings.
5. Receiver-side pairing-attempt limits and lockout/backoff that remain enforced by the TV, not only by the phone UI.

Until this work is explicitly scheduled, the existing plain-TCP and pairing behavior remains the current supported implementation. Do not start a partial one-sided TLS or protocol change: both apps and the shared protocol must be upgraded together, with compatibility and recovery behavior documented and tested.
- TV-side availability: the TV app must be installed. After the user opens it once, or after device boot / app update, `TvRemoteKeepAliveService` keeps discovery alive in the background (notification). Boot must not launch the TV Activity. See TV policy §8 and `CAST_AND_REMOTE_PLAYBACK.md`.
- Playback modes:
  1. **Queue handoff** (default): the phone sends the whole queue (`queue_load`) with current index, position, shuffle and repeat mode. **The phone remains the authoritative owner of the logical queue**; the TV is the playback executor and queue presentation. The phone retains and updates its queue locally while forwarding commands (`qcmd`) to the TV. TV-originated player-UI changes are mirrored only when their report belongs to the same `sessionId` and has a non-stale `queueRevision`. On reconnect, the phone always sends its current queue snapshot again under a fresh `sessionId` (with `queueRevision` reset for that new handoff epoch); changes made only on the TV while disconnected are replaced by the phone's state.
     - Every logical queue has a stable `sessionId` and monotonically increasing `queueRevision`. Queue commands carry the session ID and base revision; the TV rejects commands for another session or an obsolete revision. Commands queued while the initial snapshot is pending are serialized after `queue_load`. TV `now`, `order`, and `mode` reports carry the same identifiers, so delayed reports cannot mutate a newer queue. The TV acknowledges an accepted snapshot with `queue_ready`, echoing a per-handoff generation; the phone ignores reports received before that exact acknowledgement and ignores delayed reports from an earlier handoff generation. If the TV rejects a stale command, `queue_conflict` makes the phone reassert its complete current snapshot under a fresh `sessionId`. The shared protocol is version 2; mobile and TV must be updated together.
     - **Online items (Song, Podcast, Video, Music Video, Live) are sent identity-only** (`id` + `type`, and `pid` when the queue ID is namespaced). The TV resolves metadata for every queue row through shared Core repositories: a fresh Room record is reused, and the repository fetches from the existing API when the cache is missing/stale. The current item is resolved through its normal playback path; remaining rows are enriched asynchronously without starting playback. A failed lookup leaves that row in place with an ID fallback and content placeholder; it must not blank or discard the rest of the queue.
     - Queues containing phone-local items (ID starting with `device:`) are handed off too: `QueueCodec.encode` receives a URL mapper (`TvLink.resolveUrl` → `LocalMediaServer.urlFor`) that replaces each `content://` / file source with a token URL bound to the TV's IP. Only those rows carry a `live` stream block. Items added later (`add`) are mapped the same way.
  2. **Item by item**: used only when the queue cannot be handed off (or the item is played outside a queue). The phone owns the queue and sends one item at a time (`load`); end-of-item, skip and failure events return to the phone.
- **Volume and mute:** while connected to a Hamrahang TV, the "Play on" list shows the same volume slider and Mute / Unmute controls used for DLNA. The phone sends `volume` (0–100) and `mute`; the TV applies them to system media volume (`STREAM_MUSIC`) and replies with `volume_state`.
- If the "Play on" list finds no Hamrahang TV after a short search, it shows a hint that the Hamrahang TV app must be open (or keep-alive running) on the same Wi-Fi.

#### Connection lifecycle and reconnect safety

The following rules are normative for the mobile controller and apply to every Hamrahang TV connection attempt:

- Every connection attempt receives a monotonically increasing generation. A newer attempt supersedes every older in-flight attempt and any previously authenticated TV session.
- Each TCP connection is represented by its own session object. The session owns its socket, reader, writer, sender executor, and pairing-input queue. Pairing input must not be stored in a process-wide queue shared by attempts.
- Any asynchronous callback or posted UI/router operation from a connection attempt must verify that its generation and session are still current before changing UI state, publishing a connected target, or completing the attempt. In particular, stale pairing-code prompts and completion callbacks must not affect a newer attempt.
- Superseding or closing a session cancels its pairing wait promptly. Pairing waits must poll in bounded intervals and re-check session ownership; they must not keep an obsolete attempt alive until the full code-entry timeout expires.
- A TV is not activated in `RemotePlaybackRouter` until its authentication exchange has completed and the session is ready. When replacing a target, the previous Hamrahang TV router label is cleared for the new generation before the replacement attempt proceeds.
- Cleanup is session-scoped: an old reader loop, sender failure, timeout, or teardown may close only that session's resources. It must not clear, deactivate, or otherwise mutate a newer session or its router state.
- If a replacement attempt fails or is cancelled, the router must be left in a consistent inactive state for this target and another connection attempt must be possible. A normal target replacement remains silent: it must not resume phone-local playback merely because the previous TV was replaced.

Implementation reference: `remote/TvLink.kt` (generation ownership, per-session resources and pairing queue, guarded callbacks, bounded pairing polling, and session-scoped cleanup); `cast/RemotePlaybackRouter.kt` (single active remote target).

### 35.4 Streaming phone-local files

- `remote/LocalMediaServer.kt` is a small HTTP server that exposes a `content://` item (or a file inside the app's own cache/files directories) at `http://<phone-ip>:<port>/m/<token>[.ext]`. It supports `GET`/`HEAD` and byte ranges, and sends `Access-Control-Allow-Origin: *`.
- Each item gets an unguessable 128-bit token. For a Hamrahang TV target the token is bound to the TV's IP address and other addresses receive 403; for Cast the address is not restricted. At most 2000 tokens are kept (least recently used are dropped first); a handed-off queue gets one token per local item and per cached artwork. The server is stopped, and all tokens are discarded, when no remote target is active.
- `RemotePlayback.resolveUrl` decides what the target can fetch: network URLs pass through; `content://` and cached artwork are served through the media server. Arbitrary file paths are never served.
- Chromecast limits apply to Cast (supported formats, the Default Media Receiver). Phone-local files over a VPN on the phone may be unreachable if the VPN does not bypass local traffic (not handled).

### 35.5 Keeping the session alive

- `cast/RemoteSessionService.kt` is a foreground service of type `mediaPlayback`, started by `RemotePlaybackRouter.activate` and stopped by `deactivate`. It holds a partial wake lock (maximum 6 hours) and a Wi-Fi lock, and shows a notification with a Disconnect action. If Android refuses to start it (background restrictions), the session continues without it.

### 35.6 Dependencies, permissions, and privacy

- Dependencies added for this feature (explicitly requested): `com.google.android.gms:play-services-cast-framework` 22.3.1 and `androidx.mediarouter:mediarouter` 1.7.0, declared in `android/gradle/libs.versions.toml`. Do not change their versions without approval.
- Manifest: `ACCESS_WIFI_STATE`, `CHANGE_WIFI_MULTICAST_STATE`, the Cast `OPTIONS_PROVIDER_CLASS_NAME` meta-data, and the `RemoteSessionService` service (`foregroundServiceType="mediaPlayback"`, not exported).
- No new data is sent to Hamrahang servers. Item URLs and queue identity go only to the selected local or Cast device; with Cast, the item URL is also seen by the Cast receiver. Queue data sent to a Hamrahang TV for online media is identity-only (`id` / `type` / optional `pid`); phone-local rows may include short-lived LAN stream URLs. Update the store Data Safety answers when the policy text is published.
- Android versions that add a local-network permission may require a runtime request for discovery; this is not implemented.

### 35.7 Shared-code hooks

- `core`: `RemotePlayback`, `QueueCommand`, `ReceiverEvents` (`player/RemotePlayback.kt`); `PlayerManager` routes playback to `remote` (`routedRemote`, `queueHandedOff`) while the mobile `PlaybackManager` remains the logical queue owner; `PlaybackSession.sessionId` and `queueRevision` scope every handoff, command and TV state report; `PlaybackManager` mirrors only same-session, non-stale TV reports and resolves every TV queue row through Core repositories; `remote/QueueCodec.kt` encodes the session and revision.
- The TV app never sets `PlayerManager.remote`, so TV playback behavior is unchanged except while a phone controls it (see the TV policy).

### 35.8 Code reference

| File | Role |
|---|---|
| `android/app-mobile/src/main/java/ir/hamrahang/app/cast/RemotePlaybackRouter.kt` | Active target selection, `RemoteTarget`, forwarding. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/cast/CastBridge.kt` | Google Cast target. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/cast/CastOptionsProvider.kt` | Cast options and receiver ID. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/cast/RemotePicker.kt` | Unified "Play on" list, pairing code dialog, volume/mute UI for TV and DLNA. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/cast/RemoteSessionService.kt` | Foreground service, locks, notification. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/remote/TvLink.kt` | Hamrahang TV controller: connect, pair, commands, mirroring, volume/mute. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/remote/TvDiscovery.kt` | NSD discovery of TVs. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/remote/LocalMediaServer.kt` | LAN HTTP server for phone-local files. |
| `android/app-mobile/src/main/java/ir/hamrahang/app/remote/DlnaLink.kt`, `DlnaDiscovery.kt`, `LanHttp.kt` | DLNA renderer target, SSDP discovery, plain-HTTP LAN client. |
| `android/core/src/main/java/ir/hamrahang/tv/remote/RemoteProtocol.kt` | Shared wire protocol and crypto (including volume / mute / volume_state). |
| `android/core/src/main/java/ir/hamrahang/tv/remote/QueueCodec.kt` | Queue serialization (identity-only online; mapped streams for phone-local), including session identity and revision. |
| `android/core/src/main/java/ir/hamrahang/tv/ui/playback/PlaybackSession.kt` | Stable logical queue `sessionId` and monotonic `queueRevision`. |
| `android/core/src/main/java/ir/hamrahang/tv/ui/playback/PlaybackManager.kt` | Phone-side queue authority/mirroring and TV-side asynchronous metadata enrichment for all queue rows. |
| `android/core/src/main/java/ir/hamrahang/tv/player/RemotePlayback.kt` | Remote target interface and queue commands. |

TV-side receiver, keep-alive and boot: see section 8 of `docs/ANDROID_TV_GLOBAL_POLICY.md`.

### 35.9 Acceptance criteria

1. With a Cast device, an online item plays on the device, pause/seek/next work, and disconnecting resumes on the phone from the same position.
2. With a paired Hamrahang TV, starting or continuing a queue hands it to the TV; next, previous, shuffle, repeat, removal, reordering and More work on the TV, and the phone shows the same current item. Online items are sent identity-only; the TV resolves media (including Live) itself.
3. A queue containing phone-local files is handed to the TV like an online queue (queue list, More, shuffle, repeat, removal, reordering work), and the files are served only to the connected TV. If the phone disconnects, local items stop on the TV and playback resumes on the phone.
4. While connected to a Hamrahang TV, volume and mute in "Play on" change the TV system media volume and stay in sync via `volume_state`.
5. The session survives the phone screen turning off (foreground service notification visible).
6. Switching between Cast and a TV, or between two TVs, ends the previous target without resuming on the phone.
7. Turning off Wi-Fi or stopping the TV receiver process ends the session and resumes local playback.
8. Start a connection to TV A, then replace it with TV B: once B authenticates, only B is the active remote target; A is ended and phone-local playback is not resumed during the replacement.
9. Start a connection attempt and then supersede or cancel it: any delayed pairing prompt or completion callback from the old generation is ignored, and the pairing wait exits promptly rather than waiting for its full timeout.
10. End or fail an older session after a newer session has become current: the older session closes only its own resources and cannot clear the newer session, deactivate its router target, or overwrite its connected label.
11. If connecting to a replacement TV fails or pairing is cancelled, the target state is clean and the user can start another connection attempt (including reconnecting to the previous TV).
12. A queue handoff carries a stable session ID and revision. The TV rejects stale or cross-session queue commands; the phone ignores stale or cross-session `now` / `order` / `mode` reports.
13. After a disconnect, reconnecting to the same TV re-sends the phone's current queue snapshot. Any TV-only queue changes made while disconnected are replaced by the phone's current queue.
14. Every identity-only online row in a handed-off TV queue resolves its title, artists and artwork from Room/API without requiring the user to visit that item first. Metadata loading does not change order, current item or playback; one failed lookup does not remove other rows.

### 35.10 DLNA / UPnP renderers (non-Android TVs)

- Purpose: reach TVs that have neither Cast nor the Hamrahang TV app (many Samsung, LG and older smart TVs). Status: implemented in source and exercised on the devices listed in `docs/CAST_AND_REMOTE_PLAYBACK.md`; compatibility still differs a lot between TV models.
- Discovery (`DlnaDiscovery`): SSDP `M-SEARCH` over UDP multicast for `MediaRenderer:1`, repeated every few seconds only while the picker is open (reference-counted, with a Wi-Fi multicast lock). The device description XML is read over plain HTTP and only renderers that expose an `AVTransport` service are listed. External XML entities and DOCTYPE are disabled when parsing.
- Control (`DlnaLink`): UPnP SOAP actions `SetAVTransportURI` (with DIDL-Lite metadata), `Play`, `Pause`, `Stop`, `Seek` (`REL_TIME`), `GetTransportInfo` and `GetPositionInfo`. The phone polls the renderer every second to follow state and progress, and treats `STOPPED`/`NO_MEDIA_PRESENT` after playing as the end of the item when near the end, when `TrackURI` is empty, or when duration was unknown but position had already advanced. Six failed polls in a row end the session and resume playback on the phone.
- There is **no queue on the TV**: `handOffQueue` stays false, the phone owns the queue and sends one item at a time. Seeking to the saved position happens after the TV reports `PLAYING`.
- **Seek support detection:** after each `Seek`, up to two subsequent polls check whether the reported position moved toward the target (within a few seconds of tolerance). If it does not, or the SOAP call fails, `supportsSeek` becomes false for the rest of the session and further seeks are skipped. This covers renderers that accept the action but ignore it (for example the LG BP440 in the test table).
- **Next-item preload:** when the next item is predictable (no shuffle, not Repeat One) and its stream is known without the server (phone-local files and other ready-made streams), the phone sends it with `SetNextAVTransportURI`. The TV can then continue without a gap and its own Next button works. If the poll shows the TV moved to the preloaded item (`TrackURI`), the phone follows with `PlaybackManager.syncRemoteIndex` and the following `load()` of the same URL is skipped. If the TV rejects the action, preloading is turned off for the session and each item is sent at its end as before. Online items and shuffle always use the plain one-item path. `PlaybackManager.peekNextItem()` provides the next item without side effects.
- A Stop pressed on the TV in the middle of an item is shown as paused on the phone instead of skipping to the next item.
- **Volume:** when the renderer exposes `RenderingControl`, the picker shows a volume slider (`SetVolume` / `GetVolume`, master channel, 0–100, coalesced).
- **Mute:** when `GetMute` succeeds at connect, `supportsMute` is true and the picker shows a Mute / Unmute row (`SetMute`, master channel, DesiredMute 0/1). If the service is missing, the row is hidden.
- **Samsung-style compatibility:** `LocalMediaServer` sends `transferMode.dlna.org: Streaming` and `contentFeatures.dlna.org`, and the DIDL `protocolInfo` carries the same DLNA flags (`DlnaProfile`). Named profiles are used for common MIME types (MP3, AAC_ISO for AAC/M4A, FLAC, LPCM for WAV, and a conservative AVC_MP4 baseline for progressive MP4); other formats get the generic flags only. This was added for TVs that refuse files they play from USB; after the original headers + MP3 profile, the Samsung UA46D5500 that failed before played a phone-local file (see `docs/CAST_AND_REMOTE_PLAYBACK.md`).
- Phone-local files use `LocalMediaServer` without IP binding (some TVs fetch from several connections); the unguessable token is the only protection, and anyone on the same network who learns a URL can read that file while the session is active.
- Plain HTTP is done through a small raw-socket client (`LanHttp`) instead of enabling cleartext traffic for the whole app. Only `http://` LAN addresses are accepted.
- DLNA has no pairing or authentication: any device on the network can control the same renderer. Do not describe it as private or secure. No new permissions or dependencies were added.
- **Previous:** when `TrackURI` changes to a URL recorded earlier in the session, the phone follows with `PlaybackManager.syncRemoteIndex` (TV Previous when the renderer actually changes track URI).
- **ContentDirectory (queue list) — implemented, currently disabled; needs help:** code lives in `remote/DlnaMediaServer.kt` and is still wired from `DlnaLink`, but `DlnaMediaServer.ENABLED` is **false** so the server does not start. Intended behavior when enabled: while a DLNA Play-on session is active, advertise a minimal MediaServer friendly-named "Hamrahang Queue" with a `queue` container from `PlaybackManager.queueSnapshot()` for the TV’s own DLNA/media browser (browse-only; phone stays the Play on controller; not full DMS library browsing and not Hamrahang-style queue handoff).
  - **Current problem (tested TCL Android TV and Samsung):** the server does not appear next to a PC share under Source / Media Share / network media. Opening that TV browser usually means leaving the in-player UI; even without an explicit Disconnect, the Play-on session is often lost and the server (which only lives for the session) stops with it. A Windows PC share stays visible because it is a durable network server independent of the current renderer session.
  - **Needs help:** reliable SSDP/DMS discovery on real TVs while Play on stays alive, and/or a lifecycle that does not die when the user opens the TV’s media-browser UI. Do not remove the code; turn `ENABLED` back on only after a verified fix and update this note and `docs/CAST_AND_REMOTE_PLAYBACK.md`.
- Not supported: controlled queue UI on the TV (Hamrahang TV style), subtitles, AirPlay (no supported sender API on Android).
- **Online vs local (device tests):** the phone sends online item URLs for the renderer to fetch; it does not proxy them. Recorded in `docs/CAST_AND_REMOTE_PLAYBACK.md`: TCL C755 plays online and phone-local; Samsung UA46D5500 plays phone-local only (online failed on the same LAN with internet). Treat online DLNA as best-effort per renderer.
- **Artwork on the TV:** DIDL-Lite includes `upnp:albumArtURI` when a resolvable art URL exists (CDN HTTPS or `LocalMediaServer` for local cache files). On tested TCL C755 and Samsung UA46D5500 the TV did not display cover art for local or online Play-on items; treat on-TV artwork as unsupported on those renderers unless a future device proves otherwise.
- Acceptance: a DLNA TV appears under "Other TVs (DLNA)"; an online item and a phone-local file play on it; pause and resume work; seek works when the renderer supports it and is otherwise disabled for the session after detection; mute works when `GetMute` is available; the end of an item starts the next phone queue item; when the renderer switches to a previous session URL the phone queue follows; disconnecting resumes on the phone from the last position. ContentDirectory queue advertise is out of acceptance while `DlnaMediaServer.ENABLED` is false (see needs-help note above).


## 36. Mobile-wide pagination

- Pagination is a shared mobile capability used only by content lists that actually need incremental loading. Search and API-backed Home See All lists use the same persisted Auto/Manual preference, default OFF (Manual). The setting belongs to mobile Settings and must not be duplicated per screen or per repository. It does not impose pagination on local, fully available collections.
- The global page size is 20 visible content cards. APIs may read one extra row to calculate `has_more`, but that look-ahead row is never displayed as content and never advances the visible page count.
- Manual mode displays one final synthetic More item only when another page exists and no request is active. Selecting it requests exactly the next page for the current section/type. Auto mode hides the synthetic item and requests the next page near the end of the list.
- `has_more` is authoritative. Remove More and stop automatic requests when it is false. Do not infer more pages from a full page alone.
- Keep pagination state independent for each source/section: current page, `has_more`, and loading guard. Merge by stable content ID, preserve source/API ordering, prevent duplicate concurrent requests, and keep existing content visible if a page request fails.
- Search All remains a preview-only view (five cards per category) and is never paginated. Category tabs use the global 20-card page size.
- Home See All applies the shared 20-item Auto/Manual contract only to the API-backed sections listed below. Local sources are loaded from their existing local repositories/Room data and remain complete, ordered lists: they do not use page state, synthetic More items, automatic load-on-scroll, or API requests for continuation. Do not add pagination to local sources merely to make every See All screen behave identically; the purpose of this pagination rollout is to limit remote/API result loading.
- API-backed Home rollout: Top Songs, Latest Songs, Top Music Videos, Latest Music Videos, Artists, Videos, and Latest Albums use the same source-aware See All paging engine. Each section calls its own endpoint/action and applies any media-type filter on the server before LIMIT/OFFSET. Keep the existing API ordering and stable section IDs; do not copy pagination logic into individual screens.
- On each HomeViewModel startup refresh, the initial Home feed requests run independently. Latest Songs loads page 1 from `/song/latest?t=song`; Latest Podcasts refreshes the dedicated `/song/latest?t=podcast` feed into Podcast Room; Videos loads page 1 from `/video/latest?t=video` into Video Room. Keep these startup requests active so all three Home sections are initially populated from their own typed feeds.
- Latest Podcasts are displayed from Room as a complete local collection after the startup refresh. They remain non-paginated: no page state, synthetic More item, or automatic load-on-scroll. History, favorites, playlists, and followed Live remain local/user-specific sources and must not be fetched from unrelated public feed endpoints.

### 36.1 Home feed media-type contract

- Song and Podcast share the backend `song` table. For both `/song/top` and `/song/latest`, send `t=song` for Songs or `t=podcast` for Podcasts. If `t` is omitted, the API defaults to `song`.
- Video and MusicVideo share the backend `video` table. For both `/video/top` and `/video/latest`, send `t=musicvideo` for Music Videos or `t=video` for regular Videos. If `t` is omitted, the API defaults to `musicvideo`. The legacy `type` parameter remains accepted as a compatibility alias when `t` is absent.
- The backend must apply the selected media-type predicate in SQL before ordering and before `LIMIT/OFFSET`; never fetch a mixed page and filter it in the Android client.
- Keep storage routing independent: Song results sync to the Song Room table, Podcast results to Podcast Room, MusicVideo results to MusicVideo Room, and regular Video results to Video Room. Do not mix the shared backend table with the local Room table identity.
- This contract applies to Top and Latest actions. Do not change the behavior of other actions such as Promoted as part of this type-filter rollout.


## 37. Shared Genre, Mode and content-language taxonomy cache

- Genre, Mode and Language options are server-owned datasets. Do not hardcode their lists in Android modules.
- Shared implementation belongs in `:core`; both mobile and TV use the same `TaxonomyRepository` and Room schema, while each app retains its own independent `hamrahang.db` because the application IDs are separate.
- Room schema version 40 adds only `taxonomy_cache(key, data, lastFetchedAt)`. Keep the complete API JSON response for each key (`genre`, `mode`, `language`) so future metadata is not discarded. Do not add a dedicated Language table.
- Each dataset has its own 30-day TTL measured from the last successful non-empty API response. Refresh missing/expired datasets independently in the background at app startup.
- A valid cached dataset is used immediately. When expired, retain and keep using the old value while requesting a replacement. A failed, empty, or malformed response must not delete cached data or advance its timestamp. Do not block app startup or local content use on taxonomy availability.
- `TaxonomyRepository.clearCache()` deletes only these three taxonomy entries. It must never clear Room content, playlists, favorites, playback history, search history, or account data. Any app-level Clear Cache action must call this method in addition to its own explicitly requested cache scope.
- App UI locale (`fa` / `en`) and content-language preference are separate settings. Content language is a future query-ranking preference, not a strict filter: same-language content should rank earlier while other languages remain eligible. Do not send an invented API parameter until the backend contract is implemented.
- Current endpoints: `?_qjs=gnr`, `?_qjs=mod`, and `?_qjs=lan`. Use the production API host and the existing Retrofit client.
- Search requests forward the stored Bearer token through the shared Retrofit API contract. The Backend uses the authenticated account's combined Favorites + History affinity: text relevance (exact title, prefix, other match) remains the first ordering key and Genre affinity is applied only within the same relevance group; Genre-only browsing uses Genre affinity first and the existing date order second. When the selected taxonomy is Mode, direct Mode affinity is used (exact assignments only, no parent/child propagation). For both taxonomies, an item's score is the maximum applicable assignment score, never a sum over tag count.
- For guests, Mobile and TV load both Genre and Mode profile maps from local Room and rank results in Core without sending guest item IDs, scores or profile data to the Backend. Text searches retain exact/prefix/other relevance groups and use Genre affinity only inside each group; Genre browsing uses the strongest affinity among tags in the selected root and recursive descendants; Mode browsing uses exact Mode assignments and direct Mode affinity. Guest Favorites include supported media, Album, Artist, Live and Playlist entries. A favorited Playlist contributes once as one Favorite: Core derives its Genre/Mode tags from the supported media currently cached in that playlist, combines those tags, and does not count every contained track as a separate Favorite. Missing playlist/item cache entries contribute no signal. As additional pages arrive, Core re-ranks the cumulative loaded result set while preserving the original order for equal scores. This local ranking is necessarily limited to results loaded so far; it does not change server-side eligibility or pagination.
- Search supports optional ID-based taxonomy parameters `tax=genre|mode` and `tax_id=<positive ID>` alongside the existing `?_qjs=ep&p=search` contract. They must be supplied together. Genre card selection additionally sends `tax_scope=tree` so Backend includes all recursive descendants; Mode keeps exact-ID filtering. An empty `q1` is valid only when a valid taxonomy filter is present. Filtering is performed against `item2genre`, `artist2genre`, or `item2mode`; do not implement client-side title matching as a substitute. See [Web App Policy — Genre Discovery and Search Ranking](webapp_policy.md#genre-discovery-and-search-ranking).
- Search discovery displays up to 10 Genre cards followed by up to 10 Mode cards. The reason for inclusion, administrator priority, global baseline, Locale tie-breaker and combined Favorites + History personalization are defined only in [Web App Policy — Genre Discovery and Search Ranking](webapp_policy.md#genre-discovery-and-search-ranking). Android must consume the server-owned taxonomy metadata and shared Core ranking implementation; do not hardcode a client list or independently redefine ranking. The Core palette assigns colors deterministically from the stable slug/ID, independent of server order. Mobile renders 2 columns in portrait and 5 columns in landscape; each section therefore occupies five rows or two rows respectively. Cards use Mobile-owned rectangular styling.
- Validate the current Room migration 40→41 and build both `:app-mobile` and `:app-tv` after shared-code changes; do not use destructive migration.


- The explicit local cleanup action is `TaxonomyRepository.clearCacheAndRefresh()`: it clears only the three taxonomy rows and immediately refetches them. Mobile exposes it in the existing More → Clear options surface; TV exposes it as `clean_taxonomy` in Settings → General. It must not be combined with history, favorites, playlist, or content deletion.


### 37.1 Mobile Search discovery while typing

- The mobile Search screen remains the Genre/Mode discovery surface while the user types. Typing must not hide, collapse, or replace either taxonomy section; the sections remain visible until the user submits a text query or selects a taxonomy option and navigates to its results screen.
- Typing filters only the locally stored search-history terms and the related history presentation (header, list, and empty-history hint). It does not execute a search request or change the current Search destination.
- Pressing Back may dismiss the keyboard while retaining the typed text in the Search input. This existing behavior must remain intact; it must not be coupled to hiding or restoring taxonomy sections.


### 37.2 Shared mobile Search section-title presentation

- Search discovery section titles (Genre and Mode) must use the same typography component as the category headers shown in the Search results All tab. The shared view is `android/app-mobile/src/main/res/layout/view_search_section_title.xml`; both `item_search_category.xml` and `TaxonomyDiscoveryView` must consume it rather than defining separate title typography.
- Keep the title text appearance theme-driven through `?attr/textAppearanceTitleMedium` and bold, so both surfaces remain visually consistent when the app theme changes. Do not hardcode a separate text size or color for taxonomy section titles.
- This shared title component applies to Search's All-tab category headers and the Search discovery Genre/Mode headers. It does not redefine the distinct Home feed section-header style.

### 37.3 Shared Genre relationship metadata in Core

- The Core `TaxonomyOption` model is the sole Android representation of server-owned Genre/Mode options. It exposes `languageCodes` from `data.lan` and direct `parentIds` from `data.gnr.parent`; absent or empty arrays remain empty and must not be replaced with client-authored mappings.
- Only Genre uses `data.gnr.parent`. Mode remains a separate flat taxonomy unless the server later defines an explicit Mode relationship contract.
- `TaxonomyRelations` in `:core` is the shared source for direct parents, direct children, ancestors, descendants, complete family membership and explicit language-scope lookup. Mobile and TV must call these helpers instead of rebuilding graph traversal or maintaining local parent/child tables.
- Parent IDs are direct semantic containment links, not similarity, popularity, recommendation weights or ranking. Multiple direct parents are supported. Unknown parent IDs are ignored when resolving objects; cycles must not cause infinite traversal.
- `TaxonomyRelations.forLanguage` applies only explicit Genre language scope: an empty `languageCodes` list remains eligible for all languages. This helper is not a content-language preference/ranking implementation and must not be used to hide otherwise eligible media.
- Keep the original API JSON in the existing taxonomy cache. This model extension requires no Room schema change, migration, new endpoint or API parameter.
- Genre Discover cards may include specific child Genres when the shared ranking policy selects them; do not add a family browser, subgenre page or child-card navigation. Selecting any Genre searches that Genre and all recursive descendants on the Backend, while preserving the selected root as the visible filter. Ranking and the reason a Genre appears must follow [Web App Policy — Genre Discovery and Search Ranking](webapp_policy.md#genre-discovery-and-search-ranking).
- After shared Core changes, build both `:app-mobile` and `:app-tv`; preserve their separate presentation and navigation policies.


### 37.4 Shared Genre discovery and ranking contract

- The canonical algorithm, combined Favorites + History affinity, global baseline, app-Locale tie-breaker, administrator pinning and Genre/Mode result-ranking behavior are defined in [Web App Policy — Genre Discovery and Search Ranking](webapp_policy.md#genre-discovery-and-search-ranking). This policy is the source of truth; Android policies must reference it rather than duplicate its formula.
- Mobile and TV share ranking implementation in Core. Keep UI rendering app-specific, but do not implement separate ranking rules in either app.
- The shared ordering implementation is `android/core/src/main/java/ir/hamrahang/tv/data/taxonomy/TaxonomyDiscoveryRanker.kt`. It owns administrator pin ordering, the independent 10-card section limit, Genre branch diversity and ordering hysteresis. No more than 3 visible Genre cards may belong to the same top-level Genre branch; this cap includes pinned cards, while pinned cards retain their relative admin priority. Genre records with multiple parent paths count against every root branch. Mode is flat and has no branch cap. Signal acquisition must remain in Core and must use the active profile's existing Favorites/History plus the backend's real popularity data; UI modules may not supply invented scores.
- Core applies 10% hysteresis to the previous automatic ordering. A candidate may pass an incumbent only when the first differing numeric signal (combined personal affinity, then all-time popularity) is at least 10% greater; any positive score may pass a zero score. Locale and stable ID are tie-breakers for new candidates, not reasons to reorder an established pair. The previous visible automatic order is persisted in app-private SharedPreferences, separately by active account (or guest profile), taxonomy and interface locale; ordering must never leak across account switches. Manual pins remain first by admin priority and are not subject to automatic-order hysteresis.
- `TaxonomyOption.globalPopularity` is populated from the backward-compatible `popularity` field on the existing Genre/Mode API responses. `TaxonomyDiscoveryRanker` uses this value as the platform baseline unless a Core-computed signal explicitly overrides it.
- For signed-in accounts, `TaxonomyRepository.discovery()` reads the current stored access token and calls the existing authenticated UAC action `get_discovery_affinity`; the Backend computes scores from the account's existing Favorites and History. It must not trigger a second account sync or mutate local favorites/history. For signed-out users, Core computes the same independent Favorite + History signals locally from Room (`userId=0`) and never sends guest item IDs or profile data to the Backend. Session identity is determined by `AuthSessionStore.isLoggedIn`, not by whether the access token can currently be decrypted or read: if an account session exists but its access token is unavailable, return no account affinity and never fall back to the local guest profile. Only an explicitly signed-out session may use guest Room data. The guest calculation includes every locally cached favorite type with taxonomy metadata and the existing playable History types; a profile item that is not cached or has no taxonomy metadata contributes no score until its metadata is cached.
- The authenticated `get_discovery_affinity` wire contract is defined in [Web App Policy — Authenticated discovery-affinity API contract](webapp_policy.md#authenticated-discovery-affinity-api-contract): `POST /?_qjs=uac`, the standard `{ "q": { "a": "get_discovery_affinity" } }` envelope, Bearer authorization, and `genre_affinity` / `mode_affinity` objects keyed by taxonomy ID. Shared DTOs are `UacRequest` / `UacResponse` in Core. Keep PHP, Retrofit serialization and DTO field names/types synchronized with that canonical contract; errors or malformed scores mean unavailable personalization, not a valid empty profile.
- Item APIs expose assigned taxonomy IDs inside cached `meta.gnr` and `meta.mod` arrays. Core persists these in the existing JSON `meta` columns, so this metadata addition does not require a Room schema migration. Empty arrays are significant: they clear stale local assignments after an item loses all Genre or Mode relations. Artist metadata uses the same `gnr` / `mod` ID arrays. Mode is exact-only; Genre affinity propagates to ancestors by the canonical attenuation factor.
- Personalization uses the active profile's existing Favorites and History. For signed-in accounts, preserve the existing account sync; for guests, use the existing local Room profile. Do not add open-event tracking, playback-duration telemetry or a separate Android-only preference profile.
- Genre selection includes recursive descendants in one Search result flow. No family/subgenre navigation UI is permitted. Mode remains flat.
- Search result personalization is shared by Mobile and TV through `SearchCoordinator`: signed-in requests forward the account Bearer token so `h_api.php` applies account Genre affinity before pagination; signed-out requests compute Genre affinity locally from Room and re-rank loaded result pages while preserving text relevance and stable API order. If `AuthSessionStore.isLoggedIn()` is true but the access token is unavailable/unreadable, both Search ViewModels must remain on the account path, send no guest profile data, and must not fall back to local guest Favorites/History. In that exceptional case personalization may be absent until the account session is recovered; profile isolation takes priority over personalization.
- The current Search card layout, D-pad behavior, focus handling and per-section 10-card limit remain app-specific and must be preserved.


## Canonical API content-type IDs

- The backend contract in `h_api.php` and the database schema is authoritative for every Android client. Shared Core `ContentType.value` must match the server numeric IDs exactly: `SONG=0`, `PODCAST=1`, `MUSICVIDEO=2`, `VIDEO=3`, `ALBUM=4`, `ARTIST=5`, `PLAYLIST=6`, `LIVE=7`.
- Mobile and TV must not maintain separate numeric mappings, use enum ordinals, or translate to client-specific IDs when reading/writing Favorites, History, Genre/Mode relations, playlists or any other API-backed content relation.
- Room stores these same canonical IDs. The approved 40→41 migration intentionally deletes only legacy `favorites` and `playback_history` rows rather than remapping potentially misinterpreted values; after login, account-owned data must be pulled from the API again. This is a one-time, documented exception. Future migrations must inspect the old schema/data and explicitly preserve or safely rebuild affected records; never silently reinterpret stored IDs.
- String API keys (for example `song`, `podcast`, `musicvideo`) remain the preferred representation for string-based API contracts; numeric IDs are used only where the backend contract requires `item_type` / numeric content type.
