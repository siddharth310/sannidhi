# Sarvam online kit — make all Sannidhi audio on Sarvam's website

You don't need code, Colab, a terminal or an API key in the repo. You don't upload files or a prompt to Sarvam
either: you paste one block of text at a time, generate, and download that one recording. There are 103 files in
all; `checklist.csv` lists every one, with a "done" column to tick.

## Step by step

1. Open Sarvam's Text to Speech playground at https://indus.sarvam.ai/api-playground/text-to-speech and sign in.
2. Set the voice given at the top of the file you're working from: model, language, speaker, pace, and
   temperature if the page shows it.
3. Paste one block: exactly the text between the ``` marks, with nothing added or changed.
4. Generate and listen. Remake it if a word is cut off, the voice rushes, or a pause is missing.
5. Download it and rename it to the exact name in `checklist.csv`. The app finds files only by these names.
6. Put every file in one folder, `audio-from-sarvam/`, and tick it in the checklist.
7. When all are done, copy the folder into the repo as `_incoming/audio-from-sarvam/` and tell Cursor: "The Sarvam
   audio is in; run the audio step from `docs/v1/AUDIO.md`."

Start with Part 1 of the aṣṭottaram only, and play it. If each name has a clear pause after it, carry on. If not,
try pace 0.7 or another speaker on Part 1 before doing the rest. If the playground has no download button or no
pace setting, stop and say what it does show.

## Choosing the voices (10 minutes, once)

1. **Pick the voices.** Use the first block of each file and try 2–3 speakers (shortlist: kavitha, roopa, shruti,
   ritu, priya, suhani, anand, gokul).
   - **Chants:** steady, clear and unhurried, like a priest reading in a temple; no emotion.
   - **Stories:** warm and calm, like a grandparent at bedtime.
   - Keep one speaker per language once chosen.
2. **Set these on every file**, if the page offers them:
   - Model: **bulbul:v3**
   - Sample rate: **44100**
   - Format: **WAV**
   - Language, speaker, pace and temperature: as given at the top of each file.
   Bulbul has no style prompt and no pitch control. The tone comes from the speaker you choose, the pace and the
   temperature (low = steadier).

## The files

| File | What | Count |
|---|---|---|
| `1-ashtottaram.md` | The 108 names, 6 parts of 18, Devanagari, hi-IN | 6 |
| `2-mula-mantra.md` | One repetition of the mūla mantra | 1 |
| `3-stories.md` | 3 stories × te, hi, en: title plus each beat | 66 |
| `4-syamantaka.md` | The Syamantaka jewel (part 2 of the Chavithi katha) × te, hi, en | 30 |
| `checklist.csv` | All 103 file names, what to paste, settings, done | — |
| `pronunciations.csv` | Names to listen for in the stories, with English respellings | — |

## Rules

- **Paste exactly.** Never edit, shorten or re-spell a name or mantra. If something sounds wrong, note the file and
  the line; don't change the text.
- **Save with the exact file name** from the checklist (lowercase, dots as shown). The app finds files only by
  these names.
- **Listen to every file** before ticking it. Remake a file if:
  - a word is cut off, or the pause between names or sentences is missing;
  - the voice rushes, or sounds dramatic.
- **Put all downloads in one folder**, `audio-from-sarvam/`. When Cursor reaches M1, copy that folder into the repo
  as `_incoming/audio-from-sarvam/`. Cursor prepares the files from there (format, loudness, timings); it never
  makes audio.

## What ships

| Audio | In the release app? |
|---|---|
| Story narration | Yes, once you've listened and approved it |
| Aṣṭottaram and mūla mantra | Not yet. Today's rule is that sacred audio in the release is a human recording, so these are for testing. When you have a human recording, save it with the same names and drop it in the same folder. |

The aṣṭottaram text is a draft until the purohit signs the review sheet (14 flagged lines). If a name changes, remake
only the part it is in.
