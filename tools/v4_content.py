"""v4 gods, festivals and japam. Reads the v4 package and writes JSON the app loads.

Sacred lines are copied only from sets whose text status is ready. Nothing is composed here.
"""
from __future__ import annotations

import csv
import datetime as dt
import glob
import json
import os
import shutil

import yaml

import panchanga as P

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
PACKAGE = os.path.join(ROOT, "docs", "v4", "sannidhi-v4-gods-festivals")
MASAS = {
    "chaitra": 1, "vaishakha": 2, "jyeshtha": 3, "ashadha": 4, "shravana": 5, "bhadrapada": 6,
    "ashvayuja": 7, "kartika": 8, "margashira": 9, "pushya": 10, "magha": 11, "phalguna": 12,
}
WEEKDAYS = {"monday": 0, "tuesday": 1, "wednesday": 2, "thursday": 3, "friday": 4, "saturday": 5, "sunday": 6}
# Telugu states use the book's te rule for Hanumat Jayanti. Other states use the default rule.
TELUGU_STATES = {"AP", "TS"}
BOOK_NEEDLES = (
    ("Ugadi", "ugadi"),
    ("Mahāśivarātri", "maha-shivaratri"),
    ("Makara Saṅkrānti", "makara-sankranti"),
    ("Bhogi", "makara-sankranti"),
    ("Kanuma", "makara-sankranti"),
    ("Vaikuṇṭha ekādaśī", "vaikuntha-ekadashi"),
    ("Subrahmaṇya ṣaṣṭhi", "subrahmanya-shashthi"),
)


def package_root() -> str:
    return PACKAGE


def load_gods() -> list[dict]:
    data = yaml.safe_load(open(os.path.join(PACKAGE, "content", "gods", "gods.yaml"), encoding="utf-8"))
    gods = []
    for index, god in enumerate(data["gods"], start=1):
        gods.append({
            "id": god["id"],
            "order": index,
            "names": god["names"],
            "also": god.get("also") or {},
            "art": f"art/gods/{god['art']}.svg",
            "companions": god.get("companions") or [],
            "tint": god["tint"],
            "scene": god.get("scene") or "",
            "festivals": god.get("festivals") or [],
            "japam": god.get("japam") or [],
            "stories": god.get("stories") or [],
        })
    return gods


def load_sets() -> list[dict]:
    data = yaml.safe_load(open(os.path.join(PACKAGE, "content", "japam", "sets.yaml"), encoding="utf-8"))
    sets = []
    for row in data["sets"]:
        item = {
            "id": row["id"],
            "god": row["god"],
            "title": row.get("title") or {},
            "kind": row["kind"],
            "unit": row["unit"],
            "text": row["text"],
            "voice": row.get("voice") or "",
        }
        if row["text"] == "ready":
            if row.get("sa"):
                item["sa"] = row["sa"]
            if row.get("te"):
                item["te"] = row["te"]
        sets.append(item)
    return sets


def load_puja_texts() -> list[dict]:
    data = yaml.safe_load(open(os.path.join(PACKAGE, "content", "texts", "puja-texts.yaml"), encoding="utf-8"))
    return [
        {"id": row["id"], "title": row.get("title") or {}, "text": row["text"], "voice": row.get("voice") or ""}
        for row in data["texts"]
    ]


def _front_matter(text: str) -> tuple[dict, str]:
    parts = text.split("---", 2)
    meta = yaml.safe_load(parts[1]) or {}
    body = parts[2] if len(parts) > 2 else ""
    return meta, body


def _bullets(block: str) -> list[str]:
    lines = []
    for raw in block.splitlines():
        line = raw.strip()
        if line.startswith("- "):
            lines.append(line[2:].strip())
        elif line[:2].rstrip(".").isdigit() and ". " in line:
            lines.append(line.split(". ", 1)[1].strip())
    return lines


