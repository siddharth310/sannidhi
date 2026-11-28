# Sannidhi — revamp change list

5 Nov 2026 · consolidated 6 Nov 2026 after Siddharth's answers · Source: "Sannidhi simulated insights" page

> The 8 testers behind section 1 are simulated personas, not real people. Real issues from friends are marked **(real)**.

IDs (R-xx) are stable so Cursor prompts and test workbooks can refer to them.
Priority: **P0** blocks the revamp · **P1** in the revamp · **P2** after.

---

## 1. What the testing says

| Signal | Result | What it means |
|---|---|---|
| Would open Look B daily | 7 of 8 (1 "both") | Move to B |
| Look B feels more devotional | 8 of 8 | B's warmth is the point |
| Easier to find your way | B 3 · A 3 · both 2 | Mix B with A |
| Easy to read (1–5) | Elders 2 and 3; others 4–5 | Text size is the top fix |
| Words for B | Warm, Rich, Divine … Busy, Showy, Too much | Warm, but at the edge |
| Movement | A little 5 · still 2 · more 1 | Gentle only |
| Reminders | Festivals only 5 · none 2 · daily 1 | Opt-in, festival prep only |
| Liked most | Auto count after listening, tithi + good times together, guided puja, samāgri alternatives, no ads, no rāhu kālam | Keep untouched |

---

## 2. Decisions (all closed)

| ID | Decision |
|---|---|
| D-01 | **Bottom bar: yes**, 5 items: Home · Puja · Calendar · Sankalpam · Shloka. Stories and Muhūrtam open from Home |
| D-02 | **Festival reminders:** opt-in per festival, for preparation: a few days before (samāgri to buy, what to prepare), then the day before. Never for japam or daily puja |
| D-03 | **Module name:** keep Sankalpam |
| D-04 | **One calendar worldwide:** TTD dates for everyone. Times shown automatically in the phone's own time, with IST small beside. No setting. Revisit after feedback |
| D-05 | **Deity art:** current style for now |
| D-06 | **Greeting:** yes, in the app language (Telugu, English, Hindi, Sanskrit) |
| D-07 | **Muhūrtam scope:** personal milestones a person feels are worth it (first laptop, first bike, first car …). Not saṃskāras (no vivāham, no gṛhapraveśam), not everyday buying |
| D-08 | **Shloka audio online for now**, text mapped to audio verse by verse. Offline later |
| D-09 | **No commercial label licence** (not viable). Audio from a commissioned reciter or singer, or AI-rendered (see Q-01) |
| D-10 | **iPhone:** build together in shared code, release Android first |

---

## 3. Bugs first (real)

| ID | P | Bug |
|---|---|---|
| B-01 | P0 | Calendar did not work for some testers |
| B-02 | P0 | Nakṣatra finder crashed after a friend entered birth details |
| B-03 | P0 | Android Back closed the app from an inner screen |
| B-04 | P0 | Story audio silent (hide the control until narration exists) |

Test phones: OnePlus Nord, Google Pixel 9a, Motorola. Test builds go through Play Console internal testing so
crash details arrive without adding any crash SDK.

## 4. Global changes

| ID | P | Change |
|---|---|---|
| R-01 | P0 | Base text: body ≥ 18sp, sacred text ≥ 22sp (Telugu ≥ 24sp), labels ≥ 14sp |
| R-02 | P0 | In-app text size control (A · A+ · A++, see v2-ui-spec §2.3), on first run and in profile |
| R-03 | P0 | Bottom bar (D-01) on every main screen; Back works one step at a time |
| R-04 | P0 | Density: no more than 3 big cards before scrolling; modules as a compact tile grid (from Look A) |
| R-05 | P1 | Motion: one gentle loop per screen at most. Off when the phone's reduce-motion is on |
| R-06 | P1 | Regional names first everywhere (Vināyaka Chavithi for a Telugu home) |
| R-07 | P1 | Every icon has its name under it in the chosen language |
| R-08 | P1 | Release builds hide anything unfinished: no "coming soon", no silent audio, no placeholder page |
| R-09 | P1 | Design tokens for the A+B mix: B's warm surfaces, A's clear tiles; Mandir palette, gold hairline-only |
| R-10 | P2 | Light haptic on count and step complete (can be turned off) |

## 5. Home (Look A + Look B)

| ID | P | Change |
|---|---|---|
| R-20 | P0 | Order: small sky with deepam → greeting → day · date · tithi on one line → panchāṅgam card → festival countdown → today's shloka with audio → **all module tiles** (Puja, Calendar, Sankalpam, Stories, Shloka, Muhūrtam) → My sādhana bar |
| R-21 | P1 | No inspiration quote |
| R-23 | P1 | "Continue" card only when something is mid-way. Never what was missed |
| R-24 | P1 | My sādhana bar shows where counts are saved |

## 6. Puja

| ID | P | Change |
|---|---|---|
| R-30 | P1 | One plain-language "why" line under each step |
| R-31 | P1 | Guided mode: bigger text, one step per view, full-width Next |
| R-33 | P1 | "Remind me to prepare" on each festival page (D-02) |

## 7. Calendar

| ID | P | Change |
|---|---|---|
| R-40 | P0 | Dates from TTD for everyone (D-04) |
| R-41 | P0 | Good times converted to the phone's time zone automatically; IST shown small beside |
| R-42 | P1 | Larger text on the month grid and today panel |

