plugins {
    alias(libs.plugins.lyriccast.android.library)
}

android {
    namespace = "dev.thomas_kiljanczyk.lyriccast.core.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    api(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.google.truth)
}
