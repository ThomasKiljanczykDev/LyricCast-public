package dev.thomas_kiljanczyk.lyriccast.core.nearby

enum class Topology {
    STAR,
    POINT_TO_POINT
}

data class TransportConfig(
    val serviceId: String,
    val topology: Topology
) {
    companion object {
        val Session: TransportConfig = TransportConfig(
            serviceId = GmsNearbyConstants.CAST_SESSION_SERVICE_UUID.toString(),
            topology = Topology.STAR
        )

        val Sync: TransportConfig = TransportConfig(
            serviceId = GmsNearbyConstants.IMPORT_SESSION_SERVICE_UUID.toString(),
            topology = Topology.POINT_TO_POINT
        )
    }
}
