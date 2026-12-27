package dev.thomas_kiljanczyk.lyriccast.core.data.repository

import androidx.annotation.StringRes
import dev.thomas_kiljanczyk.lyriccast.core.data.R

@get:StringRes
val ImportProgress.messageRes: Int
    get() = when (this) {
        ImportProgress.IMPORTING_CATEGORIES -> R.string.data_transfer_processor_importing_categories
        ImportProgress.IMPORTING_SONGS -> R.string.data_transfer_processor_importing_songs
        ImportProgress.IMPORTING_SETLISTS -> R.string.data_transfer_processor_importing_setlists
        ImportProgress.FINISHING -> R.string.data_transfer_processor_finishing_import
    }
