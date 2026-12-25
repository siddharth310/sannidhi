# Good-day finder and day times: UI/UX review

Reviewed against docs/design-v6.md, docs/app-flow.md, AGENTS.md, and the TTD base work.
Files reviewed:
- shared/src/commonMain/kotlin/app/sannidhi/ui/calendar/GoodDayScreen.kt
- shared/src/commonMain/kotlin/app/sannidhi/ui/calendar/GoodDay.kt
- shared/src/commonMain/kotlin/app/sannidhi/ui/calendar/BuyTimes.kt
- shared/src/commonMain/kotlin/app/sannidhi/ui/calendar/TodayTimes.kt
- shared/src/androidMain/res/values/strings.xml (gd_* keys)

## Findings

### 1. Red is used for "Not a good day to buy" (conflict with the design doc)
- GoodDayScreen.kt line 78: `NotGood = Color(0xFFB3261E)`.
- design-v6.md §28: "No red or 'error' colour anywhere in practice or sādhana UI."
- The Buy finder is a calendar feature, not sādhana, but the rule says "anywhere in practice".
- Decision needed from Siddharth: keep red for bad days (and update §28), or use a muted colour with a text label.
- Until decided: keep the colour in one token so it can change in one place.

### 2. The day-to-day buy times use a 5:30 am cut-off instead of a fix
- BuyTimes.kt line 98: `plan.filter { istClock(it.startMs).toLocalTime() >= LocalTime.of(5, 30) }`.
- This hides the symptom (pre-dawn windows) rather than the cause (the list is sorted by start time, so Brahma muhūrtam is taken first).
- The cut-off also drops any legitimate window before 5:30 am, which is wrong for an early-morning city.
- Fix the selection: choose the buy window from the buy-time rules, never by earliest start. Remove the cut-off.

### 3. No day ribbon or hover/tap detail
- BuyDayView (GoodDayScreen.kt, around line 670) is a list of rows, as in the screenshot.
- The agreed design is a horizontal day ribbon from sunrise to sunset, like the Calendar ribbon: kept-aside in grey, good windows in teal, a marker where the star changes.
- Tap a segment to show its details below the ribbon. Hover is not available on Android, so tap is the only detail gesture.
- Current code: `clickable` is used only on red (NotGood) rows, so the rest of the day has no detail view.

### 4. Draft text can reach users
- GoodDayScreen.kt line 189 shows the draft chip only in debug builds. That is correct.
- strings.xml: `gd_laptop_confirm` = "Laptop list [Confirm]" and `gd_land_missing` = "The land or flat list is not in content yet." are plain strings. In a release build they would show to users.
- AGENTS.md rule 10: debug builds show a draft chip; release builds contain no drafts.
- Fix: hide the Laptop list note and the missing-list message in release builds. Hide the Land or flat option entirely while its list is missing.

### 5. Naming
- Telugu-first is the rule. `gd_nalla` = "Nalla neram" is a Tamil term. The TTD book (Telugu) uses different names for good periods.
- Decision needed: which term for the umbrella good time in Telugu and English. Until decided, keep the key and change the wording in one place.
- No Choghadiya names remain in the strings (checked).

### 6. Language coverage
- `gd_*` keys exist in values/strings.xml. Check that every `gd_*` key also exists in values-te and values-hi, and that no key is missing in either.

## Prompt for Cursor (fix)

```
Fix the good-day finder and day-times UI in the Sannidhi repo, per docs/ttd/UI-REVIEW.md. Read that file first.
Do not change Puja or Home behaviour. Do not change sacred text or content values.

1. Remove the 5:30 am cut-off in BuyTimes.kt (line ~98). Choose the buy window from the buy-time rules (Abhijit, then Amṛta kālam, then the first clear window inside shop hours). Add a test that a window before 5:30 am is never chosen by start time alone, and that Brahma muhūrtam is never used for buying.
2. Replace the row list in BuyDayView with a horizontal day ribbon from sunrise to sunset, using the same look as the Calendar ribbon: kept-aside in grey, good windows in teal, a marker where the star changes. Tap a segment to show its details below the ribbon (name, time, reason). Use the existing strings; add keys only in values, values-te and values-hi.
3. Keep the red colour for "Not a good day to buy" in one token (NotGood). Do not change it again until the owner decides (see UI-REVIEW.md item 1).
4. Hide `gd_laptop_confirm` and `gd_land_missing` in release builds. Hide the Land or flat option while its list is missing. Use isDebugBuild for any debug-only text.
5. Add a test that every gd_* key exists in values, values-te and values-hi.
6. Add a test that fails if any of these words appear in the Buy UI strings: bad, avoid, inauspicious, dosha, remedy, yamagaṇḍam, durmuhūrtam (the last two are allowed as period names in the ribbon, so only test them as reasons, not labels). Check the exact list against docs/design-v6.md §11 first.
7. Run ./gradlew test and report: ran, passed, failed, ignored, and the files changed.

Do not mark a test as passing unless ./gradlew test shows it passing.
```

## Open decisions for Siddharth
1. Red for "Not a good day to buy": keep, or change to a muted colour (and update design-v6 §28)?
2. Umbrella name for good periods in Telugu and English: "Nalla neram" (Tamil) or a Telugu term from the TTD book?
3. Ribbon detail: tap only (Android), or also a long-press?
