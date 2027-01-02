# Verification & evidence matrix — Phase 4 (31 December 2026)

This document records what Phase 4 actually verified, with the command that produced each
piece of evidence. Green CI is **not** visual, audio or device acceptance: the hardware
checklist in `docs/RELEASE.md` §4 remains the acceptance gate and is still open.

- Branch: `arena/3d581537-digitalschool` (PR #1 → `main`)
- Scope: the bundled-narration contract (directive §8/§9), release-path honesty (§11), and the
  remaining-work ledger (§12).

## 1 · Automated evidence (runs on every push)

| # | Check | Command | Result |
| --- | --- | --- | --- |
| V1 | Curriculum packs validate | `node tools/content-gen/build-content.mjs --check` | `Content OK: 15 packs, 484 lessons, 0 errors` (was 303, of which 45 were generated padding — see §8) |
| V2 | Unit tests + lint + APKs | `./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease` (CI) | green — runs 53273843479 (push) and 53273839431 (PR); 125 JVM/Robolectric test methods across 18 test classes |
| V3 | Narration contract | `python3 tools/content-gen/verify_narration.py` | `ALL CHECKS PASSED`, fallback status **none** |
| V4 | Registry ↔ pack captions | same script (check CAP-1/CAP-2) | 258/258 EN and 258/258 UR captions covered, 0 stale entries |
| V5 | Assets exist and are real MP3s | same script (check REG-1/MP3-1) | 516/516 assets present, every file starts with an ID3/MPEG header |
| V6 | One clip per caption | same script (check REG-3) | no duplicate asset path, no duplicate (text, language) pair |
| V7 | No orphan clips | same script (check MP3-2) | every MP3 on disk is referenced by the registry |
| V8 | No runtime speech synthesis | same script (check TTS-1) | no `TextToSpeech` / `android.speech.tts` in `app/src/main` |
| V9 | Strings parity | resource review (both locales) | 306 strings in `values/` and `values-ur/` |

V3 runs in CI as the gate **Verify narration coverage, assets and MP3 headers** and its report
is uploaded as the `DigitalSchool-narration-coverage` artifact. The generated report lives in
`docs/NARRATION_COVERAGE.md`.

## 2 · Directive-by-directive state

| Directive item | State | Evidence |
| --- | --- | --- |
| §1 safety/architecture | done | mainline `MainActivity → ui.DsApp` untouched; branch-only work |
| §2 identity/theme/UI/RTL/bilingual | done (device check open) | tokens + 306 strings/locale + `supportsRtl` + `localeConfig`; visual check in `docs/RELEASE.md` §4 |
| §3 app icon | done | launcher icon set with characters + 123; rendering inspected on PNG |
| §4 3D avatars | **partial** | real GLES2 renderer + measured FPS, but no bundled model asset and no idle/talk/celebrate animations yet — see `docs/REMAINING_WORK.md` |
| §5 navigation and flow | done | onboarding → profiles → class → home → lessons → stories → games → studios → rewards → parent tools; narration stops on screen exit |
| §6 lessons/questions/scoring/data | done | welcome/listen/match/teach/pick/trace/speak/summary step types; attempts written through Room in one transaction; no content deleted to ease narration |
| §7 content audit | done | 15 packs / 303 lessons, validator-clean, all five class levels |
| §8 bundled MP3 narration, no runtime TTS | done | 516 bundled clips, 100 % of shipped captions in both languages, runtime TTS removed from the app source (V8) |
| §9 registry/assets/tests/docs | done | `NarrationRegistry` 516 entries, `NarrationRegistryTest` 516-count + dedup + asset-uniqueness guards, coverage report, remaining-work ledger |
| §10 implementation order | done | Batches A–E and the Phase 4 batch shipped in order; ledger below |
| §11 verification and acceptance | **partly done** | everything automatable is automated (V1–V9); device/emulator acceptance is still open by design |
| §12 final delivery | pending the open items | final APK is produced by CI on every green run; the release build is debug-signed (honest note in `docs/RELEASE.md`) |

## 3 · Findings Phase 4 raised and fixed

1. **Ten stale narration entries.** The first pilot clips (Batch B) still pointed at captions
   from the pre-Batch-A curriculum ("Let's count with Momo: one, two, three!", "Tap the number
   three.", the Urdu equivalents, "Sort foods by kind.", the old Urdu letter-A line). Those
   captions no longer exist in the shipped packs, so the registry was not a 1:1 map of the
   content. The ten entries and their ten now-orphan MP3 files were removed; the registry is
   now exactly 258 EN + 258 UR = 516 entries, one per shipped caption. No pack content was
   touched.
2. **Runtime `TextToSpeech` still in the app source.** `VoiceNarrator`/`CharacterVoices` were
   already unwired from the lesson/story flow, but the engine code still shipped in the APK and
   `AppStore.init` still called into it. Both files, their unit test and six unused
   availability strings were deleted; the persisted narration toggle now drives
   `NarrationPlayer` (bundled clips) instead. The release path can no longer synthesize speech.
3. **Verifier fidelity.** The first version of the verification script compared the registry
   *source* against pack captions without decoding Kotlin string-literal escapes (`\u2019`),
   which produced false "missing caption" reports. The script now decodes escapes exactly the
   way the compiler does, and it treats stale registry entries as a failure instead of a note.

## 4 · Explicitly NOT verified (owner checklist)

- Real-device playback of the bundled clips, audio focus, interruption and background stop.
- Visual check of every screen in EN and UR, RTL mirroring, TalkBack traversal, 200 % font
  scale, small-screen layout.
- 3D avatar performance and animation on real GLES2 hardware.
- Whether the *synthetic* voice is acceptable to a child audience (all 516 clips are
  build-time placeholders, labelled as such in the registry and in parent settings).
- Play Store listing, production signing and rollout.

These are the rows of `docs/RELEASE.md` §4 and they need a real device or a device farm;
nothing in this repository can substitute for them.

## 5 · Update — QA batch, 2 January 2027

Rows V1–V9 above stay as the Phase 4 record. This batch changed narration coverage and added
the QA build identity, so the current numbers are:

| # | Check | Command | Result |
| --- | --- | --- | --- |
| V10 | Story pages are narrated (new verifier check **ST-1**) | `python3 tools/content-gen/verify_narration.py` | `story pages: 8 pages, lines covered en 8/8, ur 8/8` — `ALL CHECKS PASSED` |
| V11 | Registry ↔ captions ↔ assets after the story batch | same script | `registry entries: 532 (en 266 / ur 266)`, `bundled clips: en 266 / ur 266`, fallback status **none** |
| V12 | Story contract also guarded in the test suite | `./gradlew testDebugUnitTest` → `StoryNarrationTest` | 5 tests: page↔clip mapping, per-language asset folder, one clip per page, real MP3 container on disk, no double registration |
| V13 | Build identity is stamped into every build | `./gradlew testDebugUnitTest` → `BuildIdentityTest` | debug build reports `-test`, commit matches a SHA shape, build time carries UTC, debug never claims production signing |
| V14 | Strings parity | resource review (both locales) | 330 strings in `values/` and `values-ur/` |

Reproducing the story clips: `pip install lameenc` (optional encoder) then
`python3 tools/content-gen/gen_narration_mp3.py --from-registry`. The generator only ever
creates **missing** clips, never overwrites one, and is deterministic (seeded from the caption
text + language). The clips it writes are labelled `SYNTHETIC build-time placeholder …` inside
the file (ID3v2.4 TIT2) and `synthetic = true` in the registry — they are not recordings, and
`docs/REMAINING_WORK.md` R4 keeps that open.

## 6 · Update — letter buddies, 2 January 2027

Closes ledger R2 (buddy art, placement and character sheet). Evidence:

| # | Check | Command | Result |
| --- | --- | --- | --- |
| V15 | Buddy placement rules: English + Qaida only, plate lookup by letter, locked palette, 5 poses, bilingual strings | `./gradlew testDebugUnitTest` → `LetterBuddiesTest` | 13 tests, incl. "abba" must not claim the Ba plate and no buddy in the other 13 worlds |
| V16 | Buddies are drawn **only** by the approved screens (a source-level rule, not a visual one) | same, `buddies are only drawn by the approved screens` / `no other screen borrows a buddy` | allowed set = `LetterBuddyFigure.kt`, `LessonsScreens.kt`, `ClassroomScreen.kt` |
| V17 | Lesson flow → pose mapping (welcome/teach/question/hint/success/summary; a wrong answer stays calm) | `./gradlew testDebugUnitTest` → `BuddyPoseTest` | 5 tests over every `FlowPhase` × hint state |
| V18 | The Compose art composes, is tagged and announces itself to TalkBack | `./gradlew testDebugUnitTest` → `LetterBuddyFigureTest` | 3 tests: `buddy-<id>` tags, content description "Abc the letter buddy", plate glyphs and names as real text |
| V19 | Strings parity after the buddy batch | resource review | 336 strings in `values/` and `values-ur/`, EN-only/UR-only key diff empty |

**Not verified by these rows** (and not claimed): how the drawn buddies *look* next to the approved
bitmaps — that is a visual judgement for the owner device checklist (`docs/RELEASE.md` §4, new
row 14); TalkBack wording is verified only as a semantics property; buddy animation clips do not
exist yet (static poses only).

## 7 · Update — instrumented journey on a real device, 2 January 2027

Closes ledger **R8**. Until now every test composed one screen at a time; nothing proved that the
navigation graph, the shipped curriculum pack and the real persistence agree with each other on a
device. This batch adds that half.

| # | Check | Command | Result |
| --- | --- | --- | --- |
| V20 | The QA journey on a real device: first launch → profile → courtyard → subject → lesson → the option **the pack itself marks correct** → summary → rewards shows the earned badge | `./gradlew connectedDebugAndroidTest` (CI job `instrumented-journey`, API 34 emulator) | **NOT RUN — no evidence yet.** The journey compiles and its contract is guarded, but three CI attempts never booted an emulator (§7.1). This row stays open until a run says otherwise |
| V21 | The reward screen stays honest on its own: Steady Star is never awarded from session data | same, `rewardsScreen_isReachableAndHonestOnItsOwn` | asserts `badge-earned-steady` is absent — also **not run** |
| V22 | The journey cannot pass by tapping every option, and cannot reach the summary through a wrong answer | same | by design the correct index comes from the loaded pack and a `try again` state fails the run — a design property, **not yet exercised** |
| V23 | Assertions never depend on a label: every assertion is a `testTag` | test design | the same journey passes in the English and the Urdu interface |
| V24 | Tag contract: every tag the journey taps is still applied by the screen that owns it, and the journey taps nothing undeclared | `./gradlew testDebugUnitTest` → `JourneyTagContractTest` | 3 JVM tests — this is the cheap half that runs on every PR in seconds |
| V25 | The instrumented sources stay wired: runner declared, `androidTestImplementation` deps present, at least one `@Test` in the journey file | same | guards against a **green emulator job that ran zero tests** |

### 7.1 · The emulator never booted: what three CI runs actually showed

| Run | What was tried | Result |
| --- | --- | --- |
| 53305433810 | API 34 `google_apis`, default 600 s boot budget | `Timeout waiting for emulator to boot` — no test results at all |
| 53307873753 | API 34 AOSP `default` image | same timeout — and the raised budget had been ignored, because `boot-timeout` is not an input of that action (its real name is `emulator-boot-timeout`) |
| 53310337893 | AOSP image, `emulator-boot-timeout: 1800` | still no boot inside 30 minutes, even though `/dev/kvm` exists on that runner |

So `instrumented-journey` is now **opt-in** (`gh workflow run ci.yml -f journey=true`), advisory
(`continue-on-error`) and needs `build-test` first. It gates neither pushes nor pull requests: a job
that cannot run must not decide anything, and 35 CI minutes per push are not evidence either.

What *is* enforced on every push, and passed: `assembleDebugAndroidTest` (the instrumented code
compiles) plus V24/V25. V20–V23 need a runner where an emulator can actually boot (KVM-capable,
self-hosted) or a local `./gradlew connectedDebugAndroidTest` on a device. Until such a report
exists the device journey is **written, not proven**, and `docs/REMAINING_WORK.md` keeps R8 and R5
open for exactly that reason.

**Deliberately not verified by this** (still the owner's device checklist, `docs/RELEASE.md` §4):
how anything *looks* or *sounds*, RTL mirroring, TalkBack order, 200 % font scale, audio focus,
physical low-end performance, airplane-mode behaviour, and the Urdu-interface walkthrough. The
journey proves the functional path, not the experience — and per §7.1 it has not proved the
functional path yet either.

## 8 · Update — content growth, 2 January 2027 (ledger R7)

| # | Check | Command | Result |
| --- | --- | --- | --- |
| V26 | Packs validate at the new size | `node tools/content-gen/build-content.mjs --check` | `Content OK: 15 packs, 313 lessons, 0 errors` — and the validator now rejects any `Review:` padding lesson |
| V27 | No shipped lesson is generated padding | `./gradlew testDebugUnitTest` → `ContentGrowthTest` | 0 lessons with a `-review-` id / `Review:` title (45 shipped before this batch) |
| V28 | All 12 new chapters ship, and every lesson pairs a teach step with a pick step | same | floor 313 authored lessons, 46 chapters |
| V29 | Every growth lesson is narrated in both languages, with a real file behind the entry | same | every growth caption resolves to an entry whose asset exists and is non-empty |
| V30 | Caption ↔ registry ↔ clip coverage after growth | `python3 tools/content-gen/verify_narration.py` | `registry entries: 641 (en 320 / ur 321)`, EN 320/320 and UR 321/321 covered, fallback **none**, `ALL CHECKS PASSED` |

Batch 2 of the same ledger item (same day, same pipeline) added 12 more chapters / 56 lessons —
describing words, Urdu counting, compare and measure, water and air, cities and places, the five
pillars, sukoon, patterns, drawing on a computer, plants, feelings, listening well — authored in
`tools/content-gen/extra-content-batch2.mjs`:

| # | Check | Command | Result |
| --- | --- | --- | --- |
| V31 | Packs validate at the batch-2 size | `node tools/content-gen/build-content.mjs --check` | `Content OK: 15 packs, 369 lessons, 0 errors` |
| V32 | Batch-2 chapters ship and stay padding-free | `./gradlew testDebugUnitTest` → `ContentGrowthTest` | 24 growth chapters present, 0 `-review-` lessons, floor 369 |
| V33 | Batch-2 captions registered and on disk | same + `python3 tools/content-gen/verify_narration.py` | `registry entries: 753 (en 376 / ur 377)`, 100 % both languages, fallback **none**, `ALL CHECKS PASSED` |

Batch 3 (same day) added 13 chapters / 56 more lessons — rhyming words, Urdu sawal-jawab, little
story sums, animal homes, rooms in my home, trying again, town and village, rest and sleep, bedtime
rhymes, drawing a face, computer care and safety, voice and volume, wuzu step by step:

| # | Check | Command | Result |
| --- | --- | --- | --- |
| V34 | Packs validate at the batch-3 size | `node tools/content-gen/build-content.mjs --check` | `Content OK: 15 packs, 425 lessons, 0 errors`, still zero padding lessons |
| V35 | Batch-3 chapters ship, are paired teach+pick, and are narrated | `./gradlew testDebugUnitTest` + `python3 tools/content-gen/verify_narration.py` | `registry entries: 865 (en 432 / ur 433)`, 100 % both languages, fallback **none**, `ALL CHECKS PASSED` |

Batch 4 (same day) added 14 chapters / 59 more lessons — sound starters, opposites, Urdu letter
names, family words, numbers 11–20, sorting, weather and seasons, kindness to parents, cut-and-paste
craft, first words on the keyboard, my country Pakistan, counting rhymes, food groups, please/sorry/
thank you — and put the install-size question on record:

| # | Check | Command | Result |
| --- | --- | --- | --- |
| V36 | Packs validate at the batch-4 size | `node tools/content-gen/build-content.mjs --check` | `Content OK: 15 packs, 484 lessons, 0 errors`, still zero padding lessons |
| V37 | Batch-4 captions registered and on disk | `python3 tools/content-gen/verify_narration.py` | `registry entries: 981 (en 489 / ur 492)`, 100 % both languages, fallback **none**, `ALL CHECKS PASSED` |
| V38 | Bundled assets stay inside a declared budget | `./gradlew testDebugUnitTest` → `AssetBudgetTest` | narration 17.0 MiB + packs 0.9 MiB under the 26 MiB budget; every referenced clip exists and is > 512 B; CI shipped **17.55 MB** release APK / **20.36 MB** AAB at this head vs 15.88 / 18.65 MB at batch-3 head (run 53321243222) — ≈ **+1.7 MB per content batch** |

**What changed in the numbers, without spin:** lessons 303 → 484 while **removing 45 generated
padding lessons** and adding 226 authored ones; registry 532 → 981 entries; bundled clips 532 → 981,
all still labelled synthetic (R4 stays open). Bundled audio is the dominant share of the shipped
artifacts, so further growth is an install-size decision, not a free win: batch 4 measured
**+1.67 MB** on the release APK artifact (15.88 → 17.55 MB) and **+1.71 MB** on the AAB
(18.65 → 20.36 MB) for 59 lessons and 116 clips. `tools/content-gen/sync_narration_registry.py` is what
keeps caption ↔ entry ↔ file in agreement for future growth instead of hand-counted entries.

**Not claimed:** the new lessons are unreviewed by a teacher — they follow the existing packs'
level bands and pedagogy (one teach caption, one pick question, a hint), and the Qaida tanween
chapter states the sounds the way the existing harakaat chapters do. Whether the wording suits a
specific school curriculum is an owner/teacher judgement, and content review has never been a CI
checkable property.
