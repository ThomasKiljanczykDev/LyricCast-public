plugins {
    alias(libs.plugins.lyriccast.kmp.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.lyriccast.metro)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        // The Cast button theme and dialog background.
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            implementation(projects.core.session)
            api(projects.core.model)
            implementation(libs.androidx.compose.runtime)
            implementation(libs.compose.ui)
            implementation(libs.compose.foundation)
            implementation(libs.kotlinx.coroutines)
            implementation(libs.kotlinx.serialization.json)
        }
        androidMain.dependencies {
            implementation(libs.google.castFramework)
            implementation(libs.androidx.mediaRouter)
            implementation(libs.androidx.appcompat)
            implementation(libs.android.material)
            implementation(libs.androidx.compose.ui)
            implementation(libs.androidx.compose.ui.tooling.preview)
            implementation(libs.androidx.compose.foundation.layout)
            implementation(libs.androidx.compose.material3)
            implementation(libs.androidx.compose.material.iconsExtended)
        }
    }
}
