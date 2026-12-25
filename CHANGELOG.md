# Changelog

Notable changes to Workout, newest first. Format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versions are the
`versionName` from [`version.properties`](version.properties), with the
`versionCode` in brackets because that is what Android actually compares.

Each entry says what shipped and why it mattered. The reasoning behind a decision — the
alternatives rejected, the measurements, the argument — lives in
[DECISIONS.md](DECISIONS.md) and [DECISIONS-EVIDENCE.md](DECISIONS-EVIDENCE.md), and is not
repeated here.

**1.0–1.18 live in [CHANGELOG-1.x.md](CHANGELOG-1.x.md)**, kept whole rather than deleted because the
id a 1.x commit names is still looked up by it. This file carries the current release.

## [2.43] — 2026-12-25 (versionCode 65)

### Fixed

- **Every weight reads in the chosen unit** (B500). Settings promises the unit wherever a weight is shown or
  typed, but switching to pounds was honoured by workout loads while body measurements, weight goals, body
  metrics and the Statistics volume overview still printed kilograms. The chosen unit now reaches the
  measurement list and detail, the goal and its target rate, every mass metric and the overview total; each
  displayed weight carries its unit label, and a weight goal typed in pounds rounds to whole grams instead of
  truncating. Body fat and muscle percentages stay percentages.

- **The weekly program editor scrolls from its header** (B501). In Every week, the program editor was taller
  than the screen but only the workout-slot list scrolled, so a swipe begun on the header moved nothing and the
  Due weekday row could not be reached. The whole editor is now one vertical scroll, and its weekday row is
  reachable from a swipe anywhere, as it already was in One block.

- **Delete everything starts the app's screens over** (B502). The clear removed the records, but each tab's
  navigation stack still held screens naming them; returning to Workouts could redisplay a deleted program's
  Muscle balance screen. A successful clear now replaces the shell's navigation controller and rebuilds its
  host, so every tab drops its saved stack and screen state, the rebuilt screens load normally, and the app
  lands on Workouts' home with the deletion notice shown by the shell itself. The shell observes the clear's
  success itself, so a clear that finishes after the lifter has left Settings still resets every tab rather
  than waiting for that screen to return. A deleted program or session can no longer render.

- **The Statistics overview calls its total Sessions** (N410). The Workouts tile counted every finished
  session while History split the same rows into Workouts and Activities, so the word was two totals. The
  tile now says Sessions and still counts both; History's split is unchanged.

- **An active program appears once on Programs** (N411). The pinned card above the tab bar repeated the same
  active program as a row, with the same title and In use badge. The card is gone; the row's badge is the one
  status, the New program button keeps its clearance, and several active programs each appear once. This
  reverses N92's pinned-card rule.

- **The joint-site picker says Joint pain by site** (N412). Each group showed an overall Joint pain series and
  a row that opened the twenty-four joint sites, both named Joint pain. The site row and its back label now
  say Joint pain by site, while the overall series keeps Joint pain.

- **Empty forms say why, and saved activity numbers say so** (N413). New movement's Add and the custom date
  range's Apply were disabled on empty input but gave no reason; they now show A name is required and Choose
  both dates to apply while they stay held. Saving an activity's duration or distance now confirms with
  Activity numbers saved once the repository write succeeds; each successful save gets its own confirmation,
  a later screen visit does not repeat it, and a failed write keeps the existing error path.

- **An inherited primary muscle says Inherited** (N414). The exercise editor's unstated option read
  None · Adductors beside a literal Adductors option, while the read view resolved Adductors. It now reads
  Inherited · Adductors (the shared wording also covers movement pattern); choosing Adductors explicitly
  changes the field, and clearing it returns to the inherited label. The read view still resolves the value.

## [2.42] — 2026-12-15 (versionCode 64)

### Added

- **The session names the set after this one, with its role and numbers** (N407). A plan whose fourth place
  was a drop said *Set 3 of 4* while the lifter was on the anchor, and nothing named the drop that had to
  follow it: the run's line appeared only once the drop itself was next, and the plan sheet that lists it was
  behind the exercise's overflow. The header now adds one line under the place — *Next · Drop · 5 × 80 kg* —
  giving the plan's next set, its role and the numbers the plan gives it. A rung's load comes off the plan's
  target for its anchor until the bar is lifted, and its reps are the set above's, because the plan names none
  for a rung; a cluster or partial-reps set reads the same, and a held movement's rung states the set above's
  duration instead. The place line, the source line and the run's ladder are unchanged.

### Fixed

- **Home stops offering a day that has been trained** (N408). After today's workout was finished, home kept
  *Today · Monday* with *Start* on screen until midnight, so the app kept asking for work that was already
  done. Home now reads the day's occurrences the way the calendar scores them — a finished session settles
  its occurrence by template, date and substitution — and leaves the settled ones out of the Today list; a
  block's own card advances when its session is matched, a block session trained today closes the day too (a
  skip does not count as training), and a built deload day is not a weekly occurrence and stays. A day whose
  plan is all done — including one whose only plan was a block session trained today — says *Today’s training
  is done*, with the next session when a program knows it, instead of *Rest day* or *No workout planned today*.

- **The plan's rep target is the lifter's to edit** (N409). Auto progression moves the rep count the next
  session prescribes — where the climb stands inside the plan's range — and the set dialog showed only *Reps
  from* and *Reps to*, passing the target through untouched. A lifter who wanted the next session at another
  count had to move the range instead, which also moves the ceiling the rep step stops at and the floor a load
  step restarts on. The dialog now has a *Reps target* field: the number the next session prescribes,
  prefilled with the climb and refused outside the range rather than silently clamped, so the auto note's
  *Edit* can change it. A target the lifter has not set is only the range's fallback — changing the range
  moves it, and a target equal to the fallback stores nothing — while a stored or typed target stays put, and
  the template write boundary refuses one outside the range too.

## [2.41] — 2026-12-13 (versionCode 63)

### Added

- **A movement states its own secondary muscles** (N403). The detail screen drew the effective list, and
  nothing could edit it: a seeded movement whose secondaries a lifter disagreed with quietly skewed their
  muscle volume (half a set per secondary), their recovery gate and their plan volume, and the only route to
  fix it was hand-editing a backup file. The exercise form now has a chip field for the row's own list, led by
  a *Not stated* chip that names what it would read — *reads Glutes, Core from Upper/Lower* — while the read
  view keeps showing the effective list. Empty means inherit, so an inherited list keeps one home, and the
  edit is retroactive: the numbers the app already reports are read from the current taxonomy.

- **The shoulder rotators are a group of their own** (N404). Rotator work was filed as *Shoulders*, so a face
  pull's rear-delt volume and an external rotation's cuff volume were one row, and "how much rotator work am I
  doing?" had no answer that was not a movement name. *Rotator cuff* is now a muscle group after *Shoulders*,
  in every picker, search match and statistic that reads the taxonomy — including the soreness list, so the
  readiness note can hold a rotator session on it. A new library files the rotator movements under a *Rotator
  Cuff* family, and the face pull names the group as a secondary. **Nothing migrates**: an existing library
  keeps its filing, so *Rotator Cuff* arrives as an empty family and a rotator movement still reads
  *Shoulders* until its own primary muscle is set on it (or the movement is re-filed) — the face pull's
  missing secondary is the one thing the new field supplies.

- **A planned set says it can be edited** (N406). A plan row's only control was the delete bin, so the plan
  editor — the one place a plan changes — looked read-only, and its tap was unnamed for a screen reader. Each
  row now carries an edit control beside the delete, named like it: *Edit planned set 2*, or *Edit Warm-up*
  where the row takes no number, and the row's own tap carries the same words.

### Fixed

- **The auto note's Edit lands on the set it moved** (N405). *Edit plan* opened the template at the changed
  lift and stopped at the exercise block, so the rep range the note named — *Reps from* / *Reps to* — was a
  second tap away behind a row whose only visible control was the delete bin, and the screen read as
  uneditable. The note now carries the set its batch moved and the editor opens that set's dialog on entry,
  once; a note that moved no set, or whose row is gone, still lands on the block.

## [2.40] — 2026-12-13 (versionCode 62)

### Added

- **The session says where it stands in the plan** (N400, N401, N402). The line above the next set's fields now
  reads *Set 3 of 4* rather than a remainder, and a rung states its whole ladder before the first one is
  written — *Drop · 2 rungs left · 70 kg, 60 kg · from your 80 kg* — so starting a run is a decision about all
  of it. A *Plan* entry in the exercise's own menu opens a read-only sheet of the places still to come, with the
  numbers the fields will hold and the one target RPE; nothing on it writes.

- **A missed workout is offered the next day** (N399). A weekly program's day that passed left home empty: the
  work was only reachable by starting something else and answering the missed-day question. Home now keeps the
  week's oldest miss under Today — the day it was scheduled, *Start* for the workout itself, and *Skip* to let
  it go — with the rest of the week counted beneath it, and nothing offered once the miss is settled, skipped,
  or its week is over.

### Fixed

- **A set done heavier than the plan earns the weight, not a rep on the old one** (N397). The step read the
  rep ceiling and never the load, so a 10 kg × 10 plan answered with 12 kg × 10 offered *Raise to 11 reps* at
  10 kg — a prescription below the work that had just earned it. Where the session has already beaten the
  plan's load the weight is now offered beside the rep, and *Done* pre-picks it: it lands above what was
  lifted, and the rep stays on the row for anyone who would rather keep climbing it. The plan editor's
  sentence says so too.
- **A mistyped load can no longer raise the plan without limit** (N398). A set more than eight of the plan's
  own steps above it is read as a mistake in the log rather than a progression: it earns no step and the row
  says to check what was logged, instead of writing a target nobody lifted — silently, where auto progression
  is switched on.

## [2.39.1] — 2026-12-06 (versionCode 61)

### Fixed

- **The app no longer crashes the moment it opens.** 2.39 was built by AGP 9.5.1, whose bundled R8
  miscompiles the Compose suspend lambdas it merges: the merged class it emits stores a field that
  belongs to a class R8 then deletes, before its `super()` call, and ART rejects the whole class —
  `VerifyError` in `MainActivity.onStart`, on every launch, on API 36 and API 37 alike. The app's
  own code never changed; the compiler did. AGP goes back to 9.4.1, which is what 2.38 shipped, and
  dependabot is told to leave it alone: a release that only breaks after shrinking passes every unit
  test, lint and detekt run, so only a release build started on a device can clear the next bump.

## [2.39] — 2026-12-06 (versionCode 60)

### Added

- **The lift picker is a searchable, trained-first index** (N394). Choosing the lift a per-lift series is
  about opened a menu over every loggable movement, so a real library was a hundred rows against a chart and
  this morning's lift sat wherever its name fell. The picker now opens a full-height list: the lift on screen
  first, then the movements with history newest trained first, then the rest alphabetically behind *All
  movements*. A search covers names and families and reaches every lift the picker offers; a category still
  reads as a family only where the metric reads one (N97, B98); and a failed history read leaves the list
  alphabetical rather than empty.

### Changed

- **The auto-progression note offers Edit instead of Undo** (N396). The one way to correct a step the app
  wrote was to take the whole batch back and retype the plan, and the undo refused once a later edit had moved
  the plan. Edit opens the session's plan at the lift the note names, with the workout kept behind it and one
  back returning to it; the plan editor owns the target from there. The note's write log and its undo
  transaction are gone with the button, and the note itself is consumed when the editor opens.

- **The auto-progression note states every set of the plan** (N395). It used to list only the sets the batch
  moved, and a *Done* that wrote nothing said one sentence, so the sets that stayed put were invisible. Each
  prescribed set now has a row: its before → after when it moved, *no change* with the reason the *Done*
  question gave, or *not written* when the batch stopped before reaching it — a failed write or a recovery
  hold. The lift's stall run stays one line above the rows.

- **Muscle feel is chosen, not assumed, and the row is five choices** (N8, N381; amending 2.37). The rating
  dialog no longer opens muscle feel on *high*: *None* is selected until a level is tapped, so *Save* without
  an answer writes no feel, and *None* is how a recorded feel is taken away. The −/+ value is gone from that
  row for *None* and the four levels. Joint pain and soreness keep their steppers: a picked site always
  states a level, and taking it off the list is its none.

- **The plan editor has one way to add a set, and the tap writes the last set's copy** (no roadmap id;
  restores N46's rule, withdrawing P3.18's quick entry). The count/reps/load row is gone, and *Add set* no
  longer opens a dialog when there is a set to copy: it appends that copy from the last planned set and
  leaves the row in the list to be edited by tapping it, the way every planned set is. The dialog remains for
  an exercise's **first** set and for editing a row. Nothing about the written rows changes — the old field
  wrote ordinary targets — so a plan authored with it reads exactly as before.

### Fixed

- **An Add set copy on a held movement no longer carries a rep-stated role** (N79, N220; N46). The plan
  editor stops offering a rep-stated role on a movement that records seconds, but a plan authored before it
  knew the shape, or one from a document, can still carry one. The tap copied it, adding another set the
  write boundary would refuse at *Log*; the copy now takes the same working-set fallback the session uses.

- **Editing a planned hold no longer clears it** (N242). The row-to-dialog conversion left the hold out of the
  values it opened with, so a held set's field came up empty and the save that followed wrote the hold away —
  a prescription lost by opening it. The field opens on the number the plan stored.

- **A partial-reps set is no longer offered for a held movement's plan** (N79, N220). The plan editor now
  reads the movement's own shape, so the rung is not one tap away on a plank where the session could never
  log it. A plan that already names one — authored before this, or imported — opens the set as a working
  held set instead of arming a role the write boundary refuses at *Log*.

## [2.38] — 2026-12-03 (versionCode 59)

### Added

- **A partial-reps set is the working set's load, counted as work and never judged** (no roadmap id). It is
  a rung under the set above it: the session derives its weight from that working set, so it follows when
  the working set's plan moves, and its reps are what was logged after it. Volume and reps count it, but it
  never earns a progression step, is never rated and can never set a record. The session offers it only for
  a counted set, because a hold records seconds and no reps. The backup schema moves to
  12 and the program document to 9, so a build without the role refuses the file by version instead of
  reporting it as corrupt; the import helper reads it and, like Drop and Cluster, refuses to re-export a
  rung.

## [2.37] — 2026-12-02 (versionCode 58)

### Changed

- **The three ratings are stepped again, in four levels** (no roadmap id). Muscle feel, joint pain and
  soreness keep the low/medium/high/very-high vocabulary N381 introduced, but the input is the old −/+
  control: one level between the buttons, the ends disabled. Muscle feel opens on *high* — the level the
  old 7 became — so Save without touching it records an answer as before; a freshly picked joint or sore
  muscle starts on *low*. *Clear* takes a recorded feel away and *Add muscle feel* opens it again, so a
  rating can carry joints alone with no feel claimed.
- **The running workout's auto-progression note belongs to its exercise** (N389). A write to the third
  lift used to be a banner above the first; it now sits inside the exercise it changed, with the rating
  row's label-and-content shape. The moment carries the session exercise id, so two rows for the same
  movement cannot claim each other's note. An exercise removed from the workout takes its note with it,
  so the next batch is not left queued behind a row that is gone.
- **The running workout's small print is readable mid-set** (N390). The taxonomy (*"Quads · Barbell"*),
  the sets-left notice, the technique cue and the rest prescription move from `bodySmall` to
  `bodyMedium`; the name and the logged sets keep their sizes.
- **Finish asks once, with Save** (N391). The workout comment no longer draws *Skip* beside *Save*:
  saving an empty field finishes without a comment, and outside/back still dismisses the prompt. The
  readiness edit keeps its *Cancel*.
- **The auto-progression note names the lift's stall run** (N392). A Done that wrote nothing can now
  show *Stall 1 of 3*, *Stall 2 of 3* or *Stalled*, counted by the same rule the finish's stall card
  uses and including the exercise just finished. A written step resets the run; a stall-only note has
  no Undo because it wrote nothing. A run that cannot be read is said once the exercise is closed,
  rather than read as a lift that is still moving.
- **The auto-progression undo asks first** (N393). Tapping *Undo* opens a confirmation naming the
  exercise and the batch; *Keep changes* closes it, *Undo these changes* is the only path to the
  repository, and cancelling leaves the way back. *Dismiss* still only hides the note, and a batch
  longer than the dialog scrolls instead of losing its last line.

## [2.36] — 2026-11-29 (versionCode 57)

### Changed

- **The three ratings are four levels, not a 1–10 number** (N381). Sore muscles, joint pain and muscle feel
  are **low / medium / high / very high** — one vocabulary for all three, chosen with a single tap where a
  stepper had to be stepped, and read back as words ("quads high", "left knee low") everywhere the app used
  to print "8/10". **No level is "none"**: a muscle that is not sore stays off the list and an unrated feel
  saves nothing, so absence keeps its old meaning of *not recorded*. Entries already on the device are
  carried across by the store's migration and a backup written before this build by the file reader — 1–2
  low, 3–4 medium, 5–7 high, 8–10 very high — and the file's schema version moves to 11, so an older build
  refuses a current file rather than reading its ratings as none. The recovery gate states the same rules in
  words: pain holds the step from *medium* and asks the deload question at *very high*, a sore primary
  muscle holds the extra set from *medium* and a sore secondary from *high*. The block export's
  `sore_score`/`joint_score` columns become `sore_level`/`joint_level` and carry the level's name, and each
  statistics series plots the level's rank on a four-point axis.
- **Statistics' custom range opens with its end on today** (N379). Choosing Custom starts with *To* on the
  statistics clock's today and *From* empty unless the range already had a start, so the usual "since August"
  window is one pick rather than two; a start after today holds Apply and says which end to move. The block
  export's custom range is not Statistics and keeps both ends blank.
- **A pinned series is no longer also in Latest** (N380). The Latest row draws the recent series the
  lifter did not pin, so one series has one home and the same chip cannot answer to two rows. The stored
  recents are filtered rather than rewritten: unpinning a series that is still recent brings it straight
  back, and a series pinned without being read never enters the row. The row's own rule still hides it
  while fewer than two series are left to draw.
- **A planned exercise can be replaced from the template editor** (N378). Its ⋮ gains *Replace exercise*,
  which opens the **same sheet a stalled lift already uses** — the movement's own family as one-tap
  suggestions, Browse for the whole library, the same trim, the same seed-by-place or *Empty*, and the same
  undo — with the plan editor as its parent, so the undo lands there. Replacing with the movement already on
  the row is not offered, a movement with no family offers Browse alone, and because the template editor has
  no program in scope the sharing line names every program that schedules the plan.
- **A level reading says its level, not its rank** (N388). N381 replaced the three ratings' numbers with
  four words, and then the figure printed the rank back as a number: the axis said 0, 1.5 and 3, a recorded
  reading said "2", and the unit label "level" did not restore the meaning. An exact rank now reads as its
  level — the axis ends say *Low* and *Very high*, a reading says *High* — while a mean over a session's
  exercises stays a number (`1.8` sits between two words and rounding it would state one nobody chose) and
  a rate stays numeric. The goal field seeds and accepts the same words, so a target shown as *High* can be
  saved unchanged. The axis no longer pads a fixed scale past its own ceiling, which is what had made the
  top of a level chart 3.1 — not a level, so not nameable.

### Fixed

- **A load's line fills the figure, and one prescription draws one line** (B498). "Heaviest set" (and the
  estimated 1RM and assistance series beside it) drew the axis from zero, so a lifter's 100 → 107.5 kg was a
  flat line across a tenth of the chart with the average, the mean, the fitted trend and a line per plan
  stacked over it. A **bar** still starts at zero — its length is the quantity — but a **line** now follows
  its readings, the axis labels stating the values. Plans that ask for the same weight are one line,
  named together under the figure, instead of a line each; plans at different weights stay separate lines.
- **The per-lift joint pain series is back** (B499). N381 renamed the trend projection's index to
  `jointPainRank` and left the query's alias as `jointPain`. Room refuses a missing column only for a
  non-null field or a primary key, and binds a nullable projection field it cannot find as `null` — so the
  query compiled, the migration passed and every exercise's point carried no worst joint. The lift's *Joint
  pain* series was blank, while the workout-level series and the per-site series were unaffected. The alias
  is the property's name again, and the query says the two have to move together.
- **The review's cleanups: one replace undo, and the words the levels changed** (N383–N387). The replace
  sheet's result had two implementations, one per editor, already holding different types; one holder and
  one snackbar notice now serve both, and the saved-state keys are named once where the nav host and the
  editors all read them. The `onUndoRemoveSet` KDoc that had been left over `onUndoReplace` is back on the
  function it describes. The trend point's joint average carried two KDoc blocks, so the older argument was
  an orphan; they are one block now, and it says the value is a mean over the exercises rather than "the
  worst joint". The entity, database, trend and string comments that still said "score" after the levels
  landed say "level", and the recovery gate's account of its own boundaries now states what actually moved
  (the sore primary line was pulled down a level on purpose, because a 5 and a 6 both mapped into *high*).
  The DAO's two level-rank `CASE` tables are pinned to `Level.entries` by an instrumented test, so a level
  added later fails rather than reading as no rating.

## [2.35] — 2026-11-28 (versionCode 56)

### Added

- **A 1RM test reads as its own card** (N330). The finished workout names the warm-up count, the best single
  and every failed attempt above it, in the order tried, instead of one sentence naming only the heaviest
  attempt. A successful test with no failed attempt is read too when at least two singles were made and every
  working set is a single. It is the same sets under N329's roles, not a second data model.
- **The block export offers a custom window** (N332). Change now has **Custom range**: two dates, Apply held
  until both are set, and the chosen window goes through the same single CSV and health-data warning. A start
  after the end is refused rather than exported backwards; an ordered window with no sessions is still
  writable.
- **The auto progression banner says what each set moved** (N373). A batch no longer collapses to a count and a
  lone step no longer states only the next target: the banner names the set, the direction and the move —
  *"Set 2 · 100 kg → 102.5 kg"*, *"Set 3 · 8 → 9 reps"*, *"Plank · 0:45 → 1:00"* — with the same Undo and
  Dismiss.
- **Auto progression and the earned set read soreness and joint pain** (N377). A joint rated 4 or more on
  the session's own exercise holds the auto step and the earned-set offer, and 7 or more also asks the
  finish's deload/replace question with the joint and the lifter's score as the reason. A sore primary
  muscle above 4, or a sore secondary at 6 or more, holds only the offer — never a load or rep step — and
  muscle feel stays recorded without gating anything. The day's record is read at the session's start
  (older than three days is stale), the plan card and the finish's snackbar read one verdict, and a held
  session breaks the three-session pattern. Nothing writes a set count and no schema changes; the plan
  editor still owns every plan edit and its undo.

### Changed

- **The prefill names one source, not two** (N376). Under the next set's fields the line states the plan where
  the planned set names a target — including a hold's seconds and load, which reads *"Plan 0:45 · 20 kg"*
  or *"Plan 0:45"* — and the last
  performance where it names none, so one origin explains the numbers on screen. A plan that names reps but no
  load leaves the field's load unlabelled; that cost is accepted.

### Fixed

- **A record banner is withheld when a stronger set already dominates it** (N374). 100 kg × 4 is a new four-rep
  best even when 100 kg × 5 stands, and the app announced it. A best at more reps and at least the same weight
  now keeps the banner quiet; the record is still stored, and a heavier four-rep set still announces.

### Removed

- **The workout block no longer restates the plan's progression sentence** (N375). The plan editor keeps its
  sentence; the session is not where a plan is explained, and the Done question and auto banner are the
  session's own answers. The line, its four strings and its test tag are gone.

## [2.34] — 2026-11-23 (versionCode 55)

### Fixed

- **The single-file build proves its scripts, and two dead declarations are gone** (N372). The portable
  page is built by splicing raw file text between `<script>` tags and is never loaded by CI; it now refuses
  a `</script>` or `<!--` in an inlined file and compiles every inlined script, so a truncation fails the
  build instead of a browser. The formatting plugin is loaded only by `detektFormattingCheck` (the gate no
  longer carries it, so its `formatting: active: false` exclusion went with it), and Turbine — declared,
  documented as used, imported nowhere — is removed along with its coroutines exception.
- **The energy verdict reads the goal's own period** (N98, N137). A goal that began at 90 kg was judged
  against the whole weight history, so an old 65 kg reading pulled the fit down and a weight held inside
  90 ± 1 read "More than 1,500 kcal a day more". The statistics section and the weigh-in prompt now clip
  the series to the period in force, the goal history judges each period on its own, and a fitted value
  that lands on the corridor edge rounds like the stored weight does.
- **Four small defects the review found** (N371). A failed calibration read with no marked exercises left a
  non-null empty notice list, which drew a title-only dialog with no buttons under the error's own dialog —
  the list is null now. A failed block-list read was drawn as "no blocks"; the sheet says the read failed
  and still loads the report. `planned_not_done` counts only planned sets inside the sessions you did, and
  the sheet's label now says so — a day never trained is its own `not_done` row. History search normalized
  the query in the locale it was given but the row's words in the machine default, so a Turkish dotless ı
  could miss a title.
- **The stale and orphaned KDocs the review found are gone** (N370). The goal reader carried a dead block
  linking a constant that never existed, two blocks sat on one property, the timeline's tags still called
  themselves a temporary home after the split landed, the record query described a live-path divergence
  that `recordsAgainst` had already merged, the database's schema story stopped at 25, and the
  automatic-backup folder helper's KDoc sat on the method below it.
- **The documentation states today's numbers and commands** (N369). DECISIONS' N147 and N185 entries gave
  the schema, backup and document versions as current when they were the state those decisions landed in —
  they now say both the then and the now — and the formatting-findings count is re-measured (73 across 58
  files) with the command it names. AGENTS' local fixture proof uses `git status`, which sees an untracked
  fixture, and the helper page no longer says the only file it writes is the backup.
- **A merge keeps one row per plan position** (N358, N361). A backup restore or a program-document add could
  insert a template exercise or a program slot at a position a live row already held; the plan's order was
  ambiguous and the stricter document boundary then refused the device's own export. The import renumbers
  the live positions after the merge — the existing order is kept, and duplicates and gaps are closed by
  position then id — per template and per program plus phase week.
- **The helper refuses a too-old program document**, and its catalog status is true for a current export
  (N368). The page checked only the format ceiling and then stamped the working copy at the current
  version, so a v1–3 document the app refuses was opened and re-badged; it now reads the same floor the
  app enforces. A current app export (schemaVersion 10) was also called "not 5 … the current app cannot
  read" — the page writes 5 on purpose, so it now says the file is newer than the page rather than wrong,
  and editing a program from such a backup carries the same note instead of quietly dropping unknown
  fields.
- **A deload's workouts are named in the order they are written** (N367). Unticking the first day's whole
  pool left a one-workout week called "Deload B", because the name came from the source day's index; the
  preview and the write now number the days that are actually written, so the week starts at A; an
  empty card says "(not written)" and has no day number, rather than wearing the next day's name and
  skipping a number.
- **The rest choices wrap at a large font** (N366). Five fixed `m:ss` chips sat in a non-wrapping row, so
  the last values were clipped instead of moving to a second line. They use `FlowRow`, as the progression
  chips on the same screen already did.
- **A failed attempt is not a warm-up to the write boundary, and not a plan place in the rest timer**
  (N365). N346 fixed the picker's rung refusal; the repository had its own copy of the rule, and it called a
  failed attempt a warm-up when it blocked a drop. The rule is one function now, used by both. The rest
  timer also counted every performed row, so an attempt started a rest between an anchor and its drop; it
  counts plan places, as the prefill does.
- **A failed previous-performance read no longer reads as "never trained"** (N364). The detail stored a
  failure in the same `null` as "no earlier session" and never retried, so a transient storage error
  removed every "vs last time" delta for that movement while the screen stayed open. A failure is retried
  once, surfaced when both tries fail, and never cached; only a definite answer is.
- **History detail's dialogs survive a rotation** (N363). The delete question, the save-as-plan dialog
  and the change-day calendar were plain flags beside a saveable menu, so a rotation dismissed all three
  and dropped a typed plan name. The flags and the name are saveable, and a restoration test types a name
  and restores the screen with the dialog still open.
- **The goal-period editor survives a rotation** (N362). It and its draft were plain `remember`s, so a
  rotation closed the dialog and discarded the typed weight and both picked days; its test never typed a
  value or recorded the callback it claimed to check. Editor and draft now travel as primitives, and the
  test types a target, reads it back from the save callback, and restores the screen with the dialog open.
- **A restored planned set goes back into the plan's order** (N361). Removing a set renumbers the
  survivors, so the hidden row's stored index could name a place a live row now held: export, remove the
  middle set, import, and two live rows shared index 1 (a later session snapshot then dropped one). The
  renumber now runs after both the insert and the restore, for an exercise the file actually changes — a
  set it inserts or un-hides — so a set newly inserted into a taken place is placed too, and an import
  that only writes a still-hidden row back leaves the live order alone. The insert and the hidden-only
  cases are pinned on the device.
- **"Delete everything" leaves automatic backup off when it fails after the rows are gone** (N360). The
  switch was put back on any failure, but the seeder, the crash-log clear and the 1.x delete all run after
  `clearAllTables`; a failure there left an empty database with the scheduled writer re-armed, and its next
  run would prune one of the pre-clear copies. The switch now comes back only when the failure happened
  before the rows went.
- **The block CSV reads a stored zone through the total helper** (N359). A row imported before the
  validator refused odd offsets can still carry one, and the writer called the throwing constructor on
  the button — so Download or Share took the report screen down. The row now falls back to UTC, as the
  history and program mappers do, and the writer is tested with an invalid offset.
- **A program document is refused when its merge cannot write it** (N358). The boundary enforced only the
  two hold rules, so a repeated id was silently dropped by `INSERT OR IGNORE`, a repeated position was
  stored, and reps or holds past the plan's own bounds were written; the shared validator also had only
  lower bounds. It now mirrors the app's **10,000 reps** and **day-long hold** limits, and every problem
  the merge cannot honour is refused before the write — and before the preview offers the document, so a
  file refused by the import is no longer presented as addable first. The four reference failures the
  merge resolves or drops — a movement or workout this device holds or does not — are still accepted and
  counted.
- **The helper editor carries a hold** (N357). Its set copies came from a field list that did not name the
  hold, so growing or adding a set on a plank wrote one with no prescription, and two holds of different
  lengths merged onto one line. The page now copies the hold, shows a **Hold (s)** field that clears the
  reps and is cleared by them, and both cases are fixture tests.
- **The block CSV pairs a plan with the set that answered it** (N356). The report joined the two by
  stored set index, but a logged set is appended after the highest row the exercise has held (a deleted
  one included) and a document plan may start at one. Delete-then-Undo, a one-based plan or a failed
  attempt could show the wrong prescription and a false "planned, not done". The pairing is now by plan
  place, the rule the workout screen already uses; a failed attempt is shown where it was logged and
  answers no prescribed row.
- **A restore writes a plan snapshot after its session exercise** (N355). The import inserted the
  snapshot rows before the session exercises they belong to, and the immediate foreign key failed the
  whole restore on an empty database — so a file taken after any template-started workout could not be
  restored where a restore matters. The rows now go in after their parent, and a fresh round trip
  carries them.

## [2.33] — 2026-11-21 (versionCode 54)

### Added

- **The last training block is one CSV for a coach** (N331). History can share the most recent sequence
  block — or the last eight weeks when there is no block — as a single CSV with a `record_type` column:
  block, day, session, set, activity, measurement, sore-muscle and joint-pain rows. The plan sits beside what
  was performed — its reps, load, assistance, effort and hold — a planned set that was not done is
  `performed=false`, and a failed attempt is a performed row with no rep. A set number follows the app's rule,
  so a warm-up and an attempt take none, and a block's window ends at its own last settled day rather than at
  the latest session the device holds. Everything is included by default — readiness, soreness, joint pain
  and body measurements too — with a health-data warning and no toggles. Download uses the Storage Access Framework; Share stages
  the file through a release `FileProvider` and the system chooser. The file leaves only through the user's
  action. The custom date range is the one Change option the sheet does not surface yet; the repository's
  range read is in place for it.

- **A failed attempt is a first-class set** (N329). A 1RM attempt that produced no rep could not be logged:
  the set needed at least one rep, and the existing **Failure** role means *taken to failure*, which still
  counts as a working set. The new **Failed attempt** role records the attempted load, zero reps and an
  optional comment. It is not work and not rated, so it stays out of volume, records, estimated 1RM, earned
  sets, the "last time" prefill, find-the-weight calibration, plan completion and set numbering, while
  staying visible in history as "Attempted 140 kg" and in the session's "Best single 137.5 kg — failed
  140 kg". The existing Failure label is now **To failure**; its enum name is unchanged. A plan, template,
  program document or backup planned set cannot name the role, and the backup schema moves to 10 so an older
  build refuses the file rather than half-reading it. The role is offered only for a counted set; a hold is
  not a 1RM attempt. The history comparison and the progression prompt leave the attempt out of the plan's
  places rather than pairing it with a prescribed set, and the next set takes its load without its zero reps.

## [2.32] — 2026-11-19 (versionCode 53)

### Fixed

- **The preview does not count plan snapshots under a hidden exercise** (B497). The B489 row counted every file
  snapshot, while the rest of the preview filters rows whose session exercise is hidden. The snapshot count now
  uses the same visibility rule, and the import summary counts only the visible ones; the row is still carried
  for a later restore.
- **A block's legacy auto switch can be turned off** (B496). B487 hides the switch for a block, but a row from
  before B475 can still carry it and the repository allows off; with no control the hidden flag could never be
  cleared. The block screen now offers "Turn off auto progression" when the flag is on, and the ordinary off
  path clears the baseline with it.
- **An old file's weekly baseline no longer imports with the switch off** (B495). The B490 filter dropped only
  block baselines; a pre-B477 file can carry a weekly program with the flag false and a baseline for it, and the
  import inserted it, recreating the state disabling drops. A baseline now imports only for a weekly program
  whose file switch is on.
- **A block file no longer clears a live weekly program's baseline** (B494). The B490 import cleared baselines
  for every block id in the file before inserting the programs; the insert is IGNORE, so a file block whose id
  was a live weekly program here left that program alone but deleted its baseline. Only a local block, or a
  hidden row about to be restored as one, loses its rows now.
