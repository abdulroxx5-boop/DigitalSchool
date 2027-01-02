package com.digitalschool.app.ui

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.digitalschool.app.MainActivity
import com.digitalschool.app.data.AppStore
import com.digitalschool.app.model.ClassLevel
import com.digitalschool.app.model.Lesson
import com.digitalschool.app.model.LessonCatalog
import com.digitalschool.app.model.Step
import com.digitalschool.app.model.Subject
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The QA journey of `docs/RELEASE.md` §4, driven on a real device: first launch -> profile ->
 * courtyard -> lesson -> a correct answer -> the earned badge.
 *
 * **Status, stated plainly: this class has never executed.** CI compiles it on every push
 * (`assembleDebugAndroidTest`) and no emulator has booted on this repository's runners — three
 * attempts timed out, see `docs/VERIFICATION.md` §7.1. Nothing may cite it as evidence until a
 * `connectedDebugAndroidTest` run (a KVM-capable runner, or a local run against a device) produces
 * a report.
 *
 * Why this exists next to the 250+ JVM tests: Robolectric composes one screen at a time, so nothing
 * proved that the real navigation graph, the real curriculum pack and the real persistence agree
 * with each other end to end. This test asserts the promise a parent cares about: a child can
 * actually finish a lesson and see the reward they earned.
 *
 * Notes on how it is written:
 *  - the test clock does not auto-advance. `DsApp` re-checks the daily limit on an endless 15 s
 *    loop (and screens animate on entry), so any "wait until idle" strategy never settles here.
 *    The test pumps frames itself via `settle()` and waits in wall-clock time for real work
 *    (Room, DataStore, MediaPlayer).
 *  - Every assertion is a testTag of the contract that JourneyTagContractTest (JVM side)
 *    guards — never a localized label, so the journey passes identically in English and Urdu.
 *  - The lesson is chosen from the *loaded curriculum*, not hardcoded: only lessons made of
 *    welcome/teach/listen/pick steps are driven, because match steps need pair-by-pair input
 *    (covered by JVM flow tests) and this journey must stay deterministic.
 */
@RunWith(AndroidJUnit4::class)
class JourneyInstrumentedTest {

    @get:Rule
    val compose = createAndroidComposeRule(MainActivity::class.java)

    init {
        // The clock must not auto-advance for this app: the daily-limit ticker in DsApp schedules
        // work forever, so a "wait until idle" strategy never settles and would time out the run.
        // The test pumps frames itself (see settle()) and waits in wall-clock time for real work.
        // This is set at construction time, before the rule launches the activity.
        compose.mainClock.autoAdvance = false
    }

    @Test
    fun childJourney_firstLaunch_toEarnedBadge() {
        assertTrue("the curriculum pack never loaded on this device", waitForCatalog())

        val (subject, lesson) = enterCourtyardAndPickLesson()

        // The correct index comes from the pack itself, so the journey cannot pass by tapping
        // every option: the app must accept the option the pack declares right.
        val pick = lesson.steps.filterIsInstance<Step.Pick>().first()
        driveToSummary(pick.correctIndex)

        // A completed lesson is only a promise kept if the reward screen shows it.
        click("screen-back", "leave the lesson list")
        click("screen-back", "leave the lessons hub")
        click("home-rewards", "open the rewards screen")
        waitForTag("rewards-screen", "the rewards screen")
        waitForTag("badge-earned-first", "the first-steps badge after one completed lesson")
        assertTrue("a completed lesson must not unlock the day-streak badge (no day history)",
            !visible("badge-earned-steady"))
    }

    @Test
    fun rewardsScreen_isReachableAndHonestOnItsOwn() {
        assertTrue("the curriculum pack never loaded on this device", waitForCatalog())
        enterProfile()
        click("home-rewards", "open the rewards screen")
        waitForTag("rewards-screen", "the rewards screen")
        // Steady Star needs day-by-day history: the screen must say so instead of awarding it.
        assertTrue("Steady Star must never be awarded from session data", !visible("badge-earned-steady"))
    }

    // ------------------------------------------------------------------ journey steps

    private fun enterCourtyardAndPickLesson(): Pair<Subject, Lesson> {
        enterProfile()
        click("home-lessons", "open the lessons hub")
        val target = drivableLesson()
        assertTrue("no drivable lesson in the shipped pack (welcome/teach/listen/pick only)", target != null)
        target!!
        click("subject-${target.first.id}", "open the subject ${target.first.id}")
        waitForTag("lesson-${target.second.id}", "the lesson list of ${target.first.id}")
        click("lesson-${target.second.id}", "open the lesson ${target.second.id}")
        waitForTag("lesson-exit", "the lesson screen of ${target.second.id}")
        return target
    }

