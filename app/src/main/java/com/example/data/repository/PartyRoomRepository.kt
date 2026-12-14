package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.CountryOption
import com.example.data.model.PartyStayCatalogDefaults
import com.example.data.model.RoomAnnouncement
import com.example.data.model.RoomBan
import com.example.data.model.RoomKickLog
import com.example.data.model.RoomMessage
import com.example.data.model.RoomParticipant
import com.example.data.model.RoomSeat
import com.example.data.model.UserPublicProfile
import com.example.data.model.VoiceRoom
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

class PartyRoomRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing rooms.")
    }

    fun observeRooms(): Flow<List<VoiceRoom>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms")
                .whereEqualTo("discoverable", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(VoiceRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.active }
                        .sortedByDescending { it.heatScore }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.LIST, "rooms")
                    }
                    throw error
                }
        )
    }

    fun observeRoom(roomId: String): Flow<VoiceRoom?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId)
                .snapshots()
                .map { it.toObject(VoiceRoom::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.GET, "rooms/$roomId")
                    }
                    throw error
                }
        )
    }

    fun observeSeats(roomId: String): Flow<List<RoomSeat>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId).collection("seats")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomSeat::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.seatNumber }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.LIST, "rooms/$roomId/seats")
                    }
                    throw error
                }
        )
    }

    fun observeRoomMessages(roomId: String): Flow<List<RoomMessage>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId).collection("messages")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                        .takeLast(80)
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.LIST, "rooms/$roomId/messages")
                    }
                    throw error
                }
        )
    }

    fun observeParticipants(roomId: String): Flow<List<RoomParticipant>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId).collection("participants")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(RoomParticipant::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.LIST, "rooms/$roomId/participants")
                    }
                    throw error
                }
        )
    }

    fun observeRoomAnnouncements(roomId: String): Flow<List<RoomAnnouncement>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId).collection("announcements")
                .orderBy("updatedAtMillis", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(RoomAnnouncement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.LIST, "rooms/$roomId/announcements")
                    }
                    throw error
                }
        )
    }

    fun observeRoomKickLogs(roomId: String): Flow<List<RoomKickLog>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId).collection("kick_logs")
                .orderBy("createdAtMillis", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(RoomKickLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.LIST, "rooms/$roomId/kick_logs")
                    }
                    throw error
                }
        )
    }

    fun observeRoomBans(roomId: String): Flow<List<RoomBan>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("rooms").document(roomId).collection("bans")
                .orderBy("kickedAtMillis", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(RoomBan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(error, OperationType.LIST, "rooms/$roomId/bans")
                    }
                    throw error
                }
        )
    }

    suspend fun createRoom(
        ownerProfile: UserPublicProfile,
        title: String,
        category: String,
        announcement: String,
        backgroundTheme: String,
        roomPassword: String,
        countryOption: CountryOption = PartyStayCatalogDefaults.detectCountry(ownerProfile.countryName, ownerProfile.countryCode, ownerProfile.countryFlag),
        roomAvatarUri: String = "",
        roomCoverUri: String = "",
        @Suppress("UNUSED_PARAMETER") seatCount: Int = 40
    ): Result<String> {
        val roomId = "room_${UUID.randomUUID().toString().take(12)}"
        val roomCode = ownerProfile.partyId.ifBlank { (100000000 + kotlin.math.abs(roomId.hashCode()) % 899999999).toString() }
        val normalizedSeats = 40
        val cleanAnnouncement = announcement.trim().ifBlank { "Welcome to Party Stay ❤️\nBe respectful and enjoy the voice chat!" }.take(240)
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("rooms").document(roomId)
            val batch = db.batch()
            val passwordClean = roomPassword.trim()
            val now = System.currentTimeMillis()
            val roomPayload = mapOf(
                "roomCode" to roomCode,
                "ownerId" to uid,
                "ownerName" to ownerProfile.nickname.ifBlank { "Party Host" },
                "ownerAvatarKey" to ownerProfile.avatarKey,
                "roomAvatarUri" to roomAvatarUri.take(500),
                "roomCoverUri" to roomCoverUri.take(500),
                "title" to title.trim().ifBlank { "${ownerProfile.nickname}'s Party" }.take(80),
                "announcement" to cleanAnnouncement,
                "category" to category,
                "countryCode" to countryOption.code,
                "countryName" to countryOption.name,
                "countryFlag" to countryOption.flag,
                "roomLevel" to 1,
                "heatScore" to 100L,
                "backgroundTheme" to backgroundTheme,
                "seatCount" to normalizedSeats,
                "passwordProtected" to passwordClean.isNotEmpty(),
                "roomPassword" to passwordClean.take(20),
                "onlineCount" to 1,
                "active" to true,
                "discoverable" to true,
                "coHostIds" to emptyList<String>(),
                "superAdminIds" to emptyList<String>(),
                "adminIds" to emptyList<String>(),
                "moderatorIds" to emptyList<String>(),
                "adminCanEditInfo" to false,
                "createdAtMillis" to now,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(roomRef, roomPayload)

            for (seatNum in 0..39) {
                val seatRef = roomRef.collection("seats").document("seat_$seatNum")
                val isOwnerSeat = seatNum == 0
                batch.set(
                    seatRef,
                    mapOf(
                        "roomId" to roomId,
                        "seatNumber" to seatNum,
                        "occupantUid" to if (isOwnerSeat) uid else "",
                        "occupantName" to if (isOwnerSeat) ownerProfile.nickname else "",
                        "occupantAvatarKey" to if (isOwnerSeat) ownerProfile.avatarKey else "",
                        "occupantAvatarUri" to if (isOwnerSeat) ownerProfile.avatarUri else "",
                        "occupantVipLevel" to if (isOwnerSeat) ownerProfile.vipLevel else 0,
                        "occupantIsPremium" to if (isOwnerSeat) ownerProfile.premiumActive else false,
                        "occupantBadge" to if (isOwnerSeat) (ownerProfile.officialBadge.ifBlank { "Owner" }) else "",
                        "occupantFrameId" to if (isOwnerSeat) ownerProfile.equippedFrameId else "",
                        "occupantCountryFlag" to if (isOwnerSeat) ownerProfile.countryFlag else "",
                        "muted" to false,
                        "locked" to false,
                        "speaking" to false,
                        "hostUid" to uid,
                        "active" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val annRef = roomRef.collection("announcements").document("ann_initial")
            batch.set(
                annRef,
                mapOf(
                    "roomId" to roomId,
                    "authorUid" to uid,
                    "authorName" to ownerProfile.nickname.ifBlank { "Owner" },
                    "authorRole" to "Owner",
                    "authorAvatarKey" to ownerProfile.avatarKey,
                    "authorAvatarUri" to ownerProfile.avatarUri,
                    "message" to cleanAnnouncement,
                    "pinned" to true,
                    "createdAtMillis" to now,
                    "updatedAtMillis" to now
                )
            )

            val msgRef = roomRef.collection("messages").document("msg_${UUID.randomUUID().toString().take(8)}")
            batch.set(
                msgRef,
                mapOf(
                    "roomId" to roomId,
                    "senderUid" to uid,
                    "senderName" to ownerProfile.nickname,
                    "senderVipLevel" to ownerProfile.vipLevel,
                    "text" to "Party Stay room opened with 40 seats! Tap any empty seat to join.",
                    "type" to "system",
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(roomId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "rooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun joinRoom(roomId: String, profile: UserPublicProfile): Result<Unit> {
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("rooms").document(roomId)
            val partRef = roomRef.collection("participants").document(uid)
            val banRef = roomRef.collection("bans").document(uid)
            val banSnap = banRef.get().await()
            val existing = partRef.get().await()
            if ((banSnap.exists() && banSnap.getString("status") == "ACTIVE") ||
                (existing.exists() && existing.getBoolean("blocked") == true)
            ) {
                return Result.failure(
                    SecurityException("You are permanently kicked from this room until unbanned by a room admin.")
                )
            }
            val batch = db.batch()
            batch.set(
                partRef,
                mapOf(
                    "roomId" to roomId,
                    "uid" to uid,
                    "displayName" to profile.nickname,
                    "partyId" to profile.partyId,
                    "avatarKey" to profile.avatarKey,
                    "countryFlag" to profile.countryFlag,
                    "vipLevel" to profile.vipLevel,
                    "verifiedHost" to profile.officialBadge.isNotBlank(),
                    "blocked" to false,
                    "active" to true,
                    "joinedAt" to FieldValue.serverTimestamp()
                )
            )
            if (!existing.exists() || existing.getBoolean("active") != true) {
                batch.update(
                    roomRef,
                    mapOf(
                        "onlineCount" to FieldValue.increment(1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val msgRef = roomRef.collection("messages").document("join_${UUID.randomUUID().toString().take(8)}")
            batch.set(
                msgRef,
                mapOf(
                    "roomId" to roomId,
                    "senderUid" to uid,
                    "senderName" to profile.nickname,
                    "senderVipLevel" to profile.vipLevel,
                    "text" to "${profile.nickname} Joined Party",
                    "type" to "join",
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "rooms/$roomId/participants")
            Result.failure(e)
        }
    }

    suspend fun leaveRoom(roomId: String, seats: List<RoomSeat>): Result<Unit> {
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("rooms").document(roomId)
            val batch = db.batch()
            batch.update(
                roomRef.collection("participants").document(uid),
                mapOf("active" to false)
            )
            seats.filter { it.occupantUid == uid }.forEach { seat ->
                batch.update(
                    roomRef.collection("seats").document(seat.id.ifBlank { "seat_${seat.seatNumber}" }),
                    mapOf(
                        "occupantUid" to "",
                        "occupantName" to "",
                        "occupantAvatarKey" to "",
                        "occupantVipLevel" to 0,
                        "occupantBadge" to "",
                        "occupantFrameId" to "",
                        "muted" to false,
                        "speaking" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.update(
                roomRef,
                mapOf(
                    "onlineCount" to FieldValue.increment(-1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun takeSeat(roomId: String, seatId: String, profile: UserPublicProfile): Result<Unit> {
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("rooms").document(roomId)
            val banSnap = roomRef.collection("bans").document(uid).get().await()
            val partSnap = roomRef.collection("participants").document(uid).get().await()
            if ((banSnap.exists() && banSnap.getString("status") == "ACTIVE") ||
                (partSnap.exists() && partSnap.getBoolean("blocked") == true)
            ) {
                return Result.failure(SecurityException("You are permanently kicked from this room and cannot take a seat."))
            }
            val seatsCol = roomRef.collection("seats")
            val currentOccupied = seatsCol.whereEqualTo("occupantUid", uid).get().await()
            val targetRef = seatsCol.document(seatId)
            db.runTransaction { tx ->
                val targetSnap = tx.get(targetRef)
                val currentOccupant = targetSnap.getString("occupantUid").orEmpty()
                val locked = targetSnap.getBoolean("locked") == true
                if (locked) throw IllegalStateException("This seat is no longer available.")
                if (currentOccupant.isNotBlank() && currentOccupant != uid) {
                    throw IllegalStateException("This seat is no longer available.")
                }
                currentOccupied.documents.filter { it.id != seatId }.forEach { prevDoc ->
                    tx.update(
                        prevDoc.reference,
                        mapOf(
                            "occupantUid" to "",
                            "occupantName" to "",
                            "occupantAvatarKey" to "",
                            "occupantAvatarUri" to "",
                            "occupantVipLevel" to 0,
                            "occupantIsPremium" to false,
                            "occupantBadge" to "",
                            "occupantFrameId" to "",
                            "occupantCountryFlag" to "",
                            "muted" to false,
                            "speaking" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.update(
                    targetRef,
                    mapOf(
                        "occupantUid" to uid,
                        "occupantName" to profile.nickname,
                        "occupantAvatarKey" to profile.avatarKey,
                        "occupantAvatarUri" to profile.avatarUri,
                        "occupantVipLevel" to profile.vipLevel,
                        "occupantIsPremium" to profile.premiumActive,
                        "occupantBadge" to profile.officialBadge,
                        "occupantFrameId" to profile.equippedFrameId,
                        "occupantCountryFlag" to profile.countryFlag,
                        "muted" to false,
                        "speaking" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId/seats/$seatId")
            Result.failure(e)
        }
    }

    suspend fun inviteUserToSeat(roomId: String, seatId: String, target: UserPublicProfile): Result<Unit> {
        return try {
            requireUserId()
            val roomRef = db.collection("rooms").document(roomId)
            val banSnap = roomRef.collection("bans").document(target.userId).get().await()
            val partSnap = roomRef.collection("participants").document(target.userId).get().await()
            if ((banSnap.exists() && banSnap.getString("status") == "ACTIVE") ||
                (partSnap.exists() && partSnap.getBoolean("blocked") == true)
            ) {
                return Result.failure(SecurityException("This user is banned from the room and must be unbanned first."))
            }
            val seatsCol = roomRef.collection("seats")
            val currentOccupied = seatsCol.whereEqualTo("occupantUid", target.userId).get().await()
            val targetRef = seatsCol.document(seatId)
            db.runTransaction { tx ->
                val seatSnap = tx.get(targetRef)
                val occ = seatSnap.getString("occupantUid").orEmpty()
                if (occ.isNotBlank() && occ != target.userId) {
                    throw IllegalStateException("This seat is no longer available.")
                }
                currentOccupied.documents.filter { it.id != seatId }.forEach { prevDoc ->
                    tx.update(
                        prevDoc.reference,
                        mapOf(
                            "occupantUid" to "",
                            "occupantName" to "",
                            "occupantAvatarKey" to "",
                            "occupantAvatarUri" to "",
                            "occupantVipLevel" to 0,
                            "occupantIsPremium" to false,
                            "occupantBadge" to "",
                            "occupantFrameId" to "",
                            "occupantCountryFlag" to "",
                            "muted" to false,
                            "speaking" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                tx.update(
                    targetRef,
                    mapOf(
                        "occupantUid" to target.userId,
                        "occupantName" to target.nickname,
                        "occupantAvatarKey" to target.avatarKey,
                        "occupantAvatarUri" to target.avatarUri,
                        "occupantVipLevel" to target.vipLevel,
                        "occupantIsPremium" to target.premiumActive,
                        "occupantBadge" to target.officialBadge,
                        "occupantFrameId" to target.equippedFrameId,
                        "occupantCountryFlag" to target.countryFlag,
                        "muted" to false,
                        "locked" to false,
                        "speaking" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId/seats/$seatId")
            Result.failure(e)
        }
    }

    suspend fun clearSeat(roomId: String, seatId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).collection("seats").document(seatId)
                .update(
                    mapOf(
                        "occupantUid" to "",
                        "occupantName" to "",
                        "occupantAvatarKey" to "",
                        "occupantAvatarUri" to "",
                        "occupantVipLevel" to 0,
                        "occupantIsPremium" to false,
                        "occupantBadge" to "",
                        "occupantFrameId" to "",
                        "occupantCountryFlag" to "",
                        "muted" to false,
                        "speaking" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId/seats/$seatId")
            Result.failure(e)
        }
    }

    suspend fun toggleSeatMute(roomId: String, seatId: String, muted: Boolean): Result<Unit> {
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).collection("seats").document(seatId)
                .update(
                    mapOf(
                        "muted" to muted,
                        "speaking" to if (muted) false else false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId/seats/$seatId")
            Result.failure(e)
        }
    }

    suspend fun updateSpeakingState(roomId: String, seatId: String, speaking: Boolean): Result<Unit> {
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).collection("seats").document(seatId)
                .update(
                    mapOf(
                        "speaking" to speaking,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleSeatLock(roomId: String, seatId: String, locked: Boolean): Result<Unit> {
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).collection("seats").document(seatId)
                .update(
                    mapOf(
                        "locked" to locked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId/seats/$seatId")
            Result.failure(e)
        }
    }

    suspend fun updateRoomSettings(
        roomId: String,
        backgroundTheme: String,
        roomPassword: String,
        announcement: String,
        coHostIds: List<String>
    ): Result<Unit> {
        return try {
            requireUserId()
            val cleanPass = roomPassword.trim()
            db.collection("rooms").document(roomId)
                .update(
                    mapOf(
                        "backgroundTheme" to backgroundTheme,
                        "passwordProtected" to cleanPass.isNotEmpty(),
                        "roomPassword" to cleanPass.take(20),
                        "announcement" to announcement.take(240),
                        "coHostIds" to coHostIds.take(10),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun updateRoomFullInfo(
        roomId: String,
        title: String,
        announcement: String,
        roomAvatarUri: String,
        roomCoverUri: String,
        backgroundTheme: String,
        roomPassword: String,
        adminCanEditInfo: Boolean,
        discoverable: Boolean? = null
    ): Result<Unit> {
        return try {
            requireUserId()
            val cleanPass = roomPassword.trim()
            val payload = mutableMapOf<String, Any>(
                "title" to title.trim().take(80),
                "announcement" to announcement.trim().take(240),
                "roomAvatarUri" to roomAvatarUri.take(500),
                "roomCoverUri" to roomCoverUri.take(500),
                "backgroundTheme" to backgroundTheme,
                "passwordProtected" to cleanPass.isNotEmpty(),
                "roomPassword" to cleanPass.take(20),
                "adminCanEditInfo" to adminCanEditInfo,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (discoverable != null) {
                payload["discoverable"] = discoverable
            }
            db.collection("rooms").document(roomId)
                .update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun setRoomAdmin(roomId: String, targetUid: String, assign: Boolean): Result<Unit> {
        return try {
            requireUserId()
            val update = if (assign) {
                mapOf(
                    "adminIds" to FieldValue.arrayUnion(targetUid),
                    "coHostIds" to FieldValue.arrayUnion(targetUid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "adminIds" to FieldValue.arrayRemove(targetUid),
                    "coHostIds" to FieldValue.arrayRemove(targetUid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            db.collection("rooms").document(roomId).update(update).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun setRoomCoHost(roomId: String, targetUid: String, assign: Boolean): Result<Unit> {
        return try {
            requireUserId()
            val update = if (assign) {
                mapOf(
                    "coHostIds" to FieldValue.arrayUnion(targetUid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "coHostIds" to FieldValue.arrayRemove(targetUid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            db.collection("rooms").document(roomId).update(update).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun closeRoom(roomId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("rooms").document(roomId)
                .update(
                    mapOf(
                        "active" to false,
                        "discoverable" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun blockUserInRoom(roomId: String, targetUid: String, seatIdToClear: String?): Result<Unit> {
        return try {
            requireUserId()
            val roomRef = db.collection("rooms").document(roomId)
            val batch = db.batch()
            batch.set(
                roomRef.collection("participants").document(targetUid),
                mapOf("roomId" to roomId, "uid" to targetUid, "blocked" to true, "active" to false),
                com.google.firebase.firestore.SetOptions.merge()
            )
            if (!seatIdToClear.isNullOrBlank()) {
                batch.update(
                    roomRef.collection("seats").document(seatIdToClear),
                    mapOf(
                        "occupantUid" to "",
                        "occupantName" to "",
                        "occupantAvatarKey" to "",
                        "occupantAvatarUri" to "",
                        "occupantVipLevel" to 0,
                        "occupantIsPremium" to false,
                        "occupantBadge" to "",
                        "occupantFrameId" to "",
                        "occupantCountryFlag" to "",
                        "muted" to false,
                        "speaking" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId/participants/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun sendRoomChatMessage(
        roomId: String,
        sender: UserPublicProfile,
        text: String,
        type: String = "chat"
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val clean = text.trim()
            require(clean.isNotEmpty()) { "Message cannot be empty" }
            val msgId = "msg_${UUID.randomUUID().toString().take(10)}"
            db.collection("rooms").document(roomId).collection("messages").document(msgId)
                .set(
                    mapOf(
                        "roomId" to roomId,
                        "senderUid" to uid,
                        "senderName" to sender.nickname,
                        "senderVipLevel" to sender.vipLevel,
                        "text" to clean.take(300),
                        "type" to type,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "rooms/$roomId/messages")
            Result.failure(e)
        }
    }

    suspend fun setRoomRole(
        roomId: String,
        roleField: String,
        targetUid: String,
        assign: Boolean
    ): Result<Unit> {
        if (roleField !in listOf("superAdminIds", "adminIds", "moderatorIds")) {
            return Result.failure(IllegalArgumentException("Unsupported room role field."))
        }
        return try {
            requireUserId()
            val op = if (assign) FieldValue.arrayUnion(targetUid) else FieldValue.arrayRemove(targetUid)
            db.collection("rooms").document(roomId)
                .update(mapOf(roleField to op, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId")
            Result.failure(e)
        }
    }

    suspend fun saveRoomAnnouncement(
        roomId: String,
        actor: UserPublicProfile,
        actorRole: String,
        existingId: String,
        message: String,
        pinned: Boolean = true
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val cleanMsg = message.trim().take(240)
            require(cleanMsg.isNotEmpty()) { "Announcement cannot be empty." }
            val now = System.currentTimeMillis()
            val annId = existingId.ifBlank { "ann_${UUID.randomUUID().toString().take(10)}" }
            val roomRef = db.collection("rooms").document(roomId)
            val annRef = roomRef.collection("announcements").document(annId)
            val batch = db.batch()
            val payload = mutableMapOf<String, Any>(
                "roomId" to roomId,
                "authorUid" to uid,
                "authorName" to actor.nickname,
                "authorRole" to actorRole,
                "authorAvatarKey" to actor.avatarKey,
                "authorAvatarUri" to actor.avatarUri,
                "message" to cleanMsg,
                "pinned" to pinned,
                "updatedAtMillis" to now
            )
            if (existingId.isBlank()) payload["createdAtMillis"] = now
            batch.set(annRef, payload, com.google.firebase.firestore.SetOptions.merge())
            batch.update(roomRef, mapOf("announcement" to cleanMsg, "updatedAt" to FieldValue.serverTimestamp()))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "rooms/$roomId/announcements")
            Result.failure(e)
        }
    }

    suspend fun deleteRoomAnnouncement(roomId: String, announcementId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).collection("announcements").document(announcementId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "rooms/$roomId/announcements/$announcementId")
            Result.failure(e)
        }
    }

    suspend fun recordKickLog(
        roomId: String,
        actor: UserPublicProfile,
        actorRole: String,
        target: UserPublicProfile,
        reason: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val now = System.currentTimeMillis()
            val cleanReason = reason.trim().ifBlank { "Removed from voice room" }.take(200)
            val roomRef = db.collection("rooms").document(roomId)
            val logId = "kick_${UUID.randomUUID().toString().take(10)}"
            val batch = db.batch()
            batch.set(
                roomRef.collection("kick_logs").document(logId),
                mapOf(
                    "roomId" to roomId,
                    "actorUid" to uid,
                    "actorName" to actor.nickname,
                    "actorPartyId" to actor.partyId,
                    "actorAvatarKey" to actor.avatarKey,
                    "actorAvatarUri" to actor.avatarUri,
                    "actorRole" to actorRole,
                    "targetUid" to target.userId,
                    "targetName" to target.nickname,
                    "targetPartyId" to target.partyId,
                    "targetAvatarKey" to target.avatarKey,
                    "targetAvatarUri" to target.avatarUri,
                    "reason" to cleanReason,
                    "status" to "ACTIVE",
                    "unbannedByUid" to "",
                    "unbannedByName" to "",
                    "unbannedAtMillis" to 0L,
                    "createdAtMillis" to now
                )
            )
            batch.set(
                roomRef.collection("bans").document(target.userId),
                mapOf(
                    "roomId" to roomId,
                    "userId" to target.userId,
                    "targetName" to target.nickname,
                    "targetPartyId" to target.partyId,
                    "targetAvatarKey" to target.avatarKey,
                    "targetAvatarUri" to target.avatarUri,
                    "kickedByUid" to uid,
                    "kickedByName" to actor.nickname,
                    "kickedByPartyId" to actor.partyId,
                    "kickedByRole" to actorRole,
                    "reason" to cleanReason,
                    "status" to "ACTIVE",
                    "kickedAtMillis" to now,
                    "unbannedByUid" to "",
                    "unbannedByName" to "",
                    "unbannedAtMillis" to 0L
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "rooms/$roomId/kick_logs")
            Result.failure(e)
        }
    }

    suspend fun unkickUser(
        roomId: String,
        actor: UserPublicProfile,
        targetUid: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val now = System.currentTimeMillis()
            val roomRef = db.collection("rooms").document(roomId)
            val activeLogs = roomRef.collection("kick_logs")
                .whereEqualTo("targetUid", targetUid)
                .whereEqualTo("status", "ACTIVE")
                .get()
                .await()
            val partRef = roomRef.collection("participants").document(targetUid)
            val partSnap = partRef.get().await()
            val batch = db.batch()
            batch.set(
                roomRef.collection("bans").document(targetUid),
                mapOf(
                    "roomId" to roomId,
                    "userId" to targetUid,
                    "status" to "INACTIVE",
                    "unbannedByUid" to uid,
                    "unbannedByName" to actor.nickname,
                    "unbannedAtMillis" to now
                ),
                com.google.firebase.firestore.SetOptions.merge()
            )
            if (partSnap.exists()) {
                batch.update(partRef, mapOf("blocked" to false))
            }
            activeLogs.documents.forEach { logDoc ->
                batch.update(
                    logDoc.reference,
                    mapOf(
                        "status" to "INACTIVE",
                        "unbannedByUid" to uid,
                        "unbannedByName" to actor.nickname,
                        "unbannedAtMillis" to now
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomId/bans/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun clearKickLogs(roomId: String): Result<Unit> {
        return try {
            requireUserId()
            val snap = db.collection("rooms").document(roomId).collection("kick_logs").get().await()
            val batch = db.batch()
            snap.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "rooms/$roomId/kick_logs")
            Result.failure(e)
        }
    }
}
