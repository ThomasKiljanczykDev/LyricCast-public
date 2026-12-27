package dev.thomas_kiljanczyk.lyriccast.application.testing

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import dev.thomas_kiljanczyk.lyriccast.BuildConfig
import dev.thomas_kiljanczyk.lyriccast.common.di.ApplicationScope
import dev.thomas_kiljanczyk.lyriccast.common.di.appGraph
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking

@ContributesTo(AppScope::class)
internal interface SeedingAccessor {
    fun appSeeder(): AppSeeder

    @ApplicationScope
    fun applicationScope(): CoroutineScope
}

internal class SeedingContentProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        if (!BuildConfig.ENABLE_SEEDING) return null
        val appContext = context?.applicationContext ?: return null
        val accessor = appContext.appGraph<SeedingAccessor>()
        return runBlocking(accessor.applicationScope().coroutineContext) {
            accessor.appSeeder().seed()
            Bundle()
        }
    }

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<String>?
    ): Int = 0
}
