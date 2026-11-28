# UI audit

Phase 1 only. No screen code was changed.

Rules read from `design/design-system.md` (copied from `docs/design-system.md`, Naamalu Design System v3). Current screens are described in `design/sannidhi-ui-inventory.md`. Measured values are in `design/sannidhi-ui-tokens.json`.

A literal means a hex colour, a `.dp` or `.sp` number, a `RoundedCornerShape` or `CircleShape`, a font family or `FontWeight`, or an animation `tween` / `durationMillis` / `infiniteRepeatable`, written in a file other than `ui/theme/Color.kt`, `Type.kt`, `Shape.kt`, and `Theme.kt`. A reference to a named colour such as `Maroon` or `Ivory` is not listed in section 1. Those names are covered in section 2 when they disagree with the design system.

Phase 2 has not started. Section 5 is waiting for confirmation.

## 1. Literals outside the token files

Grouped by file. The same value on several lines shares one row.

### `app/src/main/java/app/sannidhi/ui/calendar/CalendarScreens.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `0.dp` | 700 |
| `1.dp` | 386, 417, 555, 825, 911 |
| `1.5.dp` | 881, 884 |
| `2.dp` | 522, 570, 573, 878 |
| `3.dp` | 568 |
| `4.dp` | 506, 557 |
| `6.dp` | 570, 573 |
| `8.dp` | 357, 386, 392, 404, 404, 455, 591, 592, 723, 748, 810 |
| `12.dp` | 255, 261, 554, 555, 618, 786 |
| `14.dp` | 419, 567 |
| `16.dp` | 234, 235, 312, 356, 419, 708, 709, 739, 827, 827 |
| `22.dp` | 873 |
| `24.dp` | 354, 591, 591, 706, 706 |
| `28.dp` | 752 |
| `56.dp` | 255, 261, 312, 400, 414, 483, 525, 618, 784, 822 |
| `64.dp` | 553 |
| `72.dp` | 442 |
| `88.dp` | 738 |
| `260.dp` | 699 |
| `999.dp` | 415, 417, 823, 825 |

**Type sizes (sp)**

| Value | Lines |
|---|---|
| `16.sp` | 563 |

**Radii**

| Value | Lines |
|---|---|
| `CircleShape` | 483, 570, 573 |
| `RoundedCornerShape(12.dp)` | 554, 555 |
| `RoundedCornerShape(16.dp)` | 739 |
| `RoundedCornerShape(24.dp)` | 354 |
| `RoundedCornerShape(999.dp)` | 415, 417, 823, 825 |
| `RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)` | 706 |

**Animation durations:** none.

**Font calls**

| Value | Lines |
|---|---|
| `MantraScript.Devanagari -> NotoSerifDevanagariFamily` | 844 |
| `MantraScript.Iast -> CormorantFamily` | 845 |
| `MantraScript.Telugu -> NotoSerifTeluguFamily` | 843 |


### `app/src/main/java/app/sannidhi/ui/calendar/FindNakshatraScreen.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `12.dp` | 89 |
| `16.dp` | 88, 158, 171, 178, 190, 236, 263, 280, 287, 299, 336, 339 |
| `56.dp` | 153, 170, 189, 262, 287, 294, 335 |

**Type sizes (sp):** none.

**Radii**

| Value | Lines |
|---|---|
| `RoundedCornerShape(16.dp)` | 171, 190, 263, 336 |

**Animation durations:** none.

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/calendar/GoodDayScreen.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `8.dp` | 91, 107, 261 |
| `12.dp` | 85, 144, 159, 170, 283, 289 |
| `16.dp` | 84, 118, 137, 162, 242, 242, 260 |
| `20.dp` | 239 |
| `56.dp` | 117, 144, 158, 170, 238, 274, 289 |

**Type sizes (sp):** none.

**Radii**

| Value | Lines |
|---|---|
| `RoundedCornerShape(12.dp)` | 159 |
| `RoundedCornerShape(16.dp)` | 118 |
| `RoundedCornerShape(20.dp)` | 239 |

**Animation durations:** none.

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/calendar/TodayTimes.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `1.dp` | 68, 136, 151 |
| `2.dp` | 144, 158 |
| `4.dp` | 68, 125, 159 |
| `6.dp` | 159 |
| `8.dp` | 56, 87, 192 |
| `12.dp` | 101, 130, 132, 132, 135, 135, 190, 192 |
| `16.dp` | 86, 104 |
| `24.dp` | 84 |
| `56.dp` | 100, 129 |

**Type sizes (sp):** none.

**Radii**

| Value | Lines |
|---|---|
| `RoundedCornerShape(12.dp)` | 101, 130, 190 |
| `RoundedCornerShape(24.dp)` | 84 |

**Animation durations**

| Value | Lines |
|---|---|
| `tween(400)` | 123 |

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/common/Common.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `1.dp` | 73, 327 |
| `4.dp` | 103, 130, 159, 194, 261, 270 |
| `8.dp` | 87, 103, 113, 130, 140, 151, 157, 211 |
| `12.dp` | 191 |
| `14.dp` | 241 |
| `16.dp` | 189, 209, 240, 257, 306 |
| `24.dp` | 161, 186, 206, 237 |
| `44.dp` | 247 |
| `56.dp` | 70, 111, 138, 155 |
| `64.dp` | 102, 129, 193, 213 |
| `88.dp` | 256, 305 |
| `100.dp` | 185 |
| `168.dp` | 205 |

**Type sizes (sp)**

| Value | Lines |
|---|---|
| `24.sp` | 281 |

**Radii**

| Value | Lines |
|---|---|
| `CircleShape` | 71, 73, 247 |
| `RoundedCornerShape(24.dp)` | 186, 206, 237 |
| `RoundedCornerShape(corner)` | 325, 327 |

**Animation durations:** none.

**Font calls**

| Value | Lines |
|---|---|
| `TextView.Devanagari -> NotoSerifDevanagariFamily` | 286 |
| `TextView.Iast -> CormorantFamily` | 285 |
| `TextView.Script -> if (lang == Lang.te) NotoSerifTeluguFamily else NotoSerifDevanagariFamily` | 287 |


