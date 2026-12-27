package dev.thomas_kiljanczyk.lyriccast.common.zip

import kotlinx.io.Buffer
import kotlinx.io.IOException
import kotlinx.io.RawSink
import kotlinx.io.RawSource
import kotlinx.io.Source
import kotlinx.io.buffered
import kotlinx.io.readByteArray
import kotlinx.io.readIntLe
import kotlinx.io.readShortLe
import kotlinx.io.readTo

class ZipEntryHeader(val name: String, val isDirectory: Boolean)

/**
 * Reads a ZIP archive front to back from a plain stream: local headers in order, no central directory.
 * Memory use is a fixed window. Stored entries need their size in the local header; ZIP64 and encryption are rejected.
 */
class ZipStreamReader(source: RawSource) : AutoCloseable {
    private val source: Source = source.buffered()
    private var current: LocalEntry? = null
    private var ended = false

    fun nextEntry(): ZipEntryHeader? {
        current?.let(::skipRemainder)
        current = null
        if (ended) {
            return null
        }
        val entry = readLocalHeader()
        if (entry == null) {
            ended = true
            return null
        }
        current = entry
        return ZipEntryHeader(entry.name, entry.name.endsWith('/'))
    }

    /** Reads and verifies the current entry; bytes past [maxBytes] are checked but not kept. */
    fun readEntry(maxBytes: Int = Int.MAX_VALUE): ByteArray {
        val kept = Buffer()
        stream(currentEntry()) { bytes, offset, length ->
            val room = maxBytes - kept.size
            if (room > 0) {
                kept.write(bytes, offset, offset + minOf(length.toLong(), room).toInt())
            }
        }
        return kept.readByteArray()
    }

    /** Streams and verifies the current entry into [sink] without holding more than a window of it. */
    fun copyEntryTo(sink: RawSink) {
        val chunk = Buffer()
        stream(currentEntry()) { bytes, offset, length ->
            chunk.write(bytes, offset, offset + length)
            sink.write(chunk, chunk.size)
        }
    }

    override fun close() {
        source.close()
    }

    private fun fail(message: String): Nothing = throw IOException(message)

    private fun currentEntry(): LocalEntry {
        val entry = checkNotNull(current) { "No current entry" }
        check(entry.state == State.UNREAD) { "Entry '${entry.name}' was already read" }
        return entry
    }

    private fun readLocalHeader(): LocalEntry? {
        if (!source.request(Int.SIZE_BYTES.toLong()) || source.readIntLe() != LOCAL_HEADER_SIGNATURE) {
            return null
        }
        source.skip(VERSION_BYTES.toLong())
        val flags = source.readShortLe().toInt() and SHORT_MASK
        val method = source.readShortLe().toInt() and SHORT_MASK
        source.skip(TIME_AND_DATE_BYTES.toLong())
        val crc = source.readIntLe()
        val compressedSize = source.readIntLe().toLong() and UINT_MASK
        val size = source.readIntLe().toLong() and UINT_MASK
        val nameLength = source.readShortLe().toInt() and SHORT_MASK
        val extraLength = source.readShortLe().toInt() and SHORT_MASK
        val nameBytes = source.readByteArray(nameLength)
        val extra = source.readByteArray(extraLength)

        val name = decodeZipName(nameBytes, flags)
        val hasDescriptor = flags and DESCRIPTOR_FLAG != 0
        when {
            flags and ENCRYPTED_FLAG != 0 -> fail("Encrypted ZIP entry '$name' is not supported")

            compressedSize == UINT_MASK || size == UINT_MASK || hasZip64Field(extra) ->
                fail("ZIP64 archives are not supported")

            hasDescriptor && method == METHOD_STORED ->
                fail("Stored ZIP entry '$name' with a data descriptor is not supported")
        }
        return LocalEntry(name, method, hasDescriptor, crc, compressedSize, size)
    }

