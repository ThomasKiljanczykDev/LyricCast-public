package dev.thomas_kiljanczyk.lyriccast.core.cast

import com.google.android.gms.cast.framework.CastContext
import dev.thomas_kiljanczyk.lyriccast.common.logging.Logger
import dev.thomas_kiljanczyk.lyriccast.core.model.enums.ControlAction
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class CastMessagingContext(
    private val castContext: CastContext,
    private val mainDispatcher: CoroutineDispatcher
) : MessageTransport {
    companion object {
        private val logger = Logger("CastMessagingContext")
        private const val CONTENT_NAMESPACE: String = "urn:x-cast:lyric.cast.content"
        private const val CONTROL_NAMESPACE: String = "urn:x-cast:lyric.cast.control"
    }

    private val _isBlanked: MutableStateFlow<Boolean> = MutableStateFlow(true)
    override val isBlanked get() = _isBlanked.asStateFlow()

    private val _isConnected: MutableStateFlow<Boolean> = MutableStateFlow(false)
    override val isConnected get() = _isConnected.asStateFlow()

    override suspend fun sendContentMessage(message: String) {
        val formattedMessage = message.replace("\n", "<br>").replace("\r", "")

        val messageContentJson = Json.encodeToString(TextCastMessage(formattedMessage))

        logger.fine("Sending content message")
        logger.fine("Namespace: $CONTENT_NAMESPACE")
        logger.fine("Content: $messageContentJson")

        return withContext(mainDispatcher) {
            val castSession =
                castContext.sessionManager.currentCastSession
            if (castSession == null) {
                logger.fine("Message not sent (no session)")
                return@withContext
            }

            castSession.sendMessage(CONTENT_NAMESPACE, messageContentJson)
        }
    }

    override suspend fun sendBlank(blanked: Boolean) {
        if (sendControlMessage(ControlAction.BLANK, blanked)) {
            _isBlanked.value = blanked
        }
    }

    override suspend fun sendConfiguration(configuration: CastConfiguration) {
        sendControlMessage(
            ControlAction.CONFIGURE, configuration
        )
    }

    override fun onSessionStarted() {
        _isConnected.value = true
    }

    override fun onSessionEnded() {
        _isConnected.value = false
        _isBlanked.value = true
    }

    private suspend inline fun <reified T> sendControlMessage(
        action: ControlAction,
        value: T
    ): Boolean {
        val messageJson = Json.encodeToString(ControlCastMessage(action.toString(), value))

        logger.fine("Sending control message")
        logger.fine("Namespace: $CONTROL_NAMESPACE")
        logger.fine("Content: $messageJson")

        return withContext(mainDispatcher) {
            val castSession = castContext.sessionManager.currentCastSession
            if (castSession == null) {
                logger.fine("Message not sent (no session)")
                return@withContext false
            }

            castSession.sendMessage(CONTROL_NAMESPACE, messageJson)
            true
        }
    }
}
