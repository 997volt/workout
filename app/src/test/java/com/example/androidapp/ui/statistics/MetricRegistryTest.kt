package com.example.androidapp.ui.statistics

import com.example.androidapp.domain.WeightUnit
import com.example.androidapp.domain.model.ExerciseTrendMetric
import com.example.androidapp.domain.model.JOINT_SITES
import com.example.androidapp.domain.model.Joint
import com.example.androidapp.domain.model.Level
import com.example.androidapp.domain.model.SORE_MUSCLE_GROUPS
import com.example.androidapp.domain.model.Side
import com.example.androidapp.domain.model.TapeSite
import com.example.androidapp.domain.model.TrendMetric
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/**
 * The registry covers every series, and says the truth about each (ROADMAP N35).
 *
 * The coverage assertions matter more than they look: the whole point of the registry is that "everything"
 * is one picker, and a series missing from it is a series the screen silently cannot show — the kind of gap
 * nobody reports because nothing looks broken.
 */
class MetricRegistryTest {

    private val entries = MetricRegistry.entries

    @Test
    fun everySeriesIsRegistered_andNothingElse() {
        TrendMetric.entries.forEach { metric ->
            assertWithMessage("the workout series are all here")
                .that(entries.count { it.key == MetricKey.Workout(metric) })
                .isEqualTo(1)
        }
        ExerciseTrendMetric.entries.forEach { metric ->
            assertWithMessage("and so are the exercise ones")
                .that(entries.count { it.key == MetricKey.Exercise(metric) })
                .isEqualTo(1)
        }
        BodyMetric.entries.forEach { metric ->
            assertThat(entries.count { it.key == MetricKey.Body(metric) }).isEqualTo(1)
        }
        TapeSite.entries.forEach { site ->
            assertWithMessage("every tape site is a series").that(entries.count { it.key == MetricKey.Tape(site) })
                .isEqualTo(1)
        }
        SORE_MUSCLE_GROUPS.forEach { muscle ->
            assertWithMessage("every muscle a lifter can be sore in is a series (N118)")
                .that(entries.count { it.key == MetricKey.Soreness(muscle) })
                .isEqualTo(1)
        }
        JOINT_SITES.forEach { (joint, side) ->
            assertWithMessage("every joint site a rating can name is a series (N130)")
                .that(entries.count { it.key == MetricKey.JointSite(joint, side) })
                .isEqualTo(1)
            assertWithMessage("at the per-lift level too (N130), or the dimension is half-dropped")
                .that(entries.count { it.key == MetricKey.ExerciseJointSite(joint, side) })
                .isEqualTo(1)
        }

        // Three ratings, eight exercise metrics, six body metrics — three stored and three derived (N265/N287) —
        // seven tape sites, one soreness series per selectable muscle (N118), and a joint-pain series per site
        // a rating may name (N130) — the site being the joint *and* the side, at both of the levels ratings
        // live at.
        assertThat(entries.size).isEqualTo(24 + SORE_MUSCLE_GROUPS.size + JOINT_SITES.size * 2)
    }

    @Test
    fun everyMass_followsTheAppUnit() {
        // B500, amending N295: body weight, body composition and loads are all grams shown through the
        // Settings unit, so a lifter who chose pounds does not see a 75 kg weigh-in beside a 352.7 lb set.
        val masses = listOf(
            MetricKey.Body(BodyMetric.WEIGHT),
            MetricKey.Body(BodyMetric.FAT_MASS),
            MetricKey.Body(BodyMetric.MUSCLE_MASS),
            MetricKey.Body(BodyMetric.LEAN_MASS),
            MetricKey.Exercise(ExerciseTrendMetric.HEAVIEST_SET),
        )
        masses.forEach { key ->
            assertWithMessage("$key is a mass")
                .that(MetricRegistry.entryFor(key, WeightUnit.POUNDS).unit)
                .isEqualTo(MetricUnit.POUNDS)
        }
        assertThat(MetricRegistry.entryFor(MetricKey.Body(BodyMetric.BODY_FAT), WeightUnit.POUNDS).unit)
            .isEqualTo(MetricUnit.PERCENT)
    }

    @Test
    fun theDerivedMasses_areBodySeriesInGrams() {
        // N265: the derivation lives in the series, so the registry's job is only to say what the answer is — a
        // body metric, and a mass the kilogram unit formats like a weight rather than a percentage.
        listOf(BodyMetric.FAT_MASS, BodyMetric.MUSCLE_MASS, BodyMetric.LEAN_MASS).forEach { metric ->
            val entry = MetricRegistry.entryFor(MetricKey.Body(metric))

            assertWithMessage("$metric describes the body").that(entry.group).isEqualTo(MetricGroup.BODY)
            assertWithMessage("$metric is a mass").that(entry.unit).isEqualTo(MetricUnit.KILOGRAMS)
        }
    }

