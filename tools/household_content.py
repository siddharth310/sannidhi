"""Copy the v3 household lists into assets. Lines are taken from the CSVs, not typed here."""

import csv
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def _rows(path):
    with open(path, newline="", encoding="utf-8") as handle:
        return list(csv.DictReader(handle))


def _split(value):
    return [part for part in (value or "").split("|") if part]


def write_household(out_dir, write_json):
    src = os.path.join(ROOT, "content")
    cats = _rows(os.path.join(src, "muhurtam", "categories.csv"))
    grouped = []
    by_id = {}
    for row in cats:
        bucket = by_id.get(row["category"])
        if bucket is None:
            bucket = {"id": row["category"], "items": []}
            by_id[row["category"]] = bucket
            grouped.append(bucket)
        entry = {
            "id": row["item"] or row["category"],
            "purpose_en": row["purpose_en"],
            "nakshatras": _split(row["nakshatras"]),
            "weekdays": _split(row["weekdays"]),
            "special": _split(row["special"]),
        }
        if row["item"]:
            bucket["items"].append(entry)
        else:
            bucket["purpose_en"] = row["purpose_en"]
            bucket["nakshatras"] = entry["nakshatras"]
            bucket["weekdays"] = entry["weekdays"]
            bucket["special"] = entry["special"]
    natures = [{"id": row["id"], "line_en": row["line_en"]} for row in _rows(os.path.join(src, "muhurtam", "natures.csv"))]
    tara = [
        {"n": int(row["n"]), "name_en": row["name_en"], "meaning_en": row["meaning_en"]}
        for row in _rows(os.path.join(src, "muhurtam", "tara.csv"))
    ]
    flags = {row["key"]: row["value"] for row in _rows(os.path.join(src, "muhurtam", "flags.csv"))}
    wednesday = str(flags.get("wednesday_abhijit_buyable", "false")).strip().lower() == "true"
    write_json(os.path.join(out_dir, "muhurtam.json"), {
        "status": "draft",
        "wednesday_abhijit_buyable": wednesday,
        "categories": grouped,
        "natures": natures,
        "tara": tara,
    })
    kept = []
    for row in _rows(os.path.join(src, "calendar", "kept-aside-weekday.csv")):
        kept.append({
            "weekday": row["weekday"],
            "rahu_part": int(row["rahu_part"]),
            "yamagandam_part": int(row["yamagandam_part"]),
            "gulika_part": int(row["gulika_part"]),
            "durmuhurtam": int(row["durmuhurtam"]),
            "confirm": row.get("confirm", ""),
        })
    write_json(os.path.join(out_dir, "calendar", "kept-aside-weekday.json"), kept)
    wishes = _rows(os.path.join(src, "family", "wishes.csv"))
    dishes = _rows(os.path.join(src, "family", "dishes.csv"))
    acts = _rows(os.path.join(src, "family", "acts.csv"))
    write_json(os.path.join(out_dir, "family.json"), {
        "wishes": wishes,
        "dishes": dishes,
        "acts": acts,
    })
