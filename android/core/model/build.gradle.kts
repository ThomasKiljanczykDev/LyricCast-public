plugins {
    alias(libs.plugins.lyriccast.kmp.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.common)

            api(libs.kotlinx.collections.immutable)
            implementation(libs.androidx.compose.runtime)
            implementation(libs.kotlinx.serialization.protobuf)
        }
        androidMain.dependencies {
            implementation(libs.androidx.compose.ui)
        }
    }
}