## 8. Sankalpam

| ID | P | Change |
|---|---|---|
| R-51 | P1 | After any count: "Saved in My japam" with a link |
| R-52 | P1 | Groups (M6), starting with sahasranāmam pārāyaṇam groups |
| R-53 | P2 | Optional large tap-counter with haptic |

## 9. New module: Shloka (listen only)

No counts, no goals, no groups, nothing logged.

| ID | P | Change |
|---|---|---|
| R-70 | P1 | Top: "Suggested for today" (weekday, tithi, festival). Only a suggestion; anything plays from the god grid |
| R-71 | P1 | God → type → text (stotram, aṣṭakam, sahasranāmam, kavacham, suprabhātam, chālīsā, Gītā by chapter, Sundarakāṇḍam by sarga) |
| R-72 | P1 | Now-playing bar on every screen: play/pause, stop, forward/back. Full player: seek, speed 1x / 1.25x / 1.5x, text on/off, script choice, sleep timer. Lock-screen controls on both phones |
| R-73 | P1 | Long texts remember position ("Continue · Sundarakāṇḍam, sarga 12") |
| R-74 | P1 | Day suggestions in content (`content/shloka/day-map.csv`), regional variants side by side |
| R-75 | P2 | "Make this a sankalpam" button |
| R-76 | P1 | Audio streams online (D-08), hosted in the same Firebase project as groups. Text highlights verse by verse from a timing file, as in the aṣṭottaram |
| R-77 | P2 | Offline downloads later |
| R-78 | P0 | Audio source per D-09. No commercial recordings |

## 10. New module: Muhūrtam (good day for a milestone)

Pick a milestone → see the good days in the next 60 days, each with a good-time window and **why** in plain words.
Only good days are ever shown. Never "avoid", never a bad omen, never what happens on other days.
Line on screen: every day is God's day; these carry extra alignment with your star.

### Starter milestones

| Milestone | Nakṣatrams traditionally favoured | Days often preferred | Special days |
|---|---|---|---|
| First bike, scooter or car | Movable stars (Svāti, Punarvasu, Śravaṇa, Dhaniṣṭhā, Śatabhiṣam) and light stars (Aśvinī, Puṣyami, Hasta) | Mon, Wed, Thu, Fri | — |
| Gold or jewellery | Puṣyami, Rohiṇī, Revatī, Aśvinī, Hasta, Anūrādha | Thu, Fri | Guru-Puṣya, Akṣaya Tṛtīya, Dhanatrayodaśi |
| Laptop, phone, a tool for work or study | Light and movable stars | Wed, Thu | — |
| Pen or books before exams; puja for an admit card | Hasta, Puṣyami, Śravaṇa, Aśvinī, Punarvasu, Revatī | Wed, Thu | Vasanta Pañcami, Vijayadaśami |
| Starting a course or lessons | Same as above | Wed, Thu | Vijayadaśami |
| First day at a new job | Fixed stars (Rohiṇī, Uttara trio) and soft stars (Mṛgaśira, Citta, Anūrādha, Revatī) | Mon, Wed, Thu, Fri | — |
| A journey or yātra | Aśvinī, Puṣyami, Hasta, Anūrādha, Revatī, Mṛgaśira, Punarvasu, Śravaṇa | Mon, Wed, Thu, Fri | — |

### How a day is chosen (used to pick days, never shown as "bad")

1. The day's nakṣatram fits the milestone (table above).
2. The person's star: the day's nakṣatram counted from their birth star lands on Sampat, Kṣema, Sādhana,
   Mitra or Parama-mitra (tārā balam). This is the "why" shown to them.
3. Riktā tithis (Chavithi, Navami, Caturdaśi) and amāvāsya are left out quietly.
4. The day's good-time window from the calendar is attached.
5. Without a birth star: steps 1, 3, 4 only, and the app offers the nakṣatra finder.

| ID | P | Change |
|---|---|---|
| R-80 | P1 | Milestone list and rules live in content (`content/muhurtam/`), never in code |
| R-81 | P1 | Each day shows its why in one or two plain lines |
| R-82 | P0 | Only good days; no negative wording anywhere |
| R-83 | P0 | **Mapping is a draft** from commonly cited principles; texts and regions differ. Siddharth (and a purohit when found) reviews before release |

## 11. Rules in `v1-cursor-master.md` that change

- No bottom navigation → 5-item bottom bar.
- No reminders → except opt-in festival preparation reminders.
- No network calls outside groups → plus Shloka audio streaming.
- Calendar India-only → TTD dates worldwide, times in the phone's time zone.
- Sacred audio must be human → depends on Q-01.
- Module list gains Shloka and Muhūrtam.

## 12. Build order

0. Bug pass on current Android (section 3).
1. iOS-1: move to shared code; Android looks and works exactly the same; M1–M5 workbooks pass.
2. Revamp (sections 4–8) in shared code.
3. New modules: Shloka, Muhūrtam.
4. Android release.
5. iOS-2 (iPhone layer) and iOS-3 (App Store), then iPhone release.

## 13. Open

- Q-01 AI-rendered sacred audio in release builds: allowed? If yes, each piece is checked for pronunciation
  before it ships, and the tool's terms must allow commercial use.
