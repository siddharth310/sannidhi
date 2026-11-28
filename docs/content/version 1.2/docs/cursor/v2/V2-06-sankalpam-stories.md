# V2-06 — Sankalpam (tulasi) and Stories (neela) in the v2 look

READ FIRST: v2-ui-spec §5 Sankalpam (S1–S4) and Stories (T1–T2) · `png/S1.png`–`S4.png`, `T1.png`, `T2.png` ·
`docs/design/sankalpam-design.md` (v7, behaviour) · `docs/stories-audio.md` · changes R-51, R-61, B-04

Restyle both modules to v2 components. **Behaviour stays as v7 and as built**; counting rules do not change.

## Sankalpam
- S1 tabs My japam · Groups · Completed (K14); v7 cards on tulasi tint; + Start a japam.
- S2 Start a japam: v7 steps in v2 components; Start pinned above the bar (K26).
- S3 Player: full screen, no bar; lit row, count line, controls as v7 on the shared `AudioController`.
  When the player is minimised or left while playing, K3 NowPlayingBar shows it (tulasi tint); counting continues.
  After a finished reading, K25 "Saved in My japam ›" (R-51).
- S4 Groups tab: as v7. **Release builds hide the Groups tab** until M6 ships (R-08).
- One audio at a time: starting Shloka audio stops Sankalpam audio and the reverse; a stopped recitation that
  did not finish counts nothing (v7 rule).

## Stories
- T1 Stories home: Continue card (R-61, remembers beat per story), "For today" card when today's observance
  links a story, search, god grid.
- T2 Story beat: full screen, no bar; image slot 60%; line in neela deep; Previous · dots · Next 64 tall;
  narration play button **only when narration exists** (B-04).
- Stories open from the Home tile and from observance and god-page links; the bar shows Home active.

## Acceptance checks
1. S1–S4, T1–T2 match their PNGs.
2. All v7 counting tests pass unchanged (finished reading = 1; cut-off = 0; mantra loop counts each repetition).
3. NowPlayingBar appears while Sankalpam audio plays in the background and opens the player on tap.
4. Story position kept per story across app restarts.
5. Release build: no Groups tab (unless M6 is signed off), no silent narration button.
6. Spec §11 checks on S1–S4, T1–T2.
