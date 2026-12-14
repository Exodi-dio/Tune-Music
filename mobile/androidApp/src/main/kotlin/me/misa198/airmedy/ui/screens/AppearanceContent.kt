package me.misa198.airmedy.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.chrisbanes.haze.HazeState
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.settings.AdaptiveBackgroundStyle
import me.misa198.airmedy.bitchord.settings.AdaptiveLyricsFont
import me.misa198.airmedy.bitchord.settings.PlayerTheme
import me.misa198.airmedy.settings.ThemeMode
import me.misa198.airmedy.ui.components.ActionList
import me.misa198.airmedy.ui.components.ActionListContainerStyle
import me.misa198.airmedy.ui.components.ActionListDivider
import me.misa198.airmedy.ui.components.ActionListDividerStyle
import me.misa198.airmedy.ui.components.ActionListItem
import me.misa198.airmedy.ui.components.Card
import me.misa198.airmedy.ui.components.LabeledCard
import me.misa198.airmedy.ui.components.Selection
import me.misa198.airmedy.ui.components.SelectionOption

internal data class PlayerAppearanceState(
    val fullScreenCoverArtAvailable: Boolean = true,
    val fullScreenCoverArt: Boolean = true,
    val fullScreenDetailCover: Boolean = false,
    val lyricsPreviewHidden: Boolean = false,
    val syncedLyricsEnabled: Boolean = true,
    val showTotalDuration: Boolean = false,
    val playerTheme: PlayerTheme = PlayerTheme.DEFAULT,
    val adaptiveLyricsFont: AdaptiveLyricsFont = AdaptiveLyricsFont.DEFAULT,
    val adaptiveBackgroundStyle: AdaptiveBackgroundStyle = AdaptiveBackgroundStyle.MESH,
    val adaptiveBackgroundMotion: Boolean = true,
    val adaptiveDetailedAudioFormat: Boolean = true,
    val adaptiveSharpArtwork: Boolean = false,
    val showQueueHistory: Boolean = false,
    val animatedCoverArt: Boolean = true,
    val animatedCoverOverCellular: Boolean = false,
    val blurUnfocusedLyrics: Boolean = true,
    val hideVolumeBar: Boolean = false,
    val hideStatusBarInPlayer: Boolean = false,
    val hideSongStatus: Boolean = false,
    val reduceAnimation: Boolean = false,
    val reduceDynamicBlur: Boolean = false,
    val disableBlendEffects: Boolean = false,
    val swipeToPlayNext: Boolean = false,
    val stopOnTaskRemoved: Boolean = true,
    val sleepTimerFadeOut: Boolean = true,
    val progressiveBlur: Boolean = false,
    val dontRepeatSuggestions: Boolean = false,
)

internal data class PlayerAppearanceCallbacks(
    val onFullScreenCoverArtChanged: (Boolean) -> Unit = {},
    val onFullScreenDetailCoverChanged: (Boolean) -> Unit = {},
    val onHideLyricsPreviewChanged: (Boolean) -> Unit = {},
    val onShowTotalDurationChanged: (Boolean) -> Unit = {},
    val onPlayerThemeSelected: (PlayerTheme) -> Unit = {},
    val onAdaptiveLyricsFontSelected: (AdaptiveLyricsFont) -> Unit = {},
    val onAdaptiveBackgroundStyleSelected: (AdaptiveBackgroundStyle) -> Unit = {},
    val onAdaptiveBackgroundMotionChanged: (Boolean) -> Unit = {},
    val onAdaptiveDetailedAudioFormatChanged: (Boolean) -> Unit = {},
    val onAdaptiveSharpArtworkChanged: (Boolean) -> Unit = {},
    val onShowQueueHistoryChanged: (Boolean) -> Unit = {},
    val onAnimatedCoverArtChanged: (Boolean) -> Unit = {},
    val onAnimatedCoverOverCellularChanged: (Boolean) -> Unit = {},
    val onBlurUnfocusedLyricsChanged: (Boolean) -> Unit = {},
    val onHideVolumeBarChanged: (Boolean) -> Unit = {},
    val onHideStatusBarInPlayerChanged: (Boolean) -> Unit = {},
    val onHideSongStatusChanged: (Boolean) -> Unit = {},
    val onReduceAnimationChanged: (Boolean) -> Unit = {},
    val onReduceDynamicBlurChanged: (Boolean) -> Unit = {},
    val onDisableBlendEffectsChanged: (Boolean) -> Unit = {},
    val onSwipeToPlayNextChanged: (Boolean) -> Unit = {},
    val onStopOnTaskRemovedChanged: (Boolean) -> Unit = {},
    val onSleepTimerFadeOutChanged: (Boolean) -> Unit = {},
    val onProgressiveBlurChanged: (Boolean) -> Unit = {},
    val onDontRepeatSuggestionsChanged: (Boolean) -> Unit = {},
    val onSyncedLyricsChanged: (Boolean) -> Unit = {},
    val onSongTransitionSelected: () -> Unit = {},
    val onVolumeNormalizationSelected: () -> Unit = {},
    val onEqualizerSelected: () -> Unit = {},
)

