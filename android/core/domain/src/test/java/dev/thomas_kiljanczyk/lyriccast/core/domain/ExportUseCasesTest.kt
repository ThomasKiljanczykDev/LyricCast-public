package dev.thomas_kiljanczyk.lyriccast.core.domain

import com.google.common.truth.Truth.assertThat
import dev.thomas_kiljanczyk.lyriccast.common.helpers.FileHelper
import dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.main.ExportSetlistsUseCase
import dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.main.ExportSongsUseCase
import dev.thomas_kiljanczyk.lyriccast.core.model.Category
import dev.thomas_kiljanczyk.lyriccast.core.model.Setlist
import dev.thomas_kiljanczyk.lyriccast.core.model.SetlistItem
import dev.thomas_kiljanczyk.lyriccast.core.model.Song
import dev.thomas_kiljanczyk.lyriccast.core.model.SongItem
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ExportUseCasesTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val category = Category(name = "Hymn", color = -65536)
    private val song = Song(
        title = "Zażółć",
        lyrics = listOf(Song.LyricsSection("Verse", "Gęślą"), Song.LyricsSection("Chorus", "jaźń")),
        presentation = listOf("Verse", "Chorus", "Verse"),
        category = category
    )

    private val songJson = """[{"title":"Zażółć","lyrics":{"Verse":"Gęślą","Chorus":"jaźń"},""" +
        """"presentation":["Verse","Chorus","Verse"],"category":"Hymn"}]"""
    private val categoryJson = """[{"name":"Hymn","color":-65536}]"""

    private fun unzip(bytes: ByteArrayOutputStream): Map<String, String> {
        val target = folder.newFolder()
        FileHelper.unzip(bytes.toByteArray().inputStream(), target.path)
        return target.listFiles()!!.associate { it.name to it.readText() }
    }

    @Test
    fun songsExportAsSongAndCategoryFiles() = runTest {
        val bytes = ByteArrayOutputStream()
        val cache: File = folder.newFolder()

        ExportSongsUseCase(UnconfinedTestDispatcher(testScheduler))(cache.path, bytes, listOf(SongItem.fromSong(song)))
            .collect()

        assertThat(unzip(bytes)).containsExactly("songs.json", songJson, "categories.json", categoryJson)
    }

    @Test
    fun setlistsExportWithTheirSongsAndCategories() = runTest {
        val bytes = ByteArrayOutputStream()
        val setlist = SetlistItem.fromSetlist(Setlist(name = "Sunday", presentation = listOf(song, song)))

        ExportSetlistsUseCase(UnconfinedTestDispatcher(testScheduler))(folder.newFolder().path, bytes, listOf(setlist))
            .collect()

        assertThat(unzip(bytes)).containsExactly(
            "songs.json",
            songJson,
            "categories.json",
            categoryJson,
            "setlists.json",
            """[{"name":"Sunday","songs":["Zażółć","Zażółć"]}]"""
        )
    }
}
