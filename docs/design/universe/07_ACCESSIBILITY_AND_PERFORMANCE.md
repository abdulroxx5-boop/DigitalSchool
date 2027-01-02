# 07 · Accessibility, RTL and performance

Two engineering contracts that decide whether the universe is shippable. Both are written to be
measurable and testable, not aspirational.

---

# Part A · Accessibility

## A1 · TalkBack and focus

| Rule | Detail |
| --- | --- |
| The 3D stage is **one** node | Announced as e.g. "Maths wing: counting bazaar with a balance scale. Haroon is here." Never a list of 3D children |
| The deck carries everything | All text, controls and state are in the deck and are traversed in reading order |
| 3D hotspots have 2D twins | Every interactive 3D object has a deck control with the same label; the twin holds the a11y node and the focus |
| Focus is visible | `focusRing` (3 dp `#005C55`) on the focused control **and** a matching ring on its 3D twin |
| No focus traps | The deck scrolls independently; focus follows the scroll |
| Announcements | Step changes: "Step 2 of 5. Which letter comes next?" · correct: "Correct." · wrong: "Not this time. Here is a hint." · page change: "Page 2 of 4" · reward: "Badge earned" |
| Politeness | Correct/wrong feedback is announced politely, not interrupting; errors assertively |
| Labels | Every icon-only control has a content description; decorative art and characters are `null` |

## A2 · RTL

| Rule | Detail |
| --- | --- |
| Locale drives direction | `AppCompatDelegate.setApplicationLocales` (already shipped) decides deck direction |
| The world does not mirror | 3D geometry, cameras and lighting are direction-neutral |
| Hotspot labels mirror | A 3D object's label/HUD chip mirrors to keep the composition balanced, but the object itself stays put |
| The tracing board mirrors | The writing studio's guide pattern and stroke start point flip in Urdu |
| Mixed-direction text | Bidi is left to the platform; no manual glyph reversal; English words inside Urdu lessons keep their own direction |
| Numerals | Interface numerals follow the interface language; lesson numerals follow the lesson language (existing `UrduNumbers` helper) |

## A3 · Text scaling and layout resilience

- The app must be usable at **200 % font scale**. The deck scrolls; the stage shrinks to the band
  minimum (30 % height); nothing is clipped and no control is pushed off-screen.
- No fixed-height text containers; Urdu line height ≥ 1.7 em; buttons grow with their label.
- Minimum text size 13 sp; child captions 18 sp minimum.

## A4 · Motion, sound and colour

| Rule | Detail |
| --- | --- |
| Reduced motion | Camera drift off, character idle becomes a still pose, celebration becomes a 200 ms fade, ambient life off, time-of-day cross-fade off |
| No motion-only meaning | Correctness never depends on animation, colour or audio alone |
| Colour-blind safety | Subject identity = label + symbol + colour; correct/incorrect use **shape + text + colour** (a check-mark glyph and "Correct" text, not green/red alone) |
| Contrast | Body text ≥ 4.5:1, large text and essential icons ≥ 3:1, measured in CI |
| Sound is optional | All audio can be turned off; captions remain; no sound-only instructions |
| Haptics | Optional gentle feedback on correct/wrong where supported; never required |

## A5 · Motor and reachability

- Child primary actions ≥ 56 dp; classroom answers ≥ 64 dp; nothing interactive below 48 dp.
- Primary actions sit within the bottom third of the landscape screen (thumb reach).
- No gesture is the only way to do something (swipe has a button equivalent).
- Double-tap-and-hold is never required.

## A6 · Accessibility acceptance

| Test | Method |
| --- | --- |
| TalkBack traversal of every screen | Manual checklist + an instrumented test asserting focus order matches the deck's reading order |
| 200 % font scale, EN and UR | Manual + screenshot review at 640 × 320 and 1280 × 800 |
| Reduced motion | Manual; animations verified absent (not merely faster) |
| Colour-blind simulation | Manual with a colour-blind filter on the answer and success states |
| Contrast | CI script over the token pairs |

---

# Part B · Performance

## B1 · Budgets (per device tier)

| Metric | Low tier | Mid tier | High tier | How it is measured |
| --- | --- | --- | --- | --- |
| Frame rate | 30 fps | 60 fps | 60 fps | `Choreographer` frame times, 5 s sample |
| Frame budget | 33 ms | 16.6 ms | 16.6 ms | 95th percentile |
| Draw calls / frame | ≤ 60 | ≤ 120 | ≤ 200 | Renderer counter |
| Triangles on screen | ≤ 25 k | ≤ 60 k | ≤ 120 k | Renderer counter |
| Texture memory | ≤ 16 MB | ≤ 48 MB | ≤ 96 MB | `GLES20.glGetTexLevelParameter` estimate + asset accounting |
| Vertex buffer | ≤ 4 MB | ≤ 12 MB | ≤ 24 MB | Asset accounting |
| APK growth (3D + art) | ≤ 8 MB | ≤ 12 MB | ≤ 18 MB | CI size diff per release build |
| Cold start | ≤ 2.6 s | ≤ 2.0 s | ≤ 1.6 s | CI benchmark on a reference device |
| Warm start to Home | ≤ 1.2 s | ≤ 0.9 s | ≤ 0.7 s | Same |
| Resident memory | ≤ 180 MB | ≤ 260 MB | ≤ 340 MB | `dumpsys meminfo` |
| Battery (30 min lesson) | ≤ 9 % | ≤ 6 % | ≤ 5 % | Measured on a reference device |

