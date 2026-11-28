# TTD calendar data — load and check (for Cursor)

Source: TTD *Śrī Parābhava nāma samvatsara siddhānta pañcāṅgam 2026–27*. The daily pages are 100–151 and cover 19 Mar 2026 to 7 Apr 2027. The Telugu is in a private font, so the data was read from the page layout and the numbers, then checked by eye against the printed pages. The times are for **Tirupati**. The book's sunrise runs about 4–6 min later than astronomical sunrise there, so use the book's own `sunrise` column when you decide "at sunrise".

## Files (put in `content/calendar/`)

| File | What |
|---|---|
| `ttd-parabhava-2026-27.csv` | One row per day, 385 rows. Columns: sunrise and sunset, tithi at sunrise (1–30 and name) with its end time, any second tithi that day, nakṣatra at sunrise (1–27 and name) with its end time, any second nakṣatra, the varjyam windows the book prints, the book page, and a note |
| `varjyam-offsets.csv` | The book's varjyam start ghaṭi for each nakṣatra, as a fraction of 60 ghaṭis of that nakṣatra. Each window is 4 ghaṭis long. Mūla has two windows (20 and 56) |
| `ttd-observances-dec2026-apr2027.csv` | The observances the book prints from 4 Dec 2026 to 7 Apr 2027, on its civil dates |

Times are IST, `YYYY-MM-DD HH:MM`. A time past midnight carries the next date. `after next sunrise` means the book prints 60-00, so the tithi or nakṣatra runs the whole day.

## 1. Varjyam

The book's offsets were worked out from 362 printed windows. They match the standard table on all 27 nakṣatras, plus a second Mūla window at 56.

1. Compare `VISH_FROM` and `VISH_TO` in the app with `varjyam-offsets.csv`.
2. If all 27 match and both Mūla windows are handled, show the named Varjyam row again. If not, replace the app table with this file.
3. Check: for 1–31 Dec 2026, the app's Varjyam windows equal the `varjyam` column within ±3 min.

## 2. Tithi and nakṣatra, Dec 2026 – Mar 2027

1. For every day from 1 Dec 2026 to 7 Apr 2027, compare the computed calendar with the CSV:
   - tithi at sunrise (number)
   - tithi end time
   - nakṣatra at sunrise (number)
   - nakṣatra end time
   Use a ±5 min tolerance on end times.
2. Where they differ, the book wins. Write the book's values as day overrides (content-architecture §6.7).
3. Fill in `docs/v3/calendar-recheck.md` with each date, what differed and by how much.
4. Load the rest of the book (19 Mar – 30 Nov 2026) the same way, so the whole samvatsaram is TTD-checked.
5. Apr – Dec 2027 stays computed and marked `verify: true` until the next book (Plavaṅga, from 7 Apr 2027).

Quirks already in the CSV `note` column:
- 7 days where the book's ghaṭi and clock time for a tithi end disagree: 9 Jul, 10 Aug, 2 Sep, 23 Nov and 27 Nov 2026, and 17 Jan and 16 Mar 2027. Most are off by 4–31 min; 23 Nov is off by 3 h. The clock time is used, because it fits the tithis on either side.
- 21 Sep 2026: the nakṣatra is printed as 60-00.
- 3 Apr 2027: Dhaniṣṭhā is printed with a clock time only.

## 3. Festivals

Compare the app's observance dates from 4 Dec 2026 to 7 Apr 2027 with `ttd-observances-dec2026-apr2027.csv`. List any that land on a different civil date, and fix the rule rather than the date. Watch these:
- **Mahāśivarātri, 6 Mar 2027.** Trayodaśī is the sunrise tithi. The rule is caturdaśī at night, not at sunrise.
- **Datta jayanti, 23 Dec 2026, and Māgha pūrṇimā, 20 Feb 2027.** The tithi starts after sunrise, so the festival day isn't decided by the sunrise tithi.
- **Ekādaśī, 18 and 19 Jan 2027.** The book gives smārta and vaiṣṇava ekādaśī on different days.
- **Vaikuṇṭha ekādaśī, 20 Dec 2026.** TTD keeps it in Dhanurmāsam (Mārgaśira śukla ekādaśī).
- **Bhogi and Saṅkrānti, 14 and 15 Jan 2027.** The Sun enters Makara at 02:59 on 15 Jan.
- **Ugadi, 7 Apr 2027.**

## Done when
- The Varjyam row shows with values that match the book.
- `calendar-recheck.md` lists every Dec–Mar difference with its override.
- Every Dec–Mar observance in the app is on the book's date.
