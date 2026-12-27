package dev.thomas_kiljanczyk.lyriccast.core.navigation

import androidx.navigation3.runtime.NavKey
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class NavigatorTest {
    private data class Key(val name: String) : NavKey

    private val root = Key("root")
    private val first = Key("first")
    private val second = Key("second")

    private fun navigator(vararg keys: NavKey) = Navigator(mutableListOf(*keys))

    @Test
    fun pushDoesNotStackTheTopKeyTwice() {
        val navigator = navigator(root)

        navigator.push(first)
        navigator.push(first)

        assertThat(navigator.backStack).containsExactly(root, first).inOrder()
    }

    @Test
    fun popKeepsTheRoot() {
        val navigator = navigator(root, first)

        navigator.pop()
        navigator.pop()

        assertThat(navigator.backStack).containsExactly(root)
    }

    @Test
    fun popToRemovesEverythingAboveTheKey() {
        val navigator = navigator(root, first, second)

        navigator.popTo(root)

        assertThat(navigator.backStack).containsExactly(root)
    }

    @Test
    fun popToAnAbsentKeyChangesNothing() {
        val navigator = navigator(root, first)

        navigator.popTo(second)

        assertThat(navigator.backStack).containsExactly(root, first).inOrder()
    }

    @Test
    fun replaceAllSwapsTheStack() {
        val navigator = navigator(root, first)

        navigator.replaceAll(listOf(second))

        assertThat(navigator.backStack).containsExactly(second)
    }
}
