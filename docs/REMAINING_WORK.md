# Remaining-work ledger (31 December 2026)

Directive §12 requires unfinished items to be listed with their reason and the remaining work.
This is that list — nothing here is claimed as done.

## A · Work that is still open

| # | Item | State | Why it is still open | Remaining work |
| --- | --- | --- | --- | --- |
| R1 | **3D avatar upgrade** (directive §4) | not started | The Stage 7b pilot renders a real GLES2 Momo with measured FPS, but it is procedural, has no bundled model file, and has no idle/talk/celebrate animations; it is also reachable only from parent settings, not from the child flow | Bundle a real model asset under `app/src/main/assets/`, add procedural idle/talk/celebrate animation states, wire the avatar into the child lesson flow, keep the truthful 2D fallback, and re-verify FPS on real hardware |
| R2 | **Letter-buddy characters** (Alif/Bey/Jeem + abc buddy) | not started | Directive §2 asks for a consistent cast; the repo currently ships the Momo character plus clay-style originals | Draw the buddies as original Compose art, use them in the Qaida pack visuals and the launcher icon, and document the character sheet |
| R3 | **Story-page narration clips** | not started | Directive §7 keeps narration sources separate, so the 8 story pages (16 lines, EN + UR) are not lesson-step captions and were never registered | Generate and register 16 bundled clips (one per story page per language) with the same exact-text contract, then re-run `tools/content-gen/verify_narration.py` |
| R4 | **Human voice recording** | not started | Every one of the 516 clips is a build-time synthetic placeholder, labelled `synthetic = true` in the registry and disclosed in parent settings | Record human narration for all 516 lines, swap the assets in place, flip the entries to `recorded`, and keep the synthetic set as fallback |
| R5 | **Device / emulator acceptance** | blocked on hardware | Directive §11 and `docs/RELEASE.md` §4 require a real device run; the sandbox has no emulator or device | Run the 13-row checklist: EN/UR walkthroughs, RTL mirroring, TalkBack, 200 % font scale, clip playback + focus, background stop, 3D fallback, offline airplane-mode run |
| R6 | **Production signing + store rollout** | blocked on accounts/keystore | The release build is debug-signed so an alpha APK is installable; a real keystore and a Play Console account are outside the repository | Generate the upload keystore, wire the signing config, produce a Play-ready AAB, write the listing and the rollout plan |
| R7 | **Content growth** | optional | 15 packs / 303 lessons cover the owner curriculum directive; more lessons can always be added | Add lessons, regenerate packs with `tools/content-gen/build-content.mjs`, then add the new captions' clips and re-run the verifier |
| R8 | **Instrumented UI journey** | not started | All tests are JVM/Robolectric; no instrumentation test drives the Compose navigation | Add an androidTest journey: pick child → open lesson → answer a step → finish → see the reward |

## B · Work that is complete

| Area | Result | Where the evidence lives |
| --- | --- | --- |
| Curriculum | 15 packs / 303 lessons, 0 validator errors, five class levels | `node tools/content-gen/build-content.mjs --check` |
| Narration | 516 bundled clips (258 EN + 258 UR), 100 % of shipped captions in both languages, fallback **none**, no runtime TTS | `tools/content-gen/verify_narration.py`, `docs/NARRATION_COVERAGE.md` |
| Registry hygiene | one entry per caption, one clip per entry, no orphan files, no stale entries | verifier checks CAP-1, CAP-2, REG-1..3, MP3-1, MP3-2 |
| Release path | runtime speech synthesis removed from `app/src/main`; persisted toggle drives the bundled player | `NarrationPlayer`, `AppStore.init`, verifier check TTS-1 |
| Tests | JVM/Robolectric suite covering registry, player, packs, flow, revision, rewards, studios, parent tools, backup, PIN, Room DAOs, 3D math | `app/src/test/kotlin` |
| Docs | master requirements reconciliation, release checklist, verification matrix, coverage report, this ledger | `docs/` |
| CI | content check → narration verifier → unit tests + lint → debug & release APKs → Room schema export → coverage artifact | `.github/workflows/ci.yml` |

## C · Rules that keep this ledger honest

1. A green CI run is evidence, not acceptance — visual, audio and device behaviour stay with the
   owner checklist.
2. Nothing is called a human recording, a 3D model or a verified device behaviour unless it is.
   The synthetic flags, the 2D fallback and the "not verified" notes stay in the code and the UI.
3. New content is never deleted to make narration coverage look better; missing clips are
   reported as missing.
4. Every batch updates the registry, the tests, the coverage report and this ledger together.
