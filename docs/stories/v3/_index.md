# User Stories — Sannidhi v3 revamp

**Source:** `docs/v3/v3-flow-rules.md` (14 Nov 2026) · **Prepared:** 14 Nov 2026 · **Stories:** 16 · **Validator:** 16/16 pass · 61 of 66 flow rules traced to ACs, 5 context only

| Story | Title | Complexity | ACs | Positive | Negative | Boundary | Edge | Exception |
|---|---|---|---|---|---|---|---|---|
| US-01.1 | Devotee sees today's good times and kept-aside times on one calm day ribbon | medium | 9 | 3 | 2 | 2 | 1 | 1 |
| US-02.1 | Devotee sees the good time now and rāhu kālam on the Home hero card | low | 6 | 2 | 1 | 1 | 1 | 1 |
| US-03.1 | Devotee finds a nakṣatram from birth details that stay on the phone | medium | 10 | 3 | 2 | 2 | 2 | 1 |
| US-04.1 | Devotee finds good days by their own star for a purchase or a new start | medium | 9 | 3 | 2 | 2 | 1 | 1 |
| US-04.2 | Devotee finds a good day for a family member by that person's star | low | 6 | 2 | 1 | 1 | 1 | 1 |
| US-05.1 | Devotee adds a family member and the days that matter to them | medium | 9 | 3 | 2 | 2 | 1 | 1 |
| US-05.2 | Devotee sees family days on the Calendar month and in Coming up | low | 7 | 3 | 1 | 1 | 1 | 1 |
| US-06.1 | Devotee is reminded of a family day in a way rooted in home traditions | medium | 10 | 3 | 2 | 2 | 2 | 1 |
| US-07.1 | Devotee starts a personal sankalpam from the For me door | low | 8 | 3 | 1 | 2 | 1 | 1 |
| US-08.1 | Group organiser creates a sankalpam group with only a display name | medium | 9 | 3 | 2 | 2 | 1 | 1 |
| US-08.2 | Group member joins a group with a code, an invite link or Discover | medium | 9 | 3 | 2 | 2 | 1 | 1 |
| US-08.3 | Group member restores groups on a new phone with the recovery code | low | 5 | 1 | 1 | 1 | 1 | 1 |
| US-09.1 | Group member sees the group's total, days and today's readers | low | 7 | 2 | 2 | 1 | 1 | 1 |
| US-10.1 | Devotee sends festival wishes as an image with their own name | medium | 9 | 3 | 2 | 2 | 1 | 1 |
| US-11.1 | Devotee shares a samāgri list that works without the app | low | 5 | 1 | 1 | 1 | 1 | 1 |
| US-12.1 | Devotee reaches every module from Home and returns with Back and Home | medium | 9 | 3 | 2 | 2 | 1 | 1 |

