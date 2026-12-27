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
            implementation(projects.core.nearby)
            implementation(projects.core.session)
            implementation(libs.compose.material3.adaptive)
        }
        androidMain.dependencies {
            implementation(libs.androidx.compose.activity)
            implementation(libs.play.services.nearby)
        }
    }
}
