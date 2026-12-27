package dev.thomas_kiljanczyk.lyriccast.buildlogic

import com.android.build.api.dsl.Lint

/** Every enabled lint rule fails the build; rules are switched off in `android/lint.xml`. */
internal fun Lint.applyLintPolicy() {
    warningsAsErrors = true
    checkAllWarnings = false
    // detekt covers test sources; type-resolving them costs more lint time than it returns.
    ignoreTestSources = true
}
