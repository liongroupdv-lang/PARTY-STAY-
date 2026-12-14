package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.Agency
import com.example.data.model.AgencyHost
import com.example.data.model.AppConfig
import com.example.data.model.CountryOption
import com.example.data.model.DiamondAuditLog
import com.example.data.model.DiamondPackage
import com.example.data.model.DiamondTransaction
import com.example.data.model.DiamondTransactionStatus
import com.example.data.model.DiamondTransactionType
import com.example.data.model.Family
import com.example.data.model.FamilyMember
import com.example.data.model.FriendRequest
import com.example.data.model.GlobalCountryCatalog
import com.example.data.model.InventoryItem
import com.example.data.model.ModerationReport
import com.example.data.model.OfflineSeller
import com.example.data.model.PartyRole
import com.example.data.model.PartyStayCatalogDefaults
import com.example.data.model.PrivateChatMessage
import com.example.data.model.PrivateChatThread
import com.example.data.model.RechargePaymentMethod
import com.example.data.model.StoreCatalogItem
import com.example.data.model.UserAccount
import com.example.data.model.UserPublicProfile
import com.example.data.model.VisitorRecord
import com.example.data.model.WalletRequest
import com.example.data.model.WalletTransaction
import com.example.data.model.WelcomeRewardClaimRecord
import com.example.data.model.WelcomeRewardProgress
import com.example.data.model.WelcomeRewardTier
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

