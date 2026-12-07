# Web App — Reference & Development Rules

> **Scope:** This document describes the browser web app in `ha.php` (with `main.css` and `h_api.php`). It is a modern single-page app for phone and desktop browsers. It is **not** the legacy Web TV in `index.html`.

This is the living reference for routes, playback, lyrics, local data, and shared helpers. Update it when an established behavior or storage contract changes.

Do not copy Web TV rules into this app: there is no ES5 requirement, no D-pad / `spatial_navigation.js` navigation model, and no dual base-CSS + `tv.css` layer. The Web App has its own Live routes and data flow; those must not be confused with the legacy Web TV implementation.

---

## 1. Platform

- Runtime is modern JavaScript in `ha.php` (`const` / `let`, `async`/`await`, `fetch`).
- UI shell is built in JavaScript (`CRSB`, `CRPL`, `CRDX`, and related builders). Static HTML only keeps the roots those builders fill.
- Styles live in the inline `<style>` block of `ha.php` and in `main.css`. There is no separate legacy fallback stylesheet.
- Canonical origin for pages and API: **`https://hamrahang.ir`**. Do not add another API host without an explicit decision.
- Navigation is pointer, touch, and normal browser history (`pushState` / `popstate`). Do not add a spatial-focus engine here.

---

## 2. Application structure

`chp(url)` is the router. It pushes history when a URL is given, pulls video out of the page before clearing content (`beforePageClear`), then dispatches on the first path segment.

| Path | Handler | Role |
|---|---|---|
| `/` and list paths such as `/song/top` | `CRHP` | Home and catalog lists |
| `/song/{id}`, `/album/{id}` | `CREP` | Song, podcast, or album detail |
| `/video/{id}` | `CRVP` | Video / music-video detail |
| `/artist/{id}` | `CRAP` | Artist detail |
| `/playlist/{id}` | `CRPP` | Playlist detail |
| `/search/...` | `CRSR` | Search |
| `/library/...` | `CRLP` | Library views |
| `/live` | `CRLV` | Live channel directory |
| `/live/{id}/{slug}` | `openLiveDetail` via `CRLV` | Audio Live → `CREP(id, 'live')`; video Live → `CRVP(id, 'live')`; unresolved records → `CRNF` |
| `/setting/...` | `CRSA` | Account, history, favorites, playlists, settings |
| `/pair/{token}` | `CRPair` | Device pairing |
| `/verify`, `/verify-email`, `/link-email` | `CRVerify` | Email confirm / link |
| `/reset/{token}` | `CRReset` | Password reset |
| anything else | `CRNF` | Not-found page |

Unknown catalog keys inside `CRHP` also call `CRNF`. A JSON body `{ "error": "not_found" }` from the API must not render an empty home.

### 2.1 Home

The Home section order is defined by `homeOrder` inside `CRHP`:

1. **Promoted** — loaded through `LoadPromotedHomeFeed()` from `gjs(['media', 'promoted'])`. It is a mixed carousel rendered by `CRSC(promotedItems, 'mixed', null, { aspectRatio: '16:9' })`. This first section intentionally has no section title and no `See All` link.
2. **Top Music Videos** — `SN.top_video`, rendered as music-video cards. Its section header includes `See All` linking to `/video/top`.
3. **Top Songs** — `/song/top`.
4. **New Tracks** — `/song/latest`.
5. **New Music Videos** — `/video/latest`.
6. Recently played rows, in order: Songs, Podcasts, Music Videos, Videos.
7. **Top Playlist** — followed by **Top Artist**.

Ordinary catalog and user sections render a `section-header` only when their route has a label; when the route also has an `href`, the header includes `See All`. The Promoted mixed section is the deliberate exception and must remain headerless. User rows read `SN.profile`, not a second cache. Keep this order and the Promoted/header behavior aligned with `CRHP` when either implementation or policy changes.

### 2.2 Cards and lists

- Grids: `CRGC` returns the section node; the caller appends it.
- Horizontal cards: `CRSC`.
- Track lines: `CRGL` (play state, duration, more-menu).
#### Card shape, aspect ratio, and artwork priority

Card aspect ratio is the primary rule for choosing artwork. **Choose the image by the card's requested shape, not by the content type.** If an item is rendered in a shape that is not its usual shape (for example, a Song in a 16:9 card), use that shape's image priority.

| Card shape | Artwork priority | Typical use |
|---|---|---|
| Square (`1:1`) | `meta.tmb`, then the item's own preview/placeholder icon | General-purpose card used for most content types |
| Round | Same image priority as square (`1:1`): `meta.tmb`, then the item's own preview/placeholder icon | Artists, users, and people |
| Landscape (`16:9`) | `meta.tmv` → `meta.tmb` → other available artwork fields → the item's own preview/placeholder icon | Promoted/advertising placements and music videos |
| Portrait (`9:16`) | `meta.cvr` → `meta.tmv` → `meta.tmp` → other available artwork fields → the item's own preview/placeholder icon | Primarily movies and videos |

- The selected aspect ratio controls the priority even when the item type is not the typical content type for that card shape. Do not override the shape-based priority with a content-type-based preference.
- For each shape, try the listed fields in order and use the first usable image. If none is available, show the preview icon appropriate to that item type.
- Artwork resolution continues through `resolveThumb` / `resolveThumbUrl`. Never leave an `<img>` with an empty `src`; retain the appropriate placeholder element instead.
- This aspect-ratio contract is shared across all Hamrahang clients and applies to card artwork regardless of the renderer/helper name. In the Web App it governs `CRSC` and `CRGC`. Track-line rows, including Web App `CRGL`, use a square (`1:1`) artwork area but retain their explicit fallback order: `meta.tmb` → `meta.tmv` → `meta.cvr` → the item's own preview/placeholder icon. Do not apply the general square-card two-step fallback to Track Lines; check their `tmv` and `cvr` fallbacks before the icon.
- Player spinning art is separate from card artwork and prefers `tmb`, then `tmv`, then `cvr`. Stage background prefers `art`, then `tmv`, then `tmb`.

### 2.3 Sidebar hero (desktop only)

`UHERO` fills `#hero` on hover and adds `row` on the menu. `clearHeroMenu` removes that state on navigation and when the pointer enters the menu. Hero is hidden on small screens; do not add a mobile hero flow.

Playlist hover must not invent an artist prefix on the URL. Playlist thumbs use the playlist placeholder icon when there is no image.

### 2.4 Settings

`CRSA` builds accordion sections: Profile, History, Favorites, Playlists, Settings. Paths `audio`, `video`, and `devices` fold into the Settings section. Audio and video quality lists live inside that section, not as separate pages.

### 2.5 Live

Live is a first-class route in the Web App, separate from the on-demand catalog routes. The top-level router dispatches the `live` path to `CRLV` and passes the remaining path segments through; it does not decide which Live subpage should render:

- The router calls `CRLV(LPS[2], LPS[3], done)` for every `/live...` URL. Keep Live subroute selection inside `CRLV`, not in the top-level `chp` switch.
- `CRLV(P, QS, callback)` owns a `routeMap` for Live directory routes. It resolves the first segment (`P`) against that map and uses the route configuration for its path, data request, and ID source.
- The current `latest` route is configured in `routeMap` with `fetch: ['live', 'latest']` and `SN.latest_live` as its ID list. Both `/live` and `/live/latest` render this route; `/live` is the root alias.
- A numeric `P` is treated as a channel ID and delegated by `CRLV` to `openLiveDetail(P, callback)`. That helper resolves the record when needed, then sends audio Live to `CREP(P, 'live', callback)` and video Live to `CRVP(P, 'live')`. If the record cannot be resolved or loading fails, it calls `CRNF`; there is no separate Live detail fallback renderer. The optional following segment is the descriptive slug; the numeric ID remains the record key.
- Unknown nonnumeric route keys are sent to `CRNF`. Add future Live directory pages such as `trending` or `popular` as entries in `CRLV`'s `routeMap`, rather than adding more branches to `chp`.
- `HLV` (`"/live/"`) is the single canonical base-path constant for Live directory links and channel routes. Do not hardcode `/live/` in new Web App links; use `HLV` for the directory and `liveRoute(item)` for a channel.
- `liveRoute(item)` builds `HLV + encodeURIComponent(id) + '/' + encodeURIComponent(slug)`. The slug is `item.url`, then `item.slug`, then the ID as fallback. If the item or its ID is missing, it returns `HLV`.
- `liveMediaType(item)` reads the top-level `media_type`. Only `video` is classified as video; missing or other values default to audio. Do not infer this from `meta.type`.

#### Data loading and cache

- `SN.live` is the in-memory map of Live records keyed by ID. `SN.latest_live` is the ordered list of latest Live IDs.
- `CRLV` loads the Live cache and reads cached IDs through the selected route's `getIds()` function. It uses the route's `fetch` configuration for both initial loading and background refresh; do not hardcode the Latest endpoint or `SN.latest_live` into shared route-loading logic.
- Cached records are painted first when available. Background refresh redraws only while the browser is still on the selected Live route. With no cached IDs, the page shows its loading state and requests the selected route before rendering. Failed initial loading displays the Live-specific error state.
- Records that are not fully resolved are loaded through the existing `EnsureItems('live', ids)` / `gjs(['live', 'resolve'], ...)` flow. `mergeResolvedItems` stores resolved Live records with `full: true`.
- The localStorage cache is `ha_live_cache_v1`. It stores up to 100 latest IDs and lightweight record metadata. `SaveLiveCache()` deliberately removes `sources` and resets `full` to `false`, because stream URLs may expire and must be resolved again when required. `LoadLiveCache()` restores the cached records into `SN.live` and restores the available IDs into `SN.latest_live`.

#### Grouping and cards

- Ownerless/system channels are displayed first. Their fixed sections are video (**پخش زنده تصویری**) followed by audio (**پخش زنده صوتی**).
- Owned channels are grouped by owner. Each owner retains a name and, when available, an avatar thumbnail. If an owner has both media types, separate video and audio rows are rendered under that owner.
- Live directory rows are rendered by the shared `CRSC(ids, 'live', ...)` card builder; there is no separate `CRLVCards` renderer. `CRSC` supplies the same card structure and controls used by the rest of the Web App.
- Video rows pass `{ aspectRatio: '16:9' }`; audio rows use the default square `1:1` ratio. Live video thumbnails prefer `meta.tmv`, then `meta.tmb`; Live audio thumbnails use `meta.tmb`.
- The Live SVG placeholder remains underneath the artwork when no thumbnail is available.
- `CRLV()` renders ownerless/system channels first (video, then audio), followed by owner groups. Each owner can have separate video and audio rows.
- The Library's Live favorites use the same `splitLiveMediaIds()` grouping and `CRSC(ids, 'live', null, { aspectRatio })` renderer, with separate TV Live (`16:9`) and Radio Live (`1:1`) rows. The `See All` link remains `/library/favorite/live`.
- `CRLV()` guards its initial and background redraws against route changes so a delayed Live response cannot replace another page.

#### Detail and player integration

- `openLiveDetail(id, callback)` resolves the selected channel when needed and owns the media-type dispatch: audio channels use `CREP(id, 'live', callback)`, while video channels use `CRVP(id, 'live')`. If the record cannot be resolved or loading fails, it calls `CRNF`. There is no separate Live detail fallback renderer.
- `CREP(id, 'live', callback)` is the audio Live detail renderer. It reads the resolved channel from `SN.live`, sets the Live document title, renders the shared audio-page layout, and keeps playback/favorites/menu actions typed as `live`. It does not render catalog lyrics, songs, or related videos for a Live channel. Route validation and audio/video dispatch do not belong in `CREP`; those responsibilities stay in `openLiveDetail`.
- `CRVP(id, 'live')` is the primary video Live detail renderer and provides the video-stage layout.
- Live is integrated into the app's existing queue and player infrastructure. Keep its media type distinction intact and reuse the current player / queue functions rather than creating a separate playback pipeline.
- Stream source URLs are runtime data. Do not persist them in `ha_live_cache_v1`; resolve the channel again when a cached card is opened or needs full playback data.

---

## 3. Playback

One player state object (`ensurePlayer`). Do not start a second playback pipeline.

- Playable types: `song`, `podcast`, `musicvideo`, `video`.
- `getPlayableSources(item)` is the only list the player indexes. It drops demo sources (`type === "demo"`) and rows without `url`. `nowPlaying.sourceIndex` is an index into **that** list, never into the raw `item.sources` array (download lists may still include demos).
- Manual quality change calls `PlayMediaSourceAt(index, { preserveTime: true })`.
- Automatic failover in `handleSourceFailure` must use the same `preserveTime: true` so a failed source does not restart the track at 0 when `currentTime` is already past 0.25s. A brand-new queue item still starts through `PlayPreferredSource` without preserving time.
- Quality preference is `audioQuality` or `videoQuality` from settings (`high` / `medium` / `low`), mapped onto real bitrates by `pickSourceByQuality`.
- Repeat and shuffle are settings (`repeatMode`, `shuffleMode`) plus in-memory shuffle history on the player object. The queue itself is memory-only and is cleared on a full reload.
- Previous behavior: for non-Live media, pressing Previous restarts the current item when `currentTime > 3` seconds. For `live` media, skip this restart shortcut and immediately navigate to the previous queue item through `getPrevQueueIndex()` / `playQueueAt()`. Preserve the existing shuffle-history and repeat-all behavior; if no previous queue item is available, do nothing.
- Desktop chrome is `maximum-player-desktop` (`CRDX`). Fullscreen chrome is `#player` / `#player-box` (`CRPL`). Minimize/maximize must not drop the current item.
- Owner badge on the desktop bar and `#player-owner` reads the **playable** source at `sourceIndex` (`resolveNowPlayingOwner`). Fullscreen badge shows an image only when the owner has a thumb; it has no placeholder. The desktop badge may show the download icon placeholder.
- Mini Player subtitle: for `live` items, show the channel owner's name from `item.owner.name` (fall back to the cached owner via `getOwner(owner.id)` when needed), not an artist name. For the public/system owner (`id === 0`, or the name `Hamrahang`), leave the subtitle empty; do not display `Hamrahang` as an artist or owner label. For non-Live items, keep the existing artist subtitle behavior unchanged.

