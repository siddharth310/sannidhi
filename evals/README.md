# Birth lookup evals

`run_birth_evals.py` reads `tools/birth_fixtures.csv`, calls `tools/birth_lookup.py` for each row, and compares the engine with the purohit `ttd_*` cells. It does not change the engine or those cells.

Compared pairs, using whichever column name is in the file:

| Engine | Purohit column |
|---|---|
| tithi number | `ttd_tithi` or `ttd_tithi_no` |
| nakṣatra number | `ttd_nakshatra` or `ttd_nakshatra_no` |
| pāda | `ttd_pada` |
| Moon rāśi | `ttd_rashi_moon`, else `ttd_rashi` |
| Sun rāśi | `ttd_rashi_sun` or `ttd_rashi_sun_no`, only when that column exists |

A cell matches when it is the same integer, or the exact `id`, English, Sanskrit, IAST, or Telugu string already stored for that number in `master.json`. The current file has no sun-rāśi column, so the sun is not graded.

## How to run

From the repo root:

```bash
python3 evals/run_birth_evals.py
```

The process exits with status 1 when any row is `FAIL`. `VERIFY` and `SKIPPED` do not fail the run.

## How to add a case

Add one row to `tools/birth_fixtures.csv`. `local_datetime` is `YYYY-MM-DD HH:MM` in the given IANA zone. Leave `engine_*` as a record of what this engine produced. Fill `ttd_tithi`, `ttd_nakshatra`, `ttd_pada`, and `ttd_rashi` from the purohit or the TTD panchāṅgam. Copying the engine numbers into `ttd_*` is not a check.

## When a FAIL appears

Leave the engine and the `ttd_*` cells as they are. A `FAIL` means this engine and the panchāṅgam disagree by more than the boundary rule. Take that row back to the purohit before changing either side.

`VERIFY` means the numbers differ and the Moon is within 10 arc-minutes of a nakṣatra or tithi boundary, so the side of the boundary still has to be confirmed. `SKIPPED` means the `ttd_*` cells are empty, so there is nothing to compare yet.
