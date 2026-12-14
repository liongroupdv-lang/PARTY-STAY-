package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.data.model.Agency
import com.example.data.model.AgencyCommissionTier
import com.example.data.model.AgencyEarningsRecord
import com.example.data.model.AgencyHost
import com.example.data.model.AgencyHostRemoval
import com.example.data.model.AgencyHostRequest
import com.example.data.model.AgencyHostTransfer
import com.example.data.model.AgencyInvitation
import com.example.data.model.AgencyNotice
import com.example.data.model.AgencyWithdrawalRequest
import com.example.data.model.AppConfig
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
import com.example.data.model.PartyStayCatalogDefaults
import com.example.data.model.PrivateChatMessage
import com.example.data.model.PrivateChatThread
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
import com.example.data.model.WelcomeRewardTier
import org.json.JSONArray
import org.json.JSONObject

class PartyTypeConverters {
    @TypeConverter
    fun fromStringList(list: List<String>?): String {
        val arr = JSONArray()
        list?.forEach { arr.put(it) }
        return arr.toString()
    }

    @TypeConverter
    fun toStringList(json: String?): List<String> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { index -> arr.optString(index, "") }.filter { it.isNotEmpty() }
        }.getOrDefault(emptyList())
    }

    @TypeConverter
    fun fromIntList(list: List<Int>?): String {
        val arr = JSONArray()
        list?.forEach { arr.put(it) }
        return arr.toString()
    }

    @TypeConverter
    fun toIntList(json: String?): List<Int> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { idx -> arr.optInt(idx, -1) }.filter { it in 1..7 }
        }.getOrDefault(emptyList())
    }

    @TypeConverter
    fun fromWelcomeRewardTiers(list: List<WelcomeRewardTier>?): String {
        val arr = JSONArray()
        list?.forEach { tier ->
            val obj = JSONObject()
                .put("dayNumber", tier.dayNumber)
                .put("title", tier.title)
                .put("rewardType", tier.rewardType)
                .put("badgeLabel", tier.badgeLabel)
                .put("coinsAmount", tier.coinsAmount)
                .put("diamondsAmount", tier.diamondsAmount)
                .put("itemId", tier.itemId)
                .put("itemCategory", tier.itemCategory)
                .put("itemName", tier.itemName)
                .put("iconKey", tier.iconKey)
                .put("durationDays", tier.durationDays)
                .put("vipTier", tier.vipTier)
            arr.put(obj)
        }
        return arr.toString()
    }

    @TypeConverter
    fun toWelcomeRewardTiers(json: String?): List<WelcomeRewardTier> {
        if (json.isNullOrBlank() || json == "[]") return PartyStayCatalogDefaults.defaultWelcomeRewards
        return runCatching {
            val arr = JSONArray(json)
            val parsed = (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                WelcomeRewardTier(
                    dayNumber = obj.optInt("dayNumber", idx + 1),
                    title = obj.optString("title", "Reward"),
                    rewardType = obj.optString("rewardType", "coins"),
                    badgeLabel = obj.optString("badgeLabel", ""),
                    coinsAmount = obj.optLong("coinsAmount", 0L),
                    diamondsAmount = obj.optLong("diamondsAmount", 0L),
                    itemId = obj.optString("itemId", ""),
                    itemCategory = obj.optString("itemCategory", ""),
                    itemName = obj.optString("itemName", ""),
                    iconKey = obj.optString("iconKey", "coins"),
                    durationDays = obj.optInt("durationDays", 0),
                    vipTier = obj.optInt("vipTier", 0)
                )
            }
            if (parsed.size == 7) parsed.sortedBy { it.dayNumber } else PartyStayCatalogDefaults.defaultWelcomeRewards
        }.getOrDefault(PartyStayCatalogDefaults.defaultWelcomeRewards)
    }

    @TypeConverter
    fun fromAgencyCommissionTiers(list: List<AgencyCommissionTier>?): String {
        val arr = JSONArray()
        list?.forEach { tier ->
            val obj = JSONObject()
                .put("tierName", tier.tierName)
                .put("minEarnedCoins", tier.minEarnedCoins)
                .put("commissionPct", tier.commissionPct)
            arr.put(obj)
        }
        return arr.toString()
    }

    @TypeConverter
    fun toAgencyCommissionTiers(json: String?): List<AgencyCommissionTier> {
        if (json.isNullOrBlank() || json == "[]") return PartyStayCatalogDefaults.defaultAgencyCommissionTiers
        return runCatching {
            val arr = JSONArray(json)
            val parsed = (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                AgencyCommissionTier(
                    tierName = obj.optString("tierName", "Tier ${idx + 1}"),
                    minEarnedCoins = obj.optLong("minEarnedCoins", 0L),
                    commissionPct = obj.optInt("commissionPct", 4).coerceIn(1, 100)
                )
            }
            parsed.ifEmpty { PartyStayCatalogDefaults.defaultAgencyCommissionTiers }
                .sortedBy { it.minEarnedCoins }
        }.getOrDefault(PartyStayCatalogDefaults.defaultAgencyCommissionTiers)
    }
}

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val userId: String,
    val email: String = "",
    val phoneNumber: String = "",
    val phoneVerified: Boolean = false,
    val countryCode: String = "+880",
    val countryName: String = "Bangladesh",
    val coins: Long = 1000L,
    val diamonds: Long = 100L,
    val earningsUsdCents: Long = 0L,
    val role: String = "user",
    val banned: Boolean = false,
    val lastTxId: String = "",
    val welcomeRewardEligible: Boolean = false,
    val registeredAtMillis: Long = 0L
)

@Entity(
    tableName = "user_profiles",
    indices = [Index(value = ["partyId"])]
)
data class UserProfileEntity(
    @PrimaryKey val userId: String,
    val partyId: String = "",
    val nickname: String = "",
    val avatarKey: String = "fox_gold",
    val avatarUri: String = "",
    val coverKey: String = "royal_castle",
    val countryCode: String = "+880",
    val countryName: String = "Bangladesh",
    val countryFlag: String = "🇧🇩",
    val gender: String = "male",
    val age: Int = 22,
    val bio: String = "",
    val voiceBioDurationSec: Int = 0,
    val wealthLevel: Int = 1,
    val charmLevel: Int = 1,
    val vipLevel: Int = 0,
    val premiumActive: Boolean = false,
    val officialBadge: String = "",
    val agencyId: String = "",
    val agencyName: String = "",
    val familyId: String = "",
    val familyName: String = "",
    val equippedVehicleId: String = "",
    val equippedFrameId: String = "frame_royal_gold",
    val badges: List<String> = emptyList(),
    val assignedRoles: List<String> = emptyList(),
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val friendsCount: Int = 0,
    val visitorsCount: Int = 0,
    val gameScore: Long = 0L,
    val giftReceivedScore: Long = 0L,
    val giftSentScore: Long = 0L,
    val onlineStatus: String = "online",
    val discoverable: Boolean = true,
    val followedUserIds: List<String> = emptyList()
)

