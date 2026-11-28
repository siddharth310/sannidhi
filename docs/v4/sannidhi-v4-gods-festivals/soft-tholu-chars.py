"""Soft-tholu character sprites for the Sannidhi style test.

Each character is drawn in a 200 x 260 box, feet resting near y = 252, centred on x = 100.
Leather cues used everywhere: warm-brown cut line, ivory perforation dots (light through
leather), small gold rivets at the joints. Faces follow the current Stories look: closed,
smiling eyes, rosy cheeks, tilak.
"""
import math

INK = "#5a2e1a"
IVORY = "#fff7e8"
GOLD = "#e3aa3c"
GOLD_DK = "#b98222"
RED = "#b8323a"
MAROON = "#7b1f2b"
GREEN = "#3f8a5c"
GREEN_LT = "#6fb07f"
CHEEK = "#f4a3a0"

SW = 2.2


def P(d, fill, sw=SW, extra=""):
    return f'<path d="{d}" fill="{fill}" stroke="{INK}" stroke-width="{sw}" stroke-linejoin="round" stroke-linecap="round" {extra}/>'


def L(d, color, w, extra=""):
    return f'<path d="{d}" fill="none" stroke="{color}" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round" {extra}/>'


def C(cx, cy, r, fill, sw=SW, extra=""):
    s = f'stroke="{INK}" stroke-width="{sw}"' if sw else 'stroke="none"'
    return f'<circle cx="{cx:.1f}" cy="{cy:.1f}" r="{r}" fill="{fill}" {s} {extra}/>'


def E(cx, cy, rx, ry, fill, sw=SW, extra=""):
    s = f'stroke="{INK}" stroke-width="{sw}"' if sw else 'stroke="none"'
    return f'<ellipse cx="{cx}" cy="{cy}" rx="{rx}" ry="{ry}" fill="{fill}" {s} {extra}/>'


def _poly_points(pts, n):
    seg = [math.dist(pts[i], pts[i + 1]) for i in range(len(pts) - 1)]
    tot = sum(seg)
    out = []
    for k in range(n):
        t = tot * (k + 0.5) / n
        for i, s in enumerate(seg):
            if t <= s or i == len(seg) - 1:
                f = t / s if s else 0
                a, b = pts[i], pts[i + 1]
                out.append((a[0] + (b[0] - a[0]) * f, a[1] + (b[1] - a[1]) * f))
                break
            t -= s
    return out


def dots(pts, n, r=1.2, fill=IVORY):
    return "".join(C(x, y, r, fill, 0) for x, y in _poly_points(pts, n))


def dots_arc(cx, cy, rx, ry, a0, a1, n, r=1.2, fill=IVORY):
    out = []
    for k in range(n):
        a = math.radians(a0 + (a1 - a0) * (k + 0.5) / n)
        out.append(C(cx + rx * math.cos(a), cy + ry * math.sin(a), r, fill, 0))
    return "".join(out)


def rivet(x, y, r=2.6):
    return C(x, y, r, GOLD, 1.4) + C(x, y, 0.9, INK, 0)


def face(cx, cy, skin_dk, tilak="dot", smile=True, cheek=CHEEK):
    """Closed happy eyes, cheeks, small smile."""
    s = ""
    s += L(f"M {cx-15},{cy-1} q 5,-6 10,0", INK, 2.2)
    s += L(f"M {cx+5},{cy-1} q 5,-6 10,0", INK, 2.2)
    s += C(cx - 19, cy + 7, 4.2, cheek, 0, 'opacity="0.75"')
    s += C(cx + 19, cy + 7, 4.2, cheek, 0, 'opacity="0.75"')
    if smile:
        s += L(f"M {cx-5},{cy+11} q 5,5 10,0", INK, 2)
    if tilak == "dot":
        s += C(cx, cy - 12, 2.4, RED, 0)
    elif tilak == "namam":
        s += L(f"M {cx-3},{cy-8} l 0,-12 M {cx+3},{cy-8} l 0,-12", IVORY, 2.2)
        s += L(f"M {cx},{cy-8} l 0,-13", RED, 1.8)
    elif tilak == "vibhuti":
        for dy in (-18, -14, -10):
            s += L(f"M {cx-10},{cy+dy} l 20,0", IVORY, 1.8)
        s += C(cx, cy - 14, 1.8, RED, 0)
    elif tilak == "sindoor":
        s += L(f"M {cx},{cy-8} l 0,-12", "#e9893a", 3)
    return s


def palm(x, y, rot, fill, size=1.0):
    return (f'<g transform="translate({x} {y}) rotate({rot}) scale({size})">'
            + P("M -6,4 C -8,-6 -7,-14 -4,-18 C -2,-21 1,-20 1,-17 C 2,-21 6,-21 6,-17 "
                "C 8,-20 11,-19 11,-15 C 13,-16 15,-14 14,-11 C 13,-4 10,1 7,4 C 2,8 -4,8 -6,4 Z", fill, 1.8)
            + C(3, -6, 1.6, RED, 0) + "</g>")


def crown_kiritam(cx, top, base, w, gems=True):
    """Tall temple crown with perforated bands."""
    s = P(f"M {cx-w/2},{base} L {cx+w/2},{base} L {cx+w*0.36},{base-(base-top)*0.45} "
          f"L {cx+w*0.2},{top+8} L {cx},{top} L {cx-w*0.2},{top+8} L {cx-w*0.36},{base-(base-top)*0.45} Z", GOLD)
    s += L(f"M {cx-w/2+2},{base-4} L {cx+w/2-2},{base-4}", RED, 4)
    s += dots([(cx - w / 2 + 4, base - 4), (cx + w / 2 - 4, base - 4)], 7, 1.1)
    mid = base - (base - top) * 0.45
    s += L(f"M {cx-w*0.34},{mid} L {cx+w*0.34},{mid}", INK, 1.2, 'opacity="0.6"')
    s += dots([(cx - w * 0.3, mid + 5), (cx + w * 0.3, mid + 5)], 5, 1.1)
    if gems:
        s += C(cx, base - (base - top) * 0.3, 3, RED, 1.2)
    s += C(cx, top - 3, 3, GOLD, 1.4)
    return s




def trishul(x, top, base):
    """Three-pronged trishul: shaft x, prongs from top, shaft to base."""
    neck = top + 30
    s = L(f"M {x},{base} L {x},{neck}", "#8a5a2b", 3)
    prongs = (f"M {x},{neck} L {x},{top} "
              f"M {x},{neck} C {x-11},{neck} {x-13},{neck-10} {x-12},{top+8} "
              f"M {x},{neck} C {x+11},{neck} {x+13},{neck-10} {x+12},{top+8}")
    s += L(prongs, INK, 5.2) + L(prongs, "#d7dde4", 2.8)
    for px, py in ((x, top), (x - 12, top + 8), (x + 12, top + 8)):
        s += P(f"M {px-3.5},{py+3} L {px},{py-6} L {px+3.5},{py+3} Z", "#d7dde4", 1.4)
    s += L(f"M {x-8},{neck+2} L {x+8},{neck+2}", GOLD, 3.4)
    return s

# ---------------------------------------------------------------- Gaṇeśa
def ganesha():
    sk, skd, ear = "#f3c49b", "#dfa679", "#f2a7a0"
    s = ""
    # legs
    s += P("M 82,214 L 80,244 Q 90,250 96,244 L 96,214 Z", sk)
    s += P("M 104,214 L 104,244 Q 112,250 120,244 L 118,214 Z", sk)
    s += E(87, 247, 11, 5, skd) + E(113, 247, 11, 5, skd)
    # dhoti
    s += P("M 64,184 Q 100,174 136,184 L 132,222 Q 100,230 68,222 Z", "#f2c34e")
    s += L("M 69,219 Q 100,228 131,219", GREEN, 5)
    s += dots([(70, 216), (100, 224), (130, 216)], 11)
    s += P("M 64,184 Q 100,174 136,184 L 136,192 Q 100,182 64,192 Z", RED, 1.8)
    s += dots([(67, 188), (100, 180), (133, 188)], 10)
    # belly / torso
    s += P("M 62,150 C 58,190 80,196 100,196 C 120,196 142,190 138,150 C 134,124 118,118 100,118 C 82,118 66,124 62,150 Z", sk)
    s += L("M 74,128 Q 98,160 128,186", IVORY, 3)
    s += dots([(76, 128), (100, 162), (126, 184)], 8, 0.9, INK)
    # arms
    s += P("M 66,134 C 52,128 44,112 46,98 L 56,96 C 58,108 64,118 74,124 Z", sk)
    s += palm(50, 96, -8, sk, 1.05)
    s += P("M 134,134 C 146,142 150,154 148,162 L 138,162 C 138,156 134,148 128,142 Z", sk)
    s += P("M 140,168 C 134,160 136,150 144,146 C 152,150 154,160 148,168 Z", IVORY, 1.8)  # modak
    for dx in (-3, 0, 3):
        s += L(f"M 144,147 Q {144+dx*1.6},157 {144+dx},167", INK, 0.9, 'opacity="0.7"')
    s += rivet(68, 128) + rivet(132, 136)
    # ears
    s += P("M 66,70 C 40,62 30,84 34,104 C 38,120 54,124 68,110 Z", sk)
    s += P("M 64,78 C 46,74 40,90 43,102 C 46,112 56,114 64,104 Z", ear, 1.4)
    s += P("M 134,70 C 160,62 170,84 166,104 C 162,120 146,124 132,110 Z", sk)
    s += P("M 136,78 C 154,74 160,90 157,102 C 154,112 144,114 136,104 Z", ear, 1.4)
    s += dots_arc(50, 92, 15, 26, 110, 250, 7, 1.1)
    s += dots_arc(150, 92, 15, 26, -70, 70, 7, 1.1)
    # head
    s += C(100, 88, 33, sk)
    # trunk
    s += P("M 92,100 C 90,118 92,134 100,142 C 106,148 116,146 118,138 C 116,134 110,136 106,134 "
           "C 102,128 104,116 108,100 Z", sk)
    for y in (108, 116, 124):
        s += L(f"M 94,{y} q 6,2 12,0", skd, 1.4)
    s += P("M 112,104 q 8,4 12,0 q -6,8 -14,4 Z", IVORY, 1.4)  # tusk
    s += face(100, 86, skd, tilak="dot", smile=False)
    s += crown_kiritam(100, 18, 62, 46)
    s += L("M 120,46 q 8,-4 10,-12", IVORY, 2.4)  # crescent
    return s


