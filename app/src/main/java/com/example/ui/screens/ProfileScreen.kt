package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Male
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.AudioVoiceEngine
import com.example.data.model.InventoryItem
import com.example.data.model.PartyRole
import com.example.data.model.StoreCatalogItem
import com.example.data.model.UserAccount
import com.example.data.model.UserPublicProfile
import com.example.data.model.VisitorRecord
import com.example.ui.components.CountryFlagGraphic
import com.example.ui.components.DynamicRoleCard
import com.example.ui.components.DynamicRolePill
import com.example.ui.components.FramedAvatar
import com.example.ui.components.PartyStayBackdrop
import com.example.ui.components.SafeImeCleanup
import com.example.ui.components.ShowcaseVehicleArtwork
import com.example.ui.components.WingedBadgeArtwork
import com.example.ui.components.WingedBadgeStyle
import com.example.ui.components.roleVisualStyleFor
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow
import com.example.ui.theme.NeonBlueGlow
import com.example.ui.theme.NeonPinkGlow
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalVelvet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    viewedProfile: UserPublicProfile,
    isOwnProfile: Boolean,
    ownAccount: UserAccount?,
    isAdmin: Boolean,
    inventory: List<InventoryItem>,
    catalog: List<StoreCatalogItem>,
    visitors: List<VisitorRecord>,
    audioEngine: AudioVoiceEngine,
    onBack: (() -> Unit)? = null,
    onUpdateProfile: (String, String, String?, Int?) -> Unit,
    onFollowClick: () -> Unit,
    onChatClick: () -> Unit,
    onFriendRequestClick: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenStore: () -> Unit,
    onOpenAgency: () -> Unit,
    onOpenFamily: () -> Unit,
    onOpenAdmin: () -> Unit,
    onEquipItem: (InventoryItem) -> Unit,
    onLaunchZoneRoom: (String) -> Unit,
    onOpenSettings: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Profile, 1 = Glory
    var showEditDialog by remember { mutableStateOf(false) }
    var showVisitorsDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showAllBadgesDialog by remember { mutableStateOf(false) }
    var showAllVehiclesDialog by remember { mutableStateOf(false) }
    var inspectedRole by remember { mutableStateOf<String?>(null) }

    val isRecordingBio by audioEngine.isRecordingBio.collectAsStateWithLifecycle()
    val isPlayingBio by audioEngine.isPlayingBio.collectAsStateWithLifecycle()

    val assignedRoles = remember(viewedProfile.assignedRoles) {
        PartyRole.sanitize(viewedProfile.assignedRoles)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onUpdateProfile(viewedProfile.nickname, viewedProfile.bio, uri.toString(), null)
            }
        }
    )

    val audioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            if (granted) {
                audioEngine.startVoiceBioRecording(viewedProfile.userId)
            } else {
                Toast.makeText(context, "Microphone permission is needed to record voice bio.", Toast.LENGTH_SHORT).show()
            }
        }
    )

    PartyStayBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("profile_lazy_list"),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                // Hero Profile Header (Matches Screenshots 1 & 2)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0xFF130B54),
                                        Color(0xFF280B6B).copy(alpha = 0.92f),
                                        DeepNavyBg
                                    )
                                )
                            )
                    ) {
                        val coverRes = if (viewedProfile.coverKey == "neon_lounge") {
                            R.drawable.img_room_bg_neon_lounge_1796668010653
                        } else {
                            R.drawable.img_room_bg_royal_castle_1796668009142
                        }
                        Image(
                            painter = painterResource(id = coverRes),
                            contentDescription = "Profile cover",
                            modifier = Modifier
                                .matchParentSize()
                                .padding(bottom = 16.dp),
                            alpha = 0.28f,
                            contentScale = ContentScale.Crop
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Top Bar: Back + Settings / Edit
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (onBack != null) {
                                    Surface(
                                        shape = CircleShape,
                                        color = DeepNavyBg.copy(alpha = 0.72f),
                                        border = BorderStroke(1.3.dp, ElectricViolet.copy(alpha = 0.85f)),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clickable { onBack() }
                                            .testTag("profile_back_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                                        }
                                    }
                                } else {
                                    Spacer(Modifier.size(48.dp))
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (isOwnProfile) {
                                        Surface(
                                            shape = CircleShape,
                                            color = DeepNavyBg.copy(alpha = 0.72f),
                                            border = BorderStroke(1.3.dp, GoldPrimary),
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clickable {
                                                    photoPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                }
                                                .testTag("profile_pick_photo_button")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Filled.PhotoCamera, contentDescription = "Change avatar", tint = GoldPrimary, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = DeepNavyBg.copy(alpha = 0.72f),
                                            border = BorderStroke(1.3.dp, NeonPinkGlow),
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clickable { showEditDialog = true }
                                                .testTag("profile_edit_button")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = Color.White, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = DeepNavyBg.copy(alpha = 0.78f),
                                            border = BorderStroke(1.5.dp, CyanDiamond),
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clickable { onOpenSettings() }
                                                .testTag("profile_settings_button")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = Color.White, modifier = Modifier.size(22.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            // Hero Row: Glowing Avatar + Identity + Online / In Room Pills
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(92.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(NeonPinkGlow.copy(alpha = 0.48f), Color.Transparent)
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        FramedAvatar(
                                            avatarUri = viewedProfile.avatarUri,
                                            avatarKey = viewedProfile.avatarKey,
                                            frameId = viewedProfile.equippedFrameId,
                                            vipLevel = viewedProfile.vipLevel,
                                            size = 82.dp
                                        )
                                    }

                                    // Name + Verified badge
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = viewedProfile.nickname,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (viewedProfile.officialBadge.isNotBlank() || assignedRoles.isNotEmpty() || viewedProfile.vipLevel > 0) {
                                            Icon(
                                                imageVector = Icons.Filled.Verified,
                                                contentDescription = "Verified",
                                                tint = Color(0xFF29B6F6),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    // Flag | ID | Copy Pill
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF0E155C).copy(alpha = 0.88f),
                                        border = BorderStroke(1.2.dp, ElectricViolet),
                                        modifier = Modifier.clickable {
                                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cb.setPrimaryClip(ClipData.newPlainText("Party ID", viewedProfile.partyId))
                                            Toast.makeText(context, "Copied ID ${viewedProfile.partyId}", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            CountryFlagGraphic(
                                                countryName = viewedProfile.countryName,
                                                fallbackEmoji = viewedProfile.countryFlag,
                                                modifier = Modifier.size(width = 22.dp, height = 15.dp)
                                            )
                                            Text("|", color = ElectricViolet.copy(alpha = 0.7f), fontSize = 11.sp)
                                            Text(
                                                text = "ID ${viewedProfile.partyId}",
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Icon(
                                                imageVector = Icons.Filled.ContentCopy,
                                                contentDescription = "Copy ID",
                                                tint = CyanDiamond,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }

                                    // Gender | LV.<wealthLevel> Pill
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF0E155C).copy(alpha = 0.88f),
                                        border = BorderStroke(1.2.dp, ElectricViolet)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (viewedProfile.gender.equals("female", ignoreCase = true)) Icons.Filled.Female else Icons.Filled.Male,
                                                contentDescription = viewedProfile.gender,
                                                tint = if (viewedProfile.gender.equals("female", ignoreCase = true)) MagentaGlow else CyanDiamond,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text("|", color = ElectricViolet.copy(alpha = 0.7f), fontSize = 11.sp)
                                            Text(
                                                text = "LV.${viewedProfile.wealthLevel}",
                                                color = GoldBright,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }

                                // Right Status Badges + Stylized Emblem
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF0A2438).copy(alpha = 0.88f),
                                        border = BorderStroke(1.2.dp, EmeraldLive)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(EmeraldLive)
                                            )
                                            Text(
                                                text = if (viewedProfile.onlineStatus == "offline") "Offline" else "Online",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFF1F0D4A).copy(alpha = 0.9f),
                                        border = BorderStroke(1.2.dp, NeonPinkGlow),
                                        modifier = Modifier.clickable { onLaunchZoneRoom("${viewedProfile.nickname}'s Party") }
                                    ) {
                                        Text(
                                            text = if (viewedProfile.onlineStatus == "in_room") "★ In Room »" else "★ Join Party »",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }

                                }
                            }

                            // DYNAMIC ASSIGNED ROLE PILLS (Strictly renders ONLY roles assigned to this user in DB)
                            if (assignedRoles.isNotEmpty()) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.testTag("profile_role_pills_container")
                                ) {
                                    assignedRoles.chunked(4).forEach { rowRoles ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            rowRoles.forEach { roleName ->
                                                DynamicRolePill(
                                                    roleName = roleName,
                                                    modifier = Modifier.weight(1f),
                                                    onClick = { inspectedRole = roleName }
                                                )
                                            }
                                            repeat(4 - rowRoles.size) {
                                                Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }

                            // Stats Capsule: Following | Visitors | Friends
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF0A104B).copy(alpha = 0.90f),
                                border = BorderStroke(1.4.dp, ElectricViolet),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    ProfileStatCounter(
                                        icon = Icons.Filled.Groups,
                                        iconTint = NeonPinkGlow,
                                        value = viewedProfile.followingCount.toString(),
                                        label = "Following"
                                    )
                                    Box(Modifier.width(1.dp).height(24.dp).background(ElectricViolet.copy(alpha = 0.55f)))
                                    ProfileStatCounter(
                                        icon = Icons.Filled.Star,
                                        iconTint = NeonPinkGlow,
                                        value = viewedProfile.visitorsCount.toString(),
                                        label = "Visitors",
                                        onClick = if (isOwnProfile) { { showVisitorsDialog = true } } else null
                                    )
                                    Box(Modifier.width(1.dp).height(24.dp).background(ElectricViolet.copy(alpha = 0.55f)))
                                    ProfileStatCounter(
                                        icon = Icons.Filled.Groups,
                                        iconTint = ElectricViolet,
                                        value = viewedProfile.friendsCount.toString(),
                                        label = "Friends"
                                    )
                                }
                            }
                        }
                    }
                }

                // Glowing Neon Tab Switcher: Profile | Glory
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFF0A0836),
                            border = BorderStroke(1.5.dp, ElectricViolet),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                                Row(modifier = Modifier.fillMaxSize()) {
                                    // Profile Tab Button
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                if (selectedTab == 0) {
                                                    Brush.horizontalGradient(listOf(NeonPinkGlow, Color(0xFF7024FF)))
                                                } else {
                                                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                                }
                                            )
                                            .clickable { selectedTab = 0 }
                                            .testTag("profile_tab_profile"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Person,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = "Profile",
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp
                                            )
                                        }
                                    }

                                    // Glory Tab Button
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                if (selectedTab == 1) {
                                                    Brush.horizontalGradient(listOf(Color(0xFF3E1800), Color(0xFF280B4B)))
                                                } else {
                                                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                                }
                                            )
                                            .then(
                                                if (selectedTab == 1) {
                                                    Modifier.border(1.8.dp, GoldPrimary, RoundedCornerShape(50))
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable { selectedTab = 1 }
                                            .testTag("profile_tab_glory"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = GoldBright,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = "Glory",
                                                color = if (selectedTab == 1) GoldBright else Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                if (selectedTab == 0) {
                    // ==========================================
                    // PROFILE TAB (Matches Screenshot 1)
                    // ==========================================
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("profile_tab_content"),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0xFF0A1154).copy(alpha = 0.94f),
                                                Color(0xFF050830).copy(alpha = 0.96f)
                                            )
                                        )
                                    )
                                    .border(
                                        width = 1.6.dp,
                                        brush = Brush.linearGradient(listOf(NeonBlueGlow, ElectricViolet)),
                                        shape = RoundedCornerShape(22.dp)
                                    )
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                    // Row 1 Utility Tiles: Level, Check In, Earnings, Store, Help & S...
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        ProfileUtilityTile(
                                            icon = Icons.Filled.WorkspacePremium,
                                            label = "Level",
                                            accentColor = GoldPrimary,
                                            tag = "profile_util_level",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                Toast.makeText(context, "Wealth LV.${viewedProfile.wealthLevel} • Charm LV.${viewedProfile.charmLevel}", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        ProfileUtilityTile(
                                            icon = Icons.Filled.CalendarToday,
                                            label = "Check In",
                                            accentColor = MagentaGlow,
                                            tag = "profile_util_checkin",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                Toast.makeText(context, "Checked in today! Daily streak active.", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        ProfileUtilityTile(
                                            icon = Icons.AutoMirrored.Filled.TrendingUp,
                                            label = "Earnings",
                                            accentColor = EmeraldLive,
                                            tag = "profile_util_earnings",
                                            modifier = Modifier.weight(1f),
                                            onClick = onOpenWallet
                                        )
                                        ProfileUtilityTile(
                                            icon = Icons.Filled.Storefront,
                                            label = "Store",
                                            accentColor = ElectricViolet,
                                            tag = "profile_util_store",
                                            modifier = Modifier.weight(1f),
                                            onClick = onOpenStore
                                        )
                                        ProfileUtilityTile(
                                            icon = Icons.Filled.HeadsetMic,
                                            label = "Help & S...",
                                            accentColor = CyanDiamond,
                                            tag = "profile_util_help",
                                            modifier = Modifier.weight(1f),
                                            onClick = { showHelpDialog = true }
                                        )
                                    }

                                    // Row 2 Utility Tiles: Medal, Family, Invite, CP, Wallet
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        ProfileUtilityTile(
                                            icon = Icons.Filled.MilitaryTech,
                                            label = "Medal",
                                            accentColor = Color(0xFFFF5252),
                                            tag = "profile_util_medal",
                                            modifier = Modifier.weight(1f),
                                            onClick = { selectedTab = 1 }
                                        )
                                        ProfileUtilityTile(
                                            icon = Icons.Filled.Groups,
                                            label = "Family",
                                            accentColor = GoldBright,
                                            tag = "profile_util_family",
                                            modifier = Modifier.weight(1f),
                                            onClick = onOpenFamily
                                        )
                                        ProfileUtilityTile(
                                            icon = Icons.Filled.CardGiftcard,
                                            label = "Invite",
                                            accentColor = GoldPrimary,
                                            tag = "profile_util_invite",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cb.setPrimaryClip(ClipData.newPlainText("Party Stay Invite", "Join Party Stay! ID ${viewedProfile.partyId}"))
                                                Toast.makeText(context, "Invite code copied!", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        ProfileUtilityTile(
                                            icon = Icons.Filled.Favorite,
                                            label = "CP",
                                            accentColor = NeonPinkGlow,
                                            tag = "profile_util_cp",
                                            modifier = Modifier.weight(1f),
                                            onClick = {
                                                Toast.makeText(context, "${viewedProfile.friendsCount} Friends connected", Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                        ProfileUtilityTile(
                                            icon = Icons.Filled.AccountBalanceWallet,
                                            label = "Wallet",
                                            accentColor = CyanDiamond,
                                            tag = "profile_util_wallet",
                                            modifier = Modifier.weight(1f),
                                            onClick = onOpenWallet
                                        )
                                    }

                                    // DYNAMIC EQUAL-SIZE ROLE CARDS GRID (Strictly from DB assignedRoles)
                                    if (assignedRoles.isNotEmpty()) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("profile_role_cards_grid")
                                        ) {
                                            assignedRoles.chunked(4).forEach { rowRoles ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    rowRoles.forEach { roleName ->
                                                        DynamicRoleCard(
                                                            roleName = roleName,
                                                            modifier = Modifier.weight(1f),
                                                            onClick = {
                                                                when (roleName) {
                                                                    PartyRole.AGENCY -> onOpenAgency()
                                                                    PartyRole.ADMIN, PartyRole.SUPER_ADMIN -> {
                                                                        if (isAdmin && isOwnProfile) onOpenAdmin()
                                                                        else inspectedRole = roleName
                                                                    }
                                                                    else -> inspectedRole = roleName
                                                                }
                                                            }
                                                        )
                                                    }
                                                    // Equal-dimension spacers so 1, 2, or 3 cards keep identical size to 4-card rows
                                                    repeat(4 - rowRoles.size) {
                                                        Spacer(Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Compact About & Voice Bio Card + Admin Quick Access
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFF090D42).copy(alpha = 0.9f),
                                border = BorderStroke(1.dp, GlassBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = viewedProfile.bio.ifBlank { "Welcome to Party Stay!" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (audioEngine.voiceBioFile(viewedProfile.userId).exists()) {
                                            OutlinedButton(
                                                onClick = { audioEngine.toggleVoiceBioPlayback(viewedProfile.userId) },
                                                modifier = Modifier.testTag("play_voice_bio_button"),
                                                border = BorderStroke(1.dp, CyanDiamond)
                                            ) {
                                                Icon(
                                                    imageVector = if (isPlayingBio) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                    contentDescription = "Play voice bio",
                                                    tint = CyanDiamond,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = if (isPlayingBio) "Stop (${viewedProfile.voiceBioDurationSec}s)" else "Voice (${viewedProfile.voiceBioDurationSec}s)",
                                                    color = CyanDiamond,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                        if (isOwnProfile) {
                                            Button(
                                                onClick = {
                                                    if (isRecordingBio) {
                                                        val sec = audioEngine.stopVoiceBioRecording()
                                                        onUpdateProfile(viewedProfile.nickname, viewedProfile.bio, null, sec)
                                                    } else if (audioEngine.hasRecordPermission()) {
                                                        audioEngine.startVoiceBioRecording(viewedProfile.userId)
                                                    } else {
                                                        audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isRecordingBio) MagentaGlow else RoyalPurple
                                                ),
                                                modifier = Modifier.testTag("record_voice_bio_button")
                                            ) {
                                                Icon(
                                                    imageVector = if (isRecordingBio) Icons.Filled.Stop else Icons.Filled.Mic,
                                                    contentDescription = "Record voice bio",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(if (isRecordingBio) "Stop & Save" else "Record Bio", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                    if (isOwnProfile && isAdmin) {
                                        Button(
                                            onClick = onOpenAdmin,
                                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_admin_btn")
                                        ) {
                                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Open Mother Admin & Role Panel", fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // ==========================================
                    // GLORY TAB (Exact Match to Screenshot 2: ONLY Badge Collection & Vehicle Collection)
                    // ==========================================
                    item {
                        val badgeItems = remember(viewedProfile, inventory) {
                            buildGloryBadgeEntries(viewedProfile, inventory)
                        }
                        val vehicleItems = remember(viewedProfile, inventory, catalog) {
                            buildGloryVehicleEntries(viewedProfile, inventory, catalog)
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("glory_tab_content"),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // 1. BADGE COLLECTION SECTION
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0xFF0A125C).copy(alpha = 0.94f),
                                                Color(0xFF050830).copy(alpha = 0.96f)
                                            )
                                        )
                                    )
                                    .border(
                                        width = 1.6.dp,
                                        brush = Brush.linearGradient(listOf(NeonBlueGlow, ElectricViolet)),
                                        shape = RoundedCornerShape(22.dp)
                                    )
                                    .padding(14.dp)
                                    .testTag("glory_badge_collection_card")
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.linearGradient(listOf(GoldBright, Color(0xFFFF8F00)))
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.MilitaryTech,
                                                    contentDescription = "Badge Collection",
                                                    tint = Color(0xFF4A2000),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Text(
                                                text = "Badge Collection",
                                                color = Color.White,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        Text(
                                            text = "See all >",
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clickable { showAllBadgesDialog = true }
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                                .testTag("glory_badges_see_all")
                                        )
                                    }

                                    // 4-Column Badge Grid matching Screenshot 2
                                    val displayBadges = badgeItems.take(8)
                                    displayBadges.chunked(4).forEach { rowBadges ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowBadges.forEach { entry ->
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(Color(0xFF0E175A).copy(alpha = 0.65f))
                                                        .border(1.dp, ElectricViolet.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                                        .clickable { showAllBadgesDialog = true }
                                                        .padding(vertical = 6.dp, horizontal = 2.dp)
                                                ) {
                                                    WingedBadgeArtwork(
                                                        label = entry.badgeTag,
                                                        style = entry.style,
                                                        modifier = Modifier.size(64.dp)
                                                    )
                                                }
                                            }
                                            repeat(4 - rowBadges.size) {
                                                Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }

                            // 2. VEHICLE COLLECTION SECTION
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0xFF0A125C).copy(alpha = 0.94f),
                                                Color(0xFF050830).copy(alpha = 0.96f)
                                            )
                                        )
                                    )
                                    .border(
                                        width = 1.6.dp,
                                        brush = Brush.linearGradient(listOf(NeonBlueGlow, ElectricViolet)),
                                        shape = RoundedCornerShape(22.dp)
                                    )
                                    .padding(14.dp)
                                    .testTag("glory_vehicle_collection_card")
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(
                                                        Brush.linearGradient(listOf(GoldBright, Color(0xFFFF8F00)))
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.DirectionsCar,
                                                    contentDescription = "Vehicle Collection",
                                                    tint = Color(0xFF4A2000),
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Text(
                                                text = "Vehicle Collection",
                                                color = Color.White,
                                                fontSize = 17.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        Text(
                                            text = "See all >",
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clickable { showAllVehiclesDialog = true }
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                                .testTag("glory_vehicles_see_all")
                                        )
                                    }

                                    if (vehicleItems.isEmpty()) {
                                        Text(
                                            text = "No vehicles owned yet. Visit the Store to unlock luxury rides!",
                                            color = TextSecondary,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            vehicleItems.take(4).forEach { vehicle ->
                                                val equipped = vehicle.itemId == viewedProfile.equippedVehicleId
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(84.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(
                                                            Brush.verticalGradient(
                                                                listOf(Color(0xFF28085A), Color(0xFF0A0B3B))
                                                            )
                                                        )
                                                        .border(
                                                            width = if (equipped) 1.8.dp else 1.2.dp,
                                                            color = if (equipped) GoldPrimary else ElectricViolet.copy(alpha = 0.65f),
                                                            shape = RoundedCornerShape(14.dp)
                                                        )
                                                        .clickable {
                                                            if (isOwnProfile) {
                                                                val inv = inventory.firstOrNull { it.itemId == vehicle.itemId }
                                                                if (inv != null) {
                                                                    onEquipItem(inv)
                                                                } else {
                                                                    showAllVehiclesDialog = true
                                                                }
                                                            } else {
                                                                showAllVehiclesDialog = true
                                                            }
                                                        }
                                                        .padding(4.dp)
                                                        .testTag("glory_vehicle_card_${vehicle.itemId}"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    ShowcaseVehicleArtwork(
                                                        iconKey = vehicle.iconKey,
                                                        itemId = vehicle.itemId,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    if (equipped) {
                                                        Surface(
                                                            shape = RoundedCornerShape(4.dp),
                                                            color = GoldPrimary,
                                                            modifier = Modifier.align(Alignment.TopEnd).padding(2.dp)
                                                        ) {
                                                            Text(
                                                                text = "ON",
                                                                fontSize = 8.sp,
                                                                fontWeight = FontWeight.Black,
                                                                color = DeepNavyBg,
                                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            repeat((4 - vehicleItems.take(4).size).coerceAtLeast(0)) {
                                                Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Full-Width Glowing Chat Action Bar (Screenshots 1 & 2)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(DeepNavyBg.copy(alpha = 0.85f), DeepNavyBg)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                if (!isOwnProfile) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            border = BorderStroke(1.8.dp, NeonPinkGlow),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { onChatClick() }
                                .testTag("profile_chat_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF7B1FFF), NeonPinkGlow, Color(0xFF5D2BFF))
                                        )
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Chat", tint = Color.White, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Chat", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = GoldPrimary,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .clickable { onFollowClick() }
                                .testTag("profile_follow_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Favorite, contentDescription = "Follow", tint = DeepNavyBg)
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = RoyalVelvet,
                            border = BorderStroke(1.3.dp, CyanDiamond),
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .clickable { onFriendRequestClick() }
                                .testTag("profile_add_friend_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = "Add Friend", tint = CyanDiamond)
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Transparent,
                        border = BorderStroke(1.6.dp, NeonPinkGlow),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable { onOpenWallet() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF7B1FFF), NeonPinkGlow, Color(0xFF5D2BFF))
                                    )
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Wallet & VIP Hub", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }

    // Dialog: Edit Own Profile
    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(viewedProfile.nickname) }
        var bioInput by remember { mutableStateOf(viewedProfile.bio) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = RoyalVelvet,
            title = { Text("Edit Profile", color = GoldPrimary) },
            text = {
                SafeImeCleanup()
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it.take(40) },
                        label = { Text("Nickname") },
                        colors = partyFieldColors()
                    )
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it.take(240) },
                        label = { Text("Bio") },
                        maxLines = 3,
                        colors = partyFieldColors()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, bioInput, null, null)
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Cancel", color = TextSecondary) } }
        )
    }

    // Dialog: Recent Visitors
    if (showVisitorsDialog) {
        AlertDialog(
            onDismissRequest = { showVisitorsDialog = false },
            containerColor = RoyalVelvet,
            title = { Text("Recent Visitors (${visitors.size})", color = GoldPrimary) },
            text = {
                if (visitors.isEmpty()) {
                    Text("No recent visitors recorded yet.", color = TextSecondary)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        visitors.take(10).forEach { v ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FramedAvatar("", v.visitorAvatarKey, "", v.visitorVipLevel, size = 34.dp)
                                Text(v.visitorName, color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showVisitorsDialog = false }) { Text("Close", color = GoldPrimary) } }
        )
    }

    // Dialog: Role Details (Read-Only — never permits self-editing)
    inspectedRole?.let { role ->
        val style = roleVisualStyleFor(role)
        AlertDialog(
            onDismissRequest = { inspectedRole = null },
            containerColor = RoyalVelvet,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(style.icon, contentDescription = null, tint = style.accentColor)
                    Text("$role Permission", color = style.accentColor, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(style.description, color = TextPrimary)
                    Text(
                        text = "Assigned and synchronized by Mother Admin / Authorized Admin Panel.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = { TextButton(onClick = { inspectedRole = null }) { Text("OK", color = GoldPrimary) } }
        )
    }

    // Dialog: Help & Support
    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = RoyalVelvet,
            title = { Text("Help & Support", color = CyanDiamond) },
            text = {
                Text(
                    "Need help with rooms, gifts, agency applications, or badges? Contact Party Stay official CS or check your role cards.",
                    color = TextPrimary
                )
            },
            confirmButton = { TextButton(onClick = { showHelpDialog = false }) { Text("Done", color = GoldPrimary) } }
        )
    }

    // Dialog: Full Badge Collection ("See all >")
    if (showAllBadgesDialog) {
        val allBadges = remember(viewedProfile, inventory) {
            buildGloryBadgeEntries(viewedProfile, inventory)
        }
        AlertDialog(
            onDismissRequest = { showAllBadgesDialog = false },
            containerColor = RoyalVelvet,
            title = { Text("Badge Collection (${allBadges.size})", color = GoldPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.testTag("glory_badges_dialog")
                ) {
                    allBadges.forEach { b ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            WingedBadgeArtwork(label = b.badgeTag, style = b.style, modifier = Modifier.size(46.dp))
                            Column {
                                Text(b.title, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text(b.subtitle, color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAllBadgesDialog = false }) { Text("Close", color = GoldPrimary) } }
        )
    }

    // Dialog: Full Vehicle Collection ("See all >")
    if (showAllVehiclesDialog) {
        val allVehicles = remember(viewedProfile, inventory, catalog) {
            buildGloryVehicleEntries(viewedProfile, inventory, catalog)
        }
        AlertDialog(
            onDismissRequest = { showAllVehiclesDialog = false },
            containerColor = RoyalVelvet,
            title = { Text("Vehicle Collection (${allVehicles.size})", color = GoldPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.testTag("glory_vehicles_dialog")
                ) {
                    allVehicles.forEach { v ->
                        val equipped = v.itemId == viewedProfile.equippedVehicleId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DeepNavyBg.copy(alpha = 0.6f))
                                .border(1.dp, if (equipped) GoldPrimary else GlassBorder, RoundedCornerShape(12.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ShowcaseVehicleArtwork(v.iconKey, v.itemId, Modifier.size(width = 56.dp, height = 40.dp))
                                Column {
                                    Text(v.name, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    Text(if (equipped) "Equipped Entrance Ride" else "Owned Vehicle", color = if (equipped) GoldBright else TextSecondary, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            if (isOwnProfile && !equipped) {
                                val inv = inventory.firstOrNull { it.itemId == v.itemId }
                                if (inv != null) {
                                    TextButton(onClick = { onEquipItem(inv) }) {
                                        Text("Equip", color = CyanDiamond, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAllVehiclesDialog = false
                        onOpenStore()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg)
                ) { Text("Visit Vehicle Store", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { showAllVehiclesDialog = false }) { Text("Close", color = TextSecondary) } }
        )
    }
}

private data class GloryBadgeEntry(
    val title: String,
    val subtitle: String,
    val badgeTag: String,
    val style: WingedBadgeStyle
)

private fun buildGloryBadgeEntries(
    profile: UserPublicProfile,
    inventory: List<InventoryItem>
): List<GloryBadgeEntry> {
    val result = mutableListOf<GloryBadgeEntry>()
    result += GloryBadgeEntry(
        title = "Wealth Crest LV.${profile.wealthLevel}",
        subtitle = "Wealth Honor Tier",
        badgeTag = "LV.${profile.wealthLevel}",
        style = WingedBadgeStyle.FIRE_GOLD
    )
    if (profile.charmLevel > 1) {
        result += GloryBadgeEntry(
            title = "Charm Honor LV.${profile.charmLevel}",
            subtitle = "Gift Charm Tier",
            badgeTag = "LV.${profile.charmLevel}",
            style = WingedBadgeStyle.ICE_CYAN
        )
    }
    if (profile.vipLevel > 0) {
        result += GloryBadgeEntry(
            title = "VIP ${profile.vipLevel} Crown",
            subtitle = "Royal Membership",
            badgeTag = "VIP.${profile.vipLevel}",
            style = WingedBadgeStyle.PURPLE_CROWN
        )
    }
    inventory.filter { it.category in listOf("badge", "frame", "vip") }.forEachIndexed { idx, item ->
        val style = when (idx % 3) {
            0 -> WingedBadgeStyle.BLUE_S_SHIELD
            1 -> WingedBadgeStyle.GOLD_STAR
            else -> WingedBadgeStyle.FIRE_GOLD
        }
        val tag = when {
            item.iconKey.contains("star") -> "STAR"
            item.iconKey.contains("host") -> "HOST"
            else -> "CREST"
        }
        result += GloryBadgeEntry(
            title = item.name,
            subtitle = item.category.uppercase(),
            badgeTag = tag,
            style = style
        )
    }
    profile.badges.forEachIndexed { idx, label ->
        if (result.none { it.title.equals(label, ignoreCase = true) }) {
            result += GloryBadgeEntry(
                title = label,
                subtitle = "Earned Achievement",
                badgeTag = if (label.contains("LV", true)) label.take(6) else "STAR",
                style = if (idx % 2 == 0) WingedBadgeStyle.GOLD_STAR else WingedBadgeStyle.BLUE_S_SHIELD
            )
        }
    }
    return result
}

private fun buildGloryVehicleEntries(
    profile: UserPublicProfile,
    inventory: List<InventoryItem>,
    catalog: List<StoreCatalogItem>
): List<InventoryItem> {
    val owned = inventory.filter { it.category == "vehicle" }.toMutableList()
    if (profile.equippedVehicleId.isNotBlank() && owned.none { it.itemId == profile.equippedVehicleId }) {
        val cat = catalog.firstOrNull { it.id == profile.equippedVehicleId }
        if (cat != null) {
            owned.add(
                0,
                InventoryItem(
                    id = cat.id,
                    itemId = cat.id,
                    userId = profile.userId,
                    category = "vehicle",
                    name = cat.name,
                    iconKey = cat.iconKey,
                    quantity = 1,
                    equipped = true
                )
            )
        }
    }
    return owned
}

@Composable
private fun ProfileStatCounter(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    onClick: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = if (onClick != null) Modifier.clickable { onClick() }.padding(horizontal = 4.dp, vertical = 2.dp) else Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            Text(label, color = TextSecondary, fontSize = 10.sp)
        }
    }
}

@Composable
private fun ProfileUtilityTile(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 2.dp)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(accentColor.copy(alpha = 0.85f), accentColor.copy(alpha = 0.35f))
                    )
                )
                .border(1.2.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
