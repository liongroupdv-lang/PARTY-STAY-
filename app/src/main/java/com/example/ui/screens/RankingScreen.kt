package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Agency
import com.example.data.model.UserPublicProfile
import com.example.data.model.VoiceRoom
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.PartyStayBackdrop
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepBlueBg
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueBorder
import com.example.ui.theme.NeonBlueGlow
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class RankingCategory(
    val title: String,
    val tag: String,
    val icon: ImageVector,
    val metricLabel: String
) {
    GAME("Game Ranking", "game", Icons.Filled.SportsEsports, "Game Pts"),
    ROOM("Room Ranking", "room", Icons.Filled.GraphicEq, "Room Heat"),
    GIFTING("Gifting", "gifting", Icons.Filled.CardGiftcard, "Received"),
    GIFT_SEND("Gift Send Ranking", "gift_send", Icons.Filled.Redeem, "Sent"),
    AGENCY("Agency Ranking", "agency", Icons.Filled.Business, "Glory Pts")
}

private data class RankRowEntry(
    val key: String,
    val position: Int,
    val name: String,
    val idText: String,
    val countryFlag: String,
    val avatarUri: String,
    val avatarKey: String,
    val frameId: String,
    val vipLevel: Int,
    val scoreText: String,
    val subLabel: String,
    val verified: Boolean = false,
    val userProfile: UserPublicProfile? = null,
    val room: VoiceRoom? = null
)

