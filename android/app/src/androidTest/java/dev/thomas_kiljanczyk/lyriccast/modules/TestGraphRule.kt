package dev.thomas_kiljanczyk.lyriccast.modules

import androidx.test.platform.app.InstrumentationRegistry
import dev.thomas_kiljanczyk.lyriccast.TestApplication
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Builds a fresh graph and DataStore before each test. Must run before the Compose rule. */
class TestGraphRule : TestWatcher() {

    private val application: TestApplication
        get() = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as TestApplication

    internal val graph: TestAppGraph
        get() = application.testGraph

    override fun starting(description: Description) {
        TestAppModule.cleanupDataStore()
        application.resetGraph()
    }
}
