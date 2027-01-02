# 06 · Design tokens v2 (2D + 3D)

Stage 1a tokens remain the base and keep their names and values. This document adds the tokens the
universe needs: world palettes, deck/surface tokens, **3D material and light tokens**, camera
presets, motion curves and audio tokens.

---

## 1 · Core colour (unchanged from v1)

| Token | Hex | Usage |
| --- | --- | --- |
| `paper` | `#FFF8EA` | App background, deck surface |
| `surface` | `#FFFFFF` | Cards, sheets, dialogs |
| `ink` | `#202D32` | Primary text, key icons |
| `inkSecondary` | `#425359` | Secondary text |
| `primary` | `#005C55` | Primary actions, progress |
| `onPrimary` | `#FFFFFF` | Text/icons on primary |
| `primaryContainer` | `#DDF3E4` | Chips, soft highlights |
| `secondary` | `#653E68` | Secondary accent, teacher/mascot accents |
| `success` | `#23653F` | Correct feedback |
| `warning` | `#794900` | Voice-unavailable, caution (container `#FFF3DC`) |
| `error` | `#992F31` | Errors, destructive confirms (container `#FBE1E7`) |
| `outline` | `#6F7D78` | Strong borders |
| `outlineSoft` | `#E3E7E4` | Hairlines, empty tracks |

Contrast rules (unchanged, and now enforced by a CI check): body text ≥ 4.5:1, large type and
essential icons ≥ 3:1; if a pair fails, the **token** changes, not the test.

## 2 · Deck & stage surface tokens (new)

| Token | Value | Use |
| --- | --- | --- |
| `deckSurface` | `#FFF8EA` @ 96 % | The clay sheet |
| `deckSurfaceHi` | `#FFFFFF` @ 70 % | Inner top highlight (2 dp) |
| `deckShadow` | `#202D32` @ 18 % | Deck shadow, blur 32, offset (0, 12) |
| `deckRadius` | 24 dp | Deck corners |
| `stageVignette` | `#202D32` @ 12 % | Radial vignette at the stage edge |
| `stagePillar` | `#E9DFCC` | Illustrated side pillars on ultra-wide |
| `hudScrim` | `#202D32` @ 45 % | Label scrims over 3D hotspots |
| `focusRing` | `#005C55` @ 100 %, 3 dp | Keyboard/TalkBack focus |

## 3 · World palettes (new — one per subject world)

Each world owns **two** accents (one for the wing, one for its objects) plus a soft ground. Accents
are used on the deck's chips, the wing door frame, the world tile and the 3D materials — **never as
a text colour on a pale ground** (contrast is checked; where a pair fails, the deck uses the core
`ink`/`primary` and the accent stays decorative).

| World | Accent A | Accent B | Soft ground | Symbol |
| --- | --- | --- | --- | --- |
| English | `#2F80ED` | `#E9A63B` | `#E4F0FF` | bus / letter tile |
| Urdu | `#C2524E` | `#E9A63B` | `#FBE1E7` | calligraphy plaque |
| Mathematics | `#2FB183` | `#E9A63B` | `#DDF3E4` | balance scale |
| Islamiyat | `#0C5B55` | `#C9A227` | `#E6F2EC` | lantern |
| Qaida | `#8A5A38` | `#4E7FBF` | `#F5E9D8` | letter plate |
| General Knowledge | `#3B7ED8` | `#C2524E` | `#DFECFA` | globe |
| Science | `#2FB183` | `#43BCD0` | `#DDF3E4` | flask / plant |
| Art | `#C2524E` | `#F0A824` | `#FBE1E7` | palette |
| Computer | `#8155C9` | `#5A9BEE` | `#EDE4FB` | monitor |
| Social Studies | `#7FBF8E` | `#C9A227` | `#E7F3E5` | flag |
| Health & PE | `#2FB183` | `#F2766A` | `#DDF3E4` | plate / mat |
| Life Skills | `#653E68` | `#C2524E` | `#F0E3F1` | cushion |
| Rhymes | `#8155C9` | `#F0A824` | `#EDE4FB` | mic / drum |
| Communication | `#2596AC` | `#5A9BEE` | `#DDF0F4` | cushions |

## 4 · Typography (v1 preserved, deck scale added)

