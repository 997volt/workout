# Workout — Roadmap

> **What is planned, not what happened.** *Next* is the ordered batch while one is open — N389–N393 are the
> current one, five changes asked for after using a running workout — *Parked* is decided against until a
> named trigger fires, and the non-goals are lines this app does not cross.
> Shipped work is [CHANGELOG.md](CHANGELOG.md), how a release is cut is [RELEASING.md](RELEASING.md), and the
> settled rules are [DECISIONS.md](DECISIONS.md) with their argument in
> [DECISIONS-EVIDENCE.md](DECISIONS-EVIDENCE.md).

A local-only training notebook: write a plan, log what you actually did against it, and let
the app show you the difference and what to do next.

Ids (`F#` foundations, `B#` defects, `N#` the next planned changes, `P#.#` the product
backlog, `R#.#` releases) are stable and go in commit messages. They were assigned when the
work was planned, so they do not always run in order — and an id this file does not list has
shipped, with its entry in [CHANGELOG.md](CHANGELOG.md) for the current line or
[CHANGELOG-1.x.md](CHANGELOG-1.x.md) for the 1.x releases.

## Next — the running workout's own feedback

Five changes asked for after using a running workout. They are ordered the way they touch the screen:
the auto-progression read-back, the exercise's small print, the finish, the stall mark that read-back
cannot yet carry, then the undo that can take a plan back too easily. Each row leaves this file when it
ships.

