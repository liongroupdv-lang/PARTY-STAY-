package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.CountryOption
import com.example.data.model.PartyStayCatalogDefaults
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
        seatCount: Int = 40
    ): Result<String> {
        val roomId = "room_${UUID.randomUUID().toString().take(12)}"
        val normalizedSeats = when (seatCount) {
            8, 16, 32, 40 -> seatCount
            else -> 40
        }
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("rooms").document(roomId)
            val batch = db.batch()
            val passwordClean = roomPassword.trim()
            val roomPayload = mapOf(
                "ownerId" to uid,
                "ownerName" to ownerProfile.nickname.ifBlank { "Party Host" },
                "ownerAvatarKey" to ownerProfile.avatarKey,
                "roomAvatarUri" to roomAvatarUri.take(500),
                "roomCoverUri" to roomCoverUri.take(500),
                "title" to title.trim().ifBlank { "${ownerProfile.nickname}'s Party" }.take(80),
                "announcement" to announcement.trim().take(240),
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
                "adminIds" to emptyList<String>(),
                "adminCanEditInfo" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            batch.set(roomRef, roomPayload)

            for (seatNum in 1..normalizedSeats) {
                val seatRef = roomRef.collection("seats").document("seat_$seatNum")
                val isHostSeat = seatNum == 1
                batch.set(
                    seatRef,
                    mapOf(
                        "roomId" to roomId,
                        "seatNumber" to seatNum,
                        "occupantUid" to if (isHostSeat) uid else "",
                        "occupantName" to if (isHostSeat) ownerProfile.nickname else "",
                        "occupantAvatarKey" to if (isHostSeat) ownerProfile.avatarKey else "",
                        "occupantVipLevel" to if (isHostSeat) ownerProfile.vipLevel else 0,
                        "occupantBadge" to if (isHostSeat) ownerProfile.officialBadge else "",
                        "occupantFrameId" to if (isHostSeat) ownerProfile.equippedFrameId else "",
                        "muted" to false,
                        "locked" to false,
                        "speaking" to false,
                        "hostUid" to uid,
                        "active" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            val msgRef = roomRef.collection("messages").document("msg_${UUID.randomUUID().toString().take(8)}")
            batch.set(
                msgRef,
                mapOf(
                    "roomId" to roomId,
                    "senderUid" to uid,
                    "senderName" to ownerProfile.nickname,
                    "senderVipLevel" to ownerProfile.vipLevel,
                    "text" to "Party Stay room opened with $normalizedSeats seats! Tap any empty seat to speak.",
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
            val existing = partRef.get().await()
            if (existing.exists() && existing.getBoolean("blocked") == true) {
                return Result.failure(IllegalStateException("You have been blocked from this room by the host."))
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
            val seatsCol = db.collection("rooms").document(roomId).collection("seats")
            val currentOccupied = seatsCol.whereEqualTo("occupantUid", uid).get().await()
            val targetRef = seatsCol.document(seatId)
            db.runTransaction { tx ->
                val targetSnap = tx.get(targetRef)
                val currentOccupant = targetSnap.getString("occupantUid").orEmpty()
                val locked = targetSnap.getBoolean("locked") == true
                if (locked) throw IllegalStateException("Seat is locked")
                if (currentOccupant.isNotBlank() && currentOccupant != uid) {
                    throw IllegalStateException("Seat already occupied")
                }
                currentOccupied.documents.filter { it.id != seatId }.forEach { prevDoc ->
                    tx.update(
                        prevDoc.reference,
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
                tx.update(
                    targetRef,
                    mapOf(
                        "occupantUid" to uid,
                        "occupantName" to profile.nickname,
                        "occupantAvatarKey" to profile.avatarKey,
                        "occupantVipLevel" to profile.vipLevel,
                        "occupantBadge" to profile.officialBadge,
                        "occupantFrameId" to profile.equippedFrameId,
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
            db.collection("rooms").document(roomId).collection("seats").document(seatId)
                .update(
                    mapOf(
                        "occupantUid" to target.userId,
                        "occupantName" to target.nickname,
                        "occupantAvatarKey" to target.avatarKey,
                        "occupantVipLevel" to target.vipLevel,
                        "occupantBadge" to target.officialBadge,
                        "occupantFrameId" to target.equippedFrameId,
                        "muted" to false,
                        "locked" to false,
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

    suspend fun clearSeat(roomId: String, seatId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("rooms").document(roomId).collection("seats").document(seatId)
                .update(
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
        adminCanEditInfo: Boolean
    ): Result<Unit> {
        return try {
            requireUserId()
            val cleanPass = roomPassword.trim()
            db.collection("rooms").document(roomId)
                .update(
                    mapOf(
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
                ).await()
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
            batch.update(
                roomRef.collection("participants").document(targetUid),
                mapOf("blocked" to true, "active" to false)
            )
            if (!seatIdToClear.isNullOrBlank()) {
                batch.update(
                    roomRef.collection("seats").document(seatIdToClear),
                    mapOf(
                        "occupantUid" to "",
                        "occupantName" to "",
                        "occupantAvatarKey" to "",
                        "occupantVipLevel" to 0,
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
}
