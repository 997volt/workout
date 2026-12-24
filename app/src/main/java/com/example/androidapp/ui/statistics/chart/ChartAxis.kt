package com.example.androidapp.ui.statistics.chart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.androidapp.R
import com.example.androidapp.ui.components.TestTags

/**
 * How much of the window the inline figure takes (B261, amending N196).
 *
 * The height is the room the screen gives the figure, not something the series decides — and for years that
 * room was a fixed 180 dp, chosen when the card still carried a row of window chips. The chips became one
 * control (N211) and that control moved onto *Expand*'s line (N222), so the figure was the one thing in the
 * card that never grew: a fifth of a phone's screen, for the screen whose subject it is.
 *
 * **The bounds are the point of the fraction, and the lower one is conditional** (B261, B263). Above the ceiling a
 * tall window would turn the inline figure into a second expanded view and leave the page underneath it with
 * nowhere to be read. Below the floor the card would squeeze the dates and the actions — but a floor cannot be
 * honoured on a window that has no room for it: held at 220 dp, the inline figure overtook the expanded one on
 * every window shorter than 400 dp (198 dp at 360 dp), so *Expand* made the figure **smaller**. There the fraction
 * wins and the floor gives way, which is why the floor is a bound on the preferred size rather than on the answer.
 * 30 % is N201's own reasoning applied to the small figure.
 */
internal const val INLINE_CHART_FRACTION = 0.30f

/** The shortest the inline figure is drawn where the window has room for it. */
internal val INLINE_CHART_MIN_HEIGHT = 220.dp

/** The tallest, so a tablet does not get a second expanded view by default. */
internal val INLINE_CHART_MAX_HEIGHT = 340.dp

/**
 * How much of the screen the expanded figure takes (N201).
 *
 * A fraction rather than a height: the point of expanding is to use the room the device has, and a fixed number
 * would be a second, larger sparkline on a small phone and a small figure on a tablet.
 */
internal const val EXPANDED_CHART_FRACTION = 0.55f

/**
 * How much of the expanded figure the inline one may take (B263).
 *
 * The margin is what keeps *Expand* a visible change rather than a tie: on a window where the 220 dp floor would
 * otherwise meet or pass the expanded height, this ratio is the only thing separating the two, so the dialog keeps
 * a fifth of the room to read as the larger view. Above 500 dp the floor never reaches it, so those windows draw
 * exactly the size B261 gave them.
 */
private const val INLINE_OF_EXPANDED = 0.80f

/**
 * The inline figure's height for a window of [windowHeight] (B261).
 *
 * The preferred size is the fraction between its bounds; the answer is that, **capped below the expanded figure**
 * (B263). Every window tall enough for the 220 dp floor to fit under the cap — anything above 500 dp, which is every
 * phone in portrait — is untouched by the cap, and on a shorter one it is what stops *Expand* from shrinking the
 * figure.
 */
internal fun inlineFigureHeight(windowHeight: Dp): Dp {
    val preferred = (windowHeight * INLINE_CHART_FRACTION)
        .coerceIn(INLINE_CHART_MIN_HEIGHT, INLINE_CHART_MAX_HEIGHT)
    return minOf(preferred, expandedFigureHeight(windowHeight) * INLINE_OF_EXPANDED)
}

/**
 * The expanded figure's height for the same window.
 *
 * A function rather than the multiplication at the call site so the two sizes can be compared in one test: the
 * expanded view is the larger of the two on every window the app can be drawn in, which is what makes *Expand*
 * mean something.
 */
internal fun expandedFigureHeight(windowHeight: Dp): Dp = windowHeight * EXPANDED_CHART_FRACTION

/**
 * How much of the window the expanded dialog itself may take (B219).
 *
 * More than the figure's fraction, because the title and the extras are above and below it; the dialog's body
 * scrolls past this rather than clipping, so a short window loses nothing but a swipe.
 */
internal const val EXPANDED_DIALOG_MAX_FRACTION = 0.9f

/** The axis gutter's width, so three numbers do not push the figure off its own card on a small phone. */
private val CHART_AXIS_WIDTH = 52.dp

/**
 * The figure's scale, written against its own top, middle and foot (N196, B259).
 *
 * A column rather than labels inside the canvas: the canvas is blanked for a screen reader, and three numbers
 * in the metric's own unit are the part of a chart that is a sentence rather than a picture. The **middle** is
 * new with the gutter — min and max sat in a row under the chart, where nothing said which end of the line
 * they were.
 *
 * **The height is handed in rather than filled** (B259). Asking for `fillMaxHeight()` looked right and did
 * nothing on the screen this gutter lives on: the statistics page scrolls, so the constraint it filled was
 * infinite and the modifier resolved to wrap-content — the row then took its height from the canvas, and the
 * three numbers stacked in a line at the top where they named no height at all.
 */
@Composable
internal fun ChartAxis(
    height: Dp,
    axis: AxisBounds,
    format: (Double) -> String,
    /** Named beside a mass tick, where the unit would otherwise be inferred from context (B500). */
    unitLabel: String? = null,
) {
    Column(
        modifier = Modifier
            .height(height)
            .width(CHART_AXIS_WIDTH)
            .padding(top = 12.dp, end = 8.dp)
            .testTag(TestTags.Statistics.CHART_AXIS),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End,
    ) {
        Text(
            text = axisText(format(axis.max), unitLabel),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.testTag(TestTags.Statistics.CHART_MAX),
        )
        Text(
            text = axisText(format((axis.max + axis.min) / 2), unitLabel),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = axisText(format(axis.min), unitLabel),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.testTag(TestTags.Statistics.CHART_MIN),
        )
    }
}

/** A tick's number, carrying the weight unit where the axis measures a mass (B500). */
@Composable
private fun axisText(formatted: String, unitLabel: String?): String =
    if (unitLabel == null) formatted else stringResource(R.string.weight_value, formatted, unitLabel)