# ---------------------------------------------------------------- Śiva
def shiva():
    sk, skd = "#9db7da", "#7e9cc6"
    s = ""
    # legs and feet
    s += P("M 84,212 L 82,244 L 96,244 L 96,212 Z", sk) + P("M 104,212 L 104,244 L 118,244 L 116,212 Z", sk)
    s += E(88, 247, 11, 5, skd) + E(112, 247, 11, 5, skd)
    # tiger-skin cloth (ochre with cut stripes)
    s += P("M 68,176 L 132,176 L 136,220 Q 100,228 64,220 Z", "#e7a24a")
    for x in (76, 92, 108, 124):
        s += L(f"M {x},182 q 4,8 -2,16", "#8a4a1c", 2.4)
    s += dots([(68, 216), (100, 224), (132, 216)], 11)
    # torso
    s += P("M 70,176 C 66,148 72,124 100,120 C 128,124 134,148 130,176 Z", sk)
    # rudraksha
    s += dots([(80, 128), (100, 150), (120, 128)], 11, 2.2, "#7a3e1e")
    # snake
    s += L("M 76,126 Q 100,142 124,126", GREEN_LT, 4.5)
    s += L("M 76,126 Q 100,142 124,126", INK, 0.8, 'stroke-dasharray="1 5"')
    s += P("M 124,126 q 6,-6 4,-12 q 6,2 4,10 Z", GREEN_LT, 1.4)
    # left arm: abhaya
    s += P("M 72,130 C 58,128 50,114 52,100 L 62,100 C 62,110 68,118 76,122 Z", sk)
    s += palm(56, 99, -6, sk, 1.05)
    # right arm holding trishul
    s += P("M 128,130 C 140,134 146,146 146,156 L 136,158 C 136,150 132,142 126,138 Z", sk)
    s += trishul(148, 30, 236)
    s += P("M 142,76 l 12,0 l -3,-6 l 3,-6 l -12,0 l 3,6 Z", "#c98a4b", 1.4)  # ḍamaru
    s += C(141, 158, 6, sk)
    s += rivet(74, 126) + rivet(126, 132)
    # hair locks
    s += P("M 68,84 C 60,110 62,140 70,150 L 78,146 C 72,130 74,106 80,90 Z", "#2b1a14", 1.6)
    s += P("M 132,84 C 140,110 138,140 130,150 L 122,146 C 128,130 126,106 120,90 Z", "#2b1a14", 1.6)
    # head
    s += C(100, 86, 31, sk)
    s += P("M 70,80 C 72,58 88,50 100,50 C 112,50 128,58 130,80 C 120,70 108,66 100,66 C 92,66 80,70 70,80 Z", "#2b1a14", 1.6)
    # jaṭā bun + band + Gaṅgā + moon
    s += P("M 84,52 C 82,30 94,18 100,18 C 106,18 118,30 116,52 Z", "#2b1a14", 1.6)
    s += L("M 85,46 L 115,46", GOLD, 3.5)
    s += dots([(86, 46), (114, 46)], 6, 1)
    s += L("M 100,20 q 6,-8 0,-14 q -6,-6 2,-12", "#7cc0e8", 2.6)
    s += P("M 112,26 q 10,4 8,16 q -2,-10 -10,-12 Z", IVORY, 1.2)
    s += face(100, 88, skd, tilak="vibhuti", smile=True)
    return s


# ---------------------------------------------------------------- Lakṣmī
def lakshmi():
    sk, skd = "#f0bf95", "#d99c6e"
    sari, sari_dk = "#e8798f", "#c95670"
    s = ""
    # back arms holding lotuses (raised)
    s += P("M 72,128 C 58,118 52,100 54,84 L 62,84 C 62,98 68,110 78,118 Z", sk)
    s += P("M 128,128 C 142,118 148,100 146,84 L 138,84 C 138,98 132,110 122,118 Z", sk)
    for x in (58, 142):
        s += P(f"M {x},84 C {x-10},74 {x-8},62 {x},56 C {x+8},62 {x+10},74 {x},84 Z", "#f4a3b4", 1.6)
        s += P(f"M {x},80 C {x-4},74 {x-3},66 {x},62 C {x+3},66 {x+4},74 {x},80 Z", "#fbd2da", 1)
    # sari skirt
    s += P("M 70,172 C 64,200 60,224 62,236 Q 100,246 138,236 C 140,224 136,200 130,172 Z", sari)
    s += L("M 64,232 Q 100,242 136,232", GOLD, 5)
    s += dots([(66, 230), (100, 240), (134, 230)], 12)
    s += L("M 100,176 L 104,236", sari_dk, 1.6)
    # lotus seat in front of the hem
    for x, r in ((58, -40), (130, 40), (72, -22), (116, 22), (94, -6), (106, 6)):
        s += f'<g transform="rotate({r} {x} 254)">' + P(f"M {x},256 C {x-11},246 {x-9},234 {x},226 C {x+9},234 {x+11},246 {x},256 Z", "#f4a3b4", 1.6) + "</g>"
    s += P("M 52,250 Q 100,266 148,250 Q 140,258 100,259 Q 60,258 52,250 Z", "#7fb58a", 1.6)
    s += dots([(60, 254), (100, 260), (140, 254)], 9, 1.1)
    # blouse + torso
    s += P("M 74,174 C 70,150 76,126 100,122 C 124,126 130,150 126,174 Z", sk)
    s += P("M 76,136 C 84,128 116,128 124,136 L 122,150 C 112,146 88,146 78,150 Z", GREEN, 1.8)
    # pallu
    s += P("M 78,130 C 96,150 112,166 128,176 L 120,180 C 104,170 88,156 74,140 Z", sari, 1.8)
    s += dots([(80, 134), (102, 156), (124, 176)], 8)
    # front arms: abhaya + coins
    s += P("M 76,150 C 66,156 62,166 64,174 L 74,174 C 74,168 78,162 82,158 Z", sk)
    s += palm(66, 176, 180, sk, 0.95)
    for i, (x, y) in enumerate(((60, 196), (64, 208), (58, 218))):
        s += C(x, y, 3.6, GOLD, 1.2)
    s += P("M 124,150 C 134,156 138,164 136,172 L 126,172 C 126,166 122,160 118,158 Z", sk)
    s += palm(134, 172, 0, sk, 0.95)
    s += rivet(76, 132) + rivet(124, 132)
    # necklace
    s += L("M 84,128 Q 100,142 116,128", GOLD, 2.6)
    s += C(100, 138, 2.6, RED, 1)
    # hair
    s += P("M 66,92 C 64,120 70,140 78,146 L 84,140 C 78,126 76,108 78,94 Z", "#2b1a14", 1.6)
    s += P("M 134,92 C 136,120 130,140 122,146 L 116,140 C 122,126 124,108 122,94 Z", "#2b1a14", 1.6)
    # head
    s += C(100, 88, 30, sk)
    s += P("M 70,86 C 70,64 86,56 100,56 C 114,56 130,64 130,86 C 122,76 112,72 100,72 C 88,72 78,76 70,86 Z", "#2b1a14", 1.6)
    # earrings
    s += C(70, 98, 3.4, GOLD, 1.2) + C(130, 98, 3.4, GOLD, 1.2)
    s += face(100, 90, skd, tilak="dot")
    s += crown_kiritam(100, 22, 64, 40)
    return s


