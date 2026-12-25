# Verify the TTD panchāṅgam data (Cursor task)

Do not change any Kotlin behaviour in this task. Only update content files and tests.

## Repo
- Root: `/Users/sid_4810/Desktop/naamalu app creation`
- Source (read only, never edit): `content/ttd/2026-27/source/SRI_PARABHAVANAMA_SAMVATSARA_PANCHANGAM_2026-2027.pdf`
- Data: `content/ttd/2026-27/days.json`, `weekday-kept-aside.json`, `muhurta-rules.json`
- Test: `app/src/test/java/app/sannidhi/calendar/TtdPanchangamTest.kt`

## How to read the book
- Pages 100 onward are rotated 90 degrees and print Telugu numerals. Rotate each page before reading. Render at high resolution (300 dpi or more) and crop to one row at a time.
- Telugu digits: ౦=0 ౧=1 ౨=2 ౩=3 ౪=4 ౫=5 ౬=6 ౭=7 ౮=8 ౯=9. Times are written hour-minute, e.g. ౬-౩౦ = 6:30.
- Book page N = PDF page N.
- If a value cannot be read with confidence, leave it null and set `"needs_verification": true`. Never guess a value to fill a gap.
- Record the page number for every value you verify (`source_page`).

## Step 1: confirm the kept-aside unit
Goal: decide whether the weekday table on page 83 is in hours or ghatikas.
1. On a daily page (100 onward), find a date where the book prints Rāhu kālam as a clock time.
2. Read the sunrise and sunset for that date from the same row.
3. Compute the expected Rāhu kālam from the page-83 weekday values under each unit:
   - hour: start = sunrise + value_start hours
   - ghatika (1 ghatika = 24 min): start = sunrise + value_start × 24 min
4. Pick the unit whose result matches the printed clock time within 2 minutes.
5. Set `weekday-kept-aside.json` to `"unit_verified": true`, and record the date and page used as evidence.
6. Un-ignore `weekdayKeptAsideMatchesBookOnThreeDates` and point it at the three dates checked, with their printed clock times in the test.

If no unit matches, leave `unit_verified` false, report both computed values and the printed time, and stop.

## Step 2: verify 28 December 2026 (Monday)
Book page 138, the row for 28 December.
- Confirm weekday, tithi and its end time, nakṣatra and its end time, yoga, karaṇa, varjyam.
- Confirm sunrise and sunset from the row.
- Write the verified values into `days.json` for `2026-12-28`. Set `needs_verification` to false only for fields you read clearly. Keep the rest null.
- Report the values read from page 138 next to what `days.json` held before, and list any difference.
- Use only what is printed in the book. Do not use web sources.

## Step 3: tests
- Add a test that checks `2026-12-28` against the values verified in Step 2.
- Keep all existing tests.
- Run `./gradlew test` and report the summary.

## Report
- Unit result from Step 1, with the evidence date and page, or the reason it could not be decided.
- 28 December: each field, the value read, its page, and any mismatch with `days.json`.
- Test summary: ran, passed, failed, ignored.
- Every value still null or unverified after this run, grouped by date.

Do not say a value is verified unless you read it on the cited page.
