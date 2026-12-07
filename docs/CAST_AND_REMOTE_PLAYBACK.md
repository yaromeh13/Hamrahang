# Cast and remote playback systems

This document explains the three ways the Hamrahang mobile app can play on another screen, what each one can and cannot do, and which real devices have been tried. It complements section 35 of `docs/ANDROID_GLOBAL_POLICY.md` (normative rules) and section 8 of `docs/ANDROID_TV_GLOBAL_POLICY.md` (TV receiver). If this file and a policy disagree, the policy wins.

All three systems are chosen from one list on the Now Playing screen ("Play on"). Exactly one target is active at a time. Disconnecting resumes playback on the phone from the position the remote had reached.

> Test status: the code has been built and tried only on the devices listed in the tables below. Anything not listed there has not been tested. Update the tables whenever a device is tried.

## 1. Comparison

| | Google Cast | Hamrahang TV | DLNA / UPnP |
|---|---|---|---|
| Target device | Chromecast, Google TV, TVs and speakers with Chromecast built-in | Android TV running the Hamrahang TV app | Many non-Android TVs, satellite receivers, network players |
| Receiver app needed | No (Default Media Receiver) | Yes (Hamrahang TV app, must be running) | No |
| Needs Google Play services on the phone | Yes | No | No |
| Pairing | Handled by Cast | One-time 6-digit code on the TV | None |
| Queue lives on | The phone | **The TV** (queue handoff) | The phone |
| Queue list, More, shuffle, repeat on the TV | No | Yes | No |
| Phone-local files | Yes (phone serves them) | Yes (inside the handed-off queue) | Yes (phone serves them) |
| Traffic protection | Cast protocol | HMAC login, no TLS | None |
| Difficulty to support | Low | Medium | High (TV models differ a lot) |

## 2. Google Cast

### What it is
The phone uses the Google Cast sender SDK (`play-services-cast-framework`, `androidx.mediarouter`) with the **Default Media Receiver**. The phone sends a media URL and the Cast device downloads and plays it itself. Cast Connect (launching the Android TV app from Cast) is not used because it would need a registered receiver ID.

### Requirements
- Phone with Google Play services and the same Wi-Fi network as the Cast device.
- A Cast device that supports the media format. The Default Media Receiver has a fixed list of formats; unsupported files fail on the device.

### Features
- Play, pause, seek, next and previous from the phone; the phone keeps the queue and sends one item at a time.
- Title, artist and artwork are shown on the Cast device.
- Phone-local files are served over the local network by `LocalMediaServer` (random token URL).
- Playback continues while the phone screen is off (foreground service) and the notification has a Disconnect action.

### Limitations
- No queue, More menu or shuffle on the Cast device.
- Volume and the system Cast media notification are not handled by the app.
- The video screen on the phone stays black while casting.
- Phone-local file URLs are not bound to the receiver's IP address.
- A VPN on the phone can break discovery or the connection (not handled).

### Code
`android/app-mobile/src/main/java/ir/hamrahang/app/cast/` (`CastBridge.kt`, `CastOptionsProvider.kt`, `RemotePicker.kt`, `RemotePlaybackRouter.kt`, `RemoteSessionService.kt`).

### Tested devices (Google Cast)

| Device | Model | Software / firmware | Year | Result | Notes |
|---|---|---|---|---|---|
| TCL TV | C755 (Chromecast built-in, Android TV) | Android 14 | 2023 | Works (Cast from the phone succeeded) | More details to be added |

## 3. Hamrahang TV (Android TV receiver)

### What it is
The Android TV app advertises itself on the local network (NSD `_hamrahang-tv._tcp`). The phone connects over TCP with a small JSON protocol. The protocol and queue encoding are shared code in `android/core` (`RemoteProtocol`, `QueueCodec`).

### Requirements
- The Hamrahang TV app installed **and already running** on the TV (it cannot be started from the network).
- Phone and TV on the same network.
- For account-bound data on the TV (favorites, likes) the TV app must be signed in with the same account.

### Pairing and security
- The first connection shows a 6-digit code on the TV (valid 2 minutes, 3 attempts). The phone proves it knows the code and receives a secret that is stored on both sides. Later connections log in with an HMAC challenge and need no code.
- Several TVs can be paired with one phone; each has its own secret.
- Traffic is **not encrypted** (no TLS). Pairing and login stop casual control, but another device on the same network can watch the traffic. `usesCleartextTraffic` is enabled in the TV app to stream phone-local files over HTTP.

