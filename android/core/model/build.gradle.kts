plugins {
    alias(libs.plugins.lyriccast.android.library)
    alias(libs.plugins.lyriccast.compose.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "dev.thomas_kiljanczyk.lyriccast.core.model"
}

dependencies {
    api(projects.core.common)

    api(libs.kotlinx.collections.immutable)
    implementation(libs.androidx.compose.ui)
    implementation(libs.kotlinx.serialization.protobuf)

    testImplementation(libs.junit)
    testImplementation(libs.google.truth)
    testImplementation(libs.robolectric)
}
