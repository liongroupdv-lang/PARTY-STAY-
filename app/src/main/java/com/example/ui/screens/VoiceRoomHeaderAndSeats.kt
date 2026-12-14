package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SouthWest
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.RoomSeat
import com.example.data.model.UserPublicProfile
import com.example.data.model.VoiceRoom
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow
import com.example.ui.theme.NeonBlueGlow
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalVelvet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatRoomHeat(score: Long): String = when {
    score >= 1_000_000L -> String.format(Locale.US, "%.1fM", score / 1_000_000.0)
    score >= 1_000L -> String.format(Locale.US, "%.1fK", score / 1_000.0)
    else -> score.toString()
}

fun formatRoomTimestamp(millis: Long): String {
    if (millis <= 0L) return "Live Today"
    val fmt = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US)
    return fmt.format(Date(millis))
}

@Composable
fun RoomAdminCrownBadge(
    modifier: Modifier = Modifier,
    size: Dp = 14.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val crown = Path().apply {
            moveTo(w * 0.12f, h * 0.78f)
            lineTo(w * 0.08f, h * 0.28f)
            lineTo(w * 0.34f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.14f)
            lineTo(w * 0.66f, h * 0.50f)
            lineTo(w * 0.92f, h * 0.28f)
            lineTo(w * 0.88f, h * 0.78f)
            close()
        }
        drawPath(
            path = crown,
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF394), GoldPrimary, Color(0xFFD97706)))
        )
        drawPath(
            path = crown,
            color = Color(0xFF78350F),
            style = Stroke(width = (w * 0.08f).coerceAtLeast(1f))
        )
    }
}

