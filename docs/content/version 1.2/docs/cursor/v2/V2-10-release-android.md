# V2-10 — Android release

READ FIRST: `docs/cursor/M7-release-android.md` and `docs/v1/release/*` (v1 steps still apply) · the v1 release checklist ·
master rules · v2-ui-spec §11

Run M7's steps, with these v2 changes.

## v2 changes to M7
1. **Release gates in code:** release builds exclude draft content, the shloka fixture, unreviewed audio, and
   `ai` audio while `ALLOW_AI_AUDIO_IN_RELEASE` is false. Modules with nothing reviewed are hidden (Groups,
   Shloka, Muhūrtam) and leave no gap on Home or the bar. Write a test that builds release and lists what is
   hidden and why; paste it in the report.
2. **Permissions:** `INTERNET` (groups, Shloka streaming), `POST_NOTIFICATIONS` (asked only in P7),
   `RECEIVE_BOOT_COMPLETED` (re-schedule reminders), foreground media playback service. Nothing else. List the
   merged manifest's permissions in the report.
3. **Data safety form:** update `docs/v1/release/data-safety.md` for audio streaming from Firebase Hosting
   (no personal data sent; standard request logs on Google's side) and notifications. No data collected, no
   sharing, unless groups ship (then as M6 defines).
4. **Target API:** the level Google Play requires on submission day (check Play Console); fix anything it breaks.
5. **Store listing:** screenshots from the v2 screens in te, hi and en (Home, Puja guided, Calendar, Sankalpam
   player, Shloka); text says "for families and elders"; never "for kids"; Muhūrtam described as part of the
   puja calendar, not as astrology or fortune-telling.
6. **Tracks:** internal testing (three phones) → closed testing (friends and family) → production.

## Acceptance checks
1. Release build passes on all three phones; airplane mode works except groups and Shloka play.
2. Release-gate test output pasted; no draft, fixture or unreviewed item reachable.
3. Monkey test 10,000 events on each screen group, no crash.
4. Spec §11 checks across all screens at A and A++.
5. Upgrade from the Play version (if any) keeps all data.
