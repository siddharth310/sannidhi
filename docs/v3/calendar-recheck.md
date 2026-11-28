# Calendar recheck (v3 §9)

Traced in code, then covered by `CalendarRecheckTest`. Not walked on three phones, at 200% font, or with the phone set to Toronto. Those still need a device pass.

## What failed

1. **The panchāṅgam day followed the phone, not India.** `CalendarScreens` took `LocalDate.now()` in the phone's zone and looked that civil date up in the India calendar file. A phone in Chicago at 11 Sep 2026 23:30 showed 11 Sep. India was already on 12 Sep. The same miss fed Home, Puja, Stories, and the observance screen. Midnight refresh waited on the phone's midnight.

2. **A missing year looked blank.** With no city, or with a date outside the carried years, the month was a grid of numbers with no tithi and no sentence. Home returned nothing, so the info line was empty. The "coming in the next update" line appeared only after swiping past the last carried month.

3. **The star finder crashed when the date or time was tapped.** The app wraps the activity in a language context. `DatePickerDialog` and `TimePickerDialog` were built on that context, which has no window. Android then throws `BadTokenException`. Empty fields, a future date, and a missing place already showed a line. There was no path for an unknown time, a date before 1900, or a thrown calculation.

4. **Shown clocks were India times with no zone.** Sunrise, sunset, tithi end, nakṣatra end, and good times were printed as stored. Abroad they read as if they were local.

5. **Apr–Dec 2027 was computed and unmarked.** The Parabhava book was not in the repo when this was first traced. Dec 2026–Mar 2027 and Apr–Dec 2027 were produced by the same engine. The readable sheet is now loaded; see TTD book below.

## Why

The calendar files are India civil days (`Asia/Kolkata`), with sunrise and sunset as `HH:mm` and tithi or nakṣatra ends as `yyyy-MM-ddTHH:mm`. The screens treated the phone's local date as that civil day. The language wrapper is not an activity, so a dialog cannot attach to it. A missing file was swallowed (`loadOrNull`) and the UI had no sentence for that case. The schema had no `verify` field.

## The fix

- The panchāṅgam day is `panchangamDate`: the India civil date, or the debug date when one is pinned. Home, Puja, Stories, Calendar, and Observance use it. Japam dates stay on the phone's own day. The calendar rolls over at India midnight.
- When the date is outside the pack, the nearest carried day is shown, with "Calendar for this year is coming in the next update." No city shows "Pick your city to see the calendar." A missing tithi or nakṣatra name no longer throws.
- Clock times convert into the phone's zone, daylight saving included. When that zone is not India, the India time stays beside the local one.
- The date and time dialogs use the activity. Every input either returns a star or an inline maroon line: empty, future, before 1900, no time, no place, or a calculation that could not be read. "I don't know the time" reads noon at the birth place and names the other star when it changes that day. Birth time uses `Asia/Kolkata`, because every town in the list is in India. 00:00 and 29 Feb 2000 are accepted.
- Days from 8 Apr 2027 through 31 Dec 2027 are written with `verify: true`. The screen does not show the flag. 1–7 Apr 2027 are in this book, so they are not marked. Tirupati days from 19 Mar 2026 through 7 Apr 2027 use the book.

## Still open

- Device walk: te, hi, en, large text, a city and no city, phone zone Toronto, and the six zones named in V2-01.
- A birth place that is not in the town list. The finder still asks the person to choose a listed town. Typed Telugu is not a field, so it cannot crash.

## TTD book

The sheet that was checked by eye is `docs/v3/ttd-calendar-for-cursor/`. Copies used by the build sit in `content/calendar/`: `ttd-parabhava-2026-27.csv` (385 days, 19 Mar 2026–7 Apr 2027), `varjyam-offsets.csv`, and `ttd-observances-dec2026-apr2027.csv`. Times are for Tirupati. The book's sunrise is about 4–6 minutes later than the computed sunrise there, so Tirupati uses the book's sunrise and sunset.

For Tirupati, every day in the sheet replaces the computed sunrise, sunset, sunrise tithi, tithi end, sunrise nakṣatra, and nakṣatra end. A star that begins after sunrise is stored as `next_nakshatra` when the sheet names one. Where the book prints 60-00 ("after next sunrise"), the end is the later clock on the following day while that same tithi or star is still current. Other cities stay on the computed engine. `overrides.csv` was not used: it moves a festival onto a date, and these are the day's own tithi and star.

All 385 Tirupati days differed from the engine. On 62 days the sunrise tithi number or the sunrise nakṣatra number differed. On the rest, the numbers matched and the clocks did not. The Dec 2026–7 Apr 2027 list is below. 19 Mar–30 Nov 2026 was replaced the same way.

