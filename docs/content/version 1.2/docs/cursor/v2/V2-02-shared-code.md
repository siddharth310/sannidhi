# V2-02 — Move to shared code (Android looks and works exactly the same)

READ FIRST: `docs/v2/INTAKE-REPORT.md` (Android-only API list) · master rules on data · v2-ui-spec §8

The app moves to Kotlin Multiplatform with Compose Multiplatform, so v2 screens are written once for Android and
iPhone. **Nothing visible changes in this module.** Android must match the V2-00 baseline screen for screen, and
every person's data must survive the update.

## Target structure
```
shared/        commonMain   UI (Compose Multiplatform), navigation, view models, domain, data, content loading
               androidMain  Android implementations of the platform interfaces
               iosMain      iPhone implementations (stubs that compile are enough here; V2-11 fills them)
androidApp/    Android entry point, manifest, Media3 service, WorkManager workers, Firebase config
iosApp/        Xcode project (created now, empty shell; filled in V2-11)
```
Keep the Android package name and application ID unchanged.

## Steps
1. **Libraries.** Use the multiplatform versions: Compose Multiplatform, JetBrains navigation-compose, lifecycle
   ViewModel, Room (KMP) with the SQLite driver, DataStore (KMP), kotlinx-datetime, kotlinx-serialization,
   Compose resources for strings (te/hi/en), fonts and content files. Pick current stable versions that work
   together; list them in the report.
2. **Platform interfaces** in commonMain, implemented in androidMain (and stubbed in iosMain):

   | Interface | Android | iPhone (V2-11) |
   |---|---|---|
   | `AudioController` (play, pause, stop, seek, speed, queue, position flow, completion events, media-session metadata) | Media3 + MediaSessionService | AVPlayer + Now Playing |
   | `ReminderScheduler` (schedule, cancel, list) | WorkManager + notifications | UserNotifications |
   | `Haptics` · `KeepScreenOn` · `ShareSheet` · `OpenUrl` · `AddToCalendar` | Android APIs | UIKit |
   | `TimeZoneProvider` (phone zone, IST) | kotlinx-datetime | kotlinx-datetime |
   | `GroupsBackend` (if groups exist) | Firebase Android | Firebase iOS |

   No `android.*` import may remain in commonMain.
3. **Data stays.** Room keeps the same database name, file location on Android, schema version and entities. Add
   a migration test: install the last released (or V2-01) build, create sankalpams, practice entries, samāgri
   ticks, profile and settings; upgrade to this build; everything is still there. DataStore keeps the same file
   names and keys.
4. **Content.** Generated content moves from Android assets to Compose resources `files/content/`;
   `tools/build_content.py` writes there. IDs and JSON unchanged.
5. **Move screens as they are.** Same composables, same look, same strings. Replace Android-only calls with the
   interfaces above.
6. **iPhone compile check (optional here).** On a Mac, build the shared framework for iOS and open `iosApp` to a
   blank screen. Without a Mac, say so; V2-11 does it.

## Acceptance checks
1. Debug and release Android builds pass.
2. Every screen matches its V2-00 baseline screenshot (list each: same / differs).
3. Migration test passes: all data from the old build is present after the upgrade.
4. Audio, counting after a finished recitation, lock-screen controls and any reminders work as before.
5. No `android.*` import in commonMain (grep and paste the result).
6. V2-01 tests still pass.
7. `build_content.py --check` passes and writes to the new location.

## Phone checks for Siddharth
Install over the old build on all three phones without uninstalling; open My japam and confirm counts are intact.
