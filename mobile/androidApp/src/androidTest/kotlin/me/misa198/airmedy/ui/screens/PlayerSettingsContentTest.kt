package me.misa198.airmedy.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.settings.AdaptiveBackgroundStyle
import me.misa198.airmedy.bitchord.settings.AdaptiveLyricsFont
import me.misa198.airmedy.bitchord.settings.PlayerTheme
import me.misa198.airmedy.lyrics.LyricsSource
import me.misa198.airmedy.settings.ThemeMode
import me.misa198.airmedy.ui.theme.AirmedyTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PlayerSettingsContentTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun nowPlayingCoverCanBeToggled() {
        var fullScreen = true
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                NowPlayingSettingsContent(
                    playerState = PlayerAppearanceState(fullScreenCoverArt = fullScreen),
                    playerCallbacks = PlayerAppearanceCallbacks(onFullScreenCoverArtChanged = { fullScreen = it }),
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_full_screen_cover_art)).performClick()

        assertEquals(false, fullScreen)
    }

    @Test
    fun adaptiveLyricsFontCanBeSelectedInLyrics() {
        var selected: AdaptiveLyricsFont? = null
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                LyricsCategoryContent(
                    playerState = PlayerAppearanceState(playerTheme = PlayerTheme.ADAPTIVE),
                    playerCallbacks = PlayerAppearanceCallbacks(onAdaptiveLyricsFontSelected = { selected = it }),
                    preferredSource = LyricsSource.AutoFetch,
                    onSourceChanged = {},
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_lyrics_font)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_lyrics_font_pixel)).performClick()

        assertEquals(AdaptiveLyricsFont.PIXEL, selected)
    }

    @Test
    fun adaptiveBackgroundStyleCanBeSelectedInNowPlaying() {
        var selected: AdaptiveBackgroundStyle? = null
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                NowPlayingSettingsContent(
                    playerState = PlayerAppearanceState(playerTheme = PlayerTheme.ADAPTIVE),
                    playerCallbacks = PlayerAppearanceCallbacks(onAdaptiveBackgroundStyleSelected = { selected = it }),
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_background_style)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_background_linear)).performClick()

        assertEquals(AdaptiveBackgroundStyle.LINEAR, selected)
    }

    @Test
    fun adaptiveStyleKeepsPlayerControlsEnabled() {
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                NowPlayingSettingsContent(
                    playerState = PlayerAppearanceState(playerTheme = PlayerTheme.ADAPTIVE),
                    playerCallbacks = PlayerAppearanceCallbacks(),
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_full_screen_cover_art)).assertIsEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_reduce_animation)).assertDoesNotExist()
        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_show_total_duration)).assertIsEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_hide_volume_bar)).assertIsNotEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_background_style)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_detailed_audio_format)).assertIsEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_sharp_artwork)).assertIsEnabled()
    }

    @Test
    fun defaultStyleKeepsReduceAnimationAvailable() {
        var reduced = false
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                NowPlayingSettingsContent(
                    playerState = PlayerAppearanceState(playerTheme = PlayerTheme.DEFAULT),
                    playerCallbacks = PlayerAppearanceCallbacks(onReduceAnimationChanged = { reduced = it }),
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_reduce_animation))
            .assertIsEnabled()
            .performClick()

        assertTrue(reduced)
    }

    @Test
    fun lyricsPresentationCanTogglePreviewSyncAndBlur() {
        var previewHidden = false
        var synced = true
        var blur = true
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                LyricsCategoryContent(
                    playerState = PlayerAppearanceState(
                        lyricsPreviewHidden = previewHidden,
                        syncedLyricsEnabled = synced,
                        blurUnfocusedLyrics = blur,
                    ),
                    playerCallbacks = PlayerAppearanceCallbacks(
                        onHideLyricsPreviewChanged = { previewHidden = it },
                        onSyncedLyricsChanged = { synced = it },
                        onBlurUnfocusedLyricsChanged = { blur = it },
                    ),
                    preferredSource = LyricsSource.AutoFetch,
                    onSourceChanged = {},
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.appearance_hide_lyrics_preview)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_blur_unfocused_lyrics)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_synced_lyrics)).performClick()

        assertTrue(previewHidden)
        assertEquals(false, synced)
        assertEquals(false, blur)
    }

    @Test
    fun queueSettingsToggleHistorySwipeAndRepeat() {
        var history = false
        var swipe = false
        var repeat = false
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                QueueSettingsContent(
                    playerState = PlayerAppearanceState(),
                    playerCallbacks = PlayerAppearanceCallbacks(
                        onShowQueueHistoryChanged = { history = it },
                        onSwipeToPlayNextChanged = { swipe = it },
                        onDontRepeatSuggestionsChanged = { repeat = it },
                    ),
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.adaptive_show_queue_history)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_play_next_on_swipe)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_dont_repeat_songs)).performClick()

        assertTrue(history)
        assertTrue(swipe)
        assertTrue(repeat)
    }

    @Test
    fun audioSettingsKeepLinksAndSleepControls() {
        var stop = true
        var fade = true
        var equalizerOpened = false
        composeTestRule.setContent {
            AirmedyTheme(themeMode = ThemeMode.Dark) {
                AudioSettingsContent(
                    playerState = PlayerAppearanceState(),
                    playerCallbacks = PlayerAppearanceCallbacks(
                        onStopOnTaskRemovedChanged = { stop = it },
                        onSleepTimerFadeOutChanged = { fade = it },
                        onEqualizerSelected = { equalizerOpened = true },
                    ),
                )
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        composeTestRule.onNodeWithText(context.getString(R.string.bitchord_android_stop_music_on_close)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.appearance_sleep_timer_fade_out)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.equalizer_title)).performClick()

        assertEquals(false, stop)
        assertEquals(false, fade)
        assertTrue(equalizerOpened)
    }
}
