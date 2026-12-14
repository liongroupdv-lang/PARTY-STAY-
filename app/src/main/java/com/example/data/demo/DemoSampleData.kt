package com.example.data.demo

import com.example.auth.AuthConfig
import com.example.data.model.Agency
import com.example.data.model.AgencyEarningsRecord
import com.example.data.model.AgencyHost
import com.example.data.model.AgencyHostRequest
import com.example.data.model.AgencyHostTransfer
import com.example.data.model.AgencyInvitation
import com.example.data.model.AgencyNotice
import com.example.data.model.AgencyWithdrawalRequest
import com.example.data.model.AppConfig
import com.example.data.model.DiamondPackage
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
import com.example.data.model.RoomKickLog
import com.example.data.model.RoomMessage
import com.example.data.model.RoomParticipant
import com.example.data.model.RoomSeat
import com.example.data.model.StoreCatalogItem
import com.example.data.model.UserAccount
import com.example.data.model.UserPublicProfile
import com.example.data.model.VisitorRecord
import com.example.data.model.VoiceRoom
import com.example.data.model.WalletTransaction
import com.google.firebase.Timestamp

/**
 * Initial seed dataset for PARTY STAY local Room SQLite database.
 * Strictly isolated from any external Google/Gmail account data until the user
 * integrates their custom login backend.
 */
object DemoSampleData {

