import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

// Build identity for QA (docs/RELEASE.md §1): an installed build can say exactly which
// commit it came from and when it was built, so a device report can be matched to a build.
// Both fall back honestly when the source tree has no git history (source archives, CI
// exports) instead of inventing a value. Imported explicitly because inside a .kts script
// `java` resolves to the Gradle `java` extension, not to the java.* packages.
val gitCommit: String = runCatching {
    val process = ProcessBuilder("git", "rev-parse", "--short", "HEAD")
        .directory(rootDir)
        .redirectErrorStream(true)
        .start()
    val output = process.inputStream.bufferedReader().readText().trim()
    if (process.waitFor() == 0 && Regex("^[0-9a-f]{7,40}$").matches(output)) output else "unknown"
}.getOrDefault("unknown")
val buildStamp: String = runCatching {
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date())
}.getOrDefault("unknown")

android {
    namespace = "com.digitalschool.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.digitalschool.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 8
        versionName = "0.8.0-stage8"
        // QA identity stamped into BuildConfig (shown in parent settings, §1 of docs/RELEASE.md).
        buildConfigField("String", "BUILD_COMMIT", "\"$gitCommit\"")
        // The whole value, UTC suffix included, must sit inside the quotes — the field is
        // written into BuildConfig.java literally (CI run 53298551203 caught this).
        buildConfigField("String", "BUILD_TIME", "\"$buildStamp UTC\"")
        // The instrumented journey of docs/VERIFICATION.md §7 runs on a real emulator in CI's
        // `instrumented-journey` job; no custom runner rules are needed beyond the default one.
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Release signing is read from CI secrets at build time — never committed (docs/RELEASE.md §3):
    //   RELEASE_KEYSTORE_PATH     path to the decoded keystore (CI writes it to $RUNNER_TEMP)
    //   RELEASE_KEYSTORE_PASSWORD store password
    //   RELEASE_KEY_ALIAS         key alias
    //   RELEASE_KEY_PASSWORD      key password
    // When no keystore is configured (e.g. fork PRs without secrets), the alpha artifact
    // falls back to the debug key so it still installs for QA — disclosed, never silent.
    val releaseKeystorePath = System.getenv("RELEASE_KEYSTORE_PATH")?.takeIf { it.isNotBlank() }
    val releaseKeystorePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")?.takeIf { it.isNotBlank() }
    val releaseKeyAlias = System.getenv("RELEASE_KEY_ALIAS")?.takeIf { it.isNotBlank() }
    val releaseKeyPassword = System.getenv("RELEASE_KEY_PASSWORD")?.takeIf { it.isNotBlank() }
    if (releaseKeystorePath != null &&
        (releaseKeystorePassword == null || releaseKeyAlias == null || releaseKeyPassword == null)
    ) {
        throw GradleException(
            "RELEASE_KEYSTORE_PATH is set but RELEASE_KEYSTORE_PASSWORD / RELEASE_KEY_ALIAS / " +
                "RELEASE_KEY_PASSWORD is missing — set all release-signing secrets (docs/RELEASE.md §3).",
        )
    }
    signingConfigs {
        create("releaseFromSecrets") {
            if (releaseKeystorePath != null) {
                storeFile = file(releaseKeystorePath)
                storePassword = releaseKeystorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        debug {
            // The QA/test track is the debug artifact (docs/RELEASE.md §1): the version name
            // says "-test" so an installed test build can never be mistaken for a store build.
            versionNameSuffix = "-test"
            buildConfigField("boolean", "IS_PRODUCTION_SIGNED", "false")
        }
        release {
            // R8 + resource shrinking on. Keep rules live in proguard-rules.pro and are
            // verified in CI (mapping/configuration greps + apksigner) — see docs/RELEASE.md.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Truthful, because the app itself discloses it in parent settings: without the
            // owner's keystore the release artifact is signed with the debug key (alpha only).
            buildConfigField("boolean", "IS_PRODUCTION_SIGNED", (releaseKeystorePath != null).toString())
            signingConfig = if (releaseKeystorePath != null) {
                signingConfigs.getByName("releaseFromSecrets")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        // Build identity (commit / build time / signing) is read by the app in parent settings.
        buildConfig = true
    }
    lint {
        // Deliberate configuration (plan requirement): hardcoded UI text and missing
        // translations are treated as errors so bilingual discipline is enforced in CI.
        error += listOf("HardcodedText", "MissingTranslation")
        checkReleaseBuilds = false
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

ksp {
    // Room schema export: committed JSON enables non-destructive migration tests later.
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)
    // Instrumented UI journey (docs/VERIFICATION.md §7): Compose semantics driven on a real
    // emulator. The journey launches the real MainActivity, so `compose.ui.test.manifest` (already
    // present for debug previews) is not reused as an androidTest dependency.
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.junit)
    // The landscape frame is verified on a real composition: Robolectric + the Compose test rule.
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    debugImplementation(libs.compose.ui.tooling)
    // Supplies the ComponentActivity that the Compose test rule launches (debug variant only).
    debugImplementation(libs.compose.ui.test.manifest)
}
