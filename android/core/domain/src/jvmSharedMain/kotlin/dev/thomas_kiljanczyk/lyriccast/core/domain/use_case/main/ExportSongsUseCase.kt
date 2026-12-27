package dev.thomas_kiljanczyk.lyriccast.core.domain.use_case.main

import dev.thomas_kiljanczyk.lyriccast.common.di.Dispatcher
import dev.thomas_kiljanczyk.lyriccast.common.di.LyricCastDispatchers
import dev.thomas_kiljanczyk.lyriccast.common.helpers.FileHelper
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.DatabaseTransferData
import dev.thomas_kiljanczyk.lyriccast.core.domain.resources.Res
import dev.thomas_kiljanczyk.lyriccast.core.domain.resources.main_activity_export_deleting_temp
import dev.thomas_kiljanczyk.lyriccast.core.domain.resources.main_activity_export_preparing_data
import dev.thomas_kiljanczyk.lyriccast.core.domain.resources.main_activity_export_saving_json
import dev.thomas_kiljanczyk.lyriccast.core.domain.resources.main_activity_export_saving_zip
import dev.thomas_kiljanczyk.lyriccast.core.model.SongItem
import dev.thomas_kiljanczyk.lyriccast.datatransfer.models.CategoryDto
import dev.thomas_kiljanczyk.lyriccast.datatransfer.models.SongDto
import dev.zacsweers.metro.Inject
import java.io.File
import java.io.OutputStream
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.StringResource

@Inject
class ExportSongsUseCase(
    @param:Dispatcher(LyricCastDispatchers.IO) private val ioDispatcher: CoroutineDispatcher
) {
    operator fun invoke(
        cacheDir: String,
        outputStream: OutputStream,
        selectedSongs: List<SongItem>
    ): Flow<StringResource> = flow {
        val exportDir = File(cacheDir, ".export")
        exportDir.deleteRecursively()
        exportDir.mkdirs()

        emit(Res.string.main_activity_export_preparing_data)

        val transferData = DatabaseTransferData(
            songDtos = selectedSongs.map { songItem ->
                SongDto(
                    title = songItem.title,
                    lyrics = songItem.lyricsMap,
                    presentation = songItem.presentation,
                    category = songItem.category?.name
                )
            },
            categoryDtos = selectedSongs.mapNotNull { it.category }.distinctBy { it.id }
                .map { category ->
                    CategoryDto(
                        name = category.name,
                        color = category.color
                    )
                },
            setlistDtos = null
        )

        emit(Res.string.main_activity_export_saving_json)
        val songsString = Json.encodeToString(transferData.songDtos?.toList() ?: emptyList())
        val categoriesString =
            Json.encodeToString(transferData.categoryDtos?.toList() ?: emptyList())

        File(exportDir, "songs.json").writeText(songsString)
        File(exportDir, "categories.json").writeText(categoriesString)

        emit(Res.string.main_activity_export_saving_zip)
        FileHelper.zip(outputStream, exportDir.path)

        emit(Res.string.main_activity_export_deleting_temp)
        exportDir.deleteRecursively()
    }.flowOn(ioDispatcher)
}
