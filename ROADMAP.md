# Workout — Roadmap

> **What is planned, not what happened.** *Next* is the ordered batch while one is open — B499 and N383–N388
> are the current one, found reviewing the unreleased N378–N381 work — *Parked* is decided against until a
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

## Next — the review's findings

One blocking defect and six cleanups, found reviewing the unreleased N378–N381 work. They are
ordered the way they are being fixed: the one that can blank a chart first, then the code defects,
then the words. Each row leaves this file when it ships.

- **B499 — The per-lift joint-pain series reads null.** The N381 rename moved
  `ExerciseTrendRowEntity.jointPain` to `jointPainRank` and the SQL kept `AS jointPain`. Room refuses a
  *missing* column only for a non-null field or a primary key, so a nullable one is bound as a literal
  `null`: `observeExerciseTrendRows` reports no worst joint, `ExerciseTrendPoint.averageJointPain` is
  always null, and the exercise's **Joint pain** series is blank. The instrumented DAO case that names
  the rule (`theExerciseTrendRow_readsTheWorstJoint`) fails, so this row lands before any device run.
  **Fix**: alias the subquery `AS jointPainRank`. **Tests**: the existing `TrendsDaoTest` case, on a
  device. Rejected: `@ColumnInfo(name = "jointPain")` on the field, which keeps the two names apart on
  purpose and leaves the next rename the same trap.

- **N383 — One replace-undo, not two.** N378 reached N308's replace sheet from the template editor by
  copying the program editor's mechanism: the saved-state `replaceOldId`/`replaceNewId`/`replaceSetIds`
  collector is duplicated in `TemplateEditorViewModel`, and the snackbar effect is duplicated in
  `TemplateEditorScreen`. The two copies already disagree about the type they hold (`ReplaceUndo` wrapper
  in one editor, bare `ReplaceOutcome` in the other). AGENTS.md says to extract a shared component at its
  second caller, and N308's rule is "no second undo". **Fix**: one holder that owns the saved-state read
  plus one snackbar composable, used by both editors — the program editor keeps its stall refresh, the
  template editor does not. The misplaced KDoc the move left behind (`onUndoRemoveSet`'s sentence sitting
  on `onUndoReplace`) goes back with it. **Tests**: both editors' saved-state result still becomes the
  offered undo and still writes through the repository.

- **N384 — One KDoc for the trend point's joint average.** `ExerciseTrendPoint.averageJointPain` carries
  two KDoc blocks in a row, so the older argument is an orphaned comment and the property documents only
  the second. **Fix**: fold the two into the one block that attaches.

- **N385 — Say level where the rating docs still say score.** N381 replaced the three 1–10 ratings with
  four levels, and a few comments still describe the old shape: the picked-joint list's note in
  `strings.xml`, the severe-pain note on the recovery dialog, and `TrendPoint`'s joint-site docs. They
  are read by the next person changing these strings, so they have to match the data. **Fix**: wording
  only.

- **N386 — Say how the soreness boundaries actually moved.** `RecoveryGate`'s KDoc says the cut points
  moved "to the nearest level", but a 5 and a 6 both map to *high*: the two sore thresholds were
  deliberately pulled down a level to keep the primary/secondary asymmetry in words, which is why the
  primary holds from *medium*. The constants and DECISIONS state the real rule; the sentence above them
  is what misleads. **Fix**: state both boundaries and why the nearest level could not carry them.

- **N387 — Pin the DAO's rank table to the enum.** `RANK_OF_JOINT_LEVEL` and `RANK_OF_MUSCLE_FEEL`
  restate `Level.rank` in SQL, and the tests only cover the levels they happen to insert. A level added
  later would read as *no rating* rather than fail. **Fix**: an instrumented DAO case that loops
  `Level.entries` through both reads and compares each to `rank`. Rejected: deriving the SQL from the
  enum at runtime — Room's queries are compile-time strings, and an interpolated vocabulary would hide
  the table from the parser.

- **N388 — The level figure names its levels.** The axis and the readings print the rank (`2`, `1.8`)
  under the unit "level", so the words N381 exists for disappear at the one place a lifter reads a value.
  **Fix**: an exact rank formats as its level's word (`2` → *High*), a mean between levels stays a number
  (`1.8`), and a rate stays numeric, so the axis reads *Very high*, `1.5`, *Low*. **Tests**: the registry's
  formatting, and the reading/axis tests that quote a level. Rejected: a word at every tick — the middle
  tick is 1.5, which is not a level, so half the axis would have to lie or go blank.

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
