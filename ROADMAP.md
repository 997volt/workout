# Workout — Roadmap

> **What is planned, not what happened.** *Next* is the ordered batch while one is open — N400–N402 are the
> current batch, telling the session where it stands in the plan and what the run it is about to start asks —
> *Parked* is decided against until a named trigger fires, and the non-goals are lines this app does not
> cross.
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

## Next — The set in hand, and the plan around it

Three changes from one question. Mid-workout the screen states the next set, a count of what is left, and
nothing else about the plan — so "how far through this exercise am I" and "what does the run I am about to
start ask" are both unanswerable while the fields are in front of you. The batch leaves this file when it
ships.

- **N400 — The plan's notice states the set's place, not just the remainder.** `PlanProgressNotice` says *"2
  planned sets left"*, which answers how much is left and not where the lifter is — the one fact that tells a
  ramp from a straight run. **Fix**: state *"Set 3 of 4"* from the two numbers the row already carries
  (`workingSetsLogged`, `plannedSetCount`), keeping the finished sentence and the two tags N70 split.
  **Tests**: the place on a partly logged plan, the finished sentence, and a row with no plan still drawing
  nothing. **Rejected**: a second line naming the total — one fact, one line.
- **N401 — A run's ladder is stated before its first rung.** A rung hangs off the set above it and its load is
  derived from what that anchor *actually* lifted (`runAt`, `rungLoadAt`), so the whole ladder is known the
  moment the anchor is logged — yet the app only ever states one rung, in the fields, when that rung's turn
  comes. **Fix**: when the pending set is a rung, the pending header states the run: its role, how many rungs
  remain, and each one's derived load — *"Drop set · 2 left — 70 kg, then 60 kg · from your 80 kg"* — read
  from a new pure `rungPreviewAt` beside `runAt`, so the preview and the field cannot disagree. A cluster or
  partial-reps run says it repeats the anchor's load; a run whose load cannot be derived (an assisted or
  bodyweight anchor, or a run naming no value) says the rung takes its load from the set above rather than
  printing a number. **Tests**: a drop ladder, a cluster, an underivable anchor, and a failed attempt above
  the run not shifting the ladder by one. **Rejected**: leaving the ladder to the sheet alone, because the
  decision it informs is taken at the fields; and naming a rung's reps, which come from its own place last
  time rather than from the plan (N79).
- **N402 — The exercise's whole prescription is a read-only sheet.** What the rest of the exercise asks is
  unanswerable mid-workout without memory. **Fix**: a *Plan* entry in the exercise's own overflow — N53 put the
  rare actions there because the header is read constantly mid-session — opening a read-only dialog on the
  places still to come, in the plan's order: role, the numbers the field would prefill, the exercise's one
  target RPE, and runs drawn as ladders under their anchor. The rows are built where the plan and the logged
  sets are already in hand, from the same `plannedTargetFor` the field reads, so the sheet and the fields
  cannot disagree; logged places are left out, because the sheet is what is left and they are on the screen
  behind it. A rung's number appears once its anchor is logged; before that the row states the shape (*"2
  drops of 10 kg after the top set"*) rather than a projection the prompt cannot keep. **Tests**: warm-ups, a
  run and a hold in one plan; each row's state (logged, next, later); an anchor-less run stating its shape;
  and the entry offered by the workout's menu and not the template editor's. **Rejected**: a link in the
  header (N53's rule, and the menu is the header's own overflow); a per-tap repository read (the row already
  carries the plan twice, so a read would be a third copy and a second chance to disagree); and projecting a
  number from the plan's target for an anchor nobody has logged.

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
