package dev.thomas_kiljanczyk.lyriccast.core.database

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith

/** `lyriccast_v1.db` was written by Room 2 on the framework SQLite, as installed versions have it. */
@RunWith(AndroidJUnit4::class)
class ExistingDatabaseTest {

    @Test
    fun opensWithItsRowsIntact() = runBlocking<Unit> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val name = "existing_database_test"
        context.deleteDatabase(name)
        val file = context.getDatabasePath(name)
        file.parentFile!!.mkdirs()
        InstrumentationRegistry.getInstrumentation().context.assets.open("lyriccast_v1.db").use { input ->
            file.outputStream().use { input.copyTo(it) }
        }

        val database = openDatabase(context, name)
        val song = database.songDao().getAllSongs().first().single().toGenericModel()
        val setlist = database.setlistDao().getAllSetlists().first().single()

        assertThat(song.title).isEqualTo("Zażółć")
        assertThat(song.lyricsList).containsExactly("Gęślą", "Gęślą").inOrder()
        assertThat(song.category!!.name).isEqualTo("Hymn")
        assertThat(setlist.name).isEqualTo("Sunday")
        assertThat(database.setlistDao().getSongsForSetlist(setlist.id)).hasSize(2)

        database.close()
        context.deleteDatabase(name)
    }
}
