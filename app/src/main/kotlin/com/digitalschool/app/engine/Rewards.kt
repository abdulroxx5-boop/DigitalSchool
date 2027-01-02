package com.digitalschool.app.engine

/** Pure badge rules — thresholds applied to real recorded counts only. */
object Rewards {
    const val FIRST_STEPS = "first-steps"
    const val CURIOUS_LEARNER = "curious-learner"
    const val STEADY_STAR = "steady-star"

    /**
     * Badges earnable from session-local lesson completions. The day-streak badge
     * (Steady Star) intentionally cannot be earned until durable history exists (Stage 2);
     * the UI discloses this instead of faking progress.
     */
    fun earnedBadgeIds(lessonsCompleted: Int): Set<String> = buildSet {
        if (lessonsCompleted >= 1) add(FIRST_STEPS)
        if (lessonsCompleted >= 3) add(CURIOUS_LEARNER)
        // STEADY_STAR requires day-by-day history — never awarded from session data alone.
    }
}
