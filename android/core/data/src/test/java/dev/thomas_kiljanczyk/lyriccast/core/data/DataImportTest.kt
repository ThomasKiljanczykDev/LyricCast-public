package dev.thomas_kiljanczyk.lyriccast.core.data

import com.google.common.truth.Truth.assertThat
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.DataTransferRepositoryBaseImpl
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.DatabaseTransferData
import dev.thomas_kiljanczyk.lyriccast.core.model.Category
import dev.thomas_kiljanczyk.lyriccast.core.model.ImportOptions
import dev.thomas_kiljanczyk.lyriccast.core.model.Setlist
import dev.thomas_kiljanczyk.lyriccast.core.model.Song
import dev.thomas_kiljanczyk.lyriccast.datatransfer.models.CategoryDto
import dev.thomas_kiljanczyk.lyriccast.datatransfer.models.SetlistDto
import dev.thomas_kiljanczyk.lyriccast.datatransfer.models.SongDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test

class DataImportTest {

    private class InMemoryRepository(
        dispatcher: CoroutineDispatcher
    ) : DataTransferRepositoryBaseImpl(dispatcher) {
        val categories = mutableListOf<Category>()
        val songs = mutableListOf<Song>()
        val setlists = mutableListOf<Setlist>()

        override suspend fun clearDatabase() {
            categories.clear()
            songs.clear()
            setlists.clear()
        }

        override suspend fun getAllSongs() = songs.toList()

        override suspend fun getAllSetlists() = setlists.toList()

        override suspend fun getAllCategories() = categories.toList()

        override suspend fun upsertSongs(songs: Iterable<Song>) = songs.forEach { song ->
            this.songs.removeAll { it.id == song.id }
            this.songs.add(song)
        }

        override suspend fun upsertSetlists(setlists: Iterable<Setlist>) = setlists.forEach { setlist ->
            this.setlists.removeAll { it.id == setlist.id }
            this.setlists.add(setlist)
        }

        override suspend fun upsertCategories(categories: Iterable<Category>) = categories.forEach { category ->
            this.categories.removeAll { it.id == category.id }
            this.categories.add(category)
        }
    }

    private fun data(color: Int, text: String) = DatabaseTransferData(
        songDtos = listOf(SongDto("Song", mapOf("Verse" to text), listOf("Verse"), "Hymn")),
        categoryDtos = listOf(CategoryDto("Hymn", color)),
        setlistDtos = listOf(SetlistDto("Sunday", listOf("Song")))
    )

    @Test
    fun reportsOneProgressMessagePerStage() = runTest {
        val repository = InMemoryRepository(UnconfinedTestDispatcher(testScheduler))

        val progress = repository.importData(data(1, "a"), ImportOptions()).toList()

        assertThat(progress).containsExactly(
            R.string.data_transfer_processor_importing_categories,
            R.string.data_transfer_processor_importing_songs,
            R.string.data_transfer_processor_importing_setlists,
            R.string.data_transfer_processor_finishing_import
        ).inOrder()
    }

    @Test
    fun keepsExistingEntriesOnConflict() = runTest {
        val repository = InMemoryRepository(UnconfinedTestDispatcher(testScheduler))
        repository.importData(data(1, "a"), ImportOptions()).toList()

        repository.importData(data(2, "b"), ImportOptions()).toList()

        assertThat(repository.categories.single().color).isEqualTo(1)
        assertThat(repository.songs.single().lyrics.single().text).isEqualTo("a")
        assertThat(repository.setlists).hasSize(1)
    }

    @Test
    fun replacesExistingEntriesInPlaceWhenAsked() = runTest {
        val repository = InMemoryRepository(UnconfinedTestDispatcher(testScheduler))
        repository.importData(data(1, "a"), ImportOptions()).toList()
        val songId = repository.songs.single().id

        repository.importData(data(2, "b"), ImportOptions(replaceOnConflict = true)).toList()

        assertThat(repository.categories.single().color).isEqualTo(2)
        assertThat(repository.songs.single().id).isEqualTo(songId)
        assertThat(repository.songs.single().lyrics.single().text).isEqualTo("b")
        assertThat(repository.setlists).hasSize(1)
    }

    @Test
    fun importsSongsWithCategoriesInTheOfferedColors() = runTest {
        val repository = InMemoryRepository(UnconfinedTestDispatcher(testScheduler))
        val song = SongDto("Song", mapOf("Verse" to "a"), listOf("Verse"), "Hymn")

        repository.importSongs(setOf(song), ImportOptions(colors = intArrayOf(7))).toList()

        assertThat(repository.categories.single().color).isEqualTo(7)
        assertThat(repository.songs.single().category?.name).isEqualTo("Hymn")
    }
}
