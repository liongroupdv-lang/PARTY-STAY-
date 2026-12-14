package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.InventoryItem
import com.example.data.model.RoomBan
import com.example.data.model.RoomKickLog
import com.example.data.model.RoomParticipant
import com.example.data.model.RoomSeat
import com.example.data.model.StoreCatalogItem
import com.example.data.model.UserAccount
import com.example.data.model.UserPublicProfile
import com.example.data.model.VoiceRoom
import com.example.ui.components.CatalogItemIcon
import com.example.ui.components.FramedAvatar
import com.example.ui.components.OfficialBadgeChip
import com.example.ui.components.RoomAdminShieldBadge
import com.example.ui.components.SafeImeCleanup
import com.example.ui.components.VipBadgeChip
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueBorder
import com.example.ui.theme.NeonBlueGlow
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalVelvet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomGiftSheet(
    seats: List<RoomSeat>,
    account: UserAccount,
    catalog: List<StoreCatalogItem>,
    inventory: List<InventoryItem>,
    defaultRecipientUid: String,
    defaultRecipientName: String,
    onDismiss: () -> Unit,
    onSendGift: (recipientUid: String, recipientName: String, gift: StoreCatalogItem, qty: Int, fromBackpack: Boolean) -> Unit
) {
    val giftTabs = listOf("Event", "Hot", "National Flag", "Lucky", "Backpack")
    var selectedTab by remember { mutableIntStateOf(1) }
    val seatedOccupants = seats.filter { it.occupantUid.isNotBlank() }
    var targetUid by remember { mutableStateOf(defaultRecipientUid) }
    var targetName by remember { mutableStateOf(defaultRecipientName) }
    var selectedGift by remember {
        mutableStateOf(catalog.firstOrNull { it.category == "gift" } ?: StoreCatalogItem(id = "gift_red_rose", name = "Red Rose", priceDiamonds = 10))
    }
    var selectedQty by remember { mutableIntStateOf(1) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MidnightPlum
    ) {
        SafeImeCleanup()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = targetUid == defaultRecipientUid,
                        onClick = {
                            targetUid = defaultRecipientUid
                            targetName = defaultRecipientName
                        },
                        label = { Text("Host: $defaultRecipientName") }
                    )
                }
                items(seatedOccupants, key = { "${it.seatNumber}_${it.occupantUid}" }) { seat ->
                    FilterChip(
                        selected = targetUid == seat.occupantUid,
                        onClick = {
                            targetUid = seat.occupantUid
                            targetName = seat.occupantName
                        },
                        label = { Text("#${seat.seatNumber} ${seat.occupantName}") }
                    )
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = GoldPrimary
            ) {
                giftTabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            val currentTabName = giftTabs[selectedTab]
            val displayedGifts = if (currentTabName == "Backpack") {
                inventory.filter { it.category == "gift" && it.quantity > 0 }.map { inv ->
                    StoreCatalogItem(
                        id = inv.itemId,
                        name = "${inv.name} (${inv.quantity})",
                        category = "gift",
                        subCategory = "Backpack",
                        priceDiamonds = 0,
                        iconKey = inv.iconKey
                    )
                }
            } else {
                catalog.filter { it.category == "gift" && it.subCategory.equals(currentTabName, ignoreCase = true) }
            }

            if (displayedGifts.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    Text(
                        if (currentTabName == "Backpack") "Your Backpack is empty." else "No gifts in this category.",
                        color = TextSecondary
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.height(210.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(displayedGifts, key = { it.id }) { gift ->
                        val isSelected = selectedGift.id == gift.id
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) RoyalVelvet else GlassSurface.copy(alpha = 0.55f))
                                .border(1.5.dp, if (isSelected) GoldPrimary else GlassBorder, RoundedCornerShape(14.dp))
                                .clickable { selectedGift = gift }
                                .padding(8.dp)
                        ) {
                            CatalogItemIcon(gift.iconKey, Modifier.size(38.dp))
                            Spacer(Modifier.height(4.dp))
                            Text(gift.name, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(Icons.Filled.Diamond, contentDescription = null, tint = CyanDiamond, modifier = Modifier.size(10.dp))
                                Text(
                                    if (currentTabName == "Backpack") "Free" else "${gift.priceDiamonds}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanDiamond
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Filled.Diamond, contentDescription = null, tint = CyanDiamond, modifier = Modifier.size(18.dp))
                    Text("${account.diamonds}", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(1, 7, 17, 37).forEach { qty ->
                        val sel = selectedQty == qty
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (sel) TextPrimary else GlassSurface,
                            modifier = Modifier.clickable { selectedQty = qty }
                        ) {
                            Text(
                                text = "$qty",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (sel) DeepNavyBg else TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        onSendGift(targetUid, targetName, selectedGift, selectedQty, currentTabName == "Backpack")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("gift_sheet_send_button")
                ) {
                    Text("Send", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomOnlineSheet(
    room: VoiceRoom,
    participants: List<RoomParticipant>,
    seats: List<RoomSeat>,
    allProfiles: List<UserPublicProfile>,
    isOwner: Boolean,
    isHostOrAdmin: Boolean,
    onDismiss: () -> Unit,
    onSelectUser: (UserPublicProfile) -> Unit,
    onInviteToOpenSeat: (UserPublicProfile) -> Unit,
    onToggleRoomAdmin: (targetUid: String, assign: Boolean) -> Unit,
    onToggleCoHost: (targetUid: String, assign: Boolean) -> Unit = { _, _ -> },
    onBlockUser: (String) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Online", "Admins", "Seated", "Blocked")

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MidnightPlum) {
        SafeImeCleanup()
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            TabRow(selectedTabIndex = tabIndex, containerColor = Color.Transparent, contentColor = GoldPrimary) {
                tabs.forEachIndexed { i, t ->
                    Tab(
                        selected = tabIndex == i,
                        onClick = { tabIndex = i },
                        text = { Text(t, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("online_sheet_tab_${t.lowercase()}")
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.height(320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                when (tabIndex) {
                    0 -> {
                        val seatedUids = seats.mapNotNull { it.occupantUid.takeIf { uid -> uid.isNotBlank() } }.toSet()
                        val activeList = participants.filter { !it.blocked }.sortedBy { p ->
                            when {
                                p.uid == room.ownerId -> 0
                                p.uid in room.adminIds -> 1
                                p.uid in room.coHostIds -> 2
                                p.uid in seatedUids -> 3
                                else -> 4
                            }
                        }
                        items(activeList, key = { it.uid }) { p ->
                            val isAssignedAdmin = p.uid in room.adminIds
                            val isCoHost = p.uid in room.coHostIds
                            val isSeated = p.uid in seatedUids
                            val userProfile = allProfiles.firstOrNull { it.userId == p.uid } ?: UserPublicProfile(
                                userId = p.uid,
                                partyId = p.partyId,
                                nickname = p.displayName,
                                avatarKey = p.avatarKey,
                                countryFlag = p.countryFlag,
                                vipLevel = p.vipLevel,
                                officialBadge = if (p.verifiedHost) "Verified Host" else ""
                            )
                            ParticipantManageRow(
                                profile = userProfile,
                                flagEmoji = p.countryFlag,
                                isOwnerUser = p.uid == room.ownerId,
                                isCoHost = isCoHost,
                                isAssignedAdmin = isAssignedAdmin,
                                isSeatedSpeaker = isSeated,
                                canManageAdmins = isOwner && p.uid != room.ownerId,
                                canInviteOrKick = isHostOrAdmin && p.uid != room.ownerId,
                                onSelect = { onSelectUser(userProfile) },
                                onToggleAdmin = { onToggleRoomAdmin(p.uid, !isAssignedAdmin) },
                                onToggleCoHost = { onToggleCoHost(p.uid, !isCoHost) },
                                onInvite = { onInviteToOpenSeat(userProfile) },
                                onKick = { onBlockUser(p.uid) }
                            )
                        }
                    }
                    1 -> {
                        val adminProfiles = room.adminIds.mapNotNull { uid ->
                            allProfiles.firstOrNull { it.userId == uid } ?: participants.firstOrNull { it.uid == uid }?.let { p ->
                                UserPublicProfile(
                                    userId = p.uid,
                                    partyId = p.partyId,
                                    nickname = p.displayName,
                                    avatarKey = p.avatarKey,
                                    countryFlag = p.countryFlag,
                                    vipLevel = p.vipLevel
                                )
                            }
                        }
                        if (adminProfiles.isEmpty()) {
                            item {
                                Text(
                                    text = "No Room Admins assigned yet. Owner can assign admins from Online members or any seated user popup.",
                                    color = TextSecondary,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            items(adminProfiles, key = { it.userId }) { adminUser ->
                                ParticipantManageRow(
                                    profile = adminUser,
                                    flagEmoji = adminUser.countryFlag,
                                    isOwnerUser = adminUser.userId == room.ownerId,
                                    isCoHost = adminUser.userId in room.coHostIds,
                                    isAssignedAdmin = true,
                                    isSeatedSpeaker = seats.any { it.occupantUid == adminUser.userId },
                                    canManageAdmins = isOwner,
                                    canInviteOrKick = false,
                                    onSelect = { onSelectUser(adminUser) },
                                    onToggleAdmin = { onToggleRoomAdmin(adminUser.userId, false) },
                                    onToggleCoHost = { onToggleCoHost(adminUser.userId, adminUser.userId !in room.coHostIds) },
                                    onInvite = {},
                                    onKick = {}
                                )
                            }
                        }
                    }
                    2 -> {
                        val occupied = seats.filter { it.occupantUid.isNotBlank() }
                        items(occupied, key = { it.seatNumber }) { s ->
                            val isAssignedAdmin = s.occupantUid in room.adminIds
                            val seatedProf = allProfiles.firstOrNull { it.userId == s.occupantUid }
                                ?: participants.firstOrNull { it.uid == s.occupantUid }?.let { p ->
                                    UserPublicProfile(
                                        userId = p.uid,
                                        partyId = p.partyId,
                                        nickname = p.displayName,
                                        avatarKey = p.avatarKey,
                                        countryFlag = p.countryFlag,
                                        vipLevel = p.vipLevel
                                    )
                                }
                                ?: UserPublicProfile(userId = s.occupantUid, nickname = s.occupantName, avatarKey = s.occupantAvatarKey)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = GlassSurface.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectUser(seatedProf) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text("Seat #${s.seatNumber}:", color = CyanDiamond, fontWeight = FontWeight.Bold)
                                        if (isAssignedAdmin) {
                                            RoomAdminShieldBadge(
                                                size = 16.dp,
                                                modifier = Modifier.testTag("seated_list_admin_badge_${s.occupantUid}")
                                            )
                                        }
                                        Text(s.occupantName, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                    }
                                    if (isOwner && s.occupantUid != room.ownerId) {
                                        TextButton(
                                            onClick = { onToggleRoomAdmin(s.occupantUid, !isAssignedAdmin) },
                                            modifier = Modifier.testTag("seated_toggle_admin_${s.occupantUid}")
                                        ) {
                                            Text(
                                                if (isAssignedAdmin) "Remove Admin" else "Make Admin",
                                                color = if (isAssignedAdmin) MagentaGlow else GoldBright
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        val blocked = participants.filter { it.blocked }
                        if (blocked.isEmpty()) {
                            item { Text("No blocked users in this room.", color = TextSecondary, modifier = Modifier.padding(16.dp)) }
                        } else {
                            items(blocked, key = { it.uid }) { p ->
                                Text("${p.displayName} (ID: ${p.partyId})", color = TextSecondary, modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParticipantManageRow(
    profile: UserPublicProfile,
    flagEmoji: String,
    isOwnerUser: Boolean,
    isCoHost: Boolean,
    isAssignedAdmin: Boolean,
    isSeatedSpeaker: Boolean,
    canManageAdmins: Boolean,
    canInviteOrKick: Boolean,
    onSelect: () -> Unit,
    onToggleAdmin: () -> Unit,
    onToggleCoHost: () -> Unit,
    onInvite: () -> Unit,
    onKick: () -> Unit
) {
    val roleLabel = when {
        isOwnerUser -> "HOST"
        isAssignedAdmin -> "ADMIN"
        isCoHost -> "CO-HOST"
        isSeatedSpeaker -> "SPEAKER"
        else -> "AUDIENCE"
    }
    val roleColor = when {
        isOwnerUser -> GoldPrimary
        isAssignedAdmin -> GoldBright
        isCoHost -> CyanDiamond
        isSeatedSpeaker -> EmeraldLive
        else -> TextSecondary
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(GlassSurface.copy(alpha = 0.6f))
            .clickable { onSelect() }
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                FramedAvatar(profile.avatarUri, profile.avatarKey, profile.equippedFrameId, profile.vipLevel, size = 40.dp)
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(flagEmoji, style = MaterialTheme.typography.labelLarge)
                        if (isAssignedAdmin) {
                            RoomAdminShieldBadge(
                                size = 15.dp,
                                modifier = Modifier.testTag("online_admin_badge_${profile.userId}")
                            )
                        }
                        Text(
                            text = profile.nickname,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = roleLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = roleColor,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.testTag("online_role_badge_${profile.userId}")
                        )
                        Text("ID: ${profile.partyId}", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                    }
                }
            }
            if (canInviteOrKick) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (!isSeatedSpeaker) {
                        TextButton(onClick = onInvite) {
                            Text("Seat", color = GoldBright, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    TextButton(onClick = onKick) {
                        Text("Kick", color = MagentaGlow, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        if (canManageAdmins) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleCoHost,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("online_toggle_cohost_${profile.userId}")
                ) {
                    Text(
                        text = if (isCoHost) "Remove Co-Host" else "+ Co-Host",
                        color = if (isCoHost) MagentaGlow else CyanDiamond,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = onToggleAdmin,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("online_toggle_admin_${profile.userId}")
                ) {
                    Text(
                        text = if (isAssignedAdmin) "Remove Admin" else "+ Admin",
                        color = if (isAssignedAdmin) MagentaGlow else GoldBright,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomUserActionSheet(
    target: UserPublicProfile,
    targetSeat: RoomSeat?,
    isSelf: Boolean,
    isOwnerViewer: Boolean,
    isViewerSuperAdmin: Boolean = false,
    isHostOrAdmin: Boolean,
    isTargetRoomAdmin: Boolean,
    isTargetSuperAdmin: Boolean = false,
    isTargetCoHost: Boolean = false,
    isTargetOwner: Boolean = false,
    onDismiss: () -> Unit,
    onFollow: () -> Unit,
    onChat: () -> Unit,
    onRemind: () -> Unit,
    onSendGift: () -> Unit,
    onViewFullProfile: () -> Unit,
    onToggleRoomAdmin: (Boolean) -> Unit,
    onToggleCoHost: (Boolean) -> Unit = {},
    onInviteToSpeakerSeat: (() -> Unit)? = null,
    onToggleMuteSeat: (RoomSeat) -> Unit,
    onRemoveFromSeat: (RoomSeat) -> Unit,
    onToggleLockSeat: (RoomSeat) -> Unit,
    onKickAndBlock: () -> Unit,
    onReport: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val hasAdminCrown = isTargetOwner || isTargetSuperAdmin || isTargetRoomAdmin
    val canKickOrRemove = (isOwnerViewer || isViewerSuperAdmin || isHostOrAdmin) && !isSelf && !isTargetOwner

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = RoyalVelvet
    ) {
        SafeImeCleanup()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                IconButton(onClick = onReport) {
                    Icon(Icons.Filled.Flag, contentDescription = "Report user", tint = GoldPrimary)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("user_sheet_close_button")) {
                    Icon(Icons.Filled.Close, contentDescription = "Close profile card", tint = TextPrimary)
                }
            }
            FramedAvatar(
                avatarUri = target.avatarUri,
                avatarKey = target.avatarKey,
                frameId = "frame_royal_gold",
                vipLevel = target.vipLevel,
                size = 72.dp,
                modifierClickable(onViewFullProfile)
            )
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.Center,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewFullProfile() }
            ) {
                if (hasAdminCrown) {
                    RoomAdminShieldBadge(
                        size = 20.dp,
                        modifier = Modifier
                            .padding(end = 5.dp)
                            .testTag("popup_admin_badge_${target.userId}")
                    )
                }
                Text(
                    text = "${target.nickname} ${target.countryFlag}".trim(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("user_sheet_nickname")
                )
                if (target.premiumActive) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldPrimary.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, GoldPrimary),
                        modifier = Modifier
                            .padding(start = 6.dp)
                            .testTag("profile_card_premium_badge")
                    ) {
                        Text(
                            text = "★ PREMIUM",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VipBadgeChip(target.vipLevel)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable {
                        clipboard.setText(AnnotatedString(target.partyId))
                        Toast.makeText(context, "Copied ID ${target.partyId}", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("ID ${target.partyId}", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy ID", tint = GoldBright, modifier = Modifier.size(13.dp))
                }
            }
            if (target.onlineStatus == "online") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(EmeraldLive)
                    )
                    Text("Online", style = MaterialTheme.typography.labelSmall, color = EmeraldLive, fontWeight = FontWeight.Bold)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${target.giftReceivedScore}", color = GoldBright, fontWeight = FontWeight.Bold)
                    Text("Gifts", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${target.followersCount}", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text("Fans", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${target.followingCount}", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Text("Following", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
            val voiceRoleBadge = when {
                isTargetOwner -> "Room Owner"
                isTargetSuperAdmin -> "Super Admin"
                isTargetRoomAdmin -> "Room Admin"
                isTargetCoHost -> "Co-Host"
                targetSeat != null -> "Speaker • Seat #${targetSeat.seatNumber}"
                else -> "Audience Listener"
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = when {
                    isTargetOwner -> GoldPrimary.copy(alpha = 0.25f)
                    isTargetRoomAdmin -> NeonBlue.copy(alpha = 0.28f)
                    isTargetCoHost -> CyanDiamond.copy(alpha = 0.2f)
                    targetSeat != null -> EmeraldLive.copy(alpha = 0.2f)
                    else -> GlassSurface
                },
                border = BorderStroke(
                    1.dp,
                    when {
                        isTargetOwner || isTargetRoomAdmin -> GoldPrimary
                        isTargetCoHost -> CyanDiamond
                        targetSeat != null -> EmeraldLive
                        else -> GlassBorder
                    }
                ),
                modifier = Modifier.testTag("user_sheet_voice_role_badge")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (isTargetRoomAdmin) {
                        RoomAdminShieldBadge(size = 14.dp)
                    } else {
                        Icon(Icons.Filled.Verified, contentDescription = null, tint = CyanDiamond, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = voiceRoleBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isTargetOwner || isTargetRoomAdmin) GoldBright else TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (target.officialBadge.isNotBlank()) {
                OfficialBadgeChip(target.officialBadge)
            }

            if (isOwnerViewer && !isSelf) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onToggleCoHost(!isTargetCoHost) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isTargetCoHost) MagentaGlow.copy(alpha = 0.85f) else CyanDiamond,
                            contentColor = if (isTargetCoHost) TextPrimary else DeepNavyBg
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("user_sheet_toggle_cohost_button")
                    ) {
                        Text(
                            text = if (isTargetCoHost) "Remove Co-Host" else "Assign Co-Host",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = { onToggleRoomAdmin(!isTargetRoomAdmin) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isTargetRoomAdmin) MagentaGlow.copy(alpha = 0.85f) else NeonBlue,
                            contentColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("user_sheet_toggle_admin_button")
                    ) {
                        RoomAdminShieldBadge(size = 15.dp)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (isTargetRoomAdmin) "Remove Admin" else "Make Admin",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (isHostOrAdmin && !isSelf && targetSeat == null && onInviteToSpeakerSeat != null) {
                Button(
                    onClick = onInviteToSpeakerSeat,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = DeepNavyBg),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("user_sheet_invite_speaker_button")
                ) {
                    Text("Invite to Speaker Seat", fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                if (!isSelf) {
                    PopupActionTile(Icons.Filled.PersonAdd, "Follow", GoldPrimary, onFollow)
                    PopupActionTile(Icons.AutoMirrored.Filled.Chat, "Chat", CyanDiamond, onChat)
                }
                PopupActionTile(Icons.Filled.AlternateEmail, "Remind", GoldBright, onRemind)
                PopupActionTile(Icons.Filled.CardGiftcard, "Send gift", MagentaGlow, onSendGift)
            }

            if (isHostOrAdmin || isSelf) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DeepNavyBg.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (targetSeat != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onToggleMuteSeat(targetSeat) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.MicOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (targetSeat.muted) "Unmute" else "Mute")
                                }
                                OutlinedButton(
                                    onClick = { onRemoveFromSeat(targetSeat) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.PersonRemove, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Leave Seat")
                                }
                            }
                            if (canKickOrRemove) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onToggleLockSeat(targetSeat) },
                                        modifier = Modifier.weight(1f).testTag("user_sheet_lock_seat_button")
                                    ) {
                                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (targetSeat.locked) "Unlock" else "Lock Seat")
                                    }
                                    Button(
                                        onClick = onKickAndBlock,
                                        colors = ButtonDefaults.buttonColors(containerColor = MagentaGlow),
                                        modifier = Modifier.weight(1f).testTag("user_sheet_kick_button")
                                    ) {
                                        Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Kick")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (canKickOrRemove && targetSeat == null) {
                Button(
                    onClick = onKickAndBlock,
                    colors = ButtonDefaults.buttonColors(containerColor = MagentaGlow),
                    modifier = Modifier.fillMaxWidth().testTag("user_sheet_kick_button")
                ) {
                    Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Kick from Room", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FramedAvatar(
    avatarUri: String,
    avatarKey: String,
    frameId: String,
    vipLevel: Int,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier
) {
    Box(modifier = modifier) {
        FramedAvatar(avatarUri, avatarKey, frameId, vipLevel, size)
    }
}

private fun modifierClickable(onClick: () -> Unit): Modifier = Modifier.clickable { onClick() }

@Composable
private fun PopupActionTile(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.2f))
                .border(1.dp, tint.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
    }
}

@Composable
fun RoomInfoAndManageDialog(
    room: VoiceRoom,
    allProfiles: List<UserPublicProfile>,
    isOwner: Boolean,
    isAdminWithEdit: Boolean,
    mySeat: RoomSeat?,
    onDismiss: () -> Unit,
    onLeaveSeat: () -> Unit,
    onCloseRoom: () -> Unit,
    onLeaveRoom: () -> Unit,
    onSaveRoomInfo: (
        title: String,
        announcement: String,
        dpUri: String,
        coverUri: String,
        bgTheme: String,
        seatCount: Int,
        pass: String,
        adminCanEditInfo: Boolean
    ) -> Unit
) {
    val canEditBasic = isOwner
    val canEditAnnouncement = isOwner || isAdminWithEdit

    var title by remember { mutableStateOf(room.title) }
    var ann by remember { mutableStateOf(room.announcement) }
    var dpUri by remember { mutableStateOf(room.roomAvatarUri) }
    var coverUri by remember { mutableStateOf(room.roomCoverUri) }
    var bg by remember { mutableStateOf(room.backgroundTheme) }
    var seatCapacity by remember { mutableIntStateOf(room.seatCount) }
    var pass by remember { mutableStateOf(room.roomPassword) }
    var allowAdminEdit by remember { mutableStateOf(room.adminCanEditInfo) }

    val dpLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) dpUri = uri.toString()
    }
    val coverLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) coverUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("room_info_dialog")
            ) {
                FramedAvatar(dpUri, room.ownerAvatarKey, "frame_royal_gold", room.roomLevel, size = 38.dp)
                Column {
                    Text("Room Information", color = GoldPrimary, fontWeight = FontWeight.Bold)
                    Text("${room.seatCount} Seats • ${room.countryFlag} ${room.countryName}", style = MaterialTheme.typography.labelSmall, color = CyanDiamond)
                }
            }
        },
        text = {
            SafeImeCleanup()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (mySeat != null) {
                    OutlinedButton(onClick = onLeaveSeat, modifier = Modifier.fillMaxWidth()) {
                        Text("Step Down From Mic Seat #${mySeat.seatNumber}", color = MagentaGlow)
                    }
                }

                if (canEditBasic) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { dpLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Room DP", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { coverLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cover Photo", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(80) },
                        label = { Text("Room Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("room_info_title_input"),
                        colors = partyFieldColors()
                    )
                    Text("Seat Configuration: 40 Seats (Seat 0 Owner + Seats 1–39)", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                    Text("Background Theme", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("royal_castle" to "Castle", "neon_lounge" to "Lounge", "starlight" to "Starlight")) { (k, label) ->
                            FilterChip(
                                selected = bg == k,
                                onClick = { bg = k; coverUri = "" },
                                label = { Text(label) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = pass,
                        onValueChange = { pass = it.take(20) },
                        label = { Text("Room Passcode (blank = open)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = partyFieldColors()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Allow Room Admins to edit info", style = MaterialTheme.typography.labelMedium, color = TextPrimary, modifier = Modifier.weight(1f))
                        Switch(checked = allowAdminEdit, onCheckedChange = { allowAdminEdit = it })
                    }
                } else {
                    Text("Host: ${room.ownerName}", color = GoldBright, fontWeight = FontWeight.Bold)
                    Text("Category: ${room.category} • Capacity: ${room.seatCount} Seats", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                }

                if (canEditAnnouncement) {
                    OutlinedTextField(
                        value = ann,
                        onValueChange = { ann = it.take(240) },
                        label = { Text("Room Announcement") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("room_info_announcement_input"),
                        colors = partyFieldColors()
                    )
                } else {
                    Text("Announcement: ${room.announcement}", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                }

                // Preview custom or theme cover
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                ) {
                    if (coverUri.isNotBlank()) {
                        AsyncImage(model = coverUri, contentDescription = "Cover", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    } else {
                        val res = if (bg == "neon_lounge") R.drawable.img_room_bg_neon_lounge_1796668010653 else R.drawable.img_room_bg_royal_castle_1796668009142
                        Image(painterResource(id = res), contentDescription = "Theme cover", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    }
                }

                // Current Room Admins List
                if (room.adminIds.isNotEmpty()) {
                    Text("Assigned Room Admins", style = MaterialTheme.typography.labelLarge, color = CyanDiamond)
                    room.adminIds.forEach { adminUid ->
                        val adminName = allProfiles.firstOrNull { it.userId == adminUid }?.nickname ?: adminUid
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            RoomAdminShieldBadge(size = 15.dp)
                            Text(adminName, color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                if (isOwner) {
                    Button(
                        onClick = onCloseRoom,
                        colors = ButtonDefaults.buttonColors(containerColor = MagentaGlow),
                        modifier = Modifier.fillMaxWidth().testTag("room_info_close_room_button")
                    ) {
                        Text("Close Room", fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = onLeaveRoom,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Leave Room", color = MagentaGlow)
                    }
                }
            }
        },
        confirmButton = {
            if (canEditAnnouncement) {
                Button(
                    onClick = {
                        onSaveRoomInfo(title, ann, dpUri, coverUri, bg, seatCapacity, pass, allowAdminEdit)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                    modifier = Modifier.testTag("room_info_save_button")
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            } else {
                TextButton(onClick = onDismiss) { Text("OK", color = GoldPrimary) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = TextSecondary) }
        }
    )
}

@Composable
fun RoomShareDialog(
    room: VoiceRoom,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val webLink = "https://partystay.app/room/${room.id}"
    val appDeepLink = "partystay://room/${room.id}"
    val shareMessage = "Join my PARTY STAY live room \"${room.title}\" (${room.seatCount} seats)! Tap to enter: $webLink"
    var copied by remember { mutableStateOf(false) }

    fun launchShareIntent(packageName: String?) {
        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Join ${room.title} on PARTY STAY")
            putExtra(Intent.EXTRA_TEXT, shareMessage)
            if (!packageName.isNullOrBlank()) {
                setPackage(packageName)
            }
        }
        try {
            if (!packageName.isNullOrBlank()) {
                context.startActivity(baseIntent)
            } else {
                context.startActivity(Intent.createChooser(baseIntent, "Share PARTY STAY Room"))
            }
        } catch (_: Exception) {
            // Fallback to generic chooser when WhatsApp or Facebook is not installed
            val chooser = Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Join ${room.title} on PARTY STAY")
                    putExtra(Intent.EXTRA_TEXT, shareMessage)
                },
                "Share PARTY STAY Room"
            )
            runCatching { context.startActivity(chooser) }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("room_share_dialog")
            ) {
                Icon(Icons.Filled.Share, contentDescription = null, tint = NeonBlueGlow)
                Text("Share Room", color = GoldPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Invite friends to \"${room.title}\" with a direct deep link:", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DeepNavyBg.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, NeonBlueBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(webLink, color = CyanDiamond, style = MaterialTheme.typography.labelLarge, modifier = Modifier.testTag("share_room_link_text"))
                        Text(appDeepLink, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(webLink))
                        copied = true
                        Toast.makeText(context, "Room link copied!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_copy_link_button")
                ) {
                    Icon(if (copied) Icons.Filled.CheckCircle else Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (copied) "Link Copied!" else "Copy Room Link", fontWeight = FontWeight.Bold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { launchShareIntent("com.whatsapp") },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = DeepNavyBg),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_whatsapp_button")
                    ) {
                        Text("WhatsApp", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { launchShareIntent("com.facebook.katana") },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonBlue, contentColor = TextPrimary),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_facebook_button")
                    ) {
                        Text("Facebook", fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = { launchShareIntent(null) },
                    border = BorderStroke(1.dp, NeonBlueGlow),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_other_apps_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, tint = NeonBlueGlow, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Share via Other Apps", color = NeonBlueGlow, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = GoldPrimary) }
        }
    )
}

@Composable
fun RoomTasksDialog(
    room: VoiceRoom,
    seats: List<RoomSeat>,
    onDismiss: () -> Unit,
    onClaimTaskMessage: (String) -> Unit
) {
    val occupiedCount = seats.count { it.occupantUid.isNotBlank() }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("room_tasks_dialog")
            ) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldPrimary)
                Text("Room Tasks & Glory", color = GoldPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Room Heat: ${room.heatScore} • Occupied Seats: $occupiedCount/${room.seatCount}", color = CyanDiamond)
                listOf(
                    "Take a Mic Seat" to "+50 Glory Points",
                    "Send a Greeting in Chat" to "+25 Glory Points",
                    "Share Room with Friends" to "+100 Glory Points"
                ).forEach { (task, reward) ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DeepNavyBg.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onClaimTaskMessage("Completed room task: $task ($reward)")
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(task, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(reward, color = GoldBright, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = GoldPrimary) }
        }
    )
}

@Composable
fun RoomGamesDialog(
    onDismiss: () -> Unit,
    onPlayGame: (gameResultText: String, points: Long) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("room_games_dialog")
            ) {
                Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = NeonBlueGlow)
                Text("Room Party Games", color = GoldPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Play live mini-games right inside the room!", color = TextSecondary)
                listOf(
                    Triple("Lucky Dice Roll", "🎲 Rolled a ${(1..6).random()} in Lucky Dice!", 120L),
                    Triple("Royal Spin Wheel", "🎡 Spun Royal Wheel & won 250 Glory!", 250L),
                    Triple("Treasure PK", "👑 Won Treasure PK Challenge!", 350L)
                ).forEach { (name, msg, pts) ->
                    Button(
                        onClick = {
                            onPlayGame(msg, pts)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = TextPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Casino, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("$name (+$pts pts)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = GoldPrimary) }
        }
    )
}

@Composable
fun RoomInfoReadOnlyDialog(
    room: VoiceRoom,
    onlineCount: Int,
    allProfiles: List<UserPublicProfile>,
    isOwner: Boolean,
    canEditSettings: Boolean,
    mySeat: RoomSeat?,
    onInspectOwner: () -> Unit,
    onOpenSettings: () -> Unit,
    onLeaveSeat: () -> Unit,
    onCloseRoom: () -> Unit,
    onLeaveRoom: () -> Unit,
    onDismiss: () -> Unit
) {
    val ownerProfile = remember(room, allProfiles) {
        allProfiles.firstOrNull { it.userId == room.ownerId }
    }
    val ownerPartyId = ownerProfile?.partyId?.ifBlank { room.ownerId } ?: room.ownerId
    val createdMillis = room.createdAtMillis.takeIf { it > 0L } ?: (room.createdAt?.seconds?.times(1000L) ?: 0L)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("room_info_dialog")
            ) {
                FramedAvatar(room.roomAvatarUri, room.ownerAvatarKey, "frame_royal_gold", room.roomLevel, size = 40.dp)
                Column {
                    Text("Room Information", color = GoldPrimary, fontWeight = FontWeight.Bold)
                    Text("${room.countryFlag} ${room.countryName} • ${room.category}", style = MaterialTheme.typography.labelSmall, color = CyanDiamond)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = RoundedCornerShape(14.dp), color = GlassSurface, border = BorderStroke(1.dp, GlassBorder)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        InfoLineRow("Room Name", room.title.ifBlank { "Party Stay" })
                        InfoLineRow("Room ID", room.roomCode.ifBlank { room.id })
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onInspectOwner() }
                                .padding(vertical = 2.dp)
                                .testTag("room_info_owner_button"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Room Owner", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text(
                                text = "${room.ownerName} (ID: $ownerPartyId)",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        InfoLineRow("Room Level", "Lv ${room.roomLevel} • Heat ${formatRoomHeat(room.heatScore)}")
                        InfoLineRow("Online Users", "$onlineCount Online")
                        InfoLineRow("Total Seats", "40 Seats (Seat 0 + Seats 1–39)")
                        InfoLineRow("Visibility", if (room.discoverable) "Public" else "Private")
                        InfoLineRow("Created", formatRoomTimestamp(createdMillis))
                    }
                }

                Surface(shape = RoundedCornerShape(14.dp), color = GlassSurface, border = BorderStroke(1.dp, CyanDiamond.copy(alpha = 0.45f))) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Room Announcement", style = MaterialTheme.typography.labelMedium, color = CyanDiamond, fontWeight = FontWeight.Bold)
                        Text(
                            text = room.announcement.ifBlank { VoiceRoom.DEFAULT_ANNOUNCEMENT },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    }
                }

                if (canEditSettings) {
                    OutlinedButton(
                        onClick = onOpenSettings,
                        border = BorderStroke(1.dp, GoldPrimary),
                        modifier = Modifier.fillMaxWidth().testTag("room_info_open_settings_button")
                    ) {
                        Text("Open Room Settings", color = GoldBright, fontWeight = FontWeight.Bold)
                    }
                }
                if (mySeat != null) {
                    OutlinedButton(onClick = onLeaveSeat, modifier = Modifier.fillMaxWidth()) {
                        Text("Leave Seat #${mySeat.seatNumber}", color = MagentaGlow)
                    }
                }
                if (isOwner) {
                    Button(
                        onClick = onCloseRoom,
                        colors = ButtonDefaults.buttonColors(containerColor = MagentaGlow),
                        modifier = Modifier.fillMaxWidth().testTag("room_info_close_room_button")
                    ) { Text("Close Room", fontWeight = FontWeight.Bold) }
                } else {
                    OutlinedButton(onClick = onLeaveRoom, modifier = Modifier.fillMaxWidth()) {
                        Text("Leave Room", color = MagentaGlow)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = GoldPrimary) }
        }
    )
}

@Composable
private fun InfoLineRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun RoomSettingsDialog(
    room: VoiceRoom,
    canEdit: Boolean,
    onSaveSettings: (
        title: String,
        announcement: String,
        dpUri: String,
        coverUri: String,
        bgTheme: String,
        password: String,
        adminCanEditInfo: Boolean,
        discoverable: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(room.title) }
    var dpUri by remember { mutableStateOf(room.roomAvatarUri) }
    var coverUri by remember { mutableStateOf(room.roomCoverUri) }
    var bg by remember { mutableStateOf(room.backgroundTheme) }
    var pass by remember { mutableStateOf(room.roomPassword) }
    var allowAdminEdit by remember { mutableStateOf(room.adminCanEditInfo) }
    var discoverable by remember { mutableStateOf(room.discoverable) }

    val dpLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) dpUri = uri.toString()
    }
    val coverLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) coverUri = uri.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Column(modifier = Modifier.testTag("room_settings_dialog")) {
                Text("Room Settings", color = GoldPrimary, fontWeight = FontWeight.Bold)
                if (!canEdit) {
                    Text(
                        "View-only: Only Room Owner or authorized Admins can update settings.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        },
        text = {
            SafeImeCleanup()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { if (canEdit) title = it.take(80) },
                    enabled = canEdit,
                    label = { Text("Room Name") },
                    singleLine = true,
                    colors = partyFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("room_settings_title_input")
                )

                Text("Background Theme", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("royal_castle" to "Castle", "neon_lounge" to "Lounge", "starlight" to "Starlight")) { (k, label) ->
                        FilterChip(
                            selected = bg == k,
                            enabled = canEdit,
                            onClick = { bg = k; coverUri = "" },
                            label = { Text(label) },
                            modifier = Modifier.testTag("room_settings_theme_$k")
                        )
                    }
                }

                if (canEdit) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { dpLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Room DP", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { coverLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cover Photo", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Public Room Visibility", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                        Text(if (discoverable) "Visible in Home Discovery" else "Private / Hidden from Home", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Switch(
                        checked = discoverable,
                        enabled = canEdit,
                        onCheckedChange = { discoverable = it },
                        modifier = Modifier.testTag("room_settings_visibility_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Allow Room Admins to edit info", style = MaterialTheme.typography.labelMedium, color = TextPrimary, modifier = Modifier.weight(1f))
                    Switch(
                        checked = allowAdminEdit,
                        enabled = canEdit,
                        onCheckedChange = { allowAdminEdit = it },
                        modifier = Modifier.testTag("room_settings_admin_edit_switch")
                    )
                }

                OutlinedTextField(
                    value = pass,
                    onValueChange = { if (canEdit) pass = it.take(20) },
                    enabled = canEdit,
                    label = { Text("Room Password (blank = unlocked)") },
                    singleLine = true,
                    colors = partyFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("room_settings_password_input")
                )
            }
        },
        confirmButton = {
            if (canEdit) {
                Button(
                    onClick = {
                        onSaveSettings(title, room.announcement, dpUri, coverUri, bg, pass, allowAdminEdit, discoverable)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                    modifier = Modifier.testTag("room_settings_save_button")
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            } else {
                TextButton(onClick = onDismiss) { Text("OK", color = GoldPrimary) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun RoomSeatManagementDialog(
    seats: List<RoomSeat>,
    allProfiles: List<UserPublicProfile>,
    canManage: Boolean,
    onToggleLock: (seatId: String, currentlyLocked: Boolean) -> Unit,
    onRemoveOccupant: (seatId: String) -> Unit,
    onInspectUserById: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var filter by remember { mutableStateOf("ALL") }
    val profileByUid = remember(allProfiles) { allProfiles.associateBy { it.userId } }
    val occupiedCount = remember(seats) { seats.count { it.occupantUid.isNotBlank() } }
    val emptyCount = remember(seats) { seats.count { it.occupantUid.isBlank() } }
    val filteredSeats = remember(seats, filter) {
        when (filter) {
            "OCCUPIED" -> seats.filter { it.occupantUid.isNotBlank() }
            "EMPTY" -> seats.filter { it.occupantUid.isBlank() }
            else -> seats
        }.sortedBy { it.seatNumber }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Column(modifier = Modifier.testTag("seat_management_dialog")) {
                Text("Seat Management (40 Seats)", color = GoldPrimary, fontWeight = FontWeight.Bold)
                if (!canManage) {
                    Text(
                        "View-only: Only room staff can lock or clear seats.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = filter == "ALL",
                        onClick = { filter = "ALL" },
                        label = { Text("All (${seats.size})") },
                        modifier = Modifier.testTag("seat_filter_all")
                    )
                    FilterChip(
                        selected = filter == "OCCUPIED",
                        onClick = { filter = "OCCUPIED" },
                        label = { Text("Occupied ($occupiedCount)") },
                        modifier = Modifier.testTag("seat_filter_occupied")
                    )
                    FilterChip(
                        selected = filter == "EMPTY",
                        onClick = { filter = "EMPTY" },
                        label = { Text("Empty ($emptyCount)") },
                        modifier = Modifier.testTag("seat_filter_empty")
                    )
                }
                LazyColumn(modifier = Modifier.heightIn(max = 340.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(filteredSeats, key = { it.seatNumber }) { seat ->
                        val isOccupied = seat.occupantUid.isNotBlank()
                        val occProf = profileByUid[seat.occupantUid]
                        val seatId = seat.id.ifBlank { "seat_${seat.seatNumber}" }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = GlassSurface,
                            border = BorderStroke(1.dp, if (seat.locked) GoldPrimary.copy(alpha = 0.65f) else GlassBorder),
                            modifier = Modifier.fillMaxWidth().testTag("seat_mgmt_row_${seat.seatNumber}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(enabled = isOccupied) { onInspectUserById(seat.occupantUid) }
                                        .testTag("seat_mgmt_user_${seat.seatNumber}")
                                ) {
                                    Surface(shape = CircleShape, color = if (seat.seatNumber == 0) GoldPrimary else RoyalPurple) {
                                        Text(
                                            text = "#${seat.seatNumber}",
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (seat.seatNumber == 0) DeepNavyBg else TextPrimary,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = if (isOccupied) (occProf?.nickname ?: seat.occupantName) else if (seat.locked) "Locked Empty Seat" else "Empty Seat",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isOccupied) TextPrimary else TextSecondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (isOccupied) {
                                            Text(
                                                text = "ID: ${occProf?.partyId ?: seat.occupantUid}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldBright
                                            )
                                        }
                                    }
                                }
                                if (canManage) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(
                                            onClick = { onToggleLock(seatId, seat.locked) },
                                            modifier = Modifier.testTag("seat_mgmt_lock_${seat.seatNumber}")
                                        ) {
                                            Text(
                                                text = if (seat.locked) "Unlock" else "Lock",
                                                color = if (seat.locked) EmeraldLive else GoldBright,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (isOccupied) {
                                            TextButton(
                                                onClick = { onRemoveOccupant(seatId) },
                                                modifier = Modifier.testTag("seat_mgmt_remove_${seat.seatNumber}")
                                            ) {
                                                Text(
                                                    text = "Remove",
                                                    color = MagentaGlow,
                                                    style = MaterialTheme.typography.labelSmall,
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
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = GoldPrimary) }
        }
    )
}

@Composable
fun RoomReportDialog(
    room: VoiceRoom,
    onSubmitReport: (reason: String, details: String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedReason by remember { mutableStateOf("Harassment") }
    var details by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("room_report_dialog")
            ) {
                Icon(Icons.Filled.Flag, contentDescription = null, tint = MagentaGlow)
                Text("Report Room", color = GoldPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            SafeImeCleanup()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Reporting \"${room.title}\" (ID: ${room.roomCode.ifBlank { room.id }})", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                if (submitted) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldLive.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, EmeraldLive),
                        modifier = Modifier.fillMaxWidth().testTag("room_report_confirmation")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldLive)
                            Text(
                                "Report submitted! Thank you for helping keep Party Stay safe.",
                                color = TextPrimary,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                } else {
                    Text("Select a reason:", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Harassment", "Spam", "Audio Abuse", "Inappropriate Content", "Scam")) { reason ->
                            FilterChip(
                                selected = selectedReason == reason,
                                onClick = { selectedReason = reason },
                                label = { Text(reason) },
                                modifier = Modifier.testTag("room_report_reason_$reason")
                            )
                        }
                    }
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it.take(300) },
                        label = { Text("Describe the issue (optional)") },
                        maxLines = 3,
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("room_report_details_input")
                    )
                }
            }
        },
        confirmButton = {
            if (submitted) {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                    modifier = Modifier.testTag("room_report_done_button")
                ) { Text("Done", fontWeight = FontWeight.Bold) }
            } else {
                Button(
                    onClick = {
                        onSubmitReport(selectedReason, details.trim())
                        submitted = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MagentaGlow),
                    modifier = Modifier.testTag("room_report_submit_button")
                ) { Text("Submit Report", fontWeight = FontWeight.Bold) }
            }
        },
        dismissButton = {
            if (!submitted) {
                TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
            }
        }
    )
}

@Composable
fun RoomKickManagementDialog(
    bans: List<RoomBan>,
    kickLogs: List<RoomKickLog>,
    allProfiles: List<UserPublicProfile>,
    canUnkick: Boolean,
    onUnkickUser: (String) -> Unit,
    onInspectUserById: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val profileByUid = remember(allProfiles) { allProfiles.associateBy { it.userId } }

    val records = remember(bans, kickLogs) {
        val byUid = linkedMapOf<String, RoomBan>()
        bans.forEach { ban ->
            if (ban.userId.isNotBlank()) byUid[ban.userId] = ban
        }
        kickLogs.forEach { log ->
            if (log.targetUid.isNotBlank() && log.targetUid !in byUid) {
                byUid[log.targetUid] = RoomBan(
                    id = log.targetUid,
                    roomId = log.roomId,
                    userId = log.targetUid,
                    targetName = log.targetName,
                    targetPartyId = log.targetPartyId,
                    targetAvatarKey = log.targetAvatarKey,
                    targetAvatarUri = log.targetAvatarUri,
                    kickedByUid = log.actorUid,
                    kickedByName = log.actorName,
                    kickedByPartyId = log.actorPartyId,
                    kickedByRole = log.actorRole,
                    reason = log.reason,
                    status = log.status.ifBlank { "ACTIVE" },
                    kickedAtMillis = log.createdAtMillis,
                    unbannedByUid = log.unbannedByUid,
                    unbannedByName = log.unbannedByName,
                    unbannedAtMillis = log.unbannedAtMillis
                )
            }
        }
        byUid.values.sortedWith(
            compareByDescending<RoomBan> { it.status.equals("ACTIVE", ignoreCase = true) }
                .thenByDescending { it.kickedAtMillis }
        )
    }

    val filtered = remember(records, searchQuery, profileByUid) {
        val q = searchQuery.trim().lowercase()
        if (q.isBlank()) records
        else records.filter { r ->
            val p = profileByUid[r.userId]
            r.userId.lowercase().contains(q) ||
                r.targetPartyId.lowercase().contains(q) ||
                (p?.partyId?.lowercase()?.contains(q) == true) ||
                r.targetName.lowercase().contains(q) ||
                (p?.nickname?.lowercase()?.contains(q) == true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Column(modifier = Modifier.testTag("kick_management_dialog")) {
                Text("Room Kick Management", color = GoldPrimary, fontWeight = FontWeight.Bold)
                Text(
                    "Kicked users remain banned from this room until unbanned by room staff.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        },
        text = {
            SafeImeCleanup()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search by User ID or username") },
                    singleLine = true,
                    colors = partyFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("kick_mgmt_search_input")
                )
                if (filtered.isEmpty()) {
                    Text(
                        text = if (records.isEmpty()) "No kicked users in this room." else "No kicked users match \"$searchQuery\".",
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 340.dp).testTag("kick_mgmt_list"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(filtered, key = { it.userId }) { entry ->
                            val targetProf = profileByUid[entry.userId]
                            val isActive = entry.status.equals("ACTIVE", ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GlassSurface,
                                border = BorderStroke(1.dp, if (isActive) MagentaGlow.copy(alpha = 0.6f) else GlassBorder),
                                modifier = Modifier.fillMaxWidth().testTag("kick_mgmt_row_${entry.userId}")
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(modifier = Modifier.clickable { onInspectUserById(entry.userId) }) {
                                            FramedAvatar(
                                                avatarUri = targetProf?.avatarUri?.ifBlank { entry.targetAvatarUri } ?: entry.targetAvatarUri,
                                                avatarKey = targetProf?.avatarKey?.ifBlank { entry.targetAvatarKey } ?: entry.targetAvatarKey,
                                                frameId = targetProf?.equippedFrameId.orEmpty(),
                                                vipLevel = targetProf?.vipLevel ?: 0,
                                                size = 36.dp
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entry.targetName.ifBlank { targetProf?.nickname ?: entry.userId },
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.clickable { onInspectUserById(entry.userId) }
                                            )
                                            Text(
                                                text = "ID: ${entry.targetPartyId.ifBlank { targetProf?.partyId ?: entry.userId }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = GoldBright,
                                                modifier = Modifier
                                                    .clickable { onInspectUserById(entry.userId) }
                                                    .testTag("kick_mgmt_user_${entry.userId}")
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (isActive) MagentaGlow.copy(alpha = 0.22f) else EmeraldLive.copy(alpha = 0.2f),
                                            border = BorderStroke(1.dp, if (isActive) MagentaGlow else EmeraldLive),
                                            modifier = Modifier.testTag("kick_mgmt_status_${entry.userId}")
                                        ) {
                                            Text(
                                                text = entry.status.uppercase(),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isActive) MagentaGlow else EmeraldLive,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Kicked by ${entry.kickedByName.ifBlank { "Admin" }} (${entry.kickedByRole.ifBlank { "Staff" }})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanDiamond,
                                        modifier = Modifier
                                            .clickable(enabled = entry.kickedByUid.isNotBlank()) { onInspectUserById(entry.kickedByUid) }
                                            .testTag("kick_mgmt_admin_${entry.userId}")
                                    )
                                    Text("Reason: ${entry.reason}", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                                    Text("Date: ${formatRoomTimestamp(entry.kickedAtMillis)}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    if (isActive && canUnkick) {
                                        Button(
                                            onClick = { onUnkickUser(entry.userId) },
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = DeepNavyBg),
                                            modifier = Modifier.fillMaxWidth().testTag("kick_mgmt_unkick_${entry.userId}")
                                        ) {
                                            Text("Unkick User", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = GoldPrimary) }
        }
    )
}