**Hard rules**

1. No frame may exceed 250 ms (a hitch budget) during a lesson; the 3D stage pauses when the app is
   backgrounded (already implemented in the pilot) and when the child is drawing.
2. Only **one** environment is resident at a time; wings are loaded on demand and evicted.
3. Textures are uploaded once per wing and released on eviction (no leaks across 100 navigations).
4. The 3D renderer never runs on the guardian screens (except the avatar workshop).

## B2 · Device tiers (auto-detected, user-overridable in settings)

| Tier | Detection | Behaviour |
| --- | --- | --- |
| `tier_low` | GLES2 with < 2 GB RAM, or a failed capability probe | 2D illustrated scenes, no ambient life, simplified shadows, 30 fps cap, 1× texture scale |
| `tier_mid` | Default | Full 3D, ambient life on, 1024² shadows, 60 fps |
| `tier_high` | ≥ 4 GB RAM, GLES3 reported | 2048² shadows, extra props, 60 fps, higher texture scale |

The tier is **visible and overridable** in the avatar workshop and settings (never a silent
downgrade — a notice appears when the app downgrades).

## B3 · Level of detail

| Object | LOD0 (far / low tier) | LOD1 (near / mid) | LOD2 (close / high) |
| --- | --- | --- | --- |
| Characters (billboards) | 1 texture, no shadow | 1 texture + contact shadow | 1 texture + shadow + light tint |
| Hero prop | Simplified mesh (≤ 2 k tris) | Full mesh (≤ 8 k tris) | Full mesh + detail decals |
| Kit furniture | Bounding-box impostor | Simplified mesh | Full mesh |
| Foliage | Cross-billboard | Cross-billboard + sway | Clustered mesh, sway |

## B4 · Asset pipeline and format

**Decision: keep the in-house GLES2 renderer; do not add a 3D engine dependency** (decision D1),
pending a measured spike (`08_ROADMAP_AND_ACCEPTANCE.md` §6).

**Format `.dsmesh` (custom, compact):**

| Section | Content |
| --- | --- |
| Header | magic `DSM1`, version, mesh count, bounds, material count |
| Meshes | index buffer (u16), quantised positions (i16, ±8 m, 1 mm steps), octahedral normals (i16), UVs (u16 normalised) |
| Materials | index → token name (`mat_clay_matte`, …), base colour, roughness, specular, metal, texture id |
| Textures | separate `.dtex` (PNG/ASTC-ready), referenced by id |

- Expected compression: ~1.5–2.5× smaller than glTF for our low-poly clay content.
- No dependency, no licence questions, fully offline, and the loader is ~200 lines of Kotlin.
- A **validator** (JVM unit test) checks: bounds inside the room, no missing textures, material
  tokens exist, triangle budget respected.

**Animations `.dsanim`:** clip table (name, duration, loop), per-clip tracks of position /
rotation (quaternion) / scale keys for named nodes, 30 fps, linear/smooth interpolation.

**Authoring:** Blender → a small in-repo export script (`tools/artwork/export_dsmesh.py`, to be
written in the implementation phase) → validator → in-app preview in the avatar workshop.

## B5 · Fallback ladder (never a blank space)

| Level | Condition | What the child sees |
| --- | --- | --- |
| 1 · Full 3D | GLES2 available, tier ≥ mid | The room, the host character, ambient life |
| 2 · Lite 3D | tier low, or memory pressure | The room without ambient life, simplified shadows, 2D character billboards |
| 3 · Painted scene | GLES2 unavailable or renderer error | A high-quality **2D painted** version of the room (authored per wing) behind the deck |
| 4 · Deck only | Renderer init fails repeatedly | The illustrated deck with the world's palette and a notice explaining why ("This device can't show 3D pictures — everything still works.") |

The app never crashes for 3D reasons, never blocks the lesson, and **never claims to show 3D when
it does not** (the pilot's honest 2D fallback pattern is kept and extended).

## B6 · Offline & data

- All 3D assets, textures, audio and fonts ship in the APK — no runtime download, ever.
- No INTERNET permission (already true).
- The 3D renderer holds no user data; lesson state stays in the existing Room layer.
- Cache eviction on memory pressure: textures released, room meshes dropped, the deck is unaffected.

## B7 · Measuring and reporting

- The app exposes a **measured** frame-time readout in the avatar workshop (percentiles, not averages
  only) — the same honesty rule the pilot already follows.
- CI records APK size deltas per phase; a phase that exceeds its budget must justify it in the
  evidence ledger.
- Performance claims are only made with numbers from named hardware; "smooth" without numbers is
  not accepted.

## B8 · Performance acceptance per phase

| Phase | Gate |
| --- | --- |
| P1 (engine) | Measured frame times on the reference device; 100 navigation cycles with no leak (texture memory returns to baseline ±5 %) |
| P2–P4 (environments) | Each wing meets its budget on tier mid; one wing fits the low tier fallback |
| P5 (characters) | Billboard compositing costs < 1.5 ms/frame for 5 characters |
| P7 (release) | Full lesson journey on the reference device at 60 fps (mid tier) with no hitch > 250 ms |
