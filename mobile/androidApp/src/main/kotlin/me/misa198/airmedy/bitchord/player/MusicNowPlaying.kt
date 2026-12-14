package me.misa198.airmedy.bitchord.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import me.misa198.airmedy.bitchord.components.MenuAnchor
import me.misa198.airmedy.ui.components.AnchoredPopupMenuHost
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import me.misa198.airmedy.PlaybackModel
import me.misa198.airmedy.bitchord.AppUi
import me.misa198.airmedy.bitchord.LyricsProviderState
import me.misa198.airmedy.bitchord.lyrics.LyricsProviderOption
import me.misa198.airmedy.bitchord.lyrics.lyricsProviderIdFromSource
import me.misa198.airmedy.bitchord.adapter.MusicSongAdapter
import me.misa198.airmedy.bitchord.adapter.bitChordLyrics
import me.misa198.airmedy.bitchord.adapter.bitChordLyricsSource
import me.misa198.airmedy.bitchord.model.LikeStatus
import me.misa198.airmedy.bitchord.model.QueueTier
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.bitchord.playback.PlaybackPosition
import me.misa198.airmedy.bitchord.settings.AppSettings
import me.misa198.airmedy.bitchord.theme.BitChordTheme
import me.misa198.airmedy.bitchord.utils.guardSheetFromContentTouches
import me.misa198.airmedy.lyrics.LyricsSearchResult
import me.misa198.airmedy.player.PlaybackState
import me.misa198.airmedy.player.RepeatMode
import me.misa198.airmedy.settings.ThemeMode
import me.misa198.airmedy.sync.LibraryTrack
import me.misa198.airmedy.ui.screens.isFavorite
import me.misa198.airmedy.ui.theme.AirmedyTheme

internal fun musicQueueTier(
    trackId: String,
    userTrackIds: Set<String>,
    autoplayTrackIds: Set<String>,
): QueueTier = when {
    trackId in userTrackIds -> QueueTier.USER_QUEUE
    trackId in autoplayTrackIds -> QueueTier.AUTOPLAY
    else -> QueueTier.CONTEXT
}