Varjyam comes from `varjyam-offsets.csv`, not from the old table in the app. Twenty-five starts already matched. Ārdrā was 11 and is 21. Hasta was 22 and is 21. Mūla keeps 20 and adds a second window at 56. Each window is 4 ghaṭis. The named Varjyam row is shown again, clipped to this sunrise through the next. For 1–31 Dec 2026, all 28 printed windows match this calculation within 3 minutes. Across the whole sheet, 353 of 362 printed windows match. The other 9 are a second clock on a day whose star has only one window in the table (and the first day, 19 Mar 2026, whose span has no previous star in the file). Those 9 were not given a new offset.

The app's observances in this stretch are the monthly Saṅkaṣṭi days: 26 Dec 2026, 25 Jan, 24 Feb, and 25 Mar 2027. The rule is moonrise, so the sunrise tithi on that civil day is often the one before. The sheet does not name Saṅkaṣṭi, so those dates were left on the rule. The sheet's other observances (Mahāśivarātri 6 Mar 2027, Vaikuṇṭha ekādaśī 20 Dec 2026, Bhogi 14 Jan, Saṅkrānti 15 Jan, Ugadi 7 Apr 2027, and the rest of that file) have no observance file in the app, so no date was moved. When those are added, the rule has to follow the sheet: Mahāśivarātri is caturdaśī at night (trayodaśī is the sunrise tithi on 6 Mar), Datta jayanti (23 Dec) and Māgha pūrṇimā (20 Feb) start after sunrise, smārta and vaiṣṇava ekādaśī are 18 and 19 Jan, and the Sun enters Makara at 02:59 on 15 Jan. Ugadi is already 7 Apr 2027.

### Tirupati differences, 1 Dec 2026 – 7 Apr 2027

Minutes are book minus engine. The book value is what Tirupati now shows.

