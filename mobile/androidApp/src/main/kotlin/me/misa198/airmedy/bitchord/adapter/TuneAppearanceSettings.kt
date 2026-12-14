package me.misa198.airmedy.bitchord.adapter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.chrisbanes.haze.HazeState
import me.misa198.airmedy.bitchord.player.fullBleedArtworkAvailable
import me.misa198.airmedy.bitchord.settings.AppSettings
import me.misa198.airmedy.settings.ThemeMode
import me.misa198.airmedy.ui.screens.AppearanceContent
import me.misa198.airmedy.ui.screens.PlayerAppearanceCallbacks
import me.misa198.airmedy.ui.screens.PlayerAppearanceState

internal data class PlayerSettingsSnapshot(
    val state: PlayerAppearanceState,
    val callbacks: PlayerAppearanceCallbacks,
)

@Composable
internal fun rememberPlayerAppearanceSettings(): PlayerSettingsSnapshot {
    val fullScreenCoverArt by AppSettings.fullBleedArtwork.collectAsStateWithLifecycle()
    val fullScreenDetailCover by AppSettings.fullBleedDetailArtwork.collectAsStateWithLifecycle()
    val lyricsPreviewHidden by AppSettings.hideLyricsPreview.collectAsStateWithLifecycle()
    val syncedLyricsEnabled by AppSettings.syncedLyrics.collectAsStateWithLifecycle()
    val showTotalDuration by AppSettings.showTotalDuration.collectAsStateWithLifecycle()
    val playerTheme by AppSettings.playerTheme.collectAsStateWithLifecycle()
    val adaptiveLyricsFont by AppSettings.adaptiveLyricsFont.collectAsStateWithLifecycle()
    val adaptiveBackgroundStyle by AppSettings.adaptiveBackgroundStyle.collectAsStateWithLifecycle()
    val adaptiveBackgroundMotion by AppSettings.adaptiveBackgroundMotion.collectAsStateWithLifecycle()
    val adaptiveDetailedAudioFormat by AppSettings.adaptiveDetailedAudioFormat.collectAsStateWithLifecycle()
    val adaptiveSharpArtwork by AppSettings.adaptiveSharpArtwork.collectAsStateWithLifecycle()
    val showQueueHistory by AppSettings.showQueueHistory.collectAsStateWithLifecycle()
    val animatedCoverArt by AppSettings.animatedCanvas.collectAsStateWithLifecycle()
    val animatedCoverOverCellular by AppSettings.canvasOverCellular.collectAsStateWithLifecycle()
    val blurUnfocusedLyrics by AppSettings.lyricsBlur.collectAsStateWithLifecycle()
    val hideVolumeBar by AppSettings.hideVolumeBar.collectAsStateWithLifecycle()
    val hideStatusBarInPlayer by AppSettings.hideStatusBarInPlayer.collectAsStateWithLifecycle()
    val hideSongStatus by AppSettings.hideSongStatus.collectAsStateWithLifecycle()
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val disableBlendEffects by AppSettings.disableBlendEffects.collectAsStateWithLifecycle()
    val swipeToPlayNext by AppSettings.swipeToPlayNext.collectAsStateWithLifecycle()
    val stopOnTaskRemoved by AppSettings.stopOnTaskRemoved.collectAsStateWithLifecycle()
    val sleepTimerFadeOut by AppSettings.sleepTimerFadeOut.collectAsStateWithLifecycle()
    val progressiveBlur by AppSettings.progressiveBlur.collectAsStateWithLifecycle()
    val dontRepeatSuggestions by AppSettings.dontRepeatSuggestions.collectAsStateWithLifecycle()

    return PlayerSettingsSnapshot(
        state = PlayerAppearanceState(
            fullScreenCoverArtAvailable = fullBleedArtworkAvailable(LocalConfiguration.current.screenWidthDp.dp),
            fullScreenCoverArt = fullScreenCoverArt,
            fullScreenDetailCover = fullScreenDetailCover,
            lyricsPreviewHidden = lyricsPreviewHidden,
            syncedLyricsEnabled = syncedLyricsEnabled,
            showTotalDuration = showTotalDuration,
            playerTheme = playerTheme,
            adaptiveLyricsFont = adaptiveLyricsFont,
            adaptiveBackgroundStyle = adaptiveBackgroundStyle,
            adaptiveBackgroundMotion = adaptiveBackgroundMotion,
            adaptiveDetailedAudioFormat = adaptiveDetailedAudioFormat,
            adaptiveSharpArtwork = adaptiveSharpArtwork,
            showQueueHistory = showQueueHistory,
            animatedCoverArt = animatedCoverArt,
            animatedCoverOverCellular = animatedCoverOverCellular,
            blurUnfocusedLyrics = blurUnfocusedLyrics,
            hideVolumeBar = hideVolumeBar,
            hideStatusBarInPlayer = hideStatusBarInPlayer,
            hideSongStatus = hideSongStatus,
            reduceAnimation = reduceAnimation,
            reduceDynamicBlur = reduceDynamicBlur,
            disableBlendEffects = disableBlendEffects,
            swipeToPlayNext = swipeToPlayNext,
            stopOnTaskRemoved = stopOnTaskRemoved,
            sleepTimerFadeOut = sleepTimerFadeOut,
            progressiveBlur = progressiveBlur,
            dontRepeatSuggestions = dontRepeatSuggestions,
        ),
        callbacks = PlayerAppearanceCallbacks(
            onFullScreenCoverArtChanged = AppSettings::setFullBleedArtwork,
            onFullScreenDetailCoverChanged = AppSettings::setFullBleedDetailArtwork,
            onHideLyricsPreviewChanged = AppSettings::setHideLyricsPreview,
            onShowTotalDurationChanged = AppSettings::setShowTotalDuration,
            onPlayerThemeSelected = AppSettings::setPlayerTheme,
            onAdaptiveLyricsFontSelected = AppSettings::setAdaptiveLyricsFont,
            onAdaptiveBackgroundStyleSelected = AppSettings::setAdaptiveBackgroundStyle,
            onAdaptiveBackgroundMotionChanged = AppSettings::setAdaptiveBackgroundMotion,
            onAdaptiveDetailedAudioFormatChanged = AppSettings::setAdaptiveDetailedAudioFormat,
            onAdaptiveSharpArtworkChanged = AppSettings::setAdaptiveSharpArtwork,
            onShowQueueHistoryChanged = AppSettings::setShowQueueHistory,
            onAnimatedCoverArtChanged = AppSettings::setAnimatedCanvas,
            onAnimatedCoverOverCellularChanged = AppSettings::setCanvasOverCellular,
            onBlurUnfocusedLyricsChanged = AppSettings::setLyricsBlur,
            onHideVolumeBarChanged = AppSettings::setHideVolumeBar,
            onHideStatusBarInPlayerChanged = AppSettings::setHideStatusBarInPlayer,
            onHideSongStatusChanged = AppSettings::setHideSongStatus,
            onReduceAnimationChanged = AppSettings::setReduceAnimation,
            onReduceDynamicBlurChanged = AppSettings::setReduceDynamicBlur,
            onDisableBlendEffectsChanged = AppSettings::setDisableBlendEffects,
            onSwipeToPlayNextChanged = AppSettings::setSwipeToPlayNext,
            onStopOnTaskRemovedChanged = AppSettings::setStopOnTaskRemoved,
            onSleepTimerFadeOutChanged = AppSettings::setSleepTimerFadeOut,
            onProgressiveBlurChanged = AppSettings::setProgressiveBlur,
            onDontRepeatSuggestionsChanged = AppSettings::setDontRepeatSuggestions,
            onSyncedLyricsChanged = AppSettings::setSyncedLyrics,
        ),
    )
}

@Composable
internal fun TuneAppearanceSettings(
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    reduceTransparency: Boolean,
    onReduceTransparencyChanged: (Boolean) -> Unit,
    showInsights: Boolean = true,
    onShowInsightsChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
) {
    val playerSettings = rememberPlayerAppearanceSettings()
    AppearanceContent(
        themeMode = themeMode,
        onThemeModeSelected = onThemeModeSelected,
        reduceTransparency = reduceTransparency,
        onReduceTransparencyChanged = onReduceTransparencyChanged,
        showInsights = showInsights,
        onShowInsightsChanged = onShowInsightsChanged,
        playerState = playerSettings.state,
        playerCallbacks = playerSettings.callbacks,
        modifier = modifier,
        hazeState = hazeState,
    )
}
