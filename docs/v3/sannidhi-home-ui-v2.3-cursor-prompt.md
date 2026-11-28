# Sannidhi · Home screen UI v2.3 · Cursor build prompt

Scope: the Home screen only. Other flows (Puja, Kuṭumbam detail, Find a good day, Sankalpam, Kathā player, Shloka player, Samāgri) come later, one flow at a time. Change the UI layer only. Do not change content, calendar logic or data sources.

Visual reference: `sannidhi-home-ui-v2.3.html` in this folder (rev 7). Open it at 390 px width and treat it as the truth for layout, colour, spacing and motion timing. Where this prompt and the HTML disagree, the HTML wins for visuals; this prompt wins for behaviour.

Target: Android, Jetpack Compose (matches the existing Kotlin project). Scenes are drawn with `Canvas` and animated with `rememberInfiniteTransition`. No Lottie, no GIFs, no image assets for these scenes.

## 1. What Home shows (top to bottom)

1. **Header row**: "Namaskāram" (Cormorant Garamond SemiBold 28 sp), date line "Thu 20 Nov · Kārtika māsam" (Inter 13 sp, muted), name pill on the right (min height 40 dp, pill radius).
2. **Hero · next puja**: maroon gradient card (radius 22 dp, padding 14/14/14/16 dp). Left: lamp scene 64 dp. Right: eyebrow "Next puja · in 3 days", title "Satyanārāyaṇa vratam" (Cormorant 22 sp), date line, "Prepare ›" chip. Tap opens the puja. A lotus at the bottom right, 16% opacity.
3. **Section label** "Sannidhi" (Cormorant 20 sp SemiBold).
4. **2 × 2 module grid**, in this order: pūjā, pañcāṅgam (top row); saṅkalpam, kathā (second row). Each card: radius 20 dp, 1 dp hairline, min height 168 dp, padding 12/12/10 dp, column layout: title + subtitle + live line at top, scene at bottom.
5. **Shloka row** (full width).
6. **Kuṭumbam row** (full width).
7. **Buy something important row** (full width).
8. **Puja shopping row** (full width, shows only when a puja is within 7 days, otherwise hidden).
9. **My sādhana bar** (full width, sādhana tint).

**Removed in v2.3:** the "Coming up" card. Do not build it.

## 2. Colours and type

| Token | Hex | Used for |
|---|---|---|
| base | #EBDCC3 | screen background, behind creeper |
| surface | #FFF9EF | row and card default |
| ink | #26170F | titles, live lines |
| muted | #5A4636 | subtitles |
| hairline | #D9C6A6 | borders, dividers |
| gold | #C9993A | accents, marigold centres |
| maroon | #7B1F2B | hero, primary text accents |
| green | #2F6A48 | saṅkalpam, leaves |
| tints | puja #F6D9CF · cal #F1E0BE · sank #D6E8CF · story #D9DEF0 · fam #F5D3DD · shloka #F8E6B5 · find #E4E9EF | card backgrounds |

Type: Cormorant Garamond (titles, 20–30 sp, SemiBold); Inter (body 13–15 sp, Medium/SemiBold); Noto Sans Telugu for Telugu lines. Keep Telugu and Devanagari in their own fonts (add Noto Sans Devanagari for Hindi). Minimum text size 13 sp. Elder-first targets: touch targets ≥ 48 dp; the whole card is the target.

## 3. Creeper background (every Home render)

A fixed full-screen Canvas behind the content, not scrolling:
- A cream vine, stroke 4 dp, `#FFF9EF`, 85% alpha, round caps. Main path meanders top to bottom; second thinner path top right to left.
- Sage leaves `#8FB58A` (85%) and teal leaves `#5E9A8E` (75%) on the vine, as ellipses rotated to the vine.
- Dots in maroon, gold, pink `#B8476A`, teal `#2F6E74`, green: radius 5–6 dp.
- Small kolam loops (open cream strokes, 2.5 dp) where the vine turns.
- Static. No animation.

Coordinates: use the 390 × 844 viewBox from the HTML and scale to the screen.

## 4. Cards and their scenes

Each scene is a Compose `Canvas`. All loops are subtle and run with `rememberInfiniteTransition`. Durations below match the HTML.

### 4.1 Hero · lamp (64 dp)
- Glow: radial gradient `#FFD27A` 90% → 0%, pulse opacity 0.35 ↔ 0.8 and scale 0.95 ↔ 1.08, 3.6 s, ease in-out.
- Flame: teardrop `#FFD27A`, scale (1.0,1.0) ↔ (1.08,0.94), 1.8 s, pivot at the base.
- Bowl: `#E3B25A` with a 1.4 dp `#FFF6EA` stroke. Wick: `#FFF6EA` rounded rect.
- Three step dots `#FFF6EA` beneath, lit in turn: opacity 0.25 → 1 → 0.25, 4.5 s cycle, offsets 0 / 1.5 / 3 s.

