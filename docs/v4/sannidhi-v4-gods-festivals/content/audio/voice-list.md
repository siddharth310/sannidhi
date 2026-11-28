# Voices — guided japam, puja texts and stories (v4, 15 Nov 2026)

Extends `stories-narration-guide.md` (the Sarvam online kit). Same way of working: you make every file on
Sarvam's website from `chant-checklist.csv`, Cursor prepares them (format, loudness, timings) and never makes audio.

## What changed

- **Guided chanting ships with Sarvam voices** (decision of 14 Nov). This replaces the October rule that sacred
  audio in the release must be a human recording. A human recording, when you have one, still replaces a Sarvam
  file by saving it with the same name.
- **Sanskrit is sent in Telugu script, language te-IN** (Sarvam has no Sanskrit). Telugu keeps the vowel at the end
  of words (namaḥ, not "nam"). Do one A/B on the first block of the Gaṇeśa aṣṭottaram: te-IN from Telugu script vs
  hi-IN from Devanagari. Keep the winner for every Sanskrit text.
- **Voice only in the file; music is added by the app.** The player mixes one shared drone under the voice. That way
  1.25× and 1.5× speed change the voice and not the music, and one music file serves every chant.
- **Vedic texts get no audio** (Rudram, Puruṣa sūktam, Śrī sūktam, Mantrapuṣpam): text only in v1.

## The four voices

| Voice | Used for | Character | Sarvam settings |
|---|---|---|---|
| `chant_male` | Mūla mantras, nāmāvaḷis, stotrams of male deities; puja texts | An elder purohit: deep, unhurried, crisp syllables, a clear pause after each nāmam. Not dramatic. In the spirit of a Garikapati or Chaganti discourse: steady and assured — never an imitation of a real person | bulbul:v3 · te-IN · pace **0.80** · temperature **0.30** · 44100 · WAV |
| `chant_female` | Lakṣmī, Pārvatī, Durgā sets; Lalitā sahasranāmam | A calm elder woman leading a group pārāyaṇam: warm, even, unhurried | bulbul:v3 · te-IN · pace **0.82** · temperature **0.30** · 44100 · WAV |
| `narrator` | Stories (Read to me, Watch) | Warm grandparent at bedtime (unchanged) | as in `stories-narration-guide.md` |
| `chant_hindi` | Hanumān Cālīsā (Awadhi) | The `chant_male` speaker in Hindi | bulbul:v3 · hi-IN · pace 0.85 · temperature 0.30 |

**Choosing the speakers.** Paste the first block of `ganesha.ashtottara` (names 1–18) and try the male speakers
on Sarvam's list (start with anand and gokul from the October shortlist, then the newer male voices), and the
female speakers (kavitha, roopa, shruti) with `lakshmi.mula`. Pick the steadiest, lowest voice; keep one speaker
per voice for every file.

**Depth.** Bulbul v3 has no pitch control. If the chosen speaker is still a little light, Cursor lowers the voice by
1–2 semitones during preparation (`audio_prep: pitch -1.5`) — set it once in `content/audio/settings.yaml`, never
per file.

## Music under the chant

| File | What | Level |
|---|---|---|
| `content/music/mus.chant.drone.m4a` | Tanpura drone (Sa–Pa), 60 s seamless loop, + a very soft ghaṇṭa at the start | 18 dB under the voice; fades in 2 s, out 3 s |

Generated once (same AI music library as Stories) with a licence file. No melody, no percussion. Off with the player's
Music switch; remembered.

## How texts are cut into files

| Kind | Files | Timing |
|---|---|---|
| Mantra | one repetition: `<id>.wav`. The player repeats it with a 1.2 s gap and counts each one | none needed |
| Nāmāvaḷi (108) | 6 parts of 18 names: `<id>.p1.wav` … `.p6.wav` | `.json` per part: start/end of each name, so the name lights up |
| Sahasranāmam | parts of under 2,000 characters, cut at śloka ends: `<id>.p01.wav` … | `.json` per part, per śloka |
| Stotram | one file if under 2,000 characters, else parts at śloka ends | `.json` per śloka |

The `.json` timings are made by Cursor's prep step (forced alignment against the text), never by hand.

## File list

`chant-checklist.csv` lists every file: set id, part, what to paste, voice, settings, file name, done. It covers
every set whose text is `ready` or `imported` now (13 mūla mantras, Gaṇeśa aṣṭottaram, the twelve Sūrya names,
Sarva-maṅgala); the rest are added to the checklist automatically when their text is imported.

## Listening rules (unchanged)

Paste exactly. Save with the exact name. Listen to every file before ticking it. Remake if a syllable is cut, a pause
between names is missing, the voice rushes, or it sounds dramatic.
