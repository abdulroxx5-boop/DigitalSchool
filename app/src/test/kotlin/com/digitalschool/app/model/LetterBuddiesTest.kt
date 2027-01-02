package com.digitalschool.app.model

import com.digitalschool.app.util.RepoFiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Letter-buddy cast rules (`docs/design/universe/05_CHARACTER_SYSTEM.md` §1/§7, ledger R2).
 *
 * The buddies are *instruments, not residents*: Abc belongs to the English chamber, Alif/Bey/Jeem
 * to the Qaida hall, and no buddy may appear anywhere else. These tests pin the placement, the
 * plate lookup, the locked palette, the bilingual strings, and a source-level guard that no
 * screen outside the approved ones ever draws a buddy.
 */
class LetterBuddiesTest {

    /** The 15 shipped pack subjects (the same list S2 pinned in SubjectMappingTest). */
    private val shippedSubjects = listOf(
        "subject-english-p1", "subject-urdu-p2", "subject-maths-p3", "subject-science-p4",
        "subject-gk-p5", "subject-islamiyat-p6", "subject-qada-p7", "subject-art-p8",
        "subject-computer-p9", "subject-evs-p10", "subject-life-p11", "subject-social-p12",
        "subject-rhymes-p13", "subject-health-p14", "subject-communication-p15",
    )

    private val qaida = "subject-qada-p7"

    @Test
    fun `world token is read from the pack subject id`() {
        assertEquals("english", LetterBuddies.worldToken("subject-english-p1"))
        assertEquals("qada", LetterBuddies.worldToken(qaida))
        assertEquals("communication", LetterBuddies.worldToken("subject-communication-p15"))
        assertEquals("english", LetterBuddies.worldToken("english"))
    }

    @Test
    fun `only the english chamber and the qaida hall have buddies`() {
        val withBuddies = shippedSubjects.filter { LetterBuddies.hasBuddy(it) }
        assertEquals(listOf("subject-english-p1", qaida), withBuddies)
        assertEquals(listOf(LetterBuddy.ABC), LetterBuddies.buddiesForSubject("subject-english-p1"))
        assertEquals(
            listOf(LetterBuddy.ALIF, LetterBuddy.BEY, LetterBuddy.JEEM),
            LetterBuddies.buddiesForSubject(qaida),
        )
        // the historic id spelling is accepted too
        assertEquals(LetterBuddies.buddiesForSubject(qaida), LetterBuddies.buddiesForSubject("subject-qaida-p7"))
        shippedSubjects.filterNot { it in withBuddies }.forEach {
            assertTrue("$it must show no buddy", LetterBuddies.buddiesForSubject(it).isEmpty())
        }
        // Urdu is its own world: the Qaida buddies do not leak into it.
        assertTrue(LetterBuddies.buddiesForSubject("subject-urdu-p2").isEmpty())
    }

    @Test
    fun `an unknown subject gets no invented buddy`() {
        assertFalse(LetterBuddies.hasBuddy("subject-aliens-p99"))
        assertNull(LetterBuddies.buddyForLesson("subject-aliens-p99", "lesson-1"))
        assertEquals(emptyList<LetterBuddy>(), LetterBuddies.buddiesForSubject(""))
    }

    @Test
    fun `english lessons always stand at the abc plate`() {
        listOf("core-en-ur-v1-lesson-1-1", "core-en-ur-v1-lesson-2-4", "core-en-ur-v1-review-3").forEach { lesson ->
            assertEquals(
                "english lesson $lesson",
                LetterBuddy.ABC,
                LetterBuddies.buddyForLesson("subject-english-p1", lesson, "Letters A to Z"),
            )
        }
        // even when a maths caption names a Qaida letter, English keeps its own buddy
        assertEquals(LetterBuddy.ABC, LetterBuddies.buddyForLesson("subject-english-p1", "l-1", "Alif with fatha"))
    }

    @Test
    fun `a qaida plate follows the letter the lesson names`() {
        assertEquals(LetterBuddy.ALIF, LetterBuddies.plateForTitle("Alif with fatha"))
        assertEquals(LetterBuddy.BEY, LetterBuddies.plateForTitle("Ba with fatha"))
        assertEquals(LetterBuddy.JEEM, LetterBuddies.plateForTitle("Jeem with fatha"))
        assertEquals(LetterBuddy.ALIF, LetterBuddies.buddyForLesson(qaida, "core-en-ur-v7-lesson-1-1", "Alif with fatha"))
        assertEquals(LetterBuddy.BEY, LetterBuddies.buddyForLesson(qaida, "core-en-ur-v7-lesson-1-2", "Ba with fatha"))
        assertEquals(LetterBuddy.JEEM, LetterBuddies.buddyForLesson(qaida, "core-en-ur-v7-lesson-2-4", "Jeem with damma"))
    }

    @Test
    fun `word boundaries keep a plate from being claimed by accident`() {
        // "abba" (father) is a real Urdu caption word and is NOT the Ba plate.
        assertNull(LetterBuddies.plateForTitle("Abba means father"))
        assertNull(LetterBuddies.plateForTitle("Habba works in the garden"))
        assertNull(LetterBuddies.plateForTitle("Ta with kasra"))
        assertNull(LetterBuddies.plateForTitle(""))
    }

