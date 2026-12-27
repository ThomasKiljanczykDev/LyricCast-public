package dev.thomas_kiljanczyk.lyriccast.core.sync

import com.google.common.truth.Truth.assertThat
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.DataTransferRepository
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.DatabaseTransferData
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.ImportProgress
import dev.thomas_kiljanczyk.lyriccast.core.model.ImportOptions
import dev.thomas_kiljanczyk.lyriccast.core.sync.use_case.ImportDataUseCase
import dev.thomas_kiljanczyk.lyriccast.datatransfer.enums.ImportFormat
import dev.thomas_kiljanczyk.lyriccast.datatransfer.models.CategoryDto
import dev.thomas_kiljanczyk.lyriccast.datatransfer.models.SetlistDto
import dev.thomas_kiljanczyk.lyriccast.datatransfer.models.SongDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ImportDataUseCaseTest {

    @get:Rule
    val folder = TemporaryFolder()

    private class RecordingRepository : DataTransferRepository {
        var imported: DatabaseTransferData? = null

        override suspend fun importData(data: DatabaseTransferData, options: ImportOptions): Flow<ImportProgress> {
            imported = data
            return emptyFlow()
        }

        override suspend fun clearDatabase() = error("Not used")

        override suspend fun importSongs(songDtoSet: Set<SongDto>, options: ImportOptions) = error("Not used")

        override suspend fun getDatabaseTransferData() = error("Not used")
    }

    @Test
    fun readsAnArchiveExportedByTheApp() = runTest {
        val repository = RecordingRepository()
        val useCase = ImportDataUseCase(repository, UnconfinedTestDispatcher(testScheduler))

        javaClass.getResourceAsStream("/archives/app-export.zip")!!.use { input ->
            useCase(folder.newFolder().path, input, ImportFormat.LYRIC_CAST, ImportOptions())!!.collect()
        }

        val data = repository.imported!!
        assertThat(data.categoryDtos).containsExactly(CategoryDto("Hymn", -65536))
        assertThat(data.setlistDtos).containsExactly(SetlistDto("Sunday", listOf("Plain", "Zażółć", "Plain")))
        assertThat(data.songDtos!!.map { it.title }).containsExactly("Zażółć", "Plain").inOrder()
        assertThat(data.songDtos!!.first().lyrics).containsExactly("Verse", "Gęślą jaźń", "Chorus", "Line 1\nLine 2")
        assertThat(data.songDtos!!.first().presentation).containsExactly("Verse", "Chorus", "Verse").inOrder()
        assertThat(data.songDtos!!.first().category).isEqualTo("Hymn")
        assertThat(data.songDtos!!.last().category).isNull()
    }
}
