# Digital School — **Premium 3D School Universe** · design specification package

**Status:** design foundation for owner approval. **Nothing in this package is implemented.**
**Date:** 31 December 2026 · **Branch:** `arena/3d581537-digitalschool` · **Target:** the redesign
of the existing app, **without deleting any existing functionality or asset**.

This package supersedes (does not replace) the Stage 1a–1b design files. The Stage 1a tokens,
route map, icon family and motifs remain valid and are *extended* here; nothing is deleted.

---

## 1 · What was inspected before writing this spec

| Area | What exists today | Where |
| --- | --- | --- |
| App shell | 1 activity (`MainActivity`) → Compose `DsApp` → Navigation Compose with 21 routes (54 screen composables), no orientation lock | `app/src/main/kotlin/com/digitalschool/app/MainActivity.kt`, `ui/DsApp.kt` |
| Visual identity | "Clay v2" tile language, sky gradient, 4 clay letter buddies, 5 guide characters, warm paper + teal/plum palette | `ui/components/ClayComponents.kt`, `ui/theme/DsTheme.kt`, `res/drawable-nodpi/char_*.png` |
| Design system | Tokens v1 (color/type/geometry/motion/responsive), 23 original icons, 4 motifs, 6 bilingual frames | `docs/design/*` |
| Content | 15 packs / 303 lessons / 14 subject worlds with an existing world-identity architecture | `app/src/main/assets/packs/*.json`, `docs/curriculum/SUBJECT_WORLDS_ARCHITECTURE.md` |
| Characters | Haroon, Zimal, Momo, Kiki, Bibi (owner-approved art) + Abc/Alif/Bey/Jeem letter buddies | `res/drawable-nodpi/`, `docs/design/ASSET_LEDGER.md` |
| 3D | A real GLES2 renderer with procedural mesh, depth + Lambert/rim lighting, measured FPS, drag turntable, honest 2D fallback | `render3d/MomoRenderer.kt`, `render3d/MomoMesh.kt`, `ui/screens/Momo3DPocScreen.kt` |
| Narration | 516 bundled offline clips (258 EN + 258 UR), exact-text registry, no runtime TTS | `audio/NarrationRegistry.kt`, `tools/content-gen/verify_narration.py` |
| Curriculum doctrine | 14 subject worlds with identities, teaching modes, character roles, honesty rules | `docs/curriculum/DIGITAL_SCHOOL_MASTER_CURRICULUM.md` |

## 2 · Package contents

| File | What it specifies |
| --- | --- |
| `01_IDENTITY_AND_UNIVERSE.md` | The creative identity: the campus universe, 3D art direction, the "Stage & Deck" signature layout, what this universe deliberately is **not** |
| `02_LANDSCAPE_SYSTEM.md` | Landscape-only enforcement, responsive grid, breakpoints, safe areas, per-screen landscape layouts, RTL in landscape |
| `03_SCREEN_BLUEPRINT.md` | Screen-by-screen plan for all 26 screens (child, studio, game, parent) with states, characters and accessibility |
| `04_SUBJECT_ENVIRONMENTS.md` | The 14 subject environments: sets, lighting, props, camera, teaching interactions, per-world palette, asset budget |
| `05_CHARACTER_SYSTEM.md` | Haroon, Zimal, Momo, Kiki, Bibi + letter buddies: appearance lock, roles, placement, animation library, interaction grammar, voice policy |
| `06_TOKENS_AND_MATERIALS.md` | Design tokens v2: colour, type, geometry, elevation, **3D materials, light rigs, camera presets**, motion, audio, iconography |
| `07_ACCESSIBILITY_AND_PERFORMANCE.md` | TalkBack/focus order, RTL rules, reduced motion, 200 % font scale, colour safety; performance budgets, LOD, asset pipeline, fallback ladder |
| `08_ROADMAP_AND_ACCEPTANCE.md` | Phased implementation plan P0–P7, file-level change map, risks, per-phase acceptance gates, open decisions |

## 3 · The identity in one paragraph

**Digital School is a single continuous school campus seen from a child's own eye height** — never a
map, never a top-down board, never an island chain. The child stands in a warm courtyard where
fourteen *wings* open off a shared balcony walkway. Walking into a wing reveals that subject's own
world: the English lane of letter shopfronts, the Urdu calligraphy garden, the maths bazaar with
its counting stalls, the discovery lab, the lantern terrace of Islamiyat. Every screen is composed
the same way — a **3D stage** (the world) behind a **clay deck** (the illustrated 2D interface that
carries every caption, control and honest state). The five approved friends live in the campus and
move between wings with their roles; the four letter buddies live inside the Qaida and English
chambers. Nothing is synthesised at runtime: narration is the 516 bundled offline clips that
already ship, and the app keeps working with no network, ever.

## 4 · Hard rules this spec inherits (non-negotiable)

1. **Landscape only.** 16:9 is the design reference; the app must never present a portrait layout.
2. **Nothing is deleted.** The redesign re-skins and re-composes existing screens, data, narration
   and assets. No screen, route, string, asset, test or pack is removed.
3. **Honest UI.** No fake progress, no invented mastery, no decorative audio, no 2D image called a
   3D avatar. Every non-default state is designed and truthful.
