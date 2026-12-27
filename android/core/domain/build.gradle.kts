plugins {
    alias(libs.plugins.lyriccast.kmp.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.lyriccast.metro)
}

kotlin {
    android {
        // Validation, error and export messages.
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            api(projects.core.model)
            implementation(projects.core.data)
            implementation(projects.core.dataTransfer)

            implementation(libs.kotlinx.collections.immutable)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.coroutines)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.junit)
            implementation(libs.google.truth)
        }
    }
}