---

## 4. Lyrics

`LyricsEngine` is the only lyric renderer. Callers mount a container; they do not parse LRC themselves.

- Source data is `item.lyrics[]` with `lng` and `body` (`knd` / `fmt` may mark LRC).
- Timed text uses `parseLrc`. A positive `[offset:…]` is applied in `findIndex` (timestamp + offset compared with current time).
- Untimed text uses `parsePlain`.
- `mount(el, mode, view, bindItem)`: if `bindItem` is set, that box keeps a snapshot of **that** item. It must not follow whatever the player starts next. Highlight runs only when the playing item id matches the snapshot.
- Player surfaces (`mountDefaults`, media-stage, panels) stay unbound and follow the current item.
- Views: `normal`, `line`, `focus`, `card`, plus `static` when there are no timestamps. Video playback forces the `line` view from `getMainSettings` even if the user picked another mode.
- Font size and family apply only where a mount opts into the lyric skin. Other page text keeps the default font.
- Clicks on a timed line seek only when that mount belongs to the item that is actually playing.
- Intro lines (`[intro]` … `[/intro]`) stay on player mounts and are hidden on bound page mounts.

---

## 5. Data, memory, and localStorage

`SN` is the in-memory store for the whole session. Only the keys below are written to `localStorage`. Catalog objects are **not** persisted: a reload refetches them.

`canUseLocalStorage()` probes `localStorage` once (`HAS_LOCAL`). If it throws, profile and the other writes are skipped instead of breaking the page.

### 5.1 What stays only in `SN` (lost on reload)

| Key | Contents |
|---|---|
| `SN.song`, `SN.podcast`, `SN.video`, `SN.album`, `SN.artist` | Canonical entity tables merged by `UARDB` / `gjs`. Both `video` and `musicvideo` subtypes are stored in `SN.video`; `musicvideo` remains a content type for routing, cards, favorites, history, and playlists, not a separate entity table. `full` means the detailed payload is already loaded. |
| `SN.search` | Last search result payload. |
| `SN.user` (live session) | Logged-in user after refresh. `SN.accessToken` is memory-only. |
| `SN.player` / `ensurePlayer()` | Queue, index, now-playing, shuffle history, play generation. |
| `SN.state` | `ready`, `online`. |
| `SN.config` | `home` and `api` origins. |
| `SN.live`, `SN.latest_live` | Live record map and latest Live ID list; Live metadata may also be restored from `ha_live_cache_v1`. |

List endpoints also stash id lists such as `SN.top_song` on the `SN` object. Those ids are useless after reload until the list is fetched again.

### 5.2 localStorage keys

| Key | Memory mirror | What is stored | When it is written |
|---|---|---|---|
| `ha_profile` | `SN.profile` | `favorite` (one id array per `ITEM_TYPES` entry), `playlist` (id list), `playlistEntities` (full local playlist objects), `history` (`{id, type, at}`, max 50 rows **per playable type**), `search` | `SaveProfile()` after favorite, playlist, history, or search changes |
| `ha_settings` | `SN.settings` | Audio/video quality, lyric font/mode/lang, `playerShowLyrics`, `rotatingHeader`, `keepControllerVisible`, `repeatMode`, `shuffleMode`, sleep timer, view flags | `SetSetting` → `SaveSettingsToStorage` |
| `ha_owner` | `SN.owners` | Map of source owners `{ id, name, meta.tmb }`. New ids are inserted once; existing rows are not overwritten. Id `0` is Hamrahang and is not labeled in download rows. | `saveOwnersToLocal` after `putOwnerIfNew` |
| `ha_user` | cache read by `CheckLoginStatus` | Small cached profile so the UI can paint before refresh | Login / profile update |
| `ha_rftk` | — | Refresh token. Access token is not stored here. | Login; removed on logout or rejected refresh |
| `ha_live_cache_v1` | `SN.live`, `SN.latest_live` | Up to 100 latest Live IDs and lightweight Live metadata; `sources` are excluded and cached rows are marked `full: false`. | `SaveLiveCache()` after Live list refresh / Live resolve |
| `did` | — | Stable device id created once | `GetOrCreateDeviceId` |

`LoadProfile()` fills missing favorite types with empty arrays and copies `playlistEntities` back into `SN.playlist` so local playlists survive reload. Server playlists are still loaded from the API when the user is logged in.

Logout removes `ha_rftk` and `ha_user`. It does not wipe `ha_profile`, `ha_settings`, or `ha_owner` (those are device-local, not only account data).

### 5.3 API

- JSON reads go through `gjs`. Authenticated writes go through `gja` with `Authorization: Bearer` when `SN.accessToken` is set.
- Live listing uses `gjs(['live', 'latest'])`; full channel data is loaded through `gjs(['live', 'resolve'], ...)` via `EnsureItems`. Inspect `h_api.php` and a real response before changing either action or its response contract.
- Inspect `h_api.php` and a real response before changing a query or action name.
- Do not refetch an entity that is already `full` in `SN` unless the caller passed an explicit refresh.
- Optional `meta` fields (`tmb`, `tmv`, `cvr`, `art`, `dur`, `des`, `rls`, `ncp`) must be checked before use.

### 5.5 Signed-in device management (Web App)

- The Web App exposes device management under the Settings accordion at `/setting/devices`. This is a browser-Web-App feature; do not copy Android's More bottom sheet or mobile row layout into the Web App.
- The Devices view is available only for an authenticated account. Load the current account's device sessions through the existing authenticated `_qjs=ual` action `list_devices`, using `gjl`/the established authorized request path and the stable browser installation ID from `GetOrCreateDeviceId()` as `did`. The backend identifies the account from the Bearer access token, not a user ID in the request body.
- Render the server-returned device list using `device_label`, `device_type`, `ip`, `created_at`, and `last_active` where available. Use a suitable device-type icon and safe fallbacks for missing optional fields; do not invent names, IP addresses, or activity times.
- Use the backend-provided `is_current` flag to identify the browser installation associated with the current `did`. Mark it **Current** and never offer a revoke/Sign out action for that row. The current browser session is ended through the Web App's normal account Logout flow, not from the device list.
- Other device rows may offer **Sign out**. Confirm the action, then send the target row's `did` to the authenticated `revoke_device` action. Remove a row only after the server confirms success; on failure, retain it and show a recoverable error.
- Provide a **Refresh** control in the Devices view that re-requests `list_devices` from the server and updates the same view. Preserve the page/accordion context and show loading, empty, and retryable error states.
- `list_devices` returns the account's `user_devices` records ordered by `last_active_at` descending. The current-device marker is computed by comparing each stored `device_token` with the submitted `did`. `revoke_device` deletes only the target `device_token` belonging to the authenticated account; it must not allow one account to revoke another account's device.
- Revoking another device must not clear this browser's `ha_profile`, `ha_settings`, `ha_owner`, `did`, or local playback state. Device revocation and local Clear are separate operations.
- Keep this Web App policy independent from Android Mobile and legacy Web TV. A shared backend contract does not make their screens, navigation, storage, or interaction patterns interchangeable.

