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

/** A badge someone can have on their profile. [id] is what's saved; change the title or emoji freely. */
data class Badge(val id: String, val emoji: String, val title: String)

/**
 * Every badge staff can award, in display order. Placeholders until we decide what badges are for:
 * add, rename or remove entries here and in the iPhone app's Badges list (same ids). An id that's
 * removed here just stops showing.
 */
val BADGES = listOf(
    Badge("founder", "🐾", "Founding member"),
    Badge("verified", "✅", "Verified lifts"),
    Badge("captain", "🧢", "Team captain"),
    Badge("club1000", "🏋️", "1,000 lb club"),
    Badge("top10", "🏆", "Top 10")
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
