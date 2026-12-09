import java.util.Properties

plugins {
    id("com.android.application")
}

android {
    namespace = "com.monomaxia.gnoseon"
    compileSdk = 36

    defaultConfig {
        // Play Store app: com.monomaxia.gnoseon. Debug builds add ".preview" (see buildTypes),
        // so the preview APK stays a separate app that keeps updating existing installs.
        applicationId = "com.monomaxia.gnoseon"
        minSdk = 24
        targetSdk = 36
        versionCode = 70
        versionName = "0.13.19"
    }

    // Reuse the original Preview signing certificate so a new installation
    // updates the existing Quizara Preview without deleting saved games.
    // The keystore is kept out of git: without it, builds (e.g. CI) fall back to
    // the standard debug key. Never use it for a Play Store release.
    val previewKeystore = file("../development/preview.keystore")
    // Play Store upload key: keystore.properties in the project root (not in git) names the
    // keystore file and its passwords. Without it, release builds come out unsigned.
    val uploadProps = rootProject.file("keystore.properties")
    signingConfigs {
        if (previewKeystore.exists()) {
            create("preview") {
                storeFile = previewKeystore
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
        if (uploadProps.exists()) {
            val p = Properties().apply { uploadProps.inputStream().use { load(it) } }
            create("upload") {
                storeFile = rootProject.file(p.getProperty("storeFile"))
                storePassword = p.getProperty("storePassword")
                keyAlias = p.getProperty("keyAlias")
                keyPassword = p.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        getByName("debug") {
            applicationIdSuffix = ".preview"
            signingConfigs.findByName("preview")?.let { signingConfig = it }
        }
        getByName("release") {
            // R8 shrinks and optimizes the code; mapping.txt (build/outputs/mapping/release/) goes to
            // Play Console with each upload so crash reports stay readable. The app uses no
            // reflection or resource lookups by name, so no keep rules are needed.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfigs.findByName("upload")?.let { signingConfig = it }
        }
    }
}

dependencies {
    // Google Play in-app updates: offers a newer Play version on the Home screen.
    implementation("com.google.android.play:app-update:2.1.0")
}
