package dev.thomas_kiljanczyk.lyriccast.navigation

import dev.thomas_kiljanczyk.lyriccast.core.navigation.DeepLinkParser
import dev.thomas_kiljanczyk.lyriccast.core.navigation.navSavedStateConfiguration
import dev.thomas_kiljanczyk.lyriccast.feature.category.impl.navigation.categoryDeepLinks
import dev.thomas_kiljanczyk.lyriccast.feature.category.impl.navigation.categoryNavKeys
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.navigation.mainDeepLinks
import dev.thomas_kiljanczyk.lyriccast.feature.main.impl.navigation.mainNavKeys
import dev.thomas_kiljanczyk.lyriccast.feature.session.impl.navigation.sessionDeepLinks
import dev.thomas_kiljanczyk.lyriccast.feature.session.impl.navigation.sessionNavKeys
import dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.navigation.setlistDeepLinks
import dev.thomas_kiljanczyk.lyriccast.feature.setlist.impl.navigation.setlistNavKeys
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.navigation.settingsDeepLinks
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.navigation.settingsNavKeys
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.navigation.songDeepLinks
import dev.thomas_kiljanczyk.lyriccast.feature.song.impl.navigation.songNavKeys
import dev.thomas_kiljanczyk.lyriccast.tutorial.onboardingNavKeys

val appDeepLinkParser = DeepLinkParser(
    categoryDeepLinks + mainDeepLinks + sessionDeepLinks + setlistDeepLinks + settingsDeepLinks + songDeepLinks
)

val appSavedStateConfiguration = navSavedStateConfiguration(
    categoryNavKeys,
    mainNavKeys,
    onboardingNavKeys,
    sessionNavKeys,
    setlistNavKeys,
    settingsNavKeys,
    songNavKeys
)
