package dev.thomas_kiljanczyk.lyriccast

import android.app.Application
import dev.thomas_kiljanczyk.lyriccast.common.di.AppGraphOwner
import dev.thomas_kiljanczyk.lyriccast.modules.TestAppGraph
import dev.zacsweers.metro.createGraphFactory

/** Stands in for `LyricCastApplication`; [resetGraph] gives each test its own fakes. */
class TestApplication : Application(), AppGraphOwner {

    internal lateinit var testGraph: TestAppGraph
        private set

    override val graph: Any
        get() = testGraph

    override fun onCreate() {
        super.onCreate()
        resetGraph()
    }

    fun resetGraph() {
        testGraph = createGraphFactory<TestAppGraph.Factory>().create(this)
    }
}