- **A backup refuses duplicate plan snapshot rows** (B493). The session-plan table is keyed by exercise and
  set index and the import inserts with IGNORE, so a file carrying the same pair twice dropped one row in
  silence. The validator now refuses the duplicate pair.
- **Every path that turns auto progression off drops the baseline** (B490). B477 made the repository's
  disable clear the rows, but converting to a block, deleting, restoring a document and importing a block
  cleared only the flag, and a document edit that made a block did not clear either. Those paths now clear
  the baseline as well, and a block's file does not import one, so the switch and its snapshot are one story
  everywhere.
- **The backup preview counts the plan snapshots** (B489). The import restored and counted the session-plan
  snapshots, but the preview had no line for them, so a file whose only new rows were snapshots previewed as
  no change while the restore reported one added. The preview now has a "Plan snapshots" row, shown when the
  file carries any.
- **A legacy clock-time goal boundary keeps its time in the history** (B492). N328's range ends the day
  before the next start, which is right for the midnight boundaries the editor writes; a goal row from the
  old path at 08:00 owns that morning's weigh-in, so the range ended a day early. A non-midnight boundary now
  shows the date and time it began, and the start of a legacy period does too.
- **A second Done after *Not now* cannot write an auto step** (B491). The finish-in-flight guard lived only
  on the auto branch; the question-open branch started its decline and finish without it, so a second tap in
  the same frame saw no question and took the auto branch. Every branch that starts a finish now shares one
  guard, and the auto branch's own fallback does not take it again.
- **A failed shared-plan read no longer takes the auto switch away** (B488). The progression screen read the
  names of other programs sharing a plan in the same snapshot as the switch, so a failure replaced the whole
  screen and left auto on with no control. The failure is now only the reset dialog's sentence; the switch
  stays, and turning writes off is always available.
- **A block cannot have auto progression switched on** (B487). The editor hid the switch, but the progression
  screen and the repository did not check the program's kind; a stale route, or a restore that made the
  program a block, could still set the flag the resolver ignores until a later conversion back to weekly
  resumed the writes. The repository now refuses enabling for a non-weekly program, and the screen says the
  switch is not offered instead of drawing it.
- **A goal period's range ends the day before the next starts** (N328). The history printed the next period's
  start as this period's end, so a weigh-in on that day looked judged by the wrong goal. The range now names
  the last day the period owns — the next start's day minus one — and the editor's "Until" says "Next starts"
  so the boundary day is not read as included.
- **"Set a goal" on the weight chart opens the goal editor** (B486). The target row was a plain value, so the
  one screen that told a lifter to set a goal offered nothing to press; the editor lives on Measurements. The
  no-goal target row is now the button that opens that screen, and the section's KDoc no longer claims a goal
  row that is not there.
- **A restore does not lay a second goal boundary on a day** (B485). The goal-period import merged by id only,
  so a file row for a day the device already had under another id created two boundaries the editor's day
  rules could not address; a future start or a second undated row could arrive the same way. The validator
  now refuses a start after the backup and more than one undated period per metric, and the import skips a
  row whose day — or undated slot — the device already owns, the way an id already present wins.
- **A backup's goal kind and value must describe one goal** (B484). The validator checked the kind name and
  the value's sign separately: a target or maintenance kind without a value restored as "no goal", a
  direction with a value lost it on read, and the older `goals`/`goalKinds` halves were never compared with
  the periods that win the import. The validator now requires a value for a value kind, refuses one on a
  direction, and checks the halves against the open period; a target with no kind is still the old file's
  target.
- **A goal still in force says "so far", not "Missed"** (B483). The history gave the newest, open period the
  same final Met/Missed as a closed one, so a target set two days ago read "Missed" beside a range that
  started with "From". The open period's verdict is now "Met so far" / "Missed so far"; closed periods keep
  the final words, and no-goal or too-little-data periods are unchanged.
- **A large maintenance gap is a lower bound, not a daily number** (B482). The corridor arithmetic quoted a
  multi-kilogram gap at a week's pace, so 10 kg outside the corridor read as 11,000 kcal a day. Figures
  beyond 1,500 kcal a day are now capped and the sentence says "More than", on both the statistics section
  and the weigh-in prompt; the 1.2 kg case (1,320) is unchanged.
- **A weight goal must be a weight** (B481). Zero was a valid parse in the goal editor and a valid
  non-negative value in the store and the backup; a 0 kg target is a goal years away, and a 0 kg
  maintenance corridor made the kcal sentence quote tens of thousands of calories. The editor, the
  repository and the backup now refuse a weight goal of zero, the same rule the body field already
  applies.
- **Maintenance keeps N98's floor, in the sentence and in the history** (B480). The statistics section's
  corridor branch skipped the eight-reading/21-day floor that the rate branch and the weigh-in prompt apply,
  so one or two weigh-ins produced a kcal figure; the history also called a one-weigh-in corridor Met or
  Missed. Both now wait: fewer than eight readings over 21 days says "Not enough weigh-ins yet", and a
  corridor period with no fitted line is Unjudged.
- **A reached weight target stops asking for a rate** (B479). The history's own 1 kg tolerance said a target
  was met, while the rate derivation still took its direction from the exact weight: an 80.5 kg target at
  80.0 kg read "Target reached", then showed a gain band and an "eat more" sentence, and the weigh-in prompt
  said the same. A target inside the tolerance now has no rate, band or calorie sentence, and a weigh-in at
  it says nothing.
- **The plan's rep range is still visible after a load step restarts it** (B478). A set answered at the
  ceiling of its 5–10 range progressed by one load step, which put the current rep back on 5, and the
  next session's plan line said only "Plan 5 reps @ 102.5 kg" — the 10 the lifter could still climb to
  was gone from the screen. The line now states the authored range ("Plan 5–10 reps @ 102.5 kg") while
  the fields keep the current place.
- **A partial auto progression batch keeps its undo** (B472). When a later set's write failed, the
  steps that had already landed were returned from before the banner that reads them back, so the plan
  carried writes with no way to undo them. The landed steps are now shown with their undo before the
  failure is said; the exercise still stays open for the rest.
- **The auto progression banner's undo is one batch, and every step is tried** (B473). A refusal from
  one step stopped the reverse walk while the banner advanced away, stranding the older steps whose
  plans still matched; two taps over a slow undo ran the batch twice and could skip the next batch's
  banner. Every step is attempted, the first failure is said, the undo is single-flight, and the banner
  only advances for the moment it was shown for.
- **A double *Done* takes one auto batch** (B474). Both taps built the same prompt from the same
  pre-write plan and both launched the write, so the loser of the race was refused by the repository
  with a caller-level sentence — or the finish's success cleared it before it was drawn. The finish is
  now in flight per exercise, and a second tap waits for the first.
- **A program that leaves the weekly shape cannot keep its auto switch** (B475). Converting a weekly
  program to a block left the flag on while the editor hid the switch, and turning it back into a
  weekly program silently resumed writes; deleting a program also kept the flag, which a document
  restore could bring back. The switch is cleared on the conversion, the delete and the document
  restore, and a backup importing a block drops a flag the resolver ignores.
- **Reset touches only the program's current plans, and names a shared one** (B476). A baseline kept a
  workout the program no longer scheduled, so a reset after removing or repointing a day rewound a plan
  the program had stopped prescribing; another program sharing a template was rewound too, while the
  dialog said "this program". The reset now skips sets the program no longer schedules, and the
  confirmation names the other program when the plan is shared (or says the read failed rather than
  pretending there is none).
- **The auto progression baseline has one story** (B477). Disabling kept a snapshot that no screen could
  read — Reset is drawn only while the switch is on — and re-enabling recaptured it anyway. Disabling now
  drops the rows, a later enabling captures the targets the lifter has then, and both KDocs say so.
- **A session is judged against the plan it started under** (B471). The stall rule and the volume card
  read the living template, so auto progression — which moves the plan at Done — made a lift that had
  moved every week look three sessions short, raised a false deload card, and withheld the
  comfortable-set suggestion. Each session exercise now stores its prescription when it is seeded (schema
  26), and the rules read that, falling back to today's plan only for sessions from before the snapshot.
  The backup carries the rows and validates them; the migration starts every existing install empty.

### Changed

- **The goal-history reader is named for the weight it reads** (N327). It always built the weight series and
  applied the weight tolerance and band, while its generic name invited a non-weight history to use a 1 kg
  tolerance on a waist in millimetres. It is now `weightGoalOutcomes`, with the weight-only contract in its
  KDoc; no screen changed, because the weight goal is its only caller.
- **The auto progression banner and consent copy are pinned** (N325). The banner's plural branch, the
  switch's hint, the enable dialog's promise and the baseline date had no assertions, so a wording or
  layout change could have shipped unseen. They are now read back exactly as the screen states them.

## [2.31] — 2026-11-17 (versionCode 52)

### Fixed

- **An unpaired rung is not an extra working set** (B454). The earned-set card counted a second drop or
  cluster rung as the plan's missing set, and its *Add* appended a normal set at the rung's load. Only
  unpaired non-rung sets count now.
- **The daily measurement shortcut is applied once** (B455). Saving a new entry from home reopened the same
  form in edit mode because the route's entry changed from none to the saved row; the form is a one-shot now.
- **Delete-everything survives a rotation and a popped screen** (B456, B470, N323). The write is non-cancellable,
  its outcome lives in an app-scoped store, and the sentence itself is saveable, so neither a configuration change
  nor a Settings destination going away can cancel the multi-step clear, leave automatic backup off, or hide what
  happened.
- **A counted set against a hold plan is a missed hold** (B457). It reported nothing measurable, so three such
  sessions reset the stall run instead of raising the deload.
- **The streak is bounded by each program's own creation** (B458). A newly followed program no longer scores
  an earlier weekday as a miss and breaks a run built by another program.
- **The weekly review uses one week** (B459, B469). "What moved" buckets each session by its own stored offset,
  the same week the totals above it use, so a session near a boundary cannot count in one and vanish from the
  other. A row without an offset uses the week-start offset in both reads, so a DST week cannot split them.
- **A failed statistics read is an error, not an empty chart** (B460, B467). A failed per-lift series reaches
  the page's error instead of drawing a trained lift with no readings. A failed library read does the same
  only when the chosen metric needs a lift, so a body chart is not hidden behind a picker it never uses.
- **Template quick-add is single-flight** (B461). Two taps in one frame append one block, not two.
- **A repeated workout-detail failure is said again** (B462, N323). The error is acknowledged after its snackbar, so
  the same storage sentence can be shown a second time.
- **A reorder is one transaction** (B463, B468). The session, plan and program reorders read their order and
  write the new one inside one boundary, so two quick taps cannot leave two rows on one position. The plan
  reorder reads once through the suspend DAO query, and a two-move test asserts every position stays distinct.
- **Adherence day cells name their action** (B464). A scheduled cell announces *Open this day* rather than only
  what the day is.
- **The custom-range dialog survives rotation** (B465, N323). Its open flag and both picked dates are saveable.
- **A far-future rest cannot wrap negative, and a contradictory backup result is refused** (N321, B466). The
  timer clamps before narrowing, and `recordBackupResult` will not store a result that says both success and
  failure, or neither.

### Changed

- **The test-count gate pins each suite's total** (N315). A deleted test file can no longer shrink the declared
  and executed counts together and pass; the pinned totals move with the tests.
- **The deload confirm's test asserts its numbers** (N316): the working-set counts, a kept set's before → after,
  and the sharing line, and that the write waits for the confirm.
- **The find-the-weight idempotence is tested against the real store** (N317), including a weight entered
  between two saves of the same plan.
- **The new writes' failure paths are exercised** (N318). Trigger-based tests roll back a failed deload, replace
  and backup merge, and the replace, editor and earned-set screens handle a failed write.
- **The newer fakes assert their arguments** (N319): the replace seeds and Empty choice, the sharing read's
  plan and program, the sharing query itself, and a held extra set.
- **The stale docs are corrected** (N320): README no longer quotes APK sizes that drifted, and `RestTimer` says
  its default is what Settings can override.
- **The moved KDoc is back** (N322): the Statistics sources comment names `Sources`, the workout detail moved-to
  comment names `onDismissMovedDay`, and `ProgressionMiss.HOLD` describes a counted set against a hold plan.
- **The index test plans the DAO's own SQL** (N321, N324): the query is a constant shared with the DAO annotation, and it pins the started-at index for sessions and the measured-at index for the day read. The measurement day test no longer reads the real clock.

## [2.30] — 2026-11-15 (versionCode 51)

### Added

- **A stalled lift can be deloaded in place** (N307). The stall card's "Deload this lift" trims the plan's
  later working sets — two survivors at minimum — and takes three of the movement's own load steps off every
  kept set, assistance instead when the set is assisted, the range's floor for a counted set with a range, and
  nothing on a warm-up, a rung or a hold's seconds. The confirm shows the before → after before it writes, and
  names another program only when that program actually shares the plan. The undo restores the whole edit, not
  only the targets. The plan is the new baseline, so the next session progresses from it; the auto progression
  switch, its baseline and the reset are untouched.
- **A stalled lift can be replaced in place** (N308). The stall card's "Replace this lift" writes a new
  exercise row at the old position with **new set ids** and soft-deletes the old row, so the old movement's
  history stays and the Auto progression baseline cannot carry its numbers onto the new lift. The plan keeps
  N307's trim, the rest, superset group and target effort; the cue is cleared and the warm-ups' targets are
  cleared; the kept rungs keep their ladders. The kept work sets are seeded by place from the new movement's
  last finished session, with **Empty** keeping the plan's reps and clearing the loads instead. The
  suggestions are the movements filed under the old movement's category; another family is one *Browse all
  movements* away. The confirm names another program only when the plan is shared, and the undo restores the
  old row.

- **A plan can say "find the weight"** (N309). The replace's **Empty** or the plan editor's *Find the
  weight* switch clears the plan's loads and marks it; the next session starts the weight field **blank**,
  ignoring history and the 20 kg default, with the plan's reps and target effort as the guide, and *Log set*
  waits for a number. The next sets fill from what was just done. At the finish the app asks *"Use today's
  weights for Bench Press? 3 sets, top 65 kg"* — **Use** adopts every logged work set's load into the plan's
  own work sets by place (a substituted row is skipped and extras truncated), **Not now** leaves the plan
  weightless, and either clears the one-shot marker. The marker is in the backup and deliberately not in the
  shared program document; Auto progression, its baseline and the reset are untouched.

- **The finish's stall notice is a decision, and the stall card lists every lift** (N310). Each stalled lift
  on the finish now offers **Deload** and **Replace**, and both hand off to the plan editor — the deload
  confirm or the replace sheet — so the plan write and its undo stay on the plan screen; *Done* is do
  nothing. The stall card, shared by the program editor and the weekly review, lists **every** stalled lift
  rather than the first, each with its run length and the same two actions, with the week-level "lighter
  week" kept as the bottom link. The calibration prompt still runs before the stall notice. The card's
  actions are offered on any program; the finish sheet stays active-weekly.

- **The plan earns a set back** (N311). Two triggers, one action, never automatic: the **extra set** — the
  plan prescribes N working sets and the last two sessions logged N+1 — and the **comfortable plan** — every
  working set earned a step through the progression offer for three sessions. Both are offered at *Done* as
  a snackbar with **Add set** and undo, once when the pattern reaches its threshold (the extra set first),
  and the plan card on the program editor and the weekly review carries them while the rule holds. The gates
  are no open stall, the plan's work sets below six, and a deload workout earns none. The write appends one
  NORMAL working set after the plan's last: the logged extra set's weight, assistance and reps for the
  extra-set trigger, the last kept set's target for the comfortable one; the plan's effort stays, one
  transaction, snackbar undo, and the plan takes effect next session. No auto volume: the auto switch,
  baseline and Reset are untouched.


### Changed

- **A stall is an exercise, not one of its sets** (N304). The deload card used to need the same set to miss for
  the same measurable reason three sessions running, so a lift that kept failing differently — short one week,
  the load the next — never added up, and the card named a set number rather than the exercise the deload is
  for. A session now counts as no progress when every prescribed working set that was logged missed, whatever
  set or reason; the run ends with any session where a set met the plan, including one topped out with nothing
  left to raise, and a skipped set is neither a miss nor a break. Only plans that can earn a step are judged
  (no target effort, no reps, nothing to move are out), and a movement whose own answer is Off is never counted
  — while the device-wide setting is not an exclusion. The card says how many sessions it has been, and keeps
  growing past three.
- **The finish's review is gone; it says only what stalled** (N305). Finishing used to open a review of the
  session — totals, ratings, readiness, and a plan-vs-actual comparison — most of which history already reads
  back. The comparison was against the plan as it stands *now*, so with auto progression on it could already
  be showing the next target rather than the one that was trained. The note prompt stays; after the session is
  stored, a compact dialog takes the review's place and names the lifts of an active weekly program's workout
  that have just gone three sessions without moving, and only at that moment — not after every session a stall
  persists. The comparison, its model, its tests and the review's totals are deleted with it; the workout
  detail already shows everything else the review used to say.
- **History compares each set to the same place last time** (N306). The workout detail names the previous session
  that trained each movement and says, per set, what moved: the load in the set's own unit, the reps, or a hold
  in seconds. An unchanged set says "same as last time" rather than showing zeroes, a set with no counterpart
  says nothing, and a movement never trained before has no comparison line. It is a read, not a stored copy, and
  it replaces the plan-vs-actual comparison the finish's review used to make.

### Fixed

- **The finish's earned-set offer no longer crashes the workout** (B445). B443 took the exercise name out of the
  shared snackbar text, but the workout still passed a name where the message expects a number, so the first
  extra set the plan earned threw at composition. The finish has its own text that names the lift; the card
  keeps the name as its row title.
- **A backup with more than three problems previews instead of crashing** (B453). The "…and N more" line passed
  no number for its own count, so the import preview threw as soon as a file had more problems than it lists.
  The count is formatted, and the preview opens.
- **Adopting or seeding zero assistance no longer stops the load step** (B425). *Use* and a seeded replace
  stored 0 for "no assistance", which the progression rule reads as an assisted set and stops raising the load;
  the calibration path still did. Both now store none, so a lift keeps progressing after the answer.
- **A plan naming the same movement twice reads each row's own history** (B446). The stall and earned-set cards
  matched a plan row to the first session row with that movement, so the second row could be told it had stalled
  from the first row's sets, and the finish's stall offer could point at the row that did not stall. Each row now
  reads its own place.
- **A program edited through a document keeps find-the-weight** (B440). A document carries no marker, and the
  edit wrote the row's whole state from it, clearing the marker while its loads stayed blank. The edit writes
  only the columns a document owns.
- **A fresh install and an upgrade state the marker column the same way** (B441). Migration 24→25 gave
  `calibrationPending` a SQL default the entity and the exported schema did not declare. The three now agree.
- **Two presses on a plan edit are one write** (B449). *Add set* could append twice with only the last undoable,
  and the deload confirm could run twice — the second trimming and lightening the already-deloaded plan, past
  any undo. All three plan edits are single-flight, and the appended set's position is read inside its
  transaction.
- **Undoing a deload that removed two separate blocks keeps the plan's order** (B451). Every removal shared one
  timestamp and the undo put them all after the first block's neighbour, so a warm-up between two removed sets
  came back last. Each block is now restored after the neighbour it was cut from.
- **The finish says when it could not check the marked plans** (B452). A failed read was cleared by the
  successful finish, so the workout closed without the question or a word about it. It now says so once and
  carries on to its stall or its close.
- **A failed stall read no longer says nothing stalled** (B448). The weekly review printed "No plan has stopped
  moving" beside an error saying the read failed. The section now says it could not check, and the earned-set
  section has its own failure line with the same rule.
- **The finish's multi-lift dialogs name each lift's buttons** (B447). With two stalled lifts or two marked
  plans, TalkBack repeated "Replace this lift" or "Use" with nothing to say which lift. Each row's controls now
  carry the lift in their accessible name and can be addressed on their own.
- **The earned-set and stall controls are named for the lift** (B443). The card's *Add* had no accessible name,
  the find-the-weight switch had none, and every stall row shared one tag and label. Each names the lift it
  acts on, and the volume card no longer repeats the name.
- **The find-the-weight prompt shows an assisted lift's best set** (B450). An assisted set stores weight 0, so
  the prompt's "top" was whichever set was logged first — the worst one. It now compares the signed load (the
  least help), and a bodyweight plan states only the set count.
- **The finish's stall notice only names movements the session trained** (B442). A run of three survived a
  workout from the same template that did not train the lift, and the notice could claim it had just reached
  three. It now needs the movement in this session's stored rows.
- **A failed stall or earned-set read stays beside its section** (B439). The weekly review replaced the whole
  week with the error view on a failed advisory read or Add, and the program editor re-delivered a finder
  failure after it was dismissed. Each failure is said beside its own section, once.
- **The earned-set offer is one decision at a time** (B438). A suggestion that arrived during an Add was
  dropped, a second press appended twice while the undo tracked only the last set, and a failed Add left the
  card live with no message. The clear is by identity, both actions are single-flight, and a failure clears the
  card after saying so.
- **The earned-set offer judges the Done it came from** (B437). The suggestion was computed from the plan after
  the finished exercise had already moved it, so it could describe a different session. It now reads the same
  prompt the Done question did.
- **A marked timed set waits for a number instead of logging 0 kg** (B435). A timed set treats a blank load as
  bodyweight, so a marked carry logged 0 with *Log set* enabled and *Use* calibrated the plan to 0. A marked
  timed set's blank field is a question.
- **The deload confirm states a hold's load correctly** (B433). A hold's after-line showed its seconds but not
  the load the deload moved, so the before → after read as if nothing had changed.
- **The deload's undo is one transaction** (B432). The restore and the kept targets were two writes, so a
  failure between them could leave half the edit back. They now land together or not at all.
- **Taking Done back also takes back the set it earned** (B430). Reopening a finished exercise left its
  earned-set offer up, so a set could be added for a Done that no longer stood.
- **The earned-set rule reads the sessions as logged** (B429). It compared the planned pairs rather than the raw
  sets, and a session that trained another movement counted as a failure. It now reads the raw sessions and
  treats absence as neither evidence nor a break.
- **A duplicate movement's answer belongs to the row followed** (B428). A plan may name the same movement twice,
  and the finish's calibration and earned-set lookups both took the first row with that movement. Each resolves
  the row the session actually followed.
- **The session that completes a stall earns no extra set** (B427). The earned-set gate judged the history
  without the session just done, so the Done that opened a stall could also offer more work. The current
  session is now part of the gate.
- **Find-the-weight is a state, not a command** (B426). Every plan save while the switch was on cleared the
  loads again, so a weight entered after the switch was wiped by an unrelated cue or rest edit. The transition
  runs only when the marker changes.
- **History compares the load the set states, not the raw weight** (B424). An assisted set's weight is 0 with
  the help in its own column, so the comparison read an assisted set as lighter work. It compares weight minus
  assistance.
- **An old workout compares to the session before it** (B423). The detail's previous read was unbounded, so
  viewing an older workout compared it to the newest training. It is bounded by the viewed session's finish.
- **A failed find-the-weight write can be closed** (B422). The prompt had no way out when its write failed, so a
  stored workout could not be closed. *Close* moves on without writing and leaves the marker pending.
- **Find-the-weight and a deload keep a plan's drop run** (B421). Clearing the loads or lightening the anchor
  could leave a rung with no valid load, and the write was refused, making the feature unusable on a plan with a
  ladder. The deliberate transitions keep the ladder and may strand it for the editor to show.
- **A logged drop rung no longer counts as stall progress** (B420). A rung has no targets of its own and could
  be read as a set that met the plan, resetting a run it never answered. Only a stand-alone working set with a
  number the rule can judge counts.
- **The 2.30 batch's untested seams and races are covered** (N312, N313). The finish's calibration prompt and
  its answers, the calibration-before-stall order, a substituted row, a plan naming the same movement twice, a
  marked hold and short or extra sets; the earned-set cards' Add, undo, single-flight and the Done that takes
  them back; the finders' duplicate rows and failure paths; the finish's hand-off and per-lift dialogs; the
  weekly review's advisory failures; the backup's marker and the shared document's exclusion of it; the plan
  writes through the schema; and the import preview's long list are each asserted.

## [2.29] — 2026-11-11 (versionCode 50)

### Added

- **A followed program can adjust its own targets** (N299). A program's editor gains *Auto progression*:
  when it is on, *Done* applies every step the existing per-set N74 rule earned — a rep below the range's
  ceiling, the movement's load step at it — and finishes the exercise without a dialog. There is no
  down-adjustment: a miss holds the target, and a stall is still the deload card's to answer. The switch is
  resolved through the session's template, so a start from home, the templates list or a repeat all count
  and the movement's own answer still wins (N235). Each write is stored with the whole target before and
  after; a banner reads it back with undo, and enabling captures the program's starting targets for a reset.
  A preflight lists what will move, what needs a target effort or reps, and which movements answer for
  themselves. The switch is weekly-only: a block's weeks are the creator's own order, so a sequence is never
  offered it and its template never resolves to auto. The switch, its log and the baseline travel in the
  backup, not the program document, so importing a
  program never starts writing on another device; an older backup restores with auto off. A built deload
  week is outside the program and writes nothing, while a marked week with no plan built still trains the
  program and does not suppress auto.

- **An exempt week and a deload week are two actions** (N300). The Adherence mark is *Exempt* — not scored, with
  the program's workouts untouched — and *Deload* is the lighter plan the creator writes. A program's screen has a
  visible *Recovery week* entry that offers exempting this or next week and building a lighter one; the mark can be
  made before the week starts, a later build reuses it, and a marked week is no longer asked about by the missed-day
  prompt. Home says the week is not scored without relabelling the workouts. The creator now writes a 6.0 effort and
  names each workout with its week, and unmarking a built week asks and says both what changes and what stays.

- **A program with no end suggests when a recovery week may be due** (N301). Settings offers a cadence — off
  by default, or every 4, 6 or 8 weeks — and the recovery screen shows a suggestion once a program has gone that
  many weeks since its last recovery week (or since it started) and opens the creator. It counts only: nothing
  is written, no notification is scheduled, and the cadence is the lifter's rather than a recovery model.

- **A password-protected backup export** (N294). The Data section offers *Export encrypted* beside the plain
  file; import detects the envelope and asks for its password before the preview. PBKDF2-HMAC-SHA256 derives
  an AES-256-GCM key from the password, so the file opens on a replacement device — a Keystore key could not
  leave the phone and was rejected for that reason. The password is never stored, a wrong password and an
  edited file are both refused, and plaintext export/import is unchanged. The envelope is version 1; the
  backup document and its schema are unchanged, and the automatic backup stays plaintext.

### Fixed

- **A recorded progression step's starting target is checked against the plan** (B419). The log's
  *after* was compared with the edit but its *before* was not, so a step computed from a stale prompt could
  keep a starting target the plan never held — and an undo would then write it. The comparison now runs
  against the row read inside the write's own transaction.
- **Three sentences that still described the pre-2.28 shape are corrected** (B418). The deload
  creator's explanation now mentions a timed movement's hold and the 6.0 effort it writes, the Adherence
  unmark dialog is titled "Remove this exemption?" rather than naming the mark a deload, and the adherence
  code's own note no longer claims the missed-day question ignores an exempt week.
- **A program whose movements answer for themselves is not told to fix its plans** (B417). The screen
  printed one warning whenever nothing would be adjusted, so a program where every movement had its own
  answer was told to fix plans that were not broken. It now separates the two facts: a plan to fix keeps
  the warning, and movements that answer for themselves get their own sentence.
- **The recovery screen follows the device's week across a resume** (B415). "This week" and "Next week"
  were captured when the ViewModel was built, so a screen left open over Sunday night kept labelling — and
  exempting — the previous week. The pair is re-read on resume, the pattern N286 established.
- **The auto-progression reset cannot start twice** (B414). The reset button stayed live and neither reset
  action checked the in-flight flag, so a second confirm ran a concurrent reset and the first completion
  cleared the flag while the second was still writing. The button is disabled while it writes and both
  actions return early.
- **The password question survives a rotation** (B413). Its fields and its open state were the dialog's
  own `remember`, so rotating the screen emptied an import's fields or closed the export's question and
  dropped what was typed. The transfer ViewModel now holds the draft — text, confirmation and any refusal —
  and validates it; the dialog only draws it. Deliberately not `rememberSaveable`, which would put a
  password in the saved-state bundle.
- **The encrypted export's password survives the document picker** (B412). It was held by the screen,
  so a rotation while the picker was open lost it and the callback returned silently — a file was chosen
  and nothing was written or said. The ViewModel that performs the write now holds it until the picker
  answers; a process death (where a secret must not be saved) reports that the write did not happen
  rather than falling back to an unencrypted file.
- **A plain backup import no longer parses the file twice on the main thread** (B411). Encrypted-file
  detection built a full JSON tree of every imported document just to read one key, so the ordinary — and
  largest — case paid a second parse and a stall that grew with the backup. Detection now scans for the
  format marker first and runs off the main thread; only a file that mentions the marker is parsed.
- **A new encrypted backup derives its key at OWASP's current work factor** (B410). The envelope's
  210,000 PBKDF2 iterations were the table's SHA-512 figure, not the SHA-256 one this app uses; new files
  use 600,000 and keep carrying their own count, so a file written before this still opens.
- **A backup's recorded progression targets are validated on import** (B409). The write log and the
  baseline are what *undo* and *reset* copy straight into a planned set, but the import gate did not look at
  them, so a hand-edited file could install a negative load or a set stating both reps and a hold — shapes
  the plan editor and the import gate both refuse. Both collections now pass the planned set's rules.
- **A deload's name and the recovery screen's dates use the one history formatter** (B408). The weeks
  screen hard-coded `d MMM yyyy`, and the creator wrote "Deload A · 12 Oct" into the workout's name — so the
  date ignored the device locale and, the very reason it was added, next October's deload would get the same
  name. Both now go through `HistoryFormat`, and the persisted name carries the year.
- **The auto-progression and recovery screens use the shared screen title** (B407). Both put a bare
  `Text` in the top bar, so the title could wrap and was not a heading to a screen reader; every other
  pushed screen uses the component that clamps it and marks it, and now these two do too.
- **Home's exempt banner only speaks for a week that is really exempt** (B406). It was raised by any
  followed program's mark, so with two programs it claimed "This week is not scored" while one was still
  scored, and a block's mark — which has no scored calendar week (B398) — could raise it too. It now needs
  every followed weekly program marked, and its hint says the week's workouts stay as they are, which is
  true of an exempt and a built week alike.
- **An exempt week with no plan no longer hides *Use last deload*** (B405). The reuse action read the
  newest mark and gave up when that week had no days; since N300 exempting a week is one tap, so a marked
  week could hide an older built plan. It now reads the newest *built* week in one query.
- **The recovery suggestion follows a deload built while its screen is open** (B404). The cadence suggestion
  was read once when the recovery screen opened, so building a week from that screen and coming back left
  "A recovery week may be due" up even though the week was now marked and built. It re-reads whenever this
  or next week's mark changes — the same signal the two week cards already follow.
- **An exempt week no longer reads as a deload where its days are drawn** (B403). The calendar's day state
  and the weekly review said "Deload week — not scored" and "Deload", but a mark with no plan keeps the
  program's own workouts, so a full normal session was still relabelled on two surfaces. Both now say
  *Recovery week*, the one wording true of an exemption and of a built plan.
- **Each auto-progression batch keeps its own undo** (B402). The banner is the only place a write can be
  taken back, and a second exercise's steps replaced the first batch's banner, so its undo was lost as soon
  as another exercise was finished. The batches now queue: the visible one is read or undone, then the next
  takes its place.
- **An encrypted import cannot preview a password question it just dismissed** (B401). The key derivation
  runs off the main thread, so *Cancel* could arrive while it worked and the import preview still opened
  behind it; a second tap also stacked a second PBKDF2 derivation. The prompt disables both
  buttons while it works, the ViewModel refuses a second call, and the answer is used only while the same
  file is still the one being asked about.
- **A deload workout no longer earns a progression step** (B400). The 6.0 effort N300 writes opened the N74
  gate, and a deload set's fixed reps at a 60% load made *Done* offer — and *Apply at done* write — a heavier
  load on the week that is meant to be lighter (a hold got +15 s the same way). A workout a live deload week
  names now finishes without a question and without a write, whatever the movement or device mode says; the
  auto switch already could not reach it.
- **The recovery screen's next-week card names next week** (B399). The two cards shared their words, so the
  control that exempts next week said *Exempt this week* and a marked next week read *This week is exempt
  from scoring*. Each card now says the week its control acts on, which is also what a screen reader reads.
