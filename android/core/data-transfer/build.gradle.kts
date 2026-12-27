plugins {
    alias(libs.plugins.lyriccast.kmp.library)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "dev.thomas_kiljanczyk.lyriccast.datatransfer"
    }
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            implementation(libs.kotlinx.serialization.json)
        }
    }
}
