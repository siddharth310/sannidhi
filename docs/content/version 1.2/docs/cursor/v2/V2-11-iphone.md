# V2-11 — iPhone build (same app, iPhone pieces)

READ FIRST: v2-ui-spec §8 · `V2-02-shared-code.md` (interfaces) · master rules

The shared app runs on iPhone. Screens are the same; only the pieces in §8 and the platform interfaces differ.
Needs a Mac with current Xcode, or a cloud Mac (Xcode Cloud, Codemagic or GitHub Actions macOS). Build with the
iOS SDK Apple currently requires for uploads.

## Stop points (report and wait after each)
**Stage A — runs:** `iosApp` embeds the shared framework; app opens to onboarding on the simulator; fonts,
Telugu and Devanagari shaping correct; content loads; safe areas respected; bottom bar sits above the home
indicator.

**Stage B — platform pieces** (iosMain implementations):
- `AudioController`: AVPlayer; AVAudioSession category playback; background audio mode; Now Playing info and
  remote commands (play, pause, previous, next); interruptions (call, Siri, other app) pause and do not
  auto-resume; route change (headphones out) pauses; rate 1×/1.25×/1.5× with pitch kept; position flow drives the
  lit verse and Sankalpam counting.
- `ReminderScheduler`: UserNotifications; permission asked only in P7; tap opens P3 Pre.
- `Haptics` (UIImpactFeedbackGenerator), `KeepScreenOn` (idle timer), `ShareSheet`, `OpenUrl`, `AddToCalendar`
  (EventKit, write-only access, asked only when tapped).
- Back: edge swipe from the left goes back one step everywhere the on-screen Back would; disabled on Home.
- Text size: Dynamic Type category maps to the phone scale; A · A+ · A++ multiplies on top; cap 200%.
- Sheets: iPhone grabber and detents look.

**Stage C — accounts (only if groups ship):** Sign in with Apple beside Google (S10), Firebase iOS config kept
out of git, account deletion inside the app, report and block as M6.

## Acceptance checks
1. The M1–M6 and V2 module checks pass on the iPhone simulator; list the ones that need a real iPhone.
2. Audio plays with the screen locked and from the lock screen; Sankalpam counts a finished recitation in the
   background.
3. Every screen matches its PNG (iPhone differences only as §8).
4. VoiceOver labels in te/hi/en on every icon button.
5. No Android-only behaviour or wording ("tap Back button") on iPhone.

## Needs from Siddharth
Mac or cloud Mac; Apple Developer account (individual or organisation); a real iPhone for the last checks.
