# Sannidhi v3 revamp package

14 Nov 2026 · for Cursor · this builds on top of the existing app. It is not a rewrite.

Copy the folders into the repo as they are. Then start with `docs/v3/v3-spec.md`.

| Path | What |
|---|---|
| `docs/v3/v3-spec.md` | Everything that changes from v2: decisions, navigation, components, screens, rules, data, copy, checks |
| `docs/v3/v3-flow-rules.md` | The rules the stories trace to (R01–R12, NFRs, assumptions) |
| `docs/stories/v3/` | 16 user stories, one file each, plus `_index.md` with traceability and open questions |
| `docs/design/v3/index.html` | All 21 screens on one board. Each picture opens its HTML |
| `docs/design/v3/png/`, `screens/` | One PNG and one HTML per screen ID |
| `content/images/manifest-v3.csv` | 45 new image slots with ID, size and brief |

Build order:
1. Calendar recheck (spec §9).
2. Navigation and Home (US-12.1, US-02.1).
3. Today's times (US-01.1).
4. Star finder (US-03.1), then Find a good day (US-04.1, US-04.2).
5. My family (US-05.1, US-05.2, US-06.1).
6. Sankalpam (US-07.1, then the groups: US-08.1 to US-09.1).
7. Sharing (US-10.1, US-11.1).
