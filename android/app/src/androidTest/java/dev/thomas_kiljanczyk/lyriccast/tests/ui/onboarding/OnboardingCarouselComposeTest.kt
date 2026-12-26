package dev.thomas_kiljanczyk.lyriccast.tests.ui.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dev.thomas_kiljanczyk.lyriccast.R
import dev.thomas_kiljanczyk.lyriccast.core.model.onboarding.REPLAY_REQUESTED_VERSION
import dev.thomas_kiljanczyk.lyriccast.tutorial.introSlides
import dev.thomas_kiljanczyk.lyriccast.core.ui.testing.TestTags
import dev.thomas_kiljanczyk.lyriccast.modules.TestAppModule
import dev.thomas_kiljanczyk.lyriccast.ui.main.MainActivity
import dev.thomas_kiljanczyk.onboard.intro.IntroTestTags
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The guided tour is deliberately not driven here:
 * its sequencing and abort rules are unit tested,
 * and a fifteen-step walk across four screens is the kind of device test that turns flaky.
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
@LargeTest
class OnboardingCarouselComposeTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createEmptyComposeRule()

    private var scenario: ActivityScenario<MainActivity>? = null

    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun requestOnboardingAndLaunch() {
        TestAppModule.cleanupDataStore()
        TestAppModule.initialOnboardingVersion = REPLAY_REQUESTED_VERSION

        hiltRule.inject()
        scenario = ActivityScenario.launch(MainActivity::class.java)
    }

    @After
    fun closeActivity() {
        scenario?.close()
        scenario = null
    }

    @Test
    fun carouselIsShownAndPagesForward() {
        composeTestRule.onNodeWithText(context.getString(R.string.onboarding_slide_welcome_title))
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag(IntroTestTags.NEXT).performClick()

        composeTestRule.onNodeWithText(context.getString(R.string.onboarding_slide_library_title))
            .assertIsDisplayed()
    }

    @Test
    fun systemBackReturnsToThePreviousSlide() {
        composeTestRule.onNodeWithTag(IntroTestTags.NEXT).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.onboarding_slide_library_title))
            .assertIsDisplayed()

        Espresso.pressBack()

        composeTestRule.onNodeWithText(context.getString(R.string.onboarding_slide_welcome_title))
            .assertIsDisplayed()
    }

    @Test
    fun backButtonIsDisabledOnTheFirstSlideOnly() {
        composeTestRule.onNodeWithTag(IntroTestTags.BACK).assertIsNotEnabled()

        composeTestRule.onNodeWithTag(IntroTestTags.NEXT).performClick()
        composeTestRule.onNodeWithTag(IntroTestTags.BACK).assertIsEnabled()

        composeTestRule.onNodeWithTag(IntroTestTags.BACK).performClick()

        composeTestRule.onNodeWithText(context.getString(R.string.onboarding_slide_welcome_title))
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag(IntroTestTags.BACK).assertIsNotEnabled()
    }

    @Test
    fun nextOnTheLastSlideLeavesTheCarousel() {
        repeat(introSlides.size) {
            composeTestRule.onNodeWithTag(IntroTestTags.NEXT).performClick()
        }

        composeTestRule.onNodeWithTag(IntroTestTags.NEXT).assertDoesNotExist()
    }

    @Test
    fun skipLeavesTheCarousel() {
        composeTestRule.onNodeWithTag(IntroTestTags.SKIP).performClick()

        composeTestRule.onNodeWithText(context.getString(R.string.onboarding_slide_welcome_title)).assertDoesNotExist()
        composeTestRule.onNodeWithTag(TestTags.MAIN_MENU_BUTTON).assertIsDisplayed()
    }
}
