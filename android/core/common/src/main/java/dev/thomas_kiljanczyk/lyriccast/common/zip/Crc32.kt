package dev.thomas_kiljanczyk.lyriccast.common.zip

internal class Crc32 {
    private var state = -1

    val value: Int get() = state.inv()

    fun update(bytes: ByteArray, offset: Int = 0, length: Int = bytes.size - offset) {
        var crc = state
        for (index in offset until offset + length) {
            crc = TABLE[(crc xor bytes[index].toInt()) and BYTE_MASK] xor (crc ushr Byte.SIZE_BITS)
        }
        state = crc
    }

    private companion object {
        const val POLYNOMIAL = 0xEDB88320.toInt()
        const val BYTE_MASK = 0xFF
        const val TABLE_SIZE = 256

        val TABLE = IntArray(TABLE_SIZE) { index ->
            var crc = index
            repeat(Byte.SIZE_BITS) { crc = if (crc and 1 != 0) (crc ushr 1) xor POLYNOMIAL else crc ushr 1 }
            crc
        }
    }
}
