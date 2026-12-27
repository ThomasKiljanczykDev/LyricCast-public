package dev.thomas_kiljanczyk.lyriccast.core.data_test.repository

import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SongsRepository
import dev.thomas_kiljanczyk.lyriccast.core.model.Song
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class, priority = 1)
class SongsRepositoryFakeImpl : SongsRepository {
    private val songs = mutableListOf<Song>()
    private val songFlow = MutableStateFlow(songs.toList())

    override fun getAllSongs(): Flow<List<Song>> {
        return songFlow
    }

    override suspend fun getSong(id: UUID): Song? {
        return songs.firstOrNull { it.id == id }
    }

    override suspend fun upsertSong(song: Song) {
        val existingSong = songs.find { it.id == song.id }
        if (existingSong != null) {
            songs.remove(existingSong)
        }

        songs += song
        songFlow.emit(songs.toList())
    }

    override suspend fun deleteSongs(songIds: Collection<UUID>) {
        songs.removeIf { it.id in songIds }
        songFlow.emit(songs.toList())
    }
}
