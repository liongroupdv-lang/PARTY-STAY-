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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.core.AudioVoiceEngine
import com.example.core.agora.AgoraConnectionStatus
import com.example.core.agora.AgoraVoiceState
import com.example.core.UiState
import com.example.data.model.InventoryItem
import com.example.data.model.RoomAnnouncement
import com.example.data.model.RoomBan
import com.example.data.model.RoomKickLog
import com.example.data.model.RoomMessage
import com.example.data.model.RoomParticipant
import com.example.data.model.RoomSeat
import com.example.data.model.StoreCatalogItem
import com.example.data.model.UserAccount
import com.example.data.model.UserPublicProfile
import com.example.data.model.VoiceRoom
import com.example.ui.components.CatalogItemIcon
import com.example.ui.components.FramedAvatar
import com.example.ui.components.SafeImeCleanup
import com.example.ui.components.VipBadgeChip
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalVelvet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.PartyViewModel.RoomEntranceEvent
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
    announcements: List<RoomAnnouncement> = emptyList(),
    kickLogs: List<RoomKickLog> = emptyList(),
    bans: List<RoomBan> = emptyList(),
    inspectedProfileLookupState: UiState<UserPublicProfile?>? = null,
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
    onKickUserWithReason: (targetUid: String, reason: String) -> Unit = { uid, _ -> onBlockUser(uid) },
    onUnkickUser: (String) -> Unit = {},
    onSetRoomAdmin: (targetUid: String, assign: Boolean) -> Unit,
    onSetRoomSuperAdmin: (targetUid: String, assign: Boolean) -> Unit = { _, _ -> },
    onSetRoomModerator: (targetUid: String, assign: Boolean) -> Unit = { _, _ -> },
    onSetRoomCoHost: (targetUid: String, assign: Boolean) -> Unit = { _, _ -> },
    onSaveRoomAnnouncement: (existingId: String, message: String) -> Unit = { _, _ -> },
    onDeleteRoomAnnouncement: (announcementId: String) -> Unit = {},
    onClearRoomKickLogs: () -> Unit = {},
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
    onUpdateRoomSettings: ((
        title: String,
        announcement: String,
        dpUri: String,
        coverUri: String,
        bgTheme: String,
        pass: String,
        adminCanEditInfo: Boolean,
        discoverable: Boolean
    ) -> Unit)? = null,
    onSendMessage: (String) -> Unit,
    onPlayGamePoints: (Long) -> Unit,
    onSendGift: (recipientUid: String, recipientName: String, gift: StoreCatalogItem, qty: Int, fromBackpack: Boolean) -> Unit,
    onFollowUser: (UserPublicProfile) -> Unit,
    onChatUser: (UserPublicProfile) -> Unit,
    onOpenUserProfile: (UserPublicProfile) -> Unit,
    onLookupProfileById: ((uidOrPartyId: String, onResolved: (UserPublicProfile) -> Unit) -> Unit)? = null,
    onClearProfileLookup: () -> Unit = {},
    onSubmitRoomReport: ((reason: String, details: String) -> Unit)? = null,
    onReportUser: (String, String) -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val isOwner = room.ownerId == currentProfile.userId
    val isSuperAdmin = currentProfile.userId in room.superAdminIds
    val isRoomAdmin = currentProfile.userId in room.adminIds
    val isModerator = currentProfile.userId in room.moderatorIds
    val isHostOrAdmin = isOwner || isSuperAdmin || isRoomAdmin || isModerator || currentProfile.userId in room.coHostIds
    val mySeat = seats.firstOrNull { it.occupantUid == currentProfile.userId }
    val micAmplitude by audioEngine.micAmplitude.collectAsStateWithLifecycle()
    val isLocalSpeaking by audioEngine.isSpeaking.collectAsStateWithLifecycle()

    var chatInput by remember { mutableStateOf("") }
    var showEmojiStrip by remember { mutableStateOf(false) }
    var showChatFeed by remember { mutableStateOf(true) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showOnlineSheet by remember { mutableStateOf(false) }
    var showRoomInfoDialog by remember { mutableStateOf(false) }
    var showRoomSettingsDialog by remember { mutableStateOf(false) }
    var showSeatMgmtDialog by remember { mutableStateOf(false) }
    var showReportRoomDialog by remember { mutableStateOf(false) }
    var showKickMgmtDialog by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var showGamesDialog by remember { mutableStateOf(false) }
    var showThreeDotMenu by remember { mutableStateOf(false) }
    var showAdminMgrDialog by remember { mutableStateOf(false) }
    var showAnnouncementsDialog by remember { mutableStateOf(false) }
    var showKickLogsDialog by remember { mutableStateOf(false) }

    var pendingJoinSeat by remember { mutableStateOf<RoomSeat?>(null) }
    var pendingOwnSeat by remember { mutableStateOf<RoomSeat?>(null) }
    var changeSeatMode by remember { mutableStateOf(false) }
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

    // Strict 40 seats (0..39); seat 0 starts with owner only when room seats list is completely unseeded
    val fullSeats40 = remember(seats, room) {
        (0..39).map { num ->
            seats.firstOrNull { it.seatNumber == num } ?: RoomSeat(
                id = "seat_$num",
                roomId = room.id,
                seatNumber = num,
                occupantUid = if (num == 0 && seats.isEmpty()) room.ownerId else "",
                occupantName = if (num == 0 && seats.isEmpty()) room.ownerName else "",
                occupantAvatarKey = if (num == 0 && seats.isEmpty()) room.ownerAvatarKey else "fox_gold",
                occupantAvatarUri = if (num == 0 && seats.isEmpty()) room.roomAvatarUri else "",
                hostUid = if (num == 0) room.ownerId else ""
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

    val resolveUserProfile: (String, RoomSeat?) -> UserPublicProfile = { uid, seat ->
        allProfiles.firstOrNull { it.userId == uid || it.partyId == uid } ?: UserPublicProfile(
            id = uid,
            userId = uid,
            partyId = participants.firstOrNull { it.uid == uid }?.partyId ?: uid.takeLast(8),
            nickname = seat?.occupantName?.ifBlank { room.ownerName } ?: room.ownerName,
            avatarKey = seat?.occupantAvatarKey ?: room.ownerAvatarKey,
            avatarUri = seat?.occupantAvatarUri.orEmpty(),
            vipLevel = seat?.occupantVipLevel ?: 1,
            premiumActive = seat?.occupantIsPremium ?: false
        )
    }

    var pendingInspectTarget by remember { mutableStateOf<Pair<UserPublicProfile, RoomSeat?>?>(null) }
    LaunchedEffect(
        pendingInspectTarget,
        showRoomInfoDialog,
        showAdminMgrDialog,
        showKickLogsDialog,
        showSeatMgmtDialog,
        showKickMgmtDialog
    ) {
        val pending = pendingInspectTarget ?: return@LaunchedEffect
        if (!showRoomInfoDialog && !showAdminMgrDialog && !showKickLogsDialog && !showSeatMgmtDialog && !showKickMgmtDialog) {
            selectedTargetUser = pending.first
            selectedSeatForAction = pending.second
            pendingInspectTarget = null
        }
    }

    val openResolvedProfileCard: (UserPublicProfile, Boolean) -> Unit = { resolved, hadDialogOpen ->
        val seat = fullSeats40.firstOrNull { it.occupantUid == resolved.userId }
        if (hadDialogOpen) {
            pendingInspectTarget = resolved to seat
        } else {
            selectedTargetUser = resolved
            selectedSeatForAction = seat
        }
    }

    val inspectUserById: (String) -> Unit = { uidOrPartyId ->
        val hadDialogOpen = showRoomInfoDialog || showAdminMgrDialog || showKickLogsDialog || showSeatMgmtDialog || showKickMgmtDialog
        showRoomInfoDialog = false
        showAdminMgrDialog = false
        showKickLogsDialog = false
        showSeatMgmtDialog = false
        showKickMgmtDialog = false
        val localProfile = allProfiles.firstOrNull { it.userId == uidOrPartyId || it.partyId == uidOrPartyId }
        if (localProfile != null) {
            openResolvedProfileCard(localProfile, hadDialogOpen)
        } else if (onLookupProfileById != null) {
            onLookupProfileById(uidOrPartyId) { resolved ->
                openResolvedProfileCard(resolved, hadDialogOpen)
            }
        } else {
            val seatFallback = fullSeats40.firstOrNull { it.occupantUid == uidOrPartyId }
            openResolvedProfileCard(resolveUserProfile(uidOrPartyId, seatFallback), hadDialogOpen)
        }
    }

    val handleSeatTap: (RoomSeat) -> Unit = { seat ->
        val occUid = seat.occupantUid
        when {
            occUid.isBlank() -> {
                if (seat.locked && !isHostOrAdmin) {
                    Toast.makeText(context, "Seat #${seat.seatNumber} is locked by room admin.", Toast.LENGTH_SHORT).show()
                } else if (changeSeatMode) {
                    changeSeatMode = false
                    onTakeSeat(seat.id.ifBlank { "seat_${seat.seatNumber}" })
                } else {
                    pendingJoinSeat = seat
                }
            }
            occUid == currentProfile.userId -> {
                pendingOwnSeat = seat
            }
            else -> {
                selectedTargetUser = resolveUserProfile(occUid, seat)
                selectedSeatForAction = seat
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 760.dp

        // Room Background Layer
        if (room.roomCoverUri.isNotBlank()) {
            AsyncImage(
                model = room.roomCoverUri,
                contentDescription = "${room.title} cover background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            val resId = if (room.backgroundTheme == "neon_lounge") {
                R.drawable.img_room_bg_neon_lounge_1796668010653
            } else {
                R.drawable.img_room_bg_royal_castle_1796668009142
            }
            Image(
                painter = painterResource(id = resId),
                contentDescription = "Party Stay Room Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        // Neon Purple + Dark Luxury Vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xC0090226),
                            Color(0x881F0654),
                            Color(0x9912033B),
                            Color(0xE005011A)
                        )
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x55A855F7), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.25f),
                    radius = size.width * 0.45f
                ),
                center = Offset(size.width * 0.12f, size.height * 0.25f),
                radius = size.width * 0.45f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x45FACC15), Color.Transparent),
                    center = Offset(size.width * 0.88f, size.height * 0.15f),
                    radius = size.width * 0.35f
                ),
                center = Offset(size.width * 0.88f, size.height * 0.15f),
                radius = size.width * 0.35f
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
            // Top Header
            VoiceRoomTopHeader(
                room = room,
                onlineCount = participants.count { !it.blocked }.coerceAtLeast(room.onlineCount),
                isOwnerOrSuper = isOwner || isSuperAdmin || isSystemAdmin,
                isAdminOrHost = isHostOrAdmin,
                showMenu = showThreeDotMenu,
                onDismissMenu = { showThreeDotMenu = false },
                onOpenMenu = { showThreeDotMenu = true },
                onMinimize = onMinimizeRoom,
                onShowOnline = { showOnlineSheet = true },
                onShare = { showShareDialog = true },
                onOpenOwnerProfile = { inspectUserById(room.ownerId) },
                onShowRoomInfo = { showRoomInfoDialog = true },
                onShowAnnouncements = { showAnnouncementsDialog = true },
                onShowRoomSettings = { showRoomSettingsDialog = true },
                onShowSeatManagement = { showSeatMgmtDialog = true },
                onShowAdminManagement = { showAdminMgrDialog = true },
                onShowKickLogs = { showKickLogsDialog = true },
                onReportRoom = { showReportRoomDialog = true },
                onShowKickManagement = { showKickMgmtDialog = true },
                onCloseOrExitRoom = {
                    if (isOwner || isSystemAdmin) onCloseRoom() else onLeaveRoom()
                }
            )

            // Audio Connection & Change-Seat Helper Strip
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val needsMicGrant = mySeat != null && !mySeat.muted &&
                    !agoraVoiceState.hasMicPermission && !audioEngine.hasRecordPermission()
                val statusColor = when (agoraVoiceState.connectionStatus) {
                    AgoraConnectionStatus.CONNECTED -> if (needsMicGrant) GoldBright else EmeraldLive
                    AgoraConnectionStatus.FETCHING_TOKEN,
                    AgoraConnectionStatus.CONNECTING,
                    AgoraConnectionStatus.RECONNECTING -> GoldBright
                    else -> MagentaGlow
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = DeepNavyBg.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .clickable(
                            enabled = needsMicGrant ||
                                agoraVoiceState.connectionStatus == AgoraConnectionStatus.ERROR ||
                                agoraVoiceState.connectionStatus == AgoraConnectionStatus.CONNECTION_LOST
                        ) {
                            if (needsMicGrant) micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            else onRetryVoiceConnection()
                        }
                        .testTag("room_audio_status_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(statusColor))
                        Text(
                            text = if (needsMicGrant) "Allow Mic • ${agoraVoiceState.role.label}" else "${agoraVoiceState.connectionStatus.label} • ${agoraVoiceState.role.label}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (changeSeatMode) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldPrimary,
                        modifier = Modifier.clickable { changeSeatMode = false }
                    ) {
                        Text(
                            text = "Tap an open seat to move (Cancel)",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepNavyBg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        text = "PARTY STAY • 40 Seats",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Main Stage + Optional Side Profile Card Panel (Responsive)
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VoiceRoom40SeatsSection(
                        room = room,
                        seats = fullSeats40,
                        allProfiles = allProfiles,
                        neonPulse = neonPulse,
                        isSpeakingUser = { uid ->
                            val s = fullSeats40.firstOrNull { it.occupantUid == uid }
                            s != null && !s.muted && (s.speaking || (uid == currentProfile.userId && (isLocalSpeaking || micAmplitude > 0.1f)))
                        },
                        onSeatClick = handleSeatTap
                    )

                    // Room Announcement + Kick Logs + Room Admin Preview Row
                    if (!isWideLayout) {
                        RoomAdminPreviewPanel(
                            room = room,
                            allProfiles = allProfiles,
                            canManage = isOwner || isSuperAdmin,
                            onManageClick = { showAdminMgrDialog = true },
                            onInspectUserById = inspectUserById
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoomAnnouncementPreviewPanel(
                            room = room,
                            announcements = announcements,
                            onViewAll = { showAnnouncementsDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                        RoomKickLogsPreviewPanel(
                            kickLogs = kickLogs,
                            onViewAll = { showKickLogsDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Live Chat Feed
                    if (showChatFeed) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 76.dp, max = 140.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(messages, key = { it.id }) { msg ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0x99120536),
                                    border = BorderStroke(0.6.dp, Color(0xFF9F4BFF).copy(alpha = 0.5f))
                                ) {
                                    Text(
                                        text = if (msg.senderName.isBlank()) msg.text else "${msg.senderName}: ${msg.text}",
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (msg.type == "gift") GoldBright else Color.White,
                                        fontWeight = if (msg.type == "gift") FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                }

                if (isWideLayout) {
                    val sideTarget = selectedTargetUser ?: resolveUserProfile(room.ownerId, fullSeats40.firstOrNull { it.seatNumber == 0 })
                    val sideSeat = selectedSeatForAction ?: fullSeats40.firstOrNull { it.occupantUid == sideTarget.userId }
                    Column(
                        modifier = Modifier.width(265.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoomProfileSidePanel(
                            target = sideTarget,
                            targetSeat = sideSeat,
                            isSelf = sideTarget.userId == currentProfile.userId,
                            isOwnerViewer = isOwner,
                            isViewerSuperAdmin = isSuperAdmin,
                            isHostOrAdmin = isHostOrAdmin,
                            isTargetOwner = sideTarget.userId == room.ownerId,
                            isTargetSuperAdmin = sideTarget.userId in room.superAdminIds,
                            isTargetRoomAdmin = sideTarget.userId in room.adminIds,
                            onClose = { selectedTargetUser = null; selectedSeatForAction = null },
                            onFollow = { onFollowUser(sideTarget) },
                            onMessage = { onChatUser(sideTarget) },
                            onSendGift = { showGiftSheet = true },
                            onKick = {
                                onKickUserWithReason(sideTarget.userId, "Removed from voice room")
                                selectedTargetUser = null
                            },
                            onRemoveSeat = { seat ->
                                onLeaveSeat(seat.id.ifBlank { "seat_${seat.seatNumber}" })
                                selectedSeatForAction = null
                            },
                            onToggleAdmin = { assign -> onSetRoomAdmin(sideTarget.userId, assign) },
                            onOpenFullProfile = { onOpenUserProfile(sideTarget) }
                        )
                        RoomAdminPreviewPanel(
                            room = room,
                            allProfiles = allProfiles,
                            canManage = isOwner || isSuperAdmin,
                            onManageClick = { showAdminMgrDialog = true },
                            onInspectUserById = inspectUserById
                        )
                    }
                }
            }

            if (showEmojiStrip) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(listOf("❤️", "🔥", "👏", "👑", "💎", "🌹", "🎉", "😂")) { emoji ->
                        Surface(
                            shape = CircleShape,
                            color = Color(0xBB230B63),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.7f)),
                            modifier = Modifier.clickable {
                                onSendMessage(emoji)
                                showEmojiStrip = false
                            }
                        ) {
                            Text(emoji, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), fontSize = 18.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            // Bottom Control Bar: Emoji, Type a message..., Send, Message, Gift, Game, Mute, Silent
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xCC180854),
                    border = BorderStroke(1.4.dp, Color(0xFFD55BFF).copy(alpha = neonPulse)),
                    modifier = Modifier.weight(1f).height(44.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable { showEmojiStrip = !showEmojiStrip }
                                .testTag("room_emoji_toggle_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Mood, contentDescription = "Emoji", tint = GoldBright, modifier = Modifier.size(20.dp))
                        }

                        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (chatInput.isEmpty()) {
                                Text("Type a message...", style = MaterialTheme.typography.bodySmall, color = Color(0xFFBBA9E8), maxLines = 1)
                            }
                            BasicTextField(
                                value = chatInput,
                                onValueChange = { chatInput = it.take(300) },
                                singleLine = true,
                                textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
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
                                modifier = Modifier.fillMaxWidth().testTag("room_chat_input")
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (chatInput.isNotBlank()) GoldPrimary else RoyalPurple.copy(alpha = 0.6f))
                                .clickable {
                                    if (chatInput.isNotBlank()) {
                                        onSendMessage(chatInput)
                                        chatInput = ""
                                    }
                                }
                                .testTag("room_send_chat_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = if (chatInput.isNotBlank()) DeepNavyBg else Color.White, modifier = Modifier.size(15.dp))
                        }
                    }
                }

                RoomBottomIconBtn(Icons.AutoMirrored.Filled.Chat, "Message", listOf(Color(0xFF5D21D6), Color(0xFF28188A)), Color.White, "room_chat_toggle_button") {
                    showChatFeed = !showChatFeed
                }
                RoomBottomIconBtn(Icons.Filled.CardGiftcard, "Gift", listOf(Color(0xFF7B2FFF), Color(0xFFFF45D8)), Color.White, "room_open_gift_button") {
                    showGiftSheet = true
                }
                RoomBottomIconBtn(Icons.Filled.SportsEsports, "Game", listOf(Color(0xFF5D21D6), Color(0xFF28188A)), Color.White, "room_games_button") {
                    showGamesDialog = true
                }
                RoomBottomIconBtn(
                    icon = if (mySeat?.muted == true) Icons.Filled.MicOff else Icons.Filled.Mic,
                    desc = "Mute",
                    bgColors = listOf(Color(0xFF5D21D6), Color(0xFF28188A)),
                    tint = if (mySeat == null) GoldBright else if (mySeat.muted) MagentaGlow else EmeraldLive,
                    tag = "room_mic_action_button"
                ) {
                    if (mySeat != null) {
                        onToggleMute(mySeat.id.ifBlank { "seat_${mySeat.seatNumber}" }, mySeat.muted)
                    } else {
                        val open = fullSeats40.firstOrNull { it.seatNumber in 1..39 && it.occupantUid.isBlank() && !it.locked }
                        if (open != null) pendingJoinSeat = open
                        else Toast.makeText(context, "All seats are currently occupied.", Toast.LENGTH_SHORT).show()
                    }
                }
                RoomBottomIconBtn(
                    icon = if (speakerMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    desc = "Silent",
                    bgColors = listOf(Color(0xFF5D21D6), Color(0xFF28188A)),
                    tint = if (speakerMuted) TextSecondary else CyanDiamond,
                    tag = "room_speaker_toggle"
                ) {
                    localSpeakerMuted = !localSpeakerMuted
                    onToggleSpeakerMute()
                }
            }
        }

        // Animated Entrance Banner
        AnimatedVisibility(
            visible = latestEntranceEvent != null,
            enter = slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(420)) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(360)) + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 80.dp, start = 16.dp, end = 16.dp)
        ) {
            latestEntranceEvent?.let { banner ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xEE2B096E),
                    border = BorderStroke(1.5.dp, GoldBright),
                    modifier = Modifier.fillMaxWidth().clickable { onClearEntranceBanner() }.testTag("room_entrance_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.testTag("room_entrance_avatar")) {
                            FramedAvatar(banner.avatarUri, banner.avatarKey, banner.equippedFrameId, banner.vipLevel, size = 36.dp)
                        }
                        Text("${banner.countryFlag} ${banner.nickname} entered the room", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Box(modifier = Modifier.testTag("room_entrance_level_badge")) {
                            VipBadgeChip(banner.vipLevel)
                        }
                    }
                }
            }
        }

        // Animated Gift Burst Overlay
        AnimatedVisibility(
            visible = latestGiftBurst != null,
            enter = fadeIn() + scaleIn(initialScale = 0.75f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
            exit = fadeOut() + scaleOut(targetScale = 1.08f),
            modifier = Modifier.align(Alignment.Center).padding(24.dp)
        ) {
            latestGiftBurst?.let { burst ->
                Surface(shape = RoundedCornerShape(24.dp), color = RoyalVelvet.copy(alpha = 0.94f), border = BorderStroke(2.dp, GoldPrimary)) {
                    Row(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CatalogItemIcon(burst.giftId.ifBlank { "rose" }, Modifier.size(46.dp))
                        Column {
                            Text("${burst.senderName} sent", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                            Text("${burst.giftCount} x ${burst.giftName}", style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Mobile Profile Card Sheet (when not in wide desktop side-panel mode)
        if (selectedTargetUser != null && !isWideLayout) {
            val target = selectedTargetUser!!
            RoomUserActionSheet(
                target = target,
                targetSeat = selectedSeatForAction,
                isSelf = target.userId == currentProfile.userId,
                isOwnerViewer = isOwner,
                isViewerSuperAdmin = isSuperAdmin,
                isHostOrAdmin = isHostOrAdmin,
                isTargetRoomAdmin = target.userId in room.adminIds,
                isTargetSuperAdmin = target.userId in room.superAdminIds,
                isTargetCoHost = target.userId in room.coHostIds,
                isTargetOwner = target.userId == room.ownerId,
                onDismiss = { selectedTargetUser = null; selectedSeatForAction = null },
                onFollow = { onFollowUser(target) },
                onChat = { selectedTargetUser = null; onChatUser(target) },
                onRemind = { onSendMessage("@${target.nickname} "); selectedTargetUser = null },
                onSendGift = { selectedTargetUser = null; showGiftSheet = true },
                onViewFullProfile = { selectedTargetUser = null; onOpenUserProfile(target) },
                onToggleRoomAdmin = { assign -> onSetRoomAdmin(target.userId, assign); selectedTargetUser = null },
                onToggleCoHost = { assign -> onSetRoomCoHost(target.userId, assign); selectedTargetUser = null },
                onInviteToSpeakerSeat = if (selectedSeatForAction == null) {
                    {
                        val open = fullSeats40.firstOrNull { it.seatNumber in 1..39 && it.occupantUid.isBlank() && !it.locked }
                        if (open != null) onInviteToSeat(open.id.ifBlank { "seat_${open.seatNumber}" }, target)
                        selectedTargetUser = null
                    }
                } else null,
                onToggleMuteSeat = { s -> onToggleMute(s.id.ifBlank { "seat_${s.seatNumber}" }, s.muted); selectedTargetUser = null },
                onRemoveFromSeat = { s -> onLeaveSeat(s.id.ifBlank { "seat_${s.seatNumber}" }); selectedTargetUser = null },
                onToggleLockSeat = { s -> onToggleLock(s.id.ifBlank { "seat_${s.seatNumber}" }, s.locked); selectedTargetUser = null },
                onKickAndBlock = { onKickUserWithReason(target.userId, "Removed from voice room"); selectedTargetUser = null },
                onReport = { onReportUser(target.userId, room.id); selectedTargetUser = null }
            )
        }
    }

    // Seat Confirmation & Own Seat Modals
    if (pendingJoinSeat != null) {
        val seat = pendingJoinSeat!!
        JoinSeatConfirmDialog(
            seat = seat,
            onConfirmJoin = {
                pendingJoinSeat = null
                if (!audioEngine.hasRecordPermission()) {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
                onTakeSeat(seat.id.ifBlank { "seat_${seat.seatNumber}" })
            },
            onDismiss = { pendingJoinSeat = null }
        )
    }

    if (pendingOwnSeat != null) {
        val seat = pendingOwnSeat!!
        OwnSeatActionDialog(
            seat = seat,
            onLeaveSeat = {
                pendingOwnSeat = null
                onLeaveSeat(seat.id.ifBlank { "seat_${seat.seatNumber}" })
            },
            onToggleMute = {
                pendingOwnSeat = null
                onToggleMute(seat.id.ifBlank { "seat_${seat.seatNumber}" }, seat.muted)
            },
            onChangeSeat = {
                pendingOwnSeat = null
                changeSeatMode = true
            },
            onDismiss = { pendingOwnSeat = null }
        )
    }

    // Seat Confirmation & Own Seat Modals

    if (showGiftSheet) {
        RoomGiftSheet(
            seats = fullSeats40,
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
            seats = fullSeats40,
            allProfiles = allProfiles,
            isOwner = isOwner,
            isHostOrAdmin = isHostOrAdmin,
            onDismiss = { showOnlineSheet = false },
            onSelectUser = { user ->
                showOnlineSheet = false
                selectedTargetUser = user
                selectedSeatForAction = fullSeats40.firstOrNull { it.occupantUid == user.userId }
            },
            onInviteToOpenSeat = { user ->
                val open = fullSeats40.firstOrNull { it.seatNumber in 1..39 && it.occupantUid.isBlank() && !it.locked }
                if (open != null) onInviteToSeat(open.id.ifBlank { "seat_${open.seatNumber}" }, user)
            },
            onToggleRoomAdmin = onSetRoomAdmin,
            onToggleCoHost = onSetRoomCoHost,
            onBlockUser = { uid -> onKickUserWithReason(uid, "Removed from online sheet") }
        )
    }

    if (showRoomInfoDialog) {
        val onlineDisplayCount = participants.count { !it.blocked }.coerceAtLeast(room.onlineCount)
        RoomInfoReadOnlyDialog(
            room = room,
            onlineCount = onlineDisplayCount,
            allProfiles = allProfiles,
            isOwner = isOwner,
            canEditSettings = isOwner || isSuperAdmin || ((isSuperAdmin || isRoomAdmin) && room.adminCanEditInfo),
            mySeat = mySeat,
            onInspectOwner = { inspectUserById(room.ownerId) },
            onOpenSettings = {
                showRoomInfoDialog = false
                showRoomSettingsDialog = true
            },
            onLeaveSeat = { mySeat?.let { onLeaveSeat(it.id.ifBlank { "seat_${it.seatNumber}" }) }; showRoomInfoDialog = false },
            onCloseRoom = { showRoomInfoDialog = false; onCloseRoom() },
            onLeaveRoom = { showRoomInfoDialog = false; onLeaveRoom() },
            onDismiss = { showRoomInfoDialog = false }
        )
    }

    if (showRoomSettingsDialog) {
        val canEditSettings = isOwner || isSuperAdmin || (isRoomAdmin && room.adminCanEditInfo)
        RoomSettingsDialog(
            room = room,
            canEdit = canEditSettings,
            onSaveSettings = { t, ann, dp, cov, bg, pass, adminEdit, discoverable ->
                if (onUpdateRoomSettings != null) {
                    onUpdateRoomSettings(t, ann, dp, cov, bg, pass, adminEdit, discoverable)
                } else {
                    onUpdateRoomFullInfo(t, ann, dp, cov, bg, 40, pass, adminEdit)
                }
            },
            onDismiss = { showRoomSettingsDialog = false }
        )
    }

    if (showSeatMgmtDialog) {
        RoomSeatManagementDialog(
            seats = fullSeats40,
            allProfiles = allProfiles,
            canManage = isHostOrAdmin,
            onToggleLock = onToggleLock,
            onRemoveOccupant = onLeaveSeat,
            onInspectUserById = inspectUserById,
            onDismiss = { showSeatMgmtDialog = false }
        )
    }

    if (showReportRoomDialog) {
        RoomReportDialog(
            room = room,
            onSubmitReport = { reason, details ->
                if (onSubmitRoomReport != null) {
                    onSubmitRoomReport(reason, details)
                } else {
                    onReportUser(room.ownerId, room.id)
                }
            },
            onDismiss = { showReportRoomDialog = false }
        )
    }

    if (showKickMgmtDialog) {
        RoomKickManagementDialog(
            bans = bans,
            kickLogs = kickLogs,
            allProfiles = allProfiles,
            canUnkick = isHostOrAdmin,
            onUnkickUser = onUnkickUser,
            onInspectUserById = inspectUserById,
            onDismiss = { showKickMgmtDialog = false }
        )
    }

    if (showAdminMgrDialog) {
        RoomAdminManagementDialog(
            room = room,
            participants = participants,
            allProfiles = allProfiles,
            isOwner = isOwner,
            isViewerSuperAdmin = isSuperAdmin,
            onSetSuperAdmin = onSetRoomSuperAdmin,
            onSetAdmin = onSetRoomAdmin,
            onSetModerator = onSetRoomModerator,
            onInspectUserById = inspectUserById,
            onDismiss = { showAdminMgrDialog = false }
        )
    }

    if (showAnnouncementsDialog) {
        RoomAnnouncementsDialog(
            room = room,
            announcements = announcements,
            canManage = isOwner || isSuperAdmin || isRoomAdmin,
            onSaveAnnouncement = onSaveRoomAnnouncement,
            onDeleteAnnouncement = onDeleteRoomAnnouncement,
            onDismiss = { showAnnouncementsDialog = false }
        )
    }

    if (showKickLogsDialog) {
        RoomKickLogsDialog(
            kickLogs = kickLogs,
            allProfiles = allProfiles,
            canClear = isOwner || isSuperAdmin || isRoomAdmin,
            canUnkick = isHostOrAdmin,
            onUnkickUser = onUnkickUser,
            onInspectUserById = inspectUserById,
            onClearLogs = onClearRoomKickLogs,
            onDismiss = { showKickLogsDialog = false }
        )
    }

    if (inspectedProfileLookupState is UiState.Loading || inspectedProfileLookupState is UiState.Error) {
        AlertDialog(
            onDismissRequest = onClearProfileLookup,
            containerColor = RoyalVelvet,
            title = {
                Text(
                    text = if (inspectedProfileLookupState is UiState.Loading) "Loading Profile" else "Profile Lookup",
                    color = GoldPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("profile_lookup_dialog")
                )
            },
            text = {
                if (inspectedProfileLookupState is UiState.Loading) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = GoldPrimary, modifier = Modifier.size(24.dp))
                        Text("Fetching user profile...", color = TextPrimary)
                    }
                } else {
                    val err = (inspectedProfileLookupState as UiState.Error).message
                    Text(err, color = MagentaGlow)
                }
            },
            confirmButton = {
                TextButton(onClick = onClearProfileLookup) { Text("Close", color = GoldPrimary) }
            }
        )
    }

    if (showShareDialog) RoomShareDialog(room = room, onDismiss = { showShareDialog = false })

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
private fun RoomBottomIconBtn(
    icon: ImageVector,
    desc: String,
    bgColors: List<Color>,
    tint: Color,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(bgColors))
            .border(1.2.dp, Color(0xFFE07DFF).copy(alpha = 0.85f), CircleShape)
            .clickable { onClick() }
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = tint, modifier = Modifier.size(18.dp))
    }
}