def _table(block: str) -> list[list[str]]:
    rows = []
    for raw in block.splitlines():
        line = raw.strip()
        if not line.startswith("|") or set(line.replace("|", "").strip()) <= {"-", ":"}:
            continue
        cells = [cell.strip() for cell in line.strip("|").split("|")]
        if cells and cells[0] in {"#", "Item", "Names (region first in the app by the saved state)"}:
            continue
        rows.append(cells)
    return rows


def _section(body: str, heading: str) -> str:
    marker = f"### {heading}"
    if marker not in body:
        return ""
    rest = body.split(marker, 1)[1]
    for stop in ("\n### ", "\n## "):
        if stop in rest:
            rest = rest.split(stop, 1)[0]
    return rest.strip()


def load_festivals() -> list[dict]:
    festivals = []
    for path in sorted(glob.glob(os.path.join(PACKAGE, "content", "festivals", "*.md"))):
        meta, body = _front_matter(open(path, encoding="utf-8").read())
        during = body.split("## During", 1)[1].split("## Post", 1)[0] if "## During" in body else ""
        post = body.split("## Post", 1)[1] if "## Post" in body else ""
        steps = []
        for cells in _table(during):
            if len(cells) < 4:
                continue
            text_id = cells[3].strip("`").strip()
            steps.append({
                "n": int(cells[0]) if cells[0].isdigit() else len(steps) + 1,
                "title": cells[1],
                "what": cells[2],
                "text": None if text_id in {"", "—", "-"} else text_id,
            })
        samagri = []
        for cells in _table(_section(body, "Sāmagri")):
            samagri.append({
                "item": cells[0] if cells else "",
                "how_much": cells[1] if len(cells) > 1 else "",
                "instead": cells[2] if len(cells) > 2 else "",
            })
        naivedyam = []
        for cells in _table(_section(post, "Naivedyam")):
            naivedyam.append({"names": cells[0] if cells else "", "why": cells[1] if len(cells) > 1 else ""})
        window = meta.get("stage_window") or {}
        wish = meta.get("wish")
        festivals.append({
            "id": meta["id"],
            "title": meta.get("title") or {},
            "gods": meta.get("gods") or [],
            "kind": meta.get("kind") or "festival",
            "rule": meta.get("rule") or "",
            "pre_days": int(window.get("pre_days") or 0),
            "post_days": int(window.get("post_days") or 0),
            "tint": meta.get("tint") or ["#f6efdc", "#e7d7b8"],
            "wish": wish if isinstance(wish, dict) else None,
            "share_samagri": bool((meta.get("share") or {}).get("samagri")),
            "share_wish": bool((meta.get("share") or {}).get("wish")),
            "katha": meta.get("katha") or [],
            "why": [line.strip() for line in _section(body, "Why this day").splitlines() if line.strip() and not line.startswith("#")],
            "prepare": _bullets(_section(body, "Prepare")),
            "setup": _bullets(_section(body, "Setup")),
            "samagri": samagri,
            "steps": steps,
            "naivedyam": naivedyam,
            "after": _bullets(_section(post, "After the puja")),
            "other_homes": _bullets(_section(post, "In other homes")),
        })
    return festivals


def write_v4(out_dir: str) -> None:
    os.makedirs(os.path.join(out_dir, "art", "gods"), exist_ok=True)
    for src in glob.glob(os.path.join(PACKAGE, "content", "art", "gods", "*.svg")):
        shutil.copyfile(src, os.path.join(out_dir, "art", "gods", os.path.basename(src)))
    payload = {
        "gods.json": load_gods(),
        "festivals.json": load_festivals(),
        "japam.json": load_sets(),
        "puja-texts.json": load_puja_texts(),
    }
    for name, obj in payload.items():
        path = os.path.join(out_dir, name)
        with open(path, "w", encoding="utf-8") as handle:
            json.dump(obj, handle, ensure_ascii=False, separators=(",", ":"))
    print(f"v4 content: {len(payload['gods.json'])} gods, {len(payload['festivals.json'])} festivals, {len(payload['japam.json'])} sets")