@Entity(
    tableName = "voice_rooms",
    indices = [Index(value = ["countryName"]), Index(value = ["heatScore"])]
)
data class VoiceRoomEntity(
    @PrimaryKey val id: String,
    val roomCode: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val ownerAvatarKey: String = "fox_gold",
    val roomAvatarUri: String = "",
    val roomCoverUri: String = "",
    val title: String = "",
    val announcement: String = "Welcome to Party Stay ❤️\nBe respectful and enjoy the voice chat!",
    val category: String = "Party",
    val countryCode: String = "+880",
    val countryName: String = "Bangladesh",
    val countryFlag: String = "🇧🇩",
    val roomLevel: Int = 1,
    val heatScore: Long = 100L,
    val backgroundTheme: String = "royal_castle",
    val seatCount: Int = 40,
    val passwordProtected: Boolean = false,
    val roomPassword: String = "",
    val onlineCount: Int = 1,
    val active: Boolean = true,
    val discoverable: Boolean = true,
    val coHostIds: List<String> = emptyList(),
    val superAdminIds: List<String> = emptyList(),
    val adminIds: List<String> = emptyList(),
    val moderatorIds: List<String> = emptyList(),
    val adminCanEditInfo: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "room_seats",
    indices = [Index(value = ["roomId"])]
)
data class RoomSeatEntity(
    @PrimaryKey val compositeId: String,
    val id: String,
    val roomId: String,
    val seatNumber: Int,
    val occupantUid: String = "",
    val occupantName: String = "",
    val occupantAvatarKey: String = "fox_gold",
    val occupantAvatarUri: String = "",
    val occupantVipLevel: Int = 0,
    val occupantIsPremium: Boolean = false,
    val occupantBadge: String = "",
    val occupantFrameId: String = "",
    val occupantCountryFlag: String = "",
    val muted: Boolean = false,
    val locked: Boolean = false,
    val speaking: Boolean = false,
    val hostUid: String = "",
    val active: Boolean = true
)

@Entity(
    tableName = "room_announcements",
    indices = [Index(value = ["roomId"])]
)
data class RoomAnnouncementEntity(
    @PrimaryKey val id: String,
    val roomId: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorRole: String = "Owner",
    val authorAvatarKey: String = "fox_gold",
    val authorAvatarUri: String = "",
    val message: String = "",
    val pinned: Boolean = true,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Entity(
    tableName = "room_kick_logs",
    indices = [Index(value = ["roomId"])]
)
data class RoomKickLogEntity(
    @PrimaryKey val id: String,
    val roomId: String = "",
    val actorUid: String = "",
    val actorName: String = "",
    val actorPartyId: String = "",
    val actorAvatarKey: String = "fox_gold",
    val actorAvatarUri: String = "",
    val actorRole: String = "Admin",
    val targetUid: String = "",
    val targetName: String = "",
    val targetPartyId: String = "",
    val targetAvatarKey: String = "fox_gold",
    val targetAvatarUri: String = "",
    val reason: String = "Removed from voice room",
    val status: String = "ACTIVE",
    val unbannedByUid: String = "",
    val unbannedByName: String = "",
    val unbannedAtMillis: Long = 0L,
    val createdAtMillis: Long = 0L
)

@Entity(
    tableName = "room_bans",
    indices = [Index(value = ["roomId"]), Index(value = ["userId"])]
)
data class RoomBanEntity(
    @PrimaryKey val compositeId: String,
    val id: String = "",
    val roomId: String = "",
    val userId: String = "",
    val targetName: String = "",
    val targetPartyId: String = "",
    val targetAvatarKey: String = "fox_gold",
    val targetAvatarUri: String = "",
    val kickedByUid: String = "",
    val kickedByName: String = "",
    val kickedByPartyId: String = "",
    val kickedByRole: String = "Admin",
    val reason: String = "Removed from voice room",
    val status: String = "ACTIVE",
    val kickedAtMillis: Long = 0L,
    val unbannedByUid: String = "",
    val unbannedByName: String = "",
    val unbannedAtMillis: Long = 0L
)

@Entity(
    tableName = "room_messages",
    indices = [Index(value = ["roomId"])]
)
data class RoomMessageEntity(
    @PrimaryKey val id: String,
    val roomId: String,
    val senderUid: String = "",
    val senderName: String = "",
    val senderVipLevel: Int = 0,
    val text: String = "",
    val type: String = "chat",
    val giftId: String = "",
    val giftName: String = "",
    val giftCount: Int = 1,
    val active: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "room_participants",
    indices = [Index(value = ["roomId"])]
)
data class RoomParticipantEntity(
    @PrimaryKey val compositeId: String,
    val id: String,
    val roomId: String,
    val uid: String,
    val displayName: String = "",
    val partyId: String = "",
    val avatarKey: String = "fox_gold",
    val countryFlag: String = "🇧🇩",
    val vipLevel: Int = 0,
    val verifiedHost: Boolean = false,
    val blocked: Boolean = false,
    val active: Boolean = true
)

@Entity(tableName = "store_catalog")
data class StoreCatalogEntity(
    @PrimaryKey val id: String,
    val name: String = "",
    val category: String = "gift",
    val subCategory: String = "Hot",
    val priceCoins: Long = 0L,
    val priceDiamonds: Long = 10L,
    val iconKey: String = "rose",
    val rarity: String = "Standard",
    val active: Boolean = true
)

@Entity(
    tableName = "user_inventory",
    indices = [Index(value = ["userId"])]
)
data class InventoryItemEntity(
    @PrimaryKey val compositeId: String,
    val id: String,
    val itemId: String,
    val userId: String,
    val category: String = "gift",
    val name: String = "",
    val iconKey: String = "",
    val quantity: Int = 1,
    val equipped: Boolean = false,
    val expiresAtMillis: Long = 0L
)

@Entity(
    tableName = "profile_visitors",
    indices = [Index(value = ["ownerUid"])]
)
data class VisitorRecordEntity(
    @PrimaryKey val compositeId: String,
    val ownerUid: String,
    val id: String,
    val visitorUid: String,
    val visitorName: String = "",
    val visitorAvatarKey: String = "fox_gold",
    val visitorVipLevel: Int = 0
)

@Entity(
    tableName = "wallet_transactions",
    indices = [Index(value = ["userId"])]
)
data class WalletTransactionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val counterpartyUid: String = "",
    val counterpartyName: String = "",
    val type: String = "gift_sent",
    val currency: String = "diamonds",
    val amount: Long = 0L,
    val note: String = "",
    val participantUids: List<String> = emptyList(),
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_requests")
data class WalletRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String = "",
    val partyId: String = "",
    val requestType: String = "topup_coins",
    val amount: Long = 0L,
    val referenceNote: String = "",
    val status: String = "pending",
    val reviewedBy: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "families")
data class FamilyEntity(
    @PrimaryKey val id: String,
    val name: String = "",
    val tagline: String = "",
    val leaderUid: String = "",
    val leaderName: String = "",
    val bannerTheme: String = "royal_gold",
    val level: Int = 1,
    val totalGlory: Long = 0L,
    val memberCount: Int = 1,
    val discoverable: Boolean = true
)

@Entity(
    tableName = "family_members",
    indices = [Index(value = ["familyId"])]
)
data class FamilyMemberEntity(
    @PrimaryKey val compositeId: String,
    val id: String,
    val familyId: String,
    val userId: String,
    val displayName: String = "",
    val partyId: String = "",
    val role: String = "member",
    val contributionPoints: Long = 0L,
    val active: Boolean = true
)

@Entity(tableName = "agencies")
data class AgencyEntity(
    @PrimaryKey val id: String,
    val name: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val agencyCode: String = "",
    val countryFlag: String = "🇧🇩",
    val avatarKey: String = "neon_lounge",
    val avatarUri: String = "",
    val ownerContact: String = "",
    val registeredAtMillis: Long = 0L,
    val verificationStatus: String = "verified",
    val hostCount: Int = 0,
    val subAgencyCount: Int = 0,
    val totalBonusCoins: Long = 0L,
    val hostCommissionRate: Int = 4,
    val inviteCommissionRate: Int = 4,
    val monthlyGlory: Long = 0L,
    val availableBalanceUsdCents: Long = 0L,
    val totalCommissionEarnedUsdCents: Long = 0L,
    val verified: Boolean = false,
    val discoverable: Boolean = true
)

