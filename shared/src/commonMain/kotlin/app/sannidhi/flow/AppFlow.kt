package app.sannidhi.flow

/** The four onboarding steps, then Home. Matches the Android onboarding screen. */
enum class OnboardingStep { Language, Place, Name, Rashi, Home }

data class OnboardingSession(
    val step: OnboardingStep = OnboardingStep.Language,
    val lang: String = "en",
    val state: String = "",
    val city: String = "",
    val name: String = "",
    val rashi: Int? = null,
    val onboarded: Boolean = false,
)

fun deviceLanguage(tag: String): String =
    if (tag == "te" || tag == "hi" || tag == "en") tag else "en"

fun OnboardingSession.chooseLanguage(code: String): OnboardingSession =
    copy(lang = deviceLanguage(code))

/** Continue on the language step saves the language and opens the place step. */
fun OnboardingSession.continueFromLanguage(): OnboardingSession {
    require(step == OnboardingStep.Language)
    return copy(step = OnboardingStep.Place)
}

fun OnboardingSession.chooseCity(state: String, city: String): OnboardingSession {
    require(step == OnboardingStep.Place)
    require(state.isNotBlank() && city.isNotBlank())
    return copy(step = OnboardingStep.Name, state = state, city = city)
}

fun OnboardingSession.continueFromName(entered: String): OnboardingSession {
    require(step == OnboardingStep.Name)
    return copy(step = OnboardingStep.Rashi, name = entered.trim())
}

fun OnboardingSession.finish(picked: Int?): OnboardingSession {
    require(step == OnboardingStep.Rashi)
    return copy(step = OnboardingStep.Home, rashi = picked, onboarded = true)
}

fun OnboardingSession.back(): OnboardingSession = when (step) {
    OnboardingStep.Place -> copy(step = OnboardingStep.Language)
    OnboardingStep.Name -> copy(step = OnboardingStep.Place)
    OnboardingStep.Rashi -> copy(step = OnboardingStep.Name)
    else -> this
}

fun shownStepNumber(step: OnboardingStep): Int = when (step) {
    OnboardingStep.Language -> 1
    OnboardingStep.Place -> 2
    OnboardingStep.Name -> 3
    OnboardingStep.Rashi -> 4
    OnboardingStep.Home -> 4
}

/** A new phone opens onboarding. An onboarded phone opens Home. */
fun startDestination(onboarded: Boolean): String = if (onboarded) "home" else "onboarding"

/** Home hub cards. There is no bottom bar. */
val homeModules: List<String> = listOf("puja", "calendar", "sankalpam", "stories")

/** Only Sankalpam writes a practice entry. Puja, calendar, stories and home do not. */
fun writesPractice(module: String): Boolean = module == "sankalpam"
