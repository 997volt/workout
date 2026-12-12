# Workout — Roadmap

> **What is planned, not what happened.** *Next* is the ordered batch while one is open — N399 is the current
> one, keeping a missed weekly workout on home the day after it was scheduled — *Parked* is decided against
> until a named trigger fires, and the non-goals are lines this app does not cross.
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

## Next — A missed workout is suggested the next day

One change. A weekly program's week is a set of weekdays, so a day that has passed contributes nothing to
home — the workout is gone from the one screen that answers "what am I doing today". It leaves this file when
it ships.

- **N399 — A missed weekly workout is suggested the next day.** Home's plan is the active programs' slots for
  *today's* weekday (`todaysPlanFor`), so a missed day simply vanishes. The app already knows it was missed:
  `pendingOccurrences` returns this week's missed, unskipped, non-exempt weekday occurrences, and its only
  consumer is the start gate — which asks "You missed Push on Tuesday. Do it now, or continue?" only when
  something else is already being started. A rest day therefore has nothing to press, and the missed workout
  is invisible exactly when the lifter has the time for it. A block has no such gap: `SequenceSchedule.isDue`
  keeps its overdue session on home as a card saying "was due Friday", and that is the idiom to copy.
  **Fix**: the foot block gains a **Catch up** card below Today — the missed workout's name, the day it was
  scheduled, and its start, substitute and skip actions, drawn by the existing plan card with the subtitle
  naming the day. **One card, the oldest miss**, with a line under it counting the rest: a week off must not
  turn home into a five-card backlog, and the oldest is the order the program itself wrote — the same
  occurrence *Do it now* picks. Starting it settles that occurrence through the matching that already exists
  (a session resolves the latest earlier slot of its week), and the start carries the occurrence it settles so
  the gate does not ask the same question twice. Showing it writes nothing; blocks are unchanged. **The
  suggestion lives inside the week it was scheduled in**: a miss on the week's last day is not carried into
  the next, because the week is the unit of adherence, skips and phases, and a week already scored is not
  re-opened by a tap. **Tests**: the mapper (oldest, the count, nothing when nothing is pending), the
  ViewModel's state, the card on a rest day as well as a training day, the start carrying the slot and
  settling the occurrence, and the gate staying silent for that start while still asking for any other.
  **Rejected**: a row per missed occurrence, which is a backlog above the fold; N125's next-up row, which was
  a future day's position rather than this week's undone work; carrying the suggestion across the week
  boundary, which would have to reconcile with a month already judged missed; and letting the gate re-ask,
  which is two questions for one decision.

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
