package com.example.androidapp.ui.statistics

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.androidapp.R
import com.example.androidapp.domain.Weight
import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.ExerciseTrendMetric
import com.example.androidapp.domain.model.JOINT_SITES
import com.example.androidapp.domain.model.Joint
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.MuscleGroup
import com.example.androidapp.domain.model.Rpe
import com.example.androidapp.domain.model.SORE_MUSCLE_GROUPS
import com.example.androidapp.domain.model.Side
import com.example.androidapp.domain.model.TapeSite
import com.example.androidapp.domain.model.TrendMetric
import com.example.androidapp.domain.model.asRating
import com.example.androidapp.domain.model.asTenthsOrWhole
import com.example.androidapp.domain.model.jointSiteLabel
import com.example.androidapp.ui.measurements.MeasurementFormat

/** The groups the picker offers, in the order it offers them (ROADMAP N35). */
enum class MetricGroup(
    /**
     * What the picker calls this group (ROADMAP N130, B137).
     *
     * The headings became necessary when two series could share a label: *Left knee* is both a workout
     * series (a session's worst rating for that site) and a per-lift one (that lift's own points), and a
     * flat list of sixty items with no separation left the lifter picking between two identical words.
     * **Soreness is a group of its own for the same reason, one level down** (B137): every soreness
     * series' label is the taxonomy's word, and the tape site *Chest* renders that same word inside
     * BODY — a heading is the only thing that can tell two identical entries apart.
     */
    @StringRes val labelRes: Int,
) {
    WORKOUT(R.string.statistics_group_workout),
    EXERCISE(R.string.statistics_group_exercise),
    BODY(R.string.statistics_group_body),
    SORENESS(R.string.statistics_group_soreness),
}

/**
 * Which stored series an entry reads.
 *
 * The three enums stay as they are — each means something on its own, and `TrendMetric` is what a
 * workout's ratings are read through — and the registry references them rather than replacing them.
 */
sealed interface MetricKey {
    data class Workout(val metric: TrendMetric) : MetricKey
    data class Exercise(val metric: ExerciseTrendMetric) : MetricKey
    data class Body(val metric: BodyMetric) : MetricKey

    /** A tape site, which is a body series but not one of the three body metrics (ROADMAP N32). */
    data class Tape(val site: TapeSite) : MetricKey

    /**
     * One muscle's soreness, a body series the daily record states (ROADMAP N118).
     *
     * Per muscle rather than one series, because "how sore was I" is not a number a lifter can act on: the
     * question is which muscle, and the record already answers it one muscle at a time (N113).
     */
    data class Soreness(val muscle: MuscleGroup) : MetricKey

    /**
     * One joint site's pain, a workout series the exercise ratings state (ROADMAP N130).
     *
     * Per **site** — the joint *and* the side — rather than one series per joint: "knee 6" is half a
     * sentence (N63), and a series that pooled left and right would draw the same average N130 exists to
     * remove. The record already carries both halves, one row per picked site, so this reads what is
     * stored rather than inventing a dimension.
     *
     * A workout series rather than a body one, because joint pain is recorded against an **exercise in a
     * session** (N63): its readings are dated by the workout that produced them, exactly like RPE and
     * muscle feel, and [ExerciseTrendPoint.jointPainBySite] answers the same question for one lift.
     */
    data class JointSite(val joint: Joint, val side: Side) : MetricKey

    /**
     * One joint site's pain for one lift — or for a **head** and everything filed under it (ROADMAP N130).
     *
     * The per-lift half of [JointSite], and the reason the two are separate keys rather than one: the
     * workout-level series reads a whole session's ratings for that site, while this one
     * reads the ratings *of that exercise* (N17). Same site, same dimension, two different questions —
     * "how is this lift treating my left knee" and "how is my left knee in general".
     *
     * It needs a lift for [MetricKey.Exercise]'s reason, and takes a head for the same reason too: a
     * family that logged two movements in one session states each site once, worst of the two (N97).
     */
    data class ExerciseJointSite(val joint: Joint, val side: Side) : MetricKey