@Composable
internal fun AppearanceContent(
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    reduceTransparency: Boolean,
    onReduceTransparencyChanged: (Boolean) -> Unit,
    showInsights: Boolean = true,
    onShowInsightsChanged: (Boolean) -> Unit = {},
    playerState: PlayerAppearanceState = PlayerAppearanceState(),
    playerCallbacks: PlayerAppearanceCallbacks = PlayerAppearanceCallbacks(),
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SettingsSectionSpacing),
    ) {
        Card {
            Selection(
                labelRes = R.string.appearance_theme_title,
                options = ThemeMode.entries.map { mode ->
                    SelectionOption(value = mode, labelRes = mode.labelRes)
                },
                selectedValue = themeMode,
                onValueSelected = onThemeModeSelected,
                hazeState = hazeState,
            )
            ActionListDivider(style = ActionListDividerStyle.FullWidth)
            ActionList(
                items = buildList {
                    add(
                        switchItem(
                            R.string.bitchord_android_full_screen_detail_cover,
                            playerState.fullScreenDetailCover,
                            playerCallbacks.onFullScreenDetailCoverChanged,
                        ),
                    )
                    add(switchItem(R.string.appearance_reduce_transparency, reduceTransparency, onReduceTransparencyChanged))
                    add(
                        switchItem(
                            R.string.bitchord_android_reduce_dynamic_blur,
                            playerState.reduceDynamicBlur,
                            playerCallbacks.onReduceDynamicBlurChanged,
                        ),
                    )
                    add(
                        switchItem(
                            R.string.bitchord_android_progressive_blur,
                            playerState.progressiveBlur,
                            playerCallbacks.onProgressiveBlurChanged,
                        ),
                    )
                },
                containerStyle = ActionListContainerStyle.Plain,
                dividerStyle = ActionListDividerStyle.FullWidth,
            )
        }
        LabeledCard(label = stringResource(R.string.appearance_navigation_dock)) {
            ActionList(
                items = listOf(
                    switchItem(
                        R.string.appearance_show_insights,
                        showInsights,
                        onShowInsightsChanged,
                    ),
                ),
                containerStyle = ActionListContainerStyle.Plain,
            )
        }
    }
}

internal fun switchItem(
    @StringRes labelRes: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) = ActionListItem(
    labelRes = labelRes,
    trailingContent = {
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    },
    onClick = if (enabled) {
        { onCheckedChange(!checked) }
    } else {
        null
    },
    enabled = enabled,
)

internal val PlayerTheme.labelRes: Int
    @StringRes get() = when (this) {
        PlayerTheme.DEFAULT -> R.string.bitchord_android_player_theme_default
        PlayerTheme.LEGACY -> R.string.bitchord_android_player_theme_legacy
        PlayerTheme.SIMPLE -> R.string.bitchord_android_player_theme_simple
        PlayerTheme.ADAPTIVE -> R.string.bitchord_android_player_theme_adaptive
    }

internal val AdaptiveBackgroundStyle.labelRes: Int
    @StringRes get() = when (this) {
        AdaptiveBackgroundStyle.MESH -> R.string.adaptive_background_mesh
        AdaptiveBackgroundStyle.LINEAR -> R.string.adaptive_background_linear
        AdaptiveBackgroundStyle.SOLID -> R.string.adaptive_background_solid
    }

internal val AdaptiveLyricsFont.labelRes: Int
    @StringRes get() = when (this) {
        AdaptiveLyricsFont.DEFAULT -> R.string.adaptive_lyrics_font_default
        AdaptiveLyricsFont.SERIF -> R.string.adaptive_lyrics_font_serif
        AdaptiveLyricsFont.TYPEWRITER -> R.string.adaptive_lyrics_font_typewriter
        AdaptiveLyricsFont.BLACKLETTER -> R.string.adaptive_lyrics_font_blackletter
        AdaptiveLyricsFont.INSTRUMENT_SERIF -> R.string.adaptive_lyrics_font_instrument_serif
        AdaptiveLyricsFont.PLAYFAIR_DISPLAY -> R.string.adaptive_lyrics_font_playfair_display
        AdaptiveLyricsFont.DM_SERIF_DISPLAY -> R.string.adaptive_lyrics_font_dm_serif_display
        AdaptiveLyricsFont.CORMORANT_GARAMOND -> R.string.adaptive_lyrics_font_cormorant_garamond
        AdaptiveLyricsFont.SPACE_GROTESK -> R.string.adaptive_lyrics_font_space_grotesk
        AdaptiveLyricsFont.COMFORTAA -> R.string.adaptive_lyrics_font_comfortaa
        AdaptiveLyricsFont.CAVEAT -> R.string.adaptive_lyrics_font_caveat
        AdaptiveLyricsFont.DANCING_SCRIPT -> R.string.adaptive_lyrics_font_dancing_script
        AdaptiveLyricsFont.PIXEL -> R.string.adaptive_lyrics_font_pixel
    }
