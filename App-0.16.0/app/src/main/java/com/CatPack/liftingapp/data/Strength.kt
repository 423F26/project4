package com.example.liftingapp.data

/** The main lifts. They lead every exercise list; the full list is in ExerciseCatalog.kt. */
val EXERCISES = listOf("Bench", "Squat", "Deadlift", "Power Clean", "Pull-ups", "Push-ups")

/** Reps above this make 1RM estimates unreliable, so the log screen caps input here. */
const val MAX_REPS = 20

/**
 * Words that mark an exercise done with body weight alone (pull-ups, push-ups, dips, ...). For these
 * the weight is optional when logging: leave it blank (saved as 0) for no added weight, or type the
 * plate / vest / belt weight added. Matched against the name with spaces and dashes removed.
 */
private val BODYWEIGHT_WORDS = listOf(
    "pullup", "chinup", "pushup", "dip", "situp", "crunch", "burpee", "plank", "muscleup",
    "invertedrow", "bodyweight", "airsquat", "jumpsquat", "pistolsquat", "lunge", "stepup",
    "legraise", "kneeraise", "toestobar", "glutebridge", "mountainclimber", "jumpingjack",
    "boxjump", "broadjump", "verticaljump", "tuckjump", "skater", "bearcrawl", "flutterkick",
    "vup", "superman", "wallsit", "handstand", "nordic", "copenhagen", "calfraise", "pogo", "bound"
)

object Strength {
    /**
     * Epley formula: e1RM = weight × (1 + reps / 30).
     * A true single (1 rep) returns the weight itself.
     * This puts a 225×5 and a 245×2 on the same scale so they can be compared.
     * A bodyweight set with no added weight (weight 0) gives 0.
     */
    fun estimatedOneRepMax(weight: Float, reps: Int): Float {
        require(reps >= 1) { "reps must be at least 1" }
        return if (reps == 1) weight else weight * (1 + reps / 30f)
    }

    /** True for exercises done with body weight (pull-ups, push-ups, dips, ...), where the weight is optional. */
    fun isBodyweight(exercise: String): Boolean {
        val key = exercise.lowercase().replace(Regex("[^a-z]"), "")
        return BODYWEIGHT_WORDS.any { key.contains(it) }
    }

    /**
     * Orders sets strongest first-to-last: by estimated max, then by reps. The reps break ties, so
     * bodyweight sets with no added weight (all e1RM 0) are ranked by how many reps were done.
     */
    val setStrength: Comparator<Pair<Float, Int>> =
        compareBy<Pair<Float, Int>> { estimatedOneRepMax(it.first, it.second) }.thenBy { it.second }

    /** True if [weight] × [reps] is stronger than [best] (more e1RM, or the same e1RM with more reps). */
    fun beats(weight: Float, reps: Int, best: BestSet?): Boolean =
        best == null || setStrength.compare(weight to reps, best.weight to best.reps) > 0

    /**
     * The set with the highest estimated max among [sets] (one exercise), or null if there are none.
     * Equal maxes go to more reps (so bodyweight sets rank by reps); full ties go to the earlier set,
     * so a repeat of the same numbers doesn't "move" the best.
     * Pound-for-pound uses [bodyWeightLb]; a missing body weight gives 0.
     */
    fun bestOf(sets: List<LiftEntry>, bodyWeightLb: Float): BestSet? {
        val best = sets
            .filter { !it.isCardio && it.reps >= 1 }   // runs and rides have no estimated max
            .sortedBy { it.date }
            .maxWithOrNull(compareBy(setStrength) { it.weight to it.reps }) ?: return null
        val e1rm = estimatedOneRepMax(best.weight, best.reps)
        return BestSet(
            weight = best.weight,
            reps = best.reps,
            e1rm = e1rm,
            p4p = poundForPound(e1rm, bodyWeightLb),
            date = best.date
        )
    }

    fun poundForPound(e1rm: Float, bodyWeightLb: Float): Float = if (bodyWeightLb > 0f) e1rm / bodyWeightLb else 0f
}
