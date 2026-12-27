package dev.thomas_kiljanczyk.lyriccast.tests.ui.screens

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.rule.GrantPermissionRule
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dev.thomas_kiljanczyk.lyriccast.application.LyricCastApplication
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SetlistsRepository
import dev.thomas_kiljanczyk.lyriccast.core.data.repository.SongsRepository
import dev.thomas_kiljanczyk.lyriccast.core.model.Setlist
import dev.thomas_kiljanczyk.lyriccast.core.model.Song
import dev.thomas_kiljanczyk.lyriccast.core.ui.testing.TestTags
import dev.thomas_kiljanczyk.lyriccast.modules.TestAppModule
import dev.thomas_kiljanczyk.lyriccast.ui.main.MainActivity
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import javax.inject.Inject

/** Every screen and dialog with a ViewModel opens, so a missing DI binding fails here. */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
@LargeTest
class ScreensOpenComposeTest {

    private companion object {
        val song = Song(
            title = "ScreensOpenTest song",
            lyrics = listOf(Song.LyricsSection(name = "Verse", text = "Lyrics")),
            presentation = listOf("Verse")
        )
        val setlist = Setlist(name = "ScreensOpenTest setlist", presentation = listOf(song))
    }

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    // The DataStore is static; drop whatever onboarding state an earlier test left in it.
    @get:Rule(order = 1)
    val freshDataStoreRule = object : ExternalResource() {
        override fun before() = TestAppModule.cleanupDataStore()
    }

    @get:Rule(order = 2)
    val permissionRule: GrantPermissionRule =
        GrantPermissionRule.grant(*LyricCastApplication.PERMISSIONS)

    @get:Rule(order = 3)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var songsRepository: SongsRepository

    @Inject
    lateinit var setlistsRepository: SetlistsRepository

    @Before
    fun setup() = runTest {
        hiltRule.inject()

        songsRepository.upsertSong(song)
        setlistsRepository.upsertSetlist(setlist)
    }

    private fun waitForText(text: String) {
        composeTestRule.waitUntil(5000) {
            composeTestRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun click(text: String) {
        waitForText(text)
        composeTestRule.onNodeWithText(text).performClick()
    }

    @Test
    fun settingsOpens() {
        composeTestRule.onNodeWithTag(TestTags.MAIN_MENU_BUTTON).performClick()
        click("Settings")

        waitForText("Theme")
    }

    @Test
    fun songEditorOpens() {
        composeTestRule.onNodeWithContentDescription("Add").performClick()
        click("Add song")

        waitForText("Song editor")
    }

    @Test
    fun setlistEditorAndSongSelectionOpen() {
        composeTestRule.onNodeWithContentDescription("Add").performClick()
        click("Add setlist")
        waitForText("Setlist Editor")

        composeTestRule.onNodeWithContentDescription("Add song").performClick()

        waitForText(song.title)
    }

    @Test
    fun songControlsOpen() {
        click(song.title)

        waitForText("Controls")
    }

    @Test
    fun setlistControlsOpen() {
        click("Setlists")
        click(setlist.name)

        waitForText("Controls")
    }

    @Test
    fun startSessionDialogOpens() {
        composeTestRule.onNodeWithContentDescription("Start session").performClick()

        waitForText("Start session")
    }

    @Test
    fun sessionClientAndSessionChoiceOpen() {
        click("Join Session")

        waitForText("Choose session")
    }
}
