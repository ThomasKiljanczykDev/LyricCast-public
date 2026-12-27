package dev.thomas_kiljanczyk.lyriccast.core.data.repository.settings

import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.core.okio.OkioStorage
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.AppSettings
import okio.FileSystem
import okio.Path

fun createSettingsDataStore(
    serializer: OkioSerializer<AppSettings> = AppSettingsSerializer,
    producePath: () -> Path
): DataStore<AppSettings> =
    DataStoreFactory.create(storage = OkioStorage(FileSystem.SYSTEM, serializer, producePath = producePath))
