package dev.thomas_kiljanczyk.lyriccast.common.zip

import kotlinx.io.EOFException
import kotlinx.io.IOException
import kotlinx.io.Source

/**
 * Inflates one raw DEFLATE stream from [source]. Input is looked at through a peek and only the bytes
 * the inflater used are consumed, so what follows the stream (a data descriptor, the next local
 * header) stays in [source]. Output goes to [consumer] in chunks of at most [OUTPUT_BYTES].
 */
internal class InflatingReader(
    private val source: Source,
    private val consumer: (ByteArray, Int, Int) -> Unit
) {
    var bytesRead = 0L
        private set

    fun run() {
        val inflater = createRawInflater()
        try {
            val input = ByteArray(INPUT_BYTES)
            val output = ByteArray(OUTPUT_BYTES)
            while (!inflater.isFinished) {
                val fed = source.peek().readAtMostTo(input, 0, input.size)
                if (fed < 0) {
                    throw EOFException("Truncated DEFLATE stream")
                }
                inflater.setInput(input, 0, fed)
                drain(inflater, output)
                val used = fed - inflater.remaining
                source.skip(used.toLong())
                bytesRead += used
            }
        } finally {
            inflater.close()
        }
    }

    private fun drain(inflater: RawInflater, output: ByteArray) {
        while (!inflater.isFinished) {
            val produced = inflater.inflate(output, 0, output.size)
            if (produced > 0) {
                consumer(output, 0, produced)
            } else if (inflater.remaining == 0) {
                return
            } else if (!inflater.isFinished) {
                throw IOException("Corrupt DEFLATE stream")
            }
        }
    }

    private companion object {
        const val INPUT_BYTES = 16 * 1024
        const val OUTPUT_BYTES = 32 * 1024
    }
}
