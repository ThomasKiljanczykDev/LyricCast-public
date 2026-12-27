package dev.thomas_kiljanczyk.lyriccast.common.helpers

import dev.thomas_kiljanczyk.lyriccast.common.logging.Logger
import dev.thomas_kiljanczyk.lyriccast.common.zip.ZipStreamReader
import dev.thomas_kiljanczyk.lyriccast.common.zip.ZipStreamWriter
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import kotlinx.io.asSink
import kotlinx.io.asSource

object FileHelper {
    private val logger = Logger("FileHelper")

    fun unzip(inputStream: InputStream, targetLocation: String) {
        logger.fine("Unzipping stream to '$targetLocation'")

        val target = File(targetLocation)
        createDirectory(target)
        ZipStreamReader(inputStream.asSource()).use { reader ->
            while (true) {
                val entry = reader.nextEntry() ?: break
                val file = resolveInside(target, entry.name)

                if (entry.isDirectory) {
                    createDirectory(file)
                } else {
                    file.parentFile?.let(::createDirectory)
                    file.outputStream().use { reader.copyEntryTo(it.asSink()) }
                    logger.fine("Unzipped file at ${file.path}")
                }
            }
        }
    }

    // Entry names are untrusted.
    private fun resolveInside(target: File, name: String): File {
        val file = File(target, name).canonicalFile
        if (!file.path.startsWith(target.canonicalPath + File.separator)) {
            throw IOException("ZIP entry '$name' escapes the target directory")
        }
        return file
    }

    fun zip(outputStream: OutputStream, sourceLocation: String): Boolean {
        logger.fine("Zipping files from '$sourceLocation'")
        val source = File(sourceLocation)
        createDirectory(source)

        if (source.listFiles() == null) {
            return false
        }

        ZipStreamWriter(outputStream.asSink()).use { writer ->
            source.walk().filter { it.isFile }.forEach { file ->
                writer.putEntry(file.relativeTo(source).invariantSeparatorsPath, file.readBytes())
            }
        }
        return true
    }

    private fun createDirectory(directory: File) {
        if (!directory.isDirectory && !directory.mkdirs()) {
            logger.fine("'${directory.path}' directory creation failed")
        }
    }
}
