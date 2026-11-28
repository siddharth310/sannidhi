# Sannidhi v3 — revamp spec (changes on top of v2)

14 Nov 2026 · for Cursor · Android first, same screens on iPhone (shared code)

**What this is.** Only what changes from v2. Everything not named here stays exactly as in
`docs/v2/v2-ui-spec.md` (look) and `docs/v2/v2-revamp-changes.md` (behaviour). This is not a makeover: same
palette, type, components, deity art and screens, with the additions and corrections below.

**Files in this package**

| File | What |
|---|---|
| `docs/v3/v3-spec.md` | This file. Where it and a picture differ, this file wins |
| `docs/v3/v3-flow-rules.md` | The rules the user stories are written against (R01–R11) |
| `docs/stories/v3/` | User stories in the house format, one file each, plus `_index.md` |
| `docs/design/v3/screens/<ID>.html` | Each screen as HTML (opens offline) |
| `docs/design/v3/png/<ID>.png` | The same screen as PNG |
| `docs/design/v3/index.html` | All screens on one board |
| `content/images/manifest-v3.csv` | Every new image slot, with its ID, size and brief |

Pictures use example data (Hyderabad, Sat 14 Nov 2026, English UI). Tithis, nakṣatrams and times in them are
illustrative, never content. Sacred text comes only from `content/`.

---

## 0. What changes, in one table

