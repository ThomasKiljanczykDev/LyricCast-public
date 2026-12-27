package dev.thomas_kiljanczyk.lyriccast.core.testing

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner

/** Launches the test [Application] of the module under test in place of the real one. */
abstract class LyricCastTestRunner : AndroidJUnitRunner() {
    abstract val applicationClassName: String

    override fun newApplication(cl: ClassLoader, className: String, context: Context): Application =
        super.newApplication(cl, applicationClassName, context)
}
