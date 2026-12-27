package dev.thomas_kiljanczyk.lyriccast

import dev.thomas_kiljanczyk.lyriccast.core.testing.LyricCastTestRunner

class AppTestRunner : LyricCastTestRunner() {
    override val applicationClassName: String = TestApplication::class.java.name
}