    private fun hasZip64Field(extra: ByteArray): Boolean {
        var position = 0
        while (position + EXTRA_HEADER_BYTES <= extra.size) {
            val id = extra.unsignedShort(position)
            if (id == ZIP64_EXTRA_ID) {
                return true
            }
            position += EXTRA_HEADER_BYTES + extra.unsignedShort(position + 2)
        }
        return false
    }

    private fun skipRemainder(entry: LocalEntry) {
        when {
            entry.state == State.DONE -> Unit

            entry.hasDescriptor -> stream(entry) { _, _, _ -> }

            else -> {
                source.skip(entry.compressedSize - entry.consumed)
                entry.state = State.DONE
            }
        }
    }

    private fun stream(entry: LocalEntry, consumer: (ByteArray, Int, Int) -> Unit) {
        val crc = Crc32()
        var produced = 0L
        val tracking = { bytes: ByteArray, offset: Int, length: Int ->
            crc.update(bytes, offset, length)
            produced += length
            consumer(bytes, offset, length)
        }

        when (entry.method) {
            METHOD_STORED -> copyStored(entry, tracking)

            METHOD_DEFLATED -> {
                val inflate = InflatingReader(source, tracking)
                inflate.run()
                entry.consumed = inflate.bytesRead
            }

            else -> fail("Unsupported compression method ${entry.method} in '${entry.name}'")
        }

        verify(entry, crc.value, produced)
        entry.state = State.DONE
    }

    private fun copyStored(entry: LocalEntry, consumer: (ByteArray, Int, Int) -> Unit) {
        val buffer = ByteArray(STORED_CHUNK_BYTES)
        while (entry.consumed < entry.compressedSize) {
            val chunk = minOf(entry.compressedSize - entry.consumed, buffer.size.toLong()).toInt()
            source.readTo(buffer, 0, chunk)
            entry.consumed += chunk
            consumer(buffer, 0, chunk)
        }
    }

    private fun verify(entry: LocalEntry, crc: Int, produced: Long) {
        var expectedCrc = entry.crc
        var expectedCompressed = entry.compressedSize
        var expectedSize = entry.size
        if (entry.hasDescriptor) {
            var first = source.readIntLe()
            if (first == DESCRIPTOR_SIGNATURE) {
                first = source.readIntLe()
            }
            expectedCrc = first
            expectedCompressed = source.readIntLe().toLong() and UINT_MASK
            expectedSize = source.readIntLe().toLong() and UINT_MASK
        }
        if (crc != expectedCrc) {
            fail("CRC check failed for '${entry.name}'")
        }
        if (produced != expectedSize || entry.consumed != expectedCompressed) {
            fail("Size mismatch in '${entry.name}'")
        }
    }

    private enum class State { UNREAD, DONE }

    private class LocalEntry(
        val name: String,
        val method: Int,
        val hasDescriptor: Boolean,
        val crc: Int,
        val compressedSize: Long,
        val size: Long
    ) {
        var state = State.UNREAD
        var consumed = 0L
    }

    private companion object {
        const val LOCAL_HEADER_SIGNATURE = 0x04034B50
        const val DESCRIPTOR_SIGNATURE = 0x08074B50
        const val VERSION_BYTES = 2
        const val TIME_AND_DATE_BYTES = 4
        const val ENCRYPTED_FLAG = 1
        const val DESCRIPTOR_FLAG = 1 shl 3
        const val METHOD_STORED = 0
        const val METHOD_DEFLATED = 8
        const val UINT_MASK = 0xFFFFFFFFL
        const val SHORT_MASK = 0xFFFF
        const val BYTE_MASK = 0xFF
        const val EXTRA_HEADER_BYTES = 4
        const val ZIP64_EXTRA_ID = 1
        const val STORED_CHUNK_BYTES = 8192

        fun ByteArray.unsignedShort(offset: Int): Int =
            (this[offset].toInt() and BYTE_MASK) or ((this[offset + 1].toInt() and BYTE_MASK) shl Byte.SIZE_BITS)
    }
}