### 4.2 pūjā card (scene 150 × 64 dp, scaled to the card width)
- **Scrolling marigold garland** across the top: a repeating marigold tile (14 dp wide, marigold circle `#E0A03A` radius 4.6 with `#B8601E` centre). Translate the tile row from 0 to −14 dp, linear, 3.2 s, infinite. A green stem line `#2F6A48` (1.4 dp, 70% alpha) curves under it; four leaves `#8FB58A` hang off the stem.
- Lamp centred at x = 75, same design as 4.1, larger (flame and bowl about 30 × 34 dp), with its glow.
- Leaves and lotuses either side of the lamp: leaf (mirror one side), lotus `#B8476A`.

### 4.3 pañcāṅgam card (scene 150 × 64 dp)
- A horizontal good-time bar: track `#E6D3AE` (8 dp, rounded), a green segment `#5E9A6B` covering the good window.
- A black marker (3 dp wide) slides across the bar, translate 0 ↔ 38 dp, 4 s, ease in-out.
- Five dots `#B8A07A` below the bar, evenly spaced.
- A gold sun dot `#C9993A` (radius 6) top right, opacity 0.5 ↔ 1, 3 s.
- Label "7:20 – 9:00", Inter SemiBold 10 sp, `#5A4636`, top left.
- Decorative kolam (gold, 40% opacity) bottom right.

### 4.4 saṅkalpam card (scene 150 × 56 dp)
- Ring: radius 22 dp, track `#CFE0C6` stroke 5 dp; progress arc `#2F6A48`, round caps, dash offset 100 → 40 → 100 over 6 s, ease in-out (fill to 60%, then empty).
- Six beads `#2F6A48` (radius 2.2 dp) around the ring, opacity 0.35 ↔ 1, 6 s cycle.
- Centre count "54", Inter Bold 13 sp, `#26170F`.
- Live line above the scene: "Gaṇeśa nāmāvali · 108" (Inter SemiBold 12.5 sp).
- Group row: four circular initial badges, 20 dp, each 1.5 dp `#FFF9EF` border, overlapping by 5 dp. Colours `#2F6A48` (D), `#B8476A` (K), `#C9993A` (S), `#2F6E74` (+9). Initials: Inter Bold 10 sp, `#FFF6EA`.
- A leaf decoration bottom right.

### 4.5 kathā card (scene 150 × 56 dp)
- Screen: rounded rect 82 × 56 dp, radius 8 dp, radial gradient `#FFE7B0` → `#E9B96A`, 2 dp `#8A5A12` stroke.
- Figure: a generic crowned deity silhouette in `#3B2415`: body ellipse, head circle, crown (triangle points), halo ring `#FFF6EA` at 55%. Base plinth rounded rect.
- **No Gaṇeśa or any single god** in the art or the copy. The figure is generic.
- Moon: crescent `#FFF6EA` at top right, bob translateY 3 ↔ −2 dp and opacity 0.7 ↔ 1, 6 s.
- Subtitle: "Tholu shadow puppets". Live line: "Stories of many gods · 4 min".
- A lotus-marigold flower decoration bottom right at 16% opacity.

### 4.6 Shloka row (84 × 58 dp scene, card height 72 dp)
- Lotus at the centre (32 dp, `#8A5A12`), kolam dots: nine gold dots `#C9993A` (radius 1.4) on a ring of radius 26 dp, rotating 360° in 40 s, linear, infinite.
- Three sound ripples: circles of radius 14 dp, stroke `#C9993A` 1.4 dp, scale 0.4 → 1.6 and alpha 0.7 → 0, 3.6 s ease-out, staggered by 0 / 1.2 / 2.4 s.
- Title "Shloka for today" (Cormorant 18 sp). Subtitle "Sundarakāṇḍam · 1 sarga". Chevron `›` maroon, right.

### 4.7 Kuṭumbam row (84 × 58 dp scene)
- Three family silhouettes in `#4A2330`: grandparent with bun (the bun is a small circle above the head), parent, child (smaller). Shapes: head circle + a rounded body (saree or kurta).
- Each figure sways: rotate ±2° about its base, 4.5 s, ease in-out, staggered by 0 / 0.5 / 1.0 s.
- Background: radial gradient `#FBE3D0` → `#F5C9B8` in the scene box.
- Title "Kuṭumbam". Subtitle "One family, many days". Live line "Amma · 2 occasions".
- **Do not** show a star ring or a finder on this card.

