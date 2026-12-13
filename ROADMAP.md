# Workout — Roadmap

> **What is planned, not what happened.** *Next* is the ordered batch while one is open — N403 and N404 are the
> current batch, letting a movement state its own secondary muscles and adding the shoulder rotators to the
> taxonomy — *Parked* is decided against until a named trigger fires, and the non-goals are lines this app does
> not cross.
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

## Next — A movement can state its own secondary muscles

One change, asked for because the library draws a *Secondary muscles* row that nothing can edit. The batch leaves
this file when it ships.

- **N403 — The exercise form states its own secondary muscles.** The detail screen draws them as a read-only fact —
  the **effective** list, its own when it states one and otherwise the nearest family's (N103, N110) — and the form
  deliberately omits the field: `ExerciseEdit` exists because "the form edits the attributes a user can change, and
  secondary muscles are not among them", `withEdit` never names it, and `onSave` keeps the stored list. A seeded
  movement whose secondaries the lifter disagrees with therefore skews their muscle volume (N122 counts half a set
  per secondary), their recovery gate (N377) and their plan volume, with **no route to fix it short of hand-editing
  a backup file** — which is the whole complaint. **Fix**: the form gains a chip field over `MuscleGroup.entries`
  (minus the draft's primary), with a leading inherit chip labelled with what it inherits — *"Not stated — reads
  Glutes, Core from Upper/Lower"*, or plain *Not stated* where nothing above states one — following
  `ProgressionModeField`'s shape because the screen is at its function ceiling. **Empty means inherit**, the rule a
  null primary muscle already follows, so nothing new is stored: `secondaryMuscles` is a stored column and the backup
  already carries it, which makes this one draft field, one `ExerciseEdit` field, `withEdit`, and **the rotation
  saver** — the wiring that fails silently, leaving a selection that vanishes on rotation. Selections are stored in
  canonical enum order and the primary is dropped on save, so the two fields cannot disagree. **The read view keeps
  the effective list** and gains no attribution: the form is where own-versus-inherited is stated. **The edit is
  retroactive by construction** — half-sets, the gate and search are read from the current taxonomy — so the decision
  says so rather than leaving it to be discovered. **Tests**: the draft's round-trip and the saver's own, the field's
  pick, clear and toggle and the primary's absence, a save that writes the list, one that preserves it untouched, and
  one that clears it to inherit; the read row still showing the effective list. **Rejected**: a third *state none*,
  which would need a model change for a state this app has never had — *Other* is the answer the primary field
  already gives; allowing it only on custom movements, which leaves the seeded library, the actual complaint,
  uncorrectable; attribution on the read row, which answers a question the form answers; and making the family's own
  facts editable, which stays read-only (N117) and is the one hole this leaves: a wrong inherited list is fixed per
  movement or not at all.

- **N404 — The shoulder rotators are a muscle group.** Rotator work is filed as *Shoulders* today, so its sets
  count with the delts' — a face pull's rear-delt volume and an external rotation's cuff volume are one row — and
  there is no way to ask "how much rotator work am I doing?" without reading movement names. **Fix**: a new
  `MuscleGroup` value for the rotators, inserted after `SHOULDERS` so every picker, search match and statistic
  that iterates the taxonomy picks it up with no second list, and stored **by name** like every other value, so
  nothing migrates and no row is re-labelled. It joins `SORE_MUSCLE_GROUPS` too — deliberately: it is a thing
  that gets sore, and the recovery gate should be able to hold a rotator session on it (N377) — which adds it to
  the readiness form's picker as a visible consequence. The seed tags the movements it already has for it
  (`dumbbell-rotator-raise`, `rotator-cable-to-side`, `rotator-cable-up`, and the face pull's secondaries) and
  files them under a shoulder family rather than the lateral-raise family they sit in now. **The label is worth a
  decision**: *Rotator cuff* is what a lifter says and *Shoulder rotators* is the ask; the enum name is
  `SHOULDER_ROTATORS` either way. **Tests**: the value round-trips through a backup and a row read, the soreness
  list carries it, search matches it, a set tagged with it lands in its own statistic row, and the seed's three
  movements carry it. **Rejected**: reusing `SHOULDERS`, which is the thing the ask exists to undo — the
  half-set-per-secondary rule (N122) would keep the two kinds of work merged; a free-text muscle, because the
  taxonomy is a name-keyed enum everywhere; and retagging an installed library through a migration, which would
  overwrite a lifter's own edits — the seed only runs on a fresh store, so an existing install is corrected by
  hand, which is what N403 makes possible.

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
