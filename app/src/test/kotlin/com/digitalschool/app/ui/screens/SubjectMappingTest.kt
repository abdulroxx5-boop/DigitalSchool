package com.digitalschool.app.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Science
import com.digitalschool.app.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * S2 regression: packs ship subject ids like `subject-english-p1` … `subject-communication-p15`,
 * but the hub matched bare tokens (`english`, `urdu`, `maths`) and sent everything else to
 * Science. Every one of the 15 shipped pack subjects must now resolve to its own name —
 * and only real Science resolves to Science.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SubjectMappingTest {

    private val packSubjects = listOf(
        "subject-english-p1" to R.string.subject_english,
        "subject-urdu-p2" to R.string.subject_urdu,
        "subject-maths-p3" to R.string.subject_maths,
        "subject-science-p4" to R.string.subject_science,
        "subject-gk-p5" to R.string.subject_gk,
        "subject-islamiyat-p6" to R.string.subject_islamiyat,
        "subject-qada-p7" to R.string.subject_qaida,
        "subject-art-p8" to R.string.subject_art,
        "subject-computer-p9" to R.string.subject_computer,
        "subject-evs-p10" to R.string.subject_evs,
        "subject-life-p11" to R.string.subject_life,
        "subject-social-p12" to R.string.subject_social,
        "subject-rhymes-p13" to R.string.subject_rhymes,
        "subject-health-p14" to R.string.subject_health,
        "subject-communication-p15" to R.string.subject_communication,
    )

    @Test
    fun `every shipped pack subject resolves to its own name`() {
        assertEquals(15, packSubjects.size)
        packSubjects.forEach { (id, expected) ->
            assertEquals("pack subject $id", expected, subjectNameRes(id))
        }
    }

    @Test
    fun `no two pack subjects share a name and only science is science`() {
        val resolved = packSubjects.map { subjectNameRes(it.first) }
        assertEquals(resolved.distinct().size, resolved.size)
        assertEquals(
            listOf("subject-science-p4"),
            packSubjects.filter { subjectNameRes(it.first) == R.string.subject_science }.map { it.first },
        )
    }

    @Test
    fun `legacy bare ids still resolve`() {
        assertEquals(R.string.subject_english, subjectNameRes("english"))
        assertEquals(R.string.subject_urdu, subjectNameRes("urdu"))
        assertEquals(R.string.subject_maths, subjectNameRes("maths"))
        assertEquals(R.string.subject_science, subjectNameRes("science"))
    }

    @Test
    fun `icons follow the same normalization`() {
        // Only Science gets the Science icon; every other pack subject gets its own.
        packSubjects.filter { it.first != "subject-science-p4" }.forEach { (id, _) ->
            assertTrue("$id must not use the Science icon", subjectIcon(id) != Icons.Filled.Science)
        }
        assertEquals(Icons.Filled.Science, subjectIcon("subject-science-p4"))
    }
}
