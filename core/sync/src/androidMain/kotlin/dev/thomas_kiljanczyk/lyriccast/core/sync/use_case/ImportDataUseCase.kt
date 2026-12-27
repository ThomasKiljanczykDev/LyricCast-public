package dev.thomas_kiljanczyk.lyriccast.core.sync.use_case

import dev.thomas_kiljanczyk.lyriccast.common.di.Dispatcher
import dev.thomas_kiljanczyk.lyriccast.common.di.LyricCastDispatchers
import dev.thomas_kiljanczyk.lyriccast.common.helpers.FileHelper
import dev.thomas_kiljanczyk.lyriccast.common.logging.Logger
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.DataTransferRepository
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.DatabaseTransferData
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.messageRes
import dev.thomas_kiljanczyk.lyriccast.core.model.ImportOptions
import dev.thomas_kiljanczyk.lyriccast.core.model.UiText
import dev.thomas_kiljanczyk.lyriccast.datatransfer.enums.ImportFormat
import dev.thomas_kiljanczyk.lyriccast.datatransfer.enums.SongXmlParserType
import dev.thomas_kiljanczyk.lyriccast.datatransfer.factories.ImportSongXmlParserFactory
import dev.thomas_kiljanczyk.lyriccast.datatransfer.models.CategoryDto
import dev.thomas_kiljanczyk.lyriccast.datatransfer.models.SetlistDto
import dev.thomas_kiljanczyk.lyriccast.datatransfer.models.SongDto
import dev.zacsweers.metro.Inject
import java.io.File
import java.io.InputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Use case for importing data from various formats into the application.
 * Handles both LyricCast and OpenSong formats. The user always picks the format explicitly
 * through the import dialog — there is no content-sniffing/auto-detection step.
 */
@Inject
class ImportDataUseCase(
    private val dataTransferRepository: DataTransferRepository,
    @param:Dispatcher(LyricCastDispatchers.IO) private val ioDispatcher: CoroutineDispatcher
) {
    companion object {
        private val logger = Logger("ImportDataUseCase")

        /** Unknown keys must not fail an archive written by a newer build. */
        private val json = Json { ignoreUnknownKeys = true }
    }

    /**
     * Imports data from the specified format.
     *
     * @param format The format of the data being imported, as picked by the user
     * @return Flow emitting resource IDs for progress messages, or null if import fails
     */
    suspend operator fun invoke(
        cacheDir: String,
        inputStream: InputStream,
        format: ImportFormat,
        options: ImportOptions
    ): Flow<UiText>? {
        return when (format) {
            ImportFormat.LYRIC_CAST -> importLyricCast(cacheDir, inputStream, options)
            ImportFormat.OPEN_SONG -> importOpenSong(cacheDir, inputStream, options)
            else -> null
        }
    }

    private suspend fun importLyricCast(
        cacheDir: String,
        inputStream: InputStream,
        importOptions: ImportOptions
    ): Flow<UiText>? {
        val transferData: DatabaseTransferData =
            getImportData(cacheDir, inputStream) ?: return null
        return dataTransferRepository.importData(transferData, importOptions)
            .map { UiText.StringResource(it.messageRes) }
    }

    private suspend fun importOpenSong(
        cacheDir: String,
        inputStream: InputStream,
        importOptions: ImportOptions
    ): Flow<UiText>? {
        val importDir = File(cacheDir)
        val importSongXmlParser =
            ImportSongXmlParserFactory.create(importDir, SongXmlParserType.OPEN_SONG)

        val importedSongs: Set<SongDto> = try {
            importSongXmlParser.parseZip(inputStream)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            logger.error("Error while importing songs", exception)
            null
        } ?: return null

        return dataTransferRepository.importSongs(importedSongs, importOptions)
            .map { UiText.StringResource(it.messageRes) }
    }

    private suspend fun getImportData(
        cacheDir: String,
        inputStream: InputStream
    ): DatabaseTransferData? = withContext(ioDispatcher) {
        val importDir = File(cacheDir, ".import")
        importDir.deleteRecursively()
        importDir.mkdirs()

        FileHelper.unzip(inputStream, importDir.path)

        try {
            val songsJson = File(importDir, "songs.json").readText()
            val categoriesJson = File(importDir, "categories.json").readText()

            val setlistsFile = File(importDir, "setlists.json")
            val setlistsJson: String? = if (setlistsFile.exists()) {
                File(importDir, "setlists.json").readText()
            } else {
                null
            }

            val songDtos = json.decodeFromString<List<SongDto>>(songsJson)
            val categoryDtos = json.decodeFromString<List<CategoryDto>>(categoriesJson)
            val setlistDtos = setlistsJson?.let {
                json.decodeFromString<List<SetlistDto>>(it)
            }

            DatabaseTransferData(
                songDtos = songDtos,
                categoryDtos = categoryDtos,
                setlistDtos = setlistDtos
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            logger.error("Error while importing data", exception)
            null
        } finally {
            importDir.deleteRecursively()
        }
    }
}
