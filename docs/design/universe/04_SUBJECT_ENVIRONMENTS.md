# 04 · Subject environments

Fourteen wings, one campus. Each world gets a room a child can recognise in one second, a hero prop
that carries the subject's idea, a lighting mood, a palette, and a set of **teaching objects** that
the lesson steps actually use.

The curriculum identities already exist in `docs/curriculum/SUBJECT_WORLDS_ARCHITECTURE.md`; this
document realises them as places and does not contradict them.

---

## 1 · Shared construction rules

| Rule | Detail |
| --- | --- |
| **One hero prop** | Readable in one glance at 200 px tall; it *is* the subject idea (balance scale, globe, fountain…) |
| **One teaching surface** | Where the lesson happens: a slate, a chalkboard, a workbench, a stage — always the same place in the room, so it reads as "where we work" |
| **Two interactive objects** | Props the child can touch (counting apples, letter tiles, plants, buttons) — always real 3D, always mirrored by a 2D twin |
| **Colour = world identity** | Each world owns a 2-colour accent pair used on the deck, the wing door and the world chip (label + symbol always accompany colour) |
| **Light rig** | One of the seven rigs in `01_IDENTITY_AND_UNIVERSE.md` §5.2; never more than 3 practical lights per room |
| **Ambient life** | From the ambient table; each room picks 2 items maximum |
| **Camera** | `cam_wide` on entry, `cam_desk` for teaching steps, `cam_close` for hero-prop moments |
| **Character host** | Exactly one of the five friends hosts each world (see §3) |
| **Asset budget** | ≤ 60 k triangles, ≤ 8 MB textures, ≤ 3 MB mesh per room; ≤ 120 draw calls on the mid tier |
| **Performance rule** | Rooms are loaded per wing (one resident at a time), never all fourteen |
| **Honesty rule** | A room may not contain an interactive object that the lesson engine cannot score — decoration only where it is decoration |

## 2 · The fourteen wings

### 1 · English — **The Letter Lane**

- **Identity:** systematic phonics, joyful and decodable.
- **Room:** a sunlit lane of little shopfronts; each shop sign is a letter (A–Z), the counters hold
  letter tiles, a bus at the end of the lane is the blending bus.
- **Hero prop:** the **blending bus** — three windows, three sound boxes.
- **Teaching surface:** a slate board on the lane wall where the teacher writes the grapheme.
- **Interactive objects:** letter tiles (pick the letter), sight-word flags on a rope, a word basket.
- **Light:** `day_morning`; palette **teal + mango**; awnings alternate the two accents.
- **Host:** **Momo** (leads phonics; a natural fit for the existing bunny art).
- **Signature activity:** the bus fills with letters as a word is blended (idle → talk → celebrate).
- **Lesson fit:** teach = a letter tile flies to the slate; pick = choose the letter tile; match = tile
  to picture in the shop window; listen = the shop bell plays the sound.

### 2 · Urdu — **The Calligraphy Garden**

- **Identity:** apni zubaan ka ghar — warm, story-first, calligraphy-friendly.
- **Room:** a walled garden with a marble chhatri, a kalam rail, a water channel, and panels of
  carved Urdu script catching the light.
- **Hero prop:** the **kalam rail** — a long stone rail where the calligraphy pen rests.
- **Teaching surfaces:** a carved script wall (teach) and a low writing desk (trace).
- **Interactive objects:** letter plaques (ا ب پ ت …), a word-basket, an Urdu word wheel.
- **Light:** `day_afternoon` with a warm bounce; palette **rose + mango**; carved panels in sand.
- **Host:** **Zimal** (patient observation, storytelling).
- **Signature activity:** the carved panel lights up letter by letter as the harf is taught.
- **Lesson fit:** teach = a plaque rises; pick = choose the matching plaque; listen = the sound plays
  from the chhatri echo.

### 3 · Mathematics — **The Counting Bazaar**

- **Identity:** concrete → pictorial → abstract; number sense before speed.
- **Room:** a covered bazaar with numbered stalls, an abacus counter, a balance scale in the square
  and a tiled courtyard whose tiles form shapes.
- **Hero prop:** the **balance scale** (two pans, one beam — comparison is the idea).
- **Teaching surface:** the abacus counter (ten-frame rods).
- **Interactive objects:** counting apples in baskets, numbered jars, shape tiles to lay out.
- **Light:** `day_noon`; palette **mint + amber**; awnings mint, crates amber.
- **Host:** **Haroon** (curiosity, strategy talk: "how do you know?").
- **Signature activity:** items move from stall to stall as the child counts them onto the abacus.
- **Lesson fit:** teach = a group of objects forms; pick = choose the matching jar; match = pair the
  ten-frame to the number tile.

