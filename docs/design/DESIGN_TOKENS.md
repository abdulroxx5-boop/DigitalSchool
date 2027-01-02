# Digital School — Design Tokens v1 (Stage 1a output)


> **Phase 5 extension (31 December 2026):** this v1 token set is the base of the premium 3D
> School Universe and stays valid. The world palettes, deck/stage surface tokens, 3D material and
> light-rig tokens, camera presets and motion tokens are defined in
> `docs/design/universe/06_TOKENS_AND_MATERIALS.md`.

**Status:** Direction adopted for Stage 1b frames; becomes Compose theme + resources in Stage 1c.
**Decisions locked by owner (2026-12-31):** display name **Digital School**; fresh start; no parity claims to any unreferenced app.

## Principles (locked)
1. Calm, warm, readable. No clutter, no manipulative reward loops, no frightening errors.
2. Every state is designed: default, empty, loading, error, offline, permission-denied, voice-unavailable, locked, confirm, insufficient-data.
3. Bilingual first: English and Urdu (RTL) are equal citizens; interface locale drives layout direction.
4. Honest UI only: no fake counts, fake online/sync states, decorative-only audio, invented progress.
5. Accessibility baseline: measured contrast, ≥48dp touch targets (56dp for child primary actions), TalkBack order, 200% font scale support, reduced-motion behavior.

## Color tokens

| Token | Hex | Usage |
|---|---|---|
| `paper` | `#FFF8EA` | App background |
| `surface` | `#FFFFFF` | Cards, sheets, dialogs |
| `ink` | `#202D32` | Primary text, key icons |
| `inkSecondary` | `#425359` | Secondary text |
| `primary` | `#005C55` | Primary actions, progress |
| `onPrimary` | `#FFFFFF` | Text/icons on primary |
| `primaryContainer` | `#DDF3E4` | Chips, soft highlights |
| `secondary` | `#653E68` | Secondary accent, teacher/mascot accents |
| `success` | `#23653F` | Correct feedback, positive states |
| `warning` | `#794900` | Voice-unavailable, caution banners (container `#FFF3DC`) |
| `error` | `#992F31` | Errors, destructive confirms |
| `outline` | `#6F7D78` | Strong borders, disabled-adjacent edges |
| `outlineSoft` | `#E3E7E4` | Hairlines, card strokes, empty tracks |
| Illustration grounds | mint `#DDF3E4` · mango `#FFD98A`/`#E9A63B` · rose `#FBE1E7`/`#C2524E` · sky `#DFECFA` · leaf `#7FBF8E` · trunk `#8A5A38` | Art only, never text carriers |

Rules: pale subject accents never carry text — a subject is always identified by label **and** symbol as well as color. Body text ≥ 4.5:1 contrast; large type and essential icons ≥ 3:1. Pairs are measured at implementation and recorded; if a pair fails, the token changes, not the test.

## Typography

| Role | Size/line | Weight | Notes |
|---|---|---|---|
| Child display | 32/40 | 700 | Greetings, lesson titles |
| Child section | 24/32 | 700 | Card titles |
| Child body | 18/28 | 400–600 | Instructions, captions |
| Child label | 16/24 | 600 | Buttons, chips |
| Child micro | 13/18 | 500–600 | Step counts, meta |
| Parent title | 24/32 | 700 | Dashboard headers |
| Parent body/numerals | 16/24 | 400–600 | Reports, stats |

- Latin stack (system first): `Nunito, 'Segoe UI', 'Trebuchet MS', sans-serif`. Any bundled font requires license review before Stage 1c ships it.
- Urdu stack (system first): `'Noto Naskh Arabic', 'Noto Nastaliq Urdu', 'Urdu Typesetting', 'Jameel Noori Nastaleeq', serif`. Naskh-first for UI legibility; Nastaliq acceptable for story text.
- Urdu line height ≥ 1.7em; never fixed-height text containers; no manual glyph reversal; text direction from locale, mixed-direction runs left to the bidi algorithm.
- Numerals: interface numerals follow interface language (Urdu UI shows `۰۱۲۳…`); lesson numerals follow lesson language. Mixed runs verified visually in frames.

## Geometry
- Spacing scale: 4 / 8 / 12 / 16 / 24 / 32 dp.
- Radius: card 20, button 16, chip 12, bottom sheet 24.
- Elevation: 0–3dp (cards 1dp, floating controls 3dp). Shadows never carry meaning alone.
- Touch targets ≥ 48dp everywhere; 56dp for child primary actions. Icons 24dp grid, 2px rounded strokes.
- Progress track height 8dp; progress dots 12dp.

## Motion
- Feedback/transitions 120–220ms, 250ms hard cap.
- No perpetual attention loops; celebration anims are brief and skippable.
- Reduced motion: immediate state changes, no transforms; correctness never depends on animation, color, or audio alone.

## Responsive
- <360dp: stack actions; 360–599dp: single column; ≥600dp: list/detail where it helps.
- Short landscape and 200% font scale revert to a scrolling single column.
- RTL mirrors start/end and directional chevrons only; icons that are not directional never mirror.
- Lesson-language text (e.g., English words inside an Urdu lesson) keeps its own direction.

## Voice & captions in UI
- Caption bubble is always visible; audio is never the only channel.
- Replay is always present; when a voice is unavailable the screen shows the honest warning banner (warning tokens) while practice still works.

## Component inventory to build in Stage 1c
`DsScaffold`, `SectionHeader`, `DsCard`, `ChildActionButton` (56dp), `QuietButton`, `DsChip`, `ProgressDots`, `LinearProgressBar`, `CaptionBubble`, `AnswerCard`, `SubjectRow`, `StateBanner` (info/warning/error/empty), `EmptyState`, `StatCard`, `IconChip`, `AvatarBadge`, `LockedRow` — each with Compose previews (default + key states), bilingual string resources, and focused UI tests.