| Date | Difference |
|---|---|
| 2026-12-01 | tithi end +289 min (2026-12-01T23:15 → 2026-12-02 04:04); nakṣatra end +338 min (2026-12-01T09:00 → 2026-12-01 14:38); sunrise 06:19 → 06:24 (+5 min) |
| 2026-12-02 | tithi end +235 min (2026-12-02T22:53 → 2026-12-03 02:48); nakṣatra end +292 min (2026-12-02T08:55 → 2026-12-02 13:47); sunrise 06:19 → 06:24 (+5 min) |
| 2026-12-03 | tithi end +175 min (2026-12-03T23:04 → 2026-12-04 01:59); nakṣatra end +237 min (2026-12-03T09:23 → 2026-12-03 13:20); sunrise 06:20 → 06:25 (+5 min) |
| 2026-12-04 | tithi end +111 min (2026-12-04T23:45 → 2026-12-05 01:36); nakṣatra end +177 min (2026-12-04T10:22 → 2026-12-04 13:19); sunrise 06:21 → 06:25 (+4 min) |
| 2026-12-05 | tithi end +52 min (2026-12-06T00:53 → 2026-12-06 01:45); nakṣatra end +119 min (2026-12-05T11:49 → 2026-12-05 13:48); sunrise 06:21 → 06:26 (+5 min) |
| 2026-12-06 | nakṣatra end +68 min (2026-12-06T13:38 → 2026-12-06 14:46); sunrise 06:22 → 06:26 (+4 min) |
| 2026-12-07 | tithi end -41 min (2026-12-08T04:13 → 2026-12-08 03:32); nakṣatra end +26 min (2026-12-07T15:48 → 2026-12-07 16:14); sunrise 06:22 → 06:27 (+5 min) |
| 2026-12-08 | tithi end -75 min (2026-12-09T06:22 → 2026-12-09 05:07); nakṣatra end -8 min (2026-12-08T18:16 → 2026-12-08 18:08); sunrise 06:23 → 06:27 (+4 min) |
| 2026-12-09 | tithi end 2026-12-10T08:47 → book prints 60-00; nakṣatra end -36 min (2026-12-09T21:00 → 2026-12-09 20:24); sunrise 06:23 → 06:28 (+5 min) |
| 2026-12-10 | tithi end -107 min (2026-12-10T08:47 → 2026-12-10 07:00); nakṣatra end -63 min (2026-12-10T23:58 → 2026-12-10 22:55); sunrise 06:24 → 06:29 (+5 min) |
| 2026-12-11 | tithi end -133 min (2026-12-11T11:24 → 2026-12-11 09:11); nakṣatra end -92 min (2026-12-12T03:04 → 2026-12-12 01:32); sunrise 06:24 → 06:29 (+5 min) |
| 2026-12-12 | tithi end -167 min (2026-12-12T14:07 → 2026-12-12 11:20); nakṣatra end -129 min (2026-12-13T06:12 → 2026-12-13 04:03); sunrise 06:25 → 06:30 (+5 min) |
| 2026-12-13 | tithi end -207 min (2026-12-13T16:48 → 2026-12-13 13:21); nakṣatra end -164 min (2026-12-14T09:12 → 2026-12-14 06:28); sunrise 06:26 → 06:31 (+5 min) |
| 2026-12-14 | tithi end -251 min (2026-12-14T19:17 → 2026-12-14 15:06); nakṣatra 22 → 23 (Dhaniṣṭhā); nakṣatra end 2026-12-14T09:12 → book prints 60-00; sunrise 06:26 → 06:31 (+5 min) |
| 2026-12-15 | tithi end -295 min (2026-12-15T21:20 → 2026-12-15 16:25); nakṣatra end -209 min (2026-12-15T11:53 → 2026-12-15 08:24); sunrise 06:27 → 06:32 (+5 min) |
| 2026-12-16 | tithi end -330 min (2026-12-16T22:47 → 2026-12-16 17:17); nakṣatra end -247 min (2026-12-16T14:02 → 2026-12-16 09:55); sunrise 06:27 → 06:33 (+6 min) |
| 2026-12-17 | tithi end -350 min (2026-12-17T23:27 → 2026-12-17 17:37); nakṣatra end -273 min (2026-12-17T15:30 → 2026-12-17 10:57); sunrise 06:28 → 06:33 (+5 min) |
| 2026-12-18 | tithi end -349 min (2026-12-18T23:15 → 2026-12-18 17:26); nakṣatra end -281 min (2026-12-18T16:10 → 2026-12-18 11:29); sunrise 06:28 → 06:34 (+6 min) |
| 2026-12-19 | tithi end -322 min (2026-12-19T22:10 → 2026-12-19 16:48); nakṣatra end -266 min (2026-12-19T15:58 → 2026-12-19 11:32); sunrise 06:29 → 06:35 (+6 min) |
| 2026-12-20 | tithi end -267 min (2026-12-20T20:15 → 2026-12-20 15:48); nakṣatra end -227 min (2026-12-20T14:56 → 2026-12-20 11:09); sunrise 06:29 → 06:35 (+6 min) |
| 2026-12-21 | tithi end -205 min (2026-12-21T17:37 → 2026-12-21 14:12); nakṣatra end -166 min (2026-12-21T13:08 → 2026-12-21 10:22); sunrise 06:30 → 06:36 (+6 min) |
| 2026-12-22 | tithi end -120 min (2026-12-22T14:24 → 2026-12-22 12:24); nakṣatra end -89 min (2026-12-22T10:45 → 2026-12-22 09:16); sunrise 06:30 → 06:36 (+6 min) |
| 2026-12-23 | tithi end -27 min (2026-12-23T10:48 → 2026-12-23 10:21); sunrise 06:31 → 06:36 (+5 min) |
| 2026-12-24 | tithi end +69 min (2026-12-24T06:58 → 2026-12-24 08:07); nakṣatra end +176 min (2026-12-25T01:47 → 2026-12-25 04:43); sunrise 06:31 → 06:37 (+6 min) |
| 2026-12-25 | tithi end +238 min (2026-12-25T23:27 → 2026-12-26 03:25); nakṣatra end +253 min (2026-12-25T22:50 → 2026-12-26 03:03); sunrise 06:32 → 06:37 (+5 min) |
| 2026-12-26 | tithi end +303 min (2026-12-26T20:06 → 2026-12-27 01:09); nakṣatra end +315 min (2026-12-26T20:13 → 2026-12-27 01:28); sunrise 06:32 → 06:38 (+6 min) |
| 2026-12-27 | tithi end +348 min (2026-12-27T17:14 → 2026-12-27 23:02); nakṣatra end +358 min (2026-12-27T18:04 → 2026-12-28 00:02); sunrise 06:33 → 06:38 (+5 min) |
| 2026-12-28 | tithi end +370 min (2026-12-28T14:59 → 2026-12-28 21:09); nakṣatra end +377 min (2026-12-28T16:33 → 2026-12-28 22:50); sunrise 06:33 → 06:39 (+6 min) |
| 2026-12-29 | tithi end +368 min (2026-12-29T13:26 → 2026-12-29 19:34); nakṣatra end +373 min (2026-12-29T15:43 → 2026-12-29 21:56); sunrise 06:34 → 06:39 (+5 min) |
| 2026-12-30 | tithi end +343 min (2026-12-30T12:37 → 2026-12-30 18:20); nakṣatra end +346 min (2026-12-30T15:37 → 2026-12-30 21:23); sunrise 06:34 → 06:40 (+6 min) |
| 2026-12-31 | tithi end +299 min (2026-12-31T12:33 → 2026-12-31 17:32); nakṣatra end +303 min (2026-12-31T16:13 → 2026-12-31 21:16); sunrise 06:34 → 06:40 (+6 min) |
| 2027-01-01 | tithi end +241 min (2027-01-01T13:11 → 2027-01-01 17:12); nakṣatra end +248 min (2027-01-01T17:29 → 2027-01-01 21:37); sunrise 06:35 → 06:40 (+5 min) |
| 2027-01-02 | tithi end +180 min (2027-01-02T14:25 → 2027-01-02 17:25); nakṣatra end +190 min (2027-01-02T19:19 → 2027-01-02 22:29); sunrise 06:35 → 06:41 (+6 min) |
| 2027-01-03 | tithi end +119 min (2027-01-03T16:09 → 2027-01-03 18:08); nakṣatra end +132 min (2027-01-03T21:37 → 2027-01-03 23:49); sunrise 06:35 → 06:41 (+6 min) |
| 2027-01-04 | tithi end +64 min (2027-01-04T18:16 → 2027-01-04 19:20); nakṣatra end +83 min (2027-01-05T00:15 → 2027-01-05 01:38); sunrise 06:36 → 06:42 (+6 min) |
| 2027-01-05 | tithi end +19 min (2027-01-05T20:40 → 2027-01-05 20:59); nakṣatra end +41 min (2027-01-06T03:07 → 2027-01-06 03:48); sunrise 06:36 → 06:42 (+6 min) |
| 2027-01-06 | tithi end -20 min (2027-01-06T23:15 → 2027-01-06 22:55); nakṣatra end +8 min (2027-01-07T06:08 → 2027-01-07 06:16); sunrise 06:36 → 06:43 (+7 min) |
| 2027-01-07 | tithi end -52 min (2027-01-08T01:55 → 2027-01-08 01:03); nakṣatra end 2027-01-08T09:13 → book prints 60-00; sunrise 06:37 → 06:44 (+7 min) |
| 2027-01-08 | tithi end -81 min (2027-01-09T04:34 → 2027-01-09 03:13); nakṣatra end -21 min (2027-01-08T09:13 → 2027-01-08 08:52); sunrise 06:37 → 06:44 (+7 min) |
| 2027-01-09 | tithi end -115 min (2027-01-10T07:08 → 2027-01-10 05:13); nakṣatra end -49 min (2027-01-09T12:16 → 2027-01-09 11:27); sunrise 06:37 → 06:44 (+7 min) |
| 2027-01-10 | tithi 2 → 3 (śukla tadiya); tithi end 2027-01-10T07:08 → book prints 60-00; nakṣatra end -83 min (2027-01-10T15:12 → 2027-01-10 13:49); sunrise 06:38 → 06:44 (+6 min) |
| 2027-01-11 | tithi end -148 min (2027-01-11T09:29 → 2027-01-11 07:01); nakṣatra end -121 min (2027-01-11T17:53 → 2027-01-11 15:52); sunrise 06:38 → 06:45 (+7 min) |
| 2027-01-12 | tithi end -192 min (2027-01-12T11:30 → 2027-01-12 08:18); nakṣatra end -165 min (2027-01-12T20:14 → 2027-01-12 17:29); sunrise 06:38 → 06:45 (+7 min) |
| 2027-01-13 | tithi end -237 min (2027-01-13T13:03 → 2027-01-13 09:06); nakṣatra end -207 min (2027-01-13T22:04 → 2027-01-13 18:37); sunrise 06:38 → 06:45 (+7 min) |
| 2027-01-14 | tithi end -274 min (2027-01-14T13:59 → 2027-01-14 09:25); nakṣatra end -241 min (2027-01-14T23:18 → 2027-01-14 19:17); sunrise 06:38 → 06:45 (+7 min) |
| 2027-01-15 | tithi end -303 min (2027-01-15T14:14 → 2027-01-15 09:11); nakṣatra end -265 min (2027-01-15T23:51 → 2027-01-15 19:26); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-16 | tithi end -314 min (2027-01-16T13:44 → 2027-01-16 08:30); nakṣatra end -268 min (2027-01-16T23:38 → 2027-01-16 19:10); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-17 | tithi end -307 min (2027-01-17T12:27 → 2027-01-17 07:20); nakṣatra end -254 min (2027-01-17T22:42 → 2027-01-17 18:28); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-18 | tithi 10 → 11 (śukla ekādaśi); tithi end +1046 min (2027-01-18T10:28 → 2027-01-19 03:54); nakṣatra end -218 min (2027-01-18T21:05 → 2027-01-18 17:27); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-19 | tithi 11 → 12 (śukla dvādaśi); tithi end +1079 min (2027-01-19T07:50 → 2027-01-20 01:49); nakṣatra end -165 min (2027-01-19T18:54 → 2027-01-19 16:09); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-20 | tithi end -98 min (2027-01-21T01:12 → 2027-01-20 23:34); nakṣatra end -98 min (2027-01-20T16:17 → 2027-01-20 14:39); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-21 | tithi end -16 min (2027-01-21T21:31 → 2027-01-21 21:15); nakṣatra end -22 min (2027-01-21T13:24 → 2027-01-21 13:02); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-22 | tithi end +66 min (2027-01-22T17:47 → 2027-01-22 18:53); nakṣatra end +56 min (2027-01-22T10:25 → 2027-01-22 11:21); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-23 | tithi end +144 min (2027-01-23T14:13 → 2027-01-23 16:37); nakṣatra end +132 min (2027-01-23T07:31 → 2027-01-23 09:43); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-24 | tithi end +213 min (2027-01-24T10:58 → 2027-01-24 14:31); nakṣatra 10 → 9 (Āśleṣā); nakṣatra end -1108 min (2027-01-25T02:41 → 2027-01-24 08:13); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-25 | tithi end +266 min (2027-01-25T08:11 → 2027-01-25 12:37); nakṣatra 11 → 10 (Maghā); nakṣatra end -1087 min (2027-01-26T01:03 → 2027-01-25 06:56); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-26 | tithi 20 → 19 (kṛṣṇa chavithi); tithi end -1053 min (2027-01-27T04:34 → 2027-01-26 11:01); nakṣatra end +317 min (2027-01-27T00:06 → 2027-01-27 05:23); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-27 | tithi 21 → 20 (kṛṣṇa pañcami); tithi end -1085 min (2027-01-28T03:54 → 2027-01-27 09:49); nakṣatra end +314 min (2027-01-27T23:56 → 2027-01-28 05:10); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-28 | tithi 22 → 21 (kṛṣṇa ṣaṣṭhi); tithi end -1142 min (2027-01-29T04:04 → 2027-01-28 09:02); nakṣatra end +292 min (2027-01-29T00:32 → 2027-01-29 05:24); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-29 | tithi 23 → 22 (kṛṣṇa saptami); tithi end -1214 min (2027-01-30T04:59 → 2027-01-29 08:45); nakṣatra end +253 min (2027-01-30T01:54 → 2027-01-30 06:07); sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-30 | tithi 24 → 23 (kṛṣṇa aṣṭami); tithi end -1298 min (2027-01-31T06:35 → 2027-01-30 08:57); nakṣatra end 2027-01-31T03:55 → book prints 60-00; sunrise 06:39 → 06:45 (+6 min) |
| 2027-01-31 | tithi 25 → 24 (kṛṣṇa navami); tithi end -1379 min (2027-02-01T08:42 → 2027-01-31 09:43); nakṣatra 17 → 16 (Viśākhā); nakṣatra end -1394 min (2027-02-01T06:28 → 2027-01-31 07:14); sunrise 06:39 → 06:45 (+6 min) |
| 2027-02-01 | tithi end +135 min (2027-02-01T08:42 → 2027-02-01 10:57); nakṣatra 18 → 17 (Anurādhā); nakṣatra end -1464 min (2027-02-02T09:21 → 2027-02-01 08:57); sunrise 06:39 → 06:44 (+5 min) |
| 2027-02-02 | tithi end +86 min (2027-02-02T11:11 → 2027-02-02 12:37); nakṣatra end +104 min (2027-02-02T09:21 → 2027-02-02 11:05); sunrise 06:38 → 06:44 (+6 min) |
| 2027-02-03 | tithi end +45 min (2027-02-03T13:51 → 2027-02-03 14:36); nakṣatra end +65 min (2027-02-03T12:26 → 2027-02-03 13:31); sunrise 06:38 → 06:44 (+6 min) |
| 2027-02-04 | tithi end +11 min (2027-02-04T16:32 → 2027-02-04 16:43); nakṣatra end +34 min (2027-02-04T15:32 → 2027-02-04 16:06); sunrise 06:38 → 06:44 (+6 min) |
| 2027-02-05 | tithi end -14 min (2027-02-05T19:06 → 2027-02-05 18:52); nakṣatra end +9 min (2027-02-05T18:32 → 2027-02-05 18:41); sunrise 06:38 → 06:44 (+6 min) |
| 2027-02-06 | tithi end -37 min (2027-02-06T21:26 → 2027-02-06 20:49); nakṣatra end -13 min (2027-02-06T21:19 → 2027-02-06 21:06); sunrise 06:38 → 06:43 (+5 min) |
| 2027-02-07 | tithi end -59 min (2027-02-07T23:28 → 2027-02-07 22:29); nakṣatra end -35 min (2027-02-07T23:49 → 2027-02-07 23:14); sunrise 06:37 → 06:43 (+6 min) |
| 2027-02-08 | tithi end -85 min (2027-02-09T01:07 → 2027-02-08 23:42); nakṣatra end -60 min (2027-02-09T01:57 → 2027-02-09 00:57); sunrise 06:37 → 06:43 (+6 min) |
| 2027-02-09 | tithi end -114 min (2027-02-10T02:20 → 2027-02-10 00:26); nakṣatra end -87 min (2027-02-10T03:40 → 2027-02-10 02:13); sunrise 06:37 → 06:43 (+6 min) |
| 2027-02-10 | tithi end -144 min (2027-02-11T03:05 → 2027-02-11 00:41); nakṣatra end -117 min (2027-02-11T04:56 → 2027-02-11 02:59); sunrise 06:37 → 06:42 (+5 min) |
| 2027-02-11 | tithi end -175 min (2027-02-12T03:19 → 2027-02-12 00:24); nakṣatra end -147 min (2027-02-12T05:42 → 2027-02-12 03:15); sunrise 06:36 → 06:42 (+6 min) |
| 2027-02-12 | tithi end -202 min (2027-02-13T03:00 → 2027-02-12 23:38); nakṣatra end -172 min (2027-02-13T05:56 → 2027-02-13 03:04); sunrise 06:36 → 06:41 (+5 min) |
| 2027-02-13 | tithi end -220 min (2027-02-14T02:07 → 2027-02-13 22:27); nakṣatra end -189 min (2027-02-14T05:37 → 2027-02-14 02:28); sunrise 06:36 → 06:41 (+5 min) |
| 2027-02-14 | tithi end -229 min (2027-02-15T00:42 → 2027-02-14 20:53); nakṣatra end -196 min (2027-02-15T04:46 → 2027-02-15 01:30); sunrise 06:35 → 06:40 (+5 min) |
| 2027-02-15 | tithi end -226 min (2027-02-15T22:45 → 2027-02-15 18:59); nakṣatra end -191 min (2027-02-16T03:25 → 2027-02-16 00:14); sunrise 06:35 → 06:40 (+5 min) |
| 2027-02-16 | tithi end -207 min (2027-02-16T20:20 → 2027-02-16 16:53); nakṣatra end -171 min (2027-02-17T01:38 → 2027-02-16 22:47); sunrise 06:34 → 06:40 (+6 min) |
| 2027-02-17 | tithi end -177 min (2027-02-17T17:33 → 2027-02-17 14:36); nakṣatra end -139 min (2027-02-17T23:29 → 2027-02-17 21:10); sunrise 06:34 → 06:39 (+5 min) |
| 2027-02-18 | tithi end -133 min (2027-02-18T14:28 → 2027-02-18 12:15); nakṣatra end -94 min (2027-02-18T21:05 → 2027-02-18 19:31); sunrise 06:34 → 06:39 (+5 min) |
| 2027-02-19 | tithi end -84 min (2027-02-19T11:15 → 2027-02-19 09:51); nakṣatra end -43 min (2027-02-19T18:35 → 2027-02-19 17:52); sunrise 06:33 → 06:38 (+5 min) |
| 2027-02-20 | tithi end -27 min (2027-02-20T08:00 → 2027-02-20 07:33); nakṣatra end +13 min (2027-02-20T16:08 → 2027-02-20 16:21); sunrise 06:33 → 06:38 (+5 min) |
| 2027-02-21 | tithi end +92 min (2027-02-22T02:04 → 2027-02-22 03:36); nakṣatra end +69 min (2027-02-21T13:51 → 2027-02-21 15:00); sunrise 06:32 → 06:38 (+6 min) |
| 2027-02-22 | tithi end +143 min (2027-02-22T23:40 → 2027-02-23 02:03); nakṣatra end +121 min (2027-02-22T11:55 → 2027-02-22 13:56); sunrise 06:32 → 06:37 (+5 min) |
| 2027-02-23 | tithi end +182 min (2027-02-23T21:50 → 2027-02-24 00:52); nakṣatra end +164 min (2027-02-23T10:28 → 2027-02-23 13:12); sunrise 06:31 → 06:37 (+6 min) |
| 2027-02-24 | tithi end +204 min (2027-02-24T20:41 → 2027-02-25 00:05); nakṣatra end +192 min (2027-02-24T09:39 → 2027-02-24 12:51); sunrise 06:31 → 06:37 (+6 min) |
| 2027-02-25 | tithi end +211 min (2027-02-25T20:18 → 2027-02-25 23:49); nakṣatra end +206 min (2027-02-25T09:33 → 2027-02-25 12:59); sunrise 06:30 → 06:36 (+6 min) |
| 2027-02-26 | tithi end +199 min (2027-02-26T20:44 → 2027-02-27 00:03); nakṣatra end +202 min (2027-02-26T10:13 → 2027-02-26 13:35); sunrise 06:30 → 06:35 (+5 min) |
| 2027-02-27 | tithi end +172 min (2027-02-27T21:55 → 2027-02-28 00:47); nakṣatra end +183 min (2027-02-27T11:39 → 2027-02-27 14:42); sunrise 06:29 → 06:34 (+5 min) |
| 2027-02-28 | tithi end +133 min (2027-02-28T23:47 → 2027-03-01 02:00); nakṣatra end +150 min (2027-02-28T13:47 → 2027-02-28 16:17); sunrise 06:29 → 06:33 (+4 min) |
| 2027-03-01 | tithi end +90 min (2027-03-02T02:08 → 2027-03-02 03:38); nakṣatra end +112 min (2027-03-01T16:27 → 2027-03-01 18:19); sunrise 06:28 → 06:32 (+4 min) |
| 2027-03-02 | tithi end +49 min (2027-03-03T04:45 → 2027-03-03 05:34); nakṣatra end +72 min (2027-03-02T19:27 → 2027-03-02 20:39); sunrise 06:28 → 06:32 (+4 min) |
| 2027-03-03 | tithi end 2027-03-04T07:25 → book prints 60-00; nakṣatra end +37 min (2027-03-03T22:34 → 2027-03-03 23:11); sunrise 06:27 → 06:31 (+4 min) |
| 2027-03-04 | tithi end +17 min (2027-03-04T07:25 → 2027-03-04 07:42); nakṣatra end +13 min (2027-03-05T01:35 → 2027-03-05 01:48); sunrise 06:26 → 06:31 (+5 min) |
| 2027-03-05 | tithi end -7 min (2027-03-05T09:55 → 2027-03-05 09:48); sunrise 06:26 → 06:30 (+4 min) |
| 2027-03-06 | tithi end -22 min (2027-03-06T12:04 → 2027-03-06 11:42); nakṣatra end 2027-03-07T06:42 → book prints 60-00; sunrise 06:25 → 06:29 (+4 min) |
| 2027-03-07 | tithi end -30 min (2027-03-07T13:47 → 2027-03-07 13:17); nakṣatra end -9 min (2027-03-07T06:42 → 2027-03-07 06:33); sunrise 06:25 → 06:29 (+4 min) |
| 2027-03-08 | tithi end -32 min (2027-03-08T15:00 → 2027-03-08 14:28); nakṣatra end -12 min (2027-03-08T08:35 → 2027-03-08 08:23); sunrise 06:24 → 06:29 (+5 min) |
| 2027-03-09 | tithi end -32 min (2027-03-09T15:41 → 2027-03-09 15:09); nakṣatra end -14 min (2027-03-09T09:58 → 2027-03-09 09:44); sunrise 06:23 → 06:28 (+5 min) |
| 2027-03-10 | tithi end -35 min (2027-03-10T15:53 → 2027-03-10 15:18); nakṣatra end -17 min (2027-03-10T10:52 → 2027-03-10 10:35); sunrise 06:23 → 06:27 (+4 min) |
| 2027-03-11 | tithi end -40 min (2027-03-11T15:38 → 2027-03-11 14:58); nakṣatra end -21 min (2027-03-11T11:20 → 2027-03-11 10:59); sunrise 06:22 → 06:26 (+4 min) |
| 2027-03-12 | tithi end -51 min (2027-03-12T14:58 → 2027-03-12 14:07); nakṣatra end -32 min (2027-03-12T11:22 → 2027-03-12 10:50); sunrise 06:21 → 06:26 (+5 min) |
| 2027-03-13 | tithi end -60 min (2027-03-13T13:55 → 2027-03-13 12:55); nakṣatra end -42 min (2027-03-13T11:03 → 2027-03-13 10:21); sunrise 06:21 → 06:26 (+5 min) |
| 2027-03-14 | tithi end -73 min (2027-03-14T12:32 → 2027-03-14 11:19); nakṣatra end -56 min (2027-03-14T10:23 → 2027-03-14 09:27); sunrise 06:20 → 06:25 (+5 min) |
| 2027-03-15 | tithi end -65 min (2027-03-15T10:52 → 2027-03-15 09:47); nakṣatra end -47 min (2027-03-15T09:26 → 2027-03-15 08:39); sunrise 06:20 → 06:24 (+4 min) |
| 2027-03-16 | tithi end -102 min (2027-03-16T08:55 → 2027-03-16 07:13); nakṣatra end -84 min (2027-03-16T08:13 → 2027-03-16 06:49); sunrise 06:19 → 06:24 (+5 min) |
| 2027-03-17 | tithi 9 → 10 (śukla daśami); tithi end +1185 min (2027-03-17T06:44 → 2027-03-18 02:29); nakṣatra 6 → 7 (Punarvasu); nakṣatra end +1249 min (2027-03-17T06:45 → 2027-03-18 03:34); sunrise 06:18 → 06:23 (+5 min) |
| 2027-03-18 | tithi end -106 min (2027-03-19T01:52 → 2027-03-19 00:06); nakṣatra end -87 min (2027-03-19T03:21 → 2027-03-19 01:54); sunrise 06:18 → 06:23 (+5 min) |
| 2027-03-19 | tithi end -89 min (2027-03-19T23:18 → 2027-03-19 21:49); nakṣatra end -70 min (2027-03-20T01:31 → 2027-03-20 00:21); sunrise 06:17 → 06:22 (+5 min) |
| 2027-03-20 | tithi end -66 min (2027-03-20T20:46 → 2027-03-20 19:40); nakṣatra end -46 min (2027-03-20T23:44 → 2027-03-20 22:58); sunrise 06:16 → 06:21 (+5 min) |
| 2027-03-21 | tithi end -36 min (2027-03-21T18:22 → 2027-03-21 17:46); nakṣatra end -17 min (2027-03-21T22:07 → 2027-03-21 21:50); sunrise 06:15 → 06:20 (+5 min) |
| 2027-03-22 | nakṣatra end +15 min (2027-03-22T20:46 → 2027-03-22 21:01); sunrise 06:15 → 06:20 (+5 min) |
| 2027-03-23 | tithi end +28 min (2027-03-23T14:29 → 2027-03-23 14:57); nakṣatra end +46 min (2027-03-23T19:49 → 2027-03-23 20:35); sunrise 06:14 → 06:19 (+5 min) |
| 2027-03-24 | tithi end +55 min (2027-03-24T13:15 → 2027-03-24 14:10); nakṣatra end +70 min (2027-03-24T19:25 → 2027-03-24 20:35); sunrise 06:13 → 06:18 (+5 min) |
| 2027-03-25 | tithi end +74 min (2027-03-25T12:38 → 2027-03-25 13:52); nakṣatra end +86 min (2027-03-25T19:39 → 2027-03-25 21:05); sunrise 06:13 → 06:17 (+4 min) |
| 2027-03-26 | tithi end +81 min (2027-03-26T12:44 → 2027-03-26 14:05); nakṣatra end +88 min (2027-03-26T20:36 → 2027-03-26 22:04); sunrise 06:12 → 06:16 (+4 min) |
| 2027-03-27 | tithi end +75 min (2027-03-27T13:34 → 2027-03-27 14:49); nakṣatra end +78 min (2027-03-27T22:14 → 2027-03-27 23:32); sunrise 06:11 → 06:16 (+5 min) |
| 2027-03-28 | tithi end +56 min (2027-03-28T15:06 → 2027-03-28 16:02); nakṣatra end +55 min (2027-03-29T00:32 → 2027-03-29 01:27); sunrise 06:11 → 06:15 (+4 min) |
| 2027-03-29 | tithi end +27 min (2027-03-29T17:12 → 2027-03-29 17:39); nakṣatra end +25 min (2027-03-30T03:18 → 2027-03-30 03:43); sunrise 06:10 → 06:14 (+4 min) |
| 2027-03-30 | tithi end -8 min (2027-03-30T19:41 → 2027-03-30 19:33); nakṣatra end -7 min (2027-03-31T06:21 → 2027-03-31 06:14); sunrise 06:09 → 06:14 (+5 min) |
| 2027-03-31 | tithi end -39 min (2027-03-31T22:17 → 2027-03-31 21:38); nakṣatra 20 → 21 (Uttarāṣāḍhā); nakṣatra end 2027-03-31T06:21 → book prints 60-00; sunrise 06:09 → 06:14 (+5 min) |
| 2027-04-01 | tithi end -66 min (2027-04-02T00:46 → 2027-04-01 23:40); nakṣatra end -35 min (2027-04-01T09:25 → 2027-04-01 08:50); sunrise 06:08 → 06:13 (+5 min) |
| 2027-04-02 | tithi end -80 min (2027-04-03T02:53 → 2027-04-03 01:33); nakṣatra end -54 min (2027-04-02T12:16 → 2027-04-02 11:22); sunrise 06:07 → 06:13 (+6 min) |
| 2027-04-03 | tithi end -82 min (2027-04-04T04:27 → 2027-04-04 03:05); nakṣatra end -62 min (2027-04-03T14:41 → 2027-04-03 13:39); sunrise 06:07 → 06:12 (+5 min) |
| 2027-04-04 | tithi end -70 min (2027-04-05T05:24 → 2027-04-05 04:14); nakṣatra end -59 min (2027-04-04T16:33 → 2027-04-04 15:34); sunrise 06:06 → 06:12 (+6 min) |
| 2027-04-05 | tithi end -49 min (2027-04-06T05:41 → 2027-04-06 04:52); nakṣatra end -43 min (2027-04-05T17:46 → 2027-04-05 17:03); sunrise 06:05 → 06:11 (+6 min) |
| 2027-04-06 | tithi end -22 min (2027-04-07T05:21 → 2027-04-07 04:59); nakṣatra end -22 min (2027-04-06T18:23 → 2027-04-06 18:01); sunrise 06:05 → 06:10 (+5 min) |
| 2027-04-07 | tithi end +8 min (2027-04-08T04:29 → 2027-04-08 04:37); nakṣatra end +6 min (2027-04-07T18:25 → 2027-04-07 18:31); sunrise 06:04 → 06:09 (+5 min) |