| Role | Size/line | Weight | Use |
| --- | --- | --- | --- |
| Child display | 32/40 | 700 | Greetings, world titles |
| Child section | 24/32 | 700 | Card titles |
| Child body | 18/28 | 400–600 | Instructions, captions |
| Child label | 16/24 | 600 | Buttons, chips |
| Child micro | 13/18 | 500–600 | Step counts, meta |
| Parent title | 24/32 | 700 | Dashboard headers |
| Parent body/numerals | 16/24 | 400–600 | Reports, stats |
| **Stage caption** *(new)* | 20/28 | 600 | The caption bubble pinned to the stage |
| **Stage badge** *(new)* | 14/18 | 600 | Hotspot labels over 3D |
| **Deck title** *(new)* | 28/36 | 700 | Deck header title |

- Latin stack (system first): `Nunito, 'Segoe UI', 'Trebuchet MS', sans-serif`.
- Urdu stack (system first): `'Noto Naskh Arabic', 'Noto Nastaliq Urdu', 'Urdu Typesetting',
  'Jameel Noori Nastaleeq', serif`; Urdu line height ≥ 1.7 em; never fixed-height text containers.
- Numerals follow the interface language; lesson numerals follow the lesson language.
- **No font file ships** until a licence + glyph-coverage review passes (unchanged rule).

## 5 · Geometry, elevation and motion

- Spacing: 4 / 8 / 12 / 16 / 24 / 32 / **48** dp.
- Radius: sheet 24, card 20, button 16, chip 12, pill 999, HUD badge 10.
- Elevation: `deck` (0,12,32,18 %), `floating` (0,6,18,12 %), `hud` (0,2,8,10 %).
- Touch: ≥ 48 dp, 56 dp child primary, 64 dp classroom answers.
- Motion: 120–220 ms, 250 ms cap; celebration ≤ 1.8 s; reduced-motion honoured everywhere.

## 6 · 3D material tokens (new)

| Token | Base colour | Roughness | Specular | Metal | Use |
| --- | --- | --- | --- | --- | --- |
| `mat_clay_matte` | world accent or `clay_*` | 0.85 | 0.05 | 0 | Characters, tiles, walls |
| `mat_clay_satin` | accent lightened 12 % | 0.62 | 0.12 | 0 | Pots, jars, plastic toys |
| `mat_chalk` | `#2E3A33` | 0.92 | 0.02 | 0 | Boards, slates |
| `mat_paper` | `#FFF8EA` | 0.95 | 0.02 | 0 | Noticeboards, pages |
| `mat_brass` | `#C9A227` | 0.35 | 0.55 | 0.8 | Bells, handles, trophies |
| `mat_foliage` | `#7FBF8E` | 0.80 | 0.08 | 0 | Plants (double-sided) |
| `mat_fabric` | accent @ 70 % | 0.98 | 0.02 | 0 | Awnings, cushions, rugs |
| `mat_water` | `#43BCD0` @ 60 % | 0.10 | 0.60 | 0 | Fountain, beakers |
| `mat_skin` | character art palette | 0.80 | 0.06 | 0 | Character faces/hands |
| `mat_glass` | `#FFFFFF` @ 25 % | 0.15 | 0.40 | 0 | Jars, windows (no refraction) |

**Rules:** ≤ 3 materials per object; textures are 512² or 1024²; no normal maps in v1 (matte clay
reads well from baked light); no metallic workflow except `mat_brass`.

## 7 · Light rig tokens (new)

| Token | Key colour / intensity / angle | Fill | Rim | Ambient | Practicals |
| --- | --- | --- | --- | --- | --- |
| `light_morning` | `#FFF4E0` · 1.00 · 35° | `#BFD8FF` 0.35 | 0.25 | 0.42 | — |
| `light_noon` | `#FFFFFF` · 1.05 · 60° | `#CFE4FF` 0.40 | 0.20 | 0.48 | — |
| `light_afternoon` | `#FFE3B8` · 0.95 · 25° | `#FFD9C0` 0.30 | 0.30 | 0.40 | — |
| `light_verandah` | `#F3F6FF` · 0.75 · 40° | `#C9D8FF` 0.45 | 0.25 | 0.38 | 1 lantern |
| `light_lantern` | `#FFD9A0` · 0.85 · 20° | `#20403C` 0.25 | 0.35 | 0.30 | 2–3 lanterns |
| `light_lab` | `#F2F8FF` · 0.95 · 40° | `#E8F0F8` 0.40 | 0.30 | 0.45 | 1 strip |
| `light_studio` | `#FFF6EA` · 1.00 · 45° | `#FFE9CE` 0.35 | 0.35 | 0.46 | bounce card |
| `light_office` | `#FFF1DA` · 0.80 · 30° | `#E9E2D2` 0.35 | 0.20 | 0.36 | desk lamp |

