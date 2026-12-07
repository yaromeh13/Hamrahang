# Hamrahang

An open-source music and media streaming platform that runs across the web, smart TVs, and Android devices. Discover and stream online music and video, play media stored on your device, or send playback to a compatible TV or media receiver.


## Project Philosophy

**Old devices are not dead. Give them a new purpose.**

Hamrahang is built around the idea that useful hardware should not become disposable just because newer platforms have arrived. The project aims to keep older devices useful by adapting the software to their real capabilities—not by assuming every device can run a modern app or browser.

This principle has two important expressions:

- **Web TV:** The interface is deliberately engineered to run on older Smart TV browsers and low-powered hardware. Compatibility, simple rendering, modest resource use, and dependable remote-control navigation take priority over adopting modern JavaScript or CSS features. Modern browsers may receive enhancements, but those enhancements must not become requirements for the core experience.
- **DLNA / UPnP:** Existing network-capable televisions, Blu-ray/DVD players, satellite receivers, and audio equipment can continue serving a purpose as media renderers, without requiring a new streaming box or a modern app on the receiving device.

The goal is not to make every old device behave like the newest one. It is to respect what each device can do and make the best practical use of it. New features and architectural decisions should preserve this principle wherever the target platform requires it.


## Features

- 🎵 **Online music and media streaming**: discover, search, and play available music, podcasts, videos, music videos, and live streams.
- 📂 **Play media from your device**: the Android mobile app can browse and play supported audio and video files stored locally on the device.
- ⬇️ **Media downloads on Android**: download media from the available playback sources when a downloadable source is provided.
- 📡 **Cast and share playback**: send media to another screen using Google Cast, a Hamrahang TV receiver, or DLNA / UPnP.
- 🌐 **Broad browser support**: works in modern browsers and is adapted for selected legacy smart-TV browsers.
- 📺 **Smart TV support**: includes Android TV, Samsung Smart TVs (including selected older models), and LG webOS.
- 🧩 **Open source**: free to use, modify, and contribute to.

## Android App

The native Android mobile app requires **Android 6.0 (Marshmallow) or later**.

It is designed for:

- Android phones and tablets.
- Android-based car multimedia systems and in-dash monitors that support installing Android apps.

The Android app brings online discovery and device media together:

- Search the Hamrahang online catalog and browse available media.
- Browse supported audio and video files stored on the phone or tablet and play them in the app.
- Download media when a downloadable playback source is available.
- Continue listening with the app's playback controls and queue.
- Send online or device-local media to compatible external screens and receivers (see [Cast and Media Sharing](#cast-and-media-sharing)).

> Car compatibility refers to devices running a compatible Android operating system and allowing app installation. It does not mean that Hamrahang is an Android Auto app.

## Cast and Media Sharing

Cast and media sharing let you play media from your Android phone on another device, such as a television, without requiring the TV to run the full mobile app. Hamrahang offers three connection methods:

### 1. Google Cast

**Google Cast** is Google's streaming technology. The phone sends the media information to a Chromecast or a device with Chromecast built in, and that receiver fetches and plays the media itself.

- Works with Chromecast, Google TV, and compatible TVs or speakers with Chromecast built in.
- Supports play, pause, seek, next, and previous from the phone.
- Supports online media and files stored locally on the phone.
- Does not require installing the Hamrahang app on the receiver.
- Requires Google Play services on the phone and a compatible Cast receiver on the same network.
- The playback queue stays on the phone; queue management and shuffle are not provided on the receiver.

### 2. Hamrahang TV

**Hamrahang TV** is Hamrahang's own connection protocol between the Android mobile app and the Hamrahang Android TV app. The phone pairs with the TV and transfers the playback queue so the TV plays it using its own player.

- Requires the Hamrahang TV app to be installed and already running on the TV.
- Connects the phone and TV on the same local network; first-time pairing uses a one-time code displayed on the TV.
- Transfers the full queue to the TV, including queues containing files stored on the phone.
- Supports queue management on the TV, including reorder, remove, shuffle, and repeat.
- Can forward lyrics and synchronize playback state with the phone.
- Phone-local files depend on the phone remaining connected to the network.
- The TV app cannot currently be launched remotely from the phone.

### 3. DLNA / UPnP

**DLNA (Digital Living Network Alliance)** is a widely used standard that allows compatible devices on the same home network to discover and play shared media. **UPnP (Universal Plug and Play)** provides the network discovery and control mechanisms commonly used by DLNA devices. In this mode, the phone acts as the controller and the TV or receiver acts as the media renderer.

**Old devices are not dead. Give them a new purpose.** DLNA can make a network-capable TV, DVD/Blu-ray player, satellite receiver, or audio device useful again—even if it has no Google Cast, no app store, and no way to install Hamrahang TV. If it supports DLNA / UPnP MediaRenderer, the Android app can send supported media from your phone to it over your home network. For example, an older Blu-ray player connected to a television by HDMI may still be able to play a song or video selected on your phone. A compatible network audio receiver may play the phone's music through speakers that sound much better than the phone itself. You may not need to buy a new streaming box just to share media on a bigger screen or better speakers.

The idea is simple: keep using the equipment you already own. Connect the phone and receiver to the same network (Wi-Fi or Ethernet, depending on the receiver), open **Play on** in Hamrahang, and select the DLNA device. The receiver plays the media; the phone remains the controller. This is media playback, not screen mirroring, and it does not automatically send every sound from the phone. Compatibility and controls depend on the receiver, so check for **DLNA**, **UPnP AV**, **MediaRenderer**, or **SmartShare** in its specifications or menus before assuming it will work. An older device that meets those requirements may still have plenty of life left.

- Works with many smart TVs, Blu-ray players, satellite receivers, and network media players that expose a DLNA / UPnP MediaRenderer.
- Does not require installing Hamrahang on the receiving device or pairing an account.
- Supports online media and files stored locally on the phone.
- Provides phone-side play, pause, and seek controls when supported by the receiver; volume control is available on compatible devices.
- The phone manages the queue and sends items to the receiver one at a time; a full queue interface is not available on the TV.
- Compatibility varies by device, firmware, media format, and seeking support. Some receivers may play a file but not support seeking.

For setup requirements, detailed feature comparisons, known limitations, implementation notes, and the list of tested device models, see **[Cast and Remote Playback — detailed documentation](docs/CAST_AND_REMOTE_PLAYBACK.md)**.

## Supported Platforms

| Platform | Support |
|----------|---------|
| Desktop browsers | ✅ |
| Mobile browsers | ✅ |
| Android phones and tablets (Android 6.0+) | ✅ |
| Android-based car multimedia systems | ✅* |
| Android TV | ✅ |
| Samsung Smart TV (Tizen and selected older Maple-based models) | ✅ |
| LG TV (webOS) | ✅ |
| Sony, Philips, and TCL TVs (Android TV) | ✅ |

\* Requires a compatible Android-based system that supports installing regular Android apps; Android Auto compatibility is not implied.

## Contributing

Contributions, issues, and feature requests are welcome. Feel free to open an issue or submit a pull request.

## License

Released under the [MIT License](LICENSE).
