package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserAccountEntity::class,
        UserProfileEntity::class,
        VoiceRoomEntity::class,
        RoomSeatEntity::class,
        RoomMessageEntity::class,
        RoomParticipantEntity::class,
        StoreCatalogEntity::class,
        InventoryItemEntity::class,
        VisitorRecordEntity::class,
        WalletTransactionEntity::class,
        WalletRequestEntity::class,
        FamilyEntity::class,
        FamilyMemberEntity::class,
        AgencyEntity::class,
        AgencyHostEntity::class,
        ChatThreadEntity::class,
        ChatMessageEntity::class,
        FriendRequestEntity::class,
        ModerationReportEntity::class,
        AppConfigEntity::class,
        DiamondPackageEntity::class,
        OfflineSellerEntity::class,
        DiamondTransactionEntity::class,
        DiamondAuditLogEntity::class,
        WelcomeRewardProgressEntity::class,
        WelcomeRewardClaimEntity::class,
        AgencyInvitationEntity::class,
        AgencyHostRequestEntity::class,
        AgencyWithdrawalRequestEntity::class,
        AgencyEarningsRecordEntity::class,
        AgencyHostTransferEntity::class,
        AgencyHostRemovalEntity::class,
        AgencyNoticeEntity::class,
        RoomAnnouncementEntity::class,
        RoomKickLogEntity::class,
        RoomBanEntity::class
    ],
    version = 9,
    exportSchema = false
)
@TypeConverters(PartyTypeConverters::class)
abstract class PartyLocalDatabase : RoomDatabase() {
    abstract fun partyDao(): PartyDao