### 5.4 Accounts (short)

- Email login, register, verify, forgot-password, and change-password are API actions. Confirmation mail is plain English text.
- Profile edit can set name and avatar. Avatar bytes are cropped to a square in the browser before upload.
- Adding an email to an account that already owns that email is a confirm-by-link merge, not an instant overwrite.
- User `act`: `1` normal, `2`–`5` commercial (5 = recycled row), `6` blocked, `7`–`9` admin. Document this in `h_api.php` comments if the codes change.

---

## 6. Shared helpers (web app)

Add a row when a helper’s job changes. Do not document a guess.

| Helper | Responsibility |
|---|---|
| `chp(url)` | SPA navigation and history. |
| `CRHP` / `CREP` / `CRVP` / `CRAP` / `CRPP` | Home, song/album, video, artist, playlist pages. |
| `CRNF()` | Not-found content and a control back to home. |
| `CRGC` / `CRSC` / `CRGL` | Grid, carousel card, track line. |
| `HLV` / `liveRoute` | Canonical Live base path and encoded channel URL builder. |
| `CRLV` / `openLiveDetail` / `CRVP` | Live directory, audio/video dispatch, and video Live detail. |
| `liveMediaType` / `splitLiveMediaIds` | Live media classification and audio/video grouping. |
| `liveMediaType` / `liveRoute` / `splitLiveMediaIds` | Live media classification, canonical channel route, and audio/video grouping. |
| `LoadLiveCache` / `SaveLiveCache` | Restore and persist lightweight Live metadata without expiring stream sources. |
| `resolveThumb` / `resolveThumbUrl` | Artwork key and URL. |
| `UARDB(type, list)` | Merge API rows into `SN[type]`. |
| `gjs` / `gja` | Public JSON read / authorized JSON action. |
| `LoadProfile` / `SaveProfile` | `SN.profile` ↔ `ha_profile`. |
| `UPLS` | Resolve playlist records and merge songs, videos, and Live rows into the ordered `items` timeline. |
| `addItemToPlaylist` / `removeItemFromPlaylist` | Add/remove typed playable items, including Live, and persist/sync playlist changes. |
| `GetSetting` / `SetSetting` | `SN.settings` ↔ `ha_settings`. |
| `ensureOwnersMap` / `getOwner` / `putOwnerIfNew` | `SN.owners` ↔ `ha_owner`. |
| `getPlayableSources` / `PlayMediaSourceAt` / `PlayPreferredSource` | Source list and playback. |
| `resolveNowPlayingOwner` | Owner of the source currently indexed for playback. |
| `LyricsEngine.mount` / `loadFromItem` / `sync` | Lyric parse, bind, and time sync. |
| `setPlayQueue` / `playQueueAt` | Queue and current item. |
| `UHERO` / `clearHeroMenu` | Desktop sidebar preview. |

---

## 7. Card click paths

This is the runtime map for a click on a rendered card. Hover (`UHERO`) is not part of these paths. Groups share one tree; the type list on each tree is the set of cards that take that path.

Cards are built by `CRSC` (carousel), `CRGC` (grid), and `CRGL` (track line). After a page finishes drawing, `ADE()` binds every `.item-box a`, `.artist-box a`, `.track-line a`, `.artists a`, `.artists-list a`, and `.section-header a`. The attribute `listener="true"` stops a second bind on the same node. `ADE()` always calls `preventDefault()`; for a marked playable-card artwork/title link it first checks the matching Audio/Video Auto Play preference and starts playback when enabled, otherwise it calls `chp(href)`. All unmarked links keep the normal `chp(href)` navigation path, so artist, menu, section, and other site links are not intercepted for Auto Play.

### 7.1 Open the item page

**Cards:** song, podcast, album, playlist, music video, video, artist, and Live.  
**Hit area:** artwork link and title link. Artist cards have no play button, so the whole card uses this path. A name under a card (`artists-inline` / `CRAL`) is the same path with an artist URL.

```text
click on card <a>
  └─ ADE() click listener
       └─ preventDefault()
            └─ chp(href)
                 ├─ history.pushState(href)
                 ├─ if the mobile max player is open → minimizeMaxToMini()
                 ├─ beforePageClear()          pull video out of the page stage
                 ├─ clearMainContent()         main column only; shell stays
                 └─ switch on the first path segment
                      ├─ /song/{id} or /podcast detail via CRHP
                      │    └─ CREP(id, 'song' | 'album' for /album/{id})
                      ├─ /video/{id} or /musicvideo detail via CRHP
                      │    └─ CRVP(id)
                      ├─ /artist/{id}
                      │    └─ CRAP(id)
                      ├─ /playlist/{id}
                      │    └─ CRPP(id, 'playlist')
                      ├─ /live... (all Live routes)
                      │    └─ CRLV(LPS[2], LPS[3], done)
                      │         ├─ numeric ID → openLiveDetail(id, done)
                      │         │    ├─ audio → CREP(id, 'live', done)
                      │         │    └─ video → CRVP(id, 'live')
                      │         └─ route key → CRLV routeMap (e.g. latest)
                      ├─ list URLs such as /song/top (See all on a section header)
                      │    └─ CRHP(section, query)
                      └─ unknown id / unknown list key
                           └─ CRNF()
                 └─ done()
                      ├─ song or artist detail → CHHD() sets document.title and preload thumb
                      └─ the new page calls ADE() again for its own links
```

**Result:** the main column is the item or list page. The player queue and the current track are not changed. Playback keeps running under the new page.

`CRHP` sends a numeric id to the detail renderer above. A word such as `top` or `latest` stays a list and does not open a detail page.

### 7.2 Live cards

Live directory cards and Library Live-favorite cards are both built by `CRSC(ids, 'live', ...)`; `CRLVCards` is removed and must not be reintroduced as a parallel renderer.

- A Live Video detail page is rendered by `CRVP(id, 'live')`, reusing the existing video-stage, inline playback and fullscreen-player behavior. `CRVP` resolves the record from `SN.live`/`EnsureItems` when called with `T === 'live'`; it must not send the Live ID through `resolveVideoItem`.

