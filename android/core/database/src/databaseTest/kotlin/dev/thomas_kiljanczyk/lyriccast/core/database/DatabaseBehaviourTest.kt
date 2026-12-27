package dev.thomas_kiljanczyk.lyriccast.core.database

import com.google.common.truth.Truth.assertThat
import dev.thomas_kiljanczyk.lyriccast.common.helpers.UUIDv7
import dev.thomas_kiljanczyk.lyriccast.core.database.model.CategoryEntity
import dev.thomas_kiljanczyk.lyriccast.core.database.model.LyricsSectionEntity
import dev.thomas_kiljanczyk.lyriccast.core.database.model.SetlistEntity
import dev.thomas_kiljanczyk.lyriccast.core.database.model.SongEntity
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class DatabaseBehaviourTest {

    private companion object {
        const val NAME = "behaviour_test"
        const val MANY = 1200
    }

    private lateinit var database: LyricCastDatabase

    private val category = CategoryEntity(UUIDv7.randomUUID(), "Hymn", -1)

    @BeforeTest
    fun open() {
        database = openTestDatabase(NAME)
    }

    @AfterTest
    fun close() {
        database.close()
        deleteTestDatabase(NAME)
    }

    private fun song(title: String, categoryId: CategoryEntity? = null) =
        SongEntity(UUIDv7.randomUUID(), title, categoryId?.id, listOf("Verse", "Chorus", "Verse"))

    private fun section(song: SongEntity, name: String, index: Int) =
        LyricsSectionEntity(songId = song.id, name = name, text = "$name text", orderIndex = index)

    @Test
    fun namesAreOrderedByCodePoint() = runBlocking {
        val names = listOf("b", "Ą", "a", "B", "Z", "ż", "1")
        val expected = listOf("1", "B", "Z", "a", "b", "Ą", "ż")

        names.forEach { database.categoryDao().upsertCategory(CategoryEntity(UUIDv7.randomUUID(), it, null)) }
        database.songDao().insertSongs(names.map { song(it) })
        database.setlistDao().insertSetlists(names.map { SetlistEntity(UUIDv7.randomUUID(), it) })

        assertThat(database.categoryDao().getAllCategories().first().map { it.name }).isEqualTo(expected)
        assertThat(database.songDao().getAllSongs().first().map { it.song.title }).isEqualTo(expected)
        assertThat(database.setlistDao().getAllSetlists().first().map { it.name }).isEqualTo(expected)
    }

    @Test
    fun songRoundTripsWithSectionsAndCategory() = runBlocking {
        database.categoryDao().upsertCategory(category)
        val song = song("Song", category)
        database.songDao().upsertSongWithLyrics(song, listOf(section(song, "Verse", 0), section(song, "Chorus", 1)))

        val stored = database.songDao().getSong(song.id)!!

        assertThat(stored.song).isEqualTo(song)
        assertThat(stored.category).isEqualTo(category)
        assertThat(stored.toGenericModel().lyrics.map { it.name }).containsExactly("Verse", "Chorus").inOrder()
    }

    @Test
    fun setlistKeepsOrderAndRepeats() = runBlocking {
        val first = song("A")
        val second = song("B")
        database.songDao().insertSongs(listOf(first, second))
        val setlist = SetlistEntity(UUIDv7.randomUUID(), "Sunday")

        database.setlistDao().upsertSetlistWithSongs(setlist, listOf(second.id, first.id, second.id))

        assertThat(database.setlistDao().getSongsForSetlist(setlist.id).map { it.song.title })
            .containsExactly("B", "A", "B").inOrder()
    }

    @Test
    fun deletingASongRemovesItsSectionsAndSetlistEntries() = runBlocking {
        val song = song("A")
        database.songDao().upsertSongWithLyrics(song, listOf(section(song, "Verse", 0)))
        val setlist = SetlistEntity(UUIDv7.randomUUID(), "Sunday")
        database.setlistDao().upsertSetlistWithSongs(setlist, listOf(song.id))

        database.songDao().deleteSongs(listOf(song.id))

        assertThat(database.setlistDao().getSetlistSongs(setlist.id)).isEmpty()
        assertThat(database.songDao().getSong(song.id)).isNull()
    }

    @Test
    fun deletingACategoryLeavesItsSongsUncategorised() = runBlocking {
        database.categoryDao().upsertCategory(category)
        val song = song("A", category)
        database.songDao().insertSong(song)

        database.categoryDao().deleteCategories(listOf(category.id))

        assertThat(database.songDao().getSong(song.id)!!.song.categoryId).isNull()
    }

    @Test
    fun savingAnExistingCategoryKeepsItOnItsSongs(): Unit = runBlocking {
        database.categoryDao().upsertCategory(category)
        val song = song("A", category)
        database.songDao().insertSong(song)
        val renamed = category.copy(name = "Renamed")

        database.categoryDao().upsertCategory(renamed)
        database.categoryDao().upsertCategories(listOf(renamed))

        assertThat(database.songDao().getSong(song.id)!!.category).isEqualTo(renamed)
    }

    @Test
    fun savingAnExistingSongKeepsItInSetlists(): Unit = runBlocking {
        val song = song("A")
        database.songDao().insertSong(song)
        val setlist = SetlistEntity(UUIDv7.randomUUID(), "Sunday")
        database.setlistDao().upsertSetlistWithSongs(setlist, listOf(song.id))

        database.songDao().upsertSongWithLyrics(song.copy(title = "B"), emptyList())
        database.songDao().upsertSongsWithLyrics(mapOf(song.copy(title = "C") to emptyList()))

        assertThat(database.setlistDao().getSongsForSetlist(setlist.id).map { it.song.title })
            .containsExactly("C")
    }

    @Test
    fun savingAnExistingSetlistReplacesItsNameAndSongs(): Unit = runBlocking {
        val first = song("A")
        val second = song("B")
        database.songDao().insertSongs(listOf(first, second))
        val setlist = SetlistEntity(UUIDv7.randomUUID(), "Sunday")
        database.setlistDao().upsertSetlistWithSongs(setlist, listOf(first.id))

        database.setlistDao().upsertSetlistsWithSongs(mapOf(setlist.copy(name = "Monday") to listOf(second.id)))

        assertThat(database.setlistDao().getSetlist(setlist.id)!!.name).isEqualTo("Monday")
        assertThat(database.setlistDao().getSongsForSetlist(setlist.id).map { it.song.title })
            .containsExactly("B")
    }

    @Test
    fun bulkUpsertsHandleMoreRowsThanOneStatementBinds() = runBlocking {
        val songs = (1..MANY).map { song("Song $it") }
        database.songDao().upsertSongsWithLyrics(songs.associateWith { listOf(section(it, "Verse", 0)) })
        val setlists = (1..MANY).associate { SetlistEntity(UUIDv7.randomUUID(), "Set $it") to listOf(songs[0].id) }
        database.setlistDao().upsertSetlistsWithSongs(setlists)

        database.songDao().deleteSongs(songs.map { it.id }.take(MANY / 2))

        assertThat(database.songDao().getAllSongs().first()).hasSize(MANY / 2)
    }
}