    /**
     * A stable name for this series.
     *
     * Built from the enums' own names rather than hand-written, so a test tag, a stored preference and a
     * log line all say the same thing and cannot drift from the metric they name. The enums already store
     * by name for the same reason.
     */
    val id: String
        get() = when (this) {
            is Workout -> "WORKOUT:${metric.name}"
            is Exercise -> "EXERCISE:${metric.name}"
            is Body -> "BODY:${metric.name}"
            is Tape -> "TAPE:${site.name}"
            is Soreness -> "SORE:${muscle.name}"
            is JointSite -> "JOINT:${joint.name}:${side.name}"
            is ExerciseJointSite -> "EXERCISE_JOINT:${joint.name}:${side.name}"
        }
}

/** The weight series' own id, which is the key its goal is stored under (ROADMAP N135, N137). */
internal val WEIGHT_METRIC_ID = MetricKey.Body(BodyMetric.WEIGHT).id

/** The body series that are not tape sites (ROADMAP N32). */
enum class BodyMetric {
    WEIGHT,
    BODY_FAT,
    MUSCLE,

    /** Grams of fat the day's own body-fat percentage covers — derived, never stored (N265). */
    FAT_MASS,

    /** Grams of muscle that percentage covers — derived, never stored (N265). */
    MUSCLE_MASS,

    /** Grams left after fat mass — derived as weight minus fat (N287). */
    LEAN_MASS,
}

/**
 * How a stored value reads (ROADMAP N35).
 *
 * The stored number is the schema's — grams, tenths, millimetres, half-points — and this is the one place
 * those become something a person reads, so it delegates to the formatters that already do it rather than
 * inventing a second set.
 */
enum class MetricUnit(
    /** What the numbers *are*, as a string resource: a rate without a unit is an ambiguous number. */
    @StringRes val labelRes: Int,
) {
    KILOGRAMS(R.string.unit_kilograms) {
        override fun format(value: Double): String = Weight.kilograms(value.toLong())

        override fun parse(text: String): Double? =
            measure(text) { it.times(GRAMS_PER_KILOGRAM) }

        // Signed, because this is the one metric with a rate target: "−0.35" a week means losing, and the
        // reading's rule would refuse the sign and leave no way to ask for it (N98).
        override fun parseRate(text: String): Double? =
            signed(text) { it.times(GRAMS_PER_KILOGRAM) }
    },
    POUNDS(R.string.unit_pounds) {
        override fun format(value: Double): String = Weight.format(value.toLong(), WeightUnit.POUNDS)

        override fun parse(text: String): Double? =
            measure(text) { it.times(GRAMS_PER_POUND) }

        override fun parseRate(text: String): Double? =
            signed(text) { it.times(GRAMS_PER_POUND) }
    },
    LEVEL(R.string.unit_level) {
        /**
         * The level an exact rank names, or the number a mean sits at (ROADMAP N381, N388).
         *
         * A recorded reading is a level's own rank, so it reads as its word — the axis ends and every point
         * in the readings list say *very high*, not 3. A mean over a session's exercises is not a level:
         * 1.8 sits between two words, and rounding it would state one nobody chose, so it stays a number.
         */
        override fun format(value: Double): String = value.asLevelOrNumber()

        /** A rate is a change on the scale rather than a position on it, so it stays a number. */
        override fun formatRate(value: Double): String = value.asTenthsOrWhole()

        /**
         * A rank, or a level's own word (ROADMAP N388).
         *
         * The goal editor seeds its field from [format], so the word it shows has to be one it can read
         * back; a number is still accepted for a target between two levels.
         */
        override fun parse(text: String): Double? = levelRankOrNull(text) ?: measure(text) { it }
    },
    RATING(R.string.unit_rating) {
        // **Points, because that is what every read produces** (B270). A series divides the stored halves
        // by two on its way in (`RoomTrendsRepository`), and the chart's own range is 1–10 — so a value
        // here is a point on that scale, and `format`, `parse` and `formatRate` all say so. `parse` used
        // to double a typed target into halves while `format` read the same number as points: a target of
        // 7 was stored as 14, printed as "14.0" and drawn at 14 on a 1–10 axis, and every rate printed at
        // half its size. `MIGRATION_11_12` halves the targets already stored that way.
        override fun format(value: Double): String = value.asRating()

        override fun formatRate(value: Double): String = value.asTenthsOrWhole()

        override fun parse(text: String): Double? = measure(text) { it }
    },
    REPS(R.string.unit_reps) {
        // A count is whole, so a tip is not a measurement — but a *rate* of one can be fractional, and
        // `toInt()` would print "+0 reps per week" for a series that is visibly rising. Hence `formatRate`.
        override fun format(value: Double): String = value.toInt().toString()

        override fun formatRate(value: Double): String = value.asTenthsOrWhole()
    },
    PERCENT(R.string.unit_percent) {
        override fun format(value: Double): String = MeasurementFormat.percent(value.toInt())

        override fun formatRate(value: Double): String = value.asTenthsOrWhole()

        override fun parse(text: String): Double? =
            measure(text) { it.times(TENTHS_PER_PERCENT) }
    },
    CENTIMETRES(R.string.unit_centimetres) {
        override fun format(value: Double): String = MeasurementFormat.centimetres(value.toLong())

        override fun formatRate(value: Double): String = value.asTenthsOrWhole()

        override fun parse(text: String): Double? =
            measure(text) { it.times(MILLIMETRES_PER_CENTIMETRE) }
    },
    ;

    /** A unit that measures a mass, and therefore follows the Settings weight unit (B500). */
    internal val isMass: Boolean
        get() = this == KILOGRAMS || this == POUNDS

    /** The number without its unit: the unit belongs to the label's language, as everywhere else. */
    abstract fun format(value: Double): String

    /**
     * The number without its unit, for a *rate* rather than a reading.
     *
     * Defaults to [format], which is right for the units that are already fractional in display — kilograms,
     * centimetres and a rating keep their precision. The whole-number units override it, because a rate is
     * not a count: 0.2 reps a week is a real trend, and truncating it to "0" contradicts the line the user
     * is looking at.
     */
    open fun formatRate(value: Double): String = format(value)

    /**
     * What a typed number means in the metric's stored units (ROADMAP N39).
     *
     * The inverse of [format], and needed because a target is *typed* as "80" kilograms and *stored* as 80000
     * grams, like every other weight in the app. Null for anything that is not a usable number, so a typo
     * cannot become a target.
     *
     * "Not a usable number" includes `NaN`, `Infinity` and an overflow to infinity: `toDoubleOrNull` accepts
     * all of them, and a target of `NaN` reaches the axis and makes every coordinate on the chart `NaN`, so
     * the chart draws nothing and says nothing. This is the same hazard [Weight.parseKilograms] guards
     * against, and the guard is the same one: finite and not negative.
     */
    open fun parse(text: String): Double? = finite(text.trim().toDoubleOrNull())

    /**
     * What a typed *rate* means in the metric's stored units (ROADMAP N98).
     *
     * Separate from [parse] because a rate has a direction and a reading does not: "lose 0.35 kg a week" is
     * −350 grams stored, while −80 kg is not a weight. Only the weight unit has a rate target today, so only
     * it overrides this; every other unit keeps the reading's rule and refuses the negative.
     */
    open fun parseRate(text: String): Double? = parse(text)
}

