package dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.domain

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.net.toUri

const val SUPPORT_EMAIL = "support@lyriccast.app"

/** A draft to [SUPPORT_EMAIL] whose body is blank lines followed by an editable [detailsHeading] and app details. */
fun feedbackEmailIntent(context: Context, subject: String, detailsHeading: String): Intent {
    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
    val body = listOf(
        "",
        "",
        "---",
        detailsHeading,
        "App version: ${packageInfo.versionName} (${PackageInfoCompat.getLongVersionCode(packageInfo)})",
        "OS: Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
        "Device: ${Build.MANUFACTURER} ${Build.MODEL}",
        "Language: ${context.resources.configuration.locales[0].toLanguageTag()}"
    ).joinToString("\n")
    // Some mail apps read the URI query, others only the extras.
    val uri = "mailto:$SUPPORT_EMAIL?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}".toUri()
    return Intent(Intent.ACTION_SENDTO, uri).apply {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
}

fun copySupportEmail(context: Context) {
    val clipboard = context.getSystemService(ClipboardManager::class.java)
    clipboard.setPrimaryClip(ClipData.newPlainText(SUPPORT_EMAIL, SUPPORT_EMAIL))
}
