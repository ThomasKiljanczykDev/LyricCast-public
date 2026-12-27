package dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.domain

import androidx.core.os.LocaleListCompat

fun LanguageOption.toLocaleListCompat(): LocaleListCompat =
    if (localeTag == null) {
        LocaleListCompat.getEmptyLocaleList()
    } else {
        LocaleListCompat.forLanguageTags(localeTag)
    }
