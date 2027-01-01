# Digital School — Master Curriculum (v1)

**Status:** Owner-directed curriculum blueprint (Phase 2 deliverable, 2027-01-01).
**Scope:** Pre-School (3–4y), Nursery (4–5y), KG (5–6y), Grade 1 (6–7y), across 14 subject worlds.
**Integrity note:** This document describes *Digital School's own supplementary curriculum*. It is aligned with publicly announced directions of PECTAA (Punjab) and the New National Curriculum of Pakistan (NNCP) 2026, plus ECCE/NAEYC/UNICEF guidance — it is **not** a copy of any official textbook series and claims no government endorsement. Official status of each framework is documented honestly in `CURRICULUM_ALIGNMENT_MATRIX.md`.

---

## 1. Purpose

Digital School is a genuine educational platform, not a collection of games. Every subject has its own world with a distinct identity, purpose, environment, teaching approach and assessment story. Every class has a complete, age-appropriate syllabus with real progression — later classes deepen understanding; they do not repeat earlier content with harder numbers.

## 2. Research base (summary)

| Source | What we take from it | Official status (verified 2027-01-01) |
|---|---|---|
| PECTAA Punjab curriculum (ECCE–Grade 5) | Subject structure (English, Maths, Social Studies, Urdu, ECCE), learning-outcomes-first design, lighter-load principle | Approved by Punjab government Sept 2026; Cambridge International Education review; textbooks expected April 2027 session |
| NNCP 2026 (federal) | Core subjects (Urdu, English, Maths), ICT from Grade 1, "The World Around Us" integrated strand for early grades (Identity/Safety; Values/Citizenship; Economic & Social Interdependence; Life/Physical/Earth-Space Sciences) | Approved Oct 2026; implementation from 2027-28; notifications sent to provinces |
| ECCE learning areas (Pakistan ECCE framework tradition) | 4 developmental axes: language & literacy, numeracy, knowledge & understanding of the world, social-emotional & physical | Long-standing national ECE practice; NNCP 2026 builds WAU on ECCE "knowledge and understanding of the world" |
| NAEYC developmentally appropriate practice | Play-based, active, concrete-first learning; whole-child development; family partnership | Professional best-practice body (US), evidence-informed |
| UNICEF early learning guidance | Play, early literacy/numeracy through interaction, SEL, safe & inclusive environments | Global guidance, evidence-informed |
| International phonics & CPA practice | Systematic synthetic phonics; Concrete→Pictorial→Abstract mathematics; retrieval practice & spaced revision | Widely replicated evidence-informed practice |

**Rule:** wherever this curriculum supplements beyond the official frameworks (e.g. Islamiyat, Quran/Noorani Qaida, Life Skills, Communication), it is labelled **supplementary** and follows the same outcome-based quality bar.

## 3. Levels (app mapping)

| App `ClassLevel` | Curriculum level | Age | Character of the year |
|---|---|---|---|
| `PLAYGROUP` | Pre-School | 3–4 | Wonder & readiness: sensory, oral language, counting to 20, shapes, school habits |
| `NURSERY` | Nursery | 4–5 | Recognition & readiness-to-read: letters/sounds, numbers to 50, patterns, pencil control |
| `KINDERGARTEN` | KG | 5–6 | Decoding & number sense: phonics blending, Urdu literacy start, numbers to 100, early operations |
| `ADVANCED` | Bridge (app-specific consolidation year between KG and Grade 1) | 5½–6½ | Consolidation & enrichment: fluency practice across worlds, no new formal load |
| `GRADE1` | Grade 1 | 6–7 | Reading, writing, operations: comprehension, sentence writing, add/subtract fluency, projects |

`ADVANCED` is preserved exactly as shipped (UI/enum untouched); its syllabus is a consolidation year defined in `KG_SYLLABUS.md` §Bridge.

## 4. The 14 subject worlds (one-line identity)