/**
 * A typed measurement in stored units, or null when it is not usable.
 *
 * Applied *after* the unit conversion as well as before it, because the conversion can overflow:
 * `"1e307" × 1000` is `Infinity` even though `1e307` is finite on its own.
 */
private inline fun measure(text: String, convert: (Double) -> Double): Double? =
    finite(text.trim().toDoubleOrNull())?.let { convert(it) }?.let(::finite)

/** Finite and not negative: what every stored measurement in this app is. */
private fun finite(value: Double?): Double? =
    value?.takeIf { it.isFinite() && it >= 0.0 }

/**
 * The rank an exact value names, or the number when it sits between two levels (ROADMAP N388).
 *
 * The label rather than a second vocabulary: the chip in the rating editor and the point on the figure say
 * the same word. A tenth is kept for a mean, because that is a reading the lifter did not give as a level.
 */
private fun Double.asLevelOrNumber(): String =
    Level.entries.firstOrNull { it.rank.toDouble() == this }?.label ?: asTenthsOrWhole()

/** A level's own word as its rank, or null when [text] is not one (ROADMAP N388). */
private fun levelRankOrNull(text: String): Double? =
    Level.entries.firstOrNull { it.label.equals(text.trim(), ignoreCase = true) }?.rank?.toDouble()

/**
 * A typed *signed* measurement in stored units, or null when it is not a number.
 *
 * The rate counterpart of [measure]: a direction is the whole content of "lose 0.35 kg a week", so this is the
 * one place a minus is not an error. Applied after the conversion as well as before it, for [measure]'s reason
 * — the conversion can overflow.
 */
private inline fun signed(text: String, convert: (Double) -> Double): Double? =
    text.trim().toDoubleOrNull()?.takeIf { it.isFinite() }?.let(convert)?.takeIf { it.isFinite() }

