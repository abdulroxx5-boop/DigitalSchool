package com.digitalschool.app.ui.layout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The contracts of the landscape shell: how the window is composed, how Urdu mirrors the deck
 * and what happens when the child enlarges the text.
 */
class DsLayoutPolicyTest {

    @Test
    fun portraitWindowsGetTheTurnDeviceState() {
        val layout = DsLayoutPolicy.of(DsWindowSize(360, 640))
        assertTrue(layout.isTurnDevice)
        assertEquals(DsFrameMode.TurnDevice, layout.mode)
    }

    @Test
    fun landscapeWindowsGetTheStageAndDeck() {
        val layout = DsLayoutPolicy.of(DsWindowSize(1920, 1080))
        assertFalse(layout.isTurnDevice)
        assertEquals(DsFrameMode.Landscape, layout.mode)
        assertEquals(0.40f, layout.deckHeightFraction, 0.0001f)
    }

    @Test
    fun theDefaultTextScaleDoesNotChangeTheScreens() {
        // Phase P0 must not move anything that already works: no extra padding at 100 %.
        val insets = DsLayoutPolicy.deckInsets(DsWindowSize(1280, 800), fontScale = 1f)
        assertEquals(0, insets.start)
        assertEquals(0, insets.end)
        assertEquals(0, insets.top)
        assertEquals(0, insets.bottom)
    }

    @Test
    fun largeTextGrowsTheDeckInsets() {
        val insets = DsLayoutPolicy.deckInsets(DsWindowSize(1280, 800), fontScale = 2f)
        assertEquals(28, insets.start)
        assertEquals(28, insets.end)
        assertEquals(28, insets.top)
        assertEquals(28, insets.bottom)
    }

    @Test
    fun largeTextShrinksTheStageButNeverHidesIt() {
        val window = DsWindowSize(640, 300)
        assertEquals(64, DsLayoutPolicy.stageBandDp(window, fontScale = 1f))
        assertEquals(48, DsLayoutPolicy.stageBandDp(window, fontScale = 1.5f))
        // At 200 % the band would fall to 8 dp: it is clamped so the world stays visible.
        assertEquals(
            DsLayoutPolicy.MIN_STAGE_BAND_DP,
            DsLayoutPolicy.stageBandDp(window, fontScale = 2f),
        )
    }

    @Test
    fun fontScaleStepsAreCountedInWholeTenths() {
        assertEquals(0, DsLayoutPolicy.fontScaleSteps(1f))
        assertEquals(0, DsLayoutPolicy.fontScaleSteps(1.3f))
        assertEquals(2, DsLayoutPolicy.fontScaleSteps(1.5f))
        assertEquals(7, DsLayoutPolicy.fontScaleSteps(2f))
    }

    @Test
    fun primaryActionsKeepTheirTouchTarget() {
        assertEquals(48, DsLayoutPolicy.actionHeightDp(fontScale = 1f))
        assertEquals(48, DsLayoutPolicy.actionHeightDp(fontScale = 0.8f))
        assertEquals(96, DsLayoutPolicy.actionHeightDp(fontScale = 2f))
    }

    @Test
    fun rtlMirrorsTheDeckInsets() {
        val insets = DsInsets(start = 10, end = 30, top = 4, bottom = 6)
        val ltr = insets.resolved(isRtl = false)
        val rtl = insets.resolved(isRtl = true)
        assertEquals(10, ltr.start)
        assertEquals(30, ltr.end)
        assertEquals(30, rtl.start)
        assertEquals(10, rtl.end)
        // The vertical insets never mirror: only the reading direction changes.
        assertEquals(4, rtl.top)
        assertEquals(6, rtl.bottom)
    }

    @Test
    fun theDeckBodyNeverGoesNegative() {
        for (size in listOf(640 to 300, 800 to 360, 960 to 540, 1280 to 800, 1920 to 1080)) {
            val window = DsWindowSize(size.first, size.second)
            assertTrue(DsLayoutPolicy.deckBodyHeightDp(window, fontScale = 2f) > 0)
        }
    }
}
