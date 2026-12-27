package dev.thomas_kiljanczyk.lyriccast.tests.ui.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import dev.thomas_kiljanczyk.lyriccast.application.LyricCastApplication
import dev.thomas_kiljanczyk.lyriccast.core.model.Setlist
import dev.thomas_kiljanczyk.lyriccast.core.model.Song
import dev.thomas_kiljanczyk.lyriccast.core.ui.testing.TestTags
import dev.thomas_kiljanczyk.lyriccast.modules.TestGraphRule
import dev.thomas_kiljanczyk.lyriccast.ui.main.MainActivity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Back stack, deep links, recreation and per-destination ViewModel scope. */
@RunWith(AndroidJUnit4::class)
@LargeTest
class NavigationComposeTest {

    private companion object {
        val song = Song(
            title = "NavigationTest song",
            lyrics = listOf(Song.LyricsSection(name = "Verse", text = "Lyrics")),
            presentation = listOf("Verse")
        )
        val setlist = Setlist(name = "NavigationTest setlist", presentation = listOf(song))
    }

    @get:Rule(order = 0)
    val graphRule = TestGraphRule()

    @get:Rule(order = 1)
    val permissionRule: GrantPermissionRule =
        GrantPermissionRule.grant(*LyricCastApplication.PERMISSIONS)

    @get:Rule(order = 2)
    val composeTestRule = createEmptyComposeRule()

    private var scenario: ActivityScenario<MainActivity>? = null

    private lateinit var songId: String
    private lateinit var setlistId: String

    @Before
    fun setup() = runTest {
        graphRule.graph.songsRepository.upsertSong(song)
        val stored = graphRule.graph.songsRepository.getAllSongs().first().single()
        songId = stored.id.toString()
        graphRule.graph.setlistsRepository.upsertSetlist(setlist.copy(presentation = listOf(stored)))
        setlistId = graphRule.graph.setlistsRepository.getAllSetlists().first().single().id.toString()
    }

    @After
    fun close() {
        scenario?.close()
    }

    private fun deepLink(path: String) =
        Intent(Intent.ACTION_VIEW, Uri.parse("lyriccast://app/$path"))
            .setClass(ApplicationProvider.getApplicationContext(), MainActivity::class.java)

    private fun launch() {
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    private fun launch(path: String) {
        scenario = ActivityScenario.launch(deepLink(path))
    }

    /** Sent as another app sends it: a new task intent to the already running activity. */
    private fun sendWarmLink(path: String) {
        InstrumentationRegistry.getInstrumentation().targetContext
            .startActivity(deepLink(path).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun exists(text: String) =
        composeTestRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()

    private fun waitForText(text: String) = composeTestRule.waitUntil(5000) { exists(text) }

    private fun waitForTextGone(text: String) = composeTestRule.waitUntil(5000) { !exists(text) }

    private fun waitForMain() {
        waitForText("Setlists")
        waitForText("Songs")
    }

    private fun click(text: String) {
        waitForText(text)
        composeTestRule.onNodeWithText(text).performClick()
    }

    private fun openSettings() {
        composeTestRule.onNodeWithTag(TestTags.MAIN_MENU_BUTTON).performClick()
        click("Settings")
        waitForText("Theme")
    }

    private fun openSongEditor() {
        composeTestRule.onNodeWithContentDescription("Add").performClick()
        click("Add song")
        waitForText("Song editor")
    }

    private fun backToMain() {
        Espresso.pressBack()
        waitForMain()
    }

    @Test
    fun systemBackReturnsToMain() {
        launch()
        openSettings()

        backToMain()
    }

    @Test
    fun malformedSongControlsLinkReturnsToMain() {
        launch("song/controls/not-a-uuid")

        waitForMain()
    }

    @Test
    fun malformedSetlistControlsLinkReturnsToMain() {
        launch("setlist/controls/not-a-uuid")

        waitForMain()
    }

    @Test
    fun malformedSongEditorLinkOpensAnEmptyEditor() {
        launch("song/editor?songId=not-a-uuid")

        waitForText("Song editor")
    }

    @Test
    fun malformedSetlistEditorLinkOpensAnEmptyEditor() {
        launch("setlist/editor?setlistId=not-a-uuid")

        waitForText("Setlist Editor")
    }

    @Test
    fun upReturnsToMain() {
        launch()
        openSongEditor()

        composeTestRule.onNodeWithContentDescription("Navigate up").performClick()

        waitForMain()
    }

    @Test
    fun settingsOpenedFromControlsReturnsToControls() {
        launch()
        click(song.title)
        waitForText("Controls")
        composeTestRule.onNodeWithContentDescription("Settings").performClick()
        waitForText("Theme")

        Espresso.pressBack()

        waitForText("Controls")
        backToMain()
    }

    @Test
    fun eachVisitToAnEditorGetsItsOwnState() {
        launch()
        openSongEditor()
        composeTestRule.onAllNodes(hasSetTextAction())[0].performTextInput("Unsaved title")
        waitForText("Unsaved title")
        Espresso.closeSoftKeyboard()
        backToMain()

        openSongEditor()

        waitForTextGone("Unsaved title")
    }

    @Test
    fun recreationKeepsTheBackStack() {
        launch()
        openSettings()

        scenario!!.recreate()

        waitForText("Theme")
        backToMain()
    }

    @Test
    fun recreationDoesNotReplayTheLaunchLink() {
        launch("settings")
        waitForText("Theme")
        backToMain()

        scenario!!.recreate()

        waitForMain()
    }

    @Test
    fun settingsLinkOpensAboveMain() {
        launch("settings")
        waitForText("Theme")

        backToMain()
    }

    @Test
    fun categoriesLinkOpensAboveMain() {
        launch("categories")
        waitForTextGone("Setlists")

        backToMain()
    }

    @Test
    fun songEditorLinkOpensTheSong() {
        launch("song/editor?songId=$songId")
        waitForText("Song editor")
        waitForText(song.title)

        backToMain()
    }

    @Test
    fun songEditorLinkWithoutASongOpensAnEmptyEditor() {
        launch("song/editor")
        waitForText("Song editor")

        backToMain()
    }

    @Test
    fun songControlsLinkOpensTheSong() {
        launch("song/controls/$songId")
        waitForText("Controls")

        backToMain()
    }

    @Test
    fun setlistEditorLinkOpensTheSetlist() {
        launch("setlist/editor?setlistId=$setlistId")
        waitForText("Setlist Editor")
        waitForText(setlist.name)

        backToMain()
    }

    @Test
    fun setlistControlsLinkOpensTheSetlist() {
        launch("setlist/controls/$setlistId")
        waitForText("Controls")

        backToMain()
    }

    @Test
    fun sessionLinkOpensTheSessionChoice() {
        launch("session")

        waitForText("Choose session")
    }

    @Test
    fun unknownLinkOpensMain() {
        launch("nothing/here")

        waitForMain()
    }

    @Test
    fun warmLinkReplacesTheScreensAboveMain() {
        launch()
        openSongEditor()

        sendWarmLink("settings")

        waitForText("Theme")
        backToMain()
        // A new task intent may restart the activity, which the scenario cannot close; the next launch clears the task.
        scenario = null
    }
}
