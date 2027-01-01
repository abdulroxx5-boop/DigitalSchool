# Digital School — Master Requirements v2 (owner directive, 1 January 2027)

The owner supplied a new master build directive for a **full upgrade**. It is recorded here
verbatim-in-substance and reconciled against THIS repository (a fresh-start codebase the owner
approved on 2026-12-31). Where the directive references artifacts that exist only in the
original reference project, this document says so explicitly — nothing is claimed that does
not exist here. Per the directive: work proceeds autonomously, batch after batch, and the
**final APK is delivered only after the plan completes** (CI verification artifacts on every
push remain part of the evidence discipline).

## A · The directive (owner's words, preserved)

1. **Project safety and architecture** — inspect first, preserve existing changes, stay on the
   current branch, preserve the mainline launcher flow
   (`com.abcadventure.MainActivity -> com.abcadventure.ui.AppRoot` in the reference project),
   do not build/restyle the legacy `com.abcadventure.app` prototype screens, preserve existing
   navigation/lessons/questions/scoring/mastery/attempts/child profiles/progress/screen-time
   and parent data flow.
2. **Identity/theme/UI/artwork** — visible name **Digital School**; polished child-friendly
   Compose UI; English + Urdu incl. RTL; coherent theme across all screen families; consistent
   artwork for **Abc, Alif, Bey, Jeem** (do not replace with unrelated characters); verify
   theme propagation.
3. **App icon** — full launcher icon set (regular/round/adaptive, all densities) visibly
   including the main characters with their Urdu letter identity **and 123**; recognizable at
   small sizes; inspect rendered result, not just the XML.
4. **3D avatars** — real bundled 3D models via an actual renderer, idle/talking/celebration
   animations, offline; truthful static/low-power fallback; never call a 2D image a 3D avatar;
   report blockers explicitly instead of pretending.
5. **Navigation and complete flow** — onboarding, profiles/gate, language & class selection,
   home + child navigation, classrooms → subjects → chapters → lessons → lesson player,
   stories library/reader with questions, games world/scoring/retry, activities & studios
   (reading, writing/tracing, speaking, coloring), rewards, planner, certificates, offline
   backup, settings, parent dashboard; stop narration on leaving a screen; no silent/duplicate
   playback.
6. **Lessons, questions, scoring, child data** — support every step type (welcome, teach,
   listen, pick, trace, speak, match, summary, …); preserve MCQ, tracing evaluation, speech
   evaluation, matching, feedback, retry, completion criteria, scoring; write attempts through
   the existing data layer; never delete content to ease narration.
7. **Content** — audit all packs; if available run
   `node tools/content-gen/build-content.mjs --check` expecting
   **`Content OK: 15 packs, 263 lessons, 0 errors`** (raised from 13/233 on owner curriculum
   directive 2027-01-01 — all 14 subject worlds now have packs); cover English, Urdu, maths, science, GK,
   Islamiyat, Qaida, art, computer, EVS, life skills, social studies, rhymes; keep narration
   sources separate (story pages ≠ lesson steps ≠ studio ≠ UI).
8. **Audio — NO runtime TTS fallback** — final narration must use **bundled offline English
   and Urdu MP3 clips**; runtime Android TTS is **completely forbidden** in the finished app;
   build-time synthetic clip generation is allowed but must be labeled synthetic; exact
   full-text + exact-language registry matching (only whitespace trim/collapse allowed);
   generate exact new clips for missing lines instead of playing different text; truthful
   missing-audio state and documented skip behavior; preserve speaker sequence completion,
   line-start callbacks, stop/interruption behavior and isSpeaking state; never fake playback.
   (Legacy 150 cues / 160 root MP3s of the reference project are preserved there; none exist in
   this fresh-start repo — the registry is built fresh and this is recorded.)
9. **Registry, assets, tests, documentation** — after every narration batch update text
   registry, asset paths, MP3 assets + headers, unit tests, coverage docs and the remaining
   count; report coverage/fallback honestly; final target fallback status **none**.
10. **Implementation order** — audit → branding/theme/art/icon → navigation → lessons/data →
    narration registry & clips → 3D avatars → games/stories/activities/studios →
    rewards/parent/settings/backup → tests/CI/device verification/documentation/delivery.
11. **Verification and acceptance** — content validation, registry/source comparisons,
    language checks, asset existence, MP3 headers, registry coverage; unit tests +
    compileDebugKotlin + assembleDebug + lint (CI in this sandbox); **green CI is not visual or
    audio acceptance**; device/emulator verification required; report remaining workload and
    unverified items exactly.
12. **Final delivery** — commit/push completed batches to the current branch; clean documented
    state; final APK only at the end; unfinished items listed with reason + remaining work.

## B · Reconciliation against this repository (truthful)

