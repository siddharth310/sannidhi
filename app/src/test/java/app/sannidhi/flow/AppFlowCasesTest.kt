package app.sannidhi.flow

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Flow cases taken from the Android app. These check the rules the screens follow.
 * The iPhone shell is covered only where it calls the same rules.
 */
class AppFlowCasesTest {
    @Test
    fun freshPhoneOpensOnboarding() {
        assertEquals("onboarding", startDestination(onboarded = false))
    }

    @Test
    fun onboardedPhoneOpensHome() {
        assertEquals("home", startDestination(onboarded = true))
    }

    @Test
    fun languageContinueOpensPlaceAndKeepsEnglish() {
        val after = OnboardingSession(lang = "en").continueFromLanguage()
        assertEquals(OnboardingStep.Place, after.step)
        assertEquals("en", after.lang)
        assertEquals(2, shownStepNumber(after.step))
        assertFalse(after.onboarded)
    }

    @Test
    fun languageContinueKeepsTeluguOrHindi() {
        assertEquals("te", OnboardingSession().chooseLanguage("te").continueFromLanguage().lang)
        assertEquals("hi", OnboardingSession().chooseLanguage("hi").continueFromLanguage().lang)
    }

    @Test
    fun unknownDeviceLanguageFallsBackToEnglish() {
        assertEquals("en", deviceLanguage("fr"))
        assertEquals("en", deviceLanguage(""))
    }

    @Test
    fun placeChoiceOpensName() {
        val session = OnboardingSession(step = OnboardingStep.Place).chooseCity("AP", "vijayawada")
        assertEquals(OnboardingStep.Name, session.step)
        assertEquals("AP", session.state)
        assertEquals("vijayawada", session.city)
        assertEquals(3, shownStepNumber(session.step))
    }

    @Test
    fun nameContinueAndSkipBothOpenRashi() {
        val typed = OnboardingSession(step = OnboardingStep.Name).continueFromName("  Lakshmi  ")
        val skipped = OnboardingSession(step = OnboardingStep.Name).continueFromName("  ")
        assertEquals(OnboardingStep.Rashi, typed.step)
        assertEquals("Lakshmi", typed.name)
        assertEquals("", skipped.name)
        assertEquals(4, shownStepNumber(typed.step))
    }

    @Test
    fun finishWithRashiOpensHome() {
        val done = OnboardingSession(step = OnboardingStep.Rashi, lang = "en", name = "Lakshmi")
            .finish(picked = 4)
        assertEquals(OnboardingStep.Home, done.step)
        assertEquals(4, done.rashi)
        assertTrue(done.onboarded)
        assertEquals("home", startDestination(done.onboarded))
    }

    @Test
    fun finishWithoutRashiStillOpensHome() {
        val done = OnboardingSession(step = OnboardingStep.Rashi).finish(picked = null)
        assertNull(done.rashi)
        assertTrue(done.onboarded)
        assertEquals("home", startDestination(done.onboarded))
    }

    @Test
    fun backWalksPlaceNameRashiAndStopsOnLanguage() {
        val language = OnboardingSession()
        val place = language.continueFromLanguage()
        val name = place.chooseCity("AP", "vijayawada")
        val rashi = name.continueFromName("Lakshmi")
        assertEquals(OnboardingStep.Name, rashi.back().step)
        assertEquals(OnboardingStep.Place, rashi.back().back().step)
        assertEquals(OnboardingStep.Language, rashi.back().back().back().step)
        assertEquals(OnboardingStep.Language, language.back().step)
    }

    @Test
    fun homeHasFourModulesAndNoBottomBar() {
        assertEquals(listOf("puja", "calendar", "sankalpam", "stories"), homeModules)
        assertFalse(homeModules.contains("bottom-bar"))
    }

    @Test
    fun onlySankalpamWritesPractice() {
        assertTrue(writesPractice("sankalpam"))
        listOf("home", "puja", "calendar", "stories", "family", "profile").forEach { module ->
            assertFalse(module, writesPractice(module))
        }
    }

    @Test
    fun fullGuestPathReachesHomeWithoutARashi() {
        val home = OnboardingSession()
            .chooseLanguage("en")
            .continueFromLanguage()
            .chooseCity("AP", "vijayawada")
            .continueFromName("")
            .finish(null)
        assertEquals(OnboardingStep.Home, home.step)
        assertTrue(home.onboarded)
        assertEquals("en", home.lang)
        assertEquals("vijayawada", home.city)
        assertNull(home.rashi)
    }
}
