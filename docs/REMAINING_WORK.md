# Remaining-work ledger (updated 2 January 2027)

Directive §12 requires unfinished items to be listed with their reason and the remaining work.
This is that list — nothing here is claimed as done.

## A · Work that is still open

| # | Item | State | Why it is still open | Remaining work |
| --- | --- | --- | --- | --- |
| R1 | **3D avatar upgrade** (directive §4) | not started | The Stage 7b pilot renders a real GLES2 Momo with measured FPS, but it is procedural, has no bundled model file, and has no idle/talk/celebrate animations; it is also reachable only from parent settings, not from the child flow | Bundle a real model asset under `app/src/main/assets/`, add procedural idle/talk/celebrate animation states, wire the avatar into the child lesson flow, keep the truthful 2D fallback, and re-verify FPS on real hardware |
| R2 | **Letter-buddy characters** (Abc/Alif/Bey/Jeem) | **done 2027-01-02** | — | See §B: the cast is drawn as original Compose art, placed in its two approved worlds only, and documented in `docs/design/characters/letter-buddies.md`. Not done on purpose: buddy **animation clips** (they arrive with the 3D phase) and re-cutting the **launcher mark** (an owner decision — the shipped icon already carries the four buddy nameplates) |
| R3 | **Story-page narration clips** | **done 2027-01-02** | — | See §B: 16 clips (8 story pages × EN/UR) generated, registered and guarded by verifier check **ST-1** + `StoryNarrationTest`. The clips are still *synthetic placeholders* — that is R4, not R3 |
| R4 | **Human voice recording** | not started | Every one of the 981 clips is a build-time synthetic placeholder, labelled `synthetic = true` in the registry and disclosed in parent settings | Record human narration for all 981 lines, swap the assets in place, flip the entries to `recorded`, and keep the synthetic set as fallback |
| R5 | **Device / emulator acceptance** | blocked on hardware | Directive §11 and `docs/RELEASE.md` §4 need judgement about looks, sound, RTL, TalkBack and low-end hardware, which no CI can make. The functional path is now *written* as an instrumented journey (R8) but has never executed, so nothing is automated yet | Run the 14-row checklist: EN/UR walkthroughs, RTL mirroring, TalkBack, 200 % font scale, clip playback + focus, background stop, 3D fallback, offline airplane-mode run |
| R6 | **Production signing + store rollout** | deferred by owner to the final release (decision 2027-01-02) | The wiring is done (Gradle reads the keystore from env, CI decodes it from secrets, R8 + `apksigner` are verified) but the keystore itself and the Play Console account live outside the repository, and the owner signs personally as the last step. Day-to-day QA installs the **debug test artifact** instead | Owner generates the upload keystore, adds the four CI secrets, then produces the Play-ready AAB and writes the listing and rollout plan. `docs/RELEASE.md` §1/§3 carry the commands |
| R7 | **Content growth** | **done 2027-01-02 (ongoing by nature)** | — | Four authored batches: 51 new chapters / 226 lessons (484 lessons, 85 chapters), and the 45 generated "Review:" padding lessons are gone — every shipped lesson is authored. Growth continues the same way: write lessons in `tools/content-gen/extra-content*.mjs`, regenerate, `sync_narration_registry.py`, re-run the verifier |
| R8 | **Instrumented UI journey** | written, compiled, **never executed** | The journey exists and CI compiles it on every push, but no emulator has booted on this repository's runners: three attempts (runs 53305433810, 53307873753, 53310337893) all timed out — the last with a 30-minute boot budget and `/dev/kvm` present | Run it where hardware acceleration really works: a KVM-capable self-hosted runner (`gh workflow run ci.yml -f journey=true`) or a local `./gradlew connectedDebugAndroidTest` on a device. Record the report before anything claims the device journey passed |

## B · Work that is complete

