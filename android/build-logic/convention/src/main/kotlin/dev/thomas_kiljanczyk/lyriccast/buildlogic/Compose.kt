package dev.thomas_kiljanczyk.lyriccast.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** The Compose setup shared by the application and library modules. */
internal fun Project.configureCompose(extension: CommonExtension) {
    pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
    extension.buildFeatures.compose = true

    dependencies {
        "implementation"(library("androidx.compose.ui"))
        "implementation"(library("androidx.compose.ui.graphics"))
        "implementation"(library("androidx.compose.ui.tooling.preview"))
        "debugImplementation"(library("androidx.compose.ui.tooling"))
    }
}