/**
 * One series the Statistics screen can draw (ROADMAP N35).
 *
 * Twenty-one of them exist across three enums reached today by three screens with three query shapes; an
 * entry is what makes "everything" one picker instead of three.
 */
data class MetricEntry(
    val key: MetricKey,
    val group: MetricGroup,
    /**
     * The series' name as a string resource, or null when the domain already names it ([labelText]).
     *
     * Two sources rather than one because a muscle's name is the taxonomy's own (`MuscleGroup.label`), which
     * the soreness picker, the diary and the session rows all read — inventing twenty string resources to say
     * "Quads" a second time is how a vocabulary forks. Every entry states exactly one of the two, which
     * `MetricRegistryTest` asserts.
     */
    @StringRes val labelRes: Int? = null,
    val unit: MetricUnit,
    /** Bars for count-like series, a line for continuous ones (ROADMAP N38). */
    val isBars: Boolean,
    /** False where less is better: assistance (ROADMAP N17) and joint pain. */
    val higherIsBetter: Boolean = true,
    /** Whether the axis is anchored at zero, which is a property of the metric (ROADMAP N38). */
    val fromZero: Boolean = false,
    /**
     * An axis this metric never narrows below.
     *
     * A rating is the case that needs it: the scale is definitionally 1–10, so fitting the axis to the data
     * turns a 0.2 wobble into a full-height cliff — the reading looks catastrophic and is not. A quantity
     * needs the opposite treatment and gets it from [fromZero]. The bounds live here, beside the metric they
     * describe, rather than in the chart, which deliberately does not choose its own axis.
     *
     * The axis still *widens* to include a target outside the range: a target of 12 is a claim the user made
     * and it must be visible, even where the scale says it should not exist.
     */
    val fixedRange: ClosedRange<Double>? = null,
    /** True when the series means nothing until a lift is chosen. */
    val needsExercise: Boolean = false,
    /**
     * True when this series reads a *head* as one number rather than only the row that was chosen
     * (ROADMAP N97).
     *
     * The decision is per metric — see [ExerciseTrendMetric.acceptsHead] — and it bounds the read-view
     * exception N95's rule gets: a head may be *chosen* here, but only the metrics that answer true actually
     * read its family.
     */
    val acceptsHead: Boolean = false,
    /** A label the domain already carries: a muscle group's own name (ROADMAP N118). */
    val labelText: String? = null,
)

/** The series' own name, from whichever of the two sources its entry states. */
@Composable
fun MetricEntry.label(): String {
    labelText?.let { return it }
    val res = requireNotNull(labelRes) { "metric ${key.id} states no label" }
    return stringResource(res)
}

/**
 * A reading in its display unit, with the unit named where it is a weight (B500).
 *
 * The Settings weight unit says it is used wherever a weight is shown, and units are presentational;
 * a bare `75` beside a Weight average was therefore both in the wrong unit and unreadable as one. The
 * other units are left as they were: this rule is about the weight unit, whose two values are bare
 * numbers.
 */
@Composable
internal fun MetricEntry.valueText(value: Double): String {
    val formatted = unit.format(value)
    return if (unit.isMass) {
        stringResource(R.string.weight_value, formatted, stringResource(unit.labelRes))
    } else {
        formatted
    }
}

/**
 * Every series, in one place (ROADMAP N35).
 *
 * A registry rather than a fourth enum: these entries describe *how to show* a series, which is a
 * different question from what a metric means, and the answering of it is what the chart, the picker, the
 * axis and the readings list all need.
 */
object MetricRegistry {

