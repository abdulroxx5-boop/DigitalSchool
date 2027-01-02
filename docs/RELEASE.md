# Release & Handoff — Digital School

Stage 8 record. Everything here is **process truth**: what ships, how it is built, what still
requires hardware, and what a store submission must disclose. Nothing on this page claims a
verification that has not happened.

---

## 1 · What ships today (alpha)

**QA decision (2 January 2027, owner):** day-to-day testing runs on the **debug test build** from
CI. Production signing is deliberately the **last** step and the owner performs it personally in
the final release PR — nothing before it is a store artifact, and nothing waits on the keystore.

| Item | Value |
|---|---|
| Version | `0.8.0-stage8` (versionCode 8); debug QA builds report `0.8.0-stage8-test` |
| Build identity | parent settings → **Build info** states version · commit · build time · which signing key was used, so a device report can always be matched to a build |
| Application ID | `com.digitalschool.app` |
| Min / target SDK | 26 (Android 8.0) / 35 |
| Languages | English + Urdu interface (`values`, `values-ur`, localeConfig, RTL) |
| Permissions | **`RECORD_AUDIO` only** — guardian-consented speaking practice; no `INTERNET` permission, the build literally cannot call out |
| Backup rules | `allowBackup=false` — child data is excluded from platform cloud backup |
| Signed with | debug key while signing is deferred (disclosed in-app and in the CI log); the CI-secrets keystore path is wired and takes over the moment the owner adds it — see §3 |
| R8 | Minify + resource shrinking **on** for release (`app/proguard-rules.pro`), verified in CI |
| Artifacts | `DigitalSchool-debug-apk` (**the QA build**, filed as `DigitalSchool-<version>-test-<commit>.apk`), plus `DigitalSchool-release-apk` and `DigitalSchool-release-aab` kept building so R8 + signing verification never rot |
| QA loop | download the debug artifact → install → parent settings → Build info must show the commit of the run you downloaded |
| CI gate | 262 JVM/Robolectric test methods + narration verifier (CAP/REG/MP3/ST/TTS) + lint (HardcodedText/MissingTranslation as errors) + debug APK, instrumented test APK, release APK and AAB must all build. The emulator journey job is **opt-in** (`gh workflow run ci.yml -f journey=true`) because no emulator boots on these runners — `docs/VERIFICATION.md` §7.1 |
| Journey, written but not run | `JourneyInstrumentedTest` walks first launch → profile → courtyard → lesson → correct answer → summary → earned badge, and compiles in CI. No emulator has booted on these runners, so §4 stays a **fully manual** checklist; the journey only takes rows off it once it has actually run |

## 2 · What the app contains (release notes draft, bilingual)

- Class-aware curriculum (bilingual pack, validated at build and runtime) with the classroom flow (teach → practice → summary), hints, skip, durable attempts.
- Daily plan: due revisions first, bounded by per-class time budgets; mastery shown as a changing signal, never a label.
- Studios: story reader with per-child bookmarks and a bundled clip for **every** page in both
  languages, reading word-match, writing trace with real geometric scoring, speaking practice (device-only recordings), drawing + gallery, count-and-tap game.
- Letter buddies in their two worlds only: Abc in the English lane, Alif/Bey/Jeem at their Qaida plates — drawn in-app from the locked clay palettes, posing with the lesson (wave → point → think → cheer), never speaking and never grading.
- Parent area: PIN (PBKDF2, persisted lockout, one-time recovery code), dashboard with real session stats and weekly aggregates, per-child daily screen-time limits (parent-set; child areas pause at the limit, parent corner always open), learning-report PDF, milestone certificates PDF, backup/restore (restore-as-new only), content health, voice toggle with honest availability matrix, 3D pilot behind settings.
- Captions are always visible regardless of voice availability; no ads, no tracking, no accounts, no web views, no chat.

## 3 · Signing & R8

**When:** signing is scheduled as the final release step and is performed by the owner (decision
2027-01-02). Until the keystore exists every artifact — debug and release — is signed with the
debug key, the CI log says so, and parent settings → Build info says "Signed with a test key".
The wiring below is complete already: adding the keystore changes nothing in the code.

- **Production:** the owner generates a keystore once (e.g. `keytool -genkeypair -v -keystore digitalschool-release.keystore -alias digitalschool -keyalg RSA -keysize 2048 -validity 10000`), keeps it **outside the repository forever**, and adds it to GitHub Actions secrets:
  - `ANDROID_RELEASE_KEYSTORE_BASE64` — the keystore file, base64-encoded (`base64 -w0 digitalschool-release.keystore`)
  - `ANDROID_KEYSTORE_PASSWORD` — keystore password
  - `ANDROID_KEY_ALIAS` — key alias
  - `ANDROID_KEY_PASSWORD` — key password
  CI decodes the keystore to `$RUNNER_TEMP` and `app/build.gradle.kts` reads `RELEASE_KEYSTORE_PATH` / `RELEASE_KEYSTORE_PASSWORD` / `RELEASE_KEY_ALIAS` / `RELEASE_KEY_PASSWORD` from the environment. **Key material and passwords are never committed** (`.gitignore` covers `*.keystore`, `*.jks`, `keystore.properties`). Losing the keystore loses the ability to update a published app.
