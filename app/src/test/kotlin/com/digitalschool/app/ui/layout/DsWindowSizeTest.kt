package com.digitalschool.app.ui.layout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The tier table of the landscape shell.
 *
 * The tiers are the contract of Phase P0: they decide the grid, the margins and the deck share
 * of the window. Every boundary of `docs/design/universe/02_LANDSCAPE_SYSTEM.md` §3 is asserted
 * here, because a tier that moves by one dp changes every layout in the app.
 */
class DsWindowSizeTest {

    @Test
    fun xsEndsAt319DpShortSide() {
        assertEquals(DsSizeTier.XS, DsWindowSize(640, 319).tier)
        assertEquals(DsSizeTier.XS, DsWindowSize(640, 320 - 1).tier)
    }

    @Test
    fun sStartsAt320DpShortSide() {
        assertEquals(DsSizeTier.S, DsWindowSize(640, 320).tier)
        assertEquals(DsSizeTier.S, DsWindowSize(915, 412).tier)
    }

    @Test
    fun sEndsAt479DpShortSide() {
        assertEquals(DsSizeTier.S, DsWindowSize(960, 479).tier)
    }

    @Test
    fun mStartsAt480DpShortSide() {
        assertEquals(DsSizeTier.M, DsWindowSize(960, 480).tier)
        assertEquals(DsSizeTier.M, DsWindowSize(960, 540).tier)
    }

    @Test
    fun mEndsAt599DpShortSide() {
        assertEquals(DsSizeTier.M, DsWindowSize(1280, 599).tier)
    }

    @Test
    fun lStartsAt600DpShortSide() {
        assertEquals(DsSizeTier.L, DsWindowSize(1280, 600).tier)
        assertEquals(DsSizeTier.L, DsWindowSize(1366, 768).tier)
    }

    @Test
    fun lEndsAt839DpShortSide() {
        assertEquals(DsSizeTier.L, DsWindowSize(1600, 839).tier)
    }

    @Test
    fun xlStartsAt840DpShortSide() {
        assertEquals(DsSizeTier.XL, DsWindowSize(1600, 840).tier)
        assertEquals(DsSizeTier.XL, DsWindowSize(1920, 1080).tier)
    }

    @Test
    fun tierFollowsTheShortEdgeNotTheWidth() {
        // A tablet in landscape is wide, but its scarce dimension is the height.
        assertEquals(DsSizeTier.L, DsWindowSize(1280, 800).tier)
        assertEquals(800, DsWindowSize(1280, 800).shortSide)
        assertEquals(1280, DsWindowSize(1280, 800).longSide)
    }

    @Test
    fun columnsGrowWithTheTier() {
        // 640 x 300 is the XS reference of the design package: the short side is 300, so the
        // phone sits one step below the 320 dp boundary.
        assertEquals(4, DsWindowSize(640, 300).columns)
        assertEquals(6, DsWindowSize(800, 360).columns)
        assertEquals(8, DsWindowSize(960, 540).columns)
        assertEquals(10, DsWindowSize(1280, 800).columns)
        assertEquals(12, DsWindowSize(1920, 1080).columns)
    }

    @Test
    fun marginsFollowTheGrid() {
        assertEquals(16, DsWindowSize(640, 300).marginDp)
        assertEquals(16, DsWindowSize(800, 360).marginDp)
        assertEquals(24, DsWindowSize(960, 540).marginDp)
        assertEquals(32, DsWindowSize(1280, 800).marginDp)
        assertEquals(32, DsWindowSize(1920, 1080).marginDp)
    }

    @Test
    fun deckAndStageAlwaysFillTheWindow() {
        for (size in listOf(640 to 300, 800 to 360, 960 to 540, 1280 to 800, 1920 to 1080)) {
            val window = DsWindowSize(size.first, size.second)
            assertEquals(1f, window.deckHeightFraction + window.stageHeightFraction, 0.0001f)
            assertTrue(window.deckHeightFraction > 0f)
            assertTrue(window.stageHeightFraction > 0f)
        }
    }

    @Test
    fun portraitAndSquareWindowsAskForTheTurnDeviceState() {
        assertTrue(DsWindowSize(360, 640).showsTurnDevice)
        assertFalse(DsWindowSize(360, 640).isLandscape)
        assertTrue(DsWindowSize(640, 640).showsTurnDevice)
    }

    @Test
    fun landscapeWindowsCompose() {
        assertFalse(DsWindowSize(640, 320).showsTurnDevice)
        assertTrue(DsWindowSize(640, 320).isLandscape)
        assertFalse(DsWindowSize(1920, 1080).showsTurnDevice)
    }

    @Test
    fun ultraWideWindowsNeedTheSafeFramePillars() {
        // 21:9 and wider keep a 16:9 safe band and paint the surplus as pillars.
        assertTrue(DsWindowSize(2520, 1080).needsSafeFramePillars)
        assertFalse(DsWindowSize(1920, 1080).needsSafeFramePillars)
        assertFalse(DsWindowSize(1280, 800).needsSafeFramePillars)
    }

    @Test
    fun factoryMatchesTheConstructor() {
        assertEquals(DsWindowSize(1280, 800), DsWindowSize.of(1280, 800))
    }
}
