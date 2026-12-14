# Tune Mobile

> **Tune 2.0.21 note (2026-12-15):** this prerelease restores the shared Haze blur instead of Liquid Glass refraction, adds fluid/reduced-motion page transitions and rendering optimizations, introduces persistent custom artist artwork with crop/reset plus indexed artist details, and redesigns Home with compact actions and bounded single-row shelves. Optional audio-only storage access drives media-library change observation; SAF folders still work without it. A persistent URI/size/mtime metadata cache and conflated indexing reduce repeat large-folder work. Cloud verification and owner device acceptance remain separate.

> **Tune 2.0.17 note (2026-12-08):** Adaptive now uses the exact sampled lower-edge artwork RGB for its background instead of recoloring a dominant swatch. Smoothstep masks blend the sharp cover, a same-image 24dp blur, and that exact background with no abrupt band or independent Main backdrop tint. Only Adaptive changes. The owner approved 2.0.17 on 2026-12-08, and it is now the official Latest release with live updater selection verified.

> **Tune 2.0.16 note (2026-12-08):** Adaptive's hero now uses a moderate top-aligned crop and a real 24dp blurred copy of the same pixels for the short bottom transition, eliminating the hard edge/flat lower field from 2.0.15. The upper art stays untinted; Lyrics/Queue thumbnails, wide cards, Default, Legacy, Simple, and mini players retain their existing rendering. This remains a prerelease, not Latest.

> **Tune 2.0.15 note (2026-12-08):** Adaptive's full-screen hero now uses top-aligned width scaling to avoid excessive crop, keeps its upper artwork free of tint, and uses a short bottom fade. Adaptive forces full-screen artwork on phones; Appearance shows its cover switch on/disabled without changing the saved preference for other styles. Default, Legacy, Simple, and all non-Adaptive cover call sites retain their original Crop/Center behavior. This remains a prerelease, not Latest.

> **Tune 2.0.14 note (2026-12-07):** this is an owner-test prerelease, not latest. Adaptive uses a brighter primary artwork wash with a hue-distinct secondary control color, keeps its blurred background and control deck mounted across Main/Lyrics/Queue, and enables both blur options. Footer spacing/size and non-fullscreen cover geometry now follow the reference/regular-player measurements. Appearance → Navigation dock offers only Show Insights; Home, Library, and Settings remain fixed. Stable 2.0.13 cannot discover this prerelease, so install it manually; a later official version is needed for the real in-app update test.

> **Tune 2.0.13 note (2026-12-07):** the default launcher and About icon now use the official black Figma Dark artwork in light and dark modes, with Material You monochrome layers retained. Adaptive lyrics offer twelve persisted fonts, adding Instrument Serif, Playfair Display, DM Serif Display, Cormorant Garamond, Space Grotesk, Comfortaa, Caveat, and Dancing Script with packaged OFL texts. The official-release updater path supports 2.0.12 → 2.0.13; 2.0.11 requires one manual upgrade first.

> **Tune 2.0.12 note (2026-12-07):** Adaptive is overhauled against the owner's Joi Tunes videos. Main/Lyrics/Queue share a five-action transport, times/quality above a thumbed bar, and output/Lyrics/Queue/More footer; output opens the real offline-capable sheet. Lyrics retain regular alignment and add persisted SF Pro/Serif/Typewriter/Blackletter choices in Appearance. Queue adds the reference summary/actions/Continue Playing rows. The updater also chooses the highest numeric official release regardless of GitHub API order and rejects prereleases.

> **Tune 2.0.11 note (2026-12-07):** Adaptive Lyrics retain the regular player's typography, 30dp gutter/bleed behavior, 54dp/60dp header, status line, and control layout; the 2.0.10 lyric scale is removed. A distinct secondary artwork swatch now drives titles, lyrics, transport, bars, timestamps, and footer icons while the dominant swatch drives the background. Adaptive main omits its extra origin/output captions and duplicate footer More, leaving the reference's three footer actions.

