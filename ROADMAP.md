# Workout — Roadmap

> **What is planned, not what happened.** *Next* is the ordered batch while one is open — N405 and N406 are the
> current batch, making the auto-progression note's *Edit* land on the set it moved and giving a planned set a
> visible edit door — *Parked* is decided against until a named trigger fires, and the non-goals are lines this
> app does not cross.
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

## Next — The note's edit lands on the set it moved

Two changes, asked for from a session: the auto-progression note's *Edit plan* lands on the template and the
prescribed rep range cannot be changed there. The batch leaves this file when it ships.

- **N405 — The auto note's Edit opens the set the batch moved.** The note reads back one row per prescribed
  set — *Set 2 · 82.5 kg* — and its *Edit* carries only the plan entry (N396), so the editor scrolls to the
  exercise, folds its block open and stops. The prescribed range is one level further down: a block's rows
  open `TemplateSetEditor`, which is where *Reps from* and *Reps to* live, and nothing on the row says the
  row is the door. So the screen the note sends a lifter to is the one screen that looks read-only, and the
  range is reported as uneditable. **Fix**: the note carries the **plan set id** of the first set it moved
  (`AutoProgressionSet.setId`, filled from the prompt's planned set in `autoSets`), and the hand-off passes
  it through `AutoEditTarget` and the `TemplateEditor` route to the editor, which opens that set's dialog
  once on entry — the applied-once pattern `OpenFocusedBlock` already uses for the block, and after it, so
  the block stands open behind the dialog. **A rung is never the target**: a drop, cluster or partial rung
  is derived from its anchor and never reports `Moved`, so the set opened always has a range of its own.
  A note with no moved set keeps today's block landing — and a stall-only note has no *Edit* at all (N392).
  **Tests**: the ViewModel's target carries the moved set, and none for a block-only hand-off; the editor
  opens that set's dialog on entry with the range fields present; it opens **once**, so a rotation or a
  recomposition does not reopen it; a rung is never the id handed over. **Rejected**: opening the workout's
  own *Plan* sheet, which is read-only by N402 and would answer the note with the one screen that cannot
  change the number; sending to the program editor (`planEditorRouteFor`), which is the deload and replace
  hand-off rather than the plan the batch wrote; deep-linking by the note's `number`, which is the *Done*
  question's row rather than the plan row's id and shifts when a set above it is added or removed; and
  making the *current target* an editable field, which would put a second rep number on every planned set
  where the plan stores one range and derives the target from it (N74) — the range is the authored fact,
  and the note names it as such.

- **N406 — A planned set says it can be edited.** `PlanSetRow` is a bare `clickable` whose only visible
  affordance is the delete bin, and its tap carries no `onClickLabel` — so a sighted lifter sees the bin and
  nothing else, and a screen reader announces the row as text with a delete action. N112's rule is that a
  control is named by what it does, and the one door into the editor is not named at all. **Fix**: a trailing
  edit control before the delete — a pencil with a test tag and a content description naming the set (*Edit
  set 2*, or the role where the row has no number, the wording the delete already uses, N112) — and the
  row's own `clickable` gains the matching `onClickLabel`, so the tap is named as well as the button. Both
  doors open the same `TemplateSetEditor`: one editor, two signs for it. **Tests**: the control exists on
  every row and opens the dialog; its label names the set, and a warm-up's names the role; the range fields
  are reachable from it, and the delete still names its own row. **Rejected**: a hint line above the rows,
  which is chrome on every plan screen saying once what a control says where it matters; an inline editor in
  the row, which would turn one plan into a form per set and scatter the write boundary the dialog holds;
  and a long press for edit, which N117 already spends on a head's facts, is invisible, and has no control
  to announce.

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