    val entries: List<MetricEntry> = buildList {
        TrendMetric.entries.forEach { add(workoutEntry(it)) }
        ExerciseTrendMetric.entries.forEach { add(exerciseEntry(it)) }
        add(
            MetricEntry(
                key = MetricKey.Body(BodyMetric.WEIGHT),
                group = MetricGroup.BODY,
                labelRes = R.string.measurements_weight,
                unit = MetricUnit.KILOGRAMS,
                isBars = false,
            ),
        )
        add(
            MetricEntry(
                key = MetricKey.Body(BodyMetric.BODY_FAT),
                group = MetricGroup.BODY,
                labelRes = R.string.measurements_body_fat,
                unit = MetricUnit.PERCENT,
                isBars = false,
            ),
        )
        add(
            MetricEntry(
                key = MetricKey.Body(BodyMetric.MUSCLE),
                group = MetricGroup.BODY,
                labelRes = R.string.measurements_muscle,
                unit = MetricUnit.PERCENT,
                isBars = false,
            ),
        )
        // N265: the two percentages read as the mass they describe. Derived in the series rather than stored,
        // so every reader — chart, average, trend, goal — reads the rows the entry states, and a backup has
        // nothing extra to carry.
        add(
            MetricEntry(
                key = MetricKey.Body(BodyMetric.FAT_MASS),
                group = MetricGroup.BODY,
                labelRes = R.string.measurements_fat_mass,
                unit = MetricUnit.KILOGRAMS,
                isBars = false,
            ),
        )
        add(
            MetricEntry(
                key = MetricKey.Body(BodyMetric.MUSCLE_MASS),
                group = MetricGroup.BODY,
                labelRes = R.string.measurements_muscle_mass,
                unit = MetricUnit.KILOGRAMS,
                isBars = false,
            ),
        )
        // N287: the remainder is a series of its own, derived from the same two stored numbers.
        add(
            MetricEntry(
                key = MetricKey.Body(BodyMetric.LEAN_MASS),
                group = MetricGroup.BODY,
                labelRes = R.string.measurements_lean_mass,
                unit = MetricUnit.KILOGRAMS,
                isBars = false,
            ),
        )
        TapeSite.entries.forEach { add(tapeEntry(it)) }
        SORE_MUSCLE_GROUPS.forEach { add(sorenessEntry(it)) }
        // N130: one series per joint *site*, so the picker offers "Left knee" beside "Right knee" rather
        // than an average that is about neither — at both levels the ratings are recorded at, because the
        // average dropped the dimension in both. The workout pair reads a session's ratings for the lift
        // chosen; the exercise pair reads that lift's own (N17).
        JOINT_SITES.forEach { (joint, side) ->
            add(jointPainEntry(joint, side))
            add(exerciseJointPainEntry(joint, side))
        }
    }

    /** The entry for a key. Every key has one, which a test asserts in both directions. */
    fun entryFor(key: MetricKey, weightUnit: WeightUnit = WeightUnit.KILOGRAMS): MetricEntry =
        entries.first { it.key == key }.withUnit(weightUnit)

    /**
     * The app unit reaches every stored mass, not only an exercise's load (B500, amending N295).
     *
     * Body weight, fat mass, muscle mass and lean mass are grams too; the Settings copy promises the
     * unit is used wherever a weight is shown. The entry is still the one display path, so the chart,
     * average, readings, goal and rate all change together.
     */
    private fun MetricEntry.withUnit(weightUnit: WeightUnit): MetricEntry =
        if (unit == MetricUnit.KILOGRAMS) {
            copy(unit = if (weightUnit == WeightUnit.POUNDS) MetricUnit.POUNDS else MetricUnit.KILOGRAMS)
        } else {
            this
        }

    /**
     * The entry with this [MetricKey.id], or null.
     *
     * Null rather than a default, because the caller is usually reading a stored preference: an id from a
     * build that had a series this one does not should leave the screen on its default rather than silently
     * showing a different metric than the one that was chosen.
     */
    fun byId(id: String?): MetricEntry? = entries.firstOrNull { it.key.id == id }
}

private fun workoutEntry(metric: TrendMetric): MetricEntry {
    // RPE is still the 1–10 effort scale (N6); the three ratings are four levels now (N381).
    val unit = if (metric == TrendMetric.RPE) MetricUnit.RATING else MetricUnit.LEVEL
    return MetricEntry(
        key = MetricKey.Workout(metric),
        group = MetricGroup.WORKOUT,
        labelRes = when (metric) {
            TrendMetric.RPE -> R.string.trends_metric_rpe
            TrendMetric.MUSCLE_FEEL -> R.string.trends_metric_muscle
            TrendMetric.JOINT_PAIN -> R.string.trends_metric_joint
        },
        unit = unit,
        isBars = false,
        // A rating is a position on a known scale, so the axis keeps the scale's ends (ROADMAP N39).
        fixedRange = scaleOf(unit),
        // Pain is the one workout rating where more is worse.
        higherIsBetter = metric != TrendMetric.JOINT_PAIN,
    )
}

