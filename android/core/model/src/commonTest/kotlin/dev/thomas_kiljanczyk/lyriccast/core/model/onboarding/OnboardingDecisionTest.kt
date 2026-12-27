package dev.thomas_kiljanczyk.lyriccast.core.model.onboarding

import kotlin.test.Test
import kotlin.test.assertEquals

class OnboardingDecisionTest {

    @Test
    fun `fresh install with no content runs onboarding`() {
        val outcome = decideOnboarding(completedVersion = 0, hasExistingContent = false)

        assertEquals(OnboardingOutcome.RUN, outcome)
    }

    @Test
    fun `existing user upgrading is not interrupted`() {
        val outcome = decideOnboarding(completedVersion = 0, hasExistingContent = true)

        assertEquals(OnboardingOutcome.SKIP_AND_RECORD, outcome)
    }

    @Test
    fun `already onboarded at current version does nothing`() {
        val outcome = decideOnboarding(
            completedVersion = CURRENT_ONBOARDING_VERSION,
            hasExistingContent = false
        )

        assertEquals(OnboardingOutcome.ALREADY_DONE, outcome)
    }

    @Test
    fun `version beyond the current one is still treated as done`() {
        val outcome = decideOnboarding(
            completedVersion = CURRENT_ONBOARDING_VERSION + 5,
            hasExistingContent = true
        )

        assertEquals(OnboardingOutcome.ALREADY_DONE, outcome)
    }

    @Test
    fun `an explicit replay request runs even with a full library`() {
        val outcome = decideOnboarding(
            completedVersion = REPLAY_REQUESTED_VERSION,
            hasExistingContent = true
        )

        assertEquals(OnboardingOutcome.RUN, outcome)
    }
}
