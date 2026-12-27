plugins {
    alias(libs.plugins.lyriccast.kmp.library)
    alias(libs.plugins.lyriccast.metro)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.metrox.viewmodel)
            implementation(libs.kotlinx.io.core)
            implementation(libs.kotlinx.coroutines)
        }
        listOf("androidHostTest", "jvmTest").forEach {
            getByName(it).dependencies {
                implementation(libs.junit)
                implementation(libs.google.truth)
            }
        }
    }
}