- `CRSC` creates the Live artwork and title anchors with `href: liveRoute(item)`. Both anchors use the normal `ADE()` navigation handler described in section 7.1; Live cards do not have a separate card-navigation listener.
- `HLV` is the canonical Live directory base path. Use `HLV` for the directory and `liveRoute(item)` for a channel URL; do not hand-build Live channel paths.
- `liveRoute(item)` returns `HLV` if the item or its ID is missing. Otherwise it builds the channel path from the encoded ID and encoded slug, using `item.url`, then `item.slug`, then the ID as fallback.
- The Live placeholder icon stays underneath the artwork when no thumbnail is available.
- Video Live cards use the `16:9` aspect ratio and prefer `meta.tmv`, then `meta.tmb`. Audio Live cards use the square `1:1` ratio and `meta.tmb`.
- The Live directory and Library favorites share this card renderer. Library favorites are split into TV Live (`16:9`) and Radio Live (`1:1`) rows; the `See All` destination remains `/library/favorite/live`.

**Artwork/title navigation:**

```text
click Live card artwork or title <a>
  └─ ADE() click listener
       └─ preventDefault() → chp(liveRoute(item))
            └─ /live/{id}/{slug} → CRLV(LPS[2], LPS[3], done)
                 └─ openLiveDetail(id, done) resolves SN.live[id] if needed
                      ├─ audio → CREP(id, 'live', done)
                      └─ video → CRVP(id, 'live')
                           missing record or load failure → CRNF()
```

### 7.3 Play from the card

**Hit area:** the play control on `CRSC`, `CRGC`, and `CRGL`. The handler calls `stopPropagation()`, so `ADE()` does not also open the page. Artist cards do not render this control.

**Playable cards:** song, podcast, music video, video, and Live.

```text
click .play
  └─ stopPropagation()
       └─ setPlayQueue(cardList, item.id, type)
            ├─ onQueueReplaced()
            ├─ normalizeQueueRows()
            ├─ keep only QUEUEABLE_TYPES
            ├─ replace the in-memory queue and redraw it (CRQT)
            ├─ same id + type + index already playing
            │    └─ TogglePlayPause()
            └─ otherwise
                 └─ playQueueAt(index)
                      └─ ensureQueueItemLoaded()
                           └─ PlayPreferredSource()
                                └─ PlayMediaSourceAt(picked index)
```

For Live cards, `CRSC` calls `setPlayQueue(ar, item.id, 'live')`. The queue list is the current Live row's IDs, and the selected channel becomes the starting item. The normal queue loading and player flow is used; Live does not have a separate playback pipeline.

**Result:** that item starts, or pauses if it was already the current row. The page does not change. The queue is the list that built the card (`ar`), starting at the clicked id.

**Collection cards:** album, playlist.

```text
click .play
  └─ stopPropagation()
       └─ playCollectionFromCard(id, 'album' | 'playlist')
            ├─ album  → ULBM(['album', id])  → e.songs
            └─ playlist → UPLS(['playlist', id]) → e.items
                 └─ setPlayQueue(children, firstChildId, 'song')
                      └─ same tree as the playable cards above
```

**Result:** the page stays. The queue becomes the album or playlist tracks and playback starts at the first child. An empty collection returns without changing the queue.

### 7.4 More menu on the card

**Cards:** every non-artist card from `CRSC`, `CRGC`, and `CRGL` (the dot control), including Live cards.

```text
click .menu / .more
  └─ CRBW(id, type)
       └─ bottom sheet for that item
            ├─ Go to {type}
            │    └─ close sheet → chp(item URL)
            │         └─ same page tree as section 7.1
            ├─ Go to artist (when the item has artists)
            │    └─ CRBW(id, type, 'art')
            └─ Download (playable types only)
                 └─ CRBW(id, type, 'don')
                      └─ renderDownloadSources()
```

For Live cards, the standard `CRBW(item.id, 'live')` sheet is rendered by `renderItemSheetMenu()`. Its Live-relevant actions are:

- **Like / Unlike:** toggles the Live favorite state.
- **Add to Queue:** adds the selected Live channel to the current queue.
- **Add to Playlist:** opens the shared playlist picker and stores the selected channel as `{ id, type: 'live' }`.
- **Remove From Playlist:** appears when the channel already belongs to one or more playlists and uses the normal typed removal flow.
- **Go to Live:** closes the sheet and calls `chp(liveRoute(item))`. It must use `liveRoute(item)`, not a separately assembled URL.
- **Share / Report:** the standard sheet actions, where available.

Live uses the same **Add to Playlist** picker and typed playlist actions as other queueable media. Live Audio and Live Video both use the single `live` item type; the record's `media_type` remains intact and determines its audio/video behavior.

**Result:** the sheet opens on top of the current page. Only a Go to action changes the route, and it reuses section 7.1. Add/Remove to Playlist updates the selected playlist without navigating or changing the active playback queue. Download does not navigate and does not change the queue.

### 7.5 Playlists containing Live

- Playlist rows use the existing typed item shape `{ id, type, position }`. Live Audio and Live Video are both stored with `type: 'live'`; do not invent separate `live_audio` or `live_video` types.
- The Live record's `media_type` distinguishes audio from video and must remain intact when resolving a playlist. Use `SN.live` and `EnsureItems('live', ids)` to resolve missing Live records; never persist expiring stream source URLs in the playlist or Live metadata cache.
- The server's existing playlist item type mapping is `live` → `7`. The existing API supports Live in add, remove, replace/sync, reorder, and full playlist retrieval. Do not add a parallel endpoint or alter the SQL schema for this feature.
- Full playlist responses expose Live records in `lives[]`, each with its original `position`. `UPLS` merges them into the same ordered `items` timeline as songs and videos.
- The playlist detail page uses `liveRoute(item)` for Live artwork/title links, the existing More sheet for item actions, and the normal queue/player pipeline for Play. Do not construct Live URLs by hand or create a separate Live playlist playback path.
- Adding/removing a Live item must update `nci` and the local Live item count (`ncl`) consistently. Duplicate detection is by the pair `(id, type)`.
- Keep Live Audio and Live Video as a single playlist content type; do not classify them as ordinary on-demand Video/Music Video items.

## 7.6 Audio and Video Auto Play settings

The Web App has two independent, user-controlled preferences in Settings:

- `audioAutoPlay` controls Song, Podcast, and Live Audio cards.
- `videoAutoPlay` controls Video, Music Video, and Live Video cards.
- Both preferences default to `false` (off), including for existing installations that do not yet have these keys. A saved value always takes precedence.
- Persist them through the existing `SN.settings` / `GetSetting` / `SetSetting` / `ha_settings` localStorage flow. Do not introduce another storage key or store catalog/media data in localStorage.
- The Audio switch belongs in the Audio quality settings pane; the Video switch belongs in the Video quality settings pane. Each switch is independent and is saved immediately when changed.

### Card-click behavior

