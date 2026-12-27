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
            implementation(projects.core.dataTransfer)
            implementation(libs.onboard.tour)
            implementation(libs.androidx.datastoreCore)
            implementation(libs.compose.material3.adaptive)
            implementation(libs.reorderable)
        }
        androidMain.dependencies {
            implementation(projects.core.cast)
            implementation(libs.androidx.compose.activity)
            implementation(libs.google.castFramework)
        }
    }
}
