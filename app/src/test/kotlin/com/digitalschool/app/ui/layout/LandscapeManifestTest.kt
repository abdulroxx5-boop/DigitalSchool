package com.digitalschool.app.ui.layout

import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.digitalschool.app.util.RepoFiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The landscape contract of the platform layer.
 *
 * `docs/design/universe/02_LANDSCAPE_SYSTEM.md` §1 and §11 require that the app *cannot* be
 * used in portrait: the manifest locks the orientation, the activity keeps its state across a
 * rotation, and no portrait layout exists in the sources.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class LandscapeManifestTest {

    private val manifest: String by lazy {
        RepoFiles.find("app/src/main/AndroidManifest.xml").readText()
    }

    @Test
    fun theMergedManifestLocksTheActivityToSensorLandscape() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val packageInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_ACTIVITIES,
        )
        val activity = packageInfo.activities?.firstOrNull { it.name.endsWith("MainActivity") }
        assertTrue("MainActivity is missing from the manifest", activity != null)
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
            activity!!.screenOrientation,
        )
    }

    @Test
    fun theActivityKeepsItsStateAcrossAFoldOrRotation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val packageInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_ACTIVITIES,
        )
        val activity = packageInfo.activities?.firstOrNull { it.name.endsWith("MainActivity") }!!
        val expected = ActivityInfo.CONFIG_ORIENTATION or
            ActivityInfo.CONFIG_SCREEN_SIZE or
            ActivityInfo.CONFIG_SMALLEST_SCREEN_SIZE or
            ActivityInfo.CONFIG_SCREEN_LAYOUT or
            ActivityInfo.CONFIG_KEYBOARD_HIDDEN
        assertEquals(expected, activity.configChanges and expected)
    }

    @Test
    fun theManifestDeclaresTheLandscapeContract() {
        assertTrue(manifest.contains("android:screenOrientation=\"sensorLandscape\""))
        assertTrue(manifest.contains("android:resizeableActivity=\"true\""))
        assertTrue(manifest.contains("android:configChanges="))
        for (change in listOf("orientation", "screenSize", "smallestScreenSize", "screenLayout", "keyboardHidden")) {
            assertTrue("configChanges misses $change", manifest.contains(change))
        }
    }

    @Test
    fun theActivityAsksForLandscapeAsWell() {
        val source = RepoFiles.find("app/src/main/kotlin/com/digitalschool/app/MainActivity.kt").readText()
        assertTrue(source.contains("ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE"))
    }

    @Test
    fun noPortraitLayoutExistsInTheCodebase() {
        val sources = RepoFiles.list("app/src/main", ".kt") + RepoFiles.list("app/src/main", ".xml")
        val offenders = sources.filter { file ->
            val text = file.readText()
            text.contains("SCREEN_ORIENTATION_PORTRAIT") ||
                text.contains("screenOrientation=\"portrait\"") ||
                text.contains("screenOrientation=\"userPortrait\"")
        }
        assertTrue("portrait layout found in $offenders", offenders.isEmpty())
    }

    @Test
    fun theOrientationLockIsNotRepeatedInAWayThatCouldUnlockIt() {
        // The manifest and the activity must agree; a second, different request would be a bug.
        assertFalse(manifest.contains("screenOrientation=\"unspecified\""))
        assertFalse(manifest.contains("screenOrientation=\"fullUser\""))
    }
}