4. **Bilingual parity.** English (LTR) and Urdu (RTL) are equal citizens in every screen, in every
   environment, at every breakpoint.
5. **Offline first.** All 3D assets, fonts, textures and narration ship in the APK. No network call
   anywhere in the child flow.
6. **No AI Teacher.** No chat, no generative content, no assistant of any kind is in scope. The
   "teacher" in Digital School is the recorded/narrated curriculum and the five guide characters —
   nothing more.
7. **Characters never grade.** Characters encourage and model; scoring and mastery stay in the
   existing data layer (`AttemptRecord`, `MasterySignal`, Room transactions).
8. **Accessibility is a gate, not a phase.** TalkBack, RTL, 200 % font scale, reduced motion and
   colour safety are part of every screen's definition of done.

## 5 · Decision log (owner, 31 December 2026)

The blueprint was reviewed by the owner. **D1, D2 and D4 are approved**; the remaining decisions
keep the recommendation in this package as their working default and can be amended before the
phase that uses them.

| # | Decision | Outcome | State |
| --- | --- | --- | --- |
| D1 | 3D runtime: in-house GLES2 vs Filament/SceneView | **In-house GLES2**, with a 3-day measured spike published in the evidence ledger before P1 is locked (`08_ROADMAP_AND_ACCEPTANCE.md` §6) | ✅ approved |
| D2 | Character fidelity in 3D sets | **2D clay art composited into the 3D stage for v1** (approved art reused, light-matched tint + contact shadow); a full-3D pilot stays limited to Momo until measured evidence justifies more | ✅ approved |
| D3 | Campus navigation | **Walk-in** from a courtyard hub (the world never becomes a map) | default (amendable before P2) |
| D4 | Time-of-day arc across the session | **Yes, subtle** — a 2.5 s light-rig cross-fade, disabled under reduced motion and on the low tier | ✅ approved |
| D5 | Subject set order for the first environment batch | **English, Urdu, Maths, Science, Qaida** | default (amendable before P3) |
| D6 | Landscape everywhere, including the parent area | **Yes** | default (amendable before P6) |
| D7 | Guardian screens (children, reports, worksheets, privacy, backup, content health) designed now or deferred | **Designed now** — they are already reachable as text in parent settings | default (amendable before P6) |
| D8 | Letter buddies (Abc/Alif/Bey/Jeem) get 3D treatment in v1 | **No — 2D billboards only** | default (amendable before P5) |

**First implementation phase (P0) scope, as approved:** landscape foundation only — manifest
orientation lock, the deck/stage layout primitives, and the re-flow of every existing screen onto
the landscape deck. **No new 3D content, no deleted functionality, no changed data, narration or
curriculum.**

**P0 — as built (31 December 2026):** the landscape foundation is implemented. The manifest locks
`sensorLandscape`, `MainActivity` requests the same orientation, `ui/layout/` holds the shell
(`DsLandscapeFrame`, `DsWindowSize`, `DsLayoutPolicy`, `DsStage`, `DsDeck`, `DsActionBar`,
`DsFeatureFlags`), and all 21 screen entry points compose inside the frame. The two deliberate
differences from the target composition (slim stage band, full-width deck) are documented in
`02_LANDSCAPE_SYSTEM.md` §3.1.

## 6 · How the spec maps onto the code

| Spec area | Existing code it touches — paths are relative to `app/src/main/kotlin/com/digitalschool/app/` unless stated |
| --- | --- |
| Landscape enforcement | `MainActivity.kt` (orientation), `AndroidManifest.xml` (orientation, `resizeableActivity`, `configChanges`), `ui/DsApp.kt` (route shell) |
| Stage & Deck composition | new `ui/layout/DsLandscapeFrame.kt`, `ui/layout/DsWindowSize.kt`, `ui/layout/DsLayoutPolicy.kt`, `ui/layout/DsStage.kt`, `ui/layout/DsDeck.kt`, `ui/layout/DsActionBar.kt`, `ui/layout/DsFeatureFlags.kt`; every screen in `ui/screens/*` composes inside the frame |
| 3D engine | `render3d/MomoRenderer.kt`, `MomoMesh.kt`, `Momo3DMath.kt`, `ui/screens/Momo3DPocScreen.kt` |
| Environments | new `render3d/environments/*`, new `assets/models/*` (format specified in `07_ACCESSIBILITY_AND_PERFORMANCE.md`) |
| Characters | `ui/components/ClayComponents.kt` (guide strip), `ui/components/MomoFigure.kt`, `app/src/main/res/drawable-nodpi/char_*.png` |
| Tokens v2 | `ui/theme/DsTheme.kt` (+ new `ui/theme/DsStage.kt`, `DsMotion.kt`, `DsWorld.kt`) |
| Content | `app/src/main/assets/packs/*.json` (unchanged; environments only *present* lessons) |
| Data, scoring, narration | **untouched** — `data/`, `engine/`, `audio/` keep their contracts |

## 7 · Out of scope for this task

- Any code change, migration or asset generation (this package is specification only).
- Deleting or replacing existing screens, strings, assets, packs, tests or narration.
- An AI teacher / assistant / chat surface of any kind.
- Store publishing, signing, and the hardware acceptance checklist (`docs/RELEASE.md` §4).
