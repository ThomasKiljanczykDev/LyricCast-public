package dev.thomas_kiljanczyk.lyriccast.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

internal const val MIN_SDK = 27
internal const val TARGET_SDK = 37

/** Settings shared by application and library modules. */
internal fun CommonExtension.configureAndroid() {
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }
    defaultConfig.minSdk = MIN_SDK
    buildTypes.named("release") {
        ndk.debugSymbolLevel = "FULL"
    }
    compileOptions.apply {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }
    testOptions.unitTests.apply {
        isIncludeAndroidResources = true
        isReturnDefaultValues = true
    }
}

internal fun Project.library(alias: String): Provider<MinimalExternalModuleDependency> =
    extensions.getByType<VersionCatalogsExtension>().named("libs").findLibrary(alias).get()

internal fun Project.configureDesugaring() {
    dependencies {
        "coreLibraryDesugaring"(library("android-desugarJdkLibs"))
    }
}
