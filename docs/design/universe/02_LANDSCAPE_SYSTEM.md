# 02 · Landscape system (the only mode)

The app is **landscape-only**. This document defines the enforcement, the grid, the breakpoints,
the safe areas, and the landscape composition rules for every screen family.

---

## 1 · Enforcement (code-level, applied in the first implementation phase)

| Layer | Rule |
| --- | --- |
| `AndroidManifest.xml` | `android:screenOrientation="sensorLandscape"` on `MainActivity`; `android:resizeableActivity="true"` |
| `MainActivity` | `requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE`; keep `configChanges` for `screenSize|smallestScreenSize|screenLayout|keyboardHidden|orientation` so rotation never recreates the activity |
| Compose | A `DsLandscapeFrame` root composable enforces a landscape aspect: in a portrait window the app shows the **"Turn your device" card** — an honest, illustrated state, not a squashed layout |
| Lint/CI | A unit test asserts the manifest orientation attribute and that `DsLandscapeFrame` reports `isLandscape = false` for portrait sizes |
| Tablets/foldables | Landscape on every form factor; foldables use the hinge as a layout seam (deck and stage can sit side by side) |

**Never**: a portrait fallback layout, a portrait "phone mode", or a locked-out device.

## 2 · Reference frame

- **16:9 is the design reference** (e.g. 1600 × 900 dp, 1920 × 1080 dp).
- The app renders at the device's real landscape size; the *design* frame is a guide, not a
  constraint. Layouts must be fluid between 4:3 (1.33) and 21:9 (2.33) without letterboxing the
  interaction area.

## 3 · Breakpoints (by **short side**, because landscape inverts width/height)

| Tier | Short side | Typical devices | Columns | Deck height (mode A) | 3D stage share |
| --- | --- | --- | --- | --- | --- |
| **XS** | < 320 dp | 640 × 320 phones | 4 | 58 % | 42 % (band only) |
| **S** | 320–479 dp | 800 × 360, 915 × 412 | 6 | 52 % | 48 % |
| **M** | 480–599 dp | 960 × 540, small tablets, foldables open | 8 | 48 % | 52 % |
| **L** | 600–839 dp | 1280 × 800, 1366 × 768 | 10 | 44 % | 56 % |
| **XL** | ≥ 840 dp | 1600 × 900, 1920 × 1080, TV | 12 | 40 % | 60 % |

Tier is computed from `BoxWithConstraints` at runtime, so a foldable unfolding moves the layout
live. No width-based ternaries scattered in screens — a single `DsWindowSize` value object is
injected.

### 3.1 · Phase P0, as built (31 December 2026)

The table above is the **target** composition of the finished campus. Phase P0 ships the
landscape foundation without any 3D art, so it lands two deliberate differences:

| Item | Target (§3) | Phase P0, as built | Why |
| --- | --- | --- | --- |
| Stage share | 42–60 % of the height | a **slim band of 64–96 dp** (`DsLayoutPolicy.p0StageBandDp`), capped at 34 % of the window | P0 adds no 3D content: a 60 % band of empty sky would take the working area away from the screens that already work. The band shrinks further (to a 24 dp minimum) when the child enlarges the text. P2 replaces it with `DsWindowSize.stageHeightFraction`. |
| Deck width | centred 720 dp sheet on L/XL (§6.1) | full width minus the grid margin | the parent area keeps dense tables and reports; narrowing the deck to 720 dp would cut them before P6 re-lays them out. |
| Deck content | 12-column grid inside the deck | the existing screens keep their own layout, the shell only owns the sheet, the insets and the scroll | P0 re-flows, it does not redesign. The tier metrics are already available to every screen through `LocalDsWindowSize`. |

Everything else in this document is implemented as written: the manifest lock, the portrait
"turn your device" card, the safe-area padding, the tier table, the RTL rule (only the deck
mirrors) and the 200 % text-scale rule (the deck scrolls, the stage shrinks).

