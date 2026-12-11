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
        WelcomeRewardClaimEntity::class
    ],
    version = 6,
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

        fun getInstance(context: Context): PartyLocalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PartyLocalDatabase::class.java,
                    "party_stay_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