# ---------------------------------------------------------------- Krishna
def krishna():
    sk, skd = "#6f93cd", "#5a7db8"
    s = ""
    s += P("M 84,212 L 82,244 L 96,244 L 96,212 Z", sk) + P("M 104,212 L 104,244 L 118,244 L 116,212 Z", sk)
    s += E(88, 247, 11, 5, skd) + E(112, 247, 11, 5, skd)
    for x in (88, 112):
        s += dots([(x - 8, 240), (x + 8, 240)], 4, 1.4, GOLD)  # anklets
    # pītāmbara
    s += P("M 68,176 L 132,176 L 134,222 Q 100,230 66,222 Z", "#f2c642")
    s += L("M 68,218 Q 100,228 132,218", RED, 4)
    s += dots([(70, 214), (100, 222), (130, 214)], 11)
    s += P("M 96,180 L 104,180 L 108,232 L 92,232 Z", "#f2c642", 1.6)
    # torso
    s += P("M 70,176 C 66,148 72,124 100,120 C 128,124 134,148 130,176 Z", sk)
    # vaijayanti garland
    s += L("M 76,126 Q 100,176 124,126", GREEN, 3)
    for x, y in _poly_points([(78, 130), (100, 168), (122, 130)], 9):
        s += C(x, y, 2.4, ("#f28aa0", "#f6d14c", IVORY)[int(x) % 3], 0.8)
    # arms rise to the flute
    for d in ("M 76,134 C 84,146 104,132 116,116", "M 125,134 C 134,132 140,126 140,120"):
        s += L(d, INK, 11.5) + L(d, sk, 7.5)
    s += rivet(76, 130) + rivet(124, 130)
    # head
    s += C(100, 86, 31, sk)
    s += P("M 70,84 C 70,60 86,52 100,52 C 114,52 130,60 130,84 C 120,72 110,68 100,68 C 90,68 80,72 70,84 Z", "#1f1410", 1.6)
    s += P("M 70,84 C 64,96 66,108 72,112 L 76,100 Z", "#1f1410", 1.4)
    s += P("M 130,84 C 136,96 134,108 128,112 L 124,100 Z", "#1f1410", 1.4)
    # crown band + peacock feather
    s += P("M 76,60 L 124,60 L 120,40 L 110,48 L 100,34 L 90,48 L 80,40 Z", GOLD)
    s += dots([(80, 56), (120, 56)], 6, 1.1)
    s += C(100, 50, 2.6, RED, 1)
    s += L("M 112,44 Q 120,24 128,10", "#2f6b4f", 2)
    s += E(128, 12, 7, 10, "#2f8f6a", 1.4, 'transform="rotate(25 128 12)"')
    s += E(128, 12, 4, 6, "#2a5fa8", 0, 'transform="rotate(25 128 12)"')
    s += C(128, 12, 2, "#1d2f55", 0)
    s += face(100, 88, skd, tilak="namam", smile=False)
    # flute held to the lips, sloping to his right
    s += P("M 100,102 L 162,118 L 160,124 L 98,108 Z", "#b7793f", 1.6)
    s += L("M 150,115 L 152,122", GOLD, 2.4)
    s += dots([(114, 107), (142, 114)], 4, 1.3, INK)
    s += C(118, 112, 6.5, sk) + C(140, 118, 6.5, sk)
    return s


# ---------------------------------------------------------------- Hanumān
def hanuman():
    fur, furd, muz = "#d98a4c", "#b96e35", "#f4cfa2"
    s = ""
    # tail behind
    s += L("M 64,206 C 30,196 26,150 40,120 C 48,104 60,106 58,118", INK, 9)
    s += L("M 64,206 C 30,196 26,150 40,120 C 48,104 60,106 58,118", fur, 6)
    s += C(58, 118, 4, furd, 1.4)
    s += P("M 84,212 L 82,244 L 96,244 L 96,212 Z", fur) + P("M 104,212 L 104,244 L 118,244 L 116,212 Z", fur)
    s += E(88, 247, 11, 5, furd) + E(112, 247, 11, 5, furd)
    # dhoti saffron
    s += P("M 68,176 L 132,176 L 134,222 Q 100,230 66,222 Z", "#ee8a3a")
    s += L("M 68,218 Q 100,228 132,218", RED, 4)
    s += dots([(70, 214), (100, 222), (130, 214)], 11)
    # torso
    s += P("M 70,176 C 66,148 72,124 100,120 C 128,124 134,148 130,176 Z", fur)
    s += P("M 84,140 C 84,130 116,130 116,140 C 116,160 84,160 84,140 Z", muz, 1.4)
    s += L("M 76,126 Q 100,168 128,176", IVORY, 2.6)
    # gada over the right shoulder
    s += L("M 128,164 L 150,64", "#9a6a2e", 4)
    s += C(152, 56, 15, GOLD)
    s += dots_arc(152, 56, 10, 10, 0, 360, 10, 1.2)
    s += C(152, 56, 3, RED, 1)
    s += C(128, 166, 6, fur)
    # left hand on chest (devotion)
    s += P("M 72,128 C 62,138 66,152 84,152 L 86,144 C 78,144 76,138 80,132 Z", fur)
    s += palm(92, 150, 70, muz, 1.0)
    s += rivet(74, 128) + rivet(126, 130)
    # head
    s += C(100, 86, 30, fur)
    s += C(70, 88, 8, fur) + C(70, 88, 4.5, muz, 0)
    s += C(130, 88, 8, fur) + C(130, 88, 4.5, muz, 0)
    s += P("M 80,86 C 80,74 92,72 100,76 C 108,72 120,74 120,86 C 120,90 116,92 112,92 C 106,92 104,90 100,90 C 96,90 94,92 88,92 C 84,92 80,90 80,86 Z", muz, 1.4)
    s += P("M 84,96 C 84,90 116,90 116,96 C 118,110 110,116 100,116 C 90,116 82,110 84,96 Z", muz, 1.6)
    s += L("M 86,83 q 5,-5 10,0 M 104,83 q 5,-5 10,0", INK, 2.2)
    s += C(97, 99, 1.3, INK, 0) + C(103, 99, 1.3, INK, 0)
    s += L("M 93,106 q 7,6 14,0", INK, 2)
    s += C(80, 98, 3.6, CHEEK, 0, 'opacity="0.7"') + C(120, 98, 3.6, CHEEK, 0, 'opacity="0.7"')
    s += L("M 100,74 l 0,-12", "#e9893a", 3)
    s += P("M 78,60 L 122,60 L 118,40 L 100,30 L 82,40 Z", GOLD)
    s += dots([(82, 56), (118, 56)], 6, 1.1)
    s += C(100, 46, 2.6, RED, 1)
    return s


# ---------------------------------------------------------------- Durgā
def durga():
    sk, skd = "#eab58c", "#cf9367"
    sari = "#c73a3f"
    s = ""
    # back arms: trishul + lotus
    s += P("M 72,130 C 56,120 48,102 50,88 L 58,88 C 58,102 66,114 78,120 Z", sk)
    s += trishul(54, 28, 240)
    s += C(54, 88, 6, sk)
    s += P("M 128,130 C 144,120 152,102 150,88 L 142,88 C 142,102 134,114 122,120 Z", sk)
    s += P("M 146,86 C 136,76 138,64 146,58 C 154,64 156,76 146,86 Z", "#f4a3b4", 1.6)
    # sari
    s += P("M 70,172 C 64,200 60,224 62,240 Q 100,250 138,240 C 140,224 136,200 130,172 Z", sari)
    s += L("M 64,236 Q 100,246 136,236", GOLD, 5)
    s += dots([(66, 234), (100, 244), (134, 234)], 12)
    s += P("M 74,174 C 70,150 76,126 100,122 C 124,126 130,150 126,174 Z", sk)
    s += P("M 76,136 C 84,128 116,128 124,136 L 122,150 C 112,146 88,146 78,150 Z", GOLD, 1.8)
    s += dots([(80, 142), (120, 142)], 7, 1.1, RED)
    s += P("M 78,130 C 96,150 112,166 128,176 L 120,180 C 104,170 88,156 74,140 Z", sari, 1.8)
    s += dots([(80, 134), (102, 156), (124, 176)], 8)
    # front arms: abhaya + conch
    s += P("M 76,150 C 66,156 62,166 64,174 L 74,174 C 74,168 78,162 82,158 Z", sk)
    s += palm(66, 176, 180, sk, 0.95)
    s += P("M 124,150 C 134,156 138,164 136,172 L 126,172 C 126,166 122,160 118,158 Z", sk)
    s += P("M 128,184 C 122,176 126,166 134,164 C 144,166 146,178 138,186 Z", IVORY, 1.6)
    s += L("M 130,172 q 6,2 8,8", INK, 1)
    s += rivet(76, 132) + rivet(124, 132) + rivet(74, 124, 2.2) + rivet(126, 124, 2.2)
    s += L("M 84,128 Q 100,142 116,128", GOLD, 2.6) + C(100, 138, 2.6, GREEN, 1)
    # hair + head
    s += P("M 66,92 C 62,124 68,146 78,152 L 84,144 C 78,128 76,108 78,94 Z", "#2b1a14", 1.6)
    s += P("M 134,92 C 138,124 132,146 122,152 L 116,144 C 122,128 124,108 122,94 Z", "#2b1a14", 1.6)
    s += C(100, 88, 30, sk)
    s += P("M 70,86 C 70,64 86,56 100,56 C 114,56 130,64 130,86 C 122,76 112,72 100,72 C 88,72 78,76 70,86 Z", "#2b1a14", 1.6)
    s += C(70, 98, 3.4, GOLD, 1.2) + C(130, 98, 3.4, GOLD, 1.2)
    s += face(100, 90, skd, tilak="dot")
    s += C(100, 76, 0, RED, 0)
    s += crown_kiritam(100, 14, 64, 44)
    return s


def mushika():
    """Small mouse, 60 x 40 box, feet at y 38."""
    s = E(30, 26, 20, 12, "#9a8f86", 1.8)
    s += C(48, 20, 9, "#9a8f86", 1.8)
    s += C(46, 11, 4, "#f2a7a0", 1.2)
    s += C(52, 19, 1.4, INK, 0) + C(57, 22, 1.6, "#e77f8f", 0)
    s += L("M 10,28 C 2,26 0,18 6,14", INK, 1.6)
    s += E(22, 37, 5, 2, "#7a6f66", 1) + E(38, 37, 5, 2, "#7a6f66", 1)
    s += L("M 18,22 Q 30,16 42,22", RED, 3)
    return s


CHARACTERS = {
    "ganesha": ganesha, "shiva": shiva, "lakshmi": lakshmi,
    "krishna": krishna, "hanuman": hanuman, "durga": durga,
}