| Directive item | State in THIS repo (fresh start, 2026-12-31/2027-01-01) | Action |
|---|---|---|
| Mainline flow `com.abcadventure.*` | No `com.abcadventure` code exists here; the mainline is `com.digitalschool.app.MainActivity → ui.DsApp` | Preserve as-is (equivalent of the directive's intent); no legacy screens exist to restyle |
| App name Digital School | Done since Stage 1c (launcher label + strings) | Verify only |
| Theme/UI/RTL/bilingual | Done Stages 1a–1d (tokens, 294 strings/locale, RTL) | Maintain; verify on device per checklist |
| Characters Abc/Alif/Bey/Jeem | Not present; the owner-approved cast is Momo (Stage 1b concept selection) | **NEW work:** introduce Alif/Bey/Jeem letter-buddy characters (original Compose art) as the Urdu-letters cast alongside Momo, and an "abc" letters buddy — used in Qaida pack visuals + icon |
| Icon with characters + 123 | Current icon predates the cast | **NEW work (Batch A):** new launcher icon artwork incl. letter buddies + 123, resized per density + adaptive foreground; inspect rendered PNG |
| 3D avatars, animations, bundled models | Stage 7b pilot: real GLES2 renderer, procedural mesh (no bundled model file), no animations yet | **NEW work:** bundle the mesh as a real model asset, add idle/talk/celebrate procedural animations, keep truthful 2D fallback; no "static 2D = 3D" claims |
| Full flow screens | Stages 1d–6 cover onboarding → profiles → class → home → lessons/classroom → stories/reader → games → studios (reading/writing/speaking/drawing/gallery) → rewards → parent gate/dashboard/settings/certificates/backup | Preserve; story-page questions and "welcome/listen/match" step types are NEW where missing (see §D) |
| Step types | teach/pick shipped; trace = writing studio; speak = speaking studio; welcome/listen/match/summary: summary exists (classroom SUMMARY), welcome/listen/match are NEW step types | **NEW work:** extend Lesson schema + reducer + content for welcome/listen/match where content requires |
| Content 13 packs / 233 lessons | 1 pack / 11 lessons | **NEW work (Batch A):** `tools/content-gen/build-content.mjs` builds the packs deterministically; `--check` prints `Content OK: 15 packs, 263 lessons, 0 errors` (13 packs / 233 lessons original target raised on owner curriculum directive 2027-01-01 to add Health & PE + Communication worlds); CI gates it |
| Bundled MP3 narration, no runtime TTS | Stage 7a pilot uses on-device TTS (honestly disclosed) — now superseded | **NEW work:** `NarrationRegistry` (exact-text, exact-language) + bundled synthetic MP3s (generated in batches, labeled synthetic) + sequence player (line-start callbacks, stop, isSpeaking); **runtime TTS removed from the release path** when the registry player lands; honest missing-audio state + documented skip; coverage + remaining count reported per batch; final target fallback status none |
| Legacy 150 cues / 160 root MP3s | Do not exist in this repo (fresh start; recorded in Stage 0a audit) | Nothing to preserve — registry built fresh; documented |
| Screen-time parent data | Not built yet | **NEW work:** honest per-session duration tracking shown on the parent dashboard |
| Content-gen tool `tools/content-gen` | Did not exist | **NEW work (Batch A):** tool created; Node 22 available in sandbox; CI runs `--check` |
| Green CI ≠ acceptance | Already the standing discipline | Device checklist (`docs/RELEASE.md` §4) remains the acceptance gate |

## C · Batch schedule (implementation order per directive §10)

- **Batch A ✅ DONE (run 53115091383 green):** requirements + reconciliation; content-gen tool;
  **15 packs / 263 lessons** generated deterministically (validator-clean, all five class
  levels); multi-pack loader + CI/test updates; **new launcher icon** (characters + 123);
  CI green.
- **Batch B ✅ DONE (run 53121068585 green):** narration architecture — `NarrationRegistry`
  (exact text+language → bundled MP3 asset, whitespace-only matching, synthetic/recorded flag);
  `NarrationPlayer` (MediaPlayer, audio focus, line-start callbacks, stop, isSpeaking, honest
  missing-asset result); lesson/story flow switched from on-device TTS to bundled clips;
  runtime TTS removed from narration; **first 10 synthetic MP3 clips** registered under
  `assets/audio/narration/{en,ur}/`; parent settings shows real coverage %; unit tests
  (NarrationRegistryTest 10 + NarrationPlayerTest 5); CI green with all 3 artifacts.
- **Batch C–E (in progress):** narration clip batches (10/turn via
  `tools/content-gen/gen_narration_mp3.py`), each registered in `NarrationRegistry.seedRegistry()`
  with registry + tests + docs updated together; exact remaining count reported each batch;
  coverage target = every registered narration line has a bundled clip (fallback status none).
- **Batch F:** 3D avatar upgrade — bundled model asset + idle/talk/celebrate animations;
  letter-buddy visuals in Qaida/lessons.
- **Batch G:** story-page questions + welcome/listen/match step types; screen-time tracker on
  the parent dashboard.
- **Batch H:** full test/lint/CI sweep, coverage docs, remaining-work ledger, **final APK
  delivery** (only now, per directive).

## D · Honest constraints recorded up front

- The sandbox speech tool synthesizes **up to 10 clips per turn** — the narration workload is
  therefore batched and the exact remaining count is reported after every batch until the
  target (`fallback status: none` for every registered line) is reached.
- Device/emulator acceptance (visual, audio, 3D, TalkBack) stays with the owner checklist; CI
  evidence is explicitly not acceptance.
- The directive's reference-project artifacts (abcadventure code, legacy cues/MP3s,
  tools/content-gen) never existed in this repo — each is either rebuilt fresh (tool, registry)
  or documented as not-applicable, never claimed as "preserved".