| Area | v2 | v3 |
|---|---|---|
| Navigation | 5-item bottom bar | **No bottom bar.** Home holds everything; every inner screen has ← Back and Home |
| Home | 6 tiles + shloka card + countdown | Hero with **now line + rāhu kālam**, one Coming up card, **5 tiles**, sādhana bar |
| Today's times | Good times only; rāhu kālam never named | **Day ribbon** + rows; **Rāhu kālam and Varjyam named** in calm grey with a plain note |
| Muhūrtam | Own module, own tile | **Calendar → Find a good day**; for me or a family member; nakṣatram + rāśi |
| Birth details | Discarded after finding the star | **Kept on the phone** (never uploaded) for me and family |
| Family days | — | **Profile → My family**: people and their days; days on the Calendar month and in Coming up; reminders |
| Sankalpam | Tabs My japam · Groups · Completed; groups need Google | **Two doors: For me · With others**, one running list; **groups with no login** + recovery code |
| Sharing | — | **Festival wish images** (4 styles, sender's name) and **samāgri list** (image + text + smart link) |
| Feel | One loop per screen | Plus **festival-tinted hero**, small one-shot animations, **kolam line** dividers |
| Calendar | — | Cursor rechecks the whole flow (§9); 2027 computed and marked "to verify" |

---

## 1. Decisions (D3-xx)

| ID | Decision | Replaces |
|---|---|---|
| D3-01 | No bottom bar. Home is the hub and shows every module. Every inner screen: ← **Back** left, **Home** right. Android Back and iPhone edge swipe go one step up | D-01, R-03 |
| D3-02 | Home tiles: **Puja · Calendar · Sankalpam · Shloka · Stories**. Muhūrtam becomes Calendar → Find a good day. Family people live in Profile → My family; their days show in Calendar and Coming up | R-20 tile list |
| D3-03 | **Rāhu kālam and Varjyam are shown and named**, in a calm grey row with one plain line for travel and new starts. No red, no icon, no "bad", "avoid" or "inauspicious". Yamagaṇḍam and durmuhūrtam stay unnamed; they are still used to trim good times | §1 rule 3 "no rāhu kālam"; US-02.1 (Oct) |
| D3-04 | Today's times: a **day ribbon** (sunrise → sunset) with good windows lit and kept-aside windows plain, and a **now line** ("Good time now · till 10:40"). Home shows the now line and rāhu kālam in one line each; Calendar → Today shows everything | — |
| D3-05 | Find a good day: categories **Vehicles · Gold, silver, jewellery · Home & electronics · Starting things**; **for me or someone in My family**; next **30 days**, option **60**; ranked by the day's fit, **tārābalam** from the person's nakṣatram and **chandrabalam** from their rāśi | D-07 (adds home & electronics), §10 of v2 changes |
| D3-06 | Star unknown → a sheet asks **date, time and place of birth** and works out nakṣatram, pāda and rāśi. Birth details and result are **saved on the phone**, never uploaded. No extra delete screen beyond the existing "Delete my data" | R04 of Oct good-times stories |
| D3-07 | **My family**: per person name (optional), relationship, and one or more days. Each day: kind, date and time, place (for birth days), and **remind by date** or **by star / tithi**. Default reminders **3 days before + on the day** | — |
| D3-08 | Family day content: birthday and anniversary bring the **native wish in the app language** (never "Happy birthday"), a **regional dish** and **small acts**; a remembrance day brings a gentle line and simple acts. No śrāddham steps | — |
| D3-09 | Sankalpam opens on **two doors, For me · With others**, with one list of everything running below. Create: god → what to chant → goal and days → reason (optional; private or shown). Groups add name and start date | sankalpam-design v7 §S1–S2, S11 |
| D3-10 | **Groups need no login.** The phone gets a hidden ID (Firebase anonymous auth); the person types only a display name. A **recovery code** brings membership and organiser rights back on a new phone. Join by **6-letter code, WhatsApp link, or Discover**. Fixed days, then Completed | v7 S10 (sign-in sheet removed) |
| D3-11 | Inside a group: **total vs goal** (gold arc), **today's names and counts**, **reasons members chose to show**, **day N of M and since when**. No ranks, no chat | — |
| D3-12 | **Festival wish**: 4 styles (painted deity · kolam · Alto landscape · typographic), **sender's name** only. **Samāgri**: image + plain-text list + **smart link** (app if installed, else the store) | — |
| D3-13 | Jazz on a calm base: **festival-tinted hero** on observance days, **one-shot micro-animations**, **kolam line ornaments** as section dividers | R-05 (extends) |
| D3-14 | Reminders: opt-in festival preparation (D-02) **plus family days**, on by default when a day is added. Still never for japam, puja or sādhana | D-02 (extends) |
| D3-15 | Calendar: Cursor rechecks the flow end to end (§9). Dec 2026 – Mar 2027 from the current TTD book; Apr – Dec 2027 computed, marked `verify: true`, overridden when the next TTD book is shared | — |

**Recovery code format.** The question offered "6 words". It is built as **12 characters in three groups**
(`KRT4-9MXA-2QPL`, no 0/O/1/I) because words would differ by language and are hard to type in Telugu or Hindi.
It is shown once after create or join, with **Send to myself on WhatsApp** and **Copy**, and again in Profile.

---

## 2. Navigation (replaces v2 §4)

- **Home** shows every module; nothing is more than three taps from Home.
- **TopBar (K1 v3)** on every inner screen: ← **Back** (word + arrow, 56 hit) left · title centre (up to two
  lines) · **Home** (house icon + word "Home", 56 hit) right. Module roots have the same bar.
- **Back** (on-screen, Android button, iPhone edge swipe): one step up. From a module root → Home. From Home →
  leaves the app. Never closes the app from an inner screen (B-03). Each module keeps its back stack; Home clears it.
- **Full-screen modes** (guided puja, Sankalpam player, Shloka player, story beats, onboarding): × Close top-left
  returns to where they were opened from.
- **NowPlayingBar (K3)** now floats 12 above the screen bottom (system inset respected) on every screen while
  Shloka or Sankalpam audio plays or is paused. Content gets 88 bottom padding while it shows.
- **Profile** opens from the name pill on Home. **My family** is a row in Profile and a link from Calendar.

---

## 3. Components (new and changed)

| ID | Component | Spec |
|---|---|---|
| K1 | **TopBar v3** | As v2 K1, plus **Home** at the right (house 24 + "Home" label 14, maroon). Optional action moves under the bar as a text button when both are needed |
| K2 | ~~BottomBar~~ | Removed |
| K3 | **NowPlayingBar** | Same look; anchored to screen bottom − 12, full width − 32 |
| K5f | **FestivalHero** | HeroCard variant on observance days: gradient from the observance's `tint` pair in content (default maroon), festival art slot right (`obs.<id>.hero`, transparent PNG), kolam hairline frame instead of plain inset. Still one hero per screen |
| K27 | **DayRibbon** | 56 tall, radius 12, surface + line. Spans sunrise → sunset (night not drawn). Good windows filled in the module accent at 22% with a 2dp gold top hairline; kept-aside windows (rāhu kālam, varjyam) in `quiet` #E9E2D6 with a 1dp `line` hatch; the rest surface. A 2dp ink "now" marker with a small dot; slides once on open (400 ms). Tick labels under it: sunrise, 12, sunset (caption) |
| K28 | **NowLine** | One line, label size, chandan deep: "Good time now · till 10:40" or "Next good time · 11:41" or (after the last) "Good times today are over · tomorrow from 4:46". Never empty |
| K29 | **KeptAsideRow** | ListRow on `quiet` #F2EDE4, no icon tint, ink text: "Rāhu kālam · 9:12 – 10:37" (label) and under it the plain note (caption, inkSoft): "Traditionally kept for settled work. Start journeys before or after." Varjyam note: "Some families begin new things outside this time." Never red, never an icon |
| K30 | **FamilyDayRow** | ListRow with a 40 circle of the relationship initial in kamala tint; "Amma · Puṭṭinaroju" (label) + "In 11 days · Wed 25 Nov · by star (Rohiṇī)" (caption); trailing ›. Remembrance rows use a small diya in inkSoft, never black |
| K31 | **PersonRow** | ListRow: initial circle · name or relationship · days count ("2 days"); trailing › |
| K32 | **Door** | Sankalpam entry. 2 per row, 148 tall, tulasi tint, radius 20; icon 40 (mala for For me, three heads for With others), title (cardTitle, tulasi deep), one line (caption): "Your own japam, your pace" · "Chant together toward one goal" |
| K33 | **GroupArc** | 180 semicircle, 6dp gold stroke on a `line` track; centre total (number 36) and "of 1,00,008" (caption). Past the goal the arc stays full; the line under reads "Goal reached · keep chanting" |
| K34 | **ReaderChip** | Pill 44: initial circle + "Lakshmi garu · 3" ; a shown reason appears under the row in italic caption. Order: last added first. A new count pops the chip once (scale 1 → 1.06 → 1, 240 ms) |
| K35 | **CodeCard** | Surface card, code in Inter SemiBold 34 spaced, "Anyone with this code can join"; buttons **Share on WhatsApp** (primary tulasi) and **Copy** (outlined) |
| K36 | **RecoveryCard** | Quiet card (#F2EDE4), lock icon, "Your recovery code" + code in Inter SemiBold 22 spaced, line "Keep this. On a new phone it brings your groups back." Buttons **Send to myself** · **Copy** |
| K37 | **WishCard** | 4:5 preview, radius 16, shadow; under it style chips (Deity · Kolam · Landscape · Words) |
| K38 | **KolamRule** | Section divider: a 1.5dp hand-drawn loop line in gold at 70%, 24 tall, centred dots. Replaces plain section gaps on Home, Calendar and Puja (max 3 per screen) |
| K39 | **ShareSheet** | Sheet with the preview, a text preview box (what goes in the message), and **Share on WhatsApp** (primary) · **More apps** (outlined) |
| K22 | **GoodDayCard** (changed) | Adds a "For Amma" chip when the search is for a family member; why now has up to three short lines: day fit · tārābalam · chandrabalam |

**Motion (extends R-05).** Still at most one *loop* per screen. Allowed one-shots (200–400 ms, once per open):
ribbon now-marker slide, reader-chip pop, count tick in the player, wish style cross-fade, festival hero art
fading in. All off with reduce-motion.

**Colour.** One new neutral, `quiet` #F2EDE4 (fill) / #E9E2D6 (ribbon), used only for kept-aside rows and the
recovery card. Muhūrtam keeps **kamala** inside Calendar screens (Find a good day only). My family uses kamala too.

---

## 4. Screens

Format: **ID · name** — purpose, then layout top to bottom, then states. New screens are marked **new**;
everything else replaces the v2 screen with the same ID.

### Home

**H1 · Home** — today, what's coming, everything in reach.
1. K4 SkyHeader (180, collapses to 64): app name · language pill · name pill.
2. Greeting (title) in the app language: "శుభోదయం, Siddharth" / "Good morning, Siddharth".
3. Info line (body): "Sat 14 Nov · Kārtika śukla pañcamī · Hyderabad".
4. K5 HeroCard **Today**: label "TODAY"; tithi (display); māsam · pakṣa (body); gold hairline; **NowLine**
   in goldLabel ("Good time now · till 10:40"); one quiet line in ivory 75%: "Rāhu kālam 9:12 – 10:37";
   ivory text button "Full day ›" → C1. Deepam loop top-right.
5. **Coming up** (K7, one card, up to 3 rows): next observance with a puja ("In 2 days · Kārtika somavāram ·
   Mon 16 Nov", **Prepare**), then family days in the next 14 days (K30). Never empty: monthly observances fill
   quiet weeks.
6. K38 KolamRule.
7. **Five tiles**: Puja · Calendar (row 1, K6), Sankalpam · Shloka (row 2, K6), **Stories** (row 3, wide tile
   100 tall: icon left, labels right, "For children 4–12").
8. K11 SadhanaBar.
Removed from Home: ShlokaCard (lives in Shloka), CountdownCard (merged into Coming up).
States: no city → no times in the hero, line "Add your city to see today's times ›"; offline → all works.

**H1F · Home on an observance day** — as H1, with the hero as **K5f FestivalHero** ("Kārtika Pūrṇimā" art,
tint from content), primary pill **Open the puja**, and a second ivory text button **Send wishes ›** → W1.

### Calendar (chandan)

**C1 · Calendar · Today** (replaces v2 C1)
1. TopBar "Calendar".
2. Week strip (7 days, today filled chandan accent; days with family days carry a kamala dot).
3. K5 HeroCard: date, tithi (display), nakṣatram, māsam · pakṣa · samvatsaram.
4. **Today's times** card: NowLine; K27 DayRibbon; legend line "Lit · good times · Grey · kept aside".
   **Good times** rows (Abhijit, Amṛta kālam, Brahma muhūrtam, Sandhyā), each with a plain why (caption).
   K38. **K29 rows**: Rāhu kālam, Varjyam (when it falls between sunrise and next sunrise).
5. **Family** row(s) for today or the next 14 days (K30) → F3.
6. Today's note for my rāśi (as v2).
7. Observance card if any (→ C3).
8. Two large link rows (ListRow, 64): **Find a good day** (kamala icon, "For a vehicle, gold, a new start") → C5
   · **Month** → C2. Small link: "My family ›".
C1b (abroad) unchanged from v2, with kept-aside rows also in the phone's time + IST.

**C2 · Month** (changed) — as v2 C2, plus: kamala dot for family days; a small gold star in the corner of the
person's **good-for-you days** (when a star is saved; legend under the grid "★ good for you"). Day sheet lists
the family day with its row and "Find a good day around this date ›". Never marks a day as not good.

**C4 · Find my star** (sheet, changed) — opens from Find a good day, onboarding, Profile, Add a person.
Title "Find your star" (or "Find Amma's star"). Fields: **Date of birth** (picker with year), **Time of birth**
(picker; toggle "I don't know the exact time" → uses 12:00 and says so in the result), **Place of birth**
(searchable list). Primary **Find** pinned. Result card: nakṣatram + pāda, rāśi; close-to-change note as before.
Buttons **Save** and "Not now". Saving keeps date, time, place and result on the phone. Never crashes on empty,
midnight, unknown time or place not found (B-02).

**C5 · Find a good day** (new, replaces M1) — TopBar "Find a good day".
1. Intro (body): "Every day is God's day. These days carry extra alignment with your star."
2. **For whom** chips: Me · Amma · Nanna · Chinnu · + Add (→ F2). Each chip shows its star in caption when known
   ("Me · Rohiṇī"). A person without a star shows "Add star" → C4.
3. **What** — four K6 tiles in kamala: Vehicles (bicycle, bike, scooter, car, tractor) · Gold, silver, jewellery ·
   Home & electronics · Starting things (course, job, business, exams, journey). Choosing a tile opens a chip row
   of its items (optional; the tile alone is enough).
4. **When** segmented: Next 30 days · 60 days.
5. Primary **Show good days** pinned.

**C6 · Good days** (new, replaces M2) — TopBar: item name. Line "For Amma · Rohiṇī · Vṛṣabha rāśi · next 30 days".
K22 cards, nearest first, at most 5, "Show more". Card: "Tue 17 Nov" · "Dhaniṣṭhā · Kārtika śukla aṣṭamī" ·
why (three short lines max) · window pill "Good time 7:12 – 8:40 AM". Without a star: day-fit line only, plus a
quiet "Add a star for a closer match ›". Empty: "No day in these weeks fits closely. Try 60 days."

**C7 · Why this day** (sheet, replaces M3) — The day's star · The person's star (tārā by name, plain meaning) ·
The moon's sign (chandrabalam in one line) · The good time. **Add to my phone calendar** (optional) · Close.

### My family (kamala)

**F1 · My family** (new) — TopBar "My family". Line (caption): "Saved on this phone only." K31 rows (Me first,
then people). Outlined **+ Add someone**. Empty: "Add the days that matter: birthdays, anniversaries, and
remembrance days." + primary **Add someone**. Reached from Profile and from Calendar.

**F2 · Add someone** (new) — TopBar "Add someone".
1. **Relationship** chips (required): Amma · Nanna · Wife · Husband · Son · Daughter · Brother · Sister ·
   Grandmother · Grandfather · Friend · Other (field).
2. **Name** (optional), helper "Leave empty if you prefer just 'Amma'".
3. **Days** — at least one. Each day block: **Kind** chips Birthday · Wedding anniversary · Remembrance day ·
   Other (named); **Date** (picker with year); **Time** (optional, needed for "by star"); **Place** (birthdays,
   optional, needed for star); **Remind by** segmented **Date · Star · Tithi** (Star default for birthdays when
   time and place are given; Tithi default for remembrance days; Date otherwise); **Remind me** chips
   A week before · 3 days before · The day before · On the day (default 3 days before + On the day).
   "+ Add another day".
4. Result line under a birthday with time and place: "Star: Rohiṇī · pāda 2 · Vṛṣabha rāśi" (worked out live).
5. Primary **Save** pinned. K25 "Saved · we'll remind you on Sun 22 Nov".
The phone's notification permission is asked here the first time a reminder is on.

**F3 · Family day** (new) — opened from the reminder, Coming up, Calendar. TopBar "Amma's puṭṭinaroju".
1. Wish line (title, Noto Serif Telugu): "పుట్టినరోజు శుభాకాంక్షలు, అమ్మా" with the meaning in caption for
   English UI ("Puṭṭinaroju śubhākāṅkṣalu — blessings on your birthday").
2. Date line: "Wed 25 Nov · her star Rohiṇī falls today".
3. **Make something from home** (InfoCard): 2–3 regional dishes for the saved state with one line why
   ("Pulihora — the tamarind rice of every Telugu celebration", "Pāyasam — sweetness for the new year of life"); line
   "Or make what she always made for you."
4. **Small acts** (InfoCard, TickRow-free bullets): Light a deepam in the morning · Take her blessing or call
   her · Visit the temple together · Give something to someone in need.
5. Text buttons: "Edit Amma's days" · "Turn off this reminder".

**F4 · Remembrance day** (new) — TopBar "Remembering Nanna". Calm, no greeting, no image. Line "Āśvayuja
bahuḷa daśamī · Thu 26 Nov". **Simple acts** card: Light a deepam · Make the dish he liked · Annadānam, even
for one person · Call your purohit if your family does taddinam. Line "However you remember him is enough."
(Cormorant italic). No śrāddham steps.

### Sankalpam (tulasi)

**S1 · Sankalpam** (replaces v2 S1 and v7 tabs) — TopBar "Sankalpam".
1. Two K32 doors: **For me** · **With others**.
2. **Running now** — one list of SankalpamCards (solo and group together, most recently chanted first). Group
   cards add "38 people · day 9 of 21".
3. Text buttons row: "Have a code? Join ›" · "Completed ›".
Empty list: line "What you start will be kept here." (no zeros).

**S2 · For me** (new, replaces v7 S2 steps) — one scrolling form, TopBar "For me":
God (god grid in a 2-row horizontal strip + search) → **What to chant** (rows for the chosen god: mantram,
aṣṭottaram, sahasranāmam, stotram) → **Goal** chips → **Days** chips → **Starts** chips → **Reason (optional)**
with segmented **Keep private · Show** hidden for solo (always private, helper "Only you see this, on this
phone"). Primary **Start** → player.

**S3 · With others** (new) — two big choices: **Start a group** (→ S4) · **Join a group** (→ S6). Under them
"Find open groups ›" (→ v7 S8 Discover, unchanged).

**S4 · Start a group** (replaces v7 S11) — same form as S2 plus **Group name** (required), **Start date**,
**Who can join** (Open · Code only), City (for Open). **No sign-in sheet.** Display name field "Your name in
this group" (prefilled from Profile). Primary **Create group** → S5.

**S5 · Group ready** (replaces v7 S12) — mala mark, "Your group is ready", name · 41 days from Mon 16 Nov.
K35 CodeCard (**Share on WhatsApp** message: "Join our sankalpam '{name}' on Sannidhi. Code: {code} · {link}").
K36 RecoveryCard. Outlined **Open the group**.

**S6 · Join a group** (new, merges v7 join card + preview) — code field (6 letters, big, auto-caps) · **Join**;
"Opened from a link" skips the field. Preview card as v7 S9 with the privacy line. Join sheet: name · reason
(optional) · **Keep private · Show to the group**. After joining, the RecoveryCard once (first group only).

**S7 · Group** (new; group page before the player) — TopBar group name.
1. Purpose (body) · "Run by Lakshmi garu · Hyderabad".
2. K33 GroupArc: total · of goal. Under it "Day 9 of 41 · since Mon 16 Nov · 38 people".
3. **You** row: "You · 24 so far" · primary **Chant now** (→ player).
4. **Today** — K34 ReaderChips, last added first, shown reasons in italic under the name.
5. Text buttons: "Invite ›" (CodeCard sheet) · "About this group ›" (v7 S5 sheet, minus sign-in).
Completed groups open the v7 S7 view.

### Share

**W1 · Send festival wishes** (new) — TopBar "Send wishes". K37 preview of the chosen style; style chips
**Deity · Kolam · Landscape · Words**; field **From** (prefilled from Profile, optional: "— Siddharth &
family"); language segmented (app language · English · Sanskrit line). Primary **Share on WhatsApp**,
outlined **More apps**. The image carries the festival name, the wish line in script, the sender line and a small
"Sannidhi" mark bottom-right. Message text: "{wish line} — {from}". No link in festival wishes.

**W2 · Share the samāgri list** (new) — sheet from the Sāmagri card ("Share list" text button). Preview:
image (4:5): puja name, date, the list in two columns with alternatives in caption, "Whatever you offer with love
is enough.", Sannidhi mark. Text box preview (what is sent):

```
Kārtika Somavāram puja · Mon 16 Nov
Sāmagri:
• Bilva leaves – 21 (or tulasi)
• Milk – ½ litre
• …
Full puja steps: https://<domain>/p/kartika-somavaram?l=te
```

Primary **Share on WhatsApp** (image + text together), outlined **More apps**. Smart link: App Links /
Universal Links open the puja page in the app; without the app, the link redirects to the Play Store or App
Store by device. The list is complete in the message, so nobody has to install anything to use it.

### Profile (changed)

**R1 · Profile** — adds **My birth details** (date, time, place → star, rāśi; Edit; "Saved on this phone"),
**My family ›** (F1), **Recovery code** (shown when in any group: code + Send to myself), and **Family
reminders** toggle (all on/off). Sign-in row removed (no login needed).

---

## 5. Rules for working things out

### 5.1 Today's times
- Good times as in the Oct good-times stories (Brahma muhūrtam, Abhijit, Amṛta kālam, Sandhyā), trimmed by
  overlaps with rāhu kālam, yamagaṇḍam, durmuhūrtam and varjyam. Abhijit not shown on Wednesdays.
- **Rāhu kālam**: daylight (sunrise → sunset) in eight parts; part by weekday Mon 2 · Tue 7 · Wed 5 · Thu 6 ·
  Fri 4 · Sat 3 · Sun 8.
- **Varjyam**: 4 ghaṭis (1/15 of the nakṣatram's length) starting at the nakṣatram's varjyam offset from
  `content/calendar/varjyam-offsets.csv` (27 rows). Shown only when it falls between sunrise and next sunrise.
- Every time is checked against the TTD panchāṅgam at each Ugadi (NFR as before).

### 5.2 Find a good day
1. Days from tomorrow to +30 (or +60).
2. Day fit: the day's nakṣatram is in the category's list; weekday in the category's preferred days (soft:
   adds to rank, never removes). Lists in `content/muhurtam/categories.csv` (four categories, each with items).
3. Riktā tithis (chavithi, navami, caturdaśī) and amāvāsya quietly left out.
4. **Tārābalam**: count from the person's nakṣatram to the day's; tārā 2 Sampat, 4 Kṣema, 6 Sādhana, 8 Mitra,
   9 Parama-mitra pass; the tārā name and its plain meaning go into the why.
5. **Chandrabalam**: moon's rāśi that day counted from the person's rāśi: 1, 3, 6, 7, 10, 11 pass.
6. A day is listed only when steps 2–5 pass (weekday is soft). Order: preferred weekday first within each week, then nearest first. Attach the day's first good-time window (§5.1).
7. Without a star: steps 1–3 and 6 only.
Mapping is a draft (R-83 stands): reviewed by Siddharth and a purohit before release.

### 5.3 Family days
- **By date**: the same calendar date each year (29 Feb → 28 Feb in other years).
- **By star**: in the lunar māsam of the birth (nija māsam in an adhika year), the day whose sunrise nakṣatram
  is the birth nakṣatram; if it occurs twice, the first; if it is not at any sunrise, the day it begins.
  [Draft — confirm with purohit]
- **By tithi**: in that māsam and pakṣa, the day whose sunrise tithi matches; for remembrance days the day
  whose **aparāhṇa** (afternoon) tithi matches, as families do for taddinam. [Draft — confirm with purohit]
- Star and tithi of a day are worked out from the saved date, time and place with the same engine as C4.
- Reminders at 7:00 local time on the chosen days; the reminder text never names the dish or act, only
  "Amma's puṭṭinaroju is on Wed 25 Nov. Open for ideas to make it special."; remembrance: "Remembering Nanna
  on Thu 26 Nov."

### 5.4 Groups without login
- First group action calls Firebase **anonymous sign-in**; the uid is the member identity. Display name only.
- On first create or join, a Cloud Function issues a **recovery code** (12 chars, stored hashed) mapped to the
  uid. On a new phone, Profile → "I have a recovery code" sends it; the function returns a **custom token** for
  the same uid; the app signs in with it. Wrong code: "This code doesn't match. Check and try again."
- Firestore rules: a member writes only their own member doc and their own day-reader doc; organiser rights
  come from `organiser.uid`. App Check on (Play Integrity / App Attest) to stop scripted joins.
- Report and remove stay as v7. 200-member cap stays.

### 5.5 Share images
- Rendered on the phone from templates (`content/share/<style>.json` + art slots); 1080 × 1350 PNG.
- Text in the image comes from content (festival name, wish line per language). The sender name is the only free
  text: max 40 characters, no links or numbers.

---

## 6. Data (additions)

**Phone (Room / shared store)**
- `Profile` + `birthDate`, `birthTime?`, `birthTimeKnown`, `birthPlaceId`, `nakshatra`, `pada`, `rashi`.
- `Person` — id, relationship, name?, createdAt.
- `FamilyDay` — id, personId, kind (`birthday | wedding | remembrance | other`), label?, date, time?, placeId?,
  remindBy (`date | star | tithi`), nakshatra?, tithi?, masam?, paksha?, reminders (`week | three | day | onDay`[]),
  on (bool).
- `Sankalpam` unchanged (v7); groups keep `groupId`.

**Firebase**
- v7 group schema, with `organiser.uid` and member docs keyed by **anonymous uid**.
- `recovery/{hash}` → uid, createdAt (Cloud Function only).

**Content**
- `content/muhurtam/categories.csv` — category, item, nakshatras, weekdays, special_days.
- `content/calendar/varjyam-offsets.csv`.
- `content/family/dishes.csv` — state, occasion (birthday | wedding | remembrance), dish (native name first),
  other_names, why_en, why_te, why_hi.
- `content/family/wishes.csv` — occasion, language, wish, meaning_en.
- `content/share/festival-wishes.csv` — observanceId, language, line.
- `content/observances/*.json` + `tint: [top, bottom]`, `heroArt` slot ID.

---

## 7. Copy (en; te and hi from the native read)

| Key | Text |
|---|---|
| nav.home | Home |
| home.now | Good time now · till {time} |
| home.next | Next good time · {time} |
| home.over | Good times today are over · tomorrow from {time} |
| home.rahu | Rāhu kālam {start} – {end} |
| home.fullDay | Full day › |
| home.comingUp | Coming up |
| home.sendWishes | Send wishes › |
| cal.ribbonLegend | Lit · good times · Grey · kept aside |
| cal.rahuNote | Traditionally kept for settled work. Start journeys before or after. |
| cal.varjyamNote | Some families begin new things outside this time. |
| gd.title | Find a good day |
| gd.intro | Every day is God's day. These days carry extra alignment with your star. |
| gd.forWhom | For whom |
| gd.addStar | Add a star for a closer match › |
| gd.empty | No day in these weeks fits closely. Try 60 days. |
| star.title | Find your star · Find {name}'s star |
| star.unknownTime | I don't know the exact time |
| star.saved | Saved on this phone |
| fam.title | My family |
| fam.empty | Add the days that matter: birthdays, anniversaries, and remembrance days. |
| fam.namehelp | Leave empty if you prefer just '{relationship}' |
| fam.saved | Saved · we'll remind you on {date} |
| fam.make | Make something from home |
| fam.made | Or make what {pronoun} always made for you. |
| fam.acts | Small acts |
| fam.remember.close | However you remember {pronoun} is enough. |
| fam.notif.birthday | {who}'s puṭṭinaroju is on {date}. Open for ideas to make it special. |
| fam.notif.remembrance | Remembering {who} on {date}. |
| sk.forMe / sk.withOthers | For me · With others |
| sk.running | Running now |
| sk.empty | What you start will be kept here. |
| grp.recovery | Keep this. On a new phone it brings your groups back. |
| grp.recoveryBad | This code doesn't match. Check and try again. |
| grp.invite | Join our sankalpam '{name}' on Sannidhi. Code: {code} · {link} |
| share.wa | Share on WhatsApp |
| share.more | More apps |
| share.from | From |
| share.listLine | Whatever you offer with love is enough. |

**Wishes (content, not code)** — te: పుట్టినరోజు శుభాకాంక్షలు · వివాహ వార్షికోత్సవ శుభాకాంక్షలు; hi: जन्मदिन
की शुभकामनाएँ · विवाह वर्षगाँठ की शुभकामनाएँ; en UI shows the Telugu or Sanskrit line by the saved state with its
meaning beside it. Never "Happy birthday" or "Happy anniversary".

**Never words** (v2 §1 rule 2) stand, plus: dosha, bad time, danger, warning, unlucky.

---

## 8. Image slots

All new slots are in `content/images/manifest-v3.csv` with size, format and a brief. Highlights: festival hero art
per observance (`obs.<id>.hero`), wish templates per style (`share.wish.<style>.bg`), category icons for Find a
good day (`gd.<category>.icon`), door icons for Sankalpam, a remembrance diya, and the Sannidhi share mark.
Missing image → K24 fallback (module tint + icon), never a grey box.

---

## 9. Calendar recheck (brief for Cursor)

B-01 (calendar blank for some testers) and B-02 (finder crash) are not closed. Before any v3 calendar screen:
1. Trace the flow end to end: content load → date engine → Today → Month → day sheet → Observance → Puja, on all
   three test phones, in te / hi / en, at A++ and 200% font, with a city and without, in India and with the
   phone set to Toronto.
2. Check for: content pack missing or partly loaded; time zone and DST; first launch with no city; dates at
   month and māsam edges (adhika māsam, kṣaya tithi); 1 Jan and Ugadi rollover; null nakṣatram.
3. C4 must survive: empty fields, 00:00, unknown time, place not in list, a date before 1900, a future date.
4. Load Dec 2026 – Mar 2027 from the current TTD file; compute Apr – Dec 2027 and mark each day `verify: true`.
   When Siddharth shares the next TTD book, overrides replace computed days; `verify` days show no difference
   to the user.
5. Write the findings to `docs/v3/calendar-recheck.md` (what failed, why, the fix) before changing UI.

---

## 10. Acceptance checks (every module prompt)

1. Each screen matches its PNG in layout, colour and type at A; where they differ, this file wins.
2. No bottom bar anywhere; Back and Home on every inner screen; Back never closes the app from an inner screen.
3. Rāhu kālam and Varjyam appear only as K29 rows (and one line in the Home hero); no red, no warning icons,
   no never-words (search the strings files).
4. One hero per screen; gold only as hairlines (the GroupArc stroke and KolamRule count as hairlines).
5. Birth details and family days never leave the phone (check network logs during F2 and C4).
6. Groups work with no account; a recovery code restores them on a second phone.
7. Shared samāgri text is complete without opening the link.
8. Release build hides anything unfinished (R-08).

## 11. Open (to confirm, not blocking the build)

| # | Question |
|---|---|
| 1 | By-star and by-tithi rules for family days (§5.3) — purohit review |
| 2 | Muhūrtam category lists and chandrabalam set (§5.2) — purohit review |
| 3 | Varjyam offsets table source — TTD book or a standard table |
| 4 | Recovery code as 12 characters instead of 6 words |
| 5 | Domain for smart links (`<domain>`) and hosting of the redirect |
| 6 | Festival hero tints per observance — Siddharth to approve the palette per festival |
