package com.example.data.demo

import android.content.Context
import androidx.room.withTransaction
import com.example.auth.AuthConfig
import com.example.data.local.PartyLocalDatabase
import com.example.data.local.WelcomeRewardClaimEntity
import com.example.data.local.WelcomeRewardProgressEntity
import com.example.data.local.toEntity
import com.example.data.local.toModel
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
import com.example.data.model.InventoryItem
import com.example.data.model.ModerationReport
import com.example.data.model.OfflineSeller
import com.example.data.model.PartyRole
import com.example.data.model.PartyStayCatalogDefaults
import com.example.data.model.PrivateChatMessage
import com.example.data.model.PrivateChatThread
import com.example.data.model.RechargePaymentMethod
import com.example.data.model.RoomAnnouncement
import com.example.data.model.RoomBan
import com.example.data.model.RoomKickLog
import com.example.data.model.RoomMessage
import com.example.data.model.RoomParticipant
import com.example.data.model.RoomSeat
import com.example.data.model.StoreCatalogItem
import com.example.data.model.UserAccount
import com.example.data.model.UserPublicProfile
import com.example.data.model.VisitorRecord
import com.example.data.model.VoiceRoom
import com.example.data.model.WalletRequest
import com.example.data.model.WalletTransaction
import com.example.data.model.WelcomeRewardClaimRecord
import com.example.data.model.WelcomeRewardProgress
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Room SQLite-backed Local Repository for PARTY STAY.
 * Persists rooms, user profiles, country locations, exact ID lookups, rankings,
 * gifts, wallet balances, agencies, families, and chats across app sessions
 * while keeping external Gmail/Google Auth decoupled until custom login is added.
 */
class DemoPartyRepository(context: Context) {