### `app/src/main/java/app/sannidhi/ui/family/FamilyScreens.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `12.dp` | 84, 120 |
| `16.dp` | 84 |
| `56.dp` | 113 |

**Type sizes (sp):** none.

**Radii:** none.

**Animation durations:** none.

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/family/KutumbamUi.kt`

**Colours**

| Value | Lines |
|---|---|
| `#26170F` | 94 |
| `#2A1A12` | 871 |
| `#2F6A48` | 99 |
| `#2F6E74` | 876 |
| `#5A1520` | 442 |
| `#5A4636` | 95 |
| `#7B1F2B` | 98 |
| `#B8476A` | 874 |
| `#BFB6AA` | 871 |
| `#C9993A` | 97 |
| `#D6E8CF` | 103 |
| `#D9C6A6` | 96 |
| `#E8B98A` | 870 |
| `#EBDCC3` | 92 |
| `#F5D3DD` | 101 |
| `#F8E6B5` | 102 |
| `#FFF6EA` | 100 |
| `#FFF9EF` | 93 |
| `#FFFDF8` | 767, 791 |

**Sizes (dp)**

| Value | Lines |
|---|---|
| `0.dp` | 848 |
| `1.dp` | 294, 337, 349, 404, 854 |
| `1.5.dp` | 299, 340, 573, 589, 680, 767, 791, 814, 833 |
| `2.dp` | 275, 371, 848, 856 |
| `4.dp` | 307, 404, 575, 679, 686 |
| `6.dp` | 272, 349, 349, 371, 442, 576, 657, 688, 862 |
| `8.dp` | 355, 359, 409, 444, 448, 448, 466, 470, 495, 499, 507, 557, 569, 573, 660, 680, 741, 741, 778, 801, 801, 806, 806, 824, 826, 826, 854, 864 |
| `10.dp` | 290, 349, 395, 404, 409, 413, 444, 453, 501, 508, 562, 579, 595, 690, 725, 730 |
| `12.dp` | 296, 300, 453, 573, 612, 676, 680, 814, 833 |
| `14.dp` | 280, 337, 341, 395, 439, 471, 484, 589, 725, 730, 767, 791, 814, 833, 848, 854, 854 |
| `16.dp` | 254, 278, 334, 359, 371, 437, 470, 573, 573, 680, 680, 767, 767, 791, 791 |
| `18.dp` | 225, 226, 494, 495, 497, 499, 501, 507, 508, 554, 557, 562, 569, 573, 579, 585, 589, 589, 589, 595, 655, 656, 657, 658, 660, 662, 666, 676, 679, 680, 690, 741, 778, 786, 801, 804, 824, 848, 848 |
| `20.dp` | 274, 275, 292, 294, 337, 337, 371, 371, 395, 439, 471 |
| `28.dp` | 280, 371 |
| `48.dp` | 355, 676, 814, 833 |
| `56.dp` | 273, 299, 371, 474, 662, 725, 730, 767, 791, 848 |
| `64.dp` | 724 |
| `72.dp` | 340 |
| `88.dp` | 291 |
| `110.dp` | 725 |
| `999.dp` | 349, 349, 404, 404, 814, 814, 833, 833 |

**Type sizes (sp)**

| Value | Lines |
|---|---|
| `12.sp` | 312, 399, 440, 574, 681, 855 |
| `13.sp` | 280, 307, 343, 347, 361, 406, 413, 484, 495, 497, 499, 507, 557, 576, 657, 688, 728 |
| `14.sp` | 813, 856 |
| `15.sp` | 466, 793 |
| `16.sp` | 268, 790 |
| `19.sp` | 442 |
| `20.sp` | 359, 470, 590 |
| `21.sp` | 301 |
| `22.sp` | 400, 727 |
| `26.sp` | 225, 342, 494, 554, 656 |

**Radii**

| Value | Lines |
|---|---|
| `CircleShape` | 299, 340 |
| `RoundedCornerShape(14.dp)` | 725, 730, 854, 854 |
| `RoundedCornerShape(16.dp)` | 573, 573, 680, 680, 767, 767, 791, 791 |
| `RoundedCornerShape(18.dp)` | 589, 589, 848, 848 |
| `RoundedCornerShape(20.dp)` | 274, 275, 292, 294, 337, 337, 371, 371, 395, 439, 471 |
| `RoundedCornerShape(999.dp)` | 349, 349, 404, 404, 814, 814, 833, 833 |

**Animation durations:** none.

**Font calls**

| Value | Lines |
|---|---|
| `Lang.en -> CormorantFamily` | 1042 |
| `Lang.hi -> NotoSerifDevanagariFamily` | 1041 |
| `Lang.te -> NotoSerifTeluguFamily` | 1040 |
| `Text("‹ $backWord", color = Maroon, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(…` | 725 |
| `Text(kindLabel(day.kind) + " · " + name, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)` | 440 |
| `Text(kindLabel(day.kind), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)` | 399 |
| `Text(label, color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)` | 855 |
| `Text(label, color = Muted, fontWeight = FontWeight.SemiBold)` | 863 |
| `Text(line, color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))` | 575 |
| `Text(nextLine, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))` | 307 |
| `Text(relationLabel(person.relation) + " · " + birthLine(person, lang), color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)` | 343 |
| `Text(remindLabel(id), color = Ink, fontWeight = FontWeight.SemiBold)` | 475 |
| `Text(stringResource(R.string.kut_change_place), color = Maroon, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp…` | 679 |
| `Text(stringResource(R.string.kut_date), color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp))` | 658 |
| `Text(stringResource(R.string.kut_dont_know), color = Ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))` | 663 |
| `Text(stringResource(R.string.kut_name_optional), color = Muted, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(…` | 499 |
| `Text(stringResource(R.string.kut_place), color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp))` | 666 |
| `Text(stringResource(R.string.kut_relation), color = Muted, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(horiz…` | 497 |
| `Text(stringResource(R.string.kut_remind), color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp))` | 585 |
| `Text(stringResource(R.string.kut_reminds, joinedRemind(day.remind)), color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modi…` | 413 |
| `Text(stringResource(R.string.kut_star) + " · " + stringResource(R.string.kut_tithi), color = Muted, fontSize = 12.sp, fontWeight = FontWeigh…` | 681 |
| `Text(stringResource(R.string.kut_time), color = Muted, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp, vertica…` | 569, 660 |
| `Text(stringResource(R.string.kut_tithi), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)` | 574 |
| `Text(value, color = Ink, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 2.dp))` | 856 |
| `Text(value, color = Ink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))` | 864 |
| `fontWeight = FontWeight.Bold,` | 267, 313, 348, 354, 369, 405, 685, 812, 832, 846 |
| `if (!sub.isNullOrBlank()) Text(sub, color = Muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)` | 728 |
| `textStyle = androidx.compose.ui.text.TextStyle(color = Ink, fontSize = 16.sp, fontFamily = InterFamily),` | 790 |


