plugins {
    alias(libs.plugins.lyriccast.android.library)
    alias(libs.plugins.lyriccast.metro)
}

android {
    namespace = "dev.thomas_kiljanczyk.lyriccast.core.cast_test"
}

dependencies {
    api(projects.core.cast)
    implementation(projects.core.common)

    implementation(libs.kotlinx.coroutines)

    implementation(libs.google.castFramework)
}
