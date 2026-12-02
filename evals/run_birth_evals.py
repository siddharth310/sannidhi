#!/usr/bin/env python3
"""Compare birth_lookup.py with the purohit columns in tools/birth_fixtures.csv.

Does not change the engine or the expected values. A row whose ttd_* cells are
empty is SKIPPED. A mismatch within 10 arc-minutes of a nakṣatra or tithi
boundary is VERIFY. Any other mismatch is FAIL, and the process exits non-zero.
"""

from __future__ import annotations

import csv
import json
import sys
from datetime import datetime
from pathlib import Path
from zoneinfo import ZoneInfo

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))

from birth_lookup import (  # noqa: E402
    LookupError,
    ayanamsa,
    julian,
    lookup,
    sidereal_moon,
    tropical_sun,
    wrap,
)

FIXTURES = ROOT / "tools" / "birth_fixtures.csv"
MASTER = ROOT / "app" / "src" / "main" / "assets" / "content" / "master.json"
NAKSHATRA_SPAN = 360.0 / 27.0
TITHI_SPAN = 12.0
EDGE_ARCMIN = 10.0

# Engine field, accepted ttd column names (first header hit wins), master table.
FIELDS = (
    ("tithi_no", ("ttd_tithi_no", "ttd_tithi"), "tithis"),
    ("nakshatra_no", ("ttd_nakshatra_no", "ttd_nakshatra"), "nakshatras"),
    ("pada", ("ttd_pada",), None),
    ("rashi_moon", ("ttd_rashi_moon", "ttd_rashi_moon_no", "ttd_rashi"), "rashis"),
    ("rashi_sun", ("ttd_rashi_sun", "ttd_rashi_sun_no"), "rashis"),
)


def names_for(master: dict, table: str | None, number: int) -> set[str]:
    if table is None or table not in master:
        return set()
    found: set[str] = set()
    for row in master[table]:
        if row.get("n") != number:
            continue
        for key in ("id", "en"):
            if row.get(key):
                found.add(str(row[key]))
        name = row.get("name") or {}
        for key in ("sa", "iast", "te"):
            if name.get(key):
                found.add(str(name[key]))
    return found


def same(expected: str, number: int, names: set[str]) -> bool:
    text = expected.strip()
    if text.lstrip("-").isdigit():
        return int(text) == number
    return text in names


def near_edge(into_span: float, span: float) -> bool:
    into = into_span % span
    if into < 0:
        into += span
    return min(into, span - into) * 60.0 <= EDGE_ARCMIN


def near_boundary(local_datetime: str, tz: str) -> bool:
    local = datetime.strptime(local_datetime, "%Y-%m-%d %H:%M")
    utc = local.replace(tzinfo=ZoneInfo(tz)).astimezone(ZoneInfo("UTC"))
    jd = julian(utc.year, utc.month, utc.day, utc.hour, utc.minute, utc.second)
    moon = sidereal_moon(jd)
    sun = wrap(tropical_sun(jd) - ayanamsa(jd))
    elong = wrap(moon - sun)
    return near_edge(moon, NAKSHATRA_SPAN) or near_edge(elong, TITHI_SPAN)


def columns_for(header: list[str]) -> list[tuple[str, str, str | None]]:
    chosen = []
    for field, options, table in FIELDS:
        for name in options:
            if name in header:
                chosen.append((field, name, table))
                break
    return chosen


def engine_numbers(row: dict) -> dict[str, int]:
    return {
        "tithi_no": row["tithi"]["no"],
        "nakshatra_no": row["nakshatra"]["no"],
        "pada": row["nakshatra"]["pada"],
        "rashi_moon": row["rashi_moon_no"],
        "rashi_sun": row["rashi_sun_no"],
    }


def main() -> int:
    path = Path(sys.argv[1]) if len(sys.argv) > 1 else FIXTURES
    master = json.loads(MASTER.read_text(encoding="utf-8"))
    counts = {"PASS": 0, "FAIL": 0, "VERIFY": 0, "SKIPPED": 0}
    with path.open(newline="", encoding="utf-8") as handle:
        reader = csv.DictReader(handle)
        header = reader.fieldnames or []
        pairs = columns_for(list(header))
        if not pairs:
            print(f"FAIL  {path}  no ttd_* columns")
            return 1
        for case in reader:
            when = (case.get("local_datetime") or "").strip()
            tz = (case.get("tz") or "").strip()
            label = f"{when}  {tz}"
            filled = [(field, column, table, (case.get(column) or "").strip()) for field, column, table in pairs]
            if not any(value for _, _, _, value in filled):
                counts["SKIPPED"] += 1
                print(f"SKIPPED  {label}  ttd_* empty")
                try:
                    lookup(when, tz)
                except LookupError as exc:
                    print(f"         engine: {exc}")
                continue
            try:
                got = engine_numbers(lookup(when, tz))
            except LookupError as exc:
                counts["FAIL"] += 1
                print(f"FAIL  {label}  engine: {exc}")
                continue
            differ = []
            for field, _column, table, value in filled:
                if not value:
                    differ.append(f"{field} expected empty")
                    continue
                number = got[field]
                if not same(value, number, names_for(master, table, number)):
                    differ.append(f"{field} {number}!={value}")
            if not differ:
                counts["PASS"] += 1
                print(f"PASS  {label}")
                continue
            status = "VERIFY" if near_boundary(when, tz) else "FAIL"
            counts[status] += 1
            print(f"{status}  {label}  " + "; ".join(differ))
    print(
        "summary  "
        f"PASS {counts['PASS']}  FAIL {counts['FAIL']}  "
        f"VERIFY {counts['VERIFY']}  SKIPPED {counts['SKIPPED']}"
    )
    return 1 if counts["FAIL"] else 0


if __name__ == "__main__":
    raise SystemExit(main())
