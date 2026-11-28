# V2-09 — Home, onboarding, profile

READ FIRST: v2-ui-spec §5 Home (H1), Onboarding (O1–O2), Profile (R1, G4), K4–K11, K23 · `png/H1.png`,
`O1.png`, `O2.png`, `R1.png`, `G4.png` · changes R-20–R-24, D-06

Home gathers every module, so it is built last.

## Home (H1)
Top to bottom, exactly as §5: sky header (by phone time, §2.2; collapses on scroll) → greeting by time of day in
the app language, with the name if given (D-06) → day · date · tithi · city line → **panchāṅgam hero card** (the
one hero; deepam flame is the screen's only loop, off with reduce-motion) → **countdown card** (next observance
with a puja; Prepare → P3; Remind me → P7) → **today's shloka card** (V2-07 use case; Play plays in place and
shows K3; hidden when Shloka is hidden) → section title → **six module tiles** in the order Puja · Calendar ·
Sankalpam · Stories · Shloka · Muhūrtam (a hidden module's tile is hidden too; tiles reflow) → Continue card only
when something is mid-way (story, pārāyaṇam) → My sādhana bar.
- No inspiration quote (R-21). No reminders, no zeros, no "not done".
- Density (R-04): at A on a 390 × 844 screen, before scrolling: header, greeting, info line, hero card, top of
  countdown. Check on the smallest of the three phones.
- Offline: everything shows; the shloka card says "Needs internet to play".

## Onboarding (O1–O2), first run only
- O1 language: three cards in their own script; Continue.
- O2: text size with live sample (default A+), name (optional), city in India (searchable list), rāśi or
  nakṣatram (optional; Find it → C4). Start; Skip for now. Bar hidden.
- Existing users updating from v1 do not see onboarding; they see a one-time sheet G4 "Text size" on first open.

## Profile (R1) and G4
Name, app language, city; text size (K23); rāśi, nakṣatram, gotram (phone only); festival reminders list
(toggles cancel them); light touch when counting (haptics on/off); sign-in only if in a group; about and
privacy; Delete my data (confirm sheet; removes everything on the phone and cancels reminders).
G4 also opens from a long-press on the name pill.

## Acceptance checks
1. H1, O1, O2, R1, G4 match their PNGs.
2. Greeting changes at the four times of day and in te/hi/en; with no name it has no comma.
3. Every tile and card opens the right screen, and Back returns to Home.
4. Hidden modules (release, no content) leave no gap or dead tile.
5. Upgrade from v1: no onboarding; text-size sheet once; data intact.
6. Delete my data leaves a fresh app with no reminders scheduled.
7. Spec §11 checks on all five screens.

## Phone checks for Siddharth
Hand the phone to two elders: can they find today's tithi, open a puja, and change text size without help?
Note what confused them.
