# V2-07 — Shloka (haldi): listen only

READ FIRST: v2-ui-spec §5 Shloka (L1–L4), K3, K9, K21 · `png/L1.png`–`L4.png` · changes §9 (R-70–R-78),
D-08, D-09 · master rules on sacred text and audio

A new module to simply listen. **No counts, no goals, no groups, nothing logged.** Separate from Sankalpam.

## Content (Siddharth supplies the texts and audio; you build the format and checks)
```
content/shloka/texts/<textId>.md      frontmatter: id, god, kind (stotram|ashtakam|sahasranamam|kavacham|
                                      suprabhatam|chalisa|parayanam), title_te/hi/en/iast, status, reviewed_by;
                                      body: verses in the source script; for parayanam, parts (chapter/sarga)
                                      each with id, number, title_te/hi/en and its verses
content/shloka/audio.csv              text_id, part_id (blank if none), path, duration_ms, verses_ms (start of
                                      each verse, ms, pipe-separated), source (human|ai), licence, reviewed_by
content/shloka/day-map.csv            rule (weekday|tithi|observance), value, text_id, region (all|te|hi|…),
                                      why_te, why_hi, why_en
```
- `build_content.py`: parse, render the three script views (same pipeline as nāmalu), validate: every verse has
  a timing, `verses_ms` increasing and within `duration_ms`, every day-map text exists. `--check` reports them.
- Never type or generate a verse. With no texts supplied yet, build with **one test fixture** marked `draft`
  (`content/shloka/texts/_fixture.md`, lorem text, silent 30 s audio) that release builds exclude.

## Audio delivery (D-08: online for now)
- Files are hosted on Firebase Hosting under `/shloka/` (static, read-only, no Firebase SDK in the app for this).
  Base URL in build config (`SHLOKA_AUDIO_BASE_URL`). AAC `.m4a`, mono, 64–96 kbps.
- Streamed through `AudioController`; the platform player's normal cache is fine; no download feature yet (R-77).
- No internet / stream fails: pause, keep the place, show "Needs internet to play. Your place is kept." with
  Try again. Never a silent button.
- Write `docs/v2/SHLOKA-HOSTING.md` for Siddharth: create the Hosting site, upload folder layout, budget alert,
  how to add a file and its `audio.csv` row.

## Screens
- **L1 Shloka home** (R-70): Suggested for today (from day-map: today's observance first, then tithi, then
  weekday; region filter by app language; max 2; why line), Continue card (R-73), god grid, kind chips.
- **L2 God's shlokas:** hero image slot, list with kind and length, Play on each row.
- **L3 Pārāyaṇam parts:** header with Continue · <part>, part list, part in progress marked with gold hairline.
- **L4 Player** (R-72): full screen, no bar. Verse rows in the chosen script, current verse lit (from
  `verses_ms`) and followed; seek bar; previous/next verse; Play/Pause 72; Stop; speed 1× · 1.25× · 1.5×;
  script; Text on/off; sleep timer Off · 15 · 30 · 60 min · End of this. ⌄ minimises to K3.
- **K3 NowPlayingBar** on every screen with the bar while Shloka audio plays or is paused; Stop removes it.
- Lock screen and notification: title, god, play/pause, previous, next (Media3 session).
- Position memory: last part and position per text, kept on the phone (R-73). Not a log: no dates, no counts.
- Home's K9 shloka card (V2-09) uses the same "suggested for today" logic; expose it as a use case.
- Bottom bar: the Shloka tab now shows in release builds **only if at least one reviewed text with reviewed audio
  exists**; otherwise it stays hidden (R-08).

## Acceptance checks
1. L1–L4 and K3 match their PNGs.
2. Lit verse follows audio at 1×, 1.25×, 1.5×; seek and verse jumps keep it right.
3. Audio continues with the screen locked; lock-screen controls work; phone call pauses and does not auto-resume.
4. Airplane mode: clear message, place kept, Try again works when back online.
5. Starting Shloka audio stops Sankalpam audio and the reverse.
6. Nothing about Shloka is written to practice entries or sankalpams.
7. Release build excludes the fixture and any unreviewed text or audio; `ai` audio excluded while
   `ALLOW_AI_AUDIO_IN_RELEASE` is false.
8. `build_content.py --check` validates shloka content.

## Needs from Siddharth
Firebase Hosting site; the first texts (suggest: two Lakṣmī stotrams, Hanumān Chālīsā, one Gaṇeśa stotram) and
their audio with timings; a decision on AI audio (Q-01) before release.