1. **Urdu World** — apni zubaan: letters → sounds → reading → writing → expression, with stories and nazms.
2. **English World** — alphabet → phonics → sight words → sentences; listening & speaking from day one.
3. **Mathematics World** — counting → number sense → operations → shapes, patterns, measurement, reasoning (CPA).
4. **Islamiyat World** — duas, manners (adab), Seerah & Prophets' stories, worship foundations, values.
5. **Quran & Noorani Qaida World** — Arabic letters, harakaat, joining, Qaida progression for correct recitation foundations.
6. **General Knowledge World** — Pakistan, family, animals, plants, transport, occupations, surroundings.
7. **Science & Discovery World** — observe, ask, try: living things, body, weather, materials, safe experiments.
8. **Art, Drawing & Coloring World** — colours, patterns, drawing, painting, crafts; creativity over copy-perfection.
9. **Computer & Digital Literacy World** — devices, keyboard awareness, screens & safety, age-appropriate digital habits.
10. **Social Studies World** — family, school, community, citizenship, culture, Pakistan (NNCP "World Around Us" spirit).
11. **Health & Physical Education World** — hygiene, nutrition, movement, coordination, personal safety.
12. **Life Skills & Emotional Intelligence World** — naming feelings, confidence, empathy, cooperation, independence.
13. **Music, Rhymes & Storytelling World** — Urdu/English rhymes, rhythm, listening, comprehension, retelling.
14. **Communication & Speaking World** — conversation turns, vocabulary in talk, asking questions, show-and-tell.

**Coverage vs shipped packs (15 packs / 303 lessons, verified 2027-01-01):** English(57: letters, first words, +CVC blending, digraphs, sight words), Urdu(41: huroof, words, +harakaat), Maths(73: counting 1-50, shapes, +number bonds, place value, add/subtract strategies), Science(11), GK(10), Islamiyat(7), Qaida(11: +harakaat fluency), Art(11), Computer(8), EVS/Social(6+7), Life Skills(7), Rhymes(9), Health & PE(25), Communication & Speaking(20) - all 14 worlds have packs; `build-content.mjs --check` prints `Content OK: 15 packs, 303 lessons, 0 errors`.

## 5. Teaching modes (three languages)

- **Urdu mode:** natural simple Urdu explanation; English targets taught correctly with Urdu support.
- **English mode:** age-appropriate English instruction.
- **Bilingual mode:** natural Urdu–English code-switching (the default Pakistani classroom reality).
- Interface language remains separate from lesson language (existing `LessonText(en, ur)` pattern).

## 6. Character roles (approved originals — designs untouched)

| Character | Role |
|---|---|
| **Haroon** | Big-brother guide: models curiosity, asks questions, celebrates effort |
| **Zimal** | Little-sister guide: models careful observation, kindness, listening |
| **Momo** (bunny) | Lead mascot: introduces activities, demonstrates steps (existing MomoFigure/WAVE etc.) |
| **Kiki** (lion cub) | Courage & try-again coach: normalises mistakes, models persistence |
| **Bibi** (kitten) | Calm-down & care friend: breathing, turn-taking, empathy moments |

Teacher narration stays a separate, calm voice (existing `voice-04` EN / `voice-05` UR synthetic placeholders until real recordings); character voices never replace teacher narration; captions always visible.

## 7. Assessment spine (all levels)

- Mastery levels: **Emerging → Developing → Proficient → Needs Further Practice** (never "mastered" after one correct answer; see `TEACHING_AND_ASSESSMENT_FRAMEWORK.md`).
- Pre-School/Nursery/KG: observation- and interaction-based checks inside play (pick/match/tap steps).
- Grade 1: adds short quizzes, reading/writing checks, problem-solving tasks.
- Existing attempt+progress transaction and progress UI preserved; no fake progress anywhere.

## 8. Revision & retention plan

- **Spaced revision:** every week includes a Revision day per core subject (Urdu, English, Maths); units end with a consolidation lesson.
- **Retrieval practice:** "Remember?" warm-ups reopen prior lessons' content in new question forms.
- **Interleaving:** mixing shapes/patterns with counting; phonics review interleaved with new letters.
- Grade 1 adds monthly "My Progress" review with parent-visible mastery summary.

## 9. Screen-time & wellbeing guardrails

- Lessons are short (existing `estimatedMinutes` pattern; ~5–8 min for 3–5y, ~10 min for Grade 1).
- Every lesson ends with an off-screen "Try it at home" suggestion for parents.
- No stressful timers for 3–5y; Grade 1 challenges are self-paced, never timed-out shame states.

## 10. Implementation order (respects UI freeze)

1. **Phase 2 (this):** all 8 curriculum documents.
2. **Phase 3:** content-pack integration only (JSON packs, narration, guide-character step copy) reusing existing UI components; add missing worlds (Health & PE, Communication) as new packs; extend `build-content.mjs --check` counts accordingly.
3. **Phase 4:** verification — per-level subject walkthroughs, language-mode checks, progress/mastery data checks, RTL checks, CI green; manual device checks before any release claim.
