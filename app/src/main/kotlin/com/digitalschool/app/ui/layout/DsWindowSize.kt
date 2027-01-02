package com.digitalschool.app.ui.layout

/**
 * Landscape window metrics for the Premium 3D School Universe shell.
 *
 * Pure Kotlin (no Compose, no Android) so the tier table is unit-testable on the JVM.
 * Tier is derived from the **short side** because the app is landscape-only: in landscape the
 * scarce dimension is height, so a phone and a tablet are separated by their short edge.
 *
 * The `deckHeightFraction` / `stageHeightFraction` pair is the **mode A** table from
 * `docs/design/universe/02_LANDSCAPE_SYSTEM.md` §3 — the composition the campus reaches when the
 * 3D stage is built. Phase P0 ships a slim stage band instead (see [DsLayoutPolicy.p0StageBandDp]),
 * because P0 adds no 3D art and the existing screens must keep their working area.
 */
enum class DsSizeTier {
    /** Short side < 320 dp — e.g. 640 x 320 phones. */
    XS,

    /** Short side 320–479 dp — e.g. 800 x 360, 915 x 412 phones. */
    S,

    /** Short side 480–599 dp — e.g. 960 x 540, small tablets, unfolded foldables. */
    M,

    /** Short side 600–839 dp — e.g. 1280 x 800, 1366 x 768 tablets. */
    L,

    /** Short side >= 840 dp — e.g. 1600 x 900, 1920 x 1080, TV. */
    XL,
}

/**
 * @param widthDp window width in dp.
 * @param heightDp window height in dp.
 */
data class DsWindowSize(val widthDp: Int, val heightDp: Int) {

    /** Short edge — the dimension that decides the tier in landscape. */
    val shortSide: Int get() = minOf(widthDp, heightDp)

    /** Long edge — the horizontal axis of the landscape composition. */
    val longSide: Int get() = maxOf(widthDp, heightDp)

    /** True when the window is wider than it is tall. The app only composes in landscape. */
    val isLandscape: Boolean get() = widthDp > heightDp

    /** True when the window is too tall to compose: the frame shows the honest "turn your device" card. */
    val showsTurnDevice: Boolean get() = !isLandscape

    val tier: DsSizeTier
        get() = when {
            shortSide < 320 -> DsSizeTier.XS
            shortSide < 480 -> DsSizeTier.S
            shortSide < 600 -> DsSizeTier.M
            shortSide < 840 -> DsSizeTier.L
            else -> DsSizeTier.XL
        }

    /** 12-column grid at XL, scaled down for smaller windows. */
    val columns: Int
        get() = when (tier) {
            DsSizeTier.XS -> 4
            DsSizeTier.S -> 6
            DsSizeTier.M -> 8
            DsSizeTier.L -> 10
            DsSizeTier.XL -> 12
        }

    /** Outer margin in dp for the deck and stage. */
    val marginDp: Int
        get() = when (tier) {
            DsSizeTier.XS -> 16
            DsSizeTier.S -> 16
            DsSizeTier.M -> 24
            DsSizeTier.L -> 32
            DsSizeTier.XL -> 32
        }

    /** Mode A: share of the window height given to the clay deck; the rest is the stage band. */
    val deckHeightFraction: Float
        get() = when (tier) {
            DsSizeTier.XS -> 0.58f
            DsSizeTier.S -> 0.52f
            DsSizeTier.M -> 0.48f
            DsSizeTier.L -> 0.44f
            DsSizeTier.XL -> 0.40f
        }

    /** Mode A: share of the window height given to the 3D/illustration stage band. */
    val stageHeightFraction: Float get() = 1f - deckHeightFraction

    /**
     * True for the extra-wide windows (21:9 and wider) where the stage keeps a 16:9 safe band
     * and the surplus width is painted as illustrated pillars instead of stretching the world.
     */
    val needsSafeFramePillars: Boolean
        get() = heightDp > 0 && (widthDp.toFloat() / heightDp.toFloat()) > 2.0f

    companion object {
        fun of(widthDp: Int, heightDp: Int): DsWindowSize = DsWindowSize(widthDp, heightDp)
    }
}
