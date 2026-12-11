package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.auth.AuthConfig
import com.example.data.model.CountryOption
import com.example.data.model.GlobalCountryCatalog
import com.example.data.model.PartyStayCatalogDefaults
import com.example.data.model.UserPublicProfile
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.PartyStayBackdrop
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalVelvet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    isDemoMode: Boolean,
    currentProfile: UserPublicProfile,
    detectedCountry: CountryOption,
    isAdmin: Boolean,
    onBack: (() -> Unit)? = null,
    onSwitchDemoPersona: (String) -> Unit,
    onRegisterNewUser: (nickname: String, country: CountryOption, gender: String) -> Unit = { _, _, _ -> },
    onSelectCountry: (CountryOption) -> Unit,
    onResetDemoData: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenStore: () -> Unit
) {
    var autoMuteOnJoin by remember { mutableStateOf(false) }
    var giftAnimationsEnabled by remember { mutableStateOf(true) }
    var messageAlertsEnabled by remember { mutableStateOf(true) }
    var showRegisterDialog by remember { mutableStateOf(false) }

    PartyStayBackdrop {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onBack != null) {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                            }
                        }
                        Text("Settings & Demo Lab", style = MaterialTheme.typography.headlineSmall, color = GoldPrimary)
                    }
                    if (isDemoMode) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EmeraldLive.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, EmeraldLive)
                        ) {
                            Text(
                                text = "DEMO MODE",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldLive,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Demo Mode Isolation Banner & Persona Switcher
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = GoldBorder) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Science, contentDescription = null, tint = GoldPrimary)
                            Text("Demo Mode & Test Personas", style = MaterialTheme.typography.titleMedium, color = GoldPrimary, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "You are exploring PARTY STAY with isolated local sample data. No Gmail, Google Sign-In, OTP, or live user accounts are connected.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(RoyalVelvet.copy(alpha = 0.7f))
                                .padding(10.dp)
                        ) {
                            FramedAvatar(currentProfile.avatarUri, currentProfile.avatarKey, currentProfile.equippedFrameId, currentProfile.vipLevel, size = 44.dp)
                            Column {
                                Text(currentProfile.nickname, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text("Party ID: ${currentProfile.partyId} • ${if (isAdmin) "Admin Role" else currentProfile.officialBadge.ifBlank { "Member" }}", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                            }
                        }

                        Text("Switch Active Demo Profile:", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            DemoPersonaRow(
                                title = "Nehal (Demo VIP Host)",
                                subtitle = "Test rooms, gifts, wallet exchange, VIP & family",
                                selected = currentProfile.userId == AuthConfig.DEMO_HOST_UID,
                                tag = "settings_persona_host",
                                onClick = { onSwitchDemoPersona(AuthConfig.DEMO_HOST_UID) }
                            )
                            DemoPersonaRow(
                                title = "MR KOKO (Agency Owner)",
                                subtitle = "Test Agency Center host recruitment & 4% rebates",
                                selected = currentProfile.userId == AuthConfig.DEMO_AGENCY_UID,
                                tag = "settings_persona_agency",
                                onClick = { onSwitchDemoPersona(AuthConfig.DEMO_AGENCY_UID) }
                            )
                            DemoPersonaRow(
                                title = "Meet (Demo Admin)",
                                subtitle = "Unlock full Admin Command Center & moderation",
                                selected = currentProfile.userId == AuthConfig.DEMO_ADMIN_UID,
                                tag = "settings_persona_admin",
                                onClick = { onSwitchDemoPersona(AuthConfig.DEMO_ADMIN_UID) }
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onResetDemoData,
                                border = BorderStroke(1.dp, CyanDiamond),
                                modifier = Modifier.weight(1f).testTag("settings_reset_demo_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, tint = CyanDiamond, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reset Demo", color = CyanDiamond)
                            }
                            Button(
                                onClick = {
                                    if (!isAdmin) onSwitchDemoPersona(AuthConfig.DEMO_ADMIN_UID)
                                    onOpenAdminPanel()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                                modifier = Modifier.weight(1f).testTag("settings_open_admin_button")
                            ) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Admin Panel", fontWeight = FontWeight.Bold)
                            }
                        }

                        Button(
                            onClick = { showRegisterDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = DeepNavyBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_register_new_user_button")
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Register New Account (7-Day Welcome Reward)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Registered Country Location (Auto-Detected on Home Page)
            item {
                var locationSearch by remember { mutableStateOf("") }
                val locationMatches = remember(locationSearch) {
                    GlobalCountryCatalog.searchCountries(locationSearch)
                }
                GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = GoldBorder) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Registered Location: ${detectedCountry.flag} ${detectedCountry.name} (${detectedCountry.isoCode})",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Home Page automatically shows rooms from your registered country first.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        OutlinedTextField(
                            value = locationSearch,
                            onValueChange = { locationSearch = it },
                            label = { Text("Search 240+ countries") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CyanDiamond) },
                            colors = partyFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(locationMatches, key = { it.isoCode.ifBlank { it.name } }) { country ->
                                val selected = country.isoCode == detectedCountry.isoCode || country.name == detectedCountry.name
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) GoldPrimary.copy(alpha = 0.25f) else RoyalVelvet.copy(alpha = 0.6f),
                                    border = BorderStroke(1.dp, if (selected) GoldPrimary else GlassBorder),
                                    modifier = Modifier
                                        .clickable { onSelectCountry(country) }
                                        .testTag("settings_country_${country.name}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(country.flag)
                                        Text(
                                            text = country.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) GoldBright else TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Room & App Preferences
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Voice & App Preferences", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                        PreferenceSwitchRow("Auto-mute mic when joining seat", autoMuteOnJoin) { autoMuteOnJoin = it }
                        PreferenceSwitchRow("Animated luxury gift effects", giftAnimationsEnabled) { giftAnimationsEnabled = it }
                        PreferenceSwitchRow("Chat & friend request alerts", messageAlertsEnabled) { messageAlertsEnabled = it }
                    }
                }
            }

            // Quick Feature Shortcuts
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Quick Exploration", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onOpenWallet,
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                modifier = Modifier.weight(1f)
                            ) { Text("Wallet & Exchange") }
                            Button(
                                onClick = onOpenStore,
                                colors = ButtonDefaults.buttonColors(containerColor = MagentaGlow),
                                modifier = Modifier.weight(1f)
                            ) { Text("VIP & Gift Store") }
                        }
                    }
                }
            }

            // Future Custom Authentication Architecture Info
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = CyanDiamond.copy(alpha = 0.45f)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = CyanDiamond)
                            Text("Custom Authentication Ready", style = MaterialTheme.typography.titleMedium, color = CyanDiamond)
                        }
                        Text(
                            text = "Authentication is cleanly isolated in the AuthModule (SessionGateway). When your custom login & registration backend is ready, connect it there without modifying Home, Rooms, Wallet, Family, Agency, or Store UI.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (showRegisterDialog) {
        var newNickname by remember { mutableStateOf("") }
        var selectedRegCountry by remember { mutableStateOf(detectedCountry) }
        var regCountryQuery by remember { mutableStateOf("") }
        val filteredRegCountries = remember(regCountryQuery) {
            GlobalCountryCatalog.searchCountries(regCountryQuery)
        }
        var selectedGender by remember { mutableStateOf("male") }

        AlertDialog(
            onDismissRequest = { showRegisterDialog = false },
            containerColor = RoyalVelvet,
            title = {
                Text("Register New User", color = GoldPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "New accounts receive the exclusive 7-Day Daily Welcome Reward popup on first login.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = newNickname,
                        onValueChange = { newNickname = it.take(32) },
                        label = { Text("Nickname") },
                        singleLine = true,
                        colors = partyFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_nickname_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("male", "female").forEach { g ->
                            FilterChip(
                                selected = selectedGender == g,
                                onClick = { selectedGender = g },
                                label = { Text(g.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                    Text(
                        text = "Registration Country: ${selectedRegCountry.flag} ${selectedRegCountry.name}",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldBright
                    )
                    OutlinedTextField(
                        value = regCountryQuery,
                        onValueChange = { regCountryQuery = it },
                        label = { Text("Filter countries") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CyanDiamond) },
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(filteredRegCountries, key = { it.isoCode.ifBlank { it.name } }) { c ->
                            FilterChip(
                                selected = selectedRegCountry.isoCode == c.isoCode || selectedRegCountry.name == c.name,
                                onClick = { selectedRegCountry = c },
                                label = { Text("${c.flag} ${c.name}") }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = newNickname.trim().ifBlank { "New Star" }
                        showRegisterDialog = false
                        onRegisterNewUser(clean, selectedRegCountry, selectedGender)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = DeepNavyBg),
                    modifier = Modifier.testTag("register_submit_button")
                ) {
                    Text("Register & Sign In", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRegisterDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun DemoPersonaRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    tag: String = "",
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) GoldPrimary.copy(alpha = 0.16f) else RoyalVelvet.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, if (selected) GoldPrimary else GlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            if (selected) {
                Icon(Icons.Filled.LockOpen, contentDescription = "Active", tint = GoldPrimary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun PreferenceSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