    private val appContext = context.applicationContext
    private val db = PartyLocalDatabase.getInstance(appContext)
    private val dao = db.partyDao()
    private val seedMutex = Mutex()
    private val welcomeClaimMutex = Mutex()
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        const val MAX_WELCOME_TRACKS_PER_DEVICE = 5
    }

    fun getDeviceInstallId(): String {
        val prefs = appContext.getSharedPreferences("party_stay_device_prefs", Context.MODE_PRIVATE)
        val existing = prefs.getString("device_install_id", null)
        if (!existing.isNullOrBlank()) return existing
        val generated = "dev_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        prefs.edit().putString("device_install_id", generated).apply()
        return generated
    }

    val agencyManager: DemoAgencyManager = DemoAgencyManager(db, dao) { ensureSeeded() }

    @Volatile
    private var seeded = false

    init {
        ioScope.launch {
            ensureSeeded()
        }
    }

    suspend fun ensureSeeded() {
        if (seeded) return
        seedMutex.withLock {
            if (seeded) return
            withContext(Dispatchers.IO) {
                if (dao.getProfileCount() == 0) {
                    seedDatabase()
                } else {
                    val isUpgradingAnnouncements = dao.getRoomAnnouncementCount() == 0
                    dao.getAllRooms().forEach { existingRoom ->
                        val ownerProfile = dao.getProfile(existingRoom.ownerId)
                        val resolvedCode = existingRoom.roomCode.ifBlank {
                            ownerProfile?.partyId?.ifBlank { null }
                                ?: (100000000 + kotlin.math.abs(existingRoom.id.hashCode()) % 899999999).toString()
                        }
                        val resolvedAnnouncement = if (existingRoom.announcement.isBlank() ||
                            existingRoom.announcement.contains("Popular", ignoreCase = true)
                        ) {
                            VoiceRoom.DEFAULT_ANNOUNCEMENT
                        } else {
                            existingRoom.announcement
                        }
                        if (existingRoom.seatCount != 40 || existingRoom.roomCode != resolvedCode || existingRoom.announcement != resolvedAnnouncement) {
                            dao.upsertRoom(
                                existingRoom.copy(
                                    seatCount = 40,
                                    roomCode = resolvedCode,
                                    announcement = resolvedAnnouncement
                                )
                            )
                        }
                        val currentSeats = dao.getSeats(existingRoom.id)
                        val seat0 = currentSeats.firstOrNull { it.seatNumber == 0 }
                        if (seat0 == null) {
                            dao.upsertSeats(
                                listOf(
                                    RoomSeat(
                                        id = "seat_0",
                                        roomId = existingRoom.id,
                                        seatNumber = 0,
                                        occupantUid = existingRoom.ownerId,
                                        occupantName = existingRoom.ownerName,
                                        occupantAvatarUri = ownerProfile?.avatarUri.orEmpty(),
                                        occupantAvatarKey = ownerProfile?.avatarKey ?: existingRoom.ownerAvatarKey,
                                        occupantIsPremium = ownerProfile?.premiumActive ?: false,
                                        occupantVipLevel = ownerProfile?.vipLevel ?: 0,
                                        occupantBadge = ownerProfile?.officialBadge.orEmpty(),
                                        occupantCountryFlag = ownerProfile?.countryFlag ?: existingRoom.countryFlag,
                                        occupantFrameId = ownerProfile?.equippedFrameId.orEmpty(),
                                        hostUid = existingRoom.ownerId
                                    ).toEntity()
                                )
                            )
                        }
                        val existingNums = dao.getSeats(existingRoom.id).map { it.seatNumber }.toSet()
                        val missing = (0..39).filterNot { it in existingNums }.map { num ->
                            RoomSeat(id = "seat_$num", roomId = existingRoom.id, seatNumber = num, hostUid = existingRoom.ownerId).toEntity()
                        }
                        if (missing.isNotEmpty()) dao.upsertSeats(missing)
                        dao.trimSeatsAbove(existingRoom.id, 39)
                    }
                    DemoSampleData.initialDemoProfiles().forEach { sample ->
                        val existing = dao.getProfile(sample.userId)
                        if (existing == null) {
                            dao.upsertProfile(sample.toEntity())
                        } else {
                            var updated = existing
                            if (sample.followedUserIds.isNotEmpty() && existing.followedUserIds.isEmpty()) {
                                updated = updated.copy(followedUserIds = sample.followedUserIds)
                            }
                            if (isUpgradingAnnouncements && sample.premiumActive && !existing.premiumActive) {
                                updated = updated.copy(premiumActive = true)
                            }
                            if (updated != existing) dao.upsertProfile(updated)
                        }
                    }
                    if (isUpgradingAnnouncements) {
                        DemoSampleData.initialDemoRoomAnnouncements().forEach { ann ->
                            dao.upsertRoomAnnouncement(ann.toEntity())
                        }
                    }
                    if (dao.getRoomKickLogCount() == 0) {
                        DemoSampleData.initialDemoRoomKickLogs().forEach { log ->
                            dao.insertRoomKickLog(log.toEntity())
                        }
                    }
                    if (dao.getDiamondPackageCount() == 0) {
                        dao.upsertDiamondPackages(DemoSampleData.initialDiamondPackages().map { it.toEntity() })
                    }
                    if (dao.getOfflineSellerCount() == 0) {
                        dao.upsertOfflineSellers(DemoSampleData.initialOfflineSellers().map { it.toEntity() })
                    }
                    agencyManager.seedAgencyCollectionsIfEmpty(System.currentTimeMillis() - 3600_000L)
                }
                seeded = true
            }
        }
    }

    suspend fun resetAllDemoData() {
        seedMutex.withLock {
            withContext(Dispatchers.IO) {
                db.clearAllTables()
                seedDatabase()
                seeded = true
            }
        }
    }

    private suspend fun seedDatabase() {
        db.withTransaction {
            dao.upsertAccounts(DemoSampleData.initialDemoAccounts().values.map { it.toEntity() })
            dao.upsertProfiles(DemoSampleData.initialDemoProfiles().map { it.toEntity() })

            val baseTime = System.currentTimeMillis() - 3600_000L
            val rooms = DemoSampleData.initialDemoRooms()
            dao.upsertRooms(
                rooms.mapIndexed { idx, room ->
                    room.toEntity(createdAtMillis = baseTime - idx * 60_000L)
                }
            )

            DemoSampleData.initialDemoSeats().values.forEach { seats ->
                dao.upsertSeats(seats.map { it.toEntity() })
            }
            DemoSampleData.initialDemoRoomMessages().values.forEachIndexed { idx, msgs ->
                dao.insertRoomMessages(msgs.mapIndexed { mIdx, msg -> msg.toEntity(baseTime + idx * 1000L + mIdx) })
            }
            DemoSampleData.initialDemoParticipants().values.forEach { parts ->
                dao.upsertParticipants(parts.map { it.toEntity() })
            }
            DemoSampleData.initialDemoRoomAnnouncements(baseTime).forEach { ann ->
                dao.upsertRoomAnnouncement(ann.toEntity())
            }
            DemoSampleData.initialDemoRoomKickLogs(baseTime).forEach { log ->
                dao.insertRoomKickLog(log.toEntity())
            }

            dao.upsertCatalogItems(DemoSampleData.initialCatalog().map { it.toEntity() })
            listOf(AuthConfig.DEMO_HOST_UID, AuthConfig.DEMO_AGENCY_UID, AuthConfig.DEMO_ADMIN_UID).forEach { uid ->
                dao.upsertInventoryItems(DemoSampleData.initialInventory(uid).map { it.toEntity() })
                dao.upsertVisitors(DemoSampleData.initialVisitors().map { it.toEntity(uid) })
                dao.insertTransactions(DemoSampleData.initialTransactions(uid).mapIndexed { i, tx -> tx.toEntity(baseTime + i) })
            }

            dao.upsertFamilies(DemoSampleData.initialFamilies().map { it.toEntity() })
            DemoSampleData.initialFamilyMembers().values.forEach { members ->
                dao.upsertFamilyMembers(members.map { it.toEntity() })
            }
            dao.upsertAgencies(DemoSampleData.initialAgencies(baseTime).map { it.toEntity() })
            DemoSampleData.initialAgencyHosts().values.forEach { hosts ->
                dao.upsertAgencyHosts(hosts.map { it.toEntity() })
            }
            agencyManager.seedAgencyCollectionsIfEmpty(baseTime)

            val initialChats = DemoSampleData.initialChats(AuthConfig.DEMO_HOST_UID)
            initialChats.first.forEach { dao.upsertChatThread(it.toEntity(baseTime)) }
            initialChats.second.values.forEach { msgs ->
                dao.insertChatMessages(msgs.map { it.toEntity(baseTime) })
            }
            dao.upsertFriendRequests(DemoSampleData.initialFriendRequests(AuthConfig.DEMO_HOST_UID).map { it.toEntity(baseTime) })
            dao.upsertReports(DemoSampleData.initialReports().map { it.toEntity(baseTime) })
            dao.upsertAppConfig(DemoSampleData.initialAppConfig().toEntity())
            dao.upsertDiamondPackages(DemoSampleData.initialDiamondPackages().map { it.toEntity() })
            dao.upsertOfflineSellers(DemoSampleData.initialOfflineSellers(baseTime).map { it.toEntity() })

            // Explicitly record existing seeded accounts as NOT eligible for New User 7-Day Welcome Rewards
            DemoSampleData.initialDemoAccounts().values.forEach { acc ->
                dao.upsertWelcomeProgress(
                    WelcomeRewardProgressEntity(
                        userId = acc.userId,
                        eligible = false,
                        registeredAtMillis = acc.registeredAtMillis,
                        claimedDays = emptyList(),
                        lastPopupShownDay = 0,
                        completed = false,
                        deviceInstallId = "seed_legacy",
                        updatedAtMillis = acc.registeredAtMillis
                    )
                )
            }
        }
    }

    fun observeAccount(uid: String): Flow<UserAccount?> =
        dao.observeAccount(uid).map { it?.toModel() }

    fun observeProfile(uid: String): Flow<UserPublicProfile?> =
        dao.observeProfile(uid).map { it?.toModel() }

    fun observeAllProfiles(): Flow<List<UserPublicProfile>> =
        dao.observeAllProfiles().map { list -> list.map { it.toModel() } }

    fun observeAllUsers(): Flow<List<UserAccount>> =
        dao.observeAllAccounts().map { list -> list.map { it.toModel() } }

    fun observeRooms(): Flow<List<VoiceRoom>> =
        dao.observeActiveRooms().map { list -> list.map { it.toModel() } }

    fun observeRoom(roomId: String): Flow<VoiceRoom?> =
        dao.observeRoom(roomId).map { it?.toModel() }

    fun observeSeats(roomId: String): Flow<List<RoomSeat>> =
        dao.observeSeats(roomId).map { list -> list.map { it.toModel() } }

    fun observeRoomMessages(roomId: String): Flow<List<RoomMessage>> =
        dao.observeRoomMessages(roomId).map { list -> list.takeLast(80).map { it.toModel() } }

    fun observeParticipants(roomId: String): Flow<List<RoomParticipant>> =
        dao.observeParticipants(roomId).map { list -> list.map { it.toModel() } }

    fun observeRoomAnnouncements(roomId: String): Flow<List<RoomAnnouncement>> =
        dao.observeRoomAnnouncements(roomId).map { list -> list.map { it.toModel() } }

    fun observeRoomKickLogs(roomId: String): Flow<List<RoomKickLog>> =
        dao.observeRoomKickLogs(roomId).map { list -> list.map { it.toModel() } }

    fun observeRoomBans(roomId: String): Flow<List<RoomBan>> =
        dao.observeRoomBans(roomId).map { list -> list.map { it.toModel() } }

    suspend fun findProfileByUidOrPartyId(uidOrPartyId: String): UserPublicProfile? {
        ensureSeeded()
        val clean = uidOrPartyId.trim()
        if (clean.isEmpty()) return null
        return withContext(Dispatchers.IO) {
            dao.getProfile(clean)?.toModel() ?: dao.findProfileByExactPartyId(clean)?.toModel()
        }
    }

    fun observeCatalog(): Flow<List<StoreCatalogItem>> =
        dao.observeCatalog().map { list -> list.map { it.toModel() } }

    fun observeInventory(uid: String): Flow<List<InventoryItem>> =
        dao.observeInventory(uid).map { list -> list.map { it.toModel() } }

    fun observeVisitors(uid: String): Flow<List<VisitorRecord>> =
        dao.observeVisitors(uid).map { list -> list.map { it.toModel() } }

    fun observeTransactions(uid: String): Flow<List<WalletTransaction>> =
        dao.observeTransactions(uid).map { list -> list.map { it.toModel() } }

    fun observeWalletRequests(uid: String): Flow<List<WalletRequest>> =
        dao.observeWalletRequests(uid).map { list -> list.map { it.toModel() } }

    fun observeAllWalletRequests(): Flow<List<WalletRequest>> =
        dao.observeAllWalletRequests().map { list -> list.map { it.toModel() } }

    fun observeFamilies(): Flow<List<Family>> =
        dao.observeFamilies().map { list -> list.map { it.toModel() } }

    fun observeFamilyMembers(familyId: String): Flow<List<FamilyMember>> =
        dao.observeFamilyMembers(familyId).map { list -> list.map { it.toModel() } }

    fun observeAgencies(): Flow<List<Agency>> =
        dao.observeAgencies().map { list -> list.map { it.toModel() } }

    fun observeAgencyHosts(agencyId: String): Flow<List<AgencyHost>> =
        dao.observeAgencyHosts(agencyId).map { list -> list.map { it.toModel() } }

    fun observeChats(uid: String): Flow<List<PrivateChatThread>> =
        dao.observeAllChatThreads().map { list ->
            list.map { it.toModel() }.filter { uid in it.participantUids }
        }

    fun observeChatMessages(chatId: String): Flow<List<PrivateChatMessage>> =
        dao.observeChatMessages(chatId).map { list -> list.map { it.toModel() } }

    fun observeFriendRequests(uid: String): Flow<List<FriendRequest>> =
        dao.observeAllFriendRequests().map { list ->
            list.map { it.toModel() }.filter { uid in it.participantUids }
        }

    fun observeReports(): Flow<List<ModerationReport>> =
        dao.observeReports().map { list -> list.map { it.toModel() } }

    fun observeAppConfig(): Flow<AppConfig> =
        dao.observeAppConfig().map { it?.toModel() ?: AppConfig() }

    fun observeWelcomeProgress(uid: String): Flow<WelcomeRewardProgress?> =
        dao.observeWelcomeProgress(uid).map { it?.toModel() }

    fun observeWelcomeClaims(uid: String): Flow<List<WelcomeRewardClaimRecord>> =
        dao.observeWelcomeClaims(uid).map { list -> list.map { it.toModel() } }

    fun observeDiamondPackages(): Flow<List<DiamondPackage>> =
        dao.observeActiveDiamondPackages().map { list -> list.map { it.toModel() } }

    fun observePublicOfflineSellers(): Flow<List<OfflineSeller>> =
        dao.observePublicOfflineSellers().map { list -> list.map { it.toModel() } }

    fun observeAllOfflineSellersAdmin(): Flow<List<OfflineSeller>> =
        dao.observeAllOfflineSellersAdmin().map { list -> list.map { it.toModel() } }

    fun observeDiamondTransactions(uid: String): Flow<List<DiamondTransaction>> =
        dao.observeDiamondTransactions(uid).map { list -> list.map { it.toModel() } }

    fun observeAllDiamondTransactions(): Flow<List<DiamondTransaction>> =
        dao.observeAllDiamondTransactions().map { list -> list.map { it.toModel() } }

    fun observeDiamondAuditLogs(): Flow<List<DiamondAuditLog>> =
        dao.observeDiamondAuditLogs().map { list -> list.map { it.toModel() } }

    suspend fun registerNewUserAccount(
        nickname: String,
        countryOption: CountryOption,
        gender: String = "male",
        deviceInstallId: String = getDeviceInstallId(),
        nowMillis: Long = System.currentTimeMillis()
    ): Result<UserPublicProfile> {
        ensureSeeded()
        val cleanNickname = nickname.trim().take(40)
        if (cleanNickname.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter a valid nickname."))
        }
        val cleanGender = if (gender.lowercase() in listOf("male", "female", "other")) gender.lowercase() else "male"
        return welcomeClaimMutex.withLock {
            withContext(Dispatchers.IO) {
                val uid = "user_${UUID.randomUUID().toString().replace("-", "").take(10)}"
                var candidatePartyId: String
                do {
                    candidatePartyId = (900000000 + kotlin.math.abs(UUID.randomUUID().hashCode()) % 99000000).toString()
                } while (dao.findProfileByExactPartyId(candidatePartyId) != null)

                val existingDeviceTracks = dao.countWelcomeTracksForDevice(deviceInstallId)
                val eligibleForWelcome = existingDeviceTracks < MAX_WELCOME_TRACKS_PER_DEVICE

                val account = UserAccount(
                    id = uid,
                    userId = uid,
                    email = "$uid@partystay.app",
                    countryCode = countryOption.code,
                    countryName = countryOption.name,
                    coins = 1000L,
                    diamonds = 100L,
                    earningsUsdCents = 0L,
                    role = "user",
                    banned = false,
                    welcomeRewardEligible = eligibleForWelcome,
                    registeredAtMillis = nowMillis
                )
                val profile = UserPublicProfile(
                    id = uid,
                    userId = uid,
                    partyId = candidatePartyId,
                    nickname = cleanNickname,
                    avatarKey = "fox_gold",
                    coverKey = "royal_castle",
                    countryCode = countryOption.code,
                    countryName = countryOption.name,
                    countryFlag = countryOption.flag,
                    gender = cleanGender,
                    wealthLevel = 1,
                    charmLevel = 1,
                    vipLevel = 0,
                    assignedRoles = emptyList(),
                    onlineStatus = "online"
                )
                val welcomeProgress = WelcomeRewardProgress(
                    id = uid,
                    userId = uid,
                    eligible = eligibleForWelcome,
                    registeredAtMillis = nowMillis,
                    claimedDays = emptyList(),
                    lastPopupShownDay = 0,
                    completed = false,
                    deviceInstallId = deviceInstallId,
                    updatedAtMillis = nowMillis
                )
                db.withTransaction {
                    dao.upsertAccount(account.toEntity())
                    dao.upsertProfile(profile.toEntity())
                    dao.upsertWelcomeProgress(welcomeProgress.toEntity())
                }
                Result.success(profile)
            }
        }
    }

    suspend fun markWelcomePopupShown(uid: String, shownDay: Int) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dao.getWelcomeProgress(uid)?.let { current ->
                if (shownDay > current.lastPopupShownDay) {
                    dao.upsertWelcomeProgress(
                        current.copy(
                            lastPopupShownDay = shownDay.coerceIn(1, WelcomeRewardProgress.TOTAL_WELCOME_DAYS),
                            updatedAtMillis = System.currentTimeMillis()
                        )
                    )
                }
            }
        }
    }

    suspend fun claimWelcomeRewardDay(
        uid: String,
        deviceInstallId: String = getDeviceInstallId(),
        nowMillis: Long = System.currentTimeMillis()
    ): Result<WelcomeRewardClaimRecord> {
        ensureSeeded()
        return welcomeClaimMutex.withLock {
            withContext(Dispatchers.IO) {
                db.withTransaction {
                    val account = dao.getAccount(uid)
                        ?: return@withTransaction Result.failure(IllegalStateException("Account not found."))
                    if (account.banned) {
                        return@withTransaction Result.failure(SecurityException("Banned accounts cannot claim rewards."))
                    }

                    val progress = dao.getWelcomeProgress(uid)
                    if (progress == null || !progress.eligible || !account.welcomeRewardEligible) {
                        return@withTransaction Result.failure(
                            SecurityException("Welcome reward is only available for newly registered accounts.")
                        )
                    }
                    if (progress.completed || progress.claimedDays.size >= WelcomeRewardProgress.TOTAL_WELCOME_DAYS) {
                        return@withTransaction Result.failure(
                            IllegalStateException("7-Day Welcome Reward program has already ended for this account.")
                        )
                    }
                    if (nowMillis < progress.registeredAtMillis) {
                        return@withTransaction Result.failure(
                            SecurityException("Invalid system timestamp for reward claim.")
                        )
                    }

                    val deviceTrackCount = dao.countWelcomeTracksForDevice(deviceInstallId)
                    if (deviceTrackCount > MAX_WELCOME_TRACKS_PER_DEVICE) {
                        return@withTransaction Result.failure(
                            SecurityException("Device welcome reward claim limit exceeded.")
                        )
                    }

                    val nextDay = (1..WelcomeRewardProgress.TOTAL_WELCOME_DAYS)
                        .firstOrNull { it !in progress.claimedDays }
                        ?: return@withTransaction Result.failure(
                            IllegalStateException("All 7 days have already been claimed.")
                        )

                    val progressModel = progress.toModel()
                    val maxUnlocked = progressModel.unlockedUpToDay(nowMillis)
                    if (nextDay > maxUnlocked) {
                        return@withTransaction Result.failure(
                            IllegalStateException("Day $nextDay reward is not available yet. Come back tomorrow!")
                        )
                    }

                    val claimKey = "${uid}::day_${nextDay}"
                    if (dao.getWelcomeClaim(claimKey) != null) {
                        return@withTransaction Result.failure(
                            IllegalStateException("Day $nextDay reward has already been claimed.")
                        )
                    }

                    val config = dao.getAppConfig()?.toModel() ?: DemoSampleData.initialAppConfig()
                    val tier = config.welcomeRewards.firstOrNull { it.dayNumber == nextDay }
                        ?: PartyStayCatalogDefaults.defaultWelcomeRewards.first { it.dayNumber == nextDay }

                    val txId = "welcome_${uid.take(8)}_d${nextDay}_${UUID.randomUUID().toString().take(6)}"
                    val safeCoins = tier.coinsAmount.coerceAtLeast(0L)
                    val safeDiamonds = tier.diamondsAmount.coerceAtLeast(0L)

                    // 1. Credit balance atomically
                    dao.upsertAccount(
                        account.copy(
                            coins = account.coins + safeCoins,
                            diamonds = account.diamonds + safeDiamonds,
                            lastTxId = txId
                        )
                    )

                    // 2. Credit item / timed vehicle / frame / VIP / gift box
                    if (tier.itemId.isNotBlank()) {
                        val existingInv = dao.getInventory(uid)
                        val matching = existingInv.firstOrNull { it.itemId == tier.itemId }
                        val durationMs = if (tier.durationDays > 0) {
                            tier.durationDays.toLong() * WelcomeRewardProgress.ONE_DAY_MILLIS
                        } else 0L
                        val newExpiry = if (durationMs > 0L) {
                            maxOf(matching?.expiresAtMillis ?: 0L, nowMillis) + durationMs
                        } else {
                            matching?.expiresAtMillis ?: 0L
                        }
                        val autoEquip = tier.itemCategory in listOf("frame", "vehicle")
                        if (autoEquip) {
                            val clearedOthers = existingInv
                                .filter { it.category == tier.itemCategory && it.itemId != tier.itemId && it.equipped }
                                .map { it.copy(equipped = false) }
                            if (clearedOthers.isNotEmpty()) dao.upsertInventoryItems(clearedOthers)
                        }
                        val invItem = if (matching != null) {
                            matching.copy(
                                quantity = matching.quantity + 1,
                                equipped = autoEquip || matching.equipped,
                                expiresAtMillis = newExpiry
                            )
                        } else {
                            InventoryItem(
                                id = tier.itemId,
                                itemId = tier.itemId,
                                userId = uid,
                                category = tier.itemCategory.ifBlank { "gift" },
                                name = tier.itemName.ifBlank { tier.title },
                                iconKey = tier.iconKey,
                                quantity = 1,
                                equipped = autoEquip,
                                expiresAtMillis = newExpiry
                            ).toEntity()
                        }
                        dao.upsertInventoryItem(invItem)
                    }

                    // 3. Upgrade profile VIP / equipped cosmetic / badges
                    dao.getProfile(uid)?.let { prof ->
                        var updatedProf = prof
                        if (tier.itemCategory == "frame" && tier.itemId.isNotBlank()) {
                            updatedProf = updatedProf.copy(equippedFrameId = tier.itemId)
                        }
                        if (tier.itemCategory == "vehicle" && tier.itemId.isNotBlank()) {
                            updatedProf = updatedProf.copy(equippedVehicleId = tier.itemId)
                        }
                        if (tier.vipTier > 0) {
                            updatedProf = updatedProf.copy(
                                vipLevel = maxOf(updatedProf.vipLevel, tier.vipTier),
                                badges = (updatedProf.badges + "VIP ${tier.vipTier}").distinct()
                            )
                        }
                        if (nextDay == WelcomeRewardProgress.TOTAL_WELCOME_DAYS) {
                            updatedProf = updatedProf.copy(
                                badges = (updatedProf.badges + "7-Day Welcome Star").distinct()
                            )
                        }
                        dao.upsertProfile(updatedProf)
                    }

                    // 4. Record transaction history
                    val summaryParts = buildList {
                        if (safeCoins > 0L) add("+$safeCoins Coins")
                        if (safeDiamonds > 0L) add("+$safeDiamonds Diamonds")
                        if (tier.itemName.isNotBlank() && tier.rewardType != "coins") {
                            val dur = if (tier.durationDays > 0) " (${tier.durationDays}d)" else ""
                            add("${tier.itemName}$dur")
                        }
                    }.joinToString(" • ").ifBlank { tier.title }

                    dao.insertTransaction(
                        WalletTransaction(
                            id = txId,
                            userId = uid,
                            counterpartyUid = "system_welcome",
                            counterpartyName = "Party Stay Welcome",
                            type = "welcome_reward",
                            currency = if (safeCoins > 0L || safeDiamonds == 0L) "coins" else "diamonds",
                            amount = (safeCoins + safeDiamonds).coerceAtLeast(1L),
                            note = "Day $nextDay Daily Reward: $summaryParts",
                            participantUids = listOf(uid)
                        ).toEntity(createdAtMillis = nowMillis)
                    )

                    // 5. Insert immutable claim record (ABORT on duplicate claimKey)
                    val claimRecord = WelcomeRewardClaimRecord(
                        id = claimKey,
                        userId = uid,
                        dayNumber = nextDay,
                        rewardTitle = tier.title,
                        rewardSummary = summaryParts,
                        coinsGranted = safeCoins,
                        diamondsGranted = safeDiamonds,
                        itemId = tier.itemId,
                        durationDays = tier.durationDays,
                        claimedAtMillis = nowMillis,
                        deviceInstallId = deviceInstallId,
                        txId = txId
                    )
                    dao.insertWelcomeClaim(claimRecord.toEntity())

                    // 6. Advance progress and mark completed permanently after Day 7
                    val updatedClaimedDays = (progress.claimedDays + nextDay).distinct().sorted()
                    val isCompleted = nextDay >= WelcomeRewardProgress.TOTAL_WELCOME_DAYS ||
                        updatedClaimedDays.size >= WelcomeRewardProgress.TOTAL_WELCOME_DAYS
                    dao.upsertWelcomeProgress(
                        progress.copy(
                            claimedDays = updatedClaimedDays,
                            lastPopupShownDay = maxOf(progress.lastPopupShownDay, nextDay),
                            completed = isCompleted,
                            updatedAtMillis = nowMillis
                        )
                    )

                    Result.success(claimRecord)
                }
            }
        }
    }

    // Rankings backed by Room SQLite queries
    fun observeGameRankings(): Flow<List<UserPublicProfile>> =
        dao.observeGameRankings().map { list -> list.map { it.toModel() } }

    fun observeGiftingRankings(): Flow<List<UserPublicProfile>> =
        dao.observeGiftingRankings().map { list -> list.map { it.toModel() } }

    fun observeGiftSendRankings(): Flow<List<UserPublicProfile>> =
        dao.observeGiftSendRankings().map { list -> list.map { it.toModel() } }

    suspend fun findUserByExactPartyId(partyId: String): UserPublicProfile? {
        ensureSeeded()
        val clean = partyId.trim()
        if (clean.isEmpty()) return null
        return withContext(Dispatchers.IO) {
            dao.findProfileByExactPartyId(clean)?.toModel()
        }
    }

    suspend fun updateUserCountry(uid: String, country: CountryOption) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            db.withTransaction {
                dao.getAccount(uid)?.let { acc ->
                    dao.upsertAccount(acc.copy(countryCode = country.code, countryName = country.name))
                }
                dao.getProfile(uid)?.let { prof ->
                    dao.upsertProfile(
                        prof.copy(
                            countryCode = country.code,
                            countryName = country.name,
                            countryFlag = country.flag
                        )
                    )
                }
            }
        }
    }

    suspend fun recordGamePoints(uid: String, pointsDelta: Long) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dao.getProfile(uid)?.let { prof ->
                dao.upsertProfile(prof.copy(gameScore = prof.gameScore + pointsDelta))
            }
        }
    }

    suspend fun createRoom(
        owner: UserPublicProfile,
        title: String,
        category: String,
        announcement: String,
        backgroundTheme: String,
        password: String,
        countryOption: CountryOption,
        roomAvatarUri: String,
        roomCoverUri: String = "",
        seatCount: Int = 40
    ): Result<String> {
        ensureSeeded()
        val normalizedSeats = 40
        return withContext(Dispatchers.IO) {
            val id = "room_${UUID.randomUUID().toString().take(8)}"
            val cleanTitle = title.trim().ifBlank { "${owner.nickname}'s Party" }
            val cleanAnnouncement = announcement.trim().ifBlank { VoiceRoom.DEFAULT_ANNOUNCEMENT }
            val now = System.currentTimeMillis()
            val generatedRoomCode = owner.partyId.ifBlank {
                (100000000 + kotlin.math.abs(id.hashCode()) % 899999999).toString()
            }
            val room = VoiceRoom(
                id = id,
                roomCode = generatedRoomCode,
                ownerId = owner.userId,
                ownerName = owner.nickname,
                ownerAvatarKey = owner.avatarKey,
                roomAvatarUri = roomAvatarUri,
                roomCoverUri = roomCoverUri,
                title = cleanTitle,
                announcement = cleanAnnouncement,
                category = category,
                countryCode = countryOption.code,
                countryName = countryOption.name,
                countryFlag = countryOption.flag,
                roomLevel = 1,
                heatScore = 500L,
                backgroundTheme = backgroundTheme,
                seatCount = normalizedSeats,
                passwordProtected = password.isNotBlank(),
                roomPassword = password.trim(),
                onlineCount = 1,
                active = true,
                discoverable = true,
                superAdminIds = emptyList(),
                adminIds = emptyList(),
                moderatorIds = emptyList(),
                adminCanEditInfo = false
            )
            val seats = (0 until normalizedSeats).map { num ->
                if (num == 0) {
                    RoomSeat(
                        id = "seat_0",
                        roomId = id,
                        seatNumber = 0,
                        occupantUid = owner.userId,
                        occupantName = owner.nickname,
                        occupantAvatarUri = owner.avatarUri,
                        occupantAvatarKey = owner.avatarKey,
                        occupantIsPremium = owner.premiumActive,
                        occupantVipLevel = owner.vipLevel,
                        occupantBadge = owner.officialBadge,
                        occupantCountryFlag = owner.countryFlag,
                        occupantFrameId = owner.equippedFrameId,
                        hostUid = owner.userId
                    )
                } else {
                    RoomSeat(id = "seat_$num", roomId = id, seatNumber = num, hostUid = owner.userId)
                }
            }
            val welcomeMsg = RoomMessage(
                id = UUID.randomUUID().toString(),
                roomId = id,
                senderUid = "system",
                senderName = "Party Stay",
                text = "$cleanTitle opened with 40 seats in ${countryOption.flag} ${countryOption.name}!",
                type = "system"
            )
            val initialAnnouncement = RoomAnnouncement(
                id = "ann_${UUID.randomUUID().toString().take(8)}",
                roomId = id,
                authorUid = owner.userId,
                authorName = owner.nickname,
                authorAvatarUri = owner.avatarUri,
                authorAvatarKey = owner.avatarKey,
                authorRole = "Owner",
                message = cleanAnnouncement,
                createdAtMillis = now,
                updatedAtMillis = now
            )
            val ownerParticipant = RoomParticipant(
                id = owner.userId,
                roomId = id,
                uid = owner.userId,
                displayName = owner.nickname,
                partyId = owner.partyId,
                avatarKey = owner.avatarKey,
                countryFlag = owner.countryFlag,
                vipLevel = owner.vipLevel,
                verifiedHost = owner.officialBadge.isNotBlank(),
                active = true
            )
            db.withTransaction {
                dao.upsertRoom(room.toEntity(createdAtMillis = now))
                dao.upsertSeats(seats.map { it.toEntity() })
                dao.insertRoomMessage(welcomeMsg.toEntity(createdAtMillis = now))
                dao.upsertRoomAnnouncement(initialAnnouncement.toEntity())
                dao.upsertParticipant(ownerParticipant.toEntity())
            }
            Result.success(id)
        }
    }

    suspend fun joinRoom(roomId: String, profile: UserPublicProfile): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val roomEntity = dao.getRoom(roomId)
            if (roomEntity == null || !roomEntity.active) {
                return@withContext Result.failure(IllegalStateException("This room has ended or does not exist."))
            }
            val existing = dao.getParticipants(roomId).firstOrNull { it.uid == profile.userId }
            val activeBan = dao.getRoomBan(roomId, profile.userId)
            if (activeBan?.status == "ACTIVE" || existing?.blocked == true) {
                return@withContext Result.failure(
                    SecurityException("You are permanently kicked from this room until unbanned by a room admin.")
                )
            }
            db.withTransaction {
                if (roomEntity.seatCount != 40) {
                    dao.upsertRoom(roomEntity.copy(seatCount = 40))
                }
                val existingSeats = dao.getSeats(roomId)
                val existingNums = existingSeats.map { it.seatNumber }.toSet()
                val missingSeats = (0..39).filterNot { it in existingNums }.map { num ->
                    if (num == 0) {
                        val ownerProf = dao.getProfile(roomEntity.ownerId)
                        RoomSeat(
                            id = "seat_0",
                            roomId = roomId,
                            seatNumber = 0,
                            occupantUid = roomEntity.ownerId,
                            occupantName = roomEntity.ownerName,
                            occupantAvatarUri = ownerProf?.avatarUri.orEmpty(),
                            occupantAvatarKey = ownerProf?.avatarKey ?: roomEntity.ownerAvatarKey,
                            occupantIsPremium = ownerProf?.premiumActive ?: false,
                            occupantVipLevel = ownerProf?.vipLevel ?: 0,
                            occupantBadge = ownerProf?.officialBadge.orEmpty(),
                            occupantCountryFlag = ownerProf?.countryFlag ?: roomEntity.countryFlag,
                            occupantFrameId = ownerProf?.equippedFrameId.orEmpty(),
                            hostUid = roomEntity.ownerId
                        ).toEntity()
                    } else {
                        RoomSeat(id = "seat_$num", roomId = roomId, seatNumber = num, hostUid = roomEntity.ownerId).toEntity()
                    }
                }
                if (missingSeats.isNotEmpty()) dao.upsertSeats(missingSeats)
                dao.trimSeatsAbove(roomId, 39)
                val participant = RoomParticipant(
                    id = profile.userId,
                    roomId = roomId,
                    uid = profile.userId,
                    displayName = profile.nickname,
                    partyId = profile.partyId,
                    avatarKey = profile.avatarKey,
                    countryFlag = profile.countryFlag,
                    vipLevel = profile.vipLevel,
                    verifiedHost = profile.officialBadge.isNotBlank(),
                    active = true
                )
                dao.upsertParticipant(participant.toEntity())
                if (existing == null || !existing.active) {
                    dao.getRoom(roomId)?.let { room ->
                        dao.upsertRoom(room.copy(onlineCount = room.onlineCount + 1))
                    }
                }
                dao.insertRoomMessage(
                    RoomMessage(
                        id = UUID.randomUUID().toString(),
                        roomId = roomId,
                        senderUid = profile.userId,
                        senderName = profile.nickname,
                        text = "${profile.nickname} Joined Party",
                        type = "join"
                    ).toEntity()
                )
            }
            Result.success(Unit)
        }
    }

    suspend fun leaveRoom(roomId: String, uid: String) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            db.withTransaction {
                val seats = dao.getSeats(roomId).map { seat ->
                    if (seat.seatNumber >= 0 && seat.occupantUid == uid) {
                        seat.copy(
                            occupantUid = "",
                            occupantName = "",
                            occupantAvatarUri = "",
                            occupantAvatarKey = "fox_gold",
                            occupantIsPremium = false,
                            occupantVipLevel = 0,
                            occupantBadge = "",
                            occupantCountryFlag = "",
                            occupantFrameId = "",
                            muted = false,
                            speaking = false
                        )
                    } else seat
                }
                dao.upsertSeats(seats)
                dao.getParticipants(roomId).firstOrNull { it.uid == uid }?.let { part ->
                    dao.upsertParticipant(part.copy(active = false))
                }
                dao.getRoom(roomId)?.let { room ->
                    dao.upsertRoom(room.copy(onlineCount = (room.onlineCount - 1).coerceAtLeast(1)))
                }
            }
        }
    }

    suspend fun takeSeat(roomId: String, seatId: String, profile: UserPublicProfile): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            db.withTransaction {
                val room = dao.getRoom(roomId)
                    ?: return@withTransaction Result.failure(IllegalStateException("Room not found"))
                val activeBan = dao.getRoomBan(roomId, profile.userId)
                val part = dao.getParticipants(roomId).firstOrNull { it.uid == profile.userId }
                if (activeBan?.status == "ACTIVE" || part?.blocked == true) {
                    return@withTransaction Result.failure(
                        SecurityException("You are permanently kicked from this room until unbanned by a room admin.")
                    )
                }
                val existing = dao.getSeats(roomId)
                val target = existing.firstOrNull { it.id == seatId }
                    ?: return@withTransaction Result.failure(IllegalStateException("Seat not found"))
                if (target.locked || (target.occupantUid.isNotBlank() && target.occupantUid != profile.userId)) {
                    return@withTransaction Result.failure(IllegalStateException("This seat is no longer available."))
                }
                val previousWasMuted = existing.firstOrNull { it.occupantUid == profile.userId }?.muted ?: false
                val updated = existing.map { s ->
                    when {
                        s.id == seatId -> s.copy(
                            occupantUid = profile.userId,
                            occupantName = profile.nickname,
                            occupantAvatarUri = profile.avatarUri,
                            occupantAvatarKey = profile.avatarKey,
                            occupantIsPremium = profile.premiumActive,
                            occupantVipLevel = profile.vipLevel,
                            occupantBadge = profile.officialBadge,
                            occupantCountryFlag = profile.countryFlag,
                            occupantFrameId = profile.equippedFrameId,
                            hostUid = room.ownerId,
                            muted = previousWasMuted,
                            speaking = false
                        )
                        s.seatNumber >= 0 && s.occupantUid == profile.userId -> s.copy(
                            occupantUid = "",
                            occupantName = "",
                            occupantAvatarUri = "",
                            occupantAvatarKey = "fox_gold",
                            occupantIsPremium = false,
                            occupantVipLevel = 0,
                            occupantBadge = "",
                            occupantCountryFlag = "",
                            occupantFrameId = "",
                            muted = false,
                            speaking = false
                        )
                        else -> s
                    }
                }
                dao.upsertSeats(updated)
                Result.success(Unit)
            }
        }
    }

    suspend fun inviteToSeat(roomId: String, seatId: String, target: UserPublicProfile): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            db.withTransaction {
                val room = dao.getRoom(roomId)
                    ?: return@withTransaction Result.failure(IllegalStateException("Room not found"))
                val activeBan = dao.getRoomBan(roomId, target.userId)
                val part = dao.getParticipants(roomId).firstOrNull { it.uid == target.userId }
                if (activeBan?.status == "ACTIVE" || part?.blocked == true) {
                    return@withTransaction Result.failure(
                        SecurityException("This user is banned from the room and must be unbanned first.")
                    )
                }
                val existing = dao.getSeats(roomId)
                val seat = existing.firstOrNull { it.id == seatId }
                    ?: return@withTransaction Result.failure(IllegalStateException("Seat not found"))
                if (seat.occupantUid.isNotBlank() && seat.occupantUid != target.userId) {
                    return@withTransaction Result.failure(IllegalStateException("This seat is no longer available."))
                }
                val updated = existing.map { s ->
                    when {
                        s.id == seatId -> s.copy(
                            occupantUid = target.userId,
                            occupantName = target.nickname,
                            occupantAvatarUri = target.avatarUri,
                            occupantAvatarKey = target.avatarKey,
                            occupantIsPremium = target.premiumActive,
                            occupantVipLevel = target.vipLevel,
                            occupantBadge = target.officialBadge,
                            occupantCountryFlag = target.countryFlag,
                            occupantFrameId = target.equippedFrameId,
                            hostUid = room.ownerId,
                            muted = false,
                            locked = false
                        )
                        s.seatNumber >= 0 && s.occupantUid == target.userId -> s.copy(
                            occupantUid = "",
                            occupantName = "",
                            occupantAvatarUri = "",
                            occupantAvatarKey = "fox_gold",
                            occupantIsPremium = false,
                            occupantVipLevel = 0,
                            occupantBadge = "",
                            occupantCountryFlag = "",
                            occupantFrameId = "",
                            muted = false,
                            speaking = false
                        )
                        else -> s
                    }
                }
                dao.upsertSeats(updated)
                Result.success(Unit)
            }
        }
    }

    suspend fun clearSeat(roomId: String, seatId: String) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            val updated = dao.getSeats(roomId).map { s ->
                if (s.id == seatId) {
                    s.copy(
                        occupantUid = "",
                        occupantName = "",
                        occupantAvatarUri = "",
                        occupantAvatarKey = "fox_gold",
                        occupantIsPremium = false,
                        occupantVipLevel = 0,
                        occupantBadge = "",
                        occupantCountryFlag = "",
                        occupantFrameId = "",
                        muted = false,
                        speaking = false
                    )
                } else s
            }
            dao.upsertSeats(updated)
        }
    }

    suspend fun toggleSeatMute(roomId: String, seatId: String, muted: Boolean) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            val updated = dao.getSeats(roomId).map { s ->
                if (s.id == seatId) s.copy(muted = muted, speaking = if (muted) false else s.speaking) else s
            }
            dao.upsertSeats(updated)
        }
    }

    suspend fun toggleSeatLock(roomId: String, seatId: String, locked: Boolean) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            val updated = dao.getSeats(roomId).map { s ->
                if (s.id == seatId) {
                    if (locked) {
                        s.copy(
                            locked = true,
                            occupantUid = "",
                            occupantName = "",
                            occupantAvatarUri = "",
                            occupantAvatarKey = "fox_gold",
                            occupantIsPremium = false,
                            occupantVipLevel = 0,
                            occupantBadge = "",
                            occupantCountryFlag = "",
                            occupantFrameId = "",
                            muted = false,
                            speaking = false
                        )
                    } else s.copy(locked = false)
                } else s
            }
            dao.upsertSeats(updated)
        }
    }

    suspend fun updateRoomSettings(roomId: String, bg: String, pass: String, ann: String, coHostIds: List<String>) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dao.getRoom(roomId)?.let { room ->
                dao.upsertRoom(
                    room.copy(
                        backgroundTheme = bg,
                        roomPassword = pass,
                        passwordProtected = pass.isNotBlank(),
                        announcement = ann,
                        coHostIds = coHostIds
                    )
                )
            }
        }
    }

    suspend fun updateRoomFullInfo(
        roomId: String,
        actorUid: String,
        title: String,
        announcement: String,
        roomAvatarUri: String,
        roomCoverUri: String,
        backgroundTheme: String,
        seatCount: Int,
        password: String,
        adminCanEditInfo: Boolean,
        discoverable: Boolean? = null
    ): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val room = dao.getRoom(roomId) ?: return@withContext Result.failure(IllegalStateException("Room not found"))
            val isOwner = room.ownerId == actorUid
            val isGrantedAdmin = (actorUid in room.superAdminIds || actorUid in room.adminIds) && room.adminCanEditInfo
            if (!isOwner && !isGrantedAdmin) {
                return@withContext Result.failure(IllegalStateException("Only the Room Owner can modify room information."))
            }
            val cleanPass = password.trim()
            val normalizedSeats = 40
            db.withTransaction {
                if (isOwner) {
                    dao.upsertRoom(
                        room.copy(
                            title = title.trim().ifBlank { room.title }.take(80),
                            announcement = announcement.trim().ifBlank { VoiceRoom.DEFAULT_ANNOUNCEMENT }.take(240),
                            roomAvatarUri = roomAvatarUri,
                            roomCoverUri = roomCoverUri,
                            backgroundTheme = backgroundTheme,
                            seatCount = normalizedSeats,
                            roomPassword = cleanPass,
                            passwordProtected = cleanPass.isNotBlank(),
                            adminCanEditInfo = adminCanEditInfo,
                            discoverable = discoverable ?: room.discoverable
                        )
                    )
                    val existingSeats = dao.getSeats(roomId)
                    val existingNums = existingSeats.map { it.seatNumber }.toSet()
                    val added = (0..39).filterNot { it in existingNums }.map { num ->
                        RoomSeat(id = "seat_$num", roomId = roomId, seatNumber = num, hostUid = room.ownerId).toEntity()
                    }
                    if (added.isNotEmpty()) dao.upsertSeats(added)
                    dao.trimSeatsAbove(roomId, 39)
                } else {
                    dao.upsertRoom(
                        room.copy(
                            announcement = announcement.trim().ifBlank { room.announcement }.take(240),
                            backgroundTheme = backgroundTheme
                        )
                    )
                }
            }
            Result.success(Unit)
        }
    }

    suspend fun setRoomSuperAdmin(roomId: String, actorUid: String, targetUid: String, assign: Boolean): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val room = dao.getRoom(roomId) ?: return@withContext Result.failure(IllegalStateException("Room not found"))
            if (room.ownerId != actorUid) {
                return@withContext Result.failure(SecurityException("Only the Room Owner can assign or remove Super Admins."))
            }
            if (targetUid.isBlank() || targetUid == room.ownerId) {
                return@withContext Result.failure(IllegalArgumentException("Invalid target user"))
            }
            val updatedSuperAdmins = if (assign) (room.superAdminIds + targetUid).distinct() else room.superAdminIds.filterNot { it == targetUid }
            val updatedAdmins = if (assign) (room.adminIds + targetUid).distinct() else room.adminIds
            dao.upsertRoom(room.copy(superAdminIds = updatedSuperAdmins, adminIds = updatedAdmins))
            Result.success(Unit)
        }
    }

    suspend fun setRoomAdmin(roomId: String, actorUid: String, targetUid: String, assign: Boolean): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val room = dao.getRoom(roomId) ?: return@withContext Result.failure(IllegalStateException("Room not found"))
            if (room.ownerId != actorUid && actorUid !in room.superAdminIds) {
                return@withContext Result.failure(SecurityException("Only the Room Owner or Super Admin can manage Room Admins."))
            }
            if (targetUid.isBlank() || targetUid == room.ownerId) return@withContext Result.failure(IllegalStateException("Invalid user"))
            val updatedAdmins = if (assign) {
                (room.adminIds + targetUid).distinct()
            } else {
                room.adminIds.filterNot { it == targetUid }
            }
            val updatedSuperAdmins = if (assign) room.superAdminIds else room.superAdminIds.filterNot { it == targetUid }
            val updatedCoHosts = if (assign) {
                (room.coHostIds + targetUid).distinct()
            } else {
                room.coHostIds.filterNot { it == targetUid }
            }
            dao.upsertRoom(room.copy(superAdminIds = updatedSuperAdmins, adminIds = updatedAdmins, coHostIds = updatedCoHosts))
            Result.success(Unit)
        }
    }

    suspend fun setRoomModerator(roomId: String, actorUid: String, targetUid: String, assign: Boolean): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val room = dao.getRoom(roomId) ?: return@withContext Result.failure(IllegalStateException("Room not found"))
            if (room.ownerId != actorUid && actorUid !in room.superAdminIds) {
                return@withContext Result.failure(SecurityException("Only the Room Owner or Super Admin can manage Moderators."))
            }
            if (targetUid.isBlank() || targetUid == room.ownerId) return@withContext Result.failure(IllegalArgumentException("Invalid user"))
            val updatedMods = if (assign) (room.moderatorIds + targetUid).distinct() else room.moderatorIds.filterNot { it == targetUid }
            dao.upsertRoom(room.copy(moderatorIds = updatedMods))
            Result.success(Unit)
        }
    }

    suspend fun setRoomCoHost(roomId: String, actorUid: String, targetUid: String, assign: Boolean): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val room = dao.getRoom(roomId) ?: return@withContext Result.failure(IllegalStateException("Room not found"))
            if (room.ownerId != actorUid && actorUid !in room.superAdminIds) {
                return@withContext Result.failure(IllegalStateException("Only the Room Owner can assign or remove Co-Hosts."))
            }
            if (targetUid.isBlank()) return@withContext Result.failure(IllegalStateException("Invalid user"))
            val updatedCoHosts = if (assign) {
                (room.coHostIds + targetUid).distinct()
            } else {
                room.coHostIds.filterNot { it == targetUid }
            }
            dao.upsertRoom(room.copy(coHostIds = updatedCoHosts))
            Result.success(Unit)
        }
    }

    suspend fun closeRoom(roomId: String, actorUid: String): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val room = dao.getRoom(roomId) ?: return@withContext Result.failure(IllegalStateException("Room not found"))
            if (room.ownerId != actorUid && actorUid != AuthConfig.DEMO_ADMIN_UID) {
                return@withContext Result.failure(IllegalStateException("Only the Room Owner can close this room."))
            }
            dao.upsertRoom(room.copy(active = false, discoverable = false))
            Result.success(Unit)
        }
    }

    suspend fun kickUserWithReason(
        roomId: String,
        actorUid: String,
        targetUid: String,
        reason: String = "Removed by room admin",
        alsoBlock: Boolean = true
    ): Result<RoomKickLog> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val room = dao.getRoom(roomId) ?: return@withContext Result.failure(IllegalStateException("Room not found"))
            val isAuthorized = room.ownerId == actorUid ||
                actorUid in room.superAdminIds ||
                actorUid in room.adminIds ||
                actorUid in room.moderatorIds ||
                actorUid in room.coHostIds ||
                isAuthorizedAdminUser(actorUid)
            if (!isAuthorized) {
                return@withContext Result.failure(SecurityException("Only Room Owner or Admins can kick users."))
            }
            if (targetUid == room.ownerId) {
                return@withContext Result.failure(SecurityException("Room Owner cannot be kicked."))
            }
            val actorProf = dao.getProfile(actorUid)
            val targetProf = dao.getProfile(targetUid)
            val targetPart = dao.getParticipants(roomId).firstOrNull { it.uid == targetUid }
            val now = System.currentTimeMillis()
            val actorRole = when {
                actorUid == room.ownerId -> "Owner"
                actorUid in room.superAdminIds -> "Super Admin"
                actorUid in room.adminIds -> "Admin"
                else -> "Moderator"
            }
            val cleanReason = reason.trim().ifBlank { "Removed by room admin" }.take(200)
            val targetName = targetProf?.nickname ?: targetPart?.displayName ?: targetUid
            val targetPartyId = targetProf?.partyId ?: targetPart?.partyId.orEmpty()
            val targetAvatarKey = targetProf?.avatarKey ?: targetPart?.avatarKey ?: "fox_gold"
            val targetAvatarUri = targetProf?.avatarUri.orEmpty()
            val actorName = actorProf?.nickname ?: if (actorUid == room.ownerId) room.ownerName else "Admin"
            val actorPartyId = actorProf?.partyId.orEmpty()
            val logStatus = if (alsoBlock) "ACTIVE" else "INACTIVE"
            val log = RoomKickLog(
                id = "klog_${UUID.randomUUID().toString().take(8)}",
                roomId = roomId,
                actorUid = actorUid,
                actorName = actorName,
                actorPartyId = actorPartyId,
                actorAvatarKey = actorProf?.avatarKey ?: "fox_gold",
                actorAvatarUri = actorProf?.avatarUri.orEmpty(),
                actorRole = actorRole,
                targetUid = targetUid,
                targetName = targetName,
                targetPartyId = targetPartyId,
                targetAvatarKey = targetAvatarKey,
                targetAvatarUri = targetAvatarUri,
                reason = cleanReason,
                status = logStatus,
                createdAtMillis = now
            )
            db.withTransaction {
                val seats = dao.getSeats(roomId).map { s ->
                    if (s.seatNumber >= 0 && s.occupantUid == targetUid) {
                        s.copy(
                            occupantUid = "",
                            occupantName = "",
                            occupantAvatarUri = "",
                            occupantAvatarKey = "fox_gold",
                            occupantIsPremium = false,
                            occupantVipLevel = 0,
                            occupantBadge = "",
                            occupantCountryFlag = "",
                            occupantFrameId = "",
                            muted = false,
                            speaking = false
                        )
                    } else s
                }
                dao.upsertSeats(seats)
                val updatedPart = (targetPart?.toModel() ?: RoomParticipant(
                    id = targetUid,
                    roomId = roomId,
                    uid = targetUid,
                    displayName = targetName,
                    partyId = targetPartyId,
                    avatarKey = targetAvatarKey
                )).copy(blocked = alsoBlock, active = false)
                dao.upsertParticipant(updatedPart.toEntity())
                if (alsoBlock) {
                    dao.upsertRoomBan(
                        RoomBan(
                            id = targetUid,
                            roomId = roomId,
                            userId = targetUid,
                            targetName = targetName,
                            targetPartyId = targetPartyId,
                            targetAvatarKey = targetAvatarKey,
                            targetAvatarUri = targetAvatarUri,
                            kickedByUid = actorUid,
                            kickedByName = actorName,
                            kickedByPartyId = actorPartyId,
                            kickedByRole = actorRole,
                            reason = cleanReason,
                            status = "ACTIVE",
                            kickedAtMillis = now
                        ).toEntity()
                    )
                }
                dao.insertRoomKickLog(log.toEntity())
            }
            Result.success(log)
        }
    }

    suspend fun unkickUser(
        roomId: String,
        actorUid: String,
        targetUid: String
    ): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val room = dao.getRoom(roomId) ?: return@withContext Result.failure(IllegalStateException("Room not found"))
            val isAuthorized = room.ownerId == actorUid ||
                actorUid in room.superAdminIds ||
                actorUid in room.adminIds ||
                actorUid in room.moderatorIds ||
                isAuthorizedAdminUser(actorUid)
            if (!isAuthorized) {
                return@withContext Result.failure(SecurityException("Only Room Owner or Admins can unkick users."))
            }
            val actorProf = dao.getProfile(actorUid)
            val actorName = actorProf?.nickname ?: if (actorUid == room.ownerId) room.ownerName else "Admin"
            val targetProf = dao.getProfile(targetUid)
            val existingBan = dao.getRoomBan(roomId, targetUid)
            val targetPart = dao.getParticipants(roomId).firstOrNull { it.uid == targetUid }
            val targetName = targetProf?.nickname ?: existingBan?.targetName ?: targetPart?.displayName ?: targetUid
            val now = System.currentTimeMillis()
            db.withTransaction {
                if (existingBan != null) {
                    dao.upsertRoomBan(
                        existingBan.copy(
                            status = "INACTIVE",
                            unbannedByUid = actorUid,
                            unbannedByName = actorName,
                            unbannedAtMillis = now
                        )
                    )
                } else {
                    dao.upsertRoomBan(
                        RoomBan(
                            id = targetUid,
                            roomId = roomId,
                            userId = targetUid,
                            targetName = targetName,
                            targetPartyId = targetProf?.partyId.orEmpty(),
                            status = "INACTIVE",
                            unbannedByUid = actorUid,
                            unbannedByName = actorName,
                            unbannedAtMillis = now
                        ).toEntity()
                    )
                }
                dao.markKickLogsUnbanned(
                    roomId = roomId,
                    targetUid = targetUid,
                    status = "INACTIVE",
                    unbannedByUid = actorUid,
                    unbannedByName = actorName,
                    unbannedAtMillis = now
                )
                targetPart?.let { part ->
                    dao.upsertParticipant(part.copy(blocked = false))
                }
                dao.insertRoomMessage(
                    RoomMessage(
                        id = UUID.randomUUID().toString(),
                        roomId = roomId,
                        senderUid = "system",
                        senderName = "Party Stay",
                        text = "$targetName was unbanned by $actorName",
                        type = "system"
                    ).toEntity(now)
                )
            }
            Result.success(Unit)
        }
    }

    suspend fun blockUserInRoom(roomId: String, targetUid: String, actorUid: String = "") {
        ensureSeeded()
        val room = withContext(Dispatchers.IO) { dao.getRoom(roomId) }
        val resolvedActor = actorUid.ifBlank { room?.ownerId.orEmpty() }
        if (resolvedActor.isNotBlank()) {
            kickUserWithReason(roomId, resolvedActor, targetUid, "Removed & blocked from room", alsoBlock = true)
            return
        }
        withContext(Dispatchers.IO) {
            db.withTransaction {
                val seats = dao.getSeats(roomId).map { s ->
                    if (s.seatNumber >= 0 && s.occupantUid == targetUid) {
                        s.copy(
                            occupantUid = "",
                            occupantName = "",
                            occupantAvatarUri = "",
                            occupantAvatarKey = "fox_gold",
                            occupantIsPremium = false,
                            occupantVipLevel = 0,
                            occupantBadge = "",
                            occupantCountryFlag = "",
                            occupantFrameId = "",
                            muted = false,
                            speaking = false
                        )
                    } else s
                }
                dao.upsertSeats(seats)
                dao.getParticipants(roomId).firstOrNull { it.uid == targetUid }?.let { part ->
                    dao.upsertParticipant(part.copy(blocked = true, active = false))
                }
            }
        }
    }

    suspend fun saveRoomAnnouncement(
        roomId: String,
        actorUid: String,
        existingId: String = "",
        message: String
    ): Result<RoomAnnouncement> {
        ensureSeeded()
        val cleanMsg = message.trim().take(280)
        if (cleanMsg.isBlank()) {
            return Result.failure(IllegalArgumentException("Announcement message cannot be empty."))
        }
        return withContext(Dispatchers.IO) {
            val room = dao.getRoom(roomId) ?: return@withContext Result.failure(IllegalStateException("Room not found"))
            val isAuthorized = room.ownerId == actorUid || actorUid in room.superAdminIds || actorUid in room.adminIds || isAuthorizedAdminUser(actorUid)
            if (!isAuthorized) {
                return@withContext Result.failure(SecurityException("Only Room Owner or Admins can post announcements."))
            }
            val actorProf = dao.getProfile(actorUid)
            val now = System.currentTimeMillis()
            val roleLabel = when {
                actorUid == room.ownerId -> "Owner"
                actorUid in room.superAdminIds -> "Super Admin"
                else -> "Admin"
            }
            val id = existingId.ifBlank { "ann_${UUID.randomUUID().toString().take(8)}" }
            val existingAnn = if (existingId.isNotBlank()) {
                dao.observeRoomAnnouncements(roomId).let { null }
            } else null
            val ann = RoomAnnouncement(
                id = id,
                roomId = roomId,
                authorUid = actorUid,
                authorName = actorProf?.nickname ?: room.ownerName,
                authorAvatarUri = actorProf?.avatarUri.orEmpty(),
                authorAvatarKey = actorProf?.avatarKey ?: "fox_gold",
                authorRole = roleLabel,
                message = cleanMsg,
                createdAtMillis = existingAnn ?: now,
                updatedAtMillis = now
            )
            db.withTransaction {
                dao.upsertRoomAnnouncement(ann.toEntity())
                dao.upsertRoom(room.copy(announcement = cleanMsg.take(240)))
            }
            Result.success(ann)
        }
    }

    suspend fun deleteRoomAnnouncement(roomId: String, actorUid: String, announcementId: String): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val room = dao.getRoom(roomId) ?: return@withContext Result.failure(IllegalStateException("Room not found"))
            val isAuthorized = room.ownerId == actorUid || actorUid in room.superAdminIds || actorUid in room.adminIds || isAuthorizedAdminUser(actorUid)
            if (!isAuthorized) {
                return@withContext Result.failure(SecurityException("Only Room Owner or Admins can delete announcements."))
            }
            dao.deleteRoomAnnouncement(roomId, announcementId)
            Result.success(Unit)
        }
    }

    suspend fun clearRoomKickLogs(roomId: String, actorUid: String): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val room = dao.getRoom(roomId) ?: return@withContext Result.failure(IllegalStateException("Room not found"))
            val isAuthorized = room.ownerId == actorUid || actorUid in room.superAdminIds || actorUid in room.adminIds || isAuthorizedAdminUser(actorUid)
            if (!isAuthorized) {
                return@withContext Result.failure(SecurityException("Only Room Owner or Admins can clear kick logs."))
            }
            dao.clearRoomKickLogs(roomId)
            Result.success(Unit)
        }
    }

    suspend fun sendRoomMessage(roomId: String, sender: UserPublicProfile, text: String) {
        if (text.isBlank()) return
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dao.insertRoomMessage(
                RoomMessage(
                    id = UUID.randomUUID().toString(),
                    roomId = roomId,
                    senderUid = sender.userId,
                    senderName = sender.nickname,
                    senderVipLevel = sender.vipLevel,
                    text = text.trim(),
                    type = "chat"
                ).toEntity()
            )
        }
    }

    suspend fun sendGift(
        roomId: String,
        senderAccount: UserAccount,
        senderProfile: UserPublicProfile,
        recipientUid: String,
        recipientName: String,
        gift: StoreCatalogItem,
        quantity: Int,
        fromBackpack: Boolean
    ): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val totalDiamonds = if (fromBackpack) 0L else gift.priceDiamonds * quantity
            val scoreDelta = (gift.priceDiamonds.coerceAtLeast(10L)) * quantity
            if (!fromBackpack && senderAccount.diamonds < totalDiamonds) {
                return@withContext Result.failure(IllegalStateException("Insufficient diamonds. Exchange earnings in Wallet."))
            }
            if (fromBackpack) {
                val invItem = dao.getInventory(senderAccount.userId).firstOrNull { it.itemId == gift.id }
                    ?: return@withContext Result.failure(IllegalStateException("Not enough ${gift.name} in Backpack"))
                val left = invItem.quantity - quantity
                if (left < 0) return@withContext Result.failure(IllegalStateException("Not enough ${gift.name} in Backpack"))
                db.withTransaction {
                    if (left == 0) dao.deleteInventoryItem(invItem.compositeId)
                    else dao.upsertInventoryItem(invItem.copy(quantity = left))
                }
            }

            db.withTransaction {
                if (!fromBackpack) {
                    dao.getAccount(senderAccount.userId)?.let { acc ->
                        dao.upsertAccount(acc.copy(diamonds = (acc.diamonds - totalDiamonds).coerceAtLeast(0L)))
                    }
                    if (recipientUid.isNotBlank() && recipientUid != senderAccount.userId) {
                        dao.getAccount(recipientUid)?.let { recAcc ->
                            dao.upsertAccount(
                                recAcc.copy(
                                    earningsUsdCents = recAcc.earningsUsdCents + (totalDiamonds / 10L).coerceAtLeast(1L)
                                )
                            )
                        }
                    }
                }

                // Update live gift ranking scores in SQLite
                dao.getProfile(senderProfile.userId)?.let { sp ->
                    dao.upsertProfile(sp.copy(giftSentScore = sp.giftSentScore + scoreDelta))
                }
                if (recipientUid.isNotBlank() && recipientUid != senderProfile.userId) {
                    dao.getProfile(recipientUid)?.let { rp ->
                        dao.upsertProfile(rp.copy(giftReceivedScore = rp.giftReceivedScore + scoreDelta))
                    }
                }

                dao.getRoom(roomId)?.let { r ->
                    dao.upsertRoom(r.copy(heatScore = r.heatScore + scoreDelta * 2L))
                }

                dao.insertRoomMessage(
                    RoomMessage(
                        id = UUID.randomUUID().toString(),
                        roomId = roomId,
                        senderUid = senderProfile.userId,
                        senderName = senderProfile.nickname,
                        senderVipLevel = senderProfile.vipLevel,
                        text = "sent $quantity x ${gift.name} to $recipientName",
                        type = "gift",
                        giftId = gift.id,
                        giftName = gift.name,
                        giftCount = quantity
                    ).toEntity()
                )

                dao.insertTransaction(
                    WalletTransaction(
                        id = "tx_${UUID.randomUUID().toString().take(8)}",
                        userId = senderAccount.userId,
                        counterpartyUid = recipientUid,
                        counterpartyName = recipientName,
                        type = "gift_sent",
                        currency = "diamonds",
                        amount = totalDiamonds.coerceAtLeast(quantity.toLong()),
                        note = "Sent $quantity x ${gift.name} to $recipientName",
                        participantUids = listOf(senderAccount.userId, recipientUid)
                    ).toEntity()
                )
            }
            Result.success(Unit)
        }
    }

    suspend fun exchangeToMyself(account: UserAccount, usdCents: Long, ratePerUsd: Int): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            if (usdCents <= 0 || usdCents > account.earningsUsdCents) {
                return@withContext Result.failure(IllegalStateException("Insufficient earnings balance"))
            }
            val diamonds = (usdCents * ratePerUsd) / 100L
            db.withTransaction {
                dao.getAccount(account.userId)?.let { current ->
                    dao.upsertAccount(
                        current.copy(
                            earningsUsdCents = current.earningsUsdCents - usdCents,
                            diamonds = current.diamonds + diamonds
                        )
                    )
                }
                dao.insertTransaction(
                    WalletTransaction(
                        id = "tx_${UUID.randomUUID().toString().take(8)}",
                        userId = account.userId,
                        counterpartyUid = account.userId,
                        counterpartyName = "Self",
                        type = "diamond_exchange",
                        currency = "diamonds",
                        amount = diamonds,
                        note = "Exchanged earnings to $diamonds Diamonds",
                        participantUids = listOf(account.userId)
                    ).toEntity()
                )
            }
            Result.success(Unit)
        }
    }

    suspend fun transferDiamonds(account: UserAccount, diamonds: Long, recipient: UserPublicProfile): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            if (diamonds <= 0 || diamonds > account.diamonds) {
                return@withContext Result.failure(IllegalStateException("Insufficient diamonds"))
            }
            db.withTransaction {
                dao.getAccount(account.userId)?.let { sender ->
                    dao.upsertAccount(sender.copy(diamonds = sender.diamonds - diamonds))
                }
                dao.getAccount(recipient.userId)?.let { recAcc ->
                    dao.upsertAccount(recAcc.copy(diamonds = recAcc.diamonds + diamonds))
                }
                dao.insertTransaction(
                    WalletTransaction(
                        id = "tx_${UUID.randomUUID().toString().take(8)}",
                        userId = account.userId,
                        counterpartyUid = recipient.userId,
                        counterpartyName = recipient.nickname,
                        type = "transfer_out",
                        currency = "diamonds",
                        amount = diamonds,
                        note = "Transferred $diamonds Diamonds to ${recipient.nickname}",
                        participantUids = listOf(account.userId, recipient.userId)
                    ).toEntity()
                )
            }
            Result.success(Unit)
        }
    }

    suspend fun submitWalletRequest(profile: UserPublicProfile, type: String, amount: Long, note: String): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val req = WalletRequest(
                id = "req_${UUID.randomUUID().toString().take(8)}",
                userId = profile.userId,
                userName = profile.nickname,
                partyId = profile.partyId,
                requestType = type,
                amount = amount,
                referenceNote = note.ifBlank { "Wallet request" },
                status = "pending"
            )
            dao.upsertWalletRequest(req.toEntity())
            Result.success(Unit)
        }
    }

    suspend fun purchaseItem(account: UserAccount, profile: UserPublicProfile, item: StoreCatalogItem): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            if (item.priceCoins > 0 && account.coins < item.priceCoins) {
                return@withContext Result.failure(IllegalStateException("Insufficient coins"))
            }
            if (item.priceDiamonds > 0 && account.diamonds < item.priceDiamonds) {
                return@withContext Result.failure(IllegalStateException("Insufficient diamonds"))
            }
            db.withTransaction {
                dao.getAccount(account.userId)?.let { current ->
                    dao.upsertAccount(
                        current.copy(
                            coins = current.coins - item.priceCoins,
                            diamonds = current.diamonds - item.priceDiamonds
                        )
                    )
                }
                val existing = dao.getInventory(account.userId).firstOrNull { it.itemId == item.id }
                val shouldEquip = item.category in listOf("vehicle", "frame", "badge")
                val updatedInv = if (existing != null) {
                    existing.copy(quantity = existing.quantity + 1, equipped = shouldEquip)
                } else {
                    InventoryItem(
                        id = item.id,
                        itemId = item.id,
                        userId = account.userId,
                        category = item.category,
                        name = item.name,
                        iconKey = item.iconKey,
                        quantity = 1,
                        equipped = shouldEquip
                    ).toEntity()
                }
                dao.upsertInventoryItem(updatedInv)

                dao.getProfile(profile.userId)?.let { p ->
                    val updatedProfile = when (item.category) {
                        "vehicle" -> p.copy(equippedVehicleId = item.id)
                        "frame" -> p.copy(equippedFrameId = item.id)
                        "badge" -> p.copy(badges = (p.badges + item.name).distinct())
                        "vip" -> {
                            val lvl = item.id.removePrefix("vip_").toIntOrNull() ?: (p.vipLevel + 1)
                            p.copy(vipLevel = maxOf(p.vipLevel, lvl), badges = (p.badges + item.name).distinct())
                        }
                        else -> p
                    }
                    dao.upsertProfile(updatedProfile)
                }

                dao.insertTransaction(
                    WalletTransaction(
                        id = "tx_${UUID.randomUUID().toString().take(8)}",
                        userId = account.userId,
                        counterpartyUid = "store",
                        counterpartyName = "Party Stay Store",
                        type = "store_purchase",
                        currency = if (item.priceCoins > 0) "coins" else "diamonds",
                        amount = if (item.priceCoins > 0) item.priceCoins else item.priceDiamonds,
                        note = "Purchased ${item.name}",
                        participantUids = listOf(account.userId)
                    ).toEntity()
                )
            }
            Result.success(Unit)
        }
    }

    suspend fun equipItem(profile: UserPublicProfile, item: InventoryItem) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            db.withTransaction {
                val updatedInv = dao.getInventory(profile.userId).map { inv ->
                    if (inv.category == item.category) inv.copy(equipped = inv.itemId == item.itemId) else inv
                }
                dao.upsertInventoryItems(updatedInv)
                dao.getProfile(profile.userId)?.let { p ->
                    val updatedProfile = when (item.category) {
                        "vehicle" -> p.copy(equippedVehicleId = item.itemId)
                        "frame" -> p.copy(equippedFrameId = item.itemId)
                        else -> p
                    }
                    dao.upsertProfile(updatedProfile)
                }
            }
        }
    }

    suspend fun updateProfile(uid: String, nickname: String, bio: String, avatarUri: String?, voiceSec: Int?) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dao.getProfile(uid)?.let { p ->
                dao.upsertProfile(
                    p.copy(
                        nickname = nickname.trim().ifBlank { p.nickname },
                        bio = bio.trim(),
                        avatarUri = avatarUri ?: p.avatarUri,
                        voiceBioDurationSec = voiceSec ?: p.voiceBioDurationSec
                    )
                )
            }
        }
    }

    suspend fun toggleFollow(currentUid: String, targetUid: String): Boolean {
        ensureSeeded()
        if (currentUid == targetUid) return false
        return withContext(Dispatchers.IO) {
            var nowFollowing = true
            db.withTransaction {
                val current = dao.getProfile(currentUid)
                val target = dao.getProfile(targetUid)
                if (current != null) {
                    val alreadyFollowing = targetUid in current.followedUserIds
                    nowFollowing = !alreadyFollowing
                    val updatedList = if (alreadyFollowing) {
                        current.followedUserIds.filterNot { it == targetUid }
                    } else {
                        current.followedUserIds + targetUid
                    }
                    val updatedFollowingCount = if (alreadyFollowing) {
                        (current.followingCount - 1).coerceAtLeast(0)
                    } else {
                        current.followingCount + 1
                    }
                    dao.upsertProfile(
                        current.copy(
                            followedUserIds = updatedList,
                            followingCount = updatedFollowingCount
                        )
                    )
                    if (target != null) {
                        val updatedFollowersCount = if (alreadyFollowing) {
                            (target.followersCount - 1).coerceAtLeast(0)
                        } else {
                            target.followersCount + 1
                        }
                        dao.upsertProfile(target.copy(followersCount = updatedFollowersCount))
                    }
                }
            }
            nowFollowing
        }
    }

    suspend fun sendPrivateMessage(sender: UserPublicProfile, recipient: UserPublicProfile, text: String): String {
        ensureSeeded()
        val chatId = listOf(sender.userId, recipient.userId).sorted().joinToString("_")
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val msg = PrivateChatMessage(
                id = "pm_${UUID.randomUUID().toString().take(8)}",
                chatId = chatId,
                senderUid = sender.userId,
                senderName = sender.nickname,
                text = text.trim(),
                participantUids = listOf(sender.userId, recipient.userId)
            )
            val updatedThread = PrivateChatThread(
                id = chatId,
                participantUids = listOf(sender.userId, recipient.userId),
                participantNames = listOf(sender.nickname, recipient.nickname),
                lastMessage = text.trim(),
                lastSenderUid = sender.userId
            )
            db.withTransaction {
                dao.insertChatMessage(msg.toEntity(now))
                dao.upsertChatThread(updatedThread.toEntity(now))
            }
        }
        return chatId
    }

    suspend fun sendFriendRequest(sender: UserPublicProfile, targetUid: String) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            val req = FriendRequest(
                id = "fr_${UUID.randomUUID().toString().take(8)}",
                fromUid = sender.userId,
                toUid = targetUid,
                fromName = sender.nickname,
                fromAvatarKey = sender.avatarKey,
                status = "pending",
                participantUids = listOf(sender.userId, targetUid)
            )
            dao.upsertFriendRequest(req.toEntity())
        }
    }

    suspend fun respondFriendRequest(req: FriendRequest, accept: Boolean) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            db.withTransaction {
                dao.upsertFriendRequest(req.copy(status = if (accept) "accepted" else "declined").toEntity())
                if (accept) {
                    dao.getProfile(req.toUid)?.let { p -> dao.upsertProfile(p.copy(friendsCount = p.friendsCount + 1)) }
                    dao.getProfile(req.fromUid)?.let { p -> dao.upsertProfile(p.copy(friendsCount = p.friendsCount + 1)) }
                }
            }
        }
    }

    suspend fun createFamily(leader: UserPublicProfile, name: String, tagline: String): String {
        ensureSeeded()
        val id = "family_${UUID.randomUUID().toString().take(8)}"
        withContext(Dispatchers.IO) {
            val fam = Family(
                id = id,
                name = name,
                tagline = tagline,
                leaderUid = leader.userId,
                leaderName = leader.nickname,
                level = 1,
                totalGlory = 1000L,
                memberCount = 1
            )
            val member = FamilyMember(
                id = leader.userId,
                familyId = id,
                userId = leader.userId,
                displayName = leader.nickname,
                partyId = leader.partyId,
                role = "leader",
                contributionPoints = 1000L
            )
            db.withTransaction {
                dao.upsertFamily(fam.toEntity())
                dao.upsertFamilyMember(member.toEntity())
                dao.getProfile(leader.userId)?.let { p ->
                    dao.upsertProfile(p.copy(familyId = id, familyName = name))
                }
            }
        }
        return id
    }

    suspend fun joinFamily(family: Family, member: UserPublicProfile) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            db.withTransaction {
                val fm = FamilyMember(
                    id = member.userId,
                    familyId = family.id,
                    userId = member.userId,
                    displayName = member.nickname,
                    partyId = member.partyId,
                    role = "member",
                    contributionPoints = 100L
                )
                dao.upsertFamilyMember(fm.toEntity())
                dao.getFamily(family.id)?.let { f ->
                    dao.upsertFamily(f.copy(memberCount = f.memberCount + 1, totalGlory = f.totalGlory + 100L))
                }
                dao.getProfile(member.userId)?.let { p ->
                    dao.upsertProfile(p.copy(familyId = family.id, familyName = family.name))
                }
            }
        }
    }

    suspend fun createAgency(owner: UserPublicProfile, name: String): String {
        ensureSeeded()
        val id = "agency_${UUID.randomUUID().toString().take(8)}"
        val code = (100000000 + kotlin.math.abs(id.hashCode()) % 899999999).toString()
        withContext(Dispatchers.IO) {
            val agency = Agency(
                id = id,
                name = name,
                ownerUid = owner.userId,
                ownerName = owner.nickname,
                agencyCode = code,
                countryFlag = owner.countryFlag,
                avatarKey = owner.avatarKey,
                hostCount = 1,
                subAgencyCount = 0,
                totalBonusCoins = 5000L,
                monthlyGlory = 2500L,
                verified = true
            )
            val host = AgencyHost(
                id = owner.userId,
                agencyId = id,
                userId = owner.userId,
                displayName = owner.nickname,
                partyId = owner.partyId,
                hostLevel = 1,
                earnedCoins = 5000L
            )
            db.withTransaction {
                dao.upsertAgency(agency.toEntity())
                dao.upsertAgencyHost(host.toEntity())
                dao.getProfile(owner.userId)?.let { p ->
                    dao.upsertProfile(p.copy(agencyId = id, agencyName = name))
                }
            }
        }
        return id
    }

    suspend fun addHostToAgency(agency: Agency, target: UserPublicProfile) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            db.withTransaction {
                dao.upsertAgencyHost(
                    AgencyHost(
                        id = target.userId,
                        agencyId = agency.id,
                        userId = target.userId,
                        displayName = target.nickname,
                        partyId = target.partyId,
                        hostLevel = 1,
                        earnedCoins = 0L
                    ).toEntity()
                )
                dao.getAgency(agency.id)?.let { ag ->
                    dao.upsertAgency(ag.copy(hostCount = ag.hostCount + 1))
                }
                dao.getProfile(target.userId)?.let { p ->
                    dao.upsertProfile(p.copy(agencyId = agency.id, agencyName = agency.name))
                }
            }
        }
    }

    suspend fun submitReport(reporterUid: String, targetUid: String, targetRoomId: String, reason: String, details: String) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dao.upsertReport(
                ModerationReport(
                    id = "rep_${UUID.randomUUID().toString().take(8)}",
                    reporterUid = reporterUid,
                    targetUid = targetUid,
                    targetRoomId = targetRoomId,
                    reason = reason,
                    details = details,
                    status = "open"
                ).toEntity()
            )
        }
    }

    // Admin & Mother Admin actions (backend permission verification)
    suspend fun assignUserRoles(
        actorUid: String,
        targetUid: String,
        requestedRoles: List<String>
    ): Result<List<String>> {
        ensureSeeded()
        if (actorUid == targetUid) {
            return Result.failure(SecurityException("Users cannot assign or modify their own roles."))
        }
        return withContext(Dispatchers.IO) {
            val actorAccount = dao.getAccount(actorUid)
            val actorProfile = dao.getProfile(actorUid)
            val actorEmail = actorAccount?.email.orEmpty()
            val actorLegacyRole = actorAccount?.role.orEmpty()
            val actorRoles = actorProfile?.assignedRoles.orEmpty()

            val isAuthorizedAdmin = PartyRole.hasAdminAccess(
                userId = actorUid,
                email = actorEmail,
                legacyRole = actorLegacyRole,
                assignedRoles = actorRoles,
                motherAdminUid = AuthConfig.DEMO_ADMIN_UID
            )
            if (!isAuthorizedAdmin) {
                return@withContext Result.failure(
                    SecurityException("Unauthorized: Only Mother Admin or Admin can assign roles.")
                )
            }

            val targetAccount = dao.getAccount(targetUid)
            val targetProfile = dao.getProfile(targetUid)
                ?: return@withContext Result.failure(IllegalArgumentException("Target user not found."))

            val canManagePriv = PartyRole.canManagePrivilegedRoles(
                userId = actorUid,
                email = actorEmail,
                legacyRole = actorLegacyRole,
                assignedRoles = actorRoles,
                motherAdminUid = AuthConfig.DEMO_ADMIN_UID
            )
            val sanitizedRoles = PartyRole.sanitize(requestedRoles)

            val targetIsMotherAdmin = PartyRole.isMotherAdminAccount(
                userId = targetUid,
                email = targetAccount?.email.orEmpty(),
                legacyRole = targetAccount?.role.orEmpty(),
                motherAdminUid = AuthConfig.DEMO_ADMIN_UID
            )
            if (targetIsMotherAdmin && !PartyRole.isMotherAdminAccount(actorUid, actorEmail, actorLegacyRole, AuthConfig.DEMO_ADMIN_UID)) {
                return@withContext Result.failure(
                    SecurityException("Cannot modify Mother Admin roles.")
                )
            }

            val oldPrivileged = targetProfile.assignedRoles.filter { it in PartyRole.PRIVILEGED_ROLES }.toSet()
            val newPrivileged = sanitizedRoles.filter { it in PartyRole.PRIVILEGED_ROLES }.toSet()
            if (oldPrivileged != newPrivileged && !canManagePriv) {
                return@withContext Result.failure(
                    SecurityException("Only Mother Admin or Super Admin can assign or remove Admin/Super Admin roles.")
                )
            }

            db.withTransaction {
                dao.upsertProfile(targetProfile.copy(assignedRoles = sanitizedRoles))
                targetAccount?.let { acc ->
                    val derivedLegacyRole = when {
                        PartyRole.isMotherAdminAccount(targetUid, acc.email, acc.role, AuthConfig.DEMO_ADMIN_UID) -> "mother_admin"
                        PartyRole.SUPER_ADMIN in sanitizedRoles || PartyRole.ADMIN in sanitizedRoles -> "admin"
                        PartyRole.AGENCY in sanitizedRoles -> "agency_owner"
                        PartyRole.HOST in sanitizedRoles -> "host"
                        else -> "user"
                    }
                    dao.upsertAccount(acc.copy(role = derivedLegacyRole))
                }
            }
            Result.success(sanitizedRoles)
        }
    }

    suspend fun adminUpdateUser(
        actorUid: String,
        targetUid: String,
        role: String,
        banned: Boolean,
        coinsDelta: Long,
        diamondsDelta: Long
    ): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val actorAccount = dao.getAccount(actorUid)
            val actorProfile = dao.getProfile(actorUid)
            val authorized = PartyRole.hasAdminAccess(
                userId = actorUid,
                email = actorAccount?.email.orEmpty(),
                legacyRole = actorAccount?.role.orEmpty(),
                assignedRoles = actorProfile?.assignedRoles.orEmpty(),
                motherAdminUid = AuthConfig.DEMO_ADMIN_UID
            )
            if (!authorized) {
                return@withContext Result.failure(SecurityException("Unauthorized admin update attempt."))
            }
            val acc = dao.getAccount(targetUid)
                ?: return@withContext Result.failure(IllegalArgumentException("Target user not found."))
            val safeRole = if (targetUid == actorUid) acc.role else role
            val now = System.currentTimeMillis()
            val newDiamonds = (acc.diamonds + diamondsDelta).coerceAtLeast(0L)
            val actualDelta = newDiamonds - acc.diamonds
            db.withTransaction {
                dao.upsertAccount(
                    acc.copy(
                        role = safeRole,
                        banned = banned,
                        coins = (acc.coins + coinsDelta).coerceAtLeast(0L),
                        diamonds = newDiamonds
                    )
                )
                if (actualDelta != 0L) {
                    val targetProfile = dao.getProfile(targetUid)
                    val txId = "dtx_adm_${UUID.randomUUID().toString().take(10)}"
                    val txType = if (actualDelta > 0) DiamondTransactionType.ADMIN_CREDIT else DiamondTransactionType.ADMIN_DEDUCTION
                    val tx = DiamondTransaction(
                        id = txId,
                        userId = targetUid,
                        userName = targetProfile?.nickname ?: acc.email,
                        partyId = targetProfile?.partyId.orEmpty(),
                        txType = txType,
                        packageId = "",
                        packageLabel = if (actualDelta > 0) "Admin Diamond Credit" else "Admin Diamond Deduction",
                        diamondAmount = kotlin.math.abs(actualDelta),
                        bonusDiamonds = 0L,
                        totalDiamonds = kotlin.math.abs(actualDelta),
                        paymentMethod = "Admin Console",
                        bdtAmount = 0L,
                        usdAmountCents = 0L,
                        referenceNote = if (actualDelta > 0) "Credited by Admin" else "Adjusted by Admin",
                        status = DiamondTransactionStatus.SUCCESSFUL,
                        credited = true,
                        verifiedBy = actorUid,
                        idempotencyKey = "idem_${txId}",
                        createdAtMillis = now,
                        updatedAtMillis = now
                    )
                    dao.upsertDiamondTransaction(tx.toEntity())
                    dao.insertDiamondAuditLog(
                        DiamondAuditLog(
                            id = "dal_${UUID.randomUUID().toString().take(10)}",
                            txId = txId,
                            userId = targetUid,
                            actorUid = actorUid,
                            action = txType,
                            previousDiamonds = acc.diamonds,
                            deltaDiamonds = actualDelta,
                            newDiamonds = newDiamonds,
                            reason = "Admin user balance edit",
                            createdAtMillis = now
                        ).toEntity()
                    )
                }
            }
            Result.success(Unit)
        }
    }

    suspend fun adminSetUserPremium(
        actorUid: String,
        targetUid: String,
        premiumActive: Boolean
    ): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            if (!isAuthorizedAdminUser(actorUid)) {
                return@withContext Result.failure(SecurityException("Unauthorized: Admin access required."))
            }
            val targetProf = dao.getProfile(targetUid)
                ?: return@withContext Result.failure(IllegalArgumentException("Target user profile not found."))
            db.withTransaction {
                dao.upsertProfile(targetProf.copy(premiumActive = premiumActive))
                dao.getAllRooms().forEach { room ->
                    val seats = dao.getSeats(room.id)
                    val changed = seats.filter { it.occupantUid == targetUid }.map {
                        it.copy(occupantIsPremium = premiumActive)
                    }
                    if (changed.isNotEmpty()) dao.upsertSeats(changed)
                }
            }
            Result.success(Unit)
        }
    }

    // --- DIAMOND ONLINE RECHARGE & OFFLINE SELLER BACKEND ---

    private suspend fun isAuthorizedAdminUser(uid: String): Boolean {
        val acc = dao.getAccount(uid)
        val prof = dao.getProfile(uid)
        return PartyRole.hasAdminAccess(
            userId = uid,
            email = acc?.email.orEmpty(),
            legacyRole = acc?.role.orEmpty(),
            assignedRoles = prof?.assignedRoles.orEmpty(),
            motherAdminUid = AuthConfig.DEMO_ADMIN_UID
        )
    }

    suspend fun createOnlineDiamondRecharge(
        userId: String,
        packageId: String,
        paymentMethod: RechargePaymentMethod,
        idempotencyKey: String,
        referenceNote: String = ""
    ): Result<DiamondTransaction> {
        ensureSeeded()
        val cleanIdem = idempotencyKey.trim()
        if (cleanIdem.isBlank()) {
            return Result.failure(IllegalArgumentException("Missing idempotency key."))
        }
        return withContext(Dispatchers.IO) {
            db.withTransaction {
                val duplicate = dao.findDiamondTransactionByIdempotencyKey(cleanIdem)
                if (duplicate != null) {
                    return@withTransaction Result.success(duplicate.toModel())
                }
                val account = dao.getAccount(userId)
                    ?: return@withTransaction Result.failure(IllegalStateException("Account not found."))
                if (account.banned) {
                    return@withTransaction Result.failure(SecurityException("Suspended accounts cannot recharge Diamonds."))
                }
                val profile = dao.getProfile(userId)
                val pkg = dao.getDiamondPackage(packageId)
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Selected Diamond package is unavailable."))
                if (!pkg.active || pkg.diamondsAmount <= 0L || pkg.bdtPrice <= 0L) {
                    return@withTransaction Result.failure(IllegalStateException("Selected Diamond package is inactive."))
                }

                val cfg = dao.getAppConfig()?.toModel() ?: AppConfig()
                val usdCents = cfg.bdtToUsdCents(pkg.bdtPrice)
                val now = System.currentTimeMillis()
                val txId = "dtx_on_${UUID.randomUUID().toString().take(10)}"
                val totalDiamonds = pkg.diamondsAmount + pkg.bonusDiamonds

                // Gateway payment is initiated in Pending state — never unverified client-side crediting
                val tx = DiamondTransaction(
                    id = txId,
                    userId = userId,
                    userName = profile?.nickname ?: account.email,
                    partyId = profile?.partyId.orEmpty(),
                    txType = DiamondTransactionType.ONLINE_RECHARGE,
                    packageId = pkg.id,
                    packageLabel = "${pkg.shortLabel} Diamonds",
                    diamondAmount = pkg.diamondsAmount,
                    bonusDiamonds = pkg.bonusDiamonds,
                    totalDiamonds = totalDiamonds,
                    paymentMethod = paymentMethod.label,
                    bdtAmount = pkg.bdtPrice,
                    usdAmountCents = usdCents,
                    referenceNote = referenceNote.trim().take(160),
                    status = DiamondTransactionStatus.PENDING,
                    credited = false,
                    verifiedBy = "",
                    idempotencyKey = cleanIdem,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
                dao.upsertDiamondTransaction(tx.toEntity())
                Result.success(tx)
            }
        }
    }

    suspend fun createOfflinePurchaseRequest(
        userId: String,
        sellerId: String,
        diamondAmount: Long,
        packageId: String? = null,
        referenceNote: String = "",
        idempotencyKey: String
    ): Result<DiamondTransaction> {
        ensureSeeded()
        val cleanIdem = idempotencyKey.trim()
        if (cleanIdem.isBlank()) {
            return Result.failure(IllegalArgumentException("Missing idempotency key."))
        }
        return withContext(Dispatchers.IO) {
            db.withTransaction {
                val duplicate = dao.findDiamondTransactionByIdempotencyKey(cleanIdem)
                if (duplicate != null) {
                    return@withTransaction Result.success(duplicate.toModel())
                }
                val account = dao.getAccount(userId)
                    ?: return@withTransaction Result.failure(IllegalStateException("Account not found."))
                if (account.banned) {
                    return@withTransaction Result.failure(SecurityException("Suspended accounts cannot place orders."))
                }
                val seller = dao.getOfflineSeller(sellerId)
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Offline seller not found."))
                if (!seller.active || seller.approvalStatus != "approved") {
                    return@withTransaction Result.failure(IllegalStateException("This offline seller is currently unavailable."))
                }
                val pkg = if (!packageId.isNullOrBlank()) dao.getDiamondPackage(packageId) else null
                val finalDiamonds = pkg?.diamondsAmount ?: diamondAmount
                if (finalDiamonds <= 0L) {
                    return@withTransaction Result.failure(IllegalArgumentException("Diamond amount must be greater than zero."))
                }
                val cfg = dao.getAppConfig()?.toModel() ?: AppConfig()
                val bonus = pkg?.bonusDiamonds ?: 0L
                val bdtAmount = pkg?.bdtPrice ?: 0L
                val usdCents = if (bdtAmount > 0L) cfg.bdtToUsdCents(bdtAmount) else 0L
                val profile = dao.getProfile(userId)
                val now = System.currentTimeMillis()
                val txId = "dtx_off_${UUID.randomUUID().toString().take(10)}"

                val tx = DiamondTransaction(
                    id = txId,
                    userId = userId,
                    userName = profile?.nickname ?: account.email,
                    partyId = profile?.partyId.orEmpty(),
                    txType = DiamondTransactionType.OFFLINE_SELLER_PURCHASE,
                    packageId = pkg?.id.orEmpty(),
                    packageLabel = pkg?.let { "${it.shortLabel} Diamonds" } ?: "$finalDiamonds Diamonds",
                    diamondAmount = finalDiamonds,
                    bonusDiamonds = bonus,
                    totalDiamonds = finalDiamonds + bonus,
                    paymentMethod = "Offline Seller (${seller.sellerCode})",
                    bdtAmount = bdtAmount,
                    usdAmountCents = usdCents,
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
                dao.upsertDiamondTransaction(tx.toEntity())
                Result.success(tx)
            }
        }
    }

    suspend fun updatePendingDiamondReference(
        actorUid: String,
        txId: String,
        referenceNote: String
    ): Result<Unit> {
        ensureSeeded()
        val cleanRef = referenceNote.trim().take(160)
        return withContext(Dispatchers.IO) {
            db.withTransaction {
                val tx = dao.getDiamondTransaction(txId)
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Transaction not found."))
                if (tx.userId != actorUid) {
                    return@withTransaction Result.failure(SecurityException("Only the order owner can update payment reference."))
                }
                if (tx.status != DiamondTransactionStatus.PENDING || tx.credited) {
                    return@withTransaction Result.failure(IllegalStateException("Only Pending orders can be updated."))
                }
                dao.upsertDiamondTransaction(
                    tx.copy(
                        referenceNote = cleanRef,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
                Result.success(Unit)
            }
        }
    }

    suspend fun cancelPendingDiamondTransaction(actorUid: String, txId: String): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            val isAdmin = isAuthorizedAdminUser(actorUid)
            db.withTransaction {
                val tx = dao.getDiamondTransaction(txId)
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Transaction not found."))
                if (tx.userId != actorUid && !isAdmin) {
                    return@withTransaction Result.failure(SecurityException("Unauthorized to cancel this transaction."))
                }
                if (tx.credited || tx.status != DiamondTransactionStatus.PENDING) {
                    return@withTransaction Result.failure(IllegalStateException("Only uncredited Pending transactions can be cancelled."))
                }
                dao.upsertDiamondTransaction(
                    tx.copy(
                        status = DiamondTransactionStatus.CANCELLED,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
                Result.success(Unit)
            }
        }
    }

    suspend fun verifyAndApproveDiamondTransaction(
        actorUid: String,
        txId: String,
        verificationNote: String = ""
    ): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            if (!isAuthorizedAdminUser(actorUid)) {
                return@withContext Result.failure(SecurityException("Unauthorized: Only verified Admin can approve and credit Diamonds."))
            }
            db.withTransaction {
                val tx = dao.getDiamondTransaction(txId)
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Transaction not found."))
                if (tx.credited || tx.status == DiamondTransactionStatus.SUCCESSFUL) {
                    return@withTransaction Result.failure(IllegalStateException("Transaction already credited — duplicate credit blocked."))
                }
                if (tx.status != DiamondTransactionStatus.PENDING) {
                    return@withTransaction Result.failure(IllegalStateException("Cannot approve transaction in ${tx.status} state."))
                }
                val acc = dao.getAccount(tx.userId)
                    ?: return@withTransaction Result.failure(IllegalStateException("Target user account not found."))

                val totalCredit = (tx.diamondAmount + tx.bonusDiamonds).coerceAtLeast(tx.totalDiamonds)
                if (totalCredit <= 0L) {
                    return@withTransaction Result.failure(IllegalStateException("Invalid Diamond credit amount."))
                }

                val now = System.currentTimeMillis()
                val newDiamonds = acc.diamonds + totalCredit
                dao.upsertAccount(acc.copy(diamonds = newDiamonds, lastTxId = tx.id))
                val mergedNote = listOf(tx.referenceNote, verificationNote.trim())
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                    .take(160)
                dao.upsertDiamondTransaction(
                    tx.copy(
                        totalDiamonds = totalCredit,
                        referenceNote = mergedNote,
                        status = DiamondTransactionStatus.SUCCESSFUL,
                        credited = true,
                        verifiedBy = actorUid,
                        updatedAtMillis = now
                    )
                )
                dao.insertDiamondAuditLog(
                    DiamondAuditLog(
                        id = "dal_${UUID.randomUUID().toString().take(10)}",
                        txId = tx.id,
                        userId = tx.userId,
                        actorUid = actorUid,
                        action = tx.txType,
                        previousDiamonds = acc.diamonds,
                        deltaDiamonds = totalCredit,
                        newDiamonds = newDiamonds,
                        reason = mergedNote.ifBlank { "Verified & credited ${tx.txType}" },
                        createdAtMillis = now
                    ).toEntity()
                )
                dao.insertTransaction(
                    WalletTransaction(
                        id = tx.id,
                        userId = tx.userId,
                        counterpartyUid = if (tx.sellerId.isNotBlank()) tx.sellerId else actorUid,
                        counterpartyName = tx.sellerName.ifBlank { tx.paymentMethod },
                        type = if (tx.txType == DiamondTransactionType.OFFLINE_SELLER_PURCHASE) "offline_diamond_purchase" else "online_diamond_recharge",
                        currency = "diamonds",
                        amount = totalCredit,
                        note = "${tx.txType}: +$totalCredit Diamonds (${tx.paymentMethod})",
                        participantUids = listOf(tx.userId)
                    ).toEntity(now)
                )
                Result.success(Unit)
            }
        }
    }

    suspend fun adminRejectOrFailDiamondTransaction(
        actorUid: String,
        txId: String,
        newStatus: String,
        reason: String
    ): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            if (!isAuthorizedAdminUser(actorUid)) {
                return@withContext Result.failure(SecurityException("Unauthorized: Admin access required."))
            }
            if (newStatus !in listOf(DiamondTransactionStatus.FAILED, DiamondTransactionStatus.CANCELLED)) {
                return@withContext Result.failure(IllegalArgumentException("Invalid failure/cancellation status."))
            }
            db.withTransaction {
                val tx = dao.getDiamondTransaction(txId)
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Transaction not found."))
                if (tx.credited || tx.status != DiamondTransactionStatus.PENDING) {
                    return@withTransaction Result.failure(IllegalStateException("Only uncredited Pending transactions can be marked $newStatus."))
                }
                val note = reason.trim().ifBlank { "Marked $newStatus by Admin" }.take(160)
                dao.upsertDiamondTransaction(
                    tx.copy(
                        status = newStatus,
                        referenceNote = note,
                        verifiedBy = actorUid,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
                Result.success(Unit)
            }
        }
    }

    suspend fun adminRefundDiamondTransaction(
        actorUid: String,
        txId: String,
        reason: String
    ): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            if (!isAuthorizedAdminUser(actorUid)) {
                return@withContext Result.failure(SecurityException("Unauthorized: Admin access required."))
            }
            db.withTransaction {
                val orig = dao.getDiamondTransaction(txId)
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Transaction not found."))
                if (!orig.credited || orig.status != DiamondTransactionStatus.SUCCESSFUL) {
                    return@withTransaction Result.failure(IllegalStateException("Only Successful credited transactions can be refunded."))
                }
                val refundKey = "refund_${orig.id}"
                if (dao.findDiamondTransactionByIdempotencyKey(refundKey) != null) {
                    return@withTransaction Result.failure(IllegalStateException("This transaction has already been refunded."))
                }
                val acc = dao.getAccount(orig.userId)
                    ?: return@withTransaction Result.failure(IllegalStateException("User account not found."))

                val reversal = minOf(acc.diamonds, orig.totalDiamonds)
                val now = System.currentTimeMillis()
                val newDiamonds = acc.diamonds - reversal
                val cleanReason = reason.trim().ifBlank { "Refund for ${orig.id}" }.take(160)

                dao.upsertAccount(acc.copy(diamonds = newDiamonds))
                dao.upsertDiamondTransaction(
                    orig.copy(
                        status = DiamondTransactionStatus.CANCELLED,
                        referenceNote = "Refunded: $cleanReason".take(160),
                        updatedAtMillis = now
                    )
                )
                val refundTxId = "dtx_ref_${UUID.randomUUID().toString().take(8)}"
                dao.upsertDiamondTransaction(
                    DiamondTransaction(
                        id = refundTxId,
                        userId = orig.userId,
                        userName = orig.userName,
                        partyId = orig.partyId,
                        txType = DiamondTransactionType.REFUND,
                        packageId = orig.packageId,
                        packageLabel = "Refund (${orig.packageLabel})",
                        diamondAmount = reversal,
                        bonusDiamonds = 0L,
                        totalDiamonds = reversal,
                        paymentMethod = orig.paymentMethod,
                        bdtAmount = orig.bdtAmount,
                        usdAmountCents = orig.usdAmountCents,
                        referenceNote = cleanReason,
                        sellerId = orig.sellerId,
                        sellerName = orig.sellerName,
                        status = DiamondTransactionStatus.SUCCESSFUL,
                        credited = true,
                        verifiedBy = actorUid,
                        idempotencyKey = refundKey,
                        createdAtMillis = now,
                        updatedAtMillis = now
                    ).toEntity()
                )
                dao.insertDiamondAuditLog(
                    DiamondAuditLog(
                        id = "dal_${UUID.randomUUID().toString().take(10)}",
                        txId = refundTxId,
                        userId = orig.userId,
                        actorUid = actorUid,
                        action = DiamondTransactionType.REFUND,
                        previousDiamonds = acc.diamonds,
                        deltaDiamonds = -reversal,
                        newDiamonds = newDiamonds,
                        reason = cleanReason,
                        createdAtMillis = now
                    ).toEntity()
                )
                Result.success(Unit)
            }
        }
    }

    suspend fun adminDirectDiamondAdjustment(
        actorUid: String,
        targetUid: String,
        deltaDiamonds: Long,
        reason: String
    ): Result<Unit> {
        ensureSeeded()
        if (deltaDiamonds == 0L) {
            return Result.failure(IllegalArgumentException("Adjustment amount must be non-zero."))
        }
        return withContext(Dispatchers.IO) {
            if (!isAuthorizedAdminUser(actorUid)) {
                return@withContext Result.failure(SecurityException("Unauthorized: Admin access required."))
            }
            db.withTransaction {
                val acc = dao.getAccount(targetUid)
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Target account not found."))
                val targetProf = dao.getProfile(targetUid)
                val newDiamonds = (acc.diamonds + deltaDiamonds).coerceAtLeast(0L)
                val appliedDelta = newDiamonds - acc.diamonds
                val now = System.currentTimeMillis()
                val txId = "dtx_adj_${UUID.randomUUID().toString().take(8)}"
                val txType = if (appliedDelta >= 0L) DiamondTransactionType.ADMIN_CREDIT else DiamondTransactionType.ADMIN_DEDUCTION
                val cleanReason = reason.trim().ifBlank { txType }.take(160)

                dao.upsertAccount(acc.copy(diamonds = newDiamonds, lastTxId = txId))
                dao.upsertDiamondTransaction(
                    DiamondTransaction(
                        id = txId,
                        userId = targetUid,
                        userName = targetProf?.nickname ?: acc.email,
                        partyId = targetProf?.partyId.orEmpty(),
                        txType = txType,
                        packageLabel = txType,
                        diamondAmount = kotlin.math.abs(appliedDelta),
                        bonusDiamonds = 0L,
                        totalDiamonds = kotlin.math.abs(appliedDelta),
                        paymentMethod = "Admin Console",
                        referenceNote = cleanReason,
                        status = DiamondTransactionStatus.SUCCESSFUL,
                        credited = true,
                        verifiedBy = actorUid,
                        idempotencyKey = "idem_${txId}",
                        createdAtMillis = now,
                        updatedAtMillis = now
                    ).toEntity()
                )
                dao.insertDiamondAuditLog(
                    DiamondAuditLog(
                        id = "dal_${UUID.randomUUID().toString().take(10)}",
                        txId = txId,
                        userId = targetUid,
                        actorUid = actorUid,
                        action = txType,
                        previousDiamonds = acc.diamonds,
                        deltaDiamonds = appliedDelta,
                        newDiamonds = newDiamonds,
                        reason = cleanReason,
                        createdAtMillis = now
                    ).toEntity()
                )
                Result.success(Unit)
            }
        }
    }

    suspend fun adminSaveOfflineSeller(actorUid: String, seller: OfflineSeller): Result<OfflineSeller> {
        ensureSeeded()
        val cleanName = seller.fullName.trim().take(64)
        val cleanCode = seller.sellerCode.trim().take(24)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Seller name must be at least 2 characters."))
        }
        if (cleanCode.length < 3) {
            return Result.failure(IllegalArgumentException("Seller ID must be at least 3 characters."))
        }
        val rawWa = seller.whatsappNumber.trim()
        val normalizedWa = if (rawWa.isNotBlank()) OfflineSeller.normalizeWhatsAppDigits(rawWa) else ""
        if (rawWa.isNotBlank() && normalizedWa.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter a valid international WhatsApp number (7-15 digits)."))
        }
        return withContext(Dispatchers.IO) {
            if (!isAuthorizedAdminUser(actorUid)) {
                return@withContext Result.failure(SecurityException("Unauthorized: Admin access required."))
            }
            val now = System.currentTimeMillis()
            val sellerId = seller.id.ifBlank { "seller_${UUID.randomUUID().toString().take(8)}" }
            val linkedUid = seller.linkedUserId.ifBlank { "seller_uid_${sellerId}" }
            val saved = seller.copy(
                id = sellerId,
                linkedUserId = linkedUid,
                sellerCode = cleanCode,
                fullName = cleanName,
                whatsappNumber = if (rawWa.isBlank()) "" else "+$normalizedWa",
                approvalStatus = seller.approvalStatus.lowercase().takeIf { it in listOf("pending", "approved", "rejected") } ?: "approved",
                badges = seller.badges.distinct().take(4),
                createdAtMillis = if (seller.createdAtMillis > 0L) seller.createdAtMillis else now,
                updatedAtMillis = now
            )
            db.withTransaction {
                dao.upsertOfflineSeller(saved.toEntity())
                val existingProf = dao.getProfile(linkedUid)
                if (existingProf == null) {
                    dao.upsertProfile(
                        UserPublicProfile(
                            id = linkedUid,
                            userId = linkedUid,
                            partyId = cleanCode,
                            nickname = cleanName,
                            avatarKey = saved.avatarKey.ifBlank { "fox_gold" },
                            avatarUri = saved.avatarUri,
                            countryName = saved.countryName,
                            countryFlag = saved.countryFlag,
                            bio = "Official Party Stay Verified Offline Diamond Seller",
                            officialBadge = saved.primaryCategoryBadge(),
                            assignedRoles = listOf(PartyRole.SELLER),
                            onlineStatus = if (saved.online) "online" else "offline"
                        ).toEntity()
                    )
                } else {
                    dao.upsertProfile(
                        existingProf.copy(
                            nickname = cleanName,
                            partyId = cleanCode,
                            avatarUri = saved.avatarUri.ifBlank { existingProf.avatarUri },
                            countryName = saved.countryName,
                            countryFlag = saved.countryFlag,
                            officialBadge = saved.primaryCategoryBadge(),
                            onlineStatus = if (saved.online) "online" else "offline"
                        )
                    )
                }
            }
            Result.success(saved)
        }
    }

    suspend fun adminDeleteOfflineSeller(actorUid: String, sellerId: String): Result<Unit> {
        ensureSeeded()
        return withContext(Dispatchers.IO) {
            if (!isAuthorizedAdminUser(actorUid)) {
                return@withContext Result.failure(SecurityException("Unauthorized: Admin access required."))
            }
            dao.deleteOfflineSeller(sellerId)
            Result.success(Unit)
        }
    }

    suspend fun adminProcessWalletRequest(req: WalletRequest, approve: Boolean) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            db.withTransaction {
                dao.upsertWalletRequest(req.copy(status = if (approve) "approved" else "rejected").toEntity())
                if (approve) {
                    dao.getAccount(req.userId)?.let { acc ->
                        val updated = when (req.requestType) {
                            "topup_coins" -> acc.copy(coins = acc.coins + req.amount)
                            "topup_diamonds" -> acc.copy(diamonds = acc.diamonds + req.amount)
                            "payout_usd" -> acc.copy(earningsUsdCents = (acc.earningsUsdCents - req.amount).coerceAtLeast(0L))
                            else -> acc
                        }
                        dao.upsertAccount(updated)
                    }
                }
            }
        }
    }

    suspend fun adminVerifyAgency(agencyId: String, verified: Boolean) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dao.getAgency(agencyId)?.let { dao.upsertAgency(it.copy(verified = verified)) }
        }
    }

    suspend fun adminDeleteFamily(familyId: String) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dao.getFamily(familyId)?.let { dao.upsertFamily(it.copy(discoverable = false)) }
        }
    }

    suspend fun adminUpsertCatalogItem(item: StoreCatalogItem) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            val id = item.id.ifBlank { "item_${UUID.randomUUID().toString().take(8)}" }
            dao.upsertCatalogItem(item.copy(id = id).toEntity())
        }
    }

    suspend fun adminResolveReport(reportId: String, status: String, note: String) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dao.getReport(reportId)?.let { rep ->
                dao.upsertReport(rep.copy(status = status, adminNote = note))
            }
        }
    }

    suspend fun adminUpdateAppConfig(config: AppConfig) {
        ensureSeeded()
        withContext(Dispatchers.IO) {
            dao.upsertAppConfig(config.toEntity())
        }
    }
}
