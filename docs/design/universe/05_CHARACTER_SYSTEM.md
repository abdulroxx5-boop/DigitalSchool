# 05 · Character system

The five approved friends and the four letter buddies — their locked appearance, their jobs, where
they stand, what they animate, how they react, and the rules that keep them honest.

---

## 1 · The cast (appearance is locked — do not redesign)

| Character | Look (as approved in the shipped art) | Role in the curriculum |
| --- | --- | --- |
| **Haroon** | Boy; curly brown hair; blue varsity jacket over a white hoodie with an "H"; blue jeans; blue sneakers with a white star; backpack strap; arms crossed, confident smile | Big-brother guide: models curiosity, asks questions, celebrates effort |
| **Zimal** | Girl; curly brown hair with a pink polka-dot bow and small flower clips; pink cardigan over a white flowered dress; denim skirt with flowers; pink sneakers; pink backpack; hand at chin, thinking | Little-sister guide: models careful observation, kindness, listening |
| **Momo** | Cream bunny; tall ears with pink inner ears, one ear folded; large dark eyes; pink blush; buck teeth; waving paw | Lead mascot: introduces activities, demonstrates steps |
| **Kiki** | Lion cub; full orange mane, cream muzzle and belly; big eyes; pink blush; tufted tail | Courage & try-again coach: normalises mistakes, models persistence |
| **Bibi** | Pink kitten; cream belly and muzzle; whiskers; pink inner ears; raised paw; long curled tail | Calm-down & care friend: breathing, turn-taking, empathy |
| **Abc** | Round blue letter buddy with two antennae (letter) | English chamber tutor |
| **Alif / Bey / Jeem** | Round clay letter buddies in yellow, coral and mint | Qaida chamber tutors |

**Rules**

1. **Clothing and markings never change.** No new outfits, no seasonal costumes, no colour swaps.
2. Every character keeps the same **clay-render look**: soft matte surfaces, rounded forms, warm
   bounce light, gentle contact shadow. The 3D version must match the 2D art's proportions, palette
   and personality — the child must recognise them instantly.
3. Characters are **never** used as the child's avatar (the avatar picker offers them as *guides*
   only; the child's own avatar stays a letter buddy) — this avoids implying the child looks like a
   guide.
4. Teacher narration stays a **separate calm voice**. Characters never speak over teacher narration
   and never replace it.
5. **No AI Teacher.** No character ever generates text, answers a question, or improvises. Their
   "speech" is a short, pre-recorded, bundled clip only (or silent pantomime).

## 2 · Placement map

| Screen | Who is on stage | Behaviour |
| --- | --- | --- |
| Welcome (gate) | Momo, Kiki | Momo waves; Kiki peeks from behind the gate |
| Child Home (hub) | All five | Idle set pieces: Haroon points at the noticeboard, Zimal waters a plant, Momo waves, Kiki bounces on the game cart, Bibi naps on the rug |
| Planner | Momo | Stands by the board, ambient |
| Subject wings | The world's host | Framed at its doorway when the tile is focused |
| Wing interior | The world's host + letter buddy (English/Qaida only) | Host near the teaching surface; buddy floats by the letter plates |
| Classroom | Host + lesson-specific buddy | Host demonstrates the step and reacts to the answer |
| Stories shelf | Bibi | Reading on the bench |
| Story reader | Momo + the story's own characters | Set pieces per page |
| Games hub / game | Kiki (+ others ambient) | Kiki counts along, celebrates |
| Reading studio | Zimal | Observes, gestures "look closely" |
| Writing studio | The host | Demonstrates the glyph once |
| Speaking studio | All five | Sitting in the circle, listening |
| Drawing studio | Zimal + Momo | Watching from the terrace edge |
| Rewards | Kiki | Poses with a newly earned badge |
| Revision garden | Bibi | Watering flowers |
| Parent area | — | The office is adult space; no character presence |

## 3 · Animation library

All animations are **procedural**, authored as short clip tracks (no skeleton rigs required for the
first release — see §6). Durations are short and skippable.