@Entity(
    tableName = "agency_hosts",
    indices = [Index(value = ["agencyId"])]
)
data class AgencyHostEntity(
    @PrimaryKey val compositeId: String,
    val id: String,
    val agencyId: String,
    val userId: String,
    val displayName: String = "",
    val partyId: String = "",
    val avatarKey: String = "fox_gold",
    val avatarUri: String = "",
    val hostLevel: Int = 1,
    val earnedCoins: Long = 0L,
    val liveHours: Int = 0,
    val monthlyTargetCoins: Long = 20_000L,
    val online: Boolean = true,
    val status: String = "active",
    val active: Boolean = true,
    val removedAtMillis: Long = 0L
)

@Entity(tableName = "chat_threads")
data class ChatThreadEntity(
    @PrimaryKey val id: String,
    val participantUids: List<String> = emptyList(),
    val participantNames: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastSenderUid: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "chat_messages",
    indices = [Index(value = ["chatId"])]
)
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val chatId: String,
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val participantUids: List<String> = emptyList(),
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "friend_requests")
data class FriendRequestEntity(
    @PrimaryKey val id: String,
    val fromUid: String = "",
    val toUid: String = "",
    val fromName: String = "",
    val fromAvatarKey: String = "fox_gold",
    val status: String = "pending",
    val participantUids: List<String> = emptyList(),
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "moderation_reports")
data class ModerationReportEntity(
    @PrimaryKey val id: String,
    val reporterUid: String = "",
    val targetUid: String = "",
    val targetRoomId: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "open",
    val adminNote: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_config")
data class AppConfigEntity(
    @PrimaryKey val id: String = "global",
    val diamondRatePerUsd: Int = 860,
    val bdtPerUsdCents: Long = 11765L,
    val agencyHostCommissionPct: Int = 4,
    val agencyInviteCommissionPct: Int = 4,
    val agencyMinWithdrawalUsdCents: Long = 1000L,
    val agencyHostEligibilityMinLevel: Int = 1,
    val agencyHostEligibilityMinWealthLevel: Int = 1,
    val agencyCommissionTiersJson: List<AgencyCommissionTier> = PartyStayCatalogDefaults.defaultAgencyCommissionTiers,
    val announcementTitle: String = "Happy to see you here!",
    val announcementBody: String = "Create your own Voice Room, browse countries & climb the Rankings!",
    val maintenanceMode: Boolean = false,
    val welcomeRewardsJson: List<WelcomeRewardTier> = PartyStayCatalogDefaults.defaultWelcomeRewards
)

@Entity(tableName = "diamond_packages")
data class DiamondPackageEntity(
    @PrimaryKey val id: String,
    val shortLabel: String = "10K",
    val diamondsAmount: Long = 10_000L,
    val bdtPrice: Long = 100L,
    val bonusDiamonds: Long = 0L,
    val sortOrder: Int = 1,
    val active: Boolean = true
)

@Entity(
    tableName = "offline_sellers",
    indices = [Index(value = ["countryName"]), Index(value = ["sellerCode"])]
)
data class OfflineSellerEntity(
    @PrimaryKey val id: String,
    val linkedUserId: String = "",
    val sellerCode: String = "",
    val fullName: String = "",
    val avatarKey: String = "fox_gold",
    val avatarUri: String = "",
    val countryName: String = "Bangladesh",
    val countryCode: String = "BD",
    val countryFlag: String = "🇧🇩",
    val whatsappNumber: String = "",
    val badges: List<String> = emptyList(),
    val verified: Boolean = false,
    val approvalStatus: String = "approved",
    val active: Boolean = true,
    val online: Boolean = true,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Entity(
    tableName = "diamond_transactions",
    indices = [
        Index(value = ["userId"]),
        Index(value = ["status"]),
        Index(value = ["idempotencyKey"], unique = true)
    ]
)
data class DiamondTransactionEntity(
    @PrimaryKey val id: String,
    val userId: String = "",
    val userName: String = "",
    val partyId: String = "",
    val txType: String = DiamondTransactionType.ONLINE_RECHARGE,
    val packageId: String = "",
    val packageLabel: String = "",
    val diamondAmount: Long = 0L,
    val bonusDiamonds: Long = 0L,
    val totalDiamonds: Long = 0L,
    val paymentMethod: String = "",
    val bdtAmount: Long = 0L,
    val usdAmountCents: Long = 0L,
    val referenceNote: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val status: String = DiamondTransactionStatus.PENDING,
    val credited: Boolean = false,
    val verifiedBy: String = "",
    val idempotencyKey: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Entity(
    tableName = "diamond_audit_logs",
    indices = [Index(value = ["userId"]), Index(value = ["txId"])]
)
data class DiamondAuditLogEntity(
    @PrimaryKey val id: String,
    val txId: String = "",
    val userId: String = "",
    val actorUid: String = "",
    val action: String = "",
    val previousDiamonds: Long = 0L,
    val deltaDiamonds: Long = 0L,
    val newDiamonds: Long = 0L,
    val reason: String = "",
    val createdAtMillis: Long = 0L
)

@Entity(tableName = "welcome_reward_progress")
data class WelcomeRewardProgressEntity(
    @PrimaryKey val userId: String,
    val eligible: Boolean = false,
    val registeredAtMillis: Long = 0L,
    val claimedDays: List<Int> = emptyList(),
    val lastPopupShownDay: Int = 0,
    val completed: Boolean = false,
    val deviceInstallId: String = "",
    val updatedAtMillis: Long = 0L
)

@Entity(
    tableName = "welcome_reward_claims",
    indices = [Index(value = ["userId"]), Index(value = ["deviceInstallId"])]
)
data class WelcomeRewardClaimEntity(
    @PrimaryKey val claimKey: String, // "${userId}::day_${dayNumber}"
    val userId: String = "",
    val dayNumber: Int = 1,
    val rewardTitle: String = "",
    val rewardSummary: String = "",
    val coinsGranted: Long = 0L,
    val diamondsGranted: Long = 0L,
    val itemId: String = "",
    val durationDays: Int = 0,
    val claimedAtMillis: Long = 0L,
    val deviceInstallId: String = "",
    val txId: String = ""
)

@Entity(
    tableName = "agency_invitations",
    indices = [Index(value = ["agencyId"]), Index(value = ["targetUid"])]
)
data class AgencyInvitationEntity(
    @PrimaryKey val id: String,
    val agencyId: String = "",
    val agencyName: String = "",
    val agencyCode: String = "",
    val invitedByUid: String = "",
    val targetUid: String = "",
    val targetPartyId: String = "",
    val targetName: String = "",
    val targetAvatarKey: String = "fox_gold",
    val note: String = "",
    val status: String = "pending",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Entity(
    tableName = "agency_host_requests",
    indices = [Index(value = ["agencyId"]), Index(value = ["applicantUid"])]
)
data class AgencyHostRequestEntity(
    @PrimaryKey val id: String,
    val agencyId: String = "",
    val agencyName: String = "",
    val applicantUid: String = "",
    val applicantName: String = "",
    val applicantPartyId: String = "",
    val applicantAvatarKey: String = "fox_gold",
    val applicantLevel: Int = 1,
    val message: String = "",
    val status: String = "pending",
    val reviewedByUid: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Entity(
    tableName = "agency_withdrawal_requests",
    indices = [Index(value = ["agencyId"]), Index(value = ["status"])]
)
data class AgencyWithdrawalRequestEntity(
    @PrimaryKey val id: String,
    val agencyId: String = "",
    val agencyName: String = "",
    val requesterUid: String = "",
    val requesterName: String = "",
    val requesterPartyId: String = "",
    val requestScope: String = "agency_owner_usd",
    val amountUsdCents: Long = 0L,
    val payoutMethod: String = "USDT",
    val payoutDestination: String = "",
    val note: String = "",
    val status: String = "pending",
    val reviewedByUid: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Entity(
    tableName = "agency_earnings_records",
    indices = [Index(value = ["agencyId"])]
)
data class AgencyEarningsRecordEntity(
    @PrimaryKey val id: String,
    val agencyId: String = "",
    val sourceHostUid: String = "",
    val sourceHostName: String = "",
    val sourceHostPartyId: String = "",
    val periodLabel: String = "",
    val commissionPctApplied: Int = 4,
    val amountUsdCents: Long = 0L,
    val note: String = "",
    val createdAtMillis: Long = 0L
)

@Entity(
    tableName = "agency_host_transfers",
    indices = [Index(value = ["fromAgencyId"]), Index(value = ["toAgencyId"]), Index(value = ["hostUid"])]
)
data class AgencyHostTransferEntity(
    @PrimaryKey val id: String,
    val hostUid: String = "",
    val hostName: String = "",
    val hostPartyId: String = "",
    val fromAgencyId: String = "",
    val fromAgencyName: String = "",
    val toAgencyId: String = "",
    val toAgencyName: String = "",
    val toAgencyCode: String = "",
    val requestedByUid: String = "",
    val reason: String = "",
    val status: String = "pending",
    val reviewedByUid: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Entity(
    tableName = "agency_host_removals",
    indices = [Index(value = ["agencyId"])]
)
data class AgencyHostRemovalEntity(
    @PrimaryKey val id: String,
    val agencyId: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val hostPartyId: String = "",
    val removedByUid: String = "",
    val reason: String = "",
    val preservedEarningsCoins: Long = 0L,
    val createdAtMillis: Long = 0L
)

@Entity(
    tableName = "agency_notices",
    indices = [Index(value = ["agencyId"])]
)
data class AgencyNoticeEntity(
    @PrimaryKey val id: String,
    val agencyId: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val title: String = "",
    val content: String = "",
    val pinned: Boolean = false,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

// Mappers
fun UserAccountEntity.toModel() = UserAccount(
    id = userId,
    userId = userId,
    email = email,
    phoneNumber = phoneNumber,
    phoneVerified = phoneVerified,
    countryCode = countryCode,
    countryName = countryName,
    coins = coins,
    diamonds = diamonds,
    earningsUsdCents = earningsUsdCents,
    role = role,
    banned = banned,
    lastTxId = lastTxId,
    welcomeRewardEligible = welcomeRewardEligible,
    registeredAtMillis = registeredAtMillis
)

fun UserAccount.toEntity() = UserAccountEntity(
    userId = userId.ifBlank { id },
    email = email,
    phoneNumber = phoneNumber,
    phoneVerified = phoneVerified,
    countryCode = countryCode,
    countryName = countryName,
    coins = coins,
    diamonds = diamonds,
    earningsUsdCents = earningsUsdCents,
    role = role,
    banned = banned,
    lastTxId = lastTxId,
    welcomeRewardEligible = welcomeRewardEligible,
    registeredAtMillis = registeredAtMillis
)

fun UserProfileEntity.toModel() = UserPublicProfile(
    id = userId,
    userId = userId,
    partyId = partyId,
    nickname = nickname,
    avatarKey = avatarKey,
    avatarUri = avatarUri,
    coverKey = coverKey,
    countryCode = countryCode,
    countryName = countryName,
    countryFlag = countryFlag,
    gender = gender,
    age = age,
    bio = bio,
    voiceBioDurationSec = voiceBioDurationSec,
    wealthLevel = wealthLevel,
    charmLevel = charmLevel,
    vipLevel = vipLevel,
    premiumActive = premiumActive,
    officialBadge = officialBadge,
    agencyId = agencyId,
    agencyName = agencyName,
    familyId = familyId,
    familyName = familyName,
    equippedVehicleId = equippedVehicleId,
    equippedFrameId = equippedFrameId,
    badges = badges,
    assignedRoles = assignedRoles,
    followersCount = followersCount,
    followingCount = followingCount,
    friendsCount = friendsCount,
    visitorsCount = visitorsCount,
    gameScore = gameScore,
    giftReceivedScore = giftReceivedScore,
    giftSentScore = giftSentScore,
    onlineStatus = onlineStatus,
    discoverable = discoverable,
    followedUserIds = followedUserIds
)

fun UserPublicProfile.toEntity() = UserProfileEntity(
    userId = userId.ifBlank { id },
    partyId = partyId,
    nickname = nickname,
    avatarKey = avatarKey,
    avatarUri = avatarUri,
    coverKey = coverKey,
    countryCode = countryCode,
    countryName = countryName,
    countryFlag = countryFlag,
    gender = gender,
    age = age,
    bio = bio,
    voiceBioDurationSec = voiceBioDurationSec,
    wealthLevel = wealthLevel,
    charmLevel = charmLevel,
    vipLevel = vipLevel,
    premiumActive = premiumActive,
    officialBadge = officialBadge,
    agencyId = agencyId,
    agencyName = agencyName,
    familyId = familyId,
    familyName = familyName,
    equippedVehicleId = equippedVehicleId,
    equippedFrameId = equippedFrameId,
    badges = badges,
    assignedRoles = assignedRoles,
    followersCount = followersCount,
    followingCount = followingCount,
    friendsCount = friendsCount,
    visitorsCount = visitorsCount,
    gameScore = gameScore,
    giftReceivedScore = giftReceivedScore,
    giftSentScore = giftSentScore,
    onlineStatus = onlineStatus,
    discoverable = discoverable,
    followedUserIds = followedUserIds
)

fun VoiceRoomEntity.toModel() = VoiceRoom(
    id = id,
    roomCode = roomCode,
    ownerId = ownerId,
    ownerName = ownerName,
    ownerAvatarKey = ownerAvatarKey,
    roomAvatarUri = roomAvatarUri,
    roomCoverUri = roomCoverUri,
    title = title,
    announcement = announcement,
    category = category,
    countryCode = countryCode,
    countryName = countryName,
    countryFlag = countryFlag,
    roomLevel = roomLevel,
    heatScore = heatScore,
    backgroundTheme = backgroundTheme,
    seatCount = seatCount,
    passwordProtected = passwordProtected,
    roomPassword = roomPassword,
    onlineCount = onlineCount,
    active = active,
    discoverable = discoverable,
    coHostIds = coHostIds,
    superAdminIds = superAdminIds,
    adminIds = adminIds,
    moderatorIds = moderatorIds,
    adminCanEditInfo = adminCanEditInfo,
    createdAtMillis = createdAtMillis
)

fun VoiceRoom.toEntity(createdAtMillis: Long = this.createdAtMillis.takeIf { it > 0L } ?: System.currentTimeMillis()) = VoiceRoomEntity(
    id = id,
    roomCode = roomCode,
    ownerId = ownerId,
    ownerName = ownerName,
    ownerAvatarKey = ownerAvatarKey,
    roomAvatarUri = roomAvatarUri,
    roomCoverUri = roomCoverUri,
    title = title,
    announcement = announcement,
    category = category,
    countryCode = countryCode,
    countryName = countryName,
    countryFlag = countryFlag,
    roomLevel = roomLevel,
    heatScore = heatScore,
    backgroundTheme = backgroundTheme,
    seatCount = seatCount,
    passwordProtected = passwordProtected,
    roomPassword = roomPassword,
    onlineCount = onlineCount,
    active = active,
    discoverable = discoverable,
    coHostIds = coHostIds,
    superAdminIds = superAdminIds,
    adminIds = adminIds,
    moderatorIds = moderatorIds,
    adminCanEditInfo = adminCanEditInfo,
    createdAtMillis = createdAtMillis
)

fun RoomSeatEntity.toModel() = RoomSeat(
    id = id,
    roomId = roomId,
    seatNumber = seatNumber,
    occupantUid = occupantUid,
    occupantName = occupantName,
    occupantAvatarKey = occupantAvatarKey,
    occupantAvatarUri = occupantAvatarUri,
    occupantVipLevel = occupantVipLevel,
    occupantIsPremium = occupantIsPremium,
    occupantBadge = occupantBadge,
    occupantFrameId = occupantFrameId,
    occupantCountryFlag = occupantCountryFlag,
    muted = muted,
    locked = locked,
    speaking = speaking,
    hostUid = hostUid,
    active = active
)

fun RoomSeat.toEntity() = RoomSeatEntity(
    compositeId = "${roomId}::${id}",
    id = id,
    roomId = roomId,
    seatNumber = seatNumber,
    occupantUid = occupantUid,
    occupantName = occupantName,
    occupantAvatarKey = occupantAvatarKey,
    occupantAvatarUri = occupantAvatarUri,
    occupantVipLevel = occupantVipLevel,
    occupantIsPremium = occupantIsPremium,
    occupantBadge = occupantBadge,
    occupantFrameId = occupantFrameId,
    occupantCountryFlag = occupantCountryFlag,
    muted = muted,
    locked = locked,
    speaking = speaking,
    hostUid = hostUid,
    active = active
)

fun RoomAnnouncementEntity.toModel() = RoomAnnouncement(
    id = id,
    roomId = roomId,
    authorUid = authorUid,
    authorName = authorName,
    authorRole = authorRole,
    authorAvatarKey = authorAvatarKey,
    authorAvatarUri = authorAvatarUri,
    message = message,
    pinned = pinned,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun RoomAnnouncement.toEntity() = RoomAnnouncementEntity(
    id = id,
    roomId = roomId,
    authorUid = authorUid,
    authorName = authorName,
    authorRole = authorRole,
    authorAvatarKey = authorAvatarKey,
    authorAvatarUri = authorAvatarUri,
    message = message,
    pinned = pinned,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun RoomKickLogEntity.toModel() = RoomKickLog(
    id = id,
    roomId = roomId,
    actorUid = actorUid,
    actorName = actorName,
    actorPartyId = actorPartyId,
    actorAvatarKey = actorAvatarKey,
    actorAvatarUri = actorAvatarUri,
    actorRole = actorRole,
    targetUid = targetUid,
    targetName = targetName,
    targetPartyId = targetPartyId,
    targetAvatarKey = targetAvatarKey,
    targetAvatarUri = targetAvatarUri,
    reason = reason,
    status = status,
    unbannedByUid = unbannedByUid,
    unbannedByName = unbannedByName,
    unbannedAtMillis = unbannedAtMillis,
    createdAtMillis = createdAtMillis
)

fun RoomKickLog.toEntity() = RoomKickLogEntity(
    id = id,
    roomId = roomId,
    actorUid = actorUid,
    actorName = actorName,
    actorPartyId = actorPartyId,
    actorAvatarKey = actorAvatarKey,
    actorAvatarUri = actorAvatarUri,
    actorRole = actorRole,
    targetUid = targetUid,
    targetName = targetName,
    targetPartyId = targetPartyId,
    targetAvatarKey = targetAvatarKey,
    targetAvatarUri = targetAvatarUri,
    reason = reason,
    status = status,
    unbannedByUid = unbannedByUid,
    unbannedByName = unbannedByName,
    unbannedAtMillis = unbannedAtMillis,
    createdAtMillis = createdAtMillis
)

fun RoomBanEntity.toModel() = RoomBan(
    id = id.ifBlank { userId },
    roomId = roomId,
    userId = userId,
    targetName = targetName,
    targetPartyId = targetPartyId,
    targetAvatarKey = targetAvatarKey,
    targetAvatarUri = targetAvatarUri,
    kickedByUid = kickedByUid,
    kickedByName = kickedByName,
    kickedByPartyId = kickedByPartyId,
    kickedByRole = kickedByRole,
    reason = reason,
    status = status,
    kickedAtMillis = kickedAtMillis,
    unbannedByUid = unbannedByUid,
    unbannedByName = unbannedByName,
    unbannedAtMillis = unbannedAtMillis
)

fun RoomBan.toEntity() = RoomBanEntity(
    compositeId = "${roomId}::${userId}",
    id = id.ifBlank { userId },
    roomId = roomId,
    userId = userId,
    targetName = targetName,
    targetPartyId = targetPartyId,
    targetAvatarKey = targetAvatarKey,
    targetAvatarUri = targetAvatarUri,
    kickedByUid = kickedByUid,
    kickedByName = kickedByName,
    kickedByPartyId = kickedByPartyId,
    kickedByRole = kickedByRole,
    reason = reason,
    status = status,
    kickedAtMillis = kickedAtMillis,
    unbannedByUid = unbannedByUid,
    unbannedByName = unbannedByName,
    unbannedAtMillis = unbannedAtMillis
)

fun RoomMessageEntity.toModel() = RoomMessage(
    id = id,
    roomId = roomId,
    senderUid = senderUid,
    senderName = senderName,
    senderVipLevel = senderVipLevel,
    text = text,
    type = type,
    giftId = giftId,
    giftName = giftName,
    giftCount = giftCount,
    active = active
)

fun RoomMessage.toEntity(createdAtMillis: Long = System.currentTimeMillis()) = RoomMessageEntity(
    id = id,
    roomId = roomId,
    senderUid = senderUid,
    senderName = senderName,
    senderVipLevel = senderVipLevel,
    text = text,
    type = type,
    giftId = giftId,
    giftName = giftName,
    giftCount = giftCount,
    active = active,
    createdAtMillis = createdAtMillis
)

fun RoomParticipantEntity.toModel() = RoomParticipant(
    id = id,
    roomId = roomId,
    uid = uid,
    displayName = displayName,
    partyId = partyId,
    avatarKey = avatarKey,
    countryFlag = countryFlag,
    vipLevel = vipLevel,
    verifiedHost = verifiedHost,
    blocked = blocked,
    active = active
)

fun RoomParticipant.toEntity() = RoomParticipantEntity(
    compositeId = "${roomId}::${uid}",
    id = id.ifBlank { uid },
    roomId = roomId,
    uid = uid,
    displayName = displayName,
    partyId = partyId,
    avatarKey = avatarKey,
    countryFlag = countryFlag,
    vipLevel = vipLevel,
    verifiedHost = verifiedHost,
    blocked = blocked,
    active = active
)

fun StoreCatalogEntity.toModel() = StoreCatalogItem(
    id = id,
    name = name,
    category = category,
    subCategory = subCategory,
    priceCoins = priceCoins,
    priceDiamonds = priceDiamonds,
    iconKey = iconKey,
    rarity = rarity,
    active = active
)

fun StoreCatalogItem.toEntity() = StoreCatalogEntity(
    id = id,
    name = name,
    category = category,
    subCategory = subCategory,
    priceCoins = priceCoins,
    priceDiamonds = priceDiamonds,
    iconKey = iconKey,
    rarity = rarity,
    active = active
)

fun InventoryItemEntity.toModel() = InventoryItem(
    id = id,
    itemId = itemId,
    userId = userId,
    category = category,
    name = name,
    iconKey = iconKey,
    quantity = quantity,
    equipped = equipped,
    expiresAtMillis = expiresAtMillis
)

fun InventoryItem.toEntity() = InventoryItemEntity(
    compositeId = "${userId}::${itemId}",
    id = id,
    itemId = itemId,
    userId = userId,
    category = category,
    name = name,
    iconKey = iconKey,
    quantity = quantity,
    equipped = equipped,
    expiresAtMillis = expiresAtMillis
)

fun VisitorRecordEntity.toModel() = VisitorRecord(
    id = id,
    visitorUid = visitorUid,
    visitorName = visitorName,
    visitorAvatarKey = visitorAvatarKey,
    visitorVipLevel = visitorVipLevel
)

fun VisitorRecord.toEntity(ownerUid: String) = VisitorRecordEntity(
    compositeId = "${ownerUid}::${id}",
    ownerUid = ownerUid,
    id = id,
    visitorUid = visitorUid,
    visitorName = visitorName,
    visitorAvatarKey = visitorAvatarKey,
    visitorVipLevel = visitorVipLevel
)

fun WalletTransactionEntity.toModel() = WalletTransaction(
    id = id,
    userId = userId,
    counterpartyUid = counterpartyUid,
    counterpartyName = counterpartyName,
    type = type,
    currency = currency,
    amount = amount,
    note = note,
    participantUids = participantUids
)

fun WalletTransaction.toEntity(createdAtMillis: Long = System.currentTimeMillis()) = WalletTransactionEntity(
    id = id,
    userId = userId,
    counterpartyUid = counterpartyUid,
    counterpartyName = counterpartyName,
    type = type,
    currency = currency,
    amount = amount,
    note = note,
    participantUids = participantUids,
    createdAtMillis = createdAtMillis
)

fun WalletRequestEntity.toModel() = WalletRequest(
    id = id,
    userId = userId,
    userName = userName,
    partyId = partyId,
    requestType = requestType,
    amount = amount,
    referenceNote = referenceNote,
    status = status,
    reviewedBy = reviewedBy
)

fun WalletRequest.toEntity(createdAtMillis: Long = System.currentTimeMillis()) = WalletRequestEntity(
    id = id,
    userId = userId,
    userName = userName,
    partyId = partyId,
    requestType = requestType,
    amount = amount,
    referenceNote = referenceNote,
    status = status,
    reviewedBy = reviewedBy,
    createdAtMillis = createdAtMillis
)

fun FamilyEntity.toModel() = Family(
    id = id,
    name = name,
    tagline = tagline,
    leaderUid = leaderUid,
    leaderName = leaderName,
    bannerTheme = bannerTheme,
    level = level,
    totalGlory = totalGlory,
    memberCount = memberCount,
    discoverable = discoverable
)

fun Family.toEntity() = FamilyEntity(
    id = id,
    name = name,
    tagline = tagline,
    leaderUid = leaderUid,
    leaderName = leaderName,
    bannerTheme = bannerTheme,
    level = level,
    totalGlory = totalGlory,
    memberCount = memberCount,
    discoverable = discoverable
)

fun FamilyMemberEntity.toModel() = FamilyMember(
    id = id,
    familyId = familyId,
    userId = userId,
    displayName = displayName,
    partyId = partyId,
    role = role,
    contributionPoints = contributionPoints,
    active = active
)

fun FamilyMember.toEntity() = FamilyMemberEntity(
    compositeId = "${familyId}::${userId}",
    id = id,
    familyId = familyId,
    userId = userId,
    displayName = displayName,
    partyId = partyId,
    role = role,
    contributionPoints = contributionPoints,
    active = active
)

fun AgencyEntity.toModel() = Agency(
    id = id,
    name = name,
    ownerUid = ownerUid,
    ownerName = ownerName,
    agencyCode = agencyCode,
    countryFlag = countryFlag,
    avatarKey = avatarKey,
    avatarUri = avatarUri,
    ownerContact = ownerContact,
    registeredAtMillis = registeredAtMillis,
    verificationStatus = verificationStatus,
    hostCount = hostCount,
    subAgencyCount = subAgencyCount,
    totalBonusCoins = totalBonusCoins,
    hostCommissionRate = hostCommissionRate,
    inviteCommissionRate = inviteCommissionRate,
    monthlyGlory = monthlyGlory,
    availableBalanceUsdCents = availableBalanceUsdCents,
    totalCommissionEarnedUsdCents = totalCommissionEarnedUsdCents,
    verified = verified,
    discoverable = discoverable
)

fun Agency.toEntity() = AgencyEntity(
    id = id,
    name = name,
    ownerUid = ownerUid,
    ownerName = ownerName,
    agencyCode = agencyCode,
    countryFlag = countryFlag,
    avatarKey = avatarKey,
    avatarUri = avatarUri,
    ownerContact = ownerContact,
    registeredAtMillis = registeredAtMillis,
    verificationStatus = verificationStatus,
    hostCount = hostCount,
    subAgencyCount = subAgencyCount,
    totalBonusCoins = totalBonusCoins,
    hostCommissionRate = hostCommissionRate,
    inviteCommissionRate = inviteCommissionRate,
    monthlyGlory = monthlyGlory,
    availableBalanceUsdCents = availableBalanceUsdCents,
    totalCommissionEarnedUsdCents = totalCommissionEarnedUsdCents,
    verified = verified,
    discoverable = discoverable
)

fun AgencyHostEntity.toModel() = AgencyHost(
    id = id,
    agencyId = agencyId,
    userId = userId,
    displayName = displayName,
    partyId = partyId,
    avatarKey = avatarKey,
    avatarUri = avatarUri,
    hostLevel = hostLevel,
    earnedCoins = earnedCoins,
    liveHours = liveHours,
    monthlyTargetCoins = monthlyTargetCoins,
    online = online,
    status = status,
    active = active,
    removedAtMillis = removedAtMillis
)

fun AgencyHost.toEntity() = AgencyHostEntity(
    compositeId = "${agencyId}::${userId}",
    id = id,
    agencyId = agencyId,
    userId = userId,
    displayName = displayName,
    partyId = partyId,
    avatarKey = avatarKey,
    avatarUri = avatarUri,
    hostLevel = hostLevel,
    earnedCoins = earnedCoins,
    liveHours = liveHours,
    monthlyTargetCoins = monthlyTargetCoins,
    online = online,
    status = status,
    active = active,
    removedAtMillis = removedAtMillis
)

fun ChatThreadEntity.toModel() = PrivateChatThread(
    id = id,
    participantUids = participantUids,
    participantNames = participantNames,
    lastMessage = lastMessage,
    lastSenderUid = lastSenderUid
)

fun PrivateChatThread.toEntity(updatedAtMillis: Long = System.currentTimeMillis()) = ChatThreadEntity(
    id = id,
    participantUids = participantUids,
    participantNames = participantNames,
    lastMessage = lastMessage,
    lastSenderUid = lastSenderUid,
    updatedAtMillis = updatedAtMillis
)

fun ChatMessageEntity.toModel() = PrivateChatMessage(
    id = id,
    chatId = chatId,
    senderUid = senderUid,
    senderName = senderName,
    text = text,
    participantUids = participantUids
)

fun PrivateChatMessage.toEntity(createdAtMillis: Long = System.currentTimeMillis()) = ChatMessageEntity(
    id = id,
    chatId = chatId,
    senderUid = senderUid,
    senderName = senderName,
    text = text,
    participantUids = participantUids,
    createdAtMillis = createdAtMillis
)

fun FriendRequestEntity.toModel() = FriendRequest(
    id = id,
    fromUid = fromUid,
    toUid = toUid,
    fromName = fromName,
    fromAvatarKey = fromAvatarKey,
    status = status,
    participantUids = participantUids
)

fun FriendRequest.toEntity(createdAtMillis: Long = System.currentTimeMillis()) = FriendRequestEntity(
    id = id,
    fromUid = fromUid,
    toUid = toUid,
    fromName = fromName,
    fromAvatarKey = fromAvatarKey,
    status = status,
    participantUids = participantUids,
    createdAtMillis = createdAtMillis
)

fun ModerationReportEntity.toModel() = ModerationReport(
    id = id,
    reporterUid = reporterUid,
    targetUid = targetUid,
    targetRoomId = targetRoomId,
    reason = reason,
    details = details,
    status = status,
    adminNote = adminNote
)

fun ModerationReport.toEntity(createdAtMillis: Long = System.currentTimeMillis()) = ModerationReportEntity(
    id = id,
    reporterUid = reporterUid,
    targetUid = targetUid,
    targetRoomId = targetRoomId,
    reason = reason,
    details = details,
    status = status,
    adminNote = adminNote,
    createdAtMillis = createdAtMillis
)

fun AppConfigEntity.toModel() = AppConfig(
    id = id,
    diamondRatePerUsd = diamondRatePerUsd,
    bdtPerUsdCents = bdtPerUsdCents,
    agencyHostCommissionPct = agencyHostCommissionPct,
    agencyInviteCommissionPct = agencyInviteCommissionPct,
    agencyMinWithdrawalUsdCents = agencyMinWithdrawalUsdCents,
    agencyHostEligibilityMinLevel = agencyHostEligibilityMinLevel,
    agencyHostEligibilityMinWealthLevel = agencyHostEligibilityMinWealthLevel,
    agencyCommissionTiers = agencyCommissionTiersJson.ifEmpty { PartyStayCatalogDefaults.defaultAgencyCommissionTiers },
    announcementTitle = announcementTitle,
    announcementBody = announcementBody,
    maintenanceMode = maintenanceMode,
    welcomeRewards = if (welcomeRewardsJson.size == 7) welcomeRewardsJson else PartyStayCatalogDefaults.defaultWelcomeRewards
)

fun AppConfig.toEntity() = AppConfigEntity(
    id = id.ifBlank { "global" },
    diamondRatePerUsd = diamondRatePerUsd,
    bdtPerUsdCents = bdtPerUsdCents,
    agencyHostCommissionPct = agencyHostCommissionPct,
    agencyInviteCommissionPct = agencyInviteCommissionPct,
    agencyMinWithdrawalUsdCents = agencyMinWithdrawalUsdCents,
    agencyHostEligibilityMinLevel = agencyHostEligibilityMinLevel,
    agencyHostEligibilityMinWealthLevel = agencyHostEligibilityMinWealthLevel,
    agencyCommissionTiersJson = agencyCommissionTiers.ifEmpty { PartyStayCatalogDefaults.defaultAgencyCommissionTiers },
    announcementTitle = announcementTitle,
    announcementBody = announcementBody,
    maintenanceMode = maintenanceMode,
    welcomeRewardsJson = if (welcomeRewards.size == 7) welcomeRewards else PartyStayCatalogDefaults.defaultWelcomeRewards
)

fun DiamondPackageEntity.toModel() = DiamondPackage(
    id = id,
    shortLabel = shortLabel,
    diamondsAmount = diamondsAmount,
    bdtPrice = bdtPrice,
    bonusDiamonds = bonusDiamonds,
    sortOrder = sortOrder,
    active = active
)

fun DiamondPackage.toEntity() = DiamondPackageEntity(
    id = id,
    shortLabel = shortLabel,
    diamondsAmount = diamondsAmount,
    bdtPrice = bdtPrice,
    bonusDiamonds = bonusDiamonds,
    sortOrder = sortOrder,
    active = active
)

fun OfflineSellerEntity.toModel() = OfflineSeller(
    id = id,
    linkedUserId = linkedUserId,
    sellerCode = sellerCode,
    fullName = fullName,
    avatarKey = avatarKey,
    avatarUri = avatarUri,
    countryName = countryName,
    countryCode = countryCode,
    countryFlag = countryFlag,
    whatsappNumber = whatsappNumber,
    badges = badges,
    verified = verified,
    approvalStatus = approvalStatus,
    active = active,
    online = online,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun OfflineSeller.toEntity() = OfflineSellerEntity(
    id = id,
    linkedUserId = linkedUserId,
    sellerCode = sellerCode,
    fullName = fullName,
    avatarKey = avatarKey,
    avatarUri = avatarUri,
    countryName = countryName,
    countryCode = countryCode,
    countryFlag = countryFlag,
    whatsappNumber = whatsappNumber,
    badges = badges,
    verified = verified,
    approvalStatus = approvalStatus,
    active = active,
    online = online,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun DiamondTransactionEntity.toModel() = DiamondTransaction(
    id = id,
    userId = userId,
    userName = userName,
    partyId = partyId,
    txType = txType,
    packageId = packageId,
    packageLabel = packageLabel,
    diamondAmount = diamondAmount,
    bonusDiamonds = bonusDiamonds,
    totalDiamonds = totalDiamonds,
    paymentMethod = paymentMethod,
    bdtAmount = bdtAmount,
    usdAmountCents = usdAmountCents,
    referenceNote = referenceNote,
    sellerId = sellerId,
    sellerName = sellerName,
    status = status,
    credited = credited,
    verifiedBy = verifiedBy,
    idempotencyKey = idempotencyKey,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun DiamondTransaction.toEntity() = DiamondTransactionEntity(
    id = id,
    userId = userId,
    userName = userName,
    partyId = partyId,
    txType = txType,
    packageId = packageId,
    packageLabel = packageLabel,
    diamondAmount = diamondAmount,
    bonusDiamonds = bonusDiamonds,
    totalDiamonds = totalDiamonds,
    paymentMethod = paymentMethod,
    bdtAmount = bdtAmount,
    usdAmountCents = usdAmountCents,
    referenceNote = referenceNote,
    sellerId = sellerId,
    sellerName = sellerName,
    status = status,
    credited = credited,
    verifiedBy = verifiedBy,
    idempotencyKey = idempotencyKey,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun DiamondAuditLogEntity.toModel() = DiamondAuditLog(
    id = id,
    txId = txId,
    userId = userId,
    actorUid = actorUid,
    action = action,
    previousDiamonds = previousDiamonds,
    deltaDiamonds = deltaDiamonds,
    newDiamonds = newDiamonds,
    reason = reason,
    createdAtMillis = createdAtMillis
)

fun DiamondAuditLog.toEntity() = DiamondAuditLogEntity(
    id = id,
    txId = txId,
    userId = userId,
    actorUid = actorUid,
    action = action,
    previousDiamonds = previousDiamonds,
    deltaDiamonds = deltaDiamonds,
    newDiamonds = newDiamonds,
    reason = reason,
    createdAtMillis = createdAtMillis
)

fun WelcomeRewardProgressEntity.toModel() = WelcomeRewardProgress(
    id = userId,
    userId = userId,
    eligible = eligible,
    registeredAtMillis = registeredAtMillis,
    claimedDays = claimedDays,
    lastPopupShownDay = lastPopupShownDay,
    completed = completed,
    deviceInstallId = deviceInstallId,
    updatedAtMillis = updatedAtMillis
)

fun WelcomeRewardProgress.toEntity() = WelcomeRewardProgressEntity(
    userId = userId.ifBlank { id },
    eligible = eligible,
    registeredAtMillis = registeredAtMillis,
    claimedDays = claimedDays,
    lastPopupShownDay = lastPopupShownDay,
    completed = completed,
    deviceInstallId = deviceInstallId,
    updatedAtMillis = updatedAtMillis
)

fun WelcomeRewardClaimEntity.toModel() = WelcomeRewardClaimRecord(
    id = claimKey,
    userId = userId,
    dayNumber = dayNumber,
    rewardTitle = rewardTitle,
    rewardSummary = rewardSummary,
    coinsGranted = coinsGranted,
    diamondsGranted = diamondsGranted,
    itemId = itemId,
    durationDays = durationDays,
    claimedAtMillis = claimedAtMillis,
    deviceInstallId = deviceInstallId,
    txId = txId
)

fun WelcomeRewardClaimRecord.toEntity() = WelcomeRewardClaimEntity(
    claimKey = "${userId}::day_${dayNumber}",
    userId = userId,
    dayNumber = dayNumber,
    rewardTitle = rewardTitle,
    rewardSummary = rewardSummary,
    coinsGranted = coinsGranted,
    diamondsGranted = diamondsGranted,
    itemId = itemId,
    durationDays = durationDays,
    claimedAtMillis = claimedAtMillis,
    deviceInstallId = deviceInstallId,
    txId = txId
)

fun AgencyInvitationEntity.toModel() = AgencyInvitation(
    id = id,
    agencyId = agencyId,
    agencyName = agencyName,
    agencyCode = agencyCode,
    invitedByUid = invitedByUid,
    targetUid = targetUid,
    targetPartyId = targetPartyId,
    targetName = targetName,
    targetAvatarKey = targetAvatarKey,
    note = note,
    status = status,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun AgencyInvitation.toEntity() = AgencyInvitationEntity(
    id = id,
    agencyId = agencyId,
    agencyName = agencyName,
    agencyCode = agencyCode,
    invitedByUid = invitedByUid,
    targetUid = targetUid,
    targetPartyId = targetPartyId,
    targetName = targetName,
    targetAvatarKey = targetAvatarKey,
    note = note,
    status = status,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun AgencyHostRequestEntity.toModel() = AgencyHostRequest(
    id = id,
    agencyId = agencyId,
    agencyName = agencyName,
    applicantUid = applicantUid,
    applicantName = applicantName,
    applicantPartyId = applicantPartyId,
    applicantAvatarKey = applicantAvatarKey,
    applicantLevel = applicantLevel,
    message = message,
    status = status,
    reviewedByUid = reviewedByUid,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun AgencyHostRequest.toEntity() = AgencyHostRequestEntity(
    id = id,
    agencyId = agencyId,
    agencyName = agencyName,
    applicantUid = applicantUid,
    applicantName = applicantName,
    applicantPartyId = applicantPartyId,
    applicantAvatarKey = applicantAvatarKey,
    applicantLevel = applicantLevel,
    message = message,
    status = status,
    reviewedByUid = reviewedByUid,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun AgencyWithdrawalRequestEntity.toModel() = AgencyWithdrawalRequest(
    id = id,
    agencyId = agencyId,
    agencyName = agencyName,
    requesterUid = requesterUid,
    requesterName = requesterName,
    requesterPartyId = requesterPartyId,
    requestScope = requestScope,
    amountUsdCents = amountUsdCents,
    payoutMethod = payoutMethod,
    payoutDestination = payoutDestination,
    note = note,
    status = status,
    reviewedByUid = reviewedByUid,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun AgencyWithdrawalRequest.toEntity() = AgencyWithdrawalRequestEntity(
    id = id,
    agencyId = agencyId,
    agencyName = agencyName,
    requesterUid = requesterUid,
    requesterName = requesterName,
    requesterPartyId = requesterPartyId,
    requestScope = requestScope,
    amountUsdCents = amountUsdCents,
    payoutMethod = payoutMethod,
    payoutDestination = payoutDestination,
    note = note,
    status = status,
    reviewedByUid = reviewedByUid,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun AgencyEarningsRecordEntity.toModel() = AgencyEarningsRecord(
    id = id,
    agencyId = agencyId,
    sourceHostUid = sourceHostUid,
    sourceHostName = sourceHostName,
    sourceHostPartyId = sourceHostPartyId,
    periodLabel = periodLabel,
    commissionPctApplied = commissionPctApplied,
    amountUsdCents = amountUsdCents,
    note = note,
    createdAtMillis = createdAtMillis
)

fun AgencyEarningsRecord.toEntity() = AgencyEarningsRecordEntity(
    id = id,
    agencyId = agencyId,
    sourceHostUid = sourceHostUid,
    sourceHostName = sourceHostName,
    sourceHostPartyId = sourceHostPartyId,
    periodLabel = periodLabel,
    commissionPctApplied = commissionPctApplied,
    amountUsdCents = amountUsdCents,
    note = note,
    createdAtMillis = createdAtMillis
)

fun AgencyHostTransferEntity.toModel() = AgencyHostTransfer(
    id = id,
    hostUid = hostUid,
    hostName = hostName,
    hostPartyId = hostPartyId,
    fromAgencyId = fromAgencyId,
    fromAgencyName = fromAgencyName,
    toAgencyId = toAgencyId,
    toAgencyName = toAgencyName,
    toAgencyCode = toAgencyCode,
    requestedByUid = requestedByUid,
    reason = reason,
    status = status,
    reviewedByUid = reviewedByUid,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun AgencyHostTransfer.toEntity() = AgencyHostTransferEntity(
    id = id,
    hostUid = hostUid,
    hostName = hostName,
    hostPartyId = hostPartyId,
    fromAgencyId = fromAgencyId,
    fromAgencyName = fromAgencyName,
    toAgencyId = toAgencyId,
    toAgencyName = toAgencyName,
    toAgencyCode = toAgencyCode,
    requestedByUid = requestedByUid,
    reason = reason,
    status = status,
    reviewedByUid = reviewedByUid,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun AgencyHostRemovalEntity.toModel() = AgencyHostRemoval(
    id = id,
    agencyId = agencyId,
    hostUid = hostUid,
    hostName = hostName,
    hostPartyId = hostPartyId,
    removedByUid = removedByUid,
    reason = reason,
    preservedEarningsCoins = preservedEarningsCoins,
    createdAtMillis = createdAtMillis
)

fun AgencyHostRemoval.toEntity() = AgencyHostRemovalEntity(
    id = id,
    agencyId = agencyId,
    hostUid = hostUid,
    hostName = hostName,
    hostPartyId = hostPartyId,
    removedByUid = removedByUid,
    reason = reason,
    preservedEarningsCoins = preservedEarningsCoins,
    createdAtMillis = createdAtMillis
)

fun AgencyNoticeEntity.toModel() = AgencyNotice(
    id = id,
    agencyId = agencyId,
    authorUid = authorUid,
    authorName = authorName,
    title = title,
    content = content,
    pinned = pinned,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)

fun AgencyNotice.toEntity() = AgencyNoticeEntity(
    id = id,
    agencyId = agencyId,
    authorUid = authorUid,
    authorName = authorName,
    title = title,
    content = content,
    pinned = pinned,
    createdAtMillis = createdAtMillis,
    updatedAtMillis = updatedAtMillis
)
