package dev.thomas_kiljanczyk.lyriccast.core.sync.use_case

import dev.thomas_kiljanczyk.lyriccast.common.di.Dispatcher
import dev.thomas_kiljanczyk.lyriccast.common.di.LyricCastDispatchers
import dev.thomas_kiljanczyk.lyriccast.common.helpers.logDebug
import dev.thomas_kiljanczyk.lyriccast.common.helpers.logError
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.DataTransferRepository
import dev.thomas_kiljanczyk.lyriccast.core.nearby.ConnectionState
import dev.thomas_kiljanczyk.lyriccast.core.nearby.PayloadTransport
import dev.thomas_kiljanczyk.lyriccast.core.nearby.SyncTimeoutException
import dev.thomas_kiljanczyk.lyriccast.core.session.SessionMessageCodec
import dev.thomas_kiljanczyk.lyriccast.core.session.encode
import dev.thomas_kiljanczyk.lyriccast.core.sync.resources.Res
import dev.thomas_kiljanczyk.lyriccast.core.sync.resources.sync_connecting
import dev.thomas_kiljanczyk.lyriccast.core.sync.resources.sync_data_sent
import dev.thomas_kiljanczyk.lyriccast.core.sync.resources.sync_preparing_data
import dev.thomas_kiljanczyk.lyriccast.core.sync.resources.sync_starting_broadcast
import dev.thomas_kiljanczyk.lyriccast.core.sync.toSyncMessage
import dev.zacsweers.metro.Inject
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.StringResource

/**
 * Use case for sending all application data via GMS Nearby Connections.
 */
@Inject
class SendDataViaNearbyUseCase(
    private val dataTransferRepository: DataTransferRepository,
    private val payloadTransport: PayloadTransport,
    private val codec: SessionMessageCodec,
    @param:Dispatcher(LyricCastDispatchers.IO) private val ioDispatcher: CoroutineDispatcher
) {
    companion object {
        private const val TAG = "SendDataViaNearbyUseCase"
        private val CONNECTION_TIMEOUT = 60.seconds
    }

    /**
     * Sends the whole application database via GMS Nearby.
     */
    operator fun invoke(deviceName: String): Flow<StringResource> = flow {
        emit(Res.string.sync_preparing_data)

        val exportData = withContext(ioDispatcher) {
            dataTransferRepository.getDatabaseTransferData()
        }

        emit(Res.string.sync_starting_broadcast)

        logDebug(TAG, "Waiting for receiver device to connect...")
        emit(Res.string.sync_connecting)

        val connected = withTimeoutOrNull(CONNECTION_TIMEOUT) {
            try {
                payloadTransport.deviceConnectionInfo
                    .filter { it.connectionState == ConnectionState.CONNECTED }
                    .first()
                true
            } catch (e: Exception) {
                logError(TAG, "Error waiting for connection", e)
                false
            }
        }

        if (connected != true) {
            logError(TAG, "No receiver device connected within timeout period")
            throw SyncTimeoutException("No device connected for sync - advertising expired")
        }

        logDebug(TAG, "Receiver device connected, proceeding with sync")

        val syncMessage = exportData.toSyncMessage(deviceName)

        logDebug(TAG, "Sending sync data with ${exportData.songDtos?.size ?: 0} songs, " +
            "${exportData.categoryDtos?.size ?: 0} categories, " +
            "${exportData.setlistDtos?.size ?: 0} setlists")

        payloadTransport.broadcast(codec.encode(syncMessage))

        emit(Res.string.sync_data_sent)
    }
}
