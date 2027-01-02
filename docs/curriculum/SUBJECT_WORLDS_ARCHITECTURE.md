# Subject Worlds Architecture

Each world = distinct identity + purpose + environment + teaching approach + activity families + assessment style. No two worlds duplicate: each row states its *unique* educational value.

## World → pack mapping (verified against shipped packs)

| # | World | App pack (shipped) | Lessons | Phase 3 plan |
|---|---|---|---|---|
| 1 | Urdu | `subject-urdu-p2` | 37 | Extend chapters per syllabus |
| 2 | English | `subject-english-p1` | 43 | Extend |
| 3 | Mathematics | `subject-maths-p3` | 60 | Extend |
| 4 | Islamiyat | `subject-islamiyat-p6` | 8 | Extend |
| 5 | Quran & Noorani Qaida | `subject-qada-p7` | 8 | Extend |
| 6 | General Knowledge | `subject-gk-p5` | 11 | Extend |
| 7 | Science & Discovery | `subject-science-p4` | 12 | Extend |
| 8 | Art, Drawing & Coloring | `subject-art-p8` | 12 | Extend |
| 9 | Computer & Digital Literacy | `subject-computer-p9` | 9 | Extend |
| 10 | Social Studies | `subject-evs-p10` + `subject-social-p12` | 7 + 8 | Merge under one world identity in-app naming |
| 11 | Health & Physical Education | `subject-health-p14` | 22 | Shipped (Phase 3, 2027-01-01) |
| 12 | Life Skills & Emotional Intelligence | `subject-life-p11` | 8 | Extend |
| 13 | Music, Rhymes & Storytelling | `subject-rhymes-p13` | 10 | Extend |
| 14 | Communication & Speaking | `subject-communication-p15` | 17 | Shipped (Phase 3, 2027-01-01) |

Step vocabulary stays within the existing engine (`Welcome`, `Listen`, `Teach`, `Pick`, `Match`) plus already-shipped step types; no new UI patterns required.

## World identities

### 1. Urdu World
- **Identity:** apni zubaan ka ghar — warm, story-first, calligraphy-friendly.
- **Purpose:** full Urdu literacy pathway: listen → speak → read → write → express.
- **Environment:** courtyard/story-corner motif; RTL layouts always correct; Urdu captions in Nastaliq-style fallback rendering.
- **Teaching:** letter-sound in family groups; rhyme-supported memory; story comprehension before decoding.
- **Activities:** harf hunts, rhyme boxes, story maps, sentence building (RTL-safe).
- **Assessment:** reading accuracy, comprehension picks, writing portfolio.

### 2. English World
- **Identity:** the phonics highway — systematic, decodable, joyful.
- **Purpose:** listening/speaking foundations → decoding → comprehension → sentence writing.
- **Teaching:** systematic synthetic phonics order (s,a,t,p,i,n style grouping), decodable readers, sight-word streets.
- **Activities:** blending boards (tap-to-blend), I Spy sounds, dictation, sentence factories.
- **Assessment:** decoding accuracy, sight-word fluency, comprehension quizzes.

### 3. Mathematics World
- **Identity:** CPA city — every idea moves concrete → pictorial → abstract.
- **Purpose:** number sense before operations; reasoning before speed.
- **Teaching:** part-part-whole from day one; strategies named (make-ten, doubles); no shame timers.
- **Activities:** counting trays (on-screen manipulatives), bond builders, shape detectives, shop projects.
- **Assessment:** strategy-verified problem sets; untimed fluency gates.

### 4. Islamiyat World
- **Identity:** adab & noor — manners, stories, love-based learning.
- **Purpose:** duas, worship foundations, Seerah values; never rote pressure.
- **Teaching:** story-led; role-play practice; gentle repetition.
- **Assessment:** retell + sequence + participation (never forced recitation on screen).

