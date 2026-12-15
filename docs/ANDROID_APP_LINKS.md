# Android App Links

Hamrahang's Android applications handle these website routes natively:

- `https://hamrahang.ir/song/{numeric-id}`
- `https://hamrahang.ir/album/{numeric-id}`
- `https://hamrahang.ir/author/{numeric-id}` (opens the native Artist detail screen)

The website's `adu` metadata field contains one of these page routes. It is not a direct audio-file URL. Opening an `adu` link therefore opens the corresponding native Song or Album detail screen. The route itself does not start playback; the user can start playback through the existing detail-screen controls.

## Shared implementation

- `android/core/.../navigation/HamrahangAppLinkParser.kt` validates the URL and returns a typed Song, Album, or Artist destination.
- The mobile app handles links in `MainActivity`.
- The TV app declares the filters on `SplashActivity`, forwards the original URI to `MainActivity`, and uses the same Core parser.

The Android intent filters are deliberately limited to the `/song/`, `/album/`, and `/author/` route prefixes. The website route remains `/author/{id}`; Android maps it directly to the existing native Artist detail screen. No separate Author screen or website route change is involved. Other Hamrahang website pages are not app-link destinations.

## Required website association

Intent filters alone do not verify Android App Links. To make Android open the installed app automatically (rather than leaving the URL to the browser or a user selection), the website must serve:

`https://hamrahang.ir/.well-known/assetlinks.json`

The JSON must contain a `delegate_permission/common.handle_all_urls` target for **both** application IDs:

- `ir.hamrahang.app`
- `ir.hamrahang.tv`

Each target must include the SHA-256 fingerprint of the certificate that signs the installed production APK for that application. Do not use a debug certificate for production distribution. If the two applications use different signing certificates, include a separate fingerprint for each package.

The repository does not currently contain signing fingerprints, so the association file must not be populated with guessed or placeholder values. Obtain the production SHA-256 certificate fingerprint(s) from the signing keystore or the relevant app-store signing page, then add the verified statements to the website's `.well-known/assetlinks.json`.

A typical local keystore fingerprint can be inspected with:

```bash
keytool -list -v -keystore <keystore-file> -alias <key-alias>
```

After deployment, verify the association with Google's Digital Asset Links / Android App Links verification tools and test both installed apps from a browser.
