# 03 · Screen-by-screen blueprint

Every screen the app ships (plus the ones the redesign adds), in the order a child or a guardian
meets them. Each entry fixes: **purpose · composition · content · states · characters ·
accessibility · honesty rules**.

Legend: **Mode A** Stage & Deck · **Mode B** Split Stage · **Mode C** Full Deck.
Composition and state rules are described in `02_LANDSCAPE_SYSTEM.md` and `07_ACCESSIBILITY_AND_PERFORMANCE.md`.

---

## A · The child's journey

### A1 · Welcome — "the school gate" (`welcome`)

- **Purpose:** first impression; get a child into the app in one tap, explain the promise, never
  collect anything before the guardian does.
- **Composition:** Mode A. Stage: the campus gate at `day_morning` — the verandah, the open gate, the
  courtyard visible beyond, a pigeon on the wall. Deck: a single large welcome card.
- **Content:** app mark (Digital School + 123 mark), one line in the interface language, one primary
  button **"Start"** (56 dp), a secondary line "Grown-ups: set up here" and the privacy note
  ("Nothing leaves this device. No ads. No sign-up.").
- **States:** *returning* → the button reads "Continue" and shows the last-used child's name; the
  gate swings open on tap. *first run* → "Start".
- **Characters:** Momo sits on the gate wall and waves when the button is pressed; Kiki peeks from
  behind the gate.
- **Accessibility:** the 3D stage is one TalkBack node ("School gate. Momo waves."); all text lives in
  the deck; the primary action is the first focusable element.
- **Honesty:** no "sign in", no "create account", no claim of cloud sync.

### A2 · Guardian setup (`guardian_setup`)

- **Purpose:** create the parent PIN and choose the interface language — before any child data.
- **Composition:** Mode C (2D only) with a small 3D office window. Rationale: a form is a form.
- **Content:** interface language (English / Urdu / system), 4-digit PIN + confirm, a one-time
  recovery code shown once with an explicit "I have written it down" acknowledgement.
- **States:** weak PIN (explains "use four different numbers"), mismatch (fields shake once, no
  colour-only error), save failure (retry; nothing is lost), PIN already exists (continue to unlock).
- **Characters:** none (adult surface).
- **Accessibility:** numeric keypad, 48 dp fields, error text announced by TalkBack, focus moves to
  the first invalid field.
- **Honesty:** the recovery code is displayed exactly once and never stored in plain text.

### A3 · Child picker — "roll call" (`picker`)

- **Purpose:** choose who is playing today.
- **Composition:** Mode A. Stage: the classroom doorway with cots/seats, warm morning light.
  Deck: the roster as clay seat-cards.
