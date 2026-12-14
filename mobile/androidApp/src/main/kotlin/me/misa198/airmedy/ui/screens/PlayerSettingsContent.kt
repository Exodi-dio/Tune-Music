package me.misa198.airmedy.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.chrisbanes.haze.HazeState
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.settings.AdaptiveBackgroundStyle
import me.misa198.airmedy.bitchord.settings.AdaptiveLyricsFont
import me.misa198.airmedy.bitchord.settings.PlayerTheme
import me.misa198.airmedy.lyrics.LyricsPluginSettingsAction
import me.misa198.airmedy.lyrics.LyricsPluginSettingsState
import me.misa198.airmedy.lyrics.LyricsSource
import me.misa198.airmedy.ui.components.ActionList
import me.misa198.airmedy.ui.components.ActionListContainerStyle
import me.misa198.airmedy.ui.components.ActionListDivider
import me.misa198.airmedy.ui.components.ActionListDividerStyle
import me.misa198.airmedy.ui.components.ActionListItem
import me.misa198.airmedy.ui.components.Card
import me.misa198.airmedy.ui.components.LabeledCard
import me.misa198.airmedy.ui.components.Selection
import me.misa198.airmedy.ui.components.SelectionOption

@Composable
internal fun NowPlayingSettingsContent(
    playerState: PlayerAppearanceState,
    playerCallbacks: PlayerAppearanceCallbacks,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
) {
    val adaptivePlayer = playerState.playerTheme == PlayerTheme.ADAPTIVE
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(SettingsSectionSpacing)) {
        LabeledCard(label = stringResource(R.string.full_screen_player)) {
            Selection(
                labelRes = R.string.appearance_player_background,
                options = PlayerTheme.entries.map { theme ->
                    SelectionOption(value = theme, labelRes = theme.labelRes)
                },
                selectedValue = playerState.playerTheme,
                onValueSelected = playerCallbacks.onPlayerThemeSelected,
                hazeState = hazeState,
            )
            if (adaptivePlayer) {
                ActionListDivider(style = ActionListDividerStyle.FullWidth)
                Selection(
                    labelRes = R.string.adaptive_background_style,
                    options = AdaptiveBackgroundStyle.entries.map { style ->
                        SelectionOption(value = style, labelRes = style.labelRes)
                    },
                    selectedValue = playerState.adaptiveBackgroundStyle,
                    onValueSelected = playerCallbacks.onAdaptiveBackgroundStyleSelected,
                    hazeState = hazeState,
                )
                ActionListDivider(style = ActionListDividerStyle.FullWidth)
                ActionList(
                    items = buildList {
                        add(
                            switchItem(
                                R.string.adaptive_detailed_audio_format,
                                playerState.adaptiveDetailedAudioFormat,
                                playerCallbacks.onAdaptiveDetailedAudioFormatChanged,
                            ),
                        )
                        add(
                            switchItem(
                                R.string.adaptive_sharp_artwork,
                                playerState.adaptiveSharpArtwork,
                                playerCallbacks.onAdaptiveSharpArtworkChanged,
                            ),
                        )
                        if (playerState.adaptiveBackgroundStyle == AdaptiveBackgroundStyle.MESH) {
                            add(
                                switchItem(
                                    R.string.adaptive_background_motion,
                                    playerState.adaptiveBackgroundMotion,
                                    playerCallbacks.onAdaptiveBackgroundMotionChanged,
                                ),
                            )
                        }
                    },
                    containerStyle = ActionListContainerStyle.Plain,
                    dividerStyle = ActionListDividerStyle.FullWidth,
                )
            }
        }
        Card {
            ActionList(
                items = buildList {
                    if (playerState.fullScreenCoverArtAvailable) {
                        add(
                            switchItem(
                                R.string.bitchord_android_full_screen_cover_art,
                                playerState.fullScreenCoverArt,
                                playerCallbacks.onFullScreenCoverArtChanged,
                            ),
                        )
                    }
                    if (!adaptivePlayer) {
                        add(
                            switchItem(
                                R.string.bitchord_android_reduce_animation,
                                playerState.reduceAnimation,
                                playerCallbacks.onReduceAnimationChanged,
                            ),
                        )
                    }
                    add(
                        switchItem(
                            R.string.bitchord_android_disable_blend_effects,
                            playerState.disableBlendEffects,
                            playerCallbacks.onDisableBlendEffectsChanged,
                            enabled = !adaptivePlayer,
                        ),
                    )
                },
                containerStyle = ActionListContainerStyle.Plain,
                dividerStyle = ActionListDividerStyle.FullWidth,
            )
        }
        LabeledCard(label = stringResource(R.string.settings_now_playing_controls)) {
            ActionList(
                items = buildList {
                    add(
                        switchItem(
                            R.string.bitchord_android_show_total_duration,
                            playerState.showTotalDuration,
                            playerCallbacks.onShowTotalDurationChanged,
                        ),
                    )
                    add(
                        switchItem(
                            R.string.bitchord_android_animated_cover_art,
                            playerState.animatedCoverArt,
                            playerCallbacks.onAnimatedCoverArtChanged,
                        ),
                    )
                    if (playerState.animatedCoverArt) {
                        add(
                            switchItem(
                                R.string.bitchord_android_animated_cover_cellular,
                                playerState.animatedCoverOverCellular,
                                playerCallbacks.onAnimatedCoverOverCellularChanged,
                            ),
                        )
                    }
                    add(
                        switchItem(
                            R.string.bitchord_android_hide_volume_bar,
                            playerState.hideVolumeBar,
                            playerCallbacks.onHideVolumeBarChanged,
                            enabled = !adaptivePlayer,
                        ),
                    )
                    add(
                        switchItem(
                            R.string.bitchord_android_hide_status_bar_in_player,
                            playerState.hideStatusBarInPlayer,
                            playerCallbacks.onHideStatusBarInPlayerChanged,
                            enabled = !adaptivePlayer,
                        ),
                    )
                    add(
                        switchItem(
                            R.string.appearance_hide_song_status,
                            playerState.hideSongStatus,
                            playerCallbacks.onHideSongStatusChanged,
                            enabled = !adaptivePlayer,
                        ),
                    )
                },
                containerStyle = ActionListContainerStyle.Plain,
                dividerStyle = ActionListDividerStyle.FullWidth,
            )
        }
    }
}

