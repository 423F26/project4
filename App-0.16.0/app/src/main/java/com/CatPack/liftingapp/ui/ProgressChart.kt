package com.example.liftingapp.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import com.example.liftingapp.R
import com.example.liftingapp.data.Cardio
import com.example.liftingapp.data.CardioDay
import com.example.liftingapp.data.ChartRange
import com.example.liftingapp.data.DistanceUnit
import com.example.liftingapp.data.cardioDays
import com.example.liftingapp.data.cardioWindow
import com.example.liftingapp.data.DAY_MS
import com.example.liftingapp.data.DayBest
import com.example.liftingapp.data.LiftEntry
import com.example.liftingapp.data.chartValue
import com.example.liftingapp.data.chartsReps
import com.example.liftingapp.data.dailyBests
import com.example.liftingapp.data.projectedBests
import com.example.liftingapp.data.localDay
import com.example.liftingapp.data.projectedWindow
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.LimitLine
import com.github.mikephil.charting.components.MarkerView
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.utils.MPPointF
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import androidx.appcompat.R as AppCompatR
import com.google.android.material.R as MaterialR

// ---- How "zoomed out" the chart is. Raise these for a flatter, wider view. ----

/** Empty space above and below the data, as a fraction of the best max (0.20 = 20%). */
private const val Y_HEADROOM = 0.20f

/** Smallest vertical padding in pounds, so light lifts still get breathing room. */
private const val Y_MIN_HEADROOM_LB = 20f

/** Pinch-zoom stops at this many days across. */
private const val MIN_VISIBLE_DAYS = 7f

/** Circles are hidden once there are more points than this, so long histories stay readable. */
private const val MAX_POINTS_WITH_CIRCLES = 45

/**
 * Header numbers for the card above the chart. [gain] is null when only one day is in view.
 * [byReps] = the chart shows reps, not pounds (bodyweight sets with no added weight).
 */
data class ProgressSummary(val best: DayBest, val gain: Float?, val since: String, val byReps: Boolean = false) {
    /** The best as the header shows it: "263 lb" or "15 reps". */
    val bestText: String get() = if (byReps) "${best.bestSet.reps} reps" else "${best.bestE1rm.wholeLb()} lb"

    /** [gain] as "+20 lb" / "−2 reps", or null. */
    val gainText: String? get() = gain?.let {
        "${if (it >= 0f) "+" else "−"}${kotlin.math.abs(it).wholeLb()}${if (byReps) " reps" else " lb"}"
    }
}

/** One-time styling. Colors come from the current theme, so this re-runs after a theme change. */
fun LineChart.setUpProgressChart() {
    val muted = themeColor(MaterialR.attr.colorOnSurfaceVariant)
    val grid = themeColor(MaterialR.attr.colorOutlineVariant)
    val font = ResourcesCompat.getFont(context, R.font.poppins_regular)

    description.isEnabled = false
    axisRight.isEnabled = false
    setTouchEnabled(true)
    isDragEnabled = true
    isDragYEnabled = false            // vertical swipes scroll the page instead
    isScaleXEnabled = true
    isScaleYEnabled = false           // the y-axis always stays zoomed out
    setPinchZoom(false)
    isDoubleTapToZoomEnabled = false  // accidental double taps were zooming the chart in
    setNoDataTextColor(muted)
    if (font != null) setNoDataTextTypeface(font)
    minOffset = 4f
    extraBottomOffset = 6f

    // One line (the best estimated max per day), so no legend: the card's header already says what it is.
    legend.isEnabled = false

    xAxis.apply {
        position = XAxis.XAxisPosition.BOTTOM
        textColor = muted
        typeface = font
        textSize = 11f
        yOffset = 8f
        setDrawGridLines(false)
        axisLineColor = grid
        granularity = 1f
        isGranularityEnabled = true
        setAvoidFirstLastClipping(true)
        setLabelCount(5, false)
    }

    axisLeft.apply {
        textColor = muted
        typeface = font
        textSize = 11f
        xOffset = 8f
        gridColor = grid
        setDrawAxisLine(false)
        enableGridDashedLine(8f, 8f, 0f)
        setLabelCount(6, false)
        granularity = 5f
        isGranularityEnabled = true
        setDrawLimitLinesBehindData(true)
        valueFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String = value.roundToInt().toString()
        }
    }

    marker = ProgressMarker(context).also { it.chartView = this }
}