### `app/src/main/java/app/sannidhi/ui/home/HomeBoard.kt`

**Colours**

| Value | Lines |
|---|---|
| `#26170F` | 76 |
| `#2F6A48` | 82 |
| `#2F6E74` | 86 |
| `#3B2415` | 97 |
| `#4A2330` | 98 |
| `#4A5E74` | 102 |
| `#5A1520` | 81 |
| `#5A4636` | 77 |
| `#5E9A6B` | 100 |
| `#7B1F2B` | 80 |
| `#8A5A12` | 96 |
| `#8E2B38` | 280 |
| `#8FB58A` | 84 |
| `#B8476A` | 85 |
| `#B8601E` | 448 |
| `#B8A07A` | 486 |
| `#C9993A` | 79 |
| `#CFE0C6` | 506 |
| `#D6E8CF` | 89 |
| `#D9C6A6` | 78 |
| `#D9DEF0` | 90 |
| `#E0A03A` | 447, 614, 638, 640, 743 |
| `#E3B25A` | 95 |
| `#E4E9EF` | 93 |
| `#E6D3AE` | 99 |
| `#E6DCCB` | 101 |
| `#E9B96A` | 534, 553 |
| `#EBDCC3` | 74 |
| `#F1E0BE` | 88 |
| `#F5C9B8` | 248 |
| `#F5D3DD` | 91 |
| `#F6D9CF` | 87 |
| `#F8E6B5` | 92 |
| `#FBE3D0` | 248 |
| `#FFD27A` | 94 |
| `#FFE7B0` | 534 |
| `#FFF6EA` | 83 |
| `#FFF9EF` | 75 |

**Sizes (dp)**

| Value | Lines |
|---|---|
| `0.dp` | 348 |
| `1.dp` | 198, 216, 332, 386, 420 |
| `1.5.dp` | 352 |
| `2.dp` | 229, 400 |
| `3.dp` | 190, 338 |
| `4.dp` | 295, 402 |
| `5.dp` | 340, 343, 428 |
| `6.dp` | 305, 361 |
| `8.dp` | 180, 217, 229, 302, 387, 387, 387 |
| `10.dp` | 213, 231, 239, 239, 333, 380, 389, 421, 433 |
| `12.dp` | 183, 187, 217, 286, 305, 333, 333, 333, 387, 414, 421 |
| `14.dp` | 281, 281, 281, 394 |
| `16.dp` | 180, 180, 200, 229, 281 |
| `20.dp` | 330, 332, 349, 384, 386, 418, 420 |
| `22.dp` | 279 |
| `40.dp` | 180 |
| `56.dp` | 195, 416 |
| `58.dp` | 393 |
| `64.dp` | 288, 361 |
| `72.dp` | 382 |
| `84.dp` | 283, 393 |
| `104.dp` | 277 |
| `168.dp` | 328 |
| `999.dp` | 196, 198, 214, 216, 303, 350, 352, 433 |

**Type sizes (sp)**

| Value | Lines |
|---|---|
| `18.sp` | 399, 425 |
| `20.sp` | 228, 337, 399, 405, 425 |
| `22.sp` | 228, 294, 337 |
| `24.sp` | 294 |
| `28.sp` | 188, 188 |

**Radii**

| Value | Lines |
|---|---|
| `RoundedCornerShape(14.dp)` | 394 |
| `RoundedCornerShape(20.dp)` | 330, 332, 384, 386, 418, 420 |
| `RoundedCornerShape(22.dp)` | 279 |
| `RoundedCornerShape(999.dp)` | 196, 198, 214, 216, 303, 350, 352, 433 |

**Animation durations**

| Value | Lines |
|---|---|
| `infiniteRepeatable(animation = tween(periodMs, easing = LinearEasing)` | 889 |
| `tween(120)` | 850 |

**Font calls**

| Value | Lines |
|---|---|
| `"hi" -> NotoSerifDevanagariFamily` | 949 |
| `"te" -> NotoSerifTeluguFamily` | 948 |
| `Text(dateLine, color = Muted, style = sans(13, FontWeight.Medium), modifier = Modifier.padding(top = 3.dp))` | 190 |
| `Text(label, color = Cream, style = sans(10, FontWeight.Bold), maxLines = 1)` | 355 |
| `Text(live, color = Ink, style = sans(13, FontWeight.SemiBold), modifier = Modifier.padding(top = 4.dp), maxLines = 1, overflow = TextOverflo…` | 402 |
| `Text(live, color = Ink, style = sans(13, FontWeight.SemiBold), modifier = Modifier.padding(top = 5.dp), maxLines = 2, overflow = TextOverflo…` | 340 |
| `Text(name, color = Ink, style = sans(14, FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis)` | 204 |
| `Text(subtitle, color = Muted, style = sans(13, FontWeight.Medium))` | 426 |
| `Text(subtitle, color = Muted, style = sans(13, FontWeight.Medium), modifier = Modifier.padding(top = 2.dp), maxLines = 2, overflow = TextOve…` | 400 |
| `Text(subtitle, color = Muted, style = sans(13, FontWeight.Medium), modifier = Modifier.padding(top = 3.dp), maxLines = 2, overflow = TextOve…` | 338 |
| `else -> CormorantFamily` | 950 |
| `fontFamily = InterFamily,` | 956 |
| `if (date.isNotBlank()) Text(date, color = Cream.copy(alpha = 0.92f), style = sans(13, FontWeight.Medium), modifier = Modifier.padding(top = …` | 295 |
| `if (eyebrow.isNotBlank()) Text(eyebrow, color = Cream.copy(alpha = 0.9f), style = sans(12, FontWeight.SemiBold))` | 293 |
| `return TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, color = Ink)` | 952 |
| `style = sans(13, FontWeight.Medium),` | 211 |
| `style = sans(13, FontWeight.SemiBold),` | 300 |
| `val layout = measurer.measure(count, style = sans(13, FontWeight.Bold).copy(color = Ink))` | 523 |
| `val layout = measurer.measure(label, style = sans(10, FontWeight.SemiBold).copy(color = Muted))` | 491 |