- Only the artwork and title anchors created by `CRSC`, `CRGC`, and `CRGL` for playable media receive an Auto Play target. `ADE()` checks that target before normal SPA navigation.
- With the applicable preference **off**, artwork/title clicks retain the existing behavior and open the item's detail page. The card's explicit Play control remains unchanged and continues to use the normal queue/player pipeline.
- With the applicable preference **on**, artwork/title clicks start the selected item through the same `setPlayQueue(list, id, type)` pipeline used by the card Play control. The current card list remains the playback queue and the clicked item is the starting item. The detail page is not opened.
- Audio/video classification uses `playerKind(type, item)`; Live uses `liveMediaType(item)` so Live Audio and Live Video always follow their own preference.
- Album, Playlist, and Artist cards are not Auto Play targets. Their detail navigation and collection Play behavior remain unchanged.
- Artist-name links under cards, More menus, section links, navigation, settings, and every other unmarked link continue through normal `ADE()` navigation.
- Clicking the same item that is already playing must not rebuild its queue or pause it. If that same item is paused, the card click may resume it; if it is still loading, do not issue a second playback request.
- Changing a preference does not interrupt or retroactively change the currently playing item. It only affects later artwork/title card clicks.
- Auto Play uses the existing Web App player surface and does not force Android TV fullscreen behavior.

### Implementation map and regression checks

| Source | Responsibility |
|---|---|
| `ha.php: CreateAutoPlayToggle` | Audio/Video switches and immediate preference persistence. |
| `ha.php: SetCardAutoPlayTarget` / `TryAutoPlayCard` | Mark eligible artwork/title links and safely dispatch Auto Play. |
| `ha.php: ADE` | Intercept only marked card links; preserve normal navigation for all others. |
| `ha.php: CRSC` / `CRGC` / `CRGL` | Attach the card list, item ID, and content type to eligible artwork/title anchors. |
| `ha.php: LoadSettingsFromStorage` | Default both new preferences to off without overriding saved values. |

Acceptance:
1. A fresh install and an existing install with no saved Auto Play values show both switches off.
2. Enabling Audio Auto Play persists after reload and does not change Video Auto Play; the reverse is also true.
3. Audio Auto Play applies only to Song, Podcast, and Live Audio cards.
4. Video Auto Play applies only to Video, Music Video, and Live Video cards.
5. With a preference off, artwork/title clicks open details and do not start playback; the Play control still starts playback.
6. With a preference on, artwork/title clicks play through the card's existing queue, without opening details.
7. Clicking the already-playing item does not pause it or replace its queue; clicking the same paused item resumes it.
8. Album, Playlist, Artist, artist-name, More-menu, section, and navigation links retain their existing behavior.
9. Changing a preference does not stop or change current playback.

## 8. Change checklist

1. Name the page, helper, or API action.
2. Read the current function in `ha.php` and its callers.
3. For Live links, use `HLV` for the directory base and `liveRoute(item)` for a channel; do not hand-build `/live/{id}/{slug}`.
4. If data is involved, read `h_api.php` and one real JSON body first.
5. Keep playback on `getPlayableSources` indexes.
6. Keep page lyrics bound to their item; do not let the player overwrite them.
7. Persist only through the documented keys in sections 5 and 7.6. Do not write the catalog into `localStorage`.
8. Update this file when a route, storage key, player/lyric rule, or card click path changes.

---

## 9. Not in this document

These belong to the legacy Web TV document (`docs/webtv_policy.md`) / `index.html` and must not be treated as Web App rules:

- ES5-only syntax and XMLHttpRequest-only networking
- `spatial_navigation.js`, D-pad sections, and `tv.css` progressive enhancement
- PNG icon fallbacks for TV asset limits

The Web App's `/live` routes, `SN.live` / `SN.latest_live`, Live cache, and Live resolution flow are documented in section 2.5 above. They are distinct from the legacy Web TV implementation.

Still to document only after reading the code, not from memory: every `gjs`/`gja` action name, and the full favorite/playlist sync sequence after login.


## Genre, Mode and Language taxonomy cache

- Genre, Mode and Language lists are server-owned. Do not hardcode option lists in the Web App or CDN admin page.
- Keep the existing localStorage data keys `ha_lan` and `ha_gnr`; Mode uses `ha_mod`. Store independent successful-fetch timestamps in `ha_lan_fetched_at`, `ha_gnr_fetched_at` and `ha_mod_fetched_at`.
- Each dataset has a 30-day TTL. Hydrate any existing cache synchronously at boot; use cached values immediately even when expired, then refresh expired datasets independently in the background.
- Update a dataset and its timestamp only after a successful, non-empty response. Network errors, malformed responses and empty lists retain the old cache and timestamp.
- The API actions are `?_qjs=lan`, `?_qjs=gnr` and `?_qjs=mod`; all requests use the existing `hamrahang.ir` API bridge.
- The public Search endpoint also accepts optional `tax=genre|mode` and positive `tax_id` parameters together with `?_qjs=ep&p=search`. An empty `q1` is permitted only with a valid taxonomy filter. Filters use database IDs and the `item2genre`, `artist2genre` and `item2mode` relations; never filter by display-name text.
- `clearTaxonomyCache()` removes only these three datasets and their timestamps. It must not clear `ha_profile`, user history, favorites, playlists or other local data. The existing app Clear Cache action must invoke it when taxonomy data is in scope.
- Content-language preference is distinct from the interface locale. Its future search behavior is ranking preference, not exclusion of other languages; do not invent a request parameter before the API contract exists.


- The CDN Admin SPA (`index.php`) has a separate **Taxonomy Management** view for both Genre and Mood / Mode. It is restricted to full administrators (act 9+); the content editor's Genre / Mode chips remain assignment controls, not taxonomy CRUD.
- Taxonomy records can be created and edited (global name, slug, translated `data.names`, active state, Genre `data.lan`, Genre `data.gnr.parent`, and shared `data.discovery.enabled` / `data.discovery.priority`). The management list includes inactive records so they can be reactivated or maintained. Slugs are lowercase ASCII letters / digits with single hyphen separators and must remain unique within their own taxonomy table. The editor must preserve metadata keys it does not own.
- Deactivation is a soft operation: it hides the record from the public taxonomy and assignment lists but does not delete relation rows. Full item details must continue returning already-assigned inactive Genre / Mode records, mark them inactive, and show them as removable chips. Saving an item must preserve an inactive relation unless the administrator explicitly removes that chip. New Mode assignments accept active records only; existing inactive Mode assignments are retained by `SyncItemModes`.
- Hard deletion is allowed only when the record has no relations. Genre checks both `item2genre` and `artist2genre`; Mode checks `item2mode`. When a record is still assigned, the API rejects deletion and directs the administrator to deactivate it instead.
- Taxonomy management API actions travel through the existing authenticated `_qjs=adm` bridge. Both the CDN gateway and backend enforce act 9+; do not rely on client-side hiding as authorization.
- Saving or deleting a taxonomy record refreshes the CDN admin browser's own taxonomy cache. It cannot remotely clear Android device databases; Mobile and TV clients receive the change on their next successful taxonomy refresh (30-day expiry) or when their local **Clear taxonomy** action is used.
- In the CDN Admin SPA (`index.php`), the item editor exposes **Refresh Genre, Mode and Language lists**. This action removes only the three taxonomy cache envelopes/timestamps and immediately fetches all three endpoints again; it must preserve `ha_profile` and all content drafts.
- The admin editor offers Mode chips alongside Genre chips. Both are multi-select and submit their selected IDs in `modes` / `gnr`; Mode assignments are stored in `item2mode`. Mode options remain server-managed through the Mode API dataset; do not hardcode a separate client list.

