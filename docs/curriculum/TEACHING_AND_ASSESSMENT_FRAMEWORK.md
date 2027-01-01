# Teaching & Assessment Framework

## 1. Teaching methodology (evidence-informed)

| Method | Where used | App implementation shape |
|---|---|---|
| Play-based learning | All Pre-School/Nursery content | tap/count/match games with real learning objectives |
| Systematic synthetic phonics | English (KG/G1), Urdu literacy | letter-sound lessons in fixed order; blending steps; decodable sequences |
| CPA (Concrete→Pictorial→Abstract) | Maths, all levels | manipulative steps → picture steps → digit steps |
| Story-based teaching | Urdu, Islamiyat, Seerah, SEL | Listen/Teach steps with story arcs; comprehension picks |
| Inquiry/experiential | Science, GK | predict → try → explain step sequences |
| Guided → independent practice | every subject | Teach (guided) → Pick/Match (independent) → revision |
| Retrieval practice | weekly "Remember?" warm-ups | revision lessons re-ask prior content in new forms |
| Spaced revision | 5th-day cycles; unit consolidations | revision chapters per subject (existing revision step kinds) |
| Differentiation | all levels | hint fields, choice counts, replayable lessons |
| Positive feedback & misconception correction | all | encouraging voice lines; hint explains *why*, not just "try again" |

**Forbidden by policy:** meaningless repetition; memorisation without understanding; stressful testing; fake progress; any claim of mastery after one success.

## 2. Assessment system

### 2.1 Mastery levels (single source of truth)

| Level | Meaning | Evidence required |
|---|---|---|
| **Emerging** | first attempts, heavy support | attempted ≥1 lesson in skill |
| **Developing** | partial consistency, hints used | ≥60% correct across ≥2 lessons/sessions |
| **Proficient** | consistent without hints | ≥80% correct across ≥2 separate weeks (spaced), no hints on final pass |
| **Needs Further Practice** | gap identified | <60% after ≥2 sessions → auto-suggest revision lesson |

- Never a single item → mastery. Never timed-pressure for 3–5y. Gates stated in syllabus docs use ≥2-week spaced evidence.
- Existing data model keeps attempts + progress in one idempotent transaction; mastery badges derive from real attempt data (no fake counters).

### 2.2 Assessment types per level

| Level | Primary | Secondary |
|---|---|---|
| Pre-School | observation checklists during play | in-app interaction snapshots (pick/match) |
| Nursery | observation + in-app pick/match checks | portfolio (strokes, art) |
| KG | in-app checks + hands-on tasks | recordings of reading (mic w/ consent) |
| Grade 1 | quizzes (Pick), reading accuracy, dictation, problem sets | writing rubric, project performance tasks |

### 2.3 Progress surfacing

- Child sees: friendly progress (existing ProgressDots/badges) — effort-framed ("You tried 3 lessons today!").
- Parent sees: per-subject mastery summary in Parent corner (real data only; deletion still explicit-confirm).
- Report language matches UI language (EN/UR both).

## 3. Learning-progress tracking (map to app)

| Signal captured | Existing mechanism |
|---|---|
| attempt correctness | Pick/Match step results in attempt transaction |
| hints used | step-level hint events |
| replay behaviour | repeat lesson attempts |
| completion | existing completion history per child |
| revision effectiveness | revision lesson attempts before/after |

**No PII logs of child content; no plaintext secrets; deletion explicit** — all standing app policies unchanged.

## 4. Voice & narration rules (assessment-relevant)

- Teacher narration = calm separate voice (synthetic placeholders flagged `synthetic=true` until real recordings; never presented as a human teacher's voice).
- Character guides never assess; they encourage.
- Captions always visible for every narration line.

## 5. Weekly rhythm template (all levels)

- **Day 1:** new core concept (guided) · **Day 2:** practice (independent) · **Day 3:** explore subject rotation · **Day 4:** Remember? retrieval + practice · **Day 5:** revision/consolidation or project · weekend: off-screen home prompts only.
- Screen dose: 1–2 lessons/day typical; app never nudges "come back now" — parents control schedule (existing screen-time tools).