### 4 · Islamiyat — **The Noor Terrace**

- **Identity:** adab & noor — manners, stories, love-based learning.
- **Room:** a lantern-lit terrace at dusk, with a mihrab arch, a patterned rug, low cushions and a
  water pot. Calm, uncluttered, no game-like elements.
- **Hero prop:** the **lantern** (a warm brass lamp that brightens the rug).
- **Teaching surface:** the story rug — the sequence of a story appears as footprints across it.
- **Interactive objects:** story footprints, dua beads, a kind-action basket.
- **Light:** `lantern_gold`; palette **deep teal + gold**.
- **Host:** **Bibi** (care, calm, kindness).
- **Signature activity:** footprints light up in order as the story is retold.
- **Lesson fit:** teach = footprints appear; pick = choose the next footprint; listen = the terrace is
  quiet and the narration is the only sound.

### 5 · Quran & Noorani Qaida — **The Recitation Hall**

- **Identity:** precise sounds, patient steps.
- **Room:** a quiet hall with acoustic arches, letter plates set into the wall, a low bench and
  cushions; light falls in soft bands.
- **Hero prop:** the **letter plate wall** — an illuminated grid of letter plates.
- **Teaching surface:** the wall itself (a plate lights up when its harakaat is taught).
- **Interactive objects:** letter plates, a sound cushion, a mirror plate for self-checking.
- **Light:** `shade_verandah`; palette **sand + sky**.
- **Host:** **Bibi** (patient repetition, calm).
- **Signature activity:** the plate wall pulses with the harakaat (ا، ب، پ، ت … with zabar/kasra/damma).
- **Lesson fit:** teach = plate lights; pick = choose the plate with the right mark; listen = the
  correct sound is demonstrated (placeholder voice until human recording exists).

### 6 · General Knowledge — **The Wonders Room**

- **Identity:** the wonder atlas — Pakistan first, then the world.
- **Room:** a round room with a big globe table, a flag alcove, a transport shelf, a weather window
  showing a season, and a pin-board of Pakistan.
- **Hero prop:** the **globe table**.
- **Teaching surface:** the pin-board (facts appear as pinned cards).
- **Interactive objects:** flags, vehicle models, animal cards, a four-season dial.
- **Light:** `day_morning`; palette **sky + rose**.
- **Host:** **Haroon** (asks questions about the world).
- **Signature activity:** the globe spins to the country in question; the pin-board adds a card.
- **Lesson fit:** teach = a card is pinned; pick = choose the right flag/object; match = match the
  animal to its habitat.

### 7 · Science & Discovery — **The Discovery Lab**

- **Identity:** predict → try → observe → explain.
- **Room:** a bright lab bench with a sink, a plant rack under a window, a magnet wall, a weather
  station in the corner and a shelf of clear jars.
- **Hero prop:** the **plant rack** (a bean plant the child can measure).
- **Teaching surface:** the lab bench with an experiment tray.
- **Interactive objects:** sink/boat for sink-or-float, magnets, jars, a thermometer.
- **Light:** `lab_cool`; palette **mint + teal**.
- **Host:** **Zimal** (observe carefully, record what you see).
- **Signature activity:** the experiment tray holds the real objects of the current lesson.
- **Lesson fit:** teach = the demo object appears; pick = choose the result; match = match the
  prediction to the observation.

### 8 · Art, Drawing & Colouring — **The Colour Terrace**

- **Identity:** process over product.
- **Room:** an open terrace with easels, pigment jars on a long table, a drying rack of finished
  work, big shutters and a low wall of swatches.
- **Hero prop:** the **pigment table** (a row of colour jars).
- **Teaching surface:** the main easel.
- **Interactive objects:** brushes, colour swatches, a canvas, the palette rail (2D twin of the real
  drawing studio).
- **Light:** `studio_warm`; palette **rose + mango + sky** (this world may use three accents — it is
  the colour world).
- **Host:** **Momo** (demonstrates a stroke).
- **Signature activity:** the drying rack gains a frame after the child saves a drawing.
- **Lesson fit:** teach = a stroke demo; pick = choose the matching swatch; match = colour → object.