@Composable
fun RankingScreen(
    gameRankings: List<UserPublicProfile>,
    rooms: List<VoiceRoom>,
    giftingRankings: List<UserPublicProfile>,
    giftSendRankings: List<UserPublicProfile>,
    agencies: List<Agency>,
    allProfiles: List<UserPublicProfile>,
    onBack: () -> Unit,
    onOpenUserProfile: (UserPublicProfile) -> Unit,
    onOpenRoom: (VoiceRoom) -> Unit,
    onOpenAgencyHub: () -> Unit,
    onOpenAgencyDashboard: () -> Unit = onOpenAgencyHub
) {
    var selectedCategory by remember { mutableStateOf(RankingCategory.GAME) }

    val profileByUid = remember(allProfiles) { allProfiles.associateBy { it.userId } }

    val entries: List<RankRowEntry> = remember(
        selectedCategory,
        gameRankings,
        rooms,
        giftingRankings,
        giftSendRankings,
        agencies,
        profileByUid
    ) {
        when (selectedCategory) {
            RankingCategory.GAME -> gameRankings.sortedByDescending { it.gameScore }.mapIndexed { idx, user ->
                RankRowEntry(
                    key = "game_${user.userId}",
                    position = idx + 1,
                    name = user.nickname,
                    idText = "ID ${user.partyId}",
                    countryFlag = user.countryFlag,
                    avatarUri = user.avatarUri,
                    avatarKey = user.avatarKey,
                    frameId = user.equippedFrameId,
                    vipLevel = user.vipLevel,
                    scoreText = "${user.gameScore} pts",
                    subLabel = "Wealth LV ${user.wealthLevel}",
                    verified = user.officialBadge.isNotBlank(),
                    userProfile = user
                )
            }

            RankingCategory.ROOM -> rooms.sortedByDescending { it.heatScore }.mapIndexed { idx, room ->
                val ownerPartyId = profileByUid[room.ownerId]?.partyId ?: room.id.takeLast(6)
                RankRowEntry(
                    key = "room_${room.id}",
                    position = idx + 1,
                    name = room.title,
                    idText = "ID $ownerPartyId • ${room.ownerName}",
                    countryFlag = room.countryFlag,
                    avatarUri = room.roomAvatarUri,
                    avatarKey = room.ownerAvatarKey,
                    frameId = "frame_royal_gold",
                    vipLevel = room.roomLevel,
                    scoreText = "${room.heatScore} heat",
                    subLabel = "${room.category} • ${room.onlineCount} online",
                    verified = true,
                    room = room
                )
            }

            RankingCategory.GIFTING -> giftingRankings.sortedByDescending { it.giftReceivedScore }.mapIndexed { idx, user ->
                RankRowEntry(
                    key = "rec_${user.userId}",
                    position = idx + 1,
                    name = user.nickname,
                    idText = "ID ${user.partyId}",
                    countryFlag = user.countryFlag,
                    avatarUri = user.avatarUri,
                    avatarKey = user.avatarKey,
                    frameId = user.equippedFrameId,
                    vipLevel = user.vipLevel,
                    scoreText = "${user.giftReceivedScore} 💎",
                    subLabel = "Charm LV ${user.charmLevel}",
                    verified = user.officialBadge.isNotBlank(),
                    userProfile = user
                )
            }

            RankingCategory.GIFT_SEND -> giftSendRankings.sortedByDescending { it.giftSentScore }.mapIndexed { idx, user ->
                RankRowEntry(
                    key = "send_${user.userId}",
                    position = idx + 1,
                    name = user.nickname,
                    idText = "ID ${user.partyId}",
                    countryFlag = user.countryFlag,
                    avatarUri = user.avatarUri,
                    avatarKey = user.avatarKey,
                    frameId = user.equippedFrameId,
                    vipLevel = user.vipLevel,
                    scoreText = "${user.giftSentScore} 🎁",
                    subLabel = "VIP ${user.vipLevel} Supporter",
                    verified = user.officialBadge.isNotBlank(),
                    userProfile = user
                )
            }

            RankingCategory.AGENCY -> agencies.sortedByDescending { it.monthlyGlory }.mapIndexed { idx, agency ->
                RankRowEntry(
                    key = "ag_${agency.id}",
                    position = idx + 1,
                    name = agency.name,
                    idText = "ID ${agency.agencyCode}",
                    countryFlag = agency.countryFlag,
                    avatarUri = "",
                    avatarKey = agency.avatarKey,
                    frameId = "frame_royal_gold",
                    vipLevel = if (agency.verified) 5 else 2,
                    scoreText = "${agency.monthlyGlory} glory",
                    subLabel = "${agency.hostCount} hosts • ${agency.totalBonusCoins} bonus",
                    verified = agency.verified
                )
            }
        }
    }

    PartyStayBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GlassSurface)
                                .testTag("ranking_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Party Rankings",
                                style = MaterialTheme.typography.headlineSmall,
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Live database leaderboards",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanDiamond
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "Trophy",
                        tint = GoldPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // 5 Category Tabs
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ranking_tabs_row")
                ) {
                    items(RankingCategory.entries.size) { index ->
                        val cat = RankingCategory.entries[index]
                        val selected = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) NeonBlue else DeepBlueBg.copy(alpha = 0.8f),
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) NeonBlueGlow else GlassBorder
                            ),
                            modifier = Modifier
                                .clickable { selectedCategory = cat }
                                .testTag("ranking_tab_${cat.tag}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = cat.title,
                                    tint = if (selected) GoldBright else TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = cat.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) TextPrimary else TextSecondary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            if (selectedCategory == RankingCategory.AGENCY) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = GoldPrimary.copy(alpha = 0.16f),
                        border = BorderStroke(1.2.dp, GoldBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAgencyDashboard() }
                            .testTag("ranking_open_agency_dashboard_button")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Business, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(20.dp))
                                Text("Open PARTY STAY Agency Dashboard", style = MaterialTheme.typography.labelLarge, color = GoldBright, fontWeight = FontWeight.Bold)
                            }
                            Text("Open >", style = MaterialTheme.typography.labelMedium, color = CyanDiamond, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Top Podium Banner for #1 - #3
            if (entries.isNotEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = GoldBorder,
                        containerColor = DeepBlueBg.copy(alpha = 0.85f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(RoyalPurple.copy(alpha = 0.28f), NeonBlue.copy(alpha = 0.2f))
                                    )
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${selectedCategory.title} Champions",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                entries.take(3).forEach { top ->
                                    val podiumColor = when (top.position) {
                                        1 -> GoldPrimary
                                        2 -> CyanDiamond
                                        else -> MagentaGlow
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = DeepNavyBg.copy(alpha = 0.72f),
                                        border = BorderStroke(1.2.dp, podiumColor.copy(alpha = 0.85f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                when {
                                                    top.userProfile != null -> onOpenUserProfile(top.userProfile)
                                                    top.room != null -> onOpenRoom(top.room)
                                                    else -> onOpenAgencyHub()
                                                }
                                            }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "#${top.position}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = podiumColor,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            FramedAvatar(
                                                avatarUri = top.avatarUri,
                                                avatarKey = top.avatarKey,
                                                frameId = top.frameId,
                                                vipLevel = top.vipLevel,
                                                size = 46.dp
                                            )
                                            Text(
                                                text = "${top.countryFlag} ${top.name}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = top.scoreText,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = podiumColor,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (entries.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No ranking entries recorded yet.", color = TextSecondary)
                        }
                    }
                }
            } else {
                itemsIndexed(entries, key = { _, item -> item.key }) { _, item ->
                    val rankColor = when (item.position) {
                        1 -> GoldPrimary
                        2 -> CyanDiamond
                        3 -> MagentaGlow
                        else -> TextSecondary
                    }
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                when {
                                    item.userProfile != null -> onOpenUserProfile(item.userProfile)
                                    item.room != null -> onOpenRoom(item.room)
                                    else -> onOpenAgencyHub()
                                }
                            }
                            .testTag("ranking_row_${selectedCategory.tag}_${item.position}"),
                        borderColor = if (item.position <= 3) NeonBlueBorder else GlassBorder
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(rankColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#${item.position}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = rankColor,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            FramedAvatar(
                                avatarUri = item.avatarUri,
                                avatarKey = item.avatarKey,
                                frameId = item.frameId,
                                vipLevel = item.vipLevel,
                                size = 48.dp,
                                contentDescription = "${item.name} picture"
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(item.countryFlag, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (item.verified) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = "Verified",
                                            tint = EmeraldLive,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = item.idText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldBright,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.subLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = NeonBlue.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, NeonBlueBorder)
                            ) {
                                Text(
                                    text = item.scoreText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
