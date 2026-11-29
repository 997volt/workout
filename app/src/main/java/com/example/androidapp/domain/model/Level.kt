package com.example.androidapp.domain.model

/**
 * How much a rating is (ROADMAP N381): the four levels a sore muscle, a painful joint and a muscle
 * feel are all recorded in.
 *
 * Four words rather than the 1–10 number the three ratings shared before (N62, N63, N8). A lifter can
 * say a knee is *bad* and cannot reliably say whether it is a 6 or a 7, so ten points claimed a
 * resolution nobody gave them — the recovery gate had to place its line between 3 and 4, and that
 * line was the code's rather than the lifter's. One vocabulary for all three, because they answer
 * the same question ("how much") about a muscle, a joint and a session's work.
 *
 * **Absence is not a level.** A muscle nobody picked is *not recorded*, which is the app's existing
 * answer (N62, N32): there is no rating to read, and a zero would draw a day nobody rated. Nothing
 * stores a "none" and no level is offered for one — leaving a site off the list is how a lifter says
 * it is fine.
 *
 * [rank] is the level's position on the scale, and **only arithmetic** uses it: the chart's value and
 * the gate's comparisons. A row stores [name], so reordering or inserting a constant cannot
 * reinterpret one — the rule [com.example.androidapp.data.local.Converters] enforces for every enum.
 * It is stated rather than read from the declaration order for the same reason: a level inserted
 * later must not silently restate every chart drawn from stored rows.
 */
// The ranks are the scale's own data, so a named constant per level would be a second name for the same
// four facts. `detekt` is answered here rather than in the config because no other file has this shape.
@Suppress("MagicNumber")
enum class Level(
    /** The user-facing name, like [Joint.label]: the picker, the read-back line and the export say this. */
    val label: String,
    /** The position on the scale, 0-based. Arithmetic only — never persisted. */
    val rank: Int,
) {
    LOW("Low", 0),
    MEDIUM("Medium", 1),
    HIGH("High", 2),
    VERY_HIGH("Very high", 3),
}

/**
 * The name as a sentence uses it: a chip says "High", and a line reads "quads high" (ROADMAP N381).
 *
 * Two forms rather than one because the two places need different capitalisation, and a screen that
 * lowercased a label itself would be the fifth place to remember the rule.
 */
val Level.sentenceLabel: String
    get() = label.lowercase()

/** True when this level is [other] or worse — the comparison the recovery gate makes (ROADMAP N377). */
fun Level.isAtLeast(other: Level): Boolean = rank >= other.rank

/**
 * The level a rating written before N381 maps to: 1–2 low, 3–4 medium, 5–7 high, 8–10 very high.
 *
 * Only for reading data that already exists: a backup file's `score` and the store's
 * [com.example.androidapp.data.local.MIGRATION_26_27]. Nothing writes a 1–10 rating any more, and
 * this is **not** RPE, whose half-point scale is unchanged — an effort of 7 is still 7.
 *
 * A score outside 1–10 maps to the nearest end rather than failing: only a file written by a build
 * that allowed one can hold one, and refusing a lifter's only copy over a stray value is the wrong
 * trade (B374's rule for old files).
 */
fun levelFromTenPointScore(score: Int): Level = when {
    score <= LEGACY_LOW_MAX -> Level.LOW
    score <= LEGACY_MEDIUM_MAX -> Level.MEDIUM
    score <= LEGACY_HIGH_MAX -> Level.HIGH
    else -> Level.VERY_HIGH
}

/** The last 1–10 score that reads as low. */
private const val LEGACY_LOW_MAX = 2

/** The last 1–10 score that reads as medium: the old soreness line sat just above it. */
private const val LEGACY_MEDIUM_MAX = 4

/** The last 1–10 score that reads as high: the old deload line sat just above it. */
private const val LEGACY_HIGH_MAX = 7