    @Test
    fun everyEntry_statesExactlyOneLabel() {
        // N118: a label comes from the taxonomy for a sore muscle — the word the diary and the session rows
        // already use — and from a string resource for every other series. "Both" or "neither" would be a
        // metric whose name is a coin toss, so the two sources are exclusive and one of them is always there.
        entries.forEach { entry ->
            assertWithMessage("${entry.key.id} states one label, not two and not none")
                .that((entry.labelRes != null) != (entry.labelText != null))
                .isTrue()
        }
    }

    @Test
    fun everyIdIsUnique_andRoundTripsThroughTheRegistry() {
        // The ids are what a test tag, a stored preference and the picker all agree on, so a duplicate or a
        // missed round trip would show one metric while claiming another.
        val ids = entries.map { it.key.id }

        assertWithMessage("no two series share an id").that(ids.distinct().size).isEqualTo(ids.size)
        entries.forEach { entry ->
            assertThat(MetricRegistry.byId(entry.key.id)).isEqualTo(entry)
        }
        assertWithMessage("an unknown id is nothing, not a default").that(MetricRegistry.byId("WORKOUT:NOPE")).isNull()
        assertThat(MetricRegistry.byId(null)).isNull()
    }

    @Test
    fun parsingIsTheInverseOfFormatting() {
        // A target is typed in the unit on screen and stored in the unit on disk, so the two have to agree:
        // 80 kilograms is 80000 grams, which is what every other weight in the app is.
        assertThat(MetricUnit.KILOGRAMS.parse("80")).isEqualTo(80_000.0)
        assertThat(MetricUnit.POUNDS.parse("220.5")).isWithin(0.1).of(100_017.117585)
        assertThat(MetricUnit.CENTIMETRES.parse("82.5")).isEqualTo(825.0)
        assertThat(MetricUnit.PERCENT.parse("18")).isEqualTo(180.0)
        assertThat(MetricUnit.RATING.parse("7.5")).isEqualTo(7.5)
        assertThat(MetricUnit.REPS.parse("5")).isEqualTo(5.0)
    }

    @Test
    fun everyUnit_roundTripsWhatItFormats() {
        // B270: the rating unit parsed into halves and formatted points, so the two never agreed. A unit is
        // one scale, and the assertion is the pair rather than one direction of it.
        assertThat(MetricUnit.KILOGRAMS.format(MetricUnit.KILOGRAMS.parse("82.5")!!)).isEqualTo("82.5")
        assertThat(MetricUnit.POUNDS.format(MetricUnit.POUNDS.parse("220.5")!!)).isEqualTo("220.5")
        assertThat(MetricUnit.CENTIMETRES.format(MetricUnit.CENTIMETRES.parse("82.5")!!)).isEqualTo("82.5")
        assertThat(MetricUnit.PERCENT.format(MetricUnit.PERCENT.parse("18.3")!!)).isEqualTo("18.3")
        assertThat(MetricUnit.RATING.format(MetricUnit.RATING.parse("7.5")!!)).isEqualTo("7.5")
        assertThat(MetricUnit.REPS.format(MetricUnit.REPS.parse("5")!!)).isEqualTo("5")
    }

    @Test
    fun somethingThatIsNotANumber_parsesToNothing() {
        // Null rather than zero: a typo must not become a target of zero.
        assertThat(MetricUnit.KILOGRAMS.parse("eighty")).isNull()
        assertThat(MetricUnit.KILOGRAMS.parse("")).isNull()
    }

    @Test
    fun aNonFiniteNumber_parsesToNothing() {
        // `toDoubleOrNull` accepts all of these, and a target of NaN reached the axis and turned every
        // coordinate on the chart into NaN — the chart drew nothing and reported no error. `Weight` has
        // guarded against the same thing all along; this is the same guard.
        for (unit in MetricUnit.entries) {
            assertThat(unit.parse("NaN")).isNull()
            assertThat(unit.parse("Infinity")).isNull()
            assertThat(unit.parse("-Infinity")).isNull()
            assertThat(unit.parse("  NaN  ")).isNull()
        }
        // Finite on its own, infinite after the unit conversion: `1e308` is inside a Double, and ×2 or more
        // takes it past the maximum. This is the overflow the guard exists for, and why the check runs
        // *after* the conversion rather than only before it.
        assertThat(MetricUnit.KILOGRAMS.parse("1e308")).isNull()
        assertThat(MetricUnit.CENTIMETRES.parse("1e308")).isNull()
        assertThat(MetricUnit.PERCENT.parse("1e308")).isNull()
        // A rating and a count store what was typed (B270: the rating is a point, not a value doubled into
        // halves), so finite is all that is asked of them.
        assertThat(MetricUnit.RATING.parse("1e308")).isEqualTo(1e308)
        assertThat(MetricUnit.REPS.parse("1e308")).isEqualTo(1e308)
    }

    @Test
    fun aNegativeNumber_parsesToNothing() {
        // No stored measurement in this app is negative — the editor shows assistance as one signed field but
        // stores a magnitude — so a negative target would be a value nothing else can produce.
        assertThat(MetricUnit.KILOGRAMS.parse("-20")).isNull()
        assertThat(MetricUnit.PERCENT.parse("-1")).isNull()
        assertThat(MetricUnit.RATING.parse("-1")).isNull()
    }

    @Test
    fun aRateKeepsItsPrecision_soATrendIsNotPrintedAsZero() {
        // A count is whole, but a *rate* of one need not be: 0.2 reps a week is a real trend, and the reading
        // formatter truncated it to "+0 reps per week" while the line visibly rose.
        assertThat(MetricUnit.REPS.format(42.0)).isEqualTo("42")
        assertThat(MetricUnit.REPS.formatRate(0.2)).isEqualTo("0.2")
        assertThat(MetricUnit.REPS.formatRate(-0.4)).isEqualTo("-0.4")
        assertThat(MetricUnit.REPS.formatRate(2.0)).isEqualTo("2")
        assertThat(MetricUnit.PERCENT.formatRate(0.5)).isEqualTo("0.5")
        assertThat(MetricUnit.CENTIMETRES.formatRate(1.5)).isEqualTo("1.5")
        // The units that are already fractional in display keep their own formatter.
        assertThat(MetricUnit.KILOGRAMS.formatRate(2500.0)).isEqualTo("2.5")
        // A rating is a point on the 1–10 scale in its rate too (B270): the series is in points, so a
        // slope of 0.5 a week is "0.5", not the half of it.
        assertThat(MetricUnit.RATING.formatRate(0.5)).isEqualTo("0.5")
        assertThat(MetricUnit.RATING.formatRate(-1.0)).isEqualTo("-1")
    }

    @Test
    fun everyUnitSaysWhatItIs() {
        // A rate without a unit is an ambiguous number, which is how "−0.483 per week" shipped: the slope was
        // formatted correctly and the thing it was a slope *of* was missing.
        MetricUnit.entries.forEach { unit ->
            assertWithMessage("$unit has no label").that(unit.labelRes != 0).isTrue()
        }
        assertThat(MetricUnit.entries.map { it.labelRes }.distinct().size).isEqualTo(MetricUnit.entries.size)
    }

    @Test
    fun everyEntryCanBeFoundByItsKey() {
        entries.forEach { entry ->
            assertThat(MetricRegistry.entryFor(entry.key)).isEqualTo(entry)
        }
    }

    @Test
    fun withinAGroup_theLabelsAreDistinct() {
        // The three rating strings are shared on purpose — RPE means the same thing at both levels — so
        // the invariant is per group, which is how the picker shows them. A label is compared by its
        // **source** (N118): a muscle's name is the taxonomy's word, and a string resource is the other kind,
        // so `res:2131099` and "Quads" can never collide while two nulls would look alike. A source
        // comparison cannot see two sources rendering one word — that is `MetricLabelRenderTest` (B137).
        MetricGroup.entries.forEach { group ->
            val labels = entries.filter { it.group == group }
                .map { it.labelText ?: "res:${it.labelRes}" }
            assertWithMessage("two series in $group share a label, so one of them is unreadable")
                .that(labels.distinct().size)
                .isEqualTo(labels.size)
        }
    }

    @Test
    fun aJointSiteSeries_isNamedTheWayTheBodySaysIt() {
        // ROADMAP N130: the label is the taxonomy's, through the same `jointSiteLabel` the rating rows
        // use, so the chart and the picker cannot drift into two names for one knee — and a central joint
        // says "Neck" rather than a "Centre neck" nobody says (N63).
        assertThat(MetricRegistry.entryFor(MetricKey.JointSite(Joint.KNEE, Side.LEFT)).labelText)
            .isEqualTo("Left knee")
        assertThat(MetricRegistry.entryFor(MetricKey.JointSite(Joint.SHOULDER, Side.RIGHT)).labelText)
            .isEqualTo("Right shoulder")
        assertThat(MetricRegistry.entryFor(MetricKey.JointSite(Joint.NECK, Side.CENTRE)).labelText)
            .isEqualTo("Neck")
    }

    @Test
    fun onlyAssistanceAndPain_areBetterWhenLower() {
        val lower = entries.filterNot { it.higherIsBetter }.map { it.key }.toSet()

        // Soreness joins them (N118): more of it is worse, which is the one thing that differs from every
        // other body series. The set is written out rather than counted, so a metric that quietly flipped
        // would have to be added here on purpose.
        // Every per-site joint series joins them (N130): each reads the same rating the overall one does,
        // so each points the same way, and a metric that quietly flipped would have to be added here on
        // purpose. Both levels, because both are offered.
        assertWithMessage("assistance, joint pain and soreness are where less is better").that(lower).isEqualTo(
            setOf(
                MetricKey.Exercise(ExerciseTrendMetric.ASSISTANCE),
                MetricKey.Workout(TrendMetric.JOINT_PAIN),
                MetricKey.Exercise(ExerciseTrendMetric.JOINT_PAIN),
            ) + SORE_MUSCLE_GROUPS.map { MetricKey.Soreness(it) }.toSet() +
                JOINT_SITES.map { (joint, side) -> MetricKey.JointSite(joint, side) }.toSet() +
                JOINT_SITES.map { (joint, side) -> MetricKey.ExerciseJointSite(joint, side) }.toSet()
        )
    }

    @Test
    fun countLikeSeriesAreBars_andTheRestAreLines() {
        val bars = entries.filter { it.isBars }.map { it.key }.toSet()

        assertWithMessage("a quantity is bars; a position on a scale is a line").that(bars).isEqualTo(
            setOf(
                MetricKey.Exercise(ExerciseTrendMetric.VOLUME),
                MetricKey.Exercise(ExerciseTrendMetric.TOTAL_REPS),
            )
        )
    }

    @Test
    fun everyBarSeries_alsoStartsAtZero() {
        // The chart depends on this *combination*: a bar's length is the quantity, so a bar drawn from a
        // truncated baseline would misstate the magnitude while looking zero-based. It holds because the
        // registry derives both from `isBars` (N382), and this asserts the implication rather than the
        // coincidence — one registry edit is all it would take.
        MetricRegistry.entries.filter { it.isBars }.forEach { entry ->
            assertWithMessage("a bar series must be anchored at zero: ${entry.key.id}")
                .that(entry.fromZero)
                .isTrue()
        }
    }

    @Test
    fun aLineFollowsItsReadings_andOnlyBarsStartAtZero() {
        // N382: the zero anchor is the *encoding's*, not a property of being a load. A bar's length is the
        // quantity, so its baseline must be zero; a line is a position, and anchoring one at zero drew a
        // lifter's 100→107 kg as a flat line across a tenth of the figure.
        listOf(
            ExerciseTrendMetric.HEAVIEST_SET,
            ExerciseTrendMetric.ESTIMATED_1RM,
            ExerciseTrendMetric.ASSISTANCE,
            ExerciseTrendMetric.RPE,
        ).forEach { metric ->
            assertWithMessage("$metric is a line, so it follows its readings")
                .that(MetricRegistry.entryFor(MetricKey.Exercise(metric)).fromZero)
                .isFalse()
        }
        assertThat(MetricRegistry.entryFor(MetricKey.Workout(TrendMetric.RPE)).fromZero).isFalse()
        assertThat(MetricRegistry.entryFor(MetricKey.Body(BodyMetric.WEIGHT)).fromZero).isFalse()
    }

    @Test
    fun aLevelReadsAsItsWord_andAMeanStaysANumber() {
        // N388: a reading on a level series is one of the four words, so the figure and the reading list
        // say it rather than its rank. A mean over a session's exercises sits between two words, and
        // rounding it would state a level nobody chose, so it stays a number.
        val unit = MetricRegistry.entryFor(MetricKey.Workout(TrendMetric.MUSCLE_FEEL)).unit

        Level.entries.forEach { level ->
            assertThat(unit.format(level.rank.toDouble())).isEqualTo(level.label)
        }
        assertThat(unit.format(1.5)).isEqualTo("1.5")
        assertThat(unit.formatRate(0.5)).isEqualTo("0.5")
        // The goal editor seeds its field from format, so every word it can show has to parse back.
        Level.entries.forEach { level ->
            assertThat(unit.parse(level.label)).isEqualTo(level.rank.toDouble())
        }
        assertThat(unit.parse("very high")).isEqualTo(Level.VERY_HIGH.rank.toDouble())
        assertThat(unit.parse("1.5")).isEqualTo(1.5)
    }

    @Test
    fun onlyTheExerciseGroupNeedsALiftChosen() {
        entries.forEach { entry ->
            assertWithMessage("${entry.key} chooses for itself whether a lift is needed").that(entry.needsExercise)
                .isEqualTo(entry.group == MetricGroup.EXERCISE)
        }
    }
}
