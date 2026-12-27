plugins {
    alias(libs.plugins.lyriccast.kmp.library)
    alias(libs.plugins.lyriccast.metro)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            implementation(libs.kotlinx.coroutines)
            implementation(libs.kotlinx.serialization.json)
        }
        // The AAR carries the Android native libraries, the JAR the desktop ones.
        androidMain.dependencies {
            implementation("${libs.zstd.get()}@aar")
        }
        jvmMain.dependencies {
            implementation(libs.zstd)
        }
        listOf("androidHostTest", "jvmTest").forEach {
            getByName(it).dependencies {
                implementation(libs.junit)
                implementation(libs.google.truth)
            }
        }
    }
}
