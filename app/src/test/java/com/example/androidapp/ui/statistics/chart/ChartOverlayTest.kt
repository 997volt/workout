package com.example.androidapp.ui.statistics.chart

import com.example.androidapp.domain.model.ExerciseTrendMetric
import com.example.androidapp.domain.model.PlanTarget
import com.example.androidapp.ui.statistics.DAYS
import com.example.androidapp.ui.statistics.MetricKey
import com.example.androidapp.ui.statistics.MetricReading
import com.example.androidapp.ui.statistics.MetricRegistry
import com.example.androidapp.ui.statistics.MetricSeries
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.Duration
import java.time.Instant

/**
 * What the figure is given to draw: the axis and the plan lines (ROADMAP N38, N39, N382).
 *
 * The register for B498's report — "Heaviest set" drew a lifter's progress as a flat line across a tenth of
 * the figure, with a stack of horizontal plan lines over it. Both halves are pinned here: a **line** follows
 * its readings, a **bar** still starts at zero, and plans that ask for the same weight are one line.
 */
class ChartOverlayTest {

    private val start = Instant.parse("2026-09-01T08:00:00Z")

    private fun series(metric: ExerciseTrendMetric, values: List<Double>) = MetricSeries(
        key = MetricKey.Exercise(metric),
        readings = values.mapIndexed { index, value ->
            MetricReading(start.plus(Duration.ofDays(index * 3L)), value)
        },
    )

    private fun plan(name: String, weight: Long?) = PlanTarget(
        templateId = name,
        templateName = name,
        weightGrams = weight,
        reps = 5,
        assistanceGrams = null,
        rpeHalves = null,
    )

    private fun overlay(
        metric: ExerciseTrendMetric,
        values: List<Double>,
        plans: List<PlanTarget> = emptyList(),
    ) = chartOverlay(
        series = series(metric, values),
        metric = MetricRegistry.entryFor(MetricKey.Exercise(metric)),
        goalPeriods = emptyList(),
        planTargets = plans,
        period = DAYS,
    )

    @Test
    fun aHeaviestSetLine_fillsTheFigure_ratherThanSittingOnAZeroBaseline() {
        // 100 → 107.5 kg. Anchored at zero the whole series was a band across the top tenth of the figure,
        // which is what the report described as the chart being smaller than it should be.
        val axis = overlay(ExerciseTrendMetric.HEAVIEST_SET, listOf(100_000.0, 107_500.0)).axis

        assertThat(axis.min).isGreaterThan(90_000.0)
        assertThat(axis.max).isLessThan(120_000.0)
        // The readings take most of the height instead of a sliver of it.
        val span = axis.max - axis.min
        assertThat((107_500.0 - 100_000.0) / span).isGreaterThan(0.5)
    }

    @Test
    fun aVolumeBarChart_stillStartsAtZero() {
        // The other half of the rule: a bar's length is the quantity, so its baseline cannot move.
        val axis = overlay(ExerciseTrendMetric.VOLUME, listOf(9_600_000.0, 10_400_000.0)).axis

        assertThat(axis.min).isEqualTo(0.0)
    }

    @Test
    fun plansThatAskForTheSameWeight_areOneLine_namedTogether() {
        // Three templates, two levels: two lines, and the shared level names both plans.
        val drawn = overlay(
            ExerciseTrendMetric.HEAVIEST_SET,
            listOf(100_000.0, 102_500.0),
            plans = listOf(plan("Push day", 105_000L), plan("Upper A", 105_000L), plan("Heavy day", 85_000L)),
        )

        assertThat(drawn.goals).hasSize(2)
        assertThat(drawn.planLevels).hasSize(2)
        assertThat(drawn.planLevels.first { it.second == 105_000.0 }.first)
            .containsExactly("Push day", "Upper A")
    }
}
