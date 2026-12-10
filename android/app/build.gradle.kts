import java.util.Properties
import java.io.FileInputStream

val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("key.properties")
if (keystorePropertiesFile.exists()) {
    FileInputStream(keystorePropertiesFile).use { stream ->
        keystoreProperties.load(stream)
    }
}

plugins {
    id("com.android.application")
    id("kotlin-android")
    id("dev.flutter.flutter-gradle-plugin")
}

android {
    namespace = "com.osk.gajeongnote"
    compileSdk = 36
    ndkVersion = "27.0.12077973"

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_11.toString()
    }

    defaultConfig {
        applicationId = "com.osk.gajeongnote"
        minSdk = flutter.minSdkVersion
        targetSdk = 36
        versionCode = flutter.versionCode
        versionName = flutter.versionName

        ndk {
            debugSymbolLevel = "NONE"
        }
    }

    signingConfigs {
        // Release signing is configured only when android/key.properties exists.
        // No fallback keystore path or passwords are kept in source control.
        if (keystorePropertiesFile.exists()) {
            create("release") {
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
                storePassword = keystoreProperties.getProperty("storePassword")
                storeFile = keystoreProperties.getProperty("storeFile")?.let { rootProject.file(it) }
            }
        }
    }

    buildTypes {
        release {
            signingConfigs.findByName("release")?.let { signingConfig = it }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

// Fail fast, with a clear message, when a release artifact is requested
// without android/key.properties.
gradle.taskGraph.whenReady {
    val releaseRequested = allTasks.any {
        it.project == project &&
            Regex("^(assemble|bundle|package)Release$").matches(it.name)
    }
    if (releaseRequested) {
        if (!keystorePropertiesFile.exists()) {
            throw GradleException(
                "android/key.properties not found. Create it with keyAlias, keyPassword, " +
                    "storePassword and storeFile before building a release."
            )
        }
        val missing = listOf("keyAlias", "keyPassword", "storePassword", "storeFile")
            .filter { keystoreProperties.getProperty(it).isNullOrBlank() }
        if (missing.isNotEmpty()) {
            throw GradleException("android/key.properties is missing: ${missing.joinToString()}")
        }
        val storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
        if (!storeFile.exists()) {
            throw GradleException("Keystore file not found: $storeFile")
        }
    }
}

flutter {
    source = "../.."
}