import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) load(keystorePropsFile.inputStream())
}

android {
    namespace = "com.slate.launcher"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.limkhi.launcherfalu"
        minSdk = 26
        targetSdk = 36
        versionCode = 7
        versionName = "1.6"
    }

    signingConfigs {
        // Only declare the release signing config when keystore.properties is present.
        // F-Droid CI (and any contributor build) runs without that file; configuring the
        // `storeFile` from an empty properties map would NPE at configure time. Skipping the
        // config here lets F-Droid build an unsigned release APK which it then signs with
        // its own key, the normal F-Droid flow. Local release builds are unaffected.
        if (keystorePropsFile.exists()) {
            create("release") {
                storeFile = file(keystoreProps["storeFile"] as String)
                storePassword = keystoreProps["storePassword"] as String
                keyAlias = keystoreProps["keyAlias"] as String
                keyPassword = keystoreProps["keyPassword"] as String
            }
        }
    }

    buildTypes {
        release {
            // findByName returns null when the signing config wasn't created (no keystore);
            // assigning null leaves the release APK unsigned for F-Droid's signing step.
            // LauncherFalu: no keystore.properties → sign with the debug key so the small,
            // optimised release APK can still be installed on LDPlayer.
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // AGP 8.1+ embeds the current git revision into META-INF/version-control-info.textproto.
    // Inside F-Droid's sandbox there is no git context, so their build emits a placeholder
    // ("generate_error_reason: NO_VALID_GIT_FOUND") while our local build emits the real SHA.
    // Two different bytes break reproducible-builds verification. Drop the file on every build
    // so the user-signed APK and the F-Droid-built APK are byte-identical.
    packaging {
        resources {
            excludes += "META-INF/version-control-info.textproto"
        }
    }

    // AGP 8.x writes a "Dependency metadata" extra block into the APK Signing Block listing
    // every Gradle dependency plus its checksum. F-Droid's scanner rejects any non-standard
    // signing block as a privacy / supply-chain concern, so disable both APK and AAB embedding.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

// Keep the bundled in-app privacy policy in lockstep with the canonical repo-root copy.
// Runs before any asset/resource merging so a stale or missing assets/PRIVACY_POLICY.md cannot
// ship in an APK. Declares inputs/outputs explicitly so Gradle's up-to-date check and the
// configuration cache both work correctly; fails fast if the source file is missing rather than
// silently shipping an APK with no in-app privacy policy.
val privacyPolicySource = rootProject.file("PRIVACY_POLICY.md")
val privacyPolicyDest = layout.projectDirectory.file("src/main/assets/PRIVACY_POLICY.md")
val copyPrivacyPolicy = tasks.register<Copy>("copyPrivacyPolicy") {
    doFirst {
        check(privacyPolicySource.exists()) {
            "Privacy policy source missing at $privacyPolicySource - cannot build without it."
        }
    }
    from(privacyPolicySource)
    into(privacyPolicyDest.asFile.parentFile)
    inputs.file(privacyPolicySource)
    outputs.file(privacyPolicyDest)
}
tasks.named("preBuild").configure { dependsOn(copyPrivacyPolicy) }

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.flexbox)
    implementation(libs.androidx.biometric)
}
