plugins {
    alias(libs.plugins.lyriccast.kmp.compose)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.model)

            api(libs.compose.material3)
            api(libs.compose.ui)
            api(libs.compose.ui.tooling.preview)
        }
    }
}
