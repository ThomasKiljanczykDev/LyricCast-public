plugins {
    alias(libs.plugins.lyriccast.android.library)
    alias(libs.plugins.lyriccast.metro)
}

android {
    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }

    namespace = "dev.thomas_kiljanczyk.lyriccast.common"
}

dependencies {
    api(libs.metrox.viewmodel)
    implementation(libs.apache.commonsLang)
    implementation(libs.zip4j)
    implementation(libs.android.material)
    implementation(libs.kotlinx.coroutines)

    testImplementation(libs.junit)
    testImplementation(libs.google.truth)
}
