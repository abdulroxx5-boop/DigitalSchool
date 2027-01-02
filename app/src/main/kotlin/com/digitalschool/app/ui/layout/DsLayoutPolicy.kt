package com.digitalschool.app.ui.layout

import kotlin.math.roundToInt

/**
 * Pure layout maths for the Phase P0 landscape shell.
 *
 * No Compose and no Android types, so every rule here is unit-testable on the JVM:
 * the tier table, the RTL mirroring rule and the 200 % font-scale contract.
 *
 * Insets are stored **logically** (start/end). [DsInsets.resolved] turns them into absolute
 * values for a given reading direction, so exactly one place decides how Urdu (RTL) mirrors
 * the deck.
 */
data class DsInsets(
    val start: Int,
    val end: Int,
    val top: Int,
    val bottom: Int,
) {
    /** Absolute insets for the given reading direction: in RTL the start/end sides swap. */
    fun resolved(isRtl: Boolean): DsInsets =
        if (isRtl) copy(start = end, end = start) else this
}

/** How the shell composes itself in the current window. */
enum class DsFrameMode {
    /** The window is too tall: show the honest "turn your device" card. */
    TurnDevice,

    /** Landscape: a stage band above a clay deck. */
    Landscape,
}

/** The composition decision for one window size. */
data class DsFrameLayout(
    val mode: DsFrameMode,
    val deckHeightFraction: Float,
) {
    val isTurnDevice: Boolean get() = mode == DsFrameMode.TurnDevice
}

/**
 * The rules that decide how the landscape shell composes itself.
 *
 * Kept free of Compose so the contracts can be asserted in plain JVM unit tests.
 */
object DsLayoutPolicy {

    /** Minimum height of a child-facing primary action (dp). */
    const val MIN_ACTION_HEIGHT_DP = 48

    /** Font scale above which the shell starts adapting (growing insets, shrinking stage). */
    const val FONT_SCALE_THRESHOLD = 1.3f

    /** Extra deck padding added per font-scale step above the threshold (dp). */
    const val FONT_SCALE_PADDING_STEP_DP = 4

    /** Height the stage band loses per font-scale step above the threshold (dp). */
    const val STAGE_SHRINK_STEP_DP = 8

    /** The stage never disappears entirely: the world stays visible behind the deck. */
    const val MIN_STAGE_BAND_DP = 24

    /**
     * Height of the stage band in Phase P0, in dp.
     *
     * The mode A table of `docs/design/universe/02_LANDSCAPE_SYSTEM.md` §3 gives the stage
     * 42–60 % of the height, but that budget belongs to the 3D campus that lands in P2. Phase P0
     * adds no stage art, so it keeps a slim band that shows the sky and the horizon while the
     * deck keeps the working area the existing screens already rely on. P2 replaces this with
     * [DsWindowSize.stageHeightFraction].
     */
    fun p0StageBandDp(tier: DsSizeTier): Int = when (tier) {
        DsSizeTier.XS -> 64
        DsSizeTier.S -> 72
        DsSizeTier.M -> 80
        DsSizeTier.L -> 88
        DsSizeTier.XL -> 96
    }

    /**
     * The stage band for a window at a given text scale.
     *
     * Large text takes space from the world, not from the deck: the band shrinks step by step
     * down to [MIN_STAGE_BAND_DP] so the deck keeps as much body height as possible.
     */
    fun stageBandDp(window: DsWindowSize, fontScale: Float = 1f): Int {
        val base = p0StageBandDp(window.tier)
        if (fontScale <= FONT_SCALE_THRESHOLD) return base
        val steps = fontScaleSteps(fontScale)
        return (base - steps * STAGE_SHRINK_STEP_DP).coerceAtLeast(MIN_STAGE_BAND_DP)
    }

    /** The composition for a window. */
    fun of(window: DsWindowSize): DsFrameLayout =
        if (window.showsTurnDevice) {
            DsFrameLayout(DsFrameMode.TurnDevice, 1f)
        } else {
            DsFrameLayout(DsFrameMode.Landscape, window.deckHeightFraction)
        }

    /**
     * Insets of the deck content area.
     *
     * At the default text scale the insets are empty: every existing screen already pads its own
     * body, and Phase P0 must not change what those screens look like. When the child enlarges the
     * text the shell adds room so nothing is glued to the edge or clipped.
     */
    fun deckInsets(window: DsWindowSize, fontScale: Float = 1f): DsInsets {
        val grow = if (fontScale > FONT_SCALE_THRESHOLD) {
            fontScaleSteps(fontScale) * FONT_SCALE_PADDING_STEP_DP
        } else {
            0
        }
        return DsInsets(start = grow, end = grow, top = grow, bottom = grow)
    }

    /**
     * Height of a primary action: it grows with the text scale so the label is never clipped,
     * and never drops below the 48 dp touch-target minimum.
     */
    fun actionHeightDp(fontScale: Float = 1f): Int {
        val scaled = (MIN_ACTION_HEIGHT_DP * fontScale).toInt()
        return if (scaled > MIN_ACTION_HEIGHT_DP) scaled else MIN_ACTION_HEIGHT_DP
    }

    /** Usable body height of the deck after its insets, at a given text scale. */
    fun deckBodyHeightDp(window: DsWindowSize, fontScale: Float = 1f): Int {
        val insets = deckInsets(window, fontScale)
        val deckHeight = (window.heightDp * window.deckHeightFraction).toInt()
        return deckHeight - insets.top - insets.bottom
    }

    /** Number of whole 10 % font-scale steps above [FONT_SCALE_THRESHOLD]. */
    fun fontScaleSteps(fontScale: Float): Int =
        if (fontScale <= FONT_SCALE_THRESHOLD) {
            0
        } else {
            ((fontScale - FONT_SCALE_THRESHOLD) / 0.1f).roundToInt()
        }
}
