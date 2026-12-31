# Digital School — Design package (Stage 1a + 1b)

Owner decisions locked (2026-12-31): display name **Digital School**; **fresh start** (no parity claims to any unreferenced app). This package is the approved Stage 1a–1b output. Everything here is **design direction, not app code** — frames are not screenshots.

## Contents

| Path | What it is |
|---|---|
| `DESIGN_TOKENS.md` | Locked visual system: colors, typography, geometry, motion, responsive, voice/caption rules, component inventory for Stage 1c |
| `SCREEN_STATES.md` | Route map + per-screen state matrix (empty, loading, error, offline, permission, voice-unavailable, locked, insufficient data) |
| `type-samples.svg` | Bilingual type specimen (English + Urdu, RTL, numerals, mixed direction) |
| `icons/*.svg` | 23 original UI icons, 24dp grid, rounded 2px strokes |
| `motifs/*.svg` | Original illustration motifs: courtyard hero, chalkboard, book, sprout |
| `frames/home-en.svg` / `home-ur.svg` | Child Home design frame, English + Urdu (RTL mirrored) |
| `frames/lesson-en.svg` / `lesson-ur.svg` | Lesson classroom design frame; Urdu frame shows the honest **voice-unavailable** state |
| `frames/parent-en.svg` / `parent-ur.svg` | Parent progress report frame; Urdu frame shows the honest **insufficient-data** state |
| `characters/momo-concept.png` | Momo the bunny concept sheet (owner-selected from 2 candidates) — direction only |
| `ASSET_LEDGER.md` | Provenance ledger: every asset's ID, creator, license, allowed use |

## Review checklist for the owner

1. **Palette & feel** — warm paper background, teal/plum accents; calm, not cluttered.
2. **Home frame** — one primary daily-plan action; honest counts; locked parent corner.
3. **Lesson frame** — caption always visible; step dots; gentle hint; replay; skip; Urdu frame shows disabled replay **with its reason** when no voice is available.
4. **Parent frame** — factual stats; Urdu frame shows "—" and disables certificates instead of inventing numbers.
5. **RTL** — Urdu frames mirror layout direction; Urdu text keeps its own direction; chevrons mirrored only where directional.
6. **Urdu rendering note (honest)** — frames use system font stacks; exact glyph rendering depends on the viewer's installed fonts. The app will follow the same system-first policy until a licensed Urdu font passes review.
7. **Momo** — does this character direction (teal scarf, folded ear, 5 poses) suit ages 2–7? Final in-app art will be original vectors redrawn from the approved sheet.

## After approval

Stage 1c: buildable Compose foundation — pinned toolchain, Gradle wrapper + version catalog, Material 3 theme from these tokens, bilingual string resources, reusable components, CI that runs lint/tests and uploads a debug APK. Then Stage 1d extends the system to every screen family.
