# V2-05 — Calendar (chandan)

READ FIRST: v2-ui-spec §5 Calendar (C1, C1b, C2–C4) · `png/C1.png`, `C1b.png`, `C2.png`–`C4.png` ·
changes D-04, R-40–R-42, B-01, B-02 · `docs/stories/calendar-good-times-user-stories.md`

Rebuild Calendar to v2, with TTD dates for everyone and times in the phone's zone.

## Dates and times (D-04)
- The panchāṅgam day is always the TTD day in IST. Good-time windows come from the person's city in India
  (onboarding list stays India-only); no city → Hyderabad.
- When the phone's zone is not Asia/Kolkata: every time shows in the phone's zone with its short name
  ("10:18 – 11:06 PM CDT"), with IST beside in caption, and the line "Dates follow the TTD panchāṅgam (India)."
  under the hero card (C1b). A window that crosses the phone's midnight shows both dates ("Fri 11:40 PM – Sat
  12:28 AM").
- When the phone is on IST, nothing extra shows (C1).
- Daylight-saving changes are handled by kotlinx-datetime; test a week across the US change in November.

## Screens
- **C1 Today:** week strip, hero card (date, tithi, nakṣatram, māsam · pakṣa · saṃvatsaram), Good times card
  with a one-line why per window (from content), today's rāśi note with other-rāśi chips, observance card if any,
  links Month · Find my nakṣatram · Find a good day (→ Muhūrtam, once V2-08 exists; hidden before).
- **C2 Month** (R-42): 7-column grid, 52+ tall cells, date 18sp, short tithi 14sp (abbreviations from content),
  observance dot, today ringed. Tap a day → day sheet. At A++ cells grow taller; tithi wraps rather than cuts.
- **C3 Observance:** image slot, what's special, regional notes side by side, Open the puja (primary), story and
  names links, prep reminder toggle (same as P7).
- **C4 Find my nakṣatram:** the B-02-fixed finder in v2 look; result card with Save to my profile.

## Acceptance checks
1. C1, C1b, C2–C4 match their PNGs.
2. Same TTD date in all six zones from V2-01 B-01; times converted correctly (unit tests with fixed instants).
3. No rāhu kālam or negative period anywhere in Calendar (grep strings and content keys).
4. At A++ + 200%: month grid readable, no truncated tithi.
5. B-01 and B-02 tests still pass.
6. Spec §11 checks on C1–C4.

## Phone checks for Siddharth
Set one phone to Dallas (America/Chicago) time zone: Today shows CDT times with IST beside; dates match India.
