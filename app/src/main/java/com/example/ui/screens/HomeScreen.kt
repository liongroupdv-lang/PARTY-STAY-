package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddHome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.UiState
import com.example.data.model.AppConfig
import com.example.data.model.CountryOption
import com.example.data.model.GlobalCountryCatalog
import com.example.data.model.UserPublicProfile
import com.example.data.model.VoiceRoom
import com.example.data.model.WelcomeRewardProgress
import kotlinx.coroutines.launch
import com.example.ui.components.CountryFlagGraphic
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.SafeImeCleanup
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueBorder
import com.example.ui.theme.NeonBlueGlow
import com.example.ui.theme.RoyalVelvet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    currentProfile: UserPublicProfile,
    detectedCountry: CountryOption,
    roomsState: UiState<List<VoiceRoom>>,
    allProfiles: List<UserPublicProfile>,
    appConfig: AppConfig,
    isDemoMode: Boolean = true,
    welcomeProgress: WelcomeRewardProgress? = null,
    onOpenWelcomePopup: () -> Unit = {},
    onOpenCreateRoom: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenRanking: () -> Unit,
    onJoinRoom: (VoiceRoom) -> Unit,
    onOpenUserProfile: (UserPublicProfile) -> Unit,
    onOpenStore: () -> Unit,
    onOpenSettings: () -> Unit = {}
) {
    var selectedCountryFilter by remember { mutableStateOf<CountryOption?>(null) } // null = All Countries
    var showMoreCountriesDialog by remember { mutableStateOf(false) }
    var passwordPromptRoom by remember { mutableStateOf<VoiceRoom?>(null) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val clearIme = {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }
    SafeImeCleanup()

    val glowTransition = rememberInfiniteTransition(label = "neon_home_glow")
    val glowAlpha by glowTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val allGlobalCountries = remember { GlobalCountryCatalog.allCountries }
    val flagBarListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF02043C),
                        Color(0xFF06117B),
                        Color(0xFF02043D)
                    )
                )
            )
    ) {
        // Multi-radial spotlights + diagonal neon beams matching index__3__8fcd6fc5.html
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xD90067FF), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.18f),
                    radius = size.width * 0.85f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.18f),
                radius = size.width * 0.85f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x738400FF), Color.Transparent),
                    center = Offset(size.width * 0.10f, size.height * 0.60f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.10f, size.height * 0.60f),
                radius = size.width * 0.72f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x5900AEFF), Color.Transparent),
                    center = Offset(size.width * 0.90f, size.height * 0.75f),
                    radius = size.width * 0.72f
                ),
                center = Offset(size.width * 0.90f, size.height * 0.75f),
                radius = size.width * 0.72f
            )
            val step = size.width * 0.24f
            var x = -size.height * 0.4f
            while (x < size.width * 1.4f) {
                drawLine(
                    color = Color(0x2800AAFF).copy(alpha = 0.16f * glowAlpha),
                    start = Offset(x, 0f),
                    end = Offset(x + size.height * 0.45f, size.height),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
                x += step
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("home_list"),
            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. Top Header: Fox Mascot + Crowned PARTY STAY + Search / CreateRoom(+) / Trophy
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.size(66.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .align(Alignment.CenterStart)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xFF47F6FF), Color(0xFF0A43E2), Color(0x0002083D))
                                        )
                                    )
                                    .border(2.dp, Color(0xFF47F6FF).copy(alpha = 0.85f), CircleShape)
                                    .padding(2.5.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_party_stay_fox_icon_1796667990725),
                                    contentDescription = "Party Stay Fox Mascot",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = Color(0xFFFF45C2),
                                modifier = Modifier
                                    .size(20.dp)
                                    .align(Alignment.TopEnd)
                                    .offset(x = 2.dp, y = 1.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .graphicsLayer { rotationZ = -4f }
                                .padding(start = 2.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy((-4).dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WorkspacePremium,
                                    contentDescription = "Party Stay Crown",
                                    tint = Color(0xFFFFD83B),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "PARTY",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Black,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 24.sp,
                                        letterSpacing = 0.8.sp,
                                        shadow = Shadow(
                                            color = Color(0xFF020C3B),
                                            offset = Offset(3f, 4f),
                                            blurRadius = 5f
                                        )
                                    ),
                                    color = Color(0xFFFFE13A)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "STAY",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Black,
                                            fontStyle = FontStyle.Italic,
                                            fontSize = 21.sp,
                                            letterSpacing = 1.sp,
                                            shadow = Shadow(
                                                color = Color(0xFF020C3B),
                                                offset = Offset(3f, 4f),
                                                blurRadius = 5f
                                            )
                                        ),
                                        color = Color.White
                                    )
                                    if (welcomeProgress?.eligible == true && !welcomeProgress.completed) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = GoldPrimary.copy(alpha = 0.25f),
                                            border = BorderStroke(1.dp, GoldBright),
                                            modifier = Modifier
                                                .clickable { onOpenWelcomePopup() }
                                                .testTag("home_welcome_reward_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.CardGiftcard,
                                                    contentDescription = "Daily Reward",
                                                    tint = GoldBright,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = "7D GIFT",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = GoldBright,
                                                    fontWeight = FontWeight.Black
                                                )
                                            }
                                        }
                                    } else if (isDemoMode) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = EmeraldLive.copy(alpha = 0.22f),
                                            border = BorderStroke(1.dp, EmeraldLive),
                                            modifier = Modifier
                                                .clickable { onOpenSettings() }
                                                .testTag("home_demo_badge")
                                        ) {
                                            Text(
                                                text = "DEMO",
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldLive,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                clearIme()
                                onOpenSearch()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search User ID",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                clearIme()
                                onOpenCreateRoom()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_create_room_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddHome,
                                contentDescription = "Create Room",
                                tint = Color.White,
                                modifier = Modifier.size(29.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                clearIme()
                                onOpenRanking()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_ranking_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "Rankings",
                                tint = Color(0xFFFFD83B),
                                modifier = Modifier.size(31.dp)
                            )
                        }
                    }
                }
            }

            // 2. Global ISO 3166-1 Country Flag Bar (ALL -> BD, IN, PK -> A-Z Worldwide + Search)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color.Transparent,
                        border = BorderStroke(2.dp, Color(0xFF47F6FF).copy(alpha = glowAlpha)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xFF0C56FF),
                                            Color(0xFF05248E),
                                            Color(0xFF0734BC)
                                        )
                                    )
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            val allSelected = selectedCountryFilter == null
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (allSelected) Color(0xFF47F6FF).copy(alpha = 0.22f) else Color.Transparent
                                    )
                                    .then(
                                        if (allSelected) {
                                            Modifier.border(1.2.dp, Color(0xFF7DF8FF), RoundedCornerShape(16.dp))
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { selectedCountryFilter = null }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("country_filter_all"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Public,
                                    contentDescription = "ALL Countries",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "All",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
                                    color = Color(0xFFFFE138),
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }

                            CountryBarDivider()

                            LazyRow(
                                state = flagBarListState,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("country_flags_row"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp)
                            ) {
                                items(
                                    items = allGlobalCountries,
                                    key = { it.isoCode.ifBlank { it.name } }
                                ) { country ->
                                    val isSelected = selectedCountryFilter?.isoCode?.equals(country.isoCode, ignoreCase = true) == true ||
                                        selectedCountryFilter?.name?.equals(country.name, ignoreCase = true) == true
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .then(
                                                    if (isSelected) {
                                                        Modifier
                                                            .background(GoldPrimary.copy(alpha = 0.32f))
                                                            .border(1.8.dp, GoldBright, RoundedCornerShape(6.dp))
                                                            .padding(2.dp)
                                                    } else {
                                                        Modifier.padding(1.dp)
                                                    }
                                                )
                                                .clickable { selectedCountryFilter = country }
                                                .semantics {
                                                    contentDescription = "${country.name} (${country.isoCode})"
                                                }
                                                .testTag("country_filter_${country.name}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CountryFlagGraphic(
                                                countryName = country.name,
                                                fallbackEmoji = country.flag,
                                                isoCode = country.isoCode,
                                                shape = RoundedCornerShape(4.dp),
                                                modifier = Modifier.size(width = 33.dp, height = 22.dp)
                                            )
                                        }
                                        CountryBarDivider()
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { showMoreCountriesDialog = true }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .testTag("country_filter_more"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MoreHoriz,
                                    contentDescription = "Search All Countries",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    // Country name tooltip / label displayed whenever a flag is tapped
                    val activeCountry = selectedCountryFilter
                    AnimatedVisibility(visible = activeCountry != null) {
                        if (activeCountry != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF0A248A).copy(alpha = 0.92f),
                                border = BorderStroke(1.2.dp, GoldBright.copy(alpha = 0.8f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("country_selected_tooltip")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        CountryFlagGraphic(
                                            countryName = activeCountry.name,
                                            fallbackEmoji = activeCountry.flag,
                                            isoCode = activeCountry.isoCode,
                                            shape = CircleShape,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "${activeCountry.name} (${activeCountry.isoCode})",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = GoldBright,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Search",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CyanDiamond,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { showMoreCountriesDialog = true }
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                        Text(
                                            text = "ALL 🌐",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFF1F6BFF).copy(alpha = 0.65f))
                                                .clickable { selectedCountryFilter = null }
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Festive "Welcome — Happy to see you here!" Winged Showcase Banner
            item {
                WelcomeWingedShowcaseBanner(
                    subtitle = appConfig.announcementTitle.ifBlank { "Happy to see you here!" },
                    glowAlpha = glowAlpha,
                    onOpenStore = {
                        clearIme()
                        onOpenStore()
                    }
                )
            }

            // 4. Country-Sorted 2-Column Ornate Ranked Room Cards (own country first, global below)
            when (roomsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = NeonBlueGlow)
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = roomsState.message,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    val allRooms = roomsState.data

                    if (selectedCountryFilter == null) {
                        val myCountryRooms = allRooms.filter {
                            it.countryName.equals(detectedCountry.name, ignoreCase = true)
                        }
                        val otherCountryRooms = allRooms.filterNot {
                            it.countryName.equals(detectedCountry.name, ignoreCase = true)
                        }
                        val orderedRooms = myCountryRooms + otherCountryRooms

                        if (orderedRooms.isEmpty()) {
                            item {
                                EmptyRoomsCard(
                                    countryLabel = "any country",
                                    onCreateRoom = {
                                        clearIme()
                                        onOpenCreateRoom()
                                    }
                                )
                            }
                        } else {
                            if (myCountryRooms.isNotEmpty()) {
                                item {
                                    CountrySectionHeader(
                                        countryName = detectedCountry.name,
                                        fallbackFlag = detectedCountry.flag,
                                        title = "${detectedCountry.name} Rooms (Your Country)",
                                        count = myCountryRooms.size,
                                        accentColor = GoldBright
                                    )
                                }
                            }
                            val chunks = orderedRooms.chunked(2)
                            items(chunks.size) { rowIdx ->
                                RoomGridRow(
                                    rowRooms = chunks[rowIdx],
                                    startRank = rowIdx * 2 + 1,
                                    onRoomClick = { room ->
                                        clearIme()
                                        if (room.passwordProtected && room.ownerId != currentProfile.userId) {
                                            passwordPromptRoom = room
                                        } else {
                                            onJoinRoom(room)
                                        }
                                    }
                                )
                            }
                        }
                    } else {
                        val selected = selectedCountryFilter!!
                        val countryRooms = allRooms.filter { room ->
                            val resolved = GlobalCountryCatalog.detectCountry(
                                countryName = room.countryName,
                                countryCode = room.countryCode,
                                countryFlag = room.countryFlag
                            )
                            resolved.isoCode.equals(selected.isoCode, ignoreCase = true) ||
                                room.countryName.equals(selected.name, ignoreCase = true)
                        }
                        item {
                            CountrySectionHeader(
                                countryName = selected.name,
                                fallbackFlag = selected.flag,
                                isoCode = selected.isoCode,
                                title = "${selected.name} Rooms",
                                count = countryRooms.size,
                                accentColor = GoldBright
                            )
                        }
                        if (countryRooms.isEmpty()) {
                            item {
                                EmptyRoomsCard(
                                    countryLabel = "${selectedCountryFilter!!.flag} ${selectedCountryFilter!!.name}",
                                    onCreateRoom = {
                                        clearIme()
                                        onOpenCreateRoom()
                                    }
                                )
                            }
                        } else {
                            val chunks = countryRooms.chunked(2)
                            items(chunks.size) { rowIdx ->
                                RoomGridRow(
                                    rowRooms = chunks[rowIdx],
                                    startRank = rowIdx * 2 + 1,
                                    onRoomClick = { room ->
                                        clearIme()
                                        if (room.passwordProtected && room.ownerId != currentProfile.userId) {
                                            passwordPromptRoom = room
                                        } else {
                                            onJoinRoom(room)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 5. Scrollable Online Friends Strip below main rooms
            val otherUsers = allProfiles.filter { it.userId != currentProfile.userId }
            if (otherUsers.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Online Friends & Hosts", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                            Text("${otherUsers.size} online", style = MaterialTheme.typography.labelMedium, color = EmeraldLive)
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(otherUsers.take(15), key = { it.userId }) { user ->
                                GlassCard(
                                    modifier = Modifier
                                        .width(108.dp)
                                        .clickable { onOpenUserProfile(user) }
                                        .testTag("recommended_user_${user.partyId}"),
                                    cornerRadius = 18.dp,
                                    borderColor = NeonBlueBorder
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        FramedAvatar(
                                            avatarUri = user.avatarUri,
                                            avatarKey = user.avatarKey,
                                            frameId = user.equippedFrameId,
                                            vipLevel = user.vipLevel,
                                            size = 44.dp
                                        )
                                        Text(
                                            text = user.nickname,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            CountryFlagGraphic(
                                                countryName = user.countryName,
                                                fallbackEmoji = user.countryFlag,
                                                modifier = Modifier.size(width = 16.dp, height = 11.dp)
                                            )
                                            Text(
                                                text = user.partyId,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CyanDiamond,
                                                maxLines = 1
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
    }

    if (showMoreCountriesDialog) {
        var countrySearchQuery by remember { mutableStateOf("") }
        val filteredCountries = remember(countrySearchQuery, allGlobalCountries) {
            GlobalCountryCatalog.searchCountries(countrySearchQuery)
        }
        AlertDialog(
            onDismissRequest = { showMoreCountriesDialog = false },
            containerColor = RoyalVelvet,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "All Countries Worldwide",
                        color = GoldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${allGlobalCountries.size} ISO 3166-1 countries supported",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanDiamond
                    )
                }
            },
            text = {
                SafeImeCleanup()
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = countrySearchQuery,
                        onValueChange = { countrySearchQuery = it },
                        label = { Text("Search country or ISO code") },
                        placeholder = { Text("e.g. Bangladesh, Japan, US, GB") },
                        singleLine = true,
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = CyanDiamond)
                        },
                        trailingIcon = {
                            if (countrySearchQuery.isNotEmpty()) {
                                IconButton(onClick = { countrySearchQuery = "" }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = TextSecondary)
                                }
                            }
                        },
                        colors = partyFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("country_search_input")
                    )

                    LazyColumn(
                        modifier = Modifier
                            .height(340.dp)
                            .testTag("country_search_dialog"),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (countrySearchQuery.isBlank()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selectedCountryFilter == null) NeonBlue.copy(alpha = 0.4f) else DeepNavyBg.copy(alpha = 0.5f),
                                    border = BorderStroke(1.dp, if (selectedCountryFilter == null) NeonBlueGlow else GlassBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedCountryFilter = null
                                            showMoreCountriesDialog = false
                                        }
                                        .testTag("country_search_all_option")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Filled.Public, contentDescription = null, tint = GoldBright, modifier = Modifier.size(22.dp))
                                        Text(
                                            text = "ALL 🌐 — Every Country (${detectedCountry.name} first)",
                                            color = GoldBright,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        if (filteredCountries.isEmpty()) {
                            item {
                                Text(
                                    text = "No matching country found for \"$countrySearchQuery\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            items(
                                items = filteredCountries,
                                key = { it.isoCode.ifBlank { it.name } }
                            ) { country ->
                                val active = selectedCountryFilter?.isoCode?.equals(country.isoCode, ignoreCase = true) == true ||
                                    selectedCountryFilter?.name?.equals(country.name, ignoreCase = true) == true
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) NeonBlue.copy(alpha = 0.4f) else DeepNavyBg.copy(alpha = 0.5f),
                                    border = BorderStroke(1.dp, if (active) NeonBlueGlow else GlassBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedCountryFilter = country
                                            showMoreCountriesDialog = false
                                            val targetIndex = allGlobalCountries.indexOfFirst { it.isoCode == country.isoCode }
                                            if (targetIndex >= 0) {
                                                coroutineScope.launch {
                                                    flagBarListState.animateScrollToItem(targetIndex)
                                                }
                                            }
                                        }
                                        .testTag("country_search_item_${country.name}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            CountryFlagGraphic(
                                                countryName = country.name,
                                                fallbackEmoji = country.flag,
                                                isoCode = country.isoCode,
                                                shape = CircleShape,
                                                modifier = Modifier.size(26.dp)
                                            )
                                            Text(
                                                text = country.name,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (country.isoCode == detectedCountry.isoCode || country.name == detectedCountry.name) {
                                                Text(
                                                    text = "Your Country",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EmeraldLive,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = NeonBlue.copy(alpha = 0.35f)
                                            ) {
                                                Text(
                                                    text = country.isoCode.ifBlank { country.code },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CyanDiamond,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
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
                TextButton(onClick = { showMoreCountriesDialog = false }) {
                    Text("Close", color = GoldPrimary)
                }
            }
        )
    }

    if (passwordPromptRoom != null) {
        val targetRoom = passwordPromptRoom!!
        var passInput by remember { mutableStateOf("") }
        var passErr by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { passwordPromptRoom = null },
            containerColor = RoyalVelvet,
            title = { Text("Room Password Required", color = GoldPrimary) },
            text = {
                SafeImeCleanup()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter the passcode to join \"${targetRoom.title}\".", color = TextSecondary)
                    OutlinedTextField(
                        value = passInput,
                        onValueChange = { passInput = it; passErr = false },
                        label = { Text("Passcode") },
                        singleLine = true,
                        colors = partyFieldColors()
                    )
                    if (passErr) {
                        Text("Incorrect password.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (passInput.trim() == targetRoom.roomPassword) {
                            passwordPromptRoom = null
                            onJoinRoom(targetRoom)
                        } else {
                            passErr = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg)
                ) { Text("Enter") }
            },
            dismissButton = {
                TextButton(onClick = { passwordPromptRoom = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun CountryBarDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(22.dp)
            .background(Color(0xFF47F6FF).copy(alpha = 0.5f))
    )
}

@Composable
private fun WelcomeWingedShowcaseBanner(
    subtitle: String,
    glowAlpha: Float,
    onOpenStore: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(2.dp, Color(0xFF00DFFF).copy(alpha = 0.85f * glowAlpha), RoundedCornerShape(24.dp))
            .clickable { onOpenStore() }
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_banner_party_event_1796668010125),
            contentDescription = "Party Stay Welcome Banner",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xC80928CC),
                            Color(0xDC080D84),
                            Color(0xEB04024B)
                        )
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Sweeping golden angel wings left & right
            drawGoldenWingsPair(
                leftCenter = Offset(size.width * 0.21f, size.height * 0.44f),
                rightCenter = Offset(size.width * 0.79f, size.height * 0.44f),
                wingSpan = size.width * 0.21f,
                wingHeight = size.height * 0.78f,
                alpha = 0.98f
            )
            // Festive wrapped gift boxes bottom-left & bottom-right
            drawFestiveGiftBox(
                center = Offset(size.width * 0.085f, size.height * 0.77f),
                boxWidth = 34.dp.toPx(),
                boxHeight = 28.dp.toPx(),
                bodyColors = listOf(Color(0xFFFF36B8), Color(0xFF9C1BFF)),
                ribbonColor = Color(0xFFFFDF3B)
            )
            drawFestiveGiftBox(
                center = Offset(size.width * 0.16f, size.height * 0.84f),
                boxWidth = 22.dp.toPx(),
                boxHeight = 19.dp.toPx(),
                bodyColors = listOf(Color(0xFF39C8FF), Color(0xFF144CE6)),
                ribbonColor = Color(0xFFFF66E0)
            )
            drawFestiveGiftBox(
                center = Offset(size.width * 0.915f, size.height * 0.77f),
                boxWidth = 34.dp.toPx(),
                boxHeight = 28.dp.toPx(),
                bodyColors = listOf(Color(0xFFFF36B8), Color(0xFF9C1BFF)),
                ribbonColor = Color(0xFFFFDF3B)
            )
            drawFestiveGiftBox(
                center = Offset(size.width * 0.84f, size.height * 0.84f),
                boxWidth = 22.dp.toPx(),
                boxHeight = 19.dp.toPx(),
                bodyColors = listOf(Color(0xFF39C8FF), Color(0xFF144CE6)),
                ribbonColor = Color(0xFFFF66E0)
            )
            // Glossy pink hearts in front of wings
            drawGlossyPinkHeart(center = Offset(size.width * 0.19f, size.height * 0.41f), heartSize = 28.dp.toPx())
            drawGlossyPinkHeart(center = Offset(size.width * 0.81f, size.height * 0.41f), heartSize = 28.dp.toPx())
            // Golden curved notched ribbon under "Welcome"
            val ribLeft = size.width * 0.17f
            val ribRight = size.width * 0.83f
            val ribTop = size.height * 0.56f
            val ribBottom = size.height * 0.84f
            val tailExtend = 18.dp.toPx()
            val leftTail = Path().apply {
                moveTo(ribLeft + 10.dp.toPx(), ribTop + 6.dp.toPx())
                lineTo(ribLeft - tailExtend, ribTop + 4.dp.toPx())
                lineTo(ribLeft - tailExtend * 0.5f, (ribTop + ribBottom) * 0.5f + 2.dp.toPx())
                lineTo(ribLeft - tailExtend, ribBottom + 4.dp.toPx())
                lineTo(ribLeft + 10.dp.toPx(), ribBottom + 2.dp.toPx())
                close()
            }
            val rightTail = Path().apply {
                moveTo(ribRight - 10.dp.toPx(), ribTop + 6.dp.toPx())
                lineTo(ribRight + tailExtend, ribTop + 4.dp.toPx())
                lineTo(ribRight + tailExtend * 0.5f, (ribTop + ribBottom) * 0.5f + 2.dp.toPx())
                lineTo(ribRight + tailExtend, ribBottom + 4.dp.toPx())
                lineTo(ribRight - 10.dp.toPx(), ribBottom + 2.dp.toPx())
                close()
            }
            drawPath(leftTail, Color(0xFFD47B00))
            drawPath(rightTail, Color(0xFFD47B00))
            val ribbonBody = Path().apply {
                moveTo(ribLeft, ribTop)
                quadraticTo(size.width * 0.5f, ribTop - 6.dp.toPx(), ribRight, ribTop)
                lineTo(ribRight, ribBottom)
                quadraticTo(size.width * 0.5f, ribBottom - 5.dp.toPx(), ribLeft, ribBottom)
                close()
            }
            drawPath(
                path = ribbonBody,
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFFFFB700), Color(0xFFFFEE33), Color(0xFFFFB700))
                )
            )
            drawPath(
                path = ribbonBody,
                color = Color(0xFFFFF89A),
                style = Stroke(width = 1.6.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Welcome",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 36.sp,
                    shadow = Shadow(
                        color = Color(0xFF7D2400),
                        offset = Offset(3f, 4f),
                        blurRadius = 6f
                    )
                ),
                color = Color(0xFFFFEA38)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                color = Color(0xFF062696),
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }

        Surface(
            shape = CircleShape,
            color = DeepNavyBg.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, GoldBorder),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(7.dp)
                .clickable { onOpenStore() }
                .testTag("home_store_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Storefront,
                contentDescription = "Gift Store",
                tint = GoldPrimary,
                modifier = Modifier.padding(5.dp).size(13.dp)
            )
        }
    }
}

@Composable
private fun CountrySectionHeader(
    countryName: String,
    fallbackFlag: String,
    isoCode: String = "",
    title: String,
    count: Int,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CountryFlagGraphic(
                countryName = countryName,
                fallbackEmoji = fallbackFlag,
                isoCode = isoCode,
                modifier = Modifier.size(width = 20.dp, height = 14.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = "$count live",
            style = MaterialTheme.typography.labelSmall,
            color = CyanDiamond,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun RoomGridRow(
    rowRooms: List<VoiceRoom>,
    startRank: Int,
    onRoomClick: (VoiceRoom) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rowRooms.forEachIndexed { idx, room ->
            RankedOrnateRoomCard(
                room = room,
                rank = startRank + idx,
                modifier = Modifier.weight(1f),
                onClick = { onRoomClick(room) }
            )
        }
        if (rowRooms.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun RankedOrnateRoomCard(
    room: VoiceRoom,
    rank: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cardPulseTransition = rememberInfiniteTransition(label = "room_card_live_pulse")
    val livePulse by cardPulseTransition.animateFloat(
        initialValue = 0.74f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "card_pulse"
    )
    val isTopFive = rank in 1..5
    val cardBorderBrush = when (rank) {
        1 -> Brush.linearGradient(listOf(Color(0xFFFFF07C), Color(0xFFFF9800), Color(0xFFFF2E93), Color(0xFFFFE869)))
        2 -> Brush.linearGradient(listOf(Color(0xFFFF4CE8), Color(0xFF9C3BFF), Color(0xFF75EAFF), Color(0xFFFF72F2)))
        3 -> Brush.linearGradient(listOf(Color(0xFFFF7AF4), Color(0xFFFFA95E), Color(0xFFB443FF), Color(0xFFFF52EC)))
        4 -> Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFF5D9BFF), Color(0xFFFF75EE), Color(0xFFFFDF4D)))
        5 -> Brush.linearGradient(listOf(Color(0xFF00FFB2), Color(0xFF00C4FF), Color(0xFFFFE14D), Color(0xFF00E699)))
        else -> Brush.linearGradient(listOf(Color(0xFF1F6BFF), Color(0xFF0B3BC7), Color(0xFF47A6FF)))
    }
    val cornerGemColor = when (rank) {
        1 -> Color(0xFFFFDF35)
        2 -> Color(0xFFFF5CE8)
        3 -> Color(0xFFFF8CEB)
        4 -> Color(0xFF47F6FF)
        5 -> Color(0xFF00FFB2)
        else -> Color(0xFF47A6FF)
    }
    val dpRingBrush = when (rank) {
        1 -> Brush.sweepGradient(listOf(Color(0xFFFFF58A), Color(0xFFFFA000), Color(0xFF66EFFF), Color(0xFFFFF58A)))
        2 -> Brush.sweepGradient(listOf(Color(0xFFB5F4FF), Color(0xFFFF5CE8), Color(0xFF75EAFF), Color(0xFFB5F4FF)))
        3 -> Brush.sweepGradient(listOf(Color(0xFFFFC166), Color(0xFFFF43EC), Color(0xFFFFE082), Color(0xFFFFC166)))
        4 -> Brush.sweepGradient(listOf(Color(0xFFA6F8FF), Color(0xFF2979FF), Color(0xFFFFD84D), Color(0xFFA6F8FF)))
        5 -> Brush.sweepGradient(listOf(Color(0xFF00FFB2), Color(0xFFFFE14D), Color(0xFF00B8FF), Color(0xFF00FFB2)))
        else -> Brush.linearGradient(listOf(Color(0xFF47A6FF), Color(0xFF1B5CFF)))
    }
    val plateBorderColor = when (rank) {
        1 -> Color(0xFFFFD83B)
        2 -> Color(0xFFFF5CE8)
        3 -> Color(0xFFFF52EC)
        4 -> Color(0xFF00E5FF)
        5 -> Color(0xFF00FFB2)
        else -> Color(0xFF2A88FF)
    }

    Box(
        modifier = modifier
            .padding(top = 18.dp)
            .clickable { onClick() }
            .testTag("room_card_${room.id}")
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF13005D),
            border = BorderStroke(
                width = if (isTopFive) 3.2.dp else 2.dp,
                brush = cardBorderBrush
            ),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = if (room.active) 0.95f + 0.05f * livePulse else 0.88f
                }
                .then(
                    if (isTopFive) Modifier.testTag("room_top_frame_$rank") else Modifier
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.radialGradient(
                            colors = if (isTopFive) {
                                listOf(
                                    Color(0xFF74E8FF),
                                    Color(0xFF163DB8),
                                    Color(0xFF160066)
                                )
                            } else {
                                listOf(
                                    Color(0xFF1E56D9),
                                    Color(0xFF0E2585),
                                    Color(0xFF0B0442)
                                )
                            }
                        )
                    )
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(158.dp)
                ) {
                    if (isTopFive) {
                        // Luxury inner double-beveled ornate filigree frame for Top 1–5 cards
                        val inset = 6.dp.toPx()
                        drawRoundRect(
                            color = cornerGemColor.copy(alpha = 0.62f * livePulse),
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - inset * 2f, size.height - inset * 2f),
                            cornerRadius = CornerRadius(19.dp.toPx(), 19.dp.toPx()),
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                        // Luminous golden wings sweeping outward around the room avatar
                        drawGoldenWingsPair(
                            leftCenter = Offset(size.width * 0.19f, size.height * 0.44f),
                            rightCenter = Offset(size.width * 0.81f, size.height * 0.44f),
                            wingSpan = size.width * 0.25f,
                            wingHeight = size.height * 0.60f,
                            alpha = 0.96f
                        )
                        // Top corner pink glossy hearts (left placed below LIVE pill)
                        drawGlossyPinkHeart(center = Offset(size.width * 0.12f, size.height * 0.27f), heartSize = 14.dp.toPx())
                        drawGlossyPinkHeart(center = Offset(size.width * 0.86f, size.height * 0.14f), heartSize = 14.dp.toPx())
                        // Bottom corner floral rose medallions + golden sparkle stars matching reference
                        drawCornerRoseCluster(center = Offset(size.width * 0.12f, size.height * 0.72f), accent = Color(0xFFFF40C8))
                        drawCornerRoseCluster(center = Offset(size.width * 0.88f, size.height * 0.72f), accent = Color(0xFFFF40C8))
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(
                                (if (isTopFive) Color(0xFF8EF4FF) else Color(0xFF4CA8FF)).copy(alpha = 0.52f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.44f),
                            radius = size.width * 0.44f
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.44f),
                        radius = size.width * 0.44f
                    )
                }

                if (room.passwordProtected) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Locked",
                        tint = GoldBright,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 26.dp, end = 8.dp)
                            .size(13.dp)
                    )
                }

                if (room.active) {
                    val liveAccent = when (rank) {
                        1 -> Color(0xFFFFE14D)
                        2 -> Color(0xFFFF5CE8)
                        3 -> Color(0xFFFFA95E)
                        4 -> Color(0xFF47F6FF)
                        5 -> Color(0xFF00FFB2)
                        else -> Color(0xFF00FFB2)
                    }
                    LivePulseBadge(
                        label = if (isTopFive) "LIVE" else "${room.onlineCount}",
                        accentColor = liveAccent,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 7.dp, start = 7.dp)
                            .testTag("room_live_badge_${room.id}")
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, start = 7.dp, end = 7.dp, bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFE0FCFF), Color(0xFF83D0FF), Color(0xFF14249E))
                                )
                            )
                            .border(
                                width = if (isTopFive) 3.8.dp else 2.5.dp,
                                brush = dpRingBrush,
                                shape = CircleShape
                            )
                            .padding(3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        FramedAvatar(
                            avatarUri = room.roomAvatarUri,
                            avatarKey = room.ownerAvatarKey,
                            frameId = if (isTopFive) "frame_royal_gold" else "frame_neon_fox",
                            vipLevel = if (isTopFive) (6 - rank).coerceAtLeast(1) else room.roomLevel,
                            size = 86.dp,
                            isSpeaking = false,
                            contentDescription = "${room.title} Room DP"
                        )
                    }

                    // Overlapping Neon-Blue Nameplate Pill with Flag + Room Title
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Transparent,
                        border = BorderStroke(2.dp, plateBorderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(y = (-4).dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF1547E8), Color(0xFF030A59))
                                    )
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val resolvedRoomCountry = GlobalCountryCatalog.detectCountry(
                                countryName = room.countryName,
                                countryCode = room.countryCode,
                                countryFlag = room.countryFlag
                            )
                            CountryFlagGraphic(
                                countryName = room.countryName.ifBlank { resolvedRoomCountry.name },
                                fallbackEmoji = resolvedRoomCountry.flag,
                                isoCode = resolvedRoomCountry.isoCode,
                                modifier = Modifier.size(width = 26.dp, height = 17.dp)
                            )
                            Text(
                                text = room.title,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Top-Center Royal Crown Rank Crest with Numeral Badge for Top 1–5
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-16).dp),
            contentAlignment = Alignment.Center
        ) {
            if (isTopFive) {
                Box(
                    modifier = Modifier.size(width = 64.dp, height = 38.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val crown = Path().apply {
                            moveTo(w * 0.14f, h * 0.88f)
                            lineTo(w * 0.06f, h * 0.28f)
                            lineTo(w * 0.30f, h * 0.50f)
                            lineTo(w * 0.50f, h * 0.08f)
                            lineTo(w * 0.70f, h * 0.50f)
                            lineTo(w * 0.94f, h * 0.28f)
                            lineTo(w * 0.86f, h * 0.88f)
                            close()
                        }
                        drawPath(
                            path = crown,
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFFFFF58A), Color(0xFFFFAA00), Color(0xFFC95A00))
                            )
                        )
                        drawPath(
                            path = crown,
                            color = Color(0xFFFFF8B8),
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                        drawCircle(Color(0xFFFF2F7D), radius = 2.6.dp.toPx(), center = Offset(w * 0.06f, h * 0.26f))
                        drawCircle(Color(0xFF00E5FF), radius = 3.2.dp.toPx(), center = Offset(w * 0.50f, h * 0.09f))
                        drawCircle(Color(0xFFFF2F7D), radius = 2.6.dp.toPx(), center = Offset(w * 0.94f, h * 0.26f))
                    }
                    Box(
                        modifier = Modifier
                            .padding(bottom = 2.dp)
                            .size(23.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        Color(0xFFFFD84D),
                                        when (rank) {
                                            1 -> Color(0xFFC62800)
                                            2 -> Color(0xFF6A1B9A)
                                            3 -> Color(0xFFB71C1C)
                                            4 -> Color(0xFF0D47A1)
                                            else -> Color(0xFF00695C)
                                        }
                                    )
                                )
                            )
                            .border(1.6.dp, Color(0xFFFFF176), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$rank",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                shadow = Shadow(color = Color.Black, offset = Offset(1f, 1.5f), blurRadius = 2f)
                            ),
                            color = Color.White,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Brush.radialGradient(listOf(Color(0xFF5FA8FF), Color(0xFF1442B8))))
                        .border(1.4.dp, Color(0xFF75EAFF), RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#$rank",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawGoldenWingsPair(
    leftCenter: Offset,
    rightCenter: Offset,
    wingSpan: Float,
    wingHeight: Float,
    alpha: Float
) {
    val outerBrush = Brush.linearGradient(
        listOf(
            Color(0xFFFFF59D).copy(alpha = alpha),
            Color(0xFFFFC107).copy(alpha = alpha * 0.92f),
            Color(0xFFFF7043).copy(alpha = alpha * 0.65f)
        )
    )
    val innerHighlight = Brush.linearGradient(
        listOf(
            Color(0xFFFFFDE7).copy(alpha = alpha * 0.85f),
            Color(0xFFFFE082).copy(alpha = alpha * 0.55f)
        )
    )
    listOf(-1f to leftCenter, 1f to rightCenter).forEach { (dir, c) ->
        for (i in 0..5) {
            val spreadY = (i - 2.3f) * (wingHeight * 0.16f)
            val reachX = dir * wingSpan * (1.12f - i * 0.11f)
            val path = Path().apply {
                moveTo(c.x, c.y + spreadY * 0.22f)
                quadraticTo(
                    c.x + reachX * 0.65f,
                    c.y + spreadY - wingHeight * 0.22f,
                    c.x + reachX,
                    c.y + spreadY
                )
                quadraticTo(
                    c.x + reachX * 0.48f,
                    c.y + spreadY + wingHeight * 0.11f,
                    c.x,
                    c.y + spreadY * 0.52f
                )
                close()
            }
            drawPath(path = path, brush = outerBrush)
            if (i < 4) {
                val innerPath = Path().apply {
                    moveTo(c.x, c.y + spreadY * 0.26f)
                    quadraticTo(
                        c.x + reachX * 0.45f,
                        c.y + spreadY - wingHeight * 0.14f,
                        c.x + reachX * 0.72f,
                        c.y + spreadY
                    )
                    quadraticTo(
                        c.x + reachX * 0.35f,
                        c.y + spreadY + wingHeight * 0.06f,
                        c.x,
                        c.y + spreadY * 0.46f
                    )
                    close()
                }
                drawPath(path = innerPath, brush = innerHighlight)
            }
        }
    }
}

private fun DrawScope.drawGlossyPinkHeart(center: Offset, heartSize: Float) {
    val half = heartSize * 0.5f
    val heart = Path().apply {
        moveTo(center.x, center.y + half * 0.78f)
        cubicTo(
            center.x - half * 1.15f, center.y + half * 0.15f,
            center.x - half * 1.10f, center.y - half * 0.75f,
            center.x, center.y - half * 0.25f
        )
        cubicTo(
            center.x + half * 1.10f, center.y - half * 0.75f,
            center.x + half * 1.15f, center.y + half * 0.15f,
            center.x, center.y + half * 0.78f
        )
        close()
    }
    drawPath(
        path = heart,
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF8AE2), Color(0xFFFF1EAD), Color(0xFFB3006B)),
            center = Offset(center.x - half * 0.2f, center.y - half * 0.2f),
            radius = heartSize * 0.7f
        )
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.75f),
        radius = heartSize * 0.11f,
        center = Offset(center.x - half * 0.32f, center.y - half * 0.25f)
    )
}

