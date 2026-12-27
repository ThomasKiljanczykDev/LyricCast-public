package dev.thomas_kiljanczyk.lyriccast.core.nearby

import kotlin.uuid.Uuid

object GmsNearbyConstants {
    /** Live casting-session protocol between a session server and its clients. */
    val CAST_SESSION_SERVICE_UUID: Uuid = Uuid.parse("2f58e6c0-5ccf-4d2f-afec-65a2d98e2141")

    /** Import/export data-transfer protocol between two devices. */
    val IMPORT_SESSION_SERVICE_UUID: Uuid = Uuid.parse("43f85e14-51be-4a65-87b1-b95203ab9ef2")
}
