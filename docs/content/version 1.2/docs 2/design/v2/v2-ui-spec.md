# Sannidhi v2 — UI/UX spec

6 Nov 2026 · for Cursor · Android first, same screens on iPhone (shared Compose Multiplatform code)

**What this is.** The full visual and interaction spec for v2. It reforms every screen; it is not a set of
references on top of v6. Behaviour and scope come from `docs/v2/v2-revamp-changes.md` (IDs R-xx, D-xx).
Sankalpam behaviour stays as `docs/design/sankalpam-design.md` (v7); its look follows this file.

**Illustrations.** One PNG per screen in `docs/design/v2/png/<ID>.png`, the same screen as HTML in
`docs/design/v2/screens/<ID>.html` (opens offline), and all of them in `docs/design/v2/index.html`.
`F1` (foundations) and `F2` (components) picture §2 and §3.
Where a picture and this text differ, **this text wins**. Pictures use example data (Hyderabad, Fri 11 Sep 2026,
English UI); dates, tithis, nakṣatrams, sarga titles and the sacred lines in them are illustrative, never content.
Sacred text in the app comes only from `content/`.

---

## 0. Direction: Look A + Look B

| From Look A (current) | From Look B (tested) | Left out |
|---|---|---|
| Alto's sky and hills header, short | Warm maroon panchāṅgam hero card with gold hairline frame | Daily inspiration quote |
| Big clear tiles, two per row, icon in a tint circle | Greeting by name; festival countdown with days to go | Three small tiles per row |
| Script + English label on every tile | Today's shloka with play | Decorative borders on every card |
| Calm ivory ground, lots of space | Bottom bar with icon + label | Pillars, bells and textures around content |
| Cormorant titles, Inter text | Painted deity images in image slots | Purple and other colours outside the palette |

One sentence: **B's warmth on A's clarity.** Warmth lives in three places only: the sky header, the hero card,
and the deity images. Everything else stays calm ivory.

## 1. Rules that shape every screen

1. **For elders.** Text never below 14sp; body 18sp; targets 56dp; words under every icon; every gesture also
   has a button.
2. **Free will.** Show what was done, never what wasn't. Never: missed, streak, behind, incomplete, you haven't,
   0 today, overdue, bad day, dosha, remedy, avoid, inauspicious.
3. **Good only.** Calendar and Muhūrtam show good times and good days. No warnings, no rāhu kālam.
4. **Every origin as it is.** The person's own name for a festival or dish first (Vināyaka Chavithi, undrallu).
5. **One hero per screen.** At most one filled (dark) card on a screen. Everything else is ivory or a module tint.
6. **Nothing unfinished in release.** No "coming soon", no silent audio button, no empty placeholder page.

---

## 2. Foundations

### 2.1 Frame
Design frame 390 × 844. Works 360–430 wide by reflow, never by scaling. Side margin 16. One column, or two with
gap 12. Respect system insets; never draw a status bar.

### 2.2 Colour

**Base** (unchanged from v6)

| Token | Hex | Use |
|---|---|---|
| ivory | #FBF4E9 | Page |
| surface | #FFFDF8 | Cards, bars, sheets |
| ink | #2B1A1C | Text |
| inkSoft | #6B5559 | Secondary text (≥ 14sp) |
| line | #E6D6BF | Card borders, dividers |
| maroon | #7A1F2B | Brand, primary button, hero card |
| maroonDeep | #5E1620 | Pressed, hero gradient end |
| goldLabel | #F3D9A4 | Small labels on maroon |
| gold | #C79A3E | **Hairlines only**: hero frame, progress, active-tab mark, lit row line. Never a fill, never text |
| peacock | #1B3A4B | Text links |

**Module colours** — each module owns one, everywhere: its tile, its bar icon when active, its primary buttons,
selected chips and the now-playing bar while its audio plays. Text on a tint always uses **deep**; filled buttons
use **accent** with ivory text (all pairs ≥ 4.5:1).

