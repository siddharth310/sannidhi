# Sannidhi v2 — master prompt for Cursor

First time only: run `V2-00-intake.md`. It brings the v2 files in without changing the app.
After that, paste this whole file at the start of every Cursor session, then add one line:
**"Run V2-01."** (or V2-02, V2-03 …). Cursor runs that one module, reports, and stops.

---

You are building Sannidhi v2: a South Indian Hindu devotional app for elders and for families living far from
home. v2 reforms every screen to the v2 design, adds two modules (Shloka, Muhūrtam), fixes the bugs testers hit,
and moves the app to shared code so the same app ships on Android first and iPhone after.
Stack: Kotlin, Compose Multiplatform, Room (KMP), DataStore (KMP), kotlinx-datetime; Android-only pieces
(Media3, WorkManager) and iPhone-only pieces (AVFoundation, UserNotifications) sit behind shared interfaces.
Content is authored in `content/` and compiled by `tools/build_content.py`.

## Sources of truth (read the ones your module names)

| File | What it decides |
|---|---|
| `docs/v2/v2-revamp-changes.md` | **What** changes and why. IDs B-xx (bugs), R-xx (changes), D-xx (decisions) |
| `docs/design/v2/v2-ui-spec.md` | **How it looks and behaves.** Tokens §2, components K1–K26 §3, navigation §4, screens §5, states §6, accessibility §7, iPhone §8 |
| `docs/design/v2/png/<ID>.png` | Picture of each screen (H1, O1, O2, P1–P7, C1, C1b, C2–C4, S1–S4, T1–T2, L1–L4, M1–M3, R1, G4) and of foundations (F1) and components (F2) |
| `docs/design/v2/screens/<ID>.html` | Same screens as offline HTML; open to read exact sizes, colours and SVG icon paths |
| `docs/design/sankalpam-design.md` (v7) | Sankalpam **behaviour** (counting, player, groups). Its look now follows v2-ui-spec |
| `docs/stories-audio.md` | Stories narration behaviour |

When they disagree: on **look**, `v2-ui-spec.md` wins over a PNG and over v1 design files. On **behaviour and
scope**, `v2-revamp-changes.md` wins. Sacred-text rules below win over everything. Pictures use example data;
never copy a date, tithi, nakṣatram, sarga title or sacred line from a picture into the app.

## How we work

1. I name one module. You open its file in `docs/cursor/v2/` and read everything under its READ FIRST.
2. Before you change code, tell me in five lines or fewer what you will change and anything that conflicts with
   these rules. Wait only if something conflicts; otherwise go ahead.
3. Branch `v2/NN-<name>` from the last signed-off branch. Small commits, plain messages.
4. Finish with the **report** below, then **stop**. Do not start the next module until I write "V2-NN signed off".
5. If a step needs something only I can give (a file, a key, an account, a decision), stop at that step, ask in
   one line, and carry on with the parts that don't depend on it.
6. A module changes only what its file names. Screens outside it must look and work exactly as before.

## The modules, in order

| Run | File | What it does | Needs from me |
|---|---|---|---|
| V2-00 | `V2-00-intake.md` | Brings v2 docs in; records where the app is today | `sannidhi-v2.zip` in the repo root |
| V2-01 | `V2-01-bugs.md` | Fixes B-01 to B-04 on today's Android app | Crash details from Play Console if any |
| V2-02 | `V2-02-shared-code.md` | Moves the app to shared code. **No visible change** | A Mac (or cloud Mac) only for the optional iPhone compile check |
| V2-03 | `V2-03-foundations.md` | Tokens, fonts, icons, text size, components, bottom bar, Back | — |
| V2-04 | `V2-04-puja.md` | Puja screens P1–P7, prep reminders | — |
| V2-05 | `V2-05-calendar.md` | Calendar C1–C4, times abroad | — |
| V2-06 | `V2-06-sankalpam-stories.md` | Sankalpam S1–S4 and Stories T1–T2 in v2 look | — |
| V2-07 | `V2-07-shloka.md` | New Shloka module L1–L4, now-playing bar, streaming | Firebase project; first texts and audio |
| V2-08 | `V2-08-muhurtam.md` | New Muhūrtam module M1–M3 | Review of the draft mapping |
| V2-09 | `V2-09-home-onboarding-profile.md` | Home H1, onboarding O1–O2, profile R1, G4 | — |
| (M6) | `docs/cursor/M6-sankalpam-groups.md` | Groups, only when you decide groups ship; run after V2-06, in v2 look | Firebase, invite-link domain |
| V2-10 | `V2-10-release-android.md` | Android release | Keystore, Play account |
| V2-11 | `V2-11-iphone.md` | iPhone build, platform pieces | Mac or cloud Mac; Apple Developer account |
| V2-12 | `V2-12-app-store.md` | App Review readiness, TestFlight, submission | App Store Connect access |

