# V2-01 — Fix what testers hit (today's Android app)

READ FIRST: `docs/v2/v2-revamp-changes.md` §3 · `docs/v2/INTAKE-REPORT.md` · `docs/design/v2/v2-ui-spec.md` §6 (states)

Fix the four bugs friends reported, in the current code, before anything moves. **No restyling.** Screens keep
their current look; only the broken behaviour changes. Each fix gets a test that fails before and passes after.

## B-01 · Calendar did not work for some testers
Cause unknown. Several testers live abroad, so suspect time zone and locale first.
1. Reproduce on the emulator with every combination of:
   - time zone: Asia/Kolkata, America/Chicago, America/Los_Angeles, Europe/London, Australia/Sydney, Asia/Dubai;
   - app language te / hi / en, and phone language English (US) and Telugu;
   - first launch offline; date on the last day of the data year and the first day after it; 24-hour clock on.
2. Find every place a date is built from the phone's clock or zone (`LocalDate.now()`, `ZoneId.systemDefault()`,
   `Calendar.getInstance()`, `SimpleDateFormat`). The panchāṅgam day must be decided in **IST**
   (Asia/Kolkata) for everyone (D-04). Only the shown times are converted to the phone's zone (V2-05 adds the
   IST line; here just make it correct and never blank).
3. If the year's data is missing, show the nearest available day with one line "Calendar for this year is coming
   in the next update", never a blank screen or a crash.
4. Unit tests: the date for 11 Sep 2026 23:30 in Chicago is the TTD day of 12 Sep 2026 IST; the month view opens
   for each zone above.

## B-02 · Nakṣatra finder crashed after a friend entered birth details
1. Reproduce with: empty fields; midnight (00:00) and 23:59; "I don't know the time"; a place not in the list;
   a place typed in Telugu; dates 1940-01-01, 2026-12-31, 29 Feb 2000, today, a future date; time zone abroad;
   12-hour and 24-hour phone clocks.
2. Every input either gives a result or shows an inline message under its field (maroon text, no red). No crash,
   no silent failure. Unknown time: compute at 12:00 local and say "Without a time, this is the most likely star"
   plus the second possible star if it changes that day.
3. Birth time is the time **at the birth place**, converted with that place's zone, not the phone's.
4. Unit tests for every input above.

## B-03 · Android Back closed the app from an inner screen
1. List every screen route. From each, press system Back and on-screen Back.
2. Back always goes one step up inside the module; from a module's first screen → Home; only from Home does Back
   leave the app. Remove any `finish()` or custom back handling that skips this.
3. Same after rotating the phone, after returning from the background, and after opening the app from a
   notification or share link (open Home first in the back stack, then the target).
4. UI test: walk every route and press Back until Home; assert the app is still open.

## B-04 · Story audio silent
1. Every audio control checks its file exists in the build. No file → the control is not drawn at all.
2. Release builds: no audio control anywhere without a playable, reviewed file (master rules).
3. Test: a story without narration shows no play button; a story with it plays.

## Also
- Crashes: add nothing. Tell me the steps to send builds through Play Console **internal testing** so crash and
  ANR reports reach Android vitals.
- Fix any other crash you find on the way, and list it.

## Acceptance checks
1. B-01 tests pass for all six zones and three languages; no blank calendar in any combination.
2. B-02 tests pass for every input listed; no crash.
3. B-03 UI test passes for every route.
4. B-04: no silent audio control in any build.
5. Screens look exactly as the V2-00 baseline screenshots (except error lines added in B-01/B-02).
