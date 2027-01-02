# Digital School — Asset & provenance ledger v1 (Stage 1a)

**Rule:** every asset in `docs/design/` is original work created for this project unless a row states otherwise. No third-party files, no hotlinks, no copyrighted characters, no unlicensed fonts or recordings. Concept art is **direction only** — never shipped as an app asset or presented as a screenshot.

| ID | File(s) | Type | Creator / source | License | Status & use |
|---|---|---|---|---|---|
| DS-A001–023 | `icons/*.svg` (home, book-open, ball, book-bookmark, pencil, brush, music, mic, chat-sound, medal, shield, sliders, chevron-start, chevron-end, replay, check-circle, bulb, speaker, speaker-off, star, skip-end, close, plus, sprout) | UI icons, 24dp grid | Agent-authored original vectors for Digital School | Project original | Approved for Stage 1c component library |
| DS-M001 | `motifs/courtyard.svg` | Hero illustration | Agent-authored original vector | Project original | Approved (Stage 1a); adapted into the app as Compose `CourtyardHero` (original code, Stage 1d) |
| DS-M002 | `motifs/chalkboard.svg` | Decorative motif | Agent-authored original vector | Project original | Classroom surfaces |
| DS-M003 | `motifs/book.svg` | Decorative motif | Agent-authored original vector | Project original | Reading/story surfaces |
| DS-M004 | `motifs/sprout.svg` | Decorative motif | Agent-authored original vector | Project original | Progress/growth surfaces |
| DS-T001 | `type-samples.svg` | Type specimen | Agent-authored; system font stacks only | Project original (no font files bundled yet) | Bilingual type review; bundled-font decision still requires license review |
| DS-F001–006 | `frames/home-en.svg`, `frames/home-ur.svg`, `frames/lesson-en.svg`, `frames/lesson-ur.svg`, `frames/parent-en.svg`, `frames/parent-ur.svg` | High-fidelity design frames | Agent-authored original vectors; sample data clearly annotated | Project original | Stage 1b owner review — **not screenshots** |
| DS-C001 | `characters/momo-concept.png` | Mascot concept sheet (Momo the bunny) | AI-generated concept art (Arena image generation, 2026-12-31); **owner-selected from 2 candidates** | Direction only; final in-app Momo will be redrawn as original vector art and re-registered in this ledger | Owner-selected; poses cover wave/read/point/celebrate/listen directions; no app use yet |

| DS-S001 | In-app `StoryArtFigure` (Compose code, 8 geometric page-art variants) | Story page art | Agent-authored original Compose drawing | Project original | In-app since Stage 1d; final illustration coverage will replace/extend it |
| DS-C002–005 | `app/src/main/res/drawable-nodpi/char_abc.png`, `char_alif.png`, `char_bey.png`, `char_jeem.png` | Clay mascot characters (Abc blue, Alif yellow, Bey coral, Jeem mint) | AI-generated original art (Arena image generation, 2027-01-01); checkerboard background removed + downscaled to ≤460px via `tools/artwork/make_transparent.py` (agent-authored) | Project original | In-app clay UI v2 (owner direction 2027-01-01): home character strip, welcome, avatar picker |
| DS-C006–010 | `app/src/main/res/drawable-nodpi/char_haroon.png`, `char_zimal.png`, `char_momo.png`, `char_kiki.png`, `char_bibi.png` | Guide characters: Haroon (boy, blue varsity), Zimal (girl, pink cardigan), Momo (bunny), Kiki (lion cub), Bibi (kitten) | AI-generated original art (Arena image generation, 2027-01-01); owner-approved from reference sheet; green-screen chroma-keyed + downscaled ≤640px via `tools/artwork/make_transparent.py` pipeline (agent-authored) | Project original | In-app (owner approval 2027-01-01): home guide strip; educational guide roles per master curriculum |

| DS-C011 | In-app `LetterBuddyFigure` / `LetterBuddyPlates` (Compose Canvas code, 4 buddies × 5 poses) | Vector letter-buddy art, drawn in code | Agent-authored original Compose drawing from the locked palettes in `docs/design/characters/letter-buddies.md` (2027-01-02) | Project original (no third-party asset, no font file) | **In-app since the letter-buddy batch**: English and Qaida subject screens + classroom. Static poses only — no animation claim. |
| DS-L001 | `artwork/launcher-source.png` → `app/src/main/res/drawable-xxxhdpi/ic_launcher_foreground_art.png`, `app/src/main/res/mipmap-*/ic_launcher.png` + `ic_launcher_round.png`, adaptive `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` (wrapped by `drawable/ic_launcher_foreground.xml`) | Launcher mark (foreground + round + adaptive) | Original art generated for this project in Batch A (Digital School launcher icon); **registered retrospectively on 2027-01-02** — it had no ledger row before | Project original | Shipped as the app icon on every supported device (minSdk 26 → adaptive icon). Shows the four buddy nameplates + letter tiles + 123 |
| DS-C012 | `docs/design/characters/letter-buddies.md` | Character sheet (cast, locked palette, pose library, placement map) | Agent-authored, derived from the owner-approved DS-C002–005 art and the locked cast of `docs/design/universe/05_CHARACTER_SYSTEM.md` | Project original | Reference for every buddy rendering; design document, never shipped in the APK |

## Pending provenance decisions
- Launcher mark with buddy bodies: `DS-L001` (the shipped mark) carries the four buddy **nameplates** but draws letter tiles, not the buddy bodies. Re-cutting the mark is an owner decision (one character per review cycle), not an in-place edit.
- Bundled Latin/Urdu fonts: must pass license + glyph-coverage review before Stage 1c ships any font file (system fallbacks until then).
- Momo final vector art: redrawn from the approved concept; new ledger row with creator, date, and license will replace DS-C001 for app use.
- Kiki the lion cub, child/family avatars (Haroon, Zimal, Bibi) and teacher characters: to be designed only after Momo direction is approved (Stage 1d, one character per review cycle).
- Audio recordings: not started; any future recordings get stable asset IDs, transcripts, duration/size limits, and license rows in this ledger before use.

## Phase 5 planned assets (specified, **not yet created** — no ledger row is complete until the file exists)

| ID | Planned asset | Type | Creator / source | License | Status & use |
|---|---|---|---|---|---|
| DS-M501–514 | 14 subject-wing environment sets (kit pieces + hero prop + teaching objects) | 3D scene assets | To be authored for Digital School | Project original | **Planned** — format `.dsmesh`/`.dtex`; budget ≤ 60 k tris, ≤ 8 MB textures per wing |
| DS-M520–523 | Campus hub, studio terrace, playground, school office | 3D scene assets | To be authored for Digital School | Project original | **Planned** — same budget rule |
| DS-C020–028 | Haroon, Zimal, Momo, Kiki, Bibi + Abc/Alif/Bey/Jeem as in-world assets | 3D/2.5D character assets | To be derived from the approved 2D art (DS-C006–010, DS-C002–005) — appearance locked | Project original | **Planned** — v1 composites the approved PNGs into 3D; a full-3D pilot for Momo only, pending measured evidence |
| DS-A024–036 | 13 new UI icons (wing, portal, hub, bookmarkFilled, sound_on, sound_missing, brush_large, certificate, certificate_locked, leaf, ladder, breath, spotlight) | UI icons, 24 dp grid | Agent-authored original vectors for Digital School | Project original | **Planned** — same construction as DS-A001–023 |
| DS-W001–014 | 14 world symbols (one per subject wing) | Original glyph set | Agent-authored original vectors for Digital School | Project original | **Planned** — subject identity = label + symbol + colour, never colour alone |
