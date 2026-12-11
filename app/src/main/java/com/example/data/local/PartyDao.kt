package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PartyDao {
    // Accounts & Profiles
    @Query("SELECT COUNT(*) FROM user_profiles")
    suspend fun getProfileCount(): Int

    @Query("SELECT * FROM user_accounts WHERE userId = :uid LIMIT 1")
    fun observeAccount(uid: String): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE userId = :uid LIMIT 1")
    suspend fun getAccount(uid: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts")
    fun observeAllAccounts(): Flow<List<UserAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: UserAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccounts(accounts: List<UserAccountEntity>)

    @Query("SELECT * FROM user_profiles WHERE userId = :uid LIMIT 1")
    fun observeProfile(uid: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE userId = :uid LIMIT 1")
    suspend fun getProfile(uid: String): UserProfileEntity?

    @Query("SELECT * FROM user_profiles WHERE discoverable = 1")
    fun observeAllProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles WHERE TRIM(partyId) = TRIM(:partyId) LIMIT 1")
    suspend fun findProfileByExactPartyId(partyId: String): UserProfileEntity?

    // Rankings (Database-backed queries)
    @Query("SELECT * FROM user_profiles WHERE discoverable = 1 ORDER BY gameScore DESC, wealthLevel DESC")
    fun observeGameRankings(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles WHERE discoverable = 1 ORDER BY giftReceivedScore DESC, charmLevel DESC")
    fun observeGiftingRankings(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profiles WHERE discoverable = 1 ORDER BY giftSentScore DESC, wealthLevel DESC")
    fun observeGiftSendRankings(): Flow<List<UserProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfiles(profiles: List<UserProfileEntity>)

    // Voice Rooms
    @Query("SELECT * FROM voice_rooms WHERE active = 1 AND discoverable = 1 ORDER BY createdAtMillis DESC, heatScore DESC")
    fun observeActiveRooms(): Flow<List<VoiceRoomEntity>>

    @Query("SELECT * FROM voice_rooms WHERE id = :roomId LIMIT 1")
    fun observeRoom(roomId: String): Flow<VoiceRoomEntity?>

    @Query("SELECT * FROM voice_rooms WHERE id = :roomId LIMIT 1")
    suspend fun getRoom(roomId: String): VoiceRoomEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoom(room: VoiceRoomEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRooms(rooms: List<VoiceRoomEntity>)

    // Room Seats
    @Query("SELECT * FROM room_seats WHERE roomId = :roomId ORDER BY seatNumber ASC")
    fun observeSeats(roomId: String): Flow<List<RoomSeatEntity>>

    @Query("SELECT * FROM room_seats WHERE roomId = :roomId ORDER BY seatNumber ASC")
    suspend fun getSeats(roomId: String): List<RoomSeatEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSeats(seats: List<RoomSeatEntity>)

    @Query("DELETE FROM room_seats WHERE roomId = :roomId AND seatNumber > :maxSeats")
    suspend fun trimSeatsAbove(roomId: String, maxSeats: Int)

    // Room Messages & Participants
    @Query("SELECT * FROM room_messages WHERE roomId = :roomId AND active = 1 ORDER BY createdAtMillis ASC")
    fun observeRoomMessages(roomId: String): Flow<List<RoomMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoomMessage(msg: RoomMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoomMessages(msgs: List<RoomMessageEntity>)

    @Query("SELECT * FROM room_participants WHERE roomId = :roomId AND active = 1")
    fun observeParticipants(roomId: String): Flow<List<RoomParticipantEntity>>

    @Query("SELECT * FROM room_participants WHERE roomId = :roomId")
    suspend fun getParticipants(roomId: String): List<RoomParticipantEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParticipant(participant: RoomParticipantEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParticipants(participants: List<RoomParticipantEntity>)

    // Store & Inventory & Visitors
    @Query("SELECT * FROM store_catalog WHERE active = 1")
    fun observeCatalog(): Flow<List<StoreCatalogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCatalogItem(item: StoreCatalogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCatalogItems(items: List<StoreCatalogEntity>)

    @Query("SELECT * FROM user_inventory WHERE userId = :uid")
    fun observeInventory(uid: String): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM user_inventory WHERE userId = :uid")
    suspend fun getInventory(uid: String): List<InventoryItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventoryItem(item: InventoryItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventoryItems(items: List<InventoryItemEntity>)

    @Query("DELETE FROM user_inventory WHERE compositeId = :compositeId")
    suspend fun deleteInventoryItem(compositeId: String)

    @Query("SELECT * FROM profile_visitors WHERE ownerUid = :uid")
    fun observeVisitors(uid: String): Flow<List<VisitorRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVisitors(visitors: List<VisitorRecordEntity>)

    // Wallet
    @Query("SELECT * FROM wallet_transactions WHERE userId = :uid ORDER BY createdAtMillis DESC")
    fun observeTransactions(uid: String): Flow<List<WalletTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: WalletTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(txs: List<WalletTransactionEntity>)

    @Query("SELECT * FROM wallet_requests WHERE userId = :uid ORDER BY createdAtMillis DESC")
    fun observeWalletRequests(uid: String): Flow<List<WalletRequestEntity>>

    @Query("SELECT * FROM wallet_requests ORDER BY createdAtMillis DESC")
    fun observeAllWalletRequests(): Flow<List<WalletRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWalletRequest(req: WalletRequestEntity)

    // Families & Agencies
    @Query("SELECT * FROM families WHERE discoverable = 1 ORDER BY totalGlory DESC")
    fun observeFamilies(): Flow<List<FamilyEntity>>

    @Query("SELECT * FROM families WHERE id = :familyId LIMIT 1")
    suspend fun getFamily(familyId: String): FamilyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFamily(family: FamilyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFamilies(families: List<FamilyEntity>)

    @Query("SELECT * FROM family_members WHERE familyId = :familyId AND active = 1")
    fun observeFamilyMembers(familyId: String): Flow<List<FamilyMemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFamilyMember(member: FamilyMemberEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFamilyMembers(members: List<FamilyMemberEntity>)

    @Query("SELECT * FROM agencies WHERE discoverable = 1 ORDER BY monthlyGlory DESC, totalBonusCoins DESC")
    fun observeAgencies(): Flow<List<AgencyEntity>>

    @Query("SELECT * FROM agencies WHERE id = :agencyId LIMIT 1")
    suspend fun getAgency(agencyId: String): AgencyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAgency(agency: AgencyEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAgencies(agencies: List<AgencyEntity>)

    @Query("SELECT * FROM agency_hosts WHERE agencyId = :agencyId AND active = 1")
    fun observeAgencyHosts(agencyId: String): Flow<List<AgencyHostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAgencyHost(host: AgencyHostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAgencyHosts(hosts: List<AgencyHostEntity>)

    // Chats & Friend Requests
    @Query("SELECT * FROM chat_threads ORDER BY updatedAtMillis DESC")
    fun observeAllChatThreads(): Flow<List<ChatThreadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChatThread(thread: ChatThreadEntity)

    @Query("SELECT * FROM chat_messages WHERE chatId = :chatId ORDER BY createdAtMillis ASC")
    fun observeChatMessages(chatId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(msg: ChatMessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessages(msgs: List<ChatMessageEntity>)

    @Query("SELECT * FROM friend_requests ORDER BY createdAtMillis DESC")
    fun observeAllFriendRequests(): Flow<List<FriendRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFriendRequest(req: FriendRequestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFriendRequests(reqs: List<FriendRequestEntity>)

    // Reports & App Config
    @Query("SELECT * FROM moderation_reports ORDER BY createdAtMillis DESC")
    fun observeReports(): Flow<List<ModerationReportEntity>>

    @Query("SELECT * FROM moderation_reports WHERE id = :reportId LIMIT 1")
    suspend fun getReport(reportId: String): ModerationReportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReport(report: ModerationReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReports(reports: List<ModerationReportEntity>)

    @Query("SELECT * FROM app_config WHERE id = 'global' LIMIT 1")
    fun observeAppConfig(): Flow<AppConfigEntity?>

    @Query("SELECT * FROM app_config WHERE id = 'global' LIMIT 1")
    suspend fun getAppConfig(): AppConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppConfig(config: AppConfigEntity)

    // 7-Day New User Welcome Rewards
    @Query("SELECT * FROM welcome_reward_progress WHERE userId = :uid LIMIT 1")
    fun observeWelcomeProgress(uid: String): Flow<WelcomeRewardProgressEntity?>

    @Query("SELECT * FROM welcome_reward_progress WHERE userId = :uid LIMIT 1")
    suspend fun getWelcomeProgress(uid: String): WelcomeRewardProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWelcomeProgress(progress: WelcomeRewardProgressEntity)

    @Query("SELECT * FROM welcome_reward_claims WHERE userId = :uid ORDER BY dayNumber ASC")
    fun observeWelcomeClaims(uid: String): Flow<List<WelcomeRewardClaimEntity>>

    @Query("SELECT * FROM welcome_reward_claims WHERE claimKey = :claimKey LIMIT 1")
    suspend fun getWelcomeClaim(claimKey: String): WelcomeRewardClaimEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWelcomeClaim(claim: WelcomeRewardClaimEntity)

    @Query("SELECT COUNT(*) FROM welcome_reward_progress WHERE deviceInstallId = :deviceId AND eligible = 1")
    suspend fun countWelcomeTracksForDevice(deviceId: String): Int

    // Diamond Packages
    @Query("SELECT COUNT(*) FROM diamond_packages")
    suspend fun getDiamondPackageCount(): Int

    @Query("SELECT * FROM diamond_packages WHERE active = 1 ORDER BY sortOrder ASC")
    fun observeActiveDiamondPackages(): Flow<List<DiamondPackageEntity>>

    @Query("SELECT * FROM diamond_packages WHERE id = :packageId LIMIT 1")
    suspend fun getDiamondPackage(packageId: String): DiamondPackageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDiamondPackages(packages: List<DiamondPackageEntity>)

    // Offline Diamond Sellers
    @Query("SELECT COUNT(*) FROM offline_sellers")
    suspend fun getOfflineSellerCount(): Int

    @Query("SELECT * FROM offline_sellers WHERE active = 1 AND approvalStatus = 'approved' ORDER BY online DESC, createdAtMillis ASC")
    fun observePublicOfflineSellers(): Flow<List<OfflineSellerEntity>>

    @Query("SELECT * FROM offline_sellers ORDER BY createdAtMillis DESC")
    fun observeAllOfflineSellersAdmin(): Flow<List<OfflineSellerEntity>>

    @Query("SELECT * FROM offline_sellers WHERE id = :sellerId LIMIT 1")
    suspend fun getOfflineSeller(sellerId: String): OfflineSellerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOfflineSeller(seller: OfflineSellerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOfflineSellers(sellers: List<OfflineSellerEntity>)

    @Query("DELETE FROM offline_sellers WHERE id = :sellerId")
    suspend fun deleteOfflineSeller(sellerId: String)

    // Diamond Recharge & Offline Purchase Transactions + Audit Logs
    @Query("SELECT * FROM diamond_transactions WHERE userId = :uid ORDER BY createdAtMillis DESC")
    fun observeDiamondTransactions(uid: String): Flow<List<DiamondTransactionEntity>>

    @Query("SELECT * FROM diamond_transactions ORDER BY createdAtMillis DESC")
    fun observeAllDiamondTransactions(): Flow<List<DiamondTransactionEntity>>

    @Query("SELECT * FROM diamond_transactions WHERE id = :txId LIMIT 1")
    suspend fun getDiamondTransaction(txId: String): DiamondTransactionEntity?

    @Query("SELECT * FROM diamond_transactions WHERE idempotencyKey = :key LIMIT 1")
    suspend fun findDiamondTransactionByIdempotencyKey(key: String): DiamondTransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDiamondTransaction(tx: DiamondTransactionEntity)

    @Query("SELECT * FROM diamond_audit_logs ORDER BY createdAtMillis DESC")
    fun observeDiamondAuditLogs(): Flow<List<DiamondAuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDiamondAuditLog(log: DiamondAuditLogEntity)
}