@Composable
private fun CircularSeatPhoto(
    avatarUri: String,
    avatarKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (avatarUri.isNotBlank()) {
        AsyncImage(
            model = avatarUri,
            contentDescription = contentDescription,
            modifier = modifier.fillMaxSize().clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        val resId = when (avatarKey) {
            "royal_castle" -> R.drawable.img_room_bg_royal_castle_1796668009142
            "neon_lounge" -> R.drawable.img_room_bg_neon_lounge_1796668010653
            else -> R.drawable.img_party_stay_fox_icon_1796667990725
        }
        Image(
            painter = painterResource(id = resId),
            contentDescription = contentDescription,
            modifier = modifier.fillMaxSize().clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun VoiceRoomTopHeader(
    room: VoiceRoom,
    onlineCount: Int,
    isOwnerOrSuper: Boolean,
    isAdminOrHost: Boolean,
    showMenu: Boolean,
    onDismissMenu: () -> Unit,
    onOpenMenu: () -> Unit,
    onMinimize: () -> Unit,
    onShowOnline: () -> Unit,
    onShare: () -> Unit,
    onOpenOwnerProfile: () -> Unit = {},
    onShowRoomInfo: () -> Unit,
    onShowAnnouncements: () -> Unit,
    onShowRoomSettings: () -> Unit,
    onShowSeatManagement: () -> Unit,
    onShowAdminManagement: () -> Unit,
    onShowKickLogs: () -> Unit,
    onReportRoom: () -> Unit,
    onShowKickManagement: () -> Unit = {},
    onCloseOrExitRoom: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0x9919074D))
                    .border(1.dp, Color(0xFFB366FF), CircleShape)
                    .clickable { onMinimize() }
                    .testTag("room_back_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Minimize Room", tint = Color.White, modifier = Modifier.size(20.dp))
            }

            // Room Crest ("0" + Party Stay)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(RoyalPurple, DeepNavyBg)))
                    .border(1.8.dp, GoldPrimary, CircleShape)
                    .clickable { onShowRoomInfo() }
                    .testTag("room_header_crest"),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("0", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = GoldBright, fontWeight = FontWeight.ExtraBold)
                        RoomAdminCrownBadge(size = 9.dp)
                    }
                    Text("Party\nStay", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 8.sp), color = Color.White, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable { onShowRoomInfo() }
                ) {
                    Text(
                        text = room.title.ifBlank { "Party Stay" },
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false).testTag("room_header_title")
                    )
                    Icon(Icons.Filled.Verified, contentDescription = "Verified Room", tint = CyanDiamond, modifier = Modifier.size(15.dp))
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "ID: ${room.roomCode.ifBlank { room.ownerId }}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = GoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { onShowRoomInfo() }.testTag("room_header_id")
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldPrimary.copy(alpha = 0.18f),
                        border = BorderStroke(0.8.dp, GoldPrimary.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .clickable { onOpenOwnerProfile() }
                            .testTag("room_header_owner_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            RoomAdminCrownBadge(size = 9.dp)
                            Text(
                                text = room.ownerName.ifBlank { "Owner" },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Heat", tint = Color(0xFFFF8A00), modifier = Modifier.size(12.dp))
                        Text(formatRoomHeat(room.heatScore), style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        RoomAdminCrownBadge(size = 11.dp)
                        Text("Lv ${room.roomLevel}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = GoldBright, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xAA1B0A56),
                border = BorderStroke(1.dp, Color(0xFFB366FF)),
                modifier = Modifier
                    .clickable { onShowOnline() }
                    .testTag("room_online_count_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.People, contentDescription = "Online Users", tint = Color.White, modifier = Modifier.size(14.dp))
                    Text("$onlineCount Online", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xAA1B0A56))
                    .border(1.dp, CyanDiamond.copy(alpha = 0.7f), CircleShape)
                    .clickable { onShare() }
                    .testTag("room_share_header_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Share, contentDescription = "Share Room", tint = Color.White, modifier = Modifier.size(18.dp))
            }

            Box {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xAA1B0A56))
                        .border(1.dp, GoldPrimary.copy(alpha = 0.7f), CircleShape)
                        .clickable { onOpenMenu() }
                        .testTag("room_more_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Room Menu", tint = Color.White, modifier = Modifier.size(18.dp))
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = onDismissMenu,
                    modifier = Modifier.background(RoyalVelvet)
                ) {
                    DropdownMenuItem(
                        text = { Text("Room Information", color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null, tint = GoldBright) },
                        onClick = { onDismissMenu(); onShowRoomInfo() },
                        modifier = Modifier.testTag("menu_room_info")
                    )
                    DropdownMenuItem(
                        text = { Text("Room Announcement", color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Filled.Campaign, contentDescription = null, tint = CyanDiamond) },
                        onClick = { onDismissMenu(); onShowAnnouncements() },
                        modifier = Modifier.testTag("menu_room_announcement")
                    )
                    DropdownMenuItem(
                        text = { Text("Room Settings", color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Filled.Settings, contentDescription = null, tint = GoldBright) },
                        onClick = { onDismissMenu(); onShowRoomSettings() },
                        modifier = Modifier.testTag("menu_room_settings")
                    )
                    DropdownMenuItem(
                        text = { Text("Seat Management", color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Filled.EventSeat, contentDescription = null, tint = NeonBlueGlow) },
                        onClick = { onDismissMenu(); onShowSeatManagement() },
                        modifier = Modifier.testTag("menu_seat_management")
                    )
                    DropdownMenuItem(
                        text = { Text("Room Admin Management", color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = GoldPrimary) },
                        onClick = { onDismissMenu(); onShowAdminManagement() },
                        modifier = Modifier.testTag("menu_admin_management")
                    )
                    DropdownMenuItem(
                        text = { Text("Kick Logs", color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Filled.Gavel, contentDescription = null, tint = MagentaGlow) },
                        onClick = { onDismissMenu(); onShowKickLogs() },
                        modifier = Modifier.testTag("menu_kick_logs")
                    )
                    DropdownMenuItem(
                        text = { Text("Report Room", color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Filled.Flag, contentDescription = null, tint = GoldBright) },
                        onClick = { onDismissMenu(); onReportRoom() },
                        modifier = Modifier.testTag("menu_report_room")
                    )
                    DropdownMenuItem(
                        text = { Text("Room Kick Management", color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Filled.Block, contentDescription = null, tint = MagentaGlow) },
                        onClick = { onDismissMenu(); onShowKickManagement() },
                        modifier = Modifier.testTag("menu_kick_management")
                    )
                    HorizontalDivider(color = GlassBorder)
                    DropdownMenuItem(
                        text = { Text("Minimize Room", color = TextPrimary) },
                        leadingIcon = { Icon(Icons.Filled.SouthWest, contentDescription = null, tint = CyanDiamond) },
                        onClick = { onDismissMenu(); onMinimize() },
                        modifier = Modifier.testTag("menu_minimize_room")
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isOwnerOrSuper) "Close Room" else "Exit Room",
                                color = MagentaGlow,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isOwnerOrSuper) Icons.Filled.Close else Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = null,
                                tint = MagentaGlow
                            )
                        },
                        onClick = { onDismissMenu(); onCloseOrExitRoom() },
                        modifier = Modifier.testTag(if (isOwnerOrSuper) "menu_close_room" else "menu_exit_room")
                    )
                }
            }
        }
    }
}

