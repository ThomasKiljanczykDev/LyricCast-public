plugins {
    alias(libs.plugins.lyriccast.kmp.compose)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            api(projects.core.model)
            implementation(projects.core.designsystem)

            implementation(libs.compose.material3.adaptive)
            implementation(libs.compose.material.iconsExtended)
        }
    }
}
