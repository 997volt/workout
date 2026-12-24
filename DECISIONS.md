# Decisions

Settled choices for Workout, kept out of [ROADMAP.md](ROADMAP.md) so that file stays a
queue. Nothing here is a task: each entry is a decision already taken, recorded so it is
not relitigated by accident. A decision that constrains **unshipped** work stays with that
work in the roadmap — N39's parked plan target is the one left — and moves here once the
feature ships.

Each entry states the rule, the shortest honest reason, and the alternative that was
rejected. The argument behind it — measurements, observed history, verbatim errors, the
longer case against the rejected option — is in
[DECISIONS-EVIDENCE.md](DECISIONS-EVIDENCE.md), one entry per feature id. This file states
the rule; that one argues it.

> Reviewed against the code: 2026-10-15. Bump the date when this file is checked, the way
> [ROADMAP.md](ROADMAP.md) does, so the next reader knows how old these rules are.

## Data model

- **A weight's unit is presentation, and an exercise may choose its own** (N64). Storage stays whole
  grams, which is what makes the switch free and reversible: nothing on disk changes, and a value
  typed in pounds reads back as the pounds that were typed — pounds round to the nearest tenth *from
  the stored grams*, once, rather than truncating to `220.4`. The app-wide unit lives in Settings and
  is kilograms until it is changed, so an upgrade moves no number. An exercise's own unit is a
  nullable column holding the enum's name: null is "follow the app", which is a third answer and not
  a missing one, which is why the edit form offers three chips rather than two. **Statistics and body
  measurements are out of scope by decision**: their units belong to the metric, chosen per series in
  a registry that knows nothing about exercises, and making a chart follow an exercise's unit would
  mean a series that reads differently depending on which lift was picked last.
- **The unit reaches the screen as an ambient, and reaches every function as a parameter** (N64).
  `LocalWeightUnit` is provided once at the shell and read where a number is drawn, because threading
  it through every composable between the root and the field did not fit the length ceilings this
  project enforces — the batch that added it had already split three functions for exceeding them.
  Nothing outside composition depends on it: `Weight.format`, `parse` and `stepGrams` take the unit as
  an argument, so the pure layer stays pure and testable, and the local's default is the unit the app
  shipped in so a preview or a test behaves as it always did. The allowance is named in
  [detekt.yml](config/detekt/detekt.yml) rather than left to the rule's default, so the next ambient
  is a decision rather than a habit.
