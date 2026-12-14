package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.Agency
import com.example.data.model.AgencyEarningsRecord
import com.example.data.model.AgencyHost
import com.example.data.model.AgencyHostRemoval
import com.example.data.model.AgencyHostRequest
import com.example.data.model.AgencyHostTransfer
import com.example.data.model.AgencyInvitation
import com.example.data.model.AgencyNotice
import com.example.data.model.AgencyWithdrawalRequest
import com.example.data.model.AppConfig
import com.example.data.model.PartyRole
import com.example.data.model.UserPublicProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

/**
 * Firestore repository for all Agency Dashboard operations (invitations, host requests,
 * commissions/withdrawals, earnings, host transfers, removals, and strictly isolated notices).
 */
class AgencyFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUid(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Authentication required.")

    fun observeInvitations(agencyId: String): Flow<List<AgencyInvitation>> = flow {
        if (agencyId.isBlank()) { emit(emptyList()); return@flow }
        requireUid()
        emitAll(
            db.collection("agencies").document(agencyId).collection("invitations")
                .orderBy("createdAtMillis", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(AgencyInvitation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { e -> handleFirestoreError(e, OperationType.LIST, "agencies/$agencyId/invitations"); throw e }
        )
    }

    fun observeHostRequests(agencyId: String): Flow<List<AgencyHostRequest>> = flow {
        if (agencyId.isBlank()) { emit(emptyList()); return@flow }
        requireUid()
        emitAll(
            db.collection("agencies").document(agencyId).collection("host_requests")
                .orderBy("createdAtMillis", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(AgencyHostRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { e -> handleFirestoreError(e, OperationType.LIST, "agencies/$agencyId/host_requests"); throw e }
        )
    }

    fun observeWithdrawals(agencyId: String): Flow<List<AgencyWithdrawalRequest>> = flow {
        if (agencyId.isBlank()) { emit(emptyList()); return@flow }
        requireUid()
        emitAll(
            db.collection("agencies").document(agencyId).collection("withdrawals")
                .orderBy("createdAtMillis", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(AgencyWithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { e -> handleFirestoreError(e, OperationType.LIST, "agencies/$agencyId/withdrawals"); throw e }
        )
    }

    fun observeAllWithdrawalsAdmin(): Flow<List<AgencyWithdrawalRequest>> = flow {
        requireUid()
        emitAll(
            db.collectionGroup("withdrawals")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AgencyWithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMillis }
                }
                .catch { e -> handleFirestoreError(e, OperationType.LIST, "withdrawals"); throw e }
        )
    }

    fun observeEarnings(agencyId: String): Flow<List<AgencyEarningsRecord>> = flow {
        if (agencyId.isBlank()) { emit(emptyList()); return@flow }
        requireUid()
        emitAll(
            db.collection("agencies").document(agencyId).collection("earnings")
                .orderBy("createdAtMillis", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(AgencyEarningsRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { e -> handleFirestoreError(e, OperationType.LIST, "agencies/$agencyId/earnings"); throw e }
        )
    }

    fun observeTransfers(agencyId: String): Flow<List<AgencyHostTransfer>> = flow {
        if (agencyId.isBlank()) { emit(emptyList()); return@flow }
        requireUid()
        emitAll(
            db.collection("agency_transfers")
                .snapshots()
                .map { snap ->
                    snap.toObjects(AgencyHostTransfer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.fromAgencyId == agencyId || it.toAgencyId == agencyId }
                        .sortedByDescending { it.createdAtMillis }
                }
                .catch { e -> handleFirestoreError(e, OperationType.LIST, "agency_transfers"); throw e }
        )
    }

    fun observeAllTransfersAdmin(): Flow<List<AgencyHostTransfer>> = flow {
        requireUid()
        emitAll(
            db.collection("agency_transfers")
                .orderBy("createdAtMillis", Query.Direction.DESCENDING)
                .snapshots()
                .map { it.toObjects(AgencyHostTransfer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { e -> handleFirestoreError(e, OperationType.LIST, "agency_transfers"); throw e }
        )
    }

    fun observeIsolatedNotices(agencyId: String): Flow<List<AgencyNotice>> = flow {
        if (agencyId.isBlank()) { emit(emptyList()); return@flow }
        requireUid()
        emitAll(
            db.collection("agencies").document(agencyId).collection("notices")
                .orderBy("createdAtMillis", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AgencyNotice::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.agencyId == agencyId }
                }
                .catch { e -> handleFirestoreError(e, OperationType.LIST, "agencies/$agencyId/notices"); throw e }
        )
    }

    suspend fun findUserByPartyId(partyId: String): Result<UserPublicProfile?> {
        return try {
            requireUid()
            val snap = db.collection("user_public")
                .whereEqualTo("partyId", partyId.trim())
                .limit(1)
                .get()
                .await()
            val profile = snap.documents.firstOrNull()
                ?.toObject(UserPublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "user_public")
            Result.failure(e)
        }
    }

    suspend fun updateAgencyProfile(
        agencyId: String,
        newName: String,
        avatarKey: String,
        avatarUri: String,
        ownerContact: String
    ): Result<Unit> {
        return try {
            requireUid()
            db.collection("agencies").document(agencyId)
                .update(
                    mapOf(
                        "name" to newName.trim().take(40),
                        "avatarKey" to avatarKey.ifBlank { "fox_gold" },
                        "avatarUri" to avatarUri.trim(),
                        "ownerContact" to ownerContact.trim().take(80),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "agencies/$agencyId")
            Result.failure(e)
        }
    }

    suspend fun sendHostInvitation(agency: Agency, target: UserPublicProfile, note: String): Result<Unit> {
        return try {
            val uid = requireUid()
            val inviteId = "inv_${UUID.randomUUID().toString().take(10)}"
            val now = System.currentTimeMillis()
            val dupSnap = db.collection("agencies").document(agency.id).collection("invitations")
                .whereEqualTo("targetUid", target.userId)
                .whereEqualTo("status", "pending")
                .limit(1)
                .get()
                .await()
            if (!dupSnap.isEmpty) {
                return Result.failure(IllegalStateException("Pending invitation already exists for ${target.nickname}."))
            }
            db.collection("agencies").document(agency.id).collection("invitations").document(inviteId)
                .set(
                    mapOf(
                        "agencyId" to agency.id,
                        "agencyName" to agency.name,
                        "agencyCode" to agency.agencyCode,
                        "invitedByUid" to uid,
                        "targetUid" to target.userId,
                        "targetPartyId" to target.partyId,
                        "targetName" to target.nickname,
                        "targetAvatarKey" to target.avatarKey,
                        "note" to note.trim().take(180),
                        "status" to "pending",
                        "createdAtMillis" to now,
                        "updatedAtMillis" to now
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "agencies/${agency.id}/invitations")
            Result.failure(e)
        }
    }

    suspend fun reviewHostRequest(request: AgencyHostRequest, approve: Boolean): Result<Unit> {
        return try {
            val uid = requireUid()
            val now = System.currentTimeMillis()
            val agRef = db.collection("agencies").document(request.agencyId)
            val reqRef = agRef.collection("host_requests").document(request.id)
            val hostRef = agRef.collection("hosts").document(request.applicantUid)
            db.runTransaction { tx ->
                val reqSnap = tx.get(reqRef)
                if (reqSnap.getString("status") != "pending") {
                    throw IllegalStateException("Host request already processed.")
                }
                tx.update(reqRef, mapOf("status" to if (approve) "approved" else "rejected", "reviewedByUid" to uid, "updatedAtMillis" to now))
                if (approve) {
                    tx.set(
                        hostRef,
                        mapOf(
                            "agencyId" to request.agencyId,
                            "userId" to request.applicantUid,
                            "displayName" to request.applicantName,
                            "partyId" to request.applicantPartyId,
                            "avatarKey" to request.applicantAvatarKey,
                            "hostLevel" to request.applicantLevel.coerceAtLeast(1),
                            "earnedCoins" to 0L,
                            "liveHours" to 0,
                            "monthlyTargetCoins" to 20_000L,
                            "online" to true,
                            "status" to "active",
                            "active" to true
                        )
                    )
                    tx.update(agRef, mapOf("hostCount" to FieldValue.increment(1), "updatedAt" to FieldValue.serverTimestamp()))
                }
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "agencies/${request.agencyId}/host_requests")
            Result.failure(e)
        }
    }

    suspend fun submitOwnerWithdrawal(
        agency: Agency,
        requester: UserPublicProfile,
        amountUsdCents: Long,
        payoutMethod: String,
        payoutDestination: String,
        note: String,
        appConfig: AppConfig
    ): Result<Unit> {
        if (amountUsdCents <= 0L) return Result.failure(IllegalArgumentException("Amount must be positive."))
        if (amountUsdCents < appConfig.agencyMinWithdrawalUsdCents) {
            return Result.failure(IllegalArgumentException("Amount is below Admin minimum withdrawal."))
        }
        return try {
            val uid = requireUid()
            val now = System.currentTimeMillis()
            val wdId = "awd_${UUID.randomUUID().toString().take(10)}"
            val agRef = db.collection("agencies").document(agency.id)
            val wdRef = agRef.collection("withdrawals").document(wdId)
            val existing = agRef.collection("withdrawals")
                .whereEqualTo("requesterUid", uid)
                .whereEqualTo("requestScope", "agency_owner_usd")
                .whereEqualTo("status", "pending")
                .limit(1)
                .get()
                .await()
            if (!existing.isEmpty) {
                return Result.failure(IllegalStateException("A pending withdrawal request already exists."))
            }
            wdRef.set(
                mapOf(
                    "agencyId" to agency.id,
                    "agencyName" to agency.name,
                    "requesterUid" to uid,
                    "requesterName" to requester.nickname,
                    "requesterPartyId" to requester.partyId,
                    "requestScope" to "agency_owner_usd",
                    "amountUsdCents" to amountUsdCents,
                    "payoutMethod" to payoutMethod.trim().ifBlank { "USDT" },
                    "payoutDestination" to payoutDestination.trim().take(120),
                    "note" to note.trim().take(200),
                    "status" to "pending",
                    "reviewedByUid" to "",
                    "createdAtMillis" to now,
                    "updatedAtMillis" to now
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "agencies/${agency.id}/withdrawals")
            Result.failure(e)
        }
    }

    suspend fun reviewWithdrawal(withdrawal: AgencyWithdrawalRequest, approve: Boolean): Result<Unit> {
        return try {
            val uid = requireUid()
            val now = System.currentTimeMillis()
            val agRef = db.collection("agencies").document(withdrawal.agencyId)
            val wdRef = agRef.collection("withdrawals").document(withdrawal.id)
            db.runTransaction { tx ->
                val wdSnap = tx.get(wdRef)
                if (wdSnap.getString("status") != "pending") throw IllegalStateException("Already processed.")
                if (approve && withdrawal.requestScope == "agency_owner_usd") {
                    val agSnap = tx.get(agRef)
                    val balance = agSnap.getLong("availableBalanceUsdCents") ?: 0L
                    if (balance < withdrawal.amountUsdCents) throw IllegalStateException("Insufficient agency balance.")
                    tx.update(agRef, "availableBalanceUsdCents", balance - withdrawal.amountUsdCents)
                }
                tx.update(wdRef, mapOf("status" to if (approve) "approved" else "rejected", "reviewedByUid" to uid, "updatedAtMillis" to now))
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "agencies/${withdrawal.agencyId}/withdrawals")
            Result.failure(e)
        }
    }

    suspend fun requestHostTransfer(
        fromAgency: Agency,
        host: AgencyHost,
        destinationCodeOrId: String,
        reason: String
    ): Result<Unit> {
        return try {
            val uid = requireUid()
            val codeSnap = db.collection("agencies").whereEqualTo("agencyCode", destinationCodeOrId.trim()).limit(1).get().await()
            val dest = codeSnap.documents.firstOrNull()?.toObject(Agency::class.java)
                ?: db.collection("agencies").document(destinationCodeOrId.trim()).get().await().toObject(Agency::class.java)
                ?: return Result.failure(IllegalArgumentException("Destination agency not found."))
            if (dest.id == fromAgency.id) return Result.failure(IllegalArgumentException("Destination agency must be different."))
            val now = System.currentTimeMillis()
            val xfrId = "xfr_${UUID.randomUUID().toString().take(10)}"
            db.collection("agency_transfers").document(xfrId)
                .set(
                    mapOf(
                        "hostUid" to host.userId,
                        "hostName" to host.displayName,
                        "hostPartyId" to host.partyId,
                        "fromAgencyId" to fromAgency.id,
                        "fromAgencyName" to fromAgency.name,
                        "toAgencyId" to dest.id,
                        "toAgencyName" to dest.name,
                        "toAgencyCode" to dest.agencyCode,
                        "requestedByUid" to uid,
                        "reason" to reason.trim().take(200),
                        "status" to "pending",
                        "reviewedByUid" to "",
                        "createdAtMillis" to now,
                        "updatedAtMillis" to now
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "agency_transfers")
            Result.failure(e)
        }
    }

    suspend fun reviewHostTransfer(transfer: AgencyHostTransfer, approve: Boolean): Result<Unit> {
        return try {
            val uid = requireUid()
            val now = System.currentTimeMillis()
            val xfrRef = db.collection("agency_transfers").document(transfer.id)
            val fromAgRef = db.collection("agencies").document(transfer.fromAgencyId)
            val toAgRef = db.collection("agencies").document(transfer.toAgencyId)
            val oldHostRef = fromAgRef.collection("hosts").document(transfer.hostUid)
            val newHostRef = toAgRef.collection("hosts").document(transfer.hostUid)
            db.runTransaction { tx ->
                val xSnap = tx.get(xfrRef)
                if (xSnap.getString("status") != "pending") throw IllegalStateException("Already processed.")
                if (approve) {
                    val oldSnap = tx.get(oldHostRef)
                    val earned = oldSnap.getLong("earnedCoins") ?: 0L
                    val level = (oldSnap.getLong("hostLevel") ?: 1L).toInt()
                    tx.update(oldHostRef, mapOf("active" to false, "status" to "transferred", "removedAtMillis" to now))
                    tx.update(fromAgRef, "hostCount", FieldValue.increment(-1))
                    tx.set(
                        newHostRef,
                        mapOf(
                            "agencyId" to transfer.toAgencyId,
                            "userId" to transfer.hostUid,
                            "displayName" to transfer.hostName,
                            "partyId" to transfer.hostPartyId,
                            "hostLevel" to level,
                            "earnedCoins" to earned,
                            "status" to "active",
                            "active" to true
                        )
                    )
                    tx.update(toAgRef, "hostCount", FieldValue.increment(1))
                    tx.update(db.collection("user_public").document(transfer.hostUid), mapOf("agencyId" to transfer.toAgencyId, "agencyName" to transfer.toAgencyName))
                }
                tx.update(xfrRef, mapOf("status" to if (approve) "approved" else "rejected", "reviewedByUid" to uid, "updatedAtMillis" to now))
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "agency_transfers/${transfer.id}")
            Result.failure(e)
        }
    }

    suspend fun removeHost(agency: Agency, host: AgencyHost, reason: String): Result<Unit> {
        return try {
            val uid = requireUid()
            val now = System.currentTimeMillis()
            val agRef = db.collection("agencies").document(agency.id)
            val hostRef = agRef.collection("hosts").document(host.userId)
            val remRef = agRef.collection("removals").document("rem_${UUID.randomUUID().toString().take(10)}")
            db.runTransaction { tx ->
                tx.update(hostRef, mapOf("active" to false, "status" to "removed", "removedAtMillis" to now))
                tx.update(agRef, "hostCount", FieldValue.increment(-1))
                tx.set(
                    remRef,
                    mapOf(
                        "agencyId" to agency.id,
                        "hostUid" to host.userId,
                        "hostName" to host.displayName,
                        "hostPartyId" to host.partyId,
                        "removedByUid" to uid,
                        "reason" to reason.trim().ifBlank { "Roster update" }.take(200),
                        "preservedEarningsCoins" to host.earnedCoins,
                        "createdAtMillis" to now
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "agencies/${agency.id}/hosts/${host.userId}")
            Result.failure(e)
        }
    }

    suspend fun saveNotice(
        agency: Agency,
        authorName: String,
        existingId: String,
        title: String,
        content: String,
        pinned: Boolean
    ): Result<Unit> {
        return try {
            val uid = requireUid()
            val now = System.currentTimeMillis()
            val noticeId = existingId.ifBlank { "not_${UUID.randomUUID().toString().take(10)}" }
            val ref = db.collection("agencies").document(agency.id).collection("notices").document(noticeId)
            val payload = mutableMapOf<String, Any>(
                "agencyId" to agency.id,
                "authorUid" to uid,
                "authorName" to authorName,
                "title" to title.trim().take(100),
                "content" to content.trim().take(1000),
                "pinned" to pinned,
                "updatedAtMillis" to now
            )
            if (existingId.isBlank()) payload["createdAtMillis"] = now
            ref.set(payload, com.google.firebase.firestore.SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "agencies/${agency.id}/notices")
            Result.failure(e)
        }
    }

    suspend fun deleteNotice(agencyId: String, noticeId: String): Result<Unit> {
        return try {
            requireUid()
            db.collection("agencies").document(agencyId).collection("notices").document(noticeId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "agencies/$agencyId/notices/$noticeId")
            Result.failure(e)
        }
    }
}
