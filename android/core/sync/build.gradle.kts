plugins {
    alias(libs.plugins.lyriccast.kmp.library)
    alias(libs.plugins.lyriccast.metro)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        // Sync progress and error messages.
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.core.nearby)
            implementation(projects.core.common)
            implementation(projects.core.model)
            implementation(projects.core.session)
            implementation(projects.core.data)
            implementation(projects.core.dataTransfer)
            implementation(libs.kotlinx.coroutines)
            implementation(libs.kotlinx.serialization.json)
        }
        getByName("androidHostTest").dependencies {
            implementation(projects.core.nearbyTest)
            implementation(libs.junit)
            implementation(libs.google.truth)
        }
    }
}
