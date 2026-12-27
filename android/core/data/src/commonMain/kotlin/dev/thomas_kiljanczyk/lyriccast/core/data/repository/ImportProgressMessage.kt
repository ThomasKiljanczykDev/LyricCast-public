package dev.thomas_kiljanczyk.lyriccast.core.data.repository

import dev.thomas_kiljanczyk.lyriccast.core.data.resources.Res
import dev.thomas_kiljanczyk.lyriccast.core.data.resources.data_transfer_processor_finishing_import
import dev.thomas_kiljanczyk.lyriccast.core.data.resources.data_transfer_processor_importing_categories
import dev.thomas_kiljanczyk.lyriccast.core.data.resources.data_transfer_processor_importing_setlists
import dev.thomas_kiljanczyk.lyriccast.core.data.resources.data_transfer_processor_importing_songs
import org.jetbrains.compose.resources.StringResource

val ImportProgress.messageRes: StringResource
    get() = when (this) {
        ImportProgress.IMPORTING_CATEGORIES -> Res.string.data_transfer_processor_importing_categories
        ImportProgress.IMPORTING_SONGS -> Res.string.data_transfer_processor_importing_songs
        ImportProgress.IMPORTING_SETLISTS -> Res.string.data_transfer_processor_importing_setlists
        ImportProgress.FINISHING -> Res.string.data_transfer_processor_finishing_import
    }
