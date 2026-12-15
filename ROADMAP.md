# Workout — Roadmap

> **What is planned, not what happened.** *Next* is the ordered batch while one is open — N409 is the current
> batch, letting the plan's set dialog edit the rep count the next session prescribes — *Parked* is decided
> against until a named trigger fires, and the non-goals are lines this app does not cross.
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

## Next — The plan's rep target is the lifter's to edit

One change, reported after auto progression: the note's *Edit* opens the plan's set dialog, and the prescribed
rep count for the next session cannot be changed there — the dialog edits the range's two ends, and the target
inside them is the app's alone. The batch leaves this file when it ships.

- **N409 — The planned-set dialog edits the rep target, not only the range.** Auto progression moves
  `targetRepsCurrent` — where in the range the climb stands, which is the number the next session's fields open
  on (`targetRepsCurrent ?: min ?: max`, N74) — and nothing else could: the set dialog showed *Reps from* and
  *Reps to* only, and its save passed the stored target through clamped to the range, so a lifter who wanted
  the next session at another count had to move the range instead, which also moves the floor a load step
  restarts on and the ceiling the rep step stops at. **Fix**: the dialog gains a **Reps target** field (N111's
  stepper shape) that edits the target itself — shown where the set states reps, prefilled with the number the
  next session will use, blank for *not stated* (the range's floor), refused outside the range rather than
  silently clamped, and therefore present on the dialog the auto note's *Edit* opens (N405). The plan's own
  row still states the range; the session's plan sheet already states the effective target (N402). **Tests**:
  the field shows the climb rather than the floor; editing it is what the save carries; a target outside the
  range is refused; a set that states no reps has no field; the ± pair moves it. **Rejected**: making the
  range's ends the target (the reported workaround: moving *Reps to* moves the ceiling too, and the floor a
  load step restarts on with it); writing the target from the auto note itself (the plan editor is the one
  editor, N396's rule); and clamping an out-of-range target on save, which would tell a lifter they set a
  number the plan does not hold.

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