/**
 * Plots one athlete's projected best for one lift on a real time axis. A logged set shows up ONLY
 * when it's stronger (by estimated max) than every set before it; that day becomes a point and the
 * line steps up to it and holds there until the next new best. Weaker sets are left off. When the
 * range starts after the last new best, the best held going in is drawn at the left edge.
 * The estimated max puts every rep range on the same scale (Strength.estimatedOneRepMax).
 * Resets any pinch-zoom so every redraw starts fully zoomed out.
 *
 * Returns the numbers for the card header, or null when there's nothing to show
 * (the caller then shows the no-data text).
 */
fun LineChart.showProgress(entries: List<LiftEntry>, range: ChartRange): ProgressSummary? {
    val daily = dailyBests(entries)
    val window = projectedWindow(daily, range, today = localDay(System.currentTimeMillis()))
    val best = window.best ?: return null
    // Only bodyweight sets with no added weight (pull-ups, push-ups, ...): every e1RM is 0, so plot reps.
    val byReps = projectedBests(daily).chartsReps()
    fun DayBest.y(): Float = chartValue(byReps)
    val start = window.startDay
    val carried = window.carried
    // Each point keeps its real DayBest (LogTab edits that day's sets); the carried one sits at the left edge.
    val points: List<Pair<Float, DayBest>> =
        listOfNotNull(carried?.let { 0f to it }) + window.days.map { (it.day - start).toFloat() to it }
    (marker as? ProgressMarker)?.carriedDay = carried?.day

    // X: days since the start of the window, padded so edge points aren't clipped.
    val span = window.spanDays.toFloat()
    val xPad = max(0.6f, span * 0.03f)
    xAxis.axisMinimum = -xPad
    xAxis.axisMaximum = span + xPad
    val labelFormat = dayFormat(if (span > 300f) "MMM ''yy" else "MMM d")
    xAxis.valueFormatter = object : ValueFormatter() {
        override fun getFormattedValue(value: Float): String = labelFormat.formatDay(start + value.roundToLong())
    }

    // The same chart shows cardio pace (showCardioProgress), which flips the axis; put it back.
    axisLeft.isInverted = false
    axisLeft.granularity = if (byReps) 1f else 5f
    axisLeft.valueFormatter = object : ValueFormatter() {
        override fun getFormattedValue(value: Float): String = value.roundToInt().toString()
    }
    (marker as? ProgressMarker)?.unit = null

    // Y: padded well past the data and snapped to round numbers, so small changes
    // don't look like huge swings. Reps (bodyweight) use a much smaller scale.
    val low = points.minOf { it.second.y() }
    val high = best.y()
    val headroom = if (byReps) max(high * Y_HEADROOM, 3f) else max(high * Y_HEADROOM, Y_MIN_HEADROOM_LB)
    val step = if (byReps) 5f else if (high >= 400f) 50f else 25f
    axisLeft.axisMinimum = max(0f, floor((low - headroom) / step) * step)
    axisLeft.axisMaximum = ceil((high + headroom * 0.6f) / step) * step

    val primary = themeColor(AppCompatR.attr.colorPrimary)   // colorPrimary is an AppCompat attribute, not a Material one
    val hole = themeColor(MaterialR.attr.colorSurface)
    val labelFont = ResourcesCompat.getFont(context, R.font.poppins_medium)
    val showCircles = points.size <= MAX_POINTS_WITH_CIRCLES

    // The stepped line: holds each best until the next one, and runs on to today at the current best.
    val lineEntries = points.map { (x, day) -> Entry(x, day.y()) } +
        listOfNotNull(Entry(span, best.y()).takeIf { span > points.last().first })
    val bestLine = LineDataSet(lineEntries, "Projected best").apply {
        mode = LineDataSet.Mode.STEPPED
        color = primary
        lineWidth = 2.5f
        setDrawCircles(false)
        setDrawValues(false)
        setDrawFilled(true)
        fillDrawable = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(ColorUtils.setAlphaComponent(primary, 80), Color.TRANSPARENT)
        )
        isHighlightEnabled = false   // taps go to the points below
    }

    // One tappable point per new best (and the one carried in), with no line of its own.
    val bestPoints = LineDataSet(points.map { (x, day) -> Entry(x, day.y(), day) }, "New bests").apply {
        color = Color.TRANSPARENT
        lineWidth = 0f
        setDrawCircles(showCircles)
        setCircleColor(primary)
        circleRadius = 4f
        circleHoleRadius = 2f
        circleHoleColor = hole
        setDrawCircleHole(true)
        setDrawValues(false)
        setDrawFilled(false)
        highLightColor = ColorUtils.setAlphaComponent(primary, 160)
        highlightLineWidth = 1f
        setDrawHorizontalHighlightIndicator(false)
    }

    // Dashed reference line at the current projected best
    axisLeft.removeAllLimitLines()
    axisLeft.addLimitLine(LimitLine(best.y(), "Best ${best.y().wholeLb()}").apply {
        lineColor = ColorUtils.setAlphaComponent(primary, 140)
        lineWidth = 1f
        enableDashedLine(6f, 6f, 0f)
        textColor = primary
        textSize = 10f
        typeface = labelFont
        labelPosition = LimitLine.LimitLabelPosition.LEFT_TOP
    })

    data = LineData(bestLine, bestPoints)
    highlightValues(null)
    fitScreen()                                              // undo any leftover pinch-zoom
    setVisibleXRangeMinimum(min(MIN_VISIBLE_DAYS, span + 2 * xPad))
    invalidate()

    // Gain over the range: from the best held going in (or the first new best) to the current one.
    val first = points.first().second
    return ProgressSummary(
        best = best,
        gain = if (points.size >= 2) best.y() - first.y() else null,
        since = dayFormat("MMM d").formatDay(if (carried != null) start else first.day),
        byReps = byReps
    )
}

