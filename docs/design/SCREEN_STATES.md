# Digital School — Screen inventory, navigation and state map v1 (Stage 1a output)


> **Phase 5 extension (31 December 2026):** this v1 route/state map is superseded by the landscape
> blueprint in `docs/design/universe/03_SCREEN_BLUEPRINT.md` (30 screens, Stage & Deck composition,
> per-screen states). This file stays as the historical Stage 1a record; nothing here is deleted.

Routes are **proposed** for Stage 1c implementation (single activity, Navigation Compose, type-safe routes). Parent surfaces sit behind the parent gate. Nothing here is navigable yet.

## Route map

| Route | Screen | Primary action | Critical states |
|---|---|---|---|
| `welcome` | Privacy-first welcome | Continue to guardian setup | First run vs returning |
| `guardian_setup` | Interface language, parent PIN creation | Save | Weak PIN, mismatch, save failure |
| `child_picker` | Choose active child | Enter Home | No child yet → child_create |
| `child_create` | Nickname, class, avatar, lesson language | Create | Invalid/empty input, duplicate nickname, save failure |
| `home` | Child Home + daily plan | Continue plan | New learner (no records) → starting suggestion; budget used → break suggestion |
| `subjects` → `chapters` → `lessons` | Curriculum browser | Open lesson | Unavailable class subjects hidden; missing pack → explicit recovery |
| `classroom/{lessonId}` | Teach → practice → summary | Answer / retry / skip | Step dots, caption always visible, voice-unavailable banner, resume checkpoint |
| `play` → `game/{id}` | Games hub + play | Play | Rules before start; result summary |
| `stories` → `reader/{id}` | Story reader | Read | Persisted page, bookmark |
| `reading` / `writing` | Practice studios | Read/trace | Evaluated strokes, retry with hint |
| `speak` | Speaking practice | Mic activity | Guardian consent FIRST; denied → non-speaking route; capture stops on exit/background |
| `draw` → `gallery` | Drawing + gallery | Save / open | Empty gallery, storage full, confirmed delete only |
| `rewards` | Badges + certificates | View criteria | Shows earning rules; no fake progress |
| `parent_gate` | PIN unlock | Unlock | Lockout with remaining attempts, recovery, no plaintext anywhere |
| `parent_dashboard` | Report home | View report | Insufficient-data trend note |
| `parent_children` / `parent_reports` / `parent_worksheets` / `parent_settings` / `parent_privacy` / `parent_backup` / `parent_content_health` | Parent tools | Manage | Delete requires explicit confirmation screen; corrupted import writes nothing |

## State matrix (behavior per non-default state)

| Screen | Empty / no data | Loading | Error | Offline | Permission denied | Voice unavailable | Locked / confirm | Insufficient data |
|---|---|---|---|---|---|---|---|---|
| Home | New-learner starting suggestion (honest, no invented accuracy) | Skeleton once, announced once | Retry keeps work | Core works offline; online-only features disabled honestly | n/a | n/a | n/a | Plan shows next lesson, not fake mastery |
| Classroom | n/a | Step content loads from pack | Retry step, resume checkpoint | Works (packs are local) | n/a | Warning banner + captions; replay disabled honestly | n/a | n/a |
| Speaking | No approved activity → explain | n/a | Retry capture | Not offered (no cloud ASR) | Non-speaking route offered | Captions only | Consent gate first | n/a |
| Stories/Reading/Writing | Empty shelf message + one next action | Once | Retry | Works | n/a | Captions only | n/a | n/a |
| Gallery | “No drawings yet” + draw action | Once | Retry save | Works | n/a | n/a | Delete = explicit confirm screen | n/a |
| Rewards | “Earn your first badge” + criteria | Once | Retry | Works | n/a | n/a | n/a | Criteria shown, progress real |
| Parent dashboard | Zero-records explainer | Once | Retry | Local data always viewable | n/a | Voice preview unavailable note | PIN gate + lockout | “—” stats + trend disabled note |
| Backup/Restore | No backups yet | Progress + never blocks UI | Rollback, writes nothing on invalid input | Import from local file only | n/a | n/a | Restore-as-new-child confirm | Version mismatch reported |

## Global behaviors
- One profile’s back stack never leaks into another’s; switching child resets navigation state.
- Process death: classroom/gallery/story resume from durable checkpoints.
- Audio queue cancels on navigation and background; no stale callbacks; audio focus handled.
- Loading announces at most once; retry never duplicates progress rows (idempotent transaction).
- No dead buttons anywhere: a control that cannot act now is disabled **with its reason visible**.