### `app/src/main/java/app/sannidhi/ui/navigation/SannidhiNavHost.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `0.dp` | 137 |
| `1.dp` | 534 |
| `12.dp` | 530, 538 |
| `16.dp` | 530, 530, 532, 534, 536, 554 |
| `56.dp` | 531, 552 |
| `88.dp` | 137 |

**Type sizes (sp):** none.

**Radii**

| Value | Lines |
|---|---|
| `RoundedCornerShape(16.dp)` | 532, 534 |

**Animation durations:** none.

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/onboarding/OnboardingScreen.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `1.dp` | 221, 370, 392 |
| `2.dp` | 221, 257, 370 |
| `4.dp` | 256 |
| `8.dp` | 249, 284, 309, 344, 357, 360, 372 |
| `12.dp` | 187, 342 |
| `16.dp` | 112, 112, 131, 131, 186, 202, 205, 208, 223, 247, 296, 296, 326, 326, 342, 353, 368, 370, 391, 392, 394, 404, 407, 421, 424 |
| `24.dp` | 176, 219, 221 |
| `28.dp` | 177, 177, 177, 232 |
| `36.dp` | 176, 176, 176, 177 |
| `48.dp` | 175 |
| `56.dp` | 177, 204, 247, 296, 326, 353, 390, 403, 420 |
| `72.dp` | 176, 218, 367 |
| `180.dp` | 172 |

**Type sizes (sp):** none.

**Radii**

| Value | Lines |
|---|---|
| `CircleShape` | 232 |
| `RoundedCornerShape(16.dp)` | 205, 296, 326, 368, 370, 391, 392, 404, 421 |
| `RoundedCornerShape(2.dp)` | 257 |
| `RoundedCornerShape(24.dp)` | 219, 221 |
| `RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)` | 177 |
| `RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)` | 176 |

**Animation durations:** none.

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/profile/InfoScreens.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `16.dp` | 81 |
| `20.dp` | 80 |

**Type sizes (sp):** none.

**Radii:** none.

**Animation durations:** none.

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/profile/ProfileScreen.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `12.dp` | 76 |
| `16.dp` | 75, 163, 199, 202, 217, 217 |
| `56.dp` | 163, 198, 217 |

**Type sizes (sp):** none.

**Radii**

| Value | Lines |
|---|---|
| `RoundedCornerShape(16.dp)` | 199, 217 |

**Animation durations:** none.

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/puja/GuidedAudio.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `1.dp` | 448, 564 |
| `4.dp` | 527 |
| `8.dp` | 424, 425, 433, 433, 460, 473, 521, 521, 553, 553, 588, 605 |
| `12.dp` | 577 |
| `14.dp` | 450, 569 |
| `16.dp` | 424, 450, 473, 569, 588, 605 |
| `56.dp` | 445, 467, 513, 526, 561, 577, 586, 603 |
| `72.dp` | 478 |
| `999.dp` | 446, 448, 562, 564 |

**Type sizes (sp)**

| Value | Lines |
|---|---|
| `22.sp` | 502 |

**Radii**

| Value | Lines |
|---|---|
| `CircleShape` | 479 |
| `RoundedCornerShape(999.dp)` | 446, 448, 562, 564 |

**Animation durations:** none.

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/puja/NaivedyamScreen.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `4.dp` | 164 |
| `16.dp` | 105, 106, 129, 143, 149, 163, 163 |
| `24.dp` | 114 |
| `56.dp` | 129, 142 |
| `180.dp` | 113 |

**Type sizes (sp):** none.

**Radii**

| Value | Lines |
|---|---|
| `RoundedCornerShape(16.dp)` | 143, 163 |

**Animation durations:** none.

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/puja/PujaScreens.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `0.dp` | 317, 1231 |
| `1.dp` | 559, 572, 897, 1009, 1150, 1166, 1201 |
| `2.dp` | 717, 718, 835 |
| `4.dp` | 369, 779, 1177, 1234 |
| `8.dp` | 330, 543, 697, 697, 704, 820, 888, 893, 913, 1112, 1135, 1167, 1184, 1197, 1258 |
| `12.dp` | 188, 189, 342, 830, 895, 930, 1003, 1005, 1024, 1075, 1094, 1111, 1167, 1201, 1234 |
| `16.dp` | 187, 325, 326, 365, 368, 543, 713, 721, 742, 779, 888, 892, 909, 1000, 1111, 1152, 1152, 1254, 1256 |
| `22.dp` | 1259 |
| `24.dp` | 323, 323, 390, 541, 890, 1220 |
| `28.dp` | 351, 1008 |
| `48.dp` | 830, 897, 1184 |
| `56.dp` | 350, 364, 390, 558, 711, 721, 909, 930, 999, 1024, 1075, 1094, 1147, 1195, 1253 |
| `120.dp` | 1119 |
| `140.dp` | 1230 |
| `180.dp` | 939 |
| `380.dp` | 316 |
| `999.dp` | 1148, 1150, 1165, 1166 |

**Type sizes (sp)**

| Value | Lines |
|---|---|
| `16.sp` | 957 |
| `22.sp` | 883, 957 |
| `24.sp` | 884 |
| `30.sp` | 884 |

**Radii**

| Value | Lines |
|---|---|
| `CircleShape` | 897, 1009, 1010 |
| `RoundedCornerShape(16.dp)` | 365, 1000, 1111, 1254 |
| `RoundedCornerShape(24.dp)` | 890, 1220 |
| `RoundedCornerShape(999.dp)` | 1148, 1150, 1165, 1166 |
| `RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)` | 323 |