- **N389 — The auto-progression read-back belongs to its exercise.** A write to the third lift is drawn
  as a full-width `secondaryContainer` `Surface` at the top of the workout, above every exercise, so the
  note reads out of context and the top of the screen becomes a status area. **Fix**: draw the moment in
  the changed exercise's own section, with the label-and-content shape the rating row already uses
  (a `labelMedium` *Auto progression* over `bodyMedium` lines), and keep *Undo*/*Dismiss* on it. Carry
  the session exercise id on `AutoProgressionMoment` instead of matching `exerciseName`, so two rows for
  the same movement cannot claim each other's note. **Tests**: `AutoProgressionBannerTest` moves to the
  row, and `ActiveWorkoutScreenTest` pins that the note is inside the exercise the step moved and not
  above the list. Rejected: only restyling the top banner — the context defect is its position, not its
  colour.

- **N390 — The exercise's small print is readable mid-set.** The taxonomy subtitle (*"Quads · Barbell"*)
  and the sets-left notice (*"3 planned sets left"*) are `bodySmall`, the smallest text on the running
  screen, and they are exactly what a lifter glances at between sets. The technique cue and the rest
  prescription use the same size. **Fix**: raise those secondary lines under the exercise name to
  `bodyMedium`; the name stays `titleMedium` and the set lines stay `bodyLarge`. Wording and colour do
  not change. **Tests**: the existing `EXERCISE_PLAN_LEFT`/`EXERCISE_PLAN_DONE` assertions, plus a
  screen check at the largest font scale that the header and the notice still fit. Rejected: raising only
  the sets-left line, which leaves the line directly above it visibly smaller.

- **N391 — Finish asks once, with Save.** The workout comment is drawn by the shared prompt form of
  `NoteDialog`, which pairs *Save* with *Skip*. Both finish the workout; the only difference is whether
  the field was read, so the second button is one action offered twice. **Fix**: the workout comment
  shows **Save** alone. Saving an empty field finishes without a comment, and the dialog's existing
  dismiss (outside tap/back) keeps the old *Skip* meaning. The readiness edit keeps its *Cancel* — the
  flag is the prompt's, not the shared dialog's. **Tests**: `ActiveWorkoutScreenTest`'s finish/skip pair
  becomes save-with-text and save-empty; `WORKOUT_NOTE_SKIP` leaves `TestTags` with its test. Rejected:
  relabelling *Skip* to *Cancel*, which still presents two ways to finish one action.

- **N392 — The auto-progression note says where the lift is in a stall run.** The note only exists after
  a step was written, and a written step is progress, so the session that grows a stall run shows
  nothing; the finish's stall card says a run *reached* three, not that a lift is one or two sessions
  into one. **Fix**: expose the open run the existing `PrescriptionHistory.stall` walk computes, with
  three as the existing threshold, and put it on the exercise's read-back (N389) — including the
  exercise just Done, which the stored session read does not yet count. The row names the level
  (*Stall 1 of 3*, *2 of 3*, *Stalled*) and is drawn whether the Done wrote a step or nothing; a written
  step resets the run to zero because the rule already resets on any progress. A hand-added lift, or a
  session with no template, has no plan to stall and no mark. **Tests**: the run at 1, 2 and 3, its reset
  after progress, and the row after a Done that wrote nothing. Rejected: reading the mark only from the
  finish's stored stall notice — it arrives after the target was already written and lags the session
  that grew the run.

- **N393 — Undo asks before it rewrites the plan.** The auto-progression note offers *Undo* and *Dismiss*
  side by side as equal text buttons, and *Undo* immediately restores the targets of every set in the
  batch. There is no redo: the offer that wrote the step was answered and does not come back, so an
  accidental tap costs a manual plan edit. **Fix**: undo becomes a confirmed action. Tapping *Undo* opens
  a small confirmation naming the exercise and listing the batch it would restore, with *Keep changes*
  as the dismiss and *Undo these changes* as the confirm; only the confirm calls the repository, and
  cancelling leaves the button offered. *Dismiss* stays a one-tap, non-writing action. **Tests**: one tap
  on *Undo* writes nothing, cancelling writes nothing, the confirm still reverts the batch, and a
  cancelled attempt leaves the way back. Rejected: press-and-hold, which is invisible — nothing says a
  long press is needed — and awkward one-handed; rejected: moving *Undo* behind the overflow, which makes
  the way back hard to find when a write really was wrong. **Scope is this undo only**: a snackbar's set
  delete is transient and stays one tap; the guard is for an act with no redo, not for every undo.

## Parked — deliberately not planned

Each row is a product in its own right, contradicts "local-only", or both. Parking is a
decision, not a backlog, and every row names what would change it. Parked is **not** the same
as the non-goals below: these become possible again the moment their trigger fires, while a
non-goal is a line this app does not cross.

| # | Feature | Revisit only if |
| --- | --- | --- |
| P5.4 | Localization | A non-English user appears. |
| P1.11 | Onboarding: goal, experience level, weekly target | This stops being a single-user local tool with one obvious user. It personalises defaults, and there are no defaults to personalise. |
| P1.17 | Accessibility audit | The per-screen rule stops being enough — a real complaint on a device, or a screen that grew past ad-hoc tagging. The rule still applies to every change; only the sweep is parked. |
| P2.5 | Progress photos | A visual record is actually wanted, and an encrypted-storage design for it is acceptable. |
| P2.8 | Muscle-group balance warnings | Enough history exists for a rolling window to say something true rather than something plausible. |
| P2.6 | Plate calculator | Loading from a plan's target is frequent enough that the arithmetic gets in the way, and you would rather it were done for you. |
| — | **A *Removed* view of the exercise library** | The app gains a way to remove a movement. Nothing can remove one today — the library's soft delete has no caller — so only a restored file can hide a row, and a group of them would draw a list nobody on this device could have made. |
| — | **Play Store listing** | You want distribution beyond `adb install`. Self-install works today, and Play App Signing would change who holds the signing key. |
| — | **Encryption at rest / app lock** | You start carrying the phone somewhere you would not carry the data. |

## Explicit non-goals

Permanent, unlike *Parked*: no trigger brings one of these back.

- Nutrition / calorie tracking
- Social feeds, friends and shared routines (P3.7, P5.2)
- A web dashboard that **holds, syncs or accounts for** the training record — an account, a stored copy, a
  place your history lives. A computed view of a file you loaded and can close is not one (N159, N165).
- Live GPS route tracking
- Health Connect read/write (P4.1)
- A foreground service (P4.2)
- A home-screen widget (P4.3)
- Quick Settings / launcher shortcuts (P4.4)
- A Wear OS companion (P4.5)
- Bluetooth heart-rate straps (P4.6)
- WorkManager reminders (P4.7)
- Large-screen layouts (P4.8)
- Offline-first sync (P4.9)
- Monetization / Play Billing (P5.3)
- A module split into `:core:*` / `:feature:*` (F6)
- Product analytics (F11b)

## Keeping this true

Four rules, each answering drift this file has shown before.

1. **Nothing marked done lives here.** Shipped work goes to [CHANGELOG.md](CHANGELOG.md), and a
   finished row is deleted from this file.
2. **No hand-maintained facts.** No test counts, no dependency lists, no inventory of which
   files exist. Those are commands (`./gradlew …`) or links.
3. **Every parked row names its revisit trigger**, so parking reads as a decision rather than a
   forgotten item.
4. **Durable content lives in [DECISIONS.md](DECISIONS.md).** Settled decisions and the rules
   that apply to every change are a reference, not a queue, and the two age differently. A
   section here that accumulates rather than drains belongs there.

Everything that has **shipped** has its entry in [CHANGELOG.md](CHANGELOG.md). That is the whole of the
record: this file does not narrate it.
