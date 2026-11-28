# V2-12 — App Store readiness, TestFlight, submission

READ FIRST: `V2-11-iphone.md` report · `V2-10-release-android.md` (release gates) · master rules

Prepare everything App Review checks, then ship through TestFlight. Re-read Apple's App Review Guidelines and
upload requirements on submission day; anything newer than this file wins.

## Build
- Built with the iOS SDK and Xcode version Apple requires for uploads on submission day.
- Same release gates as Android: no draft, fixture, unreviewed or (while the flag is false) `ai` audio; hidden
  modules leave no gap. No "coming soon", placeholder page or silent button anywhere (App Review rejects
  unfinished apps).
- `PrivacyInfo.xcprivacy`: declare every required-reason API the app and its libraries use (for example file
  timestamps, UserDefaults, disk space); no tracking; no tracking domains. List them in the report.
- Background mode: audio only (Shloka and Sankalpam really play audio).
- Export compliance: only standard HTTPS → `ITSAppUsesNonExemptEncryption` = NO.

## If groups ship
- Sign in with Apple offered beside Google.
- Account deletion inside the app (not only by email).
- User content (group names, purposes, display names, globe pins): Report on every public item, block a group,
  a contact address in the app and the listing, and a stated time to act on reports.
- Without groups: no sign-in at all; say so in the review notes.

## App Store Connect
- Privacy labels match the privacy file and the Android data-safety form.
- Age rating questionnaire answered honestly (groups with user content raise it); do not choose the Kids category.
- Category: Lifestyle (or Reference). Not "Entertainment"; never pitched as astrology or fortune-telling.
  Muhūrtam and the rāśi note are presented as part of the puja calendar.
- Review notes: what the app is, that it works without an account, how to reach each module, that sacred
  audio is original recordings with rights held, test steps for Shloka streaming.
- Screenshots in te, hi, en from the v2 screens, iPhone sizes Apple requires.
- Privacy policy URL and support URL live.

## Tracks
TestFlight internal (Siddharth) → TestFlight external (friends and family; needs Beta App Review) → submission.

## Acceptance checks
1. Archive uploads without warnings; TestFlight build installs on a real iPhone.
2. Privacy file list and privacy labels pasted in the report and consistent.
3. A checklist of every item above, each marked done or not needed, with the reason.