/** Mounts BitChord's real player and sheet motion over Music's local engine. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MusicNowPlaying(
    visible: Boolean,
    playback: PlaybackModel,
    lyricsProviders: List<LyricsProviderOption>,
    menuThemeMode: ThemeMode,
    onDismiss: () -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String?, String) -> Unit,
    onOpenPlaybackSource: () -> Unit,
    onListenTogether: () -> Unit,
    onQueueAddAllToPlaylist: (List<Song>) -> Unit,
    onFindLyrics: (Song) -> Unit,
    onDeleteTrack: ((Song) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val adapter = remember(context) { MusicSongAdapter(context.filesDir) }
    val state = playback.state
    val item = when (val current = state) {
        is PlaybackState.Preparing -> current.item
        is PlaybackState.Playing -> current.item
        is PlaybackState.Paused -> current.item
        else -> null
    } ?: return
    val reduceMotion by PlayerSettings.reduceAnimation.collectAsStateWithLifecycle()
    var mounted by remember { mutableStateOf(false) }
    if (!visible && !mounted) return
    val queueTracks = playback.queueTracks
    val tracksById = remember(queueTracks) { queueTracks.associateBy(LibraryTrack::id) }
    val track = tracksById[item.trackId] ?: LibraryTrack(
        id = item.trackId,
        title = item.title,
        artists = item.artist,
        album = item.album,
        albumId = item.albumId,
        artworkPath = item.artworkPath,
        audioPath = item.audioPath,
        trackNumber = item.trackNumber,
    )
    val song = remember(track) {
        adapter.song(
            track = track,
            playbackSource = track.album.takeIf(String::isNotBlank),
            playbackSourceId = track.albumId.takeIf(String::isNotBlank),
            playbackSourceType = me.misa198.airmedy.bitchord.model.PlaybackSourceType.BROWSE,
        )
    }
    val queue = remember(
        playback.queue.activeTrackIds,
        tracksById,
        playback.queue.userTrackIds,
        playback.queue.autoplayTrackIds,
    ) {
        playback.queue.activeTrackIds.mapNotNull { id ->
            tracksById[id]?.let {
                adapter.song(it, musicQueueTier(id, playback.queue.userTrackIds, playback.queue.autoplayTrackIds))
            }
        }
    }
    val queueIndex = playback.queue.currentIndex
    val isPlaying = state is PlaybackState.Playing
    val isLoading = state is PlaybackState.Preparing
    val durationMs = when (val current = state) {
        is PlaybackState.Playing -> current.durationMs
        is PlaybackState.Paused -> current.durationMs
        else -> 0L
    }
    val positionMs = when (val current = state) {
        is PlaybackState.Playing -> current.positionMs
        is PlaybackState.Paused -> current.positionMs
        else -> 0L
    }
    val position = remember { PlaybackPosition() }
    LaunchedEffect(item.trackId) {
        position.seeks++
        position.report(positionMs, isPlaying = isPlaying)
    }
    LaunchedEffect(positionMs, isPlaying) {
        position.report(positionMs, isPlaying = isPlaying)
    }

    var menuSong by remember { mutableStateOf<Song?>(null) }
    var menuAnchor by remember { mutableStateOf<Rect?>(null) }
    var lyricsOffsetOpen by remember { mutableStateOf(false) }
    val playerMenuHaze = remember { HazeState() }
    val scope = rememberCoroutineScope()
    var lyricsProviderStates by remember(item.trackId) {
        mutableStateOf<Map<String, LyricsProviderState>>(emptyMap())
    }
    val dock = remember { PlayerDock() }
    val motion = remember {
        PlayerSheetMotion(
            scope = scope,
            dock = dock,
            shown = { mounted },
            setShown = { show ->
                mounted = show
                if (!show) onDismiss()
            },
        )
    }
    motion.windowInfo = LocalWindowInfo.current
    LaunchedEffect(visible, reduceMotion) {
        if (reduceMotion) {
            if (visible) mounted = true
        } else if (visible) {
            motion.open()
        } else if (mounted) {
            motion.close()
        }
    }
    if (!mounted) return

    val sheetDensity = LocalDensity.current
    val confirmSheetValue: (SheetValue) -> Boolean = { value ->
        if (value == SheetValue.Hidden && !reduceMotion) {
            motion.close()
            false
        } else true
    }
    val positionalThreshold = { with(sheetDensity) { 56.dp.toPx() } }
    val velocityThreshold = { with(sheetDensity) { 125.dp.toPx() } }
    val sheetState = rememberSaveable(
        saver = SheetState.Saver(
            skipPartiallyExpanded = true,
            positionalThreshold = positionalThreshold,
            velocityThreshold = velocityThreshold,
            confirmValueChange = confirmSheetValue,
            skipHiddenState = false,
        ),
    ) {
        SheetState(
            skipPartiallyExpanded = true,
            positionalThreshold = positionalThreshold,
            velocityThreshold = velocityThreshold,
            initialValue = if (motion.holding) SheetValue.Expanded else SheetValue.Hidden,
            confirmValueChange = confirmSheetValue,
            skipHiddenState = false,
        )
    }
    LaunchedEffect(visible, reduceMotion, sheetState) {
        if (!reduceMotion) return@LaunchedEffect
        if (visible) {
            sheetState.show()
        } else if (mounted) {
            sheetState.hide()
            mounted = false
            onDismiss()
        }
    }
    DisposableEffect(sheetState) {
        motion.sheet = sheetState
        dock.sheetOffset = motion::position
        onDispose {
            dock.sheetOffset = null
            motion.onSheetGone()
        }
    }
    ModalBottomSheet(
        onDismissRequest = { mounted = false; onDismiss() },
        sheetState = sheetState,
        scrimColor = if (reduceMotion) BottomSheetDefaults.ScrimColor else Color.Transparent,
        shape = MusicPlayerSheetShape,
        containerColor = Color.Transparent,
        dragHandle = null,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        sheetMaxWidth = Dp.Unspecified,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = reduceMotion),
        modifier = modifier,
    ) {
        BackHandler(enabled = !reduceMotion) { motion.close() }
        val sheetWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        DisposableEffect(sheetWindow, reduceMotion) {
            if (!reduceMotion) motion.attachWindow(sheetWindow)
            onDispose { }
        }
        Box(
            Modifier
                .fillMaxSize()
                .offset { IntOffset(0, motion.contentOffsetPx()) }
                .drawBehind {
                    val open = dock.openFraction()
                    if (!reduceMotion && open > 0f && !(open >= 1f && dock.attached)) {
                        val top = motion.position().takeUnless { it.isNaN() } ?: 0f
                        drawRect(
                            color = Color.Black.copy(alpha = 0.32f * open),
                            topLeft = Offset(0f, -top.toInt().toFloat()),
                            size = Size(size.width, size.height),
                        )
                    }
                }
                .guardSheetFromContentTouches(sheetState)
                .onSizeChanged {
                    dock.sheetTravel = it.height.toFloat()
                    motion.laidOut = true
                },
        ) {
            CompositionLocalProvider(LocalPlayerDock provides dock.takeUnless { reduceMotion }) {
                val playerFont by AppSettings.appFont.collectAsStateWithLifecycle()
                BitChordTheme(darkTheme = true, font = playerFont) {
                val latestSong = rememberUpdatedState(song)
                val lyrics = bitChordLyrics(playback.lyrics)
                val repeatMode = when (playback.queue.repeatMode) {
                    RepeatMode.Off -> 0
                    RepeatMode.One -> 1
                    RepeatMode.All -> 2
                }
                val favorite = track.isFavorite()
                NowPlayingScreen(
                    song = song,
                    isPlaying = isPlaying,
                    isLoading = isLoading,
                    position = position,
                    durationMs = durationMs,
                    audioVersionSwitching = false,
                    qualityUpgraded = false,
                    queue = queue,
                    queueIndex = queueIndex,
                    hasPrevious = queueIndex > 0,
                    hasNext = queueIndex >= 0 && queueIndex < queue.lastIndex,
                    repeatMode = repeatMode,
                    shuffleEnabled = playback.queue.shuffle,
                    autoplayEnabled = playback.moodRadioActive,
                    signedIn = false,
                    accountName = null,
                    likeStatus = if (favorite) LikeStatus.LIKE else LikeStatus.INDIFFERENT,
                    onToggleLike = { playback.onFavoriteToggle(track.id, !favorite) },
                    onPlayPause = playback.onPlayPause,
                    onNext = playback.onNext,
                    onPrevious = playback.onPrevious,
                    previousRestarts = { positionMs > 10_000L || queueIndex <= 0 },
                    currentPlaybackSong = { latestSong.value },
                    onBlockedControl = { PlayerPlatform.host.showMessage("This control is unavailable") },
                    onSeek = { target ->
                        playback.onSeek(if (durationMs > 0L) target.coerceIn(0L, (durationMs - 1L).coerceAtLeast(0L)) else target.coerceAtLeast(0L))
                    },
                    onSeekFraction = { fraction ->
                        if (durationMs > 0L) playback.onSeek((fraction * durationMs).toLong().coerceIn(0L, durationMs - 1L))
                    },
                    onToggleShuffle = { playback.onShuffleChange(!playback.queue.shuffle) },
                    onCycleRepeat = {
                        val next = when (playback.queue.repeatMode) {
                            RepeatMode.Off -> RepeatMode.All
                            RepeatMode.All -> RepeatMode.One
                            RepeatMode.One -> RepeatMode.Off
                        }
                        playback.onRepeatModeChange(next)
                    },
                    onToggleAutoplay = { playback.onMoodRadioActiveChange(!playback.moodRadioActive) },
                    onJumpTo = { index -> queue.getOrNull(index)?.let { playback.onQueueTrackSelected(it.videoId) } },
                    onRemoveFromQueue = { index -> queue.getOrNull(index)?.let { playback.onQueueTrackRemoved(it.videoId) } },
                    onMoveInQueue = { from, to ->
                        val ids = playback.queue.activeTrackIds.toMutableList()
                        if (from in ids.indices && to in ids.indices) {
                            ids.add(to, ids.removeAt(from))
                            playback.onQueueReordered(ids)
                        }
                    },
                    onClearQueue = playback.onClearUserQueue,
                    onQueueSwipeToQueue = { _, queuedSong ->
                        addSongToQueue(
                            trackId = queuedSong.videoId,
                            playNext = AppUi.host.swipeToPlayNext.value,
                            onPlayNext = playback.onTrackPlayNext,
                            onAppend = playback.onTrackAddToQueue,
                        )
                        true
                    },
                    onQueueBulkAction = { songs, action ->
                        when (action) {
                            QueueBulkAction.PLAYLIST -> {
                                onQueueAddAllToPlaylist(songs)
                                true
                            }
                            QueueBulkAction.DOWNLOAD -> false
                        }
                    },
                    onQueueRemoveEntries = { entries ->
                        val ids = queueTrackIdsForRemoval(playback.queue.activeTrackIds, entries)
                        if (ids.isEmpty()) {
                            false
                        } else {
                            ids.forEach(playback.onQueueTrackRemoved)
                            true
                        }
                    },
                    onQueueSongMenu = { _, queueSong ->
                        menuAnchor = MenuAnchor.consume()
                        menuSong = queueSong
                    },
                    onQueueAddAllToPlaylist = onQueueAddAllToPlaylist,
                    onOpenMenu = {
                        menuAnchor = MenuAnchor.consume()
                        menuSong = song
                    },
                    onOpenAlbum = onOpenAlbum,
                    onOpenArtist = onOpenArtist,
                    onOpenPlaybackSource = onOpenPlaybackSource,
                    onListenTogether = onListenTogether,
                    lyrics = lyrics,
                    lyricsSource = bitChordLyricsSource(playback.lyrics?.source.orEmpty()),
                    lyricsProviders = lyricsProviders,
                    currentLyricsProviderId = lyricsProviderIdFromSource(playback.lyrics?.source.orEmpty()),
                    lyricsProviderStates = lyricsProviderStates,
                    onSelectLyricsProvider = { provider ->
                        scope.launch {
                            lyricsProviderStates = lyricsProviderStates + (provider.key to LyricsProviderState.FETCHING)
                            try {
                                val results = playback.onSearchLyrics(track, track.title, track.artists)
                                val match = providerLyricResult(results, provider)
                                if (match == null) {
                                    lyricsProviderStates = lyricsProviderStates + (provider.key to LyricsProviderState.NOT_FOUND)
                                } else {
                                    playback.onLyricsSelected(track.id, match)
                                    lyricsProviderStates = lyricsProviderStates + (provider.key to LyricsProviderState.FOUND)
                                }
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (_: Exception) {
                                lyricsProviderStates = lyricsProviderStates + (provider.key to LyricsProviderState.NOT_FOUND)
                            }
                        }
                    },
                    lyricsUnavailable = !playback.lyricsLoading && lyrics.isNullOrEmpty(),
                    lyricsOffsetOpen = lyricsOffsetOpen,
                    onDismissLyricsOffset = { lyricsOffsetOpen = false },
                    windowWidth = LocalConfiguration.current.screenWidthDp.dp,
                    windowHeight = LocalConfiguration.current.screenHeightDp.dp,
                    menuOpen = { menuSong != null },
                    modifier = Modifier.hazeSource(playerMenuHaze),
                )
                AirmedyTheme(themeMode = menuThemeMode) {
                    AnchoredPopupMenuHost(hazeState = playerMenuHaze, dismissKey = song.videoId) {
                        LocalPlayerActionsMenu(
                            song = menuSong,
                            anchorBoundsInWindow = menuAnchor,
                            favorite = menuSong?.let { tracksById[it.videoId]?.isFavorite() } == true,
                            onDismiss = {
                                menuSong = null
                                menuAnchor = null
                            },
                            onToggleFavorite = {
                                menuSong?.let { selected ->
                                    val selectedFavorite = tracksById[selected.videoId]?.isFavorite() == true
                                    playback.onFavoriteToggle(selected.videoId, !selectedFavorite)
                                }
                            },
                            onAddToPlaylist = {
                                menuSong?.let { onQueueAddAllToPlaylist(listOf(it)) }
                            },
                            onFindLyrics = {
                                menuSong?.let(onFindLyrics)
                            },
                            onOpenAlbum = {
                                menuSong?.albumId?.let(onOpenAlbum)
                            },
                            onOpenArtist = {
                                menuSong?.let { onOpenArtist(it.artistId, it.artist) }
                            },
                            onLyricsOffset = { lyricsOffsetOpen = true },
                            onDeleteTrack = onDeleteTrack?.let { delete ->
                                { menuSong?.let(delete) }
                            },
                        )
                    }
                }
                MixViewOverlay(playerMenuHaze)
                }
            }
        }
    }
}

internal fun providerLyricResult(
    results: List<LyricsSearchResult>,
    provider: LyricsProviderOption,
): LyricsSearchResult? = results.firstOrNull { it.providerId == provider.pluginId }

private object MusicPlayerSheetShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Rectangle(Rect(0f, -size.height, size.width, size.height))
}