    fun initialDemoAccounts(): Map<String, UserAccount> {
        val existingUserRegMillis = System.currentTimeMillis() - 30L * 86_400_000L
        return mapOf(
            AuthConfig.DEMO_HOST_UID to UserAccount(
                id = AuthConfig.DEMO_HOST_UID,
                userId = AuthConfig.DEMO_HOST_UID,
                email = "demo.host@partystay.local",
                phoneNumber = "",
                phoneVerified = false,
                countryCode = "+880",
                countryName = "Bangladesh",
                coins = 5000L,
                diamonds = 2500L,
                earningsUsdCents = 3505L,
                role = "host",
                banned = false,
                welcomeRewardEligible = false,
                registeredAtMillis = existingUserRegMillis,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            ),
            AuthConfig.DEMO_AGENCY_UID to UserAccount(
                id = AuthConfig.DEMO_AGENCY_UID,
                userId = AuthConfig.DEMO_AGENCY_UID,
                email = "demo.agency@partystay.local",
                phoneNumber = "",
                phoneVerified = false,
                countryCode = "+880",
                countryName = "Bangladesh",
                coins = 42000L,
                diamonds = 18500L,
                earningsUsdCents = 14890L,
                role = "agency_owner",
                banned = false,
                welcomeRewardEligible = false,
                registeredAtMillis = existingUserRegMillis,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            ),
            AuthConfig.DEMO_ADMIN_UID to UserAccount(
                id = AuthConfig.DEMO_ADMIN_UID,
                userId = AuthConfig.DEMO_ADMIN_UID,
                email = "liongroupdv@gmail.com",
                phoneNumber = "",
                phoneVerified = false,
                countryCode = "+1",
                countryName = "Canada",
                coins = 99999L,
                diamonds = 50000L,
                earningsUsdCents = 50000L,
                role = "mother_admin",
                banned = false,
                welcomeRewardEligible = false,
                registeredAtMillis = existingUserRegMillis,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
        )
    }

    fun initialDemoProfiles(): List<UserPublicProfile> = listOf(
        UserPublicProfile(
            id = AuthConfig.DEMO_HOST_UID,
            userId = AuthConfig.DEMO_HOST_UID,
            partyId = "819812464",
            nickname = "Nehal (Demo)",
            avatarKey = "fox_gold",
            coverKey = "royal_castle",
            countryCode = "+880",
            countryName = "Bangladesh",
            countryFlag = "🇧🇩",
            gender = "male",
            age = 24,
            bio = "Welcome to Party Stay! Explore live voice rooms, country sorting, gifts & rankings.",
            wealthLevel = 24,
            charmLevel = 40,
            vipLevel = 3,
            officialBadge = "Verified Host",
            agencyId = "demo_agency_koko",
            agencyName = "MR KOKO",
            familyId = "demo_family_fox",
            familyName = "Royal Fox Clan",
            equippedVehicleId = "veh_phantom_gt",
            equippedFrameId = "frame_royal_gold",
            badges = listOf("Verified Host", "VIP 3 Baron", "Royal Fox"),
            assignedRoles = listOf("Host"),
            followersCount = 114,
            followingCount = 58,
            friendsCount = 52,
            visitorsCount = 140,
            gameScore = 4850L,
            giftReceivedScore = 18400L,
            giftSentScore = 12900L,
            onlineStatus = "online",
            followedUserIds = listOf(
                "demo_user_pakhi",
                "demo_user_mim",
                "demo_user_fatema",
                "demo_user_sadiya",
                "demo_user_lin",
                "demo_user_arjun",
                AuthConfig.DEMO_AGENCY_UID,
                AuthConfig.DEMO_ADMIN_UID
            )
        ),
        UserPublicProfile(
            id = AuthConfig.DEMO_AGENCY_UID,
            userId = AuthConfig.DEMO_AGENCY_UID,
            partyId = "544558867",
            nickname = "Tanim",
            avatarKey = "neon_lounge",
            coverKey = "neon_lounge",
            countryCode = "+880",
            countryName = "Bangladesh",
            countryFlag = "🇧🇩",
            gender = "male",
            age = 27,
            bio = "Official Agency Owner • Recruiting talented voice party hosts!",
            wealthLevel = 88,
            charmLevel = 65,
            vipLevel = 5,
            premiumActive = true,
            officialBadge = "Agency Owner",
            agencyId = "demo_agency_koko",
            agencyName = "MR KOKO",
            familyId = "demo_family_fox",
            familyName = "Royal Fox Clan",
            equippedVehicleId = "veh_nebula_hyper",
            equippedFrameId = "frame_royal_gold",
            badges = listOf("Agency Owner", "VIP 5 Duke"),
            assignedRoles = listOf("Agency"),
            followersCount = 940,
            followingCount = 120,
            friendsCount = 85,
            visitorsCount = 412,
            gameScore = 9240L,
            giftReceivedScore = 76200L,
            giftSentScore = 64500L,
            onlineStatus = "online",
            followedUserIds = listOf(
                AuthConfig.DEMO_HOST_UID,
                "demo_user_pakhi",
                "demo_user_mim",
                "demo_user_fatema",
                "demo_user_sadiya",
                "demo_user_lin",
                "demo_user_arjun"
            )
        ),
        UserPublicProfile(
            id = AuthConfig.DEMO_ADMIN_UID,
            userId = AuthConfig.DEMO_ADMIN_UID,
            partyId = "800000001",
            nickname = "Meet (Admin)",
            avatarKey = "fox_gold",
            coverKey = "royal_castle",
            countryCode = "+1",
            countryName = "Canada",
            countryFlag = "🇨🇦",
            gender = "male",
            age = 29,
            bio = "PARTY STAY Mother Admin & Official Moderator",
            wealthLevel = 250,
            charmLevel = 120,
            vipLevel = 7,
            officialBadge = "PARTY STAY OFFICIAL",
            familyId = "demo_family_fox",
            familyName = "Royal Fox Clan",
            equippedVehicleId = "veh_royal_dragon",
            equippedFrameId = "frame_royal_gold",
            badges = listOf("OFFICIAL", "LV.120 WEALTH", "VIP 7 Emperor"),
            assignedRoles = listOf("Super Admin", "Admin"),
            followersCount = 2397,
            followingCount = 244,
            friendsCount = 200,
            visitorsCount = 890,
            gameScore = 15800L,
            giftReceivedScore = 142000L,
            giftSentScore = 198400L,
            onlineStatus = "online",
            followedUserIds = listOf(
                AuthConfig.DEMO_HOST_UID,
                AuthConfig.DEMO_AGENCY_UID,
                "demo_user_pakhi",
                "demo_user_mim",
                "demo_user_fatema",
                "demo_user_sadiya",
                "demo_user_lin",
                "demo_user_arjun"
            )
        ),
        UserPublicProfile(
            id = "demo_user_pakhi",
            userId = "demo_user_pakhi",
            partyId = "821020850",
            nickname = "Pakhi",
            avatarKey = "fox_gold",
            coverKey = "neon_lounge",
            countryCode = "+880",
            countryName = "Bangladesh",
            countryFlag = "🇧🇩",
            gender = "female",
            age = 21,
            bio = "Singing & late-night chill voice parties!",
            wealthLevel = 19,
            charmLevel = 54,
            vipLevel = 2,
            officialBadge = "Verified Host",
            agencyId = "demo_agency_koko",
            agencyName = "MR KOKO",
            familyId = "demo_family_fox",
            familyName = "Royal Fox Clan",
            equippedFrameId = "frame_neon_fox",
            badges = listOf("Verified Host", "Rising Star"),
            assignedRoles = listOf("Seller", "Host"),
            followersCount = 620,
            followingCount = 45,
            friendsCount = 38,
            visitorsCount = 210,
            gameScore = 6120L,
            giftReceivedScore = 94500L,
            giftSentScore = 22100L,
            onlineStatus = "in_room"
        ),
        UserPublicProfile(
            id = "demo_user_mim",
            userId = "demo_user_mim",
            partyId = "820155074",
            nickname = "Mim",
            avatarKey = "neon_lounge",
            coverKey = "royal_castle",
            countryCode = "+880",
            countryName = "Bangladesh",
            countryFlag = "🇧🇩",
            gender = "female",
            age = 22,
            bio = "Tap mic seat #2 and say hello!",
            wealthLevel = 14,
            charmLevel = 48,
            vipLevel = 1,
            officialBadge = "Verified Host",
            familyId = "demo_family_star",
            familyName = "Starlight Guild",
            equippedFrameId = "frame_neon_fox",
            badges = listOf("Verified Host"),
            assignedRoles = listOf("Host"),
            followersCount = 410,
            followingCount = 92,
            friendsCount = 64,
            visitorsCount = 175,
            gameScore = 5400L,
            giftReceivedScore = 118900L,
            giftSentScore = 18300L,
            onlineStatus = "in_room"
        ),
        UserPublicProfile(
            id = "demo_user_fatema",
            userId = "demo_user_fatema",
            partyId = "831044221",
            nickname = "Fatema",
            avatarKey = "royal_castle",
            coverKey = "neon_lounge",
            countryCode = "+91",
            countryName = "India",
            countryFlag = "🇮🇳",
            gender = "female",
            age = 23,
            bio = "Bollywood acoustic nights & royal gift drops!",
            wealthLevel = 62,
            charmLevel = 78,
            vipLevel = 5,
            premiumActive = true,
            officialBadge = "Agency Owner",
            agencyId = "demo_agency_royal",
            agencyName = "Golden Crown Media",
            familyId = "demo_family_star",
            familyName = "Starlight Guild",
            equippedVehicleId = "veh_cyber_moto",
            equippedFrameId = "frame_royal_gold",
            badges = listOf("Agency Owner", "VIP 5 Duke"),
            assignedRoles = listOf("Agency", "Host"),
            followersCount = 815,
            followingCount = 140,
            friendsCount = 95,
            visitorsCount = 310,
            gameScore = 11350L,
            giftReceivedScore = 88400L,
            giftSentScore = 71900L,
            onlineStatus = "online"
        ),
        UserPublicProfile(
            id = "demo_user_sadiya",
            userId = "demo_user_sadiya",
            partyId = "845990118",
            nickname = "Sadiya",
            avatarKey = "fox_gold",
            coverKey = "royal_castle",
            countryCode = "+92",
            countryName = "Pakistan",
            countryFlag = "🇵🇰",
            gender = "female",
            age = 22,
            bio = "Lahore late-night voice lounge & Ludo champions!",
            wealthLevel = 45,
            charmLevel = 63,
            vipLevel = 4,
            officialBadge = "Verified Host",
            familyId = "demo_family_star",
            familyName = "Starlight Guild",
            equippedFrameId = "frame_neon_fox",
            badges = listOf("Verified Host", "Ludo Star"),
            assignedRoles = listOf("Manager", "Host"),
            followersCount = 730,
            followingCount = 88,
            friendsCount = 61,
            visitorsCount = 265,
            gameScore = 13200L,
            giftReceivedScore = 69800L,
            giftSentScore = 34500L,
            onlineStatus = "in_room"
        ),
        UserPublicProfile(
            id = "demo_user_lin",
            userId = "demo_user_lin",
            partyId = "860112233",
            nickname = "Party Stay CN",
            avatarKey = "fox_gold",
            coverKey = "neon_lounge",
            countryCode = "+86",
            countryName = "China",
            countryFlag = "🇨🇳",
            gender = "male",
            age = 26,
            bio = "Official Royal Fox Carnival Host!",
            wealthLevel = 95,
            charmLevel = 84,
            vipLevel = 6,
            premiumActive = true,
            officialBadge = "Official Host",
            agencyId = "demo_agency_dragon",
            agencyName = "Dragon Pulse Agency",
            familyId = "demo_family_fox",
            familyName = "Royal Fox Clan",
            equippedFrameId = "frame_royal_gold",
            badges = listOf("Official Host", "VIP 6 Prince"),
            assignedRoles = listOf("Agency", "BD"),
            followersCount = 1420,
            followingCount = 110,
            friendsCount = 132,
            visitorsCount = 530,
            gameScore = 10400L,
            giftReceivedScore = 165000L,
            giftSentScore = 112000L,
            onlineStatus = "in_room"
        ),
        UserPublicProfile(
            id = "demo_user_arjun",
            userId = "demo_user_arjun",
            partyId = "877001945",
            nickname = "Aarav NP",
            avatarKey = "royal_castle",
            coverKey = "royal_castle",
            countryCode = "+977",
            countryName = "Nepal",
            countryFlag = "🇳🇵",
            gender = "male",
            age = 24,
            bio = "Himalayan chill room • Music & Carrom battles!",
            wealthLevel = 32,
            charmLevel = 29,
            vipLevel = 2,
            officialBadge = "Verified Host",
            equippedFrameId = "frame_neon_fox",
            badges = listOf("Verified Host"),
            assignedRoles = emptyList(),
            followersCount = 340,
            followingCount = 76,
            friendsCount = 49,
            visitorsCount = 130,
            gameScore = 8190L,
            giftReceivedScore = 41200L,
            giftSentScore = 27800L,
            onlineStatus = "online"
        ),
        // Verified Offline Seller Profiles for Direct In-App Chat
        UserPublicProfile(
            id = "seller_uid_rahim",
            userId = "seller_uid_rahim",
            partyId = "10045872",
            nickname = "Rahim Khan (Official Agent)",
            avatarKey = "fox_gold",
            countryCode = "+880",
            countryName = "Bangladesh",
            countryFlag = "🇧🇩",
            bio = "Official Party Stay Diamond Agent • Fast & verified BDT/USDT desk.",
            wealthLevel = 72,
            charmLevel = 45,
            vipLevel = 5,
            officialBadge = "Top VIP Seller",
            assignedRoles = listOf("Seller"),
            onlineStatus = "online"
        ),
        UserPublicProfile(
            id = "seller_uid_sadia",
            userId = "seller_uid_sadia",
            partyId = "10036247",
            nickname = "Sadia Akter (Diamond & Cash)",
            avatarKey = "neon_lounge",
            countryCode = "+880",
            countryName = "Bangladesh",
            countryFlag = "🇧🇩",
            gender = "female",
            bio = "24/7 Fast Express Official Diamond Seller in Bangladesh.",
            wealthLevel = 58,
            charmLevel = 62,
            vipLevel = 4,
            officialBadge = "Fast Express",
            assignedRoles = listOf("Seller"),
            onlineStatus = "online"
        ),
        UserPublicProfile(
            id = "seller_uid_karim",
            userId = "seller_uid_karim",
            partyId = "10052188",
            nickname = "Md. Karim (Stay Live Agent)",
            avatarKey = "royal_castle",
            countryCode = "+880",
            countryName = "Bangladesh",
            countryFlag = "🇧🇩",
            bio = "Verified Merchant for Official Party Stay Diamond packages.",
            wealthLevel = 44,
            charmLevel = 32,
            vipLevel = 3,
            officialBadge = "Verified Merchant",
            assignedRoles = listOf("Seller"),
            onlineStatus = "online"
        ),
        UserPublicProfile(
            id = "seller_uid_tariq",
            userId = "seller_uid_tariq",
            partyId = "10068912",
            nickname = "Tariq Hasan (VIP Desk)",
            avatarKey = "fox_gold",
            countryCode = "+880",
            countryName = "Bangladesh",
            countryFlag = "🇧🇩",
            bio = "VIP Diamond Desk & Official Agency Support.",
            wealthLevel = 39,
            charmLevel = 28,
            vipLevel = 2,
            officialBadge = "Verified Merchant",
            assignedRoles = listOf("Seller"),
            onlineStatus = "online"
        ),
        UserPublicProfile(
            id = "seller_uid_nusrat",
            userId = "seller_uid_nusrat",
            partyId = "10073105",
            nickname = "Nusrat Jahan (Night Desk)",
            avatarKey = "neon_lounge",
            countryCode = "+880",
            countryName = "Bangladesh",
            countryFlag = "🇧🇩",
            gender = "female",
            bio = "Dhaka Diamond Seller • Night shift verified agent.",
            wealthLevel = 34,
            charmLevel = 31,
            vipLevel = 2,
            officialBadge = "Verified Merchant",
            assignedRoles = listOf("Seller"),
            onlineStatus = "offline"
        ),
        UserPublicProfile(
            id = "seller_uid_aarav_in",
            userId = "seller_uid_aarav_in",
            partyId = "20014510",
            nickname = "Aarav Sharma (Mumbai Desk)",
            avatarKey = "royal_castle",
            countryCode = "+91",
            countryName = "India",
            countryFlag = "🇮🇳",
            bio = "Official India Diamond Seller • Instant UPI & WhatsApp support.",
            wealthLevel = 65,
            charmLevel = 41,
            vipLevel = 4,
            officialBadge = "Top VIP Seller",
            assignedRoles = listOf("Seller"),
            onlineStatus = "online"
        ),
        UserPublicProfile(
            id = "seller_uid_zainab_pk",
            userId = "seller_uid_zainab_pk",
            partyId = "30028490",
            nickname = "Zainab Raza (Lahore Desk)",
            avatarKey = "neon_lounge",
            countryCode = "+92",
            countryName = "Pakistan",
            countryFlag = "🇵🇰",
            gender = "female",
            bio = "Official Pakistan Fast Express Diamond Seller.",
            wealthLevel = 54,
            charmLevel = 49,
            vipLevel = 4,
            officialBadge = "Fast Express",
            assignedRoles = listOf("Seller"),
            onlineStatus = "online"
        )
    )

    fun initialDemoRooms(): List<VoiceRoom> = listOf(
        VoiceRoom(
            id = "demo_room_tanim",
            roomCode = "544558867",
            ownerId = AuthConfig.DEMO_AGENCY_UID,
            ownerName = "Tanim",
            ownerAvatarKey = "neon_lounge",
            title = "Dhaka Royal Fox Lounge",
            announcement = "Welcome to Party Stay ❤️\nBe respectful and enjoy the voice chat!",
            category = "Party",
            countryCode = "+880",
            countryName = "Bangladesh",
            countryFlag = "🇧🇩",
            roomLevel = 180,
            heatScore = 8500L,
            backgroundTheme = "royal_castle",
            seatCount = 40,
            passwordProtected = false,
            onlineCount = 128,
            active = true,
            discoverable = true,
            coHostIds = listOf(AuthConfig.DEMO_HOST_UID),
            adminIds = listOf(AuthConfig.DEMO_HOST_UID),
            adminCanEditInfo = true
        ),
        VoiceRoom(
            id = "demo_room_royal",
            roomCode = "819812464",
            ownerId = AuthConfig.DEMO_HOST_UID,
            ownerName = "Nehal (Demo)",
            ownerAvatarKey = "fox_gold",
            title = "Royal Fox Castle Party",
            announcement = "Welcome to Party Stay ❤️\nBe respectful and enjoy the voice chat!",
            category = "Official",
            countryCode = "+880",
            countryName = "Bangladesh",
            countryFlag = "🇧🇩",
            roomLevel = 4,
            heatScore = 170600L,
            backgroundTheme = "royal_castle",
            seatCount = 40,
            passwordProtected = false,
            onlineCount = 18,
            active = true,
            discoverable = true,
            coHostIds = listOf("demo_user_sadiya"),
            adminIds = listOf("demo_user_sadiya"),
            adminCanEditInfo = false
        ),
        VoiceRoom(
            id = "demo_room_music",
            roomCode = "821020850",
            ownerId = "demo_user_pakhi",
            ownerName = "Pakhi",
            ownerAvatarKey = "fox_gold",
            title = "Midnight Acoustic & Vibe",
            announcement = "Welcome to Party Stay ❤️\nBe respectful and enjoy the voice chat!",
            category = "Music",
            countryCode = "+880",
            countryName = "Bangladesh",
            countryFlag = "🇧🇩",
            roomLevel = 3,
            heatScore = 107700L,
            backgroundTheme = "neon_lounge",
            seatCount = 40,
            passwordProtected = false,
            onlineCount = 14,
            active = true,
            discoverable = true,
            adminIds = emptyList()
        ),
        VoiceRoom(
            id = "demo_room_china",
            roomCode = "860112233",
            ownerId = "demo_user_lin",
            ownerName = "Party Stay CN",
            ownerAvatarKey = "fox_gold",
            title = "Party Stay Carnival Hub",
            announcement = "Welcome to Party Stay ❤️\nBe respectful and enjoy the voice chat!",
            category = "Party",
            countryCode = "+86",
            countryName = "China",
            countryFlag = "🇨🇳",
            roomLevel = 6,
            heatScore = 245000L,
            backgroundTheme = "neon_lounge",
            seatCount = 40,
            passwordProtected = false,
            onlineCount = 34,
            active = true,
            discoverable = true,
            adminIds = listOf("demo_user_sadiya")
        ),
        VoiceRoom(
            id = "demo_room_india",
            roomCode = "831044221",
            ownerId = "demo_user_fatema",
            ownerName = "Fatema",
            ownerAvatarKey = "royal_castle",
            title = "Mumbai Golden Mehfil",
            announcement = "Welcome to Party Stay ❤️\nBe respectful and enjoy the voice chat!",
            category = "Music",
            countryCode = "+91",
            countryName = "India",
            countryFlag = "🇮🇳",
            roomLevel = 4,
            heatScore = 152800L,
            backgroundTheme = "royal_castle",
            seatCount = 40,
            passwordProtected = false,
            onlineCount = 21,
            active = true,
            discoverable = true,
            adminIds = emptyList()
        ),
        VoiceRoom(
            id = "demo_room_pakistan",
            roomCode = "845990118",
            ownerId = "demo_user_sadiya",
            ownerName = "Sadiya",
            ownerAvatarKey = "fox_gold",
            title = "Lahore Starlight Beats",
            announcement = "Welcome to Party Stay ❤️\nBe respectful and enjoy the voice chat!",
            category = "Gaming",
            countryCode = "+92",
            countryName = "Pakistan",
            countryFlag = "🇵🇰",
            roomLevel = 4,
            heatScore = 136400L,
            backgroundTheme = "starlight",
            seatCount = 40,
            passwordProtected = false,
            onlineCount = 19,
            active = true,
            discoverable = true,
            adminIds = emptyList()
        ),
        VoiceRoom(
            id = "demo_room_nepal",
            roomCode = "877001945",
            ownerId = "demo_user_arjun",
            ownerName = "Aarav NP",
            ownerAvatarKey = "royal_castle",
            title = "Kathmandu Sky Lounge",
            announcement = "Welcome to Party Stay ❤️\nBe respectful and enjoy the voice chat!",
            category = "Dating",
            countryCode = "+977",
            countryName = "Nepal",
            countryFlag = "🇳🇵",
            roomLevel = 3,
            heatScore = 88500L,
            backgroundTheme = "starlight",
            seatCount = 40,
            passwordProtected = false,
            onlineCount = 11,
            active = true,
            discoverable = true,
            adminIds = emptyList()
        )
    )

    fun initialDemoSeats(): Map<String, List<RoomSeat>> {
        val rooms = initialDemoRooms()
        val profilesByUid = initialDemoProfiles().associateBy { it.userId }
        return rooms.associate { room ->
            val ownerProf = profilesByUid[room.ownerId]
            val seats = (0..39).map { num ->
                when {
                    num == 0 -> RoomSeat(
                        id = "seat_0",
                        roomId = room.id,
                        seatNumber = 0,
                        occupantUid = room.ownerId,
                        occupantName = room.ownerName,
                        occupantAvatarKey = ownerProf?.avatarKey ?: room.ownerAvatarKey,
                        occupantAvatarUri = ownerProf?.avatarUri.orEmpty(),
                        occupantVipLevel = ownerProf?.vipLevel ?: room.roomLevel,
                        occupantIsPremium = ownerProf?.premiumActive == true,
                        occupantBadge = ownerProf?.officialBadge ?: "Owner",
                        occupantFrameId = ownerProf?.equippedFrameId ?: "frame_royal_gold",
                        occupantCountryFlag = ownerProf?.countryFlag ?: room.countryFlag,
                        speaking = true,
                        hostUid = room.ownerId
                    )
                    room.id == "demo_room_royal" && num == 1 -> RoomSeat(
                        id = "seat_1",
                        roomId = room.id,
                        seatNumber = 1,
                        occupantUid = "demo_user_sadiya",
                        occupantName = "Sadiya",
                        occupantAvatarKey = "fox_gold",
                        occupantVipLevel = 4,
                        occupantIsPremium = false,
                        occupantBadge = "Verified Host",
                        occupantFrameId = "frame_neon_fox",
                        occupantCountryFlag = "🇵🇰",
                        hostUid = room.ownerId
                    )
                    room.id == "demo_room_royal" && num == 2 -> RoomSeat(
                        id = "seat_2",
                        roomId = room.id,
                        seatNumber = 2,
                        occupantUid = "demo_user_fatema",
                        occupantName = "Fatema",
                        occupantAvatarKey = "royal_castle",
                        occupantVipLevel = 5,
                        occupantIsPremium = true,
                        occupantBadge = "Agency Owner",
                        occupantFrameId = "frame_royal_gold",
                        occupantCountryFlag = "🇮🇳",
                        hostUid = room.ownerId
                    )
                    room.id == "demo_room_royal" && num == 3 -> RoomSeat(
                        id = "seat_3",
                        roomId = room.id,
                        seatNumber = 3,
                        occupantUid = "demo_user_pakhi",
                        occupantName = "Pakhi",
                        occupantAvatarKey = "fox_gold",
                        occupantVipLevel = 2,
                        occupantIsPremium = false,
                        occupantBadge = "Verified Host",
                        occupantFrameId = "frame_neon_fox",
                        occupantCountryFlag = "🇧🇩",
                        muted = true,
                        hostUid = room.ownerId
                    )
                    else -> RoomSeat(
                        id = "seat_$num",
                        roomId = room.id,
                        seatNumber = num,
                        hostUid = room.ownerId
                    )
                }
            }
            room.id to seats
        }
    }

    fun initialDemoRoomMessages(): Map<String, List<RoomMessage>> = mapOf(
        "demo_room_tanim" to listOf(
            RoomMessage(id = "mt1", roomId = "demo_room_tanim", senderUid = "system", senderName = "Party Stay", text = "Welcome to Dhaka Royal Fox Lounge!", type = "system"),
            RoomMessage(id = "mt2", roomId = "demo_room_tanim", senderUid = AuthConfig.DEMO_AGENCY_UID, senderName = "Tanim", senderVipLevel = 5, text = "Bangladesh room is live! Jump on mic anytime.", type = "chat")
        ),
        "demo_room_royal" to listOf(
            RoomMessage(id = "m1", roomId = "demo_room_royal", senderUid = "system", senderName = "Party Stay", text = "Welcome to Royal Fox Castle Party!", type = "system"),
            RoomMessage(id = "m2", roomId = "demo_room_royal", senderUid = "demo_user_fatema", senderName = "Fatema", senderVipLevel = 5, text = "Hey everyone! Tap an empty + seat to join us on mic.", type = "chat"),
            RoomMessage(id = "m3", roomId = "demo_room_royal", senderUid = "demo_user_pakhi", senderName = "Pakhi", senderVipLevel = 2, text = "sent 7 x Red Rose to Mim", type = "gift", giftId = "gift_red_rose", giftName = "Red Rose", giftCount = 7)
        ),
        "demo_room_music" to listOf(
            RoomMessage(id = "m4", roomId = "demo_room_music", senderUid = "system", senderName = "Party Stay", text = "Pakhi started an acoustic music lounge.", type = "system")
        ),
        "demo_room_china" to listOf(
            RoomMessage(id = "mc1", roomId = "demo_room_china", senderUid = "system", senderName = "Party Stay", text = "Official Carnival Hub is open for all countries!", type = "system")
        ),
        "demo_room_india" to listOf(
            RoomMessage(id = "mi1", roomId = "demo_room_india", senderUid = "system", senderName = "Party Stay", text = "Fatema opened Mumbai Golden Mehfil!", type = "system")
        ),
        "demo_room_pakistan" to listOf(
            RoomMessage(id = "mp1", roomId = "demo_room_pakistan", senderUid = "system", senderName = "Party Stay", text = "Sadiya opened Lahore Starlight Beats!", type = "system")
        ),
        "demo_room_nepal" to listOf(
            RoomMessage(id = "mn1", roomId = "demo_room_nepal", senderUid = "system", senderName = "Party Stay", text = "Aarav NP opened Kathmandu Sky Lounge!", type = "system")
        )
    )

    fun initialDemoParticipants(): Map<String, List<RoomParticipant>> {
        val list = listOf(
            RoomParticipant(id = "demo_user_mim", roomId = "demo_room_royal", uid = "demo_user_mim", displayName = "Mim", partyId = "820155074", avatarKey = "neon_lounge", countryFlag = "🇧🇩", vipLevel = 1, verifiedHost = true),
            RoomParticipant(id = "demo_user_fatema", roomId = "demo_room_royal", uid = "demo_user_fatema", displayName = "Fatema", partyId = "831044221", avatarKey = "royal_castle", countryFlag = "🇮🇳", vipLevel = 5, verifiedHost = true),
            RoomParticipant(id = "demo_user_pakhi", roomId = "demo_room_royal", uid = "demo_user_pakhi", displayName = "Pakhi", partyId = "821020850", avatarKey = "fox_gold", countryFlag = "🇧🇩", vipLevel = 2, verifiedHost = true)
        )
        return mapOf(
            "demo_room_tanim" to listOf(
                RoomParticipant(id = AuthConfig.DEMO_AGENCY_UID, roomId = "demo_room_tanim", uid = AuthConfig.DEMO_AGENCY_UID, displayName = "Tanim", partyId = "544558867", avatarKey = "neon_lounge", countryFlag = "🇧🇩", vipLevel = 5, verifiedHost = true)
            ),
            "demo_room_royal" to list,
            "demo_room_music" to listOf(list[2]),
            "demo_room_china" to listOf(
                RoomParticipant(id = "demo_user_lin", roomId = "demo_room_china", uid = "demo_user_lin", displayName = "Party Stay CN", partyId = "860112233", avatarKey = "fox_gold", countryFlag = "🇨🇳", vipLevel = 6, verifiedHost = true)
            ),
            "demo_room_india" to listOf(list[1]),
            "demo_room_pakistan" to listOf(
                RoomParticipant(id = "demo_user_sadiya", roomId = "demo_room_pakistan", uid = "demo_user_sadiya", displayName = "Sadiya", partyId = "845990118", avatarKey = "fox_gold", countryFlag = "🇵🇰", vipLevel = 4, verifiedHost = true)
            ),
            "demo_room_nepal" to listOf(
                RoomParticipant(id = "demo_user_arjun", roomId = "demo_room_nepal", uid = "demo_user_arjun", displayName = "Aarav NP", partyId = "877001945", avatarKey = "royal_castle", countryFlag = "🇳🇵", vipLevel = 2, verifiedHost = true)
            )
        )
    }

    fun initialCatalog(): List<StoreCatalogItem> = PartyStayCatalogDefaults.officialStarterCatalog

    fun initialInventory(uid: String): List<InventoryItem> = listOf(
        InventoryItem(id = "gift_red_rose", itemId = "gift_red_rose", userId = uid, category = "gift", name = "Red Rose", iconKey = "rose", quantity = 5),
        InventoryItem(id = "veh_phantom_gt", itemId = "veh_phantom_gt", userId = uid, category = "vehicle", name = "Phantom Gold GT", iconKey = "car_gold", quantity = 1, equipped = true),
        InventoryItem(id = "veh_nebula_hyper", itemId = "veh_nebula_hyper", userId = uid, category = "vehicle", name = "Nebula Hypercar", iconKey = "car_purple", quantity = 1, equipped = false),
        InventoryItem(id = "veh_cyber_moto", itemId = "veh_cyber_moto", userId = uid, category = "vehicle", name = "Vortex Superbike", iconKey = "moto_neon", quantity = 1, equipped = false),
        InventoryItem(id = "veh_royal_dragon", itemId = "veh_royal_dragon", userId = uid, category = "vehicle", name = "Azure Cyclone GT", iconKey = "jet_gold", quantity = 1, equipped = false),
        InventoryItem(id = "frame_royal_gold", itemId = "frame_royal_gold", userId = uid, category = "frame", name = "Royal Gold Halo", iconKey = "frame_gold", quantity = 1, equipped = true),
        InventoryItem(id = "badge_verified_host", itemId = "badge_verified_host", userId = uid, category = "badge", name = "Verified Host Crest", iconKey = "badge_host", quantity = 1, equipped = true),
        InventoryItem(id = "badge_glory_star", itemId = "badge_glory_star", userId = uid, category = "badge", name = "Glory Star Crest", iconKey = "badge_star", quantity = 1, equipped = false)
    )

    fun initialFamilies(): List<Family> = listOf(
        Family(
            id = "demo_family_fox",
            name = "Royal Fox Clan",
            tagline = "United Voices • Crowned in Glory",
            leaderUid = AuthConfig.DEMO_ADMIN_UID,
            leaderName = "Meet",
            level = 9,
            totalGlory = 458900L,
            memberCount = 48
        ),
        Family(
            id = "demo_family_star",
            name = "Starlight Guild",
            tagline = "Music, Friends & Nightly Voice Parties",
            leaderUid = "demo_user_fatema",
            leaderName = "Fatema",
            level = 7,
            totalGlory = 294500L,
            memberCount = 34
        )
    )

    fun initialFamilyMembers(): Map<String, List<FamilyMember>> = mapOf(
        "demo_family_fox" to listOf(
            FamilyMember(id = AuthConfig.DEMO_ADMIN_UID, familyId = "demo_family_fox", userId = AuthConfig.DEMO_ADMIN_UID, displayName = "Meet", partyId = "800000001", role = "leader", contributionPoints = 185000L),
            FamilyMember(id = AuthConfig.DEMO_HOST_UID, familyId = "demo_family_fox", userId = AuthConfig.DEMO_HOST_UID, displayName = "Nehal (Demo)", partyId = "819812464", role = "elder", contributionPoints = 96400L),
            FamilyMember(id = "demo_user_pakhi", familyId = "demo_family_fox", userId = "demo_user_pakhi", displayName = "Pakhi", partyId = "821020850", role = "member", contributionPoints = 62100L)
        ),
        "demo_family_star" to listOf(
            FamilyMember(id = "demo_user_fatema", familyId = "demo_family_star", userId = "demo_user_fatema", displayName = "Fatema", partyId = "831044221", role = "leader", contributionPoints = 142000L),
            FamilyMember(id = "demo_user_mim", familyId = "demo_family_star", userId = "demo_user_mim", displayName = "Mim", partyId = "820155074", role = "member", contributionPoints = 88500L)
        )
    )

    fun initialAgencies(nowMillis: Long = System.currentTimeMillis()): List<Agency> = listOf(
        Agency(
            id = "demo_agency_koko",
            name = "PARTY STAY AGENCY",
            ownerUid = AuthConfig.DEMO_AGENCY_UID,
            ownerName = "Tanim",
            agencyCode = "544558867",
            countryFlag = "🇧🇩",
            avatarKey = "fox_gold",
            ownerContact = "+880 1711-544558 • @tanim_koko",
            registeredAtMillis = nowMillis - 90L * 86_400_000L,
            verificationStatus = "verified",
            hostCount = 3,
            subAgencyCount = 3,
            totalBonusCoins = 357314L,
            hostCommissionRate = 4,
            inviteCommissionRate = 4,
            monthlyGlory = 1209438L,
            availableBalanceUsdCents = 14890L,
            totalCommissionEarnedUsdCents = 24500L,
            verified = true
        ),
        Agency(
            id = "demo_agency_dragon",
            name = "Dragon Pulse Agency",
            ownerUid = "demo_user_lin",
            ownerName = "Party Stay CN",
            agencyCode = "860112233",
            countryFlag = "🇨🇳",
            avatarKey = "fox_gold",
            ownerContact = "+86 138-0011-2233",
            registeredAtMillis = nowMillis - 120L * 86_400_000L,
            verificationStatus = "verified",
            hostCount = 1,
            subAgencyCount = 4,
            totalBonusCoins = 421900L,
            hostCommissionRate = 4,
            inviteCommissionRate = 4,
            monthlyGlory = 1485200L,
            availableBalanceUsdCents = 31200L,
            totalCommissionEarnedUsdCents = 58900L,
            verified = true
        ),
        Agency(
            id = "demo_agency_royal",
            name = "Golden Crown Media",
            ownerUid = "demo_user_fatema",
            ownerName = "Fatema",
            agencyCode = "778899110",
            countryFlag = "🇮🇳",
            avatarKey = "royal_castle",
            ownerContact = "+91 98200-77889",
            registeredAtMillis = nowMillis - 60L * 86_400_000L,
            verificationStatus = "verified",
            hostCount = 1,
            subAgencyCount = 1,
            totalBonusCoins = 148200L,
            hostCommissionRate = 4,
            inviteCommissionRate = 4,
            monthlyGlory = 640200L,
            availableBalanceUsdCents = 8250L,
            totalCommissionEarnedUsdCents = 16400L,
            verified = true
        )
    )

    fun initialAgencyHosts(): Map<String, List<AgencyHost>> = mapOf(
        "demo_agency_koko" to listOf(
            AgencyHost(
                id = AuthConfig.DEMO_HOST_UID,
                agencyId = "demo_agency_koko",
                userId = AuthConfig.DEMO_HOST_UID,
                displayName = "Nehal (Demo)",
                partyId = "819812464",
                avatarKey = "fox_gold",
                hostLevel = 6,
                earnedCoins = 28675L,
                liveHours = 48,
                monthlyTargetCoins = 30_000L,
                online = true,
                status = "active",
                active = true
            ),
            AgencyHost(
                id = "demo_user_pakhi",
                agencyId = "demo_agency_koko",
                userId = "demo_user_pakhi",
                displayName = "Pakhi",
                partyId = "821020850",
                avatarKey = "fox_gold",
                hostLevel = 5,
                earnedCoins = 14420L,
                liveHours = 36,
                monthlyTargetCoins = 20_000L,
                online = true,
                status = "active",
                active = true
            ),
            AgencyHost(
                id = "demo_user_mim",
                agencyId = "demo_agency_koko",
                userId = "demo_user_mim",
                displayName = "Mim",
                partyId = "820155074",
                avatarKey = "neon_lounge",
                hostLevel = 4,
                earnedCoins = 8950L,
                liveHours = 21,
                monthlyTargetCoins = 15_000L,
                online = false,
                status = "active",
                active = true
            )
        ),
        "demo_agency_dragon" to listOf(
            AgencyHost(
                id = "demo_user_lin",
                agencyId = "demo_agency_dragon",
                userId = "demo_user_lin",
                displayName = "Party Stay CN",
                partyId = "860112233",
                avatarKey = "fox_gold",
                hostLevel = 9,
                earnedCoins = 58400L,
                liveHours = 74,
                monthlyTargetCoins = 50_000L,
                online = true,
                status = "active",
                active = true
            )
        ),
        "demo_agency_royal" to listOf(
            AgencyHost(
                id = "demo_user_fatema",
                agencyId = "demo_agency_royal",
                userId = "demo_user_fatema",
                displayName = "Fatema",
                partyId = "831044221",
                avatarKey = "royal_castle",
                hostLevel = 8,
                earnedCoins = 22400L,
                liveHours = 42,
                monthlyTargetCoins = 25_000L,
                online = true,
                status = "active",
                active = true
            )
        )
    )

    fun initialAgencyInvitations(nowMillis: Long = System.currentTimeMillis()): List<AgencyInvitation> = listOf(
        AgencyInvitation(
            id = "demo_invite_1",
            agencyId = "demo_agency_koko",
            agencyName = "PARTY STAY AGENCY",
            agencyCode = "544558867",
            invitedByUid = AuthConfig.DEMO_AGENCY_UID,
            targetUid = "demo_user_sadiya",
            targetPartyId = "845990118",
            targetName = "Sadiya",
            targetAvatarKey = "fox_gold",
            note = "Join our verified nightly PK & audio lounge team!",
            status = "pending",
            createdAtMillis = nowMillis - 3_600_000L,
            updatedAtMillis = nowMillis - 3_600_000L
        ),
        AgencyInvitation(
            id = "demo_invite_2",
            agencyId = "demo_agency_koko",
            agencyName = "PARTY STAY AGENCY",
            agencyCode = "544558867",
            invitedByUid = AuthConfig.DEMO_AGENCY_UID,
            targetUid = "demo_user_pakhi",
            targetPartyId = "821020850",
            targetName = "Pakhi",
            targetAvatarKey = "fox_gold",
            note = "Welcome aboard as a Top Voice Host",
            status = "accepted",
            createdAtMillis = nowMillis - 7L * 86_400_000L,
            updatedAtMillis = nowMillis - 6L * 86_400_000L
        )
    )

    fun initialAgencyHostRequests(nowMillis: Long = System.currentTimeMillis()): List<AgencyHostRequest> = listOf(
        AgencyHostRequest(
            id = "demo_hreq_1",
            agencyId = "demo_agency_koko",
            agencyName = "PARTY STAY AGENCY",
            applicantUid = "demo_user_arjun",
            applicantName = "Aarav NP",
            applicantPartyId = "877001945",
            applicantAvatarKey = "royal_castle",
            applicantLevel = 4,
            message = "Acoustic music room host — 25 hrs/week available.",
            status = "pending",
            createdAtMillis = nowMillis - 7_200_000L,
            updatedAtMillis = nowMillis - 7_200_000L
        ),
        AgencyHostRequest(
            id = "demo_hreq_2",
            agencyId = "demo_agency_koko",
            agencyName = "PARTY STAY AGENCY",
            applicantUid = "demo_user_guest",
            applicantName = "Guest Star",
            applicantPartyId = "899112200",
            applicantAvatarKey = "neon_lounge",
            applicantLevel = 3,
            message = "Applying for evening party host roster.",
            status = "pending",
            createdAtMillis = nowMillis - 5_400_000L,
            updatedAtMillis = nowMillis - 5_400_000L
        )
    )

    fun initialAgencyWithdrawals(nowMillis: Long = System.currentTimeMillis()): List<AgencyWithdrawalRequest> = listOf(
        AgencyWithdrawalRequest(
            id = "demo_awd_host_1",
            agencyId = "demo_agency_koko",
            agencyName = "PARTY STAY AGENCY",
            requesterUid = AuthConfig.DEMO_HOST_UID,
            requesterName = "Nehal (Demo)",
            requesterPartyId = "819812464",
            requestScope = "host_payout",
            amountUsdCents = 3200L,
            payoutMethod = "bKash",
            payoutDestination = "+8801711882233",
            note = "Monthly host diamond payout",
            status = "pending",
            createdAtMillis = nowMillis - 10_800_000L,
            updatedAtMillis = nowMillis - 10_800_000L
        ),
        AgencyWithdrawalRequest(
            id = "demo_awd_host_2",
            agencyId = "demo_agency_koko",
            agencyName = "PARTY STAY AGENCY",
            requesterUid = "demo_user_pakhi",
            requesterName = "Pakhi",
            requesterPartyId = "821020850",
            requestScope = "host_payout",
            amountUsdCents = 1500L,
            payoutMethod = "Nagad",
            payoutDestination = "+8801811220099",
            note = "Weekly bonus payout",
            status = "pending",
            createdAtMillis = nowMillis - 14_400_000L,
            updatedAtMillis = nowMillis - 14_400_000L
        ),
        AgencyWithdrawalRequest(
            id = "demo_awd_owner_1",
            agencyId = "demo_agency_koko",
            agencyName = "PARTY STAY AGENCY",
            requesterUid = AuthConfig.DEMO_AGENCY_UID,
            requesterName = "Tanim",
            requesterPartyId = "544558867",
            requestScope = "agency_owner_usd",
            amountUsdCents = 5000L,
            payoutMethod = "USDT (TRC20)",
            payoutDestination = "TXyZ9...PartyAgency",
            note = "November agency settlement",
            status = "approved",
            reviewedByUid = AuthConfig.DEMO_ADMIN_UID,
            createdAtMillis = nowMillis - 5L * 86_400_000L,
            updatedAtMillis = nowMillis - 4L * 86_400_000L
        )
    )

    fun initialAgencyEarnings(nowMillis: Long = System.currentTimeMillis()): List<AgencyEarningsRecord> = listOf(
        AgencyEarningsRecord(
            id = "demo_aearn_1",
            agencyId = "demo_agency_koko",
            sourceHostUid = AuthConfig.DEMO_HOST_UID,
            sourceHostName = "Nehal (Demo)",
            sourceHostPartyId = "819812464",
            periodLabel = "Current Cycle",
            commissionPctApplied = 8,
            amountUsdCents = 2667L,
            note = "8% agency commission on 28,675 earned coins",
            createdAtMillis = nowMillis - 86_400_000L
        ),
        AgencyEarningsRecord(
            id = "demo_aearn_2",
            agencyId = "demo_agency_koko",
            sourceHostUid = "demo_user_pakhi",
            sourceHostName = "Pakhi",
            sourceHostPartyId = "821020850",
            periodLabel = "Current Cycle",
            commissionPctApplied = 6,
            amountUsdCents = 1006L,
            note = "6% agency commission on 14,420 earned coins",
            createdAtMillis = nowMillis - 2L * 86_400_000L
        ),
        AgencyEarningsRecord(
            id = "demo_aearn_3",
            agencyId = "demo_agency_koko",
            sourceHostUid = "demo_user_mim",
            sourceHostName = "Mim",
            sourceHostPartyId = "820155074",
            periodLabel = "Previous Settlement",
            commissionPctApplied = 4,
            amountUsdCents = 416L,
            note = "4% agency commission on 8,950 earned coins",
            createdAtMillis = nowMillis - 10L * 86_400_000L
        )
    )

    fun initialAgencyTransfers(nowMillis: Long = System.currentTimeMillis()): List<AgencyHostTransfer> = listOf(
        AgencyHostTransfer(
            id = "demo_xfr_1",
            hostUid = "demo_user_mim",
            hostName = "Mim",
            hostPartyId = "820155074",
            fromAgencyId = "demo_agency_koko",
            fromAgencyName = "PARTY STAY AGENCY",
            toAgencyId = "demo_agency_royal",
            toAgencyName = "Golden Crown Media",
            toAgencyCode = "778899110",
            requestedByUid = AuthConfig.DEMO_AGENCY_UID,
            reason = "Relocating to India/Regional weekend rotation",
            status = "pending",
            createdAtMillis = nowMillis - 24L * 3_600_000L,
            updatedAtMillis = nowMillis - 24L * 3_600_000L
        )
    )

    fun initialAgencyNotices(nowMillis: Long = System.currentTimeMillis()): List<AgencyNotice> = listOf(
        AgencyNotice(
            id = "demo_notice_koko_1",
            agencyId = "demo_agency_koko",
            authorUid = AuthConfig.DEMO_AGENCY_UID,
            authorName = "Tanim",
            title = "Weekly PK Glory Push — 8PM BST",
            content = "All PARTY STAY AGENCY hosts please join Lounge 1 by 8:00 PM for double Glory points and monthly bonus qualification.",
            pinned = true,
            createdAtMillis = nowMillis - 48L * 3_600_000L,
            updatedAtMillis = nowMillis - 48L * 3_600_000L
        ),
        AgencyNotice(
            id = "demo_notice_koko_2",
            agencyId = "demo_agency_koko",
            authorUid = AuthConfig.DEMO_AGENCY_UID,
            authorName = "Tanim",
            title = "December Payout Schedule",
            content = "Submit host withdrawal requests before Thursday 11:59 PM for same-week processing.",
            pinned = false,
            createdAtMillis = nowMillis - 12L * 3_600_000L,
            updatedAtMillis = nowMillis - 12L * 3_600_000L
        ),
        AgencyNotice(
            id = "demo_notice_dragon_1",
            agencyId = "demo_agency_dragon",
            authorUid = "demo_user_lin",
            authorName = "Party Stay CN",
            title = "Dragon Pulse Private Roster Briefing",
            content = "Confidential Dragon Pulse agency internal briefing — never visible to other agencies.",
            pinned = true,
            createdAtMillis = nowMillis - 18L * 3_600_000L,
            updatedAtMillis = nowMillis - 18L * 3_600_000L
        )
    )

    fun initialTransactions(uid: String): List<WalletTransaction> = listOf(
        WalletTransaction(
            id = "demo_tx_1",
            userId = uid,
            counterpartyUid = "demo_user_pakhi",
            counterpartyName = "Pakhi",
            type = "gift_sent",
            currency = "diamonds",
            amount = 100L,
            note = "Sent Neon Hello to Pakhi",
            participantUids = listOf(uid, "demo_user_pakhi")
        ),
        WalletTransaction(
            id = "demo_tx_2",
            userId = uid,
            counterpartyUid = uid,
            counterpartyName = "Self",
            type = "diamond_exchange",
            currency = "diamonds",
            amount = 860L,
            note = "Exchanged $1.00 earnings to Diamonds",
            participantUids = listOf(uid)
        )
    )

    fun initialVisitors(): List<VisitorRecord> = listOf(
        VisitorRecord(id = "demo_user_pakhi", visitorUid = "demo_user_pakhi", visitorName = "Pakhi", visitorAvatarKey = "fox_gold", visitorVipLevel = 2),
        VisitorRecord(id = "demo_user_mim", visitorUid = "demo_user_mim", visitorName = "Mim", visitorAvatarKey = "neon_lounge", visitorVipLevel = 1),
        VisitorRecord(id = AuthConfig.DEMO_ADMIN_UID, visitorUid = AuthConfig.DEMO_ADMIN_UID, visitorName = "Meet", visitorAvatarKey = "fox_gold", visitorVipLevel = 7)
    )

    fun initialChats(uid: String): Pair<List<PrivateChatThread>, Map<String, List<PrivateChatMessage>>> {
        val chatId = listOf(uid, "demo_user_pakhi").sorted().joinToString("_")
        val thread = PrivateChatThread(
            id = chatId,
            participantUids = listOf(uid, "demo_user_pakhi"),
            participantNames = listOf("Nehal (Demo)", "Pakhi"),
            lastMessage = "Welcome to Party Stay! Come join the voice room!",
            lastSenderUid = "demo_user_pakhi"
        )
        val msgs = listOf(
            PrivateChatMessage(
                id = "demo_pm_1",
                chatId = chatId,
                senderUid = "demo_user_pakhi",
                senderName = "Pakhi",
                text = "Welcome to Party Stay! Come join the voice room!",
                participantUids = listOf(uid, "demo_user_pakhi")
            )
        )
        return listOf(thread) to mapOf(chatId to msgs)
    }

    fun initialFriendRequests(uid: String): List<FriendRequest> = listOf(
        FriendRequest(
            id = "demo_fr_1",
            fromUid = "demo_user_mim",
            toUid = uid,
            fromName = "Mim",
            fromAvatarKey = "neon_lounge",
            status = "pending",
            participantUids = listOf("demo_user_mim", uid)
        )
    )

    fun initialReports(): List<ModerationReport> = listOf(
        ModerationReport(
            id = "demo_rep_1",
            reporterUid = "demo_user_pakhi",
            targetUid = "demo_user_guest",
            targetRoomId = "demo_room_royal",
            reason = "Spam",
            details = "Sample moderation report for Admin review.",
            status = "open"
        )
    )

    fun initialAppConfig(): AppConfig = AppConfig(
        diamondRatePerUsd = 860,
        bdtPerUsdCents = 11765L,
        agencyHostCommissionPct = 4,
        agencyInviteCommissionPct = 4,
        announcementTitle = "Happy to see you here!",
        announcementBody = "Create your own Voice Room, browse countries & climb the Rankings!",
        maintenanceMode = false
    )

    fun initialDiamondPackages(): List<DiamondPackage> = PartyStayCatalogDefaults.defaultDiamondPackages

    fun initialOfflineSellers(nowMillis: Long = System.currentTimeMillis()): List<OfflineSeller> = listOf(
        OfflineSeller(
            id = "seller_rahim",
            linkedUserId = "seller_uid_rahim",
            sellerCode = "10045872",
            fullName = "Rahim Khan (Official Agent)",
            avatarKey = "fox_gold",
            countryName = "Bangladesh",
            countryCode = "BD",
            countryFlag = "🇧🇩",
            whatsappNumber = "+8801711004587",
            badges = listOf("Top VIP Seller"),
            verified = true,
            approvalStatus = "approved",
            active = true,
            online = true,
            createdAtMillis = nowMillis - 500_000L,
            updatedAtMillis = nowMillis - 500_000L
        ),
        OfflineSeller(
            id = "seller_sadia",
            linkedUserId = "seller_uid_sadia",
            sellerCode = "10036247",
            fullName = "Sadia Akter (Diamond & Cash)",
            avatarKey = "neon_lounge",
            countryName = "Bangladesh",
            countryCode = "BD",
            countryFlag = "🇧🇩",
            whatsappNumber = "+8801811003624",
            badges = listOf("Fast Express"),
            verified = true,
            approvalStatus = "approved",
            active = true,
            online = true,
            createdAtMillis = nowMillis - 400_000L,
            updatedAtMillis = nowMillis - 400_000L
        ),
        OfflineSeller(
            id = "seller_karim",
            linkedUserId = "seller_uid_karim",
            sellerCode = "10052188",
            fullName = "Md. Karim (Stay Live Agent)",
            avatarKey = "royal_castle",
            countryName = "Bangladesh",
            countryCode = "BD",
            countryFlag = "🇧🇩",
            whatsappNumber = "+8801911005218",
            badges = listOf("Verified Merchant"),
            verified = true,
            approvalStatus = "approved",
            active = true,
            online = true,
            createdAtMillis = nowMillis - 300_000L,
            updatedAtMillis = nowMillis - 300_000L
        ),
        OfflineSeller(
            id = "seller_tariq",
            linkedUserId = "seller_uid_tariq",
            sellerCode = "10068912",
            fullName = "Tariq Hasan (VIP Desk)",
            avatarKey = "fox_gold",
            countryName = "Bangladesh",
            countryCode = "BD",
            countryFlag = "🇧🇩",
            whatsappNumber = "+8801611006891",
            badges = listOf("Verified Merchant"),
            verified = false,
            approvalStatus = "approved",
            active = true,
            online = true,
            createdAtMillis = nowMillis - 200_000L,
            updatedAtMillis = nowMillis - 200_000L
        ),
        OfflineSeller(
            id = "seller_nusrat",
            linkedUserId = "seller_uid_nusrat",
            sellerCode = "10073105",
            fullName = "Nusrat Jahan (Night Desk)",
            avatarKey = "neon_lounge",
            countryName = "Bangladesh",
            countryCode = "BD",
            countryFlag = "🇧🇩",
            whatsappNumber = "+8801511007310",
            badges = listOf("Verified Merchant"),
            verified = true,
            approvalStatus = "approved",
            active = true,
            online = false,
            createdAtMillis = nowMillis - 100_000L,
            updatedAtMillis = nowMillis - 100_000L
        ),
        OfflineSeller(
            id = "seller_aarav_in",
            linkedUserId = "seller_uid_aarav_in",
            sellerCode = "20014510",
            fullName = "Aarav Sharma (Mumbai Desk)",
            avatarKey = "royal_castle",
            countryName = "India",
            countryCode = "IN",
            countryFlag = "🇮🇳",
            whatsappNumber = "+919820014510",
            badges = listOf("Top VIP Seller"),
            verified = true,
            approvalStatus = "approved",
            active = true,
            online = true,
            createdAtMillis = nowMillis - 90_000L,
            updatedAtMillis = nowMillis - 90_000L
        ),
        OfflineSeller(
            id = "seller_zainab_pk",
            linkedUserId = "seller_uid_zainab_pk",
            sellerCode = "30028490",
            fullName = "Zainab Raza (Lahore Desk)",
            avatarKey = "neon_lounge",
            countryName = "Pakistan",
            countryCode = "PK",
            countryFlag = "🇵🇰",
            whatsappNumber = "+923001284900",
            badges = listOf("Fast Express"),
            verified = true,
            approvalStatus = "approved",
            active = true,
            online = true,
            createdAtMillis = nowMillis - 80_000L,
            updatedAtMillis = nowMillis - 80_000L
        )
    )

    fun initialDemoRoomAnnouncements(nowMillis: Long = System.currentTimeMillis()): List<RoomAnnouncement> =
        initialDemoRooms().mapIndexed { idx, room ->
            RoomAnnouncement(
                id = "ann_${room.id}_1",
                roomId = room.id,
                authorUid = room.ownerId,
                authorName = room.ownerName,
                authorRole = "Owner",
                authorAvatarKey = room.ownerAvatarKey,
                message = room.announcement,
                pinned = true,
                createdAtMillis = nowMillis - (idx + 1) * 60_000L,
                updatedAtMillis = nowMillis - (idx + 1) * 60_000L
            )
        }

    fun initialDemoRoomKickLogs(nowMillis: Long = System.currentTimeMillis()): List<RoomKickLog> = listOf(
        RoomKickLog(
            id = "kick_demo_1",
            roomId = "demo_room_royal",
            actorUid = "demo_user_sadiya",
            actorName = "Sadiya",
            actorPartyId = "845990118",
            actorAvatarKey = "fox_gold",
            actorRole = "Admin",
            targetUid = "demo_user_arjun",
            targetName = "Aarav NP",
            targetPartyId = "877001945",
            targetAvatarKey = "royal_castle",
            reason = "Mic check / room rules reminder",
            createdAtMillis = nowMillis - 900_000L
        )
    )
}
