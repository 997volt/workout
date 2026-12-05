# Workout — Roadmap

> **What is planned, not what happened.** *Next* is the ordered batch while one is open — N395–N396 are the
> current one, the auto-progression note's read-back and its edit entry — *Parked* is decided against until a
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

## Next — The auto-progression note, read back and editable

Two changes to the note a program's auto progression leaves in the exercise after *Done*. They are ordered so
the read-back lands first — the edit entry is worth little if the note only states half the batch — and each
leaves this file when it ships.

- **N395 — The auto-progression note states every set, not only the ones it moved.** The note lists the steps
  that landed, and a *Done* that wrote nothing shows one sentence, so a three-set plan reads as "something
  moved" or "nothing moved" and the sets that stayed put have no line. The Done question already knows every
  set's verdict — a rep step below the ceiling, a load step at it, a measured miss — but the auto path keeps
  only `chooseEveryOffer`'s picks and throws the prompt away. **Fix**: carry the frozen `PendingProgression`
  into the note and draw one row per **prescribed working set**, in the plan's order: a moved set keeps its
  before → after line; a set the rule left alone says *no change* and, where the rule measured one, the same
  reason the Done question gives (the shared-reason rule N226 still collapses one reason every set shares
  into a line above the rows); a set whose chosen step the batch did not reach after a write failed says
  *not written*, so a partial batch does not claim it was judged. Warm-ups stay out, a rung states its
  group's reason, and extra work the plan does not name gets no row because it is not a plan change. The
  lift's stall run stays the line above the sets (N392): a run is a fact about the lift across sessions, and
  a set that earned nothing states its own measured reason instead of repeating it as *stalled* on one row.
  **Tests**: the note over a three-set plan (moved, unchanged with a measured reason, topped out), a no-step
  *Done* whose rows carry their reasons and whose stall line still says *Stalled*, a partial batch (one
  landed, one not written), and the ViewModel moment carrying the prompt's rows on both the write and the
  stall-only paths. **Rejected**: a count ("2 of 3 sets moved") — the note exists to say what and how, and a
  count is the summary N373 already removed; reading the plan back after the write — the plan has moved, so
  the measured reason is gone and the rows could disagree with the offers the batch answered.

- **N396 — The note's Undo becomes Edit, and the undo machinery goes with it.** The only way to correct a
  step the app wrote is to take the whole batch back and retype the plan; the note offers *Undo*, a guard
  dialog, and a write log whose only reader is that undo, and the undo refuses once a later edit has moved
  the plan. **Fix**: the note's action is *Edit* where the batch wrote (a no-step note keeps *Dismiss* only,
  its plan actions being the finish's deload/replace): it consumes the note and opens the session's plan in
  the template editor, pushed so the workout stays behind and one back returns (N234's shape); the route
  gains an optional exercise id, and the editor opens the lift's block with the fold's own `open` (N228), so
  the note's lift is not a scroll away. The plan editor owns the targets and the write boundary. **The undo
  path and its log are deleted, not left with no caller**: `onUndoAutoStep`, the confirm and its
  tags/strings, `ProgressionRepository.undo`, the `progression_writes` table/entity/DAO reads and its
  `ProgressionSetWrite`/`applyProgression` transaction; auto progression writes through the same `updateSet`
  the manual path uses. A migration drops the table, and the backup's `progressionWrites` DTO/field and its
  validator go: the field was defaulted and unknown keys are ignored, so old files still read and the backup
  version does not move — the field's own comment already said it was optional. **Tests**: the note offers
  Edit and no Undo; Edit reports the plan hand-off with the template and the plan entry and dismisses the
  note; the route opens the editor with the lift expanded; auto progression writes no log row and the backup
  round trip still holds; the migration drops the table and a file carrying the old field imports.
  **Rejected**: keeping the log for a button that no longer exists — the app deletes an API the moment
  nothing calls it, and a table plus a backup field only an absent undo can read is dead weight; editing
  inline in the note — a second plan editor duplicating `TemplateSetDialog` and the write boundary; the
  program-editor hand-off — it opens the deload/replace decision, not a neutral target edit, and would need
  the program id for an act this note is not making.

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
