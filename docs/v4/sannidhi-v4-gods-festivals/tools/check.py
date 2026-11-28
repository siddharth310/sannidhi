import yaml, re, os, glob, json
gods = yaml.safe_load(open("content/gods/gods.yaml"))["gods"]
sets = {s["id"]: s for s in yaml.safe_load(open("content/japam/sets.yaml"))["sets"]}
texts = {t["id"] for t in yaml.safe_load(open("content/texts/puja-texts.yaml"))["texts"]}
fest = {}
for p in glob.glob("content/festivals/*.md"):
    fm = open(p).read().split("---")[1]
    d = {}
    for line in fm.strip().splitlines():
        k, v = line.split(":", 1); d[k.strip()] = v.split("#")[0].strip()
    fest[d["id"]] = d
stories = set(re.findall(r"`([a-z]+\.story\.[a-z\-]+)`", "".join(open(p).read() for p in glob.glob("content/stories/outlines/*.md"))))
god_ids = {g["id"] for g in gods}
errs = []
for g in gods:
    for f in g["festivals"]:
        if f not in fest: errs.append(f"{g['id']}: festival {f} missing")
    for j in g["japam"]:
        if j not in sets: errs.append(f"{g['id']}: japam {j} missing")
        elif sets[j]["god"] != g["id"] and not j.startswith("vishnu."): errs.append(f"{g['id']}: japam {j} belongs to {sets[j]['god']}")
    for s in g["stories"]:
        if s not in stories: errs.append(f"{g['id']}: story {s} missing")
    if not os.path.exists(f"content/art/gods/{g['art']}.svg"): errs.append(f"{g['id']}: art missing")
for fid, d in fest.items():
    for g in json.loads(d["gods"]):
        if g not in god_ids: errs.append(f"{fid}: god {g} unknown")
    for k in json.loads(d["katha"]):
        if k not in stories: errs.append(f"{fid}: katha {k} missing")
    body = open(f"content/festivals/{fid}.md").read()
    for ref in re.findall(r"\| `([a-z\-\.]+)` \|", body):
        if ref not in sets and ref not in texts: errs.append(f"{fid}: text {ref} missing")
for s in sets.values():
    if s["god"] not in god_ids: errs.append(f"set {s['id']}: god unknown")
never = re.compile(r"\b(bad|avoid|inauspicious|danger|warning|unlucky|dosha|evil|curse[ds]?)\b", re.I)
for p in glob.glob("content/**/*.*", recursive=True) + glob.glob("docs/v4/*.md"):
    if p.endswith((".svg", ".csv")) or "v4-spec" in p: continue
    for i, line in enumerate(open(p), 1):
        m = never.search(line)
        if m: errs.append(f"never-word '{m.group(0)}' in {p}:{i}")
print("gods", len(gods), "· festivals", len(fest), "· sets", len(sets), "· stories", len(stories))
print("\n".join(errs) if errs else "all checks pass")
