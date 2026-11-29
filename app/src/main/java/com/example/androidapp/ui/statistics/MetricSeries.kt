package com.example.androidapp.ui.statistics

import com.example.androidapp.domain.model.BodyMeasurement
import com.example.androidapp.domain.model.ExerciseTrendPoint
import com.example.androidapp.domain.model.TrendPoint
import com.example.androidapp.domain.model.at
import com.example.androidapp.domain.model.jointPainAt
import com.example.androidapp.domain.model.statedWeightGrams
import java.time.Instant

/**
 * One point of a series: when it was, and what the metric was then (ROADMAP N35).
 *
 * [value] is null where the moment belongs to this series and states nothing about it — a session that rated
 * no RPE, a daily entry that did not mention this muscle — and that null is kept rather than dropped. It is the
 * difference between "you did not measure this then" and "there was no then": N37 breaks the line at a missing
 * reading instead of spanning it, and a series that quietly closed its own gaps could not.
 *
 * **A moment that is not of this series at all is not a reading** (B221): a tape entry is not a weigh-in and a
 * daily entry that left the weight blank is not one either, so a body metric's series holds only the entries
 * that state it, and its line runs between them rather than stopping at every day something else was recorded.
 */
data class MetricReading(val at: Instant, val value: Double?)

/** A whole series, oldest first — the order the chart, the average and the moving average all want. */
data class MetricSeries(
    val key: MetricKey,
    val readings: List<MetricReading>,
)

/**
 * The readings from [startedAt] on, or this series when the goal's beginning is unknown (ROADMAP N137).
 *
 * A weight goal is a **period**, not a single number, and a reading from before its boundary is about another
 * body — or another goal. A fit that took them in let a lifter holding 90 ±1 be told to eat more than 1,500 kcal
 * more because of the bodyweight they had before the goal; the history already reads one period at a time
 * ([weightGoalOutcomes]), and the live verdict is about the goal in force. A null start is the undated first
 * period, whose beginning the app cannot know, so it keeps every reading rather than inventing a boundary.
 */
fun MetricSeries.from(startedAt: Instant?): MetricSeries =
    copy(readings = readings.within(startedAt, until = null))

/** The readings inside [from] (inclusive) to [until] (exclusive), each null meaning unbounded (ROADMAP N137). */
internal fun List<MetricReading>.within(from: Instant?, until: Instant?): List<MetricReading> =
    filter { reading ->
        (from == null || !reading.at.isBefore(from)) && (until == null || reading.at.isBefore(until))
    }

/**
 * The readings for one metric (ROADMAP N35).
 *
 * Pure, and takes every source rather than a repository, for two reasons: the twenty-one series come from
 * three different queries, and a function that had to be handed a database to be tested would be tested
 * less. A metric whose source is not supplied simply has no readings, which is a truthful answer for a
 * screen that has just opened.
 *
 * Sorted here rather than trusted from the caller: measurements arrive newest-first because that is how a
 * list reads, and the training series arrive oldest-first because that is how a chart reads. One of them
 * would have been wrong.
 */