**Animation durations:** none.

**Font calls**

| Value | Lines |
|---|---|
| `MantraScript.Devanagari -> app.sannidhi.ui.theme.NotoSerifDevanagariFamily` | 1045 |
| `MantraScript.Iast -> app.sannidhi.ui.theme.CormorantFamily` | 1043 |
| `MantraScript.Telugu -> app.sannidhi.ui.theme.NotoSerifTeluguFamily` | 1044 |


### `app/src/main/java/app/sannidhi/ui/sankalpam/GroupScreens.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `12.dp` | 80, 147, 200, 223, 234, 247, 260 |
| `16.dp` | 79, 98, 126, 147, 157, 170, 200, 211, 214, 263 |
| `56.dp` | 97, 156, 210, 221, 228, 247, 259 |

**Type sizes (sp):** none.

**Radii**

| Value | Lines |
|---|---|
| `RoundedCornerShape(12.dp)` | 260 |
| `RoundedCornerShape(16.dp)` | 98, 157, 211 |

**Animation durations:** none.

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/sankalpam/SankalpamPlayer.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `1.dp` | 411, 427, 446, 497 |
| `3.dp` | 374 |
| `4.dp` | 227, 303 |
| `6.dp` | 385 |
| `8.dp` | 316, 319, 384, 412, 435, 488, 506, 558 |
| `12.dp` | 240, 375, 409, 467, 481, 483, 555, 591 |
| `14.dp` | 429, 448, 499, 522 |
| `16.dp` | 223, 227, 252, 303, 316, 319, 376, 408, 429, 448, 481, 499, 522, 554, 591, 615, 615 |
| `24.dp` | 266, 267 |
| `56.dp` | 240, 371, 374, 424, 443, 467, 484, 486, 494, 518, 573, 615 |
| `72.dp` | 454 |
| `220.dp` | 383 |
| `999.dp` | 425, 427, 444, 446, 495, 497, 519 |

**Type sizes (sp)**

| Value | Lines |
|---|---|
| `18.sp` | 612 |
| `20.sp` | 319 |
| `22.sp` | 376, 457 |
| `28.sp` | 485 |
| `30.sp` | 285 |
| `42.sp` | 286 |
| `48.sp` | 390 |

**Radii**

| Value | Lines |
|---|---|
| `CircleShape` | 454 |
| `RoundedCornerShape(16.dp)` | 615 |
| `RoundedCornerShape(999.dp)` | 425, 427, 444, 446, 495, 497, 519 |

**Animation durations**

| Value | Lines |
|---|---|
| `tween(120)` | 368, 369 |

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/sankalpam/SankalpamScreens.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `1.dp` | 222, 404, 645, 664 |
| `2.dp` | 240, 244 |
| `4.dp` | 155, 194, 381, 420 |
| `6.dp` | 225 |
| `8.dp` | 232, 345, 391, 550, 674 |
| `12.dp` | 122, 133, 141, 154, 167, 185, 354, 355, 404, 427, 468, 647 |
| `16.dp` | 122, 133, 141, 166, 184, 193, 224, 345, 353, 380, 407, 414, 415, 419, 484, 545, 546, 549, 629, 632, 644, 645, 666, 666, 690, 690 |
| `20.dp` | 151 |
| `24.dp` | 193, 220, 222, 419, 549 |
| `56.dp` | 133, 139, 386, 427, 468, 628, 643, 661, 690 |
| `148.dp` | 150 |
| `999.dp` | 662, 664 |

**Type sizes (sp)**

| Value | Lines |
|---|---|
| `18.sp` | 687 |
| `22.sp` | 394 |
| `28.sp` | 233, 552 |

**Radii**

| Value | Lines |
|---|---|
| `RoundedCornerShape(16.dp)` | 629, 644, 645, 690 |
| `RoundedCornerShape(20.dp)` | 151 |
| `RoundedCornerShape(24.dp)` | 193, 220, 222, 419, 549 |
| `RoundedCornerShape(999.dp)` | 662, 664 |

**Animation durations:** none.

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/shloka/ShlokaScreens.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `2.dp` | 83 |
| `8.dp` | 72, 80 |
| `16.dp` | 69, 72 |
| `56.dp` | 78 |

**Type sizes (sp):** none.

**Radii:** none.

**Animation durations:** none.

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/stories/KathaCard.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `8.dp` | 56, 69 |
| `12.dp` | 55, 59 |
| `16.dp` | 66, 82 |
| `24.dp` | 51 |
| `56.dp` | 81 |

**Type sizes (sp):** none.

**Radii**

| Value | Lines |
|---|---|
| `RoundedCornerShape(24.dp)` | 51 |

**Animation durations:** none.

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/stories/StoriesScreens.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `0.dp` | 954 |
| `1.dp` | 655, 904, 1040, 1068, 1115 |
| `4.dp` | 313, 338, 651, 957 |
| `8.dp` | 311, 319, 644, 652, 660, 670, 721, 766, 905, 1043, 1065 |
| `10.dp` | 652 |
| `12.dp` | 173, 174, 329, 661, 700, 767, 901, 905, 921, 1101, 1118 |
| `14.dp` | 1070 |
| `16.dp` | 172, 242, 243, 319, 338, 396, 439, 440, 660, 670, 699, 957, 1038, 1040, 1041, 1070, 1084, 1087, 1114, 1115 |
| `22.dp` | 1044 |
| `24.dp` | 448, 851, 869, 944 |
| `40.dp` | 922 |
| `56.dp` | 319, 329, 873, 1015, 1037, 1064, 1083, 1099, 1113 |
| `64.dp` | 311 |
| `120.dp` | 715 |
| `999.dp` | 902, 904, 1066, 1068 |

**Type sizes (sp)**

| Value | Lines |
|---|---|
| `18.sp` | 1004, 1033 |
| `26.sp` | 1005 |

**Radii**

| Value | Lines |
|---|---|
| `CircleShape` | 653, 655 |
| `RoundedCornerShape(16.dp)` | 1038, 1040, 1084, 1114, 1115 |
| `RoundedCornerShape(24.dp)` | 851, 944 |
| `RoundedCornerShape(999.dp)` | 902, 904, 1066, 1068 |

