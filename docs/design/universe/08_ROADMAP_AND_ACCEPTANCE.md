# 08 · Roadmap, change map, risks and acceptance

How the approved blueprint becomes working software without deleting anything that exists today.

---

## 1 · Principles for the implementation

1. **Additive first.** Every phase adds; nothing removes. Existing screens keep working until their
   replacement is proven in the same release.
2. **One phase = one green CI.** No phase lands with a red build.
3. **The data layer, narration and curriculum are untouched** by the visual redesign except for
   read-only adapters that feed the new layouts.
4. **Honesty carries over.** Every new surface keeps the existing rules: real counts, real states,
   no fake progress, no silent failures, captions always visible.
5. **A feature flag per phase** (`DsFeatureFlags`): the new experience can be toggled off instantly
   if a device or a family struggles with it.

## 2 · Phases

### P0 · Landscape foundation *(no new visuals)* — **approved as the first implementation phase**

| Item | Detail |
| --- | --- |
| Goal | The app is landscape-only and every current screen survives the rotation |
| Changes | Manifest orientation; `MainActivity` orientation + `configChanges`; `DsLandscapeFrame`, `DsWindowSize`, `DsDeck`, `DsStage` primitives; re-layout of the existing screens onto the deck (no new art) |
| New files | `ui/layout/DsLandscapeFrame.kt`, `ui/layout/DsWindowSize.kt`, `ui/layout/DsDeck.kt`, `ui/layout/DsStage.kt`, `ui/layout/DsActionBar.kt` |
| Tests | Manifest orientation assertion; `DsWindowSize` tier table test; portrait→landscape frame test (Robolectric) |
| Gate | CI green; no clipped text at 640 × 320 and 1280 × 800, EN + UR |

**P0 — implemented (31 December 2026).** The landscape shell is in the app: `ui/layout/` holds
`DsLandscapeFrame`, `DsWindowSize`, `DsLayoutPolicy`, `DsStage`, `DsDeck`, `DsActionBar` and the
`DsFeatureFlags` escape hatch; the manifest locks `sensorLandscape` with `resizeableActivity` and
`configChanges`; `MainActivity` requests the same orientation; all 21 screen entry points compose
inside the frame. The CI gate carries the tier-table, layout-policy, manifest and frame tests.
**Still open:** the on-device half of the gate (no clipped text at 640 × 320 and 1280 × 800, EN +
UR, with TalkBack and 200 % text) needs real hardware — see `docs/RELEASE.md` §4. P1 and the rest
of the redesign stay unapproved.

### P1 · 3D engine hardening

| Item | Detail |
| --- | --- |
| Goal | The existing GLES2 renderer becomes a reusable engine for the campus |
| Changes | Material system (tokens → uniforms), light rigs, camera rig with clamps + idle drift, `.dsmesh`/`.dtex`/`.dsanim` loader + validator, LOD, texture eviction, frame-time percentiles, ambient life (sway, motes) |
| New files | `render3d/MeshLoader.kt`, `render3d/MaterialTokens.kt`, `render3d/LightRig.kt`, `render3d/CameraRig.kt`, `render3d/Assets.kt`, `tools/artwork/export_dsmesh.py` |
| Tests | Mesh parser round-trip; bounds/material validation; camera clamp maths; light-rig interpolation; texture-eviction leak test |
| Gate | Measured frame times on the reference device; no hitch > 250 ms while orbiting |

### P2 · The courtyard hub (flagship screen)

| Item | Detail |
| --- | --- |
| Goal | Home becomes a place: the courtyard hub with the five friends |
| Changes | The hub room (kit pieces + hero well + noticeboard); the deck re-layout of `ChildHomeScreen`; character compositing (billboard + contact shadow); ambient life; the walkway transition |
| New files | `render3d/environments/CourtyardHub.kt`, `ui/stage/CharacterStage.kt`, `ui/stage/WingPortal.kt` |
| Tests | Home renders in all tiers; portrait shows the turn-device card; TalkBack order unchanged |
| Gate | Home meets the frame budget on tier mid; the five friends are recognisable at 120 px |