The pure rules live in `app/src/main/kotlin/com/digitalschool/app/ui/layout/DsLayoutPolicy.kt`
(tiers, insets, mirroring, text scale) and are unit-tested without Android or Compose.

## 4 · Grid, spacing and safe areas

- **Grid:** 12 columns, 24 dp gutter, outer margin 32 dp (L/XL), 24 dp (M), 16 dp (S/XS).
  Column width = (usable − margins − gutters) / columns.
- **Spacing scale (v2):** 4 / 8 / 12 / 16 / 24 / 32 / 48 dp. `DsSpacing` keeps its v1 values and
  adds `xxxl = 48.dp`.
- **Radius (v2):** sheet 24, card 20, button 16, chip 12, pill 999, HUD badge 10.
- **Elevation (v2):** three levels only —
  `deck` (0, 12, 32, 18 %), `floating` (0, 6, 18, 12 %), `hud` (0, 2, 8, 10 %).
- **Safe areas:** apply `WindowInsets.safeDrawing` (cutouts, gesture bars) as **additional**
  padding on top of the grid margins; never subtract them twice. Minimum interactive inset: 24 dp
  from any screen edge for child-facing primary actions.
- **Touch targets:** ≥ 48 dp everywhere, 56 dp for child primary actions, 64 dp for the "big"
  play/answer targets in the classroom.

### 4.1 Aspect-ratio adaptation of the 3D stage

| Device aspect | Stage behaviour |
| --- | --- |
| 16:9 (1.78) | Native framing; hero prop centred at 44 % height |
| > 2.0 (21:9) | **Safe frame**: the 3D camera keeps a 16:9 "safe band"; the extra width is filled with an illustrated pillar (campus wall, curtain, shelf) instead of stretching |
| < 1.6 (4:3) | Camera pulls back 8 % and the hero band grows; the deck takes a fixed 44 % and scrolls |
| Any | The stage never letterboxes with black — side pillars are always art |

## 5 · Layout primitives (new, Compose)

| Primitive | Purpose |
| --- | --- |
| `DsLandscapeFrame` | Root: enforces landscape, applies safe-area insets, hosts stage + deck |
| `DsStage` | 3D/illustration surface with a hero band, safe-frame pillar painting and vignette |
| `DsDeck` | The clay sheet: header, scrollable body, action bar; owns scroll and focus order |
| `DsDeckHeader` | Title, subtitle, step dots/progress, back affordance — always 56 dp tall |
| `DsActionBar` | Bottom-anchored primary action (56 dp) + secondary, always reachable by thumb |
| `DsSidePanel` | Wide-tier variant of the deck for mode B (Split Stage) |
| `DsWindowSize` | Tier/columns/insets value object |
| `DsObjectFocus` | Moves keyboard/focus to a 3D hotspot's 2D twin (see §8) |

## 6 · Screen-family layout rules

### 6.1 Child home / hub (mode A)
- Stage: full-bleed courtyard, camera `cam_courtyard`, hero band = the courtyard's central well.
- Deck: bottom-anchored, 46 % (L) / 52 % (S) height, contains today's plan card, quick actions and
  the friend strip.
- Wide (L/XL): the deck is a centred 720 dp sheet, not full width, so the courtyard stays visible
  on both sides.

### 6.2 Subject wing / lessons list (mode A)
- Stage: the wing's hero prop framed by `cam_wide`, character host idle in the band.
- Deck: subject title, chapter accordion, lesson rows (56 dp), each row shows the step-type icon
  and the real duration.

### 6.3 Classroom / lesson player (mode B on L+, mode A below)
- **Mode B (L/XL):** stage 42 % (left in LTR, right in RTL) showing the teaching set; deck column
  holds caption bubble, the task, answer cards and the action bar.
- **Mode A (S/M):** stage top 48 %, deck bottom.
- The caption bubble is **pinned to the stage edge** (bottom of the stage band), so the child reads
  the caption while watching the demonstration.