### 5. Quran & Noorani Qaida World
- **Identity:** the recitation path — precise sounds, patient steps.
- **Purpose:** Arabic letters → harakaat → joining → Qaida fluency for correct recitation foundations.
- **Teaching:** teacher-narration models (correct makharij placeholder until real recordings), listen-repeat checks, captions always.
- **Assessment:** listen-and-read checks with self-correction credit.

### 6. General Knowledge World
- **Identity:** the wonder atlas — Pakistan first, then the world.
- **Purpose:** facts that matter to a Pakistani child: symbols, helpers, animals, transport, seasons.
- **Assessment:** sorting, matching, map/globe tasks.

### 7. Science & Discovery World
- **Identity:** the lab corner — predict, try, observe, explain.
- **Purpose:** scientific thinking habits (predict→test→explain) over fact dumps.
- **Activities:** sink/float, plant tests, magnet hunts, weather logs.
- **Assessment:** experiment logs + explanation quality.

### 8. Art, Drawing & Coloring World
- **Identity:** the open studio — process over product.
- **Purpose:** creativity, fine-motor control, color literacy, kind critique.
- **Assessment:** portfolio growth, participation (no "correct drawing" judgments).

### 9. Computer & Digital Literacy World
- **Identity:** the safe digital street — devices with rules.
- **Purpose:** device familiarity, keyboard awareness, digital safety habits early.
- **Assessment:** task checks + safety-rule quizzes.

### 10. Social Studies World
- **Identity:** the neighbourhood & nation walk (NNCP "World Around Us" spirit: identity, citizenship, interdependence).
- **Purpose:** family → school → community → Pakistan; citizenship habits.
- **Assessment:** mapping tasks, discussion checks, projects.

### 11. Health & Physical Education World
- **Identity:** the energy garden — hygiene, food, movement, safety.
- **Purpose:** lifelong health habits + motor skills + personal safety scripts.
- **Activities:** handwash sequencing, balanced-plate builds, movement mini-games (on-screen, real movement prompts home).
- **Assessment:** action-based observation + sort tasks.

### 12. Life Skills & Emotional Intelligence World
- **Identity:** the calm corner (Bibi's home) — feelings named, skills practised.
- **Purpose:** emotion vocabulary, calm-down tools, problem steps, responsibility, empathy.
- **Assessment:** scenario rubrics; never graded pressure.

### 13. Music, Rhymes & Storytelling World
- **Identity:** the rhythm stage — Urdu + English voice and ear.
- **Purpose:** phonological awareness (rhyme, beat), listening comprehension, performance joy.
- **Assessment:** participation + retell quality.

### 14. Communication & Speaking World
- **Identity:** the talking circle — turns, questions, presentations.
- **Purpose:** conversation skills, question-asking, storytelling, polite forms.
- **Assessment:** speaking rubrics; mic only with guardian consent, stops on exit/background (existing policy).

## Integration map (meaningful, not forced)

| Project | Worlds connected | App shape |
|---|---|---|
| Plant Journal | Science + Urdu writing + Art | draw + dictate + log |
| My Shop | Maths (money) + Communication | role-play problem set |
| Weather Watch | Science + Maths (graph) + GK | 5-day log task |
| My Family Book | Social Studies + Urdu + Art | pages builder |
| Rhyme Theatre | Music + Communication | perform & retell |

## Differentiation (all worlds)

- **Emerging:** more manipulatives, shorter sets, teacher-narration replay, larger choices (2 options).
- **Developing:** standard sets with hints (existing hint fields).
- **Proficient:** extension prompts ("why?", "what if?").
- **Needs Further Practice:** re-entry via revision lessons, never public failure states.

## Language modes per world

- Urdu world teaches in Urdu (targets Urdu literacy).
- English world teaches in English with Urdu support available.
- Islamiyat/Qaida: Urdu explanation; Arabic content always with Urdu + transliteration support in captions.
- Bilingual mode: natural code-switching everywhere (default).