    /** Welcome -> picker -> profile (created once, reused afterwards) -> courtyard home. */
    private fun enterProfile() {
        waitForAnyTag(listOf("welcome-start", "home-lessons"), "the first screen")
        if (visible("welcome-start")) click("welcome-start", "leave the welcome screen")
        waitForAnyTag(listOf("home-lessons", "picker-add"), "the profile picker")
        if (visible("home-lessons")) return

        val existing = knownChildIds().firstOrNull()
        if (existing != null) {
            // The process restarted with a saved profile: enter it instead of creating a second.
            waitForTag("picker-child-$existing", "the saved profile")
            click("picker-child-$existing", "enter the saved profile")
        } else {
            click("picker-add", "open the profile creator")
            waitForTag("create-name", "the profile name field")
            compose.onNodeWithTag("create-name").performTextInput("Ayaan")
            click("create-save", "save the profile")
        }
        waitForTag("home-lessons", "the courtyard home")
    }

    /**
     * Taps through the lesson until its summary appears, answering the practice step with the
     * option the pack marks correct. Fails loudly on a wrong-answer state: the journey must never
     * reach the summary by skipping the question.
     */
    private fun driveToSummary(correctIndex: Int) {
        var taps = 0
        while (taps < MAX_TAPS) {
            when {
                visible("flow-done") -> {
                    click("flow-done", "finish the summary")
                    waitForTag("screen-back", "back in the lesson list after the summary")
                    return
                }
                visible("answer-$correctIndex") -> click("answer-$correctIndex", "answer the question")
                visible("feedback-correct") -> click("flow-next", "continue past the correct feedback")
                visible("flow-retry") -> throw AssertionError(
                    "the pack's correct option was rejected; the flow is showing 'try again'",
                )
                visible("flow-next") -> click("flow-next", "advance the lesson")
                visible("flow-skip") -> click("flow-skip", "advance a step that offers only skip")
                else -> settle()
            }
            taps++
        }
        throw AssertionError("the lesson did not reach its summary within $MAX_TAPS taps")
    }

    /** Only lessons whose every step this journey can drive by tapping. */
    private fun drivableLesson(): Pair<Subject, Lesson>? =
        LessonCatalog.lessonsFor(ClassLevel.PLAYGROUP).firstOrNull { (_, lesson) ->
            lesson.steps.isNotEmpty() &&
                lesson.steps.any { it is Step.Pick } &&
                lesson.steps.all {
                    it is Step.Welcome || it is Step.Teach || it is Step.Listen || it is Step.Pick
                }
        }

    // ------------------------------------------------------------------ driving helpers

    private fun visible(tag: String): Boolean =
        compose.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()

    private fun waitForCatalog(): Boolean {
        repeat(CATALOG_ATTEMPTS) {
            settle()
            if (LessonCatalog.isLoaded) return true
            sleep()
        }
        return LessonCatalog.isLoaded
    }

    private fun waitForTag(tag: String, step: String) {
        waitForAnyTag(listOf(tag), step)
    }

    private fun waitForAnyTag(tags: List<String>, step: String) {
        repeat(SETTLE_ATTEMPTS) {
            settle()
            if (tags.any { visible(it) }) return
            sleep()
        }
        settle()
        assertTrue(
            "at step '$step' none of ${tags.joinToString()} was on screen",
            tags.any { visible(it) },
        )
    }

    private fun click(tag: String, step: String) {
        waitForTag(tag, step)
        // Lists here are plain scrolled columns, so a card can be composed but below the fold, and
        // a click outside the visible bounds fails. Scrolling first is best effort: a screen with
        // no scrollable ancestor has everything visible anyway.
        runCatching { compose.onNodeWithTag(tag).performScrollTo() }
        settle()
        compose.onNodeWithTag(tag).performClick()
        settle()
    }

    /** Recomposition needs frames; nothing here may rely on "idle" because of looping animations. */
    private fun settle() {
        repeat(FRAMES_PER_SETTLE) { compose.mainClock.advanceTimeByFrame() }
    }

    private fun sleep() {
        try {
            Thread.sleep(WALL_CLOCK_STEP_MS)
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
        }
    }

    /** Reads the app's own profile list on the main thread (Compose state must not be read here). */
    private fun knownChildIds(): List<String> {
        var ids: List<String> = emptyList()
        compose.activityRule.scenario.onActivity { ids = AppStore.children.map { it.id } }
        return ids
    }

    private companion object {
        const val MAX_TAPS = 40
        const val FRAMES_PER_SETTLE = 8
        const val SETTLE_ATTEMPTS = 60
        const val CATALOG_ATTEMPTS = 100
        const val WALL_CLOCK_STEP_MS = 50L
    }
}
