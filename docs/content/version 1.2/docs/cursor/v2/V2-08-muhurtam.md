# V2-08 — Muhūrtam (kamala): a good day for a personal milestone

READ FIRST: v2-ui-spec §5 Muhūrtam (M1–M3), K22 · `png/M1.png`–`M3.png` · changes §10 (D-07, R-80–R-83) ·
master rules "Free will, good only"

Pick a milestone → see good days in the next 30 or 60 days, each with a good-time window and **why**. Only good
days are ever shown. Not for saṃskāras (vivāham, gṛhapraveśam, upanayanam): those are not offered at all.

## Content (rules are content, never code: R-80)
Create these files with `status: draft` and empty `reviewed_by`. **Release builds hide Muhūrtam until all three
are reviewed** (R-83). English lines below are a starting draft for Siddharth to review; te/hi come from the
native read.

`content/muhurtam/milestones.csv`
```
id,icon,title_en,purpose_en,nakshatras,weekdays,special
vehicle-two,bike,First bike or scooter,vehicles,svati|punarvasu|shravana|dhanishtha|shatabhisha|ashvini|pushya|hasta,mon|wed|thu|fri,
vehicle-four,car,First car,vehicles,svati|punarvasu|shravana|dhanishtha|shatabhisha|ashvini|pushya|hasta,mon|wed|thu|fri,
gold,ring,Gold or jewellery,buying gold,pushya|rohini|revati|ashvini|hasta|anuradha,thu|fri,obs.akshaya-tritiya|obs.dhanatrayodashi
device,laptop,Laptop or phone,new tools for work and study,ashvini|pushya|hasta|svati|punarvasu|shravana|dhanishtha|shatabhisha,wed|thu,
exam,pen,Pen or books before exams,learning,hasta|pushya|shravana|ashvini|punarvasu|revati,wed|thu,obs.vasanta-panchami|obs.vijayadashami
admit,card,Puja for an admit card,learning,hasta|pushya|shravana|ashvini|punarvasu|revati,wed|thu,
course,book,Starting a course,learning,hasta|pushya|shravana|ashvini|punarvasu|revati,wed|thu,obs.vijayadashami
job,brief,First day at a new job,new beginnings,rohini|uttara-phalguni|uttarashadha|uttara-bhadrapada|mrigashira|chitra|anuradha|revati,mon|wed|thu|fri,
journey,pin,A journey,journeys,ashvini|pushya|hasta|anuradha|revati|mrigashira|punarvasu|shravana,mon|wed|thu|fri,
```
`content/muhurtam/nakshatra-nature.csv` — all 27: `id, class (movable|fixed|soft|light|fierce|sharp|mixed),
line_en` (e.g. "Dhaniṣṭhā is a moving star"). Use the standard classes (movable: Svāti, Punarvasu, Śravaṇa,
Dhaniṣṭhā, Śatabhiṣam; fixed: Rohiṇī, the three Uttaras; soft: Mṛgaśira, Citta, Anūrādha, Revatī; light:
Aśvinī, Puṣyami, Hasta; mixed: Kṛttikā, Viśākha; fierce: Bharaṇī, Makha, the three Pūrvas; sharp: Ārdra,
Āśleṣa, Jyeṣṭha, Mūla). Only classes used in milestones get a line; others are never shown.

`content/muhurtam/tara.csv` — the nine tārās, `n, name, good (yes|no), meaning_en`:
Sampat (2, prosperity), Kṣema (4, well-being), Sādhana (6, achievement), Mitra (8, friendship),
Parama-mitra (9, close friendship) are `yes`. The others are `no`, with **no meaning text** (never shown).

`content/muhurtam/exclude-tithis.csv` — chavithi, navami, caturdashi (both pakṣas), amāvāsya.

## How days are chosen
For each day in the range (TTD day in IST, same data as Calendar):
1. The nakṣatram prevailing during the day's good-time window is in the milestone's list. If the nakṣatram
   changes inside the window, use only the part of the window where the listed star holds; if under 24 minutes
   remain, skip the day. (If the daily data lacks nakṣatram end times, add them in `build_content.py` with the
   same ephemeris and ayanāṃśa as tithi.)
2. Weekday in the milestone's list.
3. Tithi not in the exclude list.
4. With a birth star: tārā = ((day star index − birth star index + 27) mod 27) + 1, then mod 9 (0 → 9); keep only
   `good: yes`. Without a birth star: skip this step.
5. Attach the window (shown in the phone's zone with IST beside, as Calendar).

A milestone's `special` observances (e.g. Akṣaya Tṛtīya for gold) are always included, skipping steps 1, 2
and 4; they still get the window.
Sort by date; show 5, then "Show more".

Why line (template, content strings): "{nature line}, traditionally good for {purpose}." + with a birth star:
" Counted from your {birth star} it is your {tārā} tārā, linked with {meaning}." Special days add: "{Observance}
is itself a good day for {purpose}."

## Screens
- **M1:** intro, the "Every day is God's day" line, Your star row (→ C4 when missing), milestone tiles.
- **M2:** chips 30 / 60 days, K22 cards, empty state exactly "No day in these weeks fits closely. Try 60 days."
- **M3 Why this day (sheet):** The day's star · Your star · The good time; Add to calendar (phone calendar via
  `AddToCalendar`, optional); Close.
- Entry: Home tile, and "Find a good day" on Calendar C1.

## Acceptance checks
1. M1–M3 match their PNGs.
2. Unit tests: tārā counting for Rohiṇī→Dhaniṣṭhā = Sampat; Rohiṇī→Punarvasu = Kṣema; Revatī→Aśvinī wraps
   correctly; every excluded tithi never appears; a special observance always appears.
3. No negative word anywhere in Muhūrtam strings or content (grep the §1 list plus "Vipat", "Pratyak",
   "Naidhana", "Janma" in shown text).
4. Without a birth star, results appear with the short why and the Add-star prompt.
5. Release build hides Muhūrtam while any of its content is draft.
6. No saṃskāra milestone exists.

## Needs from Siddharth
Review all four content files (and a purohit when found); te/hi lines via the native read.
