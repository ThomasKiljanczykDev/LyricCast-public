package dev.thomas_kiljanczyk.lyriccast.core.session

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class SessionMessageCodecImpl(
    private val zstdCompression: ZstdCompressionUtil
) : SessionMessageCodec {

    @OptIn(ExperimentalSerializationApi::class)
    private val json: Json = Json {
        ignoreUnknownKeys = true
    }

    override suspend fun <T : Any> encode(value: T, serializer: KSerializer<T>): ByteArray {
        val jsonString = json.encodeToString(serializer, value)
        return zstdCompression.compress(jsonString) ?: jsonString.toByteArray(Charsets.UTF_8)
    }

    override suspend fun <T : Any> decode(bytes: ByteArray, deserializer: KSerializer<T>): T {
        val jsonString = zstdCompression.decompressToString(bytes) ?: bytes.decodeToString()
        return json.decodeFromString(deserializer, jsonString)
    }
}