fun metricSeries(
    key: MetricKey,
    workouts: List<TrendPoint> = emptyList(),
    exercises: List<ExerciseTrendPoint> = emptyList(),
    measurements: List<BodyMeasurement> = emptyList(),
): MetricSeries = MetricSeries(
    key = key,
    readings = when (key) {
        is MetricKey.Workout -> workouts.map { MetricReading(it.startedAt, key.metric.valueOf(it)) }
        is MetricKey.Exercise -> exercises.map { MetricReading(it.startedAt, key.metric.valueOf(it)) }
        // B221: only the entries that **state** this body metric are moments of its series. A tape entry never
        // states a weight, and a daily entry may leave it blank (N113); neither is a weigh-in, so neither is a
        // point the line stops at — it runs between the readings that exist, which is what the chart already
        // does for a day with no entry at all.
        is MetricKey.Body -> measurements.mapNotNull { measurement ->
            bodyValue(key.metric, measurement)?.let { value -> MetricReading(measurement.measuredAt, value) }
        }
        is MetricKey.Tape -> measurements.map { MetricReading(it.measuredAt, it.at(key.site)?.toDouble()) }
        // N118: the daily record's own list. A day that does not state this muscle is a null reading — the
        // gap the tape sites already leave — because a zero would claim a lifter was not sore on a day they
        // simply did not answer. The value is the level's **rank** (N381), the position the chart draws.
        is MetricKey.Soreness -> measurements.map {
            MetricReading(
                it.measuredAt,
                it.soreMuscles.firstOrNull { sore -> sore.muscle == key.muscle }?.severity?.rank?.toDouble(),
            )
        }
        // N130: the dimension the average drops. Null where the session did not name *this* site, which is
        // the difference between "the left knee was fine that day" and "nobody said" — the same gap the
        // tape sites and the sore list leave.
        is MetricKey.JointSite -> workouts.map {
            MetricReading(it.startedAt, it.jointPainAt(key.joint, key.side))
        }
        // N130's per-lift half: the same site, read off the chosen exercise's own points (N17) instead of
        // the session's. A site this lift did not name is a gap, for the reason the workout-level one is.
        is MetricKey.ExerciseJointSite -> exercises.map {
            MetricReading(it.startedAt, it.jointPainAt(key.joint, key.side))
        }
    }.sortedBy { it.at },
)

/** What a body metric reads from an entry, in the units the registry formats (ROADMAP N32, N113, N265). */
private fun bodyValue(metric: BodyMetric, measurement: BodyMeasurement): Double? = when (metric) {
    // A daily entry may state no weight at all (N113), and a tape entry never does: null here means the entry
    // is not a moment of this series, so [metricSeries] leaves it out rather than breaking the line on it. A
    // stored zero is not a weight either (B336), which is what [statedWeightGrams] answers.
    BodyMetric.WEIGHT -> measurement.statedWeightGrams?.toDouble()
    BodyMetric.BODY_FAT -> measurement.bodyFatTenths?.toDouble()
    BodyMetric.MUSCLE -> measurement.muscleTenths?.toDouble()
    // N265: a derived metric is **the lifter's own arithmetic restated**, never a new measurement — the
    // percentage the day states, applied to the weight it states beside it. Nothing is stored for it, so nothing
    // can disagree with the row it came from.
    BodyMetric.FAT_MASS -> massFrom(measurement.statedWeightGrams, measurement.bodyFatTenths)
    BodyMetric.MUSCLE_MASS -> massFrom(measurement.statedWeightGrams, measurement.muscleTenths)
    BodyMetric.LEAN_MASS -> leanMassFrom(measurement.statedWeightGrams, measurement.bodyFatTenths)
}

/** Weight minus the fat mass it states, in grams; null when either half is missing (N287). */
private fun leanMassFrom(statedWeightGrams: Long?, fatTenths: Int?): Double? {
    val fat = massFrom(statedWeightGrams, fatTenths) ?: return null
    return requireNotNull(statedWeightGrams) - fat
}

/**
 * Grams of the body a stored percentage covers, or null when the day did not state both halves (N265).
 *
 * The percentages are in tenths, so a hundred percent is [TENTHS_PER_WHOLE] of them: the weight in grams times
 * the tenths over that is grams of the tissue, which is the unit every other mass in the app is stored in. The
 * weight arrives already filtered to a stated one (B336), so a zero cannot derive a zero.
 */
private fun massFrom(statedWeightGrams: Long?, tenths: Int?): Double? =
    tenths?.let { percentage ->
        statedWeightGrams?.let { grams -> grams.toDouble() * percentage / TENTHS_PER_WHOLE }
    }

/** A hundred percent, in the tenths a body-fat or muscle reading is stored in (N265). */
private const val TENTHS_PER_WHOLE = 1_000.0
