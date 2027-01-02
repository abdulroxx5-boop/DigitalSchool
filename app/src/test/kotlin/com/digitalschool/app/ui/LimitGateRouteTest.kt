package com.digitalschool.app.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The daily-limit gate pauses child-facing routes only. Welcome, profile picking/creation
 * and every parent route must stay reachable — a reached limit never locks grown-ups (or a
 * profile switch) out.
 */
class LimitGateRouteTest {

    @Test
    fun `child routes are gated`() {
        val gated = listOf(
            "home",
            "lessons",
            "subject/{subjectId}",
            "classroom/{subjectId}/{lessonId}",
            "stories",
            "story/{storyId}",
            "games",
            "game/count-tap",
            "draw",
            "gallery",
            "reading",
            "writing",
            "speak",
            "rewards",
        )
        gated.forEach { route -> assertTrue("$route must be gated", isChildRouteGated(route)) }
    }

    @Test
    fun `parent and switch routes are never gated`() {
        val open = listOf(
            "welcome",
            "picker",
            "create",
            "parent",
            "parent-dashboard",
            "parent-settings",
            "momo-3d",
            null,
            "unknown-route",
        )
        open.forEach { route -> assertFalse("$route must stay open", isChildRouteGated(route)) }
    }
}