@Composable
internal fun LyricsCategoryContent(
    playerState: PlayerAppearanceState,
    playerCallbacks: PlayerAppearanceCallbacks,
    preferredSource: LyricsSource,
    onSourceChanged: (LyricsSource) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
    plugins: LyricsPluginSettingsState = LyricsPluginSettingsState(),
    onPluginAction: (LyricsPluginSettingsAction) -> Unit = {},
    onInstallPlugin: () -> Unit = {},
) {
    val adaptivePlayer = playerState.playerTheme == PlayerTheme.ADAPTIVE
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(SettingsSectionSpacing)) {
        LabeledCard(label = stringResource(R.string.settings_lyrics_presentation)) {
            ActionList(
                items = buildList {
                    add(
                        switchItem(
                            R.string.appearance_hide_lyrics_preview,
                            playerState.lyricsPreviewHidden,
                            playerCallbacks.onHideLyricsPreviewChanged,
                            enabled = !adaptivePlayer,
                        ),
                    )
                    add(
                        switchItem(
                            R.string.bitchord_android_synced_lyrics,
                            playerState.syncedLyricsEnabled,
                            playerCallbacks.onSyncedLyricsChanged,
                        ),
                    )
                    if (playerState.syncedLyricsEnabled) {
                        add(
                            switchItem(
                                R.string.bitchord_android_blur_unfocused_lyrics,
                                playerState.blurUnfocusedLyrics,
                                playerCallbacks.onBlurUnfocusedLyricsChanged,
                            ),
                        )
                    }
                },
                containerStyle = ActionListContainerStyle.Plain,
                dividerStyle = ActionListDividerStyle.FullWidth,
            )
            if (adaptivePlayer) {
                ActionListDivider(style = ActionListDividerStyle.FullWidth)
                Selection(
                    labelRes = R.string.adaptive_lyrics_font,
                    options = AdaptiveLyricsFont.entries.map { font ->
                        SelectionOption(value = font, labelRes = font.labelRes)
                    },
                    selectedValue = playerState.adaptiveLyricsFont,
                    onValueSelected = playerCallbacks.onAdaptiveLyricsFontSelected,
                    hazeState = hazeState,
                )
            }
        }
        LyricsContent(
            preferredSource = preferredSource,
            onSourceChanged = onSourceChanged,
            plugins = plugins,
            onPluginAction = onPluginAction,
            onInstallPlugin = onInstallPlugin,
        )
    }
}

@Composable
internal fun QueueSettingsContent(
    playerState: PlayerAppearanceState,
    playerCallbacks: PlayerAppearanceCallbacks,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(SettingsSectionSpacing)) {
        Card {
            ActionList(
                items = listOf(
                    switchItem(
                        R.string.adaptive_show_queue_history,
                        playerState.showQueueHistory,
                        playerCallbacks.onShowQueueHistoryChanged,
                    ),
                    switchItem(
                        R.string.bitchord_android_play_next_on_swipe,
                        playerState.swipeToPlayNext,
                        playerCallbacks.onSwipeToPlayNextChanged,
                    ),
                    switchItem(
                        R.string.bitchord_android_dont_repeat_songs,
                        playerState.dontRepeatSuggestions,
                        playerCallbacks.onDontRepeatSuggestionsChanged,
                    ),
                ),
                containerStyle = ActionListContainerStyle.Plain,
                dividerStyle = ActionListDividerStyle.FullWidth,
            )
        }
    }
}

@Composable
internal fun AudioSettingsContent(
    playerState: PlayerAppearanceState,
    playerCallbacks: PlayerAppearanceCallbacks,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(SettingsSectionSpacing)) {
        Card {
            ActionList(
                items = listOf(
                    ActionListItem(
                        labelRes = R.string.song_transition_title,
                        onClick = playerCallbacks.onSongTransitionSelected,
                    ),
                    ActionListItem(
                        labelRes = R.string.playback_volume_normalization,
                        onClick = playerCallbacks.onVolumeNormalizationSelected,
                    ),
                    ActionListItem(
                        labelRes = R.string.equalizer_title,
                        onClick = playerCallbacks.onEqualizerSelected,
                    ),
                    switchItem(
                        R.string.bitchord_android_stop_music_on_close,
                        playerState.stopOnTaskRemoved,
                        playerCallbacks.onStopOnTaskRemovedChanged,
                    ),
                    switchItem(
                        R.string.appearance_sleep_timer_fade_out,
                        playerState.sleepTimerFadeOut,
                        playerCallbacks.onSleepTimerFadeOutChanged,
                    ),
                ),
                containerStyle = ActionListContainerStyle.Plain,
                dividerStyle = ActionListDividerStyle.FullWidth,
            )
        }
    }
}