def symbol_defs():
    out = []
    for cid, fn in CHARACTERS.items():
        out.append(f'<symbol id="ch-{cid}" viewBox="0 0 200 260" overflow="visible">{fn()}</symbol>')
    out.append(f'<symbol id="ch-mushika" viewBox="0 0 64 42" overflow="visible">{mushika()}</symbol>')
    return "".join(out)


if __name__ == "__main__":
    # Character sheet for a quick visual check
    cells = []
    for i, cid in enumerate(CHARACTERS):
        x = 20 + i * 210
        cells.append(f'<circle cx="{x+100}" cy="130" r="95" fill="url(#glow)"/>'
                     f'<use href="#ch-{cid}" x="{x}" y="0" width="200" height="260"/>')
    svg = (f'<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" '
           f'width="1300" height="300" viewBox="0 0 1300 300">'
           f'<defs><radialGradient id="glow"><stop offset="0" stop-color="#fff3d6"/><stop offset="1" stop-color="#fff3d6" stop-opacity="0"/></radialGradient>'
           f'{symbol_defs()}</defs><rect width="1300" height="300" fill="#dfe9ea"/>{"".join(cells)}</svg>')
    open("/home/claude/style/sheet.svg", "w").write(svg)


# ================================================================ v2: natural-proportion figures
# Goddesses and Hanumān (15 Nov 2026): closer to life — head about 1/6 of the height, open eyes,
# sarees draped nivi-style (pleats in front, pallu across the chest and over the left shoulder).

def arm(pts, skin, w=8.0):
    d = "M " + " L ".join(f"{x},{y}" for x, y in pts)
    d = "M {},{} ".format(*pts[0]) + " ".join(
        f"Q {pts[i][0]},{pts[i][1]} {(pts[i][0]+pts[i+1][0])/2},{(pts[i][1]+pts[i+1][1])/2}" for i in range(1, len(pts) - 1)
    ) + " L {},{}".format(*pts[-1])
    return L(d, INK, w + 2.6) + L(d, skin, w)


def bangles(x, y, n=2, dx=0, dy=-3):
    return "".join(L(f"M {x-3.6+i*dx},{y+i*dy} l 7.2,0", GOLD, 2.2) for i in range(n))


def open_face(cx, cy, skin, mood="gentle", tilak="bindu"):
    s = ""
    for ex in (cx - 7, cx + 7):
        s += P(f"M {ex-4.6},{cy} Q {ex},{cy-3.8} {ex+4.6},{cy} Q {ex},{cy+3} {ex-4.6},{cy} Z", "#fffdf7", 1.1)
        s += C(ex + 0.3, cy - 0.2, 2.1, "#2b1a14", 0) + C(ex + 1, cy - 1, 0.6, "#ffffff", 0)
        wing = 1 if ex > cx else -1
        s += L(f"M {ex+4.6*wing},{cy} l {1.8*wing},-1", INK, 1.1)
    if mood == "strong":
        s += L(f"M {cx-12},{cy-6} Q {cx-8},{cy-8.5} {cx-3},{cy-6.5} M {cx+3},{cy-6.5} Q {cx+8},{cy-8.5} {cx+12},{cy-6}", "#2b1a14", 1.7)
    else:
        s += L(f"M {cx-11.5},{cy-5.5} Q {cx-7},{cy-8.5} {cx-3},{cy-6} M {cx+3},{cy-6} Q {cx+7},{cy-8.5} {cx+11.5},{cy-5.5}", "#2b1a14", 1.4)
    s += L(f"M {cx},{cy+2} q -1.4,4 0.8,5", INK, 1.0, 'opacity="0.7"')
    s += P(f"M {cx-4.2},{cy+10} Q {cx},{cy+13.4} {cx+4.2},{cy+10} Q {cx},{cy+11.4} {cx-4.2},{cy+10} Z", "#c2475a", 0.9)
    s += C(cx - 10, cy + 6, 3, CHEEK, 0, 'opacity="0.45"') + C(cx + 10, cy + 6, 3, CHEEK, 0, 'opacity="0.45"')
    if tilak == "bindu":
        s += C(cx, cy - 9, 1.8, RED, 0)
    elif tilak == "kumkum":
        s += L(f"M {cx},{cy-6.5} l 0,-6", RED, 2.2) + C(cx, cy - 13.5, 1.4, GOLD, 0)
    elif tilak == "sindoor":
        s += L(f"M {cx},{cy-6} l 0,-9", "#e9893a", 3)
    return s


def jhumka(x, y):
    return (C(x, y, 1.6, GOLD, 0.8) + P(f"M {x-3.2},{y+6} Q {x},{y+1.5} {x+3.2},{y+6} Z", GOLD, 0.9)
            + dots([(x - 2.6, y + 6.6), (x + 2.6, y + 6.6)], 3, 0.7, GOLD))


def goddess_base(skin, sari, sari_dk, blouse, border=GOLD, loose_hair=False):
    """Returns (back, front) layers of a standing goddess in a nivi-draped saree.
    back = hair + pallu fall behind the left shoulder; front = skirt, pleats, blouse, belt, pallu band.
    Origin: head centre (100, 52), feet at y 248."""
    hair = "#24140d"
    back = ""
    if loose_hair:
        back += P("M 82,44 C 70,80 66,130 72,170 Q 100,182 128,170 C 134,130 130,80 118,44 Z", hair, 1.6)
    else:
        back += P("M 84,48 C 78,70 78,98 84,116 L 116,116 C 122,98 122,70 116,48 Z", hair, 1.6)
        back += P("M 96,112 C 94,140 98,170 100,196 C 102,170 106,140 104,112 Z", hair, 1.4)  # braid
        back += dots([(100, 120), (100, 190)], 7, 1.1, "#f6d3d8")
    # pallu falling behind the left shoulder (viewer's left)
    back += P("M 76,88 C 64,112 58,156 60,204 L 76,200 C 74,156 78,116 88,92 Z", sari_dk)
    back += L("M 62,202 L 75,198", border, 3.6)
    front = ""
    # skirt + pleats
    front += P("M 81,140 C 74,180 66,218 63,245 Q 100,253 137,245 C 134,218 126,180 119,140 Z", sari)
    front += P("M 95,142 L 105,142 L 114,247 Q 100,250 86,247 Z", sari_dk, 1.4)
    for x0, x1 in ((97, 90), (100, 96), (103, 104), (106, 110)):
        front += L(f"M {x0},146 L {x1},244", INK, 0.8, 'opacity="0.55"')
    front += L("M 65,240 Q 100,249 135,240", border, 5)
    front += dots([(67, 239), (100, 247), (133, 239)], 13, 1.1)
    # feet with anklets
    for fx in (91, 109):
        front += E(fx, 249, 7.5, 3.6, skin, 1.4)
        front += dots([(fx - 6, 246.5), (fx + 6, 246.5)], 4, 1.1, GOLD)
    # midriff + blouse
    front += P("M 82,116 C 82,126 82,134 81,142 L 119,142 C 118,134 118,126 118,116 Z", skin, 1.6)
    front += P("M 74,90 C 78,82 122,82 126,90 L 124,106 L 119,118 C 110,121 90,121 81,118 L 76,106 Z", blouse)
    front += L("M 81,117 Q 100,121 119,117", border, 2.4)
    # vaddanam (waist belt)
    front += P("M 80,137 Q 100,143 120,137 L 120,145 Q 100,151 80,145 Z", GOLD, 1.4)
    front += dots([(83, 141), (100, 146), (117, 141)], 7, 1.0, RED)
    front += C(100, 146, 3, RED, 1)
    # pallu band across the chest to the left shoulder
    front += P("M 116,148 C 104,126 92,104 76,90 L 86,82 C 100,98 112,118 125,140 Z", sari)
    front += L("M 116,148 C 104,126 92,104 76,90", border, 2.6) + L("M 125,140 C 112,118 100,98 86,82", border, 2.6)
    front += dots([(112, 138), (96, 112), (84, 92)], 8, 1.0)
    return back, front


def goddess_head(skin, mood, tilak, crown_h=36, loose_hair=False):
    hair = "#24140d"
    s = P("M 95,66 L 95,80 L 105,80 L 105,66 Z", skin, 1.4)
    s += L("M 88,80 Q 100,92 112,80", GOLD, 2.6) + L("M 86,82 Q 100,100 114,82", GOLD, 2.2)
    s += C(100, 92, 2.4, RED, 1.0) + C(100, 98.5, 2, GREEN, 0.9)
    s += E(100, 52, 16.5, 19.5, skin, 1.8)
    s += P("M 83.5,50 C 83,36 92,30 100,30 C 108,30 117,36 116.5,50 C 112,42 106,39 100,40 C 94,39 88,42 83.5,50 Z", hair, 1.4)
    s += L("M 100,30 L 100,40", "#c2475a", 1.2)
    s += jhumka(83, 57) + jhumka(117, 57)
    s += open_face(100, 54, skin, mood, tilak)
    s += crown_kiritam(100, 34 - crown_h, 38, 30)
    return s


