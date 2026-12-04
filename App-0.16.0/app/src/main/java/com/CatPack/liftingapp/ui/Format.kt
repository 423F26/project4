package com.example.liftingapp.ui

import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/** 225.0 -> "225", 227.5 -> "227.5" */
fun Float.lb(): String =
    if (this % 1f == 0f) this.toInt().toString() else String.format(Locale.US, "%.1f", this)

/**
 * A set as "225 × 5", or "BW × 12" for a bodyweight set with no added weight (weight 0).
 * [unit] adds " lb" after a real weight: "225 lb × 5".
 */
fun setText(weight: Float, reps: Int, unit: Boolean = false): String =
    if (weight <= 0f) "BW × $reps" else "${weight.lb()}${if (unit) " lb" else ""} × $reps"

/**
 * " (est. 263 lb)"-style suffix for a set's estimated max, or "" for a bodyweight set with no added
 * weight (its estimated max is 0, which means nothing). [label] is e.g. "est." or "est. max".
 */
fun e1rmSuffix(weight: Float, reps: Int, label: String = "est."): String =
    if (weight <= 0f) "" else " ($label ${com.example.liftingapp.data.Strength.estimatedOneRepMax(weight, reps).wholeLb()} lb)"

/** A best set's headline number: "263 lb" (estimated max), or "15 reps" for a bodyweight-only best. */
fun com.example.liftingapp.data.BestSet.maxText(): String = if (weight <= 0f) "$reps reps" else "${e1rm.wholeLb()} lb"

/** Estimated maxes are shown rounded to the nearest pound. */
fun Float.wholeLb(): String = this.roundToInt().toString()

/** 1.4567 -> "1.46× BW" */
fun Float.timesBodyWeight(): String = String.format(Locale.US, "%.2f× BW", this)

fun Long.shortDateTime(): String =
    DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(this))

/** Month and day only, e.g. "Sep 28". */
fun Long.monthDay(): String =
    java.text.SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(this))

/** Time of day only, e.g. "3:42 PM". */
fun Long.shortTime(): String =
    DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(this))

/** "Jordan Smith (OL)", or just "Jordan Smith" without a position: how athletes appear in pickers. */
fun com.example.liftingapp.data.Athlete.label(): String = if (positionGroup.isBlank()) name else "$name ($positionGroup)"
