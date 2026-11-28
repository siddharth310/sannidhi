"""Birth star and tithi lookup.

Same series as the on-phone engine in BirthMoon.kt (Lahiri linear ayanamsa).
Values are provisional until they are checked against a purohit panchangam.
The lookup keeps no person. A cache row is keyed only by the input.
"""
from __future__ import annotations

import argparse
import json
import math
import sqlite3
from datetime import datetime
from zoneinfo import ZoneInfo

ENGINE = "1.0.0"
TERMS = [
    (0, 0, 1, 0, 6288774),
    (2, 0, -1, 0, 1274027),
    (2, 0, 0, 0, 658314),
    (0, 0, 2, 0, 213618),
    (0, 1, 0, 0, -185116),
    (0, 0, 0, 2, -114332),
    (2, 0, -2, 0, 58793),
    (2, -1, -1, 0, 57066),
    (2, 0, 1, 0, 53322),
    (2, -1, 0, 0, 45758),
    (0, 1, -1, 0, -40923),
    (1, 0, 0, 0, -34720),
    (0, 1, 1, 0, -30383),
    (2, 0, 0, -2, 15327),
    (0, 0, 1, 2, -12528),
    (0, 0, 1, -2, 10980),
    (4, 0, -1, 0, 10675),
    (0, 0, 3, 0, 10034),
    (4, 0, -2, 0, 8548),
    (2, 1, -1, 0, -7888),
    (2, 1, 0, 0, -6766),
    (1, 0, -1, 0, -5163),
    (1, 1, 0, 0, 4987),
    (2, -1, 1, 0, 4036),
    (2, 0, 2, 0, 3994),
    (4, 0, 0, 0, 3861),
    (2, 0, -3, 0, 3665),
    (0, 1, -2, 0, -2689),
    (2, -1, -2, 0, -2602),
    (2, -2, -1, 0, 2390),
    (2, 0, 1, -2, 2236),
    (2, -2, 0, 0, -2120),
    (0, 1, 2, 0, -2069),
    (0, 2, 0, 0, 2048),
    (2, -2, -2, 0, -1773),
    (2, 0, -1, 2, -1595),
    (2, 0, 0, 2, 1215),
    (4, -1, -1, 0, -1110),
    (0, 0, 2, 2, -892),
    (3, 0, -1, 0, -810),
    (2, 1, 1, 0, 759),
    (4, -1, -2, 0, -713),
    (0, 2, -1, 0, -700),
    (2, 2, -1, 0, 691),
    (2, 1, -2, 0, 596),
    (2, -1, 0, -2, 549),
    (4, 0, 1, 0, 537),
    (0, 0, 4, 0, 520),
    (4, -1, 0, 0, -487),
    (1, 0, -2, 0, -399),
    (2, 1, 0, -2, 351),
    (0, 0, 2, -2, -340),
    (1, 1, 1, 0, 330),
    (3, 0, -2, 0, -323),
    (2, 2, 0, 0, 299),
    (1, 1, -1, 0, 294)
]

def wrap(degrees: float) -> float:
    x = degrees % 360.0
    return x + 360.0 if x < 0 else x

def julian(year: int, month: int, day: int, hour: int, minute: int, second: int) -> float:
    y, m = year, month
    d = day + (hour + minute / 60.0 + second / 3600.0) / 24.0
    if m <= 2:
        y -= 1
        m += 12
    a = y // 100
    b = 2 - a + a // 4
    return math.floor(365.25 * (y + 4716)) + math.floor(30.6001 * (m + 1)) + d + b - 1524.5

def ayanamsa(jd: float) -> float:
    years = (jd - 2451545.0) / 365.25
    return 23.853166 + years * (50.29 / 3600.0)

def tropical_sun(jd: float) -> float:
    t = (jd - 2451545.0) / 36525.0
    l0 = 280.46646 + 36000.76983 * t + 0.0003032 * t * t
    m = wrap(357.52911 + 35999.05029 * t - 0.0001537 * t * t)
    mr = math.radians(m)
    c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * math.sin(mr) + (0.019993 - 0.000101 * t) * math.sin(2 * mr) + 0.000289 * math.sin(3 * mr)
    return wrap(l0 + c)

