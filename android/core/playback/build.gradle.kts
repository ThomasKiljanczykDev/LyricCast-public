plugins {
    alias(libs.plugins.lyriccast.kmp.library)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.model)
            implementation(libs.kotlinx.coroutines)
        }
    }
}