| Clip | Duration | Loop | Where it plays | Description |
| --- | --- | --- | --- | --- |
| `idle` | 3.2 s | yes | Everywhere | Breathing (chest scale 1.00↔1.02), slow head drift, ear/tail sway |
| `idle_alert` | 2.4 s | yes | When a lesson starts | Head up, ears perk, weight shift |
| `wave` | 1.6 s | once | Welcome, greetings | Arm raise + three small waves (Momo's paw) |
| `talk` | 2.0 s | loop | While teacher narration plays (mouth still — no lip-sync claim) | Small body bounce + head nods, **mouth closed** |
| `listen` | 2.6 s | yes | While the child answers | Head tilt, ears forward |
| `think` | 2.8 s | loop | Question moments (Zimal) | Hand at chin, eyes up-left |
| `point` | 1.4 s | once | Introducing an object | Arm extends to the prop, holds 0.4 s |
| `cheer` | 1.8 s | once | Correct answer | Small hop, arms up, settle |
| `encourage` | 1.6 s | once | Wrong answer | Lean forward, gentle nod (never a wince) |
| `breathe` | 4.0 s | loop | Calm corner, before speaking practice | Body scale 1.00↔1.03, lamp dims/brightens in sync |
| `proud` | 2.0 s | once | Badge earned | Paw/hand over heart, small bounce |
| `sleep` | 4.5 s | loop | Hub idle (Bibi) | Slow breathing, ear twitch every 3 s |

**Animation rules**

- Maximum **one** character animates at a time on a screen; others hold `idle`.
- Celebration never blocks input and never repeats on a re-render.
- Under reduced motion: `idle` becomes a still pose, `cheer` becomes a 200 ms fade of the badge,
  `breathe` becomes a static lamp.
- No clip exceeds 4.5 s; no clip loops faster than 0.25 Hz.

## 4 · Interaction grammar

| Trigger | Response |
| --- | --- |
| Screen opens | Host plays `idle_alert` once (or `wave` on the hub) |
| Teacher narration starts | Host switches to `talk` (mouth closed), stops on narration end |
| Narration missing (no clip) | Host switches to `idle`; the deck shows the honest banner — no silent pantomime that implies speech |
| Child answers correctly | `cheer` + the stage's success light pulse + the real score feedback in the deck |
| Child answers wrong | `encourage` + the hint appears; the stage does **not** redden |
| Child taps a character | `wave` + a friendly line in the deck (a fixed, bundled phrase — not generated) |
| Child drags the stage | The camera orbits within clamps; characters stay planted (they never slide with the camera) |
| Child leaves the screen | All animation stops immediately (no orphan loops) |

**Character taps** are optional decoration: every character tap also has a 2D equivalent action, so
nothing is reachable only by tapping a 3D character.

## 5 · Voice policy

| Rule | Detail |
| --- | --- |
| Teacher narration | The 516 bundled clips already in the app (exact-text registry, `voice-04` EN / `voice-05` UR synthetic placeholders). Unchanged by this spec. |
| Character voices | **Not** part of v1. If added later, they are separate bundled clips, separate strings, and never overlap teacher narration. |
| Mouth movement | Never claimed. `talk` keeps the mouth closed. |
| Captions | Always visible, always the source of truth. |
| Silence | If a clip is missing, the caption stays and the UI says so — never a fake voice, never a different sentence. |

## 6 · Fidelity decision (decision D2)

Three options were considered:

| Option | Cost | Risk | Verdict |
| --- | --- | --- | --- |
| **A · Full 3D characters** (modelled from the 2D art, rigged, animated) | Highest: 5 models + 4 buddies, rig, 12 clips each, 2–3 × the art time, biggest APK delta | The art would drift from the approved 2D look; lip-sync expectations would be misread | Defer |
| **B · 2D clay art composited into the 3D stage** (billboards with depth, parallax, contact shadow, light-matched tint) | Low: reuse the approved PNGs, add a shadow catcher and a light tint | Flat characters in a 3D room read as "paper cut-outs" if done poorly | **Recommended for v1** |
| **C · Hybrid** — 2D-in-3D for v1, one full 3D pilot (Momo) as proof | Medium | Two pipelines to maintain | **Recommended path**: B everywhere, C for Momo as the reference |

**Recommendation:** ship **B** in the first environment batch (Momo in 3D as the pilot, per the
existing `Momo3DPocScreen` renderer) and re-evaluate A only after real-device evidence.

For **B**, the compositing rules are: the character is rendered as a camera-facing billboard with a
soft contact shadow on the floor, tinted by the room's key light (multiply by the light colour at
35 % strength), and given a 1–2 % scale bob in sync with `idle`. Characters are never mirrored in
RTL (they keep facing "into" the room), and the camera never orbits past ±25° so billboards never
show their edges.

## 7 · The letter buddies

- **Abc** lives in the English chamber (letter lane shopfronts) and floats near the letter wall.
- **Alif, Bey, Jeem** live in the Qaida hall, near their letter plates.
- They are **instruments**, not residents: they appear only in those two worlds.
- They can show one of five poses (`idle`, `wave`, `point`, `cheer`, `think`) and can hold a
  letter/prop (the plate lights when its plate is taught).
- They never speak; the teacher narration carries the sound.

## 8 · Character interaction with the curriculum data

| Data | Character response |
| --- | --- |
| Mastery signal improving | The world host may stand closer to the hero prop (a "well done" framing), never a progress claim in text |
| Attempt history | Kiki's `encourage` after a wrong answer is triggered by the **flow phase**, not by a score threshold |
| Revision due | The revision garden lights the stone steps for due items (real due dates only) |
| Badge earned | `proud` clip + the real badge appearing in the deck |

**Never:** characters that comment on scores, ranks, comparisons or streaks.

## 9 · Acceptance for the character system

1. A child recognises each of the five friends in silhouette at 120 px tall.
2. A child can say what each friend is *for* after seeing them twice.
3. No character ever overlaps teacher narration audibly, and no mouth movement implies speech.
4. Every character interaction has a 2D equivalent in the deck.
5. Under reduced motion, all clips degrade to a still pose or a fade.
6. Characters never appear in the guardian area.
7. The 3D/2D appearance of a character is recognisably the same character.
