plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.digitalschool.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.digitalschool.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 8
        versionName = "0.8.0-stage8"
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
        release {
            // R8 + resource shrinking on. Keep rules live in proguard-rules.pro and are
            // verified in CI (mapping/configuration greps + apksigner) — see docs/RELEASE.md.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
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
