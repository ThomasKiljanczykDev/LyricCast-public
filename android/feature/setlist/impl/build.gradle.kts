plugins {
    alias(libs.plugins.lyriccast.android.feature)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl"
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.model)
    implementation(projects.core.data)
    implementation(projects.core.domain)
    implementation(projects.core.cast)
    implementation(projects.core.playback)
    implementation(projects.core.dataTransfer)
    implementation(libs.onboard.tour)

    implementation(libs.androidx.datastoreCore)
    implementation(libs.androidx.compose.activity)
    implementation(libs.androidx.compose.material3.adaptive)
    implementation(libs.google.castFramework)
    implementation(libs.reorderable)
    testImplementation(libs.kotlinx.coroutines.test)
}
