package dev.thomas_kiljanczyk.lyriccast.core.database.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import dev.thomas_kiljanczyk.lyriccast.core.database.model.LyricsSectionEntity
import dev.thomas_kiljanczyk.lyriccast.core.database.model.SongEntity
import dev.thomas_kiljanczyk.lyriccast.core.database.model.SongWithLyricsAndCategory
import kotlin.uuid.Uuid
import kotlinx.coroutines.flow.Flow

// SQLite caps the number of bound query parameters (~999); chunk well below that limit.
private const val DELETE_CHUNK_SIZE = 500

@Dao
interface SongDao {
    @Transaction
    @Query("SELECT * FROM songs ORDER BY title")
    fun getAllSongs(): Flow<List<SongWithLyricsAndCategory>>

    @Transaction
    @Query("SELECT * FROM songs WHERE id = :id")
    suspend fun getSong(id: Uuid): SongWithLyricsAndCategory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: SongEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(songs: List<SongEntity>)

    @Update
    suspend fun updateSong(song: SongEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLyricsSections(sections: List<LyricsSectionEntity>)

    @Query("DELETE FROM lyrics_sections WHERE songId = :songId")
    suspend fun deleteLyricsSectionsForSong(songId: Uuid)

    @Query("DELETE FROM lyrics_sections WHERE songId IN (:songIds)")
    suspend fun deleteLyricsSectionsForSongs(songIds: Collection<Uuid>)

    @Query("DELETE FROM lyrics_sections")
    suspend fun deleteAllLyricsSections()

    @Transaction
    suspend fun upsertSongWithLyrics(song: SongEntity, lyricsSections: List<LyricsSectionEntity>) {
        insertSong(song)
        deleteLyricsSectionsForSong(song.id)
        insertLyricsSections(lyricsSections)
    }

    @Transaction
    suspend fun upsertSongsWithLyrics(songsWithLyrics: Map<SongEntity, List<LyricsSectionEntity>>) {
        insertSongs(songsWithLyrics.keys.toList())

        val songIds = songsWithLyrics.keys.map { it.id }
        if (songIds.isNotEmpty()) {
            songIds.chunked(DELETE_CHUNK_SIZE).forEach { songIdsChunk ->
                deleteLyricsSectionsForSongs(songIdsChunk)
            }
        }

        val allLyricsSections = songsWithLyrics.values.flatten()
        if (allLyricsSections.isNotEmpty()) {
            insertLyricsSections(allLyricsSections)
        }
    }

    @Query("DELETE FROM songs WHERE id IN (:songIds)")
    suspend fun deleteSongs(songIds: Collection<Uuid>)

    @Query("DELETE FROM songs")
    suspend fun deleteAllSongs()

    @Delete
    suspend fun deleteSong(song: SongEntity)
}
