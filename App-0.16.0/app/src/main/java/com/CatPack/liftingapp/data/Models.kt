package com.example.liftingapp.data

/*
 * The app's data as the screens see it. These live in Cloud Firestore (see CloudPaths.kt for
 * where, and FirestoreMappers.kt for how they're read and written). Plain Kotlin, no Android or
 * Firebase calls, so the logic around them can be unit tested directly.
 */

/**
 * One athlete on a team's roster (or in someone's General space). Every logged set belongs to an
 * athlete. An athlete whose [id] equals an account's uid is that person's own profile: athletes
 * (non-coach accounts) can only add that one, coaches can add as many as they like.
 */
data class Athlete(
    val id: String,
    val name: String,
    val positionGroup: String,     // e.g. "OL", "WR", "DB"
    val bodyWeightLb: Float,       // needed for pound-for-pound rankings
    val phone: String? = null,     // optional; fills in the "To" field when a workout is texted
    val email: String? = null,     // optional; fills in the "To" field when a workout is emailed
    val ownerUid: String = "",     // the account that added this athlete
    val linkedUid: String? = null, // the account this athlete *is* (their own profile), if any
    /** True when the linked account hid its progress chart and workout log from teammates. */
    val hideProgress: Boolean = false,
    /** Best set per exercise (by estimated max). Kept up to date on every write so leaderboards are one read. */
    val bests: Map<String, BestSet> = emptyMap()
)

/**
 * One logged set. [date] is when it was done (epoch millis).
 *
 * A cardio set ([isCardio], e.g. a run) has a distance and a time instead of weight × reps; its
 * [weight] and [reps] are 0. Distances are always meters and times seconds, whatever unit the
 * person reads them in (see Cardio.kt).
 */
data class LiftEntry(
    val id: String = "",
    val athleteId: String,
    val exercise: String,          // "Bench", "Squat", "Deadlift", ...
    val weight: Float,             // pounds
    val reps: Int,
    val date: Long = System.currentTimeMillis(),
    val isCardio: Boolean = false,
    val distanceMeters: Double = 0.0,
    val durationSeconds: Long = 0L
) {
    companion object {
        /** A cardio set: [meters] covered in [seconds]. */
        fun cardio(athleteId: String, exercise: String, meters: Double, seconds: Long, date: Long = System.currentTimeMillis()) =
            LiftEntry(
                athleteId = athleteId, exercise = exercise, weight = 0f, reps = 0, date = date,
                isCardio = true, distanceMeters = meters, durationSeconds = seconds
            )
    }
}

/** An athlete's best set for one exercise, plus the numbers leaderboards sort by. */
data class BestSet(
    val weight: Float,
    val reps: Int,
    val e1rm: Float,               // estimated one-rep max, pounds
    val p4p: Float,                // e1rm / body weight
    val date: Long
)

/** The signed-in person's profile (users/{uid}). [role] is set by an admin in the Firebase console. */
data class UserProfile(
    val uid: String,
    val name: String,
    val email: String,
    val role: String = ROLE_ATHLETE,
    /**
     * The athlete details given at sign-up (all optional). Each team and General use gets an athlete
     * profile made from these automatically; editing them updates every one.
     */
    val positionGroup: String = "",
    val bodyWeightLb: Float = 0f,
    val phone: String? = null,
    val customExercises: List<String> = emptyList(),
    /** The custom exercises (also in [customExercises]) logged as distance + time instead of weight × reps. */
    val customCardio: List<String> = emptyList(),
    /** Privacy: appear on the General leaderboard at all. */
    val showOnGeneral: Boolean = true,
    /** Privacy: on the General leaderboard, show "J. S." instead of "Jordan Smith". */
    val initialsOnGeneral: Boolean = false,
    /** Privacy: other people can see this account's profile picture. */
    val showPhoto: Boolean = true,
    /** Privacy: teammates who aren't coaches can open this person's progress chart and workout log. */
    val shareProgress: Boolean = true,
    /**
     * What they said they are when they signed up ("athlete" or "coach"); blank = not asked yet.
     * Saying "coach" is only a request: [role] stays athlete until an admin sets it to coach in the
     * Firebase console (the security rules don't let the app change [role]).
     */
    val requestedRole: String = "",
    /**
     * "admin" or "developer" for CatPack staff, blank for everyone else. Set by hand in the Firebase
     * console (users/{uid}.staffRole); the security rules don't let the app change it. Staff can
     * delete other people's accounts (Account & settings → Admin). It's separate from [role], so a
     * coach can also be an admin.
     */
    val staffRole: String = ""
) {
    val isCoach: Boolean get() = role == ROLE_COACH
    /** Asked to be a coach, not approved yet. */
    val coachPending: Boolean get() = requestedRole == ROLE_COACH && !isCoach
    /** An admin or developer account. */
    val isStaff: Boolean get() = staffRole in STAFF_ROLES

    companion object {
        const val ROLE_COACH = "coach"
        const val ROLE_ATHLETE = "athlete"
        const val STAFF_ADMIN = "admin"
        const val STAFF_DEVELOPER = "developer"
        val STAFF_ROLES = setOf(STAFF_ADMIN, STAFF_DEVELOPER)
    }
}

