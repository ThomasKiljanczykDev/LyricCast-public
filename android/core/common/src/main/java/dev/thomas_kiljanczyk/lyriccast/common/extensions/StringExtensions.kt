package dev.thomas_kiljanczyk.lyriccast.common.extensions

import java.text.Normalizer

// The letters NFKD leaves whole because they are not a base letter plus a mark.
private val unstrippedLetters = mapOf(
    'Ł' to 'L', 'ł' to 'l',
    'Đ' to 'D', 'đ' to 'd',
    'Ɨ' to 'I', 'ɨ' to 'i', 'ᵻ' to 'I', 'ᶤ' to 'i', 'ᶧ' to 'I',
    'Ʉ' to 'U', 'ʉ' to 'u', 'ᵾ' to 'U', 'ᶶ' to 'u',
    'Ŧ' to 'T', 'ŧ' to 't'
)

private const val COMBINING_MARKS_START = '\u0300'
private const val COMBINING_MARKS_END = '\u036F'

/** Strips accents, for matching. */
fun String.normalize(): String {
    if (isEmpty()) {
        return this
    }
    val stripped = buildString(length) {
        for (char in Normalizer.normalize(this@normalize, Normalizer.Form.NFKD)) {
            val letter = unstrippedLetters[char] ?: char
            if (letter !in COMBINING_MARKS_START..COMBINING_MARKS_END) {
                append(letter)
            }
        }
    }
    return Normalizer.normalize(stripped, Normalizer.Form.NFC)
}
