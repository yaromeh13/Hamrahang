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
| Queue lives on | The phone | **The phone** (TV executes the handed-off queue) | The phone |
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
- The Hamrahang TV app installed. Discovery needs the keep-alive receiver (started when the app is opened, or after boot/update without opening the UI). The phone cannot launch the TV Activity from the network.
- Phone and TV on the same network.
- For account-bound data on the TV (favorites, likes) the TV app must be signed in with the same account.

### Pairing and security
- The first connection shows a 6-digit code on the TV (valid 2 minutes, 3 attempts). The phone proves it knows the code and receives a secret that is stored on both sides. Later connections log in with an HMAC challenge and need no code.
- Several TVs can be paired with one phone; each has its own secret.
- Traffic is **not encrypted** (no TLS). Pairing and login stop casual control, but another device on the same network can watch the traffic. `usesCleartextTraffic` is enabled in the TV app to stream phone-local files over HTTP.

#### Future security hardening (deferred; not in current implementation scope)

This is a future-upgrade backlog item, **not current implementation work**. Leave the existing protocol unchanged unless this item is explicitly approved and scheduled. The initial pairing exchange masks the 32-byte secret with an HMAC-derived value based on the six-digit code; a captured exchange gives an observer a small code space to test offline. Later HMAC challenge-response authenticates a paired phone but does not encrypt the TCP traffic. Do not call the current connection encrypted or resistant to active network eavesdropping.

A future, coordinated update to both the mobile controller and TV receiver should: (1) add TLS with a workable local certificate identity/trust bootstrap and no central server dependency; (2) replace the code-masking exchange with a reviewed standard PAKE or equivalent protocol resistant to offline dictionary attacks; (3) protect each stored device secret with Android Keystore-backed key material and define migration/re-pairing; (4) let users revoke an individual trusted device on both sides; and (5) retain TV-side pairing-attempt limits with receiver-enforced backoff/lockout. Do not implement only one side or create a custom cryptographic handshake. Compatibility, recovery and migration must be part of the future design.