private fun exerciseEntry(metric: ExerciseTrendMetric): MetricEntry {
    val unit = when (metric) {
        ExerciseTrendMetric.TOTAL_REPS -> MetricUnit.REPS
        ExerciseTrendMetric.RPE -> MetricUnit.RATING
        ExerciseTrendMetric.MUSCLE_FEEL,
        ExerciseTrendMetric.JOINT_PAIN,
        -> MetricUnit.LEVEL

        else -> MetricUnit.KILOGRAMS
    }
    // Counting is what bars are for: a volume or a rep count is a quantity, not a position on a scale.
    // Stated once, because the axis rule below is derived from it rather than restated beside it.
    val bars = metric == ExerciseTrendMetric.VOLUME || metric == ExerciseTrendMetric.TOTAL_REPS
    return MetricEntry(
        key = MetricKey.Exercise(metric),
        group = MetricGroup.EXERCISE,
        labelRes = metric.labelRes(),
        unit = unit,
        isBars = bars,
        // A rating keeps the scale's ends; a load does not have ends to keep (ROADMAP N39).
        fixedRange = scaleOf(unit),
        // The direction the app already knows (ROADMAP N17), plus pain, which works the same way.
        higherIsBetter = metric.higherIsBetter,
        // A **bar** starts at zero, because its length is the quantity and a truncated baseline would
        // misstate the magnitude while looking zero-based. A **line** follows its readings (N38, amended by
        // N382): a lifter's 100→107 kg needed the whole figure, and anchoring it at zero drew it as a flat
        // line across a tenth of the height. The axis labels state the values, which is what keeps a fitted
        // line from exaggerating anything, and it is the same treatment the body weight chart already gave a
        // line — the zero rule was about bars and had been inherited by the lines beside them.
        fromZero = bars,
        needsExercise = true,
        acceptsHead = metric.acceptsHead(),
    )
}

/**
 * Whether this metric reads a *head* as one number (ROADMAP N97).
 *
 * Per metric rather than blanket, because the metrics do not agree about what merging means. Volume, reps
 * and the three ratings are sums or averages that mean the same thing over a family. A **heaviest set** or an
 * **estimated 1RM** merged across a speed day and a competition single reads as a decline that never
 * happened, which is the number a lifter is most likely to misread.
 *
 * **Assistance does not take a head at all**, which is narrower than "only where every row under the head
 * carries it": whether a family is uniformly assisted is a fact about its *sets*, and the picker decides
 * this before any set is read. A series that quietly counted a free-weight set as zero assistance would be
 * worse than the number not being offered.
 */
private fun ExerciseTrendMetric.acceptsHead(): Boolean = when (this) {
    ExerciseTrendMetric.VOLUME,
    ExerciseTrendMetric.TOTAL_REPS,
    ExerciseTrendMetric.RPE,
    ExerciseTrendMetric.MUSCLE_FEEL,
    ExerciseTrendMetric.JOINT_PAIN,
    -> true

    ExerciseTrendMetric.HEAVIEST_SET,
    ExerciseTrendMetric.ESTIMATED_1RM,
    ExerciseTrendMetric.ASSISTANCE,
    -> false
}

/**
 * One muscle's soreness (ROADMAP N118).
 *
 * A rating on the same fixed scale as the workout's own effort and joint pain, and **more is worse** like
 * pain — the one thing that differs from a weight or a tape site. The label is the taxonomy's, so the picker
 * says "Quads" with the same word the diary and the session rows use — and the series sit in a group of
 * their own (B137), because that shared word is also the tape site *Chest*.
 */
private fun sorenessEntry(muscle: MuscleGroup) = MetricEntry(
    key = MetricKey.Soreness(muscle),
    group = MetricGroup.SORENESS,
    labelText = muscle.label,
    unit = MetricUnit.LEVEL,
    isBars = false,
    higherIsBetter = false,
    fixedRange = LEVEL_SCALE,
)

private fun tapeEntry(site: TapeSite) = MetricEntry(
    key = MetricKey.Tape(site),
    group = MetricGroup.BODY,
    labelRes = tapeLabel(site),
    unit = MetricUnit.CENTIMETRES,
    isBars = false,
)

/**
 * One joint site's pain (ROADMAP N130).
 *
 * The label is the taxonomy's, through the same [jointSiteLabel] the picker and the rating rows use, so
 * the chart says "Left knee" with the words the body does — and a central joint says "Neck" rather than
 * "Centre neck". **More is worse**, like the overall joint-pain series and for the same reason, and a
 * rating keeps the scale's ends (N39).
 */
