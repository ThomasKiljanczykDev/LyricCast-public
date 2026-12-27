plugins {
    alias(libs.plugins.lyriccast.kmp.feature)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.cast)
            implementation(projects.core.model)
            implementation(projects.core.data)
            implementation(projects.core.domain)
            implementation(projects.core.playback)
            implementation(libs.onboard.tour)
            implementation(libs.compose.material3.adaptive)
        }
        getByName("androidHostTest").dependencies {
            implementation(projects.core.dataTest)
            implementation(libs.junit)
            implementation(libs.google.truth)
        }
        androidMain.dependencies {
            implementation(libs.google.castFramework)
        }
    }
}
