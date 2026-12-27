package dev.thomas_kiljanczyk.lyriccast.common.di

import android.content.Context

/** Implemented by the `Application` that owns the dependency graph. */
interface AppGraphOwner {
    val graph: Any
}

/** Reads an accessor interface contributed to `AppScope` from the application's graph. */
@Suppress("UNCHECKED_CAST") // Metro merges contributed supertypes into the graph.
fun <T : Any> Context.appGraph(): T = (applicationContext as AppGraphOwner).graph as T