## BRD traceability
| ID | BRD text | Covered by |
|---|---|---|
| GOAL.01 | Devotees see today's good times and the times families keep aside, without fear, to plan travel and new starts. | US-01.1 AC1; US-02.1 AC1 |
| GOAL.02 | Devotees find good days by their own or a family member's star for a purchase or a new start. | US-04.1 AC2; US-04.2 AC1 |
| GOAL.03 | Devotees are reminded of family birthdays, anniversaries and remembrance days in a way rooted in home traditions. | US-06.1 AC1; US-05.2 AC2 |
| GOAL.04 | Devotees chant alone or with a group without creating an account. | US-07.1 AC2; US-08.1 AC1 |
| GOAL.05 | Devotees share festival wishes and samāgri lists on WhatsApp without the receiver needing the app. | US-10.1 AC3; US-11.1 AC1 |
| R01.01 | The Today panel shows a day ribbon from sunrise to sunset with good windows lit and kept-aside windows grey. | US-01.1 AC1; US-01.1 AC8 |
| R01.02 | A now line above the ribbon says which good time is on now or which comes next. | US-01.1 AC2; US-01.1 AC6 |
| R01.03 | Rāhu kālam and Varjyam are shown by name in a calm grey row with one plain note each. | US-01.1 AC3; US-01.1 AC7 |
| R01.04 | Yamagaṇḍam and durmuhūrtam are never named and only trim the good times. | US-01.1 AC4; US-01.1 AC8 |
| R01.05 | No red, warning icon or the words bad, avoid or inauspicious appear with any time of the day. | US-01.1 AC5 |
| R02.01 | The Home hero card shows the now line and the rāhu kālam window in one line each. | US-02.1 AC1; US-02.1 AC5 |
| R02.02 | After the last good time of the day the now line names tomorrow's first good time. | US-02.1 AC4 |
| R02.03 | Without a saved city the hero card shows no times and offers to add a city. | US-02.1 AC3 |
| R02.04 | Full day on the hero card opens the Calendar Today panel. | US-02.1 AC2 |
| R03.01 | When a star is needed and not known, a sheet asks for the date, time and place of birth. | US-03.1 AC1 |
| R03.02 | The app works out the nakṣatram, pāda and rāśi on the phone from the birth details. | US-03.1 AC2; US-03.1 AC9 |
| R03.03 | Birth details and the result are saved on the phone and are never uploaded. | US-03.1 AC3 |
| R03.04 | When the exact birth time is unknown, the app uses noon and says so with the result. | US-03.1 AC8 |
| R03.05 | The sheet never crashes on empty fields, midnight, an unknown time or a place not found. | US-03.1 AC4; US-03.1 AC9; US-03.1 AC10 |
| R04.01 | Find a good day opens from Calendar with four categories: vehicles, gold silver and jewellery, home and electronics, and starting things. | US-04.1 AC1 |
| R04.02 | The devotee chooses whom the day is for: themselves or someone saved in My family. | US-04.2 AC1; US-04.2 AC5 |
| R04.03 | Good days are listed for the next 30 days, with an option for the next 60 days. | US-04.1 AC6; US-04.1 AC7 |
| R04.04 | Each good day shows why it fits in up to three plain lines and its first good-time window. | US-04.1 AC3 |
| R04.05 | Days are ranked by day fit, tārābalam from the nakṣatram and chandrabalam from the rāśi. | US-04.1 AC5; US-04.2 AC4 |
| R04.06 | Without a saved star only day fit is used and the app offers to add the star. | US-04.2 AC2 |
| R04.07 | Only good days are ever listed and no day is described as bad. | US-04.1 AC4; US-04.1 AC5; US-04.1 AC8 |
| R05.01 | My family lives in Profile and can also be opened from Calendar. | US-05.2 AC1 |
| R05.02 | Each person has a relationship, an optional name and one or more days. | US-05.1 AC1; US-05.1 AC2; US-05.1 AC8 |
| R05.03 | Each day has a kind, a date, an optional time and place, and a remind-by choice of date, star or tithi. | US-05.1 AC1; US-05.1 AC3; US-05.1 AC5 |
| R05.04 | Reminders default to three days before and on the day, and can be changed for each day. | US-05.1 AC3; US-05.2 AC3 |
| R05.05 | Family days appear on the Calendar month and in the Coming up card on Home. | US-05.2 AC2; US-05.2 AC5 |
| R06.01 | A birthday or anniversary opens with the native wish in the app language and never with Happy birthday. | US-06.1 AC2; US-06.1 AC4; US-06.1 AC8 |
| R06.02 | A birthday or anniversary suggests dishes from the devotee's home region and a few small acts. | US-06.1 AC2; US-06.1 AC9 |
| R06.03 | A remembrance day shows a gentle line and simple acts with no greeting and no rites. | US-06.1 AC3; US-06.1 AC5 |
| R06.04 | Reminder notifications name only the person, the kind of day and the date, never a dish or an act. | US-06.1 AC1 |
| R07.01 | Sankalpam opens on two doors, For me and With others, with one list of everything running below them. | US-07.1 AC1 |
| R07.02 | For me creates a sankalpam from a god, what to chant, a goal, days and an optional private reason. | US-07.1 AC2; US-07.1 AC4 |
| R07.03 | Completed sankalpams leave the running list and are kept under Completed. | US-07.1 AC3 |
| R08.01 | A group is created or joined with only a display name and no account or sign-in. | US-08.1 AC1; US-08.2 AC1 |
| R08.02 | Creating a group also asks for a group name, a start date and who can join. | US-08.1 AC1; US-08.1 AC4 |
| R08.03 | People join a group with a six-letter code, a WhatsApp invite link or Discover. | US-08.2 AC1; US-08.2 AC2; US-08.2 AC3 |
| R08.04 | After the first create or join, the app shows a recovery code that restores groups on a new phone. | US-08.1 AC3; US-08.3 AC1 |
| R08.05 | A group runs for its fixed number of days and then moves to Completed. | US-09.1 AC7 |
| R09.01 | The group page shows the total so far against the goal as a gold arc. | US-09.1 AC1; US-09.1 AC5 |
| R09.02 | The group page shows day N of M, the start date and how many people have joined. | US-09.1 AC1 |
| R09.03 | Today's readers are shown by name and count, last added first, with any reason a member chose to show. | US-09.1 AC2; US-09.1 AC3 |
| R09.04 | No ranks, chat or phone numbers appear anywhere in a group. | US-09.1 AC4 |
| R10.01 | On an observance the devotee can send a wish image in four styles: deity, kolam, landscape and words. | US-10.1 AC1 |
| R10.02 | The wish image carries the festival name, the wish line in script and the sender's name. | US-10.1 AC1; US-10.1 AC2 |
| R10.03 | The sender's name is optional, up to 40 characters, with no links or numbers. | US-10.1 AC4; US-10.1 AC6; US-10.1 AC7 |
| R10.04 | The wish is shared to WhatsApp or another app as an image with the wish line as text. | US-10.1 AC3; US-10.1 AC9 |
| R11.01 | The samāgri list can be shared as an image and a plain-text list together. | US-11.1 AC1 |
| R11.02 | The shared text ends with a smart link that opens the puja in the app or the store. | US-11.1 AC1; US-11.1 AC4 |
| R11.03 | The shared text is complete so the receiver can use the list without installing the app. | US-11.1 AC1; US-11.1 AC2 |
| R12.01 | No bottom bar is shown and every inner screen has Back on the left and Home on the right. | US-12.1 AC1 |
| R12.02 | Back goes one step up and never closes the app from an inner screen. | US-12.1 AC4; US-12.1 AC6 |
| R12.03 | Home shows five module tiles: Puja, Calendar, Sankalpam, Shloka and Stories. | US-12.1 AC2; US-12.1 AC5 |
| R12.04 | On an observance day the Home hero takes the festival's colours and offers Open the puja and Send wishes. | US-12.1 AC3 |
| NFR.01 | Today's times, the star finder and Find a good day work offline on the phone. | US-01.1 AC9; US-04.1 AC9 |
| NFR.02 | Times follow the TTD panchāṅgam and are checked every Ugadi, with 2027 days after Ugadi computed and marked to verify. | Context only — proved by the Ugadi check against the TTD book and the calendar recheck in v3-spec §9 |
| NFR.03 | Text is at least 14 sp, touch targets at least 56 dp, and every screen works at A++ with 200% font scale. | US-12.1 AC8 |
| NFR.04 | Birth details, family days and private reasons stay on the phone and only group data goes to Firebase. | US-03.1 AC3; US-09.1 AC3 |
| ASM.01 | The by-star and by-tithi rules for family days are drafts awaiting purohit review. | Context only — carried as [Confirm rule] on the Remind by row of US-05.1 |
| ASM.02 | The Find a good day category lists and the chandrabalam set are drafts awaiting purohit review. | Context only — carried as [Confirm set] and [Confirm rule] in US-04.1 Business Rules |
| ASM.03 | The domain for smart links has not been chosen yet. | Context only — covered by the domain fallbacks in the US-08.2 and US-11.1 Mitigation Plans |
| ASM.04 | The recovery code is twelve characters in three groups rather than six words. | Context only — carried as [Confirm rule] on the Recovery code row of US-08.1 |