def lakshmi():
    sk = "#efbf96"
    sari, sari_dk, blouse = "#e7728c", "#c9506c", "#3f8a5c"
    back, front = goddess_base(sk, sari, sari_dk, blouse)
    s = ""
    # lotus seat behind the feet
    for x, r in ((56, -44), (144, 44), (68, -26), (132, 26), (84, -10), (116, 10), (100, 0)):
        s += f'<g transform="rotate({r} {x} 256)">' + P(f"M {x},258 C {x-11},248 {x-9},236 {x},228 C {x+9},236 {x+11},248 {x},258 Z", "#f4a3b4", 1.5) + "</g>"
    s += back
    # rear arms raised, holding lotuses
    s += arm([(80, 92), (60, 88), (54, 62)], sk, 6.5) + arm([(120, 92), (140, 88), (146, 62)], sk, 6.5)
    for x in (54, 146):
        s += P(f"M {x},62 C {x-10},52 {x-8},40 {x},34 C {x+8},40 {x+10},52 {x},62 Z", "#f4a3b4", 1.5)
        s += P(f"M {x},58 C {x-4},52 {x-3},44 {x},40 C {x+3},44 {x+4},52 {x},58 Z", "#fbd2da", 0.9)
        s += L(f"M {x},62 L {x},70", "#5c8a3a", 2)
    s += front
    s += P("M 50,252 Q 100,266 150,252 Q 142,260 100,261 Q 58,260 50,252 Z", "#7fb58a", 1.5)
    s += dots([(58, 256), (100, 262), (142, 256)], 9, 1.0)
    # front arms: abhaya (viewer left), varada with coins (viewer right)
    s += arm([(77, 94), (68, 126), (62, 108)], sk, 6.8) + bangles(62, 114)
    s += palm(61, 104, -12, sk, 0.72)
    s += arm([(123, 94), (130, 126), (134, 152)], sk, 6.8) + bangles(134, 146)
    s += palm(135, 158, 175, sk, 0.72)
    for x, y in ((134, 172), (138, 184), (132, 196), (137, 207)):
        s += C(x, y, 3.2, GOLD, 1.1)
    s += rivet(78, 96, 2.2) + rivet(122, 96, 2.2)
    s += goddess_head(sk, "gentle", "bindu")
    return s


def durga():
    sk = "#e9b48a"
    sari, sari_dk, blouse = "#c8353d", "#a5262f", "#d9a441"
    back, front = goddess_base(sk, sari, sari_dk, blouse, loose_hair=True)
    s = back
    # six rear arms fanned, each holding an āyudham
    rear = [((82, 92), (62, 76), (50, 50), "chakra"), ((80, 96), (56, 92), (36, 80), "sword"), ((80, 100), (58, 112), (42, 118), "conch"),
            ((118, 92), (134, 74), (140, 46), "lotus"), ((120, 96), (146, 90), (170, 80), "bell"), ((120, 100), (146, 114), (166, 122), "bow")]
    for sh, el, hd, item in rear:
        s += arm([sh, el, hd], sk, 5.6) + C(hd[0], hd[1], 3.8, sk, 1.4)
        x, y = hd
        if item == "chakra":
            s += C(x, y - 10, 8, GOLD, 1.4) + C(x, y - 10, 3.5, "#fff1c9", 1) + dots_arc(x, y - 10, 6, 6, 0, 360, 8, 0.9, RED)
        elif item == "sword":
            s += P(f"M {x-2},{y-4} L {x-6},{y-34} L {x-1},{y-40} L {x+2},{y-6} Z", "#d7dde4", 1.3) + L(f"M {x-7},{y-4} l 10,1", GOLD, 3)
        elif item == "conch":
            s += P(f"M {x-10},{y-2} C {x-12},{y-12} {x-2},{y-14} {x+2},{y-6} C {x+2},{y} {x-6},{y+4} {x-10},{y-2} Z", IVORY, 1.3)
        elif item == "lotus":
            s += P(f"M {x},{y-4} C {x-8},{y-12} {x-6},{y-22} {x},{y-26} C {x+6},{y-22} {x+8},{y-12} {x},{y-4} Z", "#f4a3b4", 1.3)
        elif item == "bell":
            s += P(f"M {x+2},{y-4} C {x+2},{y-16} {x+14},{y-16} {x+14},{y-4} Z", GOLD, 1.3) + C(x + 8, y - 2, 1.6, GOLD, 0.8)
        elif item == "bow":
            s += L(f"M {x+4},{y-26} Q {x+16},{y} {x+4},{y+26}", "#8a5a2b", 2.6) + L(f"M {x+4},{y-26} L {x+4},{y+26}", "#e9dcc0", 0.9)
    s += front
    # trishul planted on viewer right, held by the front left hand
    s += trishul(158, 30, 250)
    s += arm([(123, 94), (136, 124), (156, 136)], sk, 6.8) + bangles(150, 133, 2, 1.6, -1.2)
    s += C(157, 137, 5, sk, 1.4)
    # front right hand: abhaya
    s += arm([(77, 94), (68, 126), (62, 108)], sk, 6.8) + bangles(62, 114)
    s += palm(61, 104, -12, sk, 0.72)
    s += rivet(78, 96, 2.2) + rivet(122, 96, 2.2)
    s += goddess_head(sk, "strong", "kumkum", crown_h=40, loose_hair=True)
    return s


def hanuman():
    fur, furd, face = "#d6874a", "#b56c34", "#f1cd9c"
    s = ""
    # tail rising behind, curling over the head
    tail = "M 86,168 C 50,164 36,130 42,96 C 48,62 30,44 18,52 C 10,58 16,68 24,64"
    s += L(tail, INK, 8.6) + L(tail, fur, 6) + C(24, 64, 3.4, furd, 1.2)
    # legs and dhoti
    s += P("M 84,206 L 82,244 L 96,244 L 96,206 Z", fur) + P("M 104,206 L 104,244 L 118,244 L 116,206 Z", fur)
    s += E(88, 248, 9, 4, furd) + E(112, 248, 9, 4, furd)
    s += dots([(81, 240), (95, 240)], 4, 1.2, GOLD) + dots([(105, 240), (119, 240)], 4, 1.2, GOLD)
    s += P("M 76,150 L 124,150 L 130,212 Q 100,220 70,212 Z", "#ee8a3a")
    s += P("M 95,154 L 105,154 L 108,216 L 92,216 Z", "#d9752a", 1.3)
    s += L("M 72,208 Q 100,217 128,208", RED, 4) + dots([(74, 206), (100, 214), (126, 206)], 10, 1.0)
    s += P("M 76,146 Q 100,152 124,146 L 124,154 Q 100,160 76,154 Z", GOLD, 1.4) + dots([(80, 151), (120, 151)], 7, 1.0, RED)
    # broad torso
    s += P("M 68,92 C 70,84 130,84 132,92 C 132,112 126,134 122,148 Q 100,154 78,148 C 74,134 68,112 68,92 Z", fur)
    s += L("M 84,108 Q 92,114 100,110 Q 108,114 116,108", furd, 1.6)
    s += L("M 100,114 L 100,142 M 92,126 q 8,3 16,0 M 93,136 q 7,2 14,0", furd, 1.2, 'opacity="0.8"')
    s += L("M 78,92 Q 100,124 122,148", IVORY, 2.4)
    s += dots([(84, 92), (100, 104), (116, 92)], 9, 1.9, "#7a3e1e")
    # right arm (viewer right) holds the gada on the shoulder
    s += L("M 136,128 L 152,48", "#9a6a2e", 4.2)
    s += C(154, 40, 13, GOLD) + dots_arc(154, 40, 9, 9, 0, 360, 10, 1.1) + C(154, 40, 2.6, RED, 1)
    s += arm([(126, 96), (140, 118), (138, 132)], fur, 9) + L("M 130,104 l 8,5", GOLD, 3)
    s += C(137, 132, 6.2, fur, 1.6) + bangles(137, 124, 2)
    # left arm: hand on the heart
    s += arm([(74, 96), (66, 122), (90, 120)], fur, 9) + L("M 68,104 l 7,4", GOLD, 3)
    s += palm(94, 118, 80, face, 0.8)
    s += rivet(74, 96, 2.4) + rivet(126, 96, 2.4)
    # head: human head shape, vanara face with the strong jaw (hanu)
    s += P("M 94,70 L 94,84 L 106,84 L 106,70 Z", fur, 1.4)
    s += C(81, 52, 6, fur, 1.6) + C(81, 52, 3, face, 0)
    s += C(119, 52, 6, fur, 1.6) + C(119, 52, 3, face, 0)
    s += E(100, 50, 18, 20, fur, 1.8)
    s += P("M 100,42 C 94,35 84,37 85,47 C 85,53 86,57 87,60 C 86,72 92,79 100,79 C 108,79 114,72 113,60 C 114,57 115,53 115,47 C 116,37 106,35 100,42 Z", face, 1.4)
    s += L("M 89,60 Q 100,64.5 111,60", furd, 1.0, 'opacity="0.8"')
    for ex in (93, 107):
        s += P(f"M {ex-4},{51} Q {ex},{47.2} {ex+4},{51} Q {ex},{53.6} {ex-4},{51} Z", "#fffdf7", 1.0) + C(ex + 0.3, 50.8, 1.8, "#2b1a14", 0) + C(ex + 0.9, 50.2, 0.5, "#ffffff", 0)
    s += L("M 88.5,46 Q 93,43.5 97.5,45.5 M 102.5,45.5 Q 107,43.5 111.5,46", furd, 1.7)
    s += C(97.5, 63, 1.1, INK, 0) + C(102.5, 63, 1.1, INK, 0)
    s += L("M 92,69 Q 100,74.5 108,69", INK, 1.6)
    s += C(88, 65, 2.8, CHEEK, 0, 'opacity="0.45"') + C(112, 65, 2.8, CHEEK, 0, 'opacity="0.45"')
    s += L("M 100,40 l 0,-8", "#e9893a", 3)
    s += crown_kiritam(100, 2, 34, 28)
    return s


CHARACTERS.update({"lakshmi": lakshmi, "durga": durga, "hanuman": hanuman})


