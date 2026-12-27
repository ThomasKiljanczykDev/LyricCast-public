plugins {
    alias(libs.plugins.lyriccast.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.androidx.navigation3.runtime)
            api(libs.kotlinx.serialization.json)
        }
        listOf("androidHostTest", "jvmTest").forEach {
            getByName(it).dependencies {
                implementation(libs.junit)
                implementation(libs.google.truth)
            }
        }
    }
}