/** Header numbers for a cardio chart: the fastest pace in view, the distance covered, and the pace change. */
data class CardioSummary(val fastest: CardioDay, val totalMeters: Double, val sessions: Int, val paceChange: Double?, val since: String, val startMillis: Long = 0L)

/**
 * Plots one athlete's pace for one cardio exercise (a run, ride, ...): one point per day (that
 * day's fastest set), joined by a line, with faster paces higher up (the axis is flipped, so
 * "up" still means better). Paces are in [unit]; the saved sets are meters and seconds.
 * Returns the header numbers, or null when there's nothing in [range].
 */
fun LineChart.showCardioProgress(entries: List<LiftEntry>, range: ChartRange, unit: DistanceUnit): CardioSummary? {
    val window = cardioWindow(cardioDays(entries), range, today = localDay(System.currentTimeMillis()))
    val fastest = window.fastest ?: return null
    val start = window.startDay
    val points = window.days.map { (it.day - start).toFloat() to it }
    (marker as? ProgressMarker)?.apply { carriedDay = null; this.unit = unit }

    val span = window.spanDays.toFloat()
    val xPad = max(0.6f, span * 0.03f)
    xAxis.axisMinimum = -xPad
    xAxis.axisMaximum = span + xPad
    val labelFormat = dayFormat(if (span > 300f) "MMM ''yy" else "MMM d")
    xAxis.valueFormatter = object : ValueFormatter() {
        override fun getFormattedValue(value: Float): String = labelFormat.formatDay(start + value.roundToLong())
    }

    // Y: seconds per mile/km, flipped so faster is higher, padded and snapped to whole minutes or half minutes.
    val paces = points.map { it.second.pace(unit).toFloat() }
    val fast = paces.min()
    val slow = paces.max()
    val headroom = max((slow - fast) * 0.25f, 30f)
    val step = if (slow - fast > 300f) 60f else 30f
    axisLeft.isInverted = true
    axisLeft.granularity = step
    axisLeft.axisMinimum = max(0f, floor((fast - headroom) / step) * step)
    axisLeft.axisMaximum = ceil((slow + headroom) / step) * step
    axisLeft.valueFormatter = object : ValueFormatter() {
        override fun getFormattedValue(value: Float): String = Cardio.formatDuration(value.roundToLong())
    }

    val primary = themeColor(AppCompatR.attr.colorPrimary)
    val hole = themeColor(MaterialR.attr.colorSurface)
    val labelFont = ResourcesCompat.getFont(context, R.font.poppins_medium)
    val paceSet = LineDataSet(points.map { (x, day) -> Entry(x, day.pace(unit).toFloat(), day) }, "Pace").apply {
        mode = LineDataSet.Mode.LINEAR
        color = primary
        lineWidth = 2.5f
        setDrawCircles(points.size <= MAX_POINTS_WITH_CIRCLES)
        setCircleColor(primary)
        circleRadius = 4f
        circleHoleRadius = 2f
        circleHoleColor = hole
        setDrawCircleHole(true)
        setDrawValues(false)
        setDrawFilled(false)
        highLightColor = ColorUtils.setAlphaComponent(primary, 160)
        highlightLineWidth = 1f
        setDrawHorizontalHighlightIndicator(false)
    }

    // Dashed reference line at the fastest pace
    val fastestPace = fastest.pace(unit).toFloat()
    axisLeft.removeAllLimitLines()
    axisLeft.addLimitLine(LimitLine(fastestPace, "Fastest ${Cardio.formatDuration(fastestPace.roundToLong())}").apply {
        lineColor = ColorUtils.setAlphaComponent(primary, 140)
        lineWidth = 1f
        enableDashedLine(6f, 6f, 0f)
        textColor = primary
        textSize = 10f
        typeface = labelFont
        labelPosition = LimitLine.LimitLabelPosition.LEFT_TOP
    })

    data = LineData(paceSet)
    highlightValues(null)
    fitScreen()
    setVisibleXRangeMinimum(min(MIN_VISIBLE_DAYS, span + 2 * xPad))
    invalidate()

    // Pace change from the first day in view to the latest (negative = faster).
    val first = points.first().second
    val last = points.last().second
    return CardioSummary(
        fastest = fastest,
        totalMeters = window.totalMeters,
        sessions = entries.count { it.isCardio && localDay(it.date) >= start },
        paceChange = if (points.size >= 2) last.pace(unit) - first.pace(unit) else null,
        since = dayFormat("MMM d").formatDay(first.day),
        startMillis = entries.filter { it.isCardio && localDay(it.date) >= start }.minOfOrNull { it.date } ?: 0L
    )
}