### Features
- **Queue handoff:** the phone remains the logical queue owner and sends a full snapshot to the TV, which executes it with its own player and native queue UI. The phone updates its own queue immediately when commands are made from the phone; the TV validates each command against `sessionId` + `queueRevision`. TV-side queue UI changes are reported back with the same identifiers and mirrored by the phone. On reconnect, the phone re-sends its current queue under a fresh `sessionId` and revision sequence, replacing TV-only changes made while disconnected.
- **Online items (Song, Podcast, Video, Music Video, Live)** are sent as identity only (`id` + `type`, and `pid` when the queue ID is namespaced). The TV resolves every queue row through the shared Core repositories: it reuses fresh Room data and fetches through the existing API when data is missing or stale. The current item follows its normal play path; remaining rows are enriched asynchronously without triggering playback. No metadata or stream URL is copied from the phone for online media. If a lookup fails, the row remains visible with an ID fallback and the proper content placeholder.
- Queues that contain phone-local files are handed off too; those rows still carry mapped stream URLs and are served to that TV only (token bound to the TV's IP).
- Lyrics for online items come from the TV's own resolve path, not from the phone wire.
- While connected, the phone can set the TV **system media volume** and mute (same Play on UI as DLNA).
- When the phone disconnects, playback can resume on the phone from the TV's item and position.
- Foreground service on the phone keeps the session alive with the screen off.
- Each logical queue has a stable `sessionId` and monotonically increasing `queueRevision`. `qcmd` messages include the expected session and base revision; the TV rejects stale/cross-session commands. `now`, `order`, and `mode` reports are revision-scoped, so delayed reports cannot overwrite a newer phone queue. The TV sends `queue_ready` with the handoff generation after accepting a snapshot; the phone ignores queue reports until that exact acknowledgement and ignores delayed reports from earlier handoffs. A `queue_conflict` response makes the phone reassert its current full queue under a fresh session ID. The shared protocol is version 2 and the mobile/TV apps must be upgraded together.

### Connection lifecycle and reconnect safety (controller implementation)

The mobile controller in `TvLink.kt` treats every connect call as a new generation. Starting a new attempt silently ends the previous Hamrahang TV session, increments the generation, and posts a router-deactivation operation guarded by that generation. The router is activated for the new TV only after the TV has returned the authenticated `READY` response and the session is still current.

Each `Session` owns its TCP socket, reader, writer, sender executor and optional pairing queue. The pairing queue is created for that session, not shared globally. The code-entry wait polls for at most 250 ms at a time and re-checks both generation and session identity, allowing superseded attempts to leave the wait promptly. Pairing prompts and connection-completion callbacks are posted to the main thread only after checking that the owning generation/session is still current. Teardown closes only the resources held by the session being ended; late callbacks from an old session must not deactivate a newer router target.

These are source-level implementation notes, not a claim that rapid reconnect races have been verified on physical hardware. The existing Hamrahang TV device table records playback on the TCL C755; it does not yet record a dedicated reconnect/regression test. Record those results only after exercising the scenarios below on real devices.

#### Reconnect regression scenarios to record

| Scenario | Expected result | Test status |
|---|---|---|
| Connect to TV A, then connect to TV B | A ends silently; after B authenticates, B alone is active and the phone does not resume local playback during replacement. | Not yet recorded |
| Start pairing with A, then start a newer attempt for B | A's pending pairing prompt/input wait is cancelled or ignored; only B can become active. | Not yet recorded |
| Deliver a delayed callback or teardown from A after B is current | A cannot change B's UI/router state or close B's resources. | Not yet recorded |
| Fail or cancel the replacement attempt, then retry A | No stale connected label/session remains; a fresh attempt can connect. | Not yet recorded |
| Start a queue, edit it on mobile, then reconnect to the same TV after TV-only changes | The phone's current snapshot replaces the TV-only state; current item, order and modes match the phone. | Not yet recorded |
| Send a delayed command/report from an older queue revision or session | TV rejects the command and mobile ignores the stale report. | Not yet recorded |
| Hand off a playlist whose other rows were never opened on either app | TV resolves every row's title, artists and artwork from Room/API without changing current playback. | Not yet recorded |


### Limitations
- After boot or an app update, [TvRemoteBootReceiver] starts [TvRemoteKeepAliveService] only (no Activity, launcher stays visible). The same service also starts when the user opens the app. Discovery stays in the background with a low-priority notification. Force-stop by the user may still require opening the app once on some devices.
- On connection loss, online items already loaded by the TV may continue playing there; phone-local items stop when the phone's LAN file server becomes unavailable. The phone also resumes local playback from the last reported remote position. The TV retains its queue copy, but reconnecting the phone replaces it with the phone's current snapshot.
- Items with a phone-local id (`device:...`) are not known to the server; account actions on them (like, favorite) are not meaningful.
- One active target; no simultaneous playback on several TVs.
- There is no screen to forget paired devices yet (`forgetAllDevices()` exists in code).
- VPN on the phone may break discovery (not handled). Newer Android versions may need a local-network permission (not implemented).

### Code
Phone: `android/app-mobile/.../remote/` (`TvLink.kt`, `TvDiscovery.kt`, `LocalMediaServer.kt`) and `.../cast/RemotePicker.kt`. TV: `android/app-tv/.../remote/` (`TvRemoteReceiver.kt`, `TvRemoteKeepAliveService.kt`, `TvRemoteBootReceiver.kt`). Shared: `android/core/.../remote/` (`RemoteProtocol`, `QueueCodec`), `.../ui/playback/PlaybackSession.kt` (`sessionId`, `queueRevision`), `.../ui/playback/PlaybackManager.kt` (queue authority and metadata resolution), and `.../player/RemotePlayback.kt`.

### Tested devices (Hamrahang TV)

| Device | Model | Software / firmware | Year | Result | Notes |
|---|---|---|---|---|---|
| TCL TV | C755 | Android 14 | 2023 | Works, no issues found so far | More details to be added |

## 4. DLNA / UPnP renderers

### What it is
A standard way for many non-Android TVs and receivers to play a URL. The phone finds renderers with SSDP, sends the URL with the UPnP `AVTransport` service (`SetAVTransportURI`, `Play`, `Pause`, `Stop`, `Seek`) and polls `GetTransportInfo` and `GetPositionInfo` every second. Plain HTTP is sent through a small raw-socket client so cleartext traffic does not have to be enabled for the whole app.

### Why DLNA matters: give older devices a new purpose

**Old devices are not dead. Give them a new purpose.**

DLNA is more than a compatibility fallback. It is a way to get useful life out of network-capable equipment that may be too old to run modern apps. A television, DVD/Blu-ray player, satellite receiver, or audio component does not need Android, Google Play services, a Hamrahang account, or an app store to receive media. It needs to expose a compatible DLNA / UPnP **MediaRenderer**, be reachable on the same local network as the phone, and support the media format being sent.

That means the receiving device can be old, have a very simple interface, and never have had a Hamrahang app. The Android phone supplies the media and acts as the remote control; the receiver does the actual playback. In many setups the old player is already connected to the television or amplifier, so DLNA can reuse the whole chain rather than requiring a new streaming box.

#### Real-life scenarios

**1. Play phone media on a television using an older DVD or Blu-ray player**

Imagine a television that has no Google Cast, no modern app platform, or no way to install Hamrahang TV. It may still be connected to a network-enabled DVD or Blu-ray player. If that player supports DLNA MediaRenderer, the phone can send a supported song or video to the player, and the player outputs the picture or sound through its existing HDMI or audio connection to the TV or sound system.

The **LG BP440** is a concrete example. It is an older Blu-ray player with wired Ethernet and DLNA (DMP/DMR) support. In the Hamrahang test, it plays phone-local files over DLNA. There are important limitations: seeking was unavailable, and every newly sent file starts from the beginning. This is still useful playback, but it is not equivalent to a modern full-featured streaming box. See the device-specific test notes below.

**2. Listen through speakers you already own**

A compatible network audio receiver or media player connected to an amplifier or speaker system can play supported music selected in Hamrahang on the phone. This can be a practical way to hear music through larger or better speakers instead of the phone's small speaker, while keeping the phone as the controller.

This is not the same as Bluetooth audio output. With Bluetooth, the phone normally sends its live audio output to a paired speaker. With DLNA, Hamrahang sends a media resource (such as a file URL) and playback instructions to the network receiver; the receiver fetches and plays that media itself. Therefore DLNA does **not** automatically transmit every sound made by the phone, such as notification sounds, audio from unrelated apps, or arbitrary system audio. The receiver must also support the media type and URL it is asked to play.

**3. Reuse compatible equipment in a car**

Some car multimedia systems, aftermarket head units, or network-connected media receivers may support DLNA. If such a receiver can join the same local network as the phone and exposes a compatible MediaRenderer, it may be possible to send supported music from Hamrahang to the car's audio system. This is a device-specific possibility, not a promise that ordinary car stereos or Android Auto systems support DLNA. A typical Bluetooth-only car stereo is not a DLNA renderer.

For a car setup, the phone and receiver need a shared network connection. Depending on the equipment, that might be the car's Wi-Fi network or a phone hotspot that the receiver can join. Check the receiver's actual DLNA / UPnP support and network options first. Set up playback before driving and use the controls safely; the feature is not a reason to interact with the phone while driving.

**4. Share a video without mirroring the phone screen**

When a compatible DLNA player is connected to a television, Hamrahang can send a supported video for the player to fetch and play on the TV. This is media playback, not screen mirroring: the TV does not show the phone's home screen, app interface, games, camera view, or arbitrary content from other apps. Only the selected media item is sent.

#### What you need

- A phone running the Hamrahang Android app with DLNA / Play on support.
- A receiver that exposes a compatible DLNA / UPnP **MediaRenderer** and its `AVTransport` service. A device that only acts as a DLNA MediaServer / DMP may be able to browse media but is not necessarily a target the phone can control as a renderer.
- The phone and receiver connected to the same local network. Wi-Fi and wired Ethernet can work together on the same LAN; they do not both have to use Wi-Fi.
- DLNA / media sharing enabled in the receiver's settings, if the device has an enable/disable option.
- A media format and URL the receiver can play. A file playing from USB does not guarantee that the same file will play over DLNA.

Ethernet is useful for older equipment that has no Wi-Fi, but it is not mandatory when the receiver has working Wi-Fi. For online media, the receiver—not the phone—fetches the stream URL, so the receiver also needs internet access and must be able to reach that URL. For phone-local files, the phone serves the file over the local network; the phone must remain powered, connected, and running the playback service while the receiver reads it.

#### How to try it

1. Look in the receiver's manual, network menu, or product specifications for **DLNA**, **UPnP AV**, **MediaRenderer**, or **SmartShare**. The word “DLNA” alone is not enough to prove that a device supports the renderer/control role required here.
2. Connect the phone and receiver to the same home network. If the receiver uses Ethernet and the phone uses Wi-Fi, make sure both connections belong to the same LAN and device isolation is not blocking discovery.
3. Enable media sharing / DLNA on the receiver if required, then open Hamrahang on the Android phone.
4. Open **Play on**, wait for the renderer to appear, and select it. If it does not appear, check network discovery, router guest-network/client-isolation settings, and the receiver's DLNA settings.
5. Start with a common supported audio or video format. Test play, pause, seek, next-item behavior, and volume separately; support for one control does not guarantee support for the others.

Before replacing or discarding an older player, check its specifications and menus. A device that still works as a DLNA renderer may be all you need to connect your phone's media to an existing television, amplifier, or speaker system. However, DLNA support, supported formats, discovery behavior, and remote controls vary widely by model and firmware; the tested-device table below records actual Hamrahang results rather than assumptions.

#### What DLNA does not do

- It does not mirror the phone display or cast arbitrary app/system audio.
- It does not make a non-networked device network-capable; the receiver needs Wi-Fi or Ethernet and DLNA renderer support.
- It does not guarantee that every DLNA-branded device can be controlled by Hamrahang. MediaServer/Digital Media Player (DMP) browsing support is not the same role as a controllable MediaRenderer (DMR).
- It does not guarantee modern queue controls, seeking, artwork, subtitles, or support for every codec. These depend on the receiver.
- It does not mean that every car head unit, Bluetooth stereo, DVD player, or smart TV supports DLNA rendering.

The aim is not to claim that every old device can do everything a new one can. It is to help people recognize when equipment they already own still has a useful capability—and to make those real possibilities, along with their limits, easy to understand.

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
