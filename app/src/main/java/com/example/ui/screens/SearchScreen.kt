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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.UserPublicProfile
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.LevelChip
import com.example.ui.components.OfficialBadgeChip
import com.example.ui.components.PartyStayBackdrop
import com.example.ui.components.SafeImeCleanup
import com.example.ui.components.VipBadgeChip
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepBlueBg
import com.example.ui.theme.DeepNavyBg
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
import com.example.ui.viewmodel.PartyViewModel.UserSearchState

@Composable
fun SearchScreen(
    searchState: UserSearchState,
    onSearchExactId: (String) -> Unit,
    onClearSearch: () -> Unit,
    onOpenUserProfile: (UserPublicProfile) -> Unit,
    onChatUser: (UserPublicProfile) -> Unit,
    onBack: () -> Unit
) {
    var userIdQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    SafeImeCleanup()

    val triggerSearch = {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        onSearchExactId(userIdQuery)
    }

    PartyStayBackdrop {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                            onClearSearch()
                            onBack()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(GlassSurface)
                            .testTag("search_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Search User ID",
                            style = MaterialTheme.typography.headlineSmall,
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Find any member by exact Party Stay ID",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanDiamond
                        )
                    }
                }
            }

            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = NeonBlueBorder,
                    containerColor = DeepBlueBg.copy(alpha = 0.85f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = userIdQuery,
                            onValueChange = { input ->
                                userIdQuery = input.filter { it.isDigit() || it.isLetterOrDigit() }.take(24)
                                if (userIdQuery.isBlank()) onClearSearch()
                            },
                            label = { Text("Enter Exact User ID") },
                            placeholder = { Text("e.g. 819812464") },
                            leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = "Search ID", tint = NeonBlueGlow)
                            },
                            trailingIcon = {
                                if (userIdQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            userIdQuery = ""
                                            onClearSearch()
                                        }
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear", tint = TextSecondary)
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(onSearch = { triggerSearch() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_user_id_input"),
                            colors = partyFieldColors()
                        )

                        Button(
                            onClick = triggerSearch,
                            enabled = userIdQuery.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonBlue,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("search_submit_button")
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Search Exact ID", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                when (searchState) {
                    UserSearchState.Idle -> {
                        GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = GlassBorder) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PersonSearch,
                                    contentDescription = null,
                                    tint = NeonBlueGlow,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "Exact User ID Lookup",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Enter the complete numeric User ID above and tap Search to locate their profile.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    UserSearchState.Searching -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = NeonBlueGlow)
                        }
                    }

                    is UserSearchState.NotFound -> {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_not_found_card"),
                            borderColor = CoralAlert.copy(alpha = 0.7f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SearchOff,
                                    contentDescription = "User Not Found",
                                    tint = CoralAlert,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "User Not Found",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CoralAlert,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.testTag("search_not_found_text")
                                )
                                Text(
                                    text = "No user exists with exact ID \"${searchState.searchedId}\". Please check the ID number and try again.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    is UserSearchState.Found -> {
                        val user = searchState.profile
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenUserProfile(user) }
                                .testTag("search_result_card"),
                            borderColor = GoldBorder
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    FramedAvatar(
                                        avatarUri = user.avatarUri,
                                        avatarKey = user.avatarKey,
                                        frameId = user.equippedFrameId,
                                        vipLevel = user.vipLevel,
                                        size = 68.dp,
                                        contentDescription = "${user.nickname} profile picture"
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = user.nickname,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.testTag("search_result_username")
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                color = GoldPrimary.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, GoldBorder)
                                            ) {
                                                Text(
                                                    text = "ID ${user.partyId}",
                                                    modifier = Modifier
                                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                                        .testTag("search_result_id"),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = GoldBright,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Text(
                                                text = "${user.countryFlag} ${user.countryName}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = CyanDiamond
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            VipBadgeChip(user.vipLevel)
                                            OfficialBadgeChip(user.officialBadge)
                                            LevelChip("LV", user.wealthLevel, MagentaGlow)
                                        }
                                    }
                                }

                                if (user.bio.isNotBlank()) {
                                    Text(
                                        text = user.bio,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { onOpenUserProfile(user) },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("search_view_profile_button")
                                    ) {
                                        Text("View Profile", fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { onChatUser(user) },
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = TextPrimary),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("search_chat_button")
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Chat", fontWeight = FontWeight.Bold)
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