**Animation durations**

| Value | Lines |
|---|---|
| `durationMillis = 1200` | 776 |
| `durationMillis = 600` | 787, 824 |
| `infiniteRepeatable(tween(700)` | 912 |
| `tween(400)` | 817, 818 |
| `tween(500)` | 802, 803, 808, 809 |

**Font calls**

| Value | Lines |
|---|---|
| `Lang.en -> InterFamily` | 982 |
| `Lang.hi -> NotoSerifDevanagariFamily` | 981 |
| `Lang.te -> NotoSerifTeluguFamily` | 980 |
| `withStyle(SpanStyle(color = Maroon, fontWeight = FontWeight.Bold)) {` | 993 |


### `app/src/main/java/app/sannidhi/ui/v4/SoftTholu.kt`

**Colours**

| Value | Lines |
|---|---|
| `#FFF4D6` | 61 |

**Sizes (dp):** none.

**Type sizes (sp):** none.

**Radii:** none.

**Animation durations**

| Value | Lines |
|---|---|
| `infiniteRepeatable(tween(if (mouse)` | 50 |

**Font calls:** none.


### `app/src/main/java/app/sannidhi/ui/v4/V4Screens.kt`

**Colours:** none.

**Sizes (dp)**

| Value | Lines |
|---|---|
| `2.dp` | 427 |
| `4.dp` | 299, 456 |
| `8.dp` | 96, 96, 289 |
| `12.dp` | 285, 348, 385, 440, 453 |
| `16.dp` | 189, 189, 285, 299, 299, 326, 328, 331, 345, 348, 390, 426, 426, 440 |
| `24.dp` | 93, 183, 450 |
| `28.dp` | 109 |
| `52.dp` | 109 |
| `56.dp` | 327, 344, 384, 426, 440 |
| `84.dp` | 455 |
| `136.dp` | 100 |
| `168.dp` | 449 |
| `169.dp` | 91 |
| `196.dp` | 92 |
| `200.dp` | 280 |

**Type sizes (sp):** none.

**Radii**

| Value | Lines |
|---|---|
| `RoundedCornerShape(12.dp)` | 385 |
| `RoundedCornerShape(16.dp)` | 299, 328, 345, 426, 440 |
| `RoundedCornerShape(24.dp)` | 93, 450 |

**Animation durations:** none.

**Font calls**

| Value | Lines |
|---|---|
| `Text(line, color = Ink, fontFamily = NotoSerifDevanagariFamily, style = MaterialTheme.typography.bodyLarge)` | 304 |


### Counts

- Files with at least one literal: 23.
- Hex colours: 64.
- `.dp` literals: 995.
- `.sp` literals: 77.
- Radius literals: 171.
- Animation calls: 16.

Named colours from `Color.kt` (`Maroon`, `Ivory`, `Gold`, `Ink`, and the rest) are used on most screens and are not repeated in the tables. Home and Kuṭumbam also declare a private palette with `Color(0x…)` in `HomeBoard.kt` lines 74–102 and `KutumbamUi.kt` lines 92–100. Those hexes are in the tables.

`between(` was excluded so calendar arithmetic is not counted as a tween.


## 2. Deviations from design-system.md

The design system in `design/design-system.md` describes a different screen recipe from the one that is shipped. The notes below are the shipped UI measured against that file. Section 5 lists where the implementation prompt disagrees with the same file. Those disagreements are not resolved here.

### Palette

Design-system §2.1–§2.2 sets ivory `#FBF4E9`, paper `#FFFDF8`, ink `#2A1A14`, inkSoft `#4A3A30`, inkMuted `#6B5A4E`, line `#E8DCC8`, gold `#C79A3E` (accent only, never a fill or text), and six ritual pairs (kumkum, haldi, tulasi, neela, kamala, chandan).

Shipped theme (`Color.kt`) matches ivory, paper-as-`Surface` `#FFFDF8`, and gold `#C79A3E`. Ink is `#2B1A1C`, not `#2A1A14`. InkSoft is `#6B5559`, not `#4A3A30`. There is no `inkMuted` `#6B5A4E` and no `line` `#E8DCC8`. Kumkum deep `#7A1F2B` is the theme `Maroon`. The other ritual mid and tint hexes are not the ones in §2.2. `TintPuja` is `#F3E1DF`, not kumkum tint `#F7E3E1`. `TintSankalpam` is `#E3EEDB` (a green), while §2.2 gives sankalpa to kamala `#FBE4EA`.

Home and Kuṭumbam do not use `Color.kt` for their surfaces. They use a private palette: base `#EBDCC3`, surface `#FFF9EF`, ink `#26170F`, muted `#5A4636`, gold `#C9993A`, maroon `#7B1F2B`. Gold is used as a border and the hero uses a maroon fill. §2.1 says gold is never a fill and never text. The hero fill is maroon, which §2.2 allows for one hero card. Gold borders are the “accent hairline” use.

§2.3 sky gradients, hill layers, and `skyFor(local time)` are not implemented. Home’s background is a flat `#EBDCC3` plus the creeper. There is no `SkyHeader`.

§2.4 dark colours are declared in `Theme.kt` (`NightBackground` and the dark scheme) and selected when the system is in night mode (`MainActivity.kt` lines 43–50). Home and Kuṭumbam ignore that scheme and stay on their light private colours. Other screens paint `Ivory` directly, so they also stay light. The dark scheme is on the usage path and then unused by the screens.

§2.5 contrast is not checked in code. `inkMuted` on a tint does occur: home subtitles are `Muted` `#5A4636` on the module tints.

### Type

§3 says remove Inter and Cormorant, and use Fraunces, Instrument Sans, Noto Serif, and Noto Sans. The app bundles Cormorant Garamond, Inter, Noto Serif Telugu, and Noto Serif Devanagari only. Fraunces, Instrument Sans, Noto Sans, Tamil, and Kannada are not in `res/font/`.