/** Formats day numbers from localDay(). UTC, because the day number already has the local offset baked in. */
private fun dayFormat(pattern: String) =
    SimpleDateFormat(pattern, Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone("UTC") }

private fun SimpleDateFormat.formatDay(day: Long): String = format(Date(day * DAY_MS))

/** Tooltip for a tapped point: date, and the est. max with the set it came from. */
private class ProgressMarker(context: Context) : MarkerView(context, R.layout.chart_marker) {

    private val text: TextView = findViewById(R.id.markerText)
    private val dateFormat = dayFormat("EEE, MMM d, yyyy")

    /** The day of the best carried in from before the range (drawn at the left edge), if any. */
    var carriedDay: Long? = null

    /** Set while the chart shows cardio pace, in this unit. */
    var unit: DistanceUnit? = null

    override fun refreshContent(e: Entry?, highlight: Highlight?) {
        val cardio = e?.data as? CardioDay
        val unit = unit
        if (cardio != null && unit != null) {
            val set = cardio.bestSet
            text.text = buildString {
                append(dateFormat.formatDay(cardio.day))
                append("\n").append(Cardio.describe(set.distanceMeters, set.durationSeconds, unit))
                if (cardio.totalMeters > set.distanceMeters) {
                    append("\nThat day: ").append(Cardio.formatDistance(cardio.totalMeters, unit))
                        .append(" in ").append(Cardio.formatDuration(cardio.totalSeconds))
                }
            }
        }
        val day = e?.data as? DayBest
        if (day != null) {
            val set = day.bestSet
            text.text = buildString {
                if (day.day == carriedDay && e?.x == 0f) append("Best going in, set ")
                append(dateFormat.formatDay(day.day))
                if (set.weight <= 0f) append("\nBest: body weight × ${set.reps}")
                else append("\nProjected best ${day.bestE1rm.wholeLb()} lb (${setText(set.weight, set.reps)})")
            }
        }
        super.refreshContent(e, highlight)   // re-measures to fit the new text
    }

    override fun getOffset(): MPPointF = MPPointF(-width / 2f, -height - 16f)
}
