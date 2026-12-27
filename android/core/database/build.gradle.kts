plugins {
    alias(libs.plugins.lyriccast.kmp.library)
    alias(libs.plugins.lyriccast.metro)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room3)
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

kotlin {
    android {
        // The device test reads its database from assets.
        androidResources.enable = true

        withDeviceTest {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            // Phones only: the database depends on the API level, not on the screen. See :app for the ATD constraints.
            @Suppress("UnstableApiUsage")
            managedDevices.localDevices {
                listOf(30, 36).forEach { level ->
                    create("pixel2Api$level") {
                        device = "Pixel 2"
                        apiLevel = level
                        systemImageSource = "aosp-atd"
                        require64Bit = true
                        testedAbi = "x86_64"
                    }
                }
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            implementation(projects.core.model)
            implementation(libs.kotlinx.coroutines)
            api(libs.androidx.room3.runtime)
            implementation(libs.androidx.sqlite.bundled)
        }
        // Behaviour tests run on the JVM and on a device.
        listOf("jvmTest", "androidDeviceTest").forEach {
            getByName(it) {
                kotlin.srcDir("src/databaseTest/kotlin")
                dependencies {
                    implementation(libs.junit)
                    implementation(libs.google.truth)
                    implementation(libs.kotlin.test)
                }
            }
        }
        getByName("androidDeviceTest").dependencies {
            implementation(libs.androidx.test.coreKtx)
            implementation(libs.androidx.test.extJunit)
            implementation(libs.androidx.test.runner)
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}

dependencies {
    listOf("kspAndroid", "kspJvm").forEach { add(it, libs.androidx.room3.compiler) }
}
