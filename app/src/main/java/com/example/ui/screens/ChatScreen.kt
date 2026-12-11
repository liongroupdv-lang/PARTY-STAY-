package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FriendRequest
import com.example.data.model.PartyRole
import com.example.data.model.PrivateChatMessage
import com.example.data.model.PrivateChatThread
import com.example.data.model.UserPublicProfile
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.PartyStayBackdrop
import com.example.ui.components.SafeImeCleanup
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow
import com.example.ui.theme.NeonBlueGlow
import com.example.ui.theme.NeonPinkGlow
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ChatScreen(
    currentProfile: UserPublicProfile,
    allProfiles: List<UserPublicProfile>,
    chats: List<PrivateChatThread>,
    activeMessages: List<PrivateChatMessage>,
    friendRequests: List<FriendRequest>,
    selectedChatPartner: UserPublicProfile?,
    onSelectPartner: (UserPublicProfile?) -> Unit,
    onSelectThread: (PrivateChatThread, UserPublicProfile?) -> Unit,
    onSendMessage: (UserPublicProfile, String) -> Unit,
    onSendFriendRequest: (String) -> Unit,
    onRespondFriendRequest: (FriendRequest, Boolean) -> Unit,
    onFollowUser: (UserPublicProfile) -> Unit,
    onReportUser: (String) -> Unit,
    onOpenUserProfile: (UserPublicProfile) -> Unit = {}
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    var messageText by remember { mutableStateOf("") }

    if (selectedChatPartner != null) {
        BackHandler { onSelectPartner(null) }
        SafeImeCleanup()
        PartyStayBackdrop {
            Column(modifier = Modifier.fillMaxSize().imePadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GlassSurface.copy(alpha = 0.8f))
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onSelectPartner(null) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                        FramedAvatar(selectedChatPartner.avatarUri, selectedChatPartner.avatarKey, selectedChatPartner.equippedFrameId, selectedChatPartner.vipLevel, size = 38.dp)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("${selectedChatPartner.countryFlag} ${selectedChatPartner.nickname}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("ID ${selectedChatPartner.partyId}", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                        }
                    }
                    Row {
                        IconButton(onClick = { onFollowUser(selectedChatPartner) }) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = "Follow", tint = GoldPrimary)
                        }
                        IconButton(onClick = { onReportUser(selectedChatPartner.userId) }) {
                            Icon(Icons.Filled.Flag, contentDescription = "Report user", tint = MagentaGlow)
                        }
                    }
                }

                val isOfflineSeller = PartyRole.SELLER in selectedChatPartner.assignedRoles ||
                    selectedChatPartner.userId.startsWith("seller_")
                if (isOfflineSeller) {
                    SellerPaymentChatBanner(
                        sellerName = selectedChatPartner.nickname,
                        onQuickPromptClick = { prompt -> onSendMessage(selectedChatPartner, prompt) }
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(activeMessages, key = { it.id.ifBlank { "${it.senderUid}_${it.text}_${it.createdAt}" } }) { msg ->
                        val isMine = msg.senderUid == currentProfile.userId
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isMine) RoyalPurple else GlassSurface,
                                border = BorderStroke(1.dp, GlassBorder)
                            ) {
                                Text(
                                    text = msg.text,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it.take(500) },
                        placeholder = { Text("Type a message...", color = TextSecondary) },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("private_chat_input"),
                        colors = partyFieldColors()
                    )
                    IconButton(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                onSendMessage(selectedChatPartner, messageText)
                                messageText = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary)
                            .testTag("private_chat_send")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = DeepNavyBg)
                    }
                }
            }
        }
        return
    }

    PartyStayBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Messages & Friends",
                style = MaterialTheme.typography.headlineSmall,
                color = GoldPrimary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
            val followedUsers = remember(currentProfile.followedUserIds, allProfiles) {
                currentProfile.followedUserIds.mapNotNull { uid ->
                    allProfiles.firstOrNull { it.userId == uid && it.userId != currentProfile.userId }
                }
            }
            if (followedUsers.isNotEmpty()) {
                FollowedUsersAvatarStrip(
                    followedUsers = followedUsers,
                    onOpenUserProfile = onOpenUserProfile
                )
            }
            TabRow(selectedTabIndex = tabIndex, containerColor = Color.Transparent, contentColor = GoldPrimary) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Chats (${chats.size})") })
                Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Requests (${friendRequests.count { it.status == "pending" }})") })
                Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text("Online") })
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (tabIndex) {
                    0 -> {
                        if (chats.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text("No private conversations yet. Switch to Online tab to start chatting!", color = TextSecondary, modifier = Modifier.padding(18.dp))
                                }
                            }
                        } else {
                            items(chats, key = { it.id }) { thread ->
                                val otherUid = thread.participantUids.firstOrNull { it != currentProfile.userId } ?: ""
                                val partner = allProfiles.firstOrNull { it.userId == otherUid }
                                GlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectThread(thread, partner) }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        FramedAvatar(partner?.avatarUri ?: "", partner?.avatarKey ?: "fox_gold", partner?.equippedFrameId ?: "", partner?.vipLevel ?: 0, size = 46.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(partner?.nickname ?: thread.participantNames.firstOrNull { it != currentProfile.nickname } ?: "User", color = TextPrimary, fontWeight = FontWeight.Bold)
                                            Text(thread.lastMessage, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        val incoming = friendRequests.filter { it.toUid == currentProfile.userId && it.status == "pending" }
                        if (incoming.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text("No pending friend requests.", color = TextSecondary, modifier = Modifier.padding(18.dp))
                                }
                            }
                        } else {
                            items(incoming, key = { it.id }) { req ->
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${req.fromName} wants to be friends", color = TextPrimary, modifier = Modifier.weight(1f))
                                        Row {
                                            IconButton(onClick = { onRespondFriendRequest(req, true) }) {
                                                Icon(Icons.Filled.Check, contentDescription = "Accept", tint = EmeraldLive)
                                            }
                                            IconButton(onClick = { onRespondFriendRequest(req, false) }) {
                                                Icon(Icons.Filled.Close, contentDescription = "Decline", tint = MagentaGlow)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        val others = allProfiles.filter { it.userId != currentProfile.userId }
                        items(others, key = { it.userId }) { user ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                        FramedAvatar(user.avatarUri, user.avatarKey, user.equippedFrameId, user.vipLevel, size = 44.dp)
                                        Column {
                                            Text("${user.countryFlag} ${user.nickname}", color = TextPrimary, fontWeight = FontWeight.Bold)
                                            Text("ID ${user.partyId}", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(
                                            onClick = { onSelectPartner(user) },
                                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                                        ) { Text("Chat") }
                                        IconButton(onClick = { onSendFriendRequest(user.userId) }) {
                                            Icon(Icons.Filled.PersonAdd, contentDescription = "Add Friend", tint = CyanDiamond)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FollowedUsersAvatarStrip(
    followedUsers: List<UserPublicProfile>,
    onOpenUserProfile: (UserPublicProfile) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.6.dp,
            brush = Brush.horizontalGradient(
                listOf(CyanDiamond, NeonBlueGlow, ElectricViolet, CyanDiamond)
            )
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF06166E).copy(alpha = 0.94f),
                        Color(0xFF0E2AA8).copy(alpha = 0.90f),
                        Color(0xFF081463).copy(alpha = 0.94f)
                    )
                )
            )
            .testTag("messages_followed_strip")
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("messages_followed_row"),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(followedUsers, key = { it.userId }) { user ->
                val isOnline = user.onlineStatus != "offline"
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .semantics { contentDescription = "${user.nickname} profile" }
                        .clickable { onOpenUserProfile(user) }
                        .testTag("followed_user_avatar_${user.userId}"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        ElectricViolet.copy(alpha = 0.45f),
                                        CyanDiamond.copy(alpha = 0.18f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .border(
                                width = 2.dp,
                                brush = Brush.sweepGradient(
                                    listOf(
                                        NeonPinkGlow,
                                        CyanDiamond,
                                        ElectricViolet,
                                        NeonBlueGlow,
                                        NeonPinkGlow
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        FramedAvatar(
                            avatarUri = user.avatarUri,
                            avatarKey = user.avatarKey,
                            frameId = user.equippedFrameId,
                            vipLevel = user.vipLevel,
                            size = 50.dp
                        )
                    }
                    if (isOnline) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00E676))
                                .border(1.6.dp, Color(0xFF03092C), CircleShape)
                                .testTag("followed_user_online_${user.userId}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerPaymentChatBanner(
    sellerName: String,
    onQuickPromptClick: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF0F1830),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("seller_chat_payment_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = "Verified Offline Seller",
                    tint = CyanDiamond,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Offline Diamond Seller • Direct Payment",
                    style = MaterialTheme.typography.labelLarge,
                    color = GoldBright,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Text(
                text = "Ask $sellerName directly in chat for their bKash, Nagad, or local payment number to purchase Diamonds.",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val prompts = listOf(
                    Triple(
                        "seller_quick_prompt_bkash",
                        "Send bKash number",
                        "Hi! Please send your bKash number to purchase Diamonds."
                    ),
                    Triple(
                        "seller_quick_prompt_nagad",
                        "Send Nagad number",
                        "Hi! Please send your Nagad number to purchase Diamonds."
                    ),
                    Triple(
                        "seller_quick_prompt_local",
                        "Want to buy Diamonds",
                        "Hi! I want to buy Diamonds. Please share your payment number."
                    )
                )
                items(prompts, key = { it.first }) { (tag, label, message) ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GoldPrimary.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onQuickPromptClick(message) }
                            .testTag(tag)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