### 4.8 Buy something important row (84 × 58 dp scene, on `#E4E9EF`)
- Calendar: rounded rect, outline `#4A5E74` 1.4 dp, header band `#4A5E74`, four day cells in `#E6DCCB`. One cell `#C9993A`, twinkles (scale 1 ↔ 1.15, rotate 0 ↔ 8°, 3.2 s).
- Lotus top left and bottom right, marigold top right, leaf bottom left, as decoration.
- Title "Buy something important". Subtitle "Find a good day for your star".

### 4.9 Puja shopping row (84 × 58 dp scene, on `#F8E6B5`)
- Three checklist lines `#8A5A12` (1.6 dp, round caps), each with a green tick `#2F6A48` that appears in turn: opacity 0 → 1 → 0 over 5 s, offsets 0 / 0.8 / 1.6 s.
- Marigolds top left and bottom right, a leaf bottom left.
- Title "Puja shopping". Subtitle "Satyanārāyaṇa · 21 items · 2 ready" (use the real counts from data).
- Hide the row when no puja is within 7 days.

### 4.10 My sādhana bar
- Tint `#D6E8CF`. Title "My sādhana" (Cormorant 18 sp). Subtitle "Today · N saṅkalpam kept" (count from data).
- Five dots `#2F6A48`, each 10 dp, pulsing in sequence, 6 s cycle, offsets 1.2 s, opacity 0.22 ↔ 1 across 8–15% of the cycle.

## 5. Motion rules
- Every loop above is a continuous transform or alpha. Nothing flashes or jumps.
- Press feedback on every card and row: scale 0.97, 120 ms.
- Reduced motion (`Settings.Global.ANIMATOR_DURATION_SCALE == 0` or the system reduce-motion setting): stop all loops. Show each scene in its resting state (garland at offset 0, arc at 40, ticks all visible, ripples hidden, puppet still).
- Pause loops when the screen is not visible (lifecycle `ON_PAUSE`).

## 6. Behaviour
- Tap targets: the whole card or row. The chevron is decorative.
- Hero → puja screen. pūjā → puja list. pañcāṅgam → calendar. saṅkalpam → saṅkalpam list. kathā → kathā list (not the player). Shloka → shloka list (not the player). Kuṭumbam → Kuṭumbam list. Buy something important → Find a good day. Puja shopping → samāgri list. My sādhana → sādhana detail.
- Flows behind these targets are not part of this build. Stub each destination with an empty screen and a TODO that names the flow.
- Live values come from data, not from the mockup: puja name and date, saṅkalpam nāmāvali and count, group size, kathā title, Kuṭumbam member count, shopping counts, sādhana count.

## 7. Copy rules (keep)
- No emoji in the UI.
- No "avoid", "bad", "inauspicious" or warnings on any card.
- Kathā: no single-god copy or art.
- Names of dishes and rituals keep their regional roots (for example, "undrallu · also modak").
- Show Telugu and Sanskrit in their scripts. Do not transliterate them into Latin for display.

## 8. Accessibility
- Every card and row has a content description that reads the title, subtitle and live line in order.
- Scenes are decorative: `contentDescription = null` on the Canvas, except the hero lamp, which may be described as "Lamp, next puja".
- Text scales with the in-app text size control (A / A+ / A++): scale the type, not the scene.
- Contrast: ink on every tint at least 4.5 : 1.

## 9. Acceptance checks
1. Home matches the HTML at 390 dp width within 4 dp on every card edge.
2. No "Coming up" card anywhere on Home.
3. The kathā card shows no Gaṇeśa or other single-god copy or art.
4. The Kuṭumbam card shows family silhouettes and no finder or star ring.
5. Each scene animates at the timings in §4. Reduced motion turns every loop off.
6. Loops pause when the screen leaves the foreground.
7. The shopping row is hidden when no puja is within 7 days.
8. Every destination opens a stub screen; no flow is built in this change.
9. No emoji. No Latin transliteration of Telugu or Sanskrit.
10. TalkBack reads each card's title, subtitle and live line in order.

## 10. Open items
- Star source for the finder (Profile, birth details, or both). Not used on Home.
- Kuṭumbam detail: which fields the user enters per occasion (star, rāśi, English date, tithi). Not used on Home.
- Figure art: the silhouettes and kathā puppet are code-drawn. Confirm or supply replacements before release.
- Live values in the sample: all counts and names come from data, not the mockup.