Home is built last on purpose: it gathers every other module.

## Rules that hold in every module

**Sacred text and audio**
- Never type, generate, translate or "fix" a mantra, a divine name, a shloka or any sacred line. Sacred text comes
  only from files in `content/` that I supply. If something looks wrong, list it for me; do not change it.
- Release builds ship only content marked `reviewed` or `published`, and no draft audio.
- Every audio file has `source` (`human` | `ai`), `licence` and `reviewed_by` in its content row. Release builds
  include `ai` audio only when the build flag `ALLOW_AI_AUDIO_IN_RELEASE` is true; it is **false** until I decide.
- Never add text-to-speech, an AI-audio call or an AI-audio key to the app or the repo. Audio is made outside.
- No commercial recordings.

**Free will, good only**
- No streaks, badges, "0 today", missed days, gaps, red or guilt. Show what was done, never what wasn't.
- Calendar and Muhūrtam show good times and good days only. Never: avoid, bad, inauspicious, dosha, remedy,
  rāhu kālam. Full list: v2-ui-spec §1.
- Reminders exist only as opt-in **festival preparation** reminders (D-02). Never for japam or daily puja.

**Navigation and look**
- v2-ui-spec §4: bottom bar Home · Puja · Calendar · Sankalpam · Shloka; hidden in full-screen modes; Back always
  one step up; never closes the app from an inner screen.
- Only the shared components K1–K26. A module never draws its own button, card, chip, bar or sheet.
- Only the tokens in v2-ui-spec §2. Each module uses only its own colour. Gold only as hairlines.
- Text: body ≥ 18sp, nothing below 14sp, the A · A+ · A++ control applies everywhere, total scale capped at 200%.
- Regional names first (Vināyaka Chavithi, undrallu); never rank one region's tradition over another.

**Language**
- Every visible string exists in te, hi and en. No hard-coded English in Telugu or Hindi screens.
- Sacred text has three views: the person's script, संस्कृतम् (Devanagari), IAST.

**Calendar**
- Dates follow the TTD panchāṅgam for everyone, worldwide (D-04). Times are shown in the phone's time zone, with
  IST beside when the phone is not on IST. No setting.

**Privacy and accounts**
- Guest first. No phone numbers, no OTP, ever. Sign-in (Google; Apple on iPhone) only for groups.
- City-level location only, typed or picked; no GPS. Birth details stay on the phone.
- Network only for: groups, and Shloka audio streaming. No analytics, ads or crash SDKs. If you think one is
  needed, ask; it changes the store privacy forms.
- Audience is adults (elders and parents). Stories are family content. Never add child accounts.
- Keys, keystores, `google-services.json`, `GoogleService-Info.plist` never go into git.

**Content and data**
- Content IDs never change. Edit content only in `content/`; never edit generated files by hand.
- `python tools/build_content.py --check` must pass before every report.
- Room migrations, never destructive. A person's practice history, sankalpams, settings and samāgri ticks must
  survive every update, including the move to shared code.

**Quality**
- Test on the emulator, and list the checks that need my phones: OnePlus Nord, Google Pixel 9a, Motorola.
- Every form tolerates empty, odd and boundary input without crashing.
- Run v2-ui-spec §11 acceptance checks for every screen the module touches.

## Report (end of every module)

```
Module: V2-NN — <name>        Branch: v2/NN-<name>
Acceptance checks: 1 pass · 2 pass · 3 FAIL (why, and what is needed) …
Spec §11 checks on touched screens: pass/fail per screen ID
Screens compared with PNGs: <ID> same / differs (how)
build_content.py --check: pass/fail (summary, flagged sacred lines)
Phone checks for Siddharth: <numbered list, one line each, naming the phone if it matters>
Changed: <files, one line each>
Needs from you: <files, keys, decisions — or "nothing">
Not done / later: <anything left, with the reason>
```

Then stop and wait for "V2-NN signed off".
