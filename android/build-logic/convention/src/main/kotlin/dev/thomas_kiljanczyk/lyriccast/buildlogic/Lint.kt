package dev.thomas_kiljanczyk.lyriccast.buildlogic

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.dsl.Lint
import com.android.build.api.dsl.TestExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

internal fun Project.configureLint() {
    pluginManager.withPlugin("com.android.application") {
        extensions.configure<ApplicationExtension> { lint { applyLintPolicy() } }
    }
    pluginManager.withPlugin("com.android.library") {
        extensions.configure<LibraryExtension> { lint { applyLintPolicy() } }
    }
    pluginManager.withPlugin("com.android.test") {
        extensions.configure<TestExtension> { lint { applyLintPolicy() } }
    }
}

/** Every enabled lint rule fails the build; rules are switched off in `android/lint.xml`. */
private fun Lint.applyLintPolicy() {
    warningsAsErrors = true
    checkAllWarnings = false
    // detekt covers test sources; type-resolving them costs more lint time than it returns.
    ignoreTestSources = true
}
