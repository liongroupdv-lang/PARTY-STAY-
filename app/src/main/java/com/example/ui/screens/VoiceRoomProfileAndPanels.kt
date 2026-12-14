package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.RoomAnnouncement
import com.example.data.model.RoomKickLog
import com.example.data.model.RoomParticipant
import com.example.data.model.RoomSeat
import com.example.data.model.UserPublicProfile
import com.example.data.model.VoiceRoom
import com.example.ui.components.FramedAvatar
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
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalVelvet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun RoomProfileSidePanel(
    target: UserPublicProfile,
    targetSeat: RoomSeat?,
    isSelf: Boolean,
    isOwnerViewer: Boolean,
    isViewerSuperAdmin: Boolean,
    isHostOrAdmin: Boolean,
    isTargetOwner: Boolean,
    isTargetSuperAdmin: Boolean,
    isTargetRoomAdmin: Boolean,
    onClose: () -> Unit,
    onFollow: () -> Unit,
    onMessage: () -> Unit,
    onSendGift: () -> Unit,
    onKick: () -> Unit,
    onRemoveSeat: (RoomSeat) -> Unit,
    onToggleAdmin: (Boolean) -> Unit,
    onOpenFullProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val hasAdminCrown = isTargetOwner || isTargetSuperAdmin || isTargetRoomAdmin
    val canManageAdmin = (isOwnerViewer || isViewerSuperAdmin) && !isSelf && !isTargetOwner
    val canKickOrRemove = (isOwnerViewer || isViewerSuperAdmin || isHostOrAdmin) && !isSelf && !isTargetOwner

    Surface(
        modifier = modifier.testTag("desktop_profile_card_panel"),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xD9120538),
        border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.75f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Profile Card", style = MaterialTheme.typography.labelLarge, color = GoldBright, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Close Profile Card", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }
            }

            // Golden Wreath Circular Avatar
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(GoldPrimary.copy(alpha = 0.35f), Color.Transparent)))
                    .border(2.8.dp, Brush.sweepGradient(listOf(GoldBright, GoldPrimary, Color(0xFFFF8F00), GoldBright)), CircleShape)
                    .padding(4.dp)
                    .clickable { onOpenFullProfile() }
            ) {
                if (target.avatarUri.isNotBlank()) {
                    AsyncImage(
                        model = target.avatarUri,
                        contentDescription = target.nickname,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    val res = when (target.avatarKey) {
                        "royal_castle" -> R.drawable.img_room_bg_royal_castle_1796668009142
                        "neon_lounge" -> R.drawable.img_room_bg_neon_lounge_1796668010653
                        else -> R.drawable.img_party_stay_fox_icon_1796667990725
                    }
                    Image(
                        painter = painterResource(id = res),
                        contentDescription = target.nickname,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(
                horizontalArrangement = Arrangement.Center,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (hasAdminCrown) {
                    RoomAdminCrownBadge(
                        size = 16.dp,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .testTag("desktop_profile_admin_badge")
                    )
                }
                Text(
                    text = "${target.nickname} ${target.countryFlag}".trim(),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium
                )
                if (target.premiumActive) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldPrimary.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, GoldPrimary),
                        modifier = Modifier
                            .padding(start = 5.dp)
                            .testTag("desktop_profile_premium_badge")
                    ) {
                        Text(
                            text = "★ PREMIUM",
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                VipBadgeChip(target.vipLevel)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.clickable {
                    clipboard.setText(AnnotatedString(target.partyId))
                    Toast.makeText(context, "Copied ID ${target.partyId}", Toast.LENGTH_SHORT).show()
                }
            ) {
                Text("ID: ${target.partyId}", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy ID", tint = GoldBright, modifier = Modifier.size(12.dp))
            }

            if (target.onlineStatus == "online") {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(EmeraldLive))
                    Text("Online", style = MaterialTheme.typography.labelSmall, color = EmeraldLive, fontWeight = FontWeight.Bold)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${target.giftReceivedScore}", color = GoldBright, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text("Gifts", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${target.followersCount}", color = TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text("Fans", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${target.followingCount}", color = TextPrimary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text("Following", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (!isSelf) {
                    Button(
                        onClick = onFollow,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                        modifier = Modifier.weight(1f).height(38.dp).testTag("desktop_profile_follow")
                    ) { Text("Follow", style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                    Button(
                        onClick = onMessage,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonBlue),
                        modifier = Modifier.weight(1f).height(38.dp).testTag("desktop_profile_message")
                    ) { Text("Message", style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                }
            }

            Button(
                onClick = onSendGift,
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                modifier = Modifier.fillMaxWidth().height(38.dp).testTag("desktop_profile_send_gift")
            ) {
                Icon(Icons.Filled.CardGiftcard, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Send Gift", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }

            if (canKickOrRemove) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onKick,
                        colors = ButtonDefaults.buttonColors(containerColor = MagentaGlow),
                        modifier = Modifier.weight(1f).height(38.dp).testTag("desktop_profile_kick_button")
                    ) {
                        Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Kick", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                    if (targetSeat != null) {
                        OutlinedButton(
                            onClick = { onRemoveSeat(targetSeat) },
                            modifier = Modifier.weight(1f).height(38.dp).testTag("desktop_profile_remove_seat_button")
                        ) { Text("Remove Seat", style = MaterialTheme.typography.labelSmall, maxLines = 1, color = TextPrimary) }
                    }
                }
            }

            if (canManageAdmin) {
                Button(
                    onClick = { onToggleAdmin(!isTargetRoomAdmin) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isTargetRoomAdmin) MagentaGlow.copy(alpha = 0.85f) else GoldPrimary,
                        contentColor = if (isTargetRoomAdmin) TextPrimary else DeepNavyBg
                    ),
                    modifier = Modifier.fillMaxWidth().height(38.dp).testTag("desktop_profile_toggle_admin_button")
                ) {
                    Text(if (isTargetRoomAdmin) "Remove Admin" else "Make Admin", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
fun RoomAdminPreviewPanel(
    room: VoiceRoom,
    allProfiles: List<UserPublicProfile>,
    canManage: Boolean,
    onManageClick: () -> Unit,
    onInspectUserById: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profileByUid = allProfiles.associateBy { it.userId }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xBB16063F),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    RoomAdminCrownBadge(size = 15.dp)
                    Text("Room Admin", style = MaterialTheme.typography.labelLarge, color = GoldBright, fontWeight = FontWeight.Bold)
                }
                if (canManage) {
                    Text(
                        text = "Manage >",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanDiamond,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onManageClick() }.testTag("room_admin_manage_button")
                    )
                }
            }

            // Owner + top admins
            val entries = buildList {
                add(Triple(room.ownerId, room.ownerName, "Room Owner"))
                room.superAdminIds.forEach { uid ->
                    val name = profileByUid[uid]?.nickname ?: uid
                    add(Triple(uid, name, "Super Admin"))
                }
                room.adminIds.forEach { uid ->
                    val name = profileByUid[uid]?.nickname ?: uid
                    add(Triple(uid, name, "Admin"))
                }
            }.distinctBy { it.first }.take(3)

            entries.forEach { (uid, name, role) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onInspectUserById(uid) }
                        .padding(vertical = 2.dp)
                        .testTag("room_admin_preview_entry_$uid"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        RoomAdminCrownBadge(size = 12.dp)
                        Text(name, style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Surface(shape = RoundedCornerShape(50), color = GoldPrimary.copy(alpha = 0.2f)) {
                        Text(role, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = GoldBright, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun RoomAnnouncementPreviewPanel(
    room: VoiceRoom,
    announcements: List<RoomAnnouncement>,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latest = announcements.firstOrNull()
    val body = latest?.message?.ifBlank { room.announcement } ?: room.announcement.ifBlank { VoiceRoom.DEFAULT_ANNOUNCEMENT }
    val authorLabel = latest?.let { "${it.authorName} (${it.authorRole})" } ?: "${room.ownerName} (Owner)"

    Surface(
        modifier = modifier.fillMaxWidth().testTag("room_announcement_panel"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xBB16063F),
        border = BorderStroke(1.dp, CyanDiamond.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Filled.Campaign, contentDescription = null, tint = CyanDiamond, modifier = Modifier.size(15.dp))
                    Text("Room Announcement", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "View All >",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onViewAll() }.testTag("room_announcement_view_all_button")
                )
            }
            Text(authorLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = GoldBright, fontWeight = FontWeight.SemiBold)
            Text(body, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun RoomKickLogsPreviewPanel(
    kickLogs: List<RoomKickLog>,
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth().testTag("room_kick_logs_panel"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xBB16063F),
        border = BorderStroke(1.dp, MagentaGlow.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Filled.Gavel, contentDescription = null, tint = MagentaGlow, modifier = Modifier.size(15.dp))
                    Text("Kick Logs", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "View All >",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onViewAll() }.testTag("room_kick_logs_view_all_button")
                )
            }
            if (kickLogs.isEmpty()) {
                Text("No kick actions recorded.", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            } else {
                kickLogs.take(2).forEach { log ->
                    Text(
                        text = "${log.actorName} (ID: ${log.actorPartyId}) kicked ${log.targetName}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun JoinSeatConfirmDialog(
    seat: RoomSeat,
    onConfirmJoin: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().testTag("join_seat_confirm_dialog")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.EventSeat, contentDescription = null, tint = GoldBright)
                    Text("Seat #${seat.seatNumber}", color = GoldPrimary, fontWeight = FontWeight.Bold)
                }
                Surface(shape = RoundedCornerShape(50), color = EmeraldLive.copy(alpha = 0.2f), border = BorderStroke(1.dp, EmeraldLive)) {
                    Text("Available", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = EmeraldLive, fontWeight = FontWeight.Bold)
                }
            }
        },
        text = {
            Text(
                text = "Join Seat #${seat.seatNumber} to speak live on the Party Stay stage.",
                color = TextPrimary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmJoin,
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                modifier = Modifier.testTag("confirm_join_seat_button")
            ) { Text("Join Seat", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_join_seat_button")
            ) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun OwnSeatActionDialog(
    seat: RoomSeat,
    onLeaveSeat: () -> Unit,
    onToggleMute: () -> Unit,
    onChangeSeat: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Text("Your Seat #${seat.seatNumber}", color = GoldPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("own_seat_dialog"))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onToggleMute,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("own_seat_mute_button")
                ) {
                    Icon(if (seat.muted) Icons.Filled.Mic else Icons.Filled.MicOff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (seat.muted) "Unmute" else "Mute", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onChangeSeat,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("own_seat_change_button")
                ) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = CyanDiamond, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Change Seat", color = CyanDiamond, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onLeaveSeat,
                    colors = ButtonDefaults.buttonColors(containerColor = MagentaGlow),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("own_seat_leave_button")
                ) {
                    Icon(Icons.Filled.PersonRemove, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Leave Seat", fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = GoldPrimary) }
        }
    )
}

@Composable
fun RoomAdminManagementDialog(
    room: VoiceRoom,
    participants: List<RoomParticipant>,
    allProfiles: List<UserPublicProfile>,
    isOwner: Boolean,
    isViewerSuperAdmin: Boolean = false,
    onSetSuperAdmin: (uid: String, assign: Boolean) -> Unit,
    onSetAdmin: (uid: String, assign: Boolean) -> Unit,
    onSetModerator: (uid: String, assign: Boolean) -> Unit,
    onInspectUserById: (String) -> Unit = {},
    onDismiss: () -> Unit
) {
    val canManage = isOwner || isViewerSuperAdmin
    val ownerProfile = remember(room, allProfiles, participants) {
        allProfiles.firstOrNull { it.userId == room.ownerId }
            ?: participants.firstOrNull { it.uid == room.ownerId }?.let {
                UserPublicProfile(userId = it.uid, partyId = it.partyId, nickname = it.displayName, avatarKey = it.avatarKey)
            }
            ?: UserPublicProfile(userId = room.ownerId, partyId = room.roomCode.ifBlank { room.ownerId }, nickname = room.ownerName, avatarKey = room.ownerAvatarKey)
    }
    val candidates = remember(participants, allProfiles, room) {
        val fromParticipants = participants.mapNotNull { p ->
            allProfiles.firstOrNull { it.userId == p.uid } ?: UserPublicProfile(
                userId = p.uid,
                partyId = p.partyId,
                nickname = p.displayName,
                avatarKey = p.avatarKey
            )
        }
        (fromParticipants + allProfiles).distinctBy { it.userId }.filter { it.userId != room.ownerId }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Column(modifier = Modifier.testTag("admin_mgr_dialog")) {
                Text("Room Admin Management", color = GoldPrimary, fontWeight = FontWeight.Bold)
                if (!canManage) {
                    Text(
                        "View-only: Only Room Owner or Super Admin can modify roles.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 360.dp).testTag("admin_mgr_list"), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item(key = "owner_section") {
                    Text("Room Owner", style = MaterialTheme.typography.labelMedium, color = GoldBright, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GoldPrimary.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onInspectUserById(ownerProfile.userId) }
                            .testTag("admin_mgr_owner_row")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FramedAvatar(ownerProfile.avatarUri, ownerProfile.avatarKey, ownerProfile.equippedFrameId, ownerProfile.vipLevel, size = 34.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    RoomAdminCrownBadge(size = 12.dp)
                                    Text(ownerProfile.nickname, color = TextPrimary, fontWeight = FontWeight.Bold)
                                }
                                Text("ID: ${ownerProfile.partyId}", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                            }
                            Surface(shape = RoundedCornerShape(50), color = GoldPrimary.copy(alpha = 0.25f)) {
                                Text("Owner", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = GoldBright, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item(key = "staff_header") {
                    Text("Super Admins, Admins & Moderators", style = MaterialTheme.typography.labelMedium, color = CyanDiamond, fontWeight = FontWeight.Bold)
                }
                items(candidates, key = { it.userId }) { user ->
                    val isSuper = user.userId in room.superAdminIds
                    val isAdmin = user.userId in room.adminIds
                    val isMod = user.userId in room.moderatorIds
                    val currentRole = when {
                        isSuper -> "Super Admin"
                        isAdmin -> "Admin"
                        isMod -> "Moderator"
                        else -> "Member"
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = GlassSurface, border = BorderStroke(1.dp, GlassBorder)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onInspectUserById(user.userId) }
                                    .testTag("admin_mgr_user_${user.userId}")
                            ) {
                                FramedAvatar(user.avatarUri, user.avatarKey, user.equippedFrameId, user.vipLevel, size = 34.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${user.countryFlag} ${user.nickname}".trim(), color = TextPrimary, fontWeight = FontWeight.Bold)
                                    Text("ID: ${user.partyId}", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                                }
                                Surface(shape = RoundedCornerShape(50), color = RoyalPurple.copy(alpha = 0.55f)) {
                                    Text(currentRole, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = GoldBright, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (canManage) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                                    if (isOwner) {
                                        OutlinedButton(
                                            onClick = { onSetSuperAdmin(user.userId, !isSuper) },
                                            modifier = Modifier.weight(1f).testTag("mgr_superadmin_${user.userId}")
                                        ) {
                                            Text(if (isSuper) "-Super" else "+Super", style = MaterialTheme.typography.labelSmall, color = if (isSuper) MagentaGlow else GoldBright)
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onSetAdmin(user.userId, !isAdmin) },
                                        modifier = Modifier.weight(1f).testTag("mgr_admin_${user.userId}")
                                    ) {
                                        Text(if (isAdmin) "-Admin" else "+Admin", style = MaterialTheme.typography.labelSmall, color = if (isAdmin) MagentaGlow else CyanDiamond)
                                    }
                                    OutlinedButton(
                                        onClick = { onSetModerator(user.userId, !isMod) },
                                        modifier = Modifier.weight(1f).testTag("mgr_mod_${user.userId}")
                                    ) {
                                        Text(if (isMod) "-Mod" else "+Mod", style = MaterialTheme.typography.labelSmall, color = if (isMod) MagentaGlow else EmeraldLive)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = GoldPrimary) }
        }
    )
}

@Composable
fun RoomAnnouncementsDialog(
    room: VoiceRoom,
    announcements: List<RoomAnnouncement>,
    canManage: Boolean,
    onSaveAnnouncement: (existingId: String, message: String) -> Unit,
    onDeleteAnnouncement: (id: String) -> Unit,
    onDismiss: () -> Unit
) {
    var editingId by remember { mutableStateOf("") }
    var draftMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Text("Room Announcements", color = GoldPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("room_announcements_dialog"))
        },
        text = {
            SafeImeCleanup()
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (canManage) {
                    OutlinedTextField(
                        value = draftMessage,
                        onValueChange = { draftMessage = it.take(240) },
                        label = { Text(if (editingId.isBlank()) "Post new announcement" else "Edit announcement") },
                        maxLines = 3,
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("room_announcement_draft_input")
                    )
                    Button(
                        onClick = {
                            if (draftMessage.isNotBlank()) {
                                onSaveAnnouncement(editingId, draftMessage.trim())
                                editingId = ""
                                draftMessage = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                        modifier = Modifier.fillMaxWidth().testTag("room_announcement_save_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (editingId.isBlank()) "Post Announcement" else "Update Announcement", fontWeight = FontWeight.Bold)
                    }
                }
                LazyColumn(
                    modifier = Modifier.heightIn(max = 260.dp).testTag("room_announcements_list"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (announcements.isEmpty()) {
                        item {
                            Text(room.announcement.ifBlank { VoiceRoom.DEFAULT_ANNOUNCEMENT }, color = TextPrimary)
                        }
                    } else {
                        items(announcements, key = { it.id }) { ann ->
                            Surface(shape = RoundedCornerShape(12.dp), color = GlassSurface, border = BorderStroke(1.dp, GlassBorder)) {
                                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${ann.authorName} (${ann.authorRole})", style = MaterialTheme.typography.labelMedium, color = GoldBright, fontWeight = FontWeight.Bold)
                                        if (canManage) {
                                            Row {
                                                IconButton(onClick = { editingId = ann.id; draftMessage = ann.message }, modifier = Modifier.size(28.dp)) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = CyanDiamond, modifier = Modifier.size(16.dp))
                                                }
                                                IconButton(onClick = { onDeleteAnnouncement(ann.id) }, modifier = Modifier.size(28.dp)) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MagentaGlow, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                    Text(ann.message, color = TextPrimary, style = MaterialTheme.typography.bodySmall)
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
fun RoomKickLogsDialog(
    kickLogs: List<RoomKickLog>,
    allProfiles: List<UserPublicProfile> = emptyList(),
    canClear: Boolean,
    canUnkick: Boolean = canClear,
    onUnkickUser: (String) -> Unit = {},
    onInspectUserById: (String) -> Unit = {},
    onClearLogs: () -> Unit,
    onDismiss: () -> Unit
) {
    val profileByUid = remember(allProfiles) { allProfiles.associateBy { it.userId } }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = RoyalVelvet,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth().testTag("room_kick_logs_dialog"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Room Kick Logs", color = GoldPrimary, fontWeight = FontWeight.Bold)
                if (canClear && kickLogs.isNotEmpty()) {
                    TextButton(
                        onClick = onClearLogs,
                        modifier = Modifier.testTag("clear_kick_logs_button")
                    ) { Text("Clear Logs", color = MagentaGlow) }
                }
            }
        },
        text = {
            if (kickLogs.isEmpty()) {
                Text("No kick actions recorded for this room.", color = TextSecondary)
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(kickLogs, key = { it.id }) { log ->
                        val targetProf = profileByUid[log.targetUid]
                        val status = log.status.ifBlank { "ACTIVE" }.uppercase()
                        val isActiveBan = status == "ACTIVE"
                        Surface(shape = RoundedCornerShape(12.dp), color = GlassSurface, border = BorderStroke(1.dp, if (isActiveBan) MagentaGlow.copy(alpha = 0.55f) else GlassBorder)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(modifier = Modifier.clickable { onInspectUserById(log.targetUid) }) {
                                        FramedAvatar(
                                            avatarUri = targetProf?.avatarUri?.ifBlank { log.targetAvatarUri } ?: log.targetAvatarUri,
                                            avatarKey = targetProf?.avatarKey?.ifBlank { log.targetAvatarKey } ?: log.targetAvatarKey,
                                            frameId = targetProf?.equippedFrameId.orEmpty(),
                                            vipLevel = targetProf?.vipLevel ?: 0,
                                            size = 36.dp
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = log.targetName.ifBlank { targetProf?.nickname ?: log.targetUid },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clickable { onInspectUserById(log.targetUid) }
                                        )
                                        Text(
                                            text = "ID: ${log.targetPartyId.ifBlank { targetProf?.partyId ?: log.targetUid }}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldBright,
                                            modifier = Modifier
                                                .clickable { onInspectUserById(log.targetUid) }
                                                .testTag("kick_log_target_${log.id}")
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isActiveBan) MagentaGlow.copy(alpha = 0.22f) else EmeraldLive.copy(alpha = 0.18f),
                                        border = BorderStroke(1.dp, if (isActiveBan) MagentaGlow else EmeraldLive),
                                        modifier = Modifier.testTag("kick_log_status_${log.id}")
                                    ) {
                                        Text(
                                            text = status,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isActiveBan) MagentaGlow else EmeraldLive,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }

                                Text(
                                    text = "Kicked by ${log.actorName} (${log.actorRole}) • ID: ${log.actorPartyId.ifBlank { log.actorUid }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanDiamond,
                                    modifier = Modifier
                                        .clickable { onInspectUserById(log.actorUid) }
                                        .testTag("kick_log_actor_${log.id}")
                                )
                                Text("Reason: ${log.reason}", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                                Text(
                                    text = formatRoomTimestamp(log.createdAtMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                if (!isActiveBan && log.unbannedByName.isNotBlank()) {
                                    Text(
                                        text = "Unbanned by ${log.unbannedByName} • ${formatRoomTimestamp(log.unbannedAtMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldLive
                                    )
                                }
                                if (isActiveBan && canUnkick) {
                                    OutlinedButton(
                                        onClick = { onUnkickUser(log.targetUid) },
                                        border = BorderStroke(1.dp, EmeraldLive),
                                        modifier = Modifier.fillMaxWidth().testTag("kick_log_unkick_${log.id}")
                                    ) {
                                        Text("Unkick User", color = EmeraldLive, fontWeight = FontWeight.Bold)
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
