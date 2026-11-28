# Sannidhi v4 — gods, festivals, japam, stories (changes on top of v3)

15 Nov 2026 · for Cursor · Android first, same screens on iPhone (shared code)

**What this is.** The content layer for 13 gods and 21 festivals, and the flows that use it. Everything not named
here stays as in `docs/v3/v3-spec.md`. Where this file and v3 differ, this file wins.

## Files in this package

| Path | What |
|---|---|
| `docs/v4/v4-spec.md` | This file |
| `docs/v4/art-and-motion.md` | The soft tholu look, motion, sizes, what is still to draw |
| `docs/v4/festivals-all.md` | All 21 festivals in one file (for reading; the app reads the per-festival files) |
| `content/art/gods/*.svg` | 14 gods + Mūṣika |
| `content/gods/gods.yaml` | God registry: names, art, tint, scene, festivals, japam, stories |
| `content/festivals/<id>.md` | One file per festival: rule, stage window, Pre · During · Post |
| `content/japam/sets.yaml` | What can be chanted, per god, with unit, text status and voice |
| `content/texts/puja-texts.yaml` | Puja texts the festival steps point to (saṅkalpam, ṣoḍaśopacāra, dhyānams…) |
| `content/stories/outlines/*.md` | 25 story outlines (gate 1, awaiting approval) |
| `content/audio/voice-list.md` + `chant-checklist.csv` | Voices, Sarvam settings, file plan |
| `soft-tholu-chars.py` | Source of the art (not used by the app) |

## 1. Decisions (D4-xx)

| ID | Decision |
|---|---|
| D4-01 | **13 gods** in this order: Gaṇeśa, Śiva, Pārvatī, Subrahmaṇya, Veṅkaṭeśvara, Satyanārāyaṇa, Lakṣmī, Krishna, Rāma, Hanumān, Durgā, Sūrya, Ayyappa. English UI uses plain names (Krishna, not Kṛṣṇa); IAST stays for the IAST script option |
| D4-02 | **One look**: soft tholu art everywhere, with looping idle motion (art-and-motion.md). Replaces the painted deity art and the vermilion side-view puppets |
| D4-03 | **Festival page opens on the stage that fits the date** (§3). The devotee can still tap any stage |
| D4-04 | **Pre shares two things**: the samāgri list (v3 W2) and festival wishes (v3 W1). No invites |
| D4-05 | **Guided chanting with Sarvam voices** ships in v1: voice file + app-mixed drone (§5). Vedic texts are text only |
| D4-06 | **Sacred text is imported, never typed**: a set or step whose text is not imported shows its plain instruction only, and is hidden from "What to chant" in release builds (R-08) |
| D4-07 | Purohit review is treated as passed for v1; every sacred file keeps `review: purohit` so it can be re-checked |
| D4-08 | Stories are for every age: card copy "Stories of the gods · Read or watch, for every age" |
| D4-09 | Regional variants live in the content: dish names by the saved state first, region notes under "In other homes", region-specific dates (Hanumat Jayanti) by state |

## 2. Content model

**God** (`gods.yaml`): `id`, `names{te,hi,sa,iast,en}`, `also`, `art`, `companions`, `tint[2]`, `scene`, `weekdays`,
`monthly`, `festivals[]`, `japam[]`, `stories[]`.