def _forward(start: float, point: float) -> float:
    return (point - start) % 360.0


def _ingress(rashi: int, start: dt.date, end: dt.date) -> dt.date | None:
    """IST civil date when the sun enters sidereal rashi (0 = Meṣa … 8 = Dhanus, 9 = Makara)."""
    target = (rashi * 30.0) % 360.0
    day = start
    while day < end:
        opening = P.ist_midnight(day)
        closing = P.ist_midnight(day + dt.timedelta(days=1))
        begin = P.sun_sid(opening) % 360.0
        finish = P.sun_sid(closing) % 360.0
        span = _forward(begin, finish)
        need = _forward(begin, target)
        if 0 < need <= span + 1e-6:
            lo, hi = opening, closing
            while hi - lo > P.MINUTE / 3:
                mid = (lo + hi) / 2
                if _forward(begin, P.sun_sid(mid) % 360.0) < need:
                    lo = mid
                else:
                    hi = mid
            return P.to_ist(hi).date()
        day += dt.timedelta(days=1)
    return None


_SOLAR_CACHE: dict = {}


def solar_markers(start: dt.date, end: dt.date) -> dict[str, list[dt.date]]:
    key = (start, end)
    if key not in _SOLAR_CACHE:
        _SOLAR_CACHE[key] = {
            "dhanus": _ingresses(8, start, end),
            "makara": _ingresses(9, start, end),
            "vrischika": _ingresses(7, start, end),
        }
    return _SOLAR_CACHE[key]


def _ingresses(rashi: int, start: dt.date, end: dt.date) -> list[dt.date]:
    found = []
    cursor = start
    while cursor < end:
        hit = _ingress(rashi, cursor, end)
        if hit is None:
            break
        found.append(hit)
        cursor = hit + dt.timedelta(days=20)
    return found


def _book_dates() -> tuple[dict[str, set[dt.date]], tuple[dt.date, dt.date] | None]:
    path = os.path.join(ROOT, "content", "calendar", "ttd-observances-dec2026-apr2027.csv")
    if not os.path.isfile(path):
        return {}, None
    grouped: dict[str, set[dt.date]] = {}
    dhanu_start = None
    sankranti = None
    first = last = None
    with open(path, encoding="utf-8") as handle:
        for row in csv.DictReader(handle):
            day = dt.date.fromisoformat(row["date"])
            first = day if first is None else min(first, day)
            last = day if last is None else max(last, day)
            text = row["observance_as_printed"]
            if "Dhanurmāsam begins" in text:
                dhanu_start = day
            if "Makara Saṅkrānti" in text:
                sankranti = day
            for needle, festival_id in BOOK_NEEDLES:
                if needle in text:
                    grouped.setdefault(festival_id, set()).add(day)
    if dhanu_start and sankranti:
        day = dhanu_start
        while day < sankranti:
            grouped.setdefault("dhanurmasam", set()).add(day)
            day += dt.timedelta(days=1)
    span = (first, last) if first and last else None
    return grouped, span


def _rule_for(state: str, key: dict) -> dict:
    if "by_region" not in key:
        return key
    region = key["by_region"]
    if state in TELUGU_STATES and "te" in region:
        return region["te"]
    return region.get("default") or region["te"]


def _prevails(key: dict) -> str:
    name = key.get("prevails") or "sunrise"
    return "chandrodaya" if name == "moonrise" else name


def _tithi_rule(key: dict) -> tuple[str, int]:
    paksha = key.get("paksha") or "shukla"
    tithi = int(key["tithi"])
    if tithi == 30:
        return "krishna", 15
    return paksha, tithi


