# Letter buddies — character sheet (Abc · Alif · Bey · Jeem)

Owner-approved direction (clay v2, 2027-01-01; cast locked in `docs/design/universe/05_CHARACTER_SYSTEM.md` §1/§7).
This sheet is the reference for **every** rendering of a buddy: the approved bitmaps, the Compose
art drawn in code, and the Qaida/English screens that show them. Nothing here is a mock-up of a
screen — it is the identity the screens must match.

Status: **implemented 2027-01-02** (`app/src/main/kotlin/com/digitalschool/app/model/LetterBuddies.kt`,
`app/src/main/kotlin/com/digitalschool/app/ui/components/LetterBuddyFigure.kt`). The buddies are
drawn in Compose, placed in their two worlds, and guarded by `LetterBuddiesTest`, `BuddyPoseTest`
and `LetterBuddyFigureTest`.

---

## 1 · The cast

| Buddy | Glyph it holds | Home world | Job (shown to the child) | Body | Topper (signature) |
| --- | --- | --- | --- | --- | --- |
| **Abc** | `A` | English chamber (`subject-english-p1`) | English lane tutor — shows the new letters | blue `#5A9BEE → #3B7ED8` | two stalks with ball tips |
| **Alif** | `ا` | Qaida hall (`subject-qada-p7`) | keeps the Alif plate | yellow `#FFC93C → #F0A824` | curled stalk with a red heart `#E14B3B` |
| **Bey** | `ب` | Qaida hall | keeps the Ba plate | coral `#F2766A → #DD5347` | three-point crest |
| **Jeem** | `ج` | Qaida hall | keeps the Jeem plate | mint `#57DAA8 → #2FB183` | curved stalk with a leaf `#4E9E63`, drawn with brows |

Shared face, same on all four: large dark eyes `#22303A` with two white highlights each, round
blush cheeks `#F5A0A8`, a small mouth (`#5B3733`), stubby arms, two feet, a soft clay sheen
(`rgba(255,255,255,0.25)`) on the upper left and a warm contact shadow under the feet.

## 2 · Appearance lock (never changed, never "refreshed")

1. **No new outfits, no seasonal costumes, no colour swaps** — the palettes above are the only
   approved fills.
2. Same clay-render look everywhere: matte body, rounded forms, warm bounce light, gentle contact
   shadow. The day the campus goes 3D, these proportions and colours are what the 3D version must
   match (roadmap D2: approved 2D art composited into the 3D stage first).
3. **A buddy is never a guide.** Guides (Haroon, Zimal, Momo, Kiki, Bibi) teach; buddies stand at
   their letter plates. The child's own **avatar** stays a letter buddy
   (`characterArtRes(variant)` in `ClayComponents.kt`), so a buddy never implies the child is the
   one being taught by a character.
4. **A buddy never speaks.** No `talk` pose exists in `BuddyPose`, no clip is registered for a
   buddy, and no buddy line is written into `NarrationRegistry`. Captions and the bundled lesson
   clips carry every word (`docs/NARRATION_COVERAGE.md`).
5. **Buddies never grade.** Correct/wrong stays in the data layer; a buddy only poses.

## 3 · Poses (the whole library — five, not twelve)

| Pose | Arms | Mouth | Eyes | Where it is used |
| --- | --- | --- | --- | --- |
| `IDLE` | both at the sides | closed smile | forward | the hall's plates at rest; a wrong answer (calm, never a frown) |
| `WAVE` | one arm up | open, laughing | forward | lesson welcome |
| `POINT` | one arm out toward the plate | closed smile | forward | teaching / listening steps, and at the plate being learned |
| `CHEER` | both arms up | open, laughing | forward | correct answer and the lesson summary |
| `THINK` | folded across the belly | closed smile | glance up-left, brows raised | a question step or a visible hint |

Motion: the v1 art is **static per pose**. The procedural clips of `05_CHARACTER_SYSTEM.md` §3
(breathe, head drift, ear sway) arrive with the 3D phase and must respect reduced motion; nothing
is claimed as animated until it is measured.

## 4 · Placement map (instruments, not residents)

| Screen | What is shown | File |
| --- | --- | --- |
| English subject | Abc at its plate + one line about what the buddy does | `ui/screens/LessonsScreens.kt` (`subject-buddies`) |
| Qaida subject | Alif, Bey and Jeem side by side at their three plates | `ui/screens/LessonsScreens.kt` (`subject-buddies`, `buddy-plates`) |
| Classroom (English/Qaida only) | the lesson's buddy, posing with the flow state | `ui/screens/ClassroomScreen.kt` (`lesson-buddy`, `buddyPoseFor`) |
| Child Home, stories, games, studios, rewards, parent area | **nothing** — a buddy never appears here | guarded by `LetterBuddiesTest.buddies are only drawn by the approved screens` |

Which buddy the classroom shows: the Qaida hall follows the letter named in the lesson title
(`Alif with fatha` → Alif, `Ba with fatha` → Bey, `Jeem with fatha` → Jeem). A Qaida lesson that
names none of the three is shared out deterministically by lesson id, so the same lesson always
shows the same buddy and none is invented. Matching is word-boundary based: **"Abba means father"
is not the Ba plate.**

## 5 · Assets and provenance

| Rendering | Where | Notes |
| --- | --- | --- |
| Approved clay bitmaps | `app/src/main/res/drawable-nodpi/char_abc.png`, `char_alif.png`, `char_bey.png`, `char_jeem.png` | ledger DS-C002–005; used as the child's avatar options |
| Compose vector art | `ui/components/LetterBuddyFigure.kt` | drawn in code from the locked palettes above; scales from 44 dp plates to a 160 dp stage without new licensed assets |
| Launcher icon | `res/drawable-xxxhdpi/ic_launcher_foreground_art.png` | carries all four buddy **nameplates** (Abc/Alif/Bey/Jeem) with the letter tiles and 123; the buddy *bodies* are not yet drawn in the mark — swapping the mark is an owner decision, not an in-place edit |
| Names and roles | `res/values/strings.xml` + `res/values-ur/strings.xml` | `char_name_*`, `buddy_role_*`, `buddy_cd`, `buddy_plates_note` — 336 keys in each locale, lint-enforced parity |

## 6 · What is deliberately **not** claimed

- No 3D buddy, no rigged model, no texture — the roadmap keeps the buddies as 2D billboards (D8).
- No animated idle: static poses only, so no frame-rate or motion claim is made.
- No buddy voice: no narration entry, no "character speaks" state anywhere in the app.
- The launcher art is the owner-approved mark; the buddy bodies in the icon remain an open offer.