- **Content:** one seat-card per child (avatar glyph, name, class, today's lessons done), an "Add a
  child" card, and the guardian corner (locked).
- **States:** *no children* → an empty classroom scene with one big "Add a child" card; *many
  children* → horizontal scroll of seat-cards with a large tap target; *loading* → a one-time
  skeleton.
- **Characters:** each child card is flanked by a small 3D friend (Momo for the first, Kiki for the
  second, Bibi for the third…) — decorative, `importantForAccessibility = no`.
- **Accessibility:** cards are a11y nodes with a combined label ("Haroon, Nursery, 2 lessons done
  today"); the 3D scene is one node.
- **Honesty:** counts come from real completion records; a child with no records says "no lessons yet".

### A4 · Child create — "seat card" (`create`)

- **Purpose:** add a child: nickname, class, avatar, lesson language.
- **Composition:** Mode A (small stage: a desk with an empty name card) + Mode C behaviour in the deck.
- **Content:** name field (with the "your child can use a nickname" hint), class picker (5 levels,
  with a one-line description of each), avatar picker (the 4 letter buddies + 5 friends), lesson
  language (EN / UR / both).
- **States:** empty name → inline hint, button disabled with reason; duplicate nickname → allowed but
  flagged with a soft note (siblings may share nicknames); save failure → retry keeps the input.
- **Characters:** the chosen avatar is shown as a full 3D character on the stage, idling.
- **Accessibility:** pickers are radio groups with TalkBack announcements; the avatar list is a
  horizontal row, each item labelled by name.
- **Honesty:** class descriptions match the curriculum doc exactly; no promise of personalised content
  beyond the class level.

### A5 · Child Home — "the courtyard hub" (`home`) — **flagship screen**

- **Purpose:** the child's home in the campus; today's plan and the way into everything.
- **Composition:** Mode A. Stage: the courtyard at `cam_courtyard` — well in the centre (hero prop),
  noticeboard (today's plan), book cart (stories), game cart (games), easels (art), a desk (writing),
  a rug (speaking), the trophy shelf (rewards), the school office gate (parent, behind a low wall).
  Deck: a centred 720 dp sheet with the plan card, a "continue" button, quick-action chips and the
  friend strip.
- **Content (deck):** greeting with the child's name and the interface language's greeting; today's
  plan card (real activity list from `TodayPlan`, with class-level minute budget); one primary
  **"Start today's lesson"** button; quick chips (Stories · Games · Art · Reading · Writing ·
  Speak · Rewards); the five-friend strip; the parent corner (locked, padlock).
- **States:** *new learner* → "Let's start with…" (one real suggestion, no invented accuracy);
  *all done* → "You finished today's plan — free play!" with real totals; *loading* → skeleton deck
  over a dimmed stage, announced once; *offline* → a small "Offline — everything still works" chip.
- **Characters:** all five friends are present in the courtyard with idle behaviours (Haroon points at
  the noticeboard when a plan exists; Bibi naps on the rug when nothing is due; Zimal waters a plant;
  Kiki bounces on the game cart; Momo waves at the child).
- **Accessibility:** the courtyard is a single TalkBack node ("School courtyard. Momo waves."); the deck
  carries everything; tapping a friend is optional and duplicates a chip action.
- **Honesty:** the plan is computed from real completions and the class budget; no fake streak
  counters; the parent corner is visibly locked until the PIN is entered.

### A6 · Planner detail — "today's board" (`plan`, new)

- **Purpose:** see the whole day, why it is arranged this way, and mark what is done.
- **Composition:** Mode C inside the hub's deck (a full-height sheet over the courtyard, dimmed).
- **Content:** ordered activity list (revision first, then new lessons), each with subject chip,
  estimated minutes, and state (done / next / locked); a footer with the budget usage bar and an
  honest note when the budget is spent ("That's enough for today — tomorrow has more.").
- **States:** *no activities* → "Nothing scheduled for today" + the next suggested lesson; *budget
  used* → break suggestion; *loading/error* → as the home card.
- **Characters:** Momo stands beside the board in the dimmed stage (small, ambient).
- **Accessibility:** a real list semantics; each row announces subject, minutes and state.
- **Honesty:** no artificial urgency, no "don't break your streak!" language.

### A7 · Subject wings — "the walkway" (`lessons`)

- **Purpose:** choose a subject wing.
- **Composition:** Mode A. Stage: the balcony walkway looking along the wings; the wing nearest the
  child's next activity is framed and lit; others recede with fog. Deck: subject tiles with
  world-colour, symbol and label.
- **Content:** one tile per world available to the child's class (14 worlds; class level filters the
  list exactly as the current pack does), each showing the hero prop icon, subject name in both
  languages (or the interface language), lesson count for the class, and the child's real progress.
- **States:** *pack missing* → the tile is replaced by a "Content needs updating" card with a retry;
  *empty for class* → the world is hidden, not shown as empty; *loading* → skeleton.
- **Characters:** the wing's host friend appears at its doorway when the tile is focused.
- **Accessibility:** tiles are buttons with combined labels; colour is never the only differentiator.
- **Honesty:** lesson counts are computed from the loaded packs, not hardcoded.

### A8 · Subject wing interior — "the corridor of chapters" (`subject/{id}`)

- **Purpose:** navigate chapters and lessons inside one world.
- **Composition:** Mode A. Stage: the wing's interior from `cam_wide`, with the hero prop and the
  chapter's signature object. Deck: chapter accordion + lesson rows.
- **Content:** chapter headers with title and lesson count; lesson rows with title, step-type icon
  (welcome/listen/teach/pick/match), real duration, completion check, and a "needs practice" hint
  where the revision engine says so.
- **States:** *no lessons for class* → empty-with-reason; *pack error* → recovery card; *loading*.
- **Characters:** the world's host friend sits by the hero prop; for Qaida/English the relevant
  letter buddy floats beside the teaching surface.
- **Accessibility:** accordion headers are expandable nodes with state; lesson rows are buttons with
  state in the label ("Letter A, 4 minutes, done").
- **Honesty:** "needs practice" comes from `RevisionScheduler`, never a random badge.

### A9 · Classroom — "the lesson set" (`classroom/{subjectId}/{lessonId}`) — **flagship screen**

- **Purpose:** run the lesson: welcome → listen → teach → pick → match → summary.
- **Composition:** Mode B on L+/XL, Mode A on S/M. Stage: the world's teaching set with the host
  friend demonstrating. Deck: caption bubble (pinned to the stage edge), the task, answer cards, the
  action bar.
- **Content:** caption bubble (always visible, with a speaker + replay control and the honest
  "audio unavailable" state when a clip is missing); the task object (e.g. 3 letter tiles, a
  matching pair, a number pad); answer cards (64 dp min, one tap); gentle hint after a wrong
  answer; step dots; progress; the action bar (Back / Replay / Skip / Next).
- **States:** *audio missing* → caption stays, replay disabled **with the reason shown**, banner
  "This line has no voice yet — read with me"; *loading step* → one skeleton; *wrong answer* →
  hint + Kiki's encouraging animation, never a red cross on a child's face; *correct* → success
  chime + Momo's celebration, brief and skippable; *resume after process death* → checkpoint
  restored, step dots match; *lesson missing* → dedicated recovery screen (A9b); *offline* → works.
- **Characters:** the world's host friend demonstrates the step and reacts to the answer (idle → talk
  → listen → celebrate); the letter buddy appears for letter lessons.
- **Accessibility:** answers are buttons with labels; the stage is one node; feedback is announced
  politely; the caption is read automatically on step change when narration is off.
- **Honesty:** scoring comes from the existing reducer; no "mastered" language; skip is always
  available and recorded as a skip, not a failure.

### A9b · Lesson missing (`lesson-missing`)

- **Purpose:** recover when a lesson id does not resolve.
- **Composition:** Mode A with an empty classroom scene and an empty chalk tray (purpose-drawn).
- **Content:** "This lesson isn't available" + what to do: "Back to the wing" and "Refresh content".
- **States:** *retry* → spinner on the button, one attempt; *still failing* → honest note that the
  content pack needs updating.
- **Characters:** Momo looks at the empty tray (ambient).
- **Accessibility:** standard focus order; the message is a live region.
- **Honesty:** no silent fallback to a different lesson.

### A10 · Stories shelf — "the library garden" (`stories`)

- **Purpose:** pick a story to read.
- **Composition:** Mode A. Stage: a garden shelf with book spines, a reading bench and warm light.
  Deck: story cards.
- **Content:** story cards (cover art from the existing `StoryArtFigure` language, title in both
  languages, length, bookmark flag); a "Read again" shelf for finished stories.
- **States:** *no stories* → an empty shelf with a sprout illustration and one honest line; *loading*;
  *error*.
- **Characters:** Bibi reads on the bench (ambient, decorative).
- **Accessibility:** cards are buttons; the art is `contentDescription = null` with the title on the
  card.
- **Honesty:** "Read again" only lists stories with a real completion.

### A11 · Story reader — "the reading nook" (`story/{id}`)

- **Purpose:** read a story page by page with narration.
- **Composition:** Mode B on L+: stage = the nook with the page art; deck = the page text, page
  controls and questions. Mode A below.
- **Content:** page art (existing `StoryArtFigure` art language, later upgraded), the page text in
  the interface language, page counter, previous/next, bookmark, and the story questions when the
  page has them.
- **States:** *narration missing* → caption stays, banner as in the classroom; *last page* → summary
  with the real question score; *bookmark saved* → a small toast-style confirmation.
- **Characters:** Momo (narrator guide) or the storyteller set piece; the story's own characters
  (Kiki in "Momo and the carrot") appear as small set pieces in the stage.
- **Accessibility:** text is the primary node; page controls are buttons; page changes announce
  "page 2 of 4".
- **Honesty:** no page is skipped; no auto-advance.

### A12 · Games hub — "the playground" (`games`)

- **Purpose:** choose a game.
- **Composition:** Mode A. Stage: the playground with a painted cart, slides and the five friends
  playing. Deck: game cards.
- **Content:** available games (currently Count & Tap; more are planned) with a one-line rule, a
  "how to play" sheet before the first run, and a best-score line from real records.
- **States:** *no games for class* → honest empty state; *loading*.
- **Characters:** all five friends at play (ambient).
- **Accessibility:** cards are buttons; rules text is in the deck.
- **Honesty:** best score is a real record; no fake leaderboard, no ads.

### A13 · Count & Tap (`game/count-tap`)

- **Purpose:** a deterministic counting game (existing engine preserved).
- **Composition:** Mode A. Stage: the counting tray with real clay objects appearing (apples,
  pens, birds). Deck: the target prompt, the count so far, the action bar.
- **Content:** the prompt ("Tap 6 things"), the objects on the stage, a running count of taps, and
  the result sheet with a real score and a "play again" action.
- **States:** *correct* → celebration + the real score; *wrong* → gentle reset of the tray (no
  shaming); *error* → retry.
- **Characters:** Kiki counts along (idle → celebrate).
- **Accessibility:** the stage is one node; the deck has a live count; objects are never the only way
  to answer (the deck also offers a number pad option).
- **Honesty:** the score comes from `Games`; no streak pressure.

### A14 · Reading studio — "the sound garden" (`reading`)

- **Purpose:** word-matching practice (existing deterministic rounds preserved).
- **Composition:** Mode B on L+: stage = the garden with a word tree; deck = the round board with
  the target word and 4 options.
- **Content:** target word (large), 4 option cards with the illustrated glyph, attempt tracking, a
  gentle hint, and the round summary with the real accuracy.
- **States:** *wrong* → the option dims and a hint appears (no red flash); *complete* → summary;
  *loading*.
- **Characters:** Zimal observes and encourages ("look closely" gesture).
- **Accessibility:** options are buttons with the word and its glyph; the stage is decorative.
- **Honesty:** accuracy is computed from real attempts.

### A15 · Writing studio — "the tracing desk" (`writing`)

- **Purpose:** trace A / O / میم / الف (existing geometric scorer preserved).
- **Composition:** Mode B on L+. Stage: a real 3D slate board with dotted guides and a 2D canvas
  overlay for the child's strokes; deck = the glyph picker, the best-score badge and the hint.
- **Content:** glyph picker (A, O, میم, الف), the tracing board with guides, live stroke rendering,
  a "check my writing" action, a best-score badge (real), a clear-board action and a photo-to-gallery
  action.
- **States:** *not enough coverage* → encouraging hint with the shape highlighted; *outside the path* →
  "try again" without a grade; *permission/storage error* → honest message; *cleared* → empty board.
- **Characters:** the guide's hand traces the glyph once (demonstration), then the child traces.
- **Accessibility:** the canvas is one node with a description of the current glyph and score; the
  deck offers all controls; the tracing board mirrors in Urdu.
- **Honesty:** scoring is geometric (coverage/outside), stated plainly in the deck; no "your
  handwriting is bad".

### A16 · Speaking studio — "the talking circle" (`speak`)

- **Purpose:** spoken practice with guardian consent and a real recorder (existing policy kept).
- **Composition:** Mode B on L+: stage = the circle of cushions; deck = consent, word, record
  controls and the honest "no automatic speech checking" note.
- **Content:** guardian consent gate (first), the word/prompt, record/stop/play/delete, a level
  meter drawn from the real `MediaRecorder` amplitude, and the honest banner.
- **States:** *consent not given* → the non-speaking route is offered, not a dead end; *permission
  denied* → explanation + settings hint; *recording* → live meter + stop; *no recording* → empty
  state with a record action; *saved* → entry added to the list.
- **Characters:** the friends sit in the circle and listen (ambient); Bibi leads a breathing moment
  before recording.
- **Accessibility:** record button is 64 dp with a clear label; the meter has a text equivalent.
- **Honesty:** no ASR claim; no speech score; recordings stay on device and are deletable.

### A17 · Drawing studio — "the art terrace" (`draw`)

- **Purpose:** free drawing with palette, undo and save (existing canvas preserved).
- **Composition:** Mode A with the canvas full-bleed over a dimmed terrace backdrop (no camera
  motion while drawing).
- **Content:** the canvas (full bleed), the palette rail, brush sizes, undo, clear (with confirm),
  save-to-gallery, and the "open gallery" action.
- **States:** *empty canvas* → subtle prompt; *storage full* → honest error with a delete suggestion;
  *confirm clear* → confirmation sheet; *saved* → confirmation + gallery link.
- **Characters:** Zimal and Momo watch from the terrace edge (ambient, static while drawing).
- **Accessibility:** palette buttons are labelled by colour name and number; undo/clear are labelled
  actions; the canvas is one node.
- **Honesty:** no filter pretending to be "art AI"; no share target.

### A18 · Gallery — "the art wall" (`gallery`)

- **Purpose:** view saved drawings.
- **Composition:** Mode A. Stage: a wall of framed drawings; deck: a filmstrip.
- **Content:** thumbnails with date, delete (confirm), open (full view with the child's name and
  date), and a link to the drawing studio.
- **States:** *empty* → an empty wall with an easel and a sprout; *loading*; *delete confirm*;
  *decode error* → honest message, no crash.
- **Characters:** none (the child's work is the hero).
- **Accessibility:** thumbnails are buttons with "drawing from 2 January"; delete requires a
  confirmation step.
- **Honesty:** nothing is auto-deleted; the storage location is stated.

### A19 · Rewards — "the trophy terrace" (`rewards`)

- **Purpose:** badges and certificates earned from real records.
- **Composition:** Mode A. Stage: a shelf of trophies and badges under warm light; deck: the badge
  grid and the criteria.
- **Content:** earned badges (real `Rewards` records) with their criteria, locked badges with the
  exact requirement, and the certificates entry.
- **States:** *none earned* → "Earn your first badge" + the three easiest criteria; *loading*.
- **Characters:** Kiki poses next to a newly earned badge (celebration, brief).
- **Accessibility:** badge tiles are labelled with name, requirement and state.
- **Honesty:** no confetti on a locked badge, no progress bars that are not real.

### A20 · Certificates — "the certificate pavilion" (`certificates`)

- **Purpose:** view and save earned certificates (real PDF output preserved).
- **Composition:** Mode A. Stage: a framed certificate on an easel; deck: the list of earned
  certificates with their dates.
- **Content:** earned certificates (title, date, save-to-device action), locked ones with the real
  requirement, and a note that saving writes a PDF to the chosen folder.
- **States:** *none* → explain the requirement; *save error* → honest message; *permission denied*
  → explain.
- **Accessibility:** standard list semantics; the save action is labelled.
- **Honesty:** a certificate is only listed when its real requirement is met.

### A21 · Revision garden — "the memory garden" (`revision`, new)

- **Purpose:** the spaced-revision content in a place of its own (the engine already exists:
  `RevisionScheduler`).
- **Composition:** Mode A. Stage: a garden with stone steps, each step a due item; deck: the due
  list.
- **Content:** due items (subject, due date, one-tap "review"), the day's count, and an honest note
  when nothing is due ("Nothing to review today — come back tomorrow").
- **States:** *nothing due* → the garden at rest; *loading*.
- **Characters:** Bibi waters the flowers (ambient).
- **Accessibility:** a real list; each row is a button.
- **Honesty:** due dates come from the scheduler; overdue items say so plainly without shaming.

---

## B · The guardian's area (behind the PIN gate)

### B1 · Parent gate — "the school office gate" (`parent`)

- **Purpose:** unlock the guardian area.
- **Composition:** Mode C with a small 3D window of the office doorway.
- **Content:** a 4-digit PIN pad, "unlock", and the recovery-code entry behind a "Forgot the PIN?"
  disclosure.
- **States:** *wrong PIN* → shake + remaining attempts; *lockout* → honest countdown with the real
  policy; *recovery* → one-time code entry.
- **Accessibility:** keypad buttons 56 dp; the remaining-attempts message is announced.
- **Honesty:** no hint about the PIN; the recovery code is single-use.

### B2 · Parent dashboard — "the school office" (`parent-dashboard`)

- **Purpose:** the at-a-glance report.
- **Composition:** Mode C, 2 columns on L+ (recent activity | weekly summary), with the 22 %
  courtyard window in the header.
- **Content:** weekly summary (real `LearningStats`), "needs practice" and "going strong" lists (real
  mastery signals), screen-time card (real durations), content-health card, and links to the tools.
- **States:** *no records* → zero-records explainer with what will appear here; *insufficient data* →
  "—" values and a note that trends need more days (exactly as the current design frames promise);
  *loading*; *error* → retry that keeps the data already shown.
- **Characters:** none (the office is adult space).
- **Accessibility:** tables have headers; values are text, never images; a summary is announced on
  load.
- **Honesty:** no invented accuracy, no percentile claims, no "on track" without a defined basis.

### B3 · Children roster (`parent-children`)

- **Purpose:** manage children and switch the active one.
- **Content:** list of children with class, lesson language and real progress; add, edit, and
  **delete with an explicit type-to-confirm screen**.
- **States:** *empty*; *delete confirm*; *save error*.
- **Accessibility:** destructive action is not the default focus; confirmation is a full screen.
- **Honesty:** deletion states exactly what is deleted (attempts, progress, drawings).

### B4 · Reports (`parent-reports`)

- **Purpose:** the learning report (PDF) and per-subject detail.
- **Content:** the report preview (existing `ReportBuilder`), a "save as PDF" action, subject
  breakdowns with real mastery labels, and the empty-state note.
- **States:** *no data* → honest empty report; *save error*; *storage unavailable*.
- **Accessibility:** the preview has a text alternative listing the same values.
- **Honesty:** the PDF and the screen show identical numbers.

### B5 · Worksheets (`parent-worksheets`)

- **Purpose:** printable practice sheets (existing `PdfWriters`).
- **Content:** a worksheet list by subject/class, a preview and a save action.
- **States:** *none for class* → honest empty; *save error*.
- **Accessibility:** preview has a text description of the sheet's tasks.
- **Honesty:** worksheets follow the class curriculum; no ads, no third-party printables.

### B6 · Settings — "the control room" (`parent-settings`)

- **Purpose:** app-level settings: interface language (EN/UR/system), narration on/off, **voice
  coverage summary (real registry counts)**, child switch, screen-time limits, 3D quality tier, and
  the link to the avatar workshop.
- **Content:** grouped settings with the existing `DsChip` patterns; the narration section shows the
  real coverage line and the offline note; the 3D section shows the auto/quality/fallback choice.
- **States:** *3D unsupported* → the option is disabled with the reason ("this device has no
  hardware 3D"); *narration off* → the chip state is clear.
- **Accessibility:** switches expose state; the coverage line is text.
- **Honesty:** the coverage summary comes from the registry (516 lines, all synthetic) — it never
  claims human recordings.

### B7 · Privacy (`parent-privacy`)

- **Purpose:** explain exactly what is stored and where.
- **Content:** a plain-language list: what is stored on device (profiles, attempts, drawings,
  recordings), what is not collected (nothing), the no-network statement, and the delete-my-data
  action.
- **States:** *delete confirm* → typed confirmation; *error*.
- **Accessibility:** standard text flow; the destructive action is last in reading order.
- **Honesty:** matches the manifest (no INTERNET permission).

### B8 · Backup — "the safebox" (`parent-backup`)

- **Purpose:** export and restore a local backup file (existing `Backup` codec).
- **Content:** export (SAF), restore (SAF) with a "restore as a new child" explanation, a backup
  history list with real dates, and a version-compatibility note.
- **States:** *no backups*; *export in progress* (never blocks the UI); *invalid file* → writes
  nothing and says why; *version mismatch* → reported.
- **Accessibility:** progress is text + bar; errors are announced.
- **Honesty:** "restore as new" never overwrites existing children; the confirmation says so.

### B9 · Content health — "the maintenance dock" (`parent-content-health`)

- **Purpose:** pack integrity and repair.
- **Content:** pack list with validation status (from `PackValidator`), the content check result,
  a retry, and the honest explanation of what a failed pack means for lessons.
- **States:** *all healthy* → "All 15 packs are valid"; *failed pack* → the affected subject's
  lessons are unavailable, stated plainly; *checking*.
- **Accessibility:** status per pack is text + symbol.
- **Honesty:** a broken pack disables only its own content; the rest of the app keeps working.

### B10 · Avatar workshop — "the 3D lab" (`momo-3d`, evolves to `avatar-lab`)

- **Purpose:** the existing Momo 3D pilot becomes the **avatar workshop**: preview the five friends
  and the letter buddies, their animations, the quality tier and the fallback state.
- **Composition:** Mode B — full-bleed 3D stage + a control deck (character picker, animation
  picker, quality tier, FPS/frame-time readout, "try on this device" fallback test).
- **Content:** character row (2D art now, 3D model when it exists), pose list (idle/wave/talk/
  listen/celebrate/think/point), a **measured** frame-time readout, and the GLES2 capability state.
- **States:** *no GLES2* → honest "this device can't render 3D" + the 2D fallback preview; *low
  memory / thermal pressure* → automatic downgrade with a visible notice; *asset missing* → the 2D
  art stands in (never a blank space).
- **Characters:** the selected character animates on the stage.
- **Accessibility:** the 3D view is described; every animation has a named button; the fallback is
  previewable.
- **Honesty:** no "3D avatar" claim for a 2D drawing; frame times are measured, never estimated; no
  lip-sync claim.

---

## C · Screen inventory summary

| # | Screen | Route | Mode | Family |
| --- | --- | --- | --- | --- |
| A1 | Welcome | `welcome` | A | Child |
| A2 | Guardian setup | `guardian-setup` | C | Guardian |
| A3 | Child picker | `picker` | A | Child |
| A4 | Child create | `create` | A | Child |
| A5 | Child Home (hub) | `home` | A | Child |
| A6 | Planner | `plan` | C | Child |
| A7 | Subject wings | `lessons` | A | Child |
| A8 | Wing interior | `subject/{id}` | A | Child |
| A9 | Classroom | `classroom/{s}/{l}` | B | Child |
| A9b | Lesson missing | — | A | Child |
| A10 | Stories shelf | `stories` | A | Child |
| A11 | Story reader | `story/{id}` | B | Child |
| A12 | Games hub | `games` | A | Child |
| A13 | Count & Tap | `game/count-tap` | A | Child |
| A14 | Reading studio | `reading` | B | Child |
| A15 | Writing studio | `writing` | B | Child |
| A16 | Speaking studio | `speak` | B | Child |
| A17 | Drawing studio | `draw` | A | Child |
| A18 | Gallery | `gallery` | A | Child |
| A19 | Rewards | `rewards` | A | Child |
| A20 | Certificates | `certificates` | A | Child |
| A21 | Revision garden | `revision` | A | Child |
| B1 | Parent gate | `parent` | C | Guardian |
| B2 | Parent dashboard | `parent-dashboard` | C | Guardian |
| B3 | Children roster | `parent-children` | C | Guardian |
| B4 | Reports | `parent-reports` | C | Guardian |
| B5 | Worksheets | `parent-worksheets` | C | Guardian |
| B6 | Settings | `parent-settings` | C | Guardian |
| B7 | Privacy | `parent-privacy` | C | Guardian |
| B8 | Backup | `parent-backup` | C | Guardian |
| B9 | Content health | `parent-content-health` | C | Guardian |
| B10 | Avatar workshop | `avatar-lab` | B | Guardian |

**Routes added by the redesign:** `plan`, `revision`, `certificates`, `parent-children`,
`parent-reports`, `parent-worksheets`, `parent-privacy`, `parent-backup`, `parent-content-health`
(the last six are surfaces the parent settings already links to in text but that have no screen yet).
**No existing route is removed or renamed.**
