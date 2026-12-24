# Workout — Roadmap

> **What is planned, not what happened.** *Next* is the ordered batch while one is open — B500–B502 and
> N410–N414 are the current one, the findings of a black-box audit — *Parked* is decided against until a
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

## Next — the black-box audit's findings

Two Major defects, one minor reset defect and five clarity and feedback cleanups, found in a black-box
audit of 2.41 (versionCode 63). They are ordered by risk: the data and scheduling defects first, then the
reset defect, then the smaller clarity fixes. Each row leaves this file when it ships.

- **B500 — Weight uses the chosen unit wherever it is shown.** Settings promises the unit is used
  "wherever a weight is shown or typed", and units are presentational; the stored grams stay canonical.
  In lb mode, History correctly shows `44.1 lb × 8` and `352.7 lb`, but a 75 kg daily measurement still
  reads `Daily · 75`, the 70 kg goal still reads `70` and its dialog prints `kg`, the Weight metric
  reports Average `75` and `−0.487 kg per week`, and the Volume overview reports `160` while the series
  Average on the same screen is `352.7`. The measurement list and detail also print bare numbers
  (`Daily · 75 · 20.0 · 20.0 · Chest low`) without field names or a weight unit, so the mismatch is not
  visible in the one place a lifter reads their body data. **Fix**: pass the selected unit through one display path for
  measurements, goal values, the Weight metric and the overview; convert the Volume total and not just
  its series average; state the unit beside every displayed weight. **Tests**: switch kg → lb and check
  the measurements list and detail, the goal, the Weight Average and target rate, and the Volume Average
  and overview, with body fat and muscle staying percentages; switch back and check a goal entered
  before the switch. **Rejected**: keeping body measurements and goals in kg while converting only
  workouts — the setting would then be a lie for bodyweight, the data it most obviously names.

- **B501 — A weekly program can reach its weekday row.** In the default Every week kind the program
  editor's content is taller than the viewport and the page does not scroll. The workout row is cut off
  by the tab bar — only the top of `Next up` is visible — and the Due weekday row cannot be reached. The
  same workout under One block shows `Due` with Mon–Sun; a Thursday chosen there persists when the kind
  is switched back, so Every week uses a weekday its editor never offers. A new weekly program therefore
  has no discoverable way to acquire one, and Home can stay on its Rest day. **Fix**: let the editor
  scroll to its end with the bottom bar's inset reserved, so the Due row is reachable in Every week as
  it already is in One block; keep a chosen weekday visible through a kind switch. **Tests**: both kinds
  reach the Due row with enough content; a weekday chosen in either is shown and editable after the
  switch; Home schedules that weekday in Every week. **Rejected**: making One block the only schedulable
  kind — a mode switch must not be how a user sets a weekday.

- **B502 — Delete everything also closes the screens that named its data.** The clear removes the
  records, but a tab's navigation stack still holds the screen that named one. After confirming Delete
  everything while a program's Muscle balance screen was open, returning to Workouts brought back that
  screen for the deleted program; only Back reached the empty Programs list. **Fix**: after a
  successful clear, reset or rebind every tab's stack so no deleted program or session can render; each
  tab lands on its empty root. **Tests**: start the clear while Workouts holds a program detail or
  Muscle balance and History holds a session detail; after confirming, either tab shows its empty root,
  never a deleted title. **Rejected**: keeping the route mounted and showing "deleted" — the empty list
  is already the app's answer for no data, and a detail with no record has nothing to say.

- **N410 — The Workouts tile agrees with History's Workout/Activity split.** After one strength session
  and one Running activity, the Statistics overview shows `WORKOUTS 2` while History filters them as
  `Workouts 1` and `Activities 1`. The same word is two totals. **Fix**: if the tile counts every
  session, call it Sessions; otherwise count only workout sessions and expose the activity count beside
  it, so the overview and the History filters agree on the words. **Tests**: one strength session plus
  one run makes the overview and both History filters add up; recording another run changes only the
  activity side. **Rejected**: folding activities into History's Workouts filter — that erases the
  distinction the filter exists to make.

- **N411 — One active program, one entry.** After Use, the Programs screen shows the same active program
  twice: its normal row, and a second unlabelled card at the bottom, both reading `In use`. There is no
  explanation of which is authoritative, so the screen reads as a duplicate. **Fix**: keep one row per
  program and show the active state on it; if the second card is a deliberate quick access, give it a
  distinct purpose and label instead of repeating the same title and badge. **Tests**: using an inactive
  program leaves one row with one In use control; deactivating it does too; the screen keeps one entry
  while switching tabs and coming back. **Rejected**: removing the state from the row — the program list
  is where a program is managed, so its status belongs on that row.

- **N412 — The two Joint pain rows can be told apart.** The Per lift metric sheet lists `Joint pain`
  twice, with no subtitle, between `Muscle feel` and the bottom edge. If these are distinct series (the
  workout-level and the per-lift ones), the selected group has not kept them apart; if one is a
  duplicate, it is a duplicate. **Fix**: work out which two series are offered, then either remove one or
  name the difference in the row itself, not only in the group chip; a search for "joint pain" must
  return each intended series once and unambiguously. **Tests**: the Per lift sheet has one
  distinguishable row per series; opening each states its scope; searching returns the same rows with
  no bare duplicate. **Rejected**: just adding "Per lift" to both labels — the group chip already says
  Per lift, and both rows would still read the same.

- **N413 — A form action says whether it acted.** Three actions from the audit left the tap ambiguous:
  New movement's `Add` with an empty Name appears available but stays open with no error; a custom
  Statistics range's `Apply` with no From date does nothing; `Save activity numbers` leaves its fields
  and button unchanged after saving (History confirms the run was stored). **Fix**: disable an action
  while its required fields are empty, or show the reason inline; when a successful write leaves its
  fields on screen, confirm the write with a snackbar or an equivalent saved state. An enabled-looking
  button must have an outcome. **Tests**: an empty movement name and an empty custom range each explain
  themselves; saving activity numbers confirms and persists; saving twice does not duplicate.
  **Rejected**: a toast on every action — only actions whose effect is not visible in place need
  feedback.

- **N414 — An inherited primary muscle is called inherited.** The exercise editor shows `Primary
  muscle: None · Adductors`, while the read view says `Primary muscle: Adductors`; the muscle picker
  then lists both `None · Adductors` and `Adductors`. The screen does not say whether this movement
  names no primary and inherits the family's, or names both. **Fix**: state the inherited case with one
  label, e.g. `Inherited · Adductors`, and make the picker offer a distinct inherited choice rather than
  a combined `None · Adductors` beside `Adductors`; let the read view state the same resolution.
  **Tests**: a movement with no explicit primary in the Adductor family reads as inherited in the
  editor and Adductors in the detail; setting Adductors explicitly changes the state; clearing it
  returns to inherited. **Rejected**: showing only None in the editor while the detail keeps resolving
  Adductors — the two screens would still disagree.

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
