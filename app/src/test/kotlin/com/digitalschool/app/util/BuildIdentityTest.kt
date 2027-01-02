package com.digitalschool.app.util

import com.digitalschool.app.BuildConfig
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Build identity for the QA track (docs/RELEASE.md §1).
 *
 * The test/debug build is the artifact the owner installs on a device, so every build has to
 * be able to say who it is: version, commit, build time and whether it carries the production
 * signing key. If Gradle ever stops stamping these, the values would silently become empty and
 * a device report could no longer be matched to a build — that is what these tests catch.
 */
class BuildIdentityTest {

    @Test
    fun `the debug test build is labelled as a test build`() {
        // Unit tests run against the debug variant, which is the QA artifact.
        assertTrue(
            "debug versionName must carry the -test QA suffix, was ${BuildConfig.VERSION_NAME}",
            BuildConfig.VERSION_NAME.endsWith("-test"),
        )
    }

    @Test
    fun `commit and build time are stamped, never blank`() {
        assertTrue(
            "BUILD_COMMIT must be a short SHA or the honest fallback, was ${BuildConfig.BUILD_COMMIT}",
            Regex("^[0-9a-f]{7,40}$").matches(BuildConfig.BUILD_COMMIT) || BuildConfig.BUILD_COMMIT == "unknown",
        )
        assertTrue(
            "BUILD_TIME must carry the UTC stamp, was ${BuildConfig.BUILD_TIME}",
            Regex("""^\d{4}-\d{2}-\d{2} \d{2}:\d{2} UTC$""").matches(BuildConfig.BUILD_TIME),
        )
    }

    @Test
    fun `a debug build never claims production signing`() {
        // Debug builds are signed with the debug key. Claiming otherwise in parent settings
        // would be a false statement to the guardian reading "Build info".
        assertFalse(BuildConfig.IS_PRODUCTION_SIGNED)
    }

    @Test
    fun `build info strings exist in both locales`() {
        val english = RepoFiles.find("app/src/main/res/values/strings.xml").readText()
        val urdu = RepoFiles.find("app/src/main/res/values-ur/strings.xml").readText()
        listOf(
            "about_build_title",
            "about_build_info",
            "about_build_signed_test",
            "about_build_signed_production",
        ).forEach { key ->
            assertTrue("$key missing from values/strings.xml", english.contains("name=\"$key\""))
            assertTrue("$key missing from values-ur/strings.xml", urdu.contains("name=\"$key\""))
        }
    }
}
