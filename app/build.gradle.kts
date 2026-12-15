plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.liftinghub"
    compileSdk = 37
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "com.liftinghub"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures {
        compose = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests {
            // Robolectric renders the nav bar, so the JVM tests need the merged
            // resources and the debug manifest (which declares the test activity).
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    // Compose 1.12.1 is the newest that builds against the installed SDK 37.0.
    implementation(platform("androidx.compose:compose-bom:2026.09.00"))

    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.activity:activity-compose:1.13.0")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material:material-icons-core")

    // DESIGN §1: material3 1.5.0 is the first release that ships Expressive as public API.
    implementation("androidx.compose.material3:material3:1.5.0")

    // DESIGN §1: colour schemes are generated from a seed with materialkolor.
    // 4.0.5 is the newest line that compiles on the project's Kotlin 2.2 toolchain.
    implementation("com.materialkolor:material-kolor:4.0.5")

    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")

    // The nav bar is painted by a JVM test, not an emulator: Robolectric supplies the
    // Android runtime and compose-ui-test drives and lays out the bar.
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

// Robolectric reads its SDK runtime jar from a directory rather than the test classpath, and
// its default cache sits under $HOME, which a sandboxed build cannot write. Gradle already
// mirrors the jar into its own cache, so copy it into the build directory and point
// Robolectric there. Offline mode then keeps the test run hermetic.
//
// The jar version is Robolectric 4.18.1's entry for API 36, the SDK NavBarTest pins; bumping
// either means bumping this line.
val robolectricSdk by configurations.creating

dependencies {
    robolectricSdk("org.robolectric:android-all-instrumented:16-robolectric-13921718-2-i7")
}

val robolectricSdkDir = layout.buildDirectory.dir("robolectric-sdk")

val syncRobolectricSdk by tasks.registering(Sync::class) {
    from(robolectricSdk)
    into(robolectricSdkDir)
}

tasks.withType<Test>().configureEach {
    dependsOn(syncRobolectricSdk)
    systemProperty("robolectric.offline", "true")
    systemProperty("robolectric.dependency.dir", robolectricSdkDir.get().asFile.absolutePath)
}