| Area | Result | Where the evidence lives |
| --- | --- | --- |
| Curriculum | 15 packs / 484 lessons across 85 chapters, 0 validator errors, five class levels, **no generated padding lessons** | `node tools/content-gen/build-content.mjs --check`, `ContentGrowthTest` |
| R7 · Content growth | 167 authored lessons in 37 new chapters — batch 1: animals, neighbourhood, helping at home, road safety, community helpers, action rhymes, living/non-living, everyday duas, tanween, mouse & keyboard, lines & shapes, transport; batch 2: describing words, Urdu counting, compare & measure, water & air, cities & places, five pillars, sukoon, patterns, drawing on a computer, plants, feelings, listening well; batch 3: rhyming words, Urdu sawal-jawab, story sums, animal homes, rooms at home, trying again, town & village, rest & sleep, bedtime rhymes, drawing a face, computer care, voice & volume, wuzu | `tools/content-gen/extra-content.mjs`, `tools/content-gen/extra-content-batch2.mjs`, `tools/content-gen/extra-content-batch3.mjs`, `docs/VERIFICATION.md` §8 |
| Narration | 981 bundled clips (489 EN + 492 UR), 100 % of shipped captions **and story pages** in both languages, fallback **none**, no runtime TTS | `tools/content-gen/verify_narration.py`, `tools/content-gen/sync_narration_registry.py`, `docs/NARRATION_COVERAGE.md` |
| Install weight | bundled narration 17.0 MiB + packs 0.9 MiB. CI artifact sizes at this head (batch 4, run 53323247143): release APK **17.55 MB**, release AAB **20.36 MB**, debug **33.68 MB**; at batch-3 head they were 15.88 / 18.65 / 32.00 MB — one content batch costs about **+1.7 MB**. (Artifact zips, not extracted APKs; the APK is already compressed inside.) | `gh api repos/…/actions/runs/<id>/artifacts`; `AssetBudgetTest` fails past a 26 MiB bundled-asset budget |
| R3 · Story narration | every page of both bundled stories is narrated in EN and UR (16 clips, one per page per language); verifier check **ST-1** + `StoryNarrationTest` guard the contract | `tools/content-gen/gen_narration_mp3.py --from-registry`, `app/src/test/kotlin/com/digitalschool/app/model/StoryNarrationTest.kt` |
| R2 · Letter buddies | the four buddies are drawn in Compose from a locked palette, appear only in the English and Qaida worlds (classroom pose follows the lesson flow), never speak, and have a character sheet | `app/src/main/kotlin/com/digitalschool/app/model/LetterBuddies.kt`, `ui/components/LetterBuddyFigure.kt`, `docs/design/characters/letter-buddies.md`, tests `LetterBuddiesTest` / `BuddyPoseTest` / `LetterBuddyFigureTest` |
| QA build identity | the debug artifact is named by version + commit; parent settings → **Build info** states version, commit, build time and which signing key was used; debug builds are labelled `-test` | `.github/workflows/ci.yml`, `app/build.gradle.kts`, `app/src/test/kotlin/com/digitalschool/app/util/BuildIdentityTest.kt` |
| Registry hygiene | one entry per caption, one clip per entry, no orphan files, no stale entries | verifier checks CAP-1, CAP-2, REG-1..3, MP3-1, MP3-2 |
| Release path | runtime speech synthesis removed from `app/src/main`; persisted toggle drives the bundled player | `NarrationPlayer`, `AppStore.init`, verifier check TTS-1 |
| Tests | JVM/Robolectric suite covering registry, player, packs, flow, revision, rewards, studios, parent tools, backup, PIN, Room DAOs, 3D math | `app/src/test/kotlin` |
| R8 · Instrumented journey (**written, not run**) | one landscape QA journey — first launch → profile → courtyard → lesson → the option the pack marks correct → summary → earned badge — as instrumented code that CI compiles; every assertion is a `testTag`, never a localized label | `app/src/androidTest/kotlin/com/digitalschool/app/ui/JourneyInstrumentedTest.kt`, `docs/VERIFICATION.md` §7 + §7.1 (why it has not run) |
| Test-tag contract | the tags the journey taps are declared and guarded on the JVM, so a renamed tag fails in seconds instead of after a merge | `app/src/test/kotlin/com/digitalschool/app/ui/JourneyTagContractTest.kt` |
| Docs | master requirements reconciliation, release checklist, verification matrix, coverage report, this ledger | `docs/` |
| CI | content check → narration verifier → unit tests + lint + instrumented assemble → debug & release APKs → Room schema export → coverage artifact; the emulator journey job exists but is opt-in, because no emulator boots on these runners | `.github/workflows/ci.yml` |

## C · Rules that keep this ledger honest

1. A green CI run is evidence, not acceptance — visual, audio and device behaviour stay with the
   owner checklist.
2. Nothing is called a human recording, a 3D model or a verified device behaviour unless it is.
   The synthetic flags, the 2D fallback and the "not verified" notes stay in the code and the UI.
3. New content is never deleted to make narration coverage look better; missing clips are
   reported as missing.
4. Every batch updates the registry, the tests, the coverage report and this ledger together.