Shadow policy: one directional shadow (1024² or 2048², PCF 3×3, 4 m radius around the action),
plus baked contact shadows for characters and props. **No realtime shadows from every light.**

## 8 · Camera tokens (new)

| Token | Height | FOV | Yaw clamp | Pitch clamp | Behaviour |
| --- | --- | --- | --- | --- | --- |
| `cam_courtyard` | 1.15 m | 46° | ±25° | −8°…+12° | Idle drift ±3°, damping 0.88 |
| `cam_desk` | 1.05 m | 40° | ±12° | −5°…+10° | Locked on the teaching surface |
| `cam_wide` | 1.30 m | 52° | ±10° | −4°…+10° | Entry reveal, 1.4 s |
| `cam_close` | 1.00 m | 34° | ±8° | 0°…+8° | Hero-prop moments |
| `cam_office` | 1.25 m | 44° | ±10° | −5°…+8° | Parent area |

Every camera preset is **direction-neutral** (no mirroring in RTL) and returns to rest 4 s after the
last drag.

## 9 · Animation & motion tokens (new)

| Token | Curve | Duration | Use |
| --- | --- | --- | --- |
| `motion_enter` | `FastOutSlowIn` | 220 ms | Deck sheet rise, screen change |
| `motion_pick` | `FastOutSlowIn` | 180 ms | Card press / answer select |
| `motion_success` | `LinearOutSlowIn` | 400 ms | Correct feedback glow |
| `motion_wrong` | `FastOutSlowIn` | 160 ms | Gentle nudge (no shake of a child's answer) |
| `motion_camera_idle` | sine loop | 6 s | Camera drift (±3°) |
| `motion_char_idle` | sine loop | 3.2 s | Character breathing |
| `motion_celebrate` | spring | 1.8 s | Cheer clip |
| `motion_crossfade` | linear | 2.5 s | Time-of-day rig cross-fade |

## 10 · Audio tokens

| Token | Value |
| --- | --- |
| `audio_narration_gain` | 1.0 (bundled clips, MediaPlayer) |
| `audio_focus_duck` | standard focus behaviour (already in `NarrationPlayer`) |
| `audio_ui_tap` | soft clay "tick" (bundled, ≤ 120 ms) |
| `audio_correct` | gentle 2-note chime (bundled) |
| `audio_encourage` | warm 3-note motif (bundled, used with Kiki's `encourage`) |
| `audio_ambient` | per-world loop ≤ 20 s, −24 LUFS, duckable, off by default |

Rule: every sound is bundled, short, optional, and never the only channel for information.

## 11 · Iconography

- Keep the 23 original icons (`docs/design/icons/*.svg`), 24 dp grid, 2 px rounded strokes.
- Add (new originals, same grid): `wing`, `portal`, `hub`, `bookmarkFilled`, `sound_on`,
  `sound_missing`, `brush_large`, `certificate`, `certificate_locked`, `leaf`, `ladder`,
  `breath`, `spotlight`.
- World symbols are **new original glyphs** (not emoji, not Material icons) so a world's identity
  reads the same in the deck, on the wing door and in 3D.
- Icon colour follows the world palette but must still reach 3:1 against its ground.

## 12 · Illustration rules for the deck

1. **Original vector motifs only** (courtyard, chalkboard, book, sprout exist; more will follow the
   same construction).
2. Every state has purpose-drawn art (empty chalk tray, empty art wall, empty shelf).
3. No emoji as UI content.
4. Subject identity = label + symbol + colour, never colour alone.
5. Deck art uses the **clay** construction: rounded shapes, 2 dp `ink` strokes, soft inner light.
6. The 3D stage and the deck share the same palette so the transition feels like one place.
