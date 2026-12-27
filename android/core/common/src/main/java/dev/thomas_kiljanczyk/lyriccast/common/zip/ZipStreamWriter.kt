package dev.thomas_kiljanczyk.lyriccast.common.zip

import kotlinx.io.IOException
import kotlinx.io.RawSink
import kotlinx.io.Sink
import kotlinx.io.buffered
import kotlinx.io.writeIntLe
import kotlinx.io.writeShortLe

/**
 * Writes a ZIP archive: deflated entries with their sizes and CRC in the local header, UTF-8 names,
 * and a central directory on [close]. No ZIP64, so an archive or an entry stays under 4 GiB.
 */
class ZipStreamWriter(sink: RawSink) : AutoCloseable {
    private val output: Sink = sink.buffered()
    private val directory = mutableListOf<DirectoryRecord>()
    private var offset = 0L
    private var closed = false

    fun putEntry(name: String, content: ByteArray) {
        check(!closed) { "Archive is closed" }
        if (directory.size >= MAX_ENTRIES || content.size.toLong() >= MAX_SIZE) {
            throw IOException("Entry '$name' does not fit a non-ZIP64 archive")
        }

        val nameBytes = name.encodeToByteArray()
        val crc = Crc32().also { it.update(content) }.value
        val compressed = deflateRaw(content)
        val record = DirectoryRecord(nameBytes, crc, compressed.size, content.size, offset, METHOD_DEFLATED)

        writeLocalHeader(record)
        output.write(compressed)
        append(record, compressed.size.toLong())
    }

    private fun writeLocalHeader(record: DirectoryRecord) {
        output.writeIntLe(LOCAL_HEADER_SIGNATURE)
        output.writeShortLe(VERSION)
        output.writeShortLe(UTF8_FLAG.toShort())
        output.writeShortLe(record.method.toShort())
        output.writeShortLe(DOS_TIME)
        output.writeShortLe(DOS_DATE)
        output.writeIntLe(record.crc)
        output.writeIntLe(record.compressedSize)
        output.writeIntLe(record.size)
        output.writeShortLe(record.name.size.toShort())
        output.writeShortLe(0)
        output.write(record.name)
    }

    private fun append(record: DirectoryRecord, storedBytes: Long) {
        offset += LOCAL_HEADER_BYTES + record.name.size + storedBytes
        if (offset >= MAX_SIZE) {
            throw IOException("Archive does not fit a non-ZIP64 archive")
        }
        directory += record
    }

    fun flush() {
        output.flush()
    }

    override fun close() {
        if (closed) {
            return
        }
        closed = true

        val directoryStart = offset
        var directorySize = 0
        for (record in directory) {
            output.writeIntLe(DIRECTORY_SIGNATURE)
            output.writeShortLe(VERSION)
            output.writeShortLe(VERSION)
            output.writeShortLe(UTF8_FLAG.toShort())
            output.writeShortLe(record.method.toShort())
            output.writeShortLe(DOS_TIME)
            output.writeShortLe(DOS_DATE)
            output.writeIntLe(record.crc)
            output.writeIntLe(record.compressedSize)
            output.writeIntLe(record.size)
            output.writeShortLe(record.name.size.toShort())
            output.writeShortLe(0)
            output.writeShortLe(0)
            output.writeShortLe(0)
            output.writeShortLe(0)
            output.writeIntLe(0)
            output.writeIntLe(record.localHeaderOffset.toInt())
            output.write(record.name)
            directorySize += DIRECTORY_RECORD_BYTES + record.name.size
        }

        output.writeIntLe(END_SIGNATURE)
        output.writeShortLe(0)
        output.writeShortLe(0)
        output.writeShortLe(directory.size.toShort())
        output.writeShortLe(directory.size.toShort())
        output.writeIntLe(directorySize)
        output.writeIntLe(directoryStart.toInt())
        output.writeShortLe(0)
        output.close()
    }

    private class DirectoryRecord(
        val name: ByteArray,
        val crc: Int,
        val compressedSize: Int,
        val size: Int,
        val localHeaderOffset: Long,
        val method: Int
    )

    private companion object {
        private const val LOCAL_HEADER_SIGNATURE = 0x04034B50
        private const val DIRECTORY_SIGNATURE = 0x02014B50
        private const val END_SIGNATURE = 0x06054B50
        private const val LOCAL_HEADER_BYTES = 30
        private const val DIRECTORY_RECORD_BYTES = 46
        private const val VERSION: Short = 20
        private const val UTF8_FLAG = 1 shl 11
        private const val METHOD_DEFLATED = 8
        private const val DOS_TIME: Short = 0
        private const val DOS_DATE: Short = 0x21
        private const val MAX_ENTRIES = 0xFFFF
        private const val MAX_SIZE = 0xFFFFFFFFL
    }
}
