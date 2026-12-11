package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Image
import androidx.compose.material.icons.filled.EventSeat
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CountryOption
import com.example.data.model.GlobalCountryCatalog
import com.example.data.model.PartyStayCatalogDefaults
import com.example.data.model.UserPublicProfile
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.PartyStayBackdrop
import com.example.ui.components.SafeImeCleanup
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepBlueBg
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueBorder
import com.example.ui.theme.NeonBlueGlow
import com.example.ui.theme.RoyalVelvet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CreateRoomScreen(
    currentProfile: UserPublicProfile,
    detectedCountry: CountryOption,
    onBack: () -> Unit,
    onCreateRoom: (
        title: String,
        roomAvatarUri: String,
        roomCoverUri: String,
        seatCount: Int,
        announcement: String,
        countryOption: CountryOption,
        category: String,
        backgroundTheme: String,
        password: String
    ) -> Unit
) {
    var roomName by remember { mutableStateOf("${currentProfile.nickname}'s Party") }
    var roomAnnouncement by remember { mutableStateOf("Welcome everyone! Tap a mic seat to talk & send gifts.") }
    var selectedCountry by remember(detectedCountry) { mutableStateOf(detectedCountry) }
    var selectedDpUri by remember { mutableStateOf("") }
    var selectedCoverUri by remember { mutableStateOf("") }
    var selectedPresetKey by remember { mutableStateOf(currentProfile.avatarKey.ifBlank { "fox_gold" }) }
    var selectedCategory by remember { mutableStateOf("Official") }
    var selectedTheme by remember { mutableStateOf("royal_castle") }
    var selectedSeatCount by remember { mutableIntStateOf(40) }
    var password by remember { mutableStateOf("") }
    var showNameError by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    SafeImeCleanup()

    val dpPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                selectedDpUri = uri.toString()
            }
        }
    )

    val coverPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                selectedCoverUri = uri.toString()
            }
        }
    )

    PartyStayBackdrop {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .testTag("create_room_list"),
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
                        IconButton(
                            onClick = {
                                focusManager.clearFocus(force = true)
                                keyboardController?.hide()
                                onBack()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GlassSurface)
                                .testTag("create_room_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Create Room",
                                style = MaterialTheme.typography.headlineSmall,
                                color = GoldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Open a $selectedSeatCount-seat live audio room",
                                style = MaterialTheme.typography.labelMedium,
                                color = CyanDiamond
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NeonBlue.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, NeonBlueBorder)
                    ) {
                        Text(
                            text = "${selectedCountry.flag} ${selectedCountry.name}",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Room Profile Picture (DP)
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = NeonBlueBorder,
                    containerColor = DeepBlueBg.copy(alpha = 0.8f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Room Profile Picture (DP)",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        FramedAvatar(
                            avatarUri = selectedDpUri,
                            avatarKey = selectedPresetKey,
                            frameId = "frame_royal_gold",
                            vipLevel = 5,
                            size = 84.dp,
                            contentDescription = "Room Profile Picture"
                        )
                        OutlinedButton(
                            onClick = {
                                dpPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, NeonBlueGlow),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("create_room_pick_dp_button")
                        ) {
                            Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = NeonBlueGlow)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (selectedDpUri.isBlank()) "Upload Room DP Photo" else "Change Room DP Photo",
                                color = NeonBlueGlow,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text("Or choose a Party Stay DP / Cover preset:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "fox_gold" to "Fox Mascot",
                                "royal_castle" to "Royal Castle",
                                "neon_lounge" to "Neon Lounge"
                            ).forEach { (key, label) ->
                                val active = selectedDpUri.isBlank() && selectedPresetKey == key
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) NeonBlue.copy(alpha = 0.35f) else RoyalVelvet.copy(alpha = 0.6f),
                                    border = BorderStroke(1.dp, if (active) NeonBlueGlow else GlassBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            selectedDpUri = ""
                                            selectedPresetKey = key
                                            if (key != "fox_gold") selectedTheme = key
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (active) GoldBright else TextSecondary,
                                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }

                        // Room Cover Photo / Fantasy Background
                        Text(
                            text = "Room Cover Photo / Background",
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, NeonBlueBorder, RoundedCornerShape(14.dp))
                        ) {
                            if (selectedCoverUri.isNotBlank()) {
                                AsyncImage(
                                    model = selectedCoverUri,
                                    contentDescription = "Room Cover Preview",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                val coverRes = if (selectedTheme == "neon_lounge") {
                                    R.drawable.img_room_bg_neon_lounge_1796668010653
                                } else {
                                    R.drawable.img_room_bg_royal_castle_1796668009142
                                }
                                Image(
                                    painter = painterResource(id = coverRes),
                                    contentDescription = "Room Background Preview",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = DeepNavyBg.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, GoldPrimary),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = if (selectedCoverUri.isNotBlank()) "Custom Cover" else selectedTheme.replace('_', ' ').uppercase(),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                coverPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            border = BorderStroke(1.dp, CyanDiamond),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("create_room_pick_cover_button")
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = CyanDiamond)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (selectedCoverUri.isBlank()) "Upload Room Cover Photo" else "Change Room Cover Photo",
                                color = CyanDiamond,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Room Name & Announcement
            item {
                GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = GlassBorder) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Room Details", style = MaterialTheme.typography.titleMedium, color = GoldPrimary, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = roomName,
                            onValueChange = {
                                roomName = it.take(80)
                                showNameError = false
                            },
                            label = { Text("Room Name") },
                            placeholder = { Text("Enter your room name...") },
                            singleLine = true,
                            isError = showNameError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_room_name_input"),
                            colors = partyFieldColors()
                        )
                        if (showNameError) {
                            Text(
                                text = "Please enter a room name.",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        OutlinedTextField(
                            value = roomAnnouncement,
                            onValueChange = { roomAnnouncement = it.take(240) },
                            label = { Text("Room Announcement") },
                            placeholder = { Text("Share rules or welcome greeting...") },
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_room_announcement_input"),
                            colors = partyFieldColors()
                        )

                        Text("Seat Capacity", style = MaterialTheme.typography.labelLarge, color = GoldBright, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(8, 16, 32, 40).forEach { count ->
                                val selected = selectedSeatCount == count
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) NeonBlue.copy(alpha = 0.45f) else RoyalVelvet.copy(alpha = 0.6f),
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) NeonBlueGlow else GlassBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedSeatCount = count }
                                        .testTag("create_room_capacity_$count")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.EventSeat,
                                            contentDescription = "$count seats",
                                            tint = if (selected) GoldBright else TextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "$count Seats",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) GoldBright else TextPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Text("Room Category", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("Official", "Party", "Music", "Dating", "Gaming")) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonBlue,
                                        selectedLabelColor = TextPrimary,
                                        containerColor = GlassSurface,
                                        labelColor = TextSecondary
                                    )
                                )
                            }
                        }

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it.take(20) },
                            label = { Text("Room Passcode (Optional)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_room_password_input"),
                            colors = partyFieldColors()
                        )
                    }
                }
            }

            // Room Country (All ISO 3166-1 Countries Worldwide with quick search)
            item {
                var countryQuery by remember { mutableStateOf("") }
                val filteredRoomCountries = remember(countryQuery) {
                    GlobalCountryCatalog.searchCountries(countryQuery)
                }
                GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = NeonBlueBorder) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Public, contentDescription = null, tint = NeonBlueGlow)
                            Column {
                                Text("Room Country", style = MaterialTheme.typography.titleMedium, color = GoldPrimary, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Selected: ${selectedCountry.flag} ${selectedCountry.name} (${selectedCountry.isoCode})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanDiamond
                                )
                            }
                        }

                        OutlinedTextField(
                            value = countryQuery,
                            onValueChange = { countryQuery = it },
                            label = { Text("Search any country or ISO code") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = null, tint = CyanDiamond)
                            },
                            colors = partyFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_room_country_search")
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                items = filteredRoomCountries,
                                key = { it.isoCode.ifBlank { it.name } }
                            ) { country ->
                                val isSelected = selectedCountry.isoCode == country.isoCode || selectedCountry.name == country.name
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) NeonBlue.copy(alpha = 0.45f) else RoyalVelvet.copy(alpha = 0.6f),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) NeonBlueGlow else GlassBorder
                                    ),
                                    modifier = Modifier
                                        .clickable { selectedCountry = country }
                                        .testTag("create_room_country_${country.name}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(country.flag, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = country.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isSelected) GoldBright else TextPrimary,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Create Room Button
            item {
                Button(
                    onClick = {
                        focusManager.clearFocus(force = true)
                        keyboardController?.hide()
                        val trimmed = roomName.trim()
                        if (trimmed.isEmpty()) {
                            showNameError = true
                            return@Button
                        }
                        onCreateRoom(
                            trimmed,
                            selectedDpUri,
                            selectedCoverUri,
                            selectedSeatCount,
                            roomAnnouncement,
                            selectedCountry,
                            selectedCategory,
                            selectedTheme,
                            password
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .border(
                            1.5.dp,
                            Brush.horizontalGradient(listOf(NeonBlueGlow, GoldPrimary)),
                            RoundedCornerShape(16.dp)
                        )
                        .testTag("create_room_submit_button")
                ) {
                    Icon(Icons.Filled.AddCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("CREATE ROOM", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
