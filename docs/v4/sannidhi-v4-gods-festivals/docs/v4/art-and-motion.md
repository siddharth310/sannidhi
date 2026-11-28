# Art and motion — soft tholu (v4, 15 Nov 2026)

One look across the whole app: Home, Puja, Calendar, Sankalpam, Shloka, Stories (Read and Watch), share images.
It replaces the earlier painted deity art and the bold vermilion side-view puppets.

## The files

`content/art/gods/<id>.svg` — 14 gods and Mūṣika:
ganesha, shiva, parvati, subrahmanya, venkateswara, satyanarayana, lakshmi, surya, rama, sita, hanuman, krishna,
durga, ayyappa, mushika.

- viewBox `-4 -16 208 280` (mushika `0 0 64 42`). The feet rest at **(100, 252)** (mushika (32, 40)) — the pivot,
  also stored as `data-pivot` on the root `<svg>`.
- Generated from `soft-tholu-chars.py`. Never edit an SVG by hand; ask for a redraw and regenerate.
- Android: import as vector assets (Compose `ImageVector` via the SVG importer, or render with a Compose SVG loader).
  iPhone (shared code): the same SVG files. Keep them as vectors — no PNG export except for share images.

## The look, in four rules

1. **Leather craft**: warm-brown cut line (#5a2e1a), ivory perforation dots along hems and crowns, small gold
   rivets at shoulders and elbows.
2. **Lamp-lit**: every god sits in a soft warm glow (radial, #fff4d6 → transparent) — drawn by the screen, not in
   the SVG, so its size can change.
3. **Scale**: gods are always smaller than houses, temples and mountains in the same scene. A god never fills the
   frame edge to edge except on the god card.
4. **Faces**: Gaṇeśa, Śiva and Krishna in the rounder child-like style; goddesses, Hanumān, Rāma, Veṅkaṭeśvara,
   Satyanārāyaṇa, Subrahmaṇya, Sūrya and Ayyappa in natural proportions with open eyes. Goddesses wear the saree
   nivi-style (pleats in front, pallu across the chest and over the left shoulder).

## Motion (keep it — it is part of the look)

| What | Motion | Loop | Start |
|---|---|---|---|
| Every god | rotate −1.6° ↔ +1.6° around the feet, rise 2 dp at the top of the sway; ease-in-out | 3.8 s, forever | each figure starts at a different point (offset 0–3 s) so two gods never move together |
| Mūṣika | rise 1.5 dp and tilt −2° | 1.9 s | own offset |
| Deepam flame | scale (0.92, 1.08) ↔ (1.05, 0.95) from the wick | 1.8 s | — |
| Ribbon, chips, hero art | one-shots from v3 (400 ms or less) | once | on open |

- All of it stops with the phone's reduce-motion setting (Android "Remove animations", iOS "Reduce Motion").
- Pause animations for figures that are off screen (lists).
- This replaces v3's "one loop per screen" rule for gods and lamps only.

## Where each figure appears (size = figure height)

| Place | Size | Backdrop |
|---|---|---|
| Puja god grid card (169 × 196) | 132–140 dp | god's `scene` + `tint` from gods.yaml, halo behind |
| God page hero (16:9) | 60% of hero height | god's scene, a temple or home beside the god |
| Festival hero (Home and Puja page) | 45–55% of hero height | festival `tint`, temple + deepams |
| Home sky header | 48–56 dp | village scene, house and temple taller than the god |
| Coming up row icon | 44 dp circle, head and shoulders | module tint |
| Story frame | per beat; never taller than the house/mountain in the scene | scene sets |
| Share image (1080 × 1350) | 40% of image height | festival tint |

## Still to draw

- **Jointed versions for Stories Watch mode.** The SVGs are single pieces. Watch mode moves arms and heads, so each
  god used in a story needs a jointed copy (same drawing, parts split at shoulder, elbow, neck). The
  character-builder skill is updated to make these in the soft style; Gaṇeśa first.
- Ketigadu and Bangarakka, redrawn in the soft style.
- Story characters listed in `gods.yaml → story_characters.to_draw`.
- Backdrop scenes named in `gods.yaml → scene` and in the story outlines.