### Features
- **Queue handoff:** the whole queue goes to the TV, which plays it with its own player. Queue list, More menu, shuffle, repeat, removal and reordering work on the TV, and the phone mirrors the current item, order, shuffle and repeat.
- Queues that contain phone-local files are handed off too; the files are served to that TV only (token bound to the TV's IP).
- Lyrics are forwarded to the TV player.
- When the phone disconnects, playback can resume on the phone from the TV's item and position.
- Foreground service on the phone keeps the session alive with the screen off.

### Limitations
- The TV app must already be open; no remote launch.
- Phone-local items stop on the TV if the phone disconnects or leaves the network.
- Items with a phone-local id (`device:...`) are not known to the server; account actions on them (like, favorite) are not meaningful.
- One active target; no simultaneous playback on several TVs.
- There is no screen to forget paired devices yet (`forgetAllDevices()` exists in code).
- VPN on the phone may break discovery (not handled). Newer Android versions may need a local-network permission (not implemented).

### Code
Phone: `android/app-mobile/.../remote/` (`TvLink.kt`, `TvDiscovery.kt`, `LocalMediaServer.kt`) and `.../cast/RemotePicker.kt`. TV: `android/app-tv/.../remote/TvRemoteReceiver.kt`. Shared: `android/core/.../remote/` and `.../player/RemotePlayback.kt`.

### Tested devices (Hamrahang TV)

| Device | Model | Software / firmware | Year | Result | Notes |
|---|---|---|---|---|---|
| TCL TV | C755 | Android 14 | 2023 | Works, no issues found so far | More details to be added |

## 4. DLNA / UPnP renderers

### What it is
A standard way for many non-Android TVs and receivers to play a URL. The phone finds renderers with SSDP, sends the URL with the UPnP `AVTransport` service (`SetAVTransportURI`, `Play`, `Pause`, `Stop`, `Seek`) and polls `GetTransportInfo` and `GetPositionInfo` every second. Plain HTTP is sent through a small raw-socket client so cleartext traffic does not have to be enabled for the whole app.

### Why DLNA matters: give older devices a new purpose

DLNA is not only a fallback for devices that lack modern casting features; it is a practical way to keep capable older hardware useful. If a TV or media player cannot run Google Cast and cannot install the Hamrahang TV app, it may still be able to receive media from the Android phone through DLNA. The receiver does not need Android, Google Play services, a Hamrahang account, or a modern app platform. It only needs to expose a compatible DLNA / UPnP **MediaRenderer** on the same home network, and to support the media format being sent.

This can be particularly useful with older network-enabled DVD and Blu-ray players. For example, the **LG BP440** is an older Blu-ray player with wired Ethernet and DLNA (DMP/DMR) support. Even though models like this may no longer be in production and can seem obsolete beside today's smart TVs and streaming boxes, they can still play supported files shared by a phone over the local network. In the tested BP440 setup, phone-local playback works, although seeking is unavailable and each newly sent file starts from the beginning; see the device-specific test notes below.

A wired Ethernet port is a convenient way to connect older equipment that has no Wi-Fi, but Ethernet is not mandatory if the receiver has working Wi-Fi. The essential requirement is network connectivity: connect the phone and receiver to the same home LAN (and provide internet access too when you want the receiver to fetch an online stream). Before replacing or discarding an older player, check its specifications or menus for **DLNA**, **UPnP AV**, **MediaRenderer**, or **SmartShare** support. A compatible old player can still serve as a useful bridge between your phone and a TV or audio system.

### Requirements
- A renderer that advertises a `MediaRenderer` with an `AVTransport` service on the same Wi-Fi/LAN.
- DLNA enabled on the TV or receiver (some devices turn it off by default).
- The device must support the media format and MIME type being sent.

### Features
- Play, pause, seek from the phone; the end of an item is detected from the renderer state and the next phone queue item is sent.
- **Seek support detection:** after each `Seek`, the next polls check whether the playhead moved toward the target. If it does not (or the SOAP call fails), `supportsSeek` becomes false for the rest of the session and further seeks are skipped. This matches devices such as the LG BP440 that accept the action but ignore it.
- **End-of-item detection:** a wider near-end window (8 s), an empty `TrackURI`, and `STOPPED` / `NO_MEDIA_PRESENT` after the position had already advanced when duration is unknown, all count as finished. A Stop pressed on the TV mid-item is still shown as paused on the phone (no skip).
- Next-item preload (`SetNextAVTransportURI`) for phone-local files when shuffle is off: no gap between items, the TV's own Next button works, and the phone queue follows. If the TV does not accept it, the app falls back to sending each item at its end.
- Volume slider in the "Play on" list when the TV supports `RenderingControl` (`SetVolume` / `GetVolume`, master channel, 0–100).
- **Mute:** when the renderer answers `GetMute` at connect, the "Play on" list shows a Mute / Unmute row (`SetMute`, master channel). `supportsMute` stays false when the service is missing.
- Extra DLNA headers from the phone's file server (`transferMode.dlna.org`, `contentFeatures.dlna.org`) and DLNA flags in the metadata, to help picky TVs.
- Named DLNA profiles (`DlnaProfile`) for common types: MP3, AAC_ISO (AAC/M4A), FLAC, LPCM (WAV), and a conservative AVC_MP4 baseline for progressive MP4; other MIME types keep generic flags only.
- Online items (the renderer fetches the stream URL itself; success is device-dependent) and phone-local files (served by `LocalMediaServer` on the LAN).
- Title, artist and artwork are sent as DIDL-Lite metadata.
- **Previous from the TV:** when the renderer’s `TrackURI` changes to a URL the phone already played earlier in the session, the phone queue follows backward (`syncRemoteIndex`). This covers TVs that actually step to the previous URI; many renderers only restart the current item on Previous.
- **Queue visible on the TV (ContentDirectory) — code present, currently disabled; needs help:** `DlnaMediaServer` can advertise a minimal MediaServer (friendly name "Hamrahang Queue") with a `queue` container listing the current phone queue for the TV’s own DLNA/media browser (browse-only; not a full library DMS and not a Hamrahang-style queue UI on the TV). **`DlnaMediaServer.ENABLED` is false** so nothing is advertised until someone fixes discovery/lifecycle.
  - **Observed problem:** on TCL Android TV and Samsung, "Hamrahang Queue" did not show under Source / Media Share next to a PC share. Reaching that browser means leaving the current player UI; the Play-on session often drops even without Disconnect, and the server only runs for an active DLNA session so it disappears with it. A PC share stays up independently.
  - **Needs help** to make SSDP/DMS visible and durable on real TVs without killing Play on. Keep the implementation; re-enable only after a verified fix (see also §35.10 in `docs/ANDROID_GLOBAL_POLICY.md`).

### Limitations
- **No real controlled queue on the TV.** The phone keeps the queue and sends one item at a time (plus the next one when it can be preloaded). Online items, shuffle and Repeat One are not preloaded. Previous only works when the renderer actually switches `TrackURI` to a previous URL.
- ContentDirectory queue advertise is disabled for now (`DlnaMediaServer.ENABLED = false`). When re-enabled, the list would only be available while DLNA Play on is connected; selecting an item from the TV’s browser uses the TV as controller for that stream and is outside the phone’s Play on session.
- No authentication or pairing: any device on the network can control the same renderer or browse the advertised queue.
- Phone-local file URLs are not bound to an IP address; only the random token protects them.
- Compatibility differs between models: formats, MIME types, DLNA profile flags and seek support vary. A device that plays a file from a USB drive may still refuse the same file over DLNA.
- **Artwork / cover on the TV is not shown** over DLNA Play-on on tested devices (TCL C755 and Samsung UA46D5500), for both phone-local and online items. The phone still sends `upnp:albumArtURI` in DIDL-Lite (HTTPS CDN or a LAN URL from `LocalMediaServer` when the file is local). Many MediaRenderers ignore album art on `SetAVTransportURI` even when the same TV shows art for USB or a PC share. Not treated as a phone-side send bug until a renderer is found that displays the URI we already attach.
- Subtitles and AirPlay are not supported.

### Samsung UA46D5500: phone-local files (fixed after a code change)
The first test of the 2011 Samsung answered "format not supported" for a phone-local file that plays from a USB drive. After the phone's file server started sending the DLNA headers (`transferMode.dlna.org`, `contentFeatures.dlna.org`) and the DLNA flags in the metadata (and a profile name for MP3), the same kind of test succeeded. The exact file format was not recorded. Which part of the change fixed it was not isolated; if another older TV refuses a file, check these headers and the profile name (`DlnaProfile`) first.

### LG BP440: phone-local file playback (tested behavior)

LG's official product specifications identify the BP440 as a networked 3D Blu-ray player with wired Ethernet, SmartShare/DLNA (DMP/DMR), USB playback and broad media-format decoding support. The LG manual describes it as a DLNA-certified player for media supplied by a compatible media server. These are manufacturer capabilities; the control limitations below are observations from the Hamrahang test and take precedence for this device.

- **Phone-local files:** Works. The phone can serve a local file and the BP440 can play it over DLNA.
- **Seek:** Not supported in the tested setup, neither from the phone remote controls nor through server-side seeking/position control. After the app's seek-support detection, further Seek commands are skipped for that session (`supportsSeek = false`).
- **Restart behavior:** Every newly sent file starts from the beginning. Do not expect playback to resume at a previous position.
- **Firmware / software:** Not recorded during the test.
- **Year:** Not confirmed. LG's BP440 manual revision is dated 2014; this is a document date, not a verified manufacturing year.

Official references:
- [LG Germany — BP440 specifications](https://www.lg.com/de/tvs-und-soundbars/smart-tvs/bp440/) (DLNA, Ethernet, supported media formats and dimensions).
- [LG Hong Kong — BP440 specifications](https://www.lg.com/hk_en/video/blu-ray-dvd-players/bp440/) (explicit DLNA DMP/DMR and USB playback).
- [LG BP440 owner's manual (PDF)](https://gscs-b2c.lge.com/open/downloadFile?fileId=KROWM000598608.pdf) (DLNA-certified playback and media compatibility notes).

### Code
`android/app-mobile/src/main/java/ir/hamrahang/app/remote/` (`DlnaDiscovery.kt`, `DlnaLink.kt`, `DlnaProfile.kt`, `DlnaMediaServer.kt`, `LanHttp.kt`, `LocalMediaServer.kt`) and `.../cast/RemotePicker.kt`.

### Tested devices (DLNA)

| Device | Model | Software / firmware | Year | Result | Notes |
|---|---|---|---|---|---|
| TCL TV | C755 (Android TV) | Android 14 | 2023 | Works | **Phone-local and online** play over DLNA (same LAN + internet). **Cover/artwork not shown** on the TV for either local or online (DIDL `albumArtURI` is sent). |
| Samsung TV | UA46D5500 | Samsung Smart TV / Internet@TV (legacy pre-Tizen platform); firmware T-MST5DAAC-1014.2 | 2011 | Works for local only | **Phone-local works** (DLNA headers required). **Online URLs did not play** on the same LAN with internet. **Cover/artwork not shown** on the TV. |
| Iclass Satellite receiver | i45_HW_VFD_N256_DDR256 (hardware OUI 0x3, HW 0x50) | Halo_V1.0.7.0_0x1_1338, Linux kernel 2.6.35.7 built 7 Apr 2016 | not recorded (firmware kernel build: April 2016) | Plays phone-local files over DLNA | Tested with local files only |
| LG Blu-ray player | BP440 | Not recorded | Not confirmed (LG manual revision dated 2014) | Phone-local files play; seeking unavailable (detection disables Seek for the session) | Tested: phone-local playback works; neither phone remote nor server can seek; every newly sent file starts from the beginning |

Regression checks after seek detection, wider end-of-item handling, expanded `DlnaProfile` names, and mute (`GetMute` / `SetMute`): seek detection, end-of-item advance, and mute were confirmed successful on the tester's device set. **Online vs local (same LAN + internet):** TCL C755 plays both online and phone-local over DLNA; Samsung UA46D5500 plays phone-local only (online failed despite network internet). Online playback always depends on the renderer fetching the media URL itself; the phone does not proxy online streams. Update this table when a specific model’s seek/mute/online outcome is recorded in more detail.

## 5. Adding a device to a table

For each test, record: the product name, the exact model, the software or firmware version, the production year if known, what was played (online item or phone-local file, audio or video, format) and the result. Do not put serial numbers, MAC addresses or account details in this file.
