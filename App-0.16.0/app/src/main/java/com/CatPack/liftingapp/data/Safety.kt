package com.example.liftingapp.data

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Reporting and blocking (0.16, required by Apple for apps where people see each other's content).
 * Same Firestore documents as the iPhone app (CatPack/Cloud/Account.swift, Safety):
 *  - reports/{id}                     { reporterUid, reporterName, targetUid, targetName, athleteId,
 *                                       ownerUid, teamId, exercise, reason, details, createdAt, status }
 *                                     anyone signed in can file one; only staff can read and resolve them.
 *  - users/{uid}/blocked/{targetUid}  { name, blockedAt }: private to the blocker.
 * Blocking someone unfollows them (so they can no longer send you workouts as a friend) and hides
 * them from your leaderboards, followers lists and sent workouts.
 */

/** Why someone is reported; the first is the default. */
val REPORT_REASONS = listOf(
    "Fake or impossible lift",
    "Inappropriate name or photo",
    "Harassment or bullying",
    "Spam",
    "Something else"
)

/** A report as staff see it in Account & settings → Admin → Reports. */
data class Report(
    val id: String,
    val reporterUid: String,
    val reporterName: String,
    val targetUid: String?,
    val targetName: String,
    val athleteId: String,
    val ownerUid: String?,
    val teamId: String?,
    val exercise: String,
    val reason: String,
    val details: String,
    val createdAt: Long
)

/** Someone this account blocked. */
data class BlockedPerson(val uid: String, val name: String)

object Reports {
    suspend fun file(
        reporterUid: String, reporterName: String, row: LeaderboardRow, scope: Scope,
        exercise: String, reason: String, details: String
    ) {
        CloudPaths.reports().document().set(
            mapOf(
                "reporterUid" to reporterUid,
                "reporterName" to reporterName,
                "targetUid" to row.accountUid,
                "targetName" to row.name,
                "athleteId" to row.athleteId,
                "ownerUid" to row.ownerUid,
                "teamId" to (scope as? Scope.Team)?.id,
                "exercise" to exercise,
                "reason" to reason,
                "details" to details.trim().take(500),
                "createdAt" to System.currentTimeMillis(),
                "status" to "open"
            )
        ).awaitResult()
    }

    /** Open reports, newest first. Staff only. */
    suspend fun open(): List<Report> =
        CloudPaths.reports().orderBy("createdAt", Query.Direction.DESCENDING).limit(200).get().awaitResult()
            .documents.map { d ->
                Report(
                    id = d.id,
                    reporterUid = d.getString("reporterUid").orEmpty(),
                    reporterName = d.getString("reporterName").orEmpty(),
                    targetUid = d.getString("targetUid"),
                    targetName = d.getString("targetName").orEmpty(),
                    athleteId = d.getString("athleteId").orEmpty(),
                    ownerUid = d.getString("ownerUid"),
                    teamId = d.getString("teamId"),
                    exercise = d.getString("exercise").orEmpty(),
                    reason = d.getString("reason").orEmpty(),
                    details = d.getString("details").orEmpty(),
                    createdAt = d.get("createdAt").asLong()
                )
            }

    /** Dealt with: removes it from the list. */
    suspend fun resolve(id: String) { CloudPaths.reports().document(id).delete().awaitResult() }
}

object Blocks {
    fun blocked(uid: String): Flow<List<BlockedPerson>> =
        CloudPaths.blocked(uid).changes().map { s ->
            s.documents.map { BlockedPerson(it.id, it.getString("name").orEmpty().ifBlank { "CatPack athlete" }) }
                .sortedBy { it.name.lowercase() }
        }

    /** Blocks [target] and unfollows them, so they can no longer send this account workouts. */
    suspend fun block(me: String, target: String, name: String, following: Boolean) {
        if (target == me) return
        CloudPaths.blocked(me).document(target)
            .set(mapOf("name" to name, "blockedAt" to FieldValue.serverTimestamp())).awaitResult()
        if (following) runCatching { Follows.unfollow(me, target) }
    }

    suspend fun unblock(me: String, target: String) {
        CloudPaths.blocked(me).document(target).delete().awaitResult()
    }

    suspend fun deleteAll(uid: String) {
        CloudPaths.blocked(uid).get().awaitResult().documents.forEach { it.reference.delete().awaitResult() }
    }
}
