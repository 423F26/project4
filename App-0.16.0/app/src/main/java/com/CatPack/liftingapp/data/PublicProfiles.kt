package com.example.liftingapp.data

import com.google.firebase.firestore.SetOptions

/**
 * profiles/{uid}: the parts of someone's profile anyone signed in can see (0.16).
 *  - featuredLift: the max lift they chose to show at the top of their profile ("" = strongest).
 *    Only they can set it.
 *  - badges: ids from [BADGES]. Only staff (admin / developer) can award or take them away.
 * firestore.rules enforces both. The iPhone app reads and writes the same document.
 */
data class PublicProfile(val featuredLift: String = "", val badges: List<String> = emptyList())

/**
 * A badge someone can have on their profile, shown as a colored ribbon with a white symbol and its
 * title. [id] is what's saved; change the title, color or symbol freely. [symbol] is one of
 * star, check, flag, weight, trophy (ui/Ribbons.kt on Android, SF Symbols on iPhone).
 */
data class Badge(val id: String, val title: String, val color: Long, val symbol: String)

/**
 * Every badge staff can award, in display order. Placeholders until we decide what badges are for:
 * add, rename or remove entries here and in the iPhone app's badges list (same ids). An id that's
 * removed here just stops showing.
 */
val BADGES = listOf(
    Badge("founder", "Founding member", 0xFFC9A227, "star"),
    Badge("verified", "Verified lifts", 0xFF2E7D32, "check"),
    Badge("captain", "Team captain", 0xFF1565C0, "flag"),
    Badge("club1000", "1,000 lb club", 0xFFC62828, "weight"),
    Badge("top10", "Top 10", 0xFF6A1B9A, "trophy")
)

object PublicProfiles {
    suspend fun get(uid: String): PublicProfile {
        val doc = CloudPaths.profile(uid).get().awaitResult()
        return PublicProfile(
            featuredLift = doc.getString("featuredLift").orEmpty(),
            badges = (doc.get("badges") as? List<*>).orEmpty().filterIsInstance<String>()
        )
    }

    /** Your own featured lift ("" = show your strongest). */
    suspend fun setFeaturedLift(uid: String, lift: String) {
        CloudPaths.profile(uid).set(mapOf("featuredLift" to lift.take(60)), SetOptions.merge()).awaitResult()
    }

    /** Staff only: the badges [uid] has, in [BADGES] order. */
    suspend fun setBadges(uid: String, badges: List<String>) {
        val ordered = BADGES.map { it.id }.filter { it in badges }
        CloudPaths.profile(uid).set(mapOf("badges" to ordered), SetOptions.merge()).awaitResult()
    }

    /** Deleting an account. */
    suspend fun delete(uid: String) {
        CloudPaths.profile(uid).delete().awaitResult()
    }
}