| Module | Name | Tint | Accent | Deep |
|---|---|---|---|---|
| Puja | Kumkum | #F3E1DF | #7A1F2B | #5E1620 |
| Calendar | Chandan | #F1E6D3 | #7A5A30 | #5C4426 |
| Sankalpam | Tulasi | #E3EEDB | #3E6A33 | #2F4F27 (border #B7CDA8, locked in v7) |
| Stories | Neela | #DCE7EE | #2F6680 | #1B3A4B |
| Shloka | Haldi | #FBEFD0 | #8A5A0C | #6E4A0E |
| Muhūrtam | Kamala | #F8E1E8 | #9C4766 | #6E2E46 |

**Sky** (Home header only), by the phone's local time:

| Sky | Time | Gradient top → bottom | Hills far → near |
|---|---|---|---|
| Uṣā | 04:30–09:00 | #F2C2B6 → #FAE7D6 | #EDC1B5 #D39A96 #A5646F #7A1F2B |
| Madhyāhna | 09:00–16:30 | #CFE3E6 → #F4EFE2 | #B7C7C0 #7F9A8E #4E6B4A #3E5A34 |
| Sandhyā | 16:30–19:30 | #F0C9B4 → #F8E2C6 | #E7C2A6 #D9A58E #B97A72 #8E2430 |
| Rātri | 19:30–04:30 | #1E2238 → #2B2338 | #262A3F #1B1D2C #12131D + moon, stars |