**Festival** (`content/festivals/<id>.md`): front matter — `id`, `title{en,te,hi}`, `gods[]`, `kind`
(`festival | vratam | monthly | season`), `rule` (text shown to the devotee), `rule_key` (what the date engine
reads), `stage_window{pre_days, post_days, post_until?}`, `tint`, `hero_art`, `share{samagri, wish}`,
`wish{te,hi,en}|null`, `katha[]`, `review`. Body — `## Pre` (Why this day · Prepare · Setup · Sāmagri table),
`## During` (steps table: #, Step, What to do, Text id), `## Post` (Naivedyam table · After the puja · In other homes).
Parse the tables; a row's `Text` cell is a text id or `—`.

**Japam set** (`sets.yaml`): `id`, `god`, `title`, `kind`, `unit (count | reading)`, `text (ready | imported |
to-import | text-only)`, `sa` / `te` (only for `ready`), `source`, `voice`, `note`.

**Dates.** The date engine resolves `rule_key` against the TTD pañcāṅgam file each year (v3 §9 rules stand).
Keys used: `masam`, `paksha`, `tithi`, `prevails (sunrise | madhyahna | pradosha | nishita | moonrise)`,
`weekday`, `repeat (monthly | each in masam | daily in range | daily in season | any purnima or chosen day)`,
`solar (dhanus | makara_entry | vrischika_entry)`, `days`, `tithi_from/tithi_to`, `before: purnima`,
`by_region{te, default}`. Where the TTD book names the festival's date, the book wins.

## 3. Festival page — stage by date (replaces P3–P5 tab behaviour)

| When (local, sunrise to next sunrise is one day) | Opens on | Top line |
|---|---|---|
| More than `pre_days` before | Pre | "In 23 days · Mon 16 Nov" |
| Within `pre_days` before | Pre, with the prepare reminder card first | "In 2 days · Prepare" |
| The day (or each day of a range) | During, with **Start guided puja** pinned | "Today" / "Day 4 of 9" |
| Within `post_days` after | Post | "Yesterday" / "Nimajjanam today" |
| After that | Pre of the next occurrence | as row 1 |

- Recurring kinds (`monthly`, `each in masam`) use the next occurrence. Seasons (Dhanurmāsam, Ayyappa maṇḍala)
  stay on During for the whole season with "Day N of M".
- StageBar stays visible; tapping a stage never changes the date logic.
- **Pre** shows: Why this day · Prepare (if any) · Setup · Sāmagri (TickRows) · closing line · **Share list** ·
  **Send wishes** (only when `wish` is not null).
- **During** shows step cards (v2 P4): number, title, what to do, mantra block when the text is imported (script
  switch + Listen when audio exists), katha step → story.
- **Post** shows naivedyam cards (names with the saved state's name first; why), after-the-puja lines, "In other
  homes".

## 4. God page (replaces v2 P2 lists)

Hero (god art on its scene) · intro · **Festivals** (ListRows: title · next date, nearest first) · **Chant**
(the god's japam sets that are available: title · "count" or "one reading"; → Sankalpam S2 with the god and the
set preselected) · **Stories** (story cards for the god) · **Listen** (Shloka module, if the god has shlokas).

## 5. Japam player and audio (extends Sankalpam player)

- **Mantra (unit count):** play `<id>.wav`, gap 1.2 s, repeat; count +1 at the end of each repetition; stop at the
  goal for this sitting or on Pause. Manual +1 / +11 / +108 stays.
- **Nāmāvaḷi / stotram / sahasranāmam (unit reading):** play the parts in order; the current name or śloka is lit
  from the `.json` timings; +1 reading at the end of the last part.
- **Music:** loop `mus.chant.drone.m4a` 18 dB under the voice; it does not change with speed. Music switch on the
  player, remembered.
- **Speed** 1×, 1.25×, 1.5× changes the voice only (time-stretch, pitch kept).
- **Text-only sets:** Read mode only; no Listen button; counting by "I finished a reading".
- Audio prep (Cursor): from `_incoming/audio-from-sarvam/` → loudness −16 LUFS, trim silence, optional pitch from
  `content/audio/settings.yaml`, AAC 128k, alignment `.json`. Never generate speech.

## 6. Home, Calendar, Stories

- **Home → Coming up:** the next festival for any god, then family days (v3). On a festival day the hero is the
  FestivalHero with that festival's tint and the god's art.
- **Calendar:** observance rows link to the festival page; month view marks festival days with the god's tint dot.
- **Stories:** god cards in grid order; each god shows its stories; the katha step of a festival opens its story.
  Card copy per D4-08.

## 7. Checks for every module prompt

1. Every `gods[*].festivals/japam/stories` id exists; every festival step's text id exists in `sets.yaml` or
   `puja-texts.yaml`.
2. No sacred text in code or in festival files; only in `content/texts/` and the `ready` lines of `sets.yaml`.
3. Release build hides sets with `text: to-import` and stories not yet scripted (R-08).
4. Stage-by-date table passes: 10 days before, 2 days before, on the day, day 4 of Navarātri, the day after,
   a monthly Saṅkaṣṭahara, Dhanurmāsam day 12.
5. Gods animate as specified; reduce-motion stops all loops.
6. Never-words search across content (v3 §7 list) is clean.

## 8. Open

| # | Question |
|---|---|
| 1 | Approve the 25 story outlines (four are popular tellings: Annapūrṇā, Pranava, squirrel, seven horses) |
| 2 | te-IN vs hi-IN A/B for Sanskrit chanting — Siddharth to choose by ear |
| 3 | Navarātri forms by state (`content/calendar/navaratri-forms.csv`) — North Navadurgā vs Vijayawāḍa alaṅkārams |
| 4 | Sources for the `to-import` texts — which printed editions Siddharth prefers (TTD, Gita Press, family books) |
