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
            implementation(libs.compose.runtime)
            // api: UiText carries a StringResource.
            api(libs.compose.components.resources)
            api(libs.androidx.annotation)
            implementation(libs.kotlinx.serialization.protobuf)
        }
    }
}