    @Test
    fun `a qaida lesson with no named letter is shared out deterministically`() {
        listOf("core-en-ur-v7-lesson-1-3", "core-en-ur-v7-lesson-2-3", "core-en-ur-v7-review-7").forEach { lesson ->
            val first = LetterBuddies.buddyForLesson(qaida, lesson, "Ta with kasra")
            val second = LetterBuddies.buddyForLesson(qaida, lesson, "Ta with kasra")
            assertTrue("$lesson must land on a Qaida buddy", first in LetterBuddies.qaidaBuddies)
            assertEquals("$lesson must always get the same buddy", first, second)
        }
        // The three buddies take turns across the hall's lessons; none is invented.
        val turns = (1..12).map { LetterBuddies.buddyForLesson(qaida, "core-en-ur-v7-lesson-1-$it", "letter")!!.id }.toSet()
        assertTrue("expected the buddies to take turns, got $turns", turns.size > 1)
    }

    @Test
    fun `the locked palette stays locked and distinct`() {
        assertEquals(4, LetterBuddy.entries.map { it.bodyTopArgb }.toSet().size)
        assertEquals(4, LetterBuddy.entries.map { it.bodyBottomArgb }.toSet().size)
        // Abc blue, Alif yellow, Bey coral, Jeem mint — the approved art order.
        assertEquals(0xFF5A9BEE.toInt(), LetterBuddy.ABC.bodyTopArgb)
        assertEquals(0xFFFFC93C.toInt(), LetterBuddy.ALIF.bodyTopArgb)
        assertEquals(0xFFF2766A.toInt(), LetterBuddy.BEY.bodyTopArgb)
        assertEquals(0xFF57DAA8.toInt(), LetterBuddy.JEEM.bodyTopArgb)
        LetterBuddy.entries.forEach { buddy ->
            assertNotEquals("${buddy.id} needs a two-tone clay body", buddy.bodyTopArgb, buddy.bodyBottomArgb)
        }
    }

    @Test
    fun `each buddy has its own glyph name and role string`() {
        assertEquals(listOf("abc", "alif", "bey", "jeem"), LetterBuddy.entries.map { it.id })
        assertEquals("A", LetterBuddy.ABC.glyph)
        assertEquals("\u0627", LetterBuddy.ALIF.glyph)
        assertEquals("\u0628", LetterBuddy.BEY.glyph)
        assertEquals("\u062c", LetterBuddy.JEEM.glyph)
        assertEquals(4, LetterBuddy.entries.map { it.nameRes }.toSet().size)
        assertEquals(4, LetterBuddy.entries.map { it.roleRes }.toSet().size)
    }

    @Test
    fun `a buddy has exactly the five approved poses and no talking one`() {
        assertEquals(
            listOf("IDLE", "WAVE", "POINT", "CHEER", "THINK"),
            BuddyPose.entries.map { it.name },
        )
        // §7: buddies never speak, so there is no talk pose and no lip-sync claim anywhere.
        assertTrue(BuddyPose.entries.none { it.name.contains("TALK") })
    }

    @Test
    fun `buddy strings exist in both locales`() {
        val english = RepoFiles.find("app/src/main/res/values/strings.xml").readText()
        val urdu = RepoFiles.find("app/src/main/res/values-ur/strings.xml").readText()
        val keys = listOf("buddy_cd", "buddy_plates_note", "buddy_role_abc", "buddy_role_alif", "buddy_role_bey", "buddy_role_jeem") +
            LetterBuddy.entries.map { "char_name_${it.id}" }
        keys.forEach { key ->
            assertTrue("$key missing from values/strings.xml", english.contains("name=\"$key\""))
            assertTrue("$key missing from values-ur/strings.xml", urdu.contains("name=\"$key\""))
        }
    }

    /**
     * "Instruments, not residents" is a code rule too: a buddy may only be drawn inside the two
     * worlds it belongs to. If a future screen wants one, this guard forces that decision to be
     * made deliberately instead of happening by accident.
     */
    @Test
    fun `buddies are only drawn by the approved screens`() {
        val allowed = setOf(
            "app/src/main/kotlin/com/digitalschool/app/ui/components/LetterBuddyFigure.kt",
            "app/src/main/kotlin/com/digitalschool/app/ui/screens/LessonsScreens.kt",
            "app/src/main/kotlin/com/digitalschool/app/ui/screens/ClassroomScreen.kt",
        )
        val users = RepoFiles.list("app/src/main/kotlin", ".kt")
            .filter { file ->
                val body = file.readText()
                body.contains("LetterBuddyFigure(") || body.contains("LetterBuddyPlates(")
            }
            .map { RepoFiles.relativeOf(it) }
            .toSet()
        assertEquals(allowed, users)
    }

    /** No other screen — home, stories, games, studios, rewards, parent — may borrow a buddy. */
    @Test
    fun `no other screen borrows a buddy`() {
        val screensWithBuddies = RepoFiles.list("app/src/main/kotlin/com/digitalschool/app/ui/screens", ".kt")
            .filter { file ->
                val body = file.readText()
                body.contains("LetterBuddyFigure(") || body.contains("LetterBuddyPlates(")
            }
            .map { it.name }
            .sorted()
        assertEquals(listOf("ClassroomScreen.kt", "LessonsScreens.kt"), screensWithBuddies)
    }
}
