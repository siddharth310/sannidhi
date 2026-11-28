# V2-00 — Bring the v2 files in without changing the app

## You (before Cursor)
1. Put `sannidhi-v2.zip` in the repo root.
2. Make sure the app builds and runs as it does today; commit anything open.
3. Paste everything below the line into Cursor.

---

You are bringing the v2 documents into the Sannidhi repo. **This task must not change the app.** After you
finish, the app looks and behaves exactly as now. The v2 designs are for later modules; do not apply them.

### Step 1 — Safety net
- `git status`: if anything is uncommitted, stop and tell me.
- Tag `pre-v2-intake`; branch `v2/00-intake`.
- Baseline:
  - debug build passes;
  - save `python tools/build_content.py --check` output to `_incoming/v2-baseline/content-check.txt`;
  - with an emulator or phone (English, Hyderabad, standard font size), screenshot **every screen you can reach**
    into `_incoming/v2-baseline/screens/`, named `<module>-<screen>.png`. V2-02 compares against these, so be
    thorough: Home, every Puja screen and section, guided mode, every Calendar view and sheet, nakṣatra finder,
    every Sankalpam tab and the player, Stories home, a story beat, Profile, onboarding (clear data first).

### Step 2 — Unpack outside the app
- `unzip sannidhi-v2.zip -d _incoming/v2/`. `_incoming/` and root `*.zip` stay in `.gitignore`.

### Step 3 — Copy only documents

| From the pack | To | If it exists |
|---|---|---|
| `docs/design/v2/**` | `docs/design/v2/` | Stop and ask |
| `docs/v2/**` | `docs/v2/` | Stop and ask |
| `docs/cursor/v2/**` | `docs/cursor/v2/` | Stop and ask |

Never touch in this task: `app/`, any source set, `res/`, assets, Gradle files, the manifest, `tools/`,
`content/`. `docs/design/v2/fonts/` is for the HTML pictures only; the app gets its fonts in V2-03.

### Step 4 — Where the app is today
Write `docs/v2/INTAKE-REPORT.md`:
- which v1 modules (M1–M7) were signed off, from branches, tags and commit messages; which were partly done;
- the module list and every screen route in the app today, with the file that draws it;
- every place that uses `BackHandler`, `onBackPressed` or `finish()`;
- every audio button and whether its file exists;
- every Android-only API the app uses (Media3, WorkManager, `Context`, `android.*` in UI code), with file counts.
  V2-02 uses this list.

### Step 5 — Prove nothing changed
- `git diff --stat pre-v2-intake` lists only `docs/`. Anything else: undo it.
- `build_content.py --check` matches the baseline. Debug build passes.

### Step 6 — Commit and report, then stop
Commit "v2 intake: docs only (no app changes)". Report the INTAKE-REPORT summary and Step 5 results.
Wait for "V2-00 signed off".
