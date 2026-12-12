# Workout — Roadmap

> **What is planned, not what happened.** *Next* is the ordered batch while one is open — N397 and N398 are
> the current batch, teaching the progression step that a set done above the plan's load is a stale load
> rather than a rep — *Parked* is decided against until a named trigger fires, and the non-goals are lines
> this app does not cross.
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

## Next — A set done above the plan earns the weight

Two changes, asked for because a prescribed 10 kg × 10 at RPE 8, answered with 12 kg × 10 at the same
effort, earned **+1 rep on the 10 kg bar** — a prescription lighter than the work that had just earned it.
The batch leaves this file when it ships.

- **N397 — A set performed above the plan's load earns the weight as well as the rep.** The step reads the rep
  ceiling and nothing else, so a set that beat the plan's load below that ceiling is answered with +1 rep at
  the plan's weight: 10 kg × 11 after a 12 kg × 10 at the target effort, which is *less* work than the set
  that earned it. It is also the one branch that does not hold B258's rule that the plan must not move to a
  target the lifter has already beaten, because the rep branch never reads the load at all. **Fix**: below the
  ceiling, when the load performed is above the plan's, offer the load as well — `stepAbove` already lands
  above what was lifted, so a 12 kg set against a 10 kg plan offers 12.5 kg — and record on the offer why, so
  *Done*'s pre-pick takes the weight while the lifter can still take the rep. Accepting the weight writes what
  it writes at the ceiling: the load moves and a real range restarts on its floor. Unchanged: a set at the
  plan's own load still offers the rep alone, an assisted set's numbers stay incomparable to a bar's, and
  holds, bodyweight and rungs do not move. The plan editor's sentence gains the exception, being a claim the
  prompt has to keep (B181). **Tests**: both directions and the flag for a set above the plan below its
  ceiling, the accepted write, a set at the plan's load still offering one direction, the assisted and
  no-ceiling shapes, and the pre-pick that takes the weight — the interaction went unnoticed because no test
  performed above the plan away from the ceiling. **Rejected**: the weight *replacing* the rep, which throws
  the rep climb away on a small overshoot and takes away the only way to say "one heavy day"; adopting the
  performed load silently, which would move two targets and write a plan the set did not earn; and changing
  the prefill instead, because a plan may legitimately prescribe back-off sets below the one before them.
  Amends N74 and B258.
- **N398 — One set cannot raise the plan without limit.** `stepAbove` snaps onto the plan's grid and stops
  there, so a load mistyped into the session — 120 kg for 12 — reads as a set performed above the plan and
  raises the target to 122.5 kg: silently where auto progression is on, with only the note to say so. Decide
  the bound (a multiple of the plan's load, or of the movement's own best) and what meeting it does: refuse
  the step, or ask. **Tests**: a mistyped set is stated rather than written, while N397's ordinary overshoot
  still moves the plan.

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
