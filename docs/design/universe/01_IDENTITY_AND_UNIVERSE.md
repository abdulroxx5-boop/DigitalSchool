# 01 · Identity and the School Universe

The creative core of the redesign: what the child sees, how it feels, and how it differs from
anything else in the child's app drawer.

---

## 1 · The identity statement

> **Digital School is one continuous campus, experienced from a child's own eye height.**
> Fourteen wings open off a shared balcony walkway. Each wing is a different world with its own
> light, its own objects and its own way of teaching. A friendly cast of five lives there and moves
> between wings. Every screen keeps its work on a soft clay deck in front of the world — so the
> child always sees *where* they are while they learn.

Five adjectives govern every decision: **warm, clay-soft, sunlit, unhurried, honest.**

## 2 · What this universe deliberately is **not**

The Drawing App's identity (world map, floating islands, art-studio concept) is explicitly **not**
borrowed. Digital School's own rules:

| Not this | But this |
| --- | --- |
| A top-down map of nodes | A **walk-in** campus; the camera never rises above a child's head |
| Floating islands in a void | A **grounded courtyard** with walls, shade, sky and a floor the child stands on |
| A studio where you make art | A **school** where you learn; the art world is one wing of it |
| Free-floating avatars with no job | Five **roles** (big brother, little sister, mascot, courage coach, calm friend) with a placement map |
| Neon/game-console gloss | **Matte clay + chalk + paper**, daylight-led, low-gloss, no bloom |
| Landscape as an afterthought | **Landscape is the only mode**; portrait is a bug |

## 3 · The campus plan

```
                    ┌──────────────────────────────────────────────┐
                    │        SKY DOME — warm afternoon gradient     │
                    │                                              │
     ┌──────────────┴──────────────────────────────────────────────┴──────────────┐
     │  BALCONY WALKWAY  (the spine — always visible behind the deck)            │
     │                                                                            │
     │  ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐        │
     │  │ENGLISH │ │ URDU   │ │ MATHS  │ │SCIENCE │ │ QAIDA  │ │ISLAMIYAT│ ...   │
     │  │  lane  │ │ garden │ │ bazaar │ │  lab   │ │  hall  │ │ terrace │        │
     │  └────────┘ └────────┘ └────────┘ └────────┘ └────────┘ └────────┘        │
     │                                                                          │
     │            ┌───────────────────────────────────┐                         │
     │            │      THE COURTYARD HUB            │  ← home / subject map   │
     │            │  (shaded verandah, fountain,      │                         │
     │            │   noticeboard, well, 5 friends)   │                         │
     │            └───────────────────────────────────┘                         │
     └────────────────────────────────────────────────────────────────────────────┘
```

- **The hub is the home.** Not a menu of tiles on a blank page: the child stands in a shaded
  courtyard with a fountain, a noticeboard (today's plan), a well (stories), a painted game cart
  (games), easels (art), a book cart (reading), a desk (writing), a round rug (speaking), and the
  five friends milling about. Tapping a friend or an object walks the child into a wing.
- **The walkway is the spine.** Between hub and wing there is always a short walk along a balcony
  with a railing, a shade awning and hanging plants. It gives the app its sense of place and lets
  the camera "breathe" between screens (2–3 s, skippable by tap).
- **Fourteen wings.** One per subject world, each with its own floor plan, light and props
  (`04_SUBJECT_ENVIRONMENTS.md`).
- **Two annexes** off the walkway, visually distinct but part of the same campus:
  the **Studio terrace** (art/drawing/gallery) and the **Playground** (games).
- **The school office** (parent area) is behind a low wall with a small gate — visible from the
  courtyard, never part of the child's play space. It is rendered in the *same* 3D world but with a
  different camera and a quieter light rig, so parents feel the same campus.

### 3.1 Spatial rules

1. **Child height always.** Camera eye height 1.05–1.20 m. No aerial shots, ever.
2. **A room has a floor.** Every wing has ground contact, a horizon and a shadow catcher.
3. **One hero prop per wing** readable in a 1-second glance (a balance scale, a globe, a fountain).
4. **Every wing has a seat.** A child must be able to imagine sitting down to work there — the
   deck in that wing is the desk.
5. **The walkway is always behind you.** Leaving a wing plays a 1.2 s reverse walk to the hub so
   the child never loses the map in their head.

## 4 · The signature composition: **Stage & Deck**

Every screen in the app uses the same two-layer anatomy. This is the single strongest carrier of
the identity.

```
┌───────────────────────────────────────────────────────────────────────────┐
│  STAGE  — 3D world, full-bleed, child-eye camera                          │
│  · the wing the lesson happens in                                         │
│  · the hero prop, the light, the weather, the friend hosting the lesson    │
│  · gently alive: idle drift, dust motes, hanging plants, a bird           │
│                                                                           │
│      ╭───────────────────────────────╮                                    │
│      │  DECK — illustrated 2D UI      │   ← clay sheet, 20 dp radius,     │
│      │  · caption bubble (always on)  │     24 dp lift, warm paper        │
│      │  · the task, the controls      │                                   │
│      │  · honest states & banners      │                                   │
│      ╰───────────────────────────────╯                                    │
└───────────────────────────────────────────────────────────────────────────┘
```

**Deck rules**

- The deck is a **clay sheet**: paper surface `#FFF8EA` at 96 % opacity, 24 dp corner radius, one
  soft shadow (`0, 12, 32, 18 %`), and a 2 dp inner top highlight so it reads as a physical board.
- The deck **never covers the hero prop**. The composition reserves the stage's "hero band" (the
  upper 46 % in landscape) and the deck slides below or beside it.
