package dev.thomas_kiljanczyk.lyriccast.common.zip

import java.util.zip.DataFormatException
import java.util.zip.Inflater
import kotlinx.io.IOException

internal actual fun createRawInflater(): RawInflater = JvmRawInflater()

private class JvmRawInflater : RawInflater {
    private val inflater = Inflater(true)

    override val remaining: Int get() = inflater.remaining

    override val isFinished: Boolean get() = inflater.finished()

    override fun setInput(bytes: ByteArray, offset: Int, length: Int) {
        inflater.setInput(bytes, offset, length)
    }

    override fun inflate(output: ByteArray, offset: Int, length: Int): Int = try {
        inflater.inflate(output, offset, length)
    } catch (e: DataFormatException) {
        throw IOException(e.message ?: "Corrupt DEFLATE stream", e)
    }

    override fun close() {
        inflater.end()
    }
}