### P3 · First five wings (English, Urdu, Maths, Science, Qaida)

| Item | Detail |
| --- | --- |
| Goal | The environment kit proves itself across five very different rooms |
| Changes | The wing kit (shell/floor/arch/shelf/bench/board/lights/plants); the five rooms with hero props and teaching objects; the wing corridor (subjects screen); the wing interior (chapters/lessons) |
| New files | `render3d/environments/WingKit.kt` + one file per wing; `ui/screens/SubjectWingScreen.kt` |
| Tests | Each wing loads and unloads 20 times without a texture leak; every wing has a 2D twin for each interactive object |
| Gate | Five wings pass the budget; the child can recognise each wing from one still |

### P4 · Remaining nine wings + annexes

| Item | Detail |
| --- | --- |
| Goal | The full campus |
| Changes | Islamiyat, GK, Art, Computer, Social Studies, Health & PE, Life Skills, Rhymes, Communication + Studio terrace, Playground, School office |
| Tests | Same as P3; a pack-driven test that every shipped subject has an environment with a matching world palette |
| Gate | 14 wings + 3 annexes, all within budget; the campus looks like one place (owner visual review) |

### P5 · Character system in 3D

| Item | Detail |
| --- | --- |
| Goal | The cast lives in the world with consistent behaviour |
| Changes | 2D-in-3D compositing for all five + four buddies; the animation library (12 clips); the interaction grammar (idle/wave/talk/listen/point/cheer/encourage/breathe/proud/sleep); the Momo full-3D pilot promoted into the world |
| New files | `render3d/characters/*`, `ui/stage/CharacterDirector.kt` |
| Tests | Clip library integrity (every clip ≤ 4.5 s, no loop > 0.25 Hz); one-character-at-a-time rule; reduced-motion degradation |
| Gate | Every screen's character placement matches the placement map; no animation overlaps narration |

### P6 · Surfaces, studios and states

| Item | Detail |
| --- | --- |
| Goal | The remaining screens get the deck treatment and the full state matrix |
| Changes | Stories, reader, games, reading/writing/speaking studios, drawing, gallery, rewards, certificates, planner, revision garden; the new guardian screens (children, reports, worksheets, privacy, backup, content health); every loading/empty/error/offline/locked state illustrated |
| Tests | Screenshot-free UI tests for state coverage (each state has a test); TalkBack order test for each screen |
| Gate | Every screen in the blueprint exists with all documented states; nothing says "coming soon" without a reason |

### P7 · Verification, performance and release

| Item | Detail |
| --- | --- |
| Goal | Evidence, not vibes |
| Changes | Perf dashboards in the avatar workshop; CI size budgets; a11y CI checks; the manual device checklist executed by the owner; release notes and the ledger update |
| Tests | Full suite; CI size guard; contrast script |
| Gate | All budgets met on named hardware; the owner's `docs/RELEASE.md` §4 checklist passes; every claim in the docs backed by a number |

## 3 · File-level change map (what will be touched, never deleted)

| Area | Files | Nature of change |
| --- | --- | --- |
| Shell | `MainActivity.kt`, `AndroidManifest.xml` | Orientation lock + insets |
| Navigation | `ui/DsApp.kt` | New routes added; existing routes unchanged |
| Layout primitives | new `ui/layout/*` | New |
| Theme | `ui/theme/DsTheme.kt`, new `DsStage.kt`, `DsMotion.kt`, `DsWorld.kt` | Extended, not replaced |
| 3D | `render3d/*` | Extended with material/light/camera/asset systems |
| Screens | `ui/screens/*` | Re-composed onto the deck; **no screen deleted**; new screens added |
| Components | `ui/components/*` | Extended (clay components stay) |
| Assets | `res/drawable-nodpi/char_*.png` | **Untouched** — the approved character art is the source of truth |
| 3D assets | new `assets/models/*`, `assets/tex/*` | New, ledger-registered |
| Data / engine / audio | `data/*`, `engine/*`, `audio/*` | **Untouched** |
| Curriculum | `assets/packs/*` | **Untouched** |
| Docs | `docs/**` | Extended with the evidence for each phase |

