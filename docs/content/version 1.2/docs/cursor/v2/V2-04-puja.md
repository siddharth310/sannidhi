# V2-04 — Puja (kumkum)

READ FIRST: v2-ui-spec §5 Puja (P1–P7) · `png/P1.png`–`png/P7.png` · changes R-30, R-31, R-33, D-02

Rebuild every Puja screen to v2 and add preparation reminders. Puja content, data and samāgri ticks stay as they
are.

## Screens
- **P1 Puja home:** hero card for the next festival with a puja, search, god grid (K12).
- **P2 God page:** hero image slot, intro, Pujas list, "Also for <god>" links to Stories, Sankalpam, Shloka
  (the Shloka link appears only when the god has shlokas and the module is present).
- **P3–P5 Puja page:** one scrolling page, sticky StageBar Pre · During · Post (K14).
  - Pre: prep banner (K17), setup card, samāgri with K18 TickRows, "2 of 21 ready" (counts ready items only),
    closing line, saṅkalpam details.
  - During: step cards with the **Why** line (R-30) from content field `why` (te/hi/en); steps without `why`
    show no line. Mantra block with script segmented and play (only if audio exists).
  - Post: naivedyam with the person's regional dish name first, other names after; hārati; udvāsana.
- **P6 Guided mode** (R-31): full screen, no bar, screen stays on, one step per view, progress hairline,
  Previous and Next 64 tall pinned, swipe too. Remembers the step if the person leaves and returns the same day.
- **P7 Remind me to prepare** (D-02).

## Preparation reminders (D-02)
- Content: each observance gets `prep` in content: `samagri_note` and `prepare_note` (te/hi/en). Missing →
  the reminder text falls back to "Vināyaka Chavithi is on Mon 14 Sep. Open the sāmagri list." Add the fields
  to the content schema and to `build_content.py --check` as optional.
- Choices: A week before · 3 days before · The day before (default the last two). Time of day 9:00 AM in the
  phone's zone.
- Notification: title = observance name; text = "in 3 days · Sāmagri list and what to prepare"; tap → P3 Pre
  section. The day-before one says "tomorrow".
- Permission: asked only when the person turns the first reminder on (P7). Declined → the toggle stays off and
  a line says "Turn on notifications for Sannidhi in your phone settings."
- Uses `ReminderScheduler`. Reminders are re-scheduled after phone restart and when next year's dates load.
- Turning a reminder off cancels it. Profile lists active reminders (V2-09).

## Acceptance checks
1. P1–P7 match their PNGs (spec wins on differences).
2. Why lines appear only where content has them; no placeholder text.
3. Guided mode: Back and Close return to the same section of P3; bar hidden; screen stays on.
4. Reminders: scheduled at the right dates for Vināyaka Chavithi 2026 in IST and in America/Chicago; survive a
   reboot; tap opens P3 Pre; turning off cancels.
5. No checkbox; samāgri ticks from before the update are kept.
6. Spec §11 checks on P1–P7.

## Phone checks for Siddharth
Turn on a reminder for a festival a few days away on each phone (set the phone date ahead if needed) and
confirm it arrives and opens the sāmagri list.
