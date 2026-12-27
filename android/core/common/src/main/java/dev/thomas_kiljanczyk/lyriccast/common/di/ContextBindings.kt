package dev.thomas_kiljanczyk.lyriccast.common.di

import android.app.Application
import android.content.Context
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object ContextBindings {
    @Provides
    fun context(application: Application): Context = application
}