## 4 · Risks and mitigations

| Risk | Impact | Mitigation |
| --- | --- | --- |
| 3D cost on cheap Pakistani devices | Jank, heat, battery | Tier system, low-tier painted fallback, budgets enforced in CI |
| 3D characters drift from the approved 2D art | Loss of the approved identity | v1 uses the **approved PNGs** composited into 3D; the full-3D pilot is limited to Momo until proven |
| 14 rooms is a lot of art | Schedule | One kit + one hero prop per world; only 5 rooms in P3 to prove the kit before the other 9 |
| Landscape breaks existing screens | Regression | P0 re-flows every current screen before any new art exists |
| 2D billboards look flat in a 3D room | Visual quality | Light-matched tint + contact shadow + slight bob; the painted fallback exists for the worst case |
| RTL confusion in a 3D world | Bugs, wrong-looking UI | The world never mirrors; only the deck does; tested at every phase |
| Performance regression from ambient life | Jank | Ambient life is tier-gated and off under reduced motion |
| Scope creep (features instead of design) | Never ships | This spec is the contract; new screens require an update to `03_SCREEN_BLUEPRINT.md` |
| An AI teacher creeps in | Violates the brief | Explicitly out of scope in the package README; no generative surface is designed |

## 5 · Open decisions (owner)

| # | Question | Outcome | State |
| --- | --- | --- | --- |
| D1 | 3D runtime: in-house GLES2 vs Filament | In-house GLES2, with a 3-day measured spike published in the evidence ledger before P1 is locked | ✅ approved |
| D2 | Character fidelity: 2D-in-3D vs full 3D | 2D-in-3D for v1; Momo full-3D stays the pilot | ✅ approved |
| D3 | Campus navigation model | Walk-in from a courtyard hub | default |
| D4 | Time-of-day arc | Yes, subtle, disabled under reduced motion | ✅ approved |
| D5 | First five wings | English, Urdu, Maths, Science, Qaida | default |
| D6 | Landscape everywhere including the parent area | Yes | default |
| D7 | Guardian screens now or deferred | Designed now (they exist in settings as text today) | default |
| D8 | Letter buddies in 3D for v1 | No — 2D billboards only | default |

**Approved first implementation phase:** **P0 only** (landscape foundation). The engine, the
campus and the environments stay unbuilt until P0 has been reviewed.

## 6 · Measured spike for D1 (before P1 is locked)

A 3-day comparison on the reference device, published in the evidence ledger:

| Measure | In-house GLES2 | Filament / SceneView |
| --- | --- | --- |
| APK delta | ~0 (already present) | +1.5–3 MB (measured) |
| Cold start impact | 0 | measured |
| Peak memory for one wing | measured | measured |
| Frame times (95th pct) on tier mid | measured | measured |
| Material/lighting fidelity | clay-matte, baked shadows | measured + PBR |
| Maintenance cost | ours | Google's release cadence |
| Offline/licence | none | Apache-2.0, no runtime network |

The winner is chosen on **measured numbers**, not on preference. If Filament wins on fidelity by a
meaningful margin without breaking the APK/memory budgets, the format in §B4 changes accordingly.

## 7 · Definition of done for the whole redesign

1. Every screen in `03_SCREEN_BLUEPRINT.md` exists, in landscape, in EN and UR.
2. All 14 wings and 3 annexes exist, within the performance budgets.
3. The five friends and four buddies appear with the approved appearance and the documented roles.
4. TalkBack, 200 % font scale, reduced motion, RTL and colour-blind checks pass.
5. Every offline promise holds: no network permission, all assets bundled, narration unchanged.
6. Nothing that existed before has been deleted or reduced in function.
7. Every number claimed in the docs is measured on named hardware.
8. The owner's `docs/RELEASE.md` §4 device checklist passes.
