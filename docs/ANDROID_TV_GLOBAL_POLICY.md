# 6. Lyrics typography on Android TV

- The full lyrics page opened from the six-line detail preview uses script-aware typography when the lyrics font setting is left at its default.
- Default Arabic-script lines, including Persian, use the app's bundled Yekan font family (`@font/font_family`).
- Default non-Arabic lines use Android's `sans-serif` family. Mixed Arabic-script and Latin lines use Yekan, with Android font fallback for other glyphs.
- Explicit user-selected lyrics font settings (Vazir, Serif, Sans-serif, or Monospace) remain respected and override automatic script selection. Font size and active-line bold styling remain unchanged.
- Apply the same default script-selection behavior in both static detail mode and synchronized player mode through `LyricsDetailAdapter.kt`.

## 6.1 Transparent lyrics page background

- The full lyrics page must not draw its own opaque or dark page background.
- Its root container and lyrics list background remain transparent so the existing global artwork/background layer supplied by `BackgroundManager` remains visible underneath.
- Do not clear, reload, dim, or replace the active background when navigating from item details to static lyrics. The same transparent page is also used over the player; it must reveal the background already owned by that host surface.
