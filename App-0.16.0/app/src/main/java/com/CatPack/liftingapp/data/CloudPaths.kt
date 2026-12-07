package com.example.liftingapp.data

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Where everything lives in Cloud Firestore. firestore.rules (repo root) mirrors this layout;
 * change both together.
 *
 *   users/{uid}                                   profile, privacy settings, custom exercises
 *   users/{uid}/teams/{teamId}                    the teams this person is on (their list only)
 *   avatars/{uid}                                 profile picture (small JPEG, base64)
 *   teams/{teamId}                                name, sport, owner
 *   teams/{teamId}/members/{uid}                  who's on the team (the rules check this)
 *   teams/{teamId}/athletes/{athleteId}           the team's roster, with each athlete's bests
 *   teams/{teamId}/athletes/{athleteId}/lifts     logged sets
 *   teams/{teamId}/athletes/{athleteId}/sessions  logged workouts (with check-offs)
 *   teamSecrets/{teamId}                          the join code; only the team's creator can read it
 *   joinCodes/{code}                              code -> team, for joining (lookup by exact code only)
 *   general/{uid}/athletes/...                    same as a team's athletes, for General use
 *   generalBoard/{uid}_{athleteId}                public General leaderboard rows
 *   users/{uid}/following/{targetUid}             who this person follows (private to them)
 *   followers/{uid}/people/{followerUid}          who follows uid (their name); any signed-in user can read it
 *   followerCounts/{uid}                          how many people follow uid; any signed-in user can read it
 *   removedAccounts/{uid}                         an admin deleted this account; the app finishes it at next sign-in
 *   users/{uid}/workouts/{id}                     the account's own workouts ("Your workouts"), on every team and phone
 *   teams/{teamId}/people/{uid}                   who's on the team, for sending in the app (name, coach); any member reads it
 *   inbox/{uid}/items/{id}                        workouts mutual friends sent to uid in the app
 */
object CloudPaths {
    val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    fun users(): CollectionReference = db.collection("users")
    fun user(uid: String): DocumentReference = users().document(uid)
    fun myTeams(uid: String): CollectionReference = user(uid).collection("teams")
    fun avatar(uid: String): DocumentReference = db.collection("avatars").document(uid)

    fun following(uid: String): CollectionReference = user(uid).collection("following")
    fun followerCount(uid: String): DocumentReference = db.collection("followerCounts").document(uid)
    /** profiles/{uid}: featured lift and badges, readable by anyone signed in (PublicProfiles.kt). */
    fun profile(uid: String): DocumentReference = db.collection("profiles").document(uid)
    fun followers(uid: String): CollectionReference = db.collection("followers").document(uid).collection("people")
    /** Reports filed from profiles (data/Safety.kt); only staff can read them. */
    fun reports(): CollectionReference = db.collection("reports")
    /** Who [uid] blocked (private to them). */
    fun blocked(uid: String): CollectionReference = user(uid).collection("blocked")
    fun removedAccount(uid: String): DocumentReference = db.collection("removedAccounts").document(uid)

    fun accountWorkouts(uid: String): CollectionReference = user(uid).collection("workouts")
    fun teamPeople(teamId: String): CollectionReference = team(teamId).collection("people")
    fun inbox(uid: String): CollectionReference = db.collection("inbox").document(uid).collection("items")

    fun teams(): CollectionReference = db.collection("teams")
    fun team(teamId: String): DocumentReference = teams().document(teamId)
    fun members(teamId: String): CollectionReference = team(teamId).collection("members")
    fun teamSecret(teamId: String): DocumentReference = db.collection("teamSecrets").document(teamId)
    fun joinCode(code: String): DocumentReference = db.collection("joinCodes").document(code)

    /** Packs (0.16, data/Packs.kt): groups any athlete can make, joined with a code. */
    fun packs(): CollectionReference = db.collection("packs")
    fun pack(packId: String): DocumentReference = packs().document(packId)
    fun packMembers(packId: String): CollectionReference = pack(packId).collection("members")
    /** Code -> pack, for joining (looked up one code at a time, never listed). */
    fun packCode(code: String): DocumentReference = db.collection("packCodes").document(code)
    /** The packs this person is in (an index for the Leaderboard tab; it grants nothing). */
    fun myPacks(uid: String): CollectionReference = user(uid).collection("packs")
    fun board(): CollectionReference = db.collection("generalBoard")
    fun boardEntry(ownerUid: String, athleteId: String): DocumentReference = board().document("${ownerUid}_$athleteId")

    /** The document a scope's athletes hang off: the team, or general/{uid}. */
    fun root(scope: Scope, uid: String): DocumentReference = when (scope) {
        is Scope.Team -> team(scope.id)
        Scope.General -> db.collection("general").document(uid)
    }

    fun athletes(scope: Scope, uid: String): CollectionReference = root(scope, uid).collection("athletes")
    fun athlete(scope: Scope, uid: String, athleteId: String): DocumentReference = athletes(scope, uid).document(athleteId)
    fun lifts(scope: Scope, uid: String, athleteId: String): CollectionReference = athlete(scope, uid, athleteId).collection("lifts")
    fun sessions(scope: Scope, uid: String, athleteId: String): CollectionReference =
        athlete(scope, uid, athleteId).collection("sessions")

    /** Workouts made by someone on the team, which everyone on it can see (TeamWorkouts.kt). */
    fun teamWorkouts(teamId: String): CollectionReference = team(teamId).collection("workouts")

    /** Workouts sent in the app to the whole team or to one teammate (TeamWorkouts.kt). */
    fun teamSent(teamId: String): CollectionReference = team(teamId).collection("sent")
}