> **Tune 2.0.10 note (2026-12-07):** Adaptive now uses the regular Star/More controls, omits lyric preview and volume, feathers full-bleed artwork into its palette, and scales lyrics to 78%. Only Full-screen cover art remains interactive among player-specific Appearance switches while Adaptive is selected. New updates show Please update with Update/Cancel on every launch until installed, using larger buffered reads and throttled download progress. Signed releases require the established `me.misa198.airmedy.app` package and stable certificate; the workflow no longer generates replacement keys. Differently signed historical installations still require Android's one-time uninstall/reinstall.

> **Tune 2.0.9 note (2026-12-06):** Appearance → Full-screen player → Player style adds Adaptive, the owner's artwork-driven reference presentation. It has full-bleed and square/card cover layouts, a separate Shuffle/Repeat row, the existing transport/seek/output controls, and the real Tune three-dot menu beside Favorite. One contrast-corrected cover palette applies only to Now Playing, Lyrics, and Queue; existing local playback, synchronized lyrics, queue editing, and Default/Legacy/Simple rendering remain intact. The signed release is published as an official release, not a prerelease.

> **Tune 2.0.8 note (2026-12-06):** Settings has no separate Playback destination. Appearance uses Tune's native cards/controls for theme, player presentation, Hide lyrics preview, and audio actions; Lyrics uses the native provider/format screen. Now Playing's three-dot menu uses the same anchored popup and `ContextActionMenu` rows as Appearance, including Find lyrics and a confirmed red Delete track action. Home no longer shows the Most played quick action.

> **Tune 2.0.7 note (2026-12-06):** the visible app and release assets are now named Tune; the repository and `music-X.Y.Z` update tags remain unchanged for compatibility. BitChord SF Pro is scoped to Now Playing, Lyrics, Queue, and their track titles. Playback settings retain the ported player options with Tune's active theme and Material switches, including Full-screen cover art in Playback. The player menu uses Tune's surface/type and only available local actions. Back pops pages, returns another root to Home, and asks for confirmation before exiting from Home. Startup installs BitChord hosts before their settings collectors and initializes the sync runtime for service-first process recreation.

> **Standalone migration note (2026-11-30):** This document retains upstream Airmedy architecture details for the temporary compatibility bridge. The active product is Music, a standalone local-first derivative. `local/` now supplies persisted SAF folders, recursive local metadata/art indexing, and automatic observer/safety reconciliation. Playback accepts content URIs as well as private files. Settings → Library replaces the former desktop Sync journey, and the activity/manifest pairing entry points have been disconnected. Legacy protocol/store names and desktop-pending playlist mutations remain during migration and are tracked for removal in `docs/IMPLEMENTATION_PLAN.md`. Native FFmpeg/AAudio—not Media3—is the playback engine. All verification runs in GitHub Actions without an emulator or device.

Android-first Kotlin Multiplatform mobile app derived from Airmedy. The application is
currently independent from the desktop app; it does not share the desktop
database, Wails bindings, or Remote API.

## Status

- Android development is active and uses native Jetpack Compose UI.
- Android supports API 31 (Android 12) and newer; this baseline allows the
  floating navigation to use true backdrop blur.
- Android compiles and targets API 37 (Android 17).
- `sharedLogic` is the future cross-platform business-logic module.
- iOS is intentionally frozen. Do not modify `iosApp` or iOS targets unless a
  task explicitly enables iOS work.


Android Compose UI architecture and reusable components are documented in the
[mobile UI catalog](catalog/ui/README.md).

## Module boundaries

```text
androidApp
  Android-only Compose screens, ViewModels, navigation, resources, and adapters
      |
      v
sharedLogic
  Common models, use cases, ports, validation, and business rules
```

## Navigation

The floating Home, Insight, Library, and Settings destinations each own an
independent Android UI stack. Switching destinations preserves the currently
open page in every other stack. Stack changes within a destination use the
standard page transition; switching destination stacks changes the title and
content together while the floating navigation remains in place.

