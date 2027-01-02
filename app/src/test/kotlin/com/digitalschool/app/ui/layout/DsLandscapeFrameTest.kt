package com.digitalschool.app.ui.layout

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.digitalschool.app.ui.theme.DsTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

private const val DECK_CONTENT = "deck content"

/**
 * The landscape shell, composed for real.
 *
 * The window of the test is the reference frame of the design package (16:9 landscape), so the
 * deck has to carry the screen and the app must never fall back to a squashed portrait layout.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w640dp-h360dp-land")
class DsLandscapeFrameLandscapeTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theDeckCarriesTheScreenContent() {
        compose.setContent {
            DsTheme {
                DsLandscapeFrame {
                    Text(text = DECK_CONTENT)
                }
            }
        }
        compose.onNodeWithText(DECK_CONTENT).assertIsDisplayed()
    }

    @Test
    fun aLandscapeWindowNeverAsksToTurnTheDevice() {
        compose.setContent {
            DsTheme {
                DsLandscapeFrame {
                    Text(text = DECK_CONTENT)
                }
            }
        }
        compose.onNodeWithText("Turn your device").assertDoesNotExist()
    }

    @Test
    fun theWindowMetricsAreAvailableToTheScreen() {
        var tier: DsSizeTier? = null
        compose.setContent {
            DsTheme {
                DsLandscapeFrame {
                    tier = LocalDsWindowSize.current.tier
                    Text(text = DECK_CONTENT)
                }
            }
        }
        compose.waitForIdle()
        // 640 x 360 dp: the short side is 360, so this is the "S" tier of the design package.
        assertEquals(DsSizeTier.S, tier)
    }
}

/**
 * The honest portrait state.
 *
 * The app has no portrait layout: in portrait it asks for the device to be turned instead of
 * showing a squashed screen.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w360dp-h640dp-port")
class DsLandscapeFramePortraitTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun portraitShowsTheTurnDeviceState() {
        compose.setContent {
            DsTheme {
                DsLandscapeFrame {
                    Text(text = DECK_CONTENT)
                }
            }
        }
        compose.onNodeWithText("Turn your device").assertIsDisplayed()
    }

    @Test
    fun portraitHidesTheScreenContent() {
        compose.setContent {
            DsTheme {
                DsLandscapeFrame {
                    Text(text = DECK_CONTENT)
                }
            }
        }
        compose.onNodeWithText(DECK_CONTENT).assertDoesNotExist()
    }
}
