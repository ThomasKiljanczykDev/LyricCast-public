package dev.thomas_kiljanczyk.lyriccast.common.tests

import dev.thomas_kiljanczyk.lyriccast.common.extensions.normalize
import kotlin.test.Test
import kotlin.test.assertEquals

class StringsExtensionsTest {

    @Test
    fun lowercaseStringIsNormalized() {
        assertEquals("zazolc gesla jazn", "zażółć gęślą jaźń".normalize())
    }

    @Test
    fun uppercaseStringIsNormalized() {
        assertEquals("ZAZOLC GESLA JAZN", "ZAŻÓŁĆ GĘŚLĄ JAŹŃ".normalize())
    }

    @Test
    fun mixedCaseStringIsNormalized() {
        assertEquals("ZazoLC GeSLA JaZn", "ZażóŁĆ GęŚLĄ JaŹń".normalize())
    }
}
