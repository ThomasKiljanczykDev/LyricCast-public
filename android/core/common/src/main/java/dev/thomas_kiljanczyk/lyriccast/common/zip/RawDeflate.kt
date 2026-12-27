package dev.thomas_kiljanczyk.lyriccast.common.zip

import java.io.ByteArrayOutputStream
import java.util.zip.Deflater
import java.util.zip.DeflaterOutputStream

/** Raw DEFLATE (RFC 1951, no zlib header) at the default compression level. */
internal fun deflateRaw(content: ByteArray): ByteArray {
    val compressed = ByteArrayOutputStream()
    val deflater = Deflater(Deflater.DEFAULT_COMPRESSION, true)
    try {
        DeflaterOutputStream(compressed, deflater).use { it.write(content) }
    } finally {
        deflater.end()
    }
    return compressed.toByteArray()
}