private fun DrawScope.drawFestiveGiftBox(
    center: Offset,
    boxWidth: Float,
    boxHeight: Float,
    bodyColors: List<Color>,
    ribbonColor: Color
) {
    val left = center.x - boxWidth * 0.5f
    val top = center.y - boxHeight * 0.5f
    drawRoundRect(
        brush = Brush.verticalGradient(bodyColors),
        topLeft = Offset(left, top + boxHeight * 0.22f),
        size = Size(boxWidth, boxHeight * 0.78f),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    drawRoundRect(
        brush = Brush.verticalGradient(bodyColors),
        topLeft = Offset(left - 2.dp.toPx(), top),
        size = Size(boxWidth + 4.dp.toPx(), boxHeight * 0.30f),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    drawRect(
        color = ribbonColor,
        topLeft = Offset(center.x - boxWidth * 0.11f, top),
        size = Size(boxWidth * 0.22f, boxHeight)
    )
    drawCircle(
        color = ribbonColor,
        radius = boxWidth * 0.16f,
        center = Offset(center.x - boxWidth * 0.14f, top - boxHeight * 0.08f),
        style = Stroke(width = 2.dp.toPx())
    )
    drawCircle(
        color = ribbonColor,
        radius = boxWidth * 0.16f,
        center = Offset(center.x + boxWidth * 0.14f, top - boxHeight * 0.08f),
        style = Stroke(width = 2.dp.toPx())
    )
}

private fun DrawScope.drawCornerRoseCluster(center: Offset, accent: Color) {
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFFA8EA), accent, Color(0xFF7B0064)),
            center = center,
            radius = 11.dp.toPx()
        ),
        radius = 10.dp.toPx(),
        center = center
    )
    drawCircle(
        color = Color(0xFFFFD84D),
        radius = 2.8.dp.toPx(),
        center = Offset(center.x + 8.dp.toPx(), center.y - 8.dp.toPx())
    )
}

@Composable
private fun EmptyRoomsCard(
    countryLabel: String,
    onCreateRoom: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = GoldBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(40.dp))
            Text("No live rooms in $countryLabel yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Text("Tap Create Room to open a 40-seat voice party here!", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Button(
                onClick = onCreateRoom,
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                modifier = Modifier.testTag("empty_create_room_button")
            ) {
                Text("Create Room", fontWeight = FontWeight.Bold)
            }
        }
    }
}
