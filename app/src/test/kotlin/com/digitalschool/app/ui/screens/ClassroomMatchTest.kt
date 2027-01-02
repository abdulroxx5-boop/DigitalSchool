package com.digitalschool.app.ui.screens

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.digitalschool.app.engine.FlowPhase
import com.digitalschool.app.engine.FlowState
import com.digitalschool.app.model.Lesson
import com.digitalschool.app.model.LessonText
import com.digitalschool.app.model.Step
import com.digitalschool.app.ui.theme.DsTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * S2 regression: the MATCH step used to render pairs pre-aligned left↔right, swallow every
 * tap, and let Next advance unconditionally — no matching ever happened. Now: right items are
 * shuffled, a wrong pairing warns, Next stays disabled until every pair is truly matched.
 *
 * (Shipped packs currently contain no match steps — 484 teach + 484 pick — so this composes a
 * synthetic lesson through the public initialState seam the summary preview already uses.)
 *
 * Harness notes: existence (not visibility) assertions — under Robolectric the scrollable
 * deck's viewport metrics are unreliable, and the regression is about gating/behaviour.
 * Taps invoke the node's own OnClick semantics action directly: performClick's gesture path
 * does not dispatch reliably under Robolectric's paused looper in this harness, while the
 * semantics action runs the real handler synchronously.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34], qualifiers = "w1280dp-h800dp-land")
class ClassroomMatchTest {

    @get:Rule
    val compose = createComposeRule()

    private val lesson = Lesson(
        id = "match-test-lesson",
        title = LessonText("Matching fun", "ملانے کا کھیل"),
        steps = listOf(
            Step.Teach("t1", LessonText("Ready?", "تیار؟")),
            Step.Match(
                "m1",
                instruction = LessonText("Match each animal to its sound.", "ہر جانور کو اس کی آواز سے ملائیے۔"),
                pairs = listOf(
                    LessonText("Cat", "بلی") to LessonText("Meow", "میاؤں"),
                    LessonText("Dog", "کتا") to LessonText("Woof", "بھونک"),
                ),
            ),
            Step.Teach("t2", LessonText("Great matching!", "زبردست ملایا!")),
        ),
    )

    private fun showMatchStep() {
        val initial = FlowState(
            lesson = lesson,
            stepIndex = 1,
            phase = FlowPhase.MATCH,
            hintVisible = false,
            attempts = emptyList(),
        )
        compose.setContent {
            DsTheme {
                ClassroomScreen(lesson = lesson, lessonLanguage = "en", onExit = {}, initialState = initial)
            }
        }
        compose.waitForIdle()
    }

    private fun tap(text: String) {
        val node = compose.onNodeWithText(text).fetchSemanticsNode()
        val clicked = node.config[SemanticsActions.OnClick].action?.invoke() ?: false
        assertTrue("no click action for '$text'", clicked)
        compose.waitForIdle()
    }

    private fun awaitText(text: String) {
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun nextIsLockedUntilEveryPairIsMatched() {
        showMatchStep()
        compose.onNodeWithText("Match each animal to its sound.").assertExists()
        compose.onNodeWithText("Next").assertIsNotEnabled()

        // Wrong pairing: Cat -> Woof warns and changes nothing.
        tap("Cat")
        tap("Woof")
        awaitText("Almost there — let’s try once more.")
        compose.onNodeWithText("Next").assertIsNotEnabled()

        // One correct pairing is not enough.
        tap("Cat")
        tap("Meow")
        compose.onNodeWithText("Next").assertIsNotEnabled()

        // Second correct pairing unlocks Next, which advances to the next step.
        tap("Dog")
        tap("Woof")
        compose.onNodeWithText("Next").assertIsEnabled()
        tap("Next")
        awaitText("Great matching!")
    }

    @Test
    fun tappingRightWithoutALeftSelectionDoesNothing() {
        showMatchStep()
        tap("Meow")
        compose.onNodeWithText("Next").assertIsNotEnabled()
        compose.onNodeWithText("Almost there — let’s try once more.").assertDoesNotExist()
    }

    @Test
    fun skipLeavesTheMatchStep() {
        showMatchStep()
        tap("Skip")
        awaitText("Great matching!")
    }
}
