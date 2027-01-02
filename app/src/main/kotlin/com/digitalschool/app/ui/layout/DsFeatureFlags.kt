package com.digitalschool.app.ui.layout

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Per-phase switches for the Premium 3D School Universe redesign.
 *
 * Every phase of `docs/design/universe/08_ROADMAP_AND_ACCEPTANCE.md` lands behind one flag so a
 * device or a family that struggles with the new shell can fall back to the previous behaviour
 * without a store update. Flags never change data, narration or curriculum.
 */
object DsFeatureFlags {

    /**
     * Phase P0 — the landscape Stage & Deck shell.
     *
     * `true` routes every screen through [DsLandscapeFrame]: landscape-only composition with a
     * clay deck over a stage band, and an honest "turn your device" card in portrait.
     *
     * `false` is the escape hatch of the phase: the screens fall back to filling the window
     * directly, which is exactly how they behaved before P0.
     */
    var landscapeDeck: Boolean by mutableStateOf(true)
}
