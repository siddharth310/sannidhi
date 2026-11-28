# V2-03 — Foundations: tokens, text size, components, bottom bar, Back

READ FIRST: v2-ui-spec §0–§4, §6, §7 · `png/F1.png`, `png/F2.png` · `screens/*.html` for icon SVG paths

Build the v2 design system and the navigation shell in shared code. Existing screens move into the new shell and
pick up the new tokens; their layouts are rebuilt in later modules.

## Steps
1. **Tokens** (§2): colours (base, six module colours, sky palettes, Rātri dark theme), spacing, shapes, shadows,
   motion durations. One `SannidhiTheme`; module colour comes from a `LocalModule` so components colour themselves.
2. **Fonts** (§2.3): bundle Cormorant Garamond, Inter, Noto Serif Telugu, Noto Sans Telugu, Noto Serif
   Devanagari as Compose resources (full fonts, not subsets; Telugu and Devanagari need their shaping tables).
   Never fall back to system fonts for scripts. Numbers inside Cormorant titles are set in Inter (§2.3).
3. **Text size** (§2.3, R-01, R-02): `TextSize` setting A · A+ · A++ in DataStore (default A+ on a new install;
   existing users keep A). The type scale multiplies by it; the phone's font scale multiplies on top; total capped
   at 200%. Telugu and Devanagari UI text +2sp.
4. **Icons** (§2.6): one ImageVector per module and per action, drawn from the SVG paths in the HTML screens
   (`common` icon set). Two-tone where the spec says.
5. **Components K1–K26** (§3) in `shared/ui/components/`, each with a preview in light, dark, A and A++.
   Replace the guided-puja checkbox and every other form checkbox with K17 or K18.
6. **Navigation shell** (§4):
   - K2 bottom bar with five tabs, each with its own back stack (state saved and restored);
   - hidden on full-screen routes (guided mode, players, story beats, onboarding) and under sheets;
   - Stories and Muhūrtam routes live under the Home tab;
   - Back rules exactly as §4 (system Back, on-screen Back; iPhone edge swipe comes in V2-11);
   - tapping the active tab scrolls to top, again → root;
   - a slot for K3 NowPlayingBar above the bar, driven by `AudioController` state (any module's audio).
   - Shloka tab: until V2-07, dev builds show an empty Shloka root with the module name; **release builds hide the
     tab** (R-08).
7. **States** (§6): skeletons in module tint, empty states, inline errors, K25 feedback line.
8. **Components screen** (dev builds only): every component in every state, like F2, reachable from Profile in
   debug.

## Acceptance checks
1. Components screen matches F2; tokens match F1 (colour values checked in code against §2.2).
2. At A++ with the phone at 200%: no component truncates; the bar wraps labels to two lines.
3. Back walk test from V2-01 passes in the new shell; tab back stacks are kept.
4. Telugu and Devanagari render with correct conjuncts (check సంకల్పం, శ్లోకాలు, संस्कृतम्).
5. No checkbox anywhere in the app.
6. Dark theme follows the phone.
7. Existing screens still work inside the shell (layouts not yet v2).