- **Alpha fallback:** when the secrets are absent (e.g. fork PRs), the release build type falls back to the debug key so the CI artifact still installs for QA. That fallback is disclosed in the CI log and this document — an alpha APK/AAB is not a store artifact, and Play requires the production key.
- **R8:** release builds minify and shrink resources (`isMinifyEnabled`/`isShrinkResources` in `app/build.gradle.kts`). Keep rules in `app/proguard-rules.pro` preserve what the app finds by name: enum constants (storage keys in Room/backups/saved state), Room's generated `_Impl`, and kotlinx.serialization DTOs/serializers. CI verifies after `assembleRelease`/`bundleRelease`: `apksigner verify --print-certs`, mapping + configuration files present with the keeps recorded, and a well-formed AAB (`base/dex/`).

## 4 · Manual device verification checklist (the remaining QA gate)

No release is claimed on CI alone. Run every row on real hardware (at least one low-end device; ideally one with Urdu TTS installed and one without), record the result and date per row, and only then tick the matrix.

| # | Check | Steps | Expected | Result |
|---|---|---|---|---|
| 1 | First run & profiles | Install → welcome → create 2 children (different classes) | Both persist after force-stop; plan differs by class | ☐ |
| 2 | Offline | Airplane mode ON, cold start, full lesson + story + drawing | Everything works; no network error dialogs (there is no network code) | ☐ |
| 3 | Urdu RTL | Settings → interface language اردو → walk every screen | RTL mirroring correct, Urdu numerals, no clipped text | ☐ |
| 4 | TalkBack | Navigate home → lesson → parent gate with TalkBack | Sensible order, all 48dp+ targets reachable, icons announced | ☐ |
| 5 | 200% font | System font size max → walk key screens | No truncation; text wraps; controls stay ≥48dp | ☐ |
| 6 | Voice pilot (Urdu device) | Settings → voices: check availability matrix states | Truthful checking→available/not-on-device; captions always visible | ☐ |
| 7 | Voice pilot (no Urdu TTS) | Same on a device without Urdu voice | Urdu row honestly says "not on this device"; captions carry the lesson | ☐ |
| 8 | Audio focus | Start music app → open lesson | Music ducks/stops, Momo speaks; exiting lesson releases focus | ☐ |
| 9 | Speaking practice | Consent flow → record → listen → delete | Recording stops on exit/background; files stay app-private | ☐ |
| 10 | 3D pilot | Settings → 3D pilot: drag/zoom; FPS label | Real rotation; FPS recorded; on GLES2-less device 2D fallback shows | ☐ |
| 11 | Backup round | Export backup → change data → restore | New profiles added, existing untouched; invalid file writes nothing | ☐ |
| 12 | Deletion | Delete a child (type nickname) | Cascade delete incl. drawings; honest result banner | ☐ |
| 13 | Low-end perf | Repeat 1–2 on the slowest device | No ANR; drawing and classroom fluid; record FPS for the 3D pilot | ☐ |
| 14 | Letter buddies | Open the English and Qaida subjects; start a Qaida lesson (e.g. "Alif with fatha"), answer, get one wrong, take a hint, finish | Buddies appear **only** in those two worlds; the plate letter matches the lesson; the pose follows the step (wave → point → think → cheer) and stays calm on a wrong answer; drawn art reads as the same characters as the approved bitmaps; no buddy ever appears to speak | ☐ |

## 5 · Privacy / store review notes

- **Data collected: none.** No analytics, no ads, no accounts, no network capability (no `INTERNET` permission). All learning records, recordings and drawings stay in app-private storage.
- **Permission declaration:** `RECORD_AUDIO` — used only after a two-step guardian consent inside the speaking studio; recordings are deletable in place; capture stops on exit/background. Play Data Safety form: "No data collected, no data shared".
- **Child-directed policies:** no chat, no external links, no purchases; parental gate precedes any parent surface.
- **Content:** all text/art is original or app-drawn; provenance tracked in `docs/design/ASSET_LEDGER.md`.

## 6 · Staged rollout guidance

1. Complete §4 on hardware; paste results into the README matrix.
2. Cut the production-signed build (§3) and publish to an internal test track first.
3. Staged rollout: 10% → 50% → 100% with crash monitoring between steps.
4. Keep the Room schema artifacts per release so future migrations stay testable against every shipped baseline (the schema-baseline commit follow-up closes this loop in-repo).

## 7 · Known limitations at 0.8.0-alpha

- 7a voice matrix and 7b 3D verdicts are **pending device verification** (PARTIAL rows in README).
- One curriculum pack ships; the authoring workflow scales it later.
- Revision intervals are deliberately simple (tuning needs real usage data).
- Report/certificate PDFs are text-only until commissioned art is approved.
- Backup/restore creates new profiles per import (no merge/dedup), disclosed in the confirm dialog.
- Room schema JSON baselines are generated in CI; committing them into the repo remains a queued follow-up.
