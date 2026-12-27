package dev.thomas_kiljanczyk.lyriccast.common.tests

import com.google.common.truth.Truth.assertThat
import dev.thomas_kiljanczyk.lyriccast.common.helpers.FileHelper
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipInputStream
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ArchiveCompatibilityTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun unzip(resource: String): Map<String, String> {
        val target = folder.newFolder()
        javaClass.getResourceAsStream("/archives/$resource")!!.use { FileHelper.unzip(it, target.path) }
        return target.walk()
            .filter { it.isFile }
            .associate { it.relativeTo(target).invariantSeparatorsPath to it.readText() }
    }

    @Test
    fun readsAnArchiveExportedByTheApp() {
        val files = unzip("app-export.zip")

        assertThat(files.keys).containsExactly("songs.json", "categories.json", "setlists.json")
        assertThat(files["songs.json"]).contains("Gęślą jaźń")
        assertThat(files["categories.json"]).isEqualTo("""[{"name":"Hymn","color":-65536}]""")
    }

    @Test
    fun readsStoredEntriesFoldersAndBothNameEncodings() {
        assertThat(unzip("third-party.zip")).containsExactly(
            "Plain", "plain",
            "Hymns/Zażółć", "utf8 name".repeat(50),
            // Byte 0x82 without the UTF-8 flag is Cp437.
            "Hymns/cp437_é", "cp437 name"
        )
    }

    @Test
    fun readsEntriesWithDataDescriptors() {
        assertThat(unzip("data-descriptor.zip")).containsExactly("streamed.txt", "streamed ".repeat(200))
    }

    @Test
    fun writtenArchivesAreStandardZip() {
        val source = folder.newFolder()
        val content = mapOf("songs.json" to "Zażółć ".repeat(1000), "empty.json" to "")
        content.forEach { (name, text) -> File(source, name).writeText(text) }
        val bytes = ByteArrayOutputStream()

        assertThat(FileHelper.zip(bytes, source.path)).isTrue()

        val read = mutableMapOf<String, String>()
        ZipInputStream(bytes.toByteArray().inputStream()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                read[entry.name] = zip.readBytes().decodeToString()
            }
        }
        assertThat(read).isEqualTo(content)
    }
}
