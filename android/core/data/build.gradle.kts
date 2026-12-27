plugins {
    alias(libs.plugins.lyriccast.android.library)
    alias(libs.plugins.lyriccast.metro)
}

android {
    namespace = "dev.thomas_kiljanczyk.lyriccast.core.data"
}

dependencies {
    implementation(projects.core.common)
    api(projects.core.model)
    implementation(projects.core.database)
    implementation(projects.core.dataTransfer)

    implementation(libs.kotlinx.coroutines)
    api(libs.androidx.datastoreCore)
    api(libs.androidx.datastoreOkio)
    api(libs.okio)
    implementation(libs.kotlinx.serialization.protobuf)

    testImplementation(libs.junit)
    testImplementation(libs.google.truth)
    testImplementation(libs.kotlinx.coroutines.test)
}
