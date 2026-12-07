package com.example.liftingapp.data

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/*
 * Packs (0.16): small groups any athlete can make, separate from teams, for competing with friends
 * and family. Whoever makes a Pack gets its join code; anyone with the code can join. A Pack's
 * leaderboard ranks its members by their General use lifts (the rows they already publish to the
 * General leaderboard), so it never shows anything that wasn't already public.
 *
 *   packs/{packId}                 name, ownerUid, ownerName, code, createdAt
 *   packs/{packId}/members/{uid}   name, joinedAt, code (the code proves they were given it)
 *   packCodes/{code}               packId, ownerUid
 *   users/{uid}/packs/{packId}     name (the list on the Leaderboard tab)
 *
 * firestore.rules enforces who can do what. The iPhone app reads and writes the same documents
 * (Packs in Cloud/Packs.swift).
 */

data class PackRef(val id: String, val name: String)

data class Pack(val id: String, val name: String, val ownerUid: String, val ownerName: String, val code: String)

data class PackMember(val uid: String, val name: String)

/** A friendly message for the person when making or joining a Pack fails. */
class PackException(message: String) : Exception(message)

object Packs {
    const val MAX_NAME = 40

    /** The Packs [uid] is in, by name. */
    fun mine(uid: String): Flow<List<PackRef>> =
        CloudPaths.myPacks(uid).changes().map { snapshot ->
            snapshot.documents.map { PackRef(it.id, it.getString("name").orEmpty().ifBlank { "Pack" }) }
                .sortedBy { it.name.lowercase() }
        }

    /** Makes a Pack owned by [uid]; they're its first member and get the code. */
    suspend fun create(uid: String, myName: String, name: String): Pack {
        val title = name.trim().take(MAX_NAME)
        if (title.isEmpty()) throw PackException("Give your Pack a name.")
        val code = JoinCode.generate()
        val ref = CloudPaths.packs().document()
        val batch = CloudPaths.db.batch()
        batch.set(ref, mapOf("name" to title, "ownerUid" to uid, "ownerName" to myName, "code" to code, "createdAt" to FieldValue.serverTimestamp()))
        batch.set(CloudPaths.packMembers(ref.id).document(uid), mapOf("name" to myName, "joinedAt" to FieldValue.serverTimestamp(), "code" to code))
        batch.set(CloudPaths.packCode(code), mapOf("packId" to ref.id, "ownerUid" to uid))
        batch.set(CloudPaths.myPacks(uid).document(ref.id), mapOf("name" to title))
        batch.commit().awaitResult()
        return Pack(ref.id, title, uid, myName, code)
    }

    /** Joins the Pack with [typedCode]. */
    suspend fun join(uid: String, myName: String, typedCode: String): Pack {
        val code = JoinCode.normalize(typedCode) ?: throw PackException("A Pack code is 8 letters and numbers, like K7QX-M4RT.")
        val lookup = CloudPaths.packCode(code).get().awaitResult()
        val packId = lookup.getString("packId") ?: throw PackException("No Pack has that code. Check it and try again.")
        CloudPaths.packMembers(packId).document(uid)
            .set(mapOf("name" to myName, "joinedAt" to FieldValue.serverTimestamp(), "code" to code)).awaitResult()
        val pack = get(packId) ?: throw PackException("That Pack no longer exists.")
        CloudPaths.myPacks(uid).document(packId).set(mapOf("name" to pack.name)).awaitResult()
        return pack
    }

    /** The Pack, or null if it was deleted (or you were removed from it). */
    suspend fun get(packId: String): Pack? = try {
        val doc = CloudPaths.pack(packId).get().awaitResult()
        if (!doc.exists()) null
        else Pack(doc.id, doc.getString("name").orEmpty(), doc.getString("ownerUid").orEmpty(),
            doc.getString("ownerName").orEmpty(), doc.getString("code").orEmpty())
    } catch (e: FirebaseFirestoreException) {
        if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) null else throw e
    }

    /** Who's in the Pack, by account. */
    fun memberUids(packId: String): Flow<List<String>> =
        CloudPaths.packMembers(packId).changes().map { snapshot -> snapshot.documents.map { it.id } }

    suspend fun members(packId: String): List<PackMember> =
        CloudPaths.packMembers(packId).get().awaitResult().documents
            .map { PackMember(it.id, it.getString("name").orEmpty().ifBlank { "Someone" }) }
            .sortedBy { it.name.lowercase() }

    /**
     * Each member's own row on the General leaderboard (generalBoard/{uid}_{uid}). Members who
     * turned off "Show me on the General leaderboard" have none, so they don't appear.
     */
    suspend fun boardEntries(uids: List<String>): List<BoardEntry> =
        uids.mapNotNull { uid ->
            runCatching { CloudPaths.boardEntry(uid, uid).get().awaitResult() }.getOrNull()
                ?.takeIf { it.exists() }?.toBoardEntry()
        }

    /** Leave a Pack (or clear it from your list once it's gone). */
    suspend fun leave(uid: String, packId: String) {
        runCatching { CloudPaths.packMembers(packId).document(uid).delete().awaitResult() }
        CloudPaths.myPacks(uid).document(packId).delete().awaitResult()
    }

    /** The owner removes someone. Their list entry goes the next time they open the Leaderboard. */
    suspend fun removeMember(packId: String, memberUid: String) {
        CloudPaths.packMembers(packId).document(memberUid).delete().awaitResult()
    }

    /** The owner deletes the Pack: every member, the code, then the Pack. */
    suspend fun delete(uid: String, pack: Pack) {
        CloudPaths.packMembers(pack.id).get().awaitResult().documents.forEach { it.reference.delete().awaitResult() }
        runCatching { CloudPaths.packCode(pack.code).delete().awaitResult() }
        CloudPaths.pack(pack.id).delete().awaitResult()
        CloudPaths.myPacks(uid).document(pack.id).delete().awaitResult()
    }

    /** Deleting an account: leave every Pack, and delete the ones it owns. */
    suspend fun removeAllFor(uid: String) {
        CloudPaths.myPacks(uid).get().awaitResult().documents.forEach { ref ->
            val pack = runCatching { get(ref.id) }.getOrNull()
            if (pack != null && pack.ownerUid == uid) runCatching { delete(uid, pack) }
            else runCatching { leave(uid, ref.id) }
            runCatching { ref.reference.delete().awaitResult() }
        }
    }
}