def hanuman():
    """v3: heroic human body, vanara face, big gada (15 Nov 2026)."""
    skin, shade, fur, face = "#dc8f57", "#b8693a", "#b8622f", "#f2cf9e"
    s = ""
    tail = "M 82,170 C 48,170 30,140 34,104 C 38,70 22,52 12,60 C 5,66 10,76 18,72"
    s += L(tail, INK, 8.6) + L(tail, skin, 6) + C(18, 72, 3.4, fur, 1.2)
    # muscular legs below a knee-length dhoti
    s += P("M 82,196 C 78,214 80,232 84,244 L 96,244 C 98,230 98,212 96,196 Z", skin)
    s += P("M 104,196 C 102,212 102,230 104,244 L 116,244 C 120,232 122,214 118,196 Z", skin)
    s += L("M 84,206 q 4,12 2,24 M 116,206 q -4,12 -2,24", shade, 1.3)
    s += E(89, 248, 9, 4, shade) + E(111, 248, 9, 4, shade)
    s += dots([(82, 241), (96, 241)], 4, 1.3, GOLD) + dots([(104, 241), (118, 241)], 4, 1.3, GOLD)
    s += P("M 78,150 L 122,150 L 128,204 Q 100,210 72,204 Z", "#ee8a3a")
    s += P("M 94,152 L 106,152 L 110,210 L 90,210 Z", "#d9752a", 1.3)
    s += L("M 74,200 Q 100,208 126,200", RED, 4) + dots([(76, 198), (100, 206), (124, 198)], 10, 1.0)
    s += P("M 78,146 Q 100,152 122,146 L 122,155 Q 100,161 78,155 Z", GOLD, 1.4) + dots([(82, 151), (118, 151)], 7, 1.0, RED)
    # V-shaped torso
    s += P("M 62,92 C 62,84 78,80 100,80 C 122,80 138,84 138,92 C 140,108 132,122 124,132 C 120,138 119,144 118,150 "
           "L 82,150 C 81,144 80,138 76,132 C 68,122 60,108 62,92 Z", skin)
    s += L("M 74,104 Q 87,116 99,108 M 101,108 Q 113,116 126,104", shade, 1.8)
    s += L("M 100,110 L 100,146", shade, 1.2)
    for y in (122, 132, 141):
        s += L(f"M 91,{y} q 4.5,2 9,0 M 100,{y} q 4.5,2 9,0", shade, 1.1, 'opacity="0.85"')
    s += L("M 76,92 Q 100,128 120,150", IVORY, 2.4)
    s += L("M 82,86 Q 100,100 118,86", GOLD, 3) + C(100, 95, 3, RED, 1.1)
    # deltoids
    s += E(66, 96, 12, 11, skin, 1.8) + E(134, 96, 12, 11, skin, 1.8)
    # left arm (viewer left): hand on the heart
    s += P("M 56,100 C 50,112 52,126 60,132 C 66,134 70,128 70,120 C 72,112 70,104 66,98 Z", skin)  # bicep
    s += L("M 58,108 q 6,6 10,2", shade, 1.2)
    s += L("M 52,104 l 12,-2", GOLD, 3.6)
    s += arm([(62, 128), (78, 126), (94, 114)], skin, 9.5) + bangles(80, 125, 2, 1.8, 0)
    s += palm(97, 112, 78, skin, 0.9)
    # right arm (viewer right) grips the gada
    s += P("M 144,100 C 150,112 148,126 140,132 C 134,134 130,128 130,120 C 128,112 130,104 134,98 Z", skin)
    s += L("M 142,108 q -6,6 -10,2", shade, 1.2)
    s += L("M 136,102 l 12,2", GOLD, 3.6)
    # gada: long gold shaft over the shoulder, big ridged head
    s += L("M 136,176 L 166,46", INK, 7.4) + L("M 136,176 L 166,46", "#d9a441", 5)
    for t in (0.2, 0.45, 0.7):
        x, y = 136 + 30 * t, 176 - 130 * t
        s += L(f"M {x-5},{y+1} l 10,2.4", "#9a6a2e", 2.2)
    s += E(169, 34, 18, 21, GOLD, 2)
    for dx in (-10, -4, 2, 8):
        s += L(f"M {169+dx},{16+abs(dx)*0.4} Q {170+dx*1.3},34 {169+dx},{52-abs(dx)*0.4}", GOLD_DK, 1.3)
    s += L("M 152,40 Q 169,46 186,40", RED, 3) + dots([(154, 41), (184, 41)], 6, 1.0)
    s += P("M 164,14 L 169,2 L 174,14 Z", GOLD, 1.4) + P("M 162,54 L 176,54 L 172,60 L 166,60 Z", GOLD, 1.4)
    s += arm([(138, 128), (146, 140), (148, 126)], skin, 9.5)
    s += E(147, 122, 7.5, 6.5, skin, 1.6) + bangles(146, 134, 2, 0.6, -2.4)
    s += rivet(66, 96, 2.4) + rivet(134, 96, 2.4)
    # head: fur ring around a vanara face with the strong jaw
    s += P("M 93,66 L 93,82 L 107,82 L 107,66 Z", skin, 1.4)
    s += E(100, 50, 19, 21, fur, 1.8)
    s += C(81, 54, 5, fur, 1.5) + C(119, 54, 5, fur, 1.5)
    s += C(81, 60, 2.6, GOLD, 1) + C(119, 60, 2.6, GOLD, 1)
    s += P("M 100,40 C 94,33 84,36 85,46 C 85,52 86,56 87,59 C 86,71 92,78 100,78 C 108,78 114,71 113,59 "
           "C 114,56 115,52 115,46 C 116,36 106,33 100,40 Z", face, 1.4)
    s += P("M 88,60 C 88,70 94,76 100,76 C 106,76 112,70 112,60 C 106,64 94,64 88,60 Z", "#f6dcb2", 1.1)
    for ex in (93, 107):
        s += P(f"M {ex-4},50 Q {ex},46.2 {ex+4},50 Q {ex},52.6 {ex-4},50 Z", "#fffdf7", 1.0)
        s += C(ex + 0.3, 49.8, 1.8, "#2b1a14", 0) + C(ex + 0.9, 49.2, 0.5, "#ffffff", 0)
    s += L("M 88,44.5 Q 93,42 97.5,44 M 102.5,44 Q 107,42 112,44.5", "#7a3e1e", 1.9)
    s += C(97.5, 62, 1.1, INK, 0) + C(102.5, 62, 1.1, INK, 0)
    s += L("M 93,68 Q 100,72.5 107,68", INK, 1.6)
    s += L("M 100,38 l 0,-8", "#e9893a", 3)
    s += crown_kiritam(100, 0, 34, 30)
    return s


CHARACTERS["hanuman"] = hanuman


# ================================================================ v3: remaining gods (15 Nov 2026)


HAIR = "#24140d"


def male_face(cx, cy, skin, tilak="namam", mustache=False):
    s = ""
    for ex in (cx - 7, cx + 7):
        s += P(f"M {ex-4.4},{cy} Q {ex},{cy-3.6} {ex+4.4},{cy} Q {ex},{cy+2.8} {ex-4.4},{cy} Z", "#fffdf7", 1.1)
        s += C(ex + 0.3, cy - 0.2, 2.0, "#2b1a14", 0) + C(ex + 0.9, cy - 0.9, 0.55, "#ffffff", 0)
    s += L(f"M {cx-11.5},{cy-5.5} Q {cx-7},{cy-8} {cx-3},{cy-6} M {cx+3},{cy-6} Q {cx+7},{cy-8} {cx+11.5},{cy-5.5}", "#2b1a14", 1.6)
    s += L(f"M {cx},{cy+2} q -1.4,4 0.8,5", INK, 1.0, 'opacity="0.7"')
    if mustache:
        s += P(f"M {cx-6},{cy+9} Q {cx},{cy+6.5} {cx+6},{cy+9} Q {cx},{cy+8.4} {cx-6},{cy+9} Z", HAIR, 0.8)
    s += L(f"M {cx-4},{cy+11} Q {cx},{cy+13.6} {cx+4},{cy+11}", INK, 1.5)
    s += C(cx - 10, cy + 6, 2.8, CHEEK, 0, 'opacity="0.4"') + C(cx + 10, cy + 6, 2.8, CHEEK, 0, 'opacity="0.4"')
    if tilak == "namam":
        s += L(f"M {cx-3.2},{cy-6} L {cx-3.2},{cy-15} M {cx+3.2},{cy-6} L {cx+3.2},{cy-15}", IVORY, 2.2)
        s += L(f"M {cx},{cy-6} L {cx},{cy-16}", RED, 1.8)
    elif tilak == "big_namam":  # Venkaṭeśvara: the broad namam that veils the eyes
        s += P(f"M {cx-11},{cy-18} L {cx-6},{cy-18} L {cx-3},{cy+3} L {cx-7},{cy+3} Z", IVORY, 1.0)
        s += P(f"M {cx+11},{cy-18} L {cx+6},{cy-18} L {cx+3},{cy+3} L {cx+7},{cy+3} Z", IVORY, 1.0)
        s += P(f"M {cx-1.6},{cy-18} L {cx+1.6},{cy-18} L {cx+1.2},{cy+2} L {cx-1.2},{cy+2} Z", "#e0662f", 0.8)
        s += P(f"M {cx-7},{cy+3} Q {cx},{cy+7} {cx+7},{cy+3} L {cx+3},{cy+3} Q {cx},{cy+5} {cx-3},{cy+3} Z", IVORY, 0.9)
    elif tilak == "vibhuti":
        for dy in (-15, -12, -9):
            s += L(f"M {cx-8},{cy+dy} l 16,0", IVORY, 1.6)
        s += C(cx, cy - 12, 1.7, RED, 0)
    elif tilak == "chandan":
        s += L(f"M {cx-6},{cy-10} l 12,0", "#f0c98a", 3) + C(cx, cy - 10, 1.6, RED, 0)
    elif tilak == "dot":
        s += C(cx, cy - 9, 1.8, RED, 0)
    return s


