package dev.thomas_kiljanczyk.lyriccast.core.sync

import dev.thomas_kiljanczyk.lyriccast.core.nearby.PayloadTransport
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

data class DiscoveredSyncDevice(
    val endpointId: String,
    val endpointName: String
)

/**
 * Aggregates the per-event [PayloadTransport.discoveredDevices] flow into a deduped
 * list of [DiscoveredSyncDevice]. `SyncSessionManager` projects this into its session state.
 */
@Inject
@SingleIn(AppScope::class)
class DeviceDiscoveryStream(
    private val transport: PayloadTransport
) {
    private val _devices = MutableStateFlow<List<DiscoveredSyncDevice>>(emptyList())
    val devices: StateFlow<List<DiscoveredSyncDevice>> = _devices.asStateFlow()

    fun subscribe(scope: CoroutineScope) {
        transport.discoveredDevices
            .onEach { device ->
                _devices.update { current ->
                    if (current.none { it.endpointId == device.endpointId }) {
                        current + DiscoveredSyncDevice(device.endpointId, device.endpointName)
                    } else {
                        current
                    }
                }
            }
            .launchIn(scope)
    }

    fun clear() {
        _devices.value = emptyList()
    }
}