/** An account as an admin sees it in Account & settings → Admin → Manage accounts. */
data class AccountSummary(
    val uid: String,
    val name: String,
    val email: String,
    val role: String,
    val staffRole: String
) {
    val isStaff: Boolean get() = staffRole in UserProfile.STAFF_ROLES
}

/** Name, position, body weight and contact details for an athlete (the athlete dialogs and sign-up). */
data class AthleteDetails(
    val name: String,
    val positionGroup: String = "",   // optional, stored upper-case
    val bodyWeightLb: Float = 0f,     // optional; 0 = not set (pound-for-pound needs it)
    val phone: String? = null,
    val email: String? = null
)

fun Athlete.details(): AthleteDetails = AthleteDetails(name, positionGroup, bodyWeightLb, phone, email)

fun UserProfile.athleteDetails(): AthleteDetails = AthleteDetails(name, positionGroup, bodyWeightLb, phone, email.ifBlank { null })

/** A team the signed-in person belongs to, as listed on the team select screen. */
data class TeamMembership(
    val teamId: String,
    val teamName: String,
    val sport: String,
    val isOwner: Boolean,
    val joinedAt: Long
)

/** Someone on a team, as a coach sees them in the member list. */
data class TeamMember(
    val uid: String,
    val name: String,
    val role: String,
    val isOwner: Boolean,
    val joinedAt: Long
)

/** One exercise inside a logged workout, with its check-off state. */
data class SessionExercise(
    val name: String,
    val sets: Int,
    val reps: String,
    val load: String = "",
    val notes: String = "",
    val done: Boolean = false,
    /**
     * Sets logged from this workout, e.g. "225 × 5, 235 × 3". Blank until one is logged. Kept in step
     * with [loggedSets] (it's rebuilt from them) for older app versions that only read this text.
     */
    val result: String = "",
    /**
     * Each set logged from this workout (0.16+), shown as a bubble that can be edited. Workouts logged
     * by older versions only have [result].
     */
    val loggedSets: List<LoggedSet> = emptyList()
)

/**
 * One set logged from a workout. [liftId] is the set's document in the athlete's lifts, so editing
 * it here also changes it on the Log tab's chart. [exercise] is the name it was saved under.
 * A cardio set has a distance and a time instead of weight × reps (like LiftEntry).
 */
data class LoggedSet(
    val liftId: String,
    val exercise: String,
    val weight: Float,
    val reps: Int,
    val date: Long,
    val isCardio: Boolean = false,
    val distanceMeters: Double = 0.0,
    val durationSeconds: Long = 0L
) {
    /** The set as it's stored in the athlete's lifts. */
    fun toLift(athleteId: String): LiftEntry = LiftEntry(
        id = liftId, athleteId = athleteId, exercise = exercise, weight = weight, reps = reps, date = date,
        isCardio = isCardio, distanceMeters = distanceMeters, durationSeconds = durationSeconds
    )

    companion object {
        fun of(entry: LiftEntry): LoggedSet = LoggedSet(
            liftId = entry.id, exercise = entry.exercise, weight = entry.weight, reps = entry.reps, date = entry.date,
            isCardio = entry.isCardio, distanceMeters = entry.distanceMeters, durationSeconds = entry.durationSeconds
        )
    }
}

/**
 * A workout an athlete did (or plans to do) on a given day, made from a workout on the Workouts
 * tab. [day] is a local calendar day number (see localDay() in Progress.kt).
 */
data class WorkoutSession(
    val id: String = "",
    val athleteId: String,
    val workoutName: String,
    val notes: String = "",
    /** Where it came from, e.g. "Premade" or "Football Off-season, week 2". */
    val source: String = "",
    val day: Long,
    val exercises: List<SessionExercise>,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt
) {
    val doneCount: Int get() = exercises.count { it.done }
    val isComplete: Boolean get() = exercises.isNotEmpty() && doneCount == exercises.size
}

/** A row on the General leaderboard, written by the athlete's owner (generalBoard/{ownerUid}_{athleteId}). */
data class BoardEntry(
    val id: String,
    val ownerUid: String,
    val athleteId: String,
    val name: String,
    val positionGroup: String,
    val bodyWeightLb: Float,
    val photoUid: String?,
    val bests: Map<String, BestSet>
)