def hero_body(skin, shade, dhoti, dhoti_dk, border=GOLD, upper="#f2c642"):
    """Standing male deity, natural proportions, lighter build than Hanumān. Returns (legs, torso)."""
    legs = ""
    legs += P("M 80,150 C 76,190 74,224 72,244 Q 100,250 128,244 C 126,224 124,190 120,150 Z", dhoti)
    legs += P("M 94,152 L 106,152 L 112,246 Q 100,249 88,246 Z", dhoti_dk, 1.3)
    for x0, x1 in ((97, 91), (100, 97), (103, 103), (106, 109)):
        legs += L(f"M {x0},156 L {x1},242", INK, 0.8, 'opacity="0.5"')
    legs += L("M 74,239 Q 100,247 126,239", border, 4.6) + dots([(76, 238), (100, 245), (124, 238)], 12, 1.0)
    for fx in (90, 110):
        legs += E(fx, 248, 8, 3.8, skin, 1.4) + dots([(fx - 6, 245), (fx + 6, 245)], 4, 1.1, GOLD)
    torso = ""
    torso += P("M 68,92 C 68,85 82,81 100,81 C 118,81 132,85 132,92 C 133,108 127,122 122,134 C 120,140 120,146 120,150 "
               "L 80,150 C 80,146 80,140 78,134 C 73,122 67,108 68,92 Z", skin)
    torso += L("M 78,106 Q 89,114 99,109 M 101,109 Q 111,114 122,106", shade, 1.4)
    torso += L("M 100,112 L 100,144", shade, 1.0, 'opacity="0.8"')
    torso += E(70, 96, 10, 9.5, skin, 1.7) + E(130, 96, 10, 9.5, skin, 1.7)
    # uttarīyam (shoulder cloth) and sacred thread
    torso += P("M 72,90 C 86,108 106,128 122,146 L 114,150 C 98,132 82,112 66,98 Z", upper, 1.4)
    torso += dots([(72, 96), (96, 122), (116, 144)], 8, 1.0)
    torso += L("M 80,90 Q 100,124 120,148", IVORY, 2)
    # waist band
    torso += P("M 79,144 Q 100,150 121,144 L 121,153 Q 100,159 79,153 Z", GOLD, 1.4) + dots([(83, 149), (117, 149)], 7, 1.0, RED)
    # necklace layers
    torso += L("M 84,86 Q 100,100 116,86", GOLD, 2.8) + L("M 82,88 Q 100,110 118,88", GOLD, 2.2)
    torso += C(100, 96, 2.6, RED, 1) + C(100, 104, 2.2, GREEN, 0.9)
    return legs, torso


def male_head(skin, tilak, hair="crown", crown_h=36, mustache=False, earring=True):
    s = P("M 94,66 L 94,82 L 106,82 L 106,66 Z", skin, 1.4)
    s += P("M 82,48 C 80,62 82,74 86,80 L 90,70 Z", HAIR, 1.2) + P("M 118,48 C 120,62 118,74 114,80 L 110,70 Z", HAIR, 1.2)
    s += E(100, 52, 17, 19.5, skin, 1.8)
    s += P("M 83,50 C 83,36 92,31 100,31 C 108,31 117,36 117,50 C 112,43 106,40 100,41 C 94,40 88,43 83,50 Z", HAIR, 1.4)
    if earring:
        s += C(83, 60, 3, GOLD, 1.1) + C(117, 60, 3, GOLD, 1.1)
    s += male_face(100, 54, skin, tilak, mustache)
    if hair == "crown":
        s += crown_kiritam(100, 34 - crown_h, 38, 30)
    return s


# ---------------------------------------------------------------- Rāma
def rama():
    sk, sh = "#7d9fcf", "#6386b8"
    legs, torso = hero_body(sk, sh, "#f2c642", "#ddae2c", upper="#e9893a")
    s = ""
    # bow (kodaṇḍa) held upright on viewer left, quiver behind right shoulder
    s += P("M 128,84 L 140,80 L 152,150 L 140,154 Z", "#9a6a2e", 1.4)
    for k in range(4):
        s += L(f"M {134+k*2},{80-k} l -2,-12", "#8a5a2b", 1.4) + P(f"M {131+k*2},{68-k} l 3,-6 l 3,6 Z", "#e9dcc0", 0.8)
    s += legs + torso
    s += L("M 50,30 Q 30,130 50,230", INK, 6.2) + L("M 50,30 Q 30,130 50,230", "#b7793f", 4)
    s += L("M 50,30 L 50,230", "#e9dcc0", 1.1)
    s += P("M 46,124 L 54,124 L 54,138 L 46,138 Z", GOLD, 1.2)
    s += arm([(72, 96), (60, 118), (50, 128)], sk, 7.6) + C(50, 130, 5.4, sk, 1.5) + bangles(56, 124, 2, 1.6, 1)
    # right hand: abhaya
    s += arm([(128, 96), (138, 126), (138, 110)], sk, 7.6) + bangles(138, 116)
    s += palm(138, 106, 6, sk, 0.78)
    s += rivet(70, 96, 2.3) + rivet(130, 96, 2.3)
    s += male_head(sk, "namam")
    return s


# ---------------------------------------------------------------- Sītā
def sita():
    sk = "#f0c29a"
    back, front = goddess_base(sk, "#f2b24a", "#de9630", "#c73a3f", border="#c73a3f")
    s = back + front
    s += arm([(77, 94), (70, 124), (78, 134)], sk, 6.6) + bangles(74, 128)
    s += P("M 80,128 C 72,118 74,106 82,102 C 90,106 92,118 84,128 Z", "#f4a3b4", 1.3)  # lotus held at the waist
    s += arm([(123, 94), (130, 126), (134, 150)], sk, 6.6) + bangles(134, 144)
    s += palm(135, 156, 175, sk, 0.7)
    s += rivet(78, 96, 2.2) + rivet(122, 96, 2.2)
    # garland
    for i, (x, y) in enumerate(_poly_points([(84, 86), (100, 126), (116, 86)], 11)):
        s += C(x, y, 2.3, ("#ffffff", "#f6d14c", "#f28aa0")[i % 3], 0.7)
    s += goddess_head(sk, "gentle", "bindu", crown_h=26)
    return s


# ---------------------------------------------------------------- Pārvatī
def parvati():
    sk = "#efbe94"
    back, front = goddess_base(sk, "#3f8a5c", "#2f6f48", "#c73a3f", border=GOLD)
    s = back + front
    s += arm([(77, 94), (68, 126), (62, 108)], sk, 6.8) + bangles(62, 114) + palm(61, 104, -12, sk, 0.72)
    s += arm([(123, 94), (132, 122), (130, 104)], sk, 6.8) + bangles(131, 112)
    s += P("M 130,104 C 120,94 122,80 130,74 C 138,80 140,94 130,104 Z", "#f4a3b4", 1.4)
    s += L("M 130,104 L 130,112", "#5c8a3a", 2)
    s += rivet(78, 96, 2.2) + rivet(122, 96, 2.2)
    s += goddess_head(sk, "gentle", "kumkum", crown_h=32)
    s += P("M 112,22 q 10,4 8,16 q -2,-10 -10,-12 Z", IVORY, 1.1)  # crescent in her crown
    return s


# ---------------------------------------------------------------- four-armed Viṣṇu forms
def _chakra(x, y):
    return C(x, y, 9, GOLD, 1.4) + C(x, y, 4, "#fff1c9", 1) + dots_arc(x, y, 6.6, 6.6, 0, 360, 10, 0.9, RED)


def _shankha(x, y):
    return (P(f"M {x-6},{y+8} C {x-12},{y-2} {x-6},{y-12} {x+2},{y-10} C {x+8},{y-6} {x+8},{y+4} {x+2},{y+8} Z", IVORY, 1.3)
            + L(f"M {x-3},{y-4} q 4,2 5,8", INK, 0.9))


def venkateswara():
    sk, sh = "#4c6290", "#3b4f78"
    legs, torso = hero_body(sk, sh, "#f2c642", "#ddae2c", upper="#f6d14c")
    s = legs
    # upper arms with chakra and shankha
    s += arm([(74, 92), (60, 82), (58, 64)], sk, 6) + _chakra(57, 54)
    s += arm([(126, 92), (140, 82), (142, 64)], sk, 6) + _shankha(143, 54)
    s += torso
    # garland of tulasi and flowers
    s += L("M 78,90 Q 100,180 122,90", "#4f8a4a", 3)
    for i, (x, y) in enumerate(_poly_points([(80, 96), (100, 168), (120, 96)], 13)):
        s += C(x, y, 2.4, ("#f6d14c", "#ffffff", "#f28aa0")[i % 3], 0.7)
    # lower right: varada (palm down, open), lower left on the hip (kaṭi)
    s += arm([(72, 98), (62, 126), (66, 152)], sk, 7.4) + bangles(64, 144)
    s += palm(66, 160, 180, sk, 0.78)
    s += arm([(128, 98), (138, 124), (124, 146)], sk, 7.4) + bangles(132, 136, 2, -1.6, 1.2)
    s += E(122, 146, 6, 5, sk, 1.5)
    s += rivet(70, 96, 2.3) + rivet(130, 96, 2.3)
    s += male_head(sk, "big_namam", crown_h=44)
    return s


