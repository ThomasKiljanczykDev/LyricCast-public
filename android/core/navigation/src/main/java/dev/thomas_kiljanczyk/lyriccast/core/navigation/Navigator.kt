package dev.thomas_kiljanczyk.lyriccast.core.navigation

import androidx.compose.runtime.Stable
import androidx.navigation3.runtime.NavKey

/** Operations on the single back stack of the app. The first key is the root and is never popped. */
@Stable
class Navigator(val backStack: MutableList<NavKey>) {
    /** Two equal keys would share one entry state, so a key already on top is not pushed again. */
    fun push(key: NavKey) {
        if (backStack.lastOrNull() != key) {
            backStack.add(key)
        }
    }

    fun pop() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    /** Removes what is above [key]; does nothing when [key] is absent. */
    fun popTo(key: NavKey) {
        val index = backStack.lastIndexOf(key)
        if (index >= 0) {
            backStack.subList(index + 1, backStack.size).clear()
        }
    }

    /** The back stack is never empty in between. */
    fun replaceAll(keys: List<NavKey>) {
        require(keys.isNotEmpty()) { "A back stack needs at least one key" }
        val oldSize = backStack.size
        backStack.addAll(keys)
        backStack.subList(0, oldSize).clear()
    }
}