- The deck carries **all** text, controls, captions, progress and honest states. The stage carries
  **atmosphere and teaching objects** only — never required reading.
- **Captions are always visible**, whether or not a clip exists. If a clip is missing the screen
  shows the truthful banner and the caption stays.
- The deck is the **only** element that mirrors in RTL. The stage never mirrors (except the
  explicit rule for writing boards in `02_LANDSCAPE_SYSTEM.md` §7).

**Composition modes**

| Mode | Where it is used | Layout |
| --- | --- | --- |
| **A · Stage & Deck** (default) | Home, lessons hub, subject wings, stories, rewards | Stage full-bleed; deck bottom-anchored, 46–54 % of height, scrolls internally |
| **B · Split Stage** | Classroom (lesson), studios (reading/writing/speaking) | On wide breakpoints: stage 42 % left (LTR) / right (RTL), deck in the remaining column; on narrow: mode A |
| **C · Full Deck** | Parent tools, settings, backup, reports | 2D only; a small 3D "window" (22 % width, rounded) shows the courtyard for warmth — never in front of data |

## 5 · 3D art direction

### 5.1 Materials (matte clay family — no photoreal PBR)

| Material | Roughness | Spec | Where |
| --- | --- | --- | --- |
| `clay_matte` | 0.85 | 0.05 | Characters, tiles, furniture, walls |
| `clay_satin` | 0.62 | 0.12 | Glossy props (pottery, glass jars, water) |
| `chalk_board` | 0.92 | 0.02 | Blackboard, slate boards, wings' teaching surfaces |
| `paper_card` | 0.95 | 0.02 | Noticeboards, worksheets, book pages |
| `brass` | 0.35 | 0.55 | Bells, taps, trophy cups, door handles |
| `foliage` | 0.80 | 0.08 | Plants, trees, creepers (with 2-sided leaves) |
| `fabric` | 0.98 | 0.02 | Awnings, cushions, rugs, banners |
| `water` | 0.10 | 0.60 | Fountain, lab beakers (with refraction off, tinted) |

Rule: **no bloom, no SSAO, no screen-space reflections in shipped builds.** Depth is sold with
baked soft shadows, a vertical light gradient and fog, not with post-processing.

### 5.2 Light rigs (one per mood, three per wing maximum)

| Rig | Key | Fill | Rim | Accent practical | Used by |
| --- | --- | --- | --- | --- | --- |
| `day_morning` | 5200 K, 35° front-left, 1.0 | Sky blue, 0.35 | Warm white, 0.25 | none | Hub, English, Social |
| `day_noon` | 5600 K, 60° top, 1.05 | Sky, 0.40 | 0.20 | none | Maths, Science, Computer |
| `day_afternoon` | 4300 K, 25° right, 0.95 | Peach, 0.30 | 0.30 | none | Art, Rhymes, Health |
| `shade_verandah` | 4800 K, soft, 0.75 | Cool sky, 0.45 | 0.25 | one lantern | Hub at "evening", Qaida |
| `lantern_gold` | 3200 K, low, 0.85 | Deep teal, 0.25 | 0.35 | 2–3 lanterns | Islamiyat, evening hub |
| `lab_cool` | 6000 K, 40°, 0.95 | Neutral, 0.40 | 0.30 | strip light | Science, Computer |
| `studio_warm` | 5000 K, 45°, 1.0 | Cream, 0.35 | 0.35 | bounce card | Art, Communication |

