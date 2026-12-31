# Digital School — build plan and evidence ledger

**Status: Stage 1a–1b complete (design system + representative frames); awaiting owner design review before Stage 1c.** Display name confirmed by owner: **Digital School**. Owner approved a **fresh start** (2026-12-31): no parity claims to any unreferenced app. Digital School is a native, offline-first Android learning app for ages 2–7 and their guardians. This document describes what to build, not what a child can use today.

## 1 · Discovery snapshot — 31 December 2026

Baseline `6bb7bdb`, branch `arena/3d581537-digitalschool`. `git ls-tree -r --name-only HEAD` returned only `README.md`; its entire original content was `# DigitalSchool`. No untracked reference files were present. The GitHub default-branch contents API likewise listed only the README. The following inventory concerns **this checkout**, not a verdict on a separate reference project.

| Implemented here | Partially implemented / unverified | Not implemented here |
|---|---|---|
| Repository and title | Five classes, thirteen subjects, 233 lessons/13 packs and nine games are brief-supplied reference figures, not measured coverage | App modules, Gradle wrapper/catalog, generator, packs, Room schemas, tests |
| No running screen found | Navigation, Compose components, theme and 2D character behavior cannot be traced without source | All child and parent screens; no screenshots or `docs/ui-concepts/` PNGs |
| No shipped media found | Speaker, NarrationScript, legacy MP3 cue registry, teacher mapping, character specs and `docs/CHARACTER_PIPELINE.md` were not supplied | Verified recordings, installed-voice evidence, licensed illustrations, rigged models and renderer |
| Audit and staged checklist in this README | No prior pending-work list, build logs or device results supplied | CI workflow, APK or published release |

**Build evidence:** `gh run list -L 1 --json databaseId,status,url` → `[]`; GitHub API counts for `actions/runs`, `actions/artifacts` and `releases` → 0 each. No latest run to inspect, no APK download. Lint, unit/UI tests, assembly and device checks were not run: no Android project exists yet. No prototype capability is credited to production. If reference materials arrive, audit the main module and legacy package separately: trace routes → screen actions → repositories, raw assets → manifest/license → playback call sites, and generated packs → validated counts per class. Catalogue every concept PNG as direction only, never as an app capture.

## 2 · Delivery order and tracking

`[x] DONE` requires evidence; `[ ] PARTIAL` means some evidence exists but a gate remains; `[ ] NOT DONE` is queued; `[ ] BLOCKED` names the missing input. Tick individual rows only after their checks pass. Do not turn a design tick into a feature tick.

| Check | Milestone / dependency | Deliverable and exit evidence |
|---|---|---|
| [x] DONE | 0a · discovery | Source tree, README and remote build/artifact inventory inspected (above). |
| [x] DONE | 0b · plan | Navigation, visual proposal, architecture, stage gates and handoff protocol documented here. |
| [ ] BLOCKED | 0c · reference reconciliation | Need reference URL/archive and concepts to verify old behavior, catalog, rights and coverage. Alternatively owner can authorize a fresh start without parity claims. |
| [x] DONE | 1a · small visual tasks first | Owner locked: name “Digital School”, fresh start. Delivered `docs/design/`: DESIGN_TOKENS.md (colors/type/geometry/motion/responsive), SCREEN_STATES.md (routes + state matrix), 23 original icons, 4 original motifs, bilingual type specimen, asset ledger with provenance (`ASSET_LEDGER.md`). |
| [x] DONE | 1b · representative designs | Six high-fidelity frames in `docs/design/frames/`: Home, Lesson, Parent report — English + Urdu RTL; Urdu lesson shows honest voice-unavailable state; Urdu parent report shows honest insufficient-data state. Momo bunny concept sheet selected by owner (2 candidates). `docs/design/README.md` holds the review checklist. Designs are not screenshots. |
| [ ] NOT DONE | 1c · buildable UI foundation | Pin compatible stable AGP/Kotlin/JDK/SDK, commit wrapper + checksum and version catalog; Compose Material 3 shell, locale resources, token components and preview fixtures. CI validates resources, lint, tests, emulator startup and uploads debug APK. Require green run and downloadable artifact before expansion. |
| [ ] NOT DONE | 1d · whole-app visual system and artwork, after review + skeleton | Cover every family below with layouts, responsive previews, original local UI art, state variants and asset ledger. Check collisions, contrast, RTL, touch and text scaling. No dummy destinations in the child build. Runtime completion is tracked separately. |
| [ ] NOT DONE | 2 · profiles and safe persistence | Implement onboarding, isolated profiles, secure parent gate, migration fixtures and confirmed deletion. Pass lockout, recovery, isolation, migration and file cleanup tests. |
| [ ] NOT DONE | 3 · curriculum and classroom, needs 2 | Ship reviewed bilingual packs; build/runtime validation, class-filtered navigation and attempt transaction. Emulator: create → Home → select lesson → answer/retry → summary → relaunch and verify same child's progress. |
| [ ] NOT DONE | 4 · daily learning, needs 3 | Due revision, mastery signals, bounded daily plan, badges and parent aggregates; verify fixed-clock boundaries, empty history, duplicate events, thresholds and time limits. |
| [ ] NOT DONE | 5 · studios and play, needs 2–4 | Deliver one real activity per review: story reader/bookmark, reading, writing, games, speaking, drawing/colouring, gallery. Test process death, per-child state, unavailable services, genuine stroke scoring and bounded bitmap decode. |
| [ ] NOT DONE | 6 · parent tools, needs 2–5 | Settings, content health, reports, PDFs, certificates, backup/restore. Test export off main thread, malformed imports, rollback, restore as new and no-data reports. |
| [ ] NOT DONE | 7a · distinct character voices | Device capability and audio-focus pilot first; verify matrix below before claiming coverage. No cloud dependency. |
| [ ] BLOCKED | 7b · optional 3D, heavy work last | Needs approved licensed rig and device performance review. Isolate one renderer pilot; no production engine dependency or remaining cast until pilot passes. |
| [ ] NOT DONE | 8 · release | Full bilingual, accessibility, offline, tablet and low-end QA; real-device evidence, privacy/store review, release signing and staged rollout. No release on screenshots alone. |

## 3 · Screen inventory, navigation and state design

All routes below are **proposed**, not currently navigable. Child mode uses a single primary action; parent mode uses quieter surfaces and factual summaries. Parent settings, exports, deletion and microphone consent sit behind the parent gate.

| Journey | Route and principal action | Important alternatives |
|---|---|---|
| Entry | Welcome/privacy → guardian setup → create child (nickname, class, avatar, interface and lesson languages) → Home; returning family → picker → Home | No child, invalid input, loading, save failure, switch child without leaking back-stack state |
| Home | Greeting → continue or daily plan → due review or next lesson; library links to subjects, play, studios, stories, rewards | New learner gets a starting suggestion, not invented accuracy; completed budget suggests a break |
| Curriculum | Class-aware subjects → chapters → lessons → classroom → practice → summary → next/back | Hide unavailable classes' subjects; missing pack and interrupted lesson have explicit recovery |
| Classroom | Welcome → teach/listen/read → pick/match/trace/optional speak → summary (sequence from lesson data) | Visible caption, stop/replay, retry with hint, unavailable voice or ASR, skip distinct from correct |
| Play & studios | Games hub → rules → play → result; reading → passage; writing → guide → evaluated stroke; speaking → guardian consent → practice | No ranking by voice choice, no unverified game count; permission denied gets a non-speaking route |
| Creativity & stories | Drawing/colouring → save → gallery → open/confirmed delete; stories → reader → persisted page | Empty gallery, out of storage, unavailable image, restart mid-story |
| Rewards | Earned badges → reason; certificate preview → guardian print/export | Show earning criteria, never fake progress |
| Parent | PIN setup/unlock/recovery → dashboard → children, reports, time budget, PDFs, settings, privacy, backup/restore, local content health | Lockout, insufficient observations, explicit delete details, corrupted import with no writes. No pretend sync/download status |

### Visual system proposal — review before broad implementation

- **Palette:** paper `#FFF8EA`, surface `#FFFFFF`, ink `#202D32`, secondary text `#425359`, primary teal `#005C55`, secondary plum `#653E68`, success `#23653F`, warning `#794900`, error `#992F31`, control border `#6F7D78`. Use white on dark action fills. Subject accents (mint, mango, rose, sky) are pale illustration grounds, not text; identify subjects with label and symbol as well as color. Measure actual pairs (4.5:1 body, 3:1 large type/essential controls).
- **Type:** child title 32/40sp, section 24/32, body 18/28, label 16/24; parent title 24/32, report body and numerals 16/24. Start with system Urdu fallback and extra line height (~1.7 em), never fixed-height text boxes. Check glyph joins, clipping, mixed numbers and names before choosing a licensed bundled font.
- **Geometry:** spacing 4/8/12/16/24/32dp; card radius 20dp, button 16dp, chip 12dp; 0–3dp elevation. Icons 24dp inside ≥48dp targets (prefer 56dp child actions). One progress indicator with spoken step count. Empty state explains one next action; loading announces once; retry retains work. Never rely on animation, color or audio alone.
- **Art:** original local vectors of a welcoming Pakistani courtyard classroom, shaded verandah, chalkboard, book and village garden. Keep foreground text on a solid surface, not painted into art. Inventory each destination's hero, subject symbol, avatar poses and states; track asset ID, creator, source/license, dimensions, byte size, alt/decorative status and destinations. Separate UI art from per-lesson art coverage. No hotlinks, copyrighted characters or emoji passed off as finished illustration.
- **Motion/layout:** 120–220ms feedback/transition; no perpetual attention loops; reduced motion uses immediate state changes. Under 360dp stack actions, 360–599dp use one column, ≥600dp use list/detail when space permits. Short landscape and 200% type revert to scrolling stack. Use start/end padding, mirror directional navigation only. Interface locale drives layout; lesson-language text uses its own direction. Preserve TalkBack order, keyboard focus, back behavior and IME actions.
- **Three review frames:** Home: child identity above a courtyard illustration, one daily-plan card and a short activity list. Lesson: teacher beside caption, step counter, reachable replay and two large answer controls; wrong answer reveals a hint without replacing the prompt. Parent report: date range and active profile, observed attempts and study time, trend only with sufficient records. Preview data is isolated from production; review both languages on narrow phones before expanding.

## 4 · Engineering and content contracts

- Single native app module to start; feature packages, ViewModels exposing immutable UI state, pure Kotlin learning rules, repositories for curriculum, Room, DataStore, audio, renderer and files. No WebView. Review dependency need, maintenance, size, license and advisories before adding it.
- **Data before screens:** stable child ID owns sessions, attempts, revision/mastery rows, bookmarks, badges and artwork metadata/files; attempts reference versioned lesson/step IDs. Index child/time, child/lesson and child/due date. Insert attempt and derive progress in one idempotent Room transaction. Home/rewards/reports read those records. Export schemas, test upgrades, never destructive migration. Journal pending file cleanup for retry after confirmed deletion. DataStore holds small settings, not event history.
- **Parent safety:** platform-reviewed salted PIN derivation and protected storage, persisted lockout and non-destructive guardian recovery; review recovery design before implementing. No plaintext PIN/codes in logs/backups. Disable implicit OS cloud backup; no ads, analytics, accounts, open web or child identifiers in logs. Request mic only for a parent-approved speaking action; stop on background/exit. Prefer verified on-device recognition; otherwise captions/skip, never silent network use.
- **Curriculum:** reviewable versioned local packs: subject, mapping/source, chapters, levels; lessons with bilingual title/objective, duration, difficulty, tags, completion/revision policy; typed steps with bilingual captions and payloads. Validate duplicate IDs, both languages, distinct options and answer indices, one-to-one pairs, trace glyph/script, expected speech text, reachable completion, valid level/subject and licensed local media format/size/existence. Same conformance fixtures for authoring/build and runtime; generate coverage by class and subject from shipped data. Document add lesson → validate → review → pack. No invented religious text; require reviewed sources before inclusion.
- **Target catalog, not shipped coverage:** Playgroup, Nursery, KG, Advanced Pre-School, Grade 1. English, Urdu, Mathematics, Science, General Knowledge, Islamiyat, Noorani Qaida, Social Studies, Environmental Studies, Computer Basics, Life Skills, Art & Creativity, Music & Rhymes. Draft content/art only for approved objectives.
- **Learning:** typed state machine distinguishes shown, attempted, retried, skipped and completed; resume from durable checkpoints. Schedule revision by recent evidence and due date within a per-class time budget. Mastery is a changing learning signal, not a permanent child label. Test with a fixed clock, duplicate taps, missed days, no attempts and insufficient time. Compare recognized words only; never report phoneme accuracy.
- **Files:** guardian-initiated versioned JSON via system file picker; validate schema, references, counts, nesting and byte cap before a transaction that maps IDs to a new child. Initial proposal: exclude drawings/practice images, disclose before export and import; do not import broken gallery references. Test truncated, oversized and incompatible inputs and rollback. Use bounded images and background PDF/JSON work.

## 5 · Cast, audio and optional renderer gates

| Stable proposed ID | Role | English distinct voice | Urdu distinct voice |
|---|---|---|---|
| haroon | child/family | Not verified | Not verified |
| zimal | child/family | Not verified | Not verified |
| bibi | family | Not verified | Not verified |
| momo | bunny mascot | Not verified | Not verified |
| kiki | lion cub mascot | Not verified | Not verified |

Teacher Zara, Sana, Hamza, Alia, Bilal, Yusuf and Nadia: separate instructional channel. Verify actual subject assignments from reference rather than guessing. No shipped 2D fallback exists in this checkout: build and verify original 2D first. No real distinct voice, recording, model or animation combination is verified here.

- **Audio:** registry keyed by character + lesson/dialogue locale, separate from teacher profiles. Explicitly assigned greetings/story/game lines only. Enumerate usable installed offline voices, preview with guardian, persist choice, recheck after restart. When no distinct voice is verified, default to caption-only with explanation; never swap identities silently. Captions follow current line even when muted. Serialized queue with utterance IDs, stale callback rejection, audio focus, stop/pause/replay, release on exit/background. Recording manifest specifies asset ID, transcript, language, duration/byte limits, format, sample rate, level normalization and provenance. Reject missing/duplicate/unlicensed entries. No voice cloning or external service. Test mapping, missing assets/language, focus/cancel/restart; audition each claimed pairing in airplane mode with/without Urdu voice. Never affect scores.
- **3D:** propose one original Momo pilot only after art approval. Local GLB ledger: author/license, meter scale, ground origin, skeleton, texture and LOD budget, exporter versions, named clips. Test idle/talk/listen first; final cast also needs think/point/celebrate/encourage/write. Blendshape claims require actual rig channels. Stable character/event interface drives either renderer. Isolate Filament/SceneView evaluation; one active model, bounded cache, background asset reads, lifecycle cleanup, static reduced-motion pose and automatic 2D on failure/pressure. Compare APK delta, cold start, peak memory and frame times against 2D on named hardware before rollout. Publish only measured numbers and real captures; no lip-sync claim for talk loops.

## 6 · Verification and handoff policy

CI from first skeleton: wrapper/JDK/SDK verification → pack validation → unit tests → Android lint/resources → debug assembly → instrumented Room/Compose smoke → upload APK. Require passing checks before merge; do not suppress failures to get green. Record exact toolchain/API and artifact URL per build. Planned Android commands (not runnable yet): `./gradlew testDebugUnitTest lintDebug assembleDebug` and `./gradlew connectedDebugAndroidTest` on a documented emulator. Test parser, planner, tracing, speech comparisons, PIN/recovery, upgrades, transactions, isolation, deletion and restore failures; UI tests cover language independence, navigation, error recovery and process restart.

Manual release checklist: [ ] airplane-mode core journey; [ ] Urdu RTL + mixed-language lesson; [ ] Urdu voice present/absent and ASR denied; [ ] TalkBack traversal + 200% text; [ ] small phone/tablet/landscape; [ ] tracing and gallery under memory pressure; [ ] PDFs open/print; [ ] restore to new child, then confirm deletion affects only that child; [ ] signed build, data-safety disclosure and guardian privacy review. Record device, OS, steps, expected/actual result and real capture. For failures, link log → root cause → fix → rerun.

**At every handoff:** update the matrix with changes, exact command/device and evidence, what remains/blocks, and APK link or “no APK produced.” Current handoff is documentation and design direction only; no APK exists.

## 7 · Decision log and Stage 1a–1b deliverables (2026-12-31)

| Decision | Outcome |
|---|---|
| Display name | **Digital School** (owner-confirmed; “ABC Adventure” dropped) |
| Reference app | None supplied → **fresh start** authorized; no parity claims |
| Order | Small visual tasks → representative frames → owner review → buildable foundation (per owner instruction) |

**Delivered (all original, provenance in `docs/design/ASSET_LEDGER.md`):** design tokens v1; screen/route/state map; 23-icon original family; 4 original motifs (courtyard, chalkboard, book, sprout); bilingual type specimen; 6 representative frames (Home/Lesson/Parent × English/Urdu) including honest voice-unavailable and insufficient-data states; Momo concept sheet (owner-selected). Review checklist: `docs/design/README.md`.

**Next decision:** approve the design direction (or request specific changes), then Stage 1c builds the Compose foundation with CI and a downloadable debug APK before any screen is mass-produced. Paid art, commissioned audio, external services and irreversible data policy changes still require separate approval.