- The system-playlist editor also exposes the same Mode picker. Playlist Mode relations use `item_type=6` in `item2mode`; both create and update must replace the relation set only when the `modes` payload key is present. The full playlist detail response returns its active Mode assignments.

## Genre Discovery and Search Ranking

This section is the canonical product and data contract for Genre discovery ranking across Hamrahang clients. Mobile, Android TV and Web TV policies must reference this section for ranking, priority and the reason a Genre or Mode card is shown; they must not reproduce or independently redefine this algorithm.

### Admin-controlled Discover priority

- Genre and Mode records keep discovery controls inside their existing taxonomy data JSON. No new taxonomy table or relation table is introduced.
- The metadata shape is:
  {
    "discovery": {
      "enabled": true,
      "priority": 10
    }
  }
- discovery.enabled=true manually pins an active record into its own Discover section. Inactive records are never displayed, even if pinned. Lower positive priority numbers are shown first; equal priorities are resolved deterministically by taxonomy ID. Disabled or absent discovery metadata does not make a record inactive; it simply leaves the record in the automatic candidate pool.
- Genre and Mode have independent limits of 10 cards. Enabled manual entries are placed first, up to the section limit; remaining slots are filled by the automatic ranking. If more than 10 active entries are pinned, only the first 10 by priority are displayed.
- Full administrators (act 9+) manage this flag and priority in the CDN Admin SPA index.php → Taxonomy. The same editor owns translated names, Genre language scope and Genre parent IDs. Saving any one of these fields must merge only the fields owned by the editor and preserve all other keys in data.
- Priority is an explicit administrator override, not a popularity score. It must not be inferred from slug, display name, database insertion order or a client-side hardcoded list.

### Automatic ranking and user personalization

After manually pinned entries, automatic Genre and Mode candidates use the following shared personalization model.

#### Sources of user interest

- Personalization uses **both the user's active Favorites and existing playback History**. History alone is not a complete interest profile.
- For authenticated users, use the account's existing `user_favorites` and `user_history` data. For signed-out users, use the active local profile already maintained by the client (`ha_profile` in Web App and the existing local Room profile on Android). Do not create a parallel preference store.
- Existing account synchronization remains authoritative for signed-in cross-client continuity. Local guest data remains device-local until the existing sign-in synchronization flow merges it; never mix data belonging to different accounts.
- Favorites are explicit, persistent positive signals: an item contributes while it remains favorited, without an artificial time decay. Removing it removes that contribution.
- History is an implicit consumption signal. Use the existing retained History only; do not introduce open-event telemetry, play-duration tracking, consumption-duration events, pause, buffering, playback-progress or a new interaction-history system.

#### Mapping saved and played items to taxonomy

- Derive Genre affinity from the Genre assignments of every supported favorited or historically played item. Use `item2genre` for media entities and `artist2genre` for Artists. Include other supported favorite types when they have valid taxonomy relations; do not silently restrict Favorites to playable types.
- Derive Mode affinity from the corresponding `item2mode` assignments. Mode remains flat and has no parent/child inheritance.
- To make the same relation data available to device-local guest profiles without uploading private item IDs, item card/detail payloads expose assigned taxonomy IDs in `meta.gnr` and `meta.mod` arrays. These are numeric database IDs, not translated names or display labels. Always return both arrays, including an empty array when there are no assignments, so clients can clear stale cached relations. Artist metadata follows the same `gnr` / `mod` convention. The existing JSON metadata cache is the persistence layer; this does not add a taxonomy table or a separate client profile.
- For a target Genre `g` and an item's assigned Genre set `G(i)`, define `relation(g, x) = 1` when `g=x`, `λ^d` when `g` is an ancestor of `x` at graph distance `d`, and `0` otherwise. Use `λ = 0.5` as the initial fixed attenuation factor. Siblings and unrelated Genres always contribute 0.
- For a target Mode, relation is 1 only for an exact assigned Mode and 0 otherwise.
- Each item contributes only its strongest applicable relation across its assigned taxonomy terms (`max(relation)`), never the sum. This prevents multi-tag items from gaining artificial weight.

#### Combined Favorites + History affinity

- Each distinct active Favorite item contributes `1 × max(relation)` to its target taxonomy affinity. Favorites have no recency decay; they remain signals until removed.
- Android authenticated discovery obtains the same account-scoped combined scores from the existing `_qjs=uac` bridge using the `get_discovery_affinity` action. The action reads `user_favorites`, `user_history`, `item2genre`, `artist2genre` and `item2mode`; it does not create a second profile table. Signed-out local Room personalization remains a separate client-side source and must not be inferred from account data.

#### Authenticated discovery-affinity API contract

- The canonical endpoint is the existing `POST /?_qjs=uac` UAC bridge. Reuse the production API host, the existing authenticated HTTP client and the normal `Authorization: Bearer <access-token>` header. This action is account-only; guests must never call it or upload local Favorite/History IDs, profile data or derived scores.
- The JSON request body uses the standard UAC envelope: `{ "q": { "a": "get_discovery_affinity" } }`. The action takes no item IDs, taxonomy IDs, locale, pagination or client-computed weights. The Backend derives the active account from the validated Bearer session; clients must not add an account ID to the request.
- A successful response has this shape: `{ "ok": true, "genre_affinity": { "<genre_id>": <number>, ... }, "mode_affinity": { "<mode_id>": <number>, ... } }`. Both affinity fields are JSON objects keyed by positive decimal taxonomy database IDs (not arrays, slugs, translated labels or display names). Values are finite, non-negative numeric combined scores. Only currently active Genre/Mode IDs with a positive contribution are returned; absent IDs mean zero affinity. An empty profile is represented by empty objects for both fields.
- Genre values combine Favorite and History contributions using the rules above, including the 0.5-per-ancestor-distance propagation and maximum applicable relation per item. Mode values combine the same sources but include exact assigned Mode IDs only. A single item contributes once per target using its strongest applicable assignment; duplicate taxonomy tags must not multiply its contribution.
- On backend query/prepare/execute failure, the action returns an error response with `error: "discovery_profile_failed"` and does not return a successful affinity payload. Treat a missing/invalid response, a non-null `error`, malformed ID keys, non-finite values or negative values as unavailable affinity; do not reinterpret an error as a valid empty profile. Keep the rest of discovery/Search usable with the existing non-personalized fallback. Do not clear or mutate Favorites, History or taxonomy data on this failure.
- The shared Android DTO contract is `UacRequest(q = UacAction(a = "get_discovery_affinity"))` and `UacResponse(ok, error, genre_affinity, mode_affinity)` in `:core`. Keep these names and JSON types aligned with the PHP response. Any change to the envelope, action name, keys or value representation must update the PHP implementation, shared DTO, API tests and this policy together.
- Sort the user's retained History newest-first. Let `r(i)` be an item's zero-based position in that order. Its History weight is `w(i) = 1 / log2(2 + r(i))`. Each History item contributes `w(i) × max(relation)`.
- The combined affinity is the sum of the Favorite contribution and History contribution for that taxonomy candidate. If the same item is both favorited and present in History, both contributions count: saving an item explicitly and consuming it are distinct positive signals.
- Do not multiply by playback duration, play count, pause, buffering, progress or open events. The existing History's latest timestamp/rank is the only recency input.
- The resulting profile is scoped to the active account (or the signed-out local profile). Derive it from these existing sources; do not create a second independently editable affinity profile that can drift from Favorites or History.