**Rātri theme** (follows the phone's dark mode): page #1A1214, surface #2A1D20, line #3D2C2F, ink #F3E6D8,
inkSoft #C9B5A8; module tints become the module deep at 30% over surface; gold unchanged.

### 2.3 Type

Families (bundled, OFL): **Cormorant Garamond** for titles and IAST, **Inter** for everything else in Latin,
**Noto Serif Telugu** and **Noto Serif Devanagari** for sacred text and script labels, **Noto Sans Telugu** /
Inter for Telugu and Hindi UI text.

**Text size control** (R-02): three steps, chosen on first run and in Profile: **A** (standard) · **A+** · **A++**.
It multiplies the scale below; the phone's own font scale multiplies on top; the total is capped at 200%.

| Style | Font | A | A+ | A++ | Line |
|---|---|---|---|---|---|
| display | Cormorant SemiBold | 32 | 36 | 40 | 1.15 |
| title | Cormorant SemiBold | 24 | 28 | 32 | 1.2 |
| cardTitle | Cormorant SemiBold | 21 | 24 | 27 | 1.25 |
| body | Inter Regular | 18 | 21 | 24 | 1.45 |
| label | Inter Medium | 16 | 18 | 20 | 1.3 |
| caption | Inter Regular | 14 | 16 | 18 | 1.35 |
| number | Inter SemiBold | 28 | 32 | 36 | 1.1 |
| sacred | Noto Serif (script) / Cormorant (IAST) | 24 | 28 | 32 | 1.55 |
| sacredLarge (players, guided) | same | 30 | 34 | 38 | 1.55 |

Telugu and Devanagari UI text is set 2sp larger than the Latin size of the same style. Sacred text never
truncates; it wraps. **Numbers are never set in Cormorant**: its old-style figures make "1 Oct" read as "I Oct". Any date,
count or time inside a Cormorant title is set in Inter SemiBold at the same size.

### 2.4 Space, shape, depth
- Spacing 4 · 8 · 12 · 16 · 24 · 32. Card padding 16; gap between cards 12; section gap 24.
- Radius: cards and tiles 20 · buttons 16 · sheets 24 (top) · chips and pills full.
- Depth: cards are flat with a 1dp line border. Only floating things get a shadow
  `0 4 16 rgba(74,28,34,0.10)`: bottom bar, now-playing bar, hero card, sheets.

### 2.5 Motion
At most one gentle loop per screen: the deepam flame on Home, the slow sky, or the playing indicator. 200 ms for
state changes, 120 ms for the lit row. Reduce-motion on the phone turns every loop off and makes changes instant.

### 2.6 Icons
Line icons drawn from puja objects, 2.5 stroke, rounded ends, two tones (deep stroke, tint fill).
24 in the bottom bar, 40 inside a 64 tint circle on tiles. Every icon has its word under or beside it.

| Module | Icon |
|---|---|
| Home | house |
| Puja | deepam (oil lamp) |
| Calendar | page with crescent |
| Sankalpam | mala |
| Stories | open book with a star |
| Shloka | palm-leaf manuscript with sound arcs |
| Muhūrtam | kalaśam with a star above |

### 2.7 Images
Painted deity images (style as decided, D-05) appear only in image slots: god cards, god page hero, countdown,
story beats. Every slot has an ID from `content/images/manifest.csv`; when the image is missing the slot shows
the module tint with the module icon (ImageOrFallback). New slots in v2 are listed in §9.

---

## 3. Components

All components are shared. A module never draws its own version.

| ID | Component | Spec |
|---|---|---|
| K1 | **TopBar** | 64 tall, ivory. Left: ← **Back** (56 hit, word + arrow). Centre: title (cardTitle, up to two lines, never cut). Right: one optional action (text + icon). Home is no longer here; it is in the bottom bar. |
| K2 | **BottomBar** | 72 tall + system inset, surface, top hairline line, shadow. Five items: Home · Puja · Calendar · Sankalpam · Shloka. Each: icon 24 + word (label 13, never smaller). Active: module accent icon and word, 3dp gold mark above the icon. 56 hit each. |
| K3 | **NowPlayingBar** | Floats 8 above the bottom bar, 64 tall, radius 16, the playing module's tint, shadow. Left: 40 image or icon; title (label, 1 line) + god or count line (caption). Right: Play/Pause (48 round accent) and Stop (48, outlined). Tap the rest → opens the player. Shown on every screen with the bottom bar while Shloka or Sankalpam audio plays or is paused; Stop removes it. |
| K4 | **SkyHeader** | Home only. 180 tall (≤ 22% of the frame), collapses to 64 on scroll. Hills + temple silhouette + sun/moon by sky (§2.2). Top row: app name (Cormorant 24, maroon) left; language pill and name pill right (44). |
| K5 | **HeroCard** | One per screen max. Maroon → maroonDeep gradient, radius 20, inner 1dp gold hairline inset 6, shadow. Labels goldLabel caption caps; title ivory display/title; body ivory 90%. Actions: ivory pill button (maroon text) or ivory text button. |
| K6 | **ModuleTile** | 2 per row, 132 tall, surface, 1dp line, radius 20. 64 tint circle with icon 40, script label (title size −2, module deep), English label (caption, inkSoft). Whole tile is the button. |
| K7 | **InfoCard** | Surface card, line border, radius 20, padding 16. Optional small caps label (caption, module deep) and a right-side text action ("All ›"). |
| K8 | **CountdownCard** | InfoCard with a 72 image slot left; festival name (cardTitle), date + tithi (caption); pill "in 3 days" (Puja tint, deep text); buttons: **Prepare** (outlined Puja) and a bell toggle "Remind me to prepare" (K17). |
| K9 | **ShlokaCard** | InfoCard in Shloka tint. Label "TODAY'S SHLOKA"; two lines of sacred text in the chosen script; one line of meaning (caption); Play 56 round Shloka accent at right. Tap Play → plays here and shows the NowPlayingBar; tap elsewhere → Shloka player. |
| K10 | **ContinueCard** | Only when something is mid-way. One line: "Continue · Sundarakāṇḍam · sarga 12" + a thin gold hairline of position. Never shows what was not done. |
| K11 | **SadhanaBar** | Surface, radius 16, tulasi left border 4. "My sādhana" (label) · "Gaṇeśa aṣṭottaram · 12 readings so far · and 2 more" (caption) · "Open ›". Without sankalpams: "Begin a sankalpam ›". |
| K12 | **GodCard** | 2 per row, image slot 4:5, radius 20, name in script (cardTitle) + English (caption) on a surface strip below the image. |
| K13 | **ListRow** | 64 min height, surface, divider line. Leading 40 icon or number; title (label) + secondary (caption); trailing value or ›. |
| K14 | **StageBar** | 52 tall, sticky under TopBar, three equal parts, active in module accent with 2dp gold underline. Used for Puja Pre · During · Post and Sankalpam tabs. |
| K15 | **Segmented** | 48 tall, surface, line border, radius 12; selected segment filled module tint with deep text. Used for script, speed. |
| K16 | **Chip** | 44 visual (56 hit), pill. Unselected: surface + line. Selected: module accent fill, ivory text. |
| K17 | **Toggle row** | ListRow with a switch on the right (52 × 32, module accent when on). Never a checkbox. |
| K18 | **TickRow** | For samāgri: 28 round tick at left (empty ring → filled Puja accent with ✓), item name (label), quantity and "Instead: …" (caption). Not a form checkbox. |
| K19 | **Buttons** | Primary: 56, radius 16, module accent fill, ivory label 17 SemiBold. Outlined: 1.5dp accent border, accent text. Text button: accent text, 56 hit. Destructive: maroon text on outlined, never red. |
| K26 | **Pinned action** | A form's primary button sits in a surface strip pinned just above the bottom bar (or the screen bottom where the bar is hidden), with a top line border. |
| K20 | **Sheet** | Bottom sheet, surface, radius 24 top, grab handle, title (cardTitle), max 85% height. Primary action pinned at the bottom. |
| K21 | **AudioPlayer** | Shared by Shloka (and the base of Sankalpam's player). See L4. |
| K22 | **GoodDayCard** | Muhūrtam result: date (cardTitle) + weekday; nakṣatram and tithi (caption); **why** in 1–2 lines of body; good-time window pill; text button "Why this day ›". Kamala tint left border 4. |
| K23 | **TextSizeControl** | Segmented A · A+ · A++ with a live sample line ("ఓం గం గణపతయే నమః / Place a low stool facing east.") above it. |
| K24 | **ImageSlot** | Any image. Missing image → module tint + module icon 40% opacity, never a grey box. Caption under it in dev builds only: the image ID. |
| K25 | **Feedback line** | Short confirmation under the action for 2 s ("Saved in My japam ›", "We'll remind you on Thu 10 Sep"). No toasts over content. |

---

## 4. Navigation

- **Bottom bar** (D-01): Home · Puja · Calendar · Sankalpam · Shloka.
- **Stories** and **Muhūrtam** open from their Home tiles (and from links: an observance offers its story; a
  calendar day offers "Find a good day"). While in them, the bar shows **Home** active.
- **Bar shown** on every module root and inner screen. **Hidden** in full-screen modes: Puja guided mode,
  Sankalpam player, Shloka player, story beats, onboarding, sheets.
- **TopBar** on every inner screen with ← Back. Module roots have a TopBar with the module name and no Back.
- **Back** (Android button, iPhone edge swipe, on-screen Back): always one step up inside the module. From a
  module root → Home. From Home → leaves the app. It never closes the app from an inner screen (B-03).
- Tapping the active bar item scrolls its root to the top; tapping it again on an inner screen returns to the root.
- Each bar item keeps its own place: going Puja → Calendar → Puja returns to where Puja was.
- Profile opens from the name pill on Home.
- No screen is more than three taps from Home.

---

## 5. Screens

Format: **ID · name** — what it is for, then top-to-bottom layout, then states. PNG and HTML share the ID.

### Home

**H1 · Home** (R-20) — today, what's coming, everything in reach. Scrolls; the bar stays.
1. K4 SkyHeader: app name; language pill; name pill.
2. Greeting (title): "Good evening, Siddharth" in the app language (D-06); no name → "Good evening".
3. Info line (body): "Fri 11 Sep · Śrāvaṇa kṛṣṇa amāvāsya · Hyderabad".
4. K5 HeroCard — **Today's panchāṅgam**: label "TODAY'S PANCHĀṄGAM"; tithi (display); māsam · pakṣa (body);
   three cells in a row divided by gold hairlines: Tithi · Nakṣatram · Good times ("2 today"); ivory text button
   "Full panchāṅgam ›" → C1. A small deepam at top-right flickers (the screen's one loop).
5. K8 CountdownCard — next observance with a puja.
6. K9 ShlokaCard — today's suggestion from the Shloka day map.
7. Section title "Sannidhi" (cardTitle) then **six K6 tiles**, 2 per row, in this order: Puja · Calendar ·
   Sankalpam · Stories · Shloka · Muhūrtam.
8. K10 ContinueCard (only if something is mid-way).
9. K11 SadhanaBar.
Before scrolling (390 × 844 at A): header, greeting, info line, hero card and the top of the countdown card. The
rest is one scroll away. That is the 3-card density rule (R-04).
States: no rāśi or city → info line without city; offline → everything works (Shloka play needs internet: the
card shows "Needs internet to play" instead of Play).

### Onboarding (first run only)

**O1 · Language** — full screen, no bar. Sky header; "Choose your language" in all three scripts; three large
cards (తెలుగు · हिन्दी · English) 88 tall; primary **Continue**.
**O2 · Make it comfortable** — "Text size" K23 with live sample (default A+ for first run so elders see the
larger size first; they can step down); "Your name (optional)"; "Your city" (typed, searchable, India list);
"Your rāśi or nakṣatram (optional)" with "I don't know" and "Find it" → C4. Primary **Start**. Skip for
everything optional.

### Puja (kumkum)

**P1 · Puja home** — TopBar "Puja" (no Back). K5 HeroCard: next festival with a puja ("In 3 days · Vināyaka
Chavithi · Mon 14 Sep", button "Open the puja"). Search field 56 "Search a god or festival". K12 god grid.
**P2 · God page** — TopBar Back · god name. Hero image slot 16:9 radius 20; intro (body, 3 lines, "More ›").
"Pujas" — ListRows: name · kind (festival · vratam · daily) · next date. "Also for Gaṇeśa" — two ListRows:
Stories of Gaṇeśa (→ Stories), Chant Gaṇeśa's names (→ Sankalpam), Listen to Gaṇeśa shlokas (→ Shloka).
**P3 · Puja page · Pre** — TopBar Back · "Puja" · action "Guided". Title (title) + date, tithi, duration
(caption). Prep banner (Puja tint, K17): "Remind me to prepare · a few days before" (D-02). K14 StageBar
Pre · During · Post, sticky. Pre section: Setup card (image slot + 3–5 short steps); **Sāmagri** card with K18
TickRows ("2 of 21 ready" — counts ready items, never missing ones) and the closing line
"Whatever you offer with love is enough." (Cormorant italic); Saṅkalpam details (optional, phone only).
**P4 · Puja page · During** — same header and StageBar. Step cards in order: number in a gold ring; title;
image slot; "What to do" (body); **"Why" line** (R-30, caption in Puja deep, starts "Why:"); mantra block
(sacred text in the chosen script + script segmented K15 + play 48 if audio exists); repeat count pill.
Katha appears as a step only where the puja has one, with "Read the story" → story.
**P5 · Puja page · Post** — Naivedyam cards: dish name in the person's region first, other regional names after
("Undrallu · also Modak, Kozhukattai"); why this offering (body); harati; udvāsana and after-care.
**P6 · Guided mode** (R-31) — full screen, no bar, screen stays on. Top: × Close, step "4 of 16", thin gold
progress hairline. Centre: image slot, title (title), what to do (body A+ at least), Why line, mantra
(sacredLarge). Bottom, pinned: **Previous** (outlined) and **Next** (primary, full remaining width), 64 tall.
Swipe also works.
**P7 · Remind me to prepare (sheet)** (D-02) — title "Remind me to prepare"; "Vināyaka Chavithi · Mon 14 Sep";
chips "A week before · 3 days before · The day before" (multi-select; default 3 days before + the day before);
line "We'll send the sāmagri list and what to get ready."; primary **Turn on**. When on, the banner on P3 reads
"Reminders on · Fri 11 and Sun 13 Sep ›". The phone's permission prompt appears only here, the first time.

### Calendar (chandan)

**C1 · Calendar · Today** — TopBar "Calendar". Week strip (7 days, today filled chandan accent). K5 HeroCard:
date, tithi (display), nakṣatram, māsam · pakṣa · samvatsaram. **Good times** card: rows "Abhijit · 11:48 –
12:36" in large label; each row one line on why it is good (caption). **Today's note** for my rāśi (InfoCard,
chips for other rāśis below). Observance card if today has one (→ C3). Links: "Month ›", "Find my nakṣatram ›",
"Find a good day ›" (→ Muhūrtam).
**C1b · Calendar · Today, phone abroad** (D-04, R-41) — identical, with times in the phone's time zone and IST
beside in caption: "10:18 – 11:06 PM CDT · IST 8:48 – 9:36 AM". A one-line note under the hero card:
"Dates follow the TTD panchāṅgam (India)."
**C2 · Month** (R-42) — māsam title + Gregorian month; 7-column grid, cell 52 tall: date number (label 18),
tithi short name (caption 14), observance dot (Puja accent) and moon phase glyph. Today ringed in chandan accent.
Tap a day → day sheet: tithi, nakṣatram, observances with their actions.
**C3 · Observance** — TopBar Back · observance. Image slot; name (title), date, tithi; "What's special" (body);
"What people traditionally do" (body, regional notes side by side); actions: **Open the puja** (primary
kumkum), "Read the story", "Chant the names", "Remind me to prepare" (K17).
**C4 · Find my nakṣatram** (B-02) — form: date of birth (date picker), time (time picker with "I don't know
the exact time"), place (typed, searchable). Primary **Find**. Result card: nakṣatram + pāda, rāśi; buttons
**Save to my profile** and "Not now". Errors inline in maroon text: "Choose a place from the list". Must never
crash on any input: empty, midnight, unknown time, place not found.

### Sankalpam (tulasi)

Behaviour as `sankalpam-design.md` v7. Look as below.
**S1 · Sankalpam · My japam** — TopBar "Sankalpam". K14 tabs My japam · Groups · Completed. Sankalpam cards
(v7 SankalpamCard on tulasi tint). Outlined **+ Start a japam**.
**S2 · Start a japam · goal and days** — v7 S2 step 3 form in v2 components.
**S3 · Player** — v7 S3 on K21 base: full screen, no bar; lit row in tulasi; count line; controls pinned.
After a finished reading: K25 "Saved in My japam" (R-51).
**S4 · Groups tab** — v7 Groups tab in v2 components; Join card, group cards, **Find open groups** and
**Start a group**. Hidden in release until groups ship (R-08).

### Stories (neela)

**T1 · Stories home** — TopBar Back · "Stories". ContinueCard if a story is mid-way (R-61). "For today" story card
when today's observance links one. God grid (K12).
**T2 · Story beat** — full screen, no bar. Image slot fills the top 60%; the line (title size, neela deep);
"more" paragraph if chosen; bottom: ‹ Previous · beat dots · Next ›, 64 tall; narration play button 56 top-right
**only when narration exists** (B-04).

### Shloka (haldi)

**L1 · Shloka home** (R-70) — TopBar "Shloka". "Suggested for today" (label) with one line of why ("Fridays are
traditionally for Lakṣmī"), then 1–2 ListRow cards with Play. K10 ContinueCard. God grid (K12). "By kind" chips
(Stotram · Aṣṭakam · Sahasranāmam · Suprabhātam · Kavacham · Chālīsā · Pārāyaṇam). NowPlayingBar when playing.
**L2 · God's shlokas** — TopBar Back · god. Image slot hero 16:9. ListRows: name in script + English, kind, length
("12 min", "68 sargas"), Play 48 on the right.
**L3 · Pārāyaṇam chapters** — for long texts. Header card: name, "68 sargas · about 11 hours", **Continue · sarga
12** (primary haldi). ListRows: "Sarga 12 · Hanumān sees Sītā" · minutes; the sarga in progress has a gold left
hairline.
**L4 · Shloka player** (R-72) — full screen, no bar. TopBar: ⌄ (minimise to NowPlayingBar) · title · "Text"
toggle. Text area: verse rows in the chosen script, the current verse lit (haldi tint, gold left hairline,
deep text), following the audio. Below: seek bar with elapsed and total (caption), verse number. Controls, pinned:
row 1 ⏮ previous verse · **Play/Pause 72** · next verse ⏭ · ■ Stop; row 2 Speed K15 1× · 1.25× · 1.5×; row 3
Script K15 · Sleep timer chip (Off · 15 · 30 · 60 min · End of this). Text off → the image slot fills the text
area. Lock screen and notification: title, god, Play/Pause, previous, next.
States: buffering → Play shows a thin spinning ring; no internet → "Needs internet to play. Your place is kept."
with **Try again**; stream fails mid-way → pause and the same line.

### Muhūrtam (kamala)

**M1 · Muhūrtam home** — TopBar Back · "Muhūrtam". Intro (body): "Find a good day for something that matters to
you." Line (caption, kamala deep): "Every day is God's day. These days carry extra alignment with your star."
Milestone tiles 2 per row (K6 style in kamala): First bike or scooter · First car · Gold or jewellery · Laptop
or phone · Pen or books before exams · Puja for an admit card · Starting a course · First day at a new job · A
journey. Your star row: "Your star: Rohiṇī ›" or "Add your nakṣatram for a closer match ›" (→ C4).
**M2 · Good days** — TopBar Back · milestone name. Filter chips "Next 30 days · 60 days". K22 GoodDayCards,
nearest first, at most 5 shown, "Show more" after. Each card: "Wed 23 Sep", "Dhaniṣṭhā · Śukla ekādaśī",
why "Dhaniṣṭhā is a moving star, traditionally good for vehicles. Counted from your Rohiṇī it is your Sampat tārā,
linked with prosperity.", window pill "Good time 9:12 – 10:40 AM". Without a birth star the why has
only the first sentence. Empty: "No day in these weeks fits closely. Try 60 days." — never a list of bad days.
**M3 · Why this day (sheet)** — the day, then three short blocks: The day's star · Your star · The good time.
Each block 2–3 lines of body. Button **Add to calendar** (phone calendar, optional) and "Close".

### Profile and settings

**R1 · Profile** — TopBar Back · "Profile". Name; App language; **Text size** (K23); City; Rāśi · Nakṣatram ·
Gotra (phone only); Festival reminders (list of festivals with reminders on, each a K17 toggle); Sign-in
(only if in a group); About and privacy; **Delete my data** (destructive outlined).
**G4 · Text size (sheet)** — K23 in a sheet, reachable from Profile and from a long-press on the name pill.

---

## 6. States

| State | Look |
|---|---|
| Loading (> 300 ms) | Card skeletons in the module tint, no spinners on whole screens |
| Empty | One line of what this place is for + one primary action. Never a zero |
| Offline | Everything except groups and Shloka audio works. One caption line where needed; no banners |
| Audio buffering | Thin ring on the Play button |
| Audio unavailable | "Needs internet to play. Your place is kept." + Try again |
| Saved | K25 feedback line for 2 s |
| Error in a form | Inline under the field, maroon text, no red, no icon-only errors |
| Crash-prone inputs | Every form tolerates empty, odd and boundary values (C4 especially) |

## 7. Accessibility
- Every screen at A++ plus the phone at 200%: nothing truncates, bars wrap labels to two lines, sheets scroll.
- TalkBack / VoiceOver: every icon button has a label in the app language; players announce "Playing ‹title›",
  never each verse; counts are read as words.
- Contrast ≥ 4.5:1 for text; module pairs in §2.2 pass.
- Reduce motion respected (§2.5). Haptics can be turned off in Profile.

## 8. iPhone differences (same screens otherwise)
- No Back button on the phone: edge swipe goes back; the on-screen ← Back is always present.
- Bottom bar sits above the home indicator; sheets use the iPhone sheet grabber and detents.
- Sign in with Apple beside Google (groups only).
- Dynamic Type maps to the system scale in §2.3; the A · A+ · A++ control works the same.
- Lock-screen player through Now Playing; notification permission asked only in P7.
- System font fallback for scripts is never used; the bundled fonts are.

## 9. New image slots (add to `content/images/manifest.csv`)

| ID | Where | Notes |
|---|---|---|
| home.hero.deepam | H1 hero card | Small deepam, transparent background, animates flame only |
| obs.<id>.card | K8, C3 | Per observance, square |
| god.<id>.card | K12 | Per god, 4:5 |
| god.<id>.hero | P2, L2 | Per god, 16:9 |
| shloka.<textId>.cover | L2, L3, L4, K3 | Per text, square |
| muhurtam.<milestone>.icon | M1 | Line icon in kamala, one per milestone |
| sky.temple | K4 | Temple silhouette for the header |

## 10. Copy (en; te and hi from the native read)

| Key | Text |
|---|---|
| home.greeting.morning / afternoon / evening / night | Good morning · Good afternoon · Good evening · Good night, {name} |
| home.panchangam | Today's panchāṅgam |
| home.fullPanchangam | Full panchāṅgam › |
| home.goodTimes | {n} today |
| home.countdown.in | in {n} days · tomorrow · today |
| home.shloka | Today's shloka |
| home.section | Sannidhi |
| prep.title | Remind me to prepare |
| prep.line | We'll send the sāmagri list and what to get ready. |
| prep.on | Reminders on · {dates} |
| puja.why | Why: {text} |
| cal.ttd | Dates follow the TTD panchāṅgam (India). |
| shloka.suggested | Suggested for today |
| shloka.needsNet | Needs internet to play. Your place is kept. |
| shloka.continue | Continue · {text} · {part} |
| muhurtam.intro | Find a good day for something that matters to you. |
| muhurtam.everyDay | Every day is God's day. These days carry extra alignment with your star. |
| muhurtam.addStar | Add your nakṣatram for a closer match |
| muhurtam.empty | No day in these weeks fits closely. Try 60 days. |
| saved.japam | Saved in My japam |
| textsize.title | Text size |

## 11. Acceptance checks (for every module prompt)
1. Each screen matches its PNG in layout, colour and type at A; where they differ, this file wins.
2. At A++ with the phone at 200%, nothing truncates and no control is hidden.
3. Bottom bar appears and hides exactly as §4; Back never closes the app from an inner screen.
4. Only one hero card per screen; gold appears only as hairlines.
5. Every module uses only its own colour from §2.2.
6. No word from §1 rule 2 appears anywhere (search the strings files).
7. Release build: no "coming soon", no silent audio control, no placeholder page.
8. Same screens on iPhone, with §8 differences only.
