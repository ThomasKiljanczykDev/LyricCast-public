package dev.thomas_kiljanczyk.lyriccast.common.tests

import com.google.common.truth.Truth.assertThat
import dev.thomas_kiljanczyk.lyriccast.common.extensions.normalize
import java.security.MessageDigest
import org.junit.Test

/** Search matches on stripped text, so the mapping must not drift for Latin scripts. */
class AccentStrippingTest {

    // Blocks whose decompositions are frozen across the JDK Unicode versions in use.
    private val ranges = listOf(0x0000..0x024F, 0x0300..0x036F, 0x1E00..0x1EFF, 0x2000..0x206F)

    @Test
    fun everyLatinCharacterStripsAsBefore() {
        val mapping = ranges.flatMap { it }.joinToString("\n") { it.toChar().toString().normalize() }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(mapping.toByteArray())
            .joinToString("") { "%02x".format(it) }

        assertThat(digest).isEqualTo("ffdb5dbeb787a4e0507eb1f8c6e119a740ac5bc2b3ad903acdaf5332de5797d2")
    }
}
