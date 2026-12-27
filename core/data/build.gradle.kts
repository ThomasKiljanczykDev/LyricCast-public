plugins {
    alias(libs.plugins.lyriccast.kmp.library)
    alias(libs.plugins.lyriccast.metro)
    alias(libs.plugins.lyriccast.compose.resources)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            api(projects.core.model)
            implementation(projects.core.database)
            // DataTransferRepository exposes the transfer DTOs.
            api(projects.core.dataTransfer)

            implementation(libs.kotlinx.coroutines)
            api(libs.androidx.datastoreCore)
            api(libs.androidx.datastoreOkio)
            api(libs.okio)
            implementation(libs.kotlinx.serialization.protobuf)
        }
        androidMain.dependencies {
            implementation(libs.androidx.annotation)
        }
        listOf("androidHostTest", "jvmTest").forEach {
            getByName(it).dependencies {
                implementation(libs.junit)
                implementation(libs.google.truth)
            }
        }
    }
}