Shipped sizes do not match the table in §3. Home greeting is 28 sp, not 34/42. Tile titles on Home are 20 sp serif with 13 sp Inter subtitles. §3 `tileSub` is 12 sp, and §0 says body at least 16 sp and no small grey text for anything important. Guided mantra size is 30 sp (`PujaScreens.kt`), not `mantraLarge` 32/46. Japa count is not Fraunces 84 sp. Eyebrows are not 13 sp with tracking and capitals, except the guided counter which uppercases a string.

Many texts use `MaterialTheme.typography` (Cormorant 22/28 or Inter 18/26, 16/24, 15/20). Home also sets 10, 12, 13, and 14 sp at the call site (`HomeBoard.kt`).

### Buttons, radius, touch

§4: buttons fully rounded, primary CTA 60 dp, touch minimum 48 dp, round icon buttons 44–56 dp. Radius: tile 26, card 26–28, sheet top 30. Gutter 20 dp. Elevation only on a floating nav.

Shipped buttons are mostly min height 56 dp, radius 16 dp (`LeafButton`, profile rows, onboarding Continue), not a pill and not 60 dp. Home name pill is radius 999 dp and min height 56 dp. Kuṭumbam sheet buttons are min height 56 dp. Sankalpam doors are height 148 dp, radius 20 dp.

Home module tiles are radius 20 dp and min height 168 dp, not 26 dp and 124 dp. Shared `ModuleCard` and `ComingUpCard` are radius 24 dp. Kuṭumbam cards are radius 20 dp. Sheets use Material `ModalBottomSheet` with no 30 dp top radius set in this project.

Touch targets under 48 dp that are the control itself, not just an inner mark:

| Control | Size | File |
|---|---|---|
| Home group badges | 20 dp circle | `HomeBoard.kt` |
| Sādhana dots | 10 dp | `HomeBoard.kt` |
| Samagri tick mark | 28 dp circle inside a row of min height 56 dp | `PujaScreens.kt` around line 1006 |
| Festival list tick glyphs | text “✓” / “○”, not a 48 dp control | `V4Screens.kt` line 379 |

`StageBar` labels use `heightIn(min = 48.dp)`, which meets 48 dp and misses a 56 dp habit used elsewhere. It is not under the design-system minimum.

Gutter on most screens is 16 dp, not 20 dp (`padding(16.dp)`). Kuṭumbam sheets use 18 dp. Info pages use 20 dp (`InfoScreens.kt`).

Elevation: no `shadowElevation` anywhere. The now-playing bar is flat with a 1 dp gold border. There is no floating nav, so the only elevation the design system allows is also absent.

### Back pattern and bottom bar

§6.3 and §7 put a `SkyTopBar` on Home (wordmark, language pill, profile) and a `FloatingNavBar` on every main screen (Home, Puja, Naamalu, Japam, Saadhana), 78 dp, radius 28, above the navigation-bar inset.

Shipped Home has no back control, a name pill, and no bottom nav. Inner screens use `TopBar`: “←  Back”, a centred title, and a Home icon plus the word Home (`Common.kt` lines 119–164). Kuṭumbam uses `KutBar`: “‹ Back” in a 110 dp chip and a Home icon without the word (`KutumbamUi.kt` line 723). Guided puja does not use `CloseBar`. It draws its own “✕” (`PujaScreens.kt` lines 706–714) and has no Home control. The japam player has Back and no Home.

`NowPlayingBar` (`SannidhiNavHost.kt` lines 519–556) is a bottom overlay while audio plays, including on Home. It is not the five-item `FloatingNavBar`. The host pads content by 88 dp while it is visible.

§7 screen recipes (sky header, sheet, festival hero, 3×2 tiles, sankalpa card, continue card, guided card stack, 300 dp japa ring) are not what the current composables draw. The shipped map is the one in `design/sannidhi-ui-inventory.md`.

### Motion

§8: press 120 ms scale 0.97, guided swipe 220 ms, sky crossfade 1.5 s, reduced motion means instant swaps.

Home press is `tween(120)` scale 0.97 (`HomeBoard.kt` line 850) and does honour animator scale 0 via `motionRunning`. Home loops are 1800, 3000, 3200, 3600, 4000, 4500, 5000, 6000, and 40000 ms, linear, infinite. `SoftTholu` is 1900 or 3800 ms and honours animator scale 0. The calendar “now” marker is `tween(400)` and snaps when reduced motion is on (`TodayTimes.kt` line 123).

Story `TouchImage` tweens (1200, 600, 500, 400 ms) and the 700 ms hand pulse do not read animator scale (`StoriesScreens.kt`). The japam lit row uses `tween(120)` and does not read animator scale (`SankalpamPlayer.kt` lines 368–369). There is no sky crossfade and no 220 ms guided-card flight. Guided puja is a horizontal pager.

## 3. Banned words and emoji

Searched `app/src/main/**/*.kt` and `app/src/main/res/values*/strings.xml`.

### `rahu_kalam` and Rāhu

| Place | What it is |
|---|---|
| `res/values/strings.xml` line 352 | `rahu_kalam` = “Rāhu kālam · %1$s” |
| `res/values/strings.xml` line 354 | `rahu_note` = “Traditionally kept for settled work. Start journeys before or after.” The word Rāhu is not in this sentence. The key is only used with the Rāhu row. |
| `res/values-te/strings.xml` line 312 | `rahu_kalam` = “రాహు కాలం · %1$s” |
| `res/values-te/strings.xml` line 314 | `rahu_note` (Telugu). No Latin “rahu” except the key name. |
| `res/values-hi/strings.xml` line 312 | `rahu_kalam` = “राहु काल · %1$s” |
| `res/values-hi/strings.xml` line 314 | `rahu_note` (Hindi). |
| `HomeScreen.kt` lines 110, 165, 174, 292, 348–351, 364 | Builds `rahuLine` from `AsideKind.Rahu` and `R.string.rahu_kalam`. Stored on `HomeModel`. Not passed into `HomeBoard`, so the current Home canvas does not draw it. |
| `TodayTimes.kt` line 80–92 | `HomeTimesLine` would draw `rahuLine`. Nothing calls `HomeTimesLine`. |
| `TodayTimes.kt` lines 69–72 | `TodayTimesPanel` does draw it. `CalendarScreens.kt` line 384 calls `TodayTimesPanel` on the calendar today card. This is the visible Rāhu line. |
| `GoodTimes.kt` lines 21, 73–75, 280 | `AsideKind.Rahu` and `rahuEighth`. This is calendar logic, not a composable. The prompt says not to change calendar logic in Phase 2. The visible string is the panel above. |