- **The muscles are one vocabulary, and the split is the list** (N75, completed by N105). Adductors is a
  `MuscleGroup` entry and nothing else, because the daily sore list is derived from the taxonomy, so a
  second list of "muscles you can be sore in" would be two vocabularies for one idea. `BACK` became
  `LATS`, `UPPER_BACK` and `LOWER_BACK`, and the retired name is gone from the enum (N104, N105).
  ([evidence](DECISIONS-EVIDENCE.md#n75))
- **The shoulder rotators are a muscle group of their own** (N404, extending N75's list). Rotator work was
  filed as *Shoulders*, so a face pull's rear-delt volume and an external rotation's cuff volume were one row,
  and "how much rotator work am I doing?" had no answer that was not a movement name. `SHOULDER_ROTATORS` sits
  **after `SHOULDERS`** because the list *is* the pickers' order, is labelled ***Rotator cuff*** — the
  lifter's word, where the ask's *shoulder rotators* is the broader anatomy phrase, while the enum name keeps
  the ask so a code reader finds it either way — and is stored **by name** like every other value, so nothing
  migrates and no row is re-labelled. It joins the soreness list (a cuff gets sore, and the recovery gate
  reads that list, so a rotator session can be held on it), and the seed files the rotator movements it
  already had under a *Rotator Cuff* family rather than the lateral-raise family. **A backup carries the new
  name**, so a restore into this build round-trips it and a restore into an older one is the one-way cost of
  a name-keyed enum rather than a migration. Rejected: reusing `SHOULDERS`, which is the thing the ask exists
  to undo — the half-set-per-secondary rule (N122) would keep the two kinds of work merged; a free-text
  muscle, because the taxonomy is a name-keyed enum everywhere; and retagging an installed library through a
  migration, which would overwrite a lifter's own edits — the seed's values land only on the rows it
  creates, so an existing install keeps its filing (the new family arrives empty) and a movement is corrected
  with the primary picker or the re-file control, both of which predate N403; the face pull's missing
  secondary is what the new field supplies. ([evidence](DECISIONS-EVIDENCE.md#n404))
- **An exercise may name the step its weights move by** (N77). The ± buttons, the warm-up ramp and the
  progression offer all move a load by a step, and a machine that jumps 5 kg — or 1 kg — was always
  edited against the unit's, so the value is the movement's own: `stepGrams: Long?`, with null meaning
  the unit's. It is a property of the movement rather than presentation, so it is not cleared when the
  unit changes, and zero is refused rather than stored. Rejected: making it a setting, since the
  machine varies by movement, and deriving it from the equipment enum, which does not say how a stack
  jumps. ([evidence](DECISIONS-EVIDENCE.md#n77))

- **Weights are whole grams in a `Long`**
  ([Weight.kt](app/src/main/java/com/example/androidapp/domain/Weight.kt)) — exact 0.5 kg
  and 1.25 kg steps, no floating-point drift; units are presentational.
- **The v1 set row is `reps × weight`.** Bodyweight is reps at 0 kg — accepted, clamped,
  asserted by a test. Duration and distance are out of scope; **N15 extends this** with
  `assistanceGrams` beside the weight rather than letting a signed weight carry two
  meanings.
- **Enums are stored by name**, never ordinal, so reordering cannot reinterpret rows on
  disk.
- **Rows are sync-shaped** — UUID ids, `createdAt`/`updatedAt`/`deletedAt` soft deletes —
  so a future sync stays a decision, not a migration. A session's zone offset, the piece this
  entry used to call missing, landed with N25 (`zoneOffsetMinutes`); the design beyond the
  row shape is still parked (ROADMAP P4.9).
- **A stored zone offset is read through one total conversion** (N25, B282, B341). A row's offset is written
  from a real `ZoneId`, but a backup can carry any integer and `ZoneOffset.ofTotalSeconds` throws outside
  ±18:00. `storedZoneOrNull` range-checks in a `Long` (an `Int` multiplication overflows), and
  `storedZoneOrFallback` answers the reading zone for a row without one or with an illegal value. History,
  adherence, the program mappers and the week in review all read it (B341, B344): B282 fixed the first and
  stopped short of the rest, which is how one imported row could still kill a program flow and how a
  session performed abroad could be counted in the reader's week.
- **A merged movement is deleted, and its id remembered** (N238). A row that is the same movement as
  another is re-pointed and then hard-deleted rather than tombstoned: after the re-point it holds nothing,
  and a tombstone would be a row every library read must filter and every backup must carry for an id the
  seed will never ship again. The exception to the sync shape above is deliberate and narrow — only the
  duplicate repair and the seed's own retirement delete, and both write the id and its survivor to
  `retired_movements` first, which is what a program document exported before the merge resolves through.
  **The mapping travels in the backup** (B347): it is this device's own merge history, and a restore that lost
  it would let an old document recreate the duplicate. A ruled source has to be an import's leftover shape: a
  movement the lifter filled in is theirs.
- **A merge reports the history the picker counted, not the rows it re-pointed** (B333). The confirmation says
  how many finished sessions and live plans moved, the same reads the survivor picker shows, so one definition
  serves the number offered for a movement and the number reported for it. Counting session-exercise rows
  instead — the first cut — made the two disagree by every deleted, unfinished or repeated row, and a plan
  holding the movement twice read as two plans. Rejected: relabelling the sentence as *entries*, because the
  picker is where two histories are compared and a second unit invites reading the two numbers as one.

- **A multi-write operation is one transaction** (B345). A rating and the list it replaces, a session and
  the children a delete hides, and a finish that also clears its rest are one act each: a failure part-way
  used to leave the old list hidden with the new one absent, a live session with no exercises, or a timer
  armed on a finished workout. `database.withTransaction` is the boundary, and the retry is not a substitute
  because the first failure has already destroyed the prior value. Rejected: ordering the writes so the
  visible half lands last, which only chooses which broken state a failure leaves.

- **A rating is four named levels, never a number, and absence is not one** (N381). Soreness, joint pain and
  muscle feel — the three ratings N62, N63 and N8 introduced — are one `Level`: `LOW`, `MEDIUM`, `HIGH`,
  `VERY_HIGH`, stored **by name** in four columns (`severity` in the two sore lists and the picked joints,
  `muscleFeel` on a session exercise). The whole 1–10 scale they shared is gone; RPE's half-point scale is
  untouched, because effort was always another question. A rating nobody gave stays **absent** — no row, a
  null feel — so there is no "none" to store and no zero to draw: N32's rule that a site nobody named has no
  reading, and N113's that a day may state only soreness, both survive unchanged. `Level.rank` is arithmetic
  only (a chart's value, the gate's comparison) and is never persisted, so a level inserted later cannot
  reinterpret a stored row. **Old data is mapped, not refused**: `levelFromTenPointScore` takes 1–2 to low,
  3–4 to medium, 5–7 to high and 8–10 to very high, and `MIGRATION_26_27` and the backup reader both apply
  that table — the migration states it a second time in SQL, which `MigrationSchemaTest` pins against the
  Kotlin one. **The backup's schema version moves to 11** (floor still 5) because a field's *meaning* changed
  rather than a field being added: a v10 build would read a current file's ratings as none at all. Rejected:
  keeping the 1–10 store and drawing five words over it, which leaves two vocabularies on one value — every
  average, chart and threshold still reading a number nobody chose; and a `NONE` level, which would have to
  be drawn as the zero this app has always refused to invent.

- **Muscle feel is chosen, never assumed, and *None* is a chip rather than a level** (N381, amending 2.37's
  opening level). The dialog opens on *None* — the absence N381 stores as null — so a rating nobody gave
  saves no feel, and choosing *None* takes a recorded one away. The four levels sit beside it as one chip
  each: a level is one tap rather than a stepper's walk to it, and the whole vocabulary is visible at once.
  A picked joint or sore muscle keeps its −/+ row, because a picked site always states a level and taking
  the site off the list is what removes it; the muscle row has no site to remove, which is why the absence
  needs a control of its own. *None* is not a fifth level and writes no row: N381's rule that absence is
  absent survives, and a stored "none" was rejected there for the zero it would have to draw.

## Templates and plans

- **A plan's sets are targets, and nothing verifies them** (N14). The logged set is a
  separate `set_entries` row and is expected to differ; every target is nullable, because
  "work up to a heavy single" has no weight to write down and a zero is a claim the app
  cannot check.
- **One role vocabulary for planned and performed sets.** `SetType` gained `TOP_SET`
  rather than a parallel plan enum, so one idea keeps one name; storing enums by name meant
  no row changed.
- **A drop, a cluster or a partial-reps set is a group, and its rungs carry no targets of their own** (N79).
  The three roles are one shape — a contiguous run hanging off a working set, the run's **anchor**, found by
  adjacency rather than by a column — and they differ in the load: a cluster or partial-reps rung repeats
  the anchor's, a drop rung is the anchor's less the run's value, once per rung. The plan therefore stores
  the **value** once, on the run's first rung, so a weight per rung — rejected — cannot drift from the
  anchor, and a rung names no reps because the group's target is the anchor's. A **partial-reps set** is
  the reps squeezed out after the working set: the same no-target rung as a cluster, so the session logs
  its count and the plan names none, it counts towards volume and reps, and it is never judged, rated or
  recorded. Rejected: giving the partial set a rep target of its own — a rung's numbers are the anchor's,
  and a prescribed partial count would be a target the working set does not carry. Deleting an anchor
  takes its rungs with it, and
  **the first rung does too** (B152): it is the row the run's value is stored on, so removing it alone
  stranded the survivors with nothing to derive from and no way to put the ladder back — re-typing the value
  made the survivor rung 1 and re-valued the plan. **Only that contiguous run goes** (B339): a plan may hold a
  second ladder after a normal set, and filtering every later same-role row took it too; the removal now stops
  at the first different role, which is the definition `runAt` already reads. A cluster repeats the anchor's load **as a whole
  `Load`** (B153): an anchor giving 20 kg of assistance derives assistance and no added weight, so carrying
  only the weight half read it as a stated 0 kg and logged bodyweight while the machine was helping.
  ([evidence](DECISIONS-EVIDENCE.md#n79), [B59–B72](DECISIONS-EVIDENCE.md#b59-b72))
- **A plan's numbers are stated with the same ± steppers as a logged set's, and stay typeable** (N111).
  A target and a performed set are the same two numbers (N59), so the plan is authored with the control
  the workout already has rather than with a second one: the load moves by the exercise's own
  `Weight.stepGramsFor` (N77) in its own unit and keeps the one signed field assistance is written in
  (N15), reps by one with a floor of 1, and the effort by half a point clamped to the scale. **The field
  is not replaced by the stepper**, which is where the plan and the log deliberately differ: every
  planned target is optional (N14), blank means "the plan asks for nothing", and a control that could
  only step could never put a target back to none — the workout's RPE is step-only because a set being
  logged always states one. A plan's reps are a range where a logged set is one number, so each end
  keeps its own pair and a range stepped backwards stays the invalid state the dialog already refused
  rather than being swapped.
- **A template is living, and a session reads it at the start** (N16). Nothing links a
  session to its plan beyond the route that started it, so editing a plan changes the next
  prefill; writing targets onto the session would freeze them and make "living" false.
- **A template can keep a version, and a version is a template row of its own** (N134). A version is a plan
  with exercises and sets, so it lives in the tables they already live in, flagged by a nullable `versionOf`
  naming the template it was kept from; the templates list adds one predicate, `versionOf IS NULL` beside
  `deletedAt IS NULL`, so a version never appears among them. **Never automatic** — the lifter presses *Keep a
  version* at the moment they decide to change something — and **never edited nor restored**: it opens as a
  read-only plan, because the request is reference and a restore turns a record into an editing path whose
  overwritten state would then need keeping in turn. **It stores its own name**, because history reads the
  live template's name live (P3.3), so marking a version by renaming would rewrite how past sessions read.
  **The export carries versions and the link with them**, since the file is the only path off the device.
  Rejected: three revision tables and a migration — a version is a plan, and one nullable column is the whole
  of the difference. ([evidence](DECISIONS-EVIDENCE.md#n134))
- **A workout can be hidden from the choices without being deleted** (N214). A large library makes the pickers
  unusable, and the plans in it are still real, so hiding is a **choice filter** rather than a state of the
  plan: one nullable `hiddenAt` column (schema 9) applied by the two reads that *offer* a workout — the
  templates list, whose *Hidden* chip is the one surface that shows them, and the picker a program's day
  chooses from — while every read that resolves a workout **by id** is untouched, so a slot that already
  names a hidden plan still schedules and starts it, history still says its name, and the export still carries
  it. **The substitute picker on home keeps offering them**, because a stand-in is what the lifter trains
  today rather than what a program is composed from. **Hiding does not write `updatedAt`**: that column is
  the clock N171 reads to refuse a stale edit, and hiding changes no plan, so moving it would make every
  program carrying the workout read as changed and refuse an edit the lifter had every right to make.
  **A program document cannot carry the flag** — it is the receiving library's view, so the shared model has
  no field for it and the edit writer copies the device's value across; a document's null would otherwise
  unhide the workout on any edit that touched it. **The backup does carry it**, a plain addition with no
  version bump: a restored library comes back tidied. **Nothing the app creates is hidden** — a new workout,
  one saved from a session, or one received with a program — and *Hide* is offered only once the plan holds
  an exercise, because a brand-new empty plan is deleted rather than hidden, while *Unhide* is offered
  always so a hidden plan emptied later still has a way back. **The list's chips are modes, not a reveal**
  (N217): *All*, *Hidden* and, since N216, *Deleted* each draw their own group *instead of* the live
  workouts, with the counts read from the whole library, and a group that empties while it is selected
  falls back to *All* rather than drawing a blank list under a selected chip. The hidden row's marker is
  gone with the reveal, because a hidden row no longer stands beside a live one — the selected chip is the
  statement.
- **A deleted workout can be brought back, and a backup is still the undo** (N216). A delete is a soft one —
  the row and its planned work stay — but nothing in the app could un-hide one, so the list gains the one
  control that can: a *Deleted* chip beside *Hidden*, holding the deleted workouts with a *Restore* on each
  row. The write is one statement clearing `deletedAt` on the workout alone: its exercises and sets were
  never deleted, and a program day whose slot survived reappears on its weekday because that list joins
  live workouts. `hiddenAt` is left alone, so a workout deleted while hidden comes back hidden, and
  `updatedAt` moves, so a program document exported before the restore is refused as stale (N171) rather
  than merged into a definition that changed. **A slot removed on its own is not restored**: the day is the
  program's, and the workout it named is a separate row. **Nothing is restored automatically** — a backup
  from before the delete stays the undo for a delete the lifter meant, which is the reason the soft delete
  exists (P1.12). Rejected: a *Deleted* menu entry or a visible row, which advertises an undo this is not,
  and un-deleting on import, which would overwrite the lifter's own decision.
- **A plan is read by position, and position stays contiguous** (B72). A running session matches its
  logged sets to the plan by `setIndex` against the number logged, and a run's continuation is keyed by
  the same index, so a stored index *is* the plan's order rather than a durable id. Removing a planned set
  therefore renumbers the survivors, in the same transaction as the delete — the invariant `prependSets`
  already holds from the other direction — instead of leaving a gap that points the prefill and the rest
  rule at the row after the one they mean. **A logged row is the exception, and it is why the two spaces are
  read differently** (B157): a set's stored `setIndex` survives a soft delete and re-logging appends at
  `max + 1`, so the app's own Undo leaves a permanent hole — log three sets, delete the third, undo it, and
  the live indices are 0, 1, 3. Anything matching a logged row to a plan row therefore matches by **place in
  the ordered list**, never by the stored index, which is a record of where the row was first put and not
  where it now sits. ([evidence](DECISIONS-EVIDENCE.md#b59-b72))
- **The plan's rest and cue win over the library's; null means "the library's"** (N14,
  extending N5) — copied onto the session exercise when it is seeded from a plan.
- **A prescribed rest of zero is a value — "no rest" — and only a negative is refused** (N45,
  amending N5). The field has three states: empty inherits, a positive number is that rest, and
  zero means the exercise has none; downstream `startRest` already computes an end instant at *now*,
  so a zero rest simply never runs. It is deliberately not the rest-timer switch (N44): one is a
  fact about the exercise, the other a preference about the timer. The **default** rest keeps its
  5–3600 bound (N21) — an app-wide zero would take the rest out of every exercise at once, which is
  the switch's job — and a stored zero is displayed as a word rather than `0:00`, which reads as a
  rest that has run out. ([evidence](DECISIONS-EVIDENCE.md#n45))
- **A new planned set starts from the last one, and there is no Duplicate** (N46, narrowed by N81). *Add
  set* in the template editor opens the set dialog on the last set, so a plan is extended by confirming
  rather than retyping and *any* count is reachable. **Duplicate** doubled (1, 2, 4, 8), left the odd
  counts to manual adds, and appended the whole plan, ramp included, into an order `setIndex` exists to
  keep. The accepted cost is that prefilled values look like saved ones, so "Add set" then Save without
  touching a field is a plausible accidental double-add; the title says it is adding and the list behind
  it shows the count.
  ([evidence](DECISIONS-EVIDENCE.md#n46))

- **Assistance is a magnitude in its own column, never a signed weight** (N15).
  `weightGrams` stays non-negative so volume stays `weight * reps` and contributes nothing
  rather than subtracting; the editor shows one signed number and steps that, so the weight
  column cannot go below zero. ([evidence](DECISIONS-EVIDENCE.md#n15))
- **`Load` stays a two-property `data class`; it cannot be a `value class`.** Inlining
  means storing one signed number, which N15 rejects, and it would buy nothing because
  `parseLoad` returns `Load?` and is boxed anyway. ([evidence](DECISIONS-EVIDENCE.md#n15))

- **RPE is half-points in an `Int`; the feel and pain ratings are not** (N6, extended for
  9.5). `19` is exactly 9.5; it refuses anything finer than a half rather than rounding,
  because a rounded 9.3 would claim something never measured. The column is `rpeHalves`.

- **A scheduled plan is a living template, not a dated instance** (N16). Dated instances
  would add a plan-per-date entity, plan generation and skipped-week handling for a
  comparison the logged sets already allow; several plans may share a day. Its *scheduled thing* is a
  program's slot, and the template's own weekday pin is gone (N56) — a template has no order, no
  next-up and no adherence to belong to, so the day lives where the schedule does.
  ([evidence](DECISIONS-EVIDENCE.md#n16))
- **A history row is headed by the weekday and the date, and says which plan it was** (N57, N58). The
  headline is the locale's short weekday plus the `MEDIUM` date, read in the session's own zone: the
  weekday is what a lifter navigates by, and the month heading above already carries the month. The
  template's name joins the supporting line, read **live** from the template row rather than
  snapshotted onto the session — so a rename relabels the past and a soft-deleted template still names
  the workout it was. A column on the session was rejected: it costs a migration and changes only the
  half (a rename) that is already accepted. The line therefore **wraps** rather than truncating, since
  the name is the part that cannot be inferred from the workout.
  ([evidence](DECISIONS-EVIDENCE.md#n57))
- **A day is a scheduling fact, and a template carries none** (N56). The N16 pin was the weaker of two
  places answering "what am I doing on Tuesday", so the column, the `setWeekday` path through DAO,
  repository and editor, the `pinnedFor` fallback and the backup DTO's `weekday` went with it. A
  program's slots are the only source of a dated plan; with no active program there is then **no *Today*
  list**, which is the point rather than a regression. Getting a day back means putting the template in a
  program, which is the rule being stated.
  ([evidence](DECISIONS-EVIDENCE.md#n56))
- **Looking at a planned workout and starting it are two gestures** (N55, N127). A card's own name is
  the one place a workout can be seen before it is begun, and a card used to offer only the start. The
  field and *Start* are separate targets. What the name
  opens is a **read-only dialog of the workout's ordered exercises**, which settles the choice the
  roadmap left: a template's only destination was its editor, and reading a plan does not need the
  power to rewrite it. Reusing the editor with a read-only flag and previewing on a screen of its own
  were both rejected — the first for putting every target one mis-tap from a rewrite, the second for a
  destination holding a handful of names with nothing to do on it.
  ([evidence](DECISIONS-EVIDENCE.md#n55))
- **A session's exercise order is its own, and it is written as it changes** (N54). The template is
  never touched, so a rack taken on one afternoon cannot rewrite every future run. Persisting the order
  with the session is the decision — a repeat (N48) copies the session's own order, and a process death
  mid-session keeps the order that was arranged. Rejected: an in-memory order written at *Finish*, which
  would show one order and store another if the app died.
  ([evidence](DECISIONS-EVIDENCE.md#n54))
- **The next set is stated on the workout screen, and *Log set* writes what is on it** (N59, superseding
  N51 and restoring B7 for this path). The values the plan and history prefill are the exercise block's
  own fields, so they are read and changed before anything is committed, and the button beside them
  carries no values because the fields beside it *are* the values. Rejected: N51's editor in front of
  every set, which put a dialog between every set and a button whose label could not describe what it
  wrote. ([evidence](DECISIONS-EVIDENCE.md#n59))
- **An exercise's rare actions live behind its own overflow, and what cannot be done is not offered**
  (N53). *Superset with above* was a text link in every exercise header and *Delete* an icon beside
  *Done*; both are rarely used, and the header is read constantly mid-session, so the two of them cost
  more attention than they earned. The action moved rather than changed: Delete keeps its confirmation
  (B2), because removing an exercise takes its sets with it and has no undo, and pairing keeps its
  row-0 exclusion (B28) and its absence on a done exercise (N7) — the exclusion is now the *entry* not
  being offered rather than a control that writes nothing, which is the same rule N54's move entries
  follow at either end of the list.
- **An exercise says when the plan's work is done, and the control goes on logging** (N52). Past the
  last planned set the exercise kept accepting sets with nothing to say the plan had been answered;
  the answer that existed was the finish's review, after the workout, and that is gone (N305). The plan is the template the
  workout was started from, so the moment its last set is written *Log set* becomes **Log extra set**
  beside a notice. Nothing closes — logging another set is still what the control does, and ending the
  exercise is the **Done** already in its header (N7) — because the extra set is stated by the same
  fields as any other, and a modal would interrupt the next exercise's first set for something the
  lifter may simply read and walk past. The rule is "no plan
  never says done": an empty workout, or an exercise added by hand, has no plan to have finished, which
  is why the count is null rather than zero, and why it is read from the plan the session was seeded
  from rather than from whatever the row now sits beside (N54).
- **"No dead weight" is strict about APIs that exist to be tested, lenient about tests'
  instruments** (D2). `Weight.step`, `DataResult.map` and `successUnit` went, with the
  tests that only exercised them; `ExerciseDao.insertAll`, `softDelete` and
  `CrashLogStore.latest` stay, because a test calling a method to arrange or read its
  subject is a caller. An accessor whose only reader is the test asserting on *it* is not:
  the line is what the API is for, not where it is called from.
  ([evidence](DECISIONS-EVIDENCE.md#d2))

- **A per-exercise trend plots the number that moves, and says which way is forward**
  (N17). Load series come from *working* sets only; a set with no added weight is not a
  load; an assisted series is the session's *least* assistance, labelled "less is more".
  The one-rep-max estimate is Epley's, from the heaviest working set, refused beyond twelve
  reps and rounded to the nearest half-kilo. ([evidence](DECISIONS-EVIDENCE.md#n17))

- **The JVM tests are not forked across JVMs** (D1). Measured slower at roughly six times
  the CPU, and most of the task is compilation and Robolectric merging, which forking
  cannot overlap. ([evidence](DECISIONS-EVIDENCE.md#d1))

- **A test tag arrives with the test that asserts on it** (D4). Tags already applied in
  production and asserted by nothing are kept rather than swept, and the change that next
  touches one pays it off. A new tag without its test is a finding; a tag mapping to no
  control is deleted on sight. The backlog's size is deliberately not recorded: it drifts.
  ([evidence](DECISIONS-EVIDENCE.md#d4))

- **The role for the next set is armed in the fields that state it, and clears itself** (N19, moved by
  N51 and again by N59). The picker used to sit beside the button that wrote the set in one tap; with
  logging stated by the next set's own fields, the same choice is made among them, before the write —
  so N19's rule (a role is a decision about one set, and nothing lingers past it) survives the move
  unchanged. The pending-role-per-exercise
  alternative stays rejected for the same reason it was: it makes transient UI state part of a
  database-driven flow, and a composable holding the armed role is smaller than a store would be.
  ([evidence](DECISIONS-EVIDENCE.md#n19))
- **The pending set's role follows the plan, and the picker overrides it for one set** (B48,
  amending N19). The plan's next unlogged set arms the role the way its reps and weight already
  prefill, so a template that opens with a ramp records warm-ups as warm-ups; N19's "clears
  itself" still holds, with the plan rather than a hard-coded working set as the resting value.
  A second pass that rewrote the logged sets from the plan was rejected, because N14 holds that
  a logged set is the record of what happened and may differ.
  ([evidence](DECISIONS-EVIDENCE.md#b48))
- **One predicate decides whether a ramp can be built, and the guard and the action both read it**
  (B50, N28). A weight merely *typed* is not a weight a ramp can be taken from — an assisted set
  stores `0` kg, and a working weight at or below one loadable step has no lighter warm-up — so one
  `warmUpRampFor` call hides the button and refuses the write together. A guard predicate beside an
  action predicate was rejected: it is what produced a control that reported success over no change.
  ([evidence](DECISIONS-EVIDENCE.md#b50))

- **The finish reports only a stall, and the review is gone** (N305, amending N20 and deleting N131's
  comparison). The review read back totals, ratings, readiness and a comment that history already shows, and
  the one number it existed for compared the session to a living plan — with auto progression (N299) the
  prescribed side could already be the next target, so the comparison was not only the least useful moment
  but the least reliable number. It was **deleted rather than moved to history**: keeping it honest would
  mean storing the prescription with the session — the fix N20's second rule named — and that schema buys a
  number that changes nothing about the next session; history compares against what was actually done
  instead (N306), not against what a plan says today. What the finish still says is the one fact the session
  cannot show — a lift that has stopped moving (N304) — in a compact dialog in the review's place. It is
  shown only for a workout of an **active weekly** program, only when a run **just** reaches three (so it is
  not a popup after every session a stall persists — the program editor and weekly review carry it from
  there), and it lists every stalled lift of that workout. **N310 amends this**: the list is a decision —
  each lift's *Deload this lift* / *Replace this lift* hands off to the plan editor, which owns the edit,
  while the finish itself stays one-shot (the program editor and weekly review carry the ongoing state).
  **The note prompt stays** — it is input, and the finish is the only
  place a workout comment is written.
- **History compares a session to the last one, by place, and stores no copy** (N306). The review's
  comparison was against the plan, which is a living thing (N16) and may already have moved (N299); what a
  past session can honestly be measured against is what was actually done the time before. Each of this
  session's sets reads the previous session's set in the same position — ordered by the stored index, because
  a query's order is not an order — through `previousPerformance(exerciseId, currentSessionId)`, the same read
  the workout prefill makes, with the viewed session excluded. **No schema**: a snapshot of every past
  performance would add a table whose only reader is a line of text, and the read is already there. A movement
  with no earlier session says nothing rather than zero, a set with no counterpart in the previous session is
  not compared, and an unchanged set says "same as last time" instead of three zeroes. **The load compared is
  the number the set's own field states**, not the bodyweight-composed load a bodyweight row displays: the
  lifter's weight changing is not the lifter doing more on the bar. The delta is derived from the state rather
  than stored with the row, because history is editable and a corrected set must disagree with last time by
  the corrected amount.
- **A per-lift deload is a plan edit the lifter asks for, with a deterministic arithmetic** (N307, amending
  P3.10's "never computed"). P3.10 said a deload is a week the lifter marks; the per-lift answer is the other
  scale — a lift whose plan has not moved for three sessions (N304) can be made lighter without touching the
  week. The decision stays the lifter's: the action is on the stall card, the confirm shows the before → after
  before any write, and the other programs that name the plan are named only when there are any (decision
  5a). What the app adds is the **arithmetic**, and it is one function the confirm and the write both read:
  N = the stand-alone working sets, keep `min(N, max(2, N − round(0.3N)))`, drop the later anchors and their
  rungs, three of the movement's own load steps on every kept set, assistance instead when the set is
  assisted, the range's floor for a counted set with a range, and nothing on a warm-up, a rung or a hold's
  seconds. The undo is the **whole edit** (decision 4a): the deload's removals share one deletion timestamp,
  so one restore takes them back together, and the kept targets are rewritten from the captured before. The
  plan is the new baseline; the auto switch, its baseline and the reset are untouched, and the reset's literal
  behaviour — restoring its captured targets on the surviving sets — is left alone rather than special-cased.
  The stall's [PlanStall] now carries the plan's exercise id, because the card's action must know which row it
  edits; the weekly review hands the same target to the program editor (N310), which owns the confirm and the
  undo.

- **A replace is a new plan row, not a renamed one** (N308, distinguishing N291's session substitution). A
  session substitution changes one workout; a replace changes what the plan names, for every future session,
  while the old movement's history stays the history it was. The row is **added at the old position with new
  set ids** and the old row is soft-deleted rather than the exercise id being rewritten in place: the Auto
  progression baseline names the old sets, so a Reset after a rename in place would write the old movement's
  targets onto the new one (the B303 rule would make the stall clear for the wrong reason too). The old
  baseline rows are now skipped and the new sets carry none, with no baseline code. The plan keeps N307's
  trim (the survivor rule and the warm-up clearing), the rest, superset group and target effort; the cue is
  cleared because it was the old movement's; the kept rungs keep their ladders. The kept work sets are seeded
  **by place** from the new movement's last finished session — its weight, assistance and fixed reps, or its
  hold — and a place with no counterpart is cleared, not guessed from the old plan; **Empty** is the
  deliberate other choice, keeping the plan's reps and clearing the loads (N309's marker and prompt). The
  category suggestions are the old movement's `parentId` family, movements only, minus the old row and the
  plan's own; an unfiled movement has none and the browse picker is the way out. The confirm names another
  program only when the plan is shared, and the undo takes the new row and sets back and restores the old row
  (decision 4a). The weekly review/finish hand-off goes through the program editor first (3a), so the undo
  lives on the plan screen. **The plan editor reaches the same sheet** (N378): the row's ⋮ gains *Replace
  exercise* and pushes the one route N308 already has — no second flow, no second confirm, no second undo —
  with the editor as its parent, so the result comes back to the plan screen and it owns the undo. That
  screen has **no program in scope**, so the sharing warning excludes nothing and names every program that
  schedules the plan, which is the fact this entry point needs. The entry is the template's alone: a running
  workout substitutes a movement for today (N291) and must not gain a control that rewrites the plan under
  it.

- **A plan can say "find the weight", one session at a time** (N309). The weightless prescription is a
  one-shot marker on the plan's exercise, not a permanent "no load": the next session must start **blank**
  — history and the 20 kg default are not the guide — and then the number is either found or abandoned. The
  marker is a column on `template_exercises` (migration 24 -> 25) and an additive, defaulted backup field;
  it is **not in the shared program document**, because it is a transition like the auto switch rather than a
  prescription (7a), and a file written before it decodes as never marked. Empty (the replace) and the plan
  editor's *Find the weight* switch both clear the working sets' load — and the warm-ups' targets — keep the
  reps and target effort, and set the marker; the switch is the same prescription outside the replace flow.
  The prefill reads the marker: the first set of the session has `weightKnown = false`, so the field opens
  empty, the reason line names the plan alone, and *Log set* waits; once a set is logged, "what you just did"
  is the source again. The finish asks per marked plan — *"Use today's weights for Bench Press? 3 sets, top
  65 kg"* — and the plan edit is **Use**: the plan's own work sets by place take the performed weight and
  assistance, a substituted row is skipped and extra sets truncated (decision 6a), reps, range, hold and
  target effort stay, and the marker is cleared in the same transaction. **Not now** clears the marker and
  leaves the plan weightless. The marker is consumed at the finish, not the start, so an abandoned session
  tries again. No baseline work: the auto switch, its baseline and the reset are untouched.

- **The finish's stall notice is a decision, and the list is every lift** (N310, amending N305 and N237).
  N305 made the finish information-only because the only answer was the week-level creator; N307's and N308's
  plan edits gave it the answers it was missing. Each stalled lift on the finish now offers **Deload** and
  **Replace**, and neither writes the plan from here: the workout hands off to the plan editor (the deload
  confirm or the replace sheet) and is replaced by it, so the confirm, the shared warning and the undo stay
  in one place — decision 3a. **A recovery hand-off is the exception** (N377): it is pushed, not replaced,
  so the workout stays behind the editor and can ask its next severe notice when the editor returns; the
  stall hand-off still replaces. *Done* is do nothing, which is a decision too and stores nothing. N237's "one
  stall, not a list" is amended for the same reason: the card now lists **every** stalled lift, each with its
  run length and both actions, because hiding the second lift made the card say less than it knew; the
  week-level "lighter week" stays a secondary link at the bottom, and the finder gains the program-wide list
  (distinct by the plan's exercise row, so a template used by two slots answers once). The card's actions are
  offered on any program; the finish sheet stays active-weekly. The calibration prompt still runs before the
  stall notice, and the hand-off is a navigation, not a background write. **The stall hand-off stays
  one-shot**: the card lists every stalled lift, but its ongoing state is carried by the program editor and
  the weekly review, so one replacement is the answer. The queued card is the recovery card's, because a
  joint rating lives only on the session (N377).

- **A plan can earn a set back, and only the lifter adds it** (N311). The trim's counterweight is a plan
  edit with evidence, offered and never automatic. **The extra set**: the plan prescribes N working sets and
  the session logged N+1, in the session just done and the previous finished one — so the suggestion is that
  the plan is one set short rather than that a day ran long. **The comfortable plan**: in the session just
  done and the two before it, every working set *earned a step* through the progression offer's own gate,
  not a fresh reading of the RPE field (decision 1b), with no stall open. **The offer each session is measured
  by is the one it was trained under** (B471), so a plan auto progression has moved does not hide the pattern
  the sessions earned. The gates are shared: no open stall
  (a deload answers a stall, not more work), the plan's work-set count below **six** (decision 8b; the
  editor can still add more by hand), and a deload workout earns neither. The finish says one at a time, the
  extra set first because it is the lifter's own work, and only when the pattern **reaches** its threshold:
  the session before the pair (or the fourth back for the comfortable) must not already have held, or an
  earlier Done said it. There is no stored "dismissed" state — the card on the program editor and the weekly
  review carries the rest while the rule holds. The write appends one NORMAL working set after the plan's
  last: from the logged extra set's weight, assistance and reps for the extra trigger, from the last kept
  set's target for the comfortable one; the plan's effort stays, one transaction, undo from the same
  snackbar, and the plan takes effect next session. No auto volume: the auto switch, its baseline and Reset
  stay exactly as they are, and an automatic volume step would be its own opt-in later.

- **A recovery gate honours a stated fact; it never measures recovery** (N377). Joint pain and soreness are
  the lifter's own records for one exercise and one session. **Joint pain** at 4 or more holds the auto step
  (reps, load or a hold's seconds) and the earned-set offer; 7 or more also asks the finish's deload/replace
  question, one lift at a time while the rest wait. A recovery hand-off leaves the workout behind the plan
  editor so the next card can be asked when it returns; the joint and the lifter's score are the reason. The
  queue is workout state: a process death after the session is stored ends it, as it ends the finish's other
  prompts, while the ratings remain in the session's history. **Soreness** holds only the offer: a sore
  primary muscle above 4, or a sore secondary at 6 or more. **Muscle feel gates nothing**, because 10 is
  *fully worked*, not *recovered*. The day is the daily record as it stood at the session's start (a record
  older than three days is stale), read in the session's own zone and mapped through the plan row's muscles.
  A held session is not one of N311's clear sessions, so it breaks the pattern, and the Done snackbar and the
  plan card read the same verdict. **The thresholds are levels since N381** (amending N377): pain holds from
  *medium* and asks the deload question at *very high*, a sore primary muscle holds the extra set from
  *medium* and a sore secondary from *high* — the same asymmetry in words, on a boundary a lifter can
  actually state. **Nothing writes a set count and no hold is stored**: the gate is derived,
  and the plan editor keeps every edit and its undo. **This is not N22's rejected rotation**: that chose the
  next template from fatigue and hid the reason; this keeps the session's plan, withholds one offer for one
  lift, and states the lifter's own rating. A recovery score derived from volume or feel is still rejected.

- **An encrypted export is a password-derived container, not a Keystore key** (N294). The Data section offers
  a second export beside the plain one: the ordinary backup JSON is wrapped in a self-describing JSON envelope
  (version, KDF, iteration count, salt, nonce, ciphertext), and PBKDF2-HMAC-SHA256 with 600,000 iterations and
  a 16-byte salt derives the AES-256-GCM key (12-byte nonce, 128-bit tag). The password is never stored, and
  the envelope's version and KDF are checked before the cipher runs; a wrong password and an edited ciphertext
  are one refusal because GCM cannot tell them apart. **Android Keystore was rejected**: a Keystore key cannot
  leave the phone, and a backup whose key stayed behind would be unreadable on the replacement device that is
  the reason to make one. The plaintext export and import stay for existing files; the encrypted file is still
  the backup document, so the backup schema does not move — only the container has a version. The automatic
  backup stays plaintext, because encrypting it would need the password stored on the device; this is the
  manual export for a folder another app syncs.
- **Settings live in `SharedPreferences`, not DataStore** (N21) — integers, booleans and two
  small maps owned by one process; writes are **committed**, so the screen never reports a
  save that did not reach disk. The move is warranted when a setting needs a schema or a
  migration, and the goal map — one line per metric — is still short of that.
  ([evidence](DECISIONS-EVIDENCE.md#n21))
- **A setting is a device preference; a metric target is training data** (N21, N39). The rest,
  the cue, keep-screen-on and the statistics range are not exported, so a fresh install returns
  the default rest to 90 s. A target is authored rather than chosen, so it rides in the backup
  and "delete everything" clears it; leaving it out was losing it on every restore, in silence.
- **A movement's answer to *Done* is training data** (N235). *App default*, *Ask*, *Apply at Done*
  and *Off* live on the movement rather than in the settings, because the answer decides what the
  app writes into a plan — the same line the entry above draws. The device setting is the default
  it overrides, and a restore must not silently return a movement to *Ask*, so the answer rides in
  the backup while the setting does not.
- **The default rest is a bounded choice, not a number field** (N21) — zero or a negative is
  not a rest and longer than the session is a mistake, so the repository refuses anything
  outside 5–3600 seconds as `DataError.Invalid`. (It used to argue from the value becoming an
  alarm; the alert is gone with N26, and the bounds are still right.)

- **Progression is not double progression** (N22, withdrawn by N59; N50/N74 put a gated version back).
  Adding reps to the plan's rep ceiling and then the smallest loadable step was rejected: a percentage
  rule needs a true one-rep max this app estimates rather than measures, a linear weekly add ignores
  missed sessions, and assisted work inverts the direction. The offer that exists is earned from the
  plan's own target RPE and asked at *Done* (below).
  ([evidence](DECISIONS-EVIDENCE.md#n22))
- **The app suggests; it never writes, except inside a program the lifter switched to auto** (N299).
  A silently applied suggestion is a programme decision taken without the person training, and this
  app is a log, not a coach — so the default is unchanged. Auto progression is one program's switch,
  the same N74 step the lifter is already offered, and every write is a row that can be read back
  and undone. The exception is the lifter's, not the app's.
- **Warm-ups are excluded from progression too** (N17, N22) — a warm-up is not the
  work a target is measured against.
- **The progression is asked at *Done*, and the plan's own target RPE is what earns it** (N50). A plan's
  working set carries a target RPE (N14, N59), and where **every** prescribed working set was performed
  with its reps met at or under that target the session had room in hand, so *Done* offers the next step
  as the lifter's choice: the smallest loadable step, or a rep — and **only a rep where the plan names no
  added weight**, because an assisted set stores the machine's help as a magnitude with zero kilograms
  and a bodyweight set stores zero, so neither has a load a step can raise: offering `0 → 2.5 kg` there
  would write a weight that `Weight.display` then hides behind the assistance. *Every* prescribed set is
  **the plan the screen showed** — the template's own rows, since N73 removed the slot's — where a slot
  that overrode one of three sets used to make "every" mean one and pair it with the wrong performance. **N74 amends both halves of that**: every set was judged as one, and the single
  step always landed on the last of them, so a set that answered the plan earned nothing when a sibling
  missed and the dialog named no set at all. It is not N22's rule restored — that computed from the rep
  ceiling alone and offered itself beside the next set, where this one is conditioned on the session's own
  effort and waits to be asked; **N74 brings N22's shape back inside the range, still gated on that
  effort**. An unrated session or a plan with no target RPE suggests nothing rather than guessing.
  **Where there is no plan there is no prompt at all**: a next step is something only a plan can ask, so
  *Done* simply finishes the exercise. **The rating is never on this path** — *How did that feel?* is
  opened from the exercise's own row, when the lifter reaches for it, because asking on the way out asks
  at the moment the answer is worth least.
  **Accepting writes the plan** — the template's planned set, for a program start and a direct one
  alike, because a slot prescribes nothing of its own (N73) — because the plan is what the next run
  reads; a "next target" stored on the session was rejected as the forward view N16 removed. The write carries the **set's own**
  stored effort rather than the exercise's number the rule read, so a plan whose one field is cleared
  later is not resurrected by a copy the accept left behind.
- **Progression is offered per prescribed set, inside the plan's rep range** (N74, amending N50). *Done*
  states one row per working set, and a set performed with its reps met at or under the exercise's one
  target RPE earns its own step whatever its siblings did. The range decides the direction: below the
  ceiling a set earns the **rep**, at the ceiling the **weight** and the climb restarts on the floor.
  Rejected: N50's single exercise-wide step on the last set, because a set that answered the plan earned
  nothing when a sibling missed. ([evidence](DECISIONS-EVIDENCE.md#n74))
- **A plan's terms include its load, and a step starts from what was actually lifted** (B258, amending N50
  and N74). The offer was gated on reps and the exercise's target RPE alone, so a set answered at a bar
  lighter than the plan named earned a heavier target on top of work the prescription never reached; and
  the load step was the plan's stored number plus one, which for a set done above the plan wrote a target
  the lifter had already beaten — 140 kg beaten by 150 offered 142.5. **A set performed below the plan's
  load earns nothing**, not even the rep, because a climb on a bar the plan did not ask for is still a
  step the set did not earn, and the row states the difference it measured. **At or above it the step is
  the smallest value of the plan's own grid above both**, so the plan follows the lifter without leaving
  the grid its other rows sit on — the principle the rep direction already holds ("one past what was
  actually done"). Only like is compared: a set that states assistance carries a machine's help rather
  than a bar's kilograms, so its load is left out of the judgement and the answer is the one the rule gave
  before it read loads, which also leaves bodyweight and load-less plans, holds, warm-ups and rungs where
  they were. ([evidence](DECISIONS-EVIDENCE.md#b258))

- **A set done above the plan's load is offered the weight, and B258's grid has a top** (N397, N398; amending
  N74 and B258). N74's range decided the direction alone, so a set below its ceiling earned the rep and the
  weight waited — even where the session had already lifted more than the plan names, answering 12 kg × 10
  with 10 kg × 11: a prescription below the work that earned it, and the one branch where B258's "never a
  target the lifter has beaten" did not apply. **Where the performed load is above the plan's the weight is
  offered beside the rep**, and the offer records which number is stale, so *Done*'s pre-pick and auto
  progression repair the load while the rep stays available to take by hand; accepting it writes what the
  ceiling writes, the range restarting on its floor. Rejected: the weight *replacing* the rep, which discards
  the climb on a small overshoot and removes the only way to say "one heavy day"; adopting the performed load
  silently, which moves two targets; and moving the change into the prefill, which cannot tell a back-off set
  from a stale plan. **The same reading bounds the grid**: a set more than eight of the plan's own steps above
  its load is a mistyped number, so it earns nothing and the row says what to check — measured in steps rather
  than as a ratio, which cannot tell a 2 kg physio plan from a 200 kg squat. Rejected: capping the target at
  one step, which loses a genuine jump with nothing said.
  ([evidence](DECISIONS-EVIDENCE.md#n397), [#n398](DECISIONS-EVIDENCE.md#n398))

- **Auto progression is the same step, written by the program the lifter switched on, and every write is
  a row** (N299). A program carries a boolean; with it on, *Done* applies every step the N74 rule earned —
  per set, no down-adjustment, holds/bodyweight/assisted unchanged — and finishes the exercise without a
  dialog. Resolution is movement → program → device: the movement's own answer (N235) still wins, then the
  program whose **template** the session names, then the device's Ask/Apply/Off. Resolving through the
  template is what lets a start from home, the template list or a repeat count, and what survives a resume;
  a shared workout is one plan, so the step moves for every program that names it. **A block is never
  offered the switch** (N303): its weeks are the creator's own order (N174), so the app would be adjusting
  a prescription mid-block, and the same reason that keeps a block out of N300's calendar exemption (B398)
  applies here. The resolver enforces it too, so a restored file cannot switch a block on. **N326 settles what
  that leaves**: the resolver filters the auto *program's* kind, not where the session was started, so a
  block workout whose template a weekly program also schedules is adjusted through that weekly switch — one
  plan, and the switch the lifter turned on is the consent — and a weekly program that is no longer active
  still resolves its templates, because a start from the library is one of the starts template resolution
  exists to cover. The follow state is home's; the switch is the lifter's. **No down-adjustment is
  deliberate**: a miss holds, and a stall is still N237's card to answer; a back-off would be a separate
  rule. **The switch and the baseline are device state in the backup, not the program document**, because
  importing a program must not start writing on the recipient's device. Enabling captures every scheduled
  set's current target as the baseline; reset restores it. **N396 removed the write log the note's undo read**:
  the button is now an edit, the plan editor owns the targets, and a step is the same validated plan update a
  manual edit makes. Enabling also shows a preflight from
  [ProgressionRule.kt](app/src/main/java/com/example/androidapp/domain/model/ProgressionRule.kt): what will
  move, what needs a target effort or reps, and which movements answer for themselves. **A built deload
  week is outside the program** — separate templates, and a workout a live deload week names earns no
  progression step at all (B400), so it writes nothing even though the 6.0 effort N300 writes would open
  the N74 gate — an exempt week is still the program's own training, so it does not suppress auto; the
  lifter's performance does. A substituted row is never paired with a plan (B395), so a stand-in writes
  nothing.
- **The auto-progression note reads back every prescribed set, with the reason each one earned or did not**
  (N299, N373, N395). The note used to list only the sets it moved and one sentence for a batch that moved
  none, so a three-set plan read as "something moved" or "nothing moved" and the sets that stayed put were
  invisible. Every prescribed set now has a row in the *Done* question's order: a moved set keeps its
  before → after, an unchanged one says what the rule measured (the same sentence the *Done* question uses,
  with N226's shared-reason rule collapsing one repeated reason above the rows), and a set the write did not
  reach says *not written* rather than borrowing a verdict it did not get. Extra work the plan does not name
  is left out — it is not a plan change. **The stall run stays one line above the sets** (N392): it is a fact
  about the lift across sessions, and a set that earned nothing states its own reason rather than repeating
  the lift's state as if it were the set's. The moment carries the frozen prompt, not a re-read of the plan:
  the plan has moved by the time the note is drawn, so a re-read would lose the measured reason and could
  disagree with the offers the batch answered.

- **The auto-progression note's way to correct a step is the plan editor, not an undo** (N396). *Undo* was a
  second write path: an auto step wrote the plan and a log row in one transaction, the note kept the log's ids,
  and taking a step back had to refuse once the plan had moved again — a guard that made the button fail
  exactly when a lifter had already tried to fix the target another way. *Edit* opens the session's plan in
  the template editor **at the lift and the set** the note names (N405, amending this); the editor owns the
  targets, their validation and its own write boundary, and the note consumes itself because the before →
  after it states is about to change. The note reads back one row per set (N395), so the hand-off carries
  the moved set's id and the editor opens that set's dialog once on entry: the range the note changed is a
  tap below the block, and landing on the block made the screen look read-only. The
  editor is **pushed**, so the session and its rest stay behind it and one back returns (N234). The note's
  write log, its undo transaction and its `progression_writes` table are deleted with the button — the log's
  only reader was the undo, and a table, a backup field and two guards kept for a control no screen offers
  are dead weight. A note whose batch wrote nothing keeps *Dismiss* alone; a stall's plan actions are the
  finish's deload/replace (N310). Rejected: keeping the log for a future undo (an API the app would carry
  with no caller); editing inline in the note (a second plan editor duplicating the shared set dialog and
  the plan's write rules); the program-editor hand-off (it opens a deload/replace decision, not a neutral
  target edit, and needs the program id for a decision this button is not making).

- **A planned set says it can be edited** (N406). The row's only control was the delete bin: its tap opened
  the set editor — the door every planned set has had since N46 — but nothing on the row said so, and the
  tap carried no `onClickLabel`, so a sighted lifter read the plan as read-only and a screen reader heard a
  text row with a delete action. **One action, two signs**: the row's tap is named, and an edit control
  beside the delete carries the same words — a number where the set has one, and the role where it does not
  (N112) — and both open the same `TemplateSetEditor`, so there is one editor rather than two. Rejected: a
  hint line above the rows (chrome on every plan screen saying once what a control says where it matters);
  an inline editor (a form per set, and the dialog's one write boundary scattered across rows); and a long
  press (N117 already spends it on a head's facts, it is invisible, and it has no control to announce).
  ([evidence](DECISIONS-EVIDENCE.md#n406))

- **A stall is an exercise, not one of its sets** (N304, amending N237). The prescription that has stopped
  moving is the fact a deload answers; which set missed and how is a detail that changes session to session —
  one set short this week, the load short the next — so a rule keyed on the set *and* the reason never added up
  for a lift that kept failing. The unit is the exercise. A session counts when the exercise logged at least
  one prescribed working set, and it is a **no-progress** session when *every* logged prescribed set missed for
  a measurable reason (reps, effort, load, hold); a session with any logged set that met the plan is progress
  and ends the run, **including a set that topped out** — the plan has nothing left to raise there, and a lifter
  doing exactly what it asks must not be told to deload for ever. **The plan a session is measured against is
  the one it started under** (B471): the prescription is stored with the session exercise when it is seeded,
  because auto progression moves the living template at *Done* and would otherwise turn every session that
  earned a step into a miss; a session from before the snapshot falls back to today's plan. The pairing is
  still the offer's (B305), so a logged rung is extra rather than the stand-in for a work set; a session that
  logged no prescribed set is absence and neither counts nor breaks the run (B304). **Only a plan that can
  progress is judged** — no target effort, no reps, or nothing to move are
  `ProgressionRule.progresses == false`, and the fix for those is a plan, not a deload. **A movement whose own answer is Off is never counted** (N235): the app was told not to
  touch this lift's plan, and that is a different statement from the device-wide setting, which is a preference
  about offers rather than a decision about this lift. Rejected: keeping the reason on the card — with several
  sets and reasons the sentence would have to pick one, and the deload it suggests is addressed to the exercise.
  The count keeps growing past three, so a card can say a lift has gone five sessions without moving.
- **A superset is a group of exercises performed in rounds** (N24). The model is a
  nullable `supersetGroup: Int?` ordinal on `session_exercises` and `template_exercises`; a
  separate `superset_groups` table would need its own ordering and a join on every read and
  expresses nothing more, while the ordinal survives reordering because `position` already
  carries the workout order. A group of one is not a group, so nothing is labelled.
- **Round semantics: the rest belongs to the round, not the set** (N24). After a set the
  app moves to the next member with no rest and starts the rest after the **last** one,
  otherwise pairing defeats itself; the rest is the group's longest member or the app
  default, and labels are giant-set notation: A1, A2, A3. **A member whose plan is used up is caught up**
  (B154): two members need not prescribe the same number of sets, and once the shorter one logged its last
  the round could never close again — so the rest silently stopped being armed for the longer member's
  remaining sets, with nothing on screen saying a round was holding it back.
- **A major release may start a new store instead of migrating one** (N104). 2.0 opens a **new database
  file** at schema 1 and never opens 1.x's, so there is nothing to migrate and nothing to truncate:
  `fallbackToDestructiveMigration` stays absent, because the old store is left **alone** rather than
  dropped, and the 1.18 build remains the way to read it. The migration chain, its exported schemas and its
  suite go with the store they belonged to — a schema file nobody migrates to is a contract with no
  counterparty. **The price is stated rather than hidden**: the app cannot read its own 1.x history, both
  transfer formats set a floor at 2.0 and refuse an older file *before* the decoder so the refusal reads
  "written by 1.x" rather than "corrupt", and **"delete everything" deletes the 1.x file too**, because user
  data must not survive a clear in a file no screen mentions. It is affordable **only** while the only log in
  existence is the author's; the first time another person's history exists, the same change is a migration
  by the book.

- **A new column joins the backup codec in the same change, and the codec is guarded by a
  round trip** (N24's preparation). The hand-written codec omits a column it does not know
  without erroring — three silent losses so far (N9, N15, N16) — so
  `BackupCodecRoundTripTest` asserts every field of every backed-up entity survives
  entity → DTO → entity, with no exclusion left: a session's runtime `restEndsAt` is not a field
  of the file at all (N109).
  ([evidence](DECISIONS-EVIDENCE.md#n24-codec))

- **A body percentage is at most 100%, and a tape site has a ceiling** (B359). The schema can hold any integer,
  and the form used to accept any non-negative decimal, so a typed 183 for 18.3% became a real 183% reading and a
  tape site could be 9999 cm — values from which the derived fat or muscle mass exceeds the body it came from.
  The limit is one constant shared by the form, the repository and the backup validator; the field shows the range
  and the save is refused while a typed value is outside it. Rejected: clamping the number, which would store a
  reading the lifter did not type.
- **A backup is one snapshot, and its work runs off the UI thread** (B346). Export reads every table in one
  read transaction, because independent reads could copy a set without the session exercise it hangs off: the
  file looked complete and the import then failed the foreign key and rolled the whole restore back. Import
  decodes, shapes and validates on IO, and reads `visibleSetIds` inside the write transaction, so the inventory
  and the write see the same store. **Crash logs are read after the snapshot** (B379): they are diagnostics, not
  training data, and their file I/O must not hold the database transaction open. The export file is the only
  escape hatch; an almost-consistent one is worse than a slow one.
- **A backup's values are validated before any of it is merged** (B342). The import bypasses the write
  boundaries by design — it restores rows, it does not re-perform them — so the checks those boundaries hold
  run once over the decoded file instead: a counted set needs a positive rep count, a hold states seconds and
  no reps, loads and RPE are in range, body percentages stop at 100%, tape lengths have a ceiling, and a zone
  offset or epoch day must be representable. The file is refused before the transaction and the preview names
  the first rows, so a hand-edited or foreign file is corrected rather than half-imported. Rejected: clamping
  a bad value silently, which would store a number the lifter never wrote. **A file written before the limits
  is accepted as-is** (B374): those values were valid to the build that wrote them, and refusing the whole file
  would lose the lifter's only copy. The format carries an additive `limitsVersion` (0 for an old file, 1 for
  a current one), so the strict pass runs only on current files; an old file's preview says its out-of-range
  values will be restored and can be corrected afterwards. The read-back of an automatic backup runs the same
  validator, so "last backup" means a file the import will accept.
- **A transfer file's version is read before its body is decoded** (B62). Both codecs used to decode the
  document and only then compare its version, so a file from a newer build failed *inside* the decoder —
  on an enum name this build has no constant for, which is exactly the data a version gate exists for —
  and the lifter was told their file was corrupt when its only fault was being new. The gate reads the
  version out of the JSON tree first, then hands the element to the decoder, so "newer" and "corrupt" are
  two answers rather than one. The rule that a bump is needed when a newer file could carry data an older
  build cannot represent applies to **every** format, not only the backup: the program document's version
  moved to 2 in the same change, having been left at 1 when the split muscle names and `SetType.CLUSTER`
  began travelling in it.
  ([evidence](DECISIONS-EVIDENCE.md#b59-b72))

- **A transfer file's version moves for a change of meaning, not for a defaulted addition** (N134, N137,
  N141). The codec tolerates unknown keys only because the version is read first (B62), so what protects a
  downlevel build is the version and the shims, not the decoder. `versionOf`, `goalKinds` and `activity` were
  all added without moving it, and a null default reads as "not a version", "no kind" and "a workout" — what
  those rows already meant. `goalPeriods` is read by an older build through the `goals`/`goalKinds` maps the
  file still writes, so nothing is lost there. **`activity` is the one with no shim**: an older build has no
  constant for the name, and `ignoreUnknownKeys` means it decodes a swim as an empty workout rather than
  refusing the file. That is the accepted cost — refusing a whole backup to protect one defaulted field is
  worse, and a file is restored into the same build or a newer one — but a field whose absence would
  **mislead** rather than merely be absent moves the version instead.
  ([evidence](DECISIONS-EVIDENCE.md#n141))

- **A migration is amended only while its version has never shipped — and the cost is
  real** (B16). Room refuses a database whose stored identity hash no longer matches, so a
  device that ran the amended version must be wiped; the alternative, a 16→17 migration, is
  correct but adds a version step to prove for data that exists only on developer machines.
  ([evidence](DECISIONS-EVIDENCE.md#b16))

- **A write is judged on what it creates, not on what is already stored** (B59). The plan boundary
  re-checked every rung rule over all of an exercise's stored rows, so a plan written before those rules
  existed — a drop run whose value column arrived null — was refused the moment anything in it was
  touched, and could be neither read nor corrected. The comparison is per set id and per problem: an
  untouched row is left as wrong as it was, a new row is judged on its own, and a write that makes an
  existing row worse, or moves a problem to another row, is still refused. The alternative — a migration
  that backfills a value — invents a number the lifter never gave and silently moves the whole ladder, so
  **a nullable column with a defined reading beats a plausible default**.
  ([evidence](DECISIONS-EVIDENCE.md#b59-b72))

- **The rest cue stays inside the permission-free envelope** (N27). `Vibrator` needs
  `VIBRATE`, so the cue is view-level haptics plus an in-process tone, and keep-screen-on
  is a window flag; a stronger cue is a permission, to be taken deliberately rather than as
  a side effect. ([evidence](DECISIONS-EVIDENCE.md#n27))

- **A removed feature still cleans up after itself** (B37, B40). The pre-N26 notification
  channel is deleted on every launch by one idempotent, permission-free call; documenting
  it as accepted instead leaves a trace of a deleted feature on a user's device to save
  four lines. ([evidence](DECISIONS-EVIDENCE.md#b37-and-b40))

- **A measurement is one entry per day, edited rather than added to** (N32, amended by N113 to one per
  **kind**). Several per day makes "what did I weigh today" a question with more than one answer, and a
  second reading is nearly always a correction of the first; the day is the local day it was taken, which
  is N25's rule for a session's time. Since N113 the record is two records — a daily one and a tape one —
  so a day holds one of each, and a tape day edits its own row rather than the one the scale wrote.
  ([evidence](DECISIONS-EVIDENCE.md#n32))
- **The body's record is two records, and soreness belongs to the day** (N113). A *daily* entry holds what
  a day says about the body — soreness, weight, body fat, muscle — and a *tape* entry holds the sites. They
  are separate because they are taken on different days and ask different questions, which is what one form
  could not be: **the weight stopped being required**, because a soreness-only morning is a real entry, and
  the form asks for what its own kind states rather than for everything (`statesSomething` is the rule
  *Save* reads). **Soreness is here rather than on the session** (N62's list, moved): it is a fact about the
  body's recovery, and a session could carry it only on a day that was trained — the rest day, when it is
  the thing worth writing down, had nowhere to put it. The rows an older session recorded stay on it and
  keep reading in history. **Both kinds ride one table and one export list**, each row carrying only its own
  kind's numbers, so the statistics screen's body and tape series keep reading one list — and the transfer
  format moved to 5 with its floor, because a weight that may be absent is a field whose meaning changed
  rather than one that was added.
- **An unmeasured tape site stays blank** (N32) — carrying a value forward is
  indistinguishable from a measurement and draws a flat line through a site nobody
  measured.

- **A rating is read back one site at a time, and the site is the joint *and* the side** (N130). The trend
  used to be one number per workout, so a rating that records **which joint, which side, how much** (N63)
  was reduced to an average about no particular joint: "left knee 6, right knee 2" charted as a 4, which is
  neither knee. The picker now offers a series **per site** — *Left knee* and *Right knee* are two, and a
  central joint is one — which is N118's answer for soreness and for the same two reasons: a per-metric
  filter would have to be answered twice, at the workout level and again per lift, and the stored choice
  stays one id. **Both of those levels get it**, because the average dropped the joint in both: the workout
  series reads a whole session's ratings for that site, and the per-lift one reads that lift's own points
  (N17). **Two series can now share a label**, so the picker carries a heading per group — the trigger shows
  the label alone, and without headings the two *Left knee* entries were indistinguishable before and after
  choosing. A site a session did not name is **null, not zero and not the overall worst**: a knee nobody
  mentioned has no reading, and a zero would draw one. Each site reads the session's **worst** score for it
  rather than a mean over the movements that reported it — N63's rule one level up, because three exercises
  that hurt the same knee are one sore knee, and averaging reports it as milder than any rating given. The
  overall *Joint pain* series stays: it answers "did this session hurt", and the sites answer *where*.
  ([evidence](DECISIONS-EVIDENCE.md#n130))

- **The release artifact is executed, not only assembled** (N270). The build job proves R8 *shrinks*; it does
  not prove the shrunk APK starts, and a stripped Hilt or serialization member is exactly the failure a release
  can ship while every unit test passes. The nightly/dispatch instrumented job builds a debug-signed release,
  installs it after its debug suite and drives home → Settings → home through the exposed test tags. The key is
  ephemeral; the certificate check still belongs to the release machine.
- **The fast half of CI runs on every change, the emulator on a schedule** (N269, N30). A full nightly-only
  pipeline left pull requests and Dependabot changes unverified and made branch protection impossible, while
  the emulator is still the expensive, flaky half. `build` and `docs` run on `pull_request` and pushes to
  `main`; `instrumented` stays on the nightly and the pre-release dispatch, which is the run RELEASING waits
  for. Rejected: running the emulator on every PR, which would mostly report on the runner.
- **CI runs nightly and before a release, not on every push** (N30). The emulator is the
  one piece of infrastructure that has failed without a test running, so a per-push run
  would mostly report on the runner; the per-change guard is the local gate set in
  AGENTS.md, and the nightly run catches drift a local run cannot see. A release dispatches
  the pipeline first ([RELEASING.md](RELEASING.md) step 5), and the concurrency group
  carries the event name so a release dispatch and the nightly run cannot cancel each
  other. ([evidence](DECISIONS-EVIDENCE.md#n30-ci))

- **The emulator runs with VM acceleration, and that is what the flakiness was** (N30).
  Four different infrastructure failures shared one cause: the runner user is not in the
  `kvm` group, so the emulator fell back to software emulation. A udev rule grants the
  group access and `-accel auto` takes it. The API-level trade is split by trigger rather
  than paid every run: the nightly keeps the fast `aosp_atd` image at API 34, and the pre-release
  dispatch runs **API 36**, the highest API with a published `default` image. The app targets 37, but no
  default or `aosp_atd` 37 image exists, so 37 is compiled and linted rather than executed; the release
  instructions say so, and the minimum API 26 has no CI runtime at all (N271). ([evidence](DECISIONS-EVIDENCE.md#n30-emulator))

- **A series is described once, in the metric registry** (N35). Labels, units, formatters,
  groups, bars-or-line, axis-at-zero and better-direction all live in one place, because
  twenty-one series across three screens and three query shapes is what made "show
  everything" expensive. The existing enums stay and the registry references them —
  `TrendMetric` is what a workout's ratings are read through — since replacing them would
  be a rename dressed as a refactor.

- **A bar starts at zero; a line follows its readings** (B498, amending N38's axis rule). The zero anchor
  belongs to the **encoding**, not to being a load: a bar's length is the quantity, so a truncated baseline
  would misstate the magnitude while looking zero-based, while a line is a position and its axis labels state
  the values. The rule had been derived from `isLoad`, which is true of the bars *and* of a heaviest set, an
  estimate and an assistance — so "Heaviest set" drew a lifter's 100 → 107.5 kg as a flat line across a tenth
  of the figure. Both halves now derive from the one predicate that decides bars, so they cannot drift. The
  bodyweight chart already fitted its line; the app had been giving a 100 kg body two different treatments
  depending on which screen drew it. Rejected: a heuristic that anchors at zero only when the readings span
  more than some fraction of their size — the same series would change axis as a lifter's window moved, and
  nobody could say what the axis meant.
- **A plan's target is one line per level, named by every plan that asks for it** (B498, amending N39). Several
  templates prescribing the same weight drew the same line on top of itself and were named once each under
  the figure, which is what a lifter with a few programs saw as "a lot of horizontal lines". The lines are
  grouped by the level they ask for and the line beneath the chart names the plans together ("Push day, Upper
  A 105 kg"). Two plans at *different* weights are still two lines: that is a difference worth seeing, and
  N39's rule that a prescription has no period is unchanged.
- **Arriving at Statistics with a lift selects estimated 1RM** (N35). An Exercise series
  means nothing until a lift is chosen, and of the eight exercise metrics 1RM is the one
  that answers "how is my bench going" — the heaviest set ignores reps, and volume rewards
  a long session over a strong one.

- **A gap is distance, and the line breaks at it** (N37). On a time axis a straight
  segment across missing weeks is a claim about weeks nobody measured; this is where the
  app deliberately differs from the tool whose shape it borrows.

  **The gap is a moment of that series, not a day of the calendar** (B221). A tape entry is not a weigh-in, and a
  daily entry that left the weight blank states nothing about weight, so neither is a moment of the weight
  series: a body metric's series holds only the entries that state it, and the line runs between them instead of
  stopping at every day something else was recorded — the shape the chart already drew for a day with no entry
  at all. A **tape site, a soreness score and a joint site keep the break**, because there the entry *is* a
  moment of that series and "nobody said" is what a gap states; a skipped site is not a second site's value.
  Rejected: materialising every day of the window as a reading so a skipped weigh-in broke the line — that turns
  a line chart into stubs and treats a calendar day as a measurement nobody made. Compared with N137's periods,
  which a lifter may now enter in the past: a period is *stated*, a weigh-in is *recorded*, and only the second
  is a point.
- **The figure can be given the screen, and it is a dialog rather than a route** (N201, B219). The card's height is
  the screen's choice; expanding overrules it for a moment without losing the range and metric just chosen, which
  leaving the screen would. The expanded figure is the **same composable** as the card's — the axis, the line and
  the scrub have to agree about the same points, and a second drawing is how they stop. Its height is a fraction
  of the **window** a dialog is drawn in, not the display setting: `LocalConfiguration` can disagree with the space
  the dialog actually has, and lint has a rule for exactly that. The dialog may take most of the window and its
  **body scrolls** past that: a fraction plus a title and the card's extras has no room to spare on a short window,
  and the alternative to a swipe is clipping what the expanded view was opened to show. The header — the name and
  the way out — is outside the scrolling body, so the exit cannot be scrolled away.

- **The moving-average window is one control, not three chips** (N211). Three chips inside the figure's card were a
  fourth row for a setting most readers choose once; the control names the window on screen and opens the three,
  the shape the range's *More* already uses. The card is the figure and its axis, and everything that changes what
  the figure shows sits one tap behind a control that says what it currently is.

- **The expanded figure carries the card's extras** (N204). The dialog used to be the figure and a close button, a
  thinner answer to the question the card answers: the window it averages over, the time it spans and the plans it
  draws are one composable (`ChartExtras`) drawn in both places now. A second copy is how the two readings of one
  series stop agreeing, which is the argument every shared formatter in this file already makes.

- **A site list is grouped by joint** (N205). Twenty-four rows in one column is a scroll, not a choice: the reader
  who opens *Joint pain* already has "which joint" in mind, so each joint is a heading with its three sides under
  it — and the headings are `Text`, like every other thing a screen reader has to read in this menu.

- **The summary numbers follow the figure, and the time axis has a middle** (N208, N209). Three numbers between the
  metric and the chart cost the figure a row, and they summarise the window the figure draws — so they come after
  it. The axis's two end dates said nothing about the time between them on a range wider than a week, so a tick at
  the middle is named as well; the ticks are real `Text` beside the figure for the same reason the axis is.

- **The scrub's value is announced, and the expanded view says its name** (N206, B213). A readout that only exists
  while a finger is on the figure is a value a screen-reader user cannot have, so it carries a **polite live
  region**: the value is read when it changes, not on every frame. The canvas stays decorative — it is blanked for
  the reader — but the **frame** around it carries *Previous reading* and *Next reading* custom actions, because an
  announcement a finger alone can move is still half a feature; the steps go to the next **recorded** reading, skip
  a gap, and stop at the ends rather than wrapping. The expanded dialog is **named as a pane title** ("Weight
  chart"), not only as a heading inside it, so it is not an unnamed window with a close button.

- **The point being read is drawn on the figure, not only named under it** (N203). The readout answered *which*
  value; the eye still had to find the place it belonged to. A line down the figure and an emphasised dot mark the
  same point the text names, drawn **before** the series so the dot is never hidden by the line it sits on, and
  the pointer's line is thinner than the data because it is a question rather than a reading.

- **A finger on the figure names the reading under it** (N200). A phone-sized chart cannot hold a label per
  point, so the figure answers a touch instead: the nearest **recorded** reading — a gap is never the answer —
  is named below it as a date and a value. The readout is real `Text` beside the canvas rather than paint on it,
  because the canvas is blanked for a screen reader; and the arithmetic is a pure function (`nearestReadingIndex`)
  with its own test, because "did the touch read the right point" is not something a gesture test can assert.
  **A drag that is more vertical than horizontal belongs to the screen** (B211): the scrub reads only the
  horizontal place, and consuming a drag that was the scrollable's made the figure a dead zone on the page. Nothing
  is consumed until the direction is past the touch slop, so the first move that says "scroll" reaches the column.

- **The series menu opens on a group, and a joint site is one row away** (N199). The four groups are the only
  split whose size never changes, so the menu is a group choice and then that group's list rather than one
  eighty-item column with headings — the headings said *which kind* of series a word was, which a group choice
  says better. **The twenty-four joint sites are one row**: they are a second question ("which site?") behind
  *Joint pain by site*, at the workout level and the per-lift one, so both lists are their own series; each
  group also keeps its overall *Joint pain* series, and the picker names the difference (N412). A search still
  reaches a site directly, because a filter that hid the thing typed is not a filter.
  ([evidence](DECISIONS-EVIDENCE.md#n412))

- **The series menu can be searched, the search reaches every group, and it matches the group's name too**
  (N198, B210). The menu is every series the registry holds, so a list of headings was never going to be short
  enough: the headings say which *kind* of thing a word is (N130), and the filter says which one you meant.
  Typing "body" finds weight without the lifter knowing the word "weight", which is why the match runs over the
  group's label as well as the series'. A query is **not scoped to the group on screen**: the group chips choose a
  list to browse, and typing replaces that list with every group's matches, each row naming the group it came from
  — otherwise a series in another group answered "nothing matched", and the two *Left knee* entries were the same
  two words again. The chips wait while a query narrows, because a selected group over a list of all of them would
  be a label that lies. The field lives inside the menu and takes focus, because a search box in a menu that
  cannot be typed into is a decoration.

- **The lift picker ranks what is about to be chosen, and a failed history read only unsorts it** (N394). A
  per-lift series is chosen from the library's movements, and the list was a `DropdownMenu` in name order — so
  a real library was a hundred rows against a chart, and the lift just trained sat wherever its name fell. The
  picker now draws an index the ViewModel builds: the current lift pinned first whatever its history, then the
  movements the library's last-trained map knows newest first (N230), then the rest alphabetically. The order is
  derived from state rather than sorted inside the composable, because it is what the picker *is*, and a second
  derivation is how the rows and the control's label stop agreeing. A **failed last-trained read is an empty
  map, not an error**: the picker falls back to alphabetical and the screen stays up, because an order the
  reader did not ask for is a convenience and not a reason to refuse a screen that still works.

- **The lift picker is a full-height index, and its search reaches past the disclosure** (N394). A dialog rather
  than a route, the argument N201 made for the expanded figure: choosing a lift is a moment inside a series, and
  leaving the screen for it would lose the range and metric just chosen. It takes the full height because the
  list is the library — a platform-width menu is what outgrew the dropdown — and the header, the search and the
  scrolling list each get the room they need. Its **search covers names and families and every lift the picker
  offers, whatever the disclosure shows**: a filter that answered "nothing" for a lift under the closed
  *All movements* would be a search that lies, and a hit found by a family's name says which family it came
  from, the rule the series menu set (N198, B210). A family head stays selectable only where the metric reads a
  family (N97, B98), and its row says so. The *All movements* disclosure is drawn only when something is above
  it: with no current lift and no history the alphabetical library is the list, because a control that only
  opens the whole list would be a picker that opens on one row — which is also the shape a failed history read
  leaves.

- **The recently read series are three selections, written when one is chosen** (N212, B226). The row above the
  picker is a shortcut to the series actually read, so it is remembered across launches: each entry is the
  metric's id, then its lift's id after `|` where the metric reads one, and the entries go in the settings file
  as one newline-joined value, because the **order is the meaning** and the list is bounded — a table would be a
  Room migration for a preference, and this store's own rule is that a *growing* collection is what moves it.
  A per-lift series is the metric **and** the lift: storing the id alone made two lifts' volume one chip and
  restored whichever lift happened to be on screen. Only an explicit selection records, a lift choice records
  once the lift exists, re-choosing moves a selection to the front without a twin, and the reader drops an entry
  this build cannot offer — an unknown metric, a lift-less Exercise entry from the old format, a lift the library
  no longer holds — dedupes, and keeps three. The current selection is one of the chips and reads as selected,
  and the row waits for a second, because one chip repeating the picker's label is not a shortcut.

- **A pinch narrows the window around the point pinched, inside the readings** (N213, B227–B229, B236). The
  gesture reports a scale and the centroid across the figure; the ViewModel turns that into whole days around
  the pinched point. The point is a fraction of the **plotted** span — the axis the finger is on — not of the
  range's empty ends, and the scale applies to that span; a pinch that would leave a single reading is refused,
  because the figure cannot draw a trend from one and the card would empty while the row said *Custom*. The
  window may leave the range that was chosen — zooming out is how you see more — but it never leaves the
  **recorded readings**: it starts no earlier than the metric's first reading and ends no later than its last,
  and it never shrinks below two days, because one day cannot show a change. A pinch becomes a **custom** range,
  because a window the finger chose cannot be named by a rolling kind. The write is one settings commit after
  the fingers settle rather than one per motion event, a range chip chosen while it waits cancels it, a failed
  write is said rather than silently reverting, and the settled window is written only once the store reports
  it back so the chart does not flash the old one. The record count and the overview follow the settled range,
  not each motion event.

- **The range is one row, and the rare windows are one control away** (N197). Seven chips wrapped three to a
  row spent two rows on a control used once a visit, and every one of them read as equally likely. The three a
  thumb reaches for stay out; six months, a year, all time and custom sit behind one *More* control, which takes
  the active range's own name while it is chosen — a window must never be selected and unsaid. Custom still asks
  its dates before it applies, because an unbounded window makes a chart look broken rather than empty.
  **Its end opens on today** (N379): "since August" is the window a lifter asks for, so the day it runs to is
  pre-filled and only the start is left to pick; a range that already had a start keeps it, and a start after
  today holds Apply and says which end to move (N332). Today is the statistics ViewModel's `TimeSource` day,
  carried in the state rather than read in the composable — the chart behind the dialog was windowed by that
  clock, and a second one could disagree with it around midnight. The block export's own custom range is not
  Statistics and keeps both ends blank.

- **The figure's height is the screen's, and its scale sits beside it** (N196). The chart component drew at one
  fixed height because every caller until statistics was a sparkline in a card; statistics' subject *is* the
  figure, so the height is a parameter — the adherence breakdown keeps the small one it was designed around —
  and the default is still the sparkline's, so a caller that has not thought about it changes nothing. The
  axis's numbers moved from a row *under* the chart, where "min" and "max" said nothing about which end of
  the line they meant, into a gutter against the figure, and gained the middle. They stay real `Text` rather
  than paint inside the canvas: the canvas is blanked for a screen reader, and three numbers are the part of a
  chart that is a sentence. **Their height is handed to them rather than filled** (B259): the gutter asked for
  `fillMaxHeight()` on a page that scrolls, where the constraint is infinite and the modifier resolves to
  wrap-content — the row took its height from the canvas and the three numbers stacked in a line at the plot's
  top, naming no height at all. A scale has to be given the height it reads against. **And the figure's own
  height is the window's** (B261): statistics drew it at a fixed 180 dp for years — a fifth of a phone's screen,
  on the screen whose subject it is — because the constant was picked when the card carried a row of window
  chips. It takes 30 % of the window now, inside 220–340 dp so a short one keeps the dates and the actions and a
  tall one does not get a second expanded view; the expanded figure's 55 % is the one that must stay larger,
  which is what makes *Expand* mean something. **That promise outranks the floor** (B263): held at 220 dp
  unconditionally, the inline figure was the larger read on every window under 400 dp — 220 against the expanded
  198 on a 360 dp landscape phone — so *Expand* shrank the figure, and the floor's own reason (keeping the card's
  dates and actions visible) failed with it, because a figure that takes 61 % of a short window costs exactly
  those rows. The 220 dp bound is therefore a bound on the *preferred* height: the answer is capped below the
  expanded figure, and a window too short for the floor gives it up.

- **The statistics page states the series before its evidence** (N221, amending N36 and N208). The average and
  the trend are summaries of the whole window rather than evidence for it, so they do not live behind the
  readings' disclosure: they sit under the figure, Average then Trend, and the metric's target follows them —
  *Target rate* for weight, where the goal itself is set on Measurements, and *Target* for a metric with no
  rate. The window total keeps N208's place after the figure and moves above the readings, so the page ends on
  the rows it is made of. **The disclosure states its state**, because a label that carries the count and an
  icon that carries the direction reach a screen reader as neither. **The figure's two "how much do I read"
  controls share a row** (N222): the window the average is taken over and *Expand* each had a line of their own
  under the dates, and one row now holds both, which is the card reading figure, dates, actions.
- **The tab you are in is the way back to its own front page** (N223). Selecting a **different** tab keeps
  N34's behaviour: its saved back stack and its destinations' saved state come back, so an exercise looked up in
  Library, a workout opened in History or the Statistics lift being compared all survive the round trip. Selecting
  the tab **already showing** pops to that tab's root instead, keeping the root's own entry — and with it the
  ViewModel, so the metric and the scroll are still there — and saving nothing, so switching away cannot restore
  what the tap closed; at the root the tap changes nothing. **Always-reset was rejected**: it would drop the
  Library search and scroll, the Statistics selection and any typed-but-unconfirmed editor field, and would leave
  a wrong tap with no way back. A root that arrived with arguments — `Statistics(exerciseId)` pushed from a
  workout, which the bar highlights as Statistics but which is a reading of one lift — falls through to the
  ordinary switch rather than counting as the front page. **"Arrived with arguments" is asked against the tab's
  own route** (B265): the front page is the entry that route builds, and every tab route is constructed with its
  parameters at their defaults, so the test is whether an argument differs from its declared default. "Does any
  argument hold a non-null value" was the earlier reading, and it was right only while `Statistics(exerciseId =
  null)` was the one tab root carrying an argument — a root with a non-null default, the shape
  `Measurements(openDaily = false)` already has, would have read as a screen pushed on top of its own tab. The rule
  needs **the tab the bar is showing** supplied: a screen pushed inside a tab is not a tab, and the back stack is a
  restricted API from app code, so `switchTab` takes it from the caller, which is also what keeps the button and
  the answer from disagreeing. **That tab is one piece of state with two writers** (B264): the route the stack
  settles on, and the tap itself — because a tab **restored at a detail** settles on a route that names no tab at
  all, and without the tap's write the next tap on that tab would read as a switch. `TabHighlight` holds it, saves
  it by name, and is asserted on its own, because rendering the host needs Hilt and every screen.
  ([evidence](DECISIONS-EVIDENCE.md#n223))

- **Delete everything rebuilds the navigation graph** (B502, an exception to N223's saved stacks). Clearing
  data removed the rows, but every tab's saved back stack still held screens naming them, so returning to
  Workouts could render a deleted program. The shell now keys its `NavHostController` **and its `NavHost`** to
  a generation and increments it from its own observation of a successful clear — not from the Settings screen
  that started it, which the clear can outlive (B470) — the rebuilt graph drops all saved tab stacks and their
  ViewModels, lands on Workouts' home and shows the deletion notice from the shell itself. The host is
  keyed with the controller because keying only the controller left the rebuilt entries visible but never
  started; every screen sat at its initial loading state until the process restarted. Rejected: clearing each
  tab with `clearBackStack` or `popUpTo`, which removed the Settings stack the clear was running on, or let
  the Workouts root restore its saved children; a per-tab `restoreState = false` only hid that on one visit,
  and letting the Settings route own the reset deferred it whenever the clear finished after that screen was
  left. This is not an ordinary tab switch, so N223's preserved-stack rule still holds between switches.
  ([evidence](DECISIONS-EVIDENCE.md#b502))

- **The moving average's period counts readings, not days** (N40). A seven-day window for
  a lift trained twice a week would often average one reading, and a window that is
  sometimes empty is worse than one whose unit is stated on the control.

- **Test tags are exposed as resource ids** (N38–N39). A device-side tool addresses a
  control by *identity* rather than coordinates, so a tap lands on the control or fails
  instead of hitting its neighbour; the cost is that tags become visible to accessibility
  tooling, which is what an annotation meant for tooling is for.
  ([evidence](DECISIONS-EVIDENCE.md#n38))

## The workout screen

- **A set editor's answer names the set it wrote** (B352). A screen-global "succeeded" flag cannot tell one
  block's dialog from another's, so a write that landed while a second dialog was open closed the wrong one.
  The outcome is the written id (the new-set sentinel for an add), cleared before the write so an equal id is a
  new emission, and the effect closes only a dialog whose open value matches it. The same shape the workout and
  history editors use.
- **An editor whose dialog survives a rotation also keeps its draft** (B349). A form's open flag has to be saveable so a
  rotation does not close it; once it is, the values in it are part of the same decision, and a plain `remember`
  silently reopens the form on the stored values and loses the correction. The measurement fields, its picked
  day, the set editor and the exercise editor each carry a `Saver` (or a list/map saver) keyed to the row, so a
  different opening starts fresh and a rotation does not. **The host is part of the same decision** (B376):
  saving an id and deriving the row keeps history's set editor, the template planned set and the measurement
  edit open across a rotation; a saveable draft behind a host that closes is not saved at all. Rejected:
  closing every dialog on rotation, which turns a configuration change into a discarded edit.
- **An edit's answer is consumed by its editor, and one answer is one opening** (B284, B340). A dialog closes
  on the write's answer, so a refusal keeps the values the lifter typed; the answer therefore has to be
  state the screen can observe across a recomposition. It is **not** left sticky: equal values conflate in a
  `StateFlow`, and a second successful edit of the same set produced no new emission, leaving the dialog open
  and silent. The next edit clears the previous answer before it writes, so the flow goes Written → null →
  Written and the second success is an event the editor can see; its `saving` flag is saveable so a write
  that lands across a rotation still closes the editor it belongs to. **History's editor follows the same rule**
  (B350) rather than dismissing on the tap. Rejected: a one-shot channel, because
  the answer also has to survive the recomposition that draws the dialog, and a callback that consumes it
  added a parameter to an already parameter-heavy screen (N285).

- **A workout with something in it is discarded behind a prompt, and the prompt says what it costs**
  (N41). **The empty workout keeps its prompt-free discard** because there is nothing to lose, and it lives
  in the same overflow as every other session's: the way out is in one place whatever the workout holds (see
  N87). **An activity is never "the empty workout"** (N143): it holds no sets by construction, so `isEmpty` is
  true for exactly the session a lifter deliberately recorded — and an unconfirmed tap deleted the day with no
  undo while the same action on a workout with one set asked first. The prompt-free branch asks *did nothing
  happen*, not *does it hold sets*, and an activity is the case that tells the two apart. A workout
  holding sets asks first and names the count, and when it was started from a program slot it says
  the second consequence: only a *finished* session settles an occurrence (P3.5), so dropping out is
  a miss rather than no workout at all. The action sits behind the top bar's overflow rather than
  beside *Finish*, which is the control a lifter reaches for mid-set. An undo was rejected: the
  session is soft-deleted, but restoring one would have to un-settle nothing and re-open a workout
  the user asked to be gone. ([evidence](DECISIONS-EVIDENCE.md#n41))
- **The rest timer can be switched off, and off means it never runs** (N44, extending N21 and N27).
  A rest is still shown — the exercise's own prescription as a fixed label, falling back to the
  default rest — with no countdown, no ±15s and no chime. The end instant is simply never written
  while the switch is off, and a rest already running is cleared when it goes off; hiding a live
  countdown behind a static number would be the timer still running, which is the reading this
  rejects. It is a preference about the timer, not a fact about the exercise, so it stays distinct
  from a prescribed rest of zero. ([evidence](DECISIONS-EVIDENCE.md#n44))
- **The progression question is a preference, and it is on until it is turned off** (N66, extending
  N50). *Done* still offers the next step a plan earned, because that is what the app has done since
  N50 and a preference that arrives off would silently remove a feature. It is off when the lifter
  says so, and off means the exercise simply finishes: the prompt exists to change the *plan*, so
  somebody who does not want the app editing the plan is not asked about it. Hiding the prompt but
  still writing the step was rejected — the write is the only thing the question is for.
- **A warm-up carries no effort** (N67). It is preparation rather than work, so an RPE on it measures
  nothing the plan asked of it and reads as a number the set was judged against. The rule is a
  property of the role (`SetType.recordsEffort`) rather than a check repeated at each caller, because
  the editor, the write boundary and the row all have to agree about what a warm-up is. The field is
  **absent** for a warm-up rather than disabled: a control that cannot write invites a tap that does
  nothing. Migration 28→29 clears the numbers already stored — logged and planned alike — while the
  plan's exercise-level target stays, because it belongs to the exercise's working sets.
- **A group is rated, judged and rested once** (N79, extending N67). A rung is work, so it is not
  excluded from the app the way a warm-up is, but it is **not rated on its own**: the rating lives on
  the anchor, and `recordsEffort` is the one rule that hides the field, nulls the value at every write
  boundary and keeps it out of a backup. The group is judged on its first set, a rung cut short does not
  hold it back, and the rest waits for the run to close. Rejected: a per-rung rating, because the group
  is one effort. ([evidence](DECISIONS-EVIDENCE.md#n79))
- **A warm-up is never a week's best** (B331, extending N67). *What moved* compares a week's heaviest set with
  the heaviest before it, so it takes the same `SetType.recordsEffort` roles the records do — from the enum
  rather than a literal in the query — and a warm-up or a rung can neither raise the week's top nor become the
  bar the next week is measured against.
- **The workout's overflow is the logger's own business, and the templates list withholds the start**
  (N78, narrowed by N87). The tab bar stays off the logger (N34), and N87 leaves the overflow holding
  only *Discard* mid-workout because the two plan screens already live on home's start bar, which stays
  visible while a session is open. Starting is idempotent, so the templates list asks whether a session
  is open and disables *Start* when one is. Rejected: making Templates a tab, or showing the bar
  mid-workout. ([evidence](DECISIONS-EVIDENCE.md#n78); N87's reversal is argued at
  [its own section](DECISIONS-EVIDENCE.md#n87))
- **A start with a workout already running asks rather than resumes** (N89). N78 stopped the silent
  hand-back in the templates list by disabling *Start*; home's own start actions had no guard, so tapping
  *Start planned workout* on a next-up row dropped the plan and opened the running workout without a word.
  The question is asked instead — *Continue workout*, or *Discard and start new* — because home is where the
  lifter is choosing what to do, and disabling the control would take the choice away rather than offer it.
  Discarding is the workout screen's own discard, the same soft delete, after which a scheduled occurrence
  reads as a miss (P3.5); the question is asked **after** the missed-day one (P3.3), so dismissing that
  cannot leave a lifter with a discarded session and nothing started, and dismissing this one cancels the
  start rather than choosing for them. The templates list keeps its disabled *Start*: a different screen,
  and a dialog behind a control that cannot be pressed would never be reached.
- **An exercise is finished at its foot, and only once it has a set** (N69). *Done* says the work is
  over, so it is withheld until there is work: an exercise with nothing logged offers no action at all,
  and the way past a movement you did not do is the overflow's *Remove*, which keeps its confirmation.
  The action sits below the sets and the rating rather than in the header, where it read as part of the
  title instead of the last thing about the exercise. *Reopen* keeps the same place on a done one, so
  one position answers "what is this exercise's state" rather than two. **N76 puts the action at the
  end of the rating row** rather than under it — see the bullet below — and everything else here stands.
- **The action and the rating are one closing row** (N76). "The exercise is over" and "how did that
  feel" answer one question, so *Done* sits at the end of the rating row and inside its band instead of
  eight points under it: two controls read as a field with a button near it, which is what the foot
  used to say. The action keeps N69's place and its tags, and the rating row gives up the half of the
  width the action needs — its click target covered the whole row, and a full-width one would swallow
  the button beside it. Moving the action up beside the header was rejected for N53's reason: the
  header is read constantly mid-session.
- **The plan's line states the remainder, and the finished sentence only at zero** (N70). N52's notice
  could speak only once the plan was complete, which left the sets still to write — the part of the
  session a count is for — with nothing to read. The remainder and the *Log extra set* label are
  computed from **one** rule, so the line cannot say work is done while the button still promises the
  plan's next set; a null plan stays null rather than reading zero, because "nothing was planned" and
  "all of it is done" are different statements. **What that rule counts is the working sets on both
  sides** (N112): a plan's ramp is preparation the plan did not ask to be finished, so four warm-ups and
  three working sets are a plan of three — the same working-set count the plan's own numbering uses
  (N112).
- **The plan's line states the place, not the remainder** (N400, amending N70's wording). A remainder answers
  how much is left and not where the lifter is, and the place is the fact that tells a ramp from a straight
  run: *"Set 3 of 4"* is the same line's worth of space and one more fact, derived from the two numbers the row
  already carries (`workingSetsLogged`, `plannedSetCount`). The finished sentence stays exactly as N52 wrote it,
  and the two states stay two tags (N70). Rejected: a second line naming the total — one fact, one line.
  ([evidence](DECISIONS-EVIDENCE.md#n400))

- **A run's ladder is stated whole before its first rung** (N401). A rung hangs off the set above it and its
  load is that anchor's less the run's value per rung (N79), so once the anchor is logged the **whole remaining
  run** is known — and what the lifter decides when the first rung is in front of them is whether to start the
  run at all. `rungPreviewAt` reads the remainder from the pending place down through the same `runAt` and
  `rungLoadAt` the fields use, so the line and the next set's number cannot disagree; the header states the
  role, how many rungs are left, each derived load and the bar they come off. A cluster or partial-reps run
  repeats the anchor and says so; a run whose loads cannot be derived (an assisted or bodyweight anchor, a run
  naming no value) states the shape rather than a number the app would have to withdraw. **A rung's reps are
  not named**: they are its own place's last performance (N79), so a count invented here would be a claim the
  plan does not make. ([evidence](DECISIONS-EVIDENCE.md#n401))

- **The exercise's prescription is a read-only sheet behind its own overflow** (N402). The fields state one set,
  so what the rest of the exercise asks was unanswerable mid-session without memory. A *Plan* entry opens the
  places still to come in the plan's order — the numbers the fields will prefill, the exercise's one target RPE
  (N59), and a rung naming what it takes off — and **nothing writes**: the fields are the editor, so the sheet's
  only action closes it. Its rows are carried on the session row, built where the plan and the logged sets are
  already in hand, from the same `plannedTargetFor` the fields read: one reading, so the two cannot disagree,
  and no second database read to become a third copy. A logged place is left out rather than dimmed — the sheet
  is what is left. **A rung whose anchor has not been lifted states the shape**, because `plannedTargetFor`
  would fall back to the plan's target for that anchor and this is exactly the projection the sheet refuses.
  The entry is in the exercise's overflow, not the header, for N53's reason; a template's own row is the plan
  and gets no entry. ([evidence](DECISIONS-EVIDENCE.md#n402))

- **The header names the plan's next set, with its role and numbers** (N407). The report: a plan whose fourth
  place is a drop said *Set 3 of 4* on the anchor and nothing else about it — the run's line (N401) appears
  only once the rung itself is pending, and the plan sheet that lists the place (N402) is behind the overflow
  — so the one moment the drop had to be known was the moment the header said nothing. **One line is added
  under the place**: *Next · Drop · 5 × 80 kg*, the plan's next place with its role and the numbers the plan
  gives it, whenever the plan names one after the pending set. The place line, the source line (P3.17) and the
  run's ladder (N401) are kept as they were — the report asked for the new line in the old style, not a
  rewrite of the header. A rung in that line takes its load off the **plan's** target for its anchor where no
  bar has been lifted yet (the number the plan editor prints; the lifted bar replaces it), and its reps are
  the set above's, because the plan names none for a rung (N79) — a held movement inherits the set above's
  duration instead (N220) — and a place whose plan names neither states its role alone. The plan sheet keeps
  its N402 withhold (a rung whose anchor is not lifted says what it takes off): the sheet is the session's
  reading of the bar, the line is the plan's next set. Rejected: putting the
  numbers on the place line (*Set 3 of 4 · 5 × 100 kg*, the first shape tried — it repeated the source line's
  numbers and made one line carry two facts); a sentence about the run instead of the next set (role, rungs
  left and the shape of the load, but not the next set's own numbers); and naming the next place inside the
  place line, which would leave one line carrying two sets.
  ([evidence](DECISIONS-EVIDENCE.md#n407))

- **The day leaves home once a finished session has settled it** (N408). Home's Today list is the schedule's
  answer (`todaysPlanFor`, a block's own next session, a built deload week's days) and never asked whether the
  day had already been trained: finishing the workout that *was* today's plan left its card on the screen with
  *Start* until midnight, and there is nothing a lifter could do with it. The day's weekly occurrences are now
  read through the adherence repository's `occurrencesOn` — the same P3.3 matching the calendar scores, finished
  sessions by template, date and substitution — and the ones in state `DONE` leave the Today list; a block's
  card is its own next session and advances when its session is matched, so `SequenceSchedule.lastSession`
  records the day a finished session (not a skip) settled it and a block day trained today still closes; a
  built deload day is not a weekly occurrence and stays. When nothing is left of a day that had a plan — or
  a block session was trained today with no weekly work left — home says *Today’s training is done* (with the
  next session when one is known) rather than *Rest day* or *No workout planned today*, because the work
  happened: an empty day is not a rest day. Rejected: hiding
  the whole Today block whenever any session was finished today, which would take the scheduled work off the
  screen after a hand-started workout or another program's session; matching by template name rather than the
  schedule's own occurrence, which a rename would un-done; and keeping the card and marking it done, because
  the question home answers is what am I doing today and the report asked for it not to be offered as a to-do.
  ([evidence](DECISIONS-EVIDENCE.md#n408))

- **The plan's rep target is the lifter's to edit** (N409). Auto progression moves `targetRepsCurrent` — where
  the climb stands in the range, which is the number the next session's fields open on (N74) — and the
  planned-set dialog was the one place it could not be changed: the dialog edited the range's ends and passed
  the stored target through, clamped to the range. Moving an end instead also moves the ceiling the rep step
  stops at and the floor a load step restarts on, so the workaround changed the plan to change one number.
  The dialog now carries a **Reps target** field, shown where the set states reps and prefilled with the
  number the next session will use; while no target is stored that value is the range's fallback and follows
  the range when either end moves, while a stored or typed target stays put. Blank is *not stated* (the
  range's floor), a target equal to the fallback stores nothing, and one outside the range is refused rather
  than silently clamped at both the dialog and the template write boundary. Rejected: making the
  range's ends the target (the reported workaround: it moves the band's other facts with it); writing the
  target from the auto note's row (the plan editor is the one editor, N396); and clamping an out-of-range
  target on save, which would tell a lifter they set a number the plan does not hold.
  ([evidence](DECISIONS-EVIDENCE.md#n409))

- **A set's number, and the plan's remainder, count only the sets that stand on their own** (N112). The
  three lists that number sets — the plan's own, the workout's logged rows and the history detail's —
  read one rule, because they are three readings of one sequence: a **warm-up takes no number**, so an
  exercise's first working set is 1 whatever its ramp did, and a ramp of five no longer pushes the work
  to 6. The remainder follows the same rule on both sides, and a **rung does take a number**, because a
  run is work the plan prescribes and the lifter performs even though it is not rated on its own (N79).
  The rule lives on the role, beside `recordsEffort` and deliberately not the same one: that asks what
  may be recorded, this asks what the plan asked for.
- **An exercise's rare actions are one menu, and removing one always asks** (N71, extending N53 and
  B2). The workout and the template editor draw the same component, because a second screen carrying
  a near-copy of a menu is how two vocabularies for one idea start. Each entry is offered only where
  it exists — a direction with nowhere to go is absent rather than present-and-inert, and the first
  row has no pairing entry (B28) — and the destructive one is last, coloured, and behind a
  confirmation whose sentence the screen supplies: what the sets leave is a workout or a template, but
  the guard is the same one, because a soft delete with no undo reachable from the UI is not a tap.

- **A destination belongs in the action row, and a heading does not carry a way out of itself**
  (N42). Programs moved from the home overflow into the pair above the start pill, and "See all
  workouts" left the *Recent* heading: a control that leaves a section duplicates the tab bar, and
  keeping both entry points "just in case" is what made the tab a second path to everywhere else.
  **The heading itself has since gone with the list it headed** (N102), which is this rule taken to its
  end: a section that no longer exists cannot carry a way out of itself.
  ([evidence](DECISIONS-EVIDENCE.md#n42))
- **A repeat is addressed to a workout, and a row's second action is an icon** (N48, amending N29).
  The one-tap copy of exercises and order is the same; what changed is that it names its source, so
  a History row repeats *that* workout rather than whatever is newest, and the repository reports a
  row deleted since rather than opening a blank session. The action sits in the row's trailing slot
  beside the open, because a row is one thing you tap and an action on it is an icon; and because a
  repeat is a start, it still goes through P3.3's missed-day question.
  ([evidence](DECISIONS-EVIDENCE.md#n48))

- **Home's body is the ways in, and the bottom bar is what is next** (N102, narrowed by N124 and N125). A body
  of four ways in is never blank, which is why the first-run message went with the list it explained. The bar
  carries the *Resume* pill — only while a workout is open, and nothing else: the next-up block it once held
  went into the body (N124) and then out of the app altogether (N125) — so **the bar is never a place to
  start**. Starting empty moved into the body rather than being duplicated there, because the same action
  twice on one screen is what N42 removed the last time it happened.

- **The day's block sits at the foot, always, and the day's record row is never absent** (B182, amended by
  B239). The ways-in sit above the day because that day's work belongs under the thumb (N115, N124), and the
  record row and the "nothing scheduled" line are part of that block rather than a header over the
  destinations: a lifter who asks "what am I training" and "what did I weigh" finds both in one place on any
  day. B182 led with the block when the plan was empty, because four full-width cards pushed the day's line
  and its record row off a compact screen and that read as the row going missing — but it made the same two
  rows change ends with the calendar, so the block is at the foot again and the scroll is the cost. The
  record row itself no longer disappears once the day is written: it opens **that entry** for editing,
  because the blank daily form's save replaces the day through `findOnDay` — hiding the row was the safer
  rule while a blank form was the only thing it could open.

- **A missed weekly workout stays on home the next day, under the day it was scheduled** (N399). A week is a
  set of weekdays, so a day that passed contributed nothing: the workout vanished from the screen that answers
  "what am I doing today", and the app's knowledge of the miss lived only behind the start gate, which asks
  once something else is already being started — so a rest day had no way to offer the day the lifter had
  time for. The foot block now carries the week's **oldest** miss as a catch-up card: the same plan card, its
  subtitle naming the day it was missed, with **Start** (marked as the answer to the miss, so the gate asks
  nothing) and **Skip** (the write *Continue* makes for a whole week, for the one day offered). **One card,
  with the rest of the week counted rather than listed**, so a week off cannot turn home into a backlog; the
  oldest is the order the program wrote and the occurrence *Do it now* picks. Substitute stays on the day's
  own card — a missed day is done or let go, and training something else is starting something else — and a
  block needed nothing, since `SequenceSchedule.isDue` already keeps its overdue session on home. **The
  suggestion lives inside the week it was scheduled in**: adherence, skips and phases are all scored by the
  week, and re-opening one already judged is not something a tap should do. ([evidence](DECISIONS-EVIDENCE.md#n399))

## The app's data

- **An action on the whole database lives in Settings** (N43). Export, import and
  delete-everything had moved from the library to the home overflow (B1) on the argument that home
  is "where you start"; that placed them beside *Start workout*, which is an action on one workout
  rather than on the database. Settings is about the app, so they are rows there, in the order that
  matters: export, import, and the one that cannot be undone last and coloured.
  ([evidence](DECISIONS-EVIDENCE.md#n43))

- **A statistic may state the energy implication of a weight trend, and never a calorie target** (N98). Body
  weight is recorded here, so the statistics screen can answer what a scale implies: a target **rate**, the
  fitted trend, and the gap between them as a daily figure. **It stores no food and no intake, and it never
  will** — the nutrition non-goal is a line rather than a backlog — so what it gives is a *relative* change
  ("about 200 kcal a day less than you are eating now") and the absolute target stays where the food is logged.
  **The band is measured, never assumed**: it is the fitted line's own standard error, null below three
  readings because a line through two points passes through both and every residual is zero. **The statement
  reads the whole period of the goal in force**: the chart's range is a display setting and its seven-day default
  is below the floor, so a verdict that used it could never speak (B141's rule) — but a weigh-in from before the
  goal is another body's, and a fit that took it in told a lifter holding 90 ±1 to eat more than 1,500 kcal more
  because of the weight they had left behind. The period is the same stretch the goal history judges (N137), so
  the two surfaces cannot disagree about which readings the goal covers. **Nothing is said until there is enough
  to say it** — eight readings across twenty-one days *within that period* — and below that the screen says so
  rather than drawing a figure from noise, which is P2.8's bar. **Nothing is written**: the statement sets no
  setting, no plan and no target, which is the app's oldest rule reaching a second surface.

- **A derived series is the lifter's own arithmetic restated, and says what it was made of** (N265). Fat mass
  and muscle mass are `weight × percentage` — the two numbers the same daily entry already states — computed
  where the series is built, never stored. That is what keeps them honest *and* cheap: a chart, an average, a
  trend and a goal all read the same rows, and a backup carries nothing that could disagree with the row it
  came from. The **name states its input** ("Fat mass (from body fat %)"), because a number the scale never
  printed has to say where it came from. **A day missing either half is not a moment of the series** — not a
  null reading (B221's rule) — so a weigh-in is not a fat-mass reading and a percentage without a weight is not
  one either. Rejected: writing the derived values as columns, which would create a second copy of a fact the
  row already holds and a migration for every one of them.

- **A weight goal sets the rate, instead of the rate being typed** (N135, revising N98's stored rate). "−0.35 kg
  a week" used to be a number the lifter authored beside a target, which is two answers to one question — and the
  pair could disagree, which is what the change fixes. Now the goal states a **kind**: a target weight, a
  direction with no target, or a weight to hold. The kind is what is stored, in a **sibling map** to the goals
  under the same key (`MetricKey.id`), because the goals map is one number per metric and is already in files
  this app has written; the kind travels in the export beside it. A goal written before kinds existed — a value
  with no kind — reads as a **target**, because that is exactly what a level goal was; a kind this build does not
  know is no goal rather than a guess (the enum-by-name rule). A maintenance goal asks for **no rate at all**,
  because its answer is a corridor. ([evidence](DECISIONS-EVIDENCE.md#n135))

- **Each direction has its own band and target, and a direction-only goal invents no target** (N135, amended by
  N149). The bands are **shares** rather than numbers, so the same rule reads correctly for a 50 kg lifter and a
  120 kg one: a **gain** is held to **0.25–0.5% of bodyweight a week** and asks **0.35%**; a **loss** to
  **0.5–0.8%** and asks **0.65%**, because gaining lean mass is the slower direction. The target is **clamped into
  its own band**, so no future change to how it is derived can leave the range that says neither too fast nor too
  slow. A **target** takes its direction from where the lifter is now; a **direction** takes the direction the
  lifter stated and never manufactures an end weight; **maintenance is a corridor**, ±1 kg around the stated
  weight, because a literal 0.0 kg/week is broken by the first glass of water and "hold within ±X" is what makes
  it a goal. A rate is **never derived from a deadline**: if a date is wanted, the band's rate gives the *estimate*
  of the date, not the other way round — and the statistics row now shows that estimate for a target (N151),
  saying *Target reached* once the weight is within the goal history's own tolerance. The rate is **derived,
  never typed**, so the statistics row shows it and
  the band it is judged against rather than offering it for editing — rejected: keeping the two side by side,
  which is two sources that can disagree, the thing being fixed.

- **A weigh-in answers whether the rate is the goal's, where the weighing happens** (N136). The energy sentence
  already existed under the statistics chart, and a lifter had to go and look for it; the same arithmetic is now
  asked at the moment a weight is saved. **The prompt is unsolicited, so it is held to a higher bar than the
  chart**: it checks N98's floor itself — 8 recorded readings across 21 days — rather than leaning on the
  statement's arithmetic, because a prompt that fires on water weight is worse than no prompt, and below the
  floor it says **nothing at all** rather than the chart's "not enough weigh-ins yet", which is an answer to a
  question the lifter asked. **No goal means no line**, which is the one prompt this app must never grow: the
  direction is the lifter's, and stating one they did not set is a diagnosis rather than arithmetic against what
  they asked for. It is **a line after the save, not a dialog**: it states, it is dismissible, it does not
  pursue (P4.7), and it is never a number to eat — the relative sentence is the only honest one without the
  intake store (N98). It is set by the save rather than derived from the data, because a value read from the
  flows would be drawn again on every return to the screen, which is the pursuit it must not have.
  ([evidence](DECISIONS-EVIDENCE.md#n136))

- **A corridor verdict quotes its level gap at the week's pace** (B335). A maintenance goal is judged as a
  *level* (N135) and spoken through N98's *rate* sentence — "about X kcal a day" — so the level has to cross the
  same conversion a rate does: **7700 ÷ 1000 ÷ 7**, one constant serving both branches. The pace is the app's own
  week, named rather than implied: a gram a week is 1.1 kcal a day, so the corridor's answer is the daily intake
  that closes the gap in a week, and 390 g outside the band reads about 430 kcal a day. Rejected: the bare 7,700
  a kilogram this shipped with, which quoted the same 390 g as 3,000 kcal a day — seven times the app's own
  conversion, and no sentence about a day could be true of it; and dropping the figure for maintenance in favour
  of the distance in kilograms, which is honest but leaves the one verdict that fires on a weigh-in saying
  nothing about eating.

- **The weight goal is set where the body is recorded; the chart only draws it.** The goal row — its kind, its
  number and the history behind it — sat under the statistics chart, which is a drawing of the past rather than
  the place a reading is written. It is the **measurements screen's first item** now, above the entries it is
  about. The chart keeps the **goal line**, because a line on a chart is what a target is for, and the energy
  statement stays under the chart, because it is a verdict about the trend rather than a fact about the body.
  Nothing about the store moved: one open period per metric, closed by the next write (N137), whoever writes it.

- **A goal is rows with periods, not a setting** (N137). The store was a `metricId=value` string rewritten on
  every change, which meant the past did not exist: changing a goal re-judged every earlier range, and the
  chart drew the current target across it. A goal is now a **row per period** in `metric_goals`, the newest row
  per metric being the one that is open — so a change opens a period, and **clearing opens a period of no goal**
  rather than deleting a row, because the answer to "what was I asking for until today" is the thing being kept.
  A row that asks for exactly what the open one asks for opens nothing, so the history is changes rather than
  button presses. **The first row's start is unknown, never invented**: the migration cannot know when the goal
  already on the device was set, and stamping it with the upgrade's own moment would be inventing history, which
  is what periods exist to stop. Only goals move into the database — the other settings are preferences about
  how the app behaves, not facts about a body — and with them goes the import path's old seam, since a goal is
  now a row that merges like every other. The **derived rate is still not stored** (N135): a period re-derives
  under today's rule, and the honest reading of an old period is "by today's rule, March was X".

  **Each period says whether it was met**, and what "met" means is the kind's (N137): a **target** is met when a
  reading in the period reached it within the corridor's tolerance — a fact about a reading, so it needs no
  trend at all; a **rate** is met when the fitted trend sat in N135's band *and* on the side the lifter asked for,
  which needs a fit and therefore N98's floor, because a verdict about the past must not be a rate from three
  weigh-ins either; **maintenance** is met when the weight stayed in its corridor, judged on the **fitted line**
  so a day of water is absorbed rather than counted against the period. A period nobody weighed in during is
  **unjudged**, which is its own answer rather than a miss — the app does not invent a verdict out of no data,
  and a period of no goal is neither met nor missed. **The chart draws one line per period**, each across the
  stretch it applied to, because one line across the whole width is the claim about ranges it never applied to
  that this feature exists to stop; a direction-only goal draws no line, since it states no weight and a level
  invented from the band would be the end weight N135 refuses to manufacture.

  **The past is a record the lifter may correct** (N215, B223, B224, B232–B234). A period carries its **id** now,
  so it can be edited rather than only overlaid: a boundary is matched and ordered by the **local day** — a goal
  "from 1 March" owns that day's weigh-in, an older row written at a clock time is the same statement, and two
  changes on one day are one rather than two at different instants. A goal-only correction **keeps the stored
  instant**, so the day's earlier readings stay with the period that had them; a moved or added start is local
  midnight. A new open-ended period that restates the goal in force **writes nothing** (B140), while an end is a
  statement and is written; the **end is the next boundary**, and adding a finished stretch writes the goal that
  covered it back as one restoring row, so the timeline stays contiguous without a gap the lifter did not state.
  A correction keeps the row's **place**: its start sits between the periods either side of it, because a start
  that crossed a neighbour would silently reorder the history it is correcting; a goal-only correction keeps
  a **legacy day that holds two rows** editable, because the row is not moving. The **undated first period** —
  the N137 migration's row — may keep its unknown start while its goal changes (B232), and a new period still
  needs a day. **No goal is a kind of period**, so a stretch with nothing asked for can be entered and read like
  any other, and clearing never deletes a row; **removing** is the escape hatch for a mis-entry and merges the
  stretch into the period before it, the removed row keeping its id so the snackbar's undo is the same row back,
  and the undo **refuses a day a newer statement has taken** (B233). The newest period is the goal in force and
  therefore has **no end**. The editor waits for the save's result, so a refusal keeps the values (B234), and an
  edit **re-reads that stretch's verdict** — the outcomes are derived — which is not N137's silent
  re-judgement: that was a new goal rewriting the past unasked, and this is the lifter asking.
  ([evidence](DECISIONS-EVIDENCE.md#n137))


- **A plan's target is drawn on a lift's chart, and the plan is named** (N39). A plan already states what it asks
  for — a weight, an assistance, a rep range and an effort per set — and the chart for a lift now draws it beside
  what was actually done. **Every live plan that names the lift draws its own line**, each named under the chart,
  rather than one plan winning: a lift can sit in two plans at once and more than one program may be active, so a
  rule that picked one would be choosing a prescription the lifter did not — the quiet error this feature exists
  to avoid. Rejected: the active program's plan, which needs a second rule for two active programs disagreeing,
  and the newest plan, for which "newest" is not "the one I am following". **Live** means what the Templates list
  shows: a **kept version** is history rather than a prescription (N134), and a soft-deleted set was taken out of
  the plan, so neither draws. **Only the level-shaped targets draw** — a weight, an estimated one-rep max from
  that weight and its rep target, an assistance, an effort — because a rep range has no single level and a total
  is a sum of a prescription rather than a line in it; inventing one would be the "plausible rather than true"
  this app keeps refusing. The lifter's **own goal stays a different line**, dotted where a plan's is dashed and
  told apart by name under the chart, because the two mean different things: what they asked themselves for, and
  what their plan asks of them.

- **An activity is a session that takes no sets** (N141). Cycling, a swim, a climb: it answers "was the day
  trained" without claiming any work was done, so it is **the session row with an `activity` name on it** rather
  than a record type of its own — the day, the history, the adherence calendar and the export all already read a
  session, and a second kind of record would be a second path through every one of them. That costs one nullable
  column and a migration, and it is why an activity needs no new rule in the statistics: volume, reps and records
  read the sets an activity does not have. **The list is short and closed** — five activities, stored by name
  like every enum — because the request was "don't put too many options", and an open field would be a second
  vocabulary for the same few things. **The activity is offered only while the session holds nothing**, and once
  it is set the screen draws no exercise list and no add rows: an activity is not a workout with a different
  label, and the two are never mixed. A day whose only work was an activity is drawn in its own colour in the
  calendar (N142), and a day with **a workout and** an activity is still a workout day — the calendar's question
  is whether the day was trained. **History names it on both surfaces** (B167): the list row takes the activity
  as its label and drops the meaningless set count, and the detail's title is the activity with its duration,
  not *0 sets · 0 kg*.

## Measurements

- **The measurements list scrolls, and its empty sentence is an item of it** (B130). It was a `Column` with
  `fillMaxSize()` and a `forEach`, which is the one list in the app that predates the pattern every other
  screen has: the first screenful was all there was, so a lifter with a few weeks of daily entries could not
  see, edit or delete anything older, and the add button floated over whichever row happened to be last. It
  is a `LazyColumn` with the empty sentence as a **keyed item** rather than a sibling above the rows — an
  empty list has no rows to hang a sentence off, and the two states are mutually exclusive anyway.
  ([evidence](DECISIONS-EVIDENCE.md#b130-n132-n133))

- **Changing or deleting a measurement is a mode, not a button on every row** (N132; the correcting half is a
  request in use, later than the id). A measurement is the one thing here that cannot be re-derived: a set can
  be logged again and a plan re-authored, but a weight on a morning is a fact about the body. So the default
  view is what the screen is opened for — **scroll and add** — and the writes live behind one explicit toggle
  that **says which mode the list is in** and leaves again, while the add button is out of the way for as long
  as it is on. What did not travel with it: the add path with its two kinds (N113) and the empty sentence.
  **Inside the mode a row opens its form on the record it names**, so a number that was left out can be added
  and one that is wrong can be changed — the question this id had put aside as a different one, answered where
  the writes already live rather than behind a second mode. The draft keeps the entry's **own day and id**,
  because the record being corrected is the one that was tapped, so an edit cannot land as a second entry on
  the day. Rejected: a confirmation dialog on the existing per-row button. That is the guard for an act with
  **no way back at all** (deleting a workout, a template, an exercise), and it answers the wrong problem — the
  complaint is a delete button on every row of a reading screen, and a dialog leaves it exactly there while
  adding an interruption to every deliberate one.

- **A deleted measurement comes back through the soft delete, unless the day was re-entered** (N133). The
  delete already set `deletedAt` on the entry and on its sore rows, so the way back is clearing that field
  rather than re-inserting anything — N90's mechanism, and its correlation rule with it: `deletedAt` is the
  identity of the write that hid the row, so an undo reaches **its own** removal and cannot resurrect an
  entry deleted deliberately a moment earlier. The shape on screen is N7's: a snackbar naming what went, with
  *Undo*, held by the ViewModel until the message is taken and offered one at a time. What is *not* N90's
  shape is the collision, because a measurement's identity is **its day and its kind** (N32, N113): if the
  day has been re-entered since, the restore would have to overwrite a newer reading the lifter wrote, so it
  is **refused with a sentence** (`DataError.Invalid`) instead. "Re-entered" is read from `createdAt`, not
  `updatedAt` — an edit moves the latter without the day ever being re-entered.
  ([evidence](DECISIONS-EVIDENCE.md#b130-n132-n133))

- **A zero is a legal load and not a body weight** (B336, B338). `Weight.parseKilograms` takes `0` because a
  bodyweight set adds nothing and the set editors cannot tell that from a typed nought; a *body* is the other
  case, and this file already held the rule — *null is not zero*, and *a zero would read as a measurement of
  nothing*. The two are told apart once, in `statedBodyWeightGrams`, and every reader goes through it: the
  daily form states no weight for a typed zero, the weight series and the two derived masses do not read a
  stored one, the goal history and the weigh-in verdict do not fit it, the details row does not print it, and
  `latestWeight` will not load 0 kg under every bodyweight set. **The boundary refuses one too** (B338): both
  writes that can carry a weight — the form's `save` and the day's targeted `setDailyWeight` — ask one
  `requireStatedWeight`, so a `0` that arrives by another road (a backup, a later caller) is turned away rather
  than stored and then ignored by every reader in turn. Rejected: refusing `0` in the parser, which would make a
  bodyweight set untypeable, and refusing only at the form, which leaves every zero an older build already
  wrote poisoning the fit.

## Programs

- **A slot's row acts through one menu, and its template is read-only from there** (N72, extending
  N53 and N71). The row carried two arrows and a delete icon, and the delete fired on the tap; one ⋮
  is the shape the workout and the template editor already draw, so the third screen is the same
  control rather than a fourth arrangement of it. Each direction is offered only where it exists, and
  a removal asks first and says both halves — the day leaves the schedule, the workout it pointed at
  and everything logged with it stay. Tapping the day's **name** opens what the template trains,
  read-only: a program uses its template (N73), so the question "what does this day do" is worth
  answering in place, but a second place to **edit** a plan is what "uses the template" rules out.
  The sets are drawn with the template editor's own line, promoted to `internal` rather than written
  again, because two formatters for one plan is how two readings of it start.
- **A program is a schedule over templates; a slot is a template plus an optional weekday, and it
  prescribes nothing of its own** (N73, reversing P3.8). P3.8 let a slot override its template — its
  sets, its rest, its cue and its target effort — so two slots naming one workout could train it
  differently, and progression wrote *the slot* for a program start. The lifter's decision is that a
  program always **uses** what the template says: there is one plan, it is the template's, and
  accepting a progression step writes it. Two slots naming one template therefore share its plan
  **and** its progression, which is the point rather than a loss. The two override tables are dropped
  and their contents discarded on upgrade; templates, planned sets and every logged workout stay. The
  **prefill history** is still the slot's own (`slotPreviousPerformance`), because that is what the
  lifter did rather than what the plan says.
- **A program orders templates; a slot is a template plus an optional weekday** (P3.3). A weekday says
  what happens on a Tuesday, but nothing orders the weekdays against each other, so "which one is next"
  would have no answer; the slot is that order. A weekday-less slot is order-only and is never "missed"
  — it has no day to miss. Today's plan comes from the slot pinned to today, and **with no active
  program there is no *Today* list** (N56), because a template carries no day.
- **A skipped occurrence is an event keyed by slot and week** (P3.3). `program_skips` stores the
  week's Monday as an epoch day, never a boolean on the slot: the same weekday recurs, so a flag
  would need resetting and would be wrong the moment two weeks in a row were missed. The
  rejected alternative — a `skipped` column — cannot answer P3.5 either, because a standing
  weekday pin carries no history. ([evidence](DECISIONS-EVIDENCE.md#p33))
- **The missed-day question is asked at the point of starting, never at launch** (P3.3). An app
  that questions you when you open it is one you stop opening. *Do it now* starts the missed
  slot; *Continue* records a skip for **every** pending occurrence this week in one write,
  because asking again for the next one turns two misses into two interrogations. Only days
  strictly before today are pending: recording a skip for a Friday on a Wednesday would be the
  app inventing a decision the user has not taken.
- **A session records the template it was started from, and only when it is created** (P3.3).
  One nullable `templateId` on `workout_sessions`, written at the moment the session opens, so a
  resumed session never rewrites it. This **amends N16 deliberately**: N16 rejected copying a
  plan's *targets* onto a session because that freezes what the plan prescribes; recording
  *where a session came from* freezes nothing, so the template stays living. It is provenance,
  not prescription. ([evidence](DECISIONS-EVIDENCE.md#p33))
- **An occurrence is matched by template and date, in a Monday-start week taken in the session's
  own zone** (P3.3, extending N25). With one candidate slot it resolves; with several, an exact
  weekday match wins, then the latest slot earlier in the week (done late), then the earliest
  after it (done early), then the earliest unresolved. A session resolves at most one
  occurrence, and an occurrence is resolved by at most one session — the first. Matching by
  exercises was rejected: it breaks the moment a template is edited and cannot tell two slots
  apart. ([evidence](DECISIONS-EVIDENCE.md#p33))
- **More than one program may be active, and the flag is a plain flag on the row** (P3.12,
  amending P3.3). Home's today plan, the missed-day question and adherence all read the **union**
  of the active programs' slots, so a lifting block and a conditioning one run at once. P3.3 set
  `isActive` in one transaction that cleared the others, which made "at most one" true by
  construction; that rule is deliberately gone, because forbidding two schedules left editing one
  program to hold both as the only alternative, and the union is the smaller change. A program is
  still training data and rides in the backup, so the answer stays on the row rather than
  splitting into a preference.
- **A program's place is authored** (P3.12). `programs.position` orders the list and the union,
  moved by hand rather than derived from a name or a creation time, so which active program comes
  first is a decision the lifter made. The rows already on disk take their `rowid` as the
  position, which is the only order they carried; a name tie-break would have reshuffled them
  the moment one was moved.
- **The slot travels as a start argument, never as a stored fact** (P3.8, narrowed by N73). Home knows
  which slot it is starting, so the route carries the slot id and the session's own history reads it for
  the prefill (N73); the session still records only the template (P3.3), so provenance and occurrence
  matching are unchanged. Storing it would make the session's provenance say two things and would go
  stale the moment the slot moved.
- **A test gate covers every target, and a schema is checked like generated code** (N274). The KMP common tests
  run twice, so the `shared` check reads both `jvmTest` and `jsNodeTest` reports and fails if either target
  stopped executing a declared test. The generated Room schema is compared with the committed copy in CI, the
  same way `docs/shared` is; detekt scans `androidTest` too. Test method length is excluded because a fixture's
  length is its setup, not a production method doing too much.
- **Crash logs are bounded by count, not by age** (B361). A launch-time crash loop is exactly when the newest
  records matter, so an age window could delete the evidence or keep an unbounded burst; fifty files is enough
  to diagnose a loop and bounded on disk. `latest()` reads the timestamp in the filename and parses only until a
  valid file, rather than parsing the whole directory.
- **A plan row may not be written against a movement that is not live** (B363). The edit snapshot is taken
  from live rows, so a locally hidden movement with the document's id looks new; the insert is ignored and the
  planned row would point at a row every plan read filters out. The writer counts actual inserts, filters the
  planned rows and their sets to the live movements after the write, and reports what landed. Rejected: failing
  the whole edit, because the document's other changes are still useful and the user never asked for the hidden
  movement.
- **A role edit re-checks every rung it could orphan** (B365). The rung rule is about a row and the row above
  it, but changing a set's role changes the *above* of the rows below: a normal anchor edited to a warm-up
  leaves an existing drop with no legal anchor, while the edited row itself is valid. The write re-runs the rule
  over the layout it would produce, compares the rungs that were valid before, and refuses only a newly broken
  one. Rejected: refusing every role change with a rung somewhere below, which would reject edits unrelated to
  that rung.
- **A removed plan block remembers the row above it, not an index** (B364). Survivors renumber on removal and a
  later ramp addition moves every index, so the splice point has to be stable across edits; the live row above
  the block is. Removing a set stores that row's id on every row the one write hides, and Undo inserts after its
  current place, clearing the anchor as it restores. A block removed before schema 19 has no anchor and falls
  back to the old count; the migration is a plain nullable ALTER.
- **Every measurement writer uses the same future-day boundary** (B366). A record is of the past; `save`
  refused a day after today, but the bodyweight prompt's targeted `setDailyWeight` did not. Both now call
  `isMeasurementDayAfterToday` with the write's own clock, so a direct caller cannot put a reading on a day
  that has not happened.
- **A cancelled read is cancellation, not a failure** (B367). A flow's `catch` sees `CancellationException`
  like any other throwable; turning it into `DataResult.Failure` tells the screen a storage read failed when
  the collector simply left. The trends flows share one `toDataResult` helper that rethrows cancellation first
  and maps only real failures, the same rule `dataResultOf` holds for suspending calls.
- **The calendar alone takes the full page width** (B386). Seven 48 dp days plus gaps need the 360 dp the
  screen has, not the 328 dp left by the page margin; padding the sections around it preserves the reading
  column, and the calendar remains horizontal-scrollable below that minimum. The alternative was shrinking the
  targets B370 had just fixed.
- **A top-bar label is uppercased; a user-authored name is not** (B385). The eyebrow treatment is for the
  app's screen names, and applying it to content rewrites the lifter's words. `TopBarTitle(preserveCase = true)`
  keeps the clamp and heading semantics for exercise, template and program names.
- **Every downloaded artifact is checksummed, not just the wrapper JAR** (N272). The wrapper pins Gradle's
  published distribution hash; `gradle/verification-metadata.xml` records the SHA-256 of every dependency
  artifact. Gradle verifies them on every resolve, and CI makes that explicit on the release runtime classpath.
  A new artifact is a deliberate metadata change rather than a silent download.
- **Large files split by responsibility, not by line count** (N285). The tag registry became one file per
  screen area behind the same `TestTags` API; the program document/import/schedule, template exercise block,
  workout top bar/feedback/status and workout state/snapshot/progression/seeding/weigh-in each moved to the file
  that owns them. `ActiveWorkoutViewModel` still owns all session actions — splitting the actions into several
  ViewModels is an architectural change the detekt note records as out of scope, not a mechanical move.
- **The records timeline is bounded and reuses the record rule** (N290).
- **The Plan side does not read the log** (B394). The trained count is selected by the visible view, so the
  default screen opens with the plan reads only; switching to Trained starts the bounded log query and switching
  back cancels it.
- **A document's ancestor walk is breadth-first and batched** (B393). It reads one level per query, preserving
  the breadth-first order and cycle handling while keeping the cost proportional to depth rather than row count.
- **One Weekly Review read at a time** (B392). `init` and the first resume both wanted to load; a new call while
  a read is active is ignored, which is also the retry rule (the button is unavailable while loading). A later
  resume, after the read completes, refreshes normally.
- **A favourite is a pinned selection, not a metric** (favourites). An Exercise series keeps its lift; pins
  are stored in order and capped at five, while the automatic recents remain a separate, three-entry memory.
  A favourite the library can no longer name is omitted rather than shown as a chip that selects nothing.
- **Adherence reads the phase of the week it is scoring** (N292). A per-week slot map, not today's
  `currentSlots`, feeds the grid, correction dialog, streak and ratio history; the date chooses the phase.
  Soft-deleted pre-phase days receive the same implicit week 1, because a backup still carries them.
- **An activity's numbers die with the activity** (N293). Changing or clearing the activity clears its duration
  and distance; the values are shown in history, and the editor accepts fractional minutes so a 45-second
  activity is not rounded to nothing.
- **A full favourites row drops the oldest pin** (favourites). The cap is five and the newest pin is what the
  lifter just asked to keep.
- **A summary line is drawn over the readings it summarises** (N40). The moving average sits above the series
  in both line and bar charts; its job is to be read through the noise, so the noise must not paint over it.
- **A phase is an authored week number, not a new program kind** (N292). `program_slots.phaseWeek` null keeps
  the old repeating week; a phased program numbers every day from one and derives the current week cyclically
  from its anchor, with gaps as rest weeks. The app never advances loads by itself **unless the lifter has
  switched that program to auto** (N299); the rotation still chooses the week and never changes a target.
  The editor remains one destination, and document/backup versions move because a v7 document would
  otherwise read every authored week as one.
- **An activity's numbers are optional and exact** (N293). Duration is stored in seconds and distance in metres,
  nullable like every other "not stated" value; the screen types minutes and kilometres and converts once. A
  workout refuses them, because these are the numbers an activity carries instead of sets.
- **A mid-session substitution keeps the plan row, not the movement** (N291). The session row's `exerciseId` is
  the movement actually used; `substitutedFromExerciseId` is the plan's original and survives a second
  substitution. The review pairs by the origin and marks the verdict with the stand-in; the write is refused
  once a set exists because those values describe the replaced movement.
- **A screen's day and zone are one value** (B391). A resume can change the zone without changing the date;
  emitting only the date would conflate that case, so `ScreenDay(date, zone)` is the flow. The daily check and
  write read the same pair the heading does.
- **The records timeline is fed by the repository, not by a screen-filled state** (B390). The DAO emits both
  record shapes under the same ordering and role rules as the record count; the ViewModel combines the flow,
  so a composable test cannot make an empty timeline look correct. The read is bounded before it leaves SQL.
 It reads the newest records rather
  than promising a complete ledger, and the DAO applies the same strictly-heavier/never-warm-up/longest-hold
  rule as [PersonalRecords]; the UI only groups and formats. A timed hold is its own row shape, because a hold
  and a load do not share a number.
- **Trained-muscle counts are counts, not a target** (N289). The same credit rule as the plan balance (primary
  1, secondary 0.5, warm-ups excluded) is applied to logged working sets in a window; the result is shown as
  counts only. P2.8's balance warnings remain parked until a target exists to warn against.
- **Every mass follows the chosen unit** (B500, amending N295). Settings promises the unit wherever a weight
  is shown or typed; N295 kept body metrics metric-owned, but then a 75 kg weigh-in still read 75 in pound
  mode while a lift read 44.1 lb. Measurements, goals, every mass metric, its target rate and the volume
  overview now read the chosen unit and carry its label, including the chart's axis ticks, and a pound goal is
  saved as whole grams. Body fat and muscle percentages stay percentages; storage stays grams. Rejected:
  converting only workout loads, which would make the setting a lie for bodyweight, the data it most obviously
  names.
  ([evidence](DECISIONS-EVIDENCE.md#b500))
- **The Statistics overview calls its total Sessions** (N410). The Workouts tile counted every finished
  session, activities included, while History split the same rows into Workouts and Activities. The tile now
  says *Sessions*; the count is unchanged, and History keeps the split. Rejected: adding an Activities tile
  beside it, which would put a taxonomy where the overview states one total.
  ([evidence](DECISIONS-EVIDENCE.md#n410))
- **History search reaches notes and exercise names without per-row reads** (N288). The history projection
  carries a GROUP_CONCAT of the live exercise names and the session note; the pure filter searches those and
  says which extra field matched, so the row does not look as if the plan name explained the hit.
- **Lean mass is derived, never stored** (N287). It is weight minus the fat mass the same day states; the two
  inputs are already recorded, so a stored third number could disagree with them. Missing either input is a gap,
  not a zero.
- **One write outcome names the row, for every editor** (N284). A shared `WriteOutcome<T>` — `Written(value)` or
  `Refused(value, error)` — replaces the three shapes that let B340 and B352 happen. The host clears it before
  the next write, so an equal-success is a new emission; a refusal stays observable and keeps the editor open.
- **A history-shaped read is a bounded number of queries** (N282). The program document and import merge
  should not cost one query per template or movement as a library grows; the two indices cover the session
  template and measurement date filters, and the document is assembled from whole-id sets. A query-plan test
  holds the indices to SQLite's actual choice rather than only the entity annotation.
- **A screen-local day is a flow refreshed on resume** (N286). The day a plan, measurement row or week review
  names is not a constant for a screen's lifetime: a device crosses midnight, and a screen can cross a zone.
  `ZoneSource` names the zone; the VMs keep the day in a state flow and re-read it on resume, so the row and the
  write agree without recreating the screen.
- **The release's mapping is part of the remote verification** (B388). A mapping upload that silently fails
  leaves a stack trace unreadable, so the remote verifier requires the mapping asset and compares it to the local
  build when one is available; the procedure uploads it before asking the verifier.
- **An exported-component claim is checked on the merged APK** (B387). Source components are only the ones
  the app writes; dependencies add providers, services and receivers. The release check allowlists the launcher
  and `ProfileInstallReceiver` only while the latter keeps `android.permission.DUMP`; anything else exported
  fails the build.
- **The debug variant may carry a test-only provider; the release may not** (N281, B389). The provider exists
  solely so `DocumentIoTest` can hand `DocumentIo` a real content URI. A provider in the test APK needs
  cross-package URI access that made the test hang in CI, so the accepted boundary is the release artifact:
  the provider lives in `src/debug`, which the instrumented tests run, and no release build carries it.
- **A message that must centre in a page is given the page's constraints** (B384). A child under
  `verticalScroll` cannot see the viewport height; a fixed fallback only centres inside its own box. Full-body
  loading/error states now sit outside the scroll, and a lazy-item overload uses `fillParentMaxSize`, which is
  the one place the viewport is available to the child.
- **A flow-derived message and its acknowledgement read the same result** (B383). Two collectors of a Room
  flow can produce different `DataError.Storage` causes, and the class compares by cause identity; an
  acknowledgement from one then never dismisses the other. The library shares one `stateIn` result, which also
  stops the read with the screen subscription rather than holding a query open for the ViewModel's life.
- **A pending form arrives with the state that names it** (B382). A loading screen cannot know whether the
  daily shortcut needs a blank form or today's entry, so its state is composed with null and updated when the
  answer arrives. The form flags are keyed on that incoming value, which lets them open then without reopening
  a form the lifter dismissed; a fixed `rememberSaveable` would only remember the first null.
- **A visible date goes through the one history formatter, even from a UTC picker** (B373). The custom range
  reads and writes UTC days to avoid shifting west of Greenwich, but it formats them in UTC through
  `HistoryFormat`, so the label matches every other date; the diagnostics report's sentences are resources,
  while its timestamps stay ISO because the report is for an exact instant.
- **A screen scalar belongs in SavedStateHandle, not only a rotation-scoped ViewModel** (B372). Search, sort
  and filter are cheap to restore and visible; keeping them in a MutableStateFlow survives rotation but not
  process death, which restored everything around them. Enums are saved by name, and a value this version no
  longer knows falls back to the default rather than failing the restore.
- **A loading wait keeps the screen that will replace it** (B371). The daily shortcut's Scaffold, title and
  back path stay while the list loads, and the add button waits; a bare message would be a different screen
  with no way back. `CenteredMessage` fills a bounded parent and falls back to a centred minimum box under an
  infinite scroll constraint rather than sitting at the top.
- **The calendar keeps a 48 dp day and scrolls rather than shrinking** (B370). Seven cells at 360 dp are
  about 43 dp, below the target; giving the row a minimum width preserves both the seven-column month and the
  target, with the header scrolling in step. Small accent labels use `IndigoLink`, which the palette test holds
  at 4.5:1 on every surface, rather than `primary`, which is the fill colour.
- **Every top-bar title is clamped and marked as a heading** (B369). `TopBarTitle` is the one-line component;
  the workout-detail bar needs a date beneath the name, so it keeps a custom column with the same one-line,
  ellipsis and heading rule on both texts. A long user-authored name is the test.
- **A disabled primary action must state its reason** (B368). A disabled Finish with no sentence is a silent
  dead end, so when no set can finish the session it is replaced by the same-slot reason, announced politely;
  Log set stays visible because its fields are right above it, with the missing value named below.
- **An empty form says why, and a saved form confirms the write in place** (N413). New movement's Add and the
  custom range's Apply were disabled on empty input without a sentence, so the tap read as a silent failure;
  each now carries its reason while the action stays held. A successful activity-number save leaves its fields
  on screen, so the active workout raises one confirmation per successful write in its snackbar; the
  confirmation is acknowledged for the write it answered, so a second save while the first is showing is still
  confirmed and leaving the screen does not repeat it. A failure keeps the error channel. Rejected: a toast
  after every action, because only actions whose effect is not visible in place need feedback.
  ([evidence](DECISIONS-EVIDENCE.md#n413))
- **A tab root has no Up arrow** (B357). A root is where the tab goes; an arrow offers to go somewhere the
  lifter did not come from, and on these roots it called `popBackStack()` and went Home. The rule lives in
  `TabRootTopBar` so all four roots get it, while pushed screens keep their own back arrow.
- **A message is acknowledged against the state that produced it** (B354–B355). A flow-derived failure cannot be
  cleared at the source, so the library filters the last-trained error through an acknowledged value and resets
  it when the read succeeds; Settings now clears its own write error when the snackbar is dismissed. A snackbar
  is the visible, announced surface in both places, rather than a line at the bottom of a scroll.
- **A failed stall read is a failure, not "the plan is moving"** (B351). The stall rule answers a question about
  the last three sessions; when that read failed, the first cut passed an empty history and the screen said
  nothing had stalled — an answer the app did not have. `PlanStallFinder` returns a `DataResult` and both the
  program editor and the week review surface the error. A result nested inside another block stops it through
  `DataError.asThrowable`, so the typed refusal survives rather than becoming a storage error.
- **A program's order is a run, derived from what was done rather than a stored cursor** (P3.9).
  The next slot follows the last slot trained or consciously skipped; a day simply missed leaves the
  run where it is, which is what the missed-day question is for, and an edited program re-derives
  its place rather than leaving a pointer at a slot that is gone. A program with **no weekdays**
  still runs A → B → C, because a cursor rather than a day attributes an order-only session to its
  slot. **Home does not offer the run** — the next-up row that used to is gone (N125), because a day's
  workout is the question home is for and the run is an answer no part of that screen can act on; the
  Programs screen is where a run is read, and the editor
  marks the place. **Rotation is by what was done, never by load**: choosing the next template from
  fatigue, soreness or accumulated load was rejected, because nothing the app records measures
  recovery and a rotation whose reason the lifter cannot see is a coach, not a log (N22's rule).
- **A deload is a week the lifter marks, never one the app computes** (P3.10). It is an event keyed
  by program and week, the shape of a skip, so it records a decision about how the block is going
  rather than being a dated plan (N16) or a derived week. **Exempt from the ratio, not from the
  calendar**: a deload week's scheduled occurrences are neither done, skipped nor missed, so a
  deliberate back-off cannot read as a failure, while its sessions still mark their days. A built plan's own
  days are the calendar's schedule (B161), and the missed-day question does not ask about an **exempt** week at
  all (B163, N300): a deload day has no slot a skip could record, and a marked week with no plan keeps its slots
  but the prompt — a judgement — goes with the score. **Nothing is scaled for you by the app** — a week marked
  with no plan prescribes what the slot's template prescribes (N73), and N147's creator writes a draft only
  when the lifter asks for it — and **the creator plans the next week** (N158): the mark is still the lifter's,
  but the one-week forward window replaces the old no-forward-view rule, because on a Sunday the old rule built a
  week that had already passed. The repository accepts the current or next week and refuses anything further; a
  built plan's days are all future, and the calendar and home read it when the week arrives.
- **A deload week can prescribe its own workouts, and the app drafts them only when asked** (N147,
  narrowing P3.10). The mark is still the lifter's; what the creator adds is a **plan for that week**: one
  ordinary template per day and a `program_deload_days` row keyed to the mark, so a two-day deload can be
  two days while the program has four. The draft is one visible rule — the plan's stand-alone working sets
  kept up to three, its highest rep target floored at five, its heaviest stated load kept at 60% (50/70
  offered) or the last finished session's where the plan states none, rounded to the exercise's step; no
  warm-up, no rung, and a deload effort target of 6.0 (N300) — and the screen's preview and the write read the
  same pure function. A timed movement keeps its hold and loses sets rather than being drafted as reps (B396).
  **Nothing scales by itself**: the creator writes only when called and the saved plan never recalculates;
  anything finer is a template edit. It applies to the **next week** (N158), so no deload day is in the past;
  the current week is still accepted for older plans, and the mark is written in the same transaction. Home's
  today plan and adherence's
  calendar and day dialog read the week's days instead of the slots; the missed-day question leaves a built week
  out (B163). A deload session names no slot, so the run pauses (P3.9), the week stays exempt from the ratio, and
  unmarking a built week asks first, leaving the templates in the library but not the week's plan (B162). The
  success card links to the workouts it wrote, and the adherence chip says a week is built (N148). **Reuse is the
  choices, not the numbers** (N150): a later plan can preselect the exercises the last one kept, matched by
  library id, and take its day count, then re-derives every load from the current plan; the **load share is not
  stored with a plan**, so reuse leaves it at the creator's current choice rather than guessing it; the last plan's
  day count and weekdays are taken by index (N154), and its exercises are read from the plan's current templates
  (N16, N155); a library id maps to the first current instance on reuse, because the stored plan keeps library ids.
  **The days are
  composed from the program's exercises, not copied from its templates** (N152): the days are headings and the
  program-wide pool is one list below them — one row per **source instance**, with that day's plan and name, and
  a chip per deload day on each row (N156) — and the day count is the
  deload's, not a prefix of the program; a movement on two source days is two rows, so the same exercise can be
  kept more than once (N157). The workout is named **Deload A · 5 Oct, Deload B · 5 Oct, …** in day order, with its
  week, so a year of them is not a shelf of identical names (N300); the weekday still starts from the source day at
  that position, and the
  template editor renames a workout that now mixes upper and lower work. The store was
  **schema 7** when this landed (it is **26** now); the **backup's `schemaVersion` stayed at 5** for that change
  (it is **10** now), so an older build reading a newer file keeps the mark and the workouts but not the plan (B165). The plan travels in the backup as authored setup; N47's program
  document still carries neither it nor its workouts, because a week-keyed plan is history.
  ([evidence](DECISIONS-EVIDENCE.md#n147))
- **An exempt week and a deload week are two actions** (N300). The mark is the **exemption**: it is named *Exempt
  week*, it leaves the program's own workouts and schedule alone, and its only effect is to leave the week out of
  done/skipped/missed and to stop the missed-day question. The built plan is the **deload week**: the lighter training
  the creator writes. The program screen offers *Exempt this week*, *Exempt next week* and *Build a deload week* in one
  place, because a vacation is known before its week starts and the calendar can only mark a week that already has;
  a later build reuses the mark it finds. Home says *this week is not scored* rather than labelling the full workout a
  deload, and a calendar exemption is offered only for a weekly program — a block's days are its own weeks (B398). The
  creator writes the 6.0 effort, names each workout with its week, and a built week's unmarking asks first and says
  both consequences: the week returns to the normal schedule and can read as missed, and the templates stay. The
  effort is the week's own number, not an invitation to progress: a workout a live deload week names earns no
  step, which is B400's rule and the reason the effort can be written at all.
- **A program with no end suggests a recovery week; it never schedules one** (N301). Settings offers a cadence
  — off (the default), every 4, 6 or 8 weeks — and the recovery screen says a lighter week may be due once the
  program has gone that many whole weeks since its last recovery week, or since it started when there has not
  been one. The mark's date is the count's base, so marking or building this week or next resets it; both are
  included because a recovery week already planned is not one that is due. It counts what the app can see and
  opens the creator; it writes nothing, notifies nothing and has no recovery model. An automatic deload, a
  percentage of an estimated one-rep max, a current or partial week, a second deload entity and a change to the
  60% rule are all still out of scope for the reason N300 states.
- **A substitute is an event keyed by slot and week, and it stands in for matching** (P3.11). The
  pick is made at the point of starting, like the missed-day question, and recorded for that slot
  and week before the session opens; editing the program instead would change every week that
  references the template (N16, inherited by P3.3). A session started from the substitute settles
  the slot's occurrence, so P3.3's matching is read with the substitution and the app stops asking
  about a day already trained, and adherence scores it against the slot — the day was scheduled and
  it was done, whatever it was done with. Clearing is always allowed, because a mis-pick would
  otherwise be permanent and the record is the lifter's statement rather than the app's.
- **A substituted row consumes its plan's occurrence and is never paired with a plan** (B395). The live
  workout pairs by the row's **origin** — `substitutedFromExerciseId` when set — and skips the stand-in,
  so it cannot borrow a later entry of the movement it now performs, and the real row keeps that entry.
  The stand-in therefore prefills from its own history and progression writes nothing for the movement it
  replaced; the review still pairs it with the plan it stood in for (N291).
- **A program's known limits are inherited, not new** (P3.3): an occurrence resolves only when
  the workout was started from that template, a second session from the same template in a week
  is unmatched, and editing a template changes every week that references it — N16's
  living-template decision, unchanged. P3.12 adds one more the union makes reachable: a session
  names only its template, so when two active programs put one template in a slot, that session
  settles an occurrence in **both** and advances both runs. Telling them apart would need the
  session to record the slot, which P3.8 deliberately did not do; it is recorded here so the
  overlap is a known limit rather than a surprise.
- **Superseded by N125: a substitute trained from a next-up row recorded nothing** (N85). The row is gone,
  and with it the whole path — `startSubstitute`, the second substitute callback, and the picker's
  conditional *Restore the scheduled workout* — so nothing offers an unrecorded substitute now: every
  *Substitute* belongs to a card, and a card *is* today's occurrence by construction. The entry is kept
  because the rules it settled are still P3.9's: a run advances past the template a session **trained**,
  and nothing here ever held it still, which an earlier version of this entry had claimed. A next-up row
  had no occurrence to key a substitution to — the run is calendar-free and `ProgramRun` carries no week —
  and the alternative then rejected (a session naming a template but settling no occurrence, needing the
  session to carry a second fact) stays rejected for the same reason.
- **A template exercise's block is folded until its name is opened** (N91). A plan's controls are the
  editor's job, but the *names* are what the screen is scanned by, and by N81 every block drew its plan
  lines, its rest/cue/RPE fields and *Add set* — five exercises made a long scroll of controls with the
  names lost among them. The row is therefore the whole of a block until its own name is tapped, and
  everything below it folds together. **The name is the control**, not a chevron beside it, because the
  name is what the lifter is looking for; the row's ⋮ is untouched, so opening a block is never a tap on a
  menu, and the label names the *action* while the state is announced beside it — the same name behaving
  differently depending on unseen state is the thing a screen reader cannot report for itself (B21's rule,
  applied to a fold). **The state is per exercise and `rememberSaveable`**, for N84's reason: this activity
  declares no `configChanges`, so a rotation would otherwise fold what the lifter opened. **A newly added
  exercise opens**, so its first set can be taken without a second tap, and only the blocks the plan already
  held start folded — the one exception being a first composition while the plan is still loading, which has
  no ids to tell apart and so opens them all. The state lives in `ui/components/RowFold.kt` rather than in
  the screen: it is a list of ids and a per-row flag, and the editor's own file and longest function are both
  at the length this project allows.
- **A removed planned set comes back at the position it held** (N90). The editor's set delete used to
  soft-delete the row and say nothing, so a mis-tap was unrecoverable; the workout's own answer is the shape
  it takes (N7, B3) — a snackbar naming what went, with *Undo*, held by the ViewModel until the message is
  taken — but **where it comes back is deliberately not the workout's answer**. The workout *appends*,
  because a log is read by what was done and "the values come back, the position may not" is the honest
  limit there. A plan is the other way round: **its order is the plan**. A set's `setIndex` is its position
  and a run's ladder is read by position (`runAt`, `rungWeightAt`, N79), so appending a restored rung would
  silently rewrite a drop ladder — a plan the lifter never wrote, produced by an undo. The soft delete is
  what makes the honest restore possible: the row and its index are still on disk, so the restore clears
  `deletedAt` and shifts the survivors down to make room, renumbering the exercise from there. **A run comes
  back whole**, because the rungs are not separate sets — a run whose anchor is gone reads as nothing — and
  `deletedAt` doubles as the identity of the one write that hid it, so an undo reaches its own removal and
  nothing else. That last part is load-bearing: without it, a restore that put back "every hidden row" would
  resurrect a set the lifter had deleted deliberately a moment earlier. Only one undo is offered at a time,
  as the workout's is, and it goes with the exercise that owns the set, so an Undo can never outlive the
  block it would restore into. **The box sits at the scaffold's foot**, not over the list, so the block's
  *Add set* — the control the delete lives beside — is never covered.
- **An active program is one row on Programs** (N411, reversing N92). N92 pinned the active program as a
  card in the scaffold's bottom bar, so after *Use* the screen showed the same program twice — its row and an
  unlabelled card, both reading *In use* — with nothing saying which was authoritative. The card is gone; the
  program's own row carries the active state, and the list again keeps clearance only for the *New program*
  FAB. Rejected: keeping the card with a heading or another purpose, because the list row already is the
  program's entry and the card repeated its facts; and removing the state from the row, because the program
  list is where a program is managed. ([evidence](DECISIONS-EVIDENCE.md#n411))
- **The program editor is one scroll, header included** (B501). On a short window the weekly editor's header
  filled the view while only the lazy slot list below scrolled, so a swipe begun on the header moved nothing
  and the Due weekday row could not be reached. The page is now one vertical scroll, the slot list is an
  ordinary column and the bottom inset is trailing space, so the weekday row is reachable from a swipe
  anywhere. Rejected: keeping the lazy list and giving it weight, because the reported gesture began on the
  header, which stayed outside whatever that list scrolled. ([evidence](DECISIONS-EVIDENCE.md#b501))
- **Programs and Templates link to each other from their own bars** (N93). They are siblings — home's action
  row opens both (N42) — and the only path from one to the other was back home and in, which is a trip
  between two views of the same thing: a plan and the schedule that orders it. Each bar carries the entry,
  sitting with the actions it already has (Programs' *Load*, N47) rather than floating over the list, because
  it is a place to go rather than the one action that screen makes. **It is a way across and not a third way
  to start anything**: it asks nothing about a session being open, and a running workout is still answered by
  the templates list's own disabled *Start* (N78, B43) rather than by this entry being hidden.
  ([evidence](DECISIONS-EVIDENCE.md#n93))
- **Superseded by N125: a next-up row stated the program and the count on lines of their own** (N88). The
  row is gone, so the shape it argued for has no control left to describe — and the *today* card, which the
  entry deliberately left alone, is the only card standing. Kept for the reason it was written: the split
  was **the row's shape, not a wrap**, and a count that shares a line with a name is at the mercy of how long
  that name happens to be. If a card ever states two such facts again, that is the argument to reuse.
  ([evidence](DECISIONS-EVIDENCE.md#n88))
- **The library's rows are a two-rule shape: a category holds movements, and nothing holds a movement**
  (N95, cut back by N110). The grouping is a **link**, so every movement stays loggable and keeps its own
  records, step and prefill, while the views that fragment when one movement is scattered across rows can
  be read as one thing. The head is a **category**: it is **never offered and never logged**, and it is a
  *statistic* rather than a classification. Rejected: merging a family into one row, because a paused
  bench is a different lift with its own records. ([evidence](DECISIONS-EVIDENCE.md#n95))
- **A movement reads its family's pattern, primary muscle and secondary muscles, and states its own
  equipment** (N110, on N103's rule). Those three are nullable, **null is *unstated*, not `OTHER`**, and
  the winner is the same for all three, the secondary list included: **own-if-stated, else the
  category's**. **Equipment is the one fact that never inherits**, because a family spans equipment, so a
  category cannot state one for its members. Rejected: copying a category's values onto its movements,
  which fails the first time a lifter renames a family. ([evidence](DECISIONS-EVIDENCE.md#n110))
- **A movement states its own secondary muscles, and the form is where it says so** (N403, on N110). The
  detail screen drew the **effective** list and the form had no field for it — `ExerciseEdit` existed on the
  rule that secondary muscles were "not among them" — so a seeded movement whose secondaries a lifter
  disagreed with skewed their muscle volume (N122 counts half a set per secondary), their recovery gate
  (N377) and their plan volume with no route to correct it short of hand-editing a backup. The form gains a
  chip field over `MuscleGroup.entries` **minus the draft's primary**, led by an inherit chip that names what
  *not stated* reads — *"reads Glutes, Core from Upper/Lower"*, or plain *Not stated* where nothing above
  names a list. **Empty means inherit**, the rule a null primary already follows, so nothing new is stored:
  the column and the backup already carried the list. The write keeps the list in **taxonomy order with the
  primary dropped**, so the two fields cannot disagree, and it filters there rather than in the picker because
  a backup or an import can carry a row the form did not write. **The read view keeps the effective list** and
  gains no attribution: the form is where own-versus-inherited is stated. **The edit is retroactive by
  construction** — half-sets, the gate and search are read from the current taxonomy — which is the point
  rather than a side effect. Rejected: a third *state none*, which would need a model change for a state this
  app has never had — *Other* is the answer the primary field already gives; allowing the field only on custom
  movements, which leaves the seeded library, the actual complaint, uncorrectable; attribution on the read
  row, which answers a question the form answers; and making a family's own list editable, which stays
  read-only (N117) and is the one hole this leaves — a wrong inherited list is fixed per movement or not at
  all. ([evidence](DECISIONS-EVIDENCE.md#n403))
- **The unstated primary muscle says Inherited, and names what it reads** (N414). The edit form's null option
  displayed *None · Adductors* beside the picker's literal *Adductors*, while the read view resolved
  *Adductors*, so the form could not say whether the movement named a primary of its own. The option now says
  *Inherited · Adductors* — the shared not-stated wording also covers movement pattern — and the inherited
  option has its own tag because its label follows the family. The read view keeps resolving the effective
  value; own-versus-inherited is stated in the form, as N403's rule already says. Rejected: showing only
  *None*, which would hide the value used by volume and recovery, and removing the explicit *Adductors*
  choice, which would leave no override. ([evidence](DECISIONS-EVIDENCE.md#n414))
- **The movement pattern is a row's own when it states one, and its family's when it does not** (N96,
  amended by N103 and N110). Whether a family presses or hinges is the family's to decide, so the seed states it once
  on the category and no movement under it states one — but the **rule** is own-if-stated, the same one the
  muscle follows, because a rule that held only while no row stated what its head also
  stated would diverge the first time a lifter set one by hand. **A row that states none, with nothing above
  it that does, has no pattern** — one fact, one home, and a loose custom movement is exactly the case where
  "press or pull" says little. The merge took the vocabulary from eleven to nine: `HORIZONTAL_PUSH` and
  `VERTICAL_PUSH` became `PRESS`, the two pulls became `PULL`, and **LUNGE stays out of SQUAT** because "have
  I been squatting?" has an answer and lunges are not it. **The four retired names are gone from the enum**
  (N104): nothing can reach them, because 2.0 starts a store that never held one and refuses a 1.x file before
  the decoder, which is what a legacy value was for while a 1.x row could still be read.
- **A head reads as one number, and which metrics take one is decided per metric** (N97, narrowed by N110). A
  *head* is a row that holds others, and **only a category does** — a movement heads nothing — so its series
  reads its own id and the ids of the movements filed under it, which are distinct, so the union cannot
  double-count. The head's own row is included, which costs a category nothing because it never names a set.
  **The statistics lift list is the one list where a head is offered — and only for the
  metrics that read one** (B98), a read-view exception to N95's rule rather than a repeal of it: a head is
  still never offered while logging and never named by a set, the pickers that log keep their filter, and a
  metric that reads a single id is offered movements only, because choosing a category there would draw an
  empty chart under a label promising a family. Volume, total reps, RPE, muscle feel and joint pain roll up,
  because each is a sum or an average that means the same thing over a family — **the ratings counted once per
  logged exercise, never once per set or from whichever row the query returned first** (B97); **a heaviest set
  or an estimated 1RM does not**, because a paused single merged into a competition bench reads as a
  decline that never happened. **Records and progression stay the exercise's**, and so does assistance: a
  record belongs to the lift that was performed, and whether a family is uniformly assisted is a fact about
  its *sets*, which the picker cannot know before any set is read.
- **A movement filed under a movement is flattened onto its category, never cleared** (N110, on B92). A file is
  the one place a link this app would never write can arrive, and **every variation in a file written before
  this change is exactly that link**, so the shape rule walks up to the first category and files the row there.
  What the row used to read from each movement above it is **folded onto the row first** — muscle, secondary
  list, pattern and equipment — because a variation has become an ordinary movement and a movement states its
  own facts, so this is the one moment a formerly inherited value has no other home; equipment travels with
  them even though it is never inherited *live*, or a paused bench would arrive with no bar. A **cycle** is the
  one case cleared rather than folded, because there is no top to reach. **The device's own store is carried
  across the same way** by a migration, which also fills a seeded category's pattern and muscles from the seed
  itself — but **only while it states nothing**: a value a lifter gave is never overwritten, and what a movement
  already states is never stripped.
- **A program document is its own format, and every exercise it names travels with it** (N47). It has a
  **version of its own** and carries the program's *definition* — the program, its slots, the templates
  those slots name and their planned work — not its history, because skips, deloads and substitutions
  belong to the device that trained them. A user's own exercise id means nothing on the receiving
  device, so the definition travels whole and the receiver creates what it lacks. Loading **merges by id
  and overwrites nothing**, and the program arrives **inactive and last**. Rejected: restoring a row
  this device has deleted, as the backup does, because this is an additive share (B51).
  ([evidence](DECISIONS-EVIDENCE.md#n47))
- **A plan is read by its order, never by the number a row was stored under** (B72, B257). The app keeps its
  own plans contiguous from 0 (`addSet` appends `max + 1`, a ramp takes `0..n-1`, B34), so the two are the
  same number for anything this app wrote — which is what let a program document number a table's sets from
  1 and still pass every test. The workout finds a plan's next row by how many sets are logged, so matching
  the *stored* number gave a plan loaded from such a document no target at all for its first set and the row
  above it for every later one: the first set fell back to history or the default, a ramp prescribed the
  wrong load, a warm-up landed on the second set, and the plan's last row was never used. **Both places that
  pair a plan row with a session's sets read an ordered list**: `plannedTargetFor` takes a place, and
  `runContinuesAfter` answers with places rather than indices. That makes a document written the old way —
  and a plan already imported from one — read correctly as it stands. The helper writes the app's indices
  now, and the document fixture pins them, which is the assertion whose absence let both hosts stay green
  while disagreeing. Rejected: renumbering on import or in a migration, because a plan's rows are places
  either way and rewriting prescriptions the lifter did not touch is a worse answer than reading the order
  that is already there.
  ([evidence](DECISIONS-EVIDENCE.md#b257))
- **History that predates the app is converted outside it, by a page the app never talks to** (N159). The app
  reads only its own formats, and it must: the backup's import is one transaction that names no row when it
  refuses, and its merge never overwrites, so a generated file either fails opaquely or lands unchecked and
  cannot be corrected. The conversion therefore lives in [`docs/`](docs/) — a zero-dependency page with no
  build, no request and no stored training data, which runs from Pages and from disk — and writes the four
  collections a backup requires at the backup's own `schemaVersion`. **The input is a flat row list, not the
  app's format**: a model transcribes the sheet and the page does every conversion (whole grams, half-points,
  epoch millis, enum names, ids), so the error-prone half is code with tests. **Ids are deterministic**, keyed
  on the source coordinate rather than the values, so the same file twice adds nothing and a file whose first
  import failed can be fixed and loaded again; correcting a row that already landed means deleting it in the
  app and raising the revision, because the merge never overwrites. **The file carries nothing but history** —
  goals, measurements and programs are omitted rather than defaulted, because a generated block would be data
  the tool has no business writing. Rejected: a CSV import inside the app, which would be a second parser with
  no review step, and `.xlsx` reading, which needs a dependency and is one *Save as CSV* away.
  ([evidence](DECISIONS-EVIDENCE.md#n159))
- **A lift's progress may be drawn from a loaded file, and the numbers stay the app's** (N165). The web helper
  charts one movement from the export the lifter loaded: the heaviest working set and Epley's estimate from
  it, movements only, kilograms only, nothing stored. That is not the *web dashboard* the roadmap refuses —
  that line is about a surface that holds, syncs or accounts for the record, and this one holds a file it can
  close. The fence is explicit: no persistence, no fetching, no account, and **no second definition of a
  metric**. The estimate keeps the app's rules (0.5 kg rounding, a single rep is the max, nothing above 12
  reps), the warm-up exclusion is the app's own, and so is the row filter: a deleted session, exercise or set
  and an unfinished session are excluded exactly as `TrendsDao` excludes them, because a chart that counted
  them would show a session the phone does not (B179). A generated fixture runs the app's
  `toExerciseTrendPoints()` and the tool's series over the same rows. A family head is not offered, because
  aggregating one is the app's roll-up rule re-implemented. **When no export is loaded, the chart reads the
  rows being imported** (N165 amended): they are built without the catalog, so an exercise name that is not
  mapped is charted as itself rather than leaving the panel empty, while the export still refuses that name
  until it is mapped — a chart is a view of the record, not a write. The panel names its source, and the list
  below is labelled *In your export* or *In these rows* accordingly.
  ([evidence](DECISIONS-EVIDENCE.md#n165))
- **Body data may be written from a Waistline backup, DAILY records only** (N166). The helper may append
  `measurements` to the backup it writes: one DAILY row per day — weight in grams, body fat and muscle in
  tenths of a percent — and no tape sites. Waistline's numbers are in the unit its own `settings` names, and
  the panel shows that unit and lets it be corrected; a day becomes local noon, so a zone change cannot move
  it; the row's id is a hash of its day and kind, so a re-import adds nothing and restores a row the app hid.
  **A day the device already holds wins over the file** (B178): the app keeps one entry of each kind per day
  (N113) and an import adds rather than overwrites, so a file row for a day already recorded is skipped
  instead of becoming a second live entry — which is the state the app's own `findOnDay` exists to prevent.
  A stat the app cannot store is named in the panel, never silently dropped — refusing the whole file would
  refuse every Waistline backup, which always holds tape sites. The app needs no new format: it already
  carries measurements and restores them, and a fixture proves its codec decodes the output.
  **A real export dates a day with `dateTime`, not `date`** (B220): an ISO instant at UTC midnight, read by
  its own date part rather than through a local `Date`, because UTC midnight is the previous day anywhere west
  of Greenwich and a weigh-in moved by a day is a wrong record. A `date`-only document is still read, and a
  file whose days cannot be dated **says so**: it is reported with the reason, never shown as loaded over
  zero days — the first version of this reader trusted a hand-written fixture and silently imported nothing
  from every real file. The **panel renders with no file at all** (B222): its empty and broken-file plans are
  pure and null-safe, because the page draws once before a load and once after *Clear body*, when there is no
  reader to ask.
  ([evidence](DECISIONS-EVIDENCE.md#n166))
- **A program may be written from a table, as a document, and the app stays the editor** (N167). The helper
  writes a `ProgramDocument` (format version 4) from a sheet: one row per planned exercise, days become
  templates, weekdays become slots, names resolve against the lifter's library and then the seed, a name in
  neither is created as a movement, and loads are kilograms. It creates and never edits — the app inserts by
  id and never overwrites, and a live program under the document's id ends the merge rather than letting the
  document's new day attach to it (B180), so a re-imported edit is a no-op — and the page says which case a
  same-named program is: unchanged, restored, or a second one. **A table's identity is the file it came from as
  well as its name** (B266): the id is a slug of both, so two spreadsheets that name the same program are two
  programs while re-dropping one file stays a no-op. The cost is accepted and stated — renaming the file makes a
  second program — and a **pasted** table has no file, so it keeps the name-only identity it always had, which is
  what leaves the app to say when a name is already taken (B267). **That sentence is a comparison, not a count**
  (B267): when the document's id is already here the app reads the plan it holds under that id and compares the
  document's planned movements — day, movement and place — with it, because the idempotent sentence and "a
  different plan has this name" both add nothing and only one of them is true. Loads, rep ranges, rests and notes
  are left out: the import would not have merged them over a live program either, so silence about them is not a
  loss. The document is the same format the seeded
  examples use (P3.19), so one codec and one fixture cover both.
  ([evidence](DECISIONS-EVIDENCE.md#n167))
- **The app offers three example programs, and they are documents** (P3.19). A new install's Programs screen
  offers *Start from an example* beside *Load a program file* and *Start empty*: full body × 3, upper/lower
  × 4, push/pull/legs × 3, shipped as program documents in assets and inserted through the same codec and
  merge a picked file uses. They are structure only — seeded movements, no loads, a target RPE of 8 so N50
  has a gate — and arrive inactive, so the lifter renames and activates one rather than the app choosing.
  Nothing is installed at startup: an example appears only when its card is tapped, and a deleted one comes
  back the same way — the document un-hides its own program row and nothing else (B177).
  ([evidence](DECISIONS-EVIDENCE.md#p319))
- **A saved plan offers the schedule, and lands in the program it was added to** (P3.18). *Save as plan*'s
  confirmation offers *Schedule it* beside *Open the plan*: pick a program and a weekday (or none, for an
  order-only slot), the slot is written, and the offer moves to that program's editor, where the week is
  finished. The copy stays the repository's transaction (N31); this adds only the second question — when —
  at the moment the lifter has decided to keep the workout, and it never chooses the program or the day.
- **A workout can be born in the program that needs it** (P3.18). *Add workout* offers *New workout* before
  the plans that exist: the template is created, its slot appended, and the plan opened for its exercises.
  The two writes stay separate repository calls, and the slot is added only after the template exists, so a
  slot never points at nothing. It is the same rule the schedule offer follows: the screen the lifter is on
  is where the missing row is made.
- **A plan exercise is prefilled from the last session, and the warm-ups stay out** (P3.18). Adding an
  exercise to a template reads the last time it was trained and writes one target per working set: the reps
  performed become the range's both ends, the load becomes the target, the assistance carries only when it
  was used. A warm-up is the lifter's ramp rather than the plan's work, so it is not copied. The numbers are
  ordinary targets — accept by leaving them, disagree by editing — and a lift with no history, or a failed
  history read, adds an empty plan rather than failing the append that already happened. **A failure while
  filling them is reported, though** (N168): the append stands and the picker says the targets could not be
  written, because a storage error that vanishes leaves a plan the lifter tops up without knowing why. The
  picker remembers the exercise that landed, so a second tap answers as that add rather than duplicating it.
- **The plan editor has one way to add a set, and the tap writes the last set's copy** (N46, withdrawing
  P3.18's quick entry). The count/reps/load row was a second way to type what one button does, and two entries
  can disagree about what "the plan's next set" means; it also cost the block a row of fields on every visit
  for a count that is usually one. *Add set* now appends the copy itself rather than opening a dialog: a set
  is nearly always the one before it again, the new row lands in the list, and a set that differs is edited by
  tapping that row — the same door every planned set already has. **The dialog remains for the first set**,
  which has nothing to copy, and for an existing row, and **the run's value is not copied** (N79): it belongs
  to the run's first rung and the rest inherit it, so a copy of that rung would be refused as a second value
  on one run. One add is in flight at a time (B461), because the tap is now the write. **A copy takes the same
  role fallback the session does** (N79, N220): a held movement cannot record a rep-stated role, so a plan that
  already carries one — imported, or authored before the picker knew the movement's shape — does not gain
  another from the tap. The removed field wrote ordinary targets, so nothing downstream changes and a plan
  authored with it reads exactly as it did.
  ([evidence](DECISIONS-EVIDENCE.md#p318))
- **A bulk answer takes each set's own step, and the rep wins when a row offers both** (P3.17). The question
  offers one control per direction where two sets share it, and — when the directions are mixed — one that
  takes each row's own: the rep below a ceiling, the load at it. A plan with no ceiling offers both on the
  same row, and the rep is taken there because it is the smaller step at the same load. Picking is still not
  writing: only *Done* reaches the plan.
- **The prefill states one source, and it is not labelled a recommendation** (P3.17, amended by N376). Under
  the next set's fields a line names the plan where the planned set states a target, or what the lift did last
  time where it states none — no plan, a row that names no number, or a rung whose targets are derived — so the
  lifter reads one origin for the numbers on screen. A plan that names reps but no load therefore leaves the
  field's load unlabelled: that is the cost of one source, accepted. The set named is the one the prefill read
  — the last set for an ordinary set, and a **rung's own place last time** for a rung, which is where its reps
  come from (N168) — not the session's best, so the line explains the number on screen. It is not the app's
  opinion of what to do next (N33): it is where the numbers already on screen came from.
- **The progression prompt is a three-way choice, and the old switch still answers** (P3.17). Settings carries
  *Ask*, *Apply at Done* and *Off* instead of on/off: the middle is the lifter who wants the steps taken
  without tapping each one, and a boolean could not express it. Apply opens the same question with every
  earned step already picked, so the plan is still read before it is written and one *Done* is the consent
  (N33). A device that never opens the control reads its old switch — on means Ask, off means Off — and the
  old key is never written again.
- **The progression step is the movement's own, and the plan states the rule instead of offering a second
  place to set it** (P3.17, correcting the row's premise). N77 and N111 already give every movement a weight
  step, authored in its editor and carried in the backup, and the progression offer uses exactly it; N74
  already decides the direction from where the set sits in its range. A nullable field on the *plan's*
  exercise would be a second place for one number, and a device setting would put an authored training
  decision outside the file that is the app's only escape hatch. So the plan gains the sentence it lacked —
  the rep below the ceiling, the weight at it, the gate, and which one is missing (B181 corrected the first
  wording, which named the weight step as the only one) — and adds no storage.
  ([evidence](DECISIONS-EVIDENCE.md#p317))

- **A finite program is an order with an end, never a dated plan** (N174, N175). A sequence is a
  program whose slots are done once, in order: its kind and an authored **start date** are two columns
  on the program, and where it has got to is **derived** from what was done, like the run. Nothing is
  written per day or per week — no plan-per-date entity, no stored due date — so a session trained late,
  a slot moved, or a program edited afterwards re-derives the schedule instead of leaving a date that has
  passed. This is N16 read forward rather than reversed: a dated *instance* is still refused; what a
  sequence adds is an end, and the anchor a first due date needs.
- **In a sequence a weekday places one occurrence; in a weekly program it repeats** (N174, N176). The
  same column means two things by kind, and that is the whole difference the kind makes to a reader. The
  due date is the first matching weekday **strictly after** the last thing done, or at the start when
  nothing has been, so a session done on Saturday is not instantly overdue; a slot with no weekday is
  due the next day. **Only what happened at or after the start counts** (B196): a session is matched by
  template and templates are shared by every program that names them (N73), so a block would otherwise
  arrive part-done on history it never did, and a workout trained in another program would advance it.
  Because a sequence's weekday is not a recurrence, the four week-keyed readers leave
  it out — the ratio and its grid, breakdown and streak, the missed-day question, the deload creator,
  and the substitute pick — or every Monday of a nine-session block would count as a scheduled day
  forever. A sequence's progress is its place in the block instead. **A block's skip is its own
  action, dated the day it was taken** (B195): a weekly skip is keyed to its week because the
  occurrence is the week's, while a block's session happens once and has no week to be keyed to, so
  the column that holds a week's start holds that day. **It asks first** (B356): the skip advances the block
  permanently and there is no un-skip, so the one tap that writes is a confirmation rather than the card's
  action button.
- **A program's kind and start belong to the program's definition, so an edit may author them**
  (N174, N178, **amended by N186**). N174 first had them device-owned on an edit, like `isActive` and
  `position`; N186 reverses that half because the helper must be able to build a whole block, and a
  field the page can show but change only in the app is a round trip for every program it authors.
  The distinction the split rests on is *placement* versus *plan*: which program home follows and where
  it sits in the list are the device's (`isActive`, `position`), while what kind it is and when it
  starts are part of what the document describes. **The editor's kind toggle authors today as the
  start when none is set** (B196): a block needs a beginning, and falling back to the creation date
  would make a program that has been trained for months arrive already under way. So an edit compares both, names `PROGRAM_KIND` and
  `PROGRAM_START` with the new value as the change's `detail`, and the app writes them from the
  document's own values rather than re-parsing the detail — which exists to word each host's preview.
  They are still honored when a program is created, so a table or a new program can arrive as a block.
  Both editors show the start only for a block, because a weekly program's weeks are the calendar's,
  and an absent start keeps the fallback N174 gives it: the day the program was created.
- **A block can be authored entirely in the helper** (N186). The program table gains `Kind` (weekly, or
  block — `one block` and `sequence` are the same answer) and `Start` (`2026-10-05`), said **once for
  the whole table**: two rows naming different kinds, or two starts, are refused rather than resolved
  by whichever came last, because a program kind is a fact about the program rather than about a row.
  The program editor carries the same two controls for a program already authored, and both write
  straight into the document, so a block — its shape, its start, its loads — can be finished before
  the app ever opens the file. Rejected: a second kind of table (a block sheet beside the weekly one),
  which would be two dialects of one format for a column.
- **A block's progression is its own session's, and that is why RPE still earns steps** (N174, P3.21).
  Progression is per prescribed set of a template, and in a sequence every session is its own template —
  so a step accepted on session 3 rewrites session 3 and nothing else, and a block's prescribed numbers
  never drift. That needs no per-program progression mode: the per-set rule cannot carry a step across
  sessions. N299 later gave a program a switch, but it decides whether that same step is applied, not
  which session a step belongs to; a block that wants none still chooses *Off*.

## Adherence

- **Adherence counts occurrences; the calendar marks days. They are two questions** (P3.5). The
  ratio is done over done + skipped + missed, one per scheduled occurrence, while the grid draws
  the days a finished session happened on. Counting *days* in the ratio was rejected: two slots
  may fall on one Tuesday and P3.3 settles them one at a time, so a doubled schedule would hide a
  miss behind the one day it shares with the session that was done.
- **Done means finished, not started — deliberately stricter than the prompt** (P3.5, amending
  P3.3's rule for a different question). P3.3 asks "should I nag you about Tuesday?", so a start
  silences it; adherence asks whether the training happened, so an abandoned start is a miss and
  marks no trained day. Reusing the prompt's started-session rule was rejected because it would
  record a session opened and abandoned as training. ([evidence](DECISIONS-EVIDENCE.md#p35))
- **One window: the month the grid shows is the month the ratio covers** (P3.5). The calendar
  navigates back through history and forward no further than the current month, and days after
  today are drawn but never scored — only a day strictly before today can have been missed.
  A rolling window drawn beside the grid was rejected because the number and the grid would then
  be counting different things.
- **With no active program there is no ratio, and the calendar still marks the days trained**
  (P3.5). A trained day needs no schedule; a ratio does, and without an active program there is no
  schedule at all (N56). The template pins that used to stand in carried no skip record — a deliberate
  rest on one was indistinguishable from a miss — so scoring them was rejected. A month with no elapsed
  scheduled day says so rather than reporting 0% or 100%.
- **A trained day is the finished session's own day, and a week is taken in that session's own
  zone** (P3.5, extending N25 and B45). A workout performed abroad marks the day it happened even
  when the device's month has moved on, and weeks stay Monday-start in that same zone because
  that is what a `program_skips` row is keyed by.
- **No schema change** (P3.5). Everything it reads shipped with P3.3 at v20 — `program_slots`,
  `program_skips`, and `workout_sessions`' `templateId`, `finishedAt` and `zoneOffsetMinutes` —
  and the aggregate is the same pure, JVM-tested `ProgramSchedule` the prompt uses, fed the
  window's finished sessions. P3.3's inherited limits stand, except where P3.13 lifts one: skips
  exist only from P3.3 onward and only for a week whose prompt was answered **or one the lifter
  corrected by hand**, an unanswered past week still reads as misses until it is corrected, and the
  schedule is the program as it is *now*, so editing a slot rewrites past weeks.
- **A skip is the lifter's statement, so they can add and remove one by hand** (P3.13, amending
  P3.5's stated limit). Tapping a scheduled day opens what that day scheduled — one row per
  occurrence, because a day can schedule two, exactly as the ratio counts (P3.5) — and each row can
  be marked skipped or unmarked, using the same `program_skips` row. **Adding looks backwards
  only**: a day passed over is behind you, so only today or earlier is offered. Removing is always
  allowed and soft-deletes, returning the day to done, missed or pending by P3.5's same
  definitions. The app never removes a skip itself and *Continue* keeps writing a whole week: the
  correction is a second, explicit writer rather than a second opinion. A finished session is not
  correctable — it is the record — and a deload week offers nothing to correct, because it is not
  scored (P3.10).

- **The breakdown is the same aggregate, read two ways, and the parts are the whole** (P3.14).
  The per-slot counts are accumulated in the same pass as the totals rather than recomputed, so
  there is one definition of done, skipped and missed and the rows cannot drift from the ratio
  above them; a slot with nothing scored is left out, because a row of zeros answers nothing. The
  per-lift rows are a second grouping over N14's join — a slot's template names the exercises it
  trains — which is what answers "am I skipping *this lift*, or this day": a lift trained by two
  slots is counted in both, so those rows deliberately do **not** sum to the month's total the way
  the per-slot rows do. Counts, not a per-row percentage: two of three is not 67% of anything worth
  printing. It needs an active program, for the ratio's reason (P3.5): with no schedule there is
  nothing to break down. No schema change — every row is the aggregate P3.5 already reads.

- **A streak counts scheduled occurrences, not days, and is shown with its start** (P3.15).
  Consecutive calendar days was rejected because it would break on every rest day, and by P3.5's
  rule an unscheduled day *is* rest, so it is invisible here rather than a gap. A skip and a miss
  both break the run — the occurrence was scheduled and it was not done — while a deload week
  neither extends nor breaks it, because it is not scored (P3.10). Today is the one case that is
  neither: an untrained today is stepped over rather than counted as a break, or the number would
  be wrong for most of the day. The walk is bounded by the Monday the earliest active program was
  created, because a slot day before the program existed was not an occurrence; an order-only
  program and no program at all both report no run, the second for the ratio's reason (P3.5). It is
  a number with its start and never a nudge: the app has no notifications (P4.7 is parked), and a
  streak that pushes is a coach.

- **The ratio's history is the same aggregate per month, so a point cannot disagree with the
  grid** (P3.16). A month is the right grid and too short a judgement — a block is four to six weeks,
  so a change that took one reads as one flat month after another — so the ratio gains a chart of
  one point per month while the grid keeps its month. It is deliberately the *same* `monthAdherence`
  evaluated once per month over one wider read rather than a second ratio: P3.5's one-window rule
  holds, and a point and the grid it came from cannot drift. A month with nothing scored is a gap
  rather than a zero, which is N37's rule for a trend line said again — the chart breaks the line
  instead of drawing through a month nobody scored. The window is twelve months and is **not** N21's
  statistics range: that setting is another screen's chart window, and reusing it would make one
  number mean two things. Because it has to agree with the grid, the history inherits P3.5's limits
  instead of inventing a second answer — including that the schedule is the program as it is now.

## History and transfer

- **A workout's day is corrected where it is read, not where it was started** (N266, B337). A session's start is
  stamped when the app is opened, so a workout done without the phone lands on the day it was written down —
  and that day is what the month grid, the week in review and the adherence record read. The correction is the
  one ⋮ on the past workout, behind a calendar bounded at today, and **both instants move by the same offset**,
  so the session keeps its hour of day and the length it had. **The correction is said** (N267): the snackbar names
  the day it moved to, because the write's whole effect is that one header line and a line that changes quietly is
  not announced — it is taken once read, the shape N136's weigh-in line follows. **Each refusal says which one it
  is** (B337): a
  session still running has no finish to keep — unreachable today, because the screen only opens finished
  sessions — and a day whose session would end in the future has not happened, the rule a measurement already
  holds (B212); that second one *is* reachable through the calendar's own bound, since today can be picked at
  09:00 for a session whose hour is 18:00. One null could not tell them apart, and the sentence a lifter reads has
  to be true. The zone is the session's own where it recorded one, because that is the frame its day is read in
  everywhere else. Rejected: choosing a date when a workout **starts**, which cannot help the workout already
  logged — the case the row exists for — and would leave a live session whose elapsed clock, rest timer and
  adherence day disagree; and correcting the clock time itself, which changes the session's duration and is a
  second question (a workout started forty minutes late is short, not on the wrong day), so the day is corrected
  and the length kept.

- **A query searches what a row says, not what is behind it** (N146). The history list is a SQL projection of
  totals and a template name, chosen so a year of training costs one query; reaching an exercise name would mean
  loading every set of every session, which is the cost the projection exists to avoid. So a query matches the
  month a row is grouped under, the plan it was started from, the activity it was, and a workout's set count —
  an activity's row prints none (B167), so the query does not reach one either — and the field's own hint names
  those four, because a search that silently cannot do what its placeholder suggests is
  worse than a shorter list of things it can. Both the query and the row are compared with the whitespace and
  underscores removed: `ROCK_CLIMBING` is what a lifter calls *rock climbing*, and the row's label is a string
  resource the ViewModel may not read.
- **An empty result is not an empty log** (N146, N143's lesson in a different place). A filter that shows "you
  have not trained yet" while a query is hiding rows is a lie about the lifter's own data, so the two states are
  separate values (`isEmpty` and `isFilteredEmpty`), and the filtered one carries the control that undoes it.
  The same rule decides the branch order in the screen: the *filtered* case is tested before the empty one, or
  the general condition swallows the specific.
- **A transfer runs where a rotation cannot cancel it** (B158, B159). The Storage Access Framework has already
  created the document by the time the picker's result arrives, so a coroutine that dies with the composition
  leaves a 0-byte file behind and reports nothing — the lifter finds out when a later import calls it unreadable.
  The work and its report therefore live in the ViewModel, and the file IO is a **`DocumentIo` seam** that takes
  the caller's `Context`: a ViewModel may not hold one, and the dispatcher switch belongs in one place so neither
  caller can forget it. **The seam is an interface** (N273), so the ViewModel's orchestration — not just the two
  collaborators — is tested on the JVM with fake ports. The exception that keeps this honest is *any* work whose
  failure has no user to tell.
- **An import may only un-hide what a delete hid** (B149). A soft-hidden child row has two causes the ids cannot
  tell apart — the parent was deleted, or its list was replaced by a save — and correlating the timestamp the
  undo uses is not available to an import, which acts on a file written before either write. So the question
  asked is the one a delete and a replacement answer differently: is the parent coming back too. A restored
  session is the same shape at the top: it comes back **closed at its own start** (B150), because
  `finishedAt IS NULL` is the app's whole definition of the workout in progress and a file may not decide what
  this device is doing.
- **The restore question and its summary count one set of rows: those that become live and can be drawn**
  (B330, N261). A row the file records as deleted is carried across hidden and is neither *new* nor *back*; a
  live row under a parent that stays hidden — a set whose session exercise or session the file keeps deleted —
  is written and drawn nowhere, so it is not promised either. The preview and the post-write summary share the
  rule, because a question that promised a different set from the one the merge writes would be worse than no
  question. **B348 makes the rule parent-aware for every child** — a session exercise needs its session, a joint
  its exercise, a soreness row its session, a planned exercise its template and a planned set both — and models
  the import's insert-first order in the preview. A row this device already holds hidden is restored, not
  inserted, so it no longer reserves its day before the restore step and blocks a second live row that the
  question would otherwise promise. Rejected: counting every row the write touches, since a row written hidden
  is fidelity for a later restore rather than something the lifter can find.

- **One program-edit core is compiled into both hosts, and neither calls the other** (N170). The
  document's model, codec, version gate, validation and edit planner live in a Kotlin Multiplatform
  `:shared` module: its `jvm` target is what `:app` links against, and its `js` target is what the
  import helper loads as five plain scripts. The page calls `planJson` and `validateJson`; the app
  calls `plan` and `validate` directly. There is **no localhost service**: a socket needs `INTERNET`
  — loopback included — and a foreground service to stay alive, and the page runs on another
  machine, so the two hosts exchange the document file and nothing else. The shared model carries a
  `Weekday` enum and string taxonomy, because `java.time` and the domain enums cannot compile to JS;
  the JSON keeps the names it always had, and the app maps at its transfer edge. The bridge is
  mechanical and total: every field travels both ways, including the ones the page does not edit.
  Rejected: a WebView hosting the page inside the app (a bridge, a second UI model and a screen
  Compose cannot test), and two implementations of the rules pinned only by fixtures — the drift
  B178 and B180 already arrived by. ([evidence](DECISIONS-EVIDENCE.md#n170))
- **An edit names the export it was made from, and the app writes only the planner's changes** (N171).
  A document with an `edit` marker is a proposal to change the program it names: the app reads the
  program as it stands, asks the shared planner what the edit would do, and states that diff before
  anything is written. **The base is the export's `exportedAt`**, compared with the newest `updatedAt`
  among the program's own rows **soft-deleted ones included**: a deletion is a change like any other, and
  it is the one change a document cannot carry, because deleting is what takes the row out of it (B183).
  A program that moved after the export is refused, not merged — a merge
  would have to guess which change wins, and there is no clock that makes guessing safe. **The write is
  program-scoped and exact**: slots are the edit's set (an absent one is soft-deleted), templates are
  upserted but never removed from the library (the app's own removal rule), and the planned exercises
  and sets of a template the edit carries are upserted or soft-deleted by id. `isActive` and `position`
  stay the device's, as B177 decided for a restore; the library's existing rows are never rewritten
  (an edit may create a movement, never rename one); sessions, skips, deload weeks and substitutions
  are untouched. The marker is an optional field at **format 4**, so an older build ignores it and
  no-ops as it already does, and no schema changes: staleness is answered from timestamps already on
  the rows. ([evidence](DECISIONS-EVIDENCE.md#n171))
- **The page edits the document, and its preview is the app's plan** (N172). A program the app exported,
  a program taken from a backup, or a draft opens as a document, and every part of it — the name, the
  days and weekdays, each workout's exercises with rest, RPE, superset and cue, and each planned set's
  role, range, current rung, load or assistance, drop value and note — is editable. **The model is the
  document**, so a field the UI does not know is still carried, and new rows mint their own ids and
  timestamps while existing rows keep theirs (which is what the app's staleness check reads). *Preview
  changes* runs the shared core's `plan`, not a paragraph written beside it, so the page cannot promise
  a change the app would refuse; the download plans the document again, so what ships is what the form
  holds, and the app plans again inside its transaction (N171). **A draft is a file**: the snapshot, the
  working copy and, when there is one, the source document are downloaded together and opened again,
  because the page stores nothing. **The library is read-only here** — a name resolves against the
  document, the loaded library and the seeds before it becomes a movement, and an existing row is
  never renamed or retyped — and **history is not the page's**: sessions, skips, deloads and
  substitutions are not in a program document. The table path still creates; changing a program is this
  panel's or the app's job. **Start a new program** makes a blank document: there is no base to plan
  against, so *Check* runs the shared `validate` and the download carries no `edit` marker — the app's
  insert-only merge adds it, exactly as the sheet's document is added. The page mints the id, so a
  re-import of the same file is a no-op rather than a twin. **An opened program can also leave as an
  add** — the same document with no `edit` marker, as `program-add.json`, its ids unchanged — because
  an edit cannot reach a program the receiving device does not hold: the app looks the program up
  before it plans, and answers "not on this device" to a document that would otherwise be perfect.
  The alternative routes are worse than a second button: starting over cannot carry what the editor
  holds, and a table would lose it. It is **validated, not planned** (an add has no base to plan
  against), and it is not armed by a Preview like *Download edit* — there is no diff to promise, so
  the click checks and writes nothing when the app would refuse, stating why.
- **A run of identical sets is one line with a count, and the count is a view.** A plan stores one row
  per set and the app reads one row per set — two sets can differ by role, load, reps, drop value or
  note — so the page draws only **neighbouring** sets that agree on all of those as one line, and its
  *Sets* number grows or trims that line rather than being written anywhere. Growing inserts copies
  **inside** the line and shifts the sets after it, because the plan's order is the index and appending
  them at the end would put a middle line's sets after a later one; trimming takes the same rows off the
  back, at most twenty to a line so a slipped keystroke cannot mint a hundred. **A trim renumbers nothing**,
  because a gap is how a plan says a set was deleted on the phone (B157), and a **rung is never a member
  of a run**, because its place in the ladder is its own row (N79). A count that is blank, a fraction or
  zero leaves the line alone: clamping zero to the floor would delete the sets on the way past. A line can
  be **split** into one row per set so that one of them is written differently — the split is a
  non-enumerable mark on the form, never in the file — and *Merge* reunites a set with the neighbours that
  still agree, because a misclick must not cost the line. Rejected: a `count` field in the document, which
  would move the format version and make every reader expand it, for a compression the page can do on the
  way out.
- **A measurement's day is corrected from the edit form, and a move onto an occupied day is refused.** The
  day a record belongs to was fixed when it was saved, so a morning typed onto the wrong date had no way
  back; the field now sits above the numbers, **only in the form that corrects a record** — a new entry is
  today's, and a day is a fact about the record rather than one of its readings. The move keeps the entry's
  **id and hour**: it is the same reading on another day, not a second one beside it. A day holds one record
  of each kind (N32, N113), so a move onto a day that already has one is refused in the repository rather
  than left to the form, the way the restore path already refuses the same collision (N133) — the row keeps
  its id, so `find` cannot see the day it is moving onto, and this is the one write that could put two live
  entries on a day. **A day after today is refused** (B212): a record is of the past, so the calendar offers
  nothing later than today and the repository refuses a future day at the save boundary — a reading that has not
  happened would be plotted by the charts and read as the newest one by the rate verdict. The calendar is the
  same `DatePrompt` the statistics range asks for (B217), which is how the UTC-midnight reading of a picker's
  millis has one statement instead of two.

- **A day starts folded, and the fold is the form's memory.** A program of fifteen days is a lot of
  scrolling, so a day's head — its title, what it holds, and its weekday — reads as one line and the
  body waits behind a disclosure that is never written to the document, so a re-render keeps it and the
  app receives nothing. The actions that act on the day itself (move, remove) wait with the body, while
  the weekday stays visible, because setting a week up is worth doing without opening every day. A day
  just added opens, because it is the one about to be filled in.
- **A document's format version moves when its meaning does, and the floor does not** (N185). The
  backup's `schemaVersion` moves for a program kind because an older build reading a sequence as a
  weekly program would repeat it forever — a wrong meaning, not a dropped extra — and the **program
  document** is the same argument made stronger, because a document is the path a block actually
  arrives by. So the document's `formatVersion` moves with the field (it was **5** when this landed and is **8**
  now), while `MINIMUM_FORMAT_VERSION` stays **4**, and the backup splits the same way: `CURRENT` 7 at the time
  (**10** now), `MINIMUM` 5.
  The **ceiling** is what stops an older build reading a sequence; the **floor** only asks whether an
  old document still means what it says, and a v4 document is a weekly program — nothing in it became
  wrong. Moving the floor with the ceiling would refuse every saved export and the three bundled
  starter programs for no safety at all. Rejected: a per-document version that stamps 5 only for a
  sequence, because a format with two current versions is the drift N183 names.

## Automatic backup and bodyweight loading

- **A backup folder is a grant with a lifecycle, and a success is a restorable file** (B362). The folder is
  the user's, so changing it releases the previous persisted grant once the new one is taken — an app that
  kept every tree it was ever pointed at would hold access nobody can see. A different folder also clears the
  last-success/last-attempt/failure record, because the old folder's copy says nothing about the new one and
  keeping the date would delay the first copy by a period. "Back up now" is the same writer, lock and order as
  the due run, not a second path. **The file is read back and decoded before success is recorded**: a provider
  accepting a stream is not proof it committed a restorable copy, and the date exists to mean one. A failed
  read-back deletes the bad file and records a failure. **A manual copy is still a copy the switch authorised**
  (B380): `runNow` refuses a disabled backup, and the button is single-flight so repeated taps cannot queue
  several exports. **The verification runs off the caller's thread**
  (B375): the decode is the whole database, and both callers start on Main. The read, decode and validator run
  on IO, so a due backup does not jank or ANR the screen that triggered it.
- **A clear turns the automatic backup off before it deletes** (B343). The schedule lived in preferences, so
  emptying the database left it enabled: the next due run wrote an almost-empty copy, the prune kept the newest
  five, and the copies taken before the clear were gone within five periods — while the confirmation said an
  export was the only thing that could survive. The switch is now written off **before** the rows, and a failed
  switch fails the clear instead of deleting data that a scheduled write could then overwrite. If the clear
  itself fails, the previous switch is restored (B378), so a half-finished action does not leave a backup
  silently off. Files already in the folder are the lifter's and are left there; the dialog says so. Rejected: deleting the app-named files on
  clear, because the folder may be shared and a copy the lifter made deliberately is not the app's to remove.
- **A backup pays its window at the next launch** (N218). The period is the setting; the moment is the next
  time the app comes to the front, because a real background job needs WorkManager or an exact alarm plus a
  battery exemption — the P4.7 non-goal, and the end of a manifest that declares no permissions. The
  consequence is stated rather than hidden: someone who never opens the app is never backed up, and the
  settings row's date is how they find that out. The order of the run is the safety argument — export, write,
  prune, record — so a crash anywhere leaves the previous copies intact and the period still due. Pruning
  touches only files this app named and keeps five, because the folder is the user's.

- **A hold is a set with no reps** (N220). A timed movement's set records seconds and writes `reps = 0`: the
  two are one shape, and the write boundary refuses a row that states both. Volume and records need no new
  rule, because both are built on reps — a hold contributes to neither, which is the same answer N15 gave
  bodyweight and assistance before N219 revisited them. **Plans still prescribe reps**: a timed movement in a
  plan ignores its rep target, and that boundary is written down rather than left to be discovered, because the
  alternative — a template target that carries a duration — is a plan-editor change rather than a set one.
  **The review and the next-step question honour that boundary** (B243): a hold reads as `3×0:45` and the
  plan's rep target is not stated for it, a session of holds is counted in holds rather than "0 reps", and
  progression answers a hold with "a hold is not measured in reps" instead of calling it N reps short. A hold
  session saved as a plan writes **no** rep target (B244), which is a shape a plan already allows.

- **A set's numbers have ceilings at the write boundary, not only in the editor** (B360). The field's parser
  bounded a typed load, but `logSet`/`updateSet` only clamped negatives to zero, so a repository caller or an
  import could store a load above `Weight.MAX_GRAMS` or a rep count no human performs — values the backup
  validator then refused. The boundary now refuses both, and a bodyweight above the same maximum; the maximum
  rep count is one constant shared with the validator. Rejected: clamping an oversized value, which would
  silently turn a typo into a different set.
- **A bodyweight set snapshots the lifter's weight** (N219). Taken once, when the set is logged, and stored
  on the set: a later measurement corrects the body, not what was lifted, and resolving it at read time would
  let every trend rewrite itself when the scale moved. The load is `bodyweight + added − assistance`, floored
  at zero, and it is **one function** because the history SQL, the detail screen and the trend point all have
  to agree about what "the load" is. Volume and the estimated 1RM read that load; **records do not** — N23's
  rule that a bodyweight set has no weight to compare was written before this and was not reopened — the
  record check and the history it reads both skip such a set (B246). With no weight on record the set is held
  and the answer is written as the day's **weight** (one statement, so the day's body fat and soreness
  survive); dismissal logs nothing rather than a set of zero, which would put a figure in every total that
  never happened. **A weigh-in more than a month old is a question rather than an answer** (B251): the newest
  weight on record is used only while it is current, because the body moves and a number from last season
  written into today's sets puts a figure in every total that was never measured. A failed read is the third
  answer — said, and nothing written — never "nobody has weighed in".

## Rules that apply to every change

- **A range is a window in the current zone; a session's date is where it happened**
  (B45). A window is one interval and has to be measured somewhere, so the current zone is
  the only answer that makes "today" mean today; a session's date is a fact about the past,
  shown in the zone it was performed in. The accepted consequence is that a workout near
  midnight after a long flight can be listed under one date and fall outside a window that
  appears to include it — a window per session is not a window. It is recorded rather than
  patched so the next person finds a decision, not a bug report.
  ([evidence](DECISIONS-EVIDENCE.md#b45))
- **The current zone is read when it is needed, never captured** (B45). A `val` in a
  companion object freezes the zone at class load, so a process outliving a timezone change
  keeps computing "today" in a zone the device no longer has.
- **The workspace env script never overrides a caller's Gradle cache** (N268). `GRADLE_USER_HOME` is the one
  variable whose override is expensive: CI restores a cache into it, and pointing it at the checkout turns every
  build cold. The script sets the workspace home only when `.toolchain/` exists **and** the caller has not
  already chosen one; that keeps the no-op claim true on a runner with no toolchain and keeps a local shell
  self-contained.
- **Accessibility accompanies each screen**; it is not a later phase. Name what a control
  does (`onClickLabel`), *announce* state changes rather than only drawing them, and tag
  things so tests do not assert on English literals. **A control whose label is a sibling is unnamed** (B353):
  a switch carries its label as a content description, and a section or a title drawn through `TopBarTitle`
  calls `heading()` so a reader can move between groups rather than through one flat focus list. Every top-bar
  title now goes through that component; the workout-detail title keeps its date subtitle with the same clamp
  and heading semantics (B369).
- **One mechanism makes room for the keyboard, and it is the app's** (B119, B122, B127).
  The activity's window is pinned to `android:windowSoftInputMode="adjustResize"` — which
  `enableEdgeToEdge()` does not set, and which the platform otherwise resolves to `adjustPan` —
  so the system never pans a window the inset has already padded, and each screen's scrolling
  body applies `imePadding()` once. Two mechanisms leaving space for one keyboard is not a
  layout that looks slightly wrong: it is a black band whose size changes with the focused
  field, because a pan is measured from that field.
- **The app is dark, and its colours are its own.** One fixed scheme — the palette in
  [`Color.kt`](app/src/main/java/com/example/androidapp/ui/theme/Color.kt) reached through the
  roles in [`Theme.kt`](app/src/main/java/com/example/androidapp/ui/theme/Theme.kt) — and not
  `isSystemInDarkTheme`, not `dynamicColor`. Separation is by **tone**, never by elevation, and
  accents (`TileAccent`) are named by colour and handed out per row, never bound to a meaning.
  Rejected: Material You, because a palette derived from the launcher's wallpaper cannot be *this*
  app's palette, and following the system, which would mean maintaining two schemes to say one thing.
  ([evidence](DECISIONS-EVIDENCE.md#b55))
- **The app's colour fills; a link has a role of its own** (N49, extended by N83). `primary` is the app's
  own colour and it *fills* — the selected tab, a chip that is on, and home's *Resume* — and as a label it is
  Indigo at 4.07:1 on the page and 3.77:1 on a raised card, under the 4.5:1 body-size text needs. So a text
  action draws `IndigoLink` through `AppTextButton` rather than inheriting the component's default, and
  the one surface whose links are drawn *on* a filled container — the rest bar — uses that container's
  own content colour instead. The filled tonal role moved for the same reason: `secondaryContainer` was
  the category Teal, which cannot carry a white label at all (2.9:1), and is now the same hue taken
  down to a surface (`TealDeep`, 5.94:1). What holds this is a source scan, not a ratio: a contrast
  assertion on a constant no control reads is how the first attempt shipped the role while every label
  went on drawing the fill colour.
  **A planned workout's start fills that tonal container too** (N83, narrowed by N125). Starting a plan and
  logging its next set are one move — the plan stated, and then committed — so a planned-workout start wears
  *Log set*'s colour, and `primary` no longer fills it. **One control now, not two**: the next-up pill that
  shared the rule went with its row, and the palette scan holds the pair on the card's start alone. N61's
  ladder on home's start bar survives as a difference of hue rather than of emphasis: the empty
  start keeps the deep indigo container it was given, the planned pill is the teal container, and
  *Resume* is the only one left carrying the accent.
- **Privacy: local-only.** No `INTERNET` permission, no ads, no analytics. Crash logs stay
  in app-private storage and leave only in an export the user chose to make.
- **No Google Play services at runtime.** Firebase, `play-services-*`, Play Billing and
  Play Integrity are out by default; a future integration has to argue past this line.
- **Errors are values.** Reads and writes return `DataResult`, and `dataResultOf` rethrows
  `CancellationException` rather than swallowing it — `runCatching` catches `Throwable`, so
  a `suspend` function does not use it. The last two hold-outs, `ExerciseRepository`'s two
  reads, were closed by B4.
- **Measure before optimizing.** The one known hot spot was found by reading the code, and
  any further performance claim comes with a measurement.
- **Testing:** pure logic gets JVM tests, persistence gets DAO and migration tests,
  composables get Robolectric tests with no device; there is no coverage target, and the
  active-workout Compose gap closed with N7.
- **New and touched tests assert with Truth, and Flow sequences with Turbine.** JUnit's
  `assertEquals(expected, actual)` puts two bare values side by side and is easy to write
  the wrong way round; both libraries are JVM-only and the core Truth artifact, not
  `truth-android`. Most files still use JUnit and migrate **as they are touched**, never in
  a sweep and never left half-converted — a preference about failure messages, not a
  correctness gate. ([evidence](DECISIONS-EVIDENCE.md#truth-turbine))
- **No dead weight** (B53, B54). Extract a shared component at its second caller, not its first;
  delete an API the moment nothing calls it — a component's parameter nothing passes included,
  which is how `SectionHeader`'s trailing slot and `IconTile`'s content description survived the
  restyle that created them.
- **A callback a screen cannot work without has no default** (B49, B52). A default empty lambda turns a
  forgotten wire-up into a silent no-op instead of a compile error, which is how "Add warm-ups"
  shipped dead while its ViewModel method passed every test; optional callbacks may default,
  required ones may not. The program document's export and load are the second telling — both were
  `(() -> Unit)? = null`, so the same omission would have hidden a control rather than failed the
  build, and only the screens' own tests, which pass the callback in, could have caught it.
  ([evidence](DECISIONS-EVIDENCE.md#b49))
- **Schema changes are migration-numbered as they ship.** Do not add columns or tables
  ahead of the code that reads them; copy the SQL from Room's generated `createSql`,
  register the migration in `ALL_MIGRATIONS`, and never edit one that has shipped. Every
  migration gets an exported schema under [app/schemas](app/schemas) and a test that upgrades a store
  built from the **previous** version's exported JSON with real rows — `MigrationSchemaTest` does the
  chain that way, because `room-testing`'s `MigrationTestHelper` is a dependency this repository does
  not carry.

## Process

- **The lint baseline is unwired on purpose.** Accepting a warning is a two-step, reviewed
  act, not a side effect of running the build.
- **Formatting is checked on the lines a change touched, not on the tree** (B123, answered by N129).
  The ruleset reports **73 findings across 58 files** on today's code — 50 of them `ImportOrdering`
  alone, measured with
  `./gradlew :app:detektFormattingCheck --no-configuration-cache --rerun-tasks` (642 across 155 when N129
  took it; the fall is drift, not a different ruleset, and the ratio is what the rule rests on) — so
  putting it in the gate means either the repository-wide reformat B123
  rejected or a set of `active: false` entries, which is the silent gate
  [detekt.yml](config/detekt/detekt.yml) refuses by its own contract. B123 named its own revisit
  trigger: a layout defect that ships because a review missed it. **`tools/format-changed.py` answers
  that trigger without either rejected alternative.** The rules load from a second config file
  ([detekt-formatting.yml](config/detekt/detekt-formatting.yml)) over the files the diff names, and a
  finding is reported only when it lands on a line the change **added or rewrote** — because a
  whole-file check is decided by the file's own history rather than by the change, and a gate that
  fails an edit which never went near an import is a gate nobody runs twice. Nothing is reformatted
  and no rule is switched off: `detekt.yml` keeps every rule and excludes this ruleset **explicitly**
  (`formatting: active: false`), because loading the plugin registers its rules as defaults for every
  detekt task and the exclusion is what makes the gate's own run unchanged.
  ([evidence](DECISIONS-EVIDENCE.md#b123))
- **The shared core is held to the same static analysis as the app, and the harness knows where its
  code lives** (N179). detekt is applied to `:shared` with the app's config through a four-line overlay
  ([detekt-shared.yml](config/detekt/detekt-shared.yml)) that only tolerates the two rulesets the app
  carries and the core does not; the file is still validated by `:app:detekt`, so a misspelled rule is
  still caught, by the module that can. The plugin's default source is `src/main/java`, which a
  multiplatform module does not have, and the first run was **NO-SOURCE**: a gate that passes by finding
  nothing is the failure this row existed for, so the source set is named explicitly. Not the Compose
  ruleset: there is no Compose there, and a dependency that finds nothing is one more to keep current.
- **The edit path is tested where the gate runs, and the shared fixture is exact** (N180, N181). What a
  picked document means — an add goes through, an edit stops at a question, the answer decides what is
  written — is a JVM test over a hand-written fake, because the instrumented suite is not the default
  gate and a break in the confirmation stayed green. The cross-host fixture asserts **exactly** the
  changes a plan names rather than that each expected kind appears: presence let a planner over-report an
  addition the write would skip, which is the shape B183 turned out to have, and its first exact run found
  a case called "remove the only day" that removed three. The node runner declares its case count and
  fails when it checks another number, the instrumented check's rule, so a renamed global cannot shrink
  the suite silently.
- **CI pins the Node it runs the shared tests on** (N182). The build job runs `:shared:jsNodeTest` and
  `:shared:syncSharedJs`, so Node is a toolchain of that job — and it was the one neither pinned nor
  declared. `actions/setup-node` takes the newest 22.x, so an image that moves its Node fails as a Node
  problem rather than as a Kotlin task that cannot say why. The docs job keeps the runner's own node on
  purpose: it proves the page needs no particular one.
- **Two copies of one number are the bug, not the bookkeeping** (N183, N184). The page declared the
  document's format version twice, so a format bump would have had the page stamping new programs at the
  old one with nothing catching it; it now calls the core's `programFormatVersion()`, and a page whose
  core did not load cannot write a document at all. The page had also grown four copies of the same
  blob-and-anchor download, so a fix to one was a fix to a quarter of it: they are one function with the
  file name as its argument.

- **A release's mechanical checks are one script, and its commit is named rather than swept** (N128, B128).
  Two of the release's four mechanical checks are about the APK an update is installed over, and one of
  those — the certificate — is the only defect here whose repair **deletes a user's history**, because
  platform backup is off. So the certificate is compared against the *keystore the build signs with*
  rather than against the previous release's APK: the two answer the same question, and the keystore is
  always on the machine. **Nothing in that path needs a token or the network**, so it runs on CI, on a
  release machine and from a checkout that has never seen a release; only the published-asset round trip
  is opt-in, and it is there because it catches a wrong file on the right release and a right file under
  the wrong name, neither of which any other check can see. **The release commit names its three files**
  and never `git add -A`: the 2.4 round put a scratch directory of HTTP dumps into a release commit and
  only `--stat` caught it. ([evidence](DECISIONS-EVIDENCE.md#n128))
- **Releases are manual**, and the tag must point at the commit that built the APK. The
  procedure is in [RELEASING.md](RELEASING.md); why it stays manual is in
  [DECISIONS-EVIDENCE.md](DECISIONS-EVIDENCE.md#releases).

- **The helper's generated core and fixtures are committed and checked** (N170, N173).
  `:shared:syncSharedJs` writes `docs/shared` from the Kotlin source, and `docs/fixtures/generate.js`
  writes the program fixtures; CI regenerates both and fails on a diff, runs the editor's cases under
  node against the committed build, and builds the portable single file. A page whose core had drifted
  from the app is caught before a browser sees it, and the page's tests are not a browser-only ritual.

## Verified on device

Not rules — facts checked on hardware, recorded because they are the kind that quietly
stop being true:

- Process death mid-workout resumes the session with its set and rest intact.
- The library renders on the very first read after `pm clear`.
- The three-way muscle split reaches a fresh install's pickers (N75): the readiness note offers
  *Adductors* and has no *Back*, and the library reads *Lats* for a pull-up and *Upper back* for
  a row. The seed is what classifies a fresh store (N105); there is no migration, because 2.0 does
  not read the library a 1.x row came from.
- An exercise's own weight step reaches a live workout (N77): with a 5 kg step on the Assisted
  Pull-Up, the weight field's **+** took it from 20 to 25 — the 2.5 kg the unit alone would have
  given was not used. The detail screen showed *Unit default (2.5 kg)* before the edit and
  *5 kg (this exercise)* after, which is the read-back that proves the column was written.
- The plans are reachable mid-workout (N78, narrowed by N87): the workout's ⋮ holds only *Discard* and is
  not drawn from an **empty** session at all, while Home still shows *Templates* and *Programs* above
  *Resume workout* with a live session — so the look is one step back rather than a menu inside the
  session. The templates list's *Start* was disabled with "Finish the workout you are in to start this
  one." under the row.
- The *Done* action sits at the rating row's height once a set is logged (N76).
- N87–N94 were checked together on a Pixel 6 / API 36 (density 420, so 2.625 px per dp). Statistics led the
  tab bar with Workouts third while the app opened on Workouts; a planned exercise's block drew its row
  alone until the name was tapped, then the plan note, the rest/RPE/cue fields and *Add set*; deleting a
  planned set offered *Set deleted* / *Undo* in a box clear of *Add set*, and Undo brought the **same set id**
  back; the active program sat in the programs screen's foot bar with *New program* floating above it; and
  Programs' and Templates' bars each carried the entry to the other. The next-up row's four lines ended 21 px
  above its start pill — **exactly the 8 dp N86 asked for** after N88 gave the row a fourth line, which is
  the re-measure that entry required.
- A live workout's role picker offers **Cluster** beside **Drop** (N79), which is the fact that stops
  being true if the enum and the pickers drift. The derived ladder, the one-rating rule and the pairing
  are covered by the JVM and instrumented suites — the arithmetic is a pure function, so tapping it
  would prove less than the tests do.
- **A running workout's body takes the keyboard's height** (B119). On pixel6_api36 with a set's weight field
  focused, the body's `exercise_list` viewport measured **1859 px** with the IME hidden and **958 px** with it
  up — the 901 px the keyboard occupies — so a field behind the keyboard can be scrolled clear of it rather
  than staying under it. Measured rather than eyeballed because the inset is the kind of layout that quietly
  stops applying: `enableEdgeToEdge` and a target SDK are what removed it in the first place.
- **The same reading, corrected** (B127). That measurement was taken while the window was also free to pan for
  the keyboard, and a viewport measurement cannot see a *window* translation: the same `pixel6_api36` window
  reported `sim={adjust=pan}`, and the pan it applied depends on which field has focus — which is a black band
  between the content and the keyboard whose size changes between attempts. Pinning the window to
  `adjustResize` leaves the inset as the only mechanism; re-measured after it, the viewport is still 958 px
  with the keyboard up and 1859 px with it down, and the window reports `sim={adjust=resize}`. The lesson is
  kept because it is the trap: **a viewport measurement proves the inset landed, not that nothing else moved
  the window**.