### 9 · Computer & Digital Literacy — **The Digital Street**

- **Identity:** the safe digital street — devices with rules.
- **Room:** a small street of device shopfronts (a monitor shop, a keyboard bench, a printer nook,
  a mouse kiosk), with a rule lamp-post and a "safe route" pavement.
- **Hero prop:** the **keyboard bench**.
- **Teaching surface:** the rule lamp-post (digital-safety rules appear as lit signs).
- **Interactive objects:** a monitor, a keyboard, a mouse, a printer, a plug/socket pair.
- **Light:** `lab_cool`; palette **clay blue + purple**.
- **Host:** **Haroon** (explains how the machine works).
- **Signature activity:** the monitor screen shows the current lesson's device with a cursor that
  waits for the child.
- **Lesson fit:** teach = the device demonstrates; pick = choose the right part; match = part → job.

### 10 · Social Studies — **The Neighbourhood Walk**

- **Identity:** family → school → community → Pakistan; citizenship habits.
- **Room:** a miniature neighbourhood inside a room — a family home, a school gate, a community
  centre, a market stall, a flag pole with a garden.
- **Hero prop:** the **flag pole** (civic identity).
- **Teaching surface:** the community noticeboard.
- **Interactive objects:** house doors, community roles, a helping-hands chart.
- **Light:** `day_afternoon`; palette **sand + leaf**.
- **Host:** **Zimal** (community, sharing).
- **Signature activity:** the neighbourhood grows a new building as a new concept is taught.
- **Lesson fit:** teach = a building appears; pick = choose who helps; match = place → role.

### 11 · Health & Physical Education — **The Energy Garden**

- **Identity:** hygiene, food, movement, safety.
- **Room:** a garden with a hand-wash basin, a balanced-plate table, movement mats on the lawn, a
  safety corner and a fruit tree.
- **Hero prop:** the **balanced-plate table** (two halves).
- **Teaching surface:** the movement mats (sequence cards on the grass).
- **Interactive objects:** soap and water steps, fruit/veg baskets, a skipping rope, a first-aid box.
- **Light:** `day_afternoon`; palette **leaf + mint**.
- **Host:** **Bibi** (body care, self-regulation).
- **Signature activity:** the mats light up one by one in the movement sequence.
- **Lesson fit:** teach = the sequence appears; pick = choose the right order step; match = habit →
  object.

### 12 · Life Skills & Emotional Intelligence — **The Calm Corner**

