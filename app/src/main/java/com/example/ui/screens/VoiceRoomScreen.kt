package com.example.ui.screens

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SouthWest
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AudioVoiceEngine
import com.example.core.agora.AgoraConnectionStatus
import com.example.core.agora.AgoraTokenClient
import com.example.core.agora.AgoraVoiceState
import com.example.data.model.InventoryItem
import com.example.data.model.RoomMessage
import com.example.data.model.RoomParticipant
import com.example.data.model.RoomSeat
import com.example.data.model.StoreCatalogItem
import com.example.data.model.UserAccount
import com.example.data.model.UserPublicProfile
import com.example.data.model.VoiceRoom
import com.example.ui.components.CatalogItemIcon
import com.example.ui.components.CountryFlagGraphic
import com.example.ui.components.FramedAvatar
import com.example.ui.components.RoomAdminShieldBadge
import com.example.ui.components.SafeImeCleanup
import com.example.ui.components.VipBadgeChip
import com.example.ui.viewmodel.PartyViewModel.RoomEntranceEvent
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueGlow
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalVelvet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun VoiceRoomScreen(
    room: VoiceRoom,
    seats: List<RoomSeat>,
    messages: List<RoomMessage>,
    participants: List<RoomParticipant>,
    allProfiles: List<UserPublicProfile>,
    currentProfile: UserPublicProfile,
    account: UserAccount,
    catalog: List<StoreCatalogItem>,
    inventory: List<InventoryItem>,
    latestGiftBurst: RoomMessage?,
    latestEntranceEvent: RoomEntranceEvent? = null,
    isSystemAdmin: Boolean,
    audioEngine: AudioVoiceEngine,
    agoraVoiceState: AgoraVoiceState = AgoraVoiceState(),
    onMicPermissionResult: (Boolean) -> Unit = {},
    onToggleSpeakerMute: () -> Unit = {},
    onRetryVoiceConnection: () -> Unit = {},
    onClearGiftBurst: () -> Unit,
    onClearEntranceBanner: () -> Unit = {},
    onMinimizeRoom: () -> Unit,
    onLeaveRoom: () -> Unit,
    onCloseRoom: () -> Unit,
    onTakeSeat: (String) -> Unit,
    onLeaveSeat: (String) -> Unit,
    onToggleMute: (String, Boolean) -> Unit,
    onToggleLock: (String, Boolean) -> Unit,
    onInviteToSeat: (String, UserPublicProfile) -> Unit,
    onBlockUser: (String) -> Unit,
    onSetRoomAdmin: (targetUid: String, assign: Boolean) -> Unit,
    onSetRoomCoHost: (targetUid: String, assign: Boolean) -> Unit = { _, _ -> },
    onUpdateRoomFullInfo: (
        title: String,
        announcement: String,
        dpUri: String,
        coverUri: String,
        bgTheme: String,
        seatCount: Int,
        pass: String,
        adminCanEditInfo: Boolean
    ) -> Unit,
    onSendMessage: (String) -> Unit,
    onPlayGamePoints: (Long) -> Unit,
    onSendGift: (recipientUid: String, recipientName: String, gift: StoreCatalogItem, qty: Int, fromBackpack: Boolean) -> Unit,
    onFollowUser: (UserPublicProfile) -> Unit,
    onChatUser: (UserPublicProfile) -> Unit,
    onOpenUserProfile: (UserPublicProfile) -> Unit,
    onReportUser: (String, String) -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val isOwner = room.ownerId == currentProfile.userId
    val isRoomAdmin = currentProfile.userId in room.adminIds
    val isHostOrAdmin = isOwner || isRoomAdmin || currentProfile.userId in room.coHostIds
    val mySeat = seats.firstOrNull { it.occupantUid == currentProfile.userId }
    val micAmplitude by audioEngine.micAmplitude.collectAsStateWithLifecycle()
    val isLocalSpeaking by audioEngine.isSpeaking.collectAsStateWithLifecycle()

    var chatInput by remember { mutableStateOf("") }
    var showEmojiStrip by remember { mutableStateOf(false) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showOnlineSheet by remember { mutableStateOf(false) }
    var showRoomInfoDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var showTasksDialog by remember { mutableStateOf(false) }
    var showGamesDialog by remember { mutableStateOf(false) }
    var showThreeDotMenu by remember { mutableStateOf(false) }
    var showCapacityMenu by remember { mutableStateOf(false) }
    var expandSeatsGrid by remember { mutableStateOf(false) }
    var selectedTargetUser by remember { mutableStateOf<UserPublicProfile?>(null) }
    var selectedSeatForAction by remember { mutableStateOf<RoomSeat?>(null) }
    var localSpeakerMuted by remember { mutableStateOf(false) }
    val speakerMuted = if (agoraVoiceState.channelId != null) agoraVoiceState.isSpeakerMuted else localSpeakerMuted

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            onMicPermissionResult(granted)
            if (!granted) {
                Toast.makeText(context, "Microphone permission is needed to speak on mic seats.", Toast.LENGTH_SHORT).show()
            }
        }
    )

    BackHandler { onMinimizeRoom() }
    SafeImeCleanup()

    LaunchedEffect(latestGiftBurst) {
        if (latestGiftBurst != null) {
            delay(3200)
            onClearGiftBurst()
        }
    }

    LaunchedEffect(latestEntranceEvent?.eventId) {
        if (latestEntranceEvent != null) {
            delay(3600)
            onClearEntranceBanner()
        }
    }

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val normalizedCapacity = when (room.seatCount) {
        8, 16, 32, 40 -> room.seatCount
        else -> 40
    }

    val orderedSeats = remember(seats, room.id, normalizedCapacity) {
        (1..normalizedCapacity).map { num ->
            seats.firstOrNull { it.seatNumber == num } ?: RoomSeat(
                id = "seat_$num",
                roomId = room.id,
                seatNumber = num
            )
        }
    }

    val neonPulse by rememberInfiniteTransition(label = "room_neon_pulse").animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "neon_alpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Dark Blue & Purple Fantasy Castle / Custom Cover Background
        if (room.roomCoverUri.isNotBlank()) {
            AsyncImage(
                model = room.roomCoverUri,
                contentDescription = "${room.title} cover background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            when (room.backgroundTheme) {
                "neon_lounge" -> Image(
                    painter = painterResource(id = R.drawable.img_room_bg_neon_lounge_1796668010653),
                    contentDescription = "VIP Lounge background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                "starlight" -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFF070233), Color(0xFF28056B), Color(0xFF0A032C))))
                )
                else -> Image(
                    painter = painterResource(id = R.drawable.img_room_bg_royal_castle_1796668009142),
                    contentDescription = "Royal Castle background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        // Cosmic Moon, Starlight & Neon Fantasy Violet/Blue Vignette matching screenshot
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xB8090338),
                            Color(0x7024066E),
                            Color(0x8815034F),
                            Color(0xD804022A)
                        )
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Glowing fantasy moon orb upper-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x88E7F6FF), Color(0x4563A8FF), Color.Transparent),
                    center = Offset(size.width * 0.86f, size.height * 0.17f),
                    radius = size.width * 0.25f
                ),
                center = Offset(size.width * 0.86f, size.height * 0.17f),
                radius = size.width * 0.25f
            )
            // Neon pink blossom aura left
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55FF3BE6), Color.Transparent),
                    center = Offset(size.width * 0.1f, size.height * 0.28f),
                    radius = size.width * 0.45f
                ),
                center = Offset(size.width * 0.1f, size.height * 0.28f),
                radius = size.width * 0.45f
            )
            // Cyan reflection bottom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x4500E5FF), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.82f),
                    radius = size.width * 0.55f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.82f),
                radius = size.width * 0.55f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            // 2. Top Header Bar (Room DP, Title, Admin/Tagline, "task" button, 3 audience avatars + count, Three-Dot Menu)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showRoomInfoDialog = true }
                ) {
                    // Glowing Room DP
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(
                                2.dp,
                                Brush.sweepGradient(listOf(Color(0xFFFF46EC), Color(0xFF7B2FFF), Color(0xFF00E5FF), Color(0xFFFF46EC))),
                                CircleShape
                            )
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        FramedAvatar(
                            avatarUri = room.roomAvatarUri,
                            avatarKey = room.ownerAvatarKey,
                            frameId = "frame_royal_gold",
                            vipLevel = room.roomLevel,
                            size = 38.dp,
                            contentDescription = "Room DP"
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${room.title} 👑",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("room_header_title")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (room.adminIds.isNotEmpty() || isRoomAdmin) {
                                RoomAdminShieldBadge(size = 13.dp)
                            }
                            Text(
                                text = room.announcement.ifBlank { "${room.ownerName}'s Room" },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFDDE6FF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(Modifier.width(4.dp))

                // Purple "task" pill button
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF6B22FF),
                    border = BorderStroke(1.2.dp, Color(0xFFFF66F4).copy(alpha = neonPulse)),
                    modifier = Modifier
                        .clickable { showTasksDialog = true }
                        .testTag("room_task_button")
                ) {
                    Text(
                        text = "task",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(5.dp))

                // Audience Mini Avatars + Count Pill + Three-Dot Menu
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((-6).dp),
                        modifier = Modifier
                            .clickable { showOnlineSheet = true }
                            .testTag("room_online_count_pill")
                    ) {
                        val activeAudience = participants.filter { !it.blocked }.take(3)
                        activeAudience.forEach { p ->
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .border(1.2.dp, CyanDiamond, CircleShape)
                                    .background(RoyalVelvet)
                            ) {
                                FramedAvatar(
                                    avatarUri = allProfiles.firstOrNull { it.userId == p.uid }?.avatarUri.orEmpty(),
                                    avatarKey = p.avatarKey,
                                    frameId = "",
                                    vipLevel = 0,
                                    size = 20.dp
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.padding(start = if (activeAudience.isNotEmpty()) 9.dp else 0.dp)
                        ) {
                            Icon(Icons.Filled.People, contentDescription = "Audience", tint = Color.White, modifier = Modifier.size(14.dp))
                            Text(
                                text = "${participants.size.coerceAtLeast(room.onlineCount)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Top-Right Three-Dot Menu Button
                    Box {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(GlassSurface.copy(alpha = 0.55f))
                                .clickable { showThreeDotMenu = true }
                                .testTag("room_more_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.MoreHoriz, contentDescription = "Room options", tint = Color.White, modifier = Modifier.size(20.dp))
                        }

                        DropdownMenu(
                            expanded = showThreeDotMenu,
                            onDismissRequest = { showThreeDotMenu = false },
                            modifier = Modifier.background(RoyalVelvet)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Minimize Room", color = TextPrimary, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = { Icon(Icons.Filled.SouthWest, contentDescription = null, tint = CyanDiamond) },
                                onClick = {
                                    showThreeDotMenu = false
                                    onMinimizeRoom()
                                },
                                modifier = Modifier.testTag("menu_minimize_room")
                            )
                            DropdownMenuItem(
                                text = { Text("Room Information", color = TextPrimary, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null, tint = GoldBright) },
                                onClick = {
                                    showThreeDotMenu = false
                                    showRoomInfoDialog = true
                                },
                                modifier = Modifier.testTag("menu_room_info")
                            )
                            DropdownMenuItem(
                                text = { Text("Share Room", color = TextPrimary, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null, tint = NeonBlueGlow) },
                                onClick = {
                                    showThreeDotMenu = false
                                    showShareDialog = true
                                },
                                modifier = Modifier.testTag("menu_share_room")
                            )
                            if (isOwner || isSystemAdmin) {
                                DropdownMenuItem(
                                    text = { Text("Close Room", color = MagentaGlow, fontWeight = FontWeight.Bold) },
                                    leadingIcon = { Icon(Icons.Filled.RemoveCircleOutline, contentDescription = null, tint = MagentaGlow) },
                                    onClick = {
                                        showThreeDotMenu = false
                                        onCloseRoom()
                                    },
                                    modifier = Modifier.testTag("menu_close_room")
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text("Leave Room", color = MagentaGlow, fontWeight = FontWeight.SemiBold) },
                                    leadingIcon = { Icon(Icons.Filled.Close, contentDescription = null, tint = MagentaGlow) },
                                    onClick = {
                                        showThreeDotMenu = false
                                        onLeaveRoom()
                                    },
                                    modifier = Modifier.testTag("menu_leave_room")
                                )
                            }
                        }
                    }
                }
            }

            // 3. Trophy Heat Pill + Country Flag + Capacity Info + Central Branding Emblem
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = DeepNavyBg.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(14.dp))
                            Text("${room.heatScore} >", style = MaterialTheme.typography.labelMedium, color = GoldBright, fontWeight = FontWeight.Bold)
                        }
                    }

                    val needsMicGrant = mySeat != null && !mySeat.muted &&
                        !agoraVoiceState.hasMicPermission && !audioEngine.hasRecordPermission()
                    val statusColor = when (agoraVoiceState.connectionStatus) {
                        AgoraConnectionStatus.CONNECTED -> if (needsMicGrant) GoldBright else EmeraldLive
                        AgoraConnectionStatus.FETCHING_TOKEN,
                        AgoraConnectionStatus.CONNECTING,
                        AgoraConnectionStatus.RECONNECTING -> GoldBright
                        AgoraConnectionStatus.CONNECTION_LOST,
                        AgoraConnectionStatus.ERROR,
                        AgoraConnectionStatus.DISCONNECTED -> MagentaGlow
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = DeepNavyBg.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.8f)),
                        modifier = Modifier
                            .clickable(
                                enabled = needsMicGrant ||
                                    agoraVoiceState.connectionStatus == AgoraConnectionStatus.ERROR ||
                                    agoraVoiceState.connectionStatus == AgoraConnectionStatus.CONNECTION_LOST
                            ) {
                                if (needsMicGrant) {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                } else {
                                    onRetryVoiceConnection()
                                }
                            }
                            .testTag("room_audio_status_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Text(
                                text = if (needsMicGrant && agoraVoiceState.connectionStatus == AgoraConnectionStatus.CONNECTED) {
                                    "Allow Mic • ${agoraVoiceState.role.label}"
                                } else {
                                    "${agoraVoiceState.connectionStatus.label} • ${agoraVoiceState.role.label}"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = statusColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CountryFlagGraphic(
                        countryName = room.countryName,
                        fallbackEmoji = room.countryFlag,
                        modifier = Modifier.size(width = 20.dp, height = 14.dp)
                    )
                    if (normalizedCapacity >= 32) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (expandSeatsGrid) RoyalPurple.copy(alpha = 0.7f) else DeepNavyBg.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, if (expandSeatsGrid) GoldBright else Color(0xFFD65CFF)),
                            modifier = Modifier
                                .clickable { expandSeatsGrid = !expandSeatsGrid }
                                .testTag("room_expand_seats_toggle")
                        ) {
                            Text(
                                text = if (expandSeatsGrid) "Compact" else "View All",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (expandSeatsGrid) GoldBright else Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Box {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = NeonBlue.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, CyanDiamond.copy(alpha = 0.75f)),
                            modifier = Modifier.then(
                                if (isOwner) Modifier.clickable { showCapacityMenu = true } else Modifier
                            )
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                    .testTag("room_seat_capacity_pill")
                            ) {
                                Text(
                                    text = "$normalizedCapacity Seats",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanDiamond,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isOwner) {
                                    Text(
                                        text = " ▾",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        DropdownMenu(
                            expanded = showCapacityMenu,
                            onDismissRequest = { showCapacityMenu = false },
                            modifier = Modifier.background(RoyalVelvet)
                        ) {
                            listOf(8, 16, 32, 40).forEach { cap ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (cap == normalizedCapacity) "$cap Seats ✓" else "$cap Seats",
                                            color = if (cap == normalizedCapacity) GoldBright else TextPrimary,
                                            fontWeight = if (cap == normalizedCapacity) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    onClick = {
                                        showCapacityMenu = false
                                        if (cap != normalizedCapacity) {
                                            onUpdateRoomFullInfo(
                                                room.title,
                                                room.announcement,
                                                room.roomAvatarUri,
                                                room.roomCoverUri,
                                                room.backgroundTheme,
                                                cap,
                                                room.roomPassword,
                                                room.adminCanEditInfo
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("quick_capacity_$cap")
                                )
                            }
                        }
                    }
                }
            }

            // Central Glowing Emblem ("PARTY STAY" Circle + [🏠 Official] Capsule Pill matching screenshot)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFF42068C), Color(0xFF15024E))
                                )
                            )
                            .border(
                                3.dp,
                                Brush.sweepGradient(
                                    listOf(Color(0xFFFF59F2), Color(0xFF8B2FFF), Color(0xFF00E5FF), Color(0xFFFF59F2))
                                ),
                                CircleShape
                            )
                            .clickable { showRoomInfoDialog = true }
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (room.roomAvatarUri.isNotBlank()) {
                            AsyncImage(
                                model = room.roomAvatarUri,
                                contentDescription = room.title,
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_party_stay_fox_icon_1796667990725),
                                contentDescription = "Party Stay Emblem",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0xC009022E))
                                    )
                                ),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Text(
                                text = "PARTY\nSTAY",
                                textAlign = TextAlign.Center,
                                lineHeight = 11.sp,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    shadow = Shadow(Color.Black, Offset(1f, 2f), 3f)
                                ),
                                color = GoldBright,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                    }

                    // Official Category Pill directly underneath emblem
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xDD1A075C),
                        border = BorderStroke(1.5.dp, Color(0xFFD65CFF)),
                        modifier = Modifier.offset(y = (-6).dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF00A6FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Home, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            }
                            Text(
                                text = room.category.ifBlank { "Official" },
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            val showAudioBanner = agoraVoiceState.connectionStatus == AgoraConnectionStatus.CONNECTION_LOST ||
                agoraVoiceState.connectionStatus == AgoraConnectionStatus.ERROR
            if (showAudioBanner) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xCC2C062D),
                    border = BorderStroke(1.dp, MagentaGlow.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .testTag("room_audio_error_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = agoraVoiceState.lastError?.message ?: agoraVoiceState.statusDetail,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = GoldPrimary,
                            modifier = Modifier
                                .clickable { onRetryVoiceConnection() }
                                .testTag("room_audio_banner_action_button")
                        ) {
                            Text(
                                text = "Reconnect",
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepNavyBg,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // 4. Seat Grid System (4 Columns for 8/16, 5 Columns for 32/40 — clean & scrollable for all 40 seats!)
            val seatColumns = if (normalizedCapacity >= 32) 5 else 4
            val seatGridMaxHeight = when {
                normalizedCapacity == 8 -> 196.dp
                normalizedCapacity == 16 -> 296.dp
                expandSeatsGrid -> 440.dp
                else -> 320.dp
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(seatColumns),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = seatGridMaxHeight)
                    .testTag("room_seats_grid"),
                horizontalArrangement = Arrangement.spacedBy(if (normalizedCapacity >= 32) 4.dp else 6.dp),
                verticalArrangement = Arrangement.spacedBy(if (normalizedCapacity >= 32) 6.dp else 8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(orderedSeats, key = { it.seatNumber }) { seat ->
                    val isOccupied = seat.occupantUid.isNotBlank()
                    val isMe = seat.occupantUid == currentProfile.userId
                    val isSeatAdmin = isOccupied && seat.occupantUid in room.adminIds
                    val occupantProfile = allProfiles.firstOrNull { it.userId == seat.occupantUid }
                    val remoteRtcUid = if (isOccupied) AgoraTokenClient.computeAgoraUid(seat.occupantUid) else 0
                    val agoraSpeaking = isOccupied && !seat.muted && (
                        (isMe && agoraVoiceState.localVolumeLevel > 10) ||
                            (remoteRtcUid in agoraVoiceState.activeSpeakerUids)
                        )
                    val speakingNow = agoraSpeaking || (isMe && !seat.muted && isLocalSpeaking && micAmplitude > 0.06f) || seat.speaking

                    FantasyMicSeatCell(
                        seat = seat,
                        occupantAvatarUri = occupantProfile?.avatarUri.orEmpty(),
                        isSeatRoomAdmin = isSeatAdmin,
                        isSpeaking = speakingNow,
                        neonPulse = neonPulse,
                        compact = normalizedCapacity >= 16,
                        ultraCompact = normalizedCapacity >= 32,
                        onClick = {
                            when {
                                isOccupied -> {
                                    val resolvedProfile = occupantProfile ?: UserPublicProfile(
                                        userId = seat.occupantUid,
                                        partyId = seat.occupantUid.take(8),
                                        nickname = seat.occupantName,
                                        avatarKey = seat.occupantAvatarKey,
                                        vipLevel = seat.occupantVipLevel,
                                        officialBadge = seat.occupantBadge,
                                        equippedFrameId = seat.occupantFrameId
                                    )
                                    selectedSeatForAction = seat
                                    selectedTargetUser = resolvedProfile
                                }
                                seat.locked && !isHostOrAdmin -> {
                                    Toast.makeText(context, "Seat ${seat.seatNumber} is locked by Host.", Toast.LENGTH_SHORT).show()
                                }
                                seat.locked && isHostOrAdmin -> {
                                    onToggleLock(seat.id.ifBlank { "seat_${seat.seatNumber}" }, true)
                                }
                                else -> {
                                    if (!audioEngine.hasRecordPermission()) {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                    onTakeSeat(seat.id.ifBlank { "seat_${seat.seatNumber}" })
                                }
                            }
                        }
                    )
                }
            }
            if (normalizedCapacity >= 32) {
                Text(
                    text = "Showing ${orderedSeats.size} mic seats (1–$normalizedCapacity) • Scroll grid to view all",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CyanDiamond.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 1.dp)
                )
            }

            Spacer(Modifier.height(4.dp))

            // Optional Quick Emoji Reaction Strip (toggled by Smiley icon or Chat icon)
            AnimatedVisibility(visible = showEmojiStrip) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                ) {
                    items(listOf("🔥 Lit!", "👏 Clap", "❤️ Love", "🎉 Party", "👑 King", "💎 VIP")) { react ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = RoyalVelvet.copy(alpha = 0.8f),
                            border = BorderStroke(1.dp, Color(0xFFD55BFF)),
                            modifier = Modifier.clickable {
                                onSendMessage(react)
                                showEmojiStrip = false
                            }
                        ) {
                            Text(react, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }
            }

            // 5. Live Room Chat Messages Feed
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(messages, key = { it.id.ifBlank { "${it.senderUid}_${it.text}_${it.createdAt}" } }) { msg ->
                    val senderIsAdmin = msg.senderUid in room.adminIds
                    val bubbleBg = when (msg.type) {
                        "gift" -> Brush.horizontalGradient(listOf(MagentaGlow.copy(alpha = 0.45f), GoldPrimary.copy(alpha = 0.35f)))
                        "join" -> Brush.horizontalGradient(listOf(RoyalPurple.copy(alpha = 0.45f), RoyalVelvet.copy(alpha = 0.55f)))
                        "system" -> Brush.horizontalGradient(listOf(CyanDiamond.copy(alpha = 0.25f), GlassSurface.copy(alpha = 0.6f)))
                        else -> Brush.horizontalGradient(listOf(Color(0xAA0C0947), Color(0x99350D6E)))
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(bubbleBg)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (msg.senderVipLevel > 0) {
                            VipBadgeChip(msg.senderVipLevel)
                        }
                        if (senderIsAdmin && msg.type == "chat") {
                            RoomAdminShieldBadge(size = 13.dp)
                        }
                        Text(
                            text = if (msg.type == "join" || msg.type == "system") msg.text else "${msg.senderName}: ${msg.text}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (msg.type == "gift") GoldBright else Color.White,
                            fontWeight = if (msg.type == "gift") FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // 6. Bottom Control & Message Bar (Matching Screenshot + Share button beside input)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Elongated Neon Message Capsule + Smiley Emoji inside
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xB8180854),
                    border = BorderStroke(1.5.dp, Color(0xFFD55BFF).copy(alpha = neonPulse)),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 12.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (chatInput.isEmpty()) {
                                Text(
                                    text = "Message...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFBBA9E8),
                                    maxLines = 1
                                )
                            }
                            BasicTextField(
                                value = chatInput,
                                onValueChange = { chatInput = it.take(300) },
                                singleLine = true,
                                textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                                cursorBrush = SolidColor(GoldPrimary),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        if (chatInput.isNotBlank()) {
                                            onSendMessage(chatInput)
                                            chatInput = ""
                                            focusManager.clearFocus(force = true)
                                            keyboardController?.hide()
                                        }
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("room_chat_input")
                            )
                        }

                        if (chatInput.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary)
                                    .clickable {
                                        onSendMessage(chatInput)
                                        chatInput = ""
                                    }
                                    .testTag("room_send_chat_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = DeepNavyBg, modifier = Modifier.size(16.dp))
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable { showEmojiStrip = !showEmojiStrip }
                                    .testTag("room_emoji_toggle_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Mood, contentDescription = "Emojis", tint = Color(0xFFFFD629), modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }

                // NEW Neon Share Button directly beside Message input
                NeonRoomActionCircle(
                    icon = Icons.Filled.Share,
                    contentDescription = "Share Room",
                    tint = Color.White,
                    bgColors = listOf(Color(0xFF9C27FF), Color(0xFF00AEFF)),
                    modifier = Modifier.testTag("room_share_button"),
                    onClick = { showShareDialog = true }
                )

                // Gift Box Button
                NeonRoomActionCircle(
                    icon = Icons.Filled.CardGiftcard,
                    contentDescription = "Send Gift",
                    tint = Color.White,
                    bgColors = listOf(Color(0xFF7B2FFF), Color(0xFFFF45D8)),
                    modifier = Modifier.testTag("room_open_gift_button"),
                    onClick = { showGiftSheet = true }
                )

                // Chat / Reactions Toggle Button
                NeonRoomActionCircle(
                    icon = Icons.AutoMirrored.Filled.Chat,
                    contentDescription = "Quick Reactions",
                    tint = Color.White,
                    bgColors = listOf(Color(0xFF5D21D6), Color(0xFF28188A)),
                    modifier = Modifier.testTag("room_chat_toggle_button"),
                    onClick = { showEmojiStrip = !showEmojiStrip }
                )

                // Party Game Button
                NeonRoomActionCircle(
                    icon = Icons.Filled.SportsEsports,
                    contentDescription = "Room Games",
                    tint = Color.White,
                    bgColors = listOf(Color(0xFF5D21D6), Color(0xFF28188A)),
                    modifier = Modifier.testTag("room_games_button"),
                    onClick = { showGamesDialog = true }
                )

                // Join Seat / Mute Toggle Button
                NeonRoomActionCircle(
                    icon = if (mySeat?.muted == true) Icons.Filled.MicOff else Icons.Filled.Mic,
                    contentDescription = if (mySeat == null) "Join Mic Seat" else if (mySeat.muted) "Unmute Mic" else "Mute Mic",
                    tint = if (mySeat == null) GoldBright else if (mySeat.muted) MagentaGlow else EmeraldLive,
                    bgColors = listOf(Color(0xFF5D21D6), Color(0xFF28188A)),
                    modifier = Modifier.testTag("room_mic_action_button"),
                    onClick = {
                        if (mySeat != null) {
                            onToggleMute(mySeat.id.ifBlank { "seat_${mySeat.seatNumber}" }, mySeat.muted)
                        } else {
                            val firstOpen = orderedSeats.firstOrNull { it.occupantUid.isBlank() && !it.locked }
                            if (firstOpen != null) {
                                if (!audioEngine.hasRecordPermission()) {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                                onTakeSeat(firstOpen.id.ifBlank { "seat_${firstOpen.seatNumber}" })
                            } else {
                                Toast.makeText(context, "All seats are currently occupied or locked.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )

                // Speaker Volume Button
                NeonRoomActionCircle(
                    icon = if (speakerMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (speakerMuted) "Unmute Speaker" else "Mute Speaker",
                    tint = if (speakerMuted) TextSecondary else CyanDiamond,
                    bgColors = listOf(Color(0xFF5D21D6), Color(0xFF28188A)),
                    modifier = Modifier.testTag("room_speaker_toggle"),
                    onClick = {
                        localSpeakerMuted = !localSpeakerMuted
                        onToggleSpeakerMute()
                    }
                )
            }
        }

        // Smooth Room Entrance Banner Overlay (slides in on user join with avatar & welcome level)
        AnimatedVisibility(
            visible = latestEntranceEvent != null,
            enter = slideInHorizontally(
                initialOffsetX = { -it },
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(durationMillis = 360)) + scaleIn(
                initialScale = 0.88f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(durationMillis = 320)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 148.dp, start = 14.dp, end = 14.dp)
        ) {
            latestEntranceEvent?.let { banner ->
                RoomEntranceBanner(
                    banner = banner,
                    glowPulse = neonPulse,
                    onClick = onClearEntranceBanner
                )
            }
        }

        // Animated Gift Burst Overlay
        AnimatedVisibility(
            visible = latestGiftBurst != null,
            enter = fadeIn() + scaleIn(initialScale = 0.7f),
            exit = fadeOut() + scaleOut(targetScale = 1.1f),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp)
        ) {
            latestGiftBurst?.let { burst ->
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = RoyalVelvet.copy(alpha = 0.94f),
                    border = BorderStroke(2.dp, GoldPrimary),
                    tonalElevation = 12.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CatalogItemIcon(burst.giftId.ifBlank { "rose" }, Modifier.size(52.dp))
                        Column {
                            Text(
                                text = "${burst.senderName} sent",
                                style = MaterialTheme.typography.labelLarge,
                                color = GoldBright
                            )
                            Text(
                                text = "${burst.giftCount} x ${burst.giftName}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    // Sub-sheets & Dialogs
    if (showGiftSheet) {
        RoomGiftSheet(
            seats = orderedSeats,
            account = account,
            catalog = catalog,
            inventory = inventory,
            defaultRecipientUid = room.ownerId,
            defaultRecipientName = room.ownerName,
            onDismiss = { showGiftSheet = false },
            onSendGift = { recUid, recName, gift, qty, fromBackpack ->
                onSendGift(recUid, recName, gift, qty, fromBackpack)
                showGiftSheet = false
            }
        )
    }

    if (showOnlineSheet) {
        RoomOnlineSheet(
            room = room,
            participants = participants,
            seats = orderedSeats,
            allProfiles = allProfiles,
            isOwner = isOwner,
            isHostOrAdmin = isHostOrAdmin,
            onDismiss = { showOnlineSheet = false },
            onSelectUser = { user ->
                showOnlineSheet = false
                selectedTargetUser = user
                selectedSeatForAction = orderedSeats.firstOrNull { it.occupantUid == user.userId }
            },
            onInviteToOpenSeat = { user ->
                val openSeat = orderedSeats.firstOrNull { it.occupantUid.isBlank() && !it.locked }
                if (openSeat != null) {
                    onInviteToSeat(openSeat.id.ifBlank { "seat_${openSeat.seatNumber}" }, user)
                } else {
                    Toast.makeText(context, "No open unlocked seats available.", Toast.LENGTH_SHORT).show()
                }
            },
            onToggleRoomAdmin = onSetRoomAdmin,
            onToggleCoHost = onSetRoomCoHost,
            onBlockUser = onBlockUser
        )
    }

    if (selectedTargetUser != null) {
        val target = selectedTargetUser!!
        val isTargetAdmin = target.userId in room.adminIds
        val isTargetCoHost = target.userId in room.coHostIds
        val isTargetOwner = target.userId == room.ownerId
        RoomUserActionSheet(
            target = target,
            targetSeat = selectedSeatForAction,
            isSelf = target.userId == currentProfile.userId,
            isOwnerViewer = isOwner,
            isHostOrAdmin = isHostOrAdmin,
            isTargetRoomAdmin = isTargetAdmin,
            isTargetCoHost = isTargetCoHost,
            isTargetOwner = isTargetOwner,
            onDismiss = { selectedTargetUser = null; selectedSeatForAction = null },
            onFollow = { onFollowUser(target) },
            onChat = { selectedTargetUser = null; onChatUser(target) },
            onRemind = {
                onSendMessage("@${target.nickname} ")
                selectedTargetUser = null
            },
            onSendGift = {
                selectedTargetUser = null
                showGiftSheet = true
            },
            onViewFullProfile = {
                selectedTargetUser = null
                onOpenUserProfile(target)
            },
            onToggleRoomAdmin = { assign ->
                onSetRoomAdmin(target.userId, assign)
                selectedTargetUser = null
            },
            onToggleCoHost = { assign ->
                onSetRoomCoHost(target.userId, assign)
                selectedTargetUser = null
            },
            onInviteToSpeakerSeat = if (selectedSeatForAction == null) {
                {
                    val openSeat = orderedSeats.firstOrNull { it.occupantUid.isBlank() && !it.locked }
                    if (openSeat != null) {
                        onInviteToSeat(openSeat.id.ifBlank { "seat_${openSeat.seatNumber}" }, target)
                    } else {
                        Toast.makeText(context, "No open unlocked seats available.", Toast.LENGTH_SHORT).show()
                    }
                    selectedTargetUser = null
                }
            } else null,
            onToggleMuteSeat = { seat ->
                onToggleMute(seat.id.ifBlank { "seat_${seat.seatNumber}" }, seat.muted)
                selectedTargetUser = null
            },
            onRemoveFromSeat = { seat ->
                onLeaveSeat(seat.id.ifBlank { "seat_${seat.seatNumber}" })
                selectedTargetUser = null
            },
            onToggleLockSeat = { seat ->
                onToggleLock(seat.id.ifBlank { "seat_${seat.seatNumber}" }, seat.locked)
                selectedTargetUser = null
            },
            onKickAndBlock = {
                onBlockUser(target.userId)
                selectedTargetUser = null
            },
            onReport = {
                onReportUser(target.userId, room.id)
                selectedTargetUser = null
            }
        )
    }

    if (showRoomInfoDialog) {
        RoomInfoAndManageDialog(
            room = room,
            allProfiles = allProfiles,
            isOwner = isOwner,
            isAdminWithEdit = isRoomAdmin && room.adminCanEditInfo,
            mySeat = mySeat,
            onDismiss = { showRoomInfoDialog = false },
            onLeaveSeat = {
                mySeat?.let { onLeaveSeat(it.id.ifBlank { "seat_${it.seatNumber}" }) }
                showRoomInfoDialog = false
            },
            onCloseRoom = {
                showRoomInfoDialog = false
                onCloseRoom()
            },
            onLeaveRoom = {
                showRoomInfoDialog = false
                onLeaveRoom()
            },
            onSaveRoomInfo = { t, ann, dp, cov, bg, cap, pass, adminEdit ->
                onUpdateRoomFullInfo(t, ann, dp, cov, bg, cap, pass, adminEdit)
                showRoomInfoDialog = false
            }
        )
    }

    if (showShareDialog) {
        RoomShareDialog(
            room = room,
            onDismiss = { showShareDialog = false }
        )
    }

    if (showTasksDialog) {
        RoomTasksDialog(
            room = room,
            seats = orderedSeats,
            onDismiss = { showTasksDialog = false },
            onClaimTaskMessage = { msg -> onSendMessage(msg) }
        )
    }

    if (showGamesDialog) {
        RoomGamesDialog(
            onDismiss = { showGamesDialog = false },
            onPlayGame = { gameText, pts ->
                onPlayGamePoints(pts)
                onSendMessage(gameText)
            }
        )
    }
}

@Composable
private fun NeonRoomActionCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    bgColors: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(bgColors))
            .border(1.3.dp, Color(0xFFE07DFF).copy(alpha = 0.85f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun FantasyMicSeatCell(
    seat: RoomSeat,
    occupantAvatarUri: String,
    isSeatRoomAdmin: Boolean,
    isSpeaking: Boolean,
    neonPulse: Float,
    compact: Boolean,
    ultraCompact: Boolean = false,
    onClick: () -> Unit
) {
    val isOccupied = seat.occupantUid.isNotBlank()
    val circleSize = when {
        ultraCompact -> 43.dp
        compact -> 52.dp
        else -> 60.dp
    }
    val ringColors = if (isSpeaking) {
        listOf(EmeraldLive, CyanDiamond, EmeraldLive)
    } else {
        listOf(Color(0xFFFF46EC), Color(0xFF9136FF), Color(0xFF00E5FF), Color(0xFFFF46EC))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("mic_seat_${seat.seatNumber}")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(circleSize + 6.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Color(0xFFAE3CFF).copy(alpha = 0.35f * neonPulse),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isOccupied) {
                    Box(
                        modifier = Modifier
                            .size(circleSize)
                            .clip(CircleShape)
                            .border(2.2.dp, Brush.sweepGradient(ringColors), CircleShape)
                            .padding(2.5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        FramedAvatar(
                            avatarUri = occupantAvatarUri,
                            avatarKey = seat.occupantAvatarKey,
                            frameId = seat.occupantFrameId,
                            vipLevel = seat.occupantVipLevel,
                            size = circleSize - 8.dp,
                            isSpeaking = isSpeaking,
                            contentDescription = seat.occupantName
                        )
                    }
                    if (seat.muted) {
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
                } else {
                    Box(
                        modifier = Modifier
                            .size(circleSize)
                            .clip(CircleShape)
                            .background(Color(0x8814044A))
                            .border(
                                2.dp,
                                Brush.sweepGradient(ringColors).let { it },
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (seat.locked) Icons.Filled.Lock else Icons.Filled.Add,
                            contentDescription = if (seat.locked) "Locked seat ${seat.seatNumber}" else "Empty seat ${seat.seatNumber}",
                            tint = if (seat.locked) GoldPrimary else Color(0xFFD6B8FF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Seat number below glowing ring
        Text(
            text = "${seat.seatNumber}",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = Color(0xFFE0CCFF),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("mic_seat_number_${seat.seatNumber}")
        )

        // Glowing Neon Capsule Nameplate Pill matching screenshot
        Surface(
            shape = RoundedCornerShape(50),
            color = Color(0xCC220B62),
            border = BorderStroke(
                width = 1.dp,
                color = if (isOccupied) Color(0xFFDF5CFF) else Color(0xFF9F4BFF)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 5.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isOccupied && isSeatRoomAdmin) {
                    RoomAdminShieldBadge(
                        size = 12.dp,
                        modifier = Modifier
                            .padding(end = 3.dp)
                            .testTag("seat_admin_badge_${seat.seatNumber}")
                    )
                }
                Text(
                    text = when {
                        isOccupied -> seat.occupantName
                        seat.locked -> "Locked"
                        else -> "Guest ${seat.seatNumber}"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (isOccupied) Color.White else Color(0xFFD8D0FF),
                    fontWeight = if (isOccupied) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun RoomEntranceBanner(
    banner: RoomEntranceEvent,
    glowPulse: Float,
    onClick: () -> Unit
) {
    val shimmerTransition = rememberInfiniteTransition(label = "entrance_banner_shimmer")
    val shimmerProgress by shimmerTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    Surface(
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(
            width = 2.dp,
            brush = Brush.linearGradient(
                listOf(
                    GoldBright.copy(alpha = glowPulse),
                    Color(0xFFFF5CE8),
                    CyanDiamond.copy(alpha = glowPulse),
                    GoldBright
                )
            )
        ),
        shadowElevation = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .clickable { onClick() }
            .testTag("room_entrance_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xEE2B096E),
                            Color(0xEE5E17A8),
                            Color(0xEE182E9E),
                            Color(0xEE2B096E)
                        )
                    )
                )
        ) {
            // Animated light sweep overlay
            Canvas(modifier = Modifier.matchParentSize()) {
                val sweepX = size.width * (-0.3f + 1.6f * shimmerProgress)
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        startX = sweepX - 90f,
                        endX = sweepX + 90f
                    )
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = Modifier.testTag("room_entrance_avatar")) {
                    FramedAvatar(
                        avatarUri = banner.avatarUri,
                        avatarKey = banner.avatarKey,
                        frameId = banner.equippedFrameId.ifBlank { "frame_royal_gold" },
                        vipLevel = banner.vipLevel,
                        size = 44.dp,
                        isSpeaking = true,
                        contentDescription = "${banner.nickname} Avatar"
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "WELCOME TO PARTY",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = CyanDiamond,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${banner.countryFlag} ${banner.nickname} joined the room",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Transparent,
                        border = BorderStroke(1.2.dp, GoldBright),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .testTag("room_entrance_level_badge")
                    ) {
                        Row(
                            modifier = Modifier
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFFFFB300), Color(0xFFFF6D00))
                                    )
                                )
                                .padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stars,
                                contentDescription = "Welcome Level",
                                tint = DeepNavyBg,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "LV.${banner.welcomeLevel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepNavyBg,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                    if (banner.vipLevel > 0) {
                        VipBadgeChip(vipLevel = banner.vipLevel)
                    }
                }
            }
        }
    }
}

