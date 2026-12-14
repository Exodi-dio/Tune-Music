# Tune — Product Requirements and Preserved Brief

**Status:** Active source of truth; current visible name is **Tune** (section 10)
**Project:** Tune, an unofficial standalone Android local music player formerly named Music
**Upstream base:** [Airmedy](https://github.com/misa198/airmedy)  
**UI references:** [BitChord](https://github.com/kushagrasinghx/BitChord), [Retro Music](https://github.com/RetroMusicPlayer/RetroMusicPlayer)  
**Repository:** https://github.com/Exodi-dio/Tune (renamed from Music for repository polish)
**Last updated:** 2026-12-14

This document preserves the owner's request and expands it into an implementation brief. It does not indicate that a requirement has already been implemented. Completion is recorded in [`IMPLEMENTATION_PLAN.md`](IMPLEMENTATION_PLAN.md).

## 1. Original owner request — verbatim

> In github, search airmedy music player, create a mobile build of it and strip it's pc sync function from it and turn it into a full local music player, then replace its branding with the Apple music rebrand branding. But the name will just be "Music". And about the Apple music rebrand branding they have 2 new icons, the white and black one, make them change based on your device mode together with the apps inside appearance change in real life, and it should support material theming for people with themed icon settings on on their device options. Next the apps pink highlights, change to monochrome highlights. Add audio directory picker, add local Metadata support and album art support, embedded lyrics support, karaoke lyrics support with word for word karaoke(if it doesn't have that you'll add it. Then add navigation settings options to configure what shows up in navigation for the app. Next search bitchord on github, take its now playing, lyrics and qeue screens and font as is, perfectly, and wire to our app together with its effects, transitions, icons and sheets, everything. Next add live storage music sync with options to pick a music folder the app will fetch music, in real time instead of needing a manual rescan. Next from bitchord take the online artists screen, Playlist screen and album screen, all it's icons, effects and everything about them AS IS and wire to our app. Next the screen that houses the play lists, library, liked songs e.t.c(aka the library from navigation) please redesign it heavily and polish to properly fit the app. Next take the home screen from retro music you'll search it on github and wire it's layout style into our app while keeping our ui intact. And wire in the custom profile and banner creation just like retromusic that shows up cleanly in the home screen. Wire everything perfectly to be optimized for local offline playback. Keep the lyrics.fm and online features of airmedy. You'll create the new github repository and build and compile and release the apk there. I'll test releases. Add more settings, and options that other offline music players have that airmedy doesn't, like custom artist images and stuff, delete tracks, tag editor, all in airmedy's ui, remember remove the apps pink ui highlights and change to monochrome(black on white mode, white on dark mode) and add amoled theming. You have no time limit. Preserve my instruction and widen it into a much more intricately detailed prompt you'll build from. You may begin, optimize everything to fit local music playback functionality. Remember everything happens on github cloud, no hardware use under any circumstances. Feel free to do your own things that'll benefit the app. Note I'm aiming for the ios27 identical apple music look for my now playing, lyrics, qeue, artist, album and Playlist screen, with effects, font, icon and vectors identical to ios27 apple music rebrand. Begin.

Follow-up owner instructions:

> No need to ask my permission from now on, you are free to commit and push everything as long as compilation and anything heavy doesn't happen locally, also I'm waiting for the signed apk so I can test the app

> Also you used the wrong apple music icon Branding so fetch the black and white new apple music icons ONLY from this figma link and use them: https://www.figma.com/design/76ZkOnp0ccXyl0yzJxgqc8/iOS-and-iPadOS-27--Community-?node-id=507-24673. Use the new branding on the about page as well.

> For the dark and light app icon switch based on system dark or light mode I wanted it to go like this, if your device is dark mode, the app icon will be the official dark apple icon, if your device is light mode it'll switch to the white official apple icon, and the app icon displaying in the about page will also do the same, and the material app icon will be for people with themed icons on in they're device.

> I saw the new pre release so i installed the 2.0.4 apk already. When pressing a track it shows that error at the bottom. Idk if its about audio file support but make the app support all audio files. Mp3 flack dolby all music type audio files. And may i ask you added the in app updafter yes? in that case add the fixes i asked an update on the app instead of me manually downloading off github and reinstalling everything. add check updates in about page. and for pfp and banner it works now but add cropping or resizing for images when adding pfp or banner. and make the app and frostiness slightly adapt to the banner and pfp tone and color. It shouldnt be too strong like material you no it should blend in with our apps ui style. So fix those and push the in app update. As quick as possible. begin

The 2026-12-02 follow-up requires broad FFmpeg audio-format coverage, reliable local playback, delivery through the in-app updater, a manual About-page update check, interactive profile/banner cropping and resizing, and restrained profile-image color blending that preserves the monochrome visual hierarchy. DRM-protected media remains outside the support promise; no decoder replacement or local audio copying is introduced.

The commit/push follow-up authorizes commits and pushes without repeated permission prompts, while preserving the cloud-only build/test restriction, and makes a signed owner-testable APK a release priority. Signing credentials must remain in GitHub Secrets and must never be committed. The Figma follow-ups are authoritative for icon artwork: use only the owner-provided Figma source, with official Default artwork for system light mode, official Dark artwork for system dark mode, matching About artwork, and a separate Material You monochrome layer.

The owner subsequently confirmed creation of **public `Exodi-dio/Music`**, initialization of Git, the initial source/planning commit, and its push to start GitHub Actions.

## 2. Polished build prompt

Create and maintain an unofficial Android application named **Music**, derived from Airmedy's Android application and released under the applicable open-source licenses with complete upstream attribution. Transform the Android companion into a standalone, local-first music player. Remove all desktop pairing, PC library synchronization, MQTT pairing, desktop-discovery, desktop-transfer, and companion-only user journeys without removing lyrics, metadata providers, Last.fm, or other explicitly retained online integrations.

Use Airmedy's existing Compose design language as the application shell. Replace Airmedy branding with Music branding and faithfully reproduce the owner's requested Apple Music rebrand appearance where reusable assets and verifiable references are available. Port BitChord's Now Playing, Lyrics, Queue, Artist, Album, and Playlist experiences—including their typography, icons, vectors, sheets, visual effects, motion, and transitions—then connect them to local library and playback models rather than streaming-only models. Do not substitute unrelated generic screens without recording the deviation. Adapt Retro Music's Home information architecture and custom profile/banner functionality into the Compose shell while retaining visual coherence with Music.

Build a polished library landing screen, configurable navigation, local directory selection, continuously updated folder indexing, comprehensive metadata and artwork handling, line-synced and word-synced lyrics, tag editing, track deletion, custom artist images, and the additional local-player settings documented below. Replace pink accents with neutral monochrome accents in light and dark modes, support AMOLED black, react immediately to in-app and system appearance changes, and provide adaptive and Material You themed launcher icons. Implement separate black and white launcher artwork to the extent Android launchers expose that capability; document and test any platform-imposed limitation honestly.

The application must remain fully useful without a network connection. Network access is an enhancement for lyrics, artwork, scrobbling, and retained integrations—not a prerequisite for browsing or playing local media. Optimize indexing, playback, images, lyrics, and database access for large collections.

All compilation, automated testing, APK/AAB packaging, and release publication must run in GitHub-hosted cloud infrastructure. Do not use an emulator, connected Android device, or other local hardware testing. The owner will install and test published releases. Preserve this document and the implementation plan in the repository, update them as decisions and work evolve, and use them to resume accurately after context compaction.

Keep changes reviewable, attribute reused code and assets, retain license notices, and do not claim visual or functional parity that has not been verified.

## 3. Product principles

1. **Local first:** local media browsing and playback never depend on a desktop or remote service.
2. **Offline by default:** gracefully degrade optional online features when connectivity or credentials are absent.
3. **Faithful UI porting:** preserve ported BitChord composition and motion wherever technically and legally reusable; adapt only its data sources and streaming-only actions.
4. **Coherent shell:** imported screens must use Music navigation, local playback state, monochrome accents, and accessible behavior without losing their defining appearance.
5. **No destructive surprises:** tag writes, artwork replacement, and file deletion require clear scope, error reporting, and confirmation where appropriate.
6. **Large-library performance:** avoid full-library compositions, main-thread I/O, repeated metadata extraction, unbounded image caches, and per-frame database reads.
7. **Cloud verification:** every published APK comes from a reproducible GitHub Actions workflow; local hardware is never required.
8. **Honest status:** planning, source availability, implementation, CI success, and owner device verification are separate states.

## 4. Functional requirements

### 4.1 Standalone local library and PC-sync removal

- Provide an Android audio directory picker using Storage Access Framework tree URIs and persistable read/write permissions.
- Support one or more user-selected music trees, removable roots, displayed names, and per-root indexing status.
- Scan supported local audio formats recursively without copying files into app-private storage.
- Remove desktop pairing, QR pairing, `_airmedy-pair` discovery, MQTT, PC transfer plans, signed desktop sync messages, companion notifications, and related settings/deep links from the Android product.
- Remove obsolete desktop-sync dependencies, foreground services, receivers, permissions, database pathways, and background reconnect jobs after call-site analysis.
- Retain lyrics providers, the integration identified by the owner as `lyrics.fm`, Last.fm/scrobbling where present, online artwork, and other non-PC Airmedy online features.
- Define behavior for revoked permissions, missing/remounted storage, moved files, duplicate files, and transient I/O failures.

### 4.2 Live folder synchronization and indexing

- Perform a complete initial index after a tree is selected.
- Observe document-tree changes and reconcile additions, modifications, moves where detectable, and deletions automatically while the app runs.
- Add a lifecycle-aware observer plus periodic/work-manager safety reconciliation so changes are not permanently missed when live filesystem events are unavailable for a document provider.
- Coalesce event storms and scan incrementally; do not require a manual Rescan action for normal operation.
- Keep an optional manual Reconcile action for diagnostics and provider recovery, not as the primary synchronization mechanism.
- Update library lists, search, album/artist groupings, and now-playing metadata reactively.
- Never silently delete database history because a storage root is temporarily unavailable.

### 4.3 Metadata, artwork, and tags

- Read local title, album, artist, album artist, track/disc numbers, year/date, genre, composer, comment, duration, and other fields supported by the existing metadata layer.
- Read embedded album artwork and local folder artwork with deterministic precedence and caching.
- Display correct fallbacks for missing or malformed tags and artwork.
- Add an in-app tag editor in Airmedy's UI style, including field validation and artwork replacement/removal.
- Write tags only through supported APIs/codecs; report unsupported or read-only files without corrupting them.
- Refresh affected database rows and visible UI immediately after successful writes.
- Support custom artist images chosen from device storage, with crop/reset controls and locally persisted associations.
- Add track deletion with confirmation, writable-document checks, playlist/library cleanup, and a useful failure message when a provider denies deletion.

### 4.4 Playback and queue

- Optimize Media3/playback-service integration for local files, persistent queues, background playback, notifications, headset controls, and audio focus.
- Preserve queue order, shuffle, repeat, seeking, playback speed where supported, gapless playback, crossfade where supported, and existing sound controls.
- Support play next, add to queue, reorder, remove, clear, save queue as playlist, and queue-to-current-track navigation.
- Ensure deletion or movement of the active track produces deterministic recovery rather than a crash or stale metadata.
- Use efficient duration/artwork loading and avoid unnecessary network lookups during offline playback.

### 4.5 Lyrics

- Read embedded unsynchronized and synchronized lyrics plus compatible local sidecar lyrics.
- Preserve existing online lyrics lookup and manual provider/search controls.
- Support line-by-line synchronized karaoke with active-line motion and tap-to-seek.
- Add word-by-word karaoke for word-timed sources, including parsing, timing interpolation only when explicitly enabled, active-word rendering, smooth progress, and correct seeking.
- Distinguish true word timing from estimated word timing in code and settings; never present estimates as source-accurate timings.
- Handle instrumental gaps, overlapping/adjacent words, punctuation, multiple scripts, RTL text, long lines, and playback-speed changes.
- Provide lyrics appearance controls: size, alignment, dynamic/active styling, background/artwork treatment, and motion reduction.

### 4.6 Ported screens and visual system

- Port BitChord Now Playing, Lyrics, Queue, Artist, Album, and Playlist screens and their associated components, sheets, icons, effects, typography, and transitions.
- Replace streaming/API dependencies with adapters over local Artist, Album, Playlist, Track, Queue, and Lyrics models.
- Retain genuinely useful online actions only when their retained provider supports them; hide or replace streaming-only actions without breaking layout.
- Redesign and polish the Library landing screen containing playlists, liked songs, artists, albums, tracks, folders, genres, composers, and downloads/local sections as applicable.
- Adapt Retro Music Home layout conventions: user identity/banner, greeting, recent/top played content, favorites, and horizontally scannable shelves as supported by local listening history.
- Add profile name/image and Home banner creation/selection/cropping/reset, persisted locally and rendered cleanly at different aspect ratios.
- Keep all imported screens navigable through Music's back stack, mini player, shared playback state, and configurable navigation.
- Target the owner's requested iOS 27 Apple Music rebrand look using verifiable references and reusable assets. Do not fabricate official status or claim pixel parity without reference comparisons.
- Preserve upstream license and asset notices. The app is unofficial and must not claim Apple endorsement.

### 4.7 Branding, themes, and launcher icons

- Set visible app name to **Music** and replace Airmedy names, icons, deep links, application IDs where appropriate, about-page branding, and notification branding.
- Replace pink accent usage with monochrome accents: black/dark-neutral emphasis in light mode and white/light-neutral emphasis in dark mode.
- Support System, Light, and Dark appearance modes with immediate recomposition when the selection or system mode changes.
- Add an AMOLED theme using true-black backgrounds with sufficient foreground contrast and separate surface hierarchy.
- Provide black and white launcher icon variants corresponding to the requested rebrand artwork.
- Supply adaptive-icon foreground/background resources and an Android 13+ monochrome layer for Material You themed icons.
- Implement automatic launcher light/dark switching only through real platform-supported resource/activity-alias mechanisms; document launcher caching and API limitations.
- Provide an in-app icon selector/fallback if automatic system-mode switching cannot be made reliable across launchers.
- Use appropriately licensed/redistributable fonts and vector resources; record provenance for every imported asset.

### 4.8 Navigation and settings

- Add Navigation settings to show/hide supported destinations and reorder them where the architecture permits.
- Always retain at least one reachable primary destination and a path to Settings; validate invalid persisted configurations.
- Apply changes immediately and preserve each visible destination's back stack where practical.
- Organize settings into clear Airmedy-style sections: Appearance, Navigation, Library, Folders, Metadata & Artwork, Lyrics, Playback, Audio, Queue, Home & Profile, Integrations, Storage, Notifications, Privacy, and About/Licenses.
- Add common offline-player options after auditing existing support, including:
  - theme/AMOLED/motion and icon controls;
  - library tab/order, sorting, sorting direction, grid/list sizing, and visible metadata;
  - folder inclusion/exclusion and ignore rules such as `.nomusic` where feasible;
  - minimum track duration and exclusion of short recordings;
  - replay gain/volume normalization, equalizer, crossfade/gapless, playback speed, skip intervals, resume, and remember-position controls;
  - headphone/Bluetooth resume, audio-focus behavior, ducking, and becoming-noisy pause;
  - sleep timer and end-of-track behavior;
  - lyrics source priority, auto-download, word timing, text size, and translation/romanization where supported;
  - artwork source priority, custom artist images, download/cache controls, and placeholder behavior;
  - blacklist/hidden tracks, playlist options, favorites behavior, and listening-history controls;
  - tag-editor and deletion confirmations;
  - cache management, export/import of app-owned settings/playlists where practical, and diagnostics.
- Avoid duplicate or nonfunctional settings. Every exposed control must have an implemented effect and persisted state.

### 4.9 Reliability, accessibility, and performance

- Use pagination/lazy lists and stable keys for large libraries.
- Move scanning, metadata I/O, tag writes, artwork transforms, and lyrics parsing off the main thread.
- Bound image and metadata caches and handle low-memory conditions.
- Support content descriptions, scalable text, touch targets, contrast, reduced motion, and TalkBack traversal on imported screens.
- Handle process recreation, revoked storage access, malformed media, empty libraries, very long tags, missing artwork, and offline mode.
- Add unit tests for parsers, reducers, library reconciliation, navigation validation, settings migration, and tag/artwork precedence.
- Add Compose screenshot/golden tests where cloud-only execution is practical and stable; do not require a local emulator.

## 5. Build and release requirements

- Maintain GitHub Actions for host-side unit tests, Android lint/static checks, and assembly of debug and release APKs.
- Build native dependencies in CI or pin and verify trusted prebuilt artifacts with checksums and provenance.
- Publish installable APK artifacts for owner testing and attach the appropriate APK to GitHub Releases.
- Use a unique application ID and version scheme; document signing behavior without committing private keys.
- Include release notes with implemented features, known limitations, source commit, workflow run, and checksums.
- Never require local device/emulator testing as part of the development workflow.
- The owner performs on-device acceptance testing; issues found there become new tracked implementation tasks.

## 6. Acceptance criteria

The product is not considered complete merely because an APK assembles. Completion requires:

1. No desktop/PC pairing or synchronization journey remains, while retained online integrations still work.
2. A fresh user can choose local folders, see automatic indexing and live updates, browse, search, and play entirely offline.
3. Local tags, embedded/folder art, embedded/sidecar lyrics, line karaoke, and true word karaoke are supported according to the documented source precedence.
4. The six requested BitChord screen families are wired to local data with their reusable visual/motion assets and no streaming-only dead ends.
5. Home/profile/banner and the redesigned Library are polished and responsive.
6. Music branding, monochrome accents, live appearance switching, AMOLED, adaptive icons, and themed monochrome icons are present; launcher-mode limitations are explicit.
7. Navigation configuration and all other exposed settings work and persist.
8. Custom artist artwork, tag editing, and safe track deletion work with document-provider errors handled.
9. Automated cloud checks pass and a GitHub Release contains a cloud-built APK, notes, and checksum.
10. Known deviations or untestable device behaviors are listed rather than hidden.

## 7. Source and asset governance

- Airmedy, BitChord, and Retro Music source revisions, reused code/assets, and modifications must remain recorded with appropriate credits and license notices in the public repository.
- The owner explicitly states that this is a personal app and that licensing must not be a bottleneck. Do not defer or substitute requested code, fonts, vectors, icons, effects, or Apple-style branding merely because provenance review is incomplete. Proceed with the owner's requested implementation while keeping accurate origin/modification records.
- Apple names, icons, fonts, and other referenced assets may be used for this owner-directed personal build. Do not claim Apple endorsement or that Music is an official Apple product.
- No private signing keys, API secrets, tokens, or personal media files in source control.

## 8. Change control for this brief

The owner may refine requirements in later messages. Append material changes with dates and update the implementation plan in the same change. Do not silently remove a requirement. Mark any technically impossible, platform-limited, licensing-blocked, or deferred item with evidence and an explicit status.

## 9. Player-only migration after rollback — 2026-12-05

After abandoning the full 3.0.0 migration, the owner requested a new, narrowly scoped implementation starting from Music 2.0.5:

> Now for the pfp and banner, remove them from v2.0.5, and for the now Playing screen, lyrics and queue. Take these specific screens ONLY directly from bitchord, not cloning, not writing stuff yourself, migrating line for line, code for code, together with settings only related to the now Playing screen, take it's fonts, blurr effects background effects, basically everything that defines these screens AS IS. and port to v2.0.5.

Accordingly:

- Start from exact 2.0.5 source commit `d3c1762f5f5a0587a8ad787c40437f377a60d7d2`.
- Remove the Retro profile card, profile editor and profile-accent presentation. Stored local libraries/playlists are not deleted as part of that UI removal.
- Port only BitChord's Now Playing, Lyrics, Queue and player-related settings with the actual implementations, fonts, icons, artwork, blur/background effects, transitions, sheets and behavior. No BitChord Home, Library, Replay or detail screens are authorized in this slice.
- Preserve Music's native FFmpeg/AAudio playback, SAF library, local queue persistence, metadata, lyrics providers, favorites, integrations and updater. Streaming-only actions remain hidden and do not replace local playback.
- The candidate is Music 2.0.6 (`versionCode 20`). Cloud verification and owner device acceptance remain separate.

## 10. Tune 2.0.7 owner touch-ups — 2026-12-05

After installing 2.0.6, the owner requested:

> Don't worry I installed it already only a few bugs, first the bitchord font should apply to the track name on the now Playing screen and queue as well, other than that everything is spot on, the OLED appearance option has insights ui issues so fix those, on playback settings its using bitchord ui toggles font, that area use our ui style, also add the option from bitchord where you can disable and enable fullscreen cover art, also returning to previous screens should eventually leas you to the home screen then an exist confirmation. Instead of returning to previous screens and you leave the app all of a sudden. Finish these touch ups and let me know, and rename to Tune instead of music, next is the window that pops up when you press the 3 dot menu on the now Playing screen, polish that window to fit our ui. Same with wording. Optimize wording and options for local playback. Fix the bugs and release new apk, you did a good job man. Also one more thing, it worked when I opened it before but every time I open the app now it automatically kicks me out, properly fix all these bugs

The owner then clarified:

> The now Playing screen is full screen art by default but it doesn't have it's toggle switch to turn it off to the regular card cover art screen. TAKEN FROM BITCHORD OFCOURSE.

Accordingly, the active candidate is **Tune 2.0.7 (`versionCode 21`)** with these focused requirements:

- Fix startup ordering rather than clearing app data or hiding the failure. Preserve the saved library, queue, settings, native FFmpeg/AAudio engine, and updater.
- Scope BitChord's real SF Pro typography to Now Playing, Lyrics, Queue, and their track names. Keep Tune's native typography and Material switches in Playback settings.
- Expose BitChord's persisted **Full-screen cover art** preference in Playback settings. It defaults on; off must return to the regular square/card cover.
- Correct OLED Insights readability, neutral chart semantics, label collisions, and responsive crowding without weakening existing text contrast.
- Polish the player three-dot menu with Tune surfaces/type and local actions only; hide redundant queue insertion and unavailable Mood Radio actions.
- Back pops nested pages, returns another root destination to Home, then asks for exit confirmation on Home instead of closing abruptly.
- Rename visible branding and release assets to **Tune**. The existing repository and `music-X.Y.Z` tag protocol remain for update compatibility; the updater accepts Tune assets and older Music assets.
- Run compilation/tests/package checks only in GitHub Actions. Do not claim the recurring-close fix or visual touch-ups are owner-verified until the owner installs the new APK.

## 11. Tune 2.0.8 settings and menu consistency — 2026-12-06

After the 2.0.7 update, the owner supplied screenshots and requested:

> Great, now a few more minor fixes. You'll push the inapp update with the new improvements so I don't manually download everything since the app works fine functionality wise. As seen by the images, menu windows don't match, the now Playing screen 3 dot menu ui should match our app's menu ui as seen on the appearance settings with the appearance options menu, next wording still resemble bitchord on the 3 dot now Playing screen menu, "saved to downloads-delete" should just read "delete track" in red and remove track info, next, add the "hide lyrics preview" setting in the app from bitchord to toggle of the lyrics previews that show up on the now Playing screen. Next, on the appearance settings screen, both "theme" settings shows the word theme vertically, that's a bug, fix it, playback settings should be removed, and all it's settings options should go to appearances, so take playback settings to appearance settings. Lastly the ui on playback settings doesn't match our app ui, referenced by the sync settings screen. Note, use OUR ui style for EVERY settings screen. And bring back the find lyrics option to the now Playing three dot menu as well, and on the home screen remove the "most replayed" Tab or tag, make the fixes, I'll wait for the update

The active candidate is **Tune 2.0.8 (`versionCode 22`)**:

- Use Tune's anchored popup presentation and `ContextActionMenu` rows for Now Playing, including Find lyrics and a destructive red Delete track action with confirmation. Remove Track info and the Saved to Downloads wording/action.
- Add the persisted Hide lyrics preview switch to Appearance and keep Full-screen cover art working.
- Remove Playback from the Settings root; consolidate working player/audio options in Appearance with native Tune cards, controls, and typography. `SettingsPlayback` may remain only as a compatibility alias.
- Use native Tune UI on every settings route, including Lyrics provider settings, Song transition, Volume normalization, Equalizer, Local music, Integrations, and About.
- Fix the one-character/vertical Theme label regression.
- Remove Home's Most played quick-action chip without deleting listening history or library data.
- Publish a signed in-app update with Tune assets; no manual download workflow or device testing is required from the owner beyond installing the update and accepting the result.

## 12. Adaptive player theme — 2026-12-06

The owner approved Tune 2.0.8 and supplied four artwork-driven player references while explaining the earlier promised feature for Tune's two intended users. The clarified direction is:

> These are all she sent, I don't think queue is present, but then the now Playing screen as a whole determines the queue theme anyway. Adaptive will be the now Playing screen theme option name yes. And we'll have to put it at a relevant area or settings section of the appearance settings. The tick button beside favorite is where our menu button sits on our tune ui rn, so that tick will be our 3 dot menu for now Playing screen, and the adaptive theme should be on the now Playing, lyrics and queue screens only, aka the now Playing screen(because they're basically one) think you can pull it off? Because the layout and button button placements are different. Don't build anything yet.

After the design discussion, the owner explicitly authorized implementation and publication:

> Haa, as always I can't count on you genius. Begin and release as official release and not pre release. Once finished let me know I'll go test

The active candidate is **Tune 2.0.9 (`versionCode 23`)**, published as a normal official release rather than a prerelease:

- Add **Adaptive** under Appearance → Full-screen player as a fourth persisted player style. Rename the existing Player background selector to Player style because the new option changes layout as well as color. Default, Legacy, and Simple must remain unchanged.
- Faithfully implement the supplied references' artwork-driven Now Playing presentation, including both full-bleed and square/card cover states, left-aligned title/artist with Favorite and the circular action on the right, large central transport, separate Shuffle/Repeat controls, seek/times/truthful quality information, and bottom Audio output/Lyrics/Queue actions.
- The reference's circular tick slot becomes Tune's existing three-dot menu trigger and opens the same Tune anchored local-actions menu introduced in 2.0.8. Do not add a dummy check/download action or a second menu.
- Apply one cached, contrast-corrected artwork palette across Now Playing, Lyrics, Queue, and their compact player chrome. Keep the rest of Tune monochrome. No Queue redesign is inferred from absent references; preserve its existing local behavior and layout.
- Keep Full-screen cover art, Hide lyrics preview, duration, volume/status visibility, reduced motion/blur, lyrics synchronization/seeking, queue editing/persistence, favorites, output, and every existing playback callback working. Preserve native FFmpeg/AAudio playback and the app shell.
- Run compilation/tests/package checks only in GitHub Actions. Publish `music-2.0.9` with `prerelease: false` and Tune assets for the in-app updater. Owner/her device acceptance remains separate from implementation and cloud verification.

## 13. Adaptive consistency and updater repair — 2026-12-06

After installing 2.0.9, the owner supplied current-vs-reference screenshots and reported:

> We're close, ui is just broken, also the theme should remove the volume thingy from now Playing screen too, also the fullscreen artwork on this theme didn't blend, it was buggy, themed now Playing screen should not have lyric preview, put back the star over the heart button for the favourite button, same with the menu button all as is from our regular now Playing screen. Also when switched to themed now Playing screen, all appearance options related to now Playing that actively adds or removes aspects will be grayed out, only full screen artwork toggle should be left, no volume slider on themed by default, because the references don't have that, also the inapp updater doesn't work, so in the build, everytime there's a new update a please update window pops up everytime you open the App with a cancel and update, the updater should download apps quick, and also when I install new releases over the older already installed versions they aren't compatible and don't install over so make the apks compatible.but yeah fix the inconsistencies

The active candidate is **Tune 2.0.10 (`versionCode 24`)**, again published as an official release:

- Adaptive uses the regular Now Playing `CircleGlyph` Star and More controls and the existing anchored menu. Remove its lyric preview and volume slider, scale oversized lyric text to the references, and feather full-bleed artwork smoothly into the cover-derived background without a hard seam.
- Under Adaptive, disable and gray out all player-specific appearance switches that would add/remove/alter the reference presentation; only Player style and Full-screen cover art remain interactive. Global app theme/transparency and nonvisual playback/audio actions remain available. Preserve those settings for Default/Legacy/Simple.
- Every app launch checks for a newer release and presents **Please update** with **Update** and **Cancel** until the new version is installed. Repeated checks within one launch do not duplicate the prompt. Manual About checks continue to work.
- Use larger buffered download reads and throttled progress publication to reduce overhead and open the package installer promptly after a complete download.
- Require the established `me.misa198.airmedy.app` package identity and stable signing certificate in the release workflow. Missing signing secrets must fail the build; never generate a replacement release key. Verify the exact certificate on both APK variants before publication.
- Android cannot install an APK signed with one certificate over an installation signed with another. Stable Tune/Music releases using the established certificate update in place; an installation from an obsolete ephemeral/different key requires a one-time uninstall/reinstall and cannot be made cross-signature compatible by a new APK.
- Run all compilation/tests/package checks in GitHub Actions and verify the official release and updater resolution. Owner visual/install acceptance remains separate.

## 14. Adaptive lyrics, multi-color artwork, and reference geometry — 2026-12-07

After testing 2.0.10, the owner supplied eight current/reference images and clarified:

> We're incredible close, just that lyrics screen is messed up, the lyrics layout should remain identical to the regular now Playing theme, color just changes, also the adaptive elements as you see in the last two reference images is all icons, bars, pause, resume, forward backward all those stuff should pull a color from the album art, while the background pulls something else, the now Playing ui is suppose to pull primary and secondary colors from the album art, look at the green kvibaba song, the album art is green and red, the background is green but the rest is white, the rest are supposed to be red, since the album art has red elements. Get what I mean? Also on the placements of the components on the now Playing screen I have them highlighted and stuff, the stuff circled in red should be removed, and on the reference images the white circling is to show you were the components are placed, ours should match its placements and sizes exactly, got that? Don't build yet just say noted and I'll tell you to begin

The owner then asked for a fresh statement of intent and explicitly said **Begin**. The active candidate is **Tune 2.0.11 (`versionCode 25`)**:

- Adaptive Lyrics retain the regular Now Playing `LyricsPanel` typography, 34sp/41sp synced and 30sp/38sp plain type, 30dp parent gutter/bleed contract, 54dp header artwork, 60dp header, status line, scrubber/transport spacing, and regular player action row. Remove the 2.0.10 78% text scaling and custom panel geometry; only colors change. Lyrics interactions, translation/romanization, picking, and provider actions remain connected.
- Preserve separate color roles from the same cached artwork decode: a dominant cover color owns the background, while a visibly distinct chromatic swatch owns Adaptive's primary/secondary foregrounds. Title, artist, lyrics, Favorite/More, transport, seek bar/timestamps, Shuffle/Repeat, and Audio output/Lyrics/Queue icons must not collapse to white on a multicolor cover. The green/red example must be able to yield a green background with red controls. Correct lightness for legibility without replacing the selected hue with generic white/black; monochrome covers retain a neutral fallback.
- Remove the Adaptive main screen's extra origin and output captions and duplicate footer More action. Keep the regular Star/More metadata controls and the reference's three-action Audio output/Lyrics/Queue footer. Keep main-player ordering and control sizes scoped to Adaptive; Default, Legacy, and Simple remain unchanged.
- Preserve 2.0.10's removed lyric preview/volume slider, smooth full-bleed blend, disabled unsupported Appearance switches, updater behavior, package identity, and stable signing.
- Run compilation/tests/package checks only in GitHub Actions and publish an official release after CI. Cloud success is not pixel-parity or owner device acceptance.

## 15. Updater release-order hotfix — 2026-12-07

Post-publication verification found GitHub's releases API returning `music-2.0.9` before `music-2.0.11`. `GitHubAppReleaseSource.latestAndroidTag` used the first compatible entry, so the updater could offer an older release. The abandoned `music-3.0.0` prerelease also remains in the repository and must never be selected.

The follow-up candidate is **Tune 2.0.12 (`versionCode 26`)**, retaining all 2.0.11 Adaptive repairs. It selects the highest parseable numeric `music-X.Y.Z` version among published, non-draft, official (`prerelease: false`) releases with APK assets, independent of API order. Exact-tag downloads still prefer `Tune-X.Y.Z.apk` with Music compatibility fallback. Regression coverage must prove that API order 2.0.9 / prerelease 3.0.0 / official 2.0.11 selects 2.0.11 and that prereleases are rejected. Cloud verification and an official release remain mandatory.

## 16. Joi Tunes Adaptive overhaul — 2026-12-07

The owner identified the reference app as the iOS-exclusive **Joi Tunes**. No IPA was obtained; the owner instead supplied three screen recordings and current reference images. The new authoritative instruction is:

> We have to build this 1:1 btw 🥲 I'm sorry the site couldn't let me install the api, and font variation is a feature, it uses the regular sf fonts our player has by default, honestly I think our adaptive theme option is supposed to get an insane overhaul. We have to clone this now Playing, lyric and queue ui 1:1 LITERALLY. EFFECTS AND ANIMATIONS AND ALL

The owner then restored and expanded the output requirement:

> And bring back the button I told you to remove before, yk the one I crossed in blue, sent the image again, bring them back but give them offline functionalities. It should be usable, that way it can be available on the adaptive theme were cloning just like the references have. And also the fonts, remember, are a feature, maybe in appearances where you pick the fonts you want for your player. Dude, let's clone the FUCK out of these references literally picture perfect. All now Playing screen, lyrics screen, queue screen together with layout, effects, animations. EVERYTHING. We HAVE to do this. Actually.

Tune 2.0.12 therefore includes a full Adaptive replacement rather than the earlier incremental 2.0.11 deck adjustments:

- Reproduce the supplied Joi Now Playing hierarchy: full-bleed/card artwork, left title/artist with Star and Tune More discs, one transport row containing Shuffle/Previous/Play-Pause/Next/Repeat, timestamps and truthful quality above a thumbed progress bar, and Audio output/Lyrics/Queue/More footer actions. Restore Audio output using Tune's working local output sheet; it must not be decorative or require a network service.
- Preserve regular lyric alignment and word/line behavior while using Joi's compact artwork/title/Star-More header, font variation, blurred inactive lines, background treatment, and the same Adaptive transport/scrubber/footer deck. Main → Lyrics → Queue transitions must preserve that unique deck rather than swapping in regular-theme controls.
- Reproduce the supplied Queue composition: compact header, duration/track-position summary, circular queue actions, Continue Playing/source context, draggable local rows and row menus, with the same transport/scrubber/footer deck and local queue editing/persistence.
- Add a native Appearance font selector for Adaptive lyrics. SF Pro is the default; include real persisted alternatives corresponding to the references (including typewriter and blackletter), preserve Arabic-script fallback behavior, and update lyrics immediately.
- Extract palette roles from artwork as in the references: background/wash and distinct foreground/secondary accents. Preserve contrast and readable status icons without forcing white controls on multicolor artwork.
- Use the videos, not the earlier approximated layout, as the source of truth for dimensions, ordering, effects, transitions, selected states, and panel motion. Record measured evidence in `docs/research/`; do not claim picture-perfect/device parity from source inspection alone.
- Keep the numeric official-release updater fix in this same 2.0.12 candidate. Build/test/package only in GitHub Actions after the overhaul; owner visual acceptance remains the final gate.

**Owner acceptance:** On 2026-12-07, after installing 2.0.12, the owner approved the result: “Bro. Bro. Broo. I love you😭😭you made it PERFECTTTT.”

## 17. Black launcher, expanded fonts, and updater acceptance — 2026-12-07

After approving 2.0.12, the owner requested final touch-ups before sharing Tune:

> Alright now it's just a few touch ups before I send the that girl I told you about. The update system and the app icon. Make the default app icon black, even if I'm installing on lightmode the app icon remains black. And add more fonts for the adaptive players, hope you got taste cuz I need esthetic fonts alright. Then release as a full release I wanna see if the currently installed app will pick up the new version because 2.0.11 didn't, I manually pressed updates too and it'd just say checking updates then quickly stop empty

The active candidate is **Tune 2.0.13 (`versionCode 27`)**:

- Use the existing official Figma Dark launcher/About artwork in both default and night resources. Light mode must no longer select the white Default artwork or white adaptive background. Preserve the separate Material You monochrome layer and all density fallbacks. The release workflow must reject mismatched default/night resources.
- Expand Adaptive lyrics from four to twelve persisted fonts. Keep SF Pro default and the existing Serif/Typewriter/Blackletter choices; add Instrument Serif, Playfair Display, DM Serif Display, Cormorant Garamond, Space Grotesk, Comfortaa, Caveat, and Dancing Script. Use static Regular/Bold instances for reliable Android rendering, preserve Arabic-script fallback, and package each family's SIL OFL text.
- Publish an official (`prerelease: false`) release and verify the live updater selects `music-2.0.13` / `Tune-2.0.13.apk`. Tune 2.0.12 contains the numeric official-release selection fix and is the supported in-place updater test baseline.
- Tune 2.0.11 itself used the first API-compatible release, which could be older and made its manual check return no update. That old APK cannot repair itself; it requires one manual upgrade to 2.0.12 or newer. Do not claim that 2.0.13 fixes the already-installed 2.0.11 updater retroactively.
- Preserve the owner-approved Joi player, stable package/certificate, cloud-only builds/tests, and separate owner visual/updater acceptance.

## 18. Personal repository presentation and owner-authored releases — 2026-12-07

The owner requested a final public-repository cleanup:

> Alright polish the repository and put the dark icons branding. Name it to tune. And on release only write what's new and bug fixes only, and release only the normal apk and not the unminified, is it really necessary, and humanize everything, no development-tool attribution. Especially the description please humanize it, and the repository icon should be the dark icon branding. Quick, and publish releases using my profile and not a bot.

The owner then clarified that the repository does not need upstream source links or a build breakdown because it is for personal use by the owner and one other person.

- Repository renamed from `Exodi-dio/Music` to **`Exodi-dio/Tune`**. Its description is now natural and download-focused: “Tune is a local music player for Android, with adaptive artwork themes, synced lyrics, custom fonts, and offline playback.”
- The README contains only the dark Tune banner, a concise product description, feature highlights, and download/install guidance. It does not list upstream sources, build internals, or development history. Existing LICENSE/NOTICES files remain intact for compliance without cluttering the landing page.
- `.github/social-preview.png` supplies the dark Tune branding at 1280×640 and is used by the README. GitHub's actual repository social-preview upload is available only through repository web settings, not a supported public API; do not claim that web setting changed unless it is separately verified.
- `Tune Signed APK` builds, verifies, and uploads only the normal `Tune-X.Y.Z.apk` and its single-entry `SHA256SUMS`. It no longer builds or publishes an unminified APK, and it no longer publishes releases through the Actions bot.
- Releases are created through the authenticated **Exodi-dio** GitHub profile. Notes contain only **What's new** and **Bug fixes**, written naturally without build metadata, automated changelog text, or assistant attribution.
- The `music-X.Y.Z` tag protocol remains for updater compatibility. The legacy `Exodi-dio/Music` releases API was verified to redirect successfully to the renamed repository, so already-installed versions can continue resolving releases.
- Compilation, tests, and APK packaging remain cloud-only. Owner-profile release publication is a separate explicit exception to the former all-publication-in-Actions rule and supersedes it.

## 19. Adaptive two-color refinement and prerelease iteration — 2026-12-07

The owner supplied fresh current/reference comparisons and requested the next improvement cycle:

> It's perfect now, alright, now we're focusing on purely improvements and feature additions. First do you see the difference between our app and the reference. Ours the blend is darker while it's supposed to be brighter, and the controls and other ui adapt to a secondary color from the album art, in our case there's some red. We have to create a proper adaptive behavior. With primary and secondary color adaptation instead of ours Wich is just a tone of the adapted color. And yes some of the time it does what it's supposed to as seen by the white ones, it sometimes doesn't do what it's supposed to, as seen in the purple and orange one. The player should adapt to two different colors. That's it, switch on the blur options for the adaptive theming. And add an appearances options to customize the navigation dock and remove insights, everything else in the navigation dock is default so can't be toggled. And bring fluid transitions to the adaptive theming switching from now Playing to lyrics to queue similar to the default themes because it's a bit choppy. And you see the slight space in the button on the bottom of the now Playing screen in the reference, ours has literally no space underneath, add slight space there and SLIGHTLY make the elements below the track bar smaller. And the non fullscreen adaptive theme looks weird, the cover is to low and small, make it the same size as the regular theme as you see. And release as pre release, I'll test before you make as latest release so I can try trigger update in the app. Make sure the latest release triggers the inapp update. Don't start anything yet, just confirm you understand. Then I'll tell you to begin

The owner then explicitly said **Begin** and clarified: **“remember, pre release, I'll test, we improve if needed, until I say latest release.”** The active candidate is **Tune 2.0.14 (`versionCode 28`)** and must remain a GitHub **prerelease**, not latest, throughout owner-led iteration.

- Adaptive's dominant artwork color owns a brighter primary background/wash. A genuinely separate artwork hue owns secondary controls/ink; same-hue lighter/darker shades must not win merely because they have a larger population. Neutral covers retain neutral fallbacks. Preserve contrast correction without replacing every multicolor accent with white.
- Keep the blurred cover mounted across Now Playing, Lyrics, and Queue. Adaptive bypasses the shared backdrop's additional black scrim and uses its own primary-color wash; other player themes retain their existing backdrop treatment.
- Enable **Reduce dynamic blur** and **Blur unfocused lyrics** while Adaptive is selected. Other Adaptive add/remove switches remain disabled except Full-screen cover art.
- Keep the transport/scrubber/footer deck mounted across pane changes; animate only the changing content and metadata with restrained directional motion, honoring reduced motion. Do not crossfade duplicate control decks.
- Add **Appearance → Navigation dock → Show Insights**. Home, Library, and Settings remain fixed and cannot be toggled. Hiding Insights immediately reflows the dock and selection indicator; all root stacks remain intact.
- Add slight bottom breathing room, reduce only footer target/icon sizes slightly, and make non-fullscreen Adaptive artwork follow the regular player's 30dp gutter and 20dp/60dp title reservation so it is not low and undersized.
- Build/test/package only in GitHub Actions. Publish only the normal APK and checksum through the owner's **Exodi-dio** profile, with notes limited to **What's new** and **Bug fixes**.
- **Updater boundary:** Tune 2.0.13 and this candidate intentionally reject GitHub prereleases. Consequently 2.0.13 cannot discover the 2.0.14 prerelease automatically. The owner installs the prerelease manually for visual testing. After approval, publish a new official version so the installed prerelease can exercise the real in-app update path; do not mark 2.0.14 latest or claim that stable 2.0.13 can detect it. The existing highest-numeric official-release selection remains covered by host tests.

## 20. Clear full-screen Adaptive artwork — 2026-12-08

After testing the 2.0.14 prerelease, the owner supplied current/reference screenshots and requested the final artwork corrections:

> Tested it and I have 2 final fixes, our player, the gradient overlaps the album art and tints it, and it's ABIT too enlarged and low res, use the screenshot as reference, see how the gradient isn't tall, and the top half is crystal clear? Fix those, release next pre release, I'll test it and give you the heads up on the latest releases update. And the last fix: disable fullscreen artwork toggle for the adaptive theme, I noticed it suits fullscreen artwork by default more than without it.

The owner also explicitly confirmed that **Default, Legacy, and Simple are perfect as they are**; no rendering or preference behavior may change for those themes.

The next candidate is **Tune 2.0.15 (`versionCode 29`)**, again a prerelease rather than Latest:

- Adaptive always uses full-screen artwork on phone-sized fullscreen players, independent of the previously saved card preference. Appearance shows Full-screen cover art on but disabled while Adaptive is selected. Do not overwrite the saved preference; it still applies when another player style is selected.
- Keep the upper artwork free of color overlays. Place Adaptive's primary-color wash behind the raw cover and reveal it only through a short bottom alpha fade, rather than painting a tall tinted gradient over the image.
- Reduce excessive center-crop enlargement by using top-aligned `ContentScale.FillWidth` only for Adaptive's hero and its AutoMix still transitions. Preserve the existing 1200px cover request. Default, Legacy, Simple, mini players, and other cover call sites retain `ContentScale.Crop` and center alignment.
- Shorten the hero/fade region to match the supplied reference: a 58% viewport hero with the final 28% of that region reserved for the fade. The upper artwork stays sharp and untinted while the backdrop remains continuous across Lyrics/Queue.
- Keep all 2.0.14 palette, blur, deck-motion, footer, and dock improvements. Publish only the normal APK/checksum through Exodi-dio with What's new and Bug fixes notes. Do not mark the release Latest; the owner will explicitly approve the later official/update test.

## 21. Reference-matched crop and real bottom blur — 2026-12-08

After installing 2.0.15, the owner supplied a current Gone screenshot and the reference again. The width-fit correction left a hard horizontal edge and a flat lower field instead of the reference's blurred transition. The owner clarified:

> Alright yk what, scale hhe artwork properly and fix the blur. It should be EXACTLY like the reference. That's the only issue

The next candidate is **Tune 2.0.16 (`versionCode 30`)**, still prerelease only:

- Replace the overcorrected hero-only `FillWidth` with a moderate `Crop` inside the shorter 58% viewport. This is less enlarged than the original 68% center-crop but fills the entire fade viewport, preventing an early hard edge.
- Scope that crop and top alignment to a new `heroArtwork` slot only. Adaptive's Lyrics/Queue thumbnails and wide card retain their original centered cover rendering; all other themes and mini players remain unchanged.
- Draw a real 24dp blurred copy of the exact same hero crop beneath the sharp cover. Reveal the blur from 56% to 96% of the hero while the sharp cover remains opaque through 72% and fades out by 96%. The upper art remains untinted, and the lower transition comes from identical pixels rather than a separately scaled flat backdrop.
- Keep the primary wash behind both layers, the 2.0.15 disabled/on Adaptive cover switch, and every other approved improvement. Build/test/package in GitHub Actions and publish only the normal APK/checksum as an Exodi-dio-authored prerelease. Do not mark Latest without the owner's explicit heads-up.

## 22. Exact artwork background and seamless settle — 2026-12-08

After testing 2.0.16, the owner reported that its background color looked off and its blend still showed an abrupt band. The clarified vision is:

> Tested the apk, we're ALMOST there the colors are just off again and the blend isn't seemless, it's like an abrupt fade as you can see, fix that and the color too cuz it looks "off" especially the background color, or let's do this, the background color should be the EXACT color of the album art, the ui is the one that adapts. I think that's how it's supposed to be? Do you see my vision

The next candidate is **Tune 2.0.17 (`versionCode 31`)**, still prerelease only:

- Use the artwork's sampled lower-edge RGB value directly for Adaptive's background/wash. Do not shift its HSL lightness/saturation or lay an independently scaled/tinted full-screen backdrop over it. Only the secondary UI ink and control surfaces may receive contrast adjustments.
- On Main, remove the separate full-screen blurred/tinted backdrop. The exact lower-edge background remains behind the hero; Lyrics/Queue retain their shared blur treatment.
- Replace linear alpha ramps with smoothstep transitions. The sharp layer remains opaque through 72%, then eases out by 96%. The same-image blur eases in from 48–88%, then eases out from 96–100% into the exact background RGB. This prevents both an abrupt band and a hard edge at the viewport boundary.
- Keep the 2.0.16 crop, real 24dp same-image blur, disabled/on Adaptive cover switch, and every other approved improvement. Default, Legacy, Simple, mini players, and non-Adaptive palettes remain unchanged.
- Build/test/package in GitHub Actions and publish only the normal APK/checksum through Exodi-dio as the next prerelease. Do not mark Latest without the owner's explicit approval.

**Owner acceptance and promotion:** On 2026-12-08 the owner tested 2.0.17 and said **“Alright it's perfect now. Drop as latest release.”** The same Exodi-dio-authored release was promoted without rebuilding or changing its assets. It is now `prerelease: false`, `draft: false`, and GitHub Latest. Live official-release selection resolves `music-2.0.17` / `Tune-2.0.17.apk`; SHA-256 remains `624e7b29a4d9248c0a881ddfeec3ad38278af1586f4b81443599d16c820ced5a`. Older stable-signed installations can update in place; an installation already on 2.0.17 does not prompt for the same version.

## 23. Smoothness, artist artwork, folder performance, and cleaner Home — 2026-12-14

Starting from the Tune 2.0.20 prerelease, the owner requested the next prerelease with these improvements:

> Alright, were on pre release 2.0.20, next pre release add these improvements, ui smoothness, artist screen cache and custom artist image option to add your own artist image, better transitions, our liquid glass doesn't work so remove our liquid glass to previously what it was before, that blurr. Next, transitions everywhere. Fluid, optimizations for lower end devices while keeping effects and everything intact, like make the app buttery smooth, better performance, storage permission access for better folder synching, fast on large folders too. Remove the reduce animations options for the adaptive theme. And redesign the home screen to be LEAGUES cleaner, better and esthetically good looking

The owner then explicitly authorized implementation, additional polishing and prerelease delivery:

> Also you do more polishes where I missed, fix what needs to be fixed and drop the next pre release I'll go test. Begin

The active candidate is **Tune 2.0.21 (`versionCode 35`)**:

- Remove the nonworking Liquid Glass/refraction path and restore the pre-2.0.20 Haze backdrop-blur presentation. Keep the existing translucent materials, legibility, accessibility fallbacks, artwork effects, and player behavior; do not replace the whole visual system with opaque screens.
- Add restrained, fluid transitions across root destinations, nested pages, details, player panels, sheets, dialogs, and changing content. Avoid duplicate control decks, full-library recompositions, unbounded image/cache work, and always-on expensive effects. Preserve effects while reducing their cost on lower-end devices.
- Cache artist-screen data/artwork efficiently for repeat visits and large libraries. Provide a working custom artist image picker with crop, persistence, immediate refresh, and reset to the derived/default image.
- Give storage/audio permission a real role in local folder access and synchronization without requesting broad all-files access. Make initial and repeat scans efficient on large trees, coalesce redundant work, and preserve SAF/offline behavior and unavailable-root history.
- Remove Adaptive-specific Reduce animations controls without removing Android's reduced-motion accessibility behavior or unrelated blur controls.
- Redesign Home with a much cleaner hierarchy, restrained surfaces, compact quick actions, prioritized shelves, and bounded single-row track previews. Keep existing local navigation/playback actions working.
- Include only additional fixes that are inspected and connected; expose no decorative or nonfunctional settings. Run compilation/tests/package checks only in GitHub Actions and publish only the normal signed APK/checksum as an Exodi-dio-authored prerelease. Do not mark 2.0.21 Latest; owner device and visual acceptance remain separate.