    companion object {
        @Volatile
        private var INSTANCE: PartyLocalDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE voice_rooms ADD COLUMN roomCoverUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE voice_rooms ADD COLUMN seatCount INTEGER NOT NULL DEFAULT 16")
                db.execSQL("ALTER TABLE voice_rooms ADD COLUMN adminIds TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE voice_rooms ADD COLUMN adminCanEditInfo INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profiles ADD COLUMN assignedRoles TEXT NOT NULL DEFAULT '[]'")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN welcomeRewardEligible INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN registeredAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_inventory ADD COLUMN expiresAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE app_config ADD COLUMN welcomeRewardsJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS welcome_reward_progress (
                        userId TEXT NOT NULL PRIMARY KEY,
                        eligible INTEGER NOT NULL DEFAULT 0,
                        registeredAtMillis INTEGER NOT NULL DEFAULT 0,
                        claimedDays TEXT NOT NULL DEFAULT '[]',
                        lastPopupShownDay INTEGER NOT NULL DEFAULT 0,
                        completed INTEGER NOT NULL DEFAULT 0,
                        deviceInstallId TEXT NOT NULL DEFAULT '',
                        updatedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS welcome_reward_claims (
                        claimKey TEXT NOT NULL PRIMARY KEY,
                        userId TEXT NOT NULL DEFAULT '',
                        dayNumber INTEGER NOT NULL DEFAULT 1,
                        rewardTitle TEXT NOT NULL DEFAULT '',
                        rewardSummary TEXT NOT NULL DEFAULT '',
                        coinsGranted INTEGER NOT NULL DEFAULT 0,
                        diamondsGranted INTEGER NOT NULL DEFAULT 0,
                        itemId TEXT NOT NULL DEFAULT '',
                        durationDays INTEGER NOT NULL DEFAULT 0,
                        claimedAtMillis INTEGER NOT NULL DEFAULT 0,
                        deviceInstallId TEXT NOT NULL DEFAULT '',
                        txId TEXT NOT NULL DEFAULT ''
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_welcome_reward_claims_userId ON welcome_reward_claims(userId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_welcome_reward_claims_deviceInstallId ON welcome_reward_claims(deviceInstallId)")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profiles ADD COLUMN followedUserIds TEXT NOT NULL DEFAULT '[]'")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_config ADD COLUMN bdtPerUsdCents INTEGER NOT NULL DEFAULT 11765")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS diamond_packages (
                        id TEXT NOT NULL PRIMARY KEY,
                        shortLabel TEXT NOT NULL DEFAULT '10K',
                        diamondsAmount INTEGER NOT NULL DEFAULT 10000,
                        bdtPrice INTEGER NOT NULL DEFAULT 100,
                        bonusDiamonds INTEGER NOT NULL DEFAULT 0,
                        sortOrder INTEGER NOT NULL DEFAULT 1,
                        active INTEGER NOT NULL DEFAULT 1
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS offline_sellers (
                        id TEXT NOT NULL PRIMARY KEY,
                        linkedUserId TEXT NOT NULL DEFAULT '',
                        sellerCode TEXT NOT NULL DEFAULT '',
                        fullName TEXT NOT NULL DEFAULT '',
                        avatarKey TEXT NOT NULL DEFAULT 'fox_gold',
                        avatarUri TEXT NOT NULL DEFAULT '',
                        countryName TEXT NOT NULL DEFAULT 'Bangladesh',
                        countryCode TEXT NOT NULL DEFAULT 'BD',
                        countryFlag TEXT NOT NULL DEFAULT '🇧🇩',
                        whatsappNumber TEXT NOT NULL DEFAULT '',
                        badges TEXT NOT NULL DEFAULT '[]',
                        verified INTEGER NOT NULL DEFAULT 0,
                        approvalStatus TEXT NOT NULL DEFAULT 'approved',
                        active INTEGER NOT NULL DEFAULT 1,
                        online INTEGER NOT NULL DEFAULT 1,
                        createdAtMillis INTEGER NOT NULL DEFAULT 0,
                        updatedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_offline_sellers_countryName ON offline_sellers(countryName)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_offline_sellers_sellerCode ON offline_sellers(sellerCode)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS diamond_transactions (
                        id TEXT NOT NULL PRIMARY KEY,
                        userId TEXT NOT NULL DEFAULT '',
                        userName TEXT NOT NULL DEFAULT '',
                        partyId TEXT NOT NULL DEFAULT '',
                        txType TEXT NOT NULL DEFAULT 'Online Recharge',
                        packageId TEXT NOT NULL DEFAULT '',
                        packageLabel TEXT NOT NULL DEFAULT '',
                        diamondAmount INTEGER NOT NULL DEFAULT 0,
                        bonusDiamonds INTEGER NOT NULL DEFAULT 0,
                        totalDiamonds INTEGER NOT NULL DEFAULT 0,
                        paymentMethod TEXT NOT NULL DEFAULT '',
                        bdtAmount INTEGER NOT NULL DEFAULT 0,
                        usdAmountCents INTEGER NOT NULL DEFAULT 0,
                        referenceNote TEXT NOT NULL DEFAULT '',
                        sellerId TEXT NOT NULL DEFAULT '',
                        sellerName TEXT NOT NULL DEFAULT '',
                        status TEXT NOT NULL DEFAULT 'Pending',
                        credited INTEGER NOT NULL DEFAULT 0,
                        verifiedBy TEXT NOT NULL DEFAULT '',
                        idempotencyKey TEXT NOT NULL DEFAULT '',
                        createdAtMillis INTEGER NOT NULL DEFAULT 0,
                        updatedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_diamond_transactions_userId ON diamond_transactions(userId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_diamond_transactions_status ON diamond_transactions(status)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_diamond_transactions_idempotencyKey ON diamond_transactions(idempotencyKey)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS diamond_audit_logs (
                        id TEXT NOT NULL PRIMARY KEY,
                        txId TEXT NOT NULL DEFAULT '',
                        userId TEXT NOT NULL DEFAULT '',
                        actorUid TEXT NOT NULL DEFAULT '',
                        action TEXT NOT NULL DEFAULT '',
                        previousDiamonds INTEGER NOT NULL DEFAULT 0,
                        deltaDiamonds INTEGER NOT NULL DEFAULT 0,
                        newDiamonds INTEGER NOT NULL DEFAULT 0,
                        reason TEXT NOT NULL DEFAULT '',
                        createdAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_diamond_audit_logs_userId ON diamond_audit_logs(userId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_diamond_audit_logs_txId ON diamond_audit_logs(txId)")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE agencies ADD COLUMN avatarUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE agencies ADD COLUMN ownerContact TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE agencies ADD COLUMN registeredAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE agencies ADD COLUMN verificationStatus TEXT NOT NULL DEFAULT 'verified'")
                db.execSQL("ALTER TABLE agencies ADD COLUMN availableBalanceUsdCents INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE agencies ADD COLUMN totalCommissionEarnedUsdCents INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE agency_hosts ADD COLUMN avatarKey TEXT NOT NULL DEFAULT 'fox_gold'")
                db.execSQL("ALTER TABLE agency_hosts ADD COLUMN avatarUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE agency_hosts ADD COLUMN liveHours INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE agency_hosts ADD COLUMN monthlyTargetCoins INTEGER NOT NULL DEFAULT 20000")
                db.execSQL("ALTER TABLE agency_hosts ADD COLUMN online INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE agency_hosts ADD COLUMN removedAtMillis INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE app_config ADD COLUMN agencyMinWithdrawalUsdCents INTEGER NOT NULL DEFAULT 1000")
                db.execSQL("ALTER TABLE app_config ADD COLUMN agencyHostEligibilityMinLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE app_config ADD COLUMN agencyHostEligibilityMinWealthLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE app_config ADD COLUMN agencyCommissionTiersJson TEXT NOT NULL DEFAULT '[]'")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS agency_invitations (
                        id TEXT NOT NULL PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        agencyName TEXT NOT NULL DEFAULT '',
                        agencyCode TEXT NOT NULL DEFAULT '',
                        invitedByUid TEXT NOT NULL DEFAULT '',
                        targetUid TEXT NOT NULL DEFAULT '',
                        targetPartyId TEXT NOT NULL DEFAULT '',
                        targetName TEXT NOT NULL DEFAULT '',
                        targetAvatarKey TEXT NOT NULL DEFAULT 'fox_gold',
                        note TEXT NOT NULL DEFAULT '',
                        status TEXT NOT NULL DEFAULT 'pending',
                        createdAtMillis INTEGER NOT NULL DEFAULT 0,
                        updatedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_agency_invitations_agencyId ON agency_invitations(agencyId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_agency_invitations_targetUid ON agency_invitations(targetUid)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS agency_host_requests (
                        id TEXT NOT NULL PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        agencyName TEXT NOT NULL DEFAULT '',
                        applicantUid TEXT NOT NULL DEFAULT '',
                        applicantName TEXT NOT NULL DEFAULT '',
                        applicantPartyId TEXT NOT NULL DEFAULT '',
                        applicantAvatarKey TEXT NOT NULL DEFAULT 'fox_gold',
                        applicantLevel INTEGER NOT NULL DEFAULT 1,
                        message TEXT NOT NULL DEFAULT '',
                        status TEXT NOT NULL DEFAULT 'pending',
                        reviewedByUid TEXT NOT NULL DEFAULT '',
                        createdAtMillis INTEGER NOT NULL DEFAULT 0,
                        updatedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_agency_host_requests_agencyId ON agency_host_requests(agencyId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_agency_host_requests_applicantUid ON agency_host_requests(applicantUid)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS agency_withdrawal_requests (
                        id TEXT NOT NULL PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        agencyName TEXT NOT NULL DEFAULT '',
                        requesterUid TEXT NOT NULL DEFAULT '',
                        requesterName TEXT NOT NULL DEFAULT '',
                        requesterPartyId TEXT NOT NULL DEFAULT '',
                        requestScope TEXT NOT NULL DEFAULT 'agency_owner_usd',
                        amountUsdCents INTEGER NOT NULL DEFAULT 0,
                        payoutMethod TEXT NOT NULL DEFAULT 'USDT',
                        payoutDestination TEXT NOT NULL DEFAULT '',
                        note TEXT NOT NULL DEFAULT '',
                        status TEXT NOT NULL DEFAULT 'pending',
                        reviewedByUid TEXT NOT NULL DEFAULT '',
                        createdAtMillis INTEGER NOT NULL DEFAULT 0,
                        updatedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_agency_withdrawal_requests_agencyId ON agency_withdrawal_requests(agencyId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_agency_withdrawal_requests_status ON agency_withdrawal_requests(status)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS agency_earnings_records (
                        id TEXT NOT NULL PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        sourceHostUid TEXT NOT NULL DEFAULT '',
                        sourceHostName TEXT NOT NULL DEFAULT '',
                        sourceHostPartyId TEXT NOT NULL DEFAULT '',
                        periodLabel TEXT NOT NULL DEFAULT '',
                        commissionPctApplied INTEGER NOT NULL DEFAULT 4,
                        amountUsdCents INTEGER NOT NULL DEFAULT 0,
                        note TEXT NOT NULL DEFAULT '',
                        createdAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_agency_earnings_records_agencyId ON agency_earnings_records(agencyId)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS agency_host_transfers (
                        id TEXT NOT NULL PRIMARY KEY,
                        hostUid TEXT NOT NULL DEFAULT '',
                        hostName TEXT NOT NULL DEFAULT '',
                        hostPartyId TEXT NOT NULL DEFAULT '',
                        fromAgencyId TEXT NOT NULL DEFAULT '',
                        fromAgencyName TEXT NOT NULL DEFAULT '',
                        toAgencyId TEXT NOT NULL DEFAULT '',
                        toAgencyName TEXT NOT NULL DEFAULT '',
                        toAgencyCode TEXT NOT NULL DEFAULT '',
                        requestedByUid TEXT NOT NULL DEFAULT '',
                        reason TEXT NOT NULL DEFAULT '',
                        status TEXT NOT NULL DEFAULT 'pending',
                        reviewedByUid TEXT NOT NULL DEFAULT '',
                        createdAtMillis INTEGER NOT NULL DEFAULT 0,
                        updatedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_agency_host_transfers_fromAgencyId ON agency_host_transfers(fromAgencyId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_agency_host_transfers_toAgencyId ON agency_host_transfers(toAgencyId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_agency_host_transfers_hostUid ON agency_host_transfers(hostUid)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS agency_host_removals (
                        id TEXT NOT NULL PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        hostUid TEXT NOT NULL DEFAULT '',
                        hostName TEXT NOT NULL DEFAULT '',
                        hostPartyId TEXT NOT NULL DEFAULT '',
                        removedByUid TEXT NOT NULL DEFAULT '',
                        reason TEXT NOT NULL DEFAULT '',
                        preservedEarningsCoins INTEGER NOT NULL DEFAULT 0,
                        createdAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_agency_host_removals_agencyId ON agency_host_removals(agencyId)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS agency_notices (
                        id TEXT NOT NULL PRIMARY KEY,
                        agencyId TEXT NOT NULL DEFAULT '',
                        authorUid TEXT NOT NULL DEFAULT '',
                        authorName TEXT NOT NULL DEFAULT '',
                        title TEXT NOT NULL DEFAULT '',
                        content TEXT NOT NULL DEFAULT '',
                        pinned INTEGER NOT NULL DEFAULT 0,
                        createdAtMillis INTEGER NOT NULL DEFAULT 0,
                        updatedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_agency_notices_agencyId ON agency_notices(agencyId)")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profiles ADD COLUMN premiumActive INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE voice_rooms ADD COLUMN roomCode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE voice_rooms ADD COLUMN superAdminIds TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE voice_rooms ADD COLUMN moderatorIds TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE room_seats ADD COLUMN occupantAvatarUri TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE room_seats ADD COLUMN occupantIsPremium INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE room_seats ADD COLUMN occupantCountryFlag TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS room_announcements (
                        id TEXT NOT NULL PRIMARY KEY,
                        roomId TEXT NOT NULL DEFAULT '',
                        authorUid TEXT NOT NULL DEFAULT '',
                        authorName TEXT NOT NULL DEFAULT '',
                        authorRole TEXT NOT NULL DEFAULT 'Owner',
                        authorAvatarKey TEXT NOT NULL DEFAULT 'fox_gold',
                        authorAvatarUri TEXT NOT NULL DEFAULT '',
                        message TEXT NOT NULL DEFAULT '',
                        pinned INTEGER NOT NULL DEFAULT 1,
                        createdAtMillis INTEGER NOT NULL DEFAULT 0,
                        updatedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_room_announcements_roomId ON room_announcements(roomId)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS room_kick_logs (
                        id TEXT NOT NULL PRIMARY KEY,
                        roomId TEXT NOT NULL DEFAULT '',
                        actorUid TEXT NOT NULL DEFAULT '',
                        actorName TEXT NOT NULL DEFAULT '',
                        actorPartyId TEXT NOT NULL DEFAULT '',
                        actorAvatarKey TEXT NOT NULL DEFAULT 'fox_gold',
                        actorAvatarUri TEXT NOT NULL DEFAULT '',
                        actorRole TEXT NOT NULL DEFAULT 'Admin',
                        targetUid TEXT NOT NULL DEFAULT '',
                        targetName TEXT NOT NULL DEFAULT '',
                        targetPartyId TEXT NOT NULL DEFAULT '',
                        targetAvatarKey TEXT NOT NULL DEFAULT 'fox_gold',
                        targetAvatarUri TEXT NOT NULL DEFAULT '',
                        reason TEXT NOT NULL DEFAULT '',
                        createdAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_room_kick_logs_roomId ON room_kick_logs(roomId)")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE room_kick_logs ADD COLUMN status TEXT NOT NULL DEFAULT 'ACTIVE'")
                db.execSQL("ALTER TABLE room_kick_logs ADD COLUMN unbannedByUid TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE room_kick_logs ADD COLUMN unbannedByName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE room_kick_logs ADD COLUMN unbannedAtMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS room_bans (
                        compositeId TEXT NOT NULL PRIMARY KEY,
                        id TEXT NOT NULL DEFAULT '',
                        roomId TEXT NOT NULL DEFAULT '',
                        userId TEXT NOT NULL DEFAULT '',
                        targetName TEXT NOT NULL DEFAULT '',
                        targetPartyId TEXT NOT NULL DEFAULT '',
                        targetAvatarKey TEXT NOT NULL DEFAULT 'fox_gold',
                        targetAvatarUri TEXT NOT NULL DEFAULT '',
                        kickedByUid TEXT NOT NULL DEFAULT '',
                        kickedByName TEXT NOT NULL DEFAULT '',
                        kickedByPartyId TEXT NOT NULL DEFAULT '',
                        kickedByRole TEXT NOT NULL DEFAULT 'Admin',
                        reason TEXT NOT NULL DEFAULT 'Removed from voice room',
                        status TEXT NOT NULL DEFAULT 'ACTIVE',
                        kickedAtMillis INTEGER NOT NULL DEFAULT 0,
                        unbannedByUid TEXT NOT NULL DEFAULT '',
                        unbannedByName TEXT NOT NULL DEFAULT '',
                        unbannedAtMillis INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_room_bans_roomId ON room_bans(roomId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_room_bans_userId ON room_bans(userId)")
            }
        }

        fun getInstance(context: Context): PartyLocalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PartyLocalDatabase::class.java,
                    "party_stay_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