def satyanarayana():
    sk, sh = "#6b8cc6", "#5574ad"
    legs, torso = hero_body(sk, sh, "#f2c642", "#ddae2c", upper="#e9893a")
    s = legs
    s += arm([(74, 92), (60, 82), (58, 64)], sk, 6) + _chakra(57, 54)
    s += arm([(126, 92), (140, 82), (142, 64)], sk, 6) + _shankha(143, 54)
    s += torso
    # lower right holds a lotus, lower left rests on the gada
    s += arm([(72, 98), (62, 124), (60, 108)], sk, 7.4) + bangles(60, 114)
    s += P("M 60,108 C 50,98 52,84 60,78 C 68,84 70,98 60,108 Z", "#f4a3b4", 1.4)
    s += L("M 144,150 L 144,246", "#b98222", 4)
    s += E(144, 140, 11, 13, GOLD, 1.6) + dots_arc(144, 140, 7, 9, 0, 360, 8, 1.0)
    s += arm([(128, 98), (138, 122), (142, 146)], sk, 7.4) + C(143, 150, 5.6, sk, 1.5) + bangles(141, 140)
    s += rivet(70, 96, 2.3) + rivet(130, 96, 2.3)
    s += male_head(sk, "namam", crown_h=38)
    return s


# ---------------------------------------------------------------- Subrahmaṇya
def subrahmanya():
    sk, sh = "#e3a978", "#c88c5c"
    legs, torso = hero_body(sk, sh, "#d9452f", "#b8332a", upper="#f2c642")
    s = legs + torso
    # vel held upright in the right hand (viewer right)
    s += L("M 140,248 L 140,40", "#9a6a2e", 3.2)
    s += P("M 140,10 C 152,24 152,38 140,48 C 128,38 128,24 140,10 Z", "#d7dde4", 1.5)
    s += L("M 140,18 L 140,44", "#a9b2bd", 1.2) + L("M 133,52 L 147,52", GOLD, 3.2)
    s += arm([(128, 96), (136, 120), (140, 110)], sk, 7.4) + C(140, 108, 5.4, sk, 1.5) + bangles(138, 118)
    s += arm([(72, 96), (64, 126), (60, 108)], sk, 7.4) + bangles(60, 114) + palm(60, 104, -10, sk, 0.76)
    s += rivet(70, 96, 2.3) + rivet(130, 96, 2.3)
    s += male_head(sk, "vibhuti", crown_h=34)
    return s


# ---------------------------------------------------------------- Ayyappa (seated in yogapaṭṭa)
def ayyappa():
    sk, sh = "#8a5a3c", "#6f4529"
    s = ""
    # rock seat
    s += P("M 52,250 C 50,226 62,214 100,212 C 138,214 150,226 148,250 Z", "#bfae96", 1.8)
    s += dots([(58, 236), (100, 218), (142, 236)], 10, 1.1)
    # crossed legs with knees raised, bound by the yogapaṭṭa
    s += P("M 64,214 C 58,196 66,176 84,176 L 100,196 L 116,176 C 134,176 142,196 136,214 Z", sk)
    s += P("M 74,214 L 126,214 C 124,224 76,224 74,214 Z", "#2f3b52", 1.4)
    s += L("M 66,196 Q 100,208 134,196", "#e9893a", 6) + dots([(70, 197), (100, 205), (130, 197)], 8, 1.0)
    s += E(84, 216, 9, 4, sk, 1.3) + E(116, 216, 9, 4, sk, 1.3)
    # torso
    s += P("M 70,96 C 70,88 84,84 100,84 C 116,84 130,88 130,96 C 131,118 126,140 122,166 Q 100,174 78,166 C 74,140 69,118 70,96 Z", sk)
    s += L("M 78,110 Q 89,118 99,113 M 101,113 Q 111,118 122,110", sh, 1.4)
    s += E(72, 100, 10, 9, sk, 1.6) + E(128, 100, 10, 9, sk, 1.6)
    s += L("M 84,90 Q 100,104 116,90", GOLD, 2.8) + C(100, 99, 2.6, RED, 1)
    s += dots([(82, 92), (100, 112), (118, 92)], 10, 1.8, "#7a3e1e")
    s += P("M 80,160 Q 100,168 120,160 L 120,170 Q 100,178 80,170 Z", "#2f3b52", 1.3)
    # right hand: chin mudrā at the chest; left hand on the knee
    s += arm([(126, 100), (134, 126), (114, 122)], sk, 7.4) + C(112, 120, 5, sk, 1.4)
    s += C(108, 118, 2, sk, 1.0)
    s += arm([(74, 100), (64, 130), (70, 176)], sk, 7.4) + bangles(68, 166) + E(72, 180, 6, 5, sk, 1.4)
    s += rivet(72, 100, 2.3) + rivet(128, 100, 2.3)
    s += male_head(sk, "chandan", crown_h=40)
    return s


# ---------------------------------------------------------------- Sūrya
def surya():
    sk, sh = "#e9b36a", "#cf9650"
    s = ""
    # ray disc behind
    import math
    for i in range(24):
        a = math.radians(i * 15)
        x1, y1 = 100 + 30 * math.cos(a), 52 + 30 * math.sin(a)
        x2, y2 = 100 + 44 * math.cos(a), 52 + 44 * math.sin(a)
        s += L(f"M {x1:.1f},{y1:.1f} L {x2:.1f},{y2:.1f}", "#f2b43a", 3.4)
    s += C(100, 52, 32, "#fbd47a", 1.8) + dots_arc(100, 52, 28, 28, 0, 360, 24, 1.1)
    legs, torso = hero_body(sk, sh, "#d9452f", "#b8332a", upper="#f2c642")
    s += legs + torso
    # two lotuses held up at the shoulders
    for (sx, ex, hx) in ((72, 58, 62), (128, 142, 138)):
        s += arm([(sx, 96), (ex, 124), (hx, 104)], sk, 7.2) + bangles(hx, 112)
        s += P(f"M {hx},104 C {hx-11},94 {hx-9},80 {hx},74 C {hx+9},80 {hx+11},94 {hx},104 Z", "#f4a3b4", 1.4)
        s += P(f"M {hx},100 C {hx-4},94 {hx-3},86 {hx},82 C {hx+3},86 {hx+4},94 {hx},100 Z", "#fbd2da", 0.9)
    s += rivet(70, 96, 2.3) + rivet(130, 96, 2.3)
    s += male_head(sk, "dot", crown_h=34)
    return s


CHARACTERS.update({
    "rama": rama, "sita": sita, "parvati": parvati, "venkateswara": venkateswara,
    "satyanarayana": satyanarayana, "subrahmanya": subrahmanya, "ayyappa": ayyappa, "surya": surya,
})

ORDER = ["ganesha", "shiva", "parvati", "subrahmanya", "venkateswara", "satyanarayana", "lakshmi", "surya",
         "rama", "sita", "hanuman", "krishna", "durga", "ayyappa"]


def ayyappa():
    """Seated with knees raised, bound by the yogapaṭṭa; chin mudrā; left hand on the knee."""
    sk, sh = "#8a5a3c", "#6f4529"
    s = ""
    s += P("M 50,252 C 48,236 60,226 100,224 C 140,226 152,236 150,252 Z", "#bfae96", 1.8)
    s += dots([(56, 244), (100, 230), (144, 244)], 10, 1.1)
    # torso (seated, hips behind the knees)
    s += P("M 70,94 C 70,86 84,82 100,82 C 116,82 130,86 130,94 C 132,120 128,160 126,196 L 74,196 C 72,160 68,120 70,94 Z", sk)
    s += L("M 78,108 Q 89,116 99,111 M 101,111 Q 111,116 122,108", sh, 1.4)
    s += E(72, 98, 10, 9, sk, 1.6) + E(128, 98, 10, 9, sk, 1.6)
    s += L("M 84,88 Q 100,102 116,88", GOLD, 2.8) + C(100, 97, 2.6, RED, 1)
    s += dots([(82, 90), (100, 112), (118, 90)], 10, 1.8, "#7a3e1e")
    s += P("M 74,176 Q 100,184 126,176 L 126,200 L 74,200 Z", "#2f3b52", 1.4)
    # raised shins and knees
    s += P("M 76,186 C 74,204 76,222 80,232 L 96,232 C 98,222 98,204 96,186 Z", sk)
    s += P("M 104,186 C 102,204 102,222 104,232 L 120,232 C 124,222 126,204 124,186 Z", sk)
    s += C(86, 186, 11, sk, 1.7) + C(114, 186, 11, sk, 1.7)
    s += E(88, 235, 10, 4, sk, 1.4) + E(112, 235, 10, 4, sk, 1.4)
    # yogapaṭṭa band around the knees
    s += P("M 66,202 Q 100,212 134,202 L 134,212 Q 100,222 66,212 Z", "#e9893a", 1.5)
    s += dots([(70, 207), (100, 216), (130, 207)], 10, 1.0)
    # left hand (viewer left) resting on the knee; right hand in chin mudrā at the chest
    s += arm([(74, 98), (64, 132), (80, 172)], sk, 7.4) + bangles(74, 160, 2, 1.4, 1)
    s += E(84, 176, 7, 5.5, sk, 1.4)
    s += arm([(126, 98), (136, 128), (116, 124)], sk, 7.4) + E(113, 122, 6, 5, sk, 1.4)
    s += C(108, 119, 2.2, sk, 1.0)
    s += rivet(72, 98, 2.3) + rivet(128, 98, 2.3)
    s += male_head(sk, "chandan", crown_h=40)
    return s


CHARACTERS["ayyappa"] = ayyappa