#### Automatic candidate order

- If the active profile has neither Favorites nor History, use cold-start ordering: (general global popularity, app interface Locale match, diversity, stable taxonomy ID).
- If either source contains usable data, order automatic Genre and Mode candidates lexicographically by (combined Favorites + History affinity, general global popularity, app interface Locale match, diversity, stable taxonomy ID). Candidates with no personal affinity remain eligible and fall back to the global signals.
- General global popularity uses the existing cumulative platform-wide item popularity counters (the current all-time `song_ply`, `video_ply` and `live_ply` signals) aggregated through taxonomy assignments. It is a shared baseline, not a per-user profile; do not derive it from one user's Favorites or History. These counters have no rolling 30/90-day window or fixed calendar interval. Do not add a new event or duration telemetry stream for this baseline.
- The existing `?_qjs=gnr` and `?_qjs=mod` responses expose this aggregate as a top-level non-negative `popularity` integer on each active taxonomy option. It is the sum of active Song/Podcast, Music Video/Video and Live play counters through `item2genre` / `item2mode`; other content types without one of these counters do not add a value. Clients must treat a missing field as zero for backward compatibility.
- The backend/API content-type IDs are the only canonical numeric contract for every client: `song=0`, `podcast=1`, `musicvideo=2`, `video=3`, `album=4`, `artist=5`, `playlist=6`, `live=7`. Android Mobile and TV `ContentType.value` must use these exact IDs; Room persists the same IDs, and all API joins/payloads must use them. Never introduce client-specific numeric mappings or rely on enum declaration ordinals. When this contract changes, update the backend/schema first and provide an explicit Room migration. Preserve records when their old and new meanings are compatible; if a legacy client-local mapping is known to be incompatible, document the exact affected tables and a deliberate recovery path rather than silently reinterpreting IDs. The approved Android Room 40→41 migration is a narrowly scoped exception: it deletes legacy local `favorites` and `playback_history` rows because account data is authoritative and is pulled again after authentication. This exception does not authorize destructive migrations for other tables or future changes.
- App interface Locale is a secondary ranking signal, not the user's content-language preference and not a filter.
- Genre diversity is a hard display constraint: no more than **3 visible cards may belong to the same top-level Genre branch** in the 10-card section. A branch is identified by the top-level ancestor(s) reached through `data.gnr.parent`; when a Genre has multiple parent paths, it counts against every root branch it belongs to. Apply the cap after the affinity, global popularity, interface-locale and stable-ID ordering has been established. The cap applies to pinned and automatic cards alike; pins retain their relative priority order but do not bypass the three-per-branch limit. Mode is flat and has no branch-diversity cap.
- Manual administrator pins always precede automatic candidates and retain their existing priority ordering. The automatic ranking fills the remaining slots up to 10 independently for Genre and Mode. Do not treat administrator priority as a popularity or personalization score.
- A personalized Genre Discover list may surface specific child Genres that match Favorites or History (for example, Persian Pop). Keep the 10-card limit. Persist the previous automatic ordering per taxonomy and interface locale. Preserve the previous relative order unless a candidate's first differing numeric ranking signal (combined personal affinity, then global popularity) is at least **10% greater** than the item it would pass. A zero incumbent score can be passed by any positive challenger score. Locale and stable ID are tie-breakers for new candidates, not sufficient reasons to reorder an established pair. Manual pin priority always remains authoritative, subject to the shared three-per-root-branch display cap.
- Personalization changes ordering, not eligibility: it must not hide other active Genres, Modes or matching media. Empty `data.lan` means no explicit Genre language scope.

### Genre Search scope and result ranking

- Selecting a Genre searches that Genre and all recursive descendants defined by data.gnr.parent. The user sees one result flow; do not add a family browser, subgenre page, child-card screen or intermediate navigation step.
- The selected root Genre remains the visible filter identity. The client sends the selected root with tax=genre, tax_id=<root ID> and tax_scope=tree; the Backend expands all recursive descendants and matches item2genre / artist2genre. Do not issue one client request per child and do not filter by translated/display names. tax_scope=tree is the new explicit tree-search contract; omitting it preserves legacy direct-ID behavior for older clients. Mode continues to use its existing exact-ID filter.
- A matching item assigned to a more-affine child Genre ranks ahead of otherwise comparable items from less-affine descendants. Descendant results remain included; affinity changes ordering, not membership.
- With a text query, preserve the existing text relevance ordering (exact title, then title prefix, then other text matches) and use account Genre affinity as a ranking signal within comparable relevance groups. With a Genre-only browse (empty text query), use Genre affinity as the primary result ordering, with the existing date ordering as a deterministic secondary signal. When a selected Mode is the active taxonomy filter, use direct Mode affinity as the primary taxonomy ranking signal; never propagate it through a hierarchy or sum multiple Mode tags.
- The Search endpoint reads account affinity only from a valid Bearer token in the Authorization header. Authenticated clients must forward the existing access token on initial Search, Live Search, retry and every paged request; the Backend combines active Favorites and History using the same canonical weights as discovery for Genre and direct-only Mode affinity.
- Signed-out clients must keep the guest profile local (ha_profile on Web, Room on Android). They must not send guest item IDs, raw profile data or derived affinity scores to the Backend. Local ranking preserves exact/prefix/other text relevance groups and applies Genre affinity only within each group; Genre-only browsing uses affinity before the existing date/order tie-breaker. For Mode browsing, local ranking uses exact Mode assignments and the direct Mode affinity map only. Because the Backend does not receive guest affinity, client-side ranking can cover only results already loaded by pagination; do not claim unseen pages have been globally personalized.
- Items with multiple matching Genre assignments must not gain an artificial score merely because they have more Genre tags. Use the strongest applicable Genre affinity (or an equivalently normalized calculation).
- Mode selection remains a flat ID-based filter. Do not apply Genre descendants or parent propagation to Mode.

### Shared-client ownership and implementation references

- This Web App policy is the canonical source for the reason and priority of Genre/Mode Discover cards, account History personalization, Genre descendant scope and result ranking.
- Android Mobile and Android TV must follow Android Global Policy — Section 37.4, while using Core for shared Android implementation.
- Android TV presentation and D-pad behavior remain governed by Android TV Global Policy — Shared Genre discovery ranking.
- Legacy Web TV must follow Web TV Policy — Shared Genre discovery ranking; retain its ES5 and legacy-browser constraints.

