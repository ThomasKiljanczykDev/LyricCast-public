
package dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import dev.thomas_kiljanczyk.lyriccast.core.designsystem.theme.LyricCastTheme
import dev.thomas_kiljanczyk.lyriccast.core.model.UiText
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.ColorOption
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.ControlButtonHeightOption
import dev.thomas_kiljanczyk.lyriccast.core.model.settings.ThemeOption
import dev.thomas_kiljanczyk.lyriccast.core.ui.components.Loading
import dev.thomas_kiljanczyk.lyriccast.core.ui.tutorial.TourAnchor
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.domain.LanguageOption
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.domain.SUPPORT_EMAIL
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.domain.copySupportEmail
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.domain.feedbackEmailIntent
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.Res
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.coffee
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.feedback_email_copied
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.feedback_email_details_heading
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.feedback_email_subject
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.navigate_up
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_blank_title
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_cast_background_title
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_cast_font_color_title
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_cast_max_font_size_title
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_color_blue
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_color_red
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_color_white
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_controls_button_height_title
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_controls_buttons_height_large
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_controls_buttons_height_medium
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_controls_buttons_height_small
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_donate_summary
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_donate_title
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_feedback_summary
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_feedback_title
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_language_system
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_language_title
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_section_app
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_section_chromecast
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_show_tutorial_summary
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_show_tutorial_title
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_theme_dark
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_theme_light
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_theme_system
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.preference_theme_title
import dev.thomas_kiljanczyk.lyriccast.feature.settings.impl.resources.settings_title
import dev.thomas_kiljanczyk.onboard.tour.tourAnchor
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private const val DONATE_URL = "https://buymeacoffee.com/thomas.kiljanczyk.dev"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTopBar(onNavigateUp: () -> Unit) {
    TopAppBar(
        title = { Text(stringResource(Res.string.settings_title)) },
        navigationIcon = {
            IconButton(onClick = onNavigateUp) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(Res.string.navigate_up)
                )
            }
        }
    )
}

@PreviewLightDark
@Composable
private fun PreviewSettingsTopBar() {
    LyricCastTheme {
        SettingsTopBar(onNavigateUp = {})
    }
}

