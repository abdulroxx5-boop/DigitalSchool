package com.digitalschool.app.ui

import com.digitalschool.app.util.RepoFiles
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * The instrumented journey (androidTest, CI's `instrumented-journey` job) runs on an emulator, so
 * it is slow and is not every PR's merge gate. This test is the cheap half of the same promise:
 * it keeps the tag contract that the journey depends on honest on the JVM.
 *
 * Two failure modes it exists to catch:
 *  1. A screen renames or drops a testTag -> the journey would fail on an emulator 30 minutes
 *     later, after the merge. Here it fails in seconds instead.
 *  2. The instrumented sources disappear or lose their wiring -> the emulator job would run zero
 *     tests and report success. A green "journey passed" with no journey is worse than red.
 */
class JourneyTagContractTest {

    /**
     * Every tag the journey taps, with the file that must apply it. A name ending in `-` is a
     * prefix: the app appends an id or an index (`subject-${subject.id}`, `answer-$index`).
     */
    private val contract: Map<String, String> = linkedMapOf(
        "welcome-start" to "WelcomeScreen.kt",
        "picker-add" to "ChildPickerScreen.kt",
        "picker-child-" to "ChildPickerScreen.kt",
        "create-name" to "ChildCreateScreen.kt",
        "create-save" to "ChildCreateScreen.kt",
        "home-lessons" to "ChildHomeScreen.kt",
        "home-rewards" to "ChildHomeScreen.kt",
        "subject-" to "LessonsScreens.kt",
        "lesson-" to "LessonsScreens.kt",
        "screen-back" to "LessonsScreens.kt",
        "lesson-exit" to "ClassroomScreen.kt",
        "answer-" to "ClassroomScreen.kt",
        "flow-next" to "ClassroomScreen.kt",
        "flow-skip" to "ClassroomScreen.kt",
        "flow-retry" to "ClassroomScreen.kt",
        "flow-done" to "ClassroomScreen.kt",
        "feedback-correct" to "ClassroomScreen.kt",
        "lesson-summary" to "ClassroomScreen.kt",
        "rewards-screen" to "RewardsScreen.kt",
        "badge-earned-" to "RewardsScreen.kt",
        "badge-locked-" to "RewardsScreen.kt",
    )

    private val screensDir = "app/src/main/kotlin/com/digitalschool/app/ui/screens"
    private val journeyFile = "app/src/androidTest/kotlin/com/digitalschool/app/ui/JourneyInstrumentedTest.kt"

    @Test
    fun `every journey tag is still applied by the screen that owns it`() {
        contract.forEach { (tag, fileName) ->
            val source = File(RepoFiles.root(), "$screensDir/$fileName").readText()
            // Two shapes are legitimate: the tag is applied inline (testTag("flow-next")) or it is
            // composed first, as the reward badge does for its earned/locked state. Either way the
            // literal has to survive in the screen that owns it.
            val appliedInline = source.contains("testTag(\"$tag")
            val composedLiteral = source.contains("\"$tag") && source.contains("testTag(")
            assertTrue(
                "the tag \"$tag\" is gone from $fileName — the instrumented journey taps it " +
                    "(see JourneyTagContractTest.contract)",
                appliedInline || composedLiteral,
            )
        }
    }

    @Test
    fun `the journey taps only tags of the contract`() {
        val journey = File(RepoFiles.root(), journeyFile).readText()
        val call = Regex(
            """\b(?:click|visible|waitForTag|waitForAnyTag|listOf|onNodeWithTag|onAllNodesWithTag|hasTestTag)\("([a-z0-9_-]+)""",
        )
        val tapped = call.findAll(journey).map { it.groupValues[1] }.toSet()
        assertTrue("the journey taps no tags at all — did its assertions get removed?", tapped.isNotEmpty())

        val unknown = tapped.filter { tag ->
            contract.keys.none { it == tag || (it.endsWith("-") && tag.startsWith(it)) }
        }
        assertTrue(
            "the journey taps tags that no screen documents: $unknown. Add them to the contract " +
                "map (and to the screen) instead of relying on an undeclared tag.",
            unknown.isEmpty(),
        )
    }

    @Test
    fun `instrumented sources stay wired into the build`() {
        val gradle = File(RepoFiles.root(), "app/build.gradle.kts").readText()
        assertTrue(
            "defaultConfig lost testInstrumentationRunner — connectedDebugAndroidTest would not run",
            gradle.contains("testInstrumentationRunner"),
        )
        assertTrue(
            "the androidTest dependencies were removed from app/build.gradle.kts",
            gradle.contains("androidTestImplementation"),
        )
        val journey = File(RepoFiles.root(), journeyFile)
        assertTrue("$journeyFile must exist: the emulator job would otherwise pass with zero tests", journey.exists())
        assertTrue(
            "the journey no longer contains an @Test method",
            journey.readText().contains("@Test"),
        )
    }
}