`sharedLogic` must remain UI- and platform-neutral. Android implements its ports
inside `androidApp`. When iOS work is authorized, it will have native SwiftUI and
its own adapters while using the same shared business contracts.

The mobile pairing and library-sync protocols are implemented in `sharedLogic`:
QR parsing, MQTT topic construction, signed request/response validation, sync
request/receipt validation, and transfer ordering. Android supplies Room mirror
storage, authenticated HTTP asset pulling, MQTT, notifications, and the
`dataSync` foreground service. The service temporarily borrows the app-owned
MQTT session during an active transfer, then returns it connected, so the
desktop starts a plan only after Android is already online.
A playlist reconciliation request opens every desktop Sync, so Android starts
the same service then (while the app is visible) to wait for the plan with a
partial wake lock: turning the screen off while the desktop prepares no longer
freezes the session. The wait ends when the plan arrives, the session drops,
reconciliation fails, or after 10 minutes; if Android refuses the start, the
screen must stay on as before.
Android supplies camera, encrypted identity storage, and Compose UI adapters.
Besides scanning the QR, the pairing payload can arrive as the
`airmedy://pair/v2?...` link copied from the desktop: opening the link launches
Sync Settings and pairs (waiting for Local Network permission if needed), and the
scanner can paste it from the clipboard. Both paths use the same QR parser.
If the active playback track is absent from an activated library snapshot,
Android stops playback and clears its queue.
Android reconnects to the paired desktop only while the app is visible. On app
start or return to the foreground, when the default network becomes available or
changes, after a lost session and when Sync Settings opens, it waits briefly for
the burst to settle, then tries the last route on which the desktop accepted a
session (else the QR route) once, without background retries. In parallel it
browses for the desktop's `_airmedy-pair._tcp` record for at most 15 seconds and
connects to a matching discovered route. Discovery and retries stop once a
session connects or the app is hidden. The MQTT keep-alive is 15 seconds, and
while visible Android closes the session as soon as its default network is lost
or replaced, then reconnects. An open session survives 5 minutes in the
background, then closes to stop keep-alive wakeups. It stays open without that
limit while a foreground sync runs, a playlist reconciliation is handled or the
desktop prepares a plan. When the hold ends, for example after a signed
`library.sync.aborted` notice, the full timeout starts again.
The verified route is stored apart from the QR route and cleared on Unpair. The
connection state drives the desktop Online/Offline badge and provides the
transport boundary for library sync messages. See the [macOS pairing contract](../catalog/mobile-sync/README.md#pairing)
for trust, wire messages and revocation.

Each activated library snapshot also carries `library_analysis_enabled`. It is
the Android source of truth for Mood Radio: existing analysis documents never
enable radio by themselves, and changing the desktop setting takes effect on
the next completed sync.

Track and album documents carry `release_date` and `original_date` as sent by
the macOS desktop (`YYYY`, `YYYY-MM` or `YYYY-MM-DD`; empty when unknown) and
no `year`. The raw snapshot keeps both partial dates; albums fall back to the
release date when the original date is missing, and the displayed Year derives
from the release date. See the [macOS date rules](../catalog/metadata/README.md)
and the [macOS sync contract](../catalog/mobile-sync/README.md).

Desktop lyric documents are `{track_id, content, source, format, meta}`.
Android keeps them as a shared `Lyric` with its `format` (`TTML`, `LRC`,
`PLAIN_TEXT`; empty or unknown stays untagged) and `meta.credit`. Provider
lyrics are stored untagged. `PrepareLyrics` in shared logic ports the macOS
`LyricsService.playbackContent` rules and the macOS LRC and TTML parsers,
timeline and auxiliary tracks; see [Lyrics](#lyrics).

On Android 17 and newer, open Sync Settings and allow local network access
before pairing or connecting to a desktop. If permission is permanently denied,
the Sync screen offers app settings. Permission is checked again when the app
resumes; granting it reconnects the saved QR route, while revoking it stops
discovery, MQTT, and active sync work. Pairing and downloaded music are retained,
so offline playback remains available. Android 12–16 need no new permission.

## Appearance

Appearance Settings offers System, Light, Dark, and OLED themes. OLED keeps
Dark's foreground and accent colors, uses pure black app and player base
backgrounds, and darkens card/glass surfaces. The selection persists locally.
When the owner supplies a Home banner or avatar, one muted dominant hue is
blended at low strength into background, card, glass and navigation surfaces;
primary actions and text stay monochrome. The profile editor applies a selected
image through an interactive drag/pinch/zoom crop (1:1 avatar, 21:10 banner)
before bounded WebP persistence.

## Fullscreen player layouts

Playback Settings offers Solid and Living artwork (default) backgrounds.
Living artwork animates colors extracted from the playing cover, slows while
paused, and blends with song transitions when artwork blending is enabled.
It applies to Phone, Wide and Square Lyrics/Queue; Square Main always keeps its
cropped artwork background. The selection persists locally on Android.

The Android fullscreen player adapts to its available window size in dp after
system-bar and display-cutout insets. Safe widths below 360dp always use Square,
including tall, narrow cover-screen windows. It has three layouts: Square for small
near-square windows and landscape windows without room for two columns,
Phone for large square and portrait windows, and Wide for landscape windows at least
840dp wide and 400dp high. Wide requires width greater than height; rotating a
large portrait window can therefore switch Phone to Wide. Windows at least
600dp wide and 480dp high use Phone when square or portrait. Wide uses equal columns: artwork,
metadata and controls on the left; Lyrics or Queue on the right. Lyrics is the
default and the active panel cannot be closed. Its drag handle is centered above
both columns. Phone and Wide always show the volume slider and output switcher.
When width/height reaches 0.60 (using half the width in Wide), control gaps shrink
to free space for artwork instead of hiding volume.
At safe heights of at least 480dp, Wide centers both columns in a group capped at
1280dp. Artwork grows to the metadata/control group width or the remaining
height, whichever is smaller; it has no separate fixed size cap.
The column gap grows linearly from 0dp at 840dp safe width to 48dp at 1280dp,
then stays fixed. The background continues to fill the window.
Wide with at least 1280×720dp safe space also tops up each vertical system inset
to a minimum of 32dp before the existing content spacing; larger insets are
preserved. This provides breathing room on large windows such as DeX without
assuming a particular device or display density.
Below 480dp safe height, Wide keeps its full-width columns, reduces spacing and places artwork beside metadata
above the controls.

Wide supports swipe left for Next and right for Previous in the left column's
artwork/metadata region, using Phone's thresholds, haptics, and metadata drag
feedback. This applies to both the stacked and compact side-by-side arrangements
and remains available with either Lyrics or Queue open. The controls below and
the right panel do not receive track-swipe gestures. Resize, layout changes, and
fullscreen dismissal cancel active swipes; swipe-down still dismisses the player.

Wide at least 480dp high uses slightly larger lyrics: 28sp synced lyrics and
20sp secondary/plain lyrics. At 1280×720dp safe space or larger, both lyric font
sizes and line heights scale by 1.6 (44.8sp synced and 32sp secondary/plain).
Resizing below either threshold restores regular Wide typography.
Compact Wide, Phone, and Square keep their sizes.
Smaller near-square windows show one of Main, Lyrics, or Queue, with a persistent
top drag handle and bottom Lyrics/Queue buttons. Main places metadata near the
top and seek/playback controls near the bottom over cropped, darkened artwork;
Lyrics and Queue retain the colored player backdrop. Tapping the selected panel
button returns to Main. Square has no volume slider or output switcher.

Square Main supports swipe left for Next and right for Previous using Phone's
thresholds and haptic feedback. The entire content, including margins and gaps
between controls, is swipeable except the progress slider and button touch
targets (including disabled buttons and the interactive quality badge). Exclusion
is determined at pointer-down and remains in effect until release. Lyrics and
Queue do not support track swipes in Square. Panel/layout changes and dismissal
cancel transient swipes; vertical swipe-down still dismisses the player.

Phone retains volume in Main, Lyrics and Queue at every window size.
Its horizontal content padding stays at 20dp on narrow or tall windows. At safe
widths of at least 600dp and width/height of at least 0.60, padding becomes 10%
of safe width per side across Main, Lyrics and Queue.
Large square windows use
the same Phone artwork and metadata placement. Landscape windows below the
Wide minimum size use Square, avoiding a tiny Phone cover above the controls.
Detection does not depend on device brand, physical inches, or hinge angle.
Fold posture does not split the player into hinge-aware panes yet.
The Android app stays portrait below 600dp smallest width. At 600dp and above
(tablets and large foldable screens), it follows the system auto-rotate setting.
This policy applies throughout the app, including fullscreen playback. Back and swipe-down close every player layout.

## Prerequisites

- JDK 11, as configured by the Gradle modules.
- Android SDK Platform 37 stable and an Android device or emulator for runtime testing.
- Android Studio is recommended for running and inspecting the Android app.

## Commands

Run from `mobile/`:

```bash
./gradlew :androidApp:assembleDevDebug
./gradlew :androidApp:assembleProdDebug
./gradlew :sharedLogic:testAndroidHostTest
```

The Android app has two installable variants: `dev` uses application ID
`me.misa198.airmedy.app.dev`; `prod` uses `me.misa198.airmedy.app`. This allows both
variants to be installed on the same device, alongside the legacy Airmedy app
(`me.misa198.airmedy`, `me.misa198.airmedy.dev`). These IDs are distinct apps: data and
pairings are not migrated from the legacy app, which must be paired again. The Kotlin
namespace stays `me.misa198.airmedy`; it is independent of the application ID.

### Android versioning

Android releases use a three-part `versionName` and a monotonically increasing
`versionCode`. To bump both values, run this from the repository root:

```bash
task bump-mobile-version VERSION=0.0.2
```

The command accepts only `X.Y.Z` versions and increments `versionCode` by one.
The release workflow accepts Android 2.0.0 and later and creates `android-vX.Y.Z`
tags, such as `android-v2.0.0`. Published 1.x releases retain their `mobile-vX.Y.Z`
tags.

### Android update notices

The `prod` flavor checks `Exodi-dio/Tune` GitHub releases at startup. A newer
`music-X.Y.Z` release with an uploaded `Music-X.Y.Z.apk` opens a dismissible dialog
with rendered Markdown release notes. Update streams that APK into app-private
cache with byte progress and opens Android's package installer through the
`FileProvider`; the shared version/checkpoint rules remain in `CheckForAppUpdate`.
Each automatic notice is persisted before presentation. About → Check for updates
performs a manual check that also includes a previously dismissed release and
shows checking/up-to-date/failure state. The `dev` flavor does not auto-check.
Errors are logged without blocking startup and can be retried from About.

The shared use case owns numeric version comparisons and eligibility; Android
owns GitHub HTTP, Preferences DataStore, download/install effects, ViewModel
state and Compose UI. Signing secrets remain in GitHub Actions.

### FFmpeg player build

Android playback uses FFmpeg directly for local synced audio: FFmpeg demuxes and
decodes every enabled music format, then the native player sends float PCM to
AAudio. It does not use a Media3 or platform-decoder fallback. All Android app
variants require `../scripts/build-ffmpeg-android.sh arm64-v8a` to have run
first. It downloads the pinned FFmpeg 9.0.2 tarball to a temporary cache and writes generated
headers and `.so` files below `androidApp/build/` and `androidApp/src/main/jniLibs/`.
Those artifacts are ignored by Git. The build requires Android NDK 30.0.16248370.

For a manual rebuild, run from the repository root:

```bash
bash scripts/build-ffmpeg-android.sh arm64-v8a
```

The FFmpeg build enables the complete upstream decoder/demuxer/parser registry,
so music never falls back to Android decoding. SAF documents are read through a
duplicated descriptor owned by a custom FFmpeg `AVIOContext`; the native engine
does not reopen `/proc/self/fd` or copy local audio into private storage. This
covers seekable files and streaming document providers consistently. The local
scanner exposes MP3, FLAC, AAC/ALAC, WAV, Ogg/Opus, Dolby AC3/EAC3/AC4, DTS,
TrueHD/MLP, Matroska/WebM, and the other decoder-supported music extensions.
It stays smaller than a full
distribution by excluding programs, encoders, muxers, filters, devices and
network protocols. It is LGPL-only: it does not enable GPL or nonfree components.
Release attribution must provide the matching FFmpeg source archive, configure
line, and any patches.

Or, from the repository root:

```bash
./mobile/gradlew :androidApp:assembleDevDebug
./mobile/gradlew :androidApp:assembleProdDebug
./mobile/gradlew :sharedLogic:testAndroidHostTest
```

The repository-root `task verify` command covers desktop Go/Vue code only.
Mobile changes must run the relevant Gradle build and tests above, plus any
feature-specific Android host or UI test task.

## Lyrics provider plugins

`AirmedyApplication.lyricsPlugins` exposes the shared `LyricsPluginService` on
Android. It lists, installs, uninstalls, enables and reorders desktop API v1
providers, and returns ranked raw TTML, LRC and plain-text variants from fetch
and search. Plugin ZIPs follow the macOS rules in
[lyrics plugin contract](../catalog/lyrics-plugins/README.md#zip-layout-and-api-v1).
Android reads the ZIP central directory and validates file types, paths, sizes
and checksums before staging files. The root pair of `plugin.json` and `main.lua`
takes precedence. Otherwise, exactly one first-level folder must contain both.
For example, `Provider/plugin.json` and `Provider/main.lua` select `Provider/`
and retain `Provider/lib/util.lua`, while a sibling `notes.txt` is skipped.
Pairs nested two levels deep or found in two first-level folders are rejected.
The Android build packages LRCLIB and lrc.red directly from the macOS
bundle. The shared C sandbox runs the same scripts through Android JNI. CMake
uses the repository's checksum-verified Lua 5.4.7 setup when sources are missing.

The service stores Android plugin files and an installation ID under
`filesDir/plugins/lyrics`, with independent ordering and enablement in Lyrics
DataStore. In Lyrics Settings, the Providers and Formats cards toggle entries
and change priority via the grip next to each switch. **Install plugin** at the
bottom of the Providers card opens Android's file picker for a plugin ZIP.
An installed provider appears enabled at the end of the list. Both lists start fully
enabled. Provider priority defaults to lrc.red, then LRCLIB. Format
priority defaults to TTML, LRC, then plain text.
The player and Find Lyrics both use these preferences. Format priority comes
before provider priority. Users upgrading from the old LRCLIB toggle keep that
setting until plugin preferences are saved for the first time.

Desktop sync is the default source. Android looks up lyrics through enabled
plugins when no provider lyric is saved and either Desktop sync has no lyrics
or Auto fetch is preferred. Automatic lookup caches the
highest-ranked playable variant. Find Lyrics shows ranked candidates with
provider and format and previews their lyric text. Edited search terms omit
the original track's ISRC so providers can match the entered title and artist.
A provider error leaves successful candidates available.

The provider cache keeps the source, explicit format, and credit with the lyric
text. Room schema 13 adds these fields to the existing cache and older entries
retain format detection. Switching provider or format preferences affects new
lookups. Previously saved lyrics remain available offline.

To exercise Lua and the HTTP adapter with a fake transport on macOS, run from
the repository root with the JDK selected in `JAVA_HOME`:

```bash
cmake -S mobile/androidApp/src/main/cpp -B mobile/androidApp/build/lyrics-plugin-host
cmake --build mobile/androidApp/build/lyrics-plugin-host
./mobile/gradlew -p mobile :androidApp:testDevDebugUnitTest \
    --tests me.misa198.airmedy.lyrics.AndroidLyricsPluginsTest \
    -PlyricsHostLibrary=androidApp/build/lyrics-plugin-host/libairmedy_lyrics.dylib
```

Use `libairmedy_lyrics.so` on Linux. The host library enables the real JNI
cases, while the regular host tests cover adapter and service behavior.

## Lyrics

The fullscreen lyrics panel follows the macOS fullscreen lyrics. Shared logic
owns `LrcLyricsParser`, `TtmlLyricsParser` (with a DTD-free XML reader),
`LyricsTimeline` and `LyricsAuxiliaryTracks`; Android owns presentation.

- Explicit formats parse as declared. Untagged text with a TTML root parses as
  TTML; other untagged text tries LRC and falls back to plain text. Empty,
  oversized (over 1 MiB), malformed or untimed tagged lyrics show the invalid
  state.
- Rows are line groups (a background vocal joins its lead) plus interlude dots
  for gaps of 7 s or more. Opacity and blur fade with distance from the focused
  row; a line-timed active row scales 1.06. Duet lines align right, background
  vocals use 60% of the main size.
- Karaoke sweep applies only to word-timed TTML, as on macOS; word-synced LRC
  stays line-timed. In Playback Settings, Lyrics glow sits below Keep screen on
  while viewing lyrics. It defaults to on and adds a glow to the sung region
  when enabled.
- Translations and romanizations come from the lyric (TTML head or inline
  content, LRC follow-up lines). The fullscreen languages button selects one
  of each; the choice carries across tracks. Word-timed romanization aligns
  under each word.
- Follow mode anchors the focused row 40dp from the top, below a 32dp top fade (96dp at the bottom), with staggered
  critically damped springs; dragging browses and following resumes after 3 s.
- The lyric credit renders after the lyrics; only http(s) links are tappable.

## Last.fm

Android authenticates independently from desktop through the browser and the
`airmedy://lastfm/auth` callback. Copy [local.properties.example](local.properties.example)
to `mobile/local.properties`, or add the Last.fm settings to your existing file.
Uncomment and fill in `LASTFM_API_KEY` and `LASTFM_API_SECRET`. Gradle falls back
to environment variables when these properties are absent. Git ignores the local file.

Builds without them remain usable, but the Last.fm Connect action is disabled.

The session key is encrypted with Android Keystore before DataStore persistence.
Now Playing, scrobbling, and individual favorite love/unlove requests are sent
directly from Android; they never depend on a paired desktop.

## Listening tracking

Android independently records actual playing time, qualified plays, and
completed/skipped/stopped attempts in Room. Raw records are retained for 180
days and daily origin-tagged aggregates are retained for all-time totals. A
manual Library Sync exchanges this data in both directions: Android uploads
only rows owned by its mobile identity, while desktop returns the union from
all synchronized devices. Repeated syncs are idempotent.

## Playlist reconciliation

Playlist reconciliation arrives on a separate MQTT stream from Library Sync
asset downloads. Android persists playlist deltas in Room and retains them
until a terminal desktop result (`applied`, `duplicate`, `stale`, `rejected`,
or `scope-conflict`) acknowledges the mutation.
When switching away from a playlist scope, a local-only playlist that receives
`scope-conflict` is removed with its queued mutations.
When a playlist deletion is `applied` or `duplicate`, its local projection
remains in effect until the replacement library snapshot activates, so a
deleted item cannot briefly reappear while assets download. Rejected or stale
deletions remain available to the next authoritative snapshot.

Artwork staging is stored in Room with its SHA-256, MIME type, byte size, and
app-private relative path. It is verified and uploaded before `SET_ARTWORK`,
and mutations are acknowledged only after publishing the signed MQTT result.

Favorites use the same reconciliation request: the fullscreen player queues an
optimistic `SET_FAVORITE` mutation and the next desktop Sync applies it before
returning the new scoped library snapshot.