### avoid, missed, streak, behind, Happy birthday

No occurrence of those words as words in `values*/strings.xml` or in Kotlin. `findNakshatraDismissed` contains the letters “missed” inside “Dismissed” (`AppSettingsStore.kt`, `CalendarScreens.kt` line 307, `FindNakshatraScreen.kt` line 296). It is a settings flag, not the word “missed”.

### Emoji and symbol characters drawn as text

| File | Line | Character | Role |
|---|---|---|---|
| `PujaScreens.kt` | 707 | ✕ (U+2715) | Guided puja close |
| `SankalpamScreens.kt` | 567 | 🔒 (U+1F512) | Locked-reason line |
| `V4Screens.kt` | 379 | ✓ and ○ | Festival samagri lines |
| `OnboardingScreen.kt` | 235 | ✓ (U+2713) | Selected language |

Also present, not emoji: “←” and “‹” in the back controls, “›” on home rows, “×” in `CloseBar` (`Common.kt` line 107). `CloseBar` is not the control guided puja uses.

No “Happy birthday” string. Birthday wishes come from family content, not from these literals.

## 4. Guided puja and the samagri tick

Route: `PujaGuidedRoute` in `SannidhiNavHost.kt` lines 269–280 opens `GuidedPujaScreen` in `PujaScreens.kt` (function starts at line 622).

What the user taps for a samagri row is not a `Checkbox` and not the hands-free `Switch`.

`GuidedPujaScreen` puts the current step in a `HorizontalPager` and calls `StepCard` (`PujaScreens.kt` lines 744–755) with:

```kotlin
onTick = { itemId, ticked -> scope.launch { store.setSamagriTick(pujaId, date, itemId, ticked) } }
```

`StepCard` (line 852) draws each samagri row as a `Column` (`PujaScreens.kt` lines 996–1011):

- The column is `clickable { onTick(row.item, !ticked) }`, min height 56 dp, radius 16 dp, background `Ivory`.
- The mark inside the row is a `Box`, 28 dp, circle, 1 dp `Gold` border, fill `Maroon` when `row.item` is in `ticks`, otherwise `Ivory`. There is no tick glyph inside the circle.

`ticks` is `store.samagriTicks(pujaId, date)` collected at `PujaScreens.kt` line 655. `setSamagriTick` (`AppSettingsStore.kt` line 242) writes a string set in DataStore. The same path runs from the written puja page (`PujaScreens.kt` lines 587–588).

So the control saves. A tap updates DataStore and the circle fill changes when the flow emits.

Separate control on the same screen: the hands-free `Switch` at `PujaScreens.kt` lines 730–734. It saves `store.setHandsFree`. It is not the samagri tick.

Clear ticks (`onClearTicks`, line 760) calls `store.clearSamagriTicks`.

The design-system `SamagriItem` (§6.17) is a 28 dp round check with an ivory tick on kumkum deep, and a 2 dp chandan ring when unticked. The shipped mark has no ivory tick glyph. The row as a whole is the touch target and is at least 56 dp.

## 5. Decisions waiting for confirmation

Phase 2 will not start until these are confirmed. The prompt’s defaults disagree with `design-system.md` in the rows marked “conflict”.

| Topic | design-system.md | Prompt default | Conflict |
|---|---|---|---|
| Palette | §2 ivory `#FBF4E9`, ink `#2A1A14`, ritual pairs, gold never a fill | “the Home palette in design-system.md §2” for every screen, and retire `Color.kt` values that conflict | The words “Home palette” do not name a separate table. §2 is the ivory / kumkum system. The shipped Home board palette is a different set (`#EBDCC3`, `#26170F`, `#7B1F2B`, `#C9993A` in `HomeBoard.kt`). Confirm which hexes Phase 2 should apply. |
| Navigation | §6.10 and §7 require `FloatingNavBar` (five tabs) | No bottom bar. Top bar with Back and Home on every inner screen | Yes. Confirm the prompt wins, and whether Home itself also gets Back (it is the root) or only inner screens. |
| Buttons | Fully rounded. Primary CTA 60 dp. Touch minimum 48 dp | Pill. 52 dp default. 58 dp for the primary action on Home and sheets. Touch minimum 48 dp | Heights differ (60 vs 52/58). Shape agrees (pill). Confirm 52 and 58. |
| Tiles and cards | Tile radius 26 dp, height 124 dp. Card radius 26–28 dp. Sheet top 30 dp | Module tiles 20 dp, as shipped on Home. Other cards 24 dp | Yes. Confirm 20 and 24, and whether sheet corners stay on the Material default. |
| Fonts | Remove Inter and Cormorant. Add Fraunces, Instrument Sans, Noto Sans, and Noto Serif (Telugu, Devanagari, Tamil, Kannada) | Noto Serif as bundled | The bundle has Noto Serif Telugu and Devanagari, plus Cormorant and Inter. Fraunces and Instrument Sans are not in the repo. Confirm that Phase 2 keeps Cormorant, Inter, and the two Noto Serif files, and does not add fonts. |
| Dark mode | §2.4 defines a dark palette | Light only. Remove the dark scheme from the usage path. Keep the file | Confirm `MainActivity` stops passing `darkTheme = true`, and `Theme.kt` keeps `DarkColors` unused. |
| Rāhu kālam | Not mentioned | Delete `rahu_kalam` from every `values*/strings.xml` and every call site | Confirm this includes `rahu_note`, the calendar `TodayTimesPanel` row, and the unused `HomeModel.rahuLine`. `AsideKind.Rahu` in `GoodTimes.kt` is calendar logic. The prompt says not to change calendar logic. Confirm that the enum stays and only the UI string and the row that shows it are removed. |

No answer in the prompt overrides these conflicts with a value other than the defaults in the table. Phase 2 stays stopped until you confirm the table, especially the palette row.
