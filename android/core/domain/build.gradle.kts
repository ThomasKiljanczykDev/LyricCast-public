plugins {
    alias(libs.plugins.lyriccast.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.lyriccast.metro)
}

android {
    namespace = "dev.thomas_kiljanczyk.lyriccast.core.domain"
}

dependencies {
    implementation(projects.core.common)
    api(projects.core.model)
    implementation(projects.core.data)
    implementation(projects.core.dataTransfer)

    implementation(libs.kotlinx.collections.immutable)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines)

    testImplementation(libs.junit)
    testImplementation(libs.google.truth)
    testImplementation(libs.kotlinx.coroutines.test)
}