## Open questions (TBC with business)
| # | Story | Question |
|---|---|---|
| 1 | US-03.1 | [Confirm limits] Is 1 Jan 1900 to today the right range for a date of birth? |
| 2 | US-04.1 | [Confirm set] Are the four categories and their items and nakṣatram lists right (purohit review)? |
| 3 | US-04.1 | [Confirm rule] Keep chandrabalam (moon 1, 3, 6, 7, 10, 11 from the rāśi) as a filter, or only for ordering? |
| 4 | US-05.1 | [Confirm limits] Is 30 characters enough for a family member's name? |
| 5 | US-05.1 | [Confirm rule] By star: first sunrise of the birth nakṣatram in the birth māsam; by tithi: sunrise tithi, aparāhṇa tithi for remembrance days (purohit review)? |
| 6 | US-06.1 | [Confirm set] Which dishes per state and occasion; which states first after Andhra Pradesh and Telangana? |
| 7 | US-08.1 | [Confirm limits] Group name 3–40 characters? |
| 8 | US-08.1 | [Confirm rule] Recovery code as 12 characters in three groups instead of six words? |
| 9 | US-08.3 | [Confirm limits] Pause recovery for an hour after 5 wrong codes? |
| 10 | US-11.1 | [Confirm limits] Show up to 20 items on the samāgri image before '+ n more in the message'? |
| 11 | All | Smart-link domain for invites and puja links (ASM.03). |

## Split notes
- Today's times split by place: Calendar ribbon and rows (US-01.1), Home hero (US-02.1).
- Find a good day split by whose star: own (US-04.1) and a family member's or none (US-04.2); the star finder (US-03.1) ships alone.
- My family split into saving (US-05.1), showing (US-05.2) and reminding (US-06.1).
- Groups split into create (US-08.1), join (US-08.2), restore (US-08.3) and the group page (US-09.1); For me stays in US-07.1.
- Sharing split into festival wishes (US-10.1) and samāgri (US-11.1). Navigation and the festival hero sit in US-12.1.
- The calendar recheck (v3-spec §9) is a technical task, not a story.