private fun jointPainEntry(joint: Joint, side: Side) = MetricEntry(
    key = MetricKey.JointSite(joint, side),
    group = MetricGroup.WORKOUT,
    labelText = jointSiteLabel(joint, side),
    unit = MetricUnit.LEVEL,
    isBars = false,
    higherIsBetter = false,
    fixedRange = LEVEL_SCALE,
)

/**
 * One joint site's pain for one lift (ROADMAP N130).
 *
 * Everything [jointPainEntry] says holds here too — the taxonomy's own label, more is worse, the fixed
 * 1–10 axis — plus the two the exercise group adds: it means nothing until a lift is chosen, and a **head**
 * reads its whole family, which is what [ExerciseTrendMetric.JOINT_PAIN] already does for the averaged
 * version.
 */
private fun exerciseJointPainEntry(joint: Joint, side: Side) = MetricEntry(
    key = MetricKey.ExerciseJointSite(joint, side),
    group = MetricGroup.EXERCISE,
    labelText = jointSiteLabel(joint, side),
    unit = MetricUnit.LEVEL,
    isBars = false,
    higherIsBetter = false,
    fixedRange = LEVEL_SCALE,
    needsExercise = true,
    acceptsHead = true,
)

private fun tapeLabel(site: TapeSite): Int = when (site) {
    TapeSite.NECK -> R.string.measurements_neck
    TapeSite.CHEST -> R.string.measurements_chest
    TapeSite.WAIST -> R.string.measurements_waist
    TapeSite.HIPS -> R.string.measurements_hips
    TapeSite.UPPER_ARM -> R.string.measurements_upper_arm
    TapeSite.THIGH -> R.string.measurements_thigh
    TapeSite.CALF -> R.string.measurements_calf
}

private fun ExerciseTrendMetric.labelRes(): Int = when (this) {
    ExerciseTrendMetric.HEAVIEST_SET -> R.string.exercise_trend_heaviest
    ExerciseTrendMetric.ESTIMATED_1RM -> R.string.exercise_trend_one_rep_max
    ExerciseTrendMetric.VOLUME -> R.string.exercise_trend_volume
    ExerciseTrendMetric.TOTAL_REPS -> R.string.exercise_trend_reps
    ExerciseTrendMetric.ASSISTANCE -> R.string.exercise_trend_assistance
    ExerciseTrendMetric.RPE -> R.string.trends_metric_rpe
    ExerciseTrendMetric.MUSCLE_FEEL -> R.string.trends_metric_muscle
    ExerciseTrendMetric.JOINT_PAIN -> R.string.trends_metric_joint
}

/** Stored units per displayed unit: grams, millimetres, tenths of a percent, half-points of RPE. */
private const val GRAMS_PER_KILOGRAM = 1000.0
private const val GRAMS_PER_POUND = 453.59237
private const val MILLIMETRES_PER_CENTIMETRE = 10.0
private const val TENTHS_PER_PERCENT = 10.0

/**
 * The 1–10 effort scale RPE is recorded on, in points (ROADMAP N6).
 *
 * The three ratings no longer share it: they are four levels (N381), and [LEVEL_SCALE] is their axis.
 * Derived from [Rpe]'s own bounds so the axis RPE is drawn on cannot drift from the scale its editor
 * enforces.
 */
private val RPE_SCALE =
    (Rpe.MIN_HALVES.toDouble() / Rpe.HALVES_PER_POINT)..(Rpe.MAX_HALVES.toDouble() / Rpe.HALVES_PER_POINT)

/**
 * The axis a level series keeps, from the lowest level's rank to the highest (ROADMAP N381).
 *
 * A rating is a position on a known scale, so the axis keeps both ends (N39): fitting it to the data
 * would draw a one-level wobble as a full-height cliff. Derived from the enum rather than written as
 * `0.0..3.0`, so adding a level widens this axis instead of editing a second copy of the scale.
 */
private val LEVEL_SCALE =
    Level.entries.first().rank.toDouble()..Level.entries.last().rank.toDouble()

/** The fixed axis for whichever scale [unit] is measured on, or null for a quantity (ROADMAP N39). */
private fun scaleOf(unit: MetricUnit): ClosedRange<Double>? = when (unit) {
    MetricUnit.RATING -> RPE_SCALE
    MetricUnit.LEVEL -> LEVEL_SCALE
    else -> null
}