def sidereal_moon(jd: float) -> float:
    t = (jd - 2451545.0) / 36525.0
    l = 218.3164477 + 481267.88123421 * t - 0.0015786 * t * t + t * t * t / 538841 - t * t * t * t / 65194000
    d = wrap(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t + t * t * t / 545868 - t * t * t * t / 113065000)
    m = wrap(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t + t * t * t / 24490000)
    mp = wrap(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t + t * t * t / 69699 - t * t * t * t / 14712000)
    f = wrap(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t - t * t * t / 3526000 + t * t * t * t / 863310000)
    dr, mr, mpr, fr = map(math.radians, (d, m, mp, f))
    total = 0.0
    for a, b, c, e, coeff in TERMS:
        total += coeff * math.sin(a * dr + b * mr + c * mpr + e * fr)
    return wrap(l + total / 1_000_000.0 - ayanamsa(jd))

class LookupError(Exception):
    def __init__(self, status: int, message: str):
        super().__init__(message)
        self.status = status

def lookup(local_datetime: str, tz: str, today: datetime | None = None) -> dict:
    try:
        local = datetime.strptime(local_datetime, "%Y-%m-%d %H:%M")
    except ValueError as exc:
        raise LookupError(400, "Use YYYY-MM-DD HH:MM") from exc
    if local.year < 1900:
        raise LookupError(400, "Use a date from 1900 onwards")
    now = today or datetime.now()
    if local.date() > now.date():
        raise LookupError(400, "Use a date up to today")
    try:
        zone = ZoneInfo(tz)
    except Exception as exc:
        raise LookupError(400, "Unknown time zone") from exc
    aware = local.replace(tzinfo=zone)
    utc = aware.astimezone(ZoneInfo("UTC"))
    jd = julian(utc.year, utc.month, utc.day, utc.hour, utc.minute, utc.second)
    ayan = ayanamsa(jd)
    moon = sidereal_moon(jd)
    sun = wrap(tropical_sun(jd) - ayan)
    elong = wrap(moon - sun)
    tithi = math.floor(elong / 12.0) % 30 + 1
    nak = math.floor(moon / (360.0 / 27.0)) % 27 + 1
    pada = math.floor((moon % (360.0 / 27.0)) / (360.0 / 108.0)) % 4 + 1
    rashi_moon = math.floor(moon / 30.0) % 12 + 1
    rashi_sun = math.floor(sun / 30.0) % 12 + 1
    return {
        "tithi": {"no": tithi},
        "nakshatra": {"no": nak, "pada": pada},
        "rashi_moon_no": rashi_moon,
        "rashi_sun_no": rashi_sun,
        "ayanamsa_deg": round(ayan, 6),
        "engine_version": ENGINE,
    }

def cache_put(path: str, local_datetime: str, tz: str, row: dict) -> None:
    key = f"{local_datetime}|{tz}|{ENGINE}"
    db = sqlite3.connect(path)
    db.execute(
        "CREATE TABLE IF NOT EXISTS birth_result (key TEXT PRIMARY KEY, tithi_no INTEGER, nakshatra_no INTEGER, pada INTEGER, rashi_moon INTEGER, rashi_sun INTEGER, ayanamsa_deg REAL, engine_version TEXT, computed_at TEXT)"
    )
    db.execute(
        "INSERT OR REPLACE INTO birth_result VALUES (?,?,?,?,?,?,?,?,?)",
        (key, row["tithi"]["no"], row["nakshatra"]["no"], row["nakshatra"]["pada"], row["rashi_moon_no"], row["rashi_sun_no"], row["ayanamsa_deg"], ENGINE, datetime.now().isoformat(timespec="seconds")),
    )
    db.commit()
    db.close()

def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("local_datetime")
    parser.add_argument("tz")
    parser.add_argument("--cache", default="")
    args = parser.parse_args()
    try:
        row = lookup(args.local_datetime, args.tz)
    except LookupError as exc:
        print(json.dumps({"error": str(exc), "status": exc.status}))
        raise SystemExit(exc.status)
    if args.cache:
        cache_put(args.cache, args.local_datetime, args.tz, row)
    print(json.dumps(row))

if __name__ == "__main__":
    main()
