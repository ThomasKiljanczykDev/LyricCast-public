plugins {
    alias(libs.plugins.lyriccast.android.library)
    alias(libs.plugins.lyriccast.metro)
}

android {
    namespace = "dev.thomas_kiljanczyk.lyriccast.core.nearby_test"
}

dependencies {
    api(projects.core.nearby)
    implementation(projects.core.session)

    implementation(libs.play.services.nearby)
}
