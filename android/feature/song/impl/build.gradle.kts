plugins {
    alias(libs.plugins.lyriccast.kmp.feature)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            implementation(projects.core.model)
            implementation(projects.core.data)
            implementation(projects.core.domain)
            implementation(projects.core.playback)
            implementation(libs.onboard.tour)
            implementation(libs.compose.material3.adaptive)
        }
        androidMain.dependencies {
            implementation(projects.core.cast)
            implementation(libs.google.castFramework)
        }
    }
}
