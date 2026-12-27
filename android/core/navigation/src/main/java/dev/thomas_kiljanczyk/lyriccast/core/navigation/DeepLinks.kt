package dev.thomas_kiljanczyk.lyriccast.core.navigation

import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.deeplink.DeepLinkMatcher
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import androidx.navigation3.runtime.deeplink.UriMatchResult
import kotlinx.serialization.KSerializer
import kotlinx.serialization.serializer

typealias NavKeyDeepLinkMatcher = DeepLinkMatcher<NavKey, DeepLinkMatcher.MatchResult<NavKey>>

/** Decodes the `{name}` placeholders of [pattern] into the constructor arguments of [T]. */
inline fun <reified T : NavKey> uriDeepLink(pattern: String): NavKeyDeepLinkMatcher =
    RequiredPathUriDeepLinkMatcher(pattern, serializer<T>())

/** [UriDeepLinkMatcher] lets a path placeholder match an empty segment; this one requires a value. */
class RequiredPathUriDeepLinkMatcher<out T : Any>(
    pattern: String,
    serializer: KSerializer<T>
) : UriDeepLinkMatcher<T>(DeepLinkUri(pattern), serializer) {
    override fun matchArguments(
        pathArgs: Map<String, List<String>>,
        queryArgs: Map<String, List<String>>,
        fragmentArgs: Map<String, List<String>>
    ): UriMatchResult<T>? {
        if (pathArgs.values.any { values -> values.any(String::isEmpty) }) {
            return null
        }
        return super.matchArguments(pathArgs, queryArgs, fragmentArgs)
    }
}

/** Links are attacker-controllable: an unknown or malformed URI yields null. */
class DeepLinkParser(private val matchers: List<NavKeyDeepLinkMatcher>) {
    fun parse(uri: String): NavKey? {
        val request = runCatching { DeepLinkRequest(uri) }.getOrNull() ?: return null
        return matchers.mapNotNull { runCatching { it.match(request) }.getOrNull() }
            .maxOrNull()
            ?.key
    }
}