### 5.3 Camera language

| Preset | Height | FOV | Behaviour | Where |
| --- | --- | --- | --- | --- |
| `cam_courtyard` | 1.15 m | 46° | Slow 3° idle drift; the child can drag ±25° yaw / ±12° pitch | Hub, wings |
| `cam_desk` | 1.05 m | 40° | Locked on the deck's subject; no drift | Classroom, studios |
| `cam_wide` | 1.30 m | 52° | Reveal shot used on entering a wing (1.4 s) | Transitions |
| `cam_close` | 1.00 m | 34° | For the hero prop during a teach step | Props |
| `cam_office` | 1.25 m | 44° | Quieter, slightly higher, warmer | Parent area |

- No camera ever spins, zooms fast, or follows a child through a wall.
- Every drag interaction is clamped, inertial (damped, 0.88), and returns to rest after 4 s idle.
- **Cameras do not mirror in RTL.** Only the deck mirrors.

### 5.4 Ambient life (the world must feel alive, cheaply)

| Element | Behaviour | Cost |
| --- | --- | --- |
| Hanging plants / banners | 2-axis sway, ±1.5°, 0.25 Hz | Vertex shader |
| Dust motes in sunbeams | 40 sprites, slow drift | One additive quad pass |
| A bird on the roof | One sprite, occasional hop | One animated quad |
| Fountain water | Two scrolling UV planes | Texture scroll |
| Chalk dust puff on a "write" | 8 sprites, 600 ms | Particle burst |
| Flags / bunting | 1-axis sway | Vertex shader |

All ambient motion is **off** under reduced-motion and under the low device tier.

## 6 · Time-of-day arc (decision D4)

The campus light shifts with the child's session, so a session feels like a day:

- First 10 minutes → `day_morning`; midday → `day_noon`; after 25 minutes → `day_afternoon`;
  parent area → `lantern_gold`/`shade_verandah` regardless.
- The change is a **2.5 s cross-fade** of the light rig only (colour + intensity), never a scene
  reload, and it is **disabled** under reduced motion and in the low tier.
- It never affects readability: the deck is lit by its own flat layer and never darkens.

## 7 · Illustration language for the 2D deck

- **Clay-rounded everything.** 16–28 dp radii, 2 dp strokes in `ink`, soft double shadows.
- **Original vector motifs** only (courtyard, chalkboard, book, sprout already exist and are
  extended); no emoji, no stock art, no third-party illustration.
- **Subject identity is never colour-only** — every subject tile carries label + symbol + colour.
- **State art**: an empty deck shows a purpose-drawn scene (e.g. an empty chalk tray for "no
  lessons yet"), not an empty rectangle.
- **Type**: existing tokens v1 remain the base; the deck adds a "stage caption" style for 3D-linked
  labels (`06_TOKENS_AND_MATERIALS.md`).

## 8 · How the identity differs from the Drawing App (explicit)

| Aspect | Digital School | (Not adopted) map/islands/art-studio identity |
| --- | --- | --- |
| Spatial model | Walk-in campus rooms | Floating islands on a map |
| Camera | Child eye height, room-bound | Free aerial orbit |
| Progression | Wings of a school, real rooms | Nodes on a board |
| Cast | Five roles inside classrooms | Generic mascots decorating a map |
| Work surface | A clay deck in front of the world | Full-screen canvas |
| Subject colour | 14 world palettes with label + symbol | One palette for the whole map |
| Motivation | Learning places you go to | Making things you create |

## 9 · Success criteria for the identity (how we will know it landed)

1. A child can point at a wing and say what happens there (recognition, not memorisation).
2. Every wing is identifiable from a single still frame — the hero prop reads instantly.
3. The 2D deck never looks like a generic Material screen: it looks like a physical board in a
   place.
4. The five friends are recognisable in silhouette alone and their roles are guessable.
5. No screen is a grid of empty buttons; every screen shows a scene, an object or a character.
6. The app feels like one place, not fourteen unrelated screens.
