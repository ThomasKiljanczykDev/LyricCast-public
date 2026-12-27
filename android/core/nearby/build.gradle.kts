plugins {
    alias(libs.plugins.lyriccast.kmp.library)
    alias(libs.plugins.lyriccast.metro)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            // PayloadTransport exposes ReceivedPayload.
            implementation(projects.core.session)
            implementation(libs.kotlinx.coroutines)
        }
        androidMain.dependencies {
            implementation(libs.androidx.annotation)
            implementation(libs.androidx.coreKtx)
            implementation(libs.play.services.nearby)
        }
    }
}