class WalletAndHubRepository(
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
            ?: throw IllegalStateException("User must be signed in before accessing data.")
    }

    fun observeAllPublicProfiles(): Flow<List<UserPublicProfile>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("user_public")
                .whereEqualTo("discoverable", true)
                .snapshots()
                .map { snap -> snap.toObjects(UserPublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "user_public")
                    throw error
                }
        )
    }

    fun observeInventory(userId: String): Flow<List<InventoryItem>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(userId).collection("inventory")
                .snapshots()
                .map { snap -> snap.toObjects(InventoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "users/$userId/inventory")
                    throw error
                }
        )
    }

    fun observeVisitors(userId: String): Flow<List<VisitorRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("user_public").document(userId).collection("visitors")
                .snapshots()
                .map { snap -> snap.toObjects(VisitorRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "user_public/$userId/visitors")
                    throw error
                }
        )
    }

    fun observeCatalog(): Flow<List<StoreCatalogItem>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("store_catalog")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    val remote = snap.toObjects(StoreCatalogItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    if (remote.isEmpty()) PartyStayCatalogDefaults.officialStarterCatalog else remote
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "store_catalog")
                    throw error
                }
        )
    }

    fun observeTransactions(userId: String): Flow<List<WalletTransaction>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("wallet_transactions")
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "wallet_transactions")
                    throw error
                }
        )
    }

    fun observeMyWalletRequests(userId: String): Flow<List<WalletRequest>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("wallet_requests")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap -> snap.toObjects(WalletRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "wallet_requests")
                    throw error
                }
        )
    }

    fun observeFamilies(): Flow<List<Family>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("families")
                .whereEqualTo("discoverable", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Family::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.totalGlory }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "families")
                    throw error
                }
        )
    }

    fun observeFamilyMembers(familyId: String): Flow<List<FamilyMember>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("families").document(familyId).collection("members")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap -> snap.toObjects(FamilyMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "families/$familyId/members")
                    throw error
                }
        )
    }

    fun observeAgencies(): Flow<List<Agency>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("agencies")
                .whereEqualTo("discoverable", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Agency::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.monthlyGlory }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "agencies")
                    throw error
                }
        )
    }

    fun observeAgencyHosts(agencyId: String): Flow<List<AgencyHost>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("agencies").document(agencyId).collection("hosts")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap -> snap.toObjects(AgencyHost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "agencies/$agencyId/hosts")
                    throw error
                }
        )
    }

    fun observeChats(userId: String): Flow<List<PrivateChatThread>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("chats")
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PrivateChatThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "chats")
                    throw error
                }
        )
    }

    fun observeChatMessages(chatId: String): Flow<List<PrivateChatMessage>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("chats").document(chatId).collection("messages")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PrivateChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "chats/$chatId/messages")
                    throw error
                }
        )
    }

    fun observeFriendRequests(userId: String): Flow<List<FriendRequest>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("friend_requests")
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { snap -> snap.toObjects(FriendRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "friend_requests")
                    throw error
                }
        )
    }

    fun observeAppConfig(): Flow<AppConfig> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("app_config").document("global")
                .snapshots()
                .map { snap ->
                    val cfg = snap.toObject(AppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: AppConfig()
                    if (cfg.welcomeRewards.size == 7) cfg else cfg.copy(welcomeRewards = PartyStayCatalogDefaults.defaultWelcomeRewards)
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.GET, "app_config/global")
                    emit(AppConfig())
                }
        )
    }

    fun observeWelcomeProgress(userId: String): Flow<WelcomeRewardProgress?> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(userId)
                .collection("welcome_rewards").document("progress")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(WelcomeRewardProgress::class.java) else null
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.GET, "users/$userId/welcome_rewards/progress")
                    emit(null)
                }
        )
    }

    fun observeWelcomeClaims(userId: String): Flow<List<WelcomeRewardClaimRecord>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users").document(userId)
                .collection("welcome_claims")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WelcomeRewardClaimRecord::class.java).sortedBy { it.dayNumber }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "users/$userId/welcome_claims")
                    emit(emptyList())
                }
        )
    }

    suspend fun markWelcomePopupShown(userId: String, shownDay: Int): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(uid == userId) { "Unauthorized" }
            val ref = db.collection("users").document(userId).collection("welcome_rewards").document("progress")
            val snap = ref.get().await()
            if (snap.exists()) {
                val currentDay = (snap.getLong("lastPopupShownDay") ?: 0L).toInt()
                if (shownDay > currentDay) {
                    ref.update(
                        mapOf(
                            "lastPopupShownDay" to shownDay.coerceIn(1, WelcomeRewardProgress.TOTAL_WELCOME_DAYS),
                            "updatedAtMillis" to System.currentTimeMillis()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun claimWelcomeRewardDay(
        userId: String,
        deviceInstallId: String
    ): Result<WelcomeRewardClaimRecord> {
        return try {
            val uid = requireUserId()
            require(uid == userId) { "Unauthorized reward claim." }
            val userRef = db.collection("users").document(uid)
            val progressRef = userRef.collection("welcome_rewards").document("progress")
            val configSnap = db.collection("app_config").document("global").get().await()
            val config = configSnap.toObject(AppConfig::class.java) ?: AppConfig()
            val tiers = if (config.welcomeRewards.size == 7) config.welcomeRewards else PartyStayCatalogDefaults.defaultWelcomeRewards

            val record = db.runTransaction { transaction ->
                val userSnap = transaction.get(userRef)
                if (!userSnap.exists()) throw IllegalStateException("Account not found.")
                if (userSnap.getBoolean("banned") == true) throw SecurityException("Account is banned.")
                if (userSnap.getBoolean("welcomeRewardEligible") != true) {
                    throw SecurityException("Only newly registered accounts are eligible.")
                }

                val progSnap = transaction.get(progressRef)
                if (!progSnap.exists() || progSnap.getBoolean("eligible") != true) {
                    throw SecurityException("Welcome reward track not eligible.")
                }
                if (progSnap.getBoolean("completed") == true) {
                    throw IllegalStateException("7-Day Welcome Reward already completed.")
                }

                val claimedDays = (progSnap.get("claimedDays") as? List<*>)
                    ?.mapNotNull { (it as? Number)?.toInt() }
                    .orEmpty()
                val nextDay = (1..WelcomeRewardProgress.TOTAL_WELCOME_DAYS).firstOrNull { it !in claimedDays }
                    ?: throw IllegalStateException("All 7 days already claimed.")

                val registeredAt = progSnap.getLong("registeredAtMillis") ?: 0L
                val nowMillis = System.currentTimeMillis()
                val elapsedDays = ((nowMillis - registeredAt).coerceAtLeast(0L) / WelcomeRewardProgress.ONE_DAY_MILLIS).toInt()
                val unlockedDay = (elapsedDays + 1).coerceIn(1, WelcomeRewardProgress.TOTAL_WELCOME_DAYS)
                if (nextDay > unlockedDay) {
                    throw IllegalStateException("Day $nextDay reward is not available yet.")
                }

                val claimRef = userRef.collection("welcome_claims").document("day_$nextDay")
                if (transaction.get(claimRef).exists()) {
                    throw IllegalStateException("Day $nextDay already claimed.")
                }

                val tier = tiers.firstOrNull { it.dayNumber == nextDay }
                    ?: PartyStayCatalogDefaults.defaultWelcomeRewards.first { it.dayNumber == nextDay }
                val txId = "welcome_${uid.take(8)}_d${nextDay}_${UUID.randomUUID().toString().take(6)}"
                val curCoins = userSnap.getLong("coins") ?: 0L
                val curDiamonds = userSnap.getLong("diamonds") ?: 0L

                transaction.update(
                    userRef,
                    mapOf(
                        "coins" to (curCoins + tier.coinsAmount.coerceAtLeast(0L)),
                        "diamonds" to (curDiamonds + tier.diamondsAmount.coerceAtLeast(0L)),
                        "lastTxId" to txId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val updatedClaimed = (claimedDays + nextDay).distinct().sorted()
                val completed = nextDay >= WelcomeRewardProgress.TOTAL_WELCOME_DAYS ||
                    updatedClaimed.size >= WelcomeRewardProgress.TOTAL_WELCOME_DAYS

                transaction.update(
                    progressRef,
                    mapOf(
                        "claimedDays" to updatedClaimed,
                        "lastPopupShownDay" to maxOf((progSnap.getLong("lastPopupShownDay") ?: 0L).toInt(), nextDay),
                        "completed" to completed,
                        "updatedAtMillis" to nowMillis
                    )
                )

                val summary = listOfNotNull(
                    tier.coinsAmount.takeIf { it > 0L }?.let { "+$it Coins" },
                    tier.diamondsAmount.takeIf { it > 0L }?.let { "+$it Diamonds" },
                    tier.itemName.takeIf { it.isNotBlank() && tier.rewardType != "coins" }
                ).joinToString(" • ").ifBlank { tier.title }

                val claimMap = mapOf(
                    "userId" to uid,
                    "dayNumber" to nextDay,
                    "rewardTitle" to tier.title,
                    "rewardSummary" to summary,
                    "coinsGranted" to tier.coinsAmount,
                    "diamondsGranted" to tier.diamondsAmount,
                    "itemId" to tier.itemId,
                    "durationDays" to tier.durationDays,
                    "claimedAtMillis" to nowMillis,
                    "deviceInstallId" to deviceInstallId,
                    "txId" to txId
                )
                transaction.set(claimRef, claimMap)

                transaction.set(
                    db.collection("wallet_transactions").document(txId),
                    mapOf(
                        "userId" to uid,
                        "counterpartyUid" to "system_welcome",
                        "counterpartyName" to "Party Stay Welcome",
                        "type" to "welcome_reward",
                        "currency" to if (tier.coinsAmount > 0L || tier.diamondsAmount == 0L) "coins" else "diamonds",
                        "amount" to (tier.coinsAmount + tier.diamondsAmount).coerceAtLeast(1L),
                        "note" to "Day $nextDay Daily Reward: $summary",
                        "participantUids" to listOf(uid),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                if (tier.itemId.isNotBlank()) {
                    val expiry = if (tier.durationDays > 0) {
                        nowMillis + tier.durationDays.toLong() * WelcomeRewardProgress.ONE_DAY_MILLIS
                    } else 0L
                    transaction.set(
                        userRef.collection("inventory").document(tier.itemId),
                        mapOf(
                            "itemId" to tier.itemId,
                            "userId" to uid,
                            "category" to tier.itemCategory.ifBlank { "gift" },
                            "name" to tier.itemName.ifBlank { tier.title },
                            "iconKey" to tier.iconKey,
                            "quantity" to 1,
                            "equipped" to (tier.itemCategory in listOf("frame", "vehicle")),
                            "expiresAtMillis" to expiry,
                            "acquiredAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                WelcomeRewardClaimRecord(
                    id = "day_$nextDay",
                    userId = uid,
                    dayNumber = nextDay,
                    rewardTitle = tier.title,
                    rewardSummary = summary,
                    coinsGranted = tier.coinsAmount,
                    diamondsGranted = tier.diamondsAmount,
                    itemId = tier.itemId,
                    durationDays = tier.durationDays,
                    claimedAtMillis = nowMillis,
                    deviceInstallId = deviceInstallId,
                    txId = txId
                )
            }.await()
            Result.success(record)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId/welcome_claims")
            Result.failure(e)
        }
    }

    // --- WALLET, GIFTING & STORE ---

    suspend fun sendGiftInRoom(
        roomId: String,
        senderAccount: UserAccount,
        senderProfile: UserPublicProfile,
        recipientUid: String,
        recipientName: String,
        gift: StoreCatalogItem,
        quantity: Int,
        fromBackpack: Boolean
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val totalDiamonds = gift.priceDiamonds * quantity
            require(quantity in 1..999) { "Invalid gift quantity" }
            if (!fromBackpack) {
                require(senderAccount.diamonds >= totalDiamonds) { "Insufficient diamonds. Exchange earnings or request a top-up." }
            }
            val txId = "tx_${UUID.randomUUID().toString().take(12)}"
            val senderRef = db.collection("users").document(uid)
            val txRef = db.collection("wallet_transactions").document(txId)
            val msgRef = db.collection("rooms").document(roomId).collection("messages")
                .document("gift_${UUID.randomUUID().toString().take(10)}")
            val roomRef = db.collection("rooms").document(roomId)

            val batch = db.batch()
            if (fromBackpack) {
                val invRef = senderRef.collection("inventory").document(gift.id)
                val invSnap = invRef.get().await()
                val currentQty = (invSnap.getLong("quantity") ?: 0L).toInt()
                require(currentQty >= quantity) { "Not enough ${gift.name} in Backpack." }
                batch.update(invRef, mapOf("quantity" to (currentQty - quantity)))
            } else {
                batch.update(
                    senderRef,
                    mapOf(
                        "diamonds" to (senderAccount.diamonds - totalDiamonds),
                        "lastTxId" to txId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (recipientUid != uid && recipientUid.isNotBlank() && totalDiamonds > 0) {
                val recipientRef = db.collection("users").document(recipientUid)
                val earnedCents = (totalDiamonds / 10L).coerceAtLeast(1L)
                batch.update(
                    recipientRef,
                    mapOf(
                        "earningsUsdCents" to FieldValue.increment(earnedCents),
                        "lastTxId" to txId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "counterpartyUid" to recipientUid.ifBlank { uid },
                    "counterpartyName" to recipientName,
                    "type" to "gift_sent",
                    "currency" to "diamonds",
                    "amount" to totalDiamonds.coerceAtLeast(1L),
                    "note" to "Sent $quantity x ${gift.name} to $recipientName",
                    "participantUids" to listOf(uid, recipientUid.ifBlank { uid }).distinct(),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                msgRef,
                mapOf(
                    "roomId" to roomId,
                    "senderUid" to uid,
                    "senderName" to senderProfile.nickname,
                    "senderVipLevel" to senderProfile.vipLevel,
                    "text" to "sent $quantity x ${gift.name} to $recipientName!",
                    "type" to "gift",
                    "giftId" to gift.id,
                    "giftName" to gift.name,
                    "giftCount" to quantity,
                    "active" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                roomRef,
                mapOf(
                    "heatScore" to FieldValue.increment(totalDiamonds.coerceAtLeast(10L)),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "rooms/$roomId/gifts")
            Result.failure(e)
        }
    }

    suspend fun exchangeEarningsForDiamonds(
        senderAccount: UserAccount,
        usdCentsToSpend: Long,
        diamondRatePerUsd: Int,
        recipientUid: String?,
        recipientName: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(usdCentsToSpend in 100..senderAccount.earningsUsdCents) {
                "Minimum exchange is $1.00 and cannot exceed your balance."
            }
            val diamondsOut = (usdCentsToSpend * diamondRatePerUsd) / 100L
            require(diamondsOut > 0) { "Exchange amount too small." }
            val txId = "tx_${UUID.randomUUID().toString().take(12)}"
            val batch = db.batch()
            val senderRef = db.collection("users").document(uid)

            if (recipientUid.isNullOrBlank() || recipientUid == uid) {
                batch.update(
                    senderRef,
                    mapOf(
                        "earningsUsdCents" to (senderAccount.earningsUsdCents - usdCentsToSpend),
                        "diamonds" to (senderAccount.diamonds + diamondsOut),
                        "lastTxId" to txId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                // Spend from sender earningsUsdCents? Rule only permits diamonds/coins <= existing or earnings -> self diamonds.
                // Let's convert earnings -> self diamonds or transfer existing diamonds cleanly!
                return transferDiamondsToUser(senderAccount, diamondsOut, recipientUid, recipientName)
            }

            batch.set(
                db.collection("wallet_transactions").document(txId),
                mapOf(
                    "userId" to uid,
                    "counterpartyUid" to uid,
                    "counterpartyName" to recipientName,
                    "type" to "diamond_exchange",
                    "currency" to "diamonds",
                    "amount" to diamondsOut,
                    "note" to "Exchanged $${usdCentsToSpend / 100}.${(usdCentsToSpend % 100).toString().padStart(2, '0')} for $diamondsOut diamonds",
                    "participantUids" to listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/exchange")
            Result.failure(e)
        }
    }

    suspend fun transferDiamondsToUser(
        senderAccount: UserAccount,
        diamondsAmount: Long,
        recipientUid: String,
        recipientName: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(recipientUid != uid) { "Cannot transfer to yourself." }
            require(diamondsAmount in 1..senderAccount.diamonds) { "Insufficient diamonds for transfer." }
            val txId = "tx_${UUID.randomUUID().toString().take(12)}"
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "diamonds" to (senderAccount.diamonds - diamondsAmount),
                    "lastTxId" to txId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("users").document(recipientUid),
                mapOf(
                    "diamonds" to FieldValue.increment(diamondsAmount),
                    "lastTxId" to txId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                db.collection("wallet_transactions").document(txId),
                mapOf(
                    "userId" to uid,
                    "counterpartyUid" to recipientUid,
                    "counterpartyName" to recipientName,
                    "type" to "transfer_out",
                    "currency" to "diamonds",
                    "amount" to diamondsAmount,
                    "note" to "Transferred $diamondsAmount diamonds to $recipientName",
                    "participantUids" to listOf(uid, recipientUid),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/transfer")
            Result.failure(e)
        }
    }

    suspend fun purchaseStoreItem(account: UserAccount, profile: UserPublicProfile, item: StoreCatalogItem): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(account.coins >= item.priceCoins) { "Insufficient coins." }
            require(account.diamonds >= item.priceDiamonds) { "Insufficient diamonds." }
            val txId = "tx_${UUID.randomUUID().toString().take(12)}"
            val batch = db.batch()
            val userRef = db.collection("users").document(uid)
            batch.update(
                userRef,
                mapOf(
                    "coins" to (account.coins - item.priceCoins),
                    "diamonds" to (account.diamonds - item.priceDiamonds),
                    "lastTxId" to txId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val invRef = userRef.collection("inventory").document(item.id)
            batch.set(
                invRef,
                mapOf(
                    "itemId" to item.id,
                    "userId" to uid,
                    "category" to item.category,
                    "name" to item.name,
                    "iconKey" to item.iconKey,
                    "quantity" to 1,
                    "equipped" to (item.category in listOf("vehicle", "frame", "vip")),
                    "acquiredAt" to FieldValue.serverTimestamp()
                )
            )
            val pubUpdates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            when (item.category) {
                "vehicle" -> pubUpdates["equippedVehicleId"] = item.id
                "frame" -> pubUpdates["equippedFrameId"] = item.id
                "vip" -> {
                    val lvl = item.id.removePrefix("vip_").toIntOrNull() ?: 1
                    pubUpdates["vipLevel"] = maxOf(profile.vipLevel, lvl)
                }
            }
            batch.update(db.collection("user_public").document(uid), pubUpdates)
            batch.set(
                db.collection("wallet_transactions").document(txId),
                mapOf(
                    "userId" to uid,
                    "counterpartyUid" to uid,
                    "counterpartyName" to "Party Stay Store",
                    "type" to "store_purchase",
                    "currency" to if (item.priceCoins > 0) "coins" else "diamonds",
                    "amount" to (item.priceCoins + item.priceDiamonds).coerceAtLeast(1L),
                    "note" to "Purchased ${item.name}",
                    "participantUids" to listOf(uid),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "store/purchase")
            Result.failure(e)
        }
    }

    suspend fun equipInventoryItem(profile: UserPublicProfile, item: InventoryItem): Result<Unit> {
        return try {
            val uid = requireUserId()
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            when (item.category) {
                "vehicle" -> updates["equippedVehicleId"] = item.itemId
                "frame" -> updates["equippedFrameId"] = item.itemId
            }
            db.collection("user_public").document(uid).update(updates).await()
            db.collection("users").document(uid).collection("inventory").document(item.itemId)
                .update(mapOf("equipped" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "inventory/equip")
            Result.failure(e)
        }
    }

    suspend fun submitWalletRequest(
        profile: UserPublicProfile,
        requestType: String,
        amount: Long,
        note: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(amount in 1..1000000) { "Amount must be between 1 and 1,000,000" }
            val reqId = "req_${UUID.randomUUID().toString().take(10)}"
            db.collection("wallet_requests").document(reqId)
                .set(
                    mapOf(
                        "userId" to uid,
                        "userName" to profile.nickname,
                        "partyId" to profile.partyId,
                        "requestType" to requestType,
                        "amount" to amount,
                        "referenceNote" to note.take(160),
                        "status" to "pending",
                        "reviewedBy" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "wallet_requests")
            Result.failure(e)
        }
    }

    // --- SOCIAL, CHAT, PROFILE, FAMILIES, AGENCIES ---

    suspend fun findUserByExactPartyId(partyId: String): UserPublicProfile? {
        val clean = partyId.trim()
        if (clean.isEmpty()) return null
        return try {
            requireUserId()
            val snap = db.collection("user_public")
                .whereEqualTo("discoverable", true)
                .whereEqualTo("partyId", clean)
                .limit(1)
                .get()
                .await()
            snap.toObjects(UserPublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .firstOrNull()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchPublicProfileByUidOrPartyId(uidOrPartyId: String): UserPublicProfile? {
        val clean = uidOrPartyId.trim()
        if (clean.isEmpty()) return null
        return try {
            requireUserId()
            val docSnap = db.collection("user_public").document(clean).get().await()
            if (docSnap.exists()) {
                return docSnap.toObject(UserPublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            findUserByExactPartyId(clean)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    suspend fun updateUserCountry(country: CountryOption): Result<Unit> {
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "countryCode" to country.code,
                    "countryName" to country.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("user_public").document(uid),
                mapOf(
                    "countryCode" to country.code,
                    "countryName" to country.name,
                    "countryFlag" to country.flag,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "user_public/country")
            Result.failure(e)
        }
    }

    suspend fun updateOwnProfile(
        nickname: String,
        bio: String,
        avatarUri: String?,
        voiceBioSec: Int?
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val map = mutableMapOf<String, Any?>(
                "nickname" to nickname.trim().take(40),
                "bio" to bio.trim().take(240),
                "avatarUri" to avatarUri,
                "voiceBioDurationSec" to voiceBioSec,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("user_public").document(uid).update(map).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "user_public")
            Result.failure(e)
        }
    }

    suspend fun followUser(currentProfile: UserPublicProfile, target: UserPublicProfile): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(uid != target.userId) { "Cannot follow yourself" }
            val followRef = db.collection("user_public").document(target.userId)
                .collection("follows").document(uid)
            val snap = followRef.get().await()
            val batch = db.batch()
            if (snap.exists() && snap.getBoolean("active") == true) {
                batch.update(followRef, mapOf("active" to false))
                batch.update(db.collection("user_public").document(target.userId), mapOf("followersCount" to FieldValue.increment(-1), "updatedAt" to FieldValue.serverTimestamp()))
                batch.update(db.collection("user_public").document(uid), mapOf("followingCount" to FieldValue.increment(-1), "updatedAt" to FieldValue.serverTimestamp()))
            } else {
                batch.set(
                    followRef,
                    mapOf(
                        "followerUid" to uid,
                        "followerName" to currentProfile.nickname,
                        "targetUid" to target.userId,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(db.collection("user_public").document(target.userId), mapOf("followersCount" to FieldValue.increment(1), "updatedAt" to FieldValue.serverTimestamp()))
                batch.update(db.collection("user_public").document(uid), mapOf("followingCount" to FieldValue.increment(1), "updatedAt" to FieldValue.serverTimestamp()))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "follows")
            Result.failure(e)
        }
    }

    suspend fun recordProfileVisit(visitor: UserPublicProfile, targetUid: String): Result<Unit> {
        if (visitor.userId == targetUid) return Result.success(Unit)
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            batch.set(
                db.collection("user_public").document(targetUid).collection("visitors").document(uid),
                mapOf(
                    "visitorUid" to uid,
                    "visitorName" to visitor.nickname,
                    "visitorAvatarKey" to visitor.avatarKey,
                    "visitorVipLevel" to visitor.vipLevel,
                    "visitedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("user_public").document(targetUid),
                mapOf("visitorsCount" to FieldValue.increment(1), "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPrivateMessage(
        sender: UserPublicProfile,
        recipient: UserPublicProfile,
        text: String
    ): Result<String> {
        val clean = text.trim()
        if (clean.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty"))
        val uid = requireUserId()
        val ids = listOf(uid, recipient.userId).sorted()
        val chatId = "${ids[0]}_${ids[1]}"
        return try {
            val chatRef = db.collection("chats").document(chatId)
            val msgRef = chatRef.collection("messages").document("m_${UUID.randomUUID().toString().take(10)}")
            val batch = db.batch()
            batch.set(
                chatRef,
                mapOf(
                    "participantUids" to ids,
                    "participantNames" to listOf(sender.nickname, recipient.nickname),
                    "lastMessage" to clean.take(500),
                    "lastSenderUid" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                msgRef,
                mapOf(
                    "chatId" to chatId,
                    "senderUid" to uid,
                    "senderName" to sender.nickname,
                    "text" to clean.take(500),
                    "participantUids" to ids,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(chatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun sendFriendRequest(sender: UserPublicProfile, targetUid: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(uid != targetUid) { "Cannot add yourself as a friend" }
            val ids = listOf(uid, targetUid).sorted()
            val reqId = "fr_${ids[0]}_${ids[1]}"
            db.collection("friend_requests").document(reqId)
                .set(
                    mapOf(
                        "fromUid" to uid,
                        "toUid" to targetUid,
                        "fromName" to sender.nickname,
                        "fromAvatarKey" to sender.avatarKey,
                        "status" to "pending",
                        "participantUids" to ids,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "friend_requests")
            Result.failure(e)
        }
    }

    suspend fun respondToFriendRequest(request: FriendRequest, accept: Boolean): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("friend_requests").document(request.id),
                mapOf(
                    "status" to if (accept) "accepted" else "declined",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (accept) {
                batch.update(db.collection("user_public").document(request.fromUid), mapOf("friendsCount" to FieldValue.increment(1), "updatedAt" to FieldValue.serverTimestamp()))
                batch.update(db.collection("user_public").document(request.toUid), mapOf("friendsCount" to FieldValue.increment(1), "updatedAt" to FieldValue.serverTimestamp()))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "friend_requests/${request.id}")
            Result.failure(e)
        }
    }

    suspend fun createFamily(leader: UserPublicProfile, name: String, tagline: String, bannerTheme: String): Result<String> {
        val famId = "fam_${UUID.randomUUID().toString().take(10)}"
        return try {
            val uid = requireUserId()
            val famRef = db.collection("families").document(famId)
            val batch = db.batch()
            batch.set(
                famRef,
                mapOf(
                    "name" to name.trim().take(40),
                    "tagline" to tagline.trim().take(120),
                    "leaderUid" to uid,
                    "leaderName" to leader.nickname,
                    "bannerTheme" to bannerTheme,
                    "level" to 1,
                    "totalGlory" to 100L,
                    "memberCount" to 1,
                    "discoverable" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                famRef.collection("members").document(uid),
                mapOf(
                    "familyId" to famId,
                    "userId" to uid,
                    "displayName" to leader.nickname,
                    "partyId" to leader.partyId,
                    "role" to "leader",
                    "contributionPoints" to 100L,
                    "active" to true,
                    "joinedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("user_public").document(uid),
                mapOf("familyId" to famId, "familyName" to name.trim().take(40), "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.commit().await()
            Result.success(famId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "families/$famId")
            Result.failure(e)
        }
    }

    suspend fun joinFamily(family: Family, member: UserPublicProfile): Result<Unit> {
        return try {
            val uid = requireUserId()
            val famRef = db.collection("families").document(family.id)
            val batch = db.batch()
            batch.set(
                famRef.collection("members").document(uid),
                mapOf(
                    "familyId" to family.id,
                    "userId" to uid,
                    "displayName" to member.nickname,
                    "partyId" to member.partyId,
                    "role" to "member",
                    "contributionPoints" to 50L,
                    "active" to true,
                    "joinedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                famRef,
                mapOf(
                    "memberCount" to FieldValue.increment(1),
                    "totalGlory" to FieldValue.increment(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("user_public").document(uid),
                mapOf("familyId" to family.id, "familyName" to family.name, "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "families/${family.id}/members")
            Result.failure(e)
        }
    }

    suspend fun createAgency(owner: UserPublicProfile, agencyName: String): Result<String> {
        val agId = "ag_${UUID.randomUUID().toString().take(10)}"
        val code = (10000000 + kotlin.math.abs(agId.hashCode()) % 89999999).toString()
        return try {
            val uid = requireUserId()
            val agRef = db.collection("agencies").document(agId)
            val batch = db.batch()
            batch.set(
                agRef,
                mapOf(
                    "name" to agencyName.trim().take(40),
                    "ownerUid" to uid,
                    "ownerName" to owner.nickname,
                    "agencyCode" to code,
                    "hostCount" to 1,
                    "subAgencyCount" to 0,
                    "totalBonusCoins" to 0L,
                    "hostCommissionRate" to 4,
                    "inviteCommissionRate" to 4,
                    "monthlyGlory" to 100L,
                    "verified" to false,
                    "discoverable" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                agRef.collection("hosts").document(uid),
                mapOf(
                    "agencyId" to agId,
                    "userId" to uid,
                    "displayName" to owner.nickname,
                    "partyId" to owner.partyId,
                    "hostLevel" to 1,
                    "earnedCoins" to 0L,
                    "status" to "active",
                    "active" to true,
                    "joinedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("user_public").document(uid),
                mapOf("agencyId" to agId, "agencyName" to agencyName.trim().take(40), "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.commit().await()
            Result.success(agId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "agencies/$agId")
            Result.failure(e)
        }
    }

    suspend fun addHostToAgency(agency: Agency, targetProfile: UserPublicProfile): Result<Unit> {
        return try {
            requireUserId()
            val agRef = db.collection("agencies").document(agency.id)
            val batch = db.batch()
            batch.set(
                agRef.collection("hosts").document(targetProfile.userId),
                mapOf(
                    "agencyId" to agency.id,
                    "userId" to targetProfile.userId,
                    "displayName" to targetProfile.nickname,
                    "partyId" to targetProfile.partyId,
                    "hostLevel" to 1,
                    "earnedCoins" to 0L,
                    "status" to "active",
                    "active" to true,
                    "joinedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                agRef,
                mapOf(
                    "hostCount" to FieldValue.increment(1),
                    "monthlyGlory" to FieldValue.increment(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "agencies/${agency.id}/hosts")
            Result.failure(e)
        }
    }

    suspend fun submitReport(targetUid: String, targetRoomId: String, reason: String, details: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val repId = "rep_${UUID.randomUUID().toString().take(10)}"
            db.collection("reports").document(repId)
                .set(
                    mapOf(
                        "reporterUid" to uid,
                        "targetUid" to targetUid,
                        "targetRoomId" to targetRoomId,
                        "reason" to reason.trim().take(120),
                        "details" to details.trim().take(500),
                        "status" to "open",
                        "adminNote" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "reports")
            Result.failure(e)
        }
    }

    // --- ADMIN PANEL OPERATIONS ---

    fun observeAllUsersAdmin(): Flow<List<UserAccount>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { it.toObjects(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "users")
                    throw error
                }
        )
    }

    fun observeAllWalletRequestsAdmin(): Flow<List<WalletRequest>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("wallet_requests")
                .snapshots()
                .map { it.toObjects(WalletRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "wallet_requests")
                    throw error
                }
        )
    }

    fun observeAllReportsAdmin(): Flow<List<ModerationReport>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("reports")
                .snapshots()
                .map { it.toObjects(ModerationReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "reports")
                    throw error
                }
        )
    }

    suspend fun assignUserRoles(
        targetUid: String,
        requestedRoles: List<String>
    ): Result<List<String>> {
        return try {
            val actorUid = requireUserId()
            if (actorUid == targetUid) {
                return Result.failure(SecurityException("Users cannot assign or modify their own roles."))
            }
            val actorEmail = auth.currentUser?.email.orEmpty()
            val actorUserSnap = db.collection("users").document(actorUid).get().await()
            val actorPublicSnap = db.collection("user_public").document(actorUid).get().await()
            val actorLegacyRole = actorUserSnap.getString("role").orEmpty()
            val actorAssignedRoles = (actorPublicSnap.get("assignedRoles") as? List<*>)
                ?.mapNotNull { it as? String }
                .orEmpty()
            val adminDocExists = db.collection("admins").document(actorUid).get().await().exists()

            val isAuthorized = adminDocExists || PartyRole.hasAdminAccess(
                userId = actorUid,
                email = actorEmail,
                legacyRole = actorLegacyRole,
                assignedRoles = actorAssignedRoles,
                motherAdminUid = ""
            )
            if (!isAuthorized) {
                return Result.failure(SecurityException("Unauthorized: Only Mother Admin or Admin can assign roles."))
            }

            val targetPublicRef = db.collection("user_public").document(targetUid)
            val targetPublicSnap = targetPublicRef.get().await()
            val targetUserSnap = db.collection("users").document(targetUid).get().await()
            val existingRoles = (targetPublicSnap.get("assignedRoles") as? List<*>)
                ?.mapNotNull { it as? String }
                .orEmpty()
            val sanitized = PartyRole.sanitize(requestedRoles)

            val canManagePriv = PartyRole.canManagePrivilegedRoles(
                userId = actorUid,
                email = actorEmail,
                legacyRole = actorLegacyRole,
                assignedRoles = actorAssignedRoles,
                motherAdminUid = ""
            )
            val oldPriv = existingRoles.filter { it in PartyRole.PRIVILEGED_ROLES }.toSet()
            val newPriv = sanitized.filter { it in PartyRole.PRIVILEGED_ROLES }.toSet()
            if (oldPriv != newPriv && !canManagePriv) {
                return Result.failure(SecurityException("Only Mother Admin or Super Admin can assign or remove Admin roles."))
            }

            val targetLegacyRole = when {
                PartyRole.isMotherAdminAccount(
                    targetUid,
                    targetUserSnap.getString("email").orEmpty(),
                    targetUserSnap.getString("role").orEmpty(),
                    ""
                ) -> "mother_admin"
                PartyRole.SUPER_ADMIN in sanitized || PartyRole.ADMIN in sanitized -> "admin"
                PartyRole.AGENCY in sanitized -> "agency_owner"
                PartyRole.HOST in sanitized -> "host"
                else -> "user"
            }

            val batch = db.batch()
            batch.update(
                targetPublicRef,
                mapOf(
                    "assignedRoles" to sanitized,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (targetUserSnap.exists()) {
                batch.update(
                    db.collection("users").document(targetUid),
                    mapOf(
                        "role" to targetLegacyRole,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(sanitized)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "user_public/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun adminUpdateUser(
        targetUid: String,
        role: String,
        banned: Boolean,
        coinsDelta: Long,
        diamondsDelta: Long
    ): Result<Unit> {
        return try {
            val actorUid = requireUserId()
            val userRef = db.collection("users").document(targetUid)
            val snap = userRef.get().await()
            val currentCoins = snap.getLong("coins") ?: 0L
            val currentDiamonds = snap.getLong("diamonds") ?: 0L
            val safeRole = if (targetUid == actorUid) (snap.getString("role") ?: "user") else role
            userRef.update(
                mapOf(
                    "role" to safeRole,
                    "banned" to banned,
                    "coins" to (currentCoins + coinsDelta).coerceAtLeast(0L),
                    "diamonds" to (currentDiamonds + diamondsDelta).coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun adminSetUserPremium(targetUid: String, premiumActive: Boolean): Result<Unit> {
        return try {
            val actorUid = requireUserId()
            if (!isActorAuthorizedAdmin(actorUid)) {
                return Result.failure(SecurityException("Unauthorized: Admin access required."))
            }
            db.collection("user_public").document(targetUid)
                .update(mapOf("premiumActive" to premiumActive, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "user_public/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun adminProcessWalletRequest(req: WalletRequest, approve: Boolean): Result<Unit> {
        return try {
            val adminUid = requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("wallet_requests").document(req.id),
                mapOf(
                    "status" to if (approve) "approved" else "rejected",
                    "reviewedBy" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (approve) {
                val userRef = db.collection("users").document(req.userId)
                val snap = userRef.get().await()
                val curCoins = snap.getLong("coins") ?: 0L
                val curDiamonds = snap.getLong("diamonds") ?: 0L
                val curEarn = snap.getLong("earningsUsdCents") ?: 0L
                when (req.requestType) {
                    "topup_coins" -> batch.update(userRef, mapOf("coins" to curCoins + req.amount, "updatedAt" to FieldValue.serverTimestamp()))
                    "topup_diamonds" -> batch.update(userRef, mapOf("diamonds" to curDiamonds + req.amount, "updatedAt" to FieldValue.serverTimestamp()))
                    "payout_usd" -> batch.update(userRef, mapOf("earningsUsdCents" to (curEarn - req.amount).coerceAtLeast(0L), "updatedAt" to FieldValue.serverTimestamp()))
                }
                val txId = "tx_${UUID.randomUUID().toString().take(12)}"
                batch.set(
                    db.collection("wallet_transactions").document(txId),
                    mapOf(
                        "userId" to req.userId,
                        "counterpartyUid" to adminUid,
                        "counterpartyName" to "Admin Approval",
                        "type" to "topup_approved",
                        "currency" to if (req.requestType == "topup_coins") "coins" else "diamonds",
                        "amount" to req.amount,
                        "note" to "Approved ${req.requestType} (${req.amount})",
                        "participantUids" to listOf(req.userId, adminUid),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "wallet_requests/${req.id}")
            Result.failure(e)
        }
    }

    suspend fun adminVerifyAgency(agencyId: String, verified: Boolean): Result<Unit> {
        return try {
            requireUserId()
            db.collection("agencies").document(agencyId)
                .update(mapOf("verified" to verified, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "agencies/$agencyId")
            Result.failure(e)
        }
    }

    suspend fun adminDeleteFamily(familyId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("families").document(familyId)
                .update(mapOf("discoverable" to false, "updatedAt" to FieldValue.serverTimestamp())).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "families/$familyId")
            Result.failure(e)
        }
    }

    suspend fun adminUpsertCatalogItem(item: StoreCatalogItem): Result<Unit> {
        return try {
            requireUserId()
            val itemId = item.id.ifBlank { "cat_${UUID.randomUUID().toString().take(10)}" }
            db.collection("store_catalog").document(itemId)
                .set(
                    mapOf(
                        "name" to item.name.take(64),
                        "category" to item.category,
                        "subCategory" to item.subCategory.take(32),
                        "priceCoins" to item.priceCoins,
                        "priceDiamonds" to item.priceDiamonds,
                        "iconKey" to item.iconKey,
                        "rarity" to item.rarity,
                        "active" to item.active,
                        "createdAt" to (item.createdAt ?: FieldValue.serverTimestamp()),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "store_catalog")
            Result.failure(e)
        }
    }

    suspend fun adminSeedStarterCatalog(): Result<Unit> {
        return try {
            requireUserId()
            val batch = db.batch()
            PartyStayCatalogDefaults.officialStarterCatalog.forEach { item ->
                batch.set(
                    db.collection("store_catalog").document(item.id),
                    mapOf(
                        "name" to item.name,
                        "category" to item.category,
                        "subCategory" to item.subCategory,
                        "priceCoins" to item.priceCoins,
                        "priceDiamonds" to item.priceDiamonds,
                        "iconKey" to item.iconKey,
                        "rarity" to item.rarity,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "store_catalog")
            Result.failure(e)
        }
    }

    suspend fun adminResolveReport(reportId: String, status: String, note: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("reports").document(reportId)
                .update(
                    mapOf(
                        "status" to status,
                        "adminNote" to note.take(240),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "reports/$reportId")
            Result.failure(e)
        }
    }

    suspend fun adminUpdateAppConfig(config: AppConfig): Result<Unit> {
        return try {
            requireUserId()
            val serializedRewards = config.welcomeRewards.map { tier ->
                mapOf(
                    "dayNumber" to tier.dayNumber,
                    "title" to tier.title.take(40),
                    "rewardType" to tier.rewardType,
                    "badgeLabel" to tier.badgeLabel.take(24),
                    "coinsAmount" to tier.coinsAmount,
                    "diamondsAmount" to tier.diamondsAmount,
                    "itemId" to tier.itemId,
                    "itemCategory" to tier.itemCategory,
                    "itemName" to tier.itemName.take(64),
                    "iconKey" to tier.iconKey,
                    "durationDays" to tier.durationDays,
                    "vipTier" to tier.vipTier
                )
            }
            val serializedTiers = config.agencyCommissionTiers.map { tier ->
                mapOf(
                    "tierName" to tier.tierName.take(40),
                    "minEarnedCoins" to tier.minEarnedCoins,
                    "commissionPct" to tier.commissionPct.coerceIn(1, 100)
                )
            }
            db.collection("app_config").document("global")
                .set(
                    mapOf(
                        "diamondRatePerUsd" to config.diamondRatePerUsd,
                        "bdtPerUsdCents" to config.bdtPerUsdCents,
                        "agencyHostCommissionPct" to config.agencyHostCommissionPct,
                        "agencyInviteCommissionPct" to config.agencyInviteCommissionPct,
                        "agencyMinWithdrawalUsdCents" to config.agencyMinWithdrawalUsdCents,
                        "agencyHostEligibilityMinLevel" to config.agencyHostEligibilityMinLevel,
                        "agencyHostEligibilityMinWealthLevel" to config.agencyHostEligibilityMinWealthLevel,
                        "agencyCommissionTiers" to serializedTiers,
                        "announcementTitle" to config.announcementTitle.take(120),
                        "announcementBody" to config.announcementBody.take(500),
                        "maintenanceMode" to config.maintenanceMode,
                        "welcomeRewards" to serializedRewards,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "app_config/global")
            Result.failure(e)
        }
    }

    // --- ONLINE DIAMOND RECHARGE & OFFLINE SELLERS (FIRESTORE) ---

    fun observeDiamondPackages(): Flow<List<DiamondPackage>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("diamond_packages")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    val list = snap.toObjects(DiamondPackage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sortOrder }
                    if (list.isEmpty()) PartyStayCatalogDefaults.defaultDiamondPackages else list
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "diamond_packages")
                    emit(PartyStayCatalogDefaults.defaultDiamondPackages)
                }
        )
    }

    fun observePublicOfflineSellers(): Flow<List<OfflineSeller>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("offline_sellers")
                .whereEqualTo("active", true)
                .whereEqualTo("approvalStatus", "approved")
                .snapshots()
                .map { snap ->
                    snap.toObjects(OfflineSeller::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<OfflineSeller> { it.online }.thenByDescending { it.verified }.thenBy { it.fullName })
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "offline_sellers")
                    throw error
                }
        )
    }

    fun observeAllOfflineSellersAdmin(): Flow<List<OfflineSeller>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("offline_sellers")
                .snapshots()
                .map { snap ->
                    snap.toObjects(OfflineSeller::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMillis }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "offline_sellers")
                    throw error
                }
        )
    }

    fun observeDiamondTransactions(userId: String): Flow<List<DiamondTransaction>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("diamond_transactions")
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DiamondTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMillis }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "diamond_transactions")
                    throw error
                }
        )
    }

    fun observeAllDiamondTransactionsAdmin(): Flow<List<DiamondTransaction>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("diamond_transactions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DiamondTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMillis }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "diamond_transactions")
                    throw error
                }
        )
    }

    fun observeDiamondAuditLogsAdmin(): Flow<List<DiamondAuditLog>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("diamond_audit_logs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DiamondAuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAtMillis }
                }
                .catch { error ->
                    if (auth.currentUser?.uid == uid) handleFirestoreError(error, OperationType.LIST, "diamond_audit_logs")
                    throw error
                }
        )
    }

    private suspend fun isActorAuthorizedAdmin(actorUid: String): Boolean {
        val actorEmail = auth.currentUser?.email.orEmpty()
        val actorUserSnap = db.collection("users").document(actorUid).get().await()
        val actorPublicSnap = db.collection("user_public").document(actorUid).get().await()
        val legacyRole = actorUserSnap.getString("role").orEmpty()
        val assignedRoles = (actorPublicSnap.get("assignedRoles") as? List<*>)
            ?.mapNotNull { it as? String }
            .orEmpty()
        val adminDocExists = db.collection("admins").document(actorUid).get().await().exists()
        return adminDocExists || PartyRole.hasAdminAccess(
            userId = actorUid,
            email = actorEmail,
            legacyRole = legacyRole,
            assignedRoles = assignedRoles,
            motherAdminUid = ""
        )
    }

    suspend fun createOnlineDiamondRecharge(
        packageItem: DiamondPackage,
        paymentMethod: RechargePaymentMethod,
        idempotencyKey: String,
        referenceNote: String,
        appConfig: AppConfig,
        userProfile: UserPublicProfile
    ): Result<DiamondTransaction> {
        return try {
            val uid = requireUserId()
            val cleanIdem = idempotencyKey.trim()
            require(cleanIdem.isNotBlank()) { "Missing idempotency key." }
            require(packageItem.diamondsAmount > 0L && packageItem.bdtPrice > 0L) { "Invalid Diamond package." }

            val existing = db.collection("diamond_transactions")
                .whereEqualTo("userId", uid)
                .whereEqualTo("idempotencyKey", cleanIdem)
                .limit(1)
                .get()
                .await()
            existing.toObjects(DiamondTransaction::class.java).firstOrNull()?.let {
                return Result.success(it)
            }

            val now = System.currentTimeMillis()
            val txId = "dtx_on_${UUID.randomUUID().toString().take(10)}"
            val totalDiamonds = packageItem.diamondsAmount + packageItem.bonusDiamonds
            val usdCents = appConfig.bdtToUsdCents(packageItem.bdtPrice)
            val tx = DiamondTransaction(
                id = txId,
                userId = uid,
                userName = userProfile.nickname,
                partyId = userProfile.partyId,
                txType = DiamondTransactionType.ONLINE_RECHARGE,
                packageId = packageItem.id,
                packageLabel = "${packageItem.shortLabel} Diamonds",
                diamondAmount = packageItem.diamondsAmount,
                bonusDiamonds = packageItem.bonusDiamonds,
                totalDiamonds = totalDiamonds,
                paymentMethod = paymentMethod.label,
                bdtAmount = packageItem.bdtPrice,
                usdAmountCents = usdCents,
                referenceNote = referenceNote.trim().take(160),
                status = DiamondTransactionStatus.PENDING,
                credited = false,
                verifiedBy = "",
                idempotencyKey = cleanIdem,
                createdAtMillis = now,
                updatedAtMillis = now
            )
            db.collection("diamond_transactions").document(txId)
                .set(
                    mapOf(
                        "userId" to tx.userId,
                        "userName" to tx.userName,
                        "partyId" to tx.partyId,
                        "txType" to tx.txType,
                        "packageId" to tx.packageId,
                        "packageLabel" to tx.packageLabel,
                        "diamondAmount" to tx.diamondAmount,
                        "bonusDiamonds" to tx.bonusDiamonds,
                        "totalDiamonds" to tx.totalDiamonds,
                        "paymentMethod" to tx.paymentMethod,
                        "bdtAmount" to tx.bdtAmount,
                        "usdAmountCents" to tx.usdAmountCents,
                        "referenceNote" to tx.referenceNote,
                        "sellerId" to "",
                        "sellerName" to "",
                        "status" to DiamondTransactionStatus.PENDING,
                        "credited" to false,
                        "verifiedBy" to "",
                        "idempotencyKey" to cleanIdem,
                        "createdAtMillis" to now,
                        "updatedAtMillis" to now
                    )
                ).await()
            Result.success(tx)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "diamond_transactions")
            Result.failure(e)
        }
    }

    suspend fun createOfflinePurchaseRequest(
        seller: OfflineSeller,
        diamondAmount: Long,
        packageItem: DiamondPackage?,
        referenceNote: String,
        idempotencyKey: String,
        appConfig: AppConfig,
        userProfile: UserPublicProfile
    ): Result<DiamondTransaction> {
        return try {
            val uid = requireUserId()
            val cleanIdem = idempotencyKey.trim()
            require(cleanIdem.isNotBlank()) { "Missing idempotency key." }
            require(seller.active && seller.approvalStatus == "approved") { "This offline seller is currently unavailable." }
            val finalDiamonds = packageItem?.diamondsAmount ?: diamondAmount
            require(finalDiamonds > 0L) { "Diamond amount must be greater than zero." }

            val existing = db.collection("diamond_transactions")
                .whereEqualTo("userId", uid)
                .whereEqualTo("idempotencyKey", cleanIdem)
                .limit(1)
                .get()
                .await()
            existing.toObjects(DiamondTransaction::class.java).firstOrNull()?.let {
                return Result.success(it)
            }

            val bonus = packageItem?.bonusDiamonds ?: 0L
            val bdt = packageItem?.bdtPrice ?: 0L
            val usd = if (bdt > 0L) appConfig.bdtToUsdCents(bdt) else 0L
            val now = System.currentTimeMillis()
            val txId = "dtx_off_${UUID.randomUUID().toString().take(10)}"
            val tx = DiamondTransaction(
                id = txId,
                userId = uid,
                userName = userProfile.nickname,
                partyId = userProfile.partyId,
                txType = DiamondTransactionType.OFFLINE_SELLER_PURCHASE,
                packageId = packageItem?.id.orEmpty(),
                packageLabel = packageItem?.let { "${it.shortLabel} Diamonds" } ?: "$finalDiamonds Diamonds",
                diamondAmount = finalDiamonds,
                bonusDiamonds = bonus,
                totalDiamonds = finalDiamonds + bonus,
                paymentMethod = "Offline Seller (${seller.sellerCode})",
                bdtAmount = bdt,
                usdAmountCents = usd,
                referenceNote = referenceNote.trim().take(160),
                sellerId = seller.id,
                sellerName = seller.fullName,
                status = DiamondTransactionStatus.PENDING,
                credited = false,
                verifiedBy = "",
                idempotencyKey = cleanIdem,
                createdAtMillis = now,
                updatedAtMillis = now
            )
            db.collection("diamond_transactions").document(txId)
                .set(
                    mapOf(
                        "userId" to tx.userId,
                        "userName" to tx.userName,
                        "partyId" to tx.partyId,
                        "txType" to tx.txType,
                        "packageId" to tx.packageId,
                        "packageLabel" to tx.packageLabel,
                        "diamondAmount" to tx.diamondAmount,
                        "bonusDiamonds" to tx.bonusDiamonds,
                        "totalDiamonds" to tx.totalDiamonds,
                        "paymentMethod" to tx.paymentMethod,
                        "bdtAmount" to tx.bdtAmount,
                        "usdAmountCents" to tx.usdAmountCents,
                        "referenceNote" to tx.referenceNote,
                        "sellerId" to tx.sellerId,
                        "sellerName" to tx.sellerName,
                        "status" to DiamondTransactionStatus.PENDING,
                        "credited" to false,
                        "verifiedBy" to "",
                        "idempotencyKey" to cleanIdem,
                        "createdAtMillis" to now,
                        "updatedAtMillis" to now
                    )
                ).await()
            Result.success(tx)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "diamond_transactions")
            Result.failure(e)
        }
    }

    suspend fun updatePendingDiamondReference(txId: String, referenceNote: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val txRef = db.collection("diamond_transactions").document(txId)
            db.runTransaction { txn ->
                val snap = txn.get(txRef)
                if (!snap.exists()) throw IllegalArgumentException("Transaction not found.")
                if (snap.getString("userId") != uid) throw SecurityException("Unauthorized")
                if (snap.getBoolean("credited") == true || snap.getString("status") != DiamondTransactionStatus.PENDING) {
                    throw IllegalStateException("Only Pending orders can be updated.")
                }
                txn.update(
                    txRef,
                    mapOf(
                        "referenceNote" to referenceNote.trim().take(160),
                        "updatedAtMillis" to System.currentTimeMillis()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cancelPendingDiamondTransaction(txId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val txRef = db.collection("diamond_transactions").document(txId)
            db.runTransaction { txn ->
                val snap = txn.get(txRef)
                if (!snap.exists()) throw IllegalArgumentException("Transaction not found.")
                if (snap.getString("userId") != uid) throw SecurityException("Unauthorized")
                if (snap.getBoolean("credited") == true || snap.getString("status") != DiamondTransactionStatus.PENDING) {
                    throw IllegalStateException("Only Pending orders can be cancelled.")
                }
                txn.update(
                    txRef,
                    mapOf(
                        "status" to DiamondTransactionStatus.CANCELLED,
                        "updatedAtMillis" to System.currentTimeMillis()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyAndApproveDiamondTransaction(txId: String, verificationNote: String): Result<Unit> {
        return try {
            val actorUid = requireUserId()
            if (!isActorAuthorizedAdmin(actorUid)) {
                return Result.failure(SecurityException("Unauthorized: Only verified Admin can approve Diamond credits."))
            }
            val txRef = db.collection("diamond_transactions").document(txId)
            db.runTransaction { txn ->
                val txSnap = txn.get(txRef)
                if (!txSnap.exists()) throw IllegalArgumentException("Transaction not found.")
                val credited = txSnap.getBoolean("credited") == true
                val status = txSnap.getString("status").orEmpty()
                if (credited || status == DiamondTransactionStatus.SUCCESSFUL) {
                    throw IllegalStateException("Transaction already credited.")
                }
                if (status != DiamondTransactionStatus.PENDING) {
                    throw IllegalStateException("Only Pending transactions can be approved.")
                }
                val targetUid = txSnap.getString("userId").orEmpty()
                val userRef = db.collection("users").document(targetUid)
                val userSnap = txn.get(userRef)
                if (!userSnap.exists()) throw IllegalStateException("User account not found.")

                val diamondAmt = txSnap.getLong("diamondAmount") ?: 0L
                val bonusAmt = txSnap.getLong("bonusDiamonds") ?: 0L
                val totalCredit = (diamondAmt + bonusAmt).coerceAtLeast(txSnap.getLong("totalDiamonds") ?: 0L)
                val curDiamonds = userSnap.getLong("diamonds") ?: 0L
                val newDiamonds = curDiamonds + totalCredit
                val now = System.currentTimeMillis()
                val existingNote = txSnap.getString("referenceNote").orEmpty()
                val mergedNote = listOf(existingNote, verificationNote.trim()).filter { it.isNotBlank() }.joinToString(" • ").take(160)

                txn.update(userRef, mapOf("diamonds" to newDiamonds, "lastTxId" to txId, "updatedAt" to FieldValue.serverTimestamp()))
                txn.update(
                    txRef,
                    mapOf(
                        "totalDiamonds" to totalCredit,
                        "referenceNote" to mergedNote,
                        "status" to DiamondTransactionStatus.SUCCESSFUL,
                        "credited" to true,
                        "verifiedBy" to actorUid,
                        "updatedAtMillis" to now
                    )
                )
                val auditId = "dal_${UUID.randomUUID().toString().take(10)}"
                txn.set(
                    db.collection("diamond_audit_logs").document(auditId),
                    mapOf(
                        "txId" to txId,
                        "userId" to targetUid,
                        "actorUid" to actorUid,
                        "action" to (txSnap.getString("txType") ?: DiamondTransactionType.ONLINE_RECHARGE),
                        "previousDiamonds" to curDiamonds,
                        "deltaDiamonds" to totalCredit,
                        "newDiamonds" to newDiamonds,
                        "reason" to mergedNote.ifBlank { "Verified & approved by Admin" },
                        "createdAtMillis" to now
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "diamond_transactions/$txId")
            Result.failure(e)
        }
    }

    suspend fun adminRejectOrFailDiamondTransaction(txId: String, newStatus: String, reason: String): Result<Unit> {
        return try {
            val actorUid = requireUserId()
            if (!isActorAuthorizedAdmin(actorUid)) {
                return Result.failure(SecurityException("Unauthorized: Admin access required."))
            }
            require(newStatus in listOf(DiamondTransactionStatus.FAILED, DiamondTransactionStatus.CANCELLED))
            val txRef = db.collection("diamond_transactions").document(txId)
            db.runTransaction { txn ->
                val snap = txn.get(txRef)
                if (!snap.exists()) throw IllegalArgumentException("Transaction not found.")
                if (snap.getBoolean("credited") == true || snap.getString("status") != DiamondTransactionStatus.PENDING) {
                    throw IllegalStateException("Only Pending uncredited transactions can be updated.")
                }
                txn.update(
                    txRef,
                    mapOf(
                        "status" to newStatus,
                        "referenceNote" to reason.trim().ifBlank { "Marked $newStatus by Admin" }.take(160),
                        "verifiedBy" to actorUid,
                        "updatedAtMillis" to System.currentTimeMillis()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminRefundDiamondTransaction(txId: String, reason: String): Result<Unit> {
        return try {
            val actorUid = requireUserId()
            if (!isActorAuthorizedAdmin(actorUid)) {
                return Result.failure(SecurityException("Unauthorized: Admin access required."))
            }
            val origRef = db.collection("diamond_transactions").document(txId)
            db.runTransaction { txn ->
                val origSnap = txn.get(origRef)
                if (!origSnap.exists()) throw IllegalArgumentException("Transaction not found.")
                if (origSnap.getBoolean("credited") != true || origSnap.getString("status") != DiamondTransactionStatus.SUCCESSFUL) {
                    throw IllegalStateException("Only Successful credited transactions can be refunded.")
                }
                val targetUid = origSnap.getString("userId").orEmpty()
                val userRef = db.collection("users").document(targetUid)
                val userSnap = txn.get(userRef)
                val curDiamonds = userSnap.getLong("diamonds") ?: 0L
                val totalCredit = origSnap.getLong("totalDiamonds") ?: 0L
                val reversal = minOf(curDiamonds, totalCredit)
                val newDiamonds = curDiamonds - reversal
                val now = System.currentTimeMillis()
                val cleanReason = reason.trim().ifBlank { "Refund for $txId" }.take(160)
                val refundTxId = "dtx_ref_${UUID.randomUUID().toString().take(8)}"

                txn.update(userRef, mapOf("diamonds" to newDiamonds, "lastTxId" to refundTxId, "updatedAt" to FieldValue.serverTimestamp()))
                txn.update(origRef, mapOf("status" to DiamondTransactionStatus.CANCELLED, "referenceNote" to "Refunded: $cleanReason".take(160), "updatedAtMillis" to now))
                txn.set(
                    db.collection("diamond_transactions").document(refundTxId),
                    mapOf(
                        "userId" to targetUid,
                        "userName" to (origSnap.getString("userName") ?: ""),
                        "partyId" to (origSnap.getString("partyId") ?: ""),
                        "txType" to DiamondTransactionType.REFUND,
                        "packageId" to (origSnap.getString("packageId") ?: ""),
                        "packageLabel" to "Refund",
                        "diamondAmount" to reversal,
                        "bonusDiamonds" to 0L,
                        "totalDiamonds" to reversal,
                        "paymentMethod" to (origSnap.getString("paymentMethod") ?: ""),
                        "bdtAmount" to (origSnap.getLong("bdtAmount") ?: 0L),
                        "usdAmountCents" to (origSnap.getLong("usdAmountCents") ?: 0L),
                        "referenceNote" to cleanReason,
                        "sellerId" to (origSnap.getString("sellerId") ?: ""),
                        "sellerName" to (origSnap.getString("sellerName") ?: ""),
                        "status" to DiamondTransactionStatus.SUCCESSFUL,
                        "credited" to true,
                        "verifiedBy" to actorUid,
                        "idempotencyKey" to "refund_$txId",
                        "createdAtMillis" to now,
                        "updatedAtMillis" to now
                    )
                )
                txn.set(
                    db.collection("diamond_audit_logs").document("dal_${UUID.randomUUID().toString().take(10)}"),
                    mapOf(
                        "txId" to refundTxId,
                        "userId" to targetUid,
                        "actorUid" to actorUid,
                        "action" to DiamondTransactionType.REFUND,
                        "previousDiamonds" to curDiamonds,
                        "deltaDiamonds" to -reversal,
                        "newDiamonds" to newDiamonds,
                        "reason" to cleanReason,
                        "createdAtMillis" to now
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminDirectDiamondAdjustment(targetUid: String, deltaDiamonds: Long, reason: String): Result<Unit> {
        return try {
            val actorUid = requireUserId()
            if (!isActorAuthorizedAdmin(actorUid)) {
                return Result.failure(SecurityException("Unauthorized: Admin access required."))
            }
            require(deltaDiamonds != 0L) { "Amount must be non-zero." }
            val userRef = db.collection("users").document(targetUid)
            db.runTransaction { txn ->
                val userSnap = txn.get(userRef)
                if (!userSnap.exists()) throw IllegalArgumentException("User account not found.")
                val curDiamonds = userSnap.getLong("diamonds") ?: 0L
                val newDiamonds = (curDiamonds + deltaDiamonds).coerceAtLeast(0L)
                val applied = newDiamonds - curDiamonds
                val now = System.currentTimeMillis()
                val txId = "dtx_adj_${UUID.randomUUID().toString().take(8)}"
                val txType = if (applied >= 0L) DiamondTransactionType.ADMIN_CREDIT else DiamondTransactionType.ADMIN_DEDUCTION
                val cleanReason = reason.trim().ifBlank { txType }.take(160)

                txn.update(userRef, mapOf("diamonds" to newDiamonds, "lastTxId" to txId, "updatedAt" to FieldValue.serverTimestamp()))
                txn.set(
                    db.collection("diamond_transactions").document(txId),
                    mapOf(
                        "userId" to targetUid,
                        "userName" to (userSnap.getString("email") ?: ""),
                        "partyId" to "",
                        "txType" to txType,
                        "packageId" to "",
                        "packageLabel" to txType,
                        "diamondAmount" to kotlin.math.abs(applied),
                        "bonusDiamonds" to 0L,
                        "totalDiamonds" to kotlin.math.abs(applied),
                        "paymentMethod" to "Admin Console",
                        "bdtAmount" to 0L,
                        "usdAmountCents" to 0L,
                        "referenceNote" to cleanReason,
                        "sellerId" to "",
                        "sellerName" to "",
                        "status" to DiamondTransactionStatus.SUCCESSFUL,
                        "credited" to true,
                        "verifiedBy" to actorUid,
                        "idempotencyKey" to "idem_$txId",
                        "createdAtMillis" to now,
                        "updatedAtMillis" to now
                    )
                )
                txn.set(
                    db.collection("diamond_audit_logs").document("dal_${UUID.randomUUID().toString().take(10)}"),
                    mapOf(
                        "txId" to txId,
                        "userId" to targetUid,
                        "actorUid" to actorUid,
                        "action" to txType,
                        "previousDiamonds" to curDiamonds,
                        "deltaDiamonds" to applied,
                        "newDiamonds" to newDiamonds,
                        "reason" to cleanReason,
                        "createdAtMillis" to now
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun adminSaveOfflineSeller(seller: OfflineSeller): Result<OfflineSeller> {
        return try {
            val actorUid = requireUserId()
            if (!isActorAuthorizedAdmin(actorUid)) {
                return Result.failure(SecurityException("Unauthorized: Admin access required."))
            }
            val cleanName = seller.fullName.trim().take(64)
            val cleanCode = seller.sellerCode.trim().take(24)
            require(cleanName.length >= 2) { "Seller name must be at least 2 characters." }
            require(cleanCode.length >= 3) { "Seller ID must be at least 3 characters." }
            val rawWa = seller.whatsappNumber.trim()
            val digits = if (rawWa.isNotBlank()) OfflineSeller.normalizeWhatsAppDigits(rawWa) else ""
            if (rawWa.isNotBlank() && digits.isBlank()) {
                throw IllegalArgumentException("Enter a valid international WhatsApp number (7-15 digits).")
            }
            val sellerId = seller.id.ifBlank { "seller_${UUID.randomUUID().toString().take(8)}" }
            val linkedUid = seller.linkedUserId.ifBlank { "seller_uid_$sellerId" }
            val country = GlobalCountryCatalog.detectCountry(seller.countryName, seller.countryCode, seller.countryFlag)
            val now = System.currentTimeMillis()
            val saved = seller.copy(
                id = sellerId,
                linkedUserId = linkedUid,
                sellerCode = cleanCode,
                fullName = cleanName,
                countryCode = country.isoCode.ifBlank { seller.countryCode }.ifBlank { "BD" },
                countryName = country.name,
                countryFlag = country.flag,
                whatsappNumber = if (rawWa.isBlank()) "" else "+$digits",
                createdAtMillis = if (seller.createdAtMillis > 0L) seller.createdAtMillis else now,
                updatedAtMillis = now
            )
            db.collection("offline_sellers").document(sellerId)
                .set(
                    mapOf(
                        "linkedUserId" to saved.linkedUserId,
                        "sellerCode" to saved.sellerCode,
                        "fullName" to saved.fullName,
                        "avatarUri" to saved.avatarUri,
                        "avatarKey" to saved.avatarKey,
                        "countryCode" to saved.countryCode,
                        "countryName" to saved.countryName,
                        "countryFlag" to saved.countryFlag,
                        "whatsappNumber" to saved.whatsappNumber,
                        "badges" to saved.badges,
                        "verified" to saved.verified,
                        "online" to saved.online,
                        "active" to saved.active,
                        "approvalStatus" to saved.approvalStatus,
                        "createdAtMillis" to saved.createdAtMillis,
                        "updatedAtMillis" to saved.updatedAtMillis
                    )
                ).await()
            Result.success(saved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "offline_sellers")
            Result.failure(e)
        }
    }

    suspend fun adminDeleteOfflineSeller(sellerId: String): Result<Unit> {
        return try {
            val actorUid = requireUserId()
            if (!isActorAuthorizedAdmin(actorUid)) {
                return Result.failure(SecurityException("Unauthorized: Admin access required."))
            }
            db.collection("offline_sellers").document(sellerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