- **The shell owns the bottom system inset once** (B358). The tab bar already includes the navigation bar,
  and every screen's Scaffold was adding the same inset again. The shell now consumes the navigation-bar
  inset and reserves the bar (or the bar's own inset when no tab bar is shown); the deload creator's third
  `navigationBarsPadding()` is gone. Verified in gesture and three-button navigation on the emulator: the
  last Settings row sat 63 px higher before the fix.
- **A second deload is no longer drafted from the first** (B397). The creator reads the source slot's own
  last normal session, not the exercise-wide last performance, so the previous deload's already-light
  numbers cannot feed the next draft. A deload names no slot, so it is not that history.
- **A timed movement is drafted as a hold in a deload week** (B396). The draft reads the plan's seconds
  instead of turning a hold's absent reps into a five-rep counted set; the reduced set count is the week's
  reduction, and the writer keeps the hold's duration with no reps.
- **A block is no longer offered a calendar week to exempt** (B398). The Adherence section's chips are
  weekly-only; a block's days are its own weeks, so a calendar mark would be keyed to a week its run never
  reads. The block's deload action stays on its own day.
- **A substituted exercise no longer takes another plan's entry** (B395). The live workout pairs a session
  row to its plan by the row's origin and never pairs a stand-in, so the substitute cannot borrow a later
  entry of the movement it now performs, the real row keeps its own targets, and progression writes nothing
  for the movement that was replaced.

## [2.28] — 2026-11-10 (versionCode 49)

### Added

- **Favourite statistics** (no roadmap id). A star beside the metric picker pins the current series; a
  **Favourites** row above recents restores it with its lift. A pinned Exercise series keeps the lift rather
  than the metric alone, stale lifts are omitted, and the row is hidden when empty. Pins are stored like
  recents, capped at five and kept in the order they were added.
- **Weekly programs can author multi-week phases** (N292). A program day may name an authored week; the
  current week is derived from the program's start (or creation) week, cycles through the highest authored
  week, and gaps are rest weeks. Loads never auto-progress. Home, next-session, adherence, weekly review and
  the balance Plan view read the week they are showing; the editor authors one week at a time on its existing
  screen. Program documents move to format 8 and backups to schema 9, with old files still importing as a
  single repeating week.
- **Activities can carry a manual duration and distance** (N293). An activity's screen offers minutes and
  kilometres, stores them as seconds and metres (both nullable), shows them in the history row, and clears
  them when the activity changes. The values survive backup/restore through the session DTO.
- **Substitute an exercise inside a workout** (N291). An exercise with no logged sets offers *Substitute exercise*
  in its overflow; the picker replaces the movement while keeping the session row's position. The row records the
  plan's original exercise id, so the review pairs it with the plan and says "Substituted with …" instead of
  treating the stand-in as improvised. A row with a set already logged is not offered, because relabelling those
  values would compare the wrong movement.

### Fixed

- **The moving-average line is drawn above the readings** (N40 follow-up). A noisy day's line used to paint over
  the thick mean, hiding the summary exactly where it was meant to be read; it now draws after the data in both
  the line and bar charts.
- **A full favourites row keeps the newest pin** (favourites follow-up). The sixth pin used to keep the oldest
  five and discard itself; the cap now drops the oldest instead.
- **Adherence scores each week against its own phase** (N292 follow-up). The grid, correction dialog, streak and
  ratio history used the phase current today for every date, so a past or next week could show another week's
  days. The schedule now takes a per-week slot map and derives the date's phase.
- **Deleted legacy program days are phased with the rest** (N292 follow-up). A soft-deleted pre-phase day kept
  a null week and made a valid phased program look mixed to backup validation; assigning the implicit week now
  includes deleted rows.
- **An activity's numbers stay readable and do not outlive the activity** (N293 follow-up). Duration and distance
  now appear in the history row; changing the activity or turning it back into a workout clears them; the
  duration field keeps sub-minute precision (45 s is `0.75` minutes).
- **A phased deload is built from the week being deloaded** (N292 follow-up), not from a union of every authored
  week's days.

## [2.27] — 2026-11-09 (versionCode 48)

### Added

- **Lean mass is a series derived from the body the app already records** (N287). Weight minus fat mass is
  offered beside fat and muscle mass, is null when either half is missing, and reads in the same mass unit;
  nothing new is stored.

- **History search reaches session notes and logged exercise names** (N288). The history projection carries
  the session note and the names joined from its live exercises, so a query can answer "when did I write down
  the shoulder tweak" without loading every set. A matched note or exercise is named in the row's supporting
  line.

- **The balance screen can show what the log actually trained** (N289). A Plan/Trained toggle reuses the
  planned-count rule — primary 1, each secondary 0.5, warm-ups excluded — over logged working sets in a 7- or
  28-day window. It is a factual count list, with no target band or warning.

- **A recent records timeline appears in Statistics** (N290). Weighted bests and timed holds are read with the
  existing record rule, newest first and grouped by the month they were performed, capped at a recent window.
  The empty state says what would create a record; the section is titled *recent* rather than promising a
  complete ledger.

- **Exercise statistics follow the app weight unit** (N295). Load, volume and estimated-1RM charts, readings
  and goals now format and parse in pounds when the app is set to pounds, while body weight, fat, muscle and lean
  mass stay in their metric-owned kilograms. The unit resolves at the screen from `LocalWeightUnit`, so changing
  the setting changes the chart without changing stored grams.

### Changed

- **The release verifier checks version monotonicity and tag binding** (N276). `--release` refuses a
  `versionCode` that does not exceed the latest `v*` tag; `--remote` accepts the release commit recorded in
  the notes and verifies the tag points at it. The keystore password is passed to `keytool` through the
  environment rather than its argv.

- **Program and history reads stop growing per row** (N282). Migration 20 adds the session `templateId` and
  measurement `measuredAt` indices; a program document reads its templates, exercises and sets in three
  queries instead of one per template, and the import checks its templates and movements in one read each.
  A 360-degree query-plan test asserts SQLite selects both indices.

- **The set, template and history editors share one write answer** (N284). `WriteOutcome<T>` names the row
  that was written and carries a refusal's error; the workout and history set editors keep their existing
  `SetWrite` name as an alias, and the template planned-set editor now uses the same type instead of a bare id.

- **The largest files are split by responsibility** (N285). The 536 test tags now live one file per screen
  area behind a thin aggregator; program documents/imports/schedules, the template exercise block, the workout
  top bar/feedback/status, and the workout's state/snapshot/progression/seeding/weigh-in have their own files.
  `ActiveWorkoutViewModel` still owns every session action and remains the one workout logger, as its recorded
  detekt note argues.

- **Screens re-read the day on resume** (N286). Home, Measurements and the weekly review now take a
  `ZoneSource` beside `TimeSource` and refresh their screen-local day when they resume, so a screen left open
  across midnight shows the new plan and measurement row instead of yesterday's.

### Fixed

- **The records timeline reads real records** (B390). A bounded DAO query returns weighted records and timed
  holds under the existing record rule; the repository maps them to `RecordEvent` and Statistics combines the
  flow into `StatisticsUiState.records`. A ViewModel test now proves a record reaches the state, and a Room
  test proves the SQL returns both shapes newest first.

- **Resume refreshes the zone with the day** (B391). Home, Measurements and Program Balance now hold their
  local day and zone as one `ScreenDay`; a timezone change emits even when the date is the same, and the
  daily-measurement check and writes use the new zone. A Measurements test crosses UTC to Tokyo and asserts
  the old zone's entry is no longer today's.

- **Weekly Review no longer loads twice on first resume** (B392). The ViewModel keeps one in-flight `loadJob`
  and ignores a resume while the initial read is still running, so an older read cannot overwrite a newer one.

- **Program documents read exercise ancestry a level at a time** (B393). `withAncestors` now batches each
  level through `findLiveByIds` instead of calling `findById` per row; the document's chain is unchanged.

- **The trained side reads history only when it is showing** (B394). `ProgramBalanceViewModel` selects the
  logged-sets flow by `BalanceView`; opening the Plan tab no longer queries the log, and a failure is still
  reported once the trained side is selected.

- **The remote verifier compares the mapping's stable identity** (B388 follow-up). R8's mapping text is not
  byte-stable across build runs — obfuscated lambda names move — so the first implementation failed a valid
  release mapping. `verify-release.py --remote` now compares `pg_map_id`, the header R8 uses to identify the
  mapping, rather than the whole file hash.

## [2.26] — 2026-11-08 (versionCode 47)

### Changed

- **The supply chain is pinned** (N272). The wrapper now checks Gradle's published distribution SHA-256, and the
  committed `gradle/verification-metadata.xml` checksums every dependency. CI resolves the release runtime
  classpath with strict dependency verification, so an unrecorded artifact fails there rather than entering a
  build silently.
- **The test-only FileProvider does not ship in release** (N281, B389). It lives only in the debug variant,
  which the instrumented test runs against; release builds have no provider. A test-APK provider was attempted,
  but cross-package URI access made it unreliable; the debug-only surface is the accepted tradeoff.
- **The remote release check verifies the mapping asset** (B388). `verify-release.py --remote` now downloads
  `mapping-<version>.txt`, requires it to be non-empty and, when the local mapping exists, compares its hash.
  RELEASING uploads the mapping before the remote check so a missing asset is a failure rather than a silent
  reliance on the 90-day CI copy.
- **The permission checker prefers the pinned build-tools** (N297). Its fallback took the lexicographically
  last `aapt2`, which picked an incompatible 37 on the runner; it now prefers the project's pinned 36.0.0
  before other build-tools or PATH.
- **The merged APK's exported components are checked, not only its source manifest** (B387). The source test
  saw only `MainActivity`; the release also carries AndroidX's `ProfileInstallReceiver`, exported but guarded by
  `android.permission.DUMP`. The APK check now allows exactly the launcher and that guarded receiver, and the
  permission check keeps its allowed signature-level set.
- **The manifest's privacy promises are tested at the source and in the APK** (N275). A JVM test checks
  `allowBackup`, both extraction rule files, an empty source permission list and every non-launcher component's
  export state; CI checks the merged release APK for permissions. The README no longer says "no permissions at
  all" — AndroidX adds one signature-level permission that grants no user-visible access.
- **Artifacts have a retention policy and the release keeps its R8 mapping** (N278). Test/lint and instrumented
  reports expire after 14 days, the mapping after 90, and the release process uploads a copy of the mapping as
  `mapping-<version>.txt` so a release crash trace stays readable for as long as the APK does.
- **The docs job uses the same pinned Node as the build** (N279). It previously ran the helper's tests on
  whatever Node the runner shipped, so the two jobs could compile and test the same `docs/shared` on different
  majors; both now set up Node 22 through the same pinned action.
- **The emulator boot timeout now exceeds the recorded worst case** (N277). The workflow documented a
  sixteen-and-a-half-minute boot while killing the emulator at 900 seconds; it now waits 1,200 seconds, and
  the stale “no hardware acceleration” sentence is gone.
## [2.25] — 2026-11-07 (versionCode 46)

### Fixed

- **The review's missing test branches are covered** (N296). Log set's reps and hold reasons now have UI tests
  (the RPE reason is unreachable because the stepper only produces valid values), the long top-bar name test
  keeps its mixed case and action, and the history saved-state test crosses a real `Bundle` rather than reusing
  the same handle.
- **The adherence calendar shows the whole month at 360 dp** (B386). The 48 dp grid was 360 dp wide inside
  a 328 dp padded column, hiding part of the last column. The calendar is now full-bleed while its header and
  surrounding sections keep the page margin, so all seven days fit; narrower windows retain the horizontal
  scroll. A 360 dp test walks a full week.
- **User-authored top-bar names keep their case** (B385). `TopBarTitle` uppercases screen labels, but it is
  also used for exercise, template and program names; “McGregor” became “MCGREGOR”. A `preserveCase` variant
  is used for those names while keeping the one-line, ellipsis and heading rules; the long-name test now uses
  a mixed-case name.
- **Whole-body messages reach a parent-sized viewport** (B384). `CenteredMessage` got a `LazyItemScope`
  overload that fills the item's page, and Statistics/Adherence now put their loading and error messages
  outside the vertical scroll instead of inside it, so those messages centre in the Scaffold body rather
  than in a 200 dp fallback.
- **Last-trained failures are acknowledged from one shared read** (B383). The library collected the flow once
  for the message's acknowledgement and again for the screen; a real `Storage` error carries its own throwable
  in each collection, so the two values compared unequal and the snackbar could not be dismissed. One shared
  `stateIn` result now feeds both, and the failure test uses a flow that creates a fresh error per collection.
- **The daily measurement shortcut opens its form after loading** (B382). B371 made the screen render
  during loading with a null initial form, so the daily form that arrived with the loaded state was ignored
  by an unkeyed `rememberSaveable`. The form state is keyed on the incoming value; a test starts in loading
  and asserts the daily form appears when loading finishes.
- **The last raw date and report strings are formatted like the rest** (B373). The statistics custom range
  showed `LocalDate.toString()` (`2026-08-01`); it now goes through `HistoryFormat` in UTC. The diagnostics
  report's user-facing sentences and its clipboard label became string resources; the timestamps stay ISO
  because a report needs the exact instant.
- **Search, sort and filter survive process death** (B372). The library's query/sort/filter, history's
  query/filter and the picker's query lived only in ViewModels, so a process restart restored the rest of the
  screen but reset them. They now read from and write to `SavedStateHandle`, with enums stored by name and a
  recreation test for each.
- **The daily measurement shortcut keeps its screen frame while loading** (B371). The route returned a bare
  `CenteredMessage` before the Scaffold, so a wait had no title or back path. The wait is now the Scaffold's
  body, with the add button withheld. `CenteredMessage` also stops resolving `fillMaxSize` against an infinite
  scroll height: a bounded parent still fills, while an unbounded one gets a centred minimum box.
- **The adherence calendar meets its touch-target and contrast bars** (B370). Seven equal cells at 360 dp were
  about 43 dp wide; the grid now keeps a 48 dp minimum and scrolls horizontally on a narrower window, with the
  weekday header sharing the scroll. Small accent labels (deload title, next-up, in-use and example markers)
  draw `IndigoLink` instead of the fill colour `primary`, and a source scan holds the call sites to 4.5:1.
- **Every top-bar title is one line with ellipsis** (B369). Exercise, template, program, workout, measurement,
  balance, deload, adherence and picker bars now use `TopBarTitle` or the same max-lines/overflow rule, so a
  long user-authored name cannot overflow the fixed-height bar or crowd the actions. The workout-detail title
  keeps its date subtitle and also clamps both lines. An exercise-detail test uses a long name.
- **Disabled primary controls say why** (B368). Finish is absent until a set (or an activity) can close the
  session, and the top bar states "Log a set to finish" in its place, announced as a live region. Log set keeps
  its position when the fields are incomplete and a line beneath names the missing reps, weight, hold or RPE.
- **Tab roots no longer offer Up** (B357). History, Settings and the Library drew an arrow that called
  `popBackStack()` and therefore went Home, while Statistics correctly had none. All four now share
  `TabRootTopBar`, which has no navigation icon; screens reached from a root keep their own back arrow.
- **Library and settings failures can be acknowledged and are visible** (B354–B355). The library's last-trained
  failure was derived from the read flow, so dismissing the snackbar cleared the wrong field and the message
  returned; the acknowledgement now filters that failure until a later success. Settings drew its write failure
  as the last child of a long scroll with no live region; it is now a snackbar with an acknowledgement that
  clears the ViewModel error.

## [2.24] — 2026-11-06 (versionCode 45)

### Fixed

- **The signed R8 release is launched by CI** (N270). The release APK was assembled and statically verified but
  never executed, so a release-only Hilt/serialization/navigation crash could ship. The instrumented job now
  builds a debug-signed release with an ephemeral key, installs it after the debug suite, and runs
  `tools/release-smoke.py` through the home list and the Settings tab.
- **The fast half of CI runs on pull requests and pushes** (N269). The workflow was scheduled/dispatch-only,
  so ordinary changes and Dependabot PRs waited for the nightly and branch protection was impossible. `build`
  and `docs` now run on `pull_request` and on pushes to `main`; `instrumented` stays on the nightly and
  pre-release dispatch, and the release prose says so.
- **The test gates cannot silently shrink** (N274). The KMP common suite now count-checks both `jvmTest` and
  `jsNodeTest`; CI fails when a generated `app/schemas` file is stale; detekt scans `androidTest` as well as
  main and unit tests; and a test guards that every `TestTags` name is used outside its own file. The test
  method-length ceiling is waived in test sources, where the length is the fixture.
- **Crash logs are bounded** (B361). The store wrote one file per crash and never pruned, while every export
  carried all of them; a launch-time crash loop could grow the directory indefinitely. It now keeps the newest
  50 files (named by their timestamp), prunes the rest after each record, and answers `latest()` from the
  filenames without parsing every file.
- **A program edit no longer writes plan rows for a locally hidden movement** (B363). The edit snapshot reads
  only live movements, so a hidden local id looked new; its insert was ignored, but the planned exercise and set
  were still written against it and every plan read filtered them out — invisible and unremovable, while the
  summary claimed they were added. The writer counts actual exercise inserts, filters planned rows to live
  movements, and only writes sets under rows that landed.
- **Re-roling an anchor re-checks the rungs below it** (B365). `updateSet` validated only the edited row, so
  turning a working set into a warm-up was accepted even though a rung below it then had no legal anchor. The
  write now re-runs the rung rule over the layout it would produce and refuses a change that newly breaks a
  rung; an unrelated valid edit still goes through.
- **A restored planned set returns after the row it followed, not after a stale index** (B364). Removing a set
  renumbers the survivors, and a ramp added before the undo moved every index again, so Undo could put the set
  before a warm-up or after its neighbour. A removed block now records the live row above it; the restore inserts
  after that row's current place and falls back to the old count only for rows removed before the column
  existed. Schema 19 adds the nullable `restoreAfterId`.
- **The targeted daily-weight write refuses tomorrow** (B366). `save` refused a day after today, but
  `setDailyWeight` accepted any instant — the bodyweight prompt passes today, so this was an inconsistency
  rather than a reachable write, but a direct caller could store a reading from the future. Both writers now
  share the same check.
- **A cancelled trends collection is not a storage failure** (B367). `observeExerciseTrends` wrapped its flow
  in a `catch` that turned every throwable into a `DataResult.Failure`, including cancellation; leaving the
  screen could therefore report a failed read. The shared `toDataResult` helper rethrows cancellation and maps
  only real failures, and both trends flows use it.

## [2.23] — 2026-11-05 (versionCode 44)

### Fixed

- **The batch's KDoc and decisions match the code** (B381). B338's weight doc had been left above
  `requirePlausibleValues`, leaving `requireStatedWeight` undocumented; the new text wrongly said tape feeds a
  derived fat mass. The KDoc is back on its function, the tape sentence says what tape does, the B349 decision
  says "an editor whose dialog survives" (B376 fixed the hosts) and the B353 decision no longer claims every
  raw top-bar title is a heading (B369 later closed the remaining bars). The trailing blank line in ProgramMappers
  is gone.
- **The CI, toolchain and privacy prose matches the code** (N280). The workflow header said two jobs and
  "always run" after the docs job existed and pushes stopped being a trigger; the README's CI task list omitted
  `:shared:detekt`; `.editorconfig` carried an inline comment the format does not parse; build tools were
  requested by CI but not pinned in the build; the privacy text still mentioned progress photos and called the
  export the only path off the device; and the docs test credited a removed script. All are corrected, and
  `DocsConsistencyTest` now guards the job count, the README task list and the release wording.
- **The release instructions say which Android API each run covers** (N271). `RELEASING.md` called the
  dispatch run "the shipping API"; it runs 36, one below the target 37, because no `default`/`aosp_atd` 37 image
  exists. The nightly is 34 and Robolectric is 35; minimum API 26 has no CI runtime, so the release now records
  whether it was manually tried.
- **The hardening batch's UI promises have tests** (B377). The refusal path of history's set editor now proves
  the dialog and its typed value stay, cancelling a block's skip writes nothing, and rotation tests exercise the
  history editor, the planned-set dialog and the measurement edit form rather than only their savers.
- **The editors that survived a rotation now keep their hosts too** (B376). B349 made drafts saveable, but
  history’s open set was a data class in plain `remember` (a rotation closed it), the template planned-set
  dialog’s draft was plain `remember` behind a saveable host, and the measurement edit form’s row was plain
  `remember`. Each host now saves an id and derives the row, and the planned set has a saver tested field by
  field.
- **"Back up now" is single-flight and respects the switch** (B380). The button had no busy state, so repeated
  taps queued a copy per tap on the mutex, and `runNow` wrote whenever a folder existed even with the switch
  off. The runner now refuses a disabled backup, the ViewModel exposes a running flag, and the button is
  disabled and says "Backing up…" while a copy is in flight.
- **A failed clear puts the automatic backup switch back** (B378). "Delete everything" disables the schedule
  before touching the rows; if the clear then failed, the data was still present and the scheduled backup
  stayed silently off. The previous switch is restored on failure, and the clear's own error is still the one
  reported.
- **Export no longer holds the database transaction while reading crash logs** (B379). B346 put every export
  read in one snapshot, but that also held the transaction open while `CrashLogStore.all()` listed and parsed
  a file per crash. The logs are diagnostics, not training data; the database snapshot now closes before they
  are read.
- **The restore preview and summary agree about what becomes visible** (B348). The summary counted a
  session exercise, joint, soreness row or planned set whenever its own `deletedAt` was null, even when the
  session, exercise or template it is drawn through stayed hidden. It also let a file row this device already
  held hidden reserve its day during the insert step, blocking a second live row for that day that the preview
  promised. The summary now counts only rows with a live parent after the merge, and the preview models the
  import's insert-first order. The instrumented fixture hides a session while leaving its exercise and set
  live, and the JVM test uses two live rows on one day.
- **Automatic backup verifies off the main thread** (B375). The read-back introduced by B362 decoded a full
  database in the caller's context; the due run starts from `MainActivity`'s `lifecycleScope` and "Back up now"
  from `viewModelScope`, so a large history could jank or ANR startup. The read, decode and validation now run
  on IO.
- **A backup made before the value limits can still be restored** (B374). B342's validator assumed every
  writer enforced its ceilings, but the exercise and template rest writers, and the planned rep/hold writers,
  did not — and a pre-B359 database can hold a 183% body fat or a 9999 cm tape row. A backup file now carries
  `limitsVersion`: a current file is validated strictly, while an older file is restored as-is and the preview
  says values outside today's ranges will travel; refusing it would lose the only copy. Automatic backup's
  read-back now runs the validator too, instead of calling a file "written" after a bare decode. Exercise,
  template and planned-set writers now share the same rest, rep and hold ceilings as the validator.
- **A set's load and rep count have ceilings at the write boundary** (B360). The editor's parser kept the
  screen safe, but `updateSet`/`logSet` only floored weights and reps: a repository caller or a later import
  could store a load above `Weight.MAX_GRAMS` or a rep count no human performs, and the row would then be
  refused by the backup validator. The boundary now refuses an oversized weight, assistance, bodyweight or
  rep count, with the same `MAX_REPS` the validator reads. The instrumented test writes each refusal and
  asserts no row was added or changed.
- **The export/import ViewModel has its own tests** (N273). `DataTransferViewModel` was the one place that
  decides what an export, a confirmed import, a cancelled one and a failed clear become on screen, and no test
  referenced it. `DocumentIo` is now an interface with the SAF implementation behind it, so the orchestration is
  tested on the JVM with fake document and backup ports: ready/failed export, written/storage-failed file,
  confirmed/cancelled/refused import, unreadable document, pending-import clearing, clear success/failure and
  outcome consumption.
- **The workspace env script leaves a CI Gradle cache alone** (N268). `tools/android-env.sh` set
  `GRADLE_USER_HOME` into the checkout unconditionally, so a CI job that restored a cache with `setup-gradle`
  bypassed it and every build was cold — while the README and workflow header said the script is a no-op
  without `.toolchain/`. It now sets the workspace home only when the caller has not set one and `.toolchain/`
  exists, which is the case the script exists for.
- **Automatic backup has a lifecycle** (B362). Changing folders left the old tree's persisted grant alive, kept
  the record of a successful copy from the *old* folder (so a repaired backup could wait a full period), and
  offered no way to ask for one after fixing a folder. The picker releases the previous grant once the new one
  is taken, storing a different folder clears the last-success/last-attempt/failure state so the new folder is
  due, and Settings has a "Back up now" button on the same writer. A copy is also read back and decoded before
  its success is recorded: a stream that closed is not proof the provider committed, and "last backup" now means
  a restorable file.
- **A block's Skip asks before it writes** (B356). The one-tap action advances a finite program past a session
  permanently, and there is no un-skip, so it now opens a confirmation naming the session; cancelling writes
  nothing. The test proves the first tap does not call the write and the confirmation does.
- **Switches and section headings are readable to a screen reader** (B353). The settings and program-editor
  switches had their label in a sibling `Text`, so TalkBack said "On, switch"; `SectionHeader` and
  `TopBarTitle` were plain text, so no long screen could be navigated by heading. The switches now carry their
  label as a content description, both title components carry `heading()`, and the settings and component tests
  pin both.
- **A planned set's answer names the set it wrote** (B352). The template editor kept a screen-global "a write
  succeeded" flag, so a write finishing on block A could close the dialog just opened on block B. The outcome
  now carries the set id (or the new-set sentinel), the effect compares it with the open dialog, and the test
  sets another block's id to prove it does not close.
- **A failed stall read is not "the plan is moving"** (B351). `PlanStallFinder` turned a failed trends read into
  an empty session list, so a storage fault made the program editor and the week review say nothing had
  stalled. It now returns a `DataResult`; both callers show the read's error instead of inventing a verdict, and
  `DataError` gained the one conversion that lets a nested result stop a `dataResultOf` block without losing
  whether it was Invalid, NotFound or Storage.
- **History's set editor closes on the write's answer, not the tap** (B350). It called `onUpdateSet` and then
  dismissed unconditionally, so a refused correction — a rung boundary, an invalid load — closed the dialog and
  lost what was typed, the inverse of the rule the active workout enforces. The history ViewModel now exposes
  `Written`/`Refused` and the dialog closes only on its own success; the test covers both answers.
- **A rotation keeps what was typed in the editors** (B349). The measurement form's `adding` flag was saveable
  while its numbers and picked day were plain `remember`, so a half-filled record came back blank; the set
  editor's draft was plain `remember` although its host kept the dialog open, and the exercise editor had the
  same gap. Each draft now has a saver keyed to the row being edited, and the set-draft round trip has a JVM
  test.
- **The movement-merge memory travels in the backup** (B347). `retired_movements` records which id a merge
  replaced and with what, so a program document exported before the merge resolves to the survivor instead of
  recreating the duplicate. It was absent from the file, so a restore could bring the twin back. The defaulted
  collection now exports and restores with the other context tables and is validated like them.
- **A backup is written from one snapshot, and its import parses off the main thread** (B346). Export read
  roughly eighteen tables through independent DAO calls, so a set logged between two of them could be written
  without its parent; the file then failed the foreign key on import and the restore rolled back — the app's
  only escape hatch was unrestorable. The reads are now one `database.withTransaction`, and `visibleSetIds` is
  read inside the import transaction. Import also decodes, shapes and validates the file on IO rather than the
  caller's thread, as export and preview already did.
- **The multi-write paths are one transaction** (B345). `rateExercise` wrote the muscle rating, hid the old
  joint list and inserted the new one with no transaction, so a failed insert lost the ratings the lifter had;
  `deleteSession` could leave a live session whose exercises were all hidden, and `finishSession`,
  `finishExercise` and `removeExercise` had the same half-written shape. Each is now one
  `database.withTransaction`, and an instrumented trigger test proves a failed joint insert rolls the rating
  and the old list back.
- **The week in review counts each session in its own zone** (B344). `weekTotals` read every session's day in the
  reader's zone, so a workout performed abroad near a week boundary could be counted in the wrong week and its
  totals. It now uses `zoneIdOrNull() ?: zone`, the rule history and adherence already read.
- **"Delete everything" turns the automatic backup off first** (B343). The clear emptied the database but left
  the schedule enabled and the folder untouched, so the next due runs wrote almost-empty copies and the prune
  kept only the newest five — five periods later the pre-clear full backups were gone, while the dialog said an
  export was the only thing that could survive. The switch is now turned off before the rows go, a failed switch
  refuses the clear, and the dialog says the folder copies already there are left alone.
- **A body percentage and a tape length have a ceiling** (B359). The form accepted any non-negative number, so a
  typed 183 for 18.3% became a 183% reading and a tape site could be 9999 cm; the derived fat or muscle mass could
  then exceed the body it came from. Percentages stop at 100%, a tape site at 500 cm, the field says why, and the
  save is refused while a typed value is outside the range. The repository applies the same rule, so a backup or a
  later caller cannot store one either.
- **A backup's values are checked before any of it is merged** (B342). The import writes decoded rows straight
  to entities, so a hand-edited or foreign file could carry a negative load, a held set with reps, RPE 99, a
  5000% body fat, a 9999 cm tape reading, an out-of-range zone offset or a week outside the calendar — values no
  write boundary accepts. A decode-time validation pass now names the first bad row, refuses the file before
  the transaction, and the import preview lists the problems with Merge disabled.
- **A stored zone offset outside ±18 h cannot take a program screen down** (B341). The total conversion
  B282 added for history was not used by the three program/adherence mappers, which still called
  `ZoneOffset.ofTotalSeconds` directly. One imported row with an out-of-range `zoneOffsetMinutes` could
  therefore throw inside `observeProgramRun`/`observeSequenceSchedule` — flows with no `catch` — when a
  program was opened or home read a block. Every reader now goes through one `storedZoneOrNull`/`storedZoneOrFallback`,
  which range-checks in a `Long` before converting.
- **A second successful edit of the same set closes its editor** (B340). The answer was a sticky
  `StateFlow`; after one success it held `Written(setId)` forever, so a repeat edit wrote the same value,
  the flow conflated it, and the editor stayed open with no feedback. A new edit now clears the previous
  answer before it writes, so the flow goes Written → null → Written and the second success emits; the
  editor's own `saving` flag survives a rotation, so a write that lands across one still closes it.
- **A drop-set opener takes only its own run** (B339). Removing the first rung of a drop or cluster run
  soft-deleted every later set with the same role, so a plan holding two ladders separated by a normal set
  lost both when the first was removed; the undo restored them only until the snackbar went. The removal now
  walks the contiguous same-role run — the same definition `runAt` reads — and renumbers the survivors.

## [2.22] — 2026-11-04 (versionCode 43)

### Added

- **A workout's day can be corrected** (N266). A session's start is stamped when the app is opened, so a workout
  done without the phone — or one written down the next morning — landed on the day it was entered rather than
  the day it happened, and that day is what the month grid, the week in review and the adherence record read.
  The ⋮ on a past workout now offers *Change date*: a calendar that opens on the day the session has and stops
  at today, and the session keeps its hour of day and its length, because the start and the finish move
  together. A day whose session would end in the future is refused with a sentence — the rule a measurement
  already holds — rather than becoming a record of something that has not happened.
- **The body's percentages read as the mass they describe** (N265). Weight, body fat % and muscle % were three
  separate series, so the app could say the scale moved but never how much of it was fat and how much was
  muscle — the question the weight goal, its rate and the energy statement all exist for. *Fat mass* and
  *muscle mass* are series of their own now: `weight × percentage` from the day that stated both, charted,
  averaged and trended like every other, in kilograms. The name carries its input ("Fat mass (from body fat %)"),
  and a day missing either number is not a reading rather than a row of zeroes. Nothing is stored: the
  derivation is the row's own arithmetic, so a backup, a goal and the chart all read the same days.

### Changed

- **A corrected workout's day is announced** (N267). The *Change date* write landed silently: the header's date
  moved and nothing said so, though a date is the whole of what that write does. A snackbar now names the day —
  "Moved to 26 September" — and is taken once read, so the correction is confirmed to the lifter and announced
  to a screen reader rather than left to be noticed.
- **A program table's repeated movement becomes one planned exercise** (N264). A table that said 3 × 8 at 100 kg
  and then 2 × 10 at 90 kg for one movement imported as two plan entries, though a planned exercise already
  holds a target per set. Adjacent rows with the same rest, RPE and note are now one exercise whose sets carry
  each row's prescription, in row order; rows that differ in those three stay two exercises and the page names
  the rows and the setting, because an exercise holds one of each.

### Fixed

- **A weight of zero is refused at the boundary, not only in the form** (B338). A typed zero never reaches the
  store through the daily form — it states no weight — but `save` itself accepted any `weightGrams`, while the
  day's targeted `setDailyWeight` already refused a non-positive one. Both writes now ask one rule, so a zero
  that arrives by another road (a backup, a later caller) is turned away instead of being stored and then
  ignored by every reader in turn. `statedBodyWeightGrams` and `statesSomething` also gained the domain test the
  rule never had.
- **A refused day correction says which refusal it is** (B337). One message — "That day has not happened yet." —
  covered two different refusals: a session still running, and a day whose session would end in the future. The
  second is reachable through the calendar's own bound, since it stops at today: at 09:00, yesterday's 18:00
  session can be moved to today, where the day has begun and 18:00 has not. The domain now answers with the
  reason, and the refusal reads "That would end the workout in the future."; a running session gets its own
  sentence ("Finish the workout before changing its day.") for the day a screen starts opening one.
- **A zero weight is not a weigh-in** (B336). The daily form accepted a typed "0" as a body weight, because the
  parser must accept it as a *load* — a bodyweight set adds nothing — and a nought states something. One such
  row was fitted like any other: it dragged the weight trend by about the body weight across the window and
  could make the unsolicited weigh-in verdict say something wild, and the newest weight on record became 0 kg
  for every bodyweight set that loads one. A zero is now told apart from a weight once, where a body weight is
  read: the form states no weight for it, the series and the derived masses ignore a stored one, and
  `latestWeight` skips it.
- **A maintenance weigh-in quotes its drift at a week's pace** (B335). The corridor verdict turned the fitted
  weight's distance outside the ±1 kg band into a bare 7,700 kcal a kilogram, so 390 g of water — an ordinary
  morning — read as "About 3,003 kcal a day more than you are eating now" on the measurements screen and again
  under the chart. The verdict is a *level* judgment fed into a *rate* sentence, and the level never met the
  week that sentence divides by. Both branches of the energy statement now share one conversion, so the
  corridor figure is what a rate gap of that size would quote: about 430 kcal a day for the same 390 g.
- **A merge with no finished history says so** (N262). The confirmation read "Moved 0 sessions and 0 plans"
  when every session the source held was deleted or still open — the same sentence it gave a movement with no
  history at all — so it now states that no finished session moved, and never prints a zero count.
- **A set the history cannot draw is no longer promised** (N261). The restore preview and the import's summary
  counted a live set whose session exercise or session the file keeps hidden — a set written but shown nowhere.
  Both now require the set, the exercise and the session to be live after the merge.

## [2.21] — 2026-11-02 (versionCode 42)

### Changed

- **The measurement keyboard's accept key moves to the next field** (N254). The decimal fields left the IME
  action at Done, so every number ended by closing the keyboard — a tape day meant reopening it seven times.
  Each field now says Next and moves focus down the form (weight → body fat → muscle; neck → … → calf), scrolling
  the next field into view. The last field in each form keeps Done, and muscle does not move into the
  sore-muscle editor.
- **The combined gate stops the emulator first** (N253). `lintAnalyzeDebug*` has failed intermittently with no
  findings whenever a booted emulator competes with the Gradle daemons for this sandbox's memory. `tools/gate.sh`
  now runs the same task set as CI after stopping attached emulators — never a physical phone — with
  `--keep-emulator` as the opt-out, and the README's flakiness section points at it.
- **The week in review's orchestration is tested** (N252). The ViewModel now reads its week through one
  `WeeklyReviewRepository` facade instead of four repositories, and a ViewModel test covers the seven-day loop,
  the two totals, the plan, the gains and the stall — plus a failed day's read and its retry. The domain math
  and the screen were already covered; this closes the glue between them.
- **The week says which lifts moved** (N251). The review named the week's plan and its stall but not the lifts
  themselves. *What moved* lists the movements trained for the first time and the ones whose heaviest set beat
  their best before the week, with both numbers where both exist; a bodyweight first training appears as itself
  rather than inventing a weight, and a movement only ever trained at bodyweight shows its new number without a
  "was 0 kg" (B332). It is one read over the sets, and a repeat is not progress. Only the roles that record
  effort count, so a heavy warm-up cannot manufacture a gain — the same rule the records use (B331). The week's
  volume names its unit, and a plan with no weekday schedule says so once rather than twice (N256).
- **A failed housekeeping pass opens Diagnostics** (N250). The B324 notice can now take the lifter to the
  recorded failure — its class, its frames and the last pass — instead of offering only retry and later. The
  notice dismisses as it opens the screen, so two dialogs never stack over one failure.
- **A merge says what it did** (N249). The survivor picker now shows each candidate's finished-session count and
  when it was last trained, so the choice is between histories rather than names. Once the merge lands, a
  confirmation says how many sessions and plans moved and into which movement — the screen used to pop back with
  no evidence at all. The counts are the picker's own reads (B333): finished sessions, and live plans — the
  history the library shows rather than every row the write re-points.
- **The restore preview says what will change** (N248). N246's sheet answered what the file holds; it now also
  answers what the merge would do — for sessions, sets, measurements and movements, how many are already here,
  how many would come back from a delete, and how many are new — from a read-only inventory of both sides, with
  no writes. A measurement whose day is already recorded counts as here, because that is what the merge does
  with it. Only rows the merge makes live are counted (B330), so a row the file itself records as deleted is
  carried across hidden rather than promised, and the import's own summary counts by the same rule afterwards.

### Fixed

- **A block plan appears in the week in review** (B329). The review read planned versus done only from the
  weekday adherence record, so an active **block** — a sequence program, whose sessions are taken in order —
  produced no planned occurrences, and the screen said no program was being followed. The review now reads the
  followed blocks and shows each one's progress ("day 3 of 9", or complete), says that a plan without weekdays
  has no weekday schedule, and keeps the "nothing followed" sentence for the case where it is true.
- **A failed week read says so** (N255). The review swallowed a failed read of the followed programs and drew
  "No program is being followed" — a claim the read never made. It now reports the failure like its other reads,
  with the same retry, and the week's lift read honours the live-library rule its own comment promised.

## [2.20] — 2026-10-31 (versionCode 41)

### Added

- **A week in review** (N247). The app could say what happened in a month and what a lift has done, but not what
  the week itself did. A row at the foot of Home opens a screen that reads the same adherence record the month
  grid does: the scheduled sessions done, the week's sessions, sets and volume beside last week's, each planned
  day's outcome, and the first plan whose prescription has stopped moving — through the editor's own stall rule,
  now shared as `PlanStallFinder` rather than copied.
- **A backup is previewed before it is merged** (N246). *Import data* read the file and merged it at once; what it
  held was never shown. The file is decoded first now, and a sheet says how many sessions, sets, measurements and
  movements it carries and that nothing on the device is overwritten, before the merge. A file that cannot be
  read or decoded still says so at once.
- **Merge movements** (N245). N238's automatic repair deliberately leaves a row the lifter configured alone, and
  the only way to settle a duplicate was to delete one row and its history with it. A movement's overflow now
  offers *Merge into another movement…*: choose the survivor, and the sessions and plans move, the source's own
  settings fill the survivor's gaps, the retired id is recorded and the row is removed — the deliberate twin of
  the repair, with the cost stated before the confirm and a search over the library to choose.
- **Diagnostics** (N244). Crashes and failed housekeeping passes were written to disk with no way to read them,
  so a report cost a backup and a reproduction. Settings → Support → Diagnostics shows the build, the last crash
  and the last failed pass, with **Copy details** — frames included, never a message that could carry a value —
  and a retry for a failed pass. It is the local-only replacement for a crash reporter, reached from Settings
  rather than a sixth tab because it is about this device's records.

### Fixed

- **A failed housekeeping pass no longer takes the app down** (B324). The seed's repairs and the goals move ran
  straight in the database-open callback, so one data-dependent throw left the app crashing on its first screen
  until another build arrived — which is what 2.19 did on a store whose workouts were all intact. The pass is
  caught, recorded and said once on the shell with a retry; the store is left as the pass's transaction left it.
- **A program document is checked where it is opened** (B328). The import merges a document's rows straight
  into the store, bypassing the template write boundary, so a hand-edited set that named both reps and a hold —
  or a hold for no time — was written and only found later. A load and a copy now run the shared validator's two
  set rules before the merge. The problems that are about this device (a movement whose exercise is missing, a
  dangling slot) stay the merge's to drop, which is what the import's summary already reports.
- **The seed's flags reach a row the lifter edited for another reason** (B327). The repair inferred "the seed
  wrote this" from `updatedAt == createdAt`, so a cue or rest edit on a seeded Pull-Up or Plank blocked the flag
  raise and the row kept the old seeder's zero — the bug the repair exists for. A nullable `seedFlagsAt` records
  who wrote them: the seed stamps its inserts and its one-time raise, the editor stamps a lifter's flag change,
  and the repair raises only an unmarked row, with `MAX` so a flag the lifter raised is never lowered. The
  marker travels in the backup, so a restore keeps the distinction.
- **The backup ceiling moves for a plan's hold** (B326). N242's plan hold travels in a backup as
  `targetDurationSeconds`, and the schema stayed at 7, so a build that predates the hold accepted a new file and
  silently dropped the prescription. It is 8 now: a v7 file still reads, and a v7 build refuses a plan-hold file
  instead of reading it as a counted set. The helper's own writer stays at the floor (B288), so the backups it
  writes still reach every supported build.
- **The upgrade path's tests run the app's own housekeeping** (B325). The migration-chain test opened Room
  without the seeder callback, so every upgrade validated the schema and never the repairs; it now runs the same
  uncaught pass a device runs. The merge repair gains the database-level shape 2.19 crashed on: a seeded row, an
  import's duplicate under its name, a ruled source, and a session and plan naming it.

## [2.19.1] — 2026-10-30 (versionCode 40)

### Fixed

- **An upgrade no longer crashes when an imported duplicate shares a ruling's survivor name** (B323). The merge
  read its rows by name with "last wins", so a ruling could resolve its survivor to an import's bare duplicate —
  a row the mechanical rule deletes in the same pass. The repair then re-pointed that movement's sessions and
  plans onto the deleted row and the database refused the write, crashing the app on the first screen after the
  update. A ruling now prefers the seed's own row, and every survivor is followed to the row that survives the
  whole pass, so no pair can target a row another pair deletes. A store that already hit the crash is intact:
  the seed's writes are one transaction, so the failed pass left nothing behind and the fixed build repairs it
  on the next open.

## [2.19] — 2026-10-30 (versionCode 39)

### Added

- **A refused program load can arrive under a name of its own** (N243). A program document whose id is already
  here carrying a *different* plan could only be refused: the merge is insert-only and never edits a program, so
  the lifter's ways out were renaming the program already on the device or editing the file by hand. The load now
  stops at a question instead — a name the list does not hold, offered as "Push Pull Legs (2)" and editable, with
  a name another program holds refused while the lifter is looking at the field. Confirming writes a **copy**: the
  plan as the document describes it, with an id of its own for the program and new ids for its workouts, planned
  exercises and sets, because a copy that shared its days with the original would not be a separate program —
  editing one day would rewrite both, and a document exported before the copy would then be refused as stale. The
  movements keep their library ids, which name rows rather than copying them.

- **The lifter's own movements join the seeded library** (N239). Twenty-seven rows this library trained — the ones
  the seed never shipped and that N238's merge does not take away — were **bare**: no muscle, no equipment, no
  pattern, so they were not found by "barbell", did not roll into a family's muscle total and could not be sorted
  among their siblings. Each now states its equipment and is filed under a family, **under the id it already has**,
  so no history moved: the id was the link. They ship with the seed too, which is what makes a fresh install and
  this device read the same library. The run needed one new family — *Upright Row*, four implements of one lift
  that had no head to hold them — and it ships with them rather than before they exist. A repair writes the
  taxonomy onto a row that states none, guarded by the same shape rule the merge reads, so a movement a lifter has
  filled in is theirs; the generated seed catalogue in `docs/` is regenerated with it.

- **A movement the library holds twice is merged** (N238, schema 16). A program document that names a lift the
  device does not have creates a movement of its own, so loading one leaves a second *Back Squat* beside the seeded
  one with the history split across the two — and the same movement can be two rows under two of the author's names
  (a *pec deck* and a *machine fly*). Both are settled by one write: the mechanical duplicates are recognised by
  **shape** — a seeded movement's name, no taxonomy, no family, which nothing an edit produces — and the ruled ones
  by the nineteen lines the roadmap's table states. A merge re-points the session's and the plan's rows onto the
  survivor, so the sets, their loads and their records are untouched, then **deletes** the merged row rather than
  soft-deleting it: after the re-point it holds nothing. The retired id is remembered, so a document exported
  before the merge joins the survivor instead of creating the twin again, and the repair runs where the seed runs —
  so an old backup is re-merged rather than left as a duplicate. Idempotent: a store with nothing to merge writes
  nothing.

- **Three misses on one plan suggest a deload** (N237). The app could already say what each set missed and why, and
  said nothing about the pattern. For one plan, the sessions are taken in order and each prescribed set is paired
  with the session's own, so a plan whose *second* set is always the one that fails says that rather than blaming
  the exercise. **Three sessions in which the same measurable kind repeats** is a stall, and the program's screen
  suggests a deload with the creator it already has. Only the kinds the rule can measure count — short reps, over
  the target effort, under the plan's load, a hold shorter than prescribed — because the offer states one reason by
  precedence and counting the *reported* one would let "over the target" silently become "short" between two
  sessions failing the same way. `NOT_DONE` is absence, not failure: a set nobody logged cannot start or break a
  streak. It only suggests, and nothing is written.

- **A plan can prescribe a hold, and a hold can progress** (N242, schema 15, program format 7). A timed set already recorded seconds
  and wrote no reps, but a plan prescribed **reps**: a hold inside a plan ignored its target, a session saved as a
  plan wrote no rep target at all, and the next-step question answered a hold with "a hold is not measured in reps",
  so a lifter who trains carries and planks had a logged history and no prescription. A plan's set now names an
  optional **hold** beside its reps — one or the other and never both, which the write boundary refuses — the
  session's prefill opens a planned 45-second carry on 45, and the offer gains a **seconds** direction moved by the
  hold's own step, under the same effort gate as the other two. A hold earns seconds or the set earns reps, never
  both, which is the exclusivity the rep and weight directions already have. The plan editor's sentence states it,
  the program document carries it (a document describes a plan), and a deload that copies a plan keeps it.

- **A step that was offered and not taken is recorded** (N236, schema 14). *Not now* dropped the question and
  wrote nothing, so a week later History could not say a step was there to take — and it cannot be recomputed,
  because the offer is frozen from the plan as it stood and the plan has moved on since. The session exercise now
  records the directions it declined, written the moment the lifter declines, and both the workout's review and
  History's detail state it as *step offered, not taken*. **A declined step is not a miss**: the sets failed
  nothing, the lifter declined the answer, which is why the deload rule counts the work rather than this column.

- **A movement can answer *Done* its own way** (N235, schema 13). The progression mode was one device preference
  for the whole app, so a 5/3/1 squat and a movement being gently worked back were told the same thing. A movement
  now has its own answer — *App default*, *Ask*, *Apply at Done* or *Off* — drawn in its editor as a four-way
  choice, while the settings control keeps its three and says it is the default. It is stored on the movement
  rather than in the settings because it **decides what the app writes into a plan**, and this project's rule is
  that a setting is a device preference while a metric target is training data: a restore must not silently return
  a movement to *Ask*. The Done flow resolves it in the one place it reads the mode, and the plan editor's sentence
  gains a clause when the movement's answer differs from the setting — otherwise it promises a question that will
  not be asked. The backup carries it as a defaulted field, so the transfer format's version does not move, and a
  program document does not carry it, because a document describes a plan while this is the receiving library's
  view of a movement.

- **The workout's ⋮ opens the exercise** (N234, reversing N121). The shared menu already carried an *Open exercise*
  entry that the template editor supplied, and the live workout withheld it on purpose — with a test that asserted
  its absence. The alternative was left unstated: to look at a lift mid-session you switched to Library, found the
  movement, opened it and switched back, a larger interruption than two deliberate taps in an overflow that sits at
  the block's corner, away from the set fields. Opening it **pushes**, so the session's ViewModel, its running rest
  timer and the draft in the next set's fields are untouched and one back tap returns to them.

- **The exercise's own screen says when it was last trained and what its best is** (N233). The screen carried an
  honest apology instead of history. It now has the section: the date of the newest finished session that trained
  the movement, the working sets that session holds, and the best at each rep count — or the longest hold, because
  a timed movement has no rep count to be best at (N220). Both halves come from reads the app already had: the
  prefill's *previous performance* (which now also says when that session was) and the record rule the workout
  screen checks against. No schema change, and the record rule now sees a hold's seconds: a warm-up hold is not a
  record, and a bodyweight carry still has a longest one.

- **The library can be sorted by when a lift was last trained** (N230). Order was alphabetical by family and then
  by movement, and nothing offered another, so the one question the list could not answer was "what have I not
  done". A control names the order it is — *Name* or *Last trained* — and the default stays alphabetical, so a
  lifter who never opens it sees the library they have. Last trained is one new read for the whole library: the
  newest **finished** session naming each movement, because a session opened and abandoned is not training. A
  family takes its most recently trained member's place, a lift never trained sorts last, and a tie falls back to
  the name so the order does not depend on what the database returned. A read that failed is a message rather
  than the page — but it is never shown as "never trained", which would be a claim about the training.

- **Filters narrow the library inside its search** (N231). A row of chips over the list: *All*, *Not trained in 30
  days*, *Bodyweight*, *Timed*, *Unfiled*, each carrying its group's size from the whole library so the number does
  not move while a query is typed. The search applies **inside** the chosen group, because "bench" inside
  *Bodyweight* is the question a lifter actually has, and the two controls narrow one list rather than replacing
  one another. The group applies to movements, so a family is a row when the movements under it matched — a family
  is not bodyweight and is never trained. A chip whose group is empty is not drawn, and a group that empties while
  selected falls back to *All* rather than leaving a blank list under a chosen chip.

- **A movement can be made from the library** (N232). Creation lived in the workout picker alone, on the rule that
  the gap is felt mid-session — but planning a lift you have never trained is the other place it is felt, and there
  the library is the screen in front of you. The library's action is now a menu: a movement, and the family it has
  always made. A search that found nothing offers to create exactly what was typed, so "no exercises match *front
  squat*" is one tap from the movement. The dialog also files it while it is made, because an unfiled movement is
  the shape the library's filters exist to clean up. It reverses B94's rule that creation belongs to the workout
  picker alone.

- **A lift is found by how it is said, not only by its name** (N224). Search was substring containment over the name
  and the taxonomy, so *Barbell Bench Press* answered "bench" and not "bench pr", "bbp" or "pullup" — and the words a
  lifter types are the ones that come out of a session. Three rules now share one normalised query: the name compared
  with its separators removed (so "pullup" and "pull up" are one movement), the initials of its words ("bbp", "cgbp"),
  and an alias table for the words a name cannot carry ("ohp", "rdl", "bent over row"). The aliases live beside the
  search rather than on a row, so nothing is stored per movement and a movement a lifter makes has none.

- **A family says how much of itself a search is showing** (N225). A head's count was the number of children the query
  matched, so a family of six read "1 exercise" beside the one row it found — a claim about the library that the
  library does not support. The row carries the family's own size and the matched count, and the head states both only
  where they differ: "1 of 6 exercises", while a list nothing is narrowing keeps its plain count. The hidden-spot
  detail is the plural's quantity, which is the family's size: "1 of 6 exercises", never "1 of 6 exercise".

- **The next step's question states one shared reason once** (N226). When every prescribed set missed for the same
  cause the dialog repeated the same sentence per row: a plan with no target RPE printed it three times, and one whose
  sets all came up the same two reps short printed that line three times. The question now names the reason above the
  rows, which keep the plan and what was done. Two conditions make the collapsed line true of every set it replaces:
  only a reason about the sets themselves counts — `NOT_DONE`, `NOT_IN_PLAN` and `RUNG_OF_A_GROUP` describe work that
  is missing or extra, so a plan nobody logged is not one refusal — and the number has to agree, because two reps
  short and one are two facts.

- **The exercise states what its plan will do with the set** (N227). The workout block's small print carried the
  taxonomy, the cue and the rest prescription, and nothing about the step the plan's own numbers can earn. It gains a
  line reading the same rule the plan editor prints — the rep below the range's ceiling, the weight at it, or the
  weight alone where the reps are fixed — and a plan that cannot progress says nothing here, because the plan editor
  is where that sentence belongs. It sits with the small print and never on the prefill's reason line, which is where
  the numbers came from rather than the app's opinion of what to do next (N33). The rule moved to the model for this,
  so the session and the plan editor are one function reading one mapping of the same sets.

- **A family a movement joined or left opens once** (N228). The library folds every family on load and remembers the
  folds, so filing a movement from its own editor changed a count on a folded row and nothing else: the one place the
  change happened was the one place it could not be seen. The screen compares each movement's family with the one it
  had on the previous composition and opens what changed — the family joined, the one left, both when a movement
  moves between them. The library arriving is not the library changing, so the first composition opens nothing, and a
  movement that arrived unfiled names no family at all.

- **Plyometric movements** (N241). Seven arrive — box jump, jump squat, broad jump, depth jump, pogo hop, skater bound
  and a medicine-ball throw — as body-loaded movements, so a set prefills as added weight and one at its rep ceiling
  earns nothing rather than a heavier bar it does not load. The movement pattern enum gained `JUMP` for the family to
  state: a family holds one pattern and one primary muscle, and a box jump has an honest claim on the squat pattern
  and on the calves, quads and glutes. The throw states its own taxonomy, because a medicine-ball throw is upper-body
  power and the family's quads would be a fact invented about the movement.

### Changed

- **The seeded library files its movements, and one deadlift means one lift** (N229). Eight of the seed's movements sat
  at the top level, so a fresh install drew a flat alphabetical pile of loose lifts under its families. A face pull is
  rear-delt work and a dip is the compound its family already holds; the knee isolation needed two families, because a
  leg extension is quad work that *Squat* would name wrongly and a leg curl is knee flexion rather than the hinge
  *Deadlift* holds. The push-up stays unfiled on purpose: every press family is a *lift's* family. The plain
  *Deadlift* row goes too — the family is named after the lift, so a movement of that name sat beside it, and the bar
  lift a lifter means is *Conventional Deadlift*. Retiring a name is not deleting a row: a device that logged it keeps
  every set, plan target and program slot, moved onto the survivor, and the plan row it changed moves its own
  timestamp so a document exported before this is refused as stale rather than merged into a plan that changed.

### Fixed

One review pass over this batch — before any of it shipped — found the rows below, and each was
fixed in the same cycle.

- **The program document format moves for the hold** (B322). N242 added a plan set's hold to the document without
  moving the ceiling, so a v6 build accepted a file whose sets mean seconds and dropped the field: the hold arrived
  as a counted set with no reps, which is the wrong meaning the ceiling exists to refuse. The format is 7 now, a
  v6 document still reads, and a v6 build refuses a hold document instead of mistaking it.
- **The page's copy of the shared core is current** (B294). N242's field never reached the generated
  `docs/shared` build, so the build job's status check failed and the helper could not name a hold. The build is
  regenerated, and the gate paragraph names the command that regenerates it instead of implying the fixtures
  command does.
- **A hold can be taken, and the plan keeps it** (B295). N242's seconds offer had no control to take it: the
  question drew reps and load only, the plan and done lines dropped the hold, and the write would have stored
  null over it. A seconds chip, a bulk pick, the answer's branch, the hold in both lines and the duration in the
  write land together — fixing only the control would have made *Done* erase the prescription.
- **The id repair re-files a family's children** (B296). Its statement asked for a row that is its own parent
  and matched nothing, leaving the impostor's children filed under an id that then named a movement, drawn in
  neither the library nor the picker. The clause is gone and the test plants the shape the repair exists for.
- **A backup carries the declined step** (B297). N236's column was not in the backup DTO, so every export
  dropped the one record the app cannot recompute. It and the plan's hold are pinned by codec tests.
- **A merge takes an import's leftover and keeps its settings** (B298). The ruled merges had no shape guard, so
  a movement the lifter configured was deleted on the next open. A ruled source must now be bare, its rest, cue,
  unit, step and answer travel to the survivor, and creation and rename refuse a duplicate name.
- **The seed's repairs stop undoing a lifter's answer** (B299). Turning *Bodyweight* or *Timed* off, or
  unfiling a movement, was re-asserted on every open. The repairs read the row's never-edited marker now, and
  the child re-file and the filing repair no longer write it. A row the lifter has edited is left as it is,
  even where the old seeder wrote no flag: the repair cannot tell an old zero from the lifter's off answer.
- **The retired map records the deadlift** (B300). The seed's static retirement wrote no mapping, so a
  pre-merge document re-minted the twin and a fresh install never had the line. The retirement is recorded on
  every open, idempotently.
- **The load preview reads a retired id as the row it became** (B301). Comparing the raw document made an old
  export of the program on the device look like a different plan and offered a copy. Both paths resolve through
  one helper now.
- **A copy drops planned work whose workout it does not carry** (B302). Its fallback wrote rows into the
  original's workout; the planned work and its sets are dropped instead.
- **A stall is the run still open, paired by class** (B303–B305). The rule kept the longest run it had seen,
  reset a run when a set was simply not logged, and paired by raw position. It reports only a run open at the
  newest session, skips absence, and reads the offer's own by-class pairing.
- **A bodyweight hold keeps its record** (B306). The record read dropped bodyweight rows before the hold rule,
  so a Plank had no longest hold. The rep table still excludes them, because their added weight is not a load.
- **An edit that moves only a hold is planned** (B307). The shared set comparison skipped the duration, so the
  app said the program was updated and wrote nothing. The hold is compared like the reps, and the page build is
  regenerated.
- **The shared validator refuses a hold the app refuses** (B308). A zero-second hold, or a set naming both reps
  and a hold, passed the page's validator. Two problem codes and the two rules close it.
- **A failed decline is said, and a taken step clears it** (B309, B310). The finish cleared the decline's error
  before it could be shown, and accepting a step left *step offered, not taken* behind. The error survives the
  finish, and an acceptance writes the empty value.
- **The library's empty state is the list the body drew** (B311). The state re-derived the list without the
  last-trained data, so *Not trained* could draw a blank page. The body asks its rows.
- **A hold's shortfall is part of the one-reason check** (B312). Two holds short by different amounts collapsed
  into one line stating the first one's number. The hold's measurement now has to agree.
- **The docs state what the code does** (B313–B315). The unreleased changelog has one section per heading and
  one entry per row, the schema story covers 14–16, and DECISIONS records the hard-delete exception with its
  retired-id map and the movement-level answer as training data.
- **The retired map loses what only its writer read** (B316). Four unused DAO methods, an `at` nothing read, an
  unused stall window and duplicate test tags are gone. The `at` is dropped by schema 17, which recreates and
  copies the table because the supported APIs have no `DROP COLUMN`.
- **The history section reads the exercise's own unit** (B317). A pound movement had its history and best in
  kilograms. The one helper every exercise-scoped display uses is the one it calls.
- **The schema and transfer tests check what they claim** (B318). The chain test counts every planted row, not
  only the exercises one; the declined column is written before the ALTER and read back through the DAO; and
  the retired-id resolution has a JVM test.
- **The library's and the seed's tests stop being blind spots** (B319). The ruled table pins its survivors and
  sources against the seed, the empty-group fallback is tested, five aliases the search already answered are
  gone, and the catalog's regeneration note names the right path.
- **The refused load names the program the device holds** (B320). After a rename the question named the file's
  old name. The payload carries the held program's name, the refusal is the field's supporting text, and the
  copy path's name check is read inside its transaction.
- **The instrumented suite ran against the batch** (B321). 433 declared, 433 executed, none skipped, on a
  device — the report it replaced predated the newest test source.

- **A seeded family no longer holds a movement's id, so *Back Extension* exists** (B292). A database written by an
  older seed holds the *category* under an id this seed uses for a movement, and `INSERT OR IGNORE` cannot take a
  taken id — so the movement never arrived and the lift could not be logged at all, while a second family of the same
  name was drawn beside the corrected one. B148's repair tried to move that row aside and asked for one that was still
  its own parent, which is not the shape on disk, so it never fired. It now matches what is actually there and what no
  write path can produce: a row the seed claims for a movement, under that id, of another kind, still carrying that
  name. Its children are re-filed onto the family the seed files that movement under, and the impostor is deleted
  rather than soft-deleted, because a soft-deleted row keeps its id and would block the movement exactly as before.

- **The seed says which movements are bodyweight and which are held** (B293). The seeder's insert wrote ten columns,
  and `isBodyweight` and `isTimed` were not among them, so every seeded movement arrived as an ordinary counted lift:
  a weighted pull-up was recorded, charted and record-checked as its belt alone, and a plank could not be logged as a
  hold. The seed declares both flags now — the twelve bodyweight movements, the assisted pull-up whose machine takes
  weight off, the ab wheel, the three planks and the two carries — and a device that already holds the row is raised
  to the seed's truth and never lowered, so a flag a lifter set stays theirs. A row the lifter has edited for another
  reason is left as it is, the marker B299's rule reads, so an old seeder's missing flag can survive on it. The
  catalog the import helper reads
  carries them too, which is what stops a pull-up resolved from a name arriving as an ordinary lift.

- **The audited taxonomy names the lats and the upper back** (N240). The Row family named upper back and biceps and not
  the lats, which is half of what a row is for, so a program's balance figure counted no lat work for the rows that
  train them most; the Lat Pulldown family was the mirror image, missing the upper back that retracts the shoulder
  blades. Both corrections are written behind the insert, matched on the list the seed shipped before, so a lifter who
  set their own list keeps it — and because a family's muscles are what its members read live, the whole family moves
  and the balance numbers of plans already authored are reshaped.

## [2.18] — 2026-10-29 (versionCode 38)

### Fixed

- **A required action cannot be forgotten, and the dialogs survive a rotation** (B283). Every screen's required
  callbacks lost their empty-lambda defaults: a screen that calls an action the caller never wired used to compile
  into a silent no-op, the B49 failure the rule exists to prevent. Optional slots keep their defaults, and previews
  now pass explicit no-ops, which is what makes them look like the call sites they stand in for. The parameter
  order follows the platform's rule (required actions, then `modifier`, then optional ones), and the workout
  preview's sample state moved to a property so the preview stays inside the function length this project allows.
  The rotation half: the flags that open the set editor, the rating dialog, the note field, the readiness field and
  the bodyweight prompt were plain `remember` state while the fields inside them were `rememberSaveable`, so a
  rotation closed the dialog and threw the draft away; they are saveable now, and the set editor is held by its
  row's id because a `SetRow` is not.

- **A refusal is not a silent no-op, and an editor waits for its answer** (B284). The target dialog's Save was
  always enabled and did nothing at all when the text did not parse, so a typo looked like a dead button; it is
  disabled until the number reads, as the period editor beside it already does. The adherence day read reported its
  failure through the write channel while opening the dialog on an empty occurrence list — a claim that nothing was
  scheduled, when the truth was that the day could not be read; it says so and keeps the dialog closed. And both
  set editors — the workout's and the template editor's — fired their write and dismissed, so a refusal arrived
  after the values were gone and a correction had to be retyped. They close on the write's own answer now, the rule
  the goal editor already followed (B234): a written set closes, a refused one keeps the dialog and the values.

- **No dead weight, and two figures that could lie** (B291). What nothing calls is gone: a test tag with no
  control, an empty slot no caller passes, a plan field written and never read, a transfer outcome carrying a
  message nobody reads, a DAO read that duplicated the one production uses, and a goal-timeline helper only its
  test called. The one-rep estimate is floored at the weight that produced it, because the half-kilo rounding
  could take a sub-step load to zero; `higherIsBetter` is the model's answer for joint pain rather than a patch at
  each call site; the newest-weight read asks for a daily entry, which is what a weigh-in is; and adding a movement
  to a session reads and writes its position in one transaction.

- **The workout screen says what it draws, and the chart keeps its gesture** (B290). A failed write and a new
  record were drawn but never announced, while every other screen routes a failure through a snackbar — a polite
  live region; both are live regions now, and an edit or a delete clears the record banner instead of leaving a
  claim that is no longer true. The chart's gesture loop keyed on the zoom callback while reading the scrub one, so
  a scrub after a range change read a stale chart, or the loop restarted mid-gesture. The measurement fields ask for
  a decimal keyboard for values that are decimal, and the review's verdict is drawn in the label colour rather than
  the fill colour N49 measured below body-text contrast.

- **The docs state facts the code agrees with** (B288). One pass corrected the claims the review found stale: the
  formatting measurement (276 findings across 97 files now that the task's report is formatting-only), the backup
  ceiling (7, not 6), and the migration rule, which named a `MigrationTestHelper` this repository does not carry and
  now names the test that exists. README repeats the Gradle and Kotlin versions it points at the catalog for, and
  they were both behind. The program contract said a document's kind and start are ignored by an edit, which N186
  reversed. The Robolectric pin says what was measured — 36 and 37 fail on this toolchain — instead of "the newest
  it supports", which was not true. And the instrumented transfer test no longer claims the minified release runs.

- **The helper refuses what the app refuses** (B279). The same-list guard compared rows as stored, and the page
  writes `__source`/`__row` onto them, so its signature never matched again and re-dropping a file doubled the
  model instead of refusing it. The shared validator was also weaker than the app's own write boundary: the RPE
  floor was one half-point low, a rung could carry a current rep target, and the three run rules the template
  editor enforces were absent — a value on a set that is not a drop, a value on a later rung, and a drop under
  nothing to take off. Those are codes now, with the app's own sentences on the page. And a document newer than
  the page's core is refused when it is opened, instead of being refused as an edit and silently written as an
  older add.

- **A statistics write and the record count tell the truth** (B281). Two writes on the statistics screen dropped
  their result — a target and the recents row — while their own KDoc said a failure has to be visible; both report
  through the screen's settings-error channel now, which carries every write on that screen rather than only the
  range. And the record count filtered on the *added* weight being positive, so a weighted pull-up counted as a
  record the live announce and `personalRecords` both refuse: it asks `bodyweightGrams IS NULL` on both sides now.

- **A program's version and its export keep their promises** (B287). `keepVersion` read the plan outside the
  transaction its own comment says spans the reads and the copy, so an edit landing between them produced a version
  of a plan that never existed; the reads are inside it now. And the document export carried every slot but only live
  workouts, so a program using a deleted workout exported a document its own validator refuses — and the receiving
  merge dropped the day in silence. A day whose workout is hidden is not exported, which is what the screen shows.

- **The next set's fields take the history when it arrives** (B272). The draft was keyed on the row and its
  set count, and neither changes when the asynchronous previous-performance read returns — so the fields kept
  their 8 × 20 kg fallback while the reason line beside them read "Last time …", and *Log set* wrote the fallback.
  An untouched draft is re-seeded from the suggestion now, and one the lifter has edited is left alone. A read
  that fails is said rather than swallowed, so the fallback is not a silent claim about a lift.

- **The plan review pairs by occurrence and judges the load** (B274). A session may hold the same movement twice,
  and the review keyed performed rows by exercise id, so one row's sets vanished from the comparison while the
  totals counted both — the loss B20 fixed for the name key, still there under the id. It also compared only the
  added weight, which is zero on both sides of an assisted plan, so an assisted review always said *Matched*
  whatever the machine took. One planned row consumes one performed row in order now, the surplus is the
  improvisation it is, and the verdict is the signed load — which also stops the chart drawing a plan line at 0 kg
  beside an assistance series.

- **Three window bugs** (B282). `zoneIdOrNull` promised null and threw outside ±18:00, so one imported session
  with a nonsense offset killed the history flow instead of failing the import. The chart's date labels spanned the
  readings that recorded something while the plot projected every reading, so a series ending in a gap named a day
  that was not where the axis ended. And the next-session line read this week's deload plans for candidate days in
  the next week, so the Sunday of a deload week named the deload it was leaving.

- **A restore cannot refuse or lose a body measurement** (B269). Two defects in one path. The sore rows were
  inserted after the measurements passed a day filter, so a file entry that yielded to a day the device already held
  took its sore rows' foreign key with it and the whole import transaction rolled back — a valid file refused. And a
  file's own soft-deleted entry reserved its day before the live one was reached, so restoring a save/delete/re-enter
  history into an empty store inserted the hidden row and dropped the live one. The sore rows go in only for a
  measurement that is actually there, and only a live row reserves its day.

- **A backup prune cannot take the copy it just wrote** (B285). Files were ranked by their raw names, and a
  collision copy (`…-000-2.json`) sorts *below* the file it collided with, because `-` sorts before `.`. A clock
  moved backwards could therefore name a copy with an older stamp, put it past the five-file mark, and have it
  deleted in the same call that recorded the success. The prune ranks by the stamp and the suffix now, and never
  touches the name the run just wrote.

- **History's *Do it now* starts the missed day** (B271). The missed-day question returns one of two
  shapes — the repeat that was asked for, or the missed day's template — and the history host handled only the
  first, so answering *Do it now* closed the question and started nothing. Both shapes go to their own
  navigation now, through a pure branch the tests assert.

- **A second tap inside a write is not a second row** (B273). *Log set* stays enabled until the write returns, and
  the mutex only orders the turns it is handed, so two taps in one frame wrote two identical sets — the volume, the
  record comparison and the plan progress all counted both. The row is claimed before the write is queued now, and
  the picker's append does the same for the movement it is adding.

- **A rating's target is one scale** (B270). `MetricUnit.RATING` parsed a typed target by doubling it into the
  half-points the tables store an RPE in, while formatting and every series read the same number as a point on the
  1–10 scale. A target of 7 was stored as 14, printed as "14.0" and drawn at 14 on an axis that stops at 10; every
  rating trend was reported at half its slope. The unit is points throughout now, and **schema 12** halves the
  targets already stored that way — only the rating series, because a weight target in grams and a body-fat target
  in tenths must not move. The tests that pinned the old convention now assert the round trip instead.

- **A program document carries the whole movement** (B277). The page's sheet builder copied eleven of the seventeen
  fields the format holds, so a program authored there recreated a weighted pull-up as an ordinary lift, a
  pound-display movement as kilograms, and lost its cue and default rest — B247's bug, on the other host. It copies
  the row whole now, and a page test builds a movement carrying every field and asserts each one survives.

- **The helper's progress chart reads the load, not the added weight** (B278). It filtered and ordered on the added
  weight alone, so a weighted pull-up charted at the belt instead of the lifter plus the belt, and an assisted set
  charted nothing. It uses the app's `loadGrams` rule now — the lifter, plus what was added, less what the machine
  took — and the node suite pins both shapes to the numbers the app would read.

- **The page's browser tests assert the version the core writes** (B280). `docs/tests.html` still expected document
  version 4 after the format reached 5, so the file failed — and no gate ran it, because the docs job runs the node
  runner only. The assertion reads `programFormatVersion()` now, as the node checks already do, so the next bump
  cannot make it stale again; the sheet it checks is the one the node fixture covers, which is the gated copy.

- **A program can carry a failure set** (B276). The shared role enum listed five of the app's six roles, so a
  program whose plan prescribed a failure set could not be exported at all — the encode threw and the lifter was
  told a generic storage failure — and a document naming one was refused as corrupt by both hosts. The plan editor
  offers that role wherever a rung is not the answer, so this was a plan the app could make and the format could not
  write. The document's version moves to 6 with the role and its floor stays at 4 (N185's split: a v5 document still
  means what it says, and a v5 build reading a v6 one would have taken the failure set for an ordinary one). The
  page's editor gains the role, and its own tests read the version from the core rather than spelling a number that
  has now moved once.

- **The gates run what they claim to check** (B289). Five holes, each small and each in a check that exists to
  catch someone else's work. The docs gate read three documents Gradle was never told about, so editing
  `IMPORT-HELPER.md`, the 1.x changelog or the device-loop skill left it UP-TO-DATE. The formatting task loaded the
  Compose ruleset beside the formatting one, so its report carried a finding from the gate and the measurement
  DECISIONS quotes included it; it now has a classpath of its own and the report is formatting findings only.
  `tools/format-changed.py` applied its ImportOrdering exception *after* the changed-line filter, so the exception
  could never fire — detekt anchors that rule at the file's first import, which a change rarely touches — and it
  could read a report the task did not write; it decides imports from the base block now, deletes the report first,
  and fails on a rule name it does not know. `tools/verify-release.py` treated `CI=false` as CI, so the certificate
  check it exists for was skipped, and sorted build-tools names as strings, so `9.0.0` beat `36.0.0`. CI's
  generated-file checks now use `git status` rather than `git diff`, because a diff says nothing about an untracked
  file, and the failure summariser writes the job summary it has always claimed to write.

- **A migration is checked against the schema it ships** (B286). Each migration's test built the tables it touched
  by hand and called the migration object directly, so Room's post-migration validation never ran — a migration
  producing the wrong type, constraint or index would pass there and refuse to open on the first device after an
  upgrade, with no destructive fallback. `MigrationSchemaTest` builds each old store from its exported JSON, puts a
  row in every table, runs the whole chain and lets Room validate the result; a no-op 10 → 11 is refused, which is
  the proof that validation is live rather than assumed. The chain itself is one `ALL_MIGRATIONS` list now, and
  `AllMigrationsTest` asserts it is contiguous from 1 to the newest exported schema, so a forgotten migration is a
  red test rather than `A migration from 11 to 12 was required but not found` on every upgrade. Schema 10 is the one
  version the harness does not upgrade: it was current only while two changes shared an unreleased cycle, its
  `createAllTables` lacked a default that `MIGRATION_9_10` adds (B240), and no store at 10 ever left the repository.

- **The unit suite proves what it ran** (B268). The plan-side superset tests were local functions: a missing
  closing brace put both `@Test` methods inside the test above them, which compiles, is invisible to JUnit and
  meant they had never executed since the change that added them. Both run now, and the one written against the
  pre-B27 two-write pairing was corrected to the single write B27 shipped — a stale expectation the dead test had
  hidden. Nothing compared the JVM suite's declared tests with its result XML; the check existed for the
  instrumented job only, so it was generalised: `tools/ci-check-tests.py` reads both suites, and a `@Test` that
  sits inside a function rather than at its class's own body depth is a failure rather than a silent omission.

- **A green suite now has to prove it was complete** (B275). The instrumented count read `tests` alone, so a
  suite whose cases were all skipped still reported every test executed; it compared one grand total, so an old
  report could supply the number for a class that never ran; and its "replayed report" guard compared the XML
  against the top-level test directory's mtime, which a content edit never changes. The check now reads
  `skipped`, compares class by class, and takes the newest test source's mtime.

- **A dropped table is its own program** (B266). A program table's ids were a slug of the program's *name*, so a
  second, different spreadsheet that happened to say *Push Pull Legs* carried the first one's `pgm_…` id — the app
  answered *That program is already here.* and added nothing — and every table without a `Program` column collided
  on *My program*. The page seeds a table's ids with **the file it came from** as well as the name now: two
  spreadsheets are two programs, and re-dropping the same file is still a no-op. The cost is stated rather than
  hidden: renaming the file, or *Save as* under a new name, makes a second program. A **pasted** table has no file
  to name it, so its ids are exactly what they were — every program imported from a paste keeps its id — and a
  paste whose program name is already on the device is still answered by the app (B267).

- **A name taken by another plan is said, not called "already here"** (B267). The load's idempotent sentence was
  decided by the counts alone, and an id that is already here has two causes: the same document loaded twice, or a
  different document the seed happened to give the same id — a pasted table's id is a slug of its program name, so a
  second table that also says *Push Pull Legs* carries the first one's id. The second case answered *That program is
  already here.* about a program the device had never seen. The merge compares the document's planned movements —
  day, movement and place — with the plan it already holds under that id, and when they differ the card says *A
  different plan is already here under that name, so nothing was added.* The load still writes nothing either way
  (B180): what changed is only which true sentence it ends with. Loads, rep ranges, rests and notes are not part of
  the comparison, because the import would not have merged them over a live program either.

## [2.17] — 2026-10-27 (versionCode 37)

### Changed

- **The statistics page says what the series means before it lists what it is** (N221). The average and the trend
  lived inside the readings disclosure, so the one screen that exists to say what a series means hid that answer
  behind the rows it summarises — with the target rate below the fold those rows lived in. They are drawn under the
  figure now, Average then Trend, and the metric's target follows them: *Target rate* for weight, *Target* for a
  metric with no rate. The window totals keep their place after the figure and move above the readings, so the page
  ends on its evidence, and the disclosure states whether it is open — its label carries the count and its icon the
  direction, and TalkBack reads neither.

- **The averaging window shares a row with Expand** (N222). *Average of last: N* and *Expand* were two rows under
  the dates for two controls that both decide how much of the figure is read; they share the line, so the card
  reads figure, dates, actions.

- **Tapping the tab you are in shows that tab's front page** (N223). Selecting a different tab still restores it —
  the exercise you looked up, the workout you opened, the metric you were comparing — but the tab already showing
  now returns to its root, keeping its own state: the thing the bar's button never did. At the root the tap does
  nothing, and always-reset was not taken: it would drop the Library search and the Statistics selection with the
  rest of the tab.

### Fixed

- **A plan imported as a document starts on the right set** (B257). The import helper numbered a program
  table's planned sets from 1 while the app keeps them from 0, and the workout finds a plan's row by how
  many sets are logged — so a program loaded from the helper opened its first workout with the first set's
  target missing (no *Plan* line, the fields on history's fallback or the default) and every later set
  wearing the row above it: a ramp prescribed the load of the set before, a plan opening with a warm-up
  armed its first set as work, and its last row was never used. A plan is now read by its **order**, the
  place B72 already gave it, so a set is prefilled from the row that is actually next. The helper writes the
  app's indices now, and an already-imported plan reads correctly as it stands — nothing is renumbered
  under the lifter.

- **The next step is earned from the load actually lifted** (B258). *Done* judged a set on its reps and its
  effort and never read the weight, so a set answered at a lighter bar than the plan named was told to add
  weight — on top of a prescription it had not loaded — and a set done *above* the plan was offered a step
  below what it had just lifted (140 kg beaten by 150 offered 142.5). A set performed lighter than the plan
  now earns nothing and says how much lighter; at or above it, the step is the plan's next step above both,
  so 150 against a 140 plan becomes 152.5. A set that states assistance is not compared — the machine's help
  is a different quantity — and bodyweight plans, holds, warm-ups and rungs are unchanged.

- **The figure's scale reads along it, not across its top** (B259). The axis gutter asked for `fillMaxHeight()` on a
  page that scrolls, where the height constraint is infinite and the modifier resolves to wrap-content: the row took
  its height from the canvas, and the three numbers — max, middle, min — stacked in a line at the plot's top, so
  nothing said which height a value belonged to. The gutter is given the figure's height, which is the height it
  was always meant to read against, in the card and in the expanded view alike.

- **The statistics figure takes the room its window has** (B261). It was a fixed 180 dp — a fifth of a phone's
  screen, on the screen whose subject it is — because the constant was picked when the card still carried a row of
  window chips. It now takes 30 % of the window clamped to 220–340 dp: about 274 dp on a 914 dp phone, with a floor
  that keeps the dates and the actions and a ceiling that stops a tablet getting a second expanded view by default.
  The expanded view stays the larger of the two, which is what makes *Expand* mean something.

- **A bar stays inside the figure** (B260). A bar is centred on its reading, so the first one was drawn half outside
  the plot and, with nothing clipping the canvas, painted over the scale's numbers in the gutter beside it — which
  is how 722.5 and 361.25 came back partly hidden after the scale itself was fixed. The figure's frame clips now, so
  a bar is cut at the plot's edge instead of covering the axis; the adherence breakdown shares the frame and the
  same fix.

- **`./gradlew` needs nothing exported again** (B262). The wrapper regenerated by the 9.8.2 bump dropped the block
  that sourced `tools/android-env.sh` and scoped `HOME` to `.toolchain/home`, so the script the README describes —
  one that builds on a machine whose `$HOME` is not writable and whose `java` comes only from the workspace
  toolchain — did neither: `./gradlew` stopped at "JAVA_HOME is not set", and `connectedDebugAndroidTest` could not
  write the `adbkey` it needs. Nothing in the gate could see the loss, because CI has a writable `$HOME` and a JDK
  on `PATH` while `.toolchain/` is gitignored, so the deleted block was a no-op there and the job stayed green. The
  block is back, and a test pins it with the reason and the repair, so the next bump fails the pull request that
  deletes it rather than a build on someone's machine.

- ***Expand* is still the bigger read on a short window** (B263). The inline figure's 220 dp floor was unconditional
  and the expanded one is 55 % of the window, so below 400 dp the floor overtook it: a 360 dp landscape phone drew
  the card at 220 dp and *Expand* at 198, so the button that promises a larger figure made it smaller — and the
  floor's own reason failed with it, a figure taking 61 % of a short window being what pushes the dates and the
  actions out of it. The floor now bounds the *preferred* size only: the answer is capped below the expanded
  figure, so a window with room for 220 dp draws exactly what it drew before, and a shorter one gives the floor up
  instead of inverting the two reads. The test's range ran from 480 dp with a comment claiming that was smaller
  than any phone; it runs from 280 now.

- **A tab's front page is asked for by its own route** (B265). Returning to the tab you are in decided whether the
  entry on top was a pushed screen by asking whether *any* of its arguments held a non-null value, which was right
  only while `Statistics(exerciseId = null)` was the one tab root with an argument: a root whose parameter has a
  non-null default — the shape `Measurements(openDaily = false)` already has — would have read as a screen pushed
  on top of its own tab, so the tap took the switch branch instead of doing nothing. The question is whether an
  argument differs from its declared default now, which is the same as "is this the entry the tab's own route
  builds"; the lift reading is still not the Statistics front page, and both answers are pinned.

- **The bar's selected tab is a tested rule rather than a host detail** (B264). Two things write it — the route the
  stack settles on, and the tap itself — and the tap's write is the one that matters: a tab **restored at a
  detail** settles on a route that names no tab, so without it the next tap on that tab reads as a switch. Both
  writes lived in `AppNavHost`, where nothing could reach them without Hilt and every screen. They are
  `TabHighlight` now, saved by name: the route path, the restored-detail path, the switch and the re-tap, and the
  save-and-restore are each asserted, and every tab's own route is pinned as its front page so a sixth root with a
  parameter fails a test rather than a button.

## [2.16] — 2026-10-26 (versionCode 36)

### Added

- **A set can be a hold instead of a rep count** (N220). An exercise can be marked *timed*, and its sets then
  record how long they were held — the row reads `0:45` — with the weight field still there, because a carry is
  loaded as well as timed. A hold states **no reps at all**: reps go to zero rather than a forty-five-second
  plank reading as forty-five of something, which is exactly the lie the old shape told. Volume stays
  `reps × load` and records stay by reps, so a hold contributes to neither — the same answer N15 gave
  bodyweight before N219 reopened it, and the honest one here. The set floor and the ± pair follow the shape:
  a hold steps fifteen seconds, is refused at zero, and the correction dialog edits it as a hold rather than
  as reps. A plan can still only prescribe reps, so a timed movement inside one ignores its rep target; that
  is this change's boundary, stated rather than hidden.

- **A backup writes itself when the app is next opened** (N218). Periodic backup as a setting: pick a folder
  once, choose Daily, Weekly or Monthly, and a timestamped file is written there the next time the app comes
  to the front after the period has run out. It never runs in the background — no job, no alarm, no
  notification — so the app still declares no permissions and P4.7 stands; a window missed because the app
  stayed shut is paid at the next launch, and the settings row's date is how that becomes visible. The newest
  five files are kept and older ones pruned, and only files this app named are ever deleted: the folder is
  the user's. The run is ordered export, write, prune, record, so a crash anywhere leaves the previous copies
  intact and the period still due. A failure keeps the date of the last success beside it, because "the last
  backup failed" without "when one last worked" cannot tell a week from a minute.

- **A bodyweight set adds the lifter's weight to the load** (N219). An exercise can be marked bodyweight, and
  its sets then count bodyweight plus what was added, less machine assistance — so a 75 kg lifter with a 20 kg
  belt is lifting 95 kg, and an assisted pull-up taking 30 kg off is 45 kg. The weight is snapshotted onto the
  set when it is logged, so correcting a measurement later changes the record of the body without rewriting
  what was lifted. The load is one function, and the history list, the workout detail and the trend's volume,
  heaviest set and 1RM all read it, which is what stops them disagreeing. Records stay by added weight: N23's
  rule about bodyweight sets was written before this and was not reopened. With no weight on record, logging
  holds the set and asks; the answer is saved as today's daily measurement, keeping whatever else that day
  already says, and dismissing the prompt logs nothing rather than a set of zero kilograms.

- **A deleted workout can be restored** (N216). A delete was final in the app even though the plan was never
  really gone: the row and its exercises and sets stayed, which is what let a backup written *before* the
  delete bring it back, and nothing else could. The templates list now carries a *Deleted* chip beside the
  hidden one, holding every deleted workout with a *Restore* on its row. One write clears the delete flag;
  the plan returns with it, and a program day that still pointed at the workout reappears on its weekday,
  because that list only ever needed the workout to be live again. A workout deleted while hidden comes back
  hidden. A day *removed* from a program is still removed — restoring the workout brings back the plan, not
  the schedule you deleted separately — and nothing is restored automatically: a backup from before the
  delete is still the undo for a delete that was meant.

### Changed

- **The templates filter shows one group at a time** (N217). *Hidden* used to be a reveal: it added the
  hidden workouts to every live one, so the list a lifter opened to see what they had put away was longer
  than the list they left. The chips are modes now — *All*, *Hidden (n)* and *Deleted (n)* — and each draws
  its group alone, with the counts read from the whole library. A group that empties while it is selected
  (the last *Unhide* or *Restore*) falls back to *All* rather than leaving a blank list under a selected
  chip, and the hidden row no longer carries its own *Hidden* marker, because a hidden row never stands
  beside a live one any more.

### Fixed

- **The library keeps what a movement is** (B240). `updateExercise` rebuilt the row field by field and never
  mentioned `isBodyweight` or `isTimed`, while the write is a whole-row update — so every save put the stored
  *false* back. Neither flag could be switched on at all: the switch read as saved and the next open
  disagreed, which left the two features above unreachable until it was fixed.

- **The finish review counts the load the history counts** (B241). The review's volume was added weight ×
  reps while the history and the workout's own SQL counted the lifter as well, so an all-bodyweight session
  finished on "0 kg" and read 600 kg in the history. It uses the same rule now.

- **A prefill adds nothing it was not told to** (B242). With no plan and no history a bodyweight movement
  prefilled 20 kg, which is 20 kg *added*: a first pull-up logged at 95 kg for a 75 kg lifter, and a plank
  opened loaded. The fallback opens at zero when the field means what was added, while "what I did last time"
  still wins where there is one.

- **A hold is stated as a hold** (B243). The finish review read "3×0 at 20 kg" for a carry and the next-step
  dialog called it "24 reps short of the plan". A hold now reads `3×0:45`, the plan's rep target is not
  stated for a timed movement because it does not apply, a session of holds is counted in holds, and
  progression answers with its own sentence instead of a rep shortfall.

- **A plan saved from a hold session has no rep target** (B244). The copy wrote `0` into all three target
  columns — a plan the app's own validator refuses and a program document that cannot be imported. The plan
  names the set and its load, a shape it already allows.

- **A bodyweight set reads as the load it was** (B245, B246). Set rows printed the added weight beside a
  volume that counted the lifter, so a pull-up read "0 kg × 8"; both screens now share one sentence that
  reads `95 kg × 8 · BW`, the weight field says "Added weight" on such a movement, and a bodyweight set
  claims no personal record at its belt — N23's rule, restored.

- **A program document keeps both flags** (B247). The shared exercise model had no field for them, so a
  document recreated pull-ups as ordinary movements and planks as counted lifts. Both travel now, defaulted,
  and the page's copy of the core is regenerated.

- **An automatic backup never rewrites a copy** (B248). Names were second-resolution and an existing name
  was reopened with a truncating stream, so two foregroundings inside one second could destroy the copy just
  written; a failed write also left a partial file among the five kept. Runs take a mutex, names carry
  milliseconds, a taken name lands beside it with a `-2`, and a failed write deletes what it created.

- **A failing backup retries at the period's pace** (B249). Due-ness read only the last success, so a deleted
  folder ran a full export on every foregrounding and failed at the write. The attempt is recorded and is the
  retry's clock; a clock that went backwards is due rather than a silent stop.

- **The backup's own words are true** (B250). "Nothing leaves the device" is not true of a folder another app
  syncs; the hint says the app has no network access of its own instead. Pruning also matches the app's own
  name shape, so a `workout-backup-notes.json` in the folder survives.

- **A stale or unreadable weigh-in is asked about** (B251). The newest weight ever was written into every
  bodyweight set, so a six-month-old number loaded a set without a word, and a failed read became "nobody has
  weighed in", which asked and then wrote a measurement over the error. A month-old weigh-in now asks, with
  the age in the question; a failed read is said and nothing is written.

- **The two flags and a hold are named for a screen reader** (B252). The switches carried no accessible name,
  the hold field promised `m:ss` on a keyboard with no colon, and a hold was read as digits around a colon.
  Each switch is named by its label, the field accepts a colon, and a hold is spoken in words.

- **A hold raises the backup format to 7** (B253). A hold is `reps = 0` beside a duration an older build
  ignores, so it would import as an invalid zero-rep set and be clamped to one rep on the next save. The
  floor stays at 5: every older file still reads. **Schemas 10 and 11** join the database's own account
  (B254), and the rest of the review's small print is in (B255): the weigh-in answer is one targeted write,
  `1:75` is refused rather than read as 2:15, and the migration tests say what they actually prove.

- **The day's block keeps its place at the foot of the main screen** (B239). A day with nothing scheduled
  led with the no-plan line and *Record today's measurements*, while a day with a workout kept them under
  the ways in (B182) — so the two rows a lifter checks most moved from the top of the screen to the bottom
  as the calendar changed. The day's block now always comes last: the workout, the rest line and the record
  row in one place, under the ways in. What that costs is the compact-screen reachability B182 bought — on a
  short screen the day's rows are a scroll away — and the trade is deliberate, because a row that moves is
  worse than one that is consistently below the fold. The rest of B182 stands: the record row is never
  absent, and it opens the day's own entry rather than a blank form.

## [2.15] — 2026-10-25 (versionCode 35)

### Added

- **A weight goal's past can be added, edited and removed** (N215). The goal's history was read-only and could
  only grow at the clock's now, so a stretch that began in March could not be entered and one entered wrongly
  could not be corrected. A period is now a Start, an optional End and a kind — Target, Lose, Gain, Maintain or
  **No goal** — matched by the day, so a goal "from 1 March" owns that day, an older row written at a clock time
  is the same statement, and two changes on one day are one. A goal-only correction keeps the stored instant; the
  undated first period keeps its unknown start; a finished stretch writes the goal it replaced back as one
  restoring boundary, so the timeline has no gaps; a correction moves a boundary only between its neighbours;
  removing merges the stretch into the period before it, and the snackbar puts it back. The goal in force stays
  the newest boundary and keeps no end, a refused save keeps the editor open, and a correction re-reads that
  stretch's verdict, because the history is derived from what each period asked for.

- **A workout can be hidden from the templates list without being deleted** (N214). *Hide*, in the editor's
  overflow under *Versions*, takes a plan out of the choices while every program that names it still schedules
  and runs it; a *Hidden* filter in the list brings the hidden ones back in place, marked, each with its own
  *Unhide*. The picker a program's day chooses from stops offering them, which is the list's length dealt with
  where it actually hurt — while *Substitute* on home still offers a hidden plan, because a stand-in is what
  you train today rather than what a program is composed from. A new workout is always visible, and a backup
  still carries which ones were hidden.

- **A program opened in the editor can be downloaded as an add** (a request in use). *Download as new program*
  writes `program-add.json` — the same document with no `edit` marker — for a program the receiving device does
  not hold yet, where an edit is refused because the app plans an edit against a program it already has. The ids
  and timestamps travel unchanged, so the load adds it once and a second load of the same file adds nothing. There
  is no base to plan against, so the click is validated rather than planned: a refusal lists the app's problems
  and writes no file.

- **The statistics screen remembers the series you read** (N212). A short row above the series picker holds the
  three most recently chosen series, newest first, one tap from the chart — the current one reads as selected,
  and a per-lift series carries its lift, so bench volume and squat volume are two chips rather than one.
  Only an explicit choice is recorded, so opening the tab does not push the series actually read out of the row,
  and the row waits until there are two, because one chip repeating the picker's own label is not a shortcut.

- **Pinching the statistics figure changes the window** (N213). Fingers apart narrows it around the point
  pinched and fingers together widens it — never before the first reading or after the last, and never narrower
  than two days — and the result is a custom range, so the range row says *Custom* while it is on screen. The
  anchor and the scale follow the span the figure actually draws, a window that would leave a single reading is
  refused, and the window is written once after the fingers settle; a failed write says so.

### Changed

- **The *6 months* range is named that way on the row** (a request in use). The control read *Last 6 months* —
  the only one in the row carrying a word the other three drop — so the row says *6 months*, matching *7 days*,
  *1 month* and *3 months*. The menu behind *More* keeps the full name, where there is room for it.

- **The statistics chart lives in its own package** (N207). The overlay, the figure, the axis, the scrub and the
  series card moved out of the screen's file into `ui/statistics/chart`; the screen keeps the range, the picker,
  the readings and the summary. No behaviour change — the same composables, tags, strings and arithmetic.

### Fixed

- **The weight line no longer breaks on a tape day** (B221). Every measurement row became a reading, so a tape
  entry — which never states a weight — and a daily entry saved with the weight blank both inserted a null point
  into the weight series, and the chart stopped and restarted there although the weigh-ins either side were not
  in question. A body metric's series is now the entries that state it, so the line runs between actual
  weigh-ins and a skipped day is a longer segment rather than a hole. Tape sites, soreness scores and joint sites
  keep the break: there the entry *is* a moment of that series, and saying nothing about the site is the answer.

- **A real Waistline backup imports its body data** (B220). A real export dates every diary day with `dateTime`
  — an ISO instant at UTC midnight — while the helper parsed a `date` that only its own hand-written test ever
  wrote, so a real file produced **zero days** and the page still said it had loaded them. The day is now read
  from whichever field the file carries, the instant by its own date part so a western timezone cannot move a
  weigh-in to the day before, and a file that yields no daily record says why instead of claiming a load.

- **The import helper page opens again** (B222). The body panel read the reader's problems on every render,
  including the first one before a file is loaded and the one after *Clear body*, when there is no reader at
  all; the page threw during init and the helper was unusable. The panel's empty and broken-file plans are now
  pure and null-safe, and the node runner pins both, so a page that cannot render its first frame is a gate
  failure rather than a browser surprise.

- **A weight goal's past is corrected by the day** (B223, B224, B232, B233, B234). A boundary written before N215
  carries a clock time while the editor writes local midnight, so a goal set on that day could be inserted before
  it and never become the goal in force; a goal-only correction moved the boundary and took that day's earlier
  readings with it; a period restating the goal already in force opened a duplicate boundary; the undated first
  period could not change its goal without inventing a start; the removal's undo could write a day that a newer
  save had taken; and a refused save closed the editor and lost the typed values. Boundaries are matched and
  ordered by the local day, an unchanged day keeps its instant, a new open-ended period that restates the goal in
  force writes nothing, an existing undated row may keep its unknown start, the undo refuses a taken day, and the
  editor waits for the write's result.

- **The goal card waits for the measurements to load** (B225). The state's `today` is `LocalDate.MIN` until the
  first emission, and the card was drawn during that frame; opening its editor formatted the sentinel and threw.
  The card is drawn only after the list has loaded.

- **The recents row keeps the lift** (B226). The stored entry was only the metric's id, and an Exercise metric's
  id has no lift in it; two lifts' volume were one chip, a chip pressed from bodyweight left the lift empty, and
  a lift the library had lost was selected invisibly. The entry is the metric and its lift, the chip names the
  lift and restores it, choosing a lift records it, and the reader drops what it cannot offer, dedupes and keeps
  three.

- **A pinch follows the chart it is on** (B227, B228, B229, B236). The focus was mapped over the range window
  while the figure's axis spans the windowed readings, so a sparse window anchored the zoom days from the
  finger and a left-edge pinch could empty the figure; the scale was applied to a state that catches up after
  three flow hops, losing events; the settled write was dropped and cleared without a word; and each motion
  event ran a record-count query. Focus and scale use the plotted span, the gesture reads the pending window
  synchronously, a window with a single reading is refused, a failed write reaches a snackbar, and the count
  follows the settled range.

- **The goal editor and the range row say what they mean** (B230, B231, B235). The card's goal editor was titled
  *Add a past goal*; removing a period said *Goal removed.* although the previous goal comes into force; and the
  year range kept the *Last* the row had dropped for six months. The title travels with the editor, the snackbar
  says *Goal period removed.*, and the row says *1 year* while the menu keeps *Last year*.

## [2.14] — 2026-10-24 (versionCode 34)

### Added

- **A measurement's day can be corrected** (a request in use). A record's day was fixed when it was saved, so a
  morning typed onto the wrong date had no way back. The edit form now carries the day above the numbers, and
  changing it keeps the entry's **id and hour** — the same reading on another day, not a second one beside it.
  A day holds one record of each kind, so a move onto a day that already has one is refused rather than leaving
  two live entries; the form that adds a record still has no day field, because a new entry is today's.

- **The import helper draws a plan as its lines, and folds its days** (N172's form). Neighbouring sets that agree
  on every field are one line with a **Sets** count that grows or trims the rows behind it; *Split* breaks a line
  so one set can be written differently, *Merge* puts it back, and neither is written to the file. A program's
  days start folded, their heads saying how many exercises and sets they hold, and a day just added opens by
  itself.

### Changed

- **The weight goal is set where the body is recorded.** The goal's row — its kind, its number and the history
  behind it — sat under the statistics chart, which draws the past rather than where a reading is written. It is
  the measurements screen's first item now, and the chart keeps the goal's line; the energy statement stays under
  the chart, because it is a verdict about the trend. One open period per metric, closed by the next write, is
  unchanged.

- **Progression leads the workout settings.** It is the one switch there that decides whether the app edits a
  plan; the rest are about the timer the workout screen runs on.

- **The statistics screen is a figure you can read** (N196–N201). The chart drew at the height of the adherence
  sparkline, its range was seven chips wrapped three to a row, and its series menu listed every series the registry
  holds — the joint sites being the bulk of them. The figure is 180 dp now, with the **axis's numbers in a gutter**
  beside it (top, middle and bottom) instead of a row underneath, and it answers a touch: **the nearest recorded
  reading** under the finger is named below it, and **Expand** opens the same figure at the height of the window.
  The range is **one row** — a week, a month, three months, and one control for the rest including custom — and the
  menu opens on a **group** with a **search** that reaches **every group**, each hit naming its own, the twenty-four
  joint sites collapsed to **one row** at each level, grouped under their joint. Nothing about the series, the store
  or the goal's line on the chart moved.

- **The statistics figure says where you are pointing, and where you are in time** (N203, N205, N206, N208, N209).
  The scrub names the reading under the finger **and marks it on the figure** — a line down to the axis and an
  emphasised dot — and the readout is announced to a screen reader instead of only seen. The axis names a tick
  between its ends, the summary's three numbers follow the figure instead of preceding it, the joint sites are
  grouped under their joint, the expanded view says which series it shows and carries the card's own extras, and the
  moving-average window is one control naming the window on screen rather than three chips in the card.

### Fixed

- **An exercise's row keeps its actions beside its fields.** The program editor's name field takes the room the
  numbers do not need, so the move and remove buttons stay beside the exercise they act on; below the width where
  three numbers and three buttons stop fitting, the name takes its own line and the rest wrap as before.

- **The import helper counts a line without losing it** (B206, B207). Clearing a line's *Sets* count to zero used to
  clamp to one and delete the rest of its sets; zero, a blank, a fraction and a negative now all leave the line
  alone. Growing a line that was not the workout's last appended its copies after the last set, so the exercise's
  order became *2 · 2 · 2* where *4 · 2* was asked for and the line split in two on the next render; the copies are
  inserted inside the line now, and the sets after it shift along.

- **The statistics figure answers the finger and the screen** (B208, B210, B211, B213, B219). A drag on the figure
  scrolls the page again instead of dying on a scrub it did not want; the scrub holds the reading it names, so a
  range or metric changed under a held finger cannot name another series' value or crash; and the figure carries
  *Previous reading* / *Next reading* actions, with the expanded dialog named as a pane title, so a screen reader can
  move the readout without a touch. The series search reaches **every group** and each hit names its own, and the
  expanded view scrolls its body on a short window instead of clipping the extras.

- **A measurement cannot be dated after today** (B212). The calendar offers today and every day before it, and the
  save refuses a future day: a record is of the past, and a reading that has not happened would be plotted by the
  charts and read as the newest one by the rate verdict.

## [2.13] — 2026-10-22 (versionCode 33)

### Added

- **A block can be a program, not only a week** (P3.21, N174–N178). A program is no longer only a week
  that repeats: it says what kind it is — every week, or one block — and, for a block, the day it starts.
  A sequence's nine sessions are nine workouts, each with the loads it prescribes, done in order once and
  then over. Its weekday is a **placement**, not a recurrence: a session is due on the first such weekday
  after the last thing done, so a block trained late slides rather than counting a week as missed, and a
  start date in the future is not overdue. Home offers the next session as a card when it is due —
  *Day 4 of 9 · due Friday* — and starts it with the slot it was scheduled as, so the plan's own history
  still prefills it; a session that cannot be trained is skipped from its card, and a block's skip counts
  on the day it was taken; a rest day names what is coming, for a weekly program as well; and a block that is
  over says so, in the editor and on home, instead of marking its last session as next; and the adherence screen
  names each followed block's place, because that record is the one a block is naturally left out of. A block
  ends instead of wrapping, and the editor authors the kind and the start date, labels a sequence slot's weekday
  *Due*, and marks the run's place as *Day 4 of 9*. The document format moves to 5 and the backup's
  schema to 6, both with their floors left where they are: an older build refuses a block rather than
  repeating it forever, while every saved export, v4 starter program and older backup still reads.

- **The shared core passes the same static analysis as the app** (N179). `:shared` — the module that
  decides what an edit writes into the lifter's data — had no detekt at all. It now loads the app's
  config, minus the two rulesets only the app carries, and the eleven findings that first run reported
  were fixed rather than suppressed: the two longest functions became one small function per table they
  check, and the codec's swallowed serialization failures keep their cause.

- **The editor's tests run where the gate does, and the cross-host fixture is exact** (N180, N181). The
  program list's edit path — an add goes through, an edit stops at its question, the answer decides what
  is written — now runs as a JVM test over a hand-written fake rather than only on a device. The page's
  fixture asserts exactly which changes the planner names, in place of "each expected kind appears
  somewhere", and the node runner declares how many cases it expects and fails when it checks another
  number — which immediately found that a fixture case named "remove the only day" removed three.

- **A block can be authored entirely in the helper** (N186). The program table gains `Kind` — `weekly`, or
  `block` — and `Start`, a date like `2026-10-05`, said once for the whole table: two rows naming different
  kinds, or two starts, are refused rather than resolved by whichever came last. The program editor carries
  the same two controls, so a program already authored can be turned into a block, given a start and have its
  loads filled in before the app ever opens the file. The edit path applies them: a document that changes a
  program's kind or start names those changes in the preview, and the app writes them, because what a program
  is and when it starts are its definition rather than its placement (`isActive` and `position` stay the
  device's). A block authored in the helper now arrives as a block — no trip to the app's editor first.

### Fixed

- **The helper's block authoring writes what the app reads.** A program opened at an older format version
  and turned into a block is now written at the version this build reads (B198), so an app that does not
  know a sequence refuses it instead of repeating it as a week; a date is refused unless it survives the
  calendar round trip — February has no 31st — and a start the page cannot render is a message rather than
  a half-built editor (B204); a `Start` without `Kind` is refused and leaving a block clears its date
  (B205); and the preview says *one block, starting …* and words its summary from the change rather than
  from its kind, so it no longer calls a block weekly (B202, B203). The page's editor checks all run
  again: seven had been unreachable behind an early return, and the node runner had counted the fixture
  it was handed rather than the checks it ran (B199).

### Changed

- **The build job pins the Node it runs on** (N182), and the page takes the document's format version
  from the shared core instead of declaring its own (N183) — a version written in two places is the
  first thing to disagree — and has one download function rather than four copies (N184).

## [2.12] — 2026-10-22 (versionCode 32)

### Added

- **One program-edit core for the app and the page** (N170). The program document's model, its codec
  and version gate, and the rules an edit obeys now live in a Kotlin Multiplatform `:shared` module,
  compiled for the JVM the app links against and for the JavaScript the import helper loads. The app's
  codec delegates to it, so there is one reader and one writer for the document rather than two kept
  equal by hand, and `commonTest` runs the same cases on both targets. The document carries a shared
  `Weekday` enum serialized by name — the JSON does not change — and the app maps it at its transfer
  edge. Nothing user-visible changes yet: the edit path arrives with N171.

- **A program document can change the program it names, and the app says what it will do first** (N171).
  A document carrying an `edit` marker is no longer a proposal to add: the app plans it with the shared
  core, shows the diff — days, workouts, exercises, sets, the movements it would create, the workout a
  removed day leaves in the library, and any other program the edit also changes — and writes only on
  confirmation. A document exported before the program moved on the phone is refused and named for what
  it is, rather than merged into a state it was not made from. The format stays at version 4 (an older
  build ignores the marker and no-ops, exactly as it already does), there is no schema change, and a
  removal is still a soft delete: history and the library keep what the schedule stops using.

- **The helper edits a program, not just describes one** (N172). *Program editor* opens a program the app
  exported — or one taken from a backup, or a saved draft — and edits every part of it: days and weekdays,
  exercise order, rest, target RPE, supersets and cues, and each set's role, rep range, current rung, load or
  assistance, drop value and note. *Preview changes* is the app's own plan, so the page states exactly what
  the app will do and refuses what it would refuse; *Download edit* writes the document the app's **Load**
  applies after its confirmation, and a program that changed on the phone since the export is refused rather
  than merged. The table path still creates programs; this is how one is changed. A draft is a file, because
  the page still stores nothing and makes no request.

- **The helper's tests, fixtures and portable build are gated** (N173). The program editor's cases run in
  the browser and under node; CI runs the node copy against the committed `docs/shared` build, regenerates
  the program fixtures and the shared core and fails on a diff, and builds `dist/workout-import.html`. One
  fixture set (`docs/fixtures/program-edit.js`) holds the page's `planJson` and the app's Kotlin `plan` to
  the same answers, so a page whose preview drifted from the app is caught before a browser sees it.

- **The helper's tools are tabs.** Import, Programs, Progress and Body are four tabs rather than one long
  stack, so the program editor and the progress chart are one click away; each tab keeps its panels, Progress
  and Body say what to load before they have data, the selected tab is in the URL (`#programs`), a chosen
  tab starts at its top rather than at the old scroll position, and loading a program table switches to
  Programs. No roadmap id: a usability change, not a planned feature.

- **Programs and Body take their own files.** Each tab now has the same drop zone as Import: **Programs**
  opens a program export, a draft, a backup or a program table, and **Body** reads a Waistline backup and
  shows its daily rows. Neither imports anything else, and neither uploads. No roadmap id: the same
  usability change as the tabs.

- **A pasted history shows its progress before it is importable.** The chart read only the app export, so a
  rows file whose exercise names were not mapped — and which was therefore blocked from export — left Progress
  empty even though Import listed every session. The chart now falls back to the rows being imported, built
  without the import's mapping gate, and names its source; the export still refuses an unmapped name. No
  roadmap id: a fix to the helper.

- **A program can start from scratch in the helper.** Programs → *Start a new program* makes a blank document
  in the editor: add days, workouts, exercises and sets, check it with the app's own core, and download
  `program.json` for Programs → Load, which adds it as a new, inactive program. A new program has no edit
  marker; an opened export still downloads an edit with its base. No roadmap id: a gap in the helper's
  authoring flow.

## [2.11] — 2026-10-21 (versionCode 31)

### Added

- **The plan states its progression rule** (P3.17, corrected by B181). The block's foot now says what *Done*
  will do with the work: a set below its rep range's ceiling gains **one rep**, and a set at the ceiling gains
  the movement's **own weight step** (+2.5 kg by default, or whatever the exercise carries), both gated on the
  plan's target RPE — *Progresses by +1 rep below the rep ceiling, then by +2.5 kg at it, when a set meets the
  plan's RPE*. A plan with no target RPE, or no reps, says why it cannot progress at all; one with no weight
  says the reps are the only step rather than claiming one it cannot take. It records what the app already
  did; it does not add a second place to set a step.

- **The progression prompt is a choice, not a switch** (P3.17, part). Settings offers **Ask**, **Apply at
  Done** and **Off**. Apply opens the question with every earned step already picked — the lifter reads what
  the plan would become and one *Done* writes it — while Ask leaves it unpicked and Off finishes without
  asking. A device that never opens the new control keeps the old switch's answer: on reads as Ask, off as
  Off, and the old key is never written again.

- **The next set says where its numbers came from** (P3.17, part). Under the pending set's fields, a line
  names the two sources the prefill read: *Last time 5 × 100 kg, RPE 8.5 · Plan 5 reps, RPE 8*. It is a
  sentence, not a prescription — the remembered number and the planned one are labelled, and a set with
  neither source shows no line at all. The weight is read in the exercise's own unit.

- **A mixed plan takes every earned step in one tap** (P3.17, part). The progression question now offers
  *Take all N steps as offered* when the sets earned different directions — the rep below a ceiling, the
  load at it — so the one-tap answer is each row's own step rather than one direction chosen for the whole
  plan. It is still a pick, not a write: nothing reaches the plan until *Done*.

- **A plan's quick entry writes a whole block** (P3.18). Count, reps and load in one row — *4 × 6 @ 100* —
  appended as that many planned sets, starting from the last planned set. The per-set dialog stays for a top
  set and its back-offs, and the button is disabled rather than writing a half-parsed target; a blank load is
  allowed, since a plan may prescribe reps without a weight.

- **Adding an exercise to a plan prefills it from the last session** (P3.18, part). The last time the lift
  was trained becomes the plan's first targets — one set per working set, its reps as the range and the
  weight it was actually loaded with — while a warm-up is left out, because a plan prescribes the work. The
  values are ordinary editable targets: accepting them is doing nothing, and disagreeing is editing a field.
  A lift with no history, or a plan opened while the history read fails, still adds with no targets.

- **A workout can be created inside the program that needs it** (P3.18, part). *Add workout* now offers
  *New workout* before the plans that already exist: the template is created, its slot appended, and the new
  workout opened for the exercises it should hold. The two writes stay separate repository calls — a
  template is not a program's row — and the slot is added only after the template exists, so a slot never
  points at nothing.

- **A saved plan can be scheduled as it is saved** (P3.18, part). *Save as plan*'s confirmation now offers
  *Schedule it* beside *Open the plan*: choose a program and a weekday — or none, for an order-only slot —
  and the slot is written before the offer moves on to that program's editor, where the rest of the week is
  set. It is the second question the lifter already has an answer to at that moment: not only *keep this
  workout* but *train it on Wednesdays*.

- **Three examples on day zero** (P3.19). An empty Programs screen now offers *Start from an example* —
  full body, upper/lower, or push/pull/legs — beside the file picker and *New program*. Each is a real
  program document in the APK, inserted through the same codec and merge a picked file uses, so importing
  one twice adds nothing. They are structure only: seeded movements, **no loads**, a target RPE of 8 so
  progression has a gate, and a weekday per day. They arrive inactive, so the lifter renames and activates
  one rather than the app choosing; nothing is installed at startup, and a deleted example returns only by
  tapping its card again — the document's own program row is un-hidden (B177), while a deleted *exercise* it
  names is still dropped rather than resurrected (B51). `StarterProgramsTest` decodes all three and checks
  every reference, seeded id, the absent loads, and the RPE.

- **A program table becomes a program document** (N167). Drop a spreadsheet of `Program, Day, Weekday,
  Exercise, Sets, Reps, Load, Rest` into the page and it writes `program.json` for the app's Programs → Load:
  days become templates, weekdays become slots, a rep range stays a range, a seeded name keeps its slug, an
  unknown name is created as a movement, and a same-named program is reported for what it is — nothing to add,
  one to restore, or a second one. It creates and never edits (B180): a sheet-derived program's id is its
  name, a live program under that id ends the merge, and a changed sheet re-imported changes nothing. The app
  is where a program is changed. `ProgramDocumentFixtureTest` decodes the output with the app's own codec and
  checks the references the import would otherwise drop.

- **Waistline body data can be imported** (N166). Drop a Waistline backup (`waistline_backup_*.json`) into
  the page and it becomes daily measurements — weight, body fat and muscle — in the same backup file, with
  or without history. The unit is read from the file (kg or lb) and can be corrected, a day becomes local
  noon so a timezone cannot move it, and the row's id is a hash of its day and kind, so re-importing the same
  file adds nothing and restores a row the app hid. **A day the app already holds wins over the file**
  (B178): it keeps one entry of each kind per day, so importing a dated row never leaves a second live entry
  beside a day entered by hand — delete the device's entry and import again to take the file's numbers. Tape
  sites and custom stats have no place in a daily row: the panel lists exactly what it left behind rather
  than dropping it silently. The app needed no new format — its importer already restores measurements — and
  a fixture proves its codec accepts the output.

- **The import helper draws one lift's progress** (N165). Loading an export now shows a fifth panel: pick a
  movement and see the heaviest working set as dots and Epley's estimate from it as a line, in kilograms,
  over all sessions or the last year or 90 days. Movements only — a family head would need the app's roll-up
  rule — no unit toggle, and nothing stored: the chart is built from the file in the tab and dies with it.
  The numbers are the app's own: the estimate rounds to 0.5 kg, a single rep is the weight itself, and a set
  above 12 reps has no estimate. A generated fixture runs the app's `toExerciseTrendPoints()` and the tool's
  series over the same rows, so the two cannot disagree quietly.

- **The loaded export can be read back in the page** (N165). Below the progress chart, *In your export* lists
  every live session newest first — date, exercises, set count, working tonnage — and opens to its sets in
  kilograms, warm-ups marked and RPE beside the set. Deleted rows are counted rather than shown. It is
  **read-only on purpose**: the editable Sessions panel is the import draft, and a backup carries readiness,
  template, superset, assistance and ratings that a flat row list cannot, so a round trip would silently drop
  them; the app's merge would refuse to overwrite the rows anyway.

### Changed

- **The progress view lists its lifts instead of hiding them in a dropdown** (N165). The picker was a
  prefilled text field with a datalist, which showed only the name already in it and made changing lift a
  delete-then-type. Every movement with history now sits in a list beside the chart, with a filter above it:
  the current lift is highlighted, changing it is one click, and the filter narrows the list without touching
  the chart. It wraps above the chart on a narrow screen.

### Fixed

- **The day's measurements row is always on the main screen** (B182). The row sat at the foot of home behind
  four full-width way-in cards, so on a compact screen the first paint ended at *Start empty workout* and the
  day's line and *Record today's measurements* were only reachable by scrolling — reported as the row going
  missing when no program is followed. With nothing scheduled the day's block now leads the list; with a
  workout it keeps its place at the foot, under the card. The row also stops disappearing once today's entry
  exists: it reads *Today's measurements* and opens **that entry** for editing, because a blank daily form's
  save replaces the day through `findOnDay` — so the old rule (hide the prompt) was the safe one while a blank
  form was all it could open.

- **The program fixture is generated, and two sentences tell the truth** (N169). The program document the
  page writes is now produced by `docs/fixtures/generate.js` beside the sheet it came from, and the page's
  own test parses that sheet and rebuilds the document, so the committed fixture cannot quietly become
  something the writer no longer produces (`ProgramDocumentFixtureTest` still decodes the same file with the
  app's codec). The progress summary stops blaming "more than twelve reps" for a lift with no added weight,
  and the settings chips wrap instead of clipping *Apply at Done* at a large font.

- **A plan add that could not fill its targets says so** (N168). Adding a movement to a plan appends it and
  then copies the last session's working sets as its targets. The append is the action that matters, so a
  storage failure while copying used to be dropped: the movement arrived with no targets and nothing said
  why. It is reported now, the picker does not claim a clean add, and a second tap is answered as the add
  that already happened instead of adding the movement twice. Under the pending set, the why-line also names
  a rung's **own** previous set — where its reps came from — rather than the session's last set, which for a
  drop is a different row. The rest of the review's cleanups are internal: two misplaced doc comments, a
  dead test tag, one home for the quick-entry limit, and two pass-through composables removed.

- **The progress chart reads only the rows the app reads** (B179). A soft-deleted set, exercise or session,
  and a session still in progress, ride in an export but are absent from the app's trend query; the page
  counted them, so a deleted 999 kg typo could become the chart's best session and a lift whose only sets
  were deleted still appeared in the picker. The series, the picker and *In your export* now apply the app's
  own filters — `deletedAt` on the session, the exercise and the set, and a finished session — so a removed
  exercise no longer shows its sets under a live session. The fixture cannot catch this (the app's own
  function never sees a deleted row), so the rule is pinned by a case on the test page.

- **A year's import no longer freezes the tab** (B176). The Sessions panel built every set's controls when the
  rows loaded: a real 3,750-row file became about 127,000 DOM nodes in one synchronous render, and the tab
  stopped responding while it laid them out — which reads as a crash. A session's body is now built the first
  time it is opened and kept; the summary line stays, because it carries the badge and the problem filter, and
  focusing a problem builds its session first. The same load is **1,984 nodes**, and opening a session adds
  only that session's controls. The library status also says when an export carries sessions for the Progress
  chart, so a loaded export that leaves the Sessions panel empty says why instead of looking broken.

- **The exercise chooser is alphabetical and searchable** (N159). The mapping's *Linked to* was a select of
  every library row in seed order, so finding *Barbell Bench Press* meant scrolling past a hundred families and
  there was no way to type. It is a searchable field over the sorted library now: typing filters, *Create new
  exercise* keeps the sheet's own name, a name the library does not have is refused rather than invented, and
  the source-name suggestions are sorted the same way. The chooser still never offers a family head.

- **The import helper knows the app's seeded library without an export** (N159). A name could only be linked
  to a permanent slug once an app export was loaded; without one every name became a new exercise, so an
  import of the app's own movements split their history from the seeded rows the app matches them to. The page
  now ships `seed-catalog.js`, generated from `SeedExercises.kt` and kept equal by a JVM test, so *Barbell Bench
  Press* resolves to `barbell-bench-press` before any export is loaded. An export still adds the lifter's own
  exercises and the dry-run comparison, and a family head is still never linked.

- **The import helper never links a family head as an exercise** (N159). A schema-5 export carries
  `RowKind.CATEGORY` heads beside the movements and is ordered by name, so five names exist twice —
  *Deadlift*, *Hip Thrust*, *Lat Pulldown*, *Lateral Raise*, *Overhead Press*. The mapping looked a name
  up among every row, so "Lat Pulldown" could resolve to `lat-pulldown-family`: the note read
  "Library: Lat Pulldown" and the generated file attached the sets to a head that the app's own
  `RowKind.isLoggable` says a logged set may not name — silently, and differently depending on the
  export's row order. The head is now excluded from the library, from the mapping's list and from a
  deleted-name match; a name that matches only a head is unmatched, like a name the library lacks. An
  export written before that field carries no `rowKind` and still links every row. The mapping also says
  in the row itself when no export is loaded, which is the only state that makes every name read "new".

## [2.10] — 2026-10-18 (versionCode 30)

History that predates the app can be brought in: a zero-dependency page in [`docs/`](docs/), published at
[997volt.github.io/workout](https://997volt.github.io/workout/), turns old spreadsheets into a backup the app
imports — and the app's own decoder is now tested against the file it writes. The deload creator lists each
exercise once with a day chip, plans the coming week rather than the one that is ending, and a deload day can
keep the same exercise twice. The helper merges several sheets, no longer collides its ids, accepts a date-only
row, a stated UTC offset and an epoch-millisecond date, and can be built as one file. **No schema or backup
change**: 2.10 is additive on 2.9's store, and the backup stays at `schemaVersion` 5.

### Added

- **A browser helper turns old spreadsheets into an importable backup** (N159). History that predates the app
  had no way in: the app reads only its own formats, and a hand-written backup either fails as one transaction
  with no row named or lands checked by nothing and cannot be corrected, because the merge never overwrites.
  The helper in [`docs/`](docs/) is a zero-dependency page — no build, no request, no stored training data, and
  it opens from disk as well as from Pages — that reads a flat list of rows from a model's transcription or a
  CSV, groups it by the notebook's own rules (one date per day, one row per set, blanks carrying down), converts
  each weight to whole grams and each RPE to half-points, maps exercise names to the library with a per-exercise
  kg/lb choice, marks warm-ups per row, and writes the four collections a backup requires at `schemaVersion: 5`.
  Dates are read day-month with an ambiguity guard that counts the ones a month-day reading would also accept, so
  a `05-03` sheet cannot silently swap months. Deterministic `imp_` ids make a re-import of the same file add
  nothing, so a file whose first import failed can be fixed and loaded again; a row that already landed is
  replaced by deleting it in the app, raising the revision and importing, because the merge never overwrites.

- **The helper's output is decoded by the app's own reader** (N160). The tool and the app speak one format and
  nothing crossed the seam: the helper asserted against its own expectations, so a `schemaVersion` bump or a
  field whose meaning moved would break the import with the app's generic "that does not look like a backup
  file" and no build would fail. A synthetic backup produced by the tool itself now sits beside it
  (`node docs/fixtures/generate.js`) and a JVM test decodes it through `BackupCodec`, asserting the four
  collections and nothing else, finished sessions with their zone, whole grams and half-points, contiguous
  positions and set indices, resolving references, and `imp_` ids that do not repeat. Regenerating the fixture
  is now a deliberate format change rather than a silent one.

### Fixed

- **The import helper loads several sheets and merges them, and its ids no longer collide** (N161, B173). A
  drop of several files read only the first and a second load replaced the rows, so a year of monthly sheets
  had no way in. Each load now appends a list with its own revision, a list boundary is a session boundary, a
  date two lists trained can be combined into one workout, and the same rows twice are refused rather than
  doubled. Ids now name the date as well as the row: two lists loaded under one revision both start at row 1,
  and without it the app's merge silently skipped the second list's sessions.

- **A date-only row or an exercise heading no longer blocks the export** (N162). The rule that every row is a
  set turned ordinary notebook furniture into an incomplete set with three errors. A row with neither reps
  nor weight now carries its date, exercise and note and adds no set; a session left with no sets is warned
  about and left out of the file rather than refusing it.

- **The helper's UTC offset can be stated or corrected** (N163). It was derived from the browser and could
  not be changed, so a sheet trained abroad could put an evening session on the wrong day. A stated
  `zoneOffsetMinutes` is honoured, the session header carries a control for it, and clearing the control goes
  back to the browser's zone.

- **The helper writes sessions in date order and reads an epoch-millisecond date** (B174, B175). Sessions
  were written in row order, so a sheet whose dates ran out of order produced a file in that order; the
  export now sorts by start, ties by source. A numeric date inside the plausible millisecond range is read as
  that day rather than refused.

- **The helper can be built as one file** (N164). `node docs/build-single-file.js` writes
  `dist/workout-import.html` with the stylesheet and script inlined, and refuses to write a page that still
  names either. The page's CSP now names `file:` in its script and style sources, so `docs/index.html` opened
  from disk is not refused by a browser that treats a `file://` document's origin as opaque; over HTTPS that
  source matches nothing.

### Changed

- **The deload creator lists every exercise once, with a day chip on each row** (N156). The pool was repeated
  inside every day card, so a four-day program drew the same long list four times and an exercise had to be
  scrolled past once per card. The days are headings now — *Deload A/B* and the weekday — and the whole program's
  pool is one list below them, each row carrying a chip for every deload day it can be kept on. The chips write
  the same per-day selection the cards did, so the plan a week is built from is unchanged; a row no day keeps
  says so rather than looking selected.

- **The creator plans the next deload week, never the one that is ending** (N158). On Sunday, building a deload
  marked the week that had already passed: its days were in the past, home had nothing for the coming week, and
  the next Monday began a fresh full week. The creator now always targets the coming Monday, so every deload day
  is in the future. The repository accepts the current or next week — the current for older plans and the
  adherence's own mark — and refuses anything further, which narrows P3.10's no-forward-view rule to one week.
  The current week keeps its full workouts and ratio; home and the adherence calendar read the plan when the
  week starts. The future week's mark is not on the adherence chip until that week begins, so a plan created by
  mistake is rebuilt (the existing-plan note) or unmarked from the chip once the week starts.

- **The same exercise can be kept more than once in a deload** (N157). The pool kept one row per movement (and,
  after 2.9, the heaviest source's plan), so a program that scheduled a lift on two days could only keep it once.
  The pool now keeps one row per **source instance**, each with its own day's plan and source label; a deload day
  can keep the same library exercise more than once, and the template is written with both rows. The last-plan
  reuse maps a library id to the first current instance, so a duplicated old choice collapses to one on reuse.

## [2.9] — 2026-10-18 (versionCode 29)

The deload builder gets its program-wide pool and a reuse of the last plan's choices, and a target weight gets a
date estimate. A built week now reads as *Deload A, Deload B, …*; a movement scheduled on two source days comes
from the heaviest source, and *Use last deload* restores the exercises, day count and weekdays. The review of the
previous batch's fixes is in this build too — the last-plan read is program-scoped, a reached target says so once,
and the tolerance behind it has one definition. **No schema or backup change**: 2.9 is additive on 2.8's store, and
the backup carries no new fields.

### Added

- **A deload day draws from the whole program** (N152). The creator's day count was a prefix of the program's
  days, so a two-day deload could only use the first two source days: an exercise the program scheduled on the
  third or fourth day was unreachable, which is the opposite of what a deload week is for. Every deload day card
  now offers the **program-wide pool** — one row per movement, with the source days it appears on as context —
  and the lifter ticks what each deload day keeps. A movement scheduled on two source days is one pool row (the
  source day with the heaviest stated working load supplies the plan; a tie keeps the program's order), and a
  two-day deload can keep a lift the program only schedules on the third day. Each day's template is written from the chosen exercises and named **Deload A, Deload B, …** in day
  order, so the built week reads as a week rather than as copies of the program's templates; the source day is
  the pool row's context. The weekday still starts from the source day at that position, and the template editor
  renames the workout.

- **The creator remembers the last deload's choices** (N150). Building a deload started from scratch every
  block, so the exercises to keep and the number of days were chosen again even though the previous plan was
  already stored. *Use last deload* now preselects the exercises the last plan kept — matched by library id, so
  a movement the program still has is selected and one it dropped is not — and takes its day count and weekdays;
  every set, rep and load is then re-derived from the current plan and history, not copied from the old templates.
  The load share is not stored with a plan, so reuse leaves it at the creator's current choice rather than guessing
  it. Because the plan stores its templates, the exercises are read from their current contents (N16).

- **A target weight says around when it will be reached** (N151). The statistics row stated the rate and the band
  it is judged against, but a lifter with a target still had to divide to know what that meant in time. For a
  `Target` goal it now says *Around <date>* — derived from the current weight and the stated rate, never the other
  way round — and says *Target reached* once the weight is within the goal history's own tolerance. A
  direction-only or maintenance goal shows no date, because it has no level to reach.

### Fixed

- **A reached target says so once** (B172). The energy row printed *0 kg per week* under a goal whose rate is
  zero because the target is met, beside *Target reached*. The target text now says *Target reached* and the
  date line is reserved for an actual date. The tolerance behind that line and the goal history now has one
  definition (B171), so the two cannot disagree.

- **Use last deload no longer reads another program's week** (B168). The last-plan read found its mark for one
  program but then read every program's days for that week, so with two active programs that each built a deload
  in the same week the reuse could preselect the other program's exercises and day count. The read is now
  program-scoped, with a two-program test.

## [2.8] — 2026-10-18 (versionCode 28)

The deload week can now be built, and the screens around it say what is actually planned or done: adherence
reads a built week's own days, the start question leaves it alone, and the plan's workouts are one tap from the
success card. History names an activity on both its row and its page, and search follows what a row shows.
**One behavior moves on purpose**: a weight goal's rate now depends on its direction — loss asks 0.65% of
bodyweight a week, gain 0.35% — so an existing goal reads a different target after the update. The store is
schema 7; the backup stays at 5, so a 2.7 build reading a 2.8 file keeps the deload mark and workouts but not
the plan.

### Added

- **A program can build its deload week, and the numbers come filled in** (N147). A deload week used to be a mark
  and nothing else: its slots still prescribed the full workouts, so a lifter either retyped every set to back off
  or trained the plan and called it a deload. The program editor's *Deload week* now opens a creator: choose how
  many days, tick the exercises each keeps, and set one share of the load. The rule is stated on screen and applied
  once — the plan's stand-alone working sets up to three, its highest rep target floored at five, its heaviest
  stated load kept at 60% (or the last session's where the plan states none), rounded to the exercise's step. What
  it writes is an ordinary template per day and a plan for the current week, so the week's days are what home
  and adherence's calendar offer; the missed-day question does not ask about a built week (B163). A deload
  session names no slot, so the run pauses and the week stays exempt from the ratio. Unmarking a built week asks
  first (B162): the workouts stay in the library and the plan does not come back, and the plan rides in the
  backup. The store gains **schema 7** (`program_deload_days`), while the **backup's `schemaVersion` stays at
  5** — the collection is a defaulted addition, so a build older than this one reading a newer file keeps the
  mark and the workouts but not the week's plan (B165). **This is the narrow amendment to P3.10**: the app still
  never scales a week on its own, and the numbers are a draft the lifter can edit afterwards.

- **A built week is reachable from its success card, and says it is built** (N148). The card used to offer only
  *Done*, so the workouts the creator wrote were one navigation away with nothing pointing at them. It now offers
  *View workouts* beside *Done*, and the adherence deload chip labels a week that has a plan *built*, so the plan
  is visible where the week is read. A rebuild's note already says the older workouts stay in the library.

### Changed

- **Loss and gain have separate rate bands and stated targets** (N149). N135 gave both directions one 0.25–0.5%
  band and took its centre, so a Lose goal and a Gain goal at the same bodyweight asked for the same magnitude.
  Gaining is now held to **0.25–0.5%** of bodyweight a week and asks **0.35%**; losing to **0.5–0.8%** and asks
  **0.65%**, because gaining lean mass is the slower direction. The target is still derived from the goal and the
  weight the lifter is now, clamped into that direction's band, and the band is shown under the rate so the
  number has the range it is judged against. A target goal takes the rate for the side it is on.

### Fixed

- **A built deload week is read from its own days** (B161). The adherence calendar and the day dialog read the
  program's slots, so a week the creator built showed the slot's full template — or nothing, if the day was
  moved — while home and the start prompt offered the deload workout. They now read the plan's days: a plan's own
  days are the week's schedule, its slots are not scheduled that week, and the day dialog lists its days with the
  deload template. A marked week with no plan keeps the slots, exempt, as before.
- **Unmarking a built week asks first** (B162). The chip was one tap from making the week's plan unreachable. A
  marked week with a plan now labels itself *built* and asks, saying the workouts stay in the library but the plan
  will not be used; a mark with no plan still toggles off immediately.
- **The start question no longer asks about a built deload week** (B163). A deload day has no slot a skip could
  be recorded against, so *Continue* could not settle it and the prompt repeated every start that week. A program
  with a built plan is now left out of the question; a marked week with no plan keeps P3.10's shape.
- **The creator's failed read says so** (B164). A storage failure escaped the screen's error channel and fell
  through to *this program has no workouts*. The read now returns through `dataResultOf`, and a distinct state
  says the plan could not be read, with no create bar.
- **The energy statement reads the whole weight series.** It was fed the chart's range, so on the default
  last-seven-days it could not meet N98's eight-readings-over-21-days floor and always said *Not enough weigh-ins
  yet*, even when the weigh-in verdict — which reads the whole series — could speak. The verdict now uses the
  unwindowed series; the chart keeps its range. (No roadmap row: found while implementing N149.)
- **An activity is named on its history page** (B167). The list row named the activity and still appended *0 sets*;
  opening it showed *0 sets · 0 kg* and never said what the session was. The row now drops the set count for an
  activity, the detail's title is its name, and its totals are the duration and the activity rather than two
  zeroes. History search follows the same rule: it no longer matches the set count an activity's row does not
  show.

## [2.7] — 2026-10-18 (versionCode 27)

The pre-release review's batch: one defect visible on every fresh install, thirteen more found by reading, four
interface changes and one feature. **One number moves on purpose** — the Statistics *Records* tile stops counting
drop and cluster rungs as personal bests (B155), so it may read lower than it did on 2.6. That is the fix, not
lost data: a rung is work, but the app never announced it as a record.

### Added

- **History can be searched and filtered** (N146). A log long enough to need finding things in had only its month
  headings, so the question "where is that workout" had no answer but scrolling. A query matches what a row
  actually says — the month it is grouped under, the plan it was started from, the activity it was, its set
  count — which is deliberately not an exercise name: the list is a projection of totals, and reaching an exercise
  would mean loading every set of every session, the cost that projection exists to avoid. Two chips ask the other
  question a log gets asked, *show me the days I did something other than lift*, and the row now names its
  activity where it has one rather than reading as a workout somebody forgot to log. A query that matches nothing
  says so and offers the way back, which is the one distinction a filter has to get right.

### Changed

- **The document transfer has a device test of its own** (B158, B159). `DocumentIo` is the one piece of the
  transfer that is *about* Android — `openOutputStream`, `openInputStream`, and the dispatch they run on — and the
  coroutine that had to leave the composition's scope is only safe if that half behaves, so it is exercised
  against a real `ContentResolver`: a write and read round-trip, and the two failures a picker can hand over
  answering `false` and `null` rather than throwing. It needs a `content://` URI the test can write through, which
  is why the manifest gained a `FileProvider` scoped to one cache directory and nothing else.

- **The docs the batch left describing an older code** (B148–B160, N143–N146). A review of the review asked
  whether the documentation still described what shipped, and it did not, in three ways. **Four settled rules
  had been amended in the code and not in [DECISIONS.md](DECISIONS.md)**: N41's prompt-free discard is now the
  empty workout's alone, N79's rung rule gained removal and the cluster's whole load, N24's round gained the
  unequal-totals case, and B72's position rule gained the half the session taught it. **A measurement quoted in
  four places had drifted** — `detekt-formatting` was said to report 642 findings across 155 files and reports
  435 across 121 — so the figure was re-measured, the command that produces it written beside it, and the other
  copies made to point at that one rather than repeat a count nobody re-checks. **Two facts were simply wrong**:
  the APK sizes in [README.md](README.md) were ~13 MB and ~1.5 MB against ~22 MB and ~2.4 MB of the build in
  front of the reviewer, and a 1.x entry named a file B159 deleted. The `ImportOrdering` ratio the N129 rule
  rests on held flat at about nine files in ten, so the rule stands and only its numbers moved — which is why
  this is a correction rather than a decision.

- **A seeded movement is no longer dropped by an id it shares with a family** (B148). The seed declared *Back
  Extension* twice — once as the machine movement, once as the family over it — and a category and a movement are
  two **key spaces over one table**: the families are seeded first, and `INSERT OR IGNORE` (the rule that keeps a
  lifter's own rename) then discarded the movement without a word, so a lift the app ships could never be offered
  by a picker or named by a logged set. The `parentOf` entry was the tell: it pointed at itself, which no write
  path can produce. The family takes the `-family` suffix every other colliding name already carries, and
  `SeedExercisesTest` now asserts the two lists never intersect rather than trusting that the naming kept up. **A
  database already holding the collision is repaired on open**, inside the seeder's transaction and before the
  top-up, so the id is freed and the movement can land — guarded on the row still being a category, still called
  *Back Extension* and still its own parent, because a lifter's rename is exactly what `INSERT OR IGNORE` exists
  to protect.

### Fixed

- **An import no longer brings back rows a save had replaced** (B149). The restore was keyed on the id alone, and
  a soft-hidden child row has two possible causes the ids cannot tell apart: the parent was **deleted**, or its
  list was **replaced** by a save — a measurement's sore rows and an exercise's joint rows are both rewritten
  wholesale. So editing a day's soreness from quads 8 to quads 6 and then importing an older file gave the entry
  two live rows for one muscle, "quads 8" and "quads 6" both true, which is the state the editor's own rule
  forbids; the same measurement-level collision could leave one day and kind with two live entries, the state the
  undo path refuses outright. Correlating timestamps, the way the undo does, is not available to an import — it
  acts on a file written before either write — so the question asked is the one a delete and a replacement answer
  differently: **is the parent coming back too**. A child whose parent stays live is left hidden.

- **A restored session can no longer be the workout in progress** (B150). `finishedAt IS NULL` is the app's whole
  definition of the session you are in, and the mapper copied the file's value through — so importing a backup
  taken mid-workout (or one left open by a crash, which the app deliberately preserves) resumed a session that was
  never this device's, and importing *during* a workout wrote a second open row whose older half could never be
  reached: history reads only finished sessions and the active read returns the newest. A restored session is now
  closed at its own start, which keeps its day and its record without claiming anybody is in it.

- **A save reads the day it is writing to inside its own transaction** (B151). The check for the day's existing
  entry ran before `withTransaction`, so a save committing in that window was invisible to it: both found nothing,
  both inserted, and one day and kind held two live entries — which every read then lists twice and every chart
  then plots twice. B135 fixed the mirror half of this, the undo's guard; this is the save's own read, moved in
  beside the write and its timestamp.

- **Removing a run's first rung takes the run with it** (B152). A run's drop value is stored on its **opening**
  rung and every later rung inherits it, so deleting that row stranded the survivors with no value to derive from:
  the plan read "no load to drop", and re-typing the number did not put the ladder back — the survivor was now
  rung 1, so the plan was quietly re-valued rather than merely blanked. The anchor's removal already took the
  whole run for exactly this reason, and the shape left behind is the one the plan's own rules refuse to author.

- **A cluster rung under an assisted anchor keeps the machine's help** (B153). A cluster repeats its anchor's load
  *exactly*, assistance included, but only the weight half was handed on — so an anchor giving 20 kg of help
  derived a weight of 0, which the prefill reads as *the plan said 0 kg*: the help was discarded, the fields
  showed bodyweight, and the set was logged as one. The whole derived load travels now, in the session's prefill
  and on the plan's own row, which said "0 kg" for the same reason.

- **A superset whose members plan different set counts keeps resting** (B154). The round waited for every other
  member to reach the count just logged, and the shorter member can never reach it: from its last set onward the
  rest timer silently stopped being armed for the longer one — no countdown, no ±15 s, no end-of-rest cue — and
  nothing on screen said a round was holding it back. A member whose plan is used up is caught up, which is what
  the expression's existing "or has been marked done" was reaching for.

- **The Records count reads the app's own rule for what a record is** (B155). The query excluded `'WARMUP'` alone
  while the rule is `SetType.recordsEffort`, which a drop or cluster rung also fails — so a rung was counted as a
  record the lifter was never told about, and, on the other side of the comparison, an earlier rung's weight
  blocked a later honest set from a count that *was* announced. The roles are passed in from the one rule now, so
  the SQL cannot drift from the enum again.

- **A plan that names a removed movement no longer seeds a phantom row** (B156). The read that starts a workout
  from a template was the one query of its family without the library's soft-delete join, so a hidden movement
  arrived as a session row that the session's own reads then filtered out: invisible, unremovable, and counted by
  history's exercise total.

- **A rung's last-time reps are matched by place, not by a stored index** (B157). `setIndex` is not a position: a
  deleted set keeps its index and re-logging appends at the end, so the app's own Undo leaves a hole — log three
  sets, delete the third, undo it, and the live indices are 0, 1, 3 while the reading side counts 0, 1, 2. The
  comparison found no row, and the rung prefilled from the *anchor's* just-done reps instead of its own last
  performance, which is the one thing that prefill exists to provide.

- **The transfers' file IO, the export's encoding and the settings' commits run off the main thread** (B158).
  `suspend` alone bought nothing: `openInputStream`, `readBytes`, `write` and a synchronous `commit = true` all
  execute inline on the caller, and every caller was a UI scope — so choosing a backup on a cloud provider blocked
  the UI thread on a network round trip, a long history janked the export, and every Settings toggle and Statistics
  range chip was a disk write on the tap path. Each now takes `Dispatchers.IO`, in one place per kind of work.

- **A file transfer survives the screen that started it** (B159). The work ran in the composition's own scope,
  which a configuration change disposes — and the Storage Access Framework had already created the document by
  then, so a rotation mid-export left a 0-byte `workout-backup.json` behind and reported nothing at all; the lifter
  found out when a later import called the file unreadable. The transfer and its report live in the ViewModel now,
  for the backup and for the program document alike.

- **The delete undo is only offered while the exercise can still take the set** (B160). A finished exercise keeps
  its row in the list, so the offer outlived the write it promised: tapping *Done* and then the still-visible
  *Undo* answered "That workout is no longer open" in front of a workout that plainly was, and the set stayed
  lost. The offer asks the write's own question, and disappears with the exercise's ability to accept it.

- **Discarding a session whose only record is an activity asks first** (N143). An activity holds no sets by
  construction, so "nothing in it" was true for exactly the session a lifter had deliberately recorded — and one
  unconfirmed tap deleted the day's record with no undo, while the same action on a workout with a single logged
  set asked and named what went. The prompt-free branch is for a session that is empty *because nothing was done*,
  and an activity never is.

- **The workout review states the unit, and reads an assisted plan's help** (N144). A prescribed weight with no
  rep target was printed bare — the one number in the dialog with nothing saying whether it was kilograms or
  pounds — and an assisted plan, which is stored as 0 kg of added weight plus the help it names, was reported as
  "at 0 kg": a weight the plan never prescribed, with the assistance appearing nowhere. The comparison carries the
  help on both sides now, so `-20` reads as 20 kg of assistance.

- **A refused rung says what is wrong rather than what a rung is** (N145). One sentence covered three different
  faults — no set above at all, a warm-up above, another kind of rung above — so a lifter was told the rule
  instead of the fault, and the edit dialog offered Drop and Cluster at every position while the log path gated
  them. Both paths ask the same question and each fault has its own sentence; the editor's picker no longer offers
  what the write boundary would refuse after it had already closed.

## [2.6] — 2026-10-16 (versionCode 26)

*Corrected in place after release, and only in figures: two entries below quoted a formatting measurement
that had drifted. Nothing was added to this release's content, and the work that landed after the tag is the
2.7 entry above.*

### Added

- **An empty workout can be an activity instead** (N141). Under *Add exercise*, while the session holds
  nothing, a second row offers **Add activity** — cycling, running, swimming, rock climbing, volleyball — and the
  session then takes **no sets at all**: what is left is the readiness note and the comment asked for at the end,
  and *Not an activity* makes it a workout again if the wrong one was picked. A short **closed** list, stored by
  name like every enum, and one nullable column on the session (**schema 6**) rather than a record type of its
  own: the day, the history, the calendar and the export all already read a session, and a second kind of record
  would be a second path through every one of them. An activity **finishes with no sets**, which is the one rule
  that had to change, and it contributes no volume, no reps and no records — those read the sets it does not
  have.

- **An activity is its own colour in the adherence calendar** (N142). A trained day was drawn in one colour, so
  a day whose only work was a swim read as a workout that happened to log nothing. It has its own container now,
  and a day with **a workout and** an activity is still a workout day: the calendar's question is whether the
  day was trained.

### Changed

- **The row that records the day belongs to today** (N138). It was the last of home's *ways in* — the
  destinations — so "record what I did today" sat among the places to go. It is now **inside today's block,
  under the day's own workout** (and after the rest-day line when nothing is planned, because that is exactly
  when a weigh-in *is* the day's entry). Only its position changed: it is still drawn whenever today has no
  daily entry, a workout running or not (N114).

- **Home reads as two colour zones** (N139). Every row carried an accent of its own — Programs teal, Templates
  sky, Measurements coral, start-empty indigo, the day's record amber — which said "five different things" where
  the screen means two: **the ways in**, and **today**. Everything above today now takes the green Programs had,
  and everything inside today the blue Templates had, so the accent says which zone a row is in rather than
  which feature it belongs to.

- **A new workout no longer opens into the readiness note** (N140). The prompt was the shape N4 chose when the
  field was otherwise unfindable, and it had become the wrong bargain: opening a session is not the moment to
  write down how the body is — the lifter has not done anything yet — and what the prompt was really doing was
  making the field findable, which the row in the header already does. **The row is the only way in**, and
  pressing it is the only thing that opens the dialog. The prompt's state, its "skip", its two strings and the
  `isPrompt` flag the dialog carried all went with it.

### Added

- **A plan's target is drawn on a lift's chart** (N39, the half that was parked). The plan already states a
  target per set — a weight, an assistance, a rep range, an effort — and the chart for a lift now shows what the
  plan asks for beside what was actually done. **Every live plan that names the lift draws its own line**, each
  named under the chart, rather than one plan winning: a lift can be in two plans at once and more than one
  program may be active, and picking one silently is the quiet error this exists to avoid. The lifter's own goal
  stays dotted where a plan's target is dashed, and the text under the chart says which plan is which. Only the
  **level-shaped** targets draw — a weight, an estimated one-rep max from that weight and its rep target, an
  assistance, an effort — because a rep range has no level and a total is a sum of a prescription rather than a
  line in it. A kept version is history and a deleted set was taken out of the plan, so neither draws.

- **A weigh-in says whether the rate is on target** (N136). Asked for in use: the sentence already existed —
  *"about 200 kcal a day less than you are eating now"* — but it lived **under a chart in Statistics**, so a
  lifter had to go and look for it. Saving a daily weight now answers it where the weighing happens, as a
  **line after the save**: it states, it is dismissible and it does not pursue (P4.7). **It keeps N98's floor**
  — 8 recorded readings across 21 days — because an unsolicited prompt that fires on water weight is worse than
  no prompt, and it stays **relative** (how far intake must move), never a number to eat. **Nothing is said at
  all without a goal**: the direction is the lifter's, and a line telling somebody with no such goal to lose
  weight is a diagnosis rather than arithmetic against what they asked for. A **maintenance** goal is judged
  against its corridor, as the chart's section judges it (N135); a tape day and a soreness-only morning are not
  weigh-ins and answer nothing.

- **A measurement opens its own details** (no roadmap id — a request in use, which the roadmap does not
  cover). The list's supporting line is a summary: `82.4 kg · 18.3%` does not say which number is which,
  and the tape sites and the sore list read there as bare numbers and bare words. Tapping a row now opens
  the record read in full, each number under the name of what it measured, and **only what the record
  states is drawn** — an absent weight or an unmeasured site is not a zero, so it is not a row either
  (N113). It is a look and nothing else: correcting a reading is a different question (N132), so the one
  control is *Close*.

- **A template can keep a version, and the versions are attached to it** (N134). Asked for in use:
  *sometimes I want to update a template but keep its previous version for future reference*. A version is a
  **template row of its own** — its exercises and sets in the tables they already live in, flagged by a
  nullable `versionOf` naming the template it was kept from — so nothing new was created for the plan's tree:
  the read paths, the copy machinery and the soft-delete convention all apply unchanged, and the templates
  list gained one more predicate of the kind it already has, `versionOf IS NULL` beside `deletedAt IS NULL`,
  so a version never appears as a template. That also dissolves the hide button a *duplicate* would have
  needed: the kept copies live inside the template they belong to rather than loose in the list. *Keep a
  version* sits in the editor's overflow, because it is pressed at the moment the lifter decides to change
  something, and the versions open as a **read-only plan** — never edited, never restored, which is the
  request: future reference, not a way back. **A version stores its own name**, because the live template's
  name is read live by history and renaming anything to mark a version would rewrite how past sessions read.
  **The export carries versions and the `versionOf` link with them**, so an import re-attaches them instead
  of flattening them into ordinary templates. Rejected: three revision tables and a migration, on the reading
  that a version is a different kind of thing from a template — it is a plan with exercises and sets, and one
  nullable column is the whole of the difference.

### Changed

- **The measurements edit mode corrects a record as well as deleting it** (no roadmap id — a request in use,
  later than N132, whose revised rule is in [DECISIONS.md](DECISIONS.md)). N132 had put "correcting a
  measurement's numbers" aside as a different question; asked later, it needed no second mode. Inside the mode
  a row now opens its form **on the record it names**, holding what that entry already states, so a number that
  was left out can be added and one that is wrong can be changed. The draft keeps the entry's **own day and
  id**, so the write corrects that row rather than landing as a second entry on the day — the collision the
  undo's guard has to refuse cannot arise here. The default view is unchanged: its tap still opens the
  read-only details, which stays the one place a record is read where nothing can write.

- **A goal's past is kept, and each period says whether it was met** (N137). Asked for in use: when a goal
  changes, the old one should be recoverable, so a later reading can say what the goal was in a period and
  whether it was reached. Goals were a newline-joined `metricId=value` string in preferences, rewritten on every
  change, so changing one silently re-judged the whole past: the chart's line was the current target drawn
  across a range it never applied to, and "did I hit the cut I set in March" had no answer because March's goal
  was gone. A goal is now a row per **period** in a new `metric_goals` table (schema 5), the newest row per
  metric being the period that is open: a change opens one rather than overwriting one, clearing opens a period
  of *no goal* rather than deleting a row, and pressing *Set* twice with the same number opens nothing. **The
  goal already on the device moves in with an unknown start**, because stamping it with the upgrade's own moment
  would be inventing history. Two seams close with it: the kind and the value are one row, so a failure can no
  longer leave a value with no kind; and the goals' **missing-only** import rule goes, because a period is a row
  with an id. The export carries the periods — and still carries `goals`/`goalKinds` for a build that predates
  them, filled from the period that is open so the two cannot disagree.

  **The verdicts** are read from the same rows: a **target** is met when something in the period reached it
  within the corridor's tolerance — a fact about a reading, so it needs no trend; a **rate** is met when the
  fitted trend sat in N135's band *and* on the side the lifter asked for, which needs a fit and therefore
  N98's floor, because a verdict about the past must not be a rate from three weigh-ins either; **maintenance**
  is met when the weight stayed in its corridor, judged on the fitted line so a day of water is absorbed rather
  than counted. A period nobody weighed in during is **unjudged**, not a miss, and a period of no goal is
  neither. The goal row offers the history when there is a past to read, newest first.

  **The chart draws one line per period**, each across the stretch it applied to, so the chart never draws a
  target over a range it did not apply to. A direction-only goal draws no line at all, because it states no
  weight and inventing one from the band would be the end weight N135 refuses to manufacture.

- **A weight goal sets the rate, instead of the rate being typed** (N135). Asked for in use: the lifter set a
  target *and* a rate, two answers to one question that could disagree. The weight goal now states a **kind** —
  a target weight, a direction with no target, or a weight to hold — and the **rate is derived** from that kind
  and the weight the lifter is now, as the band's centre: **0.25–0.5% of bodyweight a week**, the reference's
  shape rather than its numbers, so the same rule reads correctly for a 50 kg lifter and a 120 kg one. A
  **direction-only** goal invents no end weight; **maintenance is a corridor** of ±1 kg rather than a rate of
  zero, which the first glass of water would break; a rate is never derived from a deadline. The **typed rate
  went**: the statistics row shows the derived rate and has nothing to press, and a goal with no weigh-in behind
  it says so rather than inventing a number. The **kind travels in the export** beside the goals, so a restore
  re-attaches it — and a value written before kinds existed reads as a target, which is what a level goal was.
  Rejected: keeping the two numbers side by side, which is the disagreement being fixed.

### Fixed

- **An activity can be finished with no sets** (B138). N141's one changed rule was not implemented where it is
  enforced: the top bar's *Finish* was gated on a logged set, and an activity holds **no** exercises at all, so
  it stayed disabled for the session's whole life. The only way out was *Discard workout*, which **deletes** the
  session — so `finishedAt` was never written, and because the adherence read filters on it the activity reached
  neither the history nor the calendar. N141 and N142 were unreachable end to end. The gate is now "an activity,
  or any logged set", and two Robolectric tests pin both halves: an activity finishes, an empty workout still
  cannot.

- **An activity is its own colour in the adherence calendar, and says so** (B139). `activity AS activity` had
  been added to the wrong query — the one whose row type has no such field — while the query that actually feeds
  the calendar was left without it, and its row type had gained the property. Room fills a nullable property a
  query does not return with `null` and only warns, so `isActivity` was always false, `activityDays` was always
  empty, and N142's colour was dead code. The column is on the read that feeds the calendar now, and an
  activity-only day is **announced** as an activity rather than as trained: a container colour says nothing to a
  screen reader.

- **A goal's pre-upgrade period leads, and the open one is read as open** (B140). `observePeriods` ordered
  `(startedAt IS NULL) ASC`, and SQLite reads that as 1 for the undated row — so the goal the one-time move
  writes, which is the **oldest** period, sorted last. Three consequences from one clause: the legacy target was
  drawn across the whole chart, its verdict read every reading in the series, and opening a period compared a new
  goal against the oldest row — so pressing *Set* twice with the same number opened a duplicate period, and a
  change back to a goal the lifter had already had read as no change at all, reporting success with nothing
  written. The ordering is fixed, and the open period is read by a `findOpen` query rather than assumed to be the
  last of a list.

- **A goal period is judged from the readings in it, not from the chart window** (B141). The history was computed
  from the series the range chips already clip, while the periods were all-time — so a verdict about the past
  moved with a display setting. It was not a corner: the default range is seven days, which holds at most seven
  daily weigh-ins, while a rate needs N98's floor of eight readings across 21 days, so every direction goal read
  "not enough weigh-ins" on the screen as it opened. The unwindowed series the ViewModel already reads now
  travels beside the windowed one.

- **A plan's target line reads the range's floor, and follows a chosen family** (B142, B143). Two ways the line
  N39 draws disagreed with the plan it is drawn from. It took a rep range's **top** where the session takes its
  floor — so a live 5–8 × 100 kg set with no progression was drawn at Epley(100 kg, 8) ≈ 126.5 kg instead of
  Epley(100 kg, 5) ≈ 116.5 kg — and it was queried for the single chosen lift, so choosing a category under RPE
  drew the family's readings with **no** plan line though live plans prescribe RPE for its movements. The
  fallback matches the session now, and the read follows the same family the series does.

- **The goal periods restore inside the import's transaction, and are counted** (B144). They still ran after it
  as the last trace of the seam the preferences store needed, and returned `Unit`, so their rows never reached
  the import summary. A file whose goal write failed left the sessions merged while the import reported failure —
  and a restore whose only new content was a goal said "everything in that file was already here" while it
  restored it.

- **The field-exhaustive round-trip guard covers the fields this line added** (B145). `BackupCodecRoundTripTest`
  exists because the hand-written codec has silently dropped a column three times, and its contract is a fixture
  with every field set to something distinctive. The batch added a session's `activity`, a template's
  `versionOf` and the whole `metric_goals` table, and extended none of it — the mappers were correct, but the
  guard that catches the next one was not. Dropping `activity` from the mapper now fails the suite, which was
  verified before the mutation was reverted.

- **Two migration tests assert something** (B146). `GoalMigrationTest` ended with
  `assertTrue("and the first move's timestamp is the one that stands", true)` — a literal, so the claim in its own
  message was never read, and `INSERT OR REPLACE` in place of `INSERT OR IGNORE` left the count at 1 and the test
  green. It asserts the row's `createdAt` now, which that mutation does fail. `ActivityMigrationTest` asserted a
  column index under a message about `startedAt`; it asserts the start the row was written with instead.

- **The prose the removals left behind, and a read-only imperative** (B147). The migration list said "three
  migrations" and named five; four declarations had lost their KDoc to the one inserted above them, one of them
  documenting `onSkipRest` as skipping a readiness prompt; and the readiness prose N140 removed the behaviour of
  still read as if the prompt existed. One was user-visible: the **read-only** version plan drew the editor's
  imperative "No planned sets yet. Add your first one." in a dialog whose only control is *Close*, where the other
  read-only plan preview uses the neutral "No planned sets".

## [2.5] — 2026-10-15 (versionCode 25)

### Changed

- **Today's plan is the only answer home gives** (N125). Home answered *where is the next workout* twice: a
  dated plan in the body, and a **next-up row per active program with nothing scheduled today** — the run it
  was up to, with its own *Start* and substitute (P3.9, N55, N124). The second is gone, because a day's
  workout is the question the screen exists for and a program's position on some other day is an answer
  nothing on it can act on. **That has a cost, named rather than discovered**: a program with no weekday, and
  every rest day of one that has them, is no longer reachable from home — the Programs screen is where a run
  is read now, and P3.9's home surface and the next-up half of N124 are superseded with it. Everything that
  only the rows called went with them: `nextUp`, `nextUpFor`, the `NextUp` model, the row and its label, its
  tags and strings, the program-runs read that fed it, and N85's whole unrecorded-substitute path — with no
  next-up row left, every *Substitute* belongs to a card, and a card **is** today's occurrence, so all of
  them are written. Rejected: keeping the rows behind a "show more" — the complaint is that the answer is the
  wrong one, and a disclosure hides it.

- **Home says when nothing is planned today, and which kind of nothing** (N126). An empty day drew **nothing
  at all**, so a rest day read as a screen that simply ended — survivable while a next-up row could be there
  instead, and not survivable once N125 removed them. The surface now says which empty it is, because the two
  are different facts: **no active program** (nothing is scheduled because nothing is being followed, so the
  line points at the way to plan one) and **an active program with no slot today** (*Rest day* — the answer
  on every day for a weekday-less program, never scheduled and never missed). Two quiet lines where a card
  would be, and no heading above them: an empty *Today · Monday* is the promise N115 removed, and the line
  names the day itself.

- **Today's planned workout can be read before it is started** (N127). A day's card offered *Start* and the
  substitute picker and nothing else, so the day's own workout was the one plan that could only be seen by
  beginning it. Its name is the field now, opening the same read-only
  [`PlannedWorkoutDialog`](app/src/main/java/com/example/androidapp/ui/home/PlannedWorkoutDialog.kt) a next-up
  row used to — with the program as a subtitle, read from the plan itself — so looking and starting stay two
  gestures (N55). **This is what kept that dialog**: the next-up rows were its only entry point, so N125
  without N127 would have deleted the preview rather than moved it.

- **Deleting a measurement is a mode, and it can be taken back** (N132, N133). Every row of the measurements
  list carried its own *Delete*, one tap from a screen opened to **read or add** — and a measurement is the
  one thing here that cannot be re-derived: a set can be logged again and a plan re-authored, but a weight on
  a morning is a fact about the body that no later write recovers. The default view is **scroll and add**
  again, and deletion lives behind one *Edit* toggle that becomes *Done* and takes the add button out of the
  way while it is on. **A delete now says what went and offers *Undo***, in the snackbar shape the workout and
  template screens already use (N7, B3, N90): the delete was always a soft one, so the way back is clearing
  `deletedAt` — on the entry and on the sore rows the same write hid — rather than re-inserting anything. The
  one case it refuses, because a measurement's identity is **its day and its kind** (N32, N113): if the day
  has been re-entered since, the undo would have to replace a newer reading the lifter wrote, so it says so
  instead. Rejected: a confirmation dialog on the per-row button — that is the guard for an act with no way
  back at all, and it would have left the delete on every row while interrupting every deliberate one.

### Added

- **The release's mechanical checks are one script** (N128). Badging, the signing certificate, the
  hash and — after upload — the published asset were all done by hand on every release, and the
  certificate is the one where a slip means every user has to uninstall and lose their history,
  because platform backup is off. `tools/verify-release.py` does all four. The first three need no
  token and no network, so the same script runs in CI on every change and from a checkout that has
  never seen a release; only the asset round-trip is opt-in, and it is the half that catches a wrong
  file on the right release, which nothing else here can see. **RELEASING.md step 3 names its three
  files instead of `git add -A`** (B128) — the 2.4 round put a scratch directory of HTTP dumps into a
  release commit, and only the commit's own `--stat` caught it.

- **The review compares the effort the plan asked for** (N131). A plan's target effort prefilled the
  fields and drove the progression, and the review — the one place a plan is held up against what was
  actually lifted — said nothing about it, so "you prescribed RPE 8 and logged 9.5" was invisible. The
  comparison now sits on the row: the prescribed line carries the target, the performed line the effort
  the working sets were actually taken to, and a verdict states the difference. **The reduction this
  needed is the decision**: the plan names *one* effort per exercise (N59) while the log holds one rating
  per *set* (N6), so the sets are averaged — the heaviest set's rating answers what the top set felt
  like, not whether the work landed where the plan put it, and a session with one on-target top set and
  three back-offs would read as matched. A mean is rounded to half a point, the resolution an RPE is
  logged in, so the row never prints a rating nobody gave. A plan that named no effort says nothing about
  it; one that named an effort and got no rating says so, because silence there would read as matched.

- **Joint pain is a series per joint, and per side** (N130). A rating already recorded **which joint,
  which side, how much** (N63), and what the trends screen read back was one number per workout — so
  "left knee 6, right knee 2" charted as a 4 that is about neither knee. The picker now offers a series
  per **site**, the joint and the side together, exactly as N118 offers one per muscle: *Left knee* and
  *Right knee* are two lines, and the record already carried both halves. **Both levels the ratings live
  at** get the dimension — a workout series read from a session's ratings for the lift chosen, and a
  per-lift one read from that lift's own points — because the average dropped the joint in both. Room for
  the second one was needed at the picker: two series can now share a label, so the list carries a heading
  per group and *Left knee* is no longer the same words in two places. A site a session did not name is a
  **gap, not a zero** — the rule the tape sites and the sore list already follow — so a knee
  nobody mentioned is not drawn as a measurement of nothing. Each site's number is that session's
  **worst** score for it, not an average over the movements that reported it: a knee aching through three
  exercises is one sore knee, and averaging would report it as milder than any rating the lifter gave.
  The overall *Joint pain* series stays beside them, because "this session hurt" is still a question it
  answers and the sites answer *where*.

- **A change's layout is checked where the change is** (N129). `detekt-formatting` stays out of the
  gate — it reports findings across a large part of the tree, about nine files in ten carrying an
  `ImportOrdering` one, so a whole-file check would fail an edit that never went near an import. `tools/format-changed.py`
  runs the whole ruleset over the files a diff names and reports a finding only when it lands on a
  line the diff added or rewrote; `--fix` lets the rules rewrite those files, and `--all` shows what
  turning a rule on would cost. This is B123's own revisit trigger — a layout defect a review missed —
  answered without either alternative it rejected: nothing is reformatted and no rule is switched off.

### Fixed

- **The measurements list scrolls** (B130). The list was a `Column` that ran `forEach` over the entries, so
  the first screenful was all there was: a lifter with a few weeks of daily entries could not see, edit or
  delete anything older, and the add button floated over whichever row happened to be last. It is the
  `LazyColumn` every other screen already has, with the empty sentence as an item of the list rather than a
  sibling above rows that may not exist.

- **The release verifier runs on the APK CI builds** (B131). `tools/verify-release.py` defaulted to the
  signed `app-release.apk`, but the CI `build` job has no keystore and writes only
  `app-release-unsigned.apk`, so the step N128 added failed on every run with `no APK at
  …/app-release.apk` and never reached the version check it exists for. It now prefers the signed output and
  falls back to the unsigned one: `versionCode`, `versionName` and the SHA-256 are readable on either, and
  only the certificate needs a keystore. The same pass stopped the CI branch returning before the hash, so
  an unsigned build is checked for the version **and** the hash the notes carry, with the certificate
  reported as unchecked.

- **The changed-lines gate no longer blames a change for a pre-existing import order** (B132). detekt's
  `ImportOrdering` reports at the file's *first* import line, not at the import that is out of order, so a
  change that added the first import to one of the ~150 files whose block was already misordered failed the
  gate on a defect it did not cause — exactly what the docstring and [AGENTS.md](AGENTS.md) promise will not
  happen. `tools/format-changed.py` now reads the base version of the file for that one rule and keeps the
  finding only when the base block was already in order: a change that breaks the order is still caught,
  and one that merely touches the block is not asked to fix what predates it.

- **A measurement's day is the local day, not 86 400 seconds** (B133). The repository ended a day at
  midnight plus a fixed span, which is the next local midnight only when the day is 24 hours long. On a
  23-hour day it ran an hour past, so a save at 00:30 found and overwrote the previous day's entry; on a
  25-hour day it stopped an hour short, so a save at 23:30 missed the day's own row and wrote a second —
  both breaking the rule that a day holds one entry of each kind. The restore's collision guard was
  computed from the same bounds, so the undo could be allowed onto an occupied day or refused on an empty
  one. `localDayBounds` now ends the day at `day.plusDays(1).atStartOfDay(zone)`, beside `localDay` so the
  repository and the screen cannot disagree about which day a moment is, and the DST bounds are pinned by a
  JVM test in `BodyMeasurementDayTest`.

- **The undo path is inside the write lock** (B134). B129 widened `writingASet` from logging to every set
  write, but `onUndoDelete` calls `logSet` to put back the row a soft delete hid and was left outside it.
  A log's comparison is two suspending reads, and the snackbar offering the undo is on screen while one
  can be in flight, so the restored set could land between them and be missed — or announced as beaten
  once it was back, the false banner B126 and B129 exist to close. The first cut's ground for omitting it
  (that it runs to its first suspension on the main dispatcher) does not hold: `logSet`'s first suspension
  **is** the write. It takes the lock now, and `onAddExercise` stays out because it adds an exercise row
  rather than a set.

- **The restore's guard and its sore-row correlation are closed** (B135). Two small holes in
  `RoomMeasurementRepository.restore`: the "day re-entered" check ran **outside** the transaction that
  does the write, so a `save` committing between them could leave two live rows for one day and kind —
  the collision the check exists to refuse — and the sore rows were correlated by `deletedAt = hiddenAt`,
  the same field the save path writes when it replaces a list, so a save and a delete in one millisecond
  shared a marker and the undo resurrected the soreness the lifter had replaced. The guard is now inside
  the transaction, and every write takes a timestamp strictly greater than the last, so the delete's
  marker can never be a save's.

- **The prose the batches left describing what they removed** (B136). N125 took the next-up rows and the
  read of a program's run with them, but left comments that still describe both: an orphaned KDoc above
  home's `ProgramsPart` promising "each active program's run", and a KDoc on `planEntriesFor` citing
  `nextUpFor`, a function that no longer exists. The same reading corrects the per-site joint series'
  description — in the registry and in [DECISIONS.md](DECISIONS.md)'s N130 entry — which had the
  workout-level series reading "a session's ratings for the movement the lifter chose" when it needs no
  lift and reads the whole session, and the `PrimaryActionButton` KDoc's account of a second caller that
  went with the rows. A reference to a function that is gone is how the next reader learns to distrust the
  rest, so they are deleted or corrected rather than left to age.

- **The picker tells its two *Chest* entries apart** (B137). The tape site `Chest` and the soreness muscle
  `Chest` rendered the same word inside the BODY group, so the headings added for *Left knee* could not
  separate them — and `withinAGroup_theLabelsAreDistinct` compared a label's *source*, which cannot see two
  sources rendering one word. The soreness series now sit in a **Soreness** group of their own, so every
  label stays the taxonomy's own word (a rename was rejected), and `MetricLabelRenderTest` resolves the
  resources and asserts the words a lifter actually reads are distinct.

## [2.4] — 2026-10-14 (versionCode 24)

### Fixed

- **The window no longer pans as well as reserving the keyboard's height** (B127). With a workout running and
  a set's field focused, a black band sat between the content and the keyboard — and **its size changed
  between attempts**. Two mechanisms were making room for one keyboard. `imePadding()` reserved the
  keyboard's height, which is B119's fix and is measured working (the body's viewport 1859 px → 958 px with
  the keyboard up, and back again with it down); the window itself was left at the platform's default soft
  input mode, which resolved to **`adjustPan`** — measured on `pixel6_api36`, the running workout's window
  reported `sim={adjust=pan}` — so the system *also* panned the window by an amount that depends on **which
  field is focused**. That is why the band had no fixed size, and why it was worst with a field low in the
  list. Android's own edge-to-edge guidance requires `android:windowSoftInputMode="adjustResize"` on every
  activity with a soft keyboard, and `enableEdgeToEdge()` does not set it; the manifest does now, so the
  window never pans and the inset is the app's alone to apply. Measured after the fix: the window reports
  `sim={adjust=resize}` and the viewport is unchanged at 958 px, so nothing was double-reserved by adding
  it. A test asserts the attribute, because nothing else in the build can notice it going missing. The B119
  entry in [DECISIONS.md](DECISIONS.md) said setting `windowSoftInputMode` "is not the fix on an
  edge-to-edge window", and is corrected with it: it is not the *whole* fix, and leaving it out is what put
  a second mechanism in the same place as the first.

## [2.3] — 2026-10-14 (versionCode 23)

### Added

- **A behind-the-back cable curl joins the seed** (N123). The curl family carried a barbell, a dumbbell, a
  machine and a plain cable curl, and not the single-arm curl taken behind the back — the one that holds
  tension on the biceps at the bottom of the range, which is what it is reached for. It states its own
  equipment (`Cable`) and reads *Biceps* and *Forearms* from the family by the own-if-stated-else-the-
  category's rule (N110), because equipment is the one fact a family never hands down. The seeder is an
  `INSERT OR IGNORE` top-up on every open, so a library that already exists gains the row on its next launch:
  **no migration and no transfer-format change**.

### Changed

- **A set's secondary muscles are credited half each** (N122). The balance view counted every planned working
  set once, for its movement's primary muscle, and credited the secondaries nothing — so a week of rows read as
  training lats alone, though the seed's own barbell row names biceps and forearms. A working set is now **one
  set for the movement's effective primary and half a set for each of its effective secondaries**, resolved by
  the same own-if-stated-else-the-category's rule the primary already reads (N110), so a family's muscles are
  inherited here too. **A muscle is counted once per set**: one named both primary and secondary, or twice in
  the secondary list, takes the primary's share and no more. Work that states a muscle nowhere keeps its own
  row rather than being dropped, and work that states secondaries but no primary credits them — no primary is
  invented for it. **The count is held in half-sets** — an `Int` and not a float, for the reason RPE is
  half-points — and the screen writes the halves back as sets (`1.5 sets`). The header still states the plan's
  own working-set count, so the screen says in words how a set is split, rather than letting the rows sum past
  the total unexplained; the bars divide by the credited work, which is what makes a lopsided week obvious.

- **Where the next workout is became one surface** (N124). Home said it twice — a dated *Today* card in the
  body and a *Next up* row in the start bar (P3.9, N55) — and the two were shown on **opposite conditions**:
  the card only when a program scheduled today, the row only when none did. The bar's block is gone and the
  body's section carries both, so one question has one answer in one place: today's plan, and the run a
  program with nothing scheduled today is up to. It stays at the **foot of the body**, where N115 put the
  day's plan, and is drawn whenever either answer exists — **not only on a scheduled day**, so a program with
  no weekday, and every rest day of one that has them, still says where its run is (P3.9). Looking at a
  planned workout and starting it stay **two gestures** (N55): a run's entry keeps the field that opens the
  read-only plan beside *Start*. The start bar keeps the *Resume* pill and is drawn only while a workout is
  open — it used to draw an empty column when nothing was scheduled. A program with a slot today is still left
  out of the next-up list, so a dated plan and an undated run never wear the same heading. Nothing stored
  changes: no schema, no transfer format, no program document.

- **The muscle balance's last filter is gone** (B124). `muscleBalance` ended `.filter { it.halfSets > 0 }`, left
  over from the `groupBy` shape N122 replaced — a group there could hold a row with no working sets, and the
  filter is what kept it off the screen. No credit can be zero now: a row with no working set is skipped before
  it credits anything, and every credit is one or two halves per working set. So the filter could never fire,
  and it sat where it read as the live guard that keeps empty rows out. What actually puts the unresolved
  bucket last is the ordering's `muscle == null` tie-break, and the counting's own doc says why it needs no
  filter, so the next reader does not put one back.

### Fixed

- **An ordinary set can be edited into the drop that opens a run** (B121). B120 taught the dialog to tell a
  run's first rung from its later ones, and asked `runAt` — which answers `null` for a row that is not a rung
  yet — with the row above as the fallback **for a row being added**. A row that already exists and is being
  changed into a drop was neither: the field was hidden, *Save* was enabled, and the write was refused with
  *"A drop run needs the value it takes off the set above it"*. That is B120's fault inverted, and a regression
  rather than a gap — the answer it replaced (`offers(SetType.DROP)`) showed the field here. The question is
  now asked of the **position**: a row already carrying a rung is answered by `runAt`, and one that is not — an
  ordinary set being changed, or a row not yet added — opens its run exactly when the row above is not a drop
  rung. The case B120 shipped without is pinned by a test beside the two it has.

- **The keyboard no longer covers the template editor or the exercise detail** (B122). B119 gave the running
  workout's body the IME inset and named the other screens with fields near the bottom; these are the two whose
  fields are the activity window's own — the editor's block fields and the detail's edit form both scroll in
  the Scaffold body — so both carry `imePadding()` for the same reason: the window is edge-to-edge and does not
  resize for the keyboard. **The measurements form is deliberately not touched**, which is a finding rather
  than an omission: its fields are inside an `AlertDialog`, and Compose leaves a dialog's window
  non-edge-to-edge (`DialogProperties.decorFitsSystemWindows` defaults to true), so the platform still resizes
  it and an inset there would do nothing. B119's own entry is corrected to name the two bodies. **The device
  measurement B119 set the pattern for was not made here** — no device was available — so the two insets are
  reasoned from the window's shape rather than measured, and the viewport reading is outstanding.

- **A malformed line, and the formatting gate that stays unwired** (B123). The balance row's signature shared
  its line with the `Column(` that should follow it, and nothing in the gate could see it: detekt loads the
  Compose ruleset alone, lint does not read Kotlin layout, and the line is inside the ceiling `.editorconfig`
  and detekt's `MaxLineLength` agree on. The line is rejoined, and the question behind it is settled rather
  than left implicit — **the formatting ruleset is not wired**, because it reports findings across a large
  part of the tree (the count at the time, and today's, are in [DECISIONS.md](DECISIONS.md#process)), which is
  a repository-wide reformat or a set of `active: false` entries. The decision, the rule-by-rule
  measurement and the trigger to revisit are in [DECISIONS.md](DECISIONS.md), and
  [detekt.yml](config/detekt/detekt.yml)'s header says so where the next person would wire it.

- **Two sets logged together no longer both announce a record** (B126). B118 moved the "what has this session
  already done" read off the screen's state and into the repository, which closed the window between a write
  committing and that state catching up — but **not** two logs whose reads both run before either write
  commits. Both then compared against history alone, so a lighter set logged beside a heavier one a moment
  earlier was announced as a personal best: the exact false banner B118 set out to remove, reached a different
  way. Logging is now **one set at a time** — the comparison, the write and the banner are a single step under
  a lock — so the second log reads a session that has recorded the first. The lock orders logging and nothing
  else: an edit or a delete landing beside a log can still move the picture that log compared against, and
  neither of those announces anything. Rejected alternative: accumulating this session's sets in the
  ViewModel, which would be a second record of what the store already holds. Pinned by a test whose fake
  suspends inside the write, so both logs' reads land before either write does — it fails on the code before
  this fix and passes after.

- **Two unreleased entries stated more than the code delivers** (B125). B120's said the run's value is read
  "from `runAt` for a row that exists", which is the case B121 contradicted; B118's promised that a set written
  a moment earlier "cannot be missed", where the read moving to the repository narrowed that window rather than
  closing it. Both sentences are corrected above — and the window the second one overstated is now closed by
  B126 rather than recorded as open.

- **Resuming a workout from home keeps its plan** (B117). The plan was read from the route's `templateId`, and
  the *Resume* pill builds the destination with no argument — so a workout started from a template showed every
  set as planned, and the same workout resumed from home showed **no plan at all**: no planned sets, no
  remainder, and nothing for the review to compare against. The route's argument says only how the workout was
  *asked to begin*; the template the session follows is recorded on the session itself, so the plan is read from
  there now, with the route still answering while the session is being created.

- **A second drop set can be added to a template** (B120). *Add set* after a drop rung prefilled the dialog from
  the last planned set — the run's value included — and saving it was refused with *"A run's drop value is
  written on its first rung"*, so a drop run could never grow past one rung. The dialog was asked the wrong
  question: whether a drop was **allowed** at that position, which is true of every rung of a run, instead of
  whether the row being authored **opens** the run — the only row a value is written on (N79). It is told now
  whether the **position** opens the run it would be part of: `runAt` answers that for a row already carrying a
  rung, and the row above for one that is not, so a rung that continues a run inherits the value instead of
  being asked for a second one. **Editing an existing later rung was broken the same way**, and is fixed with
  it. The first cut of this fix read "a row that exists" as "a row that is already a rung" and missed the
  ordinary set being changed into one, which B121 fixed.

- **A personal best is no longer announced over a better set logged in the same session** (B118). History is
  read with the live session excluded, and what the session had already done was merged back in from **the row
  being written to** alone — so a set on a second row of the same movement was on neither side, and a lighter
  set there was announced as a record. A plan may name a movement twice (N54), and a superset or a second block
  of the same lift reaches the same shape. The comparison now covers **every set this session has logged for
  the movement**, read from the repository rather than from the screen's state — so the read no longer depends
  on that state having caught up with a set just written. Two of those reads racing each other is a separate
  gap, closed with logging one set at a time (B126). Two look-alikes stay by
  design: a heavier **warm-up** or rung above is not a record (B17, N79), and a heavier set at a different rep
  count is a different record (N23).

- **The keyboard no longer covers the bottom of a running workout** (B119). The window is edge-to-edge
  (`enableEdgeToEdge`, `targetSdk 37`), so it does **not** resize for the keyboard, and nothing applied the IME
  inset — a set's fields below the fold stayed under the keyboard however far the list was scrolled. The
  workout's body carries the inset now, so its viewport and its bottom padding shrink by the keyboard's height
  and what is behind it can be reached. Setting `windowSoftInputMode` is not the fix on an edge-to-edge window.
  The other screens with fields near the bottom — the template editor and the exercise detail — share the gap
  and are **not** covered by this entry. The measurements form's fields are a dialog's, and a dialog's window
  is not edge-to-edge, so the platform still resizes it (B122).

## [2.2] — 2026-10-13 (versionCode 22)

### Changed

- **A planned set is stated with the same ± steppers as a logged one** (N111). The template editor's set
  dialog was the last place a load and a rep count were typed with no way to step them, and they are the
  same numbers the workout screen states. The target load steps by the exercise's own
  `Weight.stepGramsFor` (N77) in its own unit, keeping the one signed field a plan already wrote
  assistance in — so `+` on a `-20` target makes it **harder** rather than adding weight (N15); reps step
  by one with a floor of 1; and a drop run's value steps by that same amount. **A plan's reps are a
  range**, so each end keeps its own pair, and a range stepped backwards stays the invalid state the
  dialog already refused rather than being swapped. The exercise's target RPE steps by half a point
  clamped to 1–10 and **stays typeable** beside its buttons: every planned target is optional, and a
  control that could only step could never put one back to none (N14). The dialog grew a row, so its
  fields scroll rather than the note being clipped off the end, and the RPE took a row of its own for the
  reason N68 gave the workout's one — a label, a value and two buttons do not fit beside another number
  on a phone. The ± pair is not new: it is the one the workout's fields and the correction dialog already
  share, so this is its third caller rather than a third copy (B53).

- **A set's number, and the plan's remainder, count only the sets that stand on their own** (N112). A
  warm-up takes no number, so an exercise's first working set is **1** — on the plan, in the workout and
  in the history, which are the three lists that number sets and now read one rule for it. Four warm-ups
  and three working sets no longer number the work 5, 6, 7. *Planned sets left* follows the same rule on
  both sides, so that plan reports **three** left rather than seven, and the *Log extra set* notice
  arrives with the third working set — which is how the plan is compared with the work everywhere else
  (N20). A **rung keeps its number**, because a run is work the plan prescribes and the lifter performs,
  where a warm-up is preparation; the rule lives on the role beside `recordsEffort`, which answers the
  different question of what may be recorded (N79). The history row also gains the role label it never
  showed: with the number gone, a warm-up would otherwise be a row with nothing saying what it was.

- **The body's record is two records, and soreness belongs to the day rather than to the workout** (N113).
  Measurements offers **two** adds — a *daily* record (soreness, weight, body fat, muscle %) and a *tape*
  one — and each row says which it is, so a tape day stops inventing a weight to save and a daily entry
  stops being asked for seven sites nobody measured. **Soreness leaves the readiness note** for the daily
  record, because it is a fact about the body's recovery and a session could carry it only on a day that
  was trained: the rest day, when it is the thing worth writing down, had nowhere to put it. The day keeps
  **one entry of each kind** — N32's rule narrowed, not dropped — and an entry states only what it has: the
  weight is no longer required, so a soreness-only morning is a real entry, and *Save* is offered once an
  entry states something rather than once it states a weight. Both kinds ride one table and one export
  list, each row carrying only its own kind's numbers, so the statistics screen's body and tape series keep
  reading what they read. **The transfer format moves to 5 and the floor with it**: a weight that may be
  absent is a field whose meaning changed, so a 2.x build refuses the file rather than reading a missing
  weight as zero. Existing rows are carried across by a migration — a legacy entry becomes that day's daily
  record, and one that measured any site *also* becomes its tape record, so no measurement is dropped — and
  the sore rows an older session recorded stay on it, still read in history.

- **The longest evidence-backed decisions state the rule and defer their argument** (N107). [DECISIONS.md](DECISIONS.md)'s
  own contract is that an entry is the rule, the shortest honest reason and the rejected alternative, with the
  longer argument in [DECISIONS-EVIDENCE.md](DECISIONS-EVIDENCE.md) — and twelve entries that already had an
  evidence section carried the full argument in the entry anyway, running to 13–28 lines. Enforcing the contract
  on those twelve moves the argument to the section that exists for it and leaves each entry four to eight lines:
  the rule in bold, why, and what was rejected. **No decision is lost** — every claim, name, measurement and
  reference in the moved prose is in the evidence section, and the two entries sharing the `#n79` anchor are kept
  in order there. The file is a reference, so this is a reading change rather than a code one: nothing in the app
  behaves differently.

- **Today's workout is the last thing on home, not the first** (N115). The *Today* block — its weekday heading
  and each scheduled plan's card — moved below the ways in, so the screen reads as the destinations first and
  the thing the app is telling you to do last. That is where the start bar's own next-up rows already sat
  (P3.9, N55), so the two ways of saying "here is today" no longer pointed at opposite ends of one screen; the
  heading travelled with the cards because both are drawn by one call. Nothing changes on a day with nothing
  scheduled, where the block draws nothing at all. The move needed an assertion of its own — two nodes' bounds,
  the idiom the workout screen uses for *Done* — because a tag-level assertion cannot see an order, and it left
  the body's LazyColumn with a tag (`HOME_LIST`): today's card is now below the fold on a short viewport, so a
  test that reaches it has to scroll the *list* to it, since a row the lazy list has not composed cannot be
  scrolled to by addressing the row.

- **A plan's effort, its rest and the accept are one line** (N116). The template editor's set dialog drew the
  rest and the check on one row with the RPE stepper on the next; the three are one statement about one set, so
  they now read across in the order effort, rest, accept. **This supersedes the row of its own N111 gave the
  RPE** — and N68's squeeze behind it — but only here: the workout screen's own RPE stepper is untouched. What
  N111 priced was a label, a value and two buttons beside another number, and the arithmetic had changed: the
  label is the field's own floating one rather than a leading word, and both numbers are one or two characters.
  So the stepper takes the flexible width and the rest field narrows from 110 dp to 96 dp, and the spacer that
  held the check at the right margin goes — with three controls it is last by construction. **The 48 dp step and
  check targets do not shrink**: they are the app's touch-target floor, so if a narrower device runs out of room
  a label gives way rather than a control. The layout is pinned by bounds rather than by tags, because the
  failure worth catching is the row quietly wrapping — the idiom the workout screen already uses for *Done*.

- **A long press on a library family shows what it states for its movements** (N117). A category head's tap
  already means fold, so its own facts — the pattern, the primary and secondary muscles — are reached by holding
  the row. Those are exactly the fields N110's own-if-stated rule resolves a movement against, which makes this
  the one place they can be read: a head is never offered and never logged, so it has no screen of its own. A
  value the row does not state reads as the detail screen's *None*, because null is **unstated** rather than
  *Other*; **equipment is deliberately absent**, since a family spans equipment and never inherits it (N110), so
  showing one would state an inheritance the model refuses.
  **The label is what carries it.** This is the app's first long press, and a hold has no control anyone can see,
  so `AppRow`'s new `onLongClickLabel` is the only thing that tells a screen reader the action exists — announced
  beside the fold action and the row's own state (B21). `AppRow` takes `combinedClickable` **only** when a long
  press is given, because that function's `onClick` is not nullable and a default would make every row without an
  action clickable: a ripple and a focus target that do nothing. Its test is the suite's first
  `performTouchInput { longClick() }`. Rejected: a trailing info icon, which is discoverable but puts a second
  control in a slot that already means fold.

- **Home offers to record the day's measurements, and only while today has none** (N114). A row below *Start
  empty workout* opens the **daily** form directly — soreness, weight, body fat and muscle — so the thing the app
  wants every day sits where the lifter already starts, rather than behind the measurements screen's FAB and its
  question about which of N113's two records was meant. It is drawn on what is stored rather than on whether the
  lifter was asked: today's entry makes it go, deleting today's entry brings it back, a tape day does not hide it
  (the two records are separate) and a soreness-only morning does, because an entry states what it has (N113).
  Recording is not starting, so B101's withholding of the start row while a workout is open does not reach it.
  **The rule is a pure domain predicate**, `BodyMeasurement.isDailyOn(day, zone)`, and the "which local day is
  this instant" helper moved out of `RoomMeasurementRepository` to sit beside it — `findOnDay` is its second
  caller, and the row's day and the query's day drifting apart is the one failure that would read as the data
  being wrong. The home ViewModel reads the day it already captured for the *Today* heading and the substitution
  write, in the zone it captured it in, and fills one field from `MeasurementRepository.observeAll()` — which is
  what makes the row live: saving makes it go, with nothing to refresh. The destination carries the intent
  (`Measurements(openDaily = true)`, the screen seeding the form it already opens from the FAB, in
  `rememberSaveable` so a dismiss stays dismissed across a rotation), so a dismiss lands on the list rather than
  back on home. Rejected: drawing the row always and letting it open today's entry for editing — a row that
  cannot say whether the day is answered is the one thing this row is for; a second destination or a
  ViewModel-held dialog, which duplicates one screen and puts transient UI state in a database-driven flow
  (N19); and a `COUNT` query of its own, cheap only by adding a port API and a second source of "today".
  Covered by `BodyMeasurementDayTest` (the day, the two kinds and the local-midnight boundary), the home
  screen's three row tests and the measurements screen's arrival test. **The ViewModel's own combine is not
  directly tested**: a home ViewModel test would need `TemplateRepository`'s 19 and `ProgramRepository`'s 21
  members stubbed, which neither has in shared form, and the one line it adds is the predicate above applied to
  the day it already holds.

- **A program slot's ⋮ opens the template that slot names** (N120). A program is a schedule *over* templates, and
  the only way from one of its slots to the workout it points at was the library, so the slot's menu gained the
  entry the Templates screen reaches — the template editor, which is where a template is edited. The slot's
  *name* keeps the in-place preview it already had ("See what %1$s trains"), so the two gestures stay distinct:
  the tap reads a day without leaving the program, the menu entry goes and changes it. It reads "Open %1$s" with
  the template's name, because every sibling in that menu names its target (*Move %1$s up*, *Remove %1$s*), and it
  sits after the two moves and before the removal, which is that menu's documented order — order first, the
  destructive entry last and coloured (N53). Nothing is stored and the route already existed, so this is one
  callback and one `DropdownMenuItem`.

- **A planned exercise's ⋮ opens the lift itself** (N121). From a template's exercise row the entry opens the
  exercise detail — its unit, step, rest, cue and taxonomy — which meant leaving the template, going to the
  library and finding the lift; planning is exactly where a lifter notices those facts matter. It reads "Open
  exercise", beside "Remove exercise", because this menu names no lift in any of its entries — the ⋮ sits inside
  one exercise's block — and its order puts it first among the optional ones: going to look at the lift changes
  nothing, so it comes after the entries that change the round and before those that write or take away (N53).
  **It is an optional entry of the shared menu**, in the shape N81's *Add warm-ups* established, and **the live
  workout deliberately does not carry it**: `ExerciseActionsMenu` is one menu for the workout's rows and a
  template's (N71), leaving a running session to look at one lift is its own decision, and a mis-tap mid-session
  costs more than the look is worth. A test asserts the absence by the words the workout's menu would show.
  The tag registry reached its function ceiling while adding this entry, so it carries a local
  `@Suppress("TooManyFunctions")` with the reason: the principled remedy is the nested-object grouping this file
  already uses for `Programs`, `Home` and `Measurements`, and moving the template tags there is a rename across
  ninety-odd call sites — its own change, not a rider on this one. The exercise row itself was one line over its
  ceiling, so its fold label is compacted rather than a helper added (which moved the *file* to its own ceiling,
  and then put `stringResource` inside a `SemanticsPropertyReceiver` lambda, where it cannot be called).

- **Soreness is a statistic, one series per muscle** (N118). N113 had the app start recording the muscles a day
  reports sore, each with its own score, and nothing read them back: the measurements list and a session's own
  history rows were the only places they appeared, so the one number the app asks for every day was the one it
  never showed. The statistics picker now offers a series per **selectable** muscle — the taxonomy minus *Other*,
  exactly what the daily form lets a lifter choose — read from the daily record's own list. A day that does not
  state a muscle is a **gap, not a zero**, which is the rule the tape sites already follow: a line at zero would
  claim a lifter was not sore on a day they simply did not answer. The scale is the `RATING` unit the workout's
  effort, muscle feel and joint pain already plot, on the same fixed 1–10 axis, and **more is worse** like pain —
  which is the one thing that differs from every other body series, and the change that made an existing test
  fail on purpose (it names the metrics where less is better, so soreness had to be added there rather than
  sliding in). **`MetricEntry` can now take its label from the domain**: a muscle's name is the taxonomy's own
  word, which the diary, the picker and the session rows already share, and inventing twenty string resources to
  say "Quads" a second time is how a vocabulary forks. The two sources are exclusive and one is always present,
  which the registry test asserts. Nothing is stored and no transfer format moves — the data was already there.

- **A program can be read for the work it spreads where** (N119). The editor's bar now carries an overflow with
  three entries — *Muscle balance*, *Export* and *Delete* — where it carried an export text button and a delete
  icon. That is N43's order for the database's own actions: three entries with one of them destructive puts the
  one that cannot be undone last and coloured, and it stops Delete sitting a thumb's width from a button a lifter
  presses often, at the cost of a tap each. *Muscle balance* is a destination of its own that counts the
  program's **planned working sets per muscle group**, so "does this week train what I think it does" is
  answerable while the week is still being written rather than after it is over. Two rules are inherited rather
  than restated: a **warm-up is not work** (N112), so a ramp does not inflate the muscle it warms up, and a
  movement's muscle is **own-if-stated, else its category's** (N110) — which is why the read includes the
  library. A set counts once, for its primary muscle; assisted work is not split off and secondaries are not
  credited, because a set is not half a set for a muscle that assists. **Work that states a muscle nowhere gets
  a bucket of its own rather than being dropped**, since dropping it would make the rest of the plan look more
  balanced than it is. **The read is new**: the editor loads one slot's template at a time for its preview (N72),
  so this is the first thing to read every template the program's slots name. Nothing is stored and no schema
  moves. The counting is a pure function (`muscleBalance`) with its own test; the screen states counts and shares
  rather than a verdict, because a range a lifter *should* hit is a claim this app has no evidence for — that is
  the parked P2.8, which stays parked with its trigger intact.

### Fixed

- **The N107 shortening had dropped a rung's reps prefill** (B109). The move's claim that no decision was lost
  was false: the N79 sentence saying a rung's reps prefill from that same set's last performance in a previous
  training — matched by the set's place in the plan, because "what you just did" would answer with the anchor's
  reps — left with the prose while the rule stayed in the code. It is back in the N79 evidence, where the
  contract sends the argument, with the `RungRun.kt` reference the same move dropped.

- **`MIGRATION_2_3` has the migration test the rules ask for** (B110). The migration that split the body's
  record in two shipped its exported schema and no test, though every migration gets one. A schema-2 store is
  rewound to its old shape and migrated with real rows: a weight-only entry becomes that day's daily record, a
  weight-and-waist entry becomes both records with the numbers split between them, a deleted one stays hidden
  on both, and the sore table is created and takes a row keyed to the daily record.

- **The blank-site rule and the split's keying are tested again** (B111). The test named for the blank-site
  rule was stamped `kind = DAILY` when the record was split, and a daily row drops every tape column by
  construction, so neither save wrote a site and the assertion held whatever the repository did. It is a
  **tape** correction now, and the split's own rules are covered with it: a day holds one entry of each kind,
  a save replaces the sore list, a score off the 1–10 scale is refused before anything is written, and a
  delete hides the rows that hang off the entry.

- **The session delete's sore rows are seeded before they are asserted on** (B112). N113 took the sore list
  off `setReadiness` and the test was reduced to a null note while its comment and its count still claimed to
  prove that deleting a workout hides an older session's soreness. With no row written the count was zero
  however the delete behaved. The row is written through the DAO now — a live session cannot write one, but
  the rows a pre-N113 workout left are still on disk — and a second assertion checks it is live *before* the
  delete.

- **The tag file lost six dead sore-picker helpers and got two comments back** (B113–B115). The readiness
  dialog's sore list moved to the daily form at N113, and six `TestTags.Readiness` helpers that named its
  picker, rows, score controls and remove were left with nothing calling them; they are deleted, with the
  object's KDoc and a dangling reference to the row helper gone too. The comments that describe
  `templateMenu` and `slotMenu` are back above the members they describe, rather than above the two entries
  N120 and N121 inserted between them and their declarations. And `TEMPLATE_EXERCISE_RPE`'s comment no longer
  gives the effort a row of its own — N116 put it on the line the rest and the accept share.

- **A measurement comes back from an import with its soreness** (B116). The daily record's sore rows gained a
  restore path the entry they hang off did not have, so an import could un-hide a record's soreness onto a
  record nothing could read. Writing the test found the larger half: the measurements insert was the one
  import that used `ABORT` rather than `IGNORE`, so a row the device already held — live, or hidden by a
  delete the import was meant to undo — **aborted the whole import and rolled it back** instead of being
  skipped. It is `IGNORE` now, the DAO has the `softDeletedIds`/`restore` pair every other table has, and the
  parent is restored before its child.

## [2.1] — 2026-10-11 (versionCode 21)

### Added

- **The library ships a strength and bodybuilding set** (P1.1). 61 movements join the 45, taking the seed to
  106 across six new families — **Rear Delt**, **Shrug**, **Back Extension**, **Forearm**, **Adductor** and
  **Carry**. The additions fill out the powerlifting bar lifts and the assistance work around them (front,
  box, hack and goblet squats; sumo, deficit and rack pulls; good mornings; close-grip, floor and decline
  presses; Pendlay and T-bar rows; chin-ups) and the machine, cable, dumbbell, band and kettlebell work a
  bodybuilding program is built from. **Every value the pickers offer now has an exercise behind it**:
  `KETTLEBELL`, `BAND` and `OTHER` were carried by no row, and `FOREARMS`, `ADDUCTORS` and `LOWER_BACK` were
  no movement's primary muscle. **No existing row changed** and the seeder tops up on every open, so an
  installed library gains the new entries on its next start without a migration. A new unit test holds the
  shape: unique ids, every file target a category, and no equipment, pattern or muscle left unanswered. Two
  of the oldest rows are retired in the same release, so the library ships **104** — see *Removed*.

### Changed

- **The exercise picker groups movements under their category, exactly as the library does** (P1.1). Adding an
  exercise to a workout — or to a template, which shares this picker — now shows the families a lifter filed,
  folded on arrival, with the movements indented under the head that holds them and the ones in no category at
  the top level. **A head still cannot be chosen**: its tap folds it, and only a movement reaches the add, so
  N95's "a category is never offered and never logged" now holds at the tap rather than by leaving the heads
  out of the list.

- **A search opens every family it reaches into** (P1.1). Both grouped lists — the library and the picker that
  logs from it — now show the movement a query matched rather than the folded head above it, so searching
  "back squat" answers with *Back Squat* instead of *Squat · 1 exercise*. The rule lives in the grouping
  rather than in either screen, because the fold is how a list is *browsed* and a search is not browsing; a
  blank query is not a search, so the folds a lifter set stand until they type.

- **The exercise library opens with every family folded** (P1.1). The list arrives as the families it is —
  the category heads, each with the count of what is inside, plus the movements filed under nothing — instead
  of as a wall of every movement. Tapping a head opens it, and that fold survives a rotation. The editor keeps
  N91's opposite rule, where a planned exercise's first set opens so it needs no second tap; the library
  cannot use that rule at all, because it loads asynchronously and nothing would look "already there", so
  every family would open.

- **The library is a category over movements, and a movement reads its family's taxonomy** (N110). The
  **variation level is gone**: it was one `parentId` carrying two meanings, told apart by the parent's
  `rowKind`, and the narrower roll-up it bought is one the category already offers — a category's series has
  always read its movements' variations too, so **no family's numbers move**. A movement's **movement
  pattern, primary muscle and secondary muscles are its category's until it states its own**, so a family
  states what its members share and the odd one out states its own — the lunge family states Quads, and the
  walking and reverse lunges state Glutes instead. **Equipment is never inherited**, because a family spans
  equipment: the lat pulldown family alone holds a cable, a bodyweight and a machine movement. The editor now
  offers those three fields rather than hiding the ones a category supplies, and shows what *not stated*
  resolves to, because under own-if-stated a movement may disagree with its family and a hidden picker cannot
  say so. A library written by the previous build is carried across by a **data migration** that fills the
  seeded categories from the seed itself, writes down what each variation used to read from the lift above
  it, and re-files it under the category — leaving any value a lifter set alone and clearing a link that is a
  cycle rather than turning it into a self-parent. An older backup or program
  document is **flattened the same way on import** rather than refused, so the family survives the trip.

### Removed

- **Two movements that were a second name for one already in the library are retired** (P1.1).
  `Two-Arm Cable Pushdown` was `Triceps Pushdown`, and `Machine Row` was `Chest-Supported Row` — one movement
  under two names, which the picker offers side by side and a lifter cannot tell apart. **A row dropped from
  the seed is not deleted from a device that already has it**: the seeder only ever inserts what is missing
  and there is no delete for a library row, so an installed library keeps both names, and a set already
  logged against a retired id still names its lift. A backup still carries the row and a program document
  still recreates it, so the id is orphaned nowhere it is already referenced — what changed is what a *fresh*
  install ships, which is one name per movement.

### Fixed

- **An empty workout can be discarded without adding a movement first** (N41, N87). The overflow was hidden
  for a session with nothing in it, on the reasoning that an empty session's discard was already drawn in the
  body — which left a workout started by mistake, or resumed by accident, with no way out but to put an
  exercise into it. **The overflow is now drawn whenever a session is open**, and it is where the discard
  lives for every state; the empty state's own copy of the button went with it, so one action has one home.
  The discard stays **prompt-free** for an empty workout: the dialog exists to name what a discard costs, and
  there is nothing to name.

- **A workout or template row reads an unstated muscle or equipment instead of throwing** (B103). The two
  joins that carry a library exercise onto a session and a plan projected `primaryMuscle` and `equipment`
  into non-null fields, while both columns have been nullable since N103 made *unstated* a real value — so
  Room emitted no null guard and the NULL reached a non-null converter. **Any custom exercise triggered
  it**, because one is created with a name and nothing else. The fields are nullable through the domain now
  and the one screen that drew them asks the shared `taxonomySubtitle` helper, so a row that states neither
  leads with its name rather than with *Other · Other*. Both joins also resolve the category a movement is
  filed under, so a movement that leaves the muscle to its family still reads it; equipment is not
  inherited, because a family spans equipment.

- **The program document's import is pinned to the shape it now writes** (B104). N110 re-files a movement
  filed under a movement onto its category on import, which is what a document written before the change
  carries, and the test still asserted the old link — so the instrumented suite was red while the default gate,
  which never compiles that source set, stayed green. The test now asserts the flattened parent **and** the
  facts the fold writes onto the row, so the behaviour and the test agree.

- **`libraryRows`' flat branch is gone** (B105). Its `grouped` parameter existed for the pickers, and the picker
  was moved to the grouped list in the same release, so nothing under `main` passed `grouped = false` — the
  branch, its parameter and the test that was its only caller are deleted, and the search's trim is documented
  as what it is rather than as the flat branch's reason.

- **The lunge family's documentation matches the seed** (B106). Four files said the family "holds no single
  primary muscle" and had two movements stating their own; the seed gives it `QUADS` and files four movements
  under it, of which the walking and reverse lunges state `GLUTES` and the other two read the family's. The
  sentence now says what own-if-stated actually demonstrates: a member disagreeing with its family.

- **The seed's own doc counts what was added** (B107). Its KDoc said "four" equipment values and "four" muscles
  where three of each had no exercise of their own — `KETTLEBELL`, `BAND` and `OTHER`, and `FOREARMS`,
  `ADDUCTORS` and `LOWER_BACK` as a primary. The counts now match the seed and this entry.

- **The library migration clears a cycle instead of leaving a self-parent** (B108). The re-file was one SQL hop,
  so a cycle — which a file can carry — became two rows pointing at themselves rather than the link going. The
  walk now carries the same `seen` guard the import's shape rule does, and reaches the first category however
  long the chain is. Two instrumented tests hold it.

## [2.0] — 2026-10-11 (versionCode 20)

**2.0 starts a new store, and it does not read the old one.** Upgrading leaves 1.x's file
(`workout.db`) on the device, untouched, and starts an empty library-backed store beside it: **2.0 cannot
read your 1.x history, and it refuses a backup or a program document written by 1.18 rather than
misreading it.** Export from the 1.18 build first if you want the log — that build is still the way to read
it afterwards — and note that "delete everything" in 2.0 removes it.

### Changed

- **A row states what it knows, and reads the rest from the head above it** (N103).
  `primaryMuscle`, `equipment` and `movementPattern` are nullable, and **null is *unstated*** — `OTHER` goes
  back to meaning only *other*, which is a real answer a lifter gives. One rule covers all of them, the
  secondary list included: **own-if-stated, else inherit**, walking all the way up, so a variation reads what
  its movement inherited from the category above both. A row nothing states a value for answers *none* rather
  than a guess, and the editor offers a field only where no head supplies it — a picker can no longer write a
  value the resolver would ignore, which is what the old head-wins rule did to a movement's own muscle. The
  seed follows: a movement states its own muscle, equipment and secondary list and no pattern, a variation
  states nothing at all, and a new exercise or category starts with a name.

- **The detail screen reads the whole chain, not the head alone** (N103, B96). A variation's pattern and a
  muscle stated two rows up were invisible on its page; the screen now draws the resolved answer — and the
  family's secondary list is shown once, where it belongs, instead of twice.

### Removed

- **1.x's store, and everything that carried it** (N104). The database is a new file at schema 1, so the
  migration chain, its exported schemas and its suite are gone — nothing in 2.0 can reach them. The four
  retired movement-pattern names and the shim that filtered them go with it: both transfer formats move to
  v4, and the version gate now refuses a **1.x file before the decoder**, which is what makes deleting a name
  a 1.x row could carry safe. `fallbackToDestructiveMigration` stays absent: the old store is left alone
  rather than dropped, which is the whole difference between this and losing data.

- **The rest of the legacy the new store cannot hold goes with it** (N105). N104's rule — a name nothing
  can reach should not exist — reached the four retired movement-pattern names and nothing else. The
  `BACK` group the N75 split retired is gone from the enum with its `SELECTABLE_MUSCLE_GROUPS` filter; a
  session exercise no longer carries the single `jointPain` number or its free text (N63), so the rating
  editors, the history row and the joint-pain trend read the picked list alone; and `template_sets` no
  longer carries a per-set target effort (N59), so a plan's one RPE is the exercise's. The transfer format
  also reads no pre-half `rpe` / `targetRpe` field (N6), which only a 1.x file ever wrote. Schema 1 is
  amended in place rather than migrated, which is legal because 2.0 has not shipped (B16).

- **Two columns and a transfer field nothing read are gone** (N108, N109). `exercises.isCustom` and
  `set_entries.completedAt` were written and round-tripped but read by no decision: the id scheme already
  says which rows are the lifter's (seeded slugs against UUIDs), and `createdAt` is the same instant as
  `completedAt`, because a set is never completed later than it is created. Schema 1 was amended in place
  while it is still unshipped (B16). The backup also stops carrying a session's `restEndsAt` —
  device-and-moment state the restore discarded — so the codec's one documented round-trip exclusion is
  gone with it.

### Fixed

- **A failed save or delete on Measurements is surfaced** (B102). The ViewModel reported the failure on its
  error channel, but the screen never read it and `onDismissError` was never called, so a write that did not
  land said nothing — the one screen that behaved that way while every other one shows the same message
  through a snackbar. The screen now reads the channel, and the always-null `error` field on its UI state
  went with the fix.

