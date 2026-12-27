package dev.thomas_kiljanczyk.lyriccast.di

import dev.thomas_kiljanczyk.lyriccast.data.LocaleManager
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.domain.LocaleManager as LocaleManagerInterface
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object LocaleModule {
    @Provides
    fun bindLocaleManager(localeManager: LocaleManager): LocaleManagerInterface = localeManager
}
