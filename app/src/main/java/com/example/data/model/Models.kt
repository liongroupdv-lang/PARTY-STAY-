package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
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
    val registeredAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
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
    val bio: String = "Welcome to my Party Stay space!",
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
    @get:Exclude val followedUserIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VisitorRecord(
    @DocumentId val id: String = "",
    val visitorUid: String = "",
    val visitorName: String = "",
    val visitorAvatarKey: String = "fox_gold",
    val visitorVipLevel: Int = 0,
    @ServerTimestamp val visitedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InventoryItem(
    @DocumentId val id: String = "",
    val itemId: String = "",
    val userId: String = "",
    val category: String = "gift",
    val name: String = "",
    val iconKey: String = "",
    val quantity: Int = 1,
    val equipped: Boolean = false,
    val expiresAtMillis: Long = 0L,
    @ServerTimestamp val acquiredAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VoiceRoom(
    @DocumentId val id: String = "",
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
    val createdAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val DEFAULT_ANNOUNCEMENT = "Welcome to Party Stay ❤️\nBe respectful and enjoy the voice chat!"
    }
}

@Keep
@IgnoreExtraProperties
data class RoomSeat(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val seatNumber: Int = 0,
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
    val active: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomAnnouncement(
    @DocumentId val id: String = "",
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

@Keep
@IgnoreExtraProperties
data class RoomKickLog(
    @DocumentId val id: String = "",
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
    val status: String = "ACTIVE", // ACTIVE, INACTIVE
    val unbannedByUid: String = "",
    val unbannedByName: String = "",
    val unbannedAtMillis: Long = 0L,
    val createdAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class RoomBan(
    @DocumentId val id: String = "",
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
    val status: String = "ACTIVE", // ACTIVE, INACTIVE
    val kickedAtMillis: Long = 0L,
    val unbannedByUid: String = "",
    val unbannedByName: String = "",
    val unbannedAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class RoomMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderVipLevel: Int = 0,
    val text: String = "",
    val type: String = "chat",
    val giftId: String = "",
    val giftName: String = "",
    val giftCount: Int = 1,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoomParticipant(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val uid: String = "",
    val displayName: String = "",
    val partyId: String = "",
    val avatarKey: String = "fox_gold",
    val countryFlag: String = "🇧🇩",
    val vipLevel: Int = 0,
    val verifiedHost: Boolean = false,
    val blocked: Boolean = false,
    val active: Boolean = true,
    @ServerTimestamp val joinedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrivateChatThread(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val participantNames: List<String> = emptyList(),
    val lastMessage: String = "",
    val lastSenderUid: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PrivateChatMessage(
    @DocumentId val id: String = "",
    val chatId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendRequest(
    @DocumentId val id: String = "",
    val fromUid: String = "",
    val toUid: String = "",
    val fromName: String = "",
    val fromAvatarKey: String = "fox_gold",
    val status: String = "pending",
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Family(
    @DocumentId val id: String = "",
    val name: String = "",
    val tagline: String = "",
    val leaderUid: String = "",
    val leaderName: String = "",
    val bannerTheme: String = "royal_gold",
    val level: Int = 1,
    val totalGlory: Long = 0L,
    val memberCount: Int = 1,
    val discoverable: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FamilyMember(
    @DocumentId val id: String = "",
    val familyId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val partyId: String = "",
    val role: String = "member",
    val contributionPoints: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val joinedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Agency(
    @DocumentId val id: String = "",
    val name: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val agencyCode: String = "",
    val countryFlag: String = "🇧🇩",
    val avatarKey: String = "neon_lounge",
    val avatarUri: String = "",
    val ownerContact: String = "",
    val registeredAtMillis: Long = 0L,
    val verificationStatus: String = "verified", // pending, verified, rejected
    val hostCount: Int = 0,
    val subAgencyCount: Int = 0,
    val totalBonusCoins: Long = 0L,
    val hostCommissionRate: Int = 4,
    val inviteCommissionRate: Int = 4,
    val monthlyGlory: Long = 0L,
    val availableBalanceUsdCents: Long = 0L,
    val totalCommissionEarnedUsdCents: Long = 0L,
    val verified: Boolean = false,
    val discoverable: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AgencyHost(
    @DocumentId val id: String = "",
    val agencyId: String = "",
    val userId: String = "",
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
    val removedAtMillis: Long = 0L,
    @ServerTimestamp val joinedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AgencyCommissionTier(
    val tierName: String = "Starter",
    val minEarnedCoins: Long = 0L,
    val commissionPct: Int = 4
)

@Keep
@IgnoreExtraProperties
data class AgencyInvitation(
    @DocumentId val id: String = "",
    val agencyId: String = "",
    val agencyName: String = "",
    val agencyCode: String = "",
    val invitedByUid: String = "",
    val targetUid: String = "",
    val targetPartyId: String = "",
    val targetName: String = "",
    val targetAvatarKey: String = "fox_gold",
    val note: String = "",
    val status: String = "pending", // pending, accepted, rejected, cancelled
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class AgencyHostRequest(
    @DocumentId val id: String = "",
    val agencyId: String = "",
    val agencyName: String = "",
    val applicantUid: String = "",
    val applicantName: String = "",
    val applicantPartyId: String = "",
    val applicantAvatarKey: String = "fox_gold",
    val applicantLevel: Int = 1,
    val message: String = "",
    val status: String = "pending", // pending, approved, rejected
    val reviewedByUid: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class AgencyCommissionRecord(
    val hostUserId: String = "",
    val hostPartyId: String = "",
    val hostName: String = "",
    val avatarKey: String = "fox_gold",
    val earnedCoins: Long = 0L,
    val monthlyTargetCoins: Long = 20_000L,
    val completionPct: Int = 0,
    val applicableCommissionPct: Int = 4,
    val hostSalaryUsdCents: Long = 0L,
    val agencyCommissionUsdCents: Long = 0L,
    val status: String = "active"
)

@Keep
@IgnoreExtraProperties
data class AgencyWithdrawalRequest(
    @DocumentId val id: String = "",
    val agencyId: String = "",
    val agencyName: String = "",
    val requesterUid: String = "",
    val requesterName: String = "",
    val requesterPartyId: String = "",
    val requestScope: String = "agency_owner_usd", // agency_owner_usd, host_payout
    val amountUsdCents: Long = 0L,
    val payoutMethod: String = "USDT",
    val payoutDestination: String = "",
    val note: String = "",
    val status: String = "pending", // pending, approved, rejected
    val reviewedByUid: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class AgencyEarningsRecord(
    @DocumentId val id: String = "",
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

@Keep
@IgnoreExtraProperties
data class AgencyHostTransfer(
    @DocumentId val id: String = "",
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
    val status: String = "pending", // pending, approved, rejected
    val reviewedByUid: String = "",
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class AgencyHostRemoval(
    @DocumentId val id: String = "",
    val agencyId: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val hostPartyId: String = "",
    val removedByUid: String = "",
    val reason: String = "",
    val preservedEarningsCoins: Long = 0L,
    val createdAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class AgencyNotice(
    @DocumentId val id: String = "",
    val agencyId: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val title: String = "",
    val content: String = "",
    val pinned: Boolean = false,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class StoreCatalogItem(
    @DocumentId val id: String = "",
    val name: String = "",
    val category: String = "gift",
    val subCategory: String = "Hot",
    val priceCoins: Long = 0L,
    val priceDiamonds: Long = 10L,
    val iconKey: String = "rose",
    val rarity: String = "Standard",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val counterpartyUid: String = "",
    val counterpartyName: String = "",
    val type: String = "gift_sent",
    val currency: String = "diamonds",
    val amount: Long = 0L,
    val note: String = "",
    val participantUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val partyId: String = "",
    val requestType: String = "topup_coins",
    val amount: Long = 0L,
    val referenceNote: String = "",
    val status: String = "pending",
    val reviewedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val targetUid: String = "",
    val targetRoomId: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "open",
    val adminNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WelcomeRewardTier(
    val dayNumber: Int = 1,
    val title: String = "Coins",
    val rewardType: String = "coins", // coins, frame, gift_box, vip, vehicle, big_reward
    val badgeLabel: String = "x1K",
    val coinsAmount: Long = 0L,
    val diamondsAmount: Long = 0L,
    val itemId: String = "",
    val itemCategory: String = "",
    val itemName: String = "",
    val iconKey: String = "coins",
    val durationDays: Int = 0,
    val vipTier: Int = 0
)

@Keep
@IgnoreExtraProperties
data class WelcomeRewardClaimRecord(
    @DocumentId val id: String = "",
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

@Keep
@IgnoreExtraProperties
data class WelcomeRewardProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val eligible: Boolean = false,
    val registeredAtMillis: Long = 0L,
    val claimedDays: List<Int> = emptyList(),
    val lastPopupShownDay: Int = 0,
    val completed: Boolean = false,
    val deviceInstallId: String = "",
    val updatedAtMillis: Long = 0L
) {
    companion object {
        const val ONE_DAY_MILLIS: Long = 86_400_000L
        const val TOTAL_WELCOME_DAYS: Int = 7
    }

    fun unlockedUpToDay(nowMillis: Long = System.currentTimeMillis()): Int {
        if (!eligible || completed || registeredAtMillis <= 0L) return 0
        val elapsedDays = ((nowMillis - registeredAtMillis).coerceAtLeast(0L) / ONE_DAY_MILLIS).toInt()
        return (elapsedDays + 1).coerceIn(1, TOTAL_WELCOME_DAYS)
    }

    fun nextClaimableDay(nowMillis: Long = System.currentTimeMillis()): Int? {
        if (!eligible || completed || registeredAtMillis <= 0L) return null
        val claimedSet = claimedDays.toSet()
        val nextSequential = (1..TOTAL_WELCOME_DAYS).firstOrNull { it !in claimedSet } ?: return null
        val maxUnlocked = unlockedUpToDay(nowMillis)
        return if (nextSequential <= maxUnlocked) nextSequential else null
    }

    fun shouldAutoShowPopup(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val nextDay = nextClaimableDay(nowMillis) ?: return false
        return lastPopupShownDay < nextDay
    }
}

@Keep
@IgnoreExtraProperties
data class DiamondPackage(
    @DocumentId val id: String = "",
    val shortLabel: String = "10K",
    val diamondsAmount: Long = 10_000L,
    val bdtPrice: Long = 100L,
    val bonusDiamonds: Long = 0L,
    val sortOrder: Int = 1,
    val active: Boolean = true
) {
    val totalDiamonds: Long get() = diamondsAmount + bonusDiamonds
}

enum class RechargePaymentMethod(val id: String, val label: String) {
    CARD("card", "Card"),
    BKASH("bkash", "bKash"),
    NAGAD("nagad", "Nagad"),
    ROCKET("rocket", "Rocket"),
    USDT("usdt", "USDT");

    companion object {
        val ONLINE_DISPLAY_METHODS: List<RechargePaymentMethod> = listOf(
            CARD,
            BKASH,
            NAGAD,
            USDT
        )
    }
}

@Keep
@IgnoreExtraProperties
data class OfflineSeller(
    @DocumentId val id: String = "",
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
    val approvalStatus: String = "approved", // pending, approved, rejected
    val active: Boolean = true,
    val online: Boolean = true,
    val createdAtMillis: Long = 0L,
    val updatedAtMillis: Long = 0L
) {
    fun normalizedWhatsAppDigits(): String = normalizeWhatsAppDigits(whatsappNumber)

    fun primaryCategoryBadge(): String = badges.firstOrNull().orEmpty()

    companion object {
        val AVAILABLE_BADGES: List<String> = listOf(
            "Top VIP Seller",
            "Fast Express",
            "Verified Merchant"
        )

        fun normalizeWhatsAppDigits(raw: String): String {
            val cleaned = raw.trim().filter { it.isDigit() }
            return if (cleaned.length in 7..15) cleaned else ""
        }
    }
}

object DiamondTransactionType {
    const val ONLINE_RECHARGE = "Online Recharge"
    const val OFFLINE_SELLER_PURCHASE = "Offline Seller Purchase"
    const val ADMIN_CREDIT = "Admin Credit"
    const val ADMIN_DEDUCTION = "Admin Deduction"
    const val REFUND = "Refund"

    val ALL_TYPES = listOf(
        ONLINE_RECHARGE,
        OFFLINE_SELLER_PURCHASE,
        ADMIN_CREDIT,
        ADMIN_DEDUCTION,
        REFUND
    )
}

object DiamondTransactionStatus {
    const val PENDING = "Pending"
    const val SUCCESSFUL = "Successful"
    const val FAILED = "Failed"
    const val CANCELLED = "Cancelled"

    val ALL_STATUSES = listOf(PENDING, SUCCESSFUL, FAILED, CANCELLED)
}

@Keep
@IgnoreExtraProperties
data class DiamondTransaction(
    @DocumentId val id: String = "",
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

@Keep
@IgnoreExtraProperties
data class DiamondAuditLog(
    @DocumentId val id: String = "",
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

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "global",
    val diamondRatePerUsd: Int = 860,
    val bdtPerUsdCents: Long = 11765L, // Configurable BDT per $1.00 USD (117.65 BDT -> 100 BDT = $0.85)
    val agencyHostCommissionPct: Int = 4,
    val agencyInviteCommissionPct: Int = 4,
    val agencyMinWithdrawalUsdCents: Long = 1000L,
    val agencyHostEligibilityMinLevel: Int = 1,
    val agencyHostEligibilityMinWealthLevel: Int = 1,
    val agencyCommissionTiers: List<AgencyCommissionTier> = PartyStayCatalogDefaults.defaultAgencyCommissionTiers,
    val announcementTitle: String = "Royal Fox Glory Carnival",
    val announcementBody: String = "Host 10-seat voice parties, unlock VIP frames, and compete in Family & Agency rankings!",
    val maintenanceMode: Boolean = false,
    val welcomeRewards: List<WelcomeRewardTier> = PartyStayCatalogDefaults.defaultWelcomeRewards,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun bdtToUsdCents(bdtAmount: Long): Long {
        val rateCents = bdtPerUsdCents.coerceAtLeast(100L)
        return (bdtAmount * 10_000L + rateCents / 2L) / rateCents
    }

    fun resolveCommissionPct(earnedCoins: Long): Int {
        val tiers = agencyCommissionTiers.ifEmpty { PartyStayCatalogDefaults.defaultAgencyCommissionTiers }
        val matched = tiers.sortedByDescending { it.minEarnedCoins }
            .firstOrNull { earnedCoins >= it.minEarnedCoins }
        return (matched?.commissionPct ?: agencyHostCommissionPct).coerceIn(1, 100)
    }

    fun resolveHostUsdCents(earnedCoins: Long): Long {
        val rate = diamondRatePerUsd.coerceAtLeast(100)
        return (earnedCoins * 100L) / rate.toLong()
    }
}


data class CountryOption(
    val name: String,
    val code: String,
    val flag: String,
    val isoCode: String = ""
)

object PartyStayCatalogDefaults {
    val countries: List<CountryOption>
        get() = GlobalCountryCatalog.allCountries

    fun detectCountry(
        countryName: String?,
        countryCode: String? = null,
        countryFlag: String? = null
    ): CountryOption = GlobalCountryCatalog.detectCountry(
        countryName = countryName,
        countryCode = countryCode,
        countryFlag = countryFlag
    )

    val officialStarterCatalog = listOf(
        // Gifts - Hot
        StoreCatalogItem(id = "gift_red_rose", name = "Red Rose", category = "gift", subCategory = "Hot", priceDiamonds = 10, iconKey = "rose", rarity = "Common"),
        StoreCatalogItem(id = "gift_hello", name = "Neon Hello", category = "gift", subCategory = "Hot", priceDiamonds = 100, iconKey = "hello", rarity = "Popular"),
        StoreCatalogItem(id = "gift_thank_you", name = "Golden Thanks", category = "gift", subCategory = "Hot", priceDiamonds = 100, iconKey = "thanks", rarity = "Popular"),
        StoreCatalogItem(id = "gift_love_you", name = "Crystal Heart", category = "gift", subCategory = "Hot", priceDiamonds = 800, iconKey = "heart", rarity = "Epic"),
        StoreCatalogItem(id = "gift_ppl_trophy", name = "Glory Trophy", category = "gift", subCategory = "Hot", priceDiamonds = 500, iconKey = "trophy", rarity = "Rare"),
        // Gifts - Event
        StoreCatalogItem(id = "gift_royal_crown", name = "Imperial Crown", category = "gift", subCategory = "Event", priceDiamonds = 2500, iconKey = "crown", rarity = "Legendary"),
        StoreCatalogItem(id = "gift_carnival_feast", name = "Carnival Feast", category = "gift", subCategory = "Event", priceDiamonds = 5000, iconKey = "feast", rarity = "Legendary"),
        StoreCatalogItem(id = "gift_diamond_ring", name = "True Love Ring", category = "gift", subCategory = "Event", priceDiamonds = 6666, iconKey = "ring", rarity = "Mythic"),
        // Gifts - National Flag
        StoreCatalogItem(id = "gift_flag_bd", name = "Bangladesh Flag", category = "gift", subCategory = "National Flag", priceDiamonds = 50, iconKey = "flag_bd", rarity = "National"),
        StoreCatalogItem(id = "gift_flag_in", name = "India Flag", category = "gift", subCategory = "National Flag", priceDiamonds = 50, iconKey = "flag_in", rarity = "National"),
        StoreCatalogItem(id = "gift_flag_ae", name = "UAE Flag", category = "gift", subCategory = "National Flag", priceDiamonds = 50, iconKey = "flag_ae", rarity = "National"),
        // Gifts - Lucky
        StoreCatalogItem(id = "gift_red_packet", name = "Lucky Packet", category = "gift", subCategory = "Lucky", priceDiamonds = 200, iconKey = "packet", rarity = "Lucky"),
        StoreCatalogItem(id = "gift_sports_car", name = "Hypercar Gift", category = "gift", subCategory = "Lucky", priceDiamonds = 10000, iconKey = "car_gift", rarity = "Mythic"),
        // Vehicles
        StoreCatalogItem(id = "veh_phantom_gt", name = "Phantom Gold GT", category = "vehicle", subCategory = "Luxury Car", priceCoins = 500, priceDiamonds = 0, iconKey = "car_gold", rarity = "Epic"),
        StoreCatalogItem(id = "veh_nebula_hyper", name = "Nebula Hypercar", category = "vehicle", subCategory = "Animated", priceCoins = 1500, priceDiamonds = 0, iconKey = "car_purple", rarity = "Legendary"),
        StoreCatalogItem(id = "veh_cyber_moto", name = "Vortex Superbike", category = "vehicle", subCategory = "Motorcycle", priceCoins = 350, priceDiamonds = 0, iconKey = "moto_neon", rarity = "Rare"),
        StoreCatalogItem(id = "veh_royal_dragon", name = "Golden Falcon Jet", category = "vehicle", subCategory = "Animated", priceCoins = 3000, priceDiamonds = 0, iconKey = "jet_gold", rarity = "Mythic"),
        // VIP Tiers
        StoreCatalogItem(id = "vip_1", name = "VIP 1 Knight", category = "vip", subCategory = "VIP", priceCoins = 200, priceDiamonds = 0, iconKey = "vip_1", rarity = "VIP"),
        StoreCatalogItem(id = "vip_3", name = "VIP 3 Baron", category = "vip", subCategory = "VIP", priceCoins = 600, priceDiamonds = 0, iconKey = "vip_3", rarity = "VIP"),
        StoreCatalogItem(id = "vip_5", name = "VIP 5 Duke", category = "vip", subCategory = "VIP", priceCoins = 1200, priceDiamonds = 0, iconKey = "vip_5", rarity = "VIP"),
        StoreCatalogItem(id = "vip_7", name = "VIP 7 Emperor", category = "vip", subCategory = "VIP", priceCoins = 2500, priceDiamonds = 0, iconKey = "vip_7", rarity = "Mythic"),
        // Frames & Badges
        StoreCatalogItem(id = "frame_royal_gold", name = "Royal Gold Halo", category = "frame", subCategory = "Frame", priceCoins = 150, priceDiamonds = 0, iconKey = "frame_gold", rarity = "Rare"),
        StoreCatalogItem(id = "frame_neon_fox", name = "Neon Fox Aura", category = "frame", subCategory = "Frame", priceCoins = 300, priceDiamonds = 0, iconKey = "frame_purple", rarity = "Epic"),
        StoreCatalogItem(id = "badge_verified_host", name = "Verified Host Crest", category = "badge", subCategory = "Badge", priceCoins = 250, priceDiamonds = 0, iconKey = "badge_host", rarity = "Official"),
        StoreCatalogItem(id = "badge_glory_star", name = "Glory Star Crest", category = "badge", subCategory = "Badge", priceCoins = 400, priceDiamonds = 0, iconKey = "badge_star", rarity = "Animated")
    )

    val defaultWelcomeRewards: List<WelcomeRewardTier> = listOf(
        WelcomeRewardTier(
            dayNumber = 1,
            title = "Coins",
            rewardType = "coins",
            badgeLabel = "x1K",
            coinsAmount = 1000L,
            diamondsAmount = 0L,
            itemId = "",
            itemCategory = "",
            itemName = "1,000 Bonus Coins",
            iconKey = "welcome_coins",
            durationDays = 0,
            vipTier = 0
        ),
        WelcomeRewardTier(
            dayNumber = 2,
            title = "Avatar Frame",
            rewardType = "frame",
            badgeLabel = "x2 Days",
            coinsAmount = 0L,
            diamondsAmount = 0L,
            itemId = "frame_neon_fox",
            itemCategory = "frame",
            itemName = "Neon Fox Aura Frame",
            iconKey = "welcome_frame",
            durationDays = 2,
            vipTier = 0
        ),
        WelcomeRewardTier(
            dayNumber = 3,
            title = "Gift Box",
            rewardType = "gift_box",
            badgeLabel = "x2 Days",
            coinsAmount = 250L,
            diamondsAmount = 0L,
            itemId = "gift_red_packet",
            itemCategory = "gift",
            itemName = "Lucky Gift Box Pack",
            iconKey = "welcome_gift_box",
            durationDays = 2,
            vipTier = 0
        ),
        WelcomeRewardTier(
            dayNumber = 4,
            title = "VIP Entry",
            rewardType = "vip",
            badgeLabel = "x2 Days",
            coinsAmount = 0L,
            diamondsAmount = 0L,
            itemId = "vip_3",
            itemCategory = "vip",
            itemName = "VIP 3 Royal Entry",
            iconKey = "welcome_vip",
            durationDays = 2,
            vipTier = 3
        ),
        WelcomeRewardTier(
            dayNumber = 5,
            title = "Luxury Car",
            rewardType = "vehicle",
            badgeLabel = "x3 Days",
            coinsAmount = 0L,
            diamondsAmount = 0L,
            itemId = "veh_phantom_gt",
            itemCategory = "vehicle",
            itemName = "Phantom Red GT",
            iconKey = "welcome_car",
            durationDays = 3,
            vipTier = 0
        ),
        WelcomeRewardTier(
            dayNumber = 6,
            title = "Motorcycle",
            rewardType = "vehicle",
            badgeLabel = "x3 Days",
            coinsAmount = 0L,
            diamondsAmount = 0L,
            itemId = "veh_cyber_moto",
            itemCategory = "vehicle",
            itemName = "Neon Superbike",
            iconKey = "welcome_moto",
            durationDays = 3,
            vipTier = 0
        ),
        WelcomeRewardTier(
            dayNumber = 7,
            title = "Big Reward",
            rewardType = "big_reward",
            badgeLabel = "x7 Days",
            coinsAmount = 5000L,
            diamondsAmount = 1000L,
            itemId = "veh_royal_dragon",
            itemCategory = "vehicle",
            itemName = "Golden Falcon + 1K Diamonds",
            iconKey = "welcome_big_reward",
            durationDays = 7,
            vipTier = 5
        )
    )

    val defaultDiamondPackages: List<DiamondPackage> = listOf(
        DiamondPackage(
            id = "pkg_10k",
            shortLabel = "10K",
            diamondsAmount = 10_000L,
            bdtPrice = 100L,
            bonusDiamonds = 0L,
            sortOrder = 1,
            active = true
        ),
        DiamondPackage(
            id = "pkg_50k",
            shortLabel = "50K",
            diamondsAmount = 50_000L,
            bdtPrice = 500L,
            bonusDiamonds = 2_500L,
            sortOrder = 2,
            active = true
        ),
        DiamondPackage(
            id = "pkg_100k",
            shortLabel = "100K",
            diamondsAmount = 100_000L,
            bdtPrice = 1_000L,
            bonusDiamonds = 6_000L,
            sortOrder = 3,
            active = true
        ),
        DiamondPackage(
            id = "pkg_500k",
            shortLabel = "500K",
            diamondsAmount = 500_000L,
            bdtPrice = 5_000L,
            bonusDiamonds = 35_000L,
            sortOrder = 4,
            active = true
        ),
        DiamondPackage(
            id = "pkg_1m",
            shortLabel = "1M",
            diamondsAmount = 1_000_000L,
            bdtPrice = 10_000L,
            bonusDiamonds = 80_000L,
            sortOrder = 5,
            active = true
        ),
        DiamondPackage(
            id = "pkg_5m",
            shortLabel = "5M",
            diamondsAmount = 5_000_000L,
            bdtPrice = 50_000L,
            bonusDiamonds = 500_000L,
            sortOrder = 6,
            active = true
        )
    )

    val defaultAgencyCommissionTiers: List<AgencyCommissionTier> = listOf(
        AgencyCommissionTier(tierName = "Starter", minEarnedCoins = 0L, commissionPct = 4),
        AgencyCommissionTier(tierName = "Rising", minEarnedCoins = 10_000L, commissionPct = 6),
        AgencyCommissionTier(tierName = "Pro", minEarnedCoins = 25_000L, commissionPct = 8),
        AgencyCommissionTier(tierName = "Royal", minEarnedCoins = 50_000L, commissionPct = 10)
    )
}

object PartyRole {
    const val SELLER = "Seller"
    const val AGENCY = "Agency"
    const val HOST = "Host"
    const val MANAGER = "Manager"
    const val SUPER_ADMIN = "Super Admin"
    const val BD = "BD"
    const val ADMIN = "Admin"
    const val ASSISTANT = "Assistant"
    const val CS = "CS"

    val ALL_ROLES: List<String> = listOf(
        SELLER,
        AGENCY,
        HOST,
        MANAGER,
        SUPER_ADMIN,
        BD,
        ADMIN,
        ASSISTANT,
        CS
    )

    val PRIVILEGED_ROLES: Set<String> = setOf(SUPER_ADMIN, ADMIN)

    fun sanitize(roles: List<String>): List<String> {
        val normalized = roles.mapNotNull { raw ->
            ALL_ROLES.firstOrNull { it.equals(raw.trim(), ignoreCase = true) }
        }.toSet()
        return ALL_ROLES.filter { it in normalized }
    }

    fun isMotherAdminAccount(userId: String, email: String, legacyRole: String, motherAdminUid: String): Boolean {
        return userId == motherAdminUid ||
            email.equals("liongroupdv@gmail.com", ignoreCase = true) ||
            legacyRole.equals("mother_admin", ignoreCase = true)
    }

    fun hasAdminAccess(
        userId: String,
        email: String,
        legacyRole: String,
        assignedRoles: List<String>,
        motherAdminUid: String
    ): Boolean {
        return isMotherAdminAccount(userId, email, legacyRole, motherAdminUid) ||
            legacyRole.equals("admin", ignoreCase = true) ||
            SUPER_ADMIN in assignedRoles ||
            ADMIN in assignedRoles
    }

    fun canManagePrivilegedRoles(
        userId: String,
        email: String,
        legacyRole: String,
        assignedRoles: List<String>,
        motherAdminUid: String
    ): Boolean {
        return isMotherAdminAccount(userId, email, legacyRole, motherAdminUid) ||
            SUPER_ADMIN in assignedRoles
    }
}
