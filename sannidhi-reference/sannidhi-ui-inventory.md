# Sannidhi UI inventory

Android source of truth for an iOS build. Values are taken from Kotlin and `res/values/strings.xml`. Where the code does not set a value, this file says **not defined**.

Package `app.sannidhi`. Application id `com.smaranam.app` (do not treat that as the package). Version `0.3.0-dev` (versionCode 4), `app/build.gradle.kts` lines 17–18. One activity, `MainActivity`, edge-to-edge, no action bar (`themes.xml` is `Theme.AppCompat.DayNight.NoActionBar` with no colours of its own).

The activity does not set a design width. `HomeCreeper` draws in a 390×844 coordinate space (`HomeBoard.kt` lines 661–662). HTML reference pages use that width, 1 dp = 1 CSS px.

Every colour, size, radius, motion timing and string is also in `sannidhi-ui-tokens.json`, with file and line. This inventory does not repeat all 1,001 spacing literals; it names the ones that define each screen, and the JSON lists every occurrence.

## Contents

1. [Waiting for settings](#loading)
2. [Onboarding](#onboarding)
3. [Home](#home)
4. [Profile](#profile)
5. [About](#about)
6. [Licences](#licences)
7. [Privacy](#privacy)
8. [Find nakṣatra](#find-nakshatra)
9. [Puja](#puja-home)
10. [God](#god-page)
11. [Festival](#festival)
12. [Puja page](#puja-page)
13. [Guided puja](#guided-puja)
14. [Calendar](#calendar)
15. [Good day](#good-day)
16. [Kuṭumbam list](#kutumbam)
17. [Kuṭumbam person](#kutumbam-person)
18. [Kuṭumbam occasion](#kutumbam-occasion)
19. [Add someone](#kutumbam-add-person)
20. [Add an occasion](#kutumbam-add-occasion)
21. [Birth details](#kutumbam-birth)
22. [Family day](#family-day)
23. [With others](#with-others)
24. [Join a group](#join-group)
25. [Group](#group-page)
26. [Observance](#observance)
27. [Naivedyam](#naivedyam)
28. [Shloka](#shloka)
29. [Sankalpam](#sankalpam-home)
30. [Start a japam](#sankalpam-new)
31. [Japam player](#sankalpam-player)
32. [Completed japam](#sankalpam-done)
33. [Stories](#stories-home)
34. [Stories of one god](#stories-deity)
35. [Story player](#story-player)

Then: [Shared components](#shared-components), [Theme](#theme), [Hard-coded values outside the theme](#hard-coded-values-outside-the-theme), [Brand assets](#brand-assets), [Inconsistencies](#inconsistencies), [iOS notes](#ios-notes).

<a id="loading"></a>
## Waiting for settings

Source: `app/src/main/java/app/sannidhi/ui/`…`SannidhiNavHost.kt` lines 110–116. Reference: `html/loading.html`. Not a route. Shown while `settings` is null.

### Purpose
Full-screen wait while settings have not loaded.

### Layout
`Box` fills the screen and paints `Ivory` (`#FBF4E9`, Color.kt:8). No padding, radius, border or elevation. Elevation is not defined.

### Text
None.

### Buttons and controls
None.

### Cards and rows
None.

### Images and icons
None.

### Motion
None.

### States
This is the loading state of the host. Empty, error and the puja-within-7-days rule are not on this screen.

### Text

No `stringResource` keys in this range. Visible words come from content or are not defined as string resources.


<a id="onboarding"></a>
## Onboarding

Source: `app/src/main/java/app/sannidhi/ui/`…`OnboardingScreen.kt` lines 69–430. Reference: `html/onboarding.html`. OnboardingRoute. Start destination until `onboarded` is true.

### Purpose
Four steps that choose language, place, name and rāśi before Home.

### Layout
Root column, background `Ivory`, no elevation.
- Step 0, language. Header box height 180 dp, vertical gradient `SkyTop` to `SkyBottom`. A full-width hill 48 dp tall in `Hill1` sits at the bottom. Two hill shapes: 72×36 dp `Hill2` with top radius 36 dp, inset 24 dp from the start; 56×28 dp `Hill4` with top radius 28 dp, inset 36 dp from the end. App name is centred, `displayLarge` (Cormorant SemiBold 32 sp / 38 sp), colour `Maroon`, with status-bar padding.
- Body scrolls with 16 dp padding and 12 dp gaps. Step label is `labelLarge`. Title is `displayLarge`. Hint is `bodyLarge`, colour `InkSoft`.
- Each language tile is a row, min height 72 dp, radius 24 dp, background `Surface`, padding 16 dp. Border is 2 dp `Maroon` when selected and 1 dp `Gold` otherwise. A selected tile shows a 28 dp `Maroon` circle with the character ✓ in `labelLarge`, colour `Ivory`.
- Continue is full width, min height 56 dp, radius 16 dp, padding 16 dp, margin 16 dp. Background `Maroon` when a language is chosen, otherwise `Maroon` at alpha 0.4. Label `headlineMedium`, colour `Ivory`.
- Later steps use 16 dp padding and 16 dp gaps. Back is the characters `‹  ` plus the Back string, `labelLarge`, `Maroon`, min height 56 dp, vertical padding 16 dp.
- Place, name and rāśi choices are full-width rows. Pressed and disabled colours other than the Continue alpha are not defined. Elevation is not defined.

### Text
Language titles use `headlineMedium`. Notes use `bodyLarge` / `InkSoft`.

### Buttons and controls
Continue advances to place and saves the language. Back on later steps returns one step. Choosing a city saves state and city and opens the name step. Continue on the name step saves the trimmed name. Finish sets onboarded and replaces this route with Home. “I don’t know” leaves rāśi unset. Find opens Find nakṣatra inside this same screen. Tile press colour is not defined. Continue is disabled, and not clickable, until a language is selected.

### Cards and rows
Language tiles, state rows, city rows and rāśi rows. Live data is `master.json` through `ContentRepository` (states, cities, rashis). Name is what the person types.

### Images and icons
No drawable. Hills are coloured boxes, not Canvas.

### Motion
None. Reduced motion does not apply.

### States
While master data is loading, place and rāśi steps draw nothing (the `data != null` branch is skipped). No error text. The 7-day puja rule is not on this screen.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `app_name` | Sannidhi | see Layout | see Layout | see Layout | see Layout | see Layout |
| `step_n_of` | Step %1$d of %2$d | see Layout | see Layout | see Layout | see Layout | see Layout |
| `onboarding_language` | Choose your language | see Layout | see Layout | see Layout | see Layout | see Layout |
| `onboarding_language_hint` | You can change this any time. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `lang_te` | తెలుగు | see Layout | see Layout | see Layout | see Layout | see Layout |
| `lang_te_note` | Telugu | see Layout | see Layout | see Layout | see Layout | see Layout |
| `lang_hi` | हिन्दी | see Layout | see Layout | see Layout | see Layout | see Layout |
| `lang_hi_note` | Hindi | see Layout | see Layout | see Layout | see Layout | see Layout |
| `lang_en` | English | see Layout | see Layout | see Layout | see Layout | see Layout |
| `lang_en_note` | Names also shown in IAST | see Layout | see Layout | see Layout | see Layout | see Layout |
| `continue_action` | Continue | see Layout | see Layout | see Layout | see Layout | see Layout |
| `back` | Back | see Layout | see Layout | see Layout | see Layout | see Layout |
| `onboarding_place` | Where do you live? | see Layout | see Layout | see Layout | see Layout | see Layout |
| `choose_state` | Choose your state | see Layout | see Layout | see Layout | see Layout | see Layout |
| `choose_city` | Choose your city | see Layout | see Layout | see Layout | see Layout | see Layout |
| `search_city` | Search a city | see Layout | see Layout | see Layout | see Layout | see Layout |
| `onboarding_name` | Your name | see Layout | see Layout | see Layout | see Layout | see Layout |
| `onboarding_name_hint` | Used in the greeting. You can leave this blank. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `skip` | Skip | see Layout | see Layout | see Layout | see Layout | see Layout |
| `onboarding_rashi` | Your rāśi | see Layout | see Layout | see Layout | see Layout | see Layout |
| `optional_mark` | (optional) | see Layout | see Layout | see Layout | see Layout | see Layout |
| `onboarding_rashi_note` | Used only for a gentle note in the calendar. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `find_my_nakshatra` | Find my nakṣatra | see Layout | see Layout | see Layout | see Layout | see Layout |
| `i_dont_know_skip` | I don't know · skip | see Layout | see Layout | see Layout | see Layout | see Layout |
| `finish_action` | Finish | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="home"></a>
## Home

Source: `app/src/main/java/app/sannidhi/ui/`…`HomeScreen.kt` lines 127–280. Reference: `html/home.html`. HomeRoute. The board is HomeBoard in HomeBoard.kt.

### Purpose
The hub. Greeting, next puja, four modules, three rows, an optional shopping row, and sādhana.

### Layout
`HomeBoard` fills the screen with `Base` `#EBDCC3` (HomeBoard.kt:74). `HomeCreeper` is behind the column, coordinate space 390×844 (HomeBoard.kt:661–662). The column has status-bar padding and padding 16, 16, 8, 40 dp.
- Greeting row, bottom padding 12 dp. Hello is the screen serif at 28 sp / 28 sp, colour home `Ink` `#26170F`, one line. Date is Inter Medium 13 sp, line height 17 sp (`sans` adds 4 sp), colour `Muted`, top padding 3 dp.
- Name pill: min height 56 dp, radius 999 dp, background home `Surface` `#FFF9EF`, border 1 dp `Hair`, horizontal padding 16 dp. Label Inter SemiBold 14 sp / 18 sp.
- Debug chip, debug builds only: bottom margin 10 dp, radius 999 dp, background `Surface`, border 1 dp home `Gold`, padding 12×8 dp, Inter Medium 13 sp, colour home `Maroon`.
- Hero, only when a title exists: min height 104 dp, radius 22 dp, linear gradient `#8E2B38` → home Maroon `#7B1F2B` → Deep `#5A1520`, padding 16, 14, 14, 14 dp. Lamp canvas 64 dp. Eyebrow Inter SemiBold 12 sp, cream at alpha 0.9. Title serif 22 sp / 24 sp, cream, two lines. Date Inter Medium 13 sp, cream at 0.92, top 4 dp. Action chip top 8 dp, radius 999 dp, cream at 0.18, padding 12×6 dp, Inter SemiBold 13 sp. A 84 dp lotus sits at the bottom end at alpha 0.16, translated 48 px. Border width is not defined. Elevation is not defined.
- Section title serif 20 sp / 22 sp, padding start 2, top 16, bottom 8 dp.
- Two module rows, gap 10 dp, second row top 10 dp. Each card min height 168 dp, radius 20 dp, border 1 dp home ink at alpha 0.07, padding 12, 12, 12, 10 dp. Title serif 20/22. Subtitle Inter Medium 13, top 3 dp, two lines. Live line Inter SemiBold 13, top 5 dp. Scene box height 64 dp, top padding 6 dp. Badges are 20 dp circles, 1.5 dp `Surface` border, overlapping by −5 dp, Inter Bold 10 sp.
- Wide rows top margin 10 dp, min height 72 dp, radius 20 dp, same hairline border, padding 8, 8, 12, 8 dp, gap 10 dp. Scene 84×58 dp, radius 14 dp. Title serif 18/20. Subtitle top 2 dp. Chevron serif 20 sp, home maroon.
- Family row scene uses a radial gradient `#FBE3D0` to `#F5C9B8`. Find-a-day scene colour is `TintFind`. Shopping scene colour is `TintShloka`, and the row background is home `Surface`.
- Sādhana bar top 12 dp, min height 56 dp, radius 20 dp, background `TintSank`, same hairline, padding 12×10 dp. Five 10 dp dots, gap 5 dp, colour `Green`, alpha animated.

Home does not use the shared `ModuleCard`. Pressed colour is not defined. Press scales the card to 0.97. Disabled state is not defined.

### Buttons and controls
Name opens Profile. Hero opens the festival if there is one, otherwise the coming puja. Module cards open Puja, Calendar, Sankalpam and Stories. Rows open Shloka, Kuṭumbam and Good day. Shopping opens the festival. Sādhana opens Sankalpam. There is no Back control.

### Cards and rows
Hero: next festival or observance from `ContentRepository.comingUp` / festival stage. Date line and good-time span from the panchāṅgam for the chosen city. Sankalpam live line is the first active japam title and its goal, from Room. Family live line is the first person and occasion count, from Room. Group badges are up to three initials plus a “+n”. Katha live line is the string `home_katha_live`. Shopping subtitle is the festival title and samagri count.

### Images and icons
`HomeCreeper`, `PujaScene`, `CalendarScene`, `SankScene`, `KathaScene`, `ShlokaScene`, `FamilyScene`, `FindScene`, `ShopScene`, and the hero lamp, all `Canvas` in `HomeBoard.kt`. No `res/drawable` on this screen. Scene boxes are 64 dp tall inside modules and 84×58 dp inside rows. The hero lamp is 64 dp.

### Motion
Runs only while the screen is resumed and animator duration scale is not 0 (`motionRunning`, HomeBoard.kt:864). Otherwise phases stay at −1 and the drawings hold a still frame.
| Loop | Duration | Easing | Repeat | What moves |
|---|---|---|---|---|
| flick | 1800 ms | Linear | infinite restart | lamp flame |
| glow | 3600 ms | Linear | infinite | lamp glow |
| garland | 3200 ms | Linear | infinite | puja garland shift |
| steps | 4500 ms | Linear | infinite | lamp step alpha |
| marker | 4000 ms | Linear | infinite | calendar marker |
| sun | 3000 ms | Linear | infinite | calendar sun |
| arc, beads | 6000 ms | Linear | infinite | japa arc and beads |
| moon | 6000 ms | Linear | infinite | katha moon |
| ripple | 3600 ms | Linear | infinite | shloka ripple |
| kolam | 40000 ms | Linear | infinite | shloka kolam |
| sway | 4500 ms | Linear | infinite | family figures, ±2° |
| twinkle | 3200 ms | Linear | infinite | find-a-day |
| ticks | 5000 ms | Linear | infinite | shopping ticks |
| dots | 6000 ms | Linear | infinite | sādhana dots |
Press scale uses `tween(120)` with easing not defined (HomeBoard.kt:850).

### States
No separate error screen. Hero is hidden when there is no coming title. Shopping is hidden unless `stageDays` is in 0..7 (HomeScreen.kt:259). Sādhana subtitle is `begin_sankalpam` when no japam is active, otherwise `home_sadhana_count`. Debug date chip only in debug builds.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `today` | Today | see Layout | see Layout | see Layout | see Layout | see Layout |
| `in_n_days` | In %1$d days | see Layout | see Layout | see Layout | see Layout | see Layout |
| `time_range` | %1$s–%2$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `calendar_year_coming` | Calendar for this year is coming in the next update. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `good_now` | Good time now · till %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `good_next` | Next good time · %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `good_over` | Good times today are over · tomorrow from %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `rahu_kalam` | Rāhu kālam · %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_family_count` | %1$d occasions | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_family_live` | %1$s · %2$d occasions | see Layout | see Layout | see Layout | see Layout | see Layout |
| `in_one_day` | In 1 day | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_next_puja` | Next puja | see Layout | see Layout | see Layout | see Layout | see Layout |
| `debug_date_chip` | Debug date: %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_namaskaram` | Namaskāram | see Layout | see Layout | see Layout | see Layout | see Layout |
| `your_name` | Name | see Layout | see Layout | see Layout | see Layout | see Layout |
| `start_puja` | Start the puja | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_prepare_go` | Prepare › | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_lamp` | Lamp, next puja | see Layout | see Layout | see Layout | see Layout | see Layout |
| `app_name` | Sannidhi | see Layout | see Layout | see Layout | see Layout | see Layout |
| `module_puja_script` | pūjā | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_puja_sub` | Puja, step by step | see Layout | see Layout | see Layout | see Layout | see Layout |
| `module_calendar_script` | pañcāṅgam | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_cal_sub` | Calendar and good times | see Layout | see Layout | see Layout | see Layout | see Layout |
| `module_sankalpam_script` | saṅkalpam | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_sank_sub` | Japa, counted together | see Layout | see Layout | see Layout | see Layout | see Layout |
| `module_stories_script` | kathā | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_katha_sub` | Tholu shadow puppets | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_katha_live` | Stories of many gods | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_shloka_title` | Shloka for today | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_shloka_sub` | A reading to listen to | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_family_title` | Kuṭumbam | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_family_sub` | One family, many days | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_buy_title` | Buy something important | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_buy_sub` | Find a good day for your star | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_shop_title` | Puja shopping | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_shop_sub` | %1$s · %2$d items | see Layout | see Layout | see Layout | see Layout | see Layout |
| `my_sadhana` | My sādhana | see Layout | see Layout | see Layout | see Layout | see Layout |
| `begin_sankalpam` | Begin a sankalpam › | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home_sadhana_count` | Today · %1$d saṅkalpam kept | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="profile"></a>
## Profile

Source: `app/src/main/java/app/sannidhi/ui/`…`ProfileScreen.kt` lines 51–223. Reference: `html/profile.html`. ProfileRoute.

### Purpose
Edits the settings kept on the phone, and opens the legal screens.

### Layout
Column, background `Ivory`. `TopBar` (see Shared components). Body scrolls with 16 dp padding and 12 dp gaps.
Section labels are `labelLarge`, colour `Maroon`.
`SelectRow`: full width, min height 56 dp, radius 16 dp, padding 16 dp, `bodyLarge`. Selected background `Maroon` and text `Ivory`. Unselected background `TintPuja` and text `Ink`.
`Field`: full width, min height 56 dp, radius 16 dp, background `TintPuja`, padding 16 dp. Text uses `bodyLarge` size, colour `Ink`. Cursor is `Maroon`. Empty hint is the Name string in `InkSoft`. Pressed colour is not defined. Elevation is not defined.
Delete is full width, min height 56 dp, vertical padding 16 dp, `bodyLarge`, colour `Maroon`, no fill.
The confirm dialog is a Material `AlertDialog`. Its corner radius, elevation and button colours are not defined in this project (Material defaults, not set here).

### Buttons and controls
Name and gotra fields write to DataStore on each change. Language, state, city, rāśi, nakṣatra and mantra-script rows save that choice. “My family” always passes `selected = false`, so it never shows the selected colours, and it opens Kuṭumbam. Find nakṣatra opens that screen. About, Licences and Privacy open those routes. Delete asks, then clears personal data and returns to Onboarding. Debug-only rows save a pinned date, toggle story search, or clear the pin.

### Cards and rows
Rows are the settings themselves: `AppSettings` plus names from `master.json` (states, cities, rashis, nakshatras). Birth date is shown only when `settings.birthDate` is not blank, as plain text, `bodyLarge`, `InkSoft`. Recovery code block uses `titleLarge` for the label (`Maroon`), `headlineMedium` for the code (`Ink`), `bodyLarge` for the note (`InkSoft`).

### Images and icons
Only the Home icon inside `TopBar`.

### Motion
None.

### States
No loading or error view. Master lists are empty until `repository.master()` returns. The 7-day rule is not here. Debug rows exist only when `BuildConfig.DEBUG` is true.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `profile` | Profile | see Layout | see Layout | see Layout | see Layout | see Layout |
| `name` | Name | see Layout | see Layout | see Layout | see Layout | see Layout |
| `cal_my_family` | My family | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_recovery` | Recovery code | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_recovery_note` | This confirms groups already on this phone. A second phone needs a later step. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `language` | Language | see Layout | see Layout | see Layout | see Layout | see Layout |
| `lang_te` | తెలుగు | see Layout | see Layout | see Layout | see Layout | see Layout |
| `lang_hi` | हिन्दी | see Layout | see Layout | see Layout | see Layout | see Layout |
| `lang_en` | English | see Layout | see Layout | see Layout | see Layout | see Layout |
| `state_city` | State and city | see Layout | see Layout | see Layout | see Layout | see Layout |
| `rashi` | Rāśi | see Layout | see Layout | see Layout | see Layout | see Layout |
| `i_dont_know` | I don't know | see Layout | see Layout | see Layout | see Layout | see Layout |
| `nakshatra` | Nakṣatra | see Layout | see Layout | see Layout | see Layout | see Layout |
| `find_my_nakshatra` | Find my nakṣatra | see Layout | see Layout | see Layout | see Layout | see Layout |
| `pada_label` | pada %1$d | see Layout | see Layout | see Layout | see Layout | see Layout |
| `gotra` | Gotra | see Layout | see Layout | see Layout | see Layout | see Layout |
| `show_mantras_in` | Show mantras and names in | see Layout | see Layout | see Layout | see Layout | see Layout |
| `view_telugu` | తెలుగు | see Layout | see Layout | see Layout | see Layout | see Layout |
| `view_devanagari` | संस्कृतम् | see Layout | see Layout | see Layout | see Layout | see Layout |
| `view_iast` | IAST | see Layout | see Layout | see Layout | see Layout | see Layout |
| `debug_today` | Override today | see Layout | see Layout | see Layout | see Layout | see Layout |
| `save` | Save | see Layout | see Layout | see Layout | see Layout | see Layout |
| `show_story_search` | Show story search | see Layout | see Layout | see Layout | see Layout | see Layout |
| `debug_clear` | Use the real today | see Layout | see Layout | see Layout | see Layout | see Layout |
| `stays_on_phone` | Everything here stays on your phone. No account is needed. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `about` | About | see Layout | see Layout | see Layout | see Layout | see Layout |
| `licences` | Licences | see Layout | see Layout | see Layout | see Layout | see Layout |
| `privacy` | Privacy | see Layout | see Layout | see Layout | see Layout | see Layout |
| `delete_data` | Delete my data | see Layout | see Layout | see Layout | see Layout | see Layout |
| `delete_data_title` | Delete everything on this phone? | see Layout | see Layout | see Layout | see Layout | see Layout |
| `delete_data_body` | Language, city, name and practice saved on this phone will be cleared. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `delete_confirm` | Delete | see Layout | see Layout | see Layout | see Layout | see Layout |
| `cancel` | Cancel | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="about"></a>
## About

Source: `app/src/main/java/app/sannidhi/ui/`…`InfoScreens.kt` lines 32–46. Reference: `html/about.html`. AboutRoute.

### Purpose
Short credit, app version, and content-pack version.

### Layout
`Page`: column, background `Ivory`, `TopBar`, then a scroll column with 20 dp padding and 16 dp gaps. Body text is `bodyLarge`. The credit is `Ink`. Version lines are `InkSoft`. Elevation is not defined.

### Text
`made_with_care`, `app_version` (argument is `BuildConfig.VERSION_NAME`, currently `0.3.0-dev`), `content_pack` (argument is `manifest().version` from content). Font is Inter Normal 18 sp / 26 sp.

### Buttons and controls
Back and Home on the top bar only.

### Cards and rows
None.

### Images and icons
Top bar home icon only.

### Motion
None.

### States
The content-pack line is omitted when the manifest version is blank. No error state. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `about` | About | see Layout | see Layout | see Layout | see Layout | see Layout |
| `made_with_care` | Made with care for families. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `app_version` | App version %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `content_pack` | Content pack %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="licences"></a>
## Licences

Source: `app/src/main/java/app/sannidhi/ui/`…`InfoScreens.kt` lines 49–61. Reference: `html/licences.html`. LicencesRoute.

### Purpose
Shows font and library credits, then any `*.licence.txt` found under the content assets.

### Layout
Same `Page` as About: `Ivory`, `TopBar`, padding 20 dp, gap 16 dp, `bodyLarge`. Heading lines are `Ink`. The joined licence text is `InkSoft`. Elevation is not defined.

### Text
Chrome keys are in the table. The licence paragraphs are file contents, not string resources. Their font is still `bodyLarge`.

### Buttons and controls
Back and Home only.

### Cards and rows
None.

### Images and icons
Top bar home icon only.

### Motion
None.

### States
If no licence files are found, the third text block is omitted. No error string. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `licences` | Licences | see Layout | see Layout | see Layout | see Layout | see Layout |
| `font_licences` | Cormorant Garamond, Inter, Noto Serif Telugu and Noto Serif Devanagari are used under the SIL Open Font License. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `library_licences` | Open-source libraries: AndroidX, Jetpack Compose, Material 3, Navigation, Kotlin serialization, DataStore, Room, coroutines and Media3. Each keeps its own licence. | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="privacy"></a>
## Privacy

Source: `app/src/main/java/app/sannidhi/ui/`…`InfoScreens.kt` lines 64–73. Reference: `html/privacy.html`. PrivacyRoute.

### Purpose
Shows the English privacy policy stored as an asset.

### Layout
Same `Page` as About. The note is `bodyLarge`, `InkSoft`. The policy is `bodyLarge`, `Ink`. Elevation is not defined.

### Text
The policy body is `assets/legal/privacy-policy.md` read as plain text. It is not defined in Kotlin or in `strings.xml`.

### Buttons and controls
Back and Home only.

### Cards and rows
None.

### Images and icons
Top bar home icon only.

### Motion
None.

### States
No empty or error branch. If the asset were missing the screen would throw; that path is not defined as UI. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `privacy` | Privacy | see Layout | see Layout | see Layout | see Layout | see Layout |
| `policy_in_english` | The policy text below is the English draft. A translation will be added when it is reviewed. | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="find-nakshatra"></a>
## Find nakṣatra

Source: `app/src/main/java/app/sannidhi/ui/`…`FindNakshatraScreen.kt` lines 55–340. Reference: `html/find-nakshatra.html`. FindNakshatraRoute. Also embedded from onboarding.

### Purpose
Reads a birth date, time and place and shows the star from `BirthMoon`.

### Layout
Column, background `Ivory`, `TopBar`. Scroll body padding 16 dp, gap 12 dp. Labels and notes are `bodyLarge`. Notes that fail a check are `Maroon`. `ChoiceLine` is a full-width tappable row (see that function in the same file). Date and time use the platform `DatePickerDialog` and `TimePickerDialog`. Their colours, radius and elevation are not defined in this project. Year range is clamped to 1900 through this calendar year. Elevation of the screen is not defined.

### Buttons and controls
A date row opens the date dialog. A time row opens the time dialog. “Time unknown” skips the clock. A place row filters `master.json` cities. Save writes nakṣatra, pāda and rāśi into settings and pops back. The screen does not upload the birth details.

### Cards and rows
The result line is `StarLine`: nakṣatra, pāda and rāśi names from master data, in the current mantra script. Live source is `readStar` / `BirthMoon`, not a pasted sample.

### Images and icons
Top bar only. No Canvas.

### Motion
None.

### States
Messages: date before 1900 (`date_too_early`), date after today (`date_has_passed`), missing time (`enter_birth_time`), missing place (`choose_birth_place`), unreadable result (`could_not_read_star`). No separate loading screen. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `date_has_passed` | Choose a date that has passed | see Layout | see Layout | see Layout | see Layout | see Layout |
| `date_too_early` | Choose a date from 1900 onwards | see Layout | see Layout | see Layout | see Layout | see Layout |
| `enter_birth_time` | Enter the time of birth, even if it is approximate | see Layout | see Layout | see Layout | see Layout | see Layout |
| `choose_birth_place` | Choose the town or city of birth | see Layout | see Layout | see Layout | see Layout | see Layout |
| `could_not_read_star` | This date could not be read. Try another day. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `find_my_nakshatra` | Find my nakṣatra | see Layout | see Layout | see Layout | see Layout | see Layout |
| `birth_date` | Date of birth | see Layout | see Layout | see Layout | see Layout | see Layout |
| `pick_a_date` | Pick a date | see Layout | see Layout | see Layout | see Layout | see Layout |
| `birth_time` | Time of birth | see Layout | see Layout | see Layout | see Layout | see Layout |
| `time_unknown` | I don't know the time | see Layout | see Layout | see Layout | see Layout | see Layout |
| `pick_a_time` | Pick a time | see Layout | see Layout | see Layout | see Layout | see Layout |
| `birth_place` | Place of birth | see Layout | see Layout | see Layout | see Layout | see Layout |
| `show_result` | Show my nakṣatra | see Layout | see Layout | see Layout | see Layout | see Layout |
| `star_without_time` | Without a time, this is the most likely star | see Layout | see Layout | see Layout | see Layout | see Layout |
| `second_possible_star` | It may also be %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `close_to_change` | Close to a change. Check your jātakam to be sure. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `save_to_profile` | Save to profile | see Layout | see Layout | see Layout | see Layout | see Layout |
| `leave_without_saving` | Leave without saving | see Layout | see Layout | see Layout | see Layout | see Layout |
| `not_now` | Not now | see Layout | see Layout | see Layout | see Layout | see Layout |
| `pada_label` | pada %1$d | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="puja-home"></a>
## Puja

Source: `app/src/main/java/app/sannidhi/ui/`…`PujaScreens.kt` lines 139–262. Reference: `html/puja-home.html`. PujaRoute.

### Purpose
Grid of gods, plus the next festival or observance.

### Layout
Column, background `Ivory`, `TopBar` titled with `module_puja`. `LazyVerticalGrid`, 2 columns, content padding 16 dp, gaps 12 dp.
Full-width items span both columns: festival hero or `ComingUpCard`, a second coming-up card when a puja link exists, the search field, then the heading `choose_a_god` in `headlineMedium`.
God cells are `V4GodCard` or `GodCard`. `GodCard` uses the shared module size (see Shared components) with `ImageOrFallback`. Pressed colour is not defined. Elevation is not defined.

### Buttons and controls
A festival card opens Festival. A coming-puja card opens that puja. Search filters gods and, when the query is not blank, also lists matching pujas as full-width `HandOff` rows. A god with at least one puja opens the god page. A god with none does not navigate (`enabled = count > 0`).

### Cards and rows
Festival card: `festivalComing` for the city and the panchāṅgam date. Coming card: `repository.comingUp`. God meta is either `coming_later` or a puja count. Draft badge on the coming card only when status is draft and the build is debug.

### Images and icons
`ComingUpCard` may draw `SoftTholu` at 44 dp (head crop) or `ImageOrFallback` at 88 dp, radius 16 dp, border 1 dp `Gold`. God art comes from content images. Missing art uses `ModuleGlyph` or the deity symbol. No `res/drawable` beyond the top-bar icon.

### Motion
`SoftTholu` sways. See Shared components. The grid itself does not animate. Reduced motion stops the tholu sway.

### States
If there is no festival, that cell is empty. If gods list is empty, deity cards are shown instead. Search with no matches shows no rows; there is no “no results” string. The shopping 7-day rule is not this screen. The festival hero is the “during” stage; other stages use `ComingUpCard`.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `module_puja` | Puja | see Layout | see Layout | see Layout | see Layout | see Layout |
| `start_puja` | Start the puja | see Layout | see Layout | see Layout | see Layout | see Layout |
| `prepare_puja` | Prepare the puja | see Layout | see Layout | see Layout | see Layout | see Layout |
| `choose_a_god` | Choose a god | see Layout | see Layout | see Layout | see Layout | see Layout |
| `coming_later` | coming later | see Layout | see Layout | see Layout | see Layout | see Layout |
| `god_puja_one` | %1$s · %2$d puja | see Layout | see Layout | see Layout | see Layout | see Layout |
| `god_pujas` | %1$s · %2$d pujas | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="god-page"></a>
## God

Source: `app/src/main/java/app/sannidhi/ui/`…`PujaScreens.kt` lines 266–396. Reference: `html/god-page.html`. PujaGodRoute. V4 god page is V4GodPage in V4Screens.kt when a god profile exists.

### Purpose
One deity: pujas, stories, festivals and chants.

### Layout
`GodPageScreen` uses `Ivory`, `TopBar`, and a scrolling column. When a v4 god profile exists, `V4GodPage` (`V4Screens.kt` line 127) replaces that layout: a large name, a symbol, and sections for pujas, stories, festivals and listen. Section headings use `headlineMedium`. Rows are `HandOff` or list rows with min height 56 dp. Exact art size is the modifier on `ImageOrFallback` in that function. Elevation is not defined. Pressed colour is not defined.

### Buttons and controls
A puja row opens the puja page. Stories opens Stories of this god, or a story. A festival opens Festival. Chant opens Start japam with that text id. Listen opens Shloka.

### Cards and rows
Live data is the deity or `GodProfile` from content, plus puja and story indexes. English names and counts are content fields, not string resources.

### Images and icons
Deity symbol or card image through `ImageOrFallback`. Top-bar home icon.

### Motion
None in the god page itself.

### States
Unknown deity id: the screen has no dedicated error string; the loaded model is null and the body is empty. Draft handling follows the content filter used by the caller. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `pujas_heading` | Pujas | see Layout | see Layout | see Layout | see Layout | see Layout |
| `stories_of` | Stories of %1$s › | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="festival"></a>
## Festival

Source: `app/src/main/java/app/sannidhi/ui/`…`V4Screens.kt` lines 224–337. Reference: `html/festival.html`. FestivalRoute.

### Purpose
One festival: stage, what to keep ready, the guided puja, and what comes after.

### Layout
`FestivalPage` (`V4Screens.kt` line 224). Background `Ivory`, `TopBar`. Stage chips are `StageChip`. Blocks `PreBlock` and `PostBlock` list samagri, wishes and links. `ListLine` and `ShareLine` are full-width rows, min height from their modifiers (56 dp where `heightIn` is set). Hero art, when present, is `SoftTholu` or an image. Elevation is not defined.

### Buttons and controls
Stage chips switch Prepare / the festival day / after. Share list and send wishes build a share intent. Start guided puja opens `PujaGuidedRoute`. A story row opens the story player.

### Cards and rows
All festival copy, dates and item lists come from festival content for `festivalId`. They are not hard-coded in Kotlin.

### Images and icons
Festival art asset through `SoftTholu`. No emoji. Top-bar icon.

### Motion
`SoftTholu`: 1900 ms when `mouse` is true, otherwise 3800 ms, linear, infinite restart (`SoftTholu.kt` line 50). Reduced motion (animator scale 0) holds the phase and draws no sway.

### States
Missing festival: not defined as a designed empty screen. Debug draft chip when the content status is draft and the build is debug. The home shopping row is the 7-day rule; this page itself does not hide at day 8.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `today` | Today | see Layout | see Layout | see Layout | see Layout | see Layout |
| `yesterday` | Yesterday | see Layout | see Layout | see Layout | see Layout | see Layout |
| `prepare_word` | Prepare | see Layout | see Layout | see Layout | see Layout | see Layout |
| `in_n_days` | In %1$d days | see Layout | see Layout | see Layout | see Layout | see Layout |
| `in_one_day` | In 1 day | see Layout | see Layout | see Layout | see Layout | see Layout |
| `day_n_of_m` | Day %1$d of %2$d | see Layout | see Layout | see Layout | see Layout | see Layout |
| `stage_pre` | Pre | see Layout | see Layout | see Layout | see Layout | see Layout |
| `stage_during` | During | see Layout | see Layout | see Layout | see Layout | see Layout |
| `stage_post` | Post | see Layout | see Layout | see Layout | see Layout | see Layout |
| `open_story` | Open the story | see Layout | see Layout | see Layout | see Layout | see Layout |
| `start_guided_puja` | Start guided puja | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="puja-page"></a>
## Puja page

Source: `app/src/main/java/app/sannidhi/ui/`…`PujaScreens.kt` lines 397–621. Reference: `html/puja-page.html`. PujaIdRoute.

### Purpose
The written puja: stages, steps, samagri ticks, mantras and naivedyam.

### Layout
Column, background `Ivory`, `TopBar`. A full-width button offers guided mode (`outlined` colours: content `Maroon`; container colour is not defined). `StageBar` sticks to the top of the list: three equal columns, label min height 48 dp, top padding 12 dp, `labelLarge`. Selected label `Maroon`, others `InkSoft`. Underline height 2 dp, `Gold` when selected and `Ivory` otherwise. The bar background is `Ivory`, horizontal padding 8 dp.
Each step is `StepCard`: horizontal margin 16 dp, vertical 8 dp, radius 24 dp, background `TintPuja`, inner padding 16 dp, gap 8 dp. Number circle 48 dp, border 1 dp `Gold`. Title `headlineMedium`. Play icon, when present, is 56 dp with 16 dp padding, tint `Maroon`. Samagri row min height 56 dp, radius 16 dp, background `Ivory`, padding 12 dp. Tick mark is a 28 dp circle, border 1 dp `Gold`, fill `Maroon` when ticked and `Ivory` when not. Count line min height 56 dp, `headlineMedium`. Guided text sizes, used when this card is inside guided mode: body 22 sp, mantra 30 sp. On this page those fall back to `bodyLarge` (18 sp) and 24 sp. `SacredText` line height is the font size × 1.45. Elevation is not defined.

### Buttons and controls
Guided mode opens `PujaGuidedRoute`. Stage labels scroll to that stage. The count line increments until `repeat`. The samagri row toggles `setSamagriTick` for this puja and date. Clear ticks wipes that set. Meaning toggles an inline gloss. Naivedyam opens that item. Katha opens the story. Script chips save the mantra script. The tick is a circle, not a Material checkbox, and the click is wired.

### Cards and rows
Steps, mantras and samagri come from the puja bundle in content. Tick state is DataStore for this puja id and the panchāṅgam date. Chant count is in memory for the visit.

### Images and icons
Step image or deity symbol via `ImageOrFallback`. Material play icon. `ModuleGlyph` only as a fallback inside `ImageOrFallback`.

### Motion
List scroll to a stage uses the default lazy-list animation. Duration is not defined in this file. No reduced-motion check.

### States
While the bundle is loading the list is empty; there is no spinner string. A step with no samagri omits that block. Draft content follows the repository filter. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `good_time_for_puja` | Good time for this puja today | see Layout | see Layout | see Layout | see Layout | see Layout |
| `till_time` | till %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `time_range` | %1$s–%2$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `draft` | draft | see Layout | see Layout | see Layout | see Layout | see Layout |
| `about_minutes` | about %1$d min | see Layout | see Layout | see Layout | see Layout | see Layout |
| `guided_mode` | Guided mode | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="guided-puja"></a>
## Guided puja

Source: `app/src/main/java/app/sannidhi/ui/`…`PujaScreens.kt` lines 622–818. Reference: `html/guided-puja.html`. PujaGuidedRoute.

### Purpose
The same steps, one at a time, with speech and a hands-free switch.

### Layout
`CloseBar` instead of `TopBar`: min height 64 dp, status-bar padding, horizontal 8 dp, vertical 4 dp. Close label is `×  ` plus `close`, `labelLarge`, `Maroon`, min height 56 dp. There is no Home control.
The current `StepCard` uses mantra 30 sp and body 22 sp. Hands-free is a Material `Switch`. Checked track `Maroon`, checked thumb `Ivory`. Unchecked colours are not defined. Elevation is not defined.

### Buttons and controls
Close pops the stack. The switch saves `handsFree` in DataStore. Speak, count, ticks and naivedyam behave as on the puja page. Audio is `GuidedPlayback` / `PujaPlaybackService`.

### Cards and rows
Same content bundle as the puja page. The visible step follows the cue from the player.

### Images and icons
Same as the puja page, plus the close text. No separate checkbox drawable.

### Motion
Lit mantra lines, if used, follow the player. This screen does not declare its own tween. Reduced motion is not checked here.

### States
No empty-puja design beyond an empty list. Hands-free starts from the saved setting. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `guided_counter` | %1$s · %2$d OF %3$d | see Layout | see Layout | see Layout | see Layout | see Layout |
| `hands_free` | Hands-free | see Layout | see Layout | see Layout | see Layout | see Layout |
| `screen_stays_on` | Screen stays on while guided mode is open. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `continue_from_step` | Continue from step %1$d? | see Layout | see Layout | see Layout | see Layout | see Layout |
| `continue_yes` | Continue | see Layout | see Layout | see Layout | see Layout | see Layout |
| `start_again` | Start again | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="calendar"></a>
## Calendar

Source: `app/src/main/java/app/sannidhi/ui/`…`CalendarScreens.kt` lines 123–339. Reference: `html/calendar.html`. CalendarRoute.

### Purpose
Today, the month, and the days that have an observance.

### Layout
`CalendarHomeScreen`. Background `Ivory`, `TopBar`. Scroll padding is set on the column in that function (16 dp where declared). `TodayCard` and `MonthGrid` / `DayCell` draw the month. Day cells use a `DayBubble` whose size is the modifier in `CalendarScreens.kt` (read with the spacing tokens for that file). Selected and today colours are the colours named in `DayCell`. Elevation is not defined. A month arrow is `MonthArrow`, min height 56 dp.

### Buttons and controls
A day with an observance opens Festival when `repository.festival(id)` exists, otherwise Observance. Find nakṣatra, Good day and My family are rows on this screen. Month arrows change the visible month.

### Cards and rows
Days and labels come from the calendar content for the city (`carriedDays`). Names of tithi, nakṣatra and māsa come from `master.json` through `Labels`. They are not string resources.

### Images and icons
`MoonGlyph` is a Canvas in `CalendarScreens.kt`. `ToneIcon` draws a small mark from the tone string. Top-bar icon.

### Motion
`TodayTimesPanel` / the day ribbon animates a marker with `tween(400)` (`TodayTimes.kt` line 123). If reduced motion is on, or there is no “now”, it snaps instead of animating.

### States
A day with no observance is not clickable. Year-not-loaded copy uses `calendar_year_coming` where that function shows it. The home 7-day shopping rule is not this screen.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `early_sadhana` | Early morning sādhana | see Layout | see Layout | see Layout | see Layout | see Layout |
| `good_to_begin` | Good time to begin | see Layout | see Layout | see Layout | see Layout | see Layout |
| `good_time_today` | Good time today | see Layout | see Layout | see Layout | see Layout | see Layout |
| `evening_lamp` | Evening lamp | see Layout | see Layout | see Layout | see Layout | see Layout |
| `till_time` | till %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `time_range` | %1$s–%2$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `module_calendar` | Calendar | see Layout | see Layout | see Layout | see Layout | see Layout |
| `cal_find_good` | Find a good day | see Layout | see Layout | see Layout | see Layout | see Layout |
| `cal_my_family` | My family | see Layout | see Layout | see Layout | see Layout | see Layout |
| `calendar_needs_city` | Pick your city to see the calendar. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `calendar_year_coming` | Calendar for this year is coming in the next update. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `find_my_nakshatra` | Find my nakṣatra | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="good-day"></a>
## Good day

Source: `app/src/main/java/app/sannidhi/ui/`…`GoodDayScreen.kt` lines 52–231. Reference: `html/good-day.html`. GoodDayRoute.

### Purpose
Finds a day that suits a purpose and a star.

### Layout
`Box` filling the screen, inner column background `Ivory`, `TopBar` titled `gd_title`. Scroll padding 16 dp, gap 12 dp. “For whom” is `titleLarge`, colour `Maroon`. Choice chips are `ChoiceChip`: selected and idle colours are in that function (Leaf / Ivory family; see the file). The why explanation is `WhySheet`, a `ModalBottomSheet`. Sheet container colour is the colour passed there. Drag-handle size is not defined (Material default). Elevation is not defined.

### Buttons and controls
Who, category, item and span chips change the query. A result row opens the why sheet. Add star opens Find nakṣatra. Showing more reveals the next results (`shown` starts at 5).

### Cards and rows
Categories and items come from the muhūrtam content pack. People come from Room. Matching days come from `GoodDay` over `carriedDays`. Draft chip `gd_draft` only in debug when the pack status is draft.

### Images and icons
Top bar only, unless a chip draws none. No Canvas on the sheet beyond what the file declares.

### Motion
None of its own. Sheet enter animation is Material and its duration is not defined here.

### States
No people and no star: the add-star row is the path. No hits: the list is empty; a dedicated empty sentence is whichever string that branch uses in the file (see the key table). The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `gd_title` | Find a good day | see Layout | see Layout | see Layout | see Layout | see Layout |
| `gd_draft` | draft | see Layout | see Layout | see Layout | see Layout | see Layout |
| `gd_for_whom` | For whom | see Layout | see Layout | see Layout | see Layout | see Layout |
| `gd_me` | Me | see Layout | see Layout | see Layout | see Layout | see Layout |
| `gd_days_30` | Next 30 days | see Layout | see Layout | see Layout | see Layout | see Layout |
| `gd_days_60` | Next 60 days | see Layout | see Layout | see Layout | see Layout | see Layout |
| `gd_show` | Show good days | see Layout | see Layout | see Layout | see Layout | see Layout |
| `gd_need_star` | Add a birth star to rank the day for you | see Layout | see Layout | see Layout | see Layout | see Layout |
| `gd_none` | No matching day in this window yet | see Layout | see Layout | see Layout | see Layout | see Layout |
| `gd_more` | Show more | see Layout | see Layout | see Layout | see Layout | see Layout |
| `cat_vehicles` | Vehicles | see Layout | see Layout | see Layout | see Layout | see Layout |
| `cat_gold` | Gold, silver, jewellery | see Layout | see Layout | see Layout | see Layout | see Layout |
| `cat_home` | Home and electronics | see Layout | see Layout | see Layout | see Layout | see Layout |
| `cat_starting` | Starting things | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_bicycle` | Bicycle | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_bike` | Bike | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_scooter` | Scooter | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_car` | Car | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_tractor` | Tractor | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_gold` | Gold | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_silver` | Silver | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_jewellery` | Jewellery | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_home` | Home | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_electronics` | Electronics | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_course` | A course | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_exams` | Exams | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_job` | A job | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_business` | A business | see Layout | see Layout | see Layout | see Layout | see Layout |
| `item_journey` | A journey | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="kutumbam"></a>
## Kuṭumbam list

Source: `app/src/main/java/app/sannidhi/ui/`…`KutumbamUi.kt` lines 243–281. Reference: `html/kutumbam.html`. FamilyRoute draws KutumbamScreen, which starts on this page.

### Purpose
The people in the family, and the door to add someone.

### Layout
`PeoplePage` in `KutumbamUi.kt`. The screen behind is `Base` `#EBDCC3` plus `HomeCreeper` (same drawing as Home). `KutBar`: row min height 64 dp. Back chip width 110 dp, min height 56 dp, radius 14 dp, background home-like `Surface` at alpha 0.85, padding 10 dp, text `‹ ` plus Back, `Maroon`, bold. Title is the app language’s serif (Cormorant, Noto Serif Telugu, or Noto Serif Devanagari) at 22 sp, colour home `Ink` `#26170F`, one line. Subtitle Inter SemiBold 13 sp, colour `Muted`. Home chip min height 56 dp, radius 14 dp, same surface, Material home icon tinted `Maroon`. The icon’s dp size is not defined (icon default).
Person row: bottom margin 10 dp, min height 88 dp, radius 20 dp, background `Surface` `#FFF9EF`, border 1 dp ink at alpha 0.07, padding 12 dp. Mark is 56 dp, circle, cream fill, border 1.5 dp `Hair`. Name serif 21 sp, one line. Next line Inter SemiBold 13 sp, top 4 dp. Count Inter Bold 12 sp, `Muted`.
Add button: top 6 dp, min height 56 dp, radius 20 dp, border 2 dp home `Gold` `#C9993A`, background surface at alpha 0.6, padding 16 dp, label bold 16 sp, `Maroon`, centred. Note: top 14 dp, bottom 28 dp, 13 sp, `Muted`, centred. Horizontal page padding 16 dp. Elevation is not defined. Pressed colour is not defined.

### Buttons and controls
Back pops the route. Home goes to Home. A person row opens the person page inside `KutumbamScreen`. Add opens the add-someone sheet. `FamilyListScreen`’s `onPerson` and `onWish` parameters are unused.

### Cards and rows
People and days are Room (`HouseholdRepository`). The next line is the soonest `nextFamilyDate` for that person’s days. Empty list shows no rows, only Add and the note. Names are what was saved. Relation labels are string resources. Sample names from the HTML spec are not in the app.

### Images and icons
`FamilyMark` is a Canvas figure in `KutumbamUi.kt` (`FamilyMark`, kind child / adult / elder, with or without a bun). `HomeCreeper`. Material home icon.

### Motion
The creeper does not animate. Home’s reduced-motion flag is not read here.

### States
Empty: no person rows. No loading or error string. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `kut_title` | Kuṭumbam | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_sub` | Family days, kept by tithi | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_add` | + Add someone | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_note` | Saved on this phone only. Birth details stay here. | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="kutumbam-person"></a>
## Kuṭumbam person

Source: `app/src/main/java/app/sannidhi/ui/`…`KutumbamUi.kt` lines 319–376. Reference: `html/kutumbam-person.html`. Internal page. Not a navigation route.

### Purpose
One person: birth line, star line, and their occasions.

### Layout
`PersonPage`. Same creeper and `KutBar`, back word is the Kuṭumbam title. Identity card: full width, radius 20 dp, `Surface`, border 1 dp ink at 0.07, padding 14 dp. Relation and birth line Inter SemiBold 13 sp, `Muted`. Star line is bold. Occasion cards are `OccasionCard`: bottom margin 10 dp, radius 20 dp, padding 14 dp. Tint is `TintShloka` for wedding, `TintSank` for remembrance, otherwise `TintFam`. Kind eyebrow Inter Bold 12 sp, `Muted`. Title is the kind label again, serif 22 sp. Chip radius 999 dp, background `Cream`, border 1 dp `Hair`, horizontal padding 10 dp, vertical 4 dp, bold 13 sp. Facts are `Fact`. Add-occasion control matches the list’s gold outline button. Elevation is not defined.

### Buttons and controls
Birth row opens the birth sheet. An occasion card opens the occasion page. Add opens the occasion sheet.

### Cards and rows
The person and days are the Room row. Star text is built from `master.json` names for the saved nakṣatra, pāda, rāśi and tithi. If the time was not known, the star line is `kut_need_time`. If birth was never saved, `kut_birth_missing`.

### Images and icons
`FamilyMark` at the size used on this page. Creeper.

### Motion
None.

### States
No days: `kut_add_first`. Near a boundary, the star line appends `kut_verify`. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `kut_title` | Kuṭumbam | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_birth_add` | Add birth details › | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_birth_edit` | Edit birth details › | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_days` | Days | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_add_first` | No days yet. Add the first one below. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_add_occ` | + Add an occasion | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="kutumbam-occasion"></a>
## Kuṭumbam occasion

Source: `app/src/main/java/app/sannidhi/ui/`…`KutumbamUi.kt` lines 418–488. Reference: `html/kutumbam-occasion.html`. Internal page.

### Purpose
One family day: tithi, English date, star, wish, and which reminders are kept.

### Layout
`OccasionPage`. `KutBar` title is the kind label; subtitle is the next date; back word is the person’s name. Header card uses the same tint rule as the occasion card, padding 14 dp. Wish is 19 sp, colour `#5A1520` (a literal in this file, not a theme name). Fact row gap 8 dp. Reminder block: radius 20 dp, `Surface`, horizontal padding 14 dp. Each switch row min height 56 dp. Switch colours are not defined (Material defaults). Note is 13 sp, `Muted`, vertical padding 14 dp. Elevation is not defined.

### Buttons and controls
Four switches: week, day, three days before, on the day. Toggling saves the day with a comma-separated `remind` string. Ideas and share, when the wish exists, open the ideas block or a share intent. No alarm is scheduled.

### Cards and rows
Wish, dishes and acts come from the family content pack for the occasion kind. Tithi prefers the panchāṅgam day when the date is in `carriedDays` and no clock time was entered; otherwise `readBirth`.

### Images and icons
None beyond the bar icon and creeper.

### Motion
None.

### States
No wish in the pack: the wish block is omitted. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `kut_tithi` | Tithi | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_verify` | verify | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_english` | English date | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_star` | Star | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_birth_add` | Add birth details › | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_rashi` | Rāśi | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_ideas` | Ideas for the day | see Layout | see Layout | see Layout | see Layout | see Layout |
| `share_wishes` | Send wishes | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_reminder` | Reminder | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_remind_note` | The chosen days are saved on this phone. | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="kutumbam-add-person"></a>
## Add someone

Source: `app/src/main/java/app/sannidhi/ui/`…`KutumbamUi.kt` lines 489–530. Reference: `html/kutumbam-add-person.html`. Modal bottom sheet.

### Purpose
Two steps: who they are, then child, adult or elder.

### Layout
Material `ModalBottomSheet`, container `Surface` `#FFF9EF`, skip the partial state. Title serif 26 sp, horizontal padding 18 dp. Step line 13 sp, `Muted`, padding 18 dp horizontal and 8 dp vertical. Chips are `ChipWrap`: min height 48 dp on the chip, radius 999 dp. Selected fill is home maroon, unselected is a hairline. The name field is `Field`, max 30 characters. Footer buttons are `SheetButton`, min height 56 dp, gap 10 dp, padding 18 dp. Filled button is maroon with cream text. Soft button is an outline. Sheet elevation is not defined in this file.

### Buttons and controls
Next goes to step 2. Back returns to step 1. Cancel dismisses. Save creates a person in Room with the last settings city, or Hyderabad, and opens the person page. It does not create a day. A saved toast sheet then shows `kut_person_saved` and Done.

### Cards and rows
Relations are the fixed ids in `KutumbamUi.kt` (`amma` through `other`), labelled with string resources. Age is child, adult or elder.

### Images and icons
None in the sheet. The mark is drawn later on the person row.

### Motion
Sheet animation duration is not defined (Material).

### States
No error state. Name may be blank. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `kut_add_title` | Add someone | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_who` | Step %1$d of 2 · Who are they? | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_age_step` | Step %1$d of 2 · How old? | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_relation` | Relationship | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_name_optional` | Name (optional) | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_name_hint` | Leave empty to show just the relation | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_cancel` | Cancel | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_next` | Next | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_age_hint` | Sets the character on the card. You can change it later. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `back` | Back | see Layout | see Layout | see Layout | see Layout | see Layout |
| `fam_save` | Save | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="kutumbam-add-occasion"></a>
## Add an occasion

Source: `app/src/main/java/app/sannidhi/ui/`…`KutumbamUi.kt` lines 533–617. Reference: `html/kutumbam-add-occasion.html`. Modal bottom sheet.

### Purpose
Three steps: kind, date and optional time, then reminders.

### Layout
Same sheet chrome as add-someone. Date menus are year, month, day. Occasion years run from 1900 to five years after the panchāṅgam year. A tithi preview box has radius 16 dp, border 1.5 dp `Gold`, padding 12 dp. Reminder chips are multi-select, default `three` and `on`. Preview card radius 18 dp, border 1.5 dp `Hair`, padding 14 dp.

### Buttons and controls
Next requires a date before step 3. Save calls `household.saveDay` and does not delete other days. Wedding uses the date chip; other kinds use the tithi chip (`byStar`).

### Cards and rows
The preview is computed, not a sample. Tithi text uses the calendar when the date is loaded and no clock time is set.

### Images and icons
None.

### Motion
None of its own.

### States
Save does nothing if the date failed to parse. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `kut_occ_title` | Add an occasion | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_occ_1` | Step 1 of 3 · What is it? | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_occ_2` | Step 2 of 3 · Date and time | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_occ_3` | Step 3 of 3 · Reminders | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_cancel` | Cancel | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_next` | Next | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_time` | Time of birth | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_verify` | verify | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_tithi` | Tithi | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_tithi_hint` | Worked out from the date and time. Shown with the English date below. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `back` | Back | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_remind` | Remind me | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_english` | English date | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_reminder` | Reminder | see Layout | see Layout | see Layout | see Layout | see Layout |
| `fam_save` | Save | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="kutumbam-birth"></a>
## Birth details

Source: `app/src/main/java/app/sannidhi/ui/`…`KutumbamUi.kt` lines 618–717. Reference: `html/kutumbam-birth.html`. Modal bottom sheet. Result from BirthMoon.readBirth.

### Purpose
Birth date, time and place, and the live star line.

### Layout
Same sheet. Year menu runs from 1900 through the panchāṅgam year. Future birth dates are blocked with `kut_future`. Years before 1900 with `kut_too_early`. Time is hour, minute and AM/PM, or “I don’t know the time”. Place is a filter over the cities in `master.json` (all stored as `Asia/Kolkata` in this build). The result box uses the same gold border as the occasion preview. The engine note is 13 sp, `Muted`, top 6 dp. Sun rāśi is stored and not shown.

### Buttons and controls
Save writes the person fields and `engine_version` `1.0.0` when a time was read. It does not call a server. Without a time, star and tithi are cleared and the person page shows `kut_need_time`.

### Cards and rows
The live line is `kut_star_line`: nakṣatra, pāda, moon rāśi, tithi, names from master data. `nearEdge` appends `kut_verify`.

### Images and icons
None.

### Motion
None.

### States
Missing place falls back to the person’s place, then the settings city, then the city id `hyderabad`. The result is provisional; the note says so. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `kut_too_early` | Use a date from 1900 onwards | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_future` | Use a date up to today | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_need_time` | Add the time of birth to see the star | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_birth_title` | Birth details | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_birth_hint` | Used only to work out the star and tithi. Stays on this phone. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_date` | Date of birth | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_time` | Time of birth | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_dont_know` | I don't know the time | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_place` | Place of birth | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_change_place` | Change place | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_star` | Star | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_tithi` | Tithi | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_engine_note` | Star, pāda, rāśi and tithi are worked out on this phone for this date, time and place. Provisional until checked against the panchāṅgam. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kut_cancel` | Cancel | see Layout | see Layout | see Layout | see Layout | see Layout |
| `fam_save` | Save | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="family-day"></a>
## Family day

Source: `app/src/main/java/app/sannidhi/ui/`…`FamilyScreens.kt` lines 66–125. Reference: `html/family-day.html`. FamilyDayRoute. Separate from the Kuṭumbam occasion page.

### Purpose
The older occasion page still registered as `FamilyDayRoute`.

### Layout
Column, background `Ivory` (theme, not the Kuṭumbam base). `TopBar` titled `fam_title`. Body padding 16 dp, gap 12 dp. Name is `headlineMedium`, `Maroon`. Kind is `titleLarge`, `Ink`. Wish, meaning, dishes and acts are `bodyLarge`. Share is `labelLarge`, `Maroon`, min height 56 dp, vertical padding 12 dp. Elevation is not defined.

### Buttons and controls
Share, only for birthday or wedding, opens a text share sheet with the wish line, then calls `onWish`. The route passes `onWish = {}`, so that callback does nothing. The share sheet itself still opens.

### Cards and rows
Person, day, wishes, dishes and acts from Room and the family pack. Dish lines use `dish.dish` and `dish.why_en` from content.

### Images and icons
Top bar only.

### Motion
None.

### States
Missing day or person: `fam_empty`. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `fam_title` | My family | see Layout | see Layout | see Layout | see Layout | see Layout |
| `fam_empty` | People you add stay on this phone | see Layout | see Layout | see Layout | see Layout | see Layout |
| `share_wishes` | Send wishes | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="with-others"></a>
## With others

Source: `app/src/main/java/app/sannidhi/ui/`…`GroupScreens.kt` lines 54–132. Reference: `html/with-others.html`. WithOthersRoute.

### Purpose
Starts a chant group that lives on this phone.

### Layout
`Ivory`, `TopBar`, form fields `Field` and picks `Pick` in `GroupScreens.kt`. Fields are labelled rows. Primary action uses the leaf or maroon button defined in that file (min height 56 dp where `heightIn` is set). Elevation is not defined.

### Buttons and controls
Save creates the group in Room and opens the group page. Back and Home use the top bar.

### Cards and rows
The form is local state until save. No server list.

### Images and icons
Top bar only.

### Motion
None.

### States
Invalid name shows `sk_name_bad`. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `sk_name_bad` | Use a group name of 3 to 40 letters, without numbers or links | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_with_others` | With others | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_group_name` | Group name | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_your_name` | Your name | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_code_only` | Code only | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_open` | Open | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_create` | Begin together | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="join-group"></a>
## Join a group

Source: `app/src/main/java/app/sannidhi/ui/`…`GroupScreens.kt` lines 133–176. Reference: `html/join-group.html`. JoinGroupRoute.

### Purpose
Opens a group that is already on this phone by its code.

### Layout
`Ivory`, `TopBar`, a code field and a join button. Spacing follows `GroupScreens.kt` (padding 16 dp on the column). Elevation is not defined.

### Buttons and controls
Join looks up the code locally. A miss shows `sk_code_bad`. A hit opens the group page.

### Cards and rows
Groups are Room rows.

### Images and icons
Top bar only.

### Motion
None.

### States
Bad code is the error state. Empty code does not invent a group. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `sk_code_bad` | This code doesn't match. Check and try again. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_join` | Join | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_have_code` | Have a code | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="group-page"></a>
## Group

Source: `app/src/main/java/app/sannidhi/ui/`…`GroupScreens.kt` lines 177–240. Reference: `html/group-page.html`. GroupPageRoute.

### Purpose
The group name, the day count, and a way into the chant.

### Layout
`Ivory`, `TopBar`. Body text uses `headlineMedium` for the name and `bodyLarge` for the day line (`sk_day_of`, `sk_you`). Chant is a full-width button, min height 56 dp. Elevation is not defined.

### Buttons and controls
Chant opens `SankalpamPlayRoute` for the group’s japam.

### Cards and rows
Group and totals from Room and the practice repository. Day index is days since the start, at least 1.

### Images and icons
Top bar only.

### Motion
None.

### States
Missing group: the screen leaves or shows an empty column; a dedicated error string is not defined beyond what the function returns early. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `sk_with_others` | With others | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_day_of` | Day %1$d of %2$d | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_you` | You · %1$d so far | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_chant_now` | Chant now | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_code_hint` | Anyone with this code can join | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_copy` | Copy | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_share` | Share on WhatsApp | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="observance"></a>
## Observance

Source: `app/src/main/java/app/sannidhi/ui/`…`CalendarScreens.kt` lines 625–808. Reference: `html/observance.html`. CalendarObsRoute, used when the id is not a festival.

### Purpose
One calendar day that is not a full festival page: text, links to puja, story and naivedyam.

### Layout
`ObservanceScreen`. `Ivory`, `TopBar`. Scroll padding 16 dp. Title `headlineMedium`. Body and sacred lines use `SacredLine` / `bodyLarge` or `SacredText` at 24 sp unless the call sets another size. Linked rows are min height 56 dp. Elevation is not defined.

### Buttons and controls
Puja, story, naivedyam and katha rows navigate as named in `SannidhiNavHost`.

### Cards and rows
The observance record from content. Draft chip only in debug.

### Images and icons
Optional image through `ImageOrFallback`. `MoonGlyph` when the day shows the moon. Top bar.

### Motion
None declared on this screen.

### States
Unknown id: empty body, no designed error string. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `section_special` | Special | see Layout | see Layout | see Layout | see Layout | see Layout |
| `section_families` | What families do | see Layout | see Layout | see Layout | see Layout | see Layout |
| `section_history` | History | see Layout | see Layout | see Layout | see Layout | see Layout |
| `section_regional` | Regional notes | see Layout | see Layout | see Layout | see Layout | see Layout |
| `action_puja` | Puja › | see Layout | see Layout | see Layout | see Layout | see Layout |
| `action_story` | Story › | see Layout | see Layout | see Layout | see Layout | see Layout |
| `action_naivedyam` | Naivedyam › | see Layout | see Layout | see Layout | see Layout | see Layout |
| `draft` | draft | see Layout | see Layout | see Layout | see Layout | see Layout |
| `chavithi_katha_parts` | Chavithi katha · 2 parts | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="naivedyam"></a>
## Naivedyam

Source: `app/src/main/java/app/sannidhi/ui/`…`NaivedyamScreen.kt` lines 52–156. Reference: `html/naivedyam.html`. NaivedyamRoute.

### Purpose
One offering: name, regional forms, and links back to a day or a puja.

### Layout
`NaivedyamScreen`. `Ivory`, `TopBar`. Image area uses `ImageOrFallback`. Form cards are `FormCard`, radius and padding as in that function (16 dp padding is the file’s card padding). Body `bodyLarge`. Elevation is not defined.

### Buttons and controls
Observance and puja links navigate. No tick control.

### Cards and rows
The item and its regional forms come from naivedyam content. Region names come from master data.

### Images and icons
Content image or symbol. `hasInternet` only decides whether a remote image path is attempted. There is no offline banner string in this function.

### Motion
None.

### States
Unknown item: empty. Missing image: fallback glyph, not a grey box (`ImageOrFallback`). The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `why_offering` | Why this offering | see Layout | see Layout | see Layout | see Layout | see Layout |
| `offered_on` | Offered on | see Layout | see Layout | see Layout | see Layout | see Layout |
| `recipes_differ` | Recipes differ in every home. Ask an elder, or search for '%1$s'. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `search_offering` | Search | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="shloka"></a>
## Shloka

Source: `app/src/main/java/app/sannidhi/ui/`…`ShlokaScreens.kt` lines 42–98. Reference: `html/shloka.html`. ShlokaRoute.

### Purpose
A list of texts to read or to start as a japam.

### Layout
Column, background `Ivory`, `TopBar` titled `module_shloka`. Empty state: `shloka_empty`, `bodyLarge`, `Ink`, padding 16 dp. Otherwise a lazy column, content padding 16 dp, gap 8 dp. Each row is full width, min height 56 dp, vertical padding 8 dp. Title `bodyLarge` or the style set on that `Text` (see the file: title uses the default body). Deity line is `InkSoft`. Elevation is not defined. Pressed colour is not defined.

### Buttons and controls
A row opens Start japam with that text id.

### Cards and rows
`repository.textIndex()`, dropping retired texts, and dropping drafts unless the build is debug. Sorted by the title in the app language.

### Images and icons
Top bar only.

### Motion
None.

### States
Empty list shows `shloka_empty`. No error state. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `module_shloka` | Shloka | see Layout | see Layout | see Layout | see Layout | see Layout |
| `shloka_empty` | Ślokas for this language are coming in the next update. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `draft` | draft | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="sankalpam-home"></a>
## Sankalpam

Source: `app/src/main/java/app/sannidhi/ui/`…`SankalpamScreens.kt` lines 94–212. Reference: `html/sankalpam-home.html`. SankalpamRoute.

### Purpose
Doors into a personal japam or a group, then the list of japams.

### Layout
Column, background `Ivory`, `TopBar`. Door row padding 16 dp, gap 12 dp. Each `Door` is height 148 dp, radius 20 dp, background `TintSankalpam`, padding 12 dp, gap 4 dp. Title `titleLarge` (Cormorant 22/28), colour `LeafDark`. Line `bodyLarge`, `Ink`.
The list fills the rest. Empty japam: a `LeafButton` (full width, min height 56 dp, radius 16 dp, `Leaf` background, `Ivory` label, `labelLarge`) and `japam_empty` in `bodyLarge`, `InkSoft`. A card is `SankalpamCard`, radius 24 dp. Completed list uses `Surface` cards, radius 24 dp, padding 16 dp.
Bottom texts `sk_have_code` and `sk_completed` are `labelLarge`, `Maroon`, min height 56 dp, padding 16×12 dp. Disabled `LeafButton` uses `LeafBorder` and `InkSoft`. Elevation is not defined. Pressed colour is not defined.

### Buttons and controls
“For me” opens Start japam. “With others” opens With others. “Have a code” opens Join. “Completed” toggles the tab in DataStore. A card opens the player or the completed page. Start another uses `start_japam_plus`.

### Cards and rows
Active and completed japams from Room, titles from content. Waiting state is when today is before `startDate`.

### Images and icons
Top bar only. No bead canvas on this screen (that is the player and the home module).

### Motion
None.

### States
Empty active list: `japam_empty`. Empty completed list: `completed_empty`. No error state. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `module_sankalpam` | Sankalpam | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_for_me` | For me | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_for_me_line` | Your own japam, your pace | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_with_others` | With others | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_with_others_line` | Chant together toward one goal | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_have_code` | Have a code | see Layout | see Layout | see Layout | see Layout | see Layout |
| `sk_completed` | Completed | see Layout | see Layout | see Layout | see Layout | see Layout |
| `start_japam` | Start a japam | see Layout | see Layout | see Layout | see Layout | see Layout |
| `japam_empty` | Chant alone at your own pace. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `start_japam_plus` | + Start a japam | see Layout | see Layout | see Layout | see Layout | see Layout |
| `completed_empty` | Completed sankalpams will be kept here. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `offered_line` | %1$s offered · %2$d days · ended %3$s | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="sankalpam-new"></a>
## Start a japam

Source: `app/src/main/java/app/sannidhi/ui/`…`SankalpamScreens.kt` lines 258–521. Reference: `html/sankalpam-new.html`. SankalpamNewRoute.

### Purpose
Chooses the text, the count and the number of days, then starts.

### Layout
`Ivory`, `TopBar`. Chips are `LeafChip`: min height 56 dp, radius 999 dp, horizontal and vertical padding 16 dp, `labelLarge`. Selected: background `Leaf`, text `Ivory`, border 1 dp `Leaf`. Idle: background `Ivory`, text `Ink`, border 1 dp `LeafBorder`. Number fields are `NumberField`. The start control is `LeafButton`. Elevation is not defined.

### Buttons and controls
Start writes a `Sankalpam` row and replaces this route with the player. Back and Home pop or go Home.

### Cards and rows
Texts and mantras from content. Prefill comes from the route arguments (`textId`, `goal`, `days`). Goal −1 means “not prefilled”.

### Images and icons
Top bar only.

### Motion
None.

### States
Start stays disabled until a text and a valid count exist (`LeafButton` disabled colours). No separate error sentence beyond validation in the file. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `start_japam` | Start a japam | see Layout | see Layout | see Layout | see Layout | see Layout |
| `step_of` | %1$d of %2$d | see Layout | see Layout | see Layout | see Layout | see Layout |
| `choose_a_god` | Choose a god | see Layout | see Layout | see Layout | see Layout | see Layout |
| `coming_later` | coming later | see Layout | see Layout | see Layout | see Layout | see Layout |
| `choose_what_to_chant` | Choose what to chant | see Layout | see Layout | see Layout | see Layout | see Layout |
| `has_recording` | recording | see Layout | see Layout | see Layout | see Layout | see Layout |
| `draft` | draft | see Layout | see Layout | see Layout | see Layout | see Layout |
| `continue_step` | Continue | see Layout | see Layout | see Layout | see Layout | see Layout |
| `change_choice` | Change › | see Layout | see Layout | see Layout | see Layout | see Layout |
| `goal_label` | Goal | see Layout | see Layout | see Layout | see Layout | see Layout |
| `days_label` | Days | see Layout | see Layout | see Layout | see Layout | see Layout |
| `one_masam` | One māsam | see Layout | see Layout | see Layout | see Layout | see Layout |
| `other_number` | Other | see Layout | see Layout | see Layout | see Layout | see Layout |
| `starts_label` | Starts | see Layout | see Layout | see Layout | see Layout | see Layout |
| `today` | Today | see Layout | see Layout | see Layout | see Layout | see Layout |
| `starts_tomorrow` | Tomorrow | see Layout | see Layout | see Layout | see Layout | see Layout |
| `starts_pick_date` | Pick a date | see Layout | see Layout | see Layout | see Layout | see Layout |
| `reason_optional` | Reason (optional) | see Layout | see Layout | see Layout | see Layout | see Layout |
| `reason_help` | Only you see this, on this phone. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `choose_chant_error` | Choose what you will chant | see Layout | see Layout | see Layout | see Layout | see Layout |
| `goal_zero_error` | Enter a goal above zero | see Layout | see Layout | see Layout | see Layout | see Layout |
| `start_action` | Start | see Layout | see Layout | see Layout | see Layout | see Layout |
| `save_plan` | Save | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="sankalpam-player"></a>
## Japam player

Source: `app/src/main/java/app/sannidhi/ui/`…`SankalpamPlayer.kt` lines 103–366. Reference: `html/sankalpam-player.html`. SankalpamPlayRoute. No Home control.

### Purpose
Counts a japam with a ring, a name list, and play controls. Audio can keep going in a foreground service.

### Layout
No `TopBar` and no Home. A back control pops the stack. The ring is `Ring` in `SankalpamPlayer.kt` (line 381): a tappable circle. Names are `LitRow`. Fill and ink animate. Controls are `PlayerControls`. Sheets: hand count, about, and edit goal (`ModalBottomSheet`). Their container colours are set in those functions. Elevation of the screen is not defined.

### Buttons and controls
The ring adds one when enabled. Play and pause talk to `Playback`. Edit saves a new goal and day count. Leaving the screen does not stop playback; the now-playing bar appears on other screens.

### Cards and rows
The row is the Room sankalpam. Names and the mantra come from content. The running total is the practice repository.

### Images and icons
The ring is Canvas or a box drawn in `Ring`. No `res/drawable` artwork.

### Motion
`LitRow`: colour tween 120 ms, easing not defined (`SankalpamPlayer.kt` line 368). Reduced motion is not checked, so the 120 ms tween still runs.

### States
A missing id finishes or shows nothing; a designed error string is not defined. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `goal_reached_line` | Goal reached · %1$s · keep chanting | see Layout | see Layout | see Layout | see Layout | see Layout |
| `player_today_total` | Today %1$s · Total %2$s of %3$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `module_sankalpam` | Sankalpam | see Layout | see Layout | see Layout | see Layout | see Layout |
| `player_japam_day` | My japam · day %1$d of %2$d | see Layout | see Layout | see Layout | see Layout | see Layout |
| `about_action` | About | see Layout | see Layout | see Layout | see Layout | see Layout |
| `done_reading` | Done | see Layout | see Layout | see Layout | see Layout | see Layout |
| `reading_added` | 1 reading added | see Layout | see Layout | see Layout | see Layout | see Layout |
| `starts_tomorrow` | Tomorrow | see Layout | see Layout | see Layout | see Layout | see Layout |
| `player_starts` | Starts %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="sankalpam-done"></a>
## Completed japam

Source: `app/src/main/java/app/sannidhi/ui/`…`SankalpamScreens.kt` lines 522–623. Reference: `html/sankalpam-done.html`. SankalpamDoneRoute.

### Purpose
A finished japam, with a way to start the same one again.

### Layout
`Ivory`, `TopBar`. Summary text `headlineMedium` and `bodyLarge`. Start again is `LeafButton` or `OutlineButton` as written in `CompletedJapamScreen`. Elevation is not defined.

### Buttons and controls
Start again navigates to Start japam with the same text, goal and days.

### Cards and rows
The completed Room row and its total.

### Images and icons
Top bar only.

### Motion
None.

### States
Missing id: empty. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `tab_completed` | Completed | see Layout | see Layout | see Layout | see Layout | see Layout |
| `offered_line` | %1$s offered · %2$d days · ended %3$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `about_only_you` | only you see this | see Layout | see Layout | see Layout | see Layout | see Layout |
| `start_again` | Start again | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kind_ashtottara` | Aṣṭottaram | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kind_sahasranama` | Sahasranāmam | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kind_stotram` | Stotram | see Layout | see Layout | see Layout | see Layout | see Layout |
| `kind_mantra` | Mantra | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="stories-home"></a>
## Stories

Source: `app/src/main/java/app/sannidhi/ui/`…`StoriesScreens.kt` lines 121–216. Reference: `html/stories-home.html`. StoriesRoute.

### Purpose
Gods that have stories, and a way into each story.

### Layout
`Ivory`, `TopBar`. A search box (`SearchBox`) and language chips (`LangChip`) when the debug story-search flag is on; otherwise search is hidden. Deity cards use `KathaCard` / story cards: radius 24 dp where that card sets it, image through `ImageOrFallback`. Padding on the list is 16 dp. Elevation is not defined.

### Buttons and controls
A god opens Stories of that god. A story opens the player. Language chips change the story language for playback, not the whole app, where `onLang` is wired that way in the file.

### Cards and rows
Story index and deities from content. Drafts hidden in release.

### Images and icons
Covers and symbols from content. `ModuleGlyph` kind Stories as fallback.

### Motion
None on the list.

### States
No stories: the list is empty. A dedicated empty sentence is whichever branch the file has; if there is no string, empty copy is not defined. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `module_stories` | Stories | see Layout | see Layout | see Layout | see Layout | see Layout |
| `for_today` | FOR TODAY · %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `chavithi_katha` | The Chavithi katha | see Layout | see Layout | see Layout | see Layout | see Layout |
| `stories_ages` | Stories of the gods · Read or watch, for every age | see Layout | see Layout | see Layout | see Layout | see Layout |
| `stories_count_one` | 1 story | see Layout | see Layout | see Layout | see Layout | see Layout |
| `stories_count` | %1$d stories | see Layout | see Layout | see Layout | see Layout | see Layout |
| `god_stories_talkback` | %1$s, %2$d stories | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

<a id="stories-deity"></a>
## Stories of one god

Source: `app/src/main/java/app/sannidhi/ui/`…`StoriesScreens.kt` lines 217–266. Reference: `html/stories-deity.html`. StoriesGodRoute.

### Purpose
The stories of one deity.

### Layout
`Ivory`, `TopBar` with the deity name from content (the title argument is not a string resource). List of `StoryCard`. Card min height and radius are the modifiers in `StoryCard` (radius 24 dp, padding 16 dp where declared). Elevation is not defined.

### Buttons and controls
A card opens `StoryRoute` for that id.

### Cards and rows
Stories whose deity id matches, from the story index.

### Images and icons
Cover via `ImageOrFallback`.

### Motion
None.

### States
No stories: empty list. Unknown deity: empty title area. The 7-day rule is not here.

### Text

No `stringResource` keys in this range. Visible words come from content or are not defined as string resources.


<a id="story-player"></a>
## Story player

Source: `app/src/main/java/app/sannidhi/ui/`…`StoriesScreens.kt` lines 267–1105. Reference: `html/story-player.html`. StoryRoute.

### Purpose
Reads or plays one story, beat by beat, with a film when the content has one.

### Layout
`TopBar`. `CoverPage` then `BeatPage` / `BeatPlayer`. `TouchImage` is the picture. `StepButton` is at least a 56 dp target (the modifier passed in). `ChoiceButton` and `ParentLink` are the other controls. A film uses `StoryFilm` (a player surface). When the film URL is missing, the text is `film_not_ready`. Body type is `bodyLarge` unless a beat sets `SacredText`. Elevation is not defined.

### Buttons and controls
Next, previous and the step buttons change the beat. Those buttons are the visible alternative to dragging the picture. Language chips pick the narration language. A puja link opens the puja. Back returns. “Back to stories” pops to the deity list. Hands-free and auto-advance switches are `SwitchRow` where the screen shows them.

### Cards and rows
Story, beats, covers and audio URLs come from content. Series playback uses the ids passed on `StoryRoute`.

### Images and icons
Cover and beat images from content. No emoji. Gesture hints are the step buttons, not an icon font.

### Motion
`TouchImage` (`StoriesScreens.kt` from line 748):
| Animation | Duration | Easing | What moves |
|---|---|---|---|
| halo | 1200 ms | keyframes | halo alpha |
| rotation | 600 ms | keyframes | picture rotation back to 0 |
| drop hide / show | 500 ms | tween, easing not defined | alpha and offsetY |
| settle scale | 400 ms | tween, easing not defined | scale and alpha |
| offset return | 600 ms | keyframes | offsetY |
| hand pulse | 700 ms | tween, reverse, infinite | a hand hint scale |
Reduced motion is not checked. These tweens run even when the system animator scale is 0.

### States
`film_not_ready` when the film is absent. Missing story: the player does not invent beats. Audio errors are not given a separate designed screen in this file. The 7-day rule is not here.

### Text

| Key | English | Font | Weight | Size | Line height | Colour |
|---|---|---|---|---|---|---|
| `close` | Close | see Layout | see Layout | see Layout | see Layout | see Layout |
| `lang_te_short` | తె | see Layout | see Layout | see Layout | see Layout | see Layout |
| `lang_hi_short` | हि | see Layout | see Layout | see Layout | see Layout | see Layout |
| `lang_en_short` | En | see Layout | see Layout | see Layout | see Layout | see Layout |
| `home` | Home | see Layout | see Layout | see Layout | see Layout | see Layout |
| `chavithi_katha_part` | Chavithi katha · %1$d of %2$d | see Layout | see Layout | see Layout | see Layout | see Layout |
| `back_to_the_puja` | Back to the puja | see Layout | see Layout | see Layout | see Layout | see Layout |
| `back` | Back | see Layout | see Layout | see Layout | see Layout | see Layout |
| `film_not_ready` | This film is not in the app yet. | see Layout | see Layout | see Layout | see Layout | see Layout |
| `story_cover_meta` | %1$d min · %2$d pages | see Layout | see Layout | see Layout | see Layout | see Layout |
| `story_pages` | %1$d pages | see Layout | see Layout | see Layout | see Layout | see Layout |
| `read_to_me` | Read to me | see Layout | see Layout | see Layout | see Layout | see Layout |
| `story_music` | Music | see Layout | see Layout | see Layout | see Layout | see Layout |
| `begin_action` | Begin | see Layout | see Layout | see Layout | see Layout | see Layout |
| `previous_beat` | Previous | see Layout | see Layout | see Layout | see Layout | see Layout |
| `next_beat` | Next | see Layout | see Layout | see Layout | see Layout | see Layout |
| `pause_audio` | Pause | see Layout | see Layout | see Layout | see Layout | see Layout |
| `play_audio` | Play | see Layout | see Layout | see Layout | see Layout | see Layout |
| `do_the_puja` | Do the puja › | see Layout | see Layout | see Layout | see Layout | see Layout |
| `more_stories_of` | More stories of %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `part_2_syamantaka` | Part 2: The Syamantaka jewel | see Layout | see Layout | see Layout | see Layout | see Layout |
| `continue_in_seconds` | Continue in %1$d | see Layout | see Layout | see Layout | see Layout | see Layout |
| `stay` | Stay | see Layout | see Layout | see Layout | see Layout | see Layout |
| `continue_step` | Continue | see Layout | see Layout | see Layout | see Layout | see Layout |
| `tap_the` | Tap the %1$s | see Layout | see Layout | see Layout | see Layout | see Layout |
| `tap_picture` | Tap the picture | see Layout | see Layout | see Layout | see Layout | see Layout |
| `draft` | draft | see Layout | see Layout | see Layout | see Layout | see Layout |
| `story_meta` | %1$d min | see Layout | see Layout | see Layout | see Layout | see Layout |
| `search_stories` | Search a god or a story | see Layout | see Layout | see Layout | see Layout | see Layout |

Font, weight, size, line height and colour are the values named in Layout for the composable that draws that key. Where Layout says a Material style, the numbers are in Theme below. A cell left as “see Layout” is not a second value.

## Shared components

Parameters are the Kotlin parameter lists. Screens are the call sites found by reading the navigated UI.

| Composable | File:line | Parameters | Used on |
|---|---|---|---|
| `TopBar` | `Common.kt:119` | title, onBack, onHome, modifier | Every inner screen except Home, Onboarding, Guided puja, the player, and Kuṭumbam |
| `FloatingPills` | `Common.kt:82` | onBack, onHome, modifier | Declared. Call sites in the current screens: not defined (Kuṭumbam uses KutBar; inner screens use TopBar) |
| `FloatingPillButton` | `Common.kt:63` | onClick, contentDescription, icon | Inside FloatingPills. 56 dp circle, Ivory, 1 dp Gold border, icon tint Maroon. Icon size not defined. |
| `CloseBar` | `Common.kt:97` | onClose, modifier | Guided puja |
| `ModuleCard` | `Common.kt:170` | script, english, tint, kind, onClick, modifier, wide, note | Not the home board. Available for wide (min height 100 dp) or square (min height 168 dp) cards, radius 24 dp, padding 16 dp, glyph 64 dp |
| `ComingUpCard` | `Common.kt:221` | kicker, title, subtitle, action, showDraft, onClick, imageId, fallbackSymbolId, repository, figureAsset | Puja home, and any caller of the festival/coming card. Radius 24 dp, background Maroon, padding 16 dp, gap 14 dp |
| `SacredText` | `Common.kt:276` | sacred, view, lang, modifier, fontSize=24.sp, color=Ink | Puja steps, observance, story beats. Line height = fontSize × 1.45 |
| `ImageOrFallback` | `Common.kt:300` | imageId, fallbackSymbolId, tint, repository, modifier=88.dp, corner=16.dp, containSymbol, symbolFraction=0.46, module | Puja, stories, naivedyam, coming cards. Border 1 dp Gold. Missing bitmap draws ModuleGlyph |
| `ModuleGlyph` | `ModuleGlyph.kt:26` | kind, modifier | Inside cards and as image fallback. 64×64 viewport, stroke 2.5 px in that space. Kinds: Puja Maroon, Calendar Peacock, Sankalpam Leaf, Shloka Gold, Stories Peacock |
| `KutBar` | `KutumbamUi.kt:723` | title, sub, lang, onBack, onHome, backWord | Kuṭumbam list, person, occasion |
| `SheetButton` | `KutumbamUi.kt:842` | label, filled, onClick, modifier | Kuṭumbam sheets |
| `ChipWrap / ChipMulti` | `KutumbamUi.kt:800 and 823` | options, selected, onPick or onToggle | Add someone, add occasion |
| `LeafButton` | `SankalpamScreens.kt:624` | label, modifier, enabled=true, onClick | Sankalpam home and start |
| `OutlineButton` | `SankalpamScreens.kt:640` | label, onClick, modifier, enabled, color=Leaf | Sankalpam lists |
| `LeafChip` | `SankalpamScreens.kt:655` | label, selected, onClick | Start japam |
| `StageBar` | `PujaScreens.kt:819` | selected, onSelect | Puja page |
| `StepCard` | `PujaScreens.kt:852` | step plus script, ticks, callbacks | Puja page and guided puja |
| `NowPlayingBar` | `SannidhiNavHost.kt:519` | title, playing, onOpen, onToggle, modifier | Overlay on every destination except the player, while Playback.now is set. The host adds 88 dp bottom padding so content clears it |
| `HomeCreeper` | `HomeBoard.kt:659` | modifier | Home and Kuṭumbam |
| `SoftTholu` | `SoftTholu.kt:24` | asset path, modifier, head, mouse | Festival and coming cards that pass a figure |
| `SearchField` | `PujaScreens.kt:1245` | value, onValue | Puja home |
| `SelectRow / Field` | `ProfileScreen.kt:191 and 207` | label or value, callbacks | Profile |

### Now-playing bar

Full width, `navigationBarsPadding`, outer padding start 16, end 16, bottom 12 dp. Min height 56 dp, radius 16 dp, background theme `Surface` `#FFFDF8`, border 1 dp theme `Gold`. Inner horizontal padding 16 dp, gap 12 dp. Title `bodyLarge`, `Ink`, one line, weight 1. Play/Pause is `labelLarge`, `Maroon`, min height 56 dp, vertical padding 16 dp. The whole bar opens the player. The word toggles pause or play. Pressed colour is not defined. Elevation is not defined.

### HomeCreeper

Canvas. Scales a 390×844 drawing to the view. Main vine stroke 4 px, cream at alpha 0.85. Side vine stroke 3 px, cream at 0.7. Nine sage leaves (32×14 oval) and fourteen filled dots (radius 5 or 6) in pink, gold, teal, maroon and green. Three cream loops, stroke 2.5. It does not move. Paths are `mainVine` and `sideVine` in `HomeBoard.kt` lines 701–720.

### SoftTholu

Draws an Android picture from an asset. Optional head crop uses the top 42% of the picture. Glow is a radial gradient `#FFF4D6` to transparent. Sway period 1900 ms (`mouse`) or 3800 ms, linear, restart. Animator scale 0 stops the sway. Elevation is not defined.

## Theme

`SannidhiTheme` follows the system night flag (`MainActivity.kt` lines 43–50). Compose sets `colorScheme`, `typography` and `shapes`. Many screens ignore the scheme and use the named colours directly. Home and Kuṭumbam do not use these theme colours; they use a second palette (next section).

### Colours

| Name | Value | Line |
|---|---|---|
| `Maroon` | `#7A1F2B` | `Color.kt:4` |
| `MaroonDeep` | `#5E1620` | `Color.kt:5` |
| `Gold` | `#C79A3E` | `Color.kt:6` |
| `Ivory` | `#FBF4E9` | `Color.kt:7` |
| `Surface` | `#FFFDF8` | `Color.kt:8` |
| `OnMaroonLabel` | `#F3D9A4` | `Color.kt:9` |
| `Ink` | `#2B1A1C` | `Color.kt:10` |
| `InkSoft` | `#6B5559` | `Color.kt:11` |
| `Peacock` | `#1B3A4B` | `Color.kt:12` |
| `Kamala` | `#C46B3A` | `Color.kt:13` |
| `TintKamala` | `#F6E4D4` | `Color.kt:14` |
| `Leaf` | `#3E6A33` | `Color.kt:15` |
| `LeafDark` | `#2F4F27` | `Color.kt:16` |
| `LeafBorder` | `#B7CDA8` | `Color.kt:17` |
| `TintPuja` | `#F3E1DF` | `Color.kt:18` |
| `TintCalendar` | `#EFE6D8` | `Color.kt:19` |
| `TintSankalpam` | `#E3EEDB` | `Color.kt:20` |
| `TintStories` | `#DCE7EE` | `Color.kt:21` |
| `TintShloka` | `#FBEFD0` | `Color.kt:22` |
| `Quiet` | `#F2EDE4` | `Color.kt:23` |
| `QuietRibbon` | `#E9E2D6` | `Color.kt:24` |
| `SkyTop` | `#F0C9B4` | `Color.kt:25` |
| `SkyBottom` | `#F8E2C6` | `Color.kt:26` |
| `Hill1` | `#E7C2A6` | `Color.kt:27` |
| `Hill2` | `#D9A58E` | `Color.kt:28` |
| `Hill3` | `#B97A72` | `Color.kt:29` |
| `Hill4` | `#8E2430` | `Color.kt:30` |
| `NightBackground` | `#1A1214` | `Color.kt:33` |
| `NightSurface` | `#2A1D20` | `Color.kt:34` |
| `NightText` | `#F3E6D8` | `Color.kt:35` |

Light scheme (`Theme.kt` 8–22): primary Maroon, onPrimary Ivory, primaryContainer TintPuja, secondary Peacock, background and surface Ivory, onSurfaceVariant InkSoft, outline Gold. Dark scheme (24–40): background NightBackground, surface NightSurface, on* NightText, outline Gold, error NightText. Dark theme is wired, but Home and Kuṭumbam paint their own light colours either way.

### Typography

| Style | Family | Weight | Size | Line height | Line |
|---|---|---|---|---|---|
| displayLarge / Medium / Small | Cormorant | SemiBold (variable 600) | 32 sp | 38 sp | Type.kt:55 |
| headline / title, all sizes | Cormorant | SemiBold | 22 sp | 28 sp | Type.kt:56 |
| bodyLarge | Inter | Normal | 18 sp | 26 sp | Type.kt:57 |
| bodyMedium / bodySmall | Inter | Normal | 16 sp | 24 sp | Type.kt:58 |
| labelLarge / Medium / Small | Inter | Medium | 15 sp | 20 sp | Type.kt:59 |
| SacredStyle default | Cormorant, Telugu serif, or Devanagari serif, by text view | not defined on the style | 24 sp | 36 sp (size × 1.5) | Type.kt:39 |
| shownNameStyle | SacredStyle, or TitleStyle when script+English | SemiBold | 22 sp | size × 1.5 | Type.kt:50 |
| Home `sans(size)` | Inter | argument | size sp | (size+4) sp | HomeBoard.kt:955 |
| Home serif | Cormorant, or Noto Serif Telugu, or Noto Serif Devanagari | SemiBold | set at the call | set at the call | HomeBoard.kt:946 |

Font files: `res/font/cormorant_garamond.ttf` (variable, used at weight 600), `inter_regular.ttf`, `inter_medium.ttf`, `noto_serif_telugu.ttf` (400 and 600), `noto_serif_devanagari.ttf` (400 and 600). There is no Noto Sans file. Letter spacing is not defined.

### Shapes

| Token | Radius | Line |
|---|---|---|
| extraSmall, small | 16 dp | Shape.kt:10–11 |
| medium, large, extraLarge | 24 dp | Shape.kt:12–14 |
| Pill | 999 dp | Shape.kt:7 |
| CircleShape | circle | used at call sites, not given a dp radius |

### Spacing

There is no spacing scale object. Repeated paddings in the screens above are 8, 12, 16 and 20 dp. Every `.dp` literal is an entry in `sannidhi-ui-tokens.json` under `spacing`. Minimum touch height used most places is 56 dp. `StageBar` labels use 48 dp. Kuṭumbam chips use 48 dp. Those are inconsistencies, not a second scale.

## Hard-coded values outside the theme

Home palette, all in `HomeBoard.kt` lines 74–102. Kuṭumbam repeats Base, Surface, Ink, Muted, Hair, Gold, Maroon, Green and Cream at `KutumbamUi.kt` lines 92–100, with the same hexes.

| Name | Hex |
|---|---|
| home `Base` | `#EBDCC3` |
| home `Surface` | `#FFF9EF` |
| home `Ink` | `#26170F` |
| home `Muted` | `#5A4636` |
| home `Hair` | `#D9C6A6` |
| home `Gold` | `#C9993A` |
| home `Maroon` | `#7B1F2B` |
| home `Deep` | `#5A1520` |
| home `Green` | `#2F6A48` |
| home `Cream` | `#FFF6EA` |
| home `Sage` | `#8FB58A` |
| home `Pink` | `#B8476A` |
| home `Teal` | `#2F6E74` |
| home `TintPuja` | `#F6D9CF` |
| home `TintCal` | `#F1E0BE` |
| home `TintSank` | `#D6E8CF` |
| home `TintStory` | `#D9DEF0` |
| home `TintFam` | `#F5D3DD` |
| home `TintShloka` | `#F8E6B5` |
| home `TintFind` | `#E4E9EF` |
| home `Flame` | `#FFD27A` |
| home `Bowl` | `#E3B25A` |
| home `ScreenEdge` | `#8A5A12` |
| home `Puppet` | `#3B2415` |
| home `FamilyInk` | `#4A2330` |
| home `Track` | `#E6D3AE` |
| home `Good` | `#5E9A6B` |
| home `Cell` | `#E6DCCB` |
| home `FindInk` | `#4A5E74` |

Other literals:

- Hero gradient `#8E2B38` (`HomeBoard.kt` line 280).
- Family wash `#FBE3D0` to `#F5C9B8` (line 248).
- Garland dots `#E0A03A` and `#B8601E` (lines 447–448).
- Wish text `#5A1520` (`KutumbamUi.kt`, occasion wish).
- Tholu glow `#FFF4D6` (`SoftTholu.kt` line 61).
- Onboarding Continue uses `Maroon.copy(alpha = 0.4f)` when nothing is selected.
- Home cards use `Ink.copy(alpha = 0.07f)` as a border.
- Radii that are not the theme’s 16 or 24: 14, 20, 22, 18, 999, and the onboarding hill top radii 36 and 28. All are in the JSON `shapes` list with line numbers.
- Home greeting 28 sp and several 12–14 sp labels are outside the type scale. Each `.sp` is in the JSON `typography` list.

Elevation is not defined anywhere in the UI Kotlin (no `shadowElevation`).

## Brand assets

| Asset | Path | Size |
|---|---|---|
| Launcher icon, also `roundIcon` | `app/src/main/res/drawable/ic_launcher_foreground.xml` | Vector 108×108 dp, viewport 108. A maroon circle radius 40 and an ivory mark. No mipmap densities. Raster pixel size is not defined. |
| Splash image | not defined | not defined |
| Cormorant Garamond | `app/src/main/res/font/cormorant_garamond.ttf` | 1,195,560 bytes |
| Inter regular | `app/src/main/res/font/inter_regular.ttf` | 411,640 bytes |
| Inter medium | `app/src/main/res/font/inter_medium.ttf` | 417,300 bytes |
| Noto Serif Devanagari | `app/src/main/res/font/noto_serif_devanagari.ttf` | 757,692 bytes |
| Noto Serif Telugu | `app/src/main/res/font/noto_serif_telugu.ttf` | 543,100 bytes |
| Bundled audio | `app/src/main/res/raw/ganesha_ashtottara.wav` | not a brand image |

The manifest label is `@string/app_name` (`Sannidhi`). There is no adaptive-icon XML and no splash theme item.

## Inconsistencies

- Two palettes. Theme maroon is `#7A1F2B`, gold `#C79A3E`, ink `#2B1A1C`, ivory `#FBF4E9`, surface `#FFFDF8`. Home and Kuṭumbam use maroon `#7B1F2B`, gold `#C9993A`, ink `#26170F`, base `#EBDCC3`, surface `#FFF9EF`. The same English word “Surface” is a different colour in `Color.kt` and in `HomeBoard.kt`.
- Home module cards are 20 dp radius and min height 168 dp. The shared `ModuleCard` is 24 dp radius. `ComingUpCard` is also 24 dp. Sankalpam doors are 20 dp and exactly 148 dp tall.
- Inner screens say “←  Back” plus a 24 dp home icon and the word Home (`Common.kt`). Kuṭumbam says “‹ Back” in a 110 dp chip and a home icon without the word.
- Most tappables are min height 56 dp. `StageBar` labels are min height 48 dp. Kuṭumbam choice chips are min height 48 dp. The samagri tick circle is 28 dp inside a 56 dp row.
- Home type sizes (28, 22, 20, 18, 14, 13, 12, 10 sp) do not match the theme scale (32, 22, 18, 16, 15 sp).
- `SelectRow` for My family on Profile is always drawn unselected (`selected = false`) even though it is a real navigation row.
- `FamilyDayRoute` still exists beside the Kuṭumbam occasion page. They do not look the same: one is Ivory and `TopBar`, the other is the creeper and `KutBar`.
- Guided puja samagri control is a filled circle, not a checkbox, and it does save. The hands-free control is a `Switch` and it does save. The control that does nothing is `onWish` after share on `FamilyDayPage`: the route passes an empty lambda (`SannidhiNavHost.kt` line 331). The share sheet still opens.
- Story picture animations and the japam lit-row colour do not read the animator scale. Home, `SoftTholu` and the calendar “now” marker do.
- Dark theme tokens exist, but Home and Kuṭumbam never read them.

## iOS notes

Behaviour only.

- The activity draws edge to edge (`enableEdgeToEdge`, `setDecorFitsSystemWindows(false)`). Top bars add status-bar padding. The now-playing bar adds navigation-bar padding and the host reserves 88 dp above it. On iOS that is the top safe area for bars, and the home-indicator inset for the now-playing bar. There is no tab bar.
- Android Back is the system back gesture plus the Back control. `TopBar` and `KutBar` both pop. Guided puja and the player do not offer Home. The player’s back leaves audio running.
- Sp is scaled with the system font. Body copy is 18 sp (16 sp for `bodyMedium`). Home labels go down to 10 sp and will also scale. A Dynamic Type mapping is not defined in this project. At the project’s 200% check, 56 dp targets and wrapping titles (`maxLines` 1 or 2 with ellipsis) are the constraints to keep.
- Home and Kuṭumbam are fixed light colours. Other screens use Ivory in code, not the night scheme, except where a composable reads `MaterialTheme.colorScheme` (almost none of the screens above do). Night palette behaviour on those screens is not defined beyond the theme object.
- Date and time dialogs on Find nakṣatra are Android framework dialogs. iOS should use the system date and time pickers and keep the same limits: year 1900 through today, and “time unknown”.
- Share uses `ACTION_SEND` text. iOS should use the system share sheet with the same string.
- Playback is a foreground media service. The now-playing bar is an in-app overlay, not a notification UI. Notification appearance is not defined in the Compose UI.
- Reduced motion on Android is `Settings.Global.ANIMATOR_DURATION_SCALE == 0`. The iOS equivalent is Reduce Motion. Apply it to the home loops, the tholu sway, and the calendar marker. Story gestures and the 120 ms lit-row tween do not honour it today; matching the code means leaving them on, matching the home rule means turning them off. The difference is recorded under Inconsistencies.
- The launcher is a vector. An iOS app icon size is not defined here.
- Layout direction is `supportsRtl` true. Telugu and Hindi strings are in `values-te` and `values-hi`. The inventory’s English column is `values/strings.xml` only.

## Values marked not defined

The phrase “not defined” appears 84 times in this inventory, including this sentence.

