package dev.thomas_kiljanczyk.lyriccast.common.zip

/** Raw DEFLATE (RFC 1951, no zlib header) over the platform zlib. */
internal interface RawInflater {
    /** Input bytes handed over and not yet consumed. */
    val remaining: Int

    val isFinished: Boolean

    fun setInput(bytes: ByteArray, offset: Int, length: Int)

    /** @return Bytes written to [output]; 0 when more input is needed or the stream ended. */
    fun inflate(output: ByteArray, offset: Int, length: Int): Int

    fun close()
}

internal expect fun createRawInflater(): RawInflater

/** Raw DEFLATE at the default compression level. */
internal expect fun deflateRaw(content: ByteArray): ByteArray