- **Identity:** feelings named, skills practised (Bibi's home).
- **Room:** a cosy nook with a rug, cushions, a low shelf of feeling jars, a breathing lamp and a
  window onto the garden.
- **Hero prop:** the **feeling wall** (a wall of labelled jars).
- **Teaching surface:** the rug (scenario cards laid out).
- **Interactive objects:** feeling jars, breathing lamp, a problem-steps board, a turn-taking token.
- **Light:** `shade_verandah`; palette **plum + rose**.
- **Host:** **Bibi** (breathing, empathy, turn-taking).
- **Signature activity:** the breathing lamp slowly dims and brightens with a 4-count breath.
- **Lesson fit:** teach = a feeling jar appears; pick = choose the feeling; match = situation →
  feeling.

### 13 · Music, Rhymes & Storytelling — **The Rhythm Stage**

- **Identity:** voice and ear.
- **Room:** a small proscenium stage with a footlight, a mic stand, a drum, a bell, a string of
  paper lanterns and a small audience of cushions.
- **Hero prop:** the **proscenium arch** with the footlight.
- **Teaching surface:** the stage floor (rhythm bars light in sequence).
- **Interactive objects:** the mic stand, the drum, the bell, a beat counter.
- **Light:** `studio_warm` with a footlight practical; palette **purple + mango**.
- **Host:** **Kiki** (performing, trying again on stage).
- **Signature activity:** the footlight pulses on the beat; a rhyme chain links panels.
- **Lesson fit:** teach = a rhyme panel appears; pick = choose the next word; listen = the beat
  plays.

### 14 · Communication & Speaking — **The Talking Circle**

- **Identity:** turns, questions, presentations.
- **Room:** a circle of cushions on a patterned carpet, a low table with turn tokens, two speech
  ribbons that float between speakers, and a window onto the courtyard.
- **Hero prop:** the **turn token** (a carved wooden disc that moves around the circle).
- **Teaching surface:** the carpet (the turn-taking ring).
- **Interactive objects:** turn tokens, question cards, a microphone stand (the speaking studio's
  2D twin).
- **Light:** `day_morning`; palette **teal + clay blue**.
- **Host:** **Zimal** (listening, turn-taking, polite forms).
- **Signature activity:** the turn token travels to the child when it is their turn to speak.
- **Lesson fit:** teach = a model exchange is shown; pick = choose the polite reply; match = question
  → answer.

## 3 · Character hosting map

| World | Host | Secondary presence |
| --- | --- | --- |
| English | Momo | letter buddy **Abc** (English chamber) |
| Urdu | Zimal | — |
| Mathematics | Haroon | — |
| Islamiyat | Bibi | — |
| Qaida | Bibi | letter buddies **Alif / Bey / Jeem** |
| General Knowledge | Haroon | — |
| Science | Zimal | Kiki (in "try it" moments) |
| Art | Momo | — |
| Computer | Haroon | — |
| Social Studies | Zimal | — |
| Health & PE | Bibi | Kiki (movement moments) |
| Life Skills | Bibi | — |
| Rhymes | Kiki | Momo |
| Communication | Zimal | Haroon |

Rules: the host is present **on stage**, never in the deck; the letter buddies only appear in the
English and Qaida chambers (they are teaching instruments, not campus residents); a friend is never
shown talking while teacher narration is playing (they would compete for the audio channel).

## 4 · Wing architecture (the shared kit)

To keep fourteen rooms affordable and consistent, the rooms are assembled from a **wing kit**:

| Kit piece | Variants | Used by |
| --- | --- | --- |
| Shell | courtyard room, covered bazaar, hall, terrace, lab, garden, round room, street | every world |
| Floor | stone, tile, grass, carpet, boards | every world |
| Walls + arch | 3 arch types, 4 wall finishes | every world |
| Ceiling / roof | open sky, awning, arches, beams | every world |
| Window set | shutter, arched, none | every world |
| Furniture | bench, counter, shelf, table, rug | every world |
| Teaching surface | slate, chalkboard, easel, workbench, screen, rug | every world |
| Practical lights | lantern, lamp, strip, footlight | every world |
| Plants | 6 species, 3 sizes | every world |
| Interactive props | per world (authored individually) | every world |

**Budget rule:** kit pieces are shared geometry with per-world materials; only the hero prop and the
interactive objects are unique per world. This keeps 14 rooms within one engine's reach and makes
them look like one campus.

## 5 · The two annexes (not subject worlds)

| Annex | Purpose | Look |
| --- | --- | --- |
| **Studio terrace** | Drawing studio + gallery | Easels, a drying rack, the big shutters of the Art wing, open to the sky |
| **Playground** | Games hub + Count & Tap | A painted cart, a slide, a chalk hopscotch, the friends playing |
| **School office** | Parent area (behind a low wall) | Same campus, quieter light, a desk, ledgers and a lamp |

## 6 · Environment-to-lesson mapping (how the 3D world serves the curriculum)

| Step type | 3D behaviour | 2D twin in the deck |
| --- | --- | --- |
| **Welcome** | The host greets at the door; the camera does a 1.4 s `cam_wide` reveal | Greeting caption + "Start" |
| **Listen** | The teaching surface plays the clip; an object animates to the sound | Caption bubble + replay |
| **Teach** | The host demonstrates with the hero prop; the object performs the concept | Caption bubble + "Next" |
| **Pick** | The deck's options appear as 2D cards; the 3D scene shows the question object | Answer cards (64 dp) |
| **Match** | The 3D scene shows the pairs to connect; the deck shows the pair list | Pair rows with connect handles |
| **Summary** | The host celebrates in the room; the room's lights warm up | Real attempt summary |

**The 3D never carries required reading.** A child who ignores the stage entirely can still complete
every lesson from the deck — the stage makes it meaningful, not mandatory.

## 7 · Asset pipeline for environments (summary)

1. Author in Blender (or equivalent), metric scale, ground at y = 0, one material per kit piece.
2. Export to the project's own compact format (`.dsmesh` + `.dsmat`), **no glTF SDK** — see
   `07_ACCESSIBILITY_AND_PERFORMANCE.md` §6 for the format and the reasoning.
3. Validate in the app's own validator (bounds, texture count, triangle count, missing textures).
4. Author a 2D twin icon for every interactive object (the deck's illustration language).
5. Register every file in `docs/design/ASSET_LEDGER.md` before it ships.
