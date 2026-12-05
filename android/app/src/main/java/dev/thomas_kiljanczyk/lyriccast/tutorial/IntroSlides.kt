package dev.thomas_kiljanczyk.lyriccast.tutorial

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import dev.thomas_kiljanczyk.lyriccast.R

/**
 * Themed Material icons rather than bespoke artwork:
 * they inherit dynamic colour and dark mode and scale to any window size.
 */
@Immutable
data class IntroSlide(
    val icon: ImageVector,
    @param:StringRes val titleRes: Int,
    @param:StringRes val bodyRes: Int
)

/**
 * Covers what the tour cannot reach on a fresh install: setlists in use, live presentation controls,
 * and casting versus sessions, which get separate slides because users conflate them.
 */
val introSlides: List<IntroSlide> = listOf(
    IntroSlide(
        icon = Icons.Rounded.Tv,
        titleRes = R.string.onboarding_slide_welcome_title,
        bodyRes = R.string.onboarding_slide_welcome_body
    ),
    IntroSlide(
        icon = Icons.Rounded.MusicNote,
        titleRes = R.string.onboarding_slide_library_title,
        bodyRes = R.string.onboarding_slide_library_body
    ),
    IntroSlide(
        icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
        titleRes = R.string.onboarding_slide_setlists_title,
        bodyRes = R.string.onboarding_slide_setlists_body
    ),
    IntroSlide(
        icon = Icons.Rounded.Cast,
        titleRes = R.string.onboarding_slide_cast_title,
        bodyRes = R.string.onboarding_slide_cast_body
    ),
    IntroSlide(
        icon = Icons.Rounded.Devices,
        titleRes = R.string.onboarding_slide_sessions_title,
        bodyRes = R.string.onboarding_slide_sessions_body
    ),
    IntroSlide(
        icon = Icons.Rounded.Slideshow,
        titleRes = R.string.onboarding_slide_presenting_title,
        bodyRes = R.string.onboarding_slide_presenting_body
    )
)
