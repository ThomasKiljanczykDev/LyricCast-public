package dev.thomas_kiljanczyk.lyriccast.core.sync.use_case

import dev.thomas_kiljanczyk.lyriccast.common.di.Dispatcher
import dev.thomas_kiljanczyk.lyriccast.common.di.LyricCastDispatchers
import dev.thomas_kiljanczyk.lyriccast.common.helpers.FileHelper
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.DataTransferRepository
import dev.thomas_kiljanczyk.lyriccast.core.sync.resources.Res
import dev.thomas_kiljanczyk.lyriccast.core.sync.resources.export_cleaning_temp
import dev.thomas_kiljanczyk.lyriccast.core.sync.resources.export_creating_zip
import dev.thomas_kiljanczyk.lyriccast.core.sync.resources.export_saving_json
import dev.zacsweers.metro.Inject
import java.io.File
import java.io.OutputStream
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.StringResource

@Inject
class ExportDataUseCase(
    private val dataTransferRepository: DataTransferRepository,
    @param:Dispatcher(LyricCastDispatchers.IO) private val ioDispatcher: CoroutineDispatcher
) {
    /**
     * Exports all data to a ZIP file.
     *
     * @param outputStream The output stream to write the exported ZIP file to
     */
    operator fun invoke(
        cacheDir: String,
        outputStream: OutputStream
    ): Flow<StringResource> = flow {
        val exportData =
            withContext(ioDispatcher) { dataTransferRepository.getDatabaseTransferData() }

        val exportDir = File(cacheDir, ".export")
        withContext(ioDispatcher) {
            exportDir.deleteRecursively()
            exportDir.mkdirs()
        }

        try {
            emit(Res.string.export_saving_json)

            withContext(ioDispatcher) {
                val songsString = Json.encodeToString(exportData.songDtos)
                val categoriesString = Json.encodeToString(exportData.categoryDtos)
                val setlistsString = Json.encodeToString(exportData.setlistDtos)

                File(exportDir, "songs.json").writeText(songsString)
                File(exportDir, "categories.json").writeText(categoriesString)
                File(exportDir, "setlists.json").writeText(setlistsString)
            }

            emit(Res.string.export_creating_zip)

            withContext(ioDispatcher) {
                FileHelper.zip(outputStream, exportDir.path)
            }

            emit(Res.string.export_cleaning_temp)
        } finally {
            exportDir.deleteRecursively()
        }
    }
}