def festival_days(place: P.Place, days: dict, months: list, state: str, festival_id: str, key: dict, solar: dict) -> list[dt.date]:
    key = _rule_for(state, key)
    repeat = key.get("repeat") or ""
    if key.get("solar") == "dhanus" and "tithi" not in key:
        found = []
        for start in solar["dhanus"]:
            ends = [d for d in solar["makara"] if d > start]
            if not ends:
                continue
            day = start
            while day < ends[0]:
                if day in days:
                    found.append(day)
                day += dt.timedelta(days=1)
        return found
    if key.get("solar") == "makara_entry":
        found = []
        for sankranti in solar["makara"]:
            for offset, _name in ((-1, "bhogi"), (0, "sankranti"), (1, "kanuma")):
                day = sankranti + dt.timedelta(days=offset)
                if day in days:
                    found.append(day)
        return found
    if key.get("solar") == "vrischika_entry":
        length = int(key.get("days") or 41)
        found = []
        for start in solar["vrischika"]:
            for offset in range(length):
                day = start + dt.timedelta(days=offset)
                if day in days:
                    found.append(day)
        return found
    if key.get("solar") == "dhanus" and "tithi" in key:
        # Vaikuṇṭha: śukla ekādaśī that falls while the sun is in Dhanus.
        paksha, tithi = _tithi_rule(key)
        hits = P.resolve_observance(place, days, months, None, paksha, tithi, _prevails(key))
        kept = []
        for day in hits:
            for start in solar["dhanus"]:
                ends = [d for d in solar["makara"] if d > start]
                if ends and start <= day < ends[0]:
                    kept.append(day)
        return kept
    if "weekday" in key and key.get("before") == "purnima":
        masa = MASAS[key["masam"]]
        purnimas = P.resolve_observance(place, days, months, masa, "shukla", 15, "sunrise")
        wanted = WEEKDAYS[key["weekday"]]
        found = []
        for purnima in purnimas:
            day = purnima - dt.timedelta(days=1)
            while day.weekday() != wanted:
                day -= dt.timedelta(days=1)
            if day in days:
                found.append(day)
        return found
    if "weekday" in key:
        masa = MASAS[key["masam"]]
        wanted = WEEKDAYS[key["weekday"]]
        return sorted(day for day, row in days.items() if not row.adhika and row.masa == masa and day.weekday() == wanted)
    if "tithi_from" in key:
        masa = MASAS[key["masam"]]
        paksha = key.get("paksha") or "shukla"
        found = []
        for tithi in range(int(key["tithi_from"]), int(key["tithi_to"]) + 1):
            found.extend(P.resolve_observance(place, days, months, masa, paksha, tithi, "sunrise"))
        return sorted(set(found))
    if repeat == "any purnima or chosen day":
        return P.resolve_observance(place, days, months, None, "shukla", 15, "sunrise")
    if "tithi" not in key:
        return []
    masa = MASAS[key["masam"]] if key.get("masam") else None
    paksha, tithi = _tithi_rule(key)
    return P.resolve_observance(place, days, months, masa, paksha, tithi, _prevails(key))


def attach_festivals(place: P.Place, days: dict, months: list, state: str) -> None:
    """Write each festival id onto the civil days its rule selects. The book replaces a computed day it names."""
    if not days:
        return
    meta_path = os.path.join(PACKAGE, "content", "festivals")
    if not os.path.isdir(meta_path):
        return
    keys = {}
    for path in glob.glob(os.path.join(meta_path, "*.md")):
        meta, _body = _front_matter(open(path, encoding="utf-8").read())
        keys[meta["id"]] = meta.get("rule_key") or {}
    start, end = min(days), max(days)
    solar = solar_markers(start - dt.timedelta(days=5), end + dt.timedelta(days=5))
    book, span = _book_dates()
    for festival_id, key in keys.items():
        chosen = festival_days(place, days, months, state, festival_id, key, solar)
        if span and festival_id in book:
            lo, hi = span
            chosen = [day for day in chosen if day < lo or day > hi]
            chosen.extend(sorted(book[festival_id]))
        for day in sorted(set(chosen)):
            row = days.get(day)
            if row is not None and festival_id not in row.observances:
                row.observances.append(festival_id)