@Composable
fun SettingsScreen(
    onNavigateUp: () -> Unit,
    viewModel: SettingsViewModel = metroViewModel()
) {
    val state = viewModel.state
    val scope = rememberCoroutineScope()
    var showLoading by remember { mutableStateOf(state.isLoading) }

    LaunchedEffect(state.isLoading) {
        if (!state.isLoading) {
            showLoading = false
            return@LaunchedEffect
        }

        showLoading = false
        delay(500.milliseconds)
        showLoading = true
    }

    Crossfade(state.isLoading) { loading ->
        if (loading) {
            AnimatedVisibility(
                visible = showLoading,
                enter = fadeIn(animationSpec = tween(durationMillis = 1000)),
                exit = fadeOut()
            ) {
                Loading(Modifier.fillMaxSize())
            }
        } else {
            SettingsScreen(
                state = state,
                onNavigateUp = onNavigateUp,
                onLanguageChange = { viewModel.updateLanguage(it) },
                onThemeChange = { scope.launch { viewModel.updateTheme(it) } },
                onButtonHeightChange = { scope.launch { viewModel.updateButtonHeight(it) } },
                onBlankEnabledChange = { scope.launch { viewModel.updateBlankEnabled(it) } },
                onBackgroundColorChange = { scope.launch { viewModel.updateBackgroundColor(it) } },
                onFontColorChange = { scope.launch { viewModel.updateFontColor(it) } },
                onMaxFontSizeChange = { scope.launch { viewModel.updateMaxFontSize(it) } },
                onReplayTutorial = { scope.launch { viewModel.replayTutorial() } }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsState,
    onNavigateUp: () -> Unit,
    onLanguageChange: (LanguageOption) -> Unit,
    onThemeChange: (ThemeOption) -> Unit,
    onButtonHeightChange: (ControlButtonHeightOption?) -> Unit,
    onBlankEnabledChange: (Boolean) -> Unit,
    onBackgroundColorChange: (ColorOption?) -> Unit,
    onFontColorChange: (ColorOption?) -> Unit,
    onMaxFontSizeChange: (Int) -> Unit,
    onReplayTutorial: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    Scaffold(
        topBar = {
            SettingsTopBar(onNavigateUp = onNavigateUp)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            SettingsCategory(title = stringResource(Res.string.preference_section_app), content = {
                SettingsCardGroup {
                    item {
                        SettingsRowWithDialog(
                            title = stringResource(Res.string.preference_language_title),
                            value = state.language,
                            options = state.languageOptions,
                            onValueChange = onLanguageChange
                        )
                    }
                    item {
                        SettingsRowWithDialog(
                            title = stringResource(Res.string.preference_theme_title),
                            value = state.theme,
                            options = state.themeOptions,
                            onValueChange = onThemeChange
                        )
                    }
                    item {
                        SettingsRowWithDialog(
                            title = stringResource(Res.string.preference_controls_button_height_title),
                            value = state.buttonHeight,
                            options = state.buttonHeightOptions,
                            onValueChange = onButtonHeightChange
                        )
                    }
                    item {
                        SettingsRowButton(
                            title = stringResource(Res.string.preference_show_tutorial_title),
                            subtitle = stringResource(Res.string.preference_show_tutorial_summary),
                            onClick = onReplayTutorial
                        )
                    }
                    item {
                        val context = LocalContext.current
                        val subject = stringResource(Res.string.feedback_email_subject)
                        val detailsHeading = stringResource(Res.string.feedback_email_details_heading)
                        val copiedMessage = stringResource(Res.string.feedback_email_copied, SUPPORT_EMAIL)
                        SettingsRowButton(
                            title = stringResource(Res.string.preference_feedback_title),
                            subtitle = stringResource(Res.string.preference_feedback_summary),
                            onClick = {
                                try {
                                    context.startActivity(feedbackEmailIntent(context, subject, detailsHeading))
                                } catch (_: ActivityNotFoundException) {
                                    copySupportEmail(context)
                                    scope.launch { snackbarHostState.showSnackbar(copiedMessage) }
                                }
                            },
                            modifier = Modifier.tourAnchor(TourAnchor.SETTINGS_FEEDBACK)
                        )
                    }
                    item {
                        val context = LocalContext.current
                        SettingsRowButton(
                            title = stringResource(Res.string.preference_donate_title),
                            subtitle = stringResource(Res.string.preference_donate_summary),
                            icon = vectorResource(Res.drawable.coffee),
                            onClick = {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, DONATE_URL.toUri())
                                )
                            },
                            modifier = Modifier.tourAnchor(TourAnchor.SETTINGS_DONATE)
                        )
                    }
                }
            })

            SettingsCategory(
                title = stringResource(Res.string.preference_section_chromecast),
                modifier = Modifier.tourAnchor(TourAnchor.SETTINGS_APPEARANCE),
                content = {
                    SettingsCardGroup {
                        item {
                            SettingsCheckbox(
                                title = stringResource(Res.string.preference_blank_title),
                                checked = state.isBlankEnabled,
                                onCheckedChange = onBlankEnabledChange,
                                modifier = Modifier.tourAnchor(TourAnchor.SETTINGS_BLANK_ON_START)
                            )
                        }
                        item {
                            SettingsRowWithDialog(
                                title = stringResource(Res.string.preference_cast_background_title),
                                value = state.backgroundColor,
                                options = state.colorOptions,
                                onValueChange = onBackgroundColorChange
                            )
                        }
                        item {
                            SettingsRowWithDialog(
                                title = stringResource(Res.string.preference_cast_font_color_title),
                                value = state.fontColor,
                                options = state.colorOptions,
                                onValueChange = onFontColorChange
                            )
                        }
                        item {
                            SettingsSlider(
                                title = stringResource(Res.string.preference_cast_max_font_size_title),
                                value = state.maxFontSize.toFloat(),
                                valueRange = 30f..100f,
                                onValueChange = { onMaxFontSizeChange(it.toInt()) }
                            )
                        }
                    }
                })
        }
    }
}

@PreviewLightDark
@Composable
private fun PreviewSettingsScreen() {
    LyricCastTheme {
        val state = remember {
            MutableSettingsState().apply {
                language = LanguageOption.SYSTEM
                languageOptions = listOf(
                    LanguageOption.SYSTEM to UiText.StringResource(Res.string.preference_language_system),
                    LanguageOption("en") to UiText.DynamicString("English"),
                    LanguageOption("pl") to UiText.DynamicString("Polski")
                ).toImmutableList()
                theme = ThemeOption.SYSTEM
                themeOptions = listOf(
                    ThemeOption.SYSTEM to UiText.StringResource(Res.string.preference_theme_system),
                    ThemeOption.LIGHT to UiText.StringResource(Res.string.preference_theme_light),
                    ThemeOption.DARK to UiText.StringResource(Res.string.preference_theme_dark)
                ).toImmutableList()
                buttonHeight = ControlButtonHeightOption.SMALL
                buttonHeightOptions = listOf(
                    ControlButtonHeightOption.SMALL to
                        UiText.StringResource(Res.string.preference_controls_buttons_height_small),
                    ControlButtonHeightOption.MEDIUM to
                        UiText.StringResource(Res.string.preference_controls_buttons_height_medium),
                    ControlButtonHeightOption.LARGE to
                        UiText.StringResource(Res.string.preference_controls_buttons_height_large)
                ).toImmutableList()
                isBlankEnabled = true
                backgroundColor = ColorOption.BLACK
                fontColor = ColorOption.WHITE
                colorOptions = listOf(
                    ColorOption.RED to UiText.StringResource(Res.string.preference_color_red),
                    ColorOption.WHITE to UiText.StringResource(Res.string.preference_color_white),
                    ColorOption.BLUE to UiText.StringResource(Res.string.preference_color_blue)
                ).toImmutableList()
                maxFontSize = 90
                isLoading = false
            }
        }

        SettingsScreen(
            state = state,
            onNavigateUp = {},
            onLanguageChange = {},
            onThemeChange = {},
            onButtonHeightChange = {},
            onBlankEnabledChange = {},
            onBackgroundColorChange = {},
            onFontColorChange = {},
            onMaxFontSizeChange = {},
            onReplayTutorial = {}
        )
    }
}