@Composable
fun VoiceRoom40SeatsSection(
    room: VoiceRoom,
    seats: List<RoomSeat>,
    allProfiles: List<UserPublicProfile>,
    neonPulse: Float,
    isSpeakingUser: (String) -> Boolean,
    onSeatClick: (RoomSeat) -> Unit
) {
    val seat0 = seats.firstOrNull { it.seatNumber == 0 } ?: RoomSeat(
        id = "seat_0",
        roomId = room.id,
        seatNumber = 0,
        occupantUid = room.ownerId,
        occupantName = room.ownerName,
        occupantAvatarKey = room.ownerAvatarKey,
        occupantAvatarUri = room.roomAvatarUri,
        occupantVipLevel = room.roomLevel,
        occupantIsPremium = allProfiles.firstOrNull { it.userId == room.ownerId }?.premiumActive ?: false,
        hostUid = room.ownerId
    )
    val regularSeats = (1..39).map { num ->
        seats.firstOrNull { it.seatNumber == num } ?: RoomSeat(
            id = "seat_$num",
            roomId = room.id,
            seatNumber = num
        )
    }
    val profileByUid = allProfiles.associateBy { it.userId }

    Column(
        modifier = Modifier.fillMaxWidth().testTag("room_40_seats_section"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Seat 0 centered directly above Column 3 of the 5-column seat grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top
        ) {
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val occUid = seat0.occupantUid
                val occProf = profileByUid[occUid]
                val isOccupantAdminOrOwner = occUid.isNotBlank() && (
                    occUid == room.ownerId ||
                        occUid in room.superAdminIds ||
                        occUid in room.adminIds
                    )
                OwnerSeatZeroSlot(
                    seat = seat0,
                    occupantName = occProf?.nickname ?: seat0.occupantName,
                    occupantAvatarUri = occProf?.avatarUri?.ifBlank { seat0.occupantAvatarUri } ?: seat0.occupantAvatarUri,
                    occupantAvatarKey = occProf?.avatarKey?.ifBlank { seat0.occupantAvatarKey } ?: seat0.occupantAvatarKey,
                    isAdminOrOwner = isOccupantAdminOrOwner,
                    isPremium = occUid.isNotBlank() && (occProf?.premiumActive ?: seat0.occupantIsPremium),
                    isSpeaking = occUid.isNotBlank() && isSpeakingUser(occUid),
                    onClick = { onSeatClick(seat0) }
                )
            }
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.weight(1f))
        }

        // Seats 1-39 in 5-column alignment
        val rows = regularSeats.chunked(5)
        rows.forEach { rowSeats ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Top
            ) {
                rowSeats.forEach { seat ->
                    val occProf = profileByUid[seat.occupantUid]
                    val isAdminOrOwner = seat.occupantUid.isNotBlank() && (
                        seat.occupantUid == room.ownerId ||
                            seat.occupantUid in room.superAdminIds ||
                            seat.occupantUid in room.adminIds
                        )
                    val isPremium = seat.occupantUid.isNotBlank() && (occProf?.premiumActive ?: seat.occupantIsPremium)
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                        RegularCircularSeatSlot(
                            seat = seat,
                            avatarUri = occProf?.avatarUri?.ifBlank { seat.occupantAvatarUri } ?: seat.occupantAvatarUri,
                            avatarKey = occProf?.avatarKey?.ifBlank { seat.occupantAvatarKey } ?: seat.occupantAvatarKey,
                            isAdmin = isAdminOrOwner,
                            isPremium = isPremium,
                            isSpeaking = seat.occupantUid.isNotBlank() && isSpeakingUser(seat.occupantUid),
                            neonPulse = neonPulse,
                            onClick = { onSeatClick(seat) }
                        )
                    }
                }
                repeat(5 - rowSeats.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OwnerSeatZeroSlot(
    seat: RoomSeat,
    occupantName: String,
    occupantAvatarUri: String,
    occupantAvatarKey: String,
    isAdminOrOwner: Boolean,
    isPremium: Boolean,
    isSpeaking: Boolean,
    onClick: () -> Unit
) {
    val isOccupied = seat.occupantUid.isNotBlank()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("mic_seat_0")
    ) {
        // ONLY ONE circular golden frame with integrated crown & 0 badge — ZERO extra mic icons/frames!
        Box(
            modifier = Modifier
                .widthIn(max = 68.dp)
                .fillMaxWidth()
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            if (isOccupied) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(
                            width = if (isSpeaking) 3.dp else 2.5.dp,
                            brush = Brush.sweepGradient(
                                if (isSpeaking) listOf(EmeraldLive, GoldBright, EmeraldLive)
                                else listOf(GoldBright, Color(0xFFFF9800), GoldPrimary, GoldBright)
                            ),
                            shape = CircleShape
                        )
                        .padding(3.dp)
                ) {
                    CircularSeatPhoto(
                        avatarUri = occupantAvatarUri,
                        avatarKey = occupantAvatarKey,
                        contentDescription = "$occupantName Seat 0"
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color(0x991A064D))
                        .border(
                            width = 2.2.dp,
                            brush = Brush.sweepGradient(listOf(GoldBright, Color(0xFFFF9800), GoldPrimary, GoldBright)),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (seat.locked) Icons.Filled.Lock else Icons.Filled.Add,
                        contentDescription = if (seat.locked) "Locked Seat 0" else "Tap to join Seat 0",
                        tint = GoldBright,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Integrated Seat 0 number badge on upper-left of the single ring
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(19.dp)
                    .clip(CircleShape)
                    .background(GoldPrimary)
                    .border(1.dp, DeepNavyBg, CircleShape)
                    .testTag("mic_seat_number_0"),
                contentAlignment = Alignment.Center
            ) {
                Text("0", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = DeepNavyBg, fontWeight = FontWeight.Black)
            }

            if (isOccupied && isAdminOrOwner) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(DeepNavyBg.copy(alpha = 0.85f))
                        .border(1.dp, GoldPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    RoomAdminCrownBadge(size = 11.dp)
                }
            }

            if (isOccupied && seat.muted) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(17.dp)
                        .clip(CircleShape)
                        .background(MagentaGlow)
                        .border(1.dp, DeepNavyBg, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.MicOff, contentDescription = "Muted", tint = Color.White, modifier = Modifier.size(10.dp))
                }
            }
        }

        Spacer(Modifier.height(3.dp))
        if (isOccupied) {
            FlowRow(
                horizontalArrangement = Arrangement.Center,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isAdminOrOwner) {
                    RoomAdminCrownBadge(
                        size = 11.dp,
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .testTag("seat_admin_badge_0")
                    )
                }
                Text(
                    text = occupantName,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = GoldBright,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isPremium) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldPrimary.copy(alpha = 0.25f),
                        border = BorderStroke(0.8.dp, GoldPrimary),
                        modifier = Modifier
                            .padding(start = 2.dp)
                            .testTag("seat_premium_badge_0")
                    ) {
                        Text(
                            text = "★ PREMIUM",
                            modifier = Modifier.padding(horizontal = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        } else {
            Text(
                text = if (seat.locked) "Locked" else "Tap to Join",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                color = if (seat.locked) GoldPrimary else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RegularCircularSeatSlot(
    seat: RoomSeat,
    avatarUri: String,
    avatarKey: String,
    isAdmin: Boolean,
    isPremium: Boolean,
    isSpeaking: Boolean,
    neonPulse: Float,
    onClick: () -> Unit
) {
    val isOccupied = seat.occupantUid.isNotBlank()
    val ringColors = when {
        isSpeaking -> listOf(EmeraldLive, CyanDiamond, EmeraldLive)
        isOccupied -> listOf(Color(0xFFFF46EC), Color(0xFF9136FF), Color(0xFF00E5FF), Color(0xFFFF46EC))
        else -> listOf(Color(0xFF9F4BFF).copy(alpha = 0.78f * neonPulse), Color(0xFF3E189C))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("mic_seat_${seat.seatNumber}")
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 58.dp)
                .fillMaxWidth()
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {
            if (isOccupied) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .border(2.dp, Brush.sweepGradient(ringColors), CircleShape)
                        .padding(2.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularSeatPhoto(
                        avatarUri = avatarUri,
                        avatarKey = avatarKey,
                        contentDescription = seat.occupantName
                    )
                }
                if (seat.muted) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(MagentaGlow)
                            .border(1.dp, DeepNavyBg, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.MicOff, contentDescription = "Muted", tint = Color.White, modifier = Modifier.size(9.dp))
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color(0x8814044A))
                        .border(1.6.dp, Brush.linearGradient(ringColors), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (seat.locked) Icons.Filled.Lock else Icons.Filled.Add,
                        contentDescription = if (seat.locked) "Locked seat ${seat.seatNumber}" else "Tap to join seat ${seat.seatNumber}",
                        tint = if (seat.locked) GoldPrimary else Color(0xFFD6B8FF),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Seat number badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color(0xD91A064D))
                    .border(0.8.dp, Color(0xFFB366FF), CircleShape)
                    .testTag("mic_seat_number_${seat.seatNumber}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${seat.seatNumber}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(2.dp))
        if (isOccupied) {
            FlowRow(
                horizontalArrangement = Arrangement.Center,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isAdmin) {
                    RoomAdminCrownBadge(
                        size = 10.dp,
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .testTag("seat_admin_badge_${seat.seatNumber}")
                    )
                }
                Text(
                    text = seat.occupantName,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isPremium) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldPrimary.copy(alpha = 0.25f),
                        border = BorderStroke(0.8.dp, GoldPrimary),
                        modifier = Modifier
                            .padding(start = 2.dp)
                            .testTag("seat_premium_badge_${seat.seatNumber}")
                    ) {
                        Text(
                            text = "★ PREMIUM",
                            modifier = Modifier.padding(horizontal = 3.dp),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                            color = GoldBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        } else {
            Text(
                text = if (seat.locked) "Locked" else "Tap to Join",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                color = if (seat.locked) GoldPrimary else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
