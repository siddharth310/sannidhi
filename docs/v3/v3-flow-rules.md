# Sannidhi v3 — flow rules

14 Nov 2026 · source for the v3 user stories (`docs/stories/v3/`) · decisions in `v3-spec.md` §1

Guardrails that hold everywhere: free will, no fear, every origin as it is, static and simple. Times kept aside
are named only where these rules say so, in calm words, never as something going wrong.

## Project Goal

- Devotees see today's good times and the times families keep aside, without fear, to plan travel and new starts.
- Devotees find good days by their own or a family member's star for a purchase or a new start.
- Devotees are reminded of family birthdays, anniversaries and remembrance days in a way rooted in home traditions.
- Devotees chant alone or with a group without creating an account.
- Devotees share festival wishes and samāgri lists on WhatsApp without the receiver needing the app.

## Requirement 01 – Today's times on Calendar

- The Today panel shows a day ribbon from sunrise to sunset with good windows lit and kept-aside windows grey.
- A now line above the ribbon says which good time is on now or which comes next.
- Rāhu kālam and Varjyam are shown by name in a calm grey row with one plain note each.
- Yamagaṇḍam and durmuhūrtam are never named and only trim the good times.
- No red, warning icon or the words bad, avoid or inauspicious appear with any time of the day.

## Requirement 02 – Today's times on Home

- The Home hero card shows the now line and the rāhu kālam window in one line each.
- After the last good time of the day the now line names tomorrow's first good time.
- Without a saved city the hero card shows no times and offers to add a city.
- Full day on the hero card opens the Calendar Today panel.

## Requirement 03 – Find my star

- When a star is needed and not known, a sheet asks for the date, time and place of birth.
- The app works out the nakṣatram, pāda and rāśi on the phone from the birth details.
- Birth details and the result are saved on the phone and are never uploaded.
- When the exact birth time is unknown, the app uses noon and says so with the result.
- The sheet never crashes on empty fields, midnight, an unknown time or a place not found.

## Requirement 04 – Find a good day

- Find a good day opens from Calendar with four categories: vehicles, gold silver and jewellery, home and electronics, and starting things.
- The devotee chooses whom the day is for: themselves or someone saved in My family.
- Good days are listed for the next 30 days, with an option for the next 60 days.
- Each good day shows why it fits in up to three plain lines and its first good-time window.
- Days are ranked by day fit, tārābalam from the nakṣatram and chandrabalam from the rāśi.
- Without a saved star only day fit is used and the app offers to add the star.
- Only good days are ever listed and no day is described as bad.

## Requirement 05 – My family

- My family lives in Profile and can also be opened from Calendar.
- Each person has a relationship, an optional name and one or more days.
- Each day has a kind, a date, an optional time and place, and a remind-by choice of date, star or tithi.
- Reminders default to three days before and on the day, and can be changed for each day.
- Family days appear on the Calendar month and in the Coming up card on Home.

## Requirement 06 – Family day reminders and content

- A birthday or anniversary opens with the native wish in the app language and never with Happy birthday.
- A birthday or anniversary suggests dishes from the devotee's home region and a few small acts.
- A remembrance day shows a gentle line and simple acts with no greeting and no rites.
- Reminder notifications name only the person, the kind of day and the date, never a dish or an act.

## Requirement 07 – Sankalpam entry and For me

- Sankalpam opens on two doors, For me and With others, with one list of everything running below them.
- For me creates a sankalpam from a god, what to chant, a goal, days and an optional private reason.
- Completed sankalpams leave the running list and are kept under Completed.

## Requirement 08 – Groups without login

- A group is created or joined with only a display name and no account or sign-in.
- Creating a group also asks for a group name, a start date and who can join.
- People join a group with a six-letter code, a WhatsApp invite link or Discover.
- After the first create or join, the app shows a recovery code that restores groups on a new phone.
- A group runs for its fixed number of days and then moves to Completed.

## Requirement 09 – Group page

- The group page shows the total so far against the goal as a gold arc.
- The group page shows day N of M, the start date and how many people have joined.
- Today's readers are shown by name and count, last added first, with any reason a member chose to show.
- No ranks, chat or phone numbers appear anywhere in a group.

## Requirement 10 – Festival wishes

- On an observance the devotee can send a wish image in four styles: deity, kolam, landscape and words.
- The wish image carries the festival name, the wish line in script and the sender's name.
- The sender's name is optional, up to 40 characters, with no links or numbers.
- The wish is shared to WhatsApp or another app as an image with the wish line as text.

## Requirement 11 – Samāgri share

- The samāgri list can be shared as an image and a plain-text list together.
- The shared text ends with a smart link that opens the puja in the app or the store.
- The shared text is complete so the receiver can use the list without installing the app.

## Requirement 12 – Home and navigation

- No bottom bar is shown and every inner screen has Back on the left and Home on the right.
- Back goes one step up and never closes the app from an inner screen.
- Home shows five module tiles: Puja, Calendar, Sankalpam, Shloka and Stories.
- On an observance day the Home hero takes the festival's colours and offers Open the puja and Send wishes.

## Non-Functional Requirements

- Today's times, the star finder and Find a good day work offline on the phone.
- Times follow the TTD panchāṅgam and are checked every Ugadi, with 2027 days after Ugadi computed and marked to verify.
- Text is at least 14 sp, touch targets at least 56 dp, and every screen works at A++ with 200% font scale.
- Birth details, family days and private reasons stay on the phone and only group data goes to Firebase.

## Assumptions

- The by-star and by-tithi rules for family days are drafts awaiting purohit review.
- The Find a good day category lists and the chandrabalam set are drafts awaiting purohit review.
- The domain for smart links has not been chosen yet.
- The recovery code is twelve characters in three groups rather than six words.