- Answer options are 2×2 grid on L+, single column on XS/S, never below 64 dp tall.

### 6.4 Studios (reading / writing / speaking / drawing) (mode B on L+)
- Writing: the tracing board lives **in the stage** (a real 3D slate board) with the guide
  character beside it; the deck holds the score/hint and the gallery of strokes.
- Drawing: full-bleed 2D canvas over a dimmed 3D studio backdrop (no 3D camera motion while drawing).
- Speaking: stage shows the talking circle; the deck holds the consent/record controls.

### 6.5 Games (mode A)
- Stage: the playground set. The deck holds score, rules and the next action. Score is real
  (existing `Games` engine) — never a fake counter.

### 6.6 Parent area (mode C)
- No 3D behind the data except a 22 % courtyard window in the header on L+.
- Two-column layout on L+ (list | detail), single column with tabs on S/M.
- Dense tables remain horizontally scrollable with sticky first column; never truncate numbers.

## 7 · RTL in landscape

| Element | Mirrored? | Note |
| --- | --- | --- |
| Deck layout, columns, paddings, back chevrons | **Yes** | Automatic via `LayoutDirection` |
| Text | **Yes** | Locale-driven; lesson text keeps its own direction |
| Subject/room labels | Yes | |
| 3D stage geometry | **No** | The world does not flip; a mirrored world reads as a different place |
| 3D hotspot positions | **Yes** (hit-testing + HUD labels only) | The object stays where it is; its label and its tap zone mirror to keep the layout balanced |
| Writing/tracing board | **Yes, explicitly** | The guide's dot pattern and the child's stroke start point mirror; the hand/pen model flips |
| Camera framing | No | `cam_*` presets are direction-neutral; framing is computed on the deck's side, not the world's |
| Progress / step dots | Yes (order) | Reading order reverses with the deck |

**Rule:** *the world is a place; the deck is a language.* Only the deck and the explicit tracing
board mirror.

## 8 · 3D hotspot ↔ 2D twin rule

Every interactive 3D object has a **2D twin** in the deck (a card, chip or button with the same
label and icon).

- TalkBack never traverses the 3D surface; it traverses the deck's 2D twins in reading order.
- A tap on a 3D hotspot and a tap on its 2D twin perform the same action.
- The 3D hotspot shows a focus ring only when its twin has keyboard/TalkBack focus
  (`DsObjectFocus`), so the highlight never gets lost.

## 9 · Density, text and controls in landscape

- Landscape height is the scarce resource: the deck's header (56 dp) + action bar (64 dp) +
  safe insets leave the usable body ≈ 300 dp on a 640 × 360 phone.
- Body text ≥ 16 sp, child captions 18–20 sp, headings 24–28 sp (the deck gains a slightly larger
  type scale than portrait because the eye travels horizontally).
- **No text below 13 sp** anywhere, including chips and counters.
- The deck scrolls vertically; the stage never scrolls.

## 10 · Input

| Input | Behaviour |
| --- | --- |
| Touch | Primary. All targets ≥ 48 dp; drag on the stage orbits the camera, drag on the deck scrolls |
| Keyboard/D-pad (TV) | Focus ring on deck controls; 3D hotspots focusable through their 2D twins; "select" = primary action |
| Mouse | Same as touch; the cursor becomes a soft clay dot over interactive objects |
| Stylus | Writing studio uses pressure if available (scoring stays geometric) |

## 11 · What the landscape system guarantees (acceptance)

1. No portrait layout exists in the codebase; the manifest locks landscape and a CI test asserts it.
2. Every screen composes correctly from 640 × 320 to 1920 × 1080 with no clipped text.
3. At 200 % font scale, decks scroll and stages shrink to the band minimum; nothing is cut off.
4. In Urdu (RTL), the deck mirrors and the stage does not; both remain fully usable.
5. TalkBack traverses the deck only, in reading order, and every 3D hotspot is reachable through
   its twin.
