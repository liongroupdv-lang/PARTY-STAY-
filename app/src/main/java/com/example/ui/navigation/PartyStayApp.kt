package com.example.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.AuthConfig
import com.example.auth.AuthSessionState
import com.example.auth.CustomAuthSlotScreen
import com.example.auth.SessionGateway
import com.example.core.AudioVoiceEngine
import com.example.core.UiState
import com.example.core.agora.AgoraConnectionStatus
import com.example.core.agora.AgoraRtcVoiceController
import com.example.data.demo.DemoPartyRepository
import com.example.data.model.PartyStayCatalogDefaults
import com.example.data.model.UserAccount
import com.example.data.model.UserPublicProfile
import com.example.data.repository.AgencyFirestoreRepository
import com.example.data.repository.PartyRoomRepository
import com.example.data.repository.WalletAndHubRepository
import com.example.ui.components.PartyStayBackdrop
import com.example.ui.components.PartyStayLogoMark
import com.example.ui.components.SafeImeCleanup
import com.example.ui.components.WelcomeRewardPopupDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.CreateRoomScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RankingScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SocialHubScreen
import com.example.ui.screens.StoreAndVehicleScreen
import com.example.ui.screens.VoiceRoomScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.agency.AgencyDashboardScreen
import com.example.ui.screens.partyFieldColors
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.IconButton
import com.example.ui.components.FramedAvatar
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepBlueBg
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonBlueBorder
import com.example.ui.theme.NeonBlueGlow
import com.example.ui.theme.RoyalVelvet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.PartyViewModel

object Routes {
    const val HOME = "home"
    const val HUB = "hub"
    const val MESSAGES = "messages"
    const val WALLET = "wallet"
    const val PROFILE = "profile"
    const val VOICE_ROOM = "voice_room"
    const val CREATE_ROOM = "create_room"
    const val SEARCH = "search"
    const val RANKING = "ranking"
    const val STORE = "store"
    const val USER_PROFILE = "user_profile"
    const val SETTINGS = "settings"
    const val ADMIN = "admin"
    const val AGENCY_DASHBOARD = "agency_dashboard"
}

private data class TopTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun PartyStayApp(
    sessionGateway: SessionGateway,
    demoRepository: DemoPartyRepository,
    deepLinkRoomId: String? = null,
    onDeepLinkConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val sessionState by sessionGateway.sessionState.collectAsStateWithLifecycle()

    when (val session = sessionState) {
        AuthSessionState.Unauthenticated -> {
            // Only shown when custom login gate is plugged in later
            CustomAuthSlotScreen(
                onContinueInDemo = { sessionGateway.switchDemoPersona(AuthConfig.DEMO_HOST_UID) }
            )
        }
        is AuthSessionState.DemoSession, is AuthSessionState.AuthenticatedSession -> {
            val activeUid = when (session) {
                is AuthSessionState.DemoSession -> session.activeDemoUid
                is AuthSessionState.AuthenticatedSession -> session.userId
            }
            val isDemo = session is AuthSessionState.DemoSession

            key(activeUid, isDemo) {
                val partyViewModel: PartyViewModel = viewModel(
                    key = "${activeUid}_${isDemo}",
                    factory = viewModelFactory {
                        initializer {
                            val appContext = context.applicationContext
                            PartyViewModel(
                                currentUserId = activeUid,
                                isDemoMode = isDemo,
                                demoRepository = demoRepository,
                                roomRepository = if (isDemo) null else PartyRoomRepository(appContext),
                                hubRepository = if (isDemo) null else WalletAndHubRepository(appContext),
                                audioEngine = AudioVoiceEngine(appContext),
                                agoraVoiceController = AgoraRtcVoiceController(appContext),
                                agencyRepository = if (isDemo) null else AgencyFirestoreRepository(appContext)
                            )
                        }
                    }
                )

                PartyStayShell(
                    viewModel = partyViewModel,
                    isDemoMode = isDemo,
                    deepLinkRoomId = deepLinkRoomId,
                    onDeepLinkConsumed = onDeepLinkConsumed,
                    onSwitchDemoPersona = { newUid -> sessionGateway.switchDemoPersona(newUid) }
                )
            }
        }
    }
}

@Composable
private fun PartyStayShell(
    viewModel: PartyViewModel,
    isDemoMode: Boolean,
    deepLinkRoomId: String? = null,
    onDeepLinkConsumed: () -> Unit = {},
    onSwitchDemoPersona: (String) -> Unit
) {
    val context = LocalContext.current
    val accountState by viewModel.accountState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isMotherAdmin by viewModel.isMotherAdmin.collectAsStateWithLifecycle()
    val appConfig by viewModel.appConfig.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    if (accountState is UiState.Loading || profileState is UiState.Loading) {
        PartyStayBackdrop {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    PartyStayLogoMark(size = 64.dp, showTitle = true)
                    CircularProgressIndicator(color = GoldPrimary)
                }
            }
        }
        return
    }

    val account: UserAccount = (accountState as? UiState.Success)?.data ?: return
    val profile: UserPublicProfile = (profileState as? UiState.Success)?.data ?: return

    val allProfiles by viewModel.allProfiles.collectAsStateWithLifecycle()
    val roomsState by viewModel.roomsState.collectAsStateWithLifecycle()
    val catalog by viewModel.catalogItems.collectAsStateWithLifecycle()
    val inventory by viewModel.inventoryItems.collectAsStateWithLifecycle()
    val visitors by viewModel.visitors.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val myWalletRequests by viewModel.myWalletRequests.collectAsStateWithLifecycle()
    val families by viewModel.families.collectAsStateWithLifecycle()
    val activeFamilyMembers by viewModel.activeFamilyMembers.collectAsStateWithLifecycle()
    val agencies by viewModel.agencies.collectAsStateWithLifecycle()
    val activeAgencyHosts by viewModel.activeAgencyHosts.collectAsStateWithLifecycle()
    val allAgencyHosts by viewModel.allAgencyHosts.collectAsStateWithLifecycle()
    val agencyInvitations by viewModel.agencyInvitations.collectAsStateWithLifecycle()
    val myAgencyInvitations by viewModel.myAgencyInvitations.collectAsStateWithLifecycle()
    val agencyHostRequests by viewModel.agencyHostRequests.collectAsStateWithLifecycle()
    val agencyWithdrawals by viewModel.agencyWithdrawals.collectAsStateWithLifecycle()
    val allAgencyWithdrawalsAdmin by viewModel.allAgencyWithdrawalsAdmin.collectAsStateWithLifecycle()
    val agencyEarnings by viewModel.agencyEarnings.collectAsStateWithLifecycle()
    val agencyTransfers by viewModel.agencyTransfers.collectAsStateWithLifecycle()
    val allAgencyTransfersAdmin by viewModel.allAgencyTransfersAdmin.collectAsStateWithLifecycle()
    val agencyRemovals by viewModel.agencyRemovals.collectAsStateWithLifecycle()
    val agencyNotices by viewModel.agencyNotices.collectAsStateWithLifecycle()
    val commissionBreakdown by viewModel.commissionBreakdown.collectAsStateWithLifecycle()
    val agencyCandidateState by viewModel.agencyCandidateState.collectAsStateWithLifecycle()
    val chats by viewModel.chats.collectAsStateWithLifecycle()
    val activeChatMessages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    val friendRequests by viewModel.friendRequests.collectAsStateWithLifecycle()
    val activeRoomId by viewModel.activeRoomId.collectAsStateWithLifecycle()
    val activeRoom by viewModel.activeRoom.collectAsStateWithLifecycle()
    val isRoomMinimized by viewModel.isRoomMinimized.collectAsStateWithLifecycle()
    val activeRoomSeats by viewModel.activeRoomSeats.collectAsStateWithLifecycle()
    val activeRoomMessages by viewModel.activeRoomMessages.collectAsStateWithLifecycle()
    val activeRoomParticipants by viewModel.activeRoomParticipants.collectAsStateWithLifecycle()
    val activeRoomAnnouncements by viewModel.activeRoomAnnouncements.collectAsStateWithLifecycle()
    val activeRoomKickLogs by viewModel.activeRoomKickLogs.collectAsStateWithLifecycle()
    val activeRoomBans by viewModel.activeRoomBans.collectAsStateWithLifecycle()
    val inspectedProfileLookupState by viewModel.inspectedProfileLookupState.collectAsStateWithLifecycle()
    val latestGiftBurst by viewModel.latestGiftBurst.collectAsStateWithLifecycle()
    val latestEntranceEvent by viewModel.latestEntranceEvent.collectAsStateWithLifecycle()
    val agoraVoiceState by viewModel.agoraVoiceState.collectAsStateWithLifecycle()

    val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()
    val adminWalletRequests by viewModel.adminWalletRequests.collectAsStateWithLifecycle()
    val adminReports by viewModel.adminReports.collectAsStateWithLifecycle()
    val diamondPackages by viewModel.diamondPackages.collectAsStateWithLifecycle()
    val publicOfflineSellers by viewModel.publicOfflineSellers.collectAsStateWithLifecycle()
    val myDiamondTransactions by viewModel.myDiamondTransactions.collectAsStateWithLifecycle()
    val latestCreatedDiamondTx by viewModel.latestCreatedDiamondTx.collectAsStateWithLifecycle()
    val adminOfflineSellers by viewModel.adminOfflineSellers.collectAsStateWithLifecycle()
    val adminDiamondTransactions by viewModel.adminDiamondTransactions.collectAsStateWithLifecycle()
    val diamondAuditLogs by viewModel.diamondAuditLogs.collectAsStateWithLifecycle()
    val inspectedUserInventory by viewModel.inspectedUserInventory.collectAsStateWithLifecycle()
    val userSearchState by viewModel.userSearchState.collectAsStateWithLifecycle()
    val gameRankings by viewModel.gameRankings.collectAsStateWithLifecycle()
    val giftingRankings by viewModel.giftingRankings.collectAsStateWithLifecycle()
    val giftSendRankings by viewModel.giftSendRankings.collectAsStateWithLifecycle()
    val welcomeProgress by viewModel.welcomeProgress.collectAsStateWithLifecycle()
    val isWelcomePopupOpen by viewModel.isWelcomePopupOpen.collectAsStateWithLifecycle()
    val isClaimingWelcomeReward by viewModel.isClaimingWelcomeReward.collectAsStateWithLifecycle()
    val recentWelcomeClaim by viewModel.recentWelcomeClaim.collectAsStateWithLifecycle()

    val detectedCountry = remember(account.countryName, account.countryCode, profile.countryName, profile.countryCode, profile.countryFlag) {
        PartyStayCatalogDefaults.detectCountry(
            countryName = profile.countryName.ifBlank { account.countryName },
            countryCode = profile.countryCode.ifBlank { account.countryCode },
            countryFlag = profile.countryFlag
        )
    }

    var inspectedProfile by remember { mutableStateOf<UserPublicProfile?>(null) }
    var selectedChatPartner by remember { mutableStateOf<UserPublicProfile?>(null) }
    var hubInitialSection by remember { mutableIntStateOf(0) }
    var reportTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(currentRoute) {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }

    LaunchedEffect(deepLinkRoomId, profile.userId) {
        val targetRoomId = deepLinkRoomId
        if (!targetRoomId.isNullOrBlank()) {
            viewModel.enterRoom(targetRoomId) {
                navController.navigate(Routes.VOICE_ROOM) {
                    launchSingleTop = true
                }
            }
            onDeepLinkConsumed()
        }
    }

    val topTabs = remember {
        listOf(
            TopTabItem(Routes.HOME, "Party", Icons.Filled.Celebration),
            TopTabItem(Routes.HUB, "Game", Icons.Filled.SportsEsports),
            TopTabItem(Routes.MESSAGES, "Message", Icons.Filled.ChatBubble),
            TopTabItem(Routes.PROFILE, "Me", Icons.Filled.Person)
        )
    }
    val unreadBadgeCount = remember(chats, friendRequests) {
        (chats.size + friendRequests.count { it.status == "pending" }).coerceAtLeast(1)
    }
    val showMainNav = currentRoute in topTabs.map { it.route } && !(currentRoute == Routes.MESSAGES && selectedChatPartner != null)

    val navigateTab: (String) -> Unit = { route ->
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = if (currentRoute == Routes.VOICE_ROOM) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
            containerColor = DeepNavyBg,
            bottomBar = {
                if (showMainNav && !useNavRail) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(DeepBlueBg.copy(alpha = 0.94f), Color(0xFF010829))
                                )
                            )
                            .navigationBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            topTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                val iconTint = when (tab.route) {
                                    Routes.HOME -> GoldBright
                                    Routes.HUB -> CyanDiamond
                                    Routes.MESSAGES -> MagentaGlow
                                    else -> GoldBright
                                }
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(
                                        width = if (selected) 2.5.dp else 2.dp,
                                        color = if (selected) Color(0xFFFF5BEA) else Color(0xFF00DFFF)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(68.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .clickable { navigateTab(tab.route) }
                                        .testTag("nav_tab_${tab.route}")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.linearGradient(
                                                    if (selected) {
                                                        listOf(Color(0xFF5A16D8), Color(0xFF07106C))
                                                    } else {
                                                        listOf(Color(0xFF1245DD), Color(0xFF03085B))
                                                    }
                                                )
                                            )
                                            .padding(vertical = 6.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        if (tab.route == Routes.MESSAGES) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(
                                                        containerColor = CoralAlert,
                                                        contentColor = Color.White
                                                    ) {
                                                        Text(
                                                            text = unreadBadgeCount.toString(),
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = tab.icon,
                                                    contentDescription = tab.label,
                                                    tint = iconTint,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = tab.label,
                                                tint = iconTint,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.86f),
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showMainNav && useNavRail) {
                    NavigationRail(
                        containerColor = MidnightPlum,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(12.dp))
                        topTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTab(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = DeepNavyBg,
                                    selectedTextColor = GoldPrimary,
                                    indicatorColor = GoldPrimary,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                currentProfile = profile,
                                detectedCountry = detectedCountry,
                                roomsState = roomsState,
                                allProfiles = allProfiles,
                                appConfig = appConfig,
                                isDemoMode = isDemoMode,
                                welcomeProgress = welcomeProgress,
                                onOpenWelcomePopup = { viewModel.openWelcomePopup() },
                                onOpenCreateRoom = { navController.navigate(Routes.CREATE_ROOM) },
                                onOpenSearch = {
                                    viewModel.clearUserSearch()
                                    navController.navigate(Routes.SEARCH)
                                },
                                onOpenRanking = { navController.navigate(Routes.RANKING) },
                                onJoinRoom = { room ->
                                    viewModel.enterRoom(room.id) {
                                        navController.navigate(Routes.VOICE_ROOM)
                                    }
                                },
                                onOpenUserProfile = { userProfile ->
                                    inspectedProfile = userProfile
                                    viewModel.recordVisit(userProfile.userId)
                                    navController.navigate(Routes.USER_PROFILE)
                                },
                                onOpenStore = { navController.navigate(Routes.STORE) },
                                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                            )
                        }

                        composable(Routes.CREATE_ROOM) {
                            CreateRoomScreen(
                                currentProfile = profile,
                                detectedCountry = detectedCountry,
                                onBack = { navController.popBackStack() },
                                onCreateRoom = { title, dpUri, coverUri, seatCount, ann, country, cat, theme, pass ->
                                    viewModel.createRoomForHome(
                                        title = title,
                                        roomAvatarUri = dpUri,
                                        roomCoverUri = coverUri,
                                        seatCount = seatCount,
                                        announcement = ann,
                                        countryOption = country,
                                        category = cat,
                                        backgroundTheme = theme,
                                        roomPassword = pass
                                    ) {
                                        navController.navigate(Routes.VOICE_ROOM) {
                                            popUpTo(Routes.HOME) { inclusive = false }
                                            launchSingleTop = true
                                        }
                                    }
                                }
                            )
                        }

                        composable(Routes.SEARCH) {
                            SearchScreen(
                                searchState = userSearchState,
                                onSearchExactId = { viewModel.searchUserByExactId(it) },
                                onClearSearch = { viewModel.clearUserSearch() },
                                onOpenUserProfile = { target ->
                                    inspectedProfile = target
                                    viewModel.recordVisit(target.userId)
                                    navController.navigate(Routes.USER_PROFILE)
                                },
                                onChatUser = { target ->
                                    selectedChatPartner = target
                                    viewModel.selectChatWithUser(target)
                                    navigateTab(Routes.MESSAGES)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.RANKING) {
                            val liveRooms = (roomsState as? UiState.Success)?.data.orEmpty()
                            RankingScreen(
                                gameRankings = gameRankings,
                                rooms = liveRooms,
                                giftingRankings = giftingRankings,
                                giftSendRankings = giftSendRankings,
                                agencies = agencies,
                                allProfiles = allProfiles,
                                onBack = { navController.popBackStack() },
                                onOpenUserProfile = { target ->
                                    inspectedProfile = target
                                    viewModel.recordVisit(target.userId)
                                    navController.navigate(Routes.USER_PROFILE)
                                },
                                onOpenRoom = { room ->
                                    viewModel.enterRoom(room.id) {
                                        navController.navigate(Routes.VOICE_ROOM)
                                    }
                                },
                                onOpenAgencyHub = {
                                    hubInitialSection = 0
                                    navigateTab(Routes.HUB)
                                },
                                onOpenAgencyDashboard = {
                                    navController.navigate(Routes.AGENCY_DASHBOARD) { launchSingleTop = true }
                                }
                            )
                        }

                        composable(Routes.HUB) {
                            SocialHubScreen(
                                currentProfile = profile,
                                allProfiles = allProfiles,
                                agencies = agencies,
                                activeAgencyHosts = activeAgencyHosts,
                                families = families,
                                activeFamilyMembers = activeFamilyMembers,
                                initialSection = hubInitialSection,
                                onSelectAgency = { viewModel.selectAgency(it) },
                                onCreateAgency = { viewModel.createAgency(it) },
                                onAddHostToAgency = { agency, target -> viewModel.addHostToAgency(agency, target) },
                                onSelectFamily = { viewModel.selectFamily(it) },
                                onCreateFamily = { name, tag -> viewModel.createFamily(name, tag) },
                                onJoinFamily = { viewModel.joinFamily(it) },
                                onOpenStore = { navController.navigate(Routes.STORE) },
                                onOpenUserProfile = { target ->
                                    inspectedProfile = target
                                    viewModel.recordVisit(target.userId)
                                    navController.navigate(Routes.USER_PROFILE)
                                },
                                onOpenAgencyDashboard = {
                                    navController.navigate(Routes.AGENCY_DASHBOARD) { launchSingleTop = true }
                                }
                            )
                        }

                        composable(Routes.MESSAGES) {
                            ChatScreen(
                                currentProfile = profile,
                                allProfiles = allProfiles,
                                chats = chats,
                                activeMessages = activeChatMessages,
                                friendRequests = friendRequests,
                                selectedChatPartner = selectedChatPartner,
                                onSelectPartner = { partner ->
                                    selectedChatPartner = partner
                                    if (partner != null) viewModel.selectChatWithUser(partner)
                                },
                                onSelectThread = { thread, partner ->
                                    val fallbackPartner = partner ?: UserPublicProfile(
                                        userId = thread.participantUids.firstOrNull { it != profile.userId } ?: "",
                                        nickname = thread.participantNames.firstOrNull { it != profile.nickname } ?: "User"
                                    )
                                    selectedChatPartner = fallbackPartner
                                    viewModel.selectChatThread(thread.id)
                                },
                                onSendMessage = { rec, text -> viewModel.sendPrivateMessage(rec, text) },
                                onSendFriendRequest = { viewModel.sendFriendRequest(it) },
                                onRespondFriendRequest = { req, accept -> viewModel.respondFriendRequest(req, accept) },
                                onFollowUser = { viewModel.toggleFollow(it) },
                                onReportUser = { uid -> reportTarget = uid to "" },
                                onOpenUserProfile = { target ->
                                    inspectedProfile = target
                                    viewModel.recordVisit(target.userId)
                                    navController.navigate(Routes.USER_PROFILE)
                                }
                            )
                        }

                        composable(Routes.WALLET) {
                            WalletScreen(
                                account = account,
                                currentProfile = profile,
                                allProfiles = allProfiles,
                                diamondPackages = diamondPackages,
                                offlineSellers = publicOfflineSellers,
                                diamondTransactions = myDiamondTransactions,
                                legacyTransactions = transactions,
                                walletRequests = myWalletRequests,
                                appConfig = appConfig,
                                latestCreatedTx = latestCreatedDiamondTx,
                                onDismissLatestCreatedTx = { viewModel.clearLatestCreatedDiamondTx() },
                                onBack = { navController.popBackStack() },
                                onCreateOnlineRecharge = { pkg, method, ref, idem ->
                                    viewModel.createOnlineDiamondRecharge(pkg, method, ref, idem)
                                },
                                onCreateOfflinePurchaseRequest = { seller, amt, pkg, ref, idem ->
                                    viewModel.createOfflinePurchaseRequest(seller, amt, pkg, ref, idem)
                                },
                                onUpdatePendingReference = { txId, ref ->
                                    viewModel.updatePendingDiamondReference(txId, ref)
                                },
                                onCancelPendingOrder = { txId ->
                                    viewModel.cancelPendingDiamondTransaction(txId)
                                },
                                onOpenChatWithSeller = { seller ->
                                    val sellerProfile = viewModel.resolveSellerProfile(seller)
                                    selectedChatPartner = sellerProfile
                                    viewModel.selectChatWithUser(sellerProfile)
                                    navigateTab(Routes.MESSAGES)
                                },
                                onExchangeToSelf = { viewModel.exchangeToMyself(it) },
                                onTransferDiamonds = { amt, rec -> viewModel.transferDiamonds(amt, rec) },
                                onSubmitRequest = { type, amt, note -> viewModel.submitWalletRequest(type, amt, note) }
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileScreen(
                                viewedProfile = profile,
                                isOwnProfile = true,
                                ownAccount = account,
                                isAdmin = isAdmin,
                                inventory = inventory,
                                catalog = catalog,
                                visitors = visitors,
                                audioEngine = viewModel.audioEngine,
                                onUpdateProfile = { name, bio, avatar, voiceSec ->
                                    viewModel.updateProfile(name, bio, avatar, voiceSec)
                                },
                                onFollowClick = {},
                                onChatClick = {},
                                onFriendRequestClick = {},
                                onOpenWallet = { navController.navigate(Routes.WALLET) { launchSingleTop = true } },
                                onOpenStore = { navController.navigate(Routes.STORE) },
                                onOpenAgency = {
                                    navController.navigate(Routes.AGENCY_DASHBOARD) { launchSingleTop = true }
                                },
                                onOpenFamily = {
                                    hubInitialSection = 1
                                    navigateTab(Routes.HUB)
                                },
                                onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                                onEquipItem = { viewModel.equipItem(it) },
                                onLaunchZoneRoom = { zoneName ->
                                    viewModel.recordGamePoints(250L)
                                    viewModel.createAndEnterRoom(
                                        title = zoneName,
                                        category = "Gaming",
                                        announcement = "Welcome to $zoneName Voice Lounge!",
                                        backgroundTheme = "neon_lounge",
                                        roomPassword = ""
                                    ) {
                                        navController.navigate(Routes.VOICE_ROOM)
                                    }
                                },
                                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                            )
                        }

                        composable(Routes.USER_PROFILE) {
                            val fallbackTarget = inspectedProfile ?: profile
                            val target = allProfiles.firstOrNull { it.userId == fallbackTarget.userId } ?: fallbackTarget
                            val isSelf = target.userId == profile.userId
                            LaunchedEffect(target.userId) {
                                viewModel.inspectUserProfile(target.userId)
                            }
                            ProfileScreen(
                                viewedProfile = target,
                                isOwnProfile = isSelf,
                                ownAccount = if (isSelf) account else null,
                                isAdmin = isAdmin,
                                inventory = if (isSelf) inventory else inspectedUserInventory,
                                catalog = catalog,
                                visitors = emptyList(),
                                audioEngine = viewModel.audioEngine,
                                onBack = { navController.popBackStack() },
                                onUpdateProfile = { _, _, _, _ -> },
                                onFollowClick = { viewModel.toggleFollow(target) },
                                onChatClick = {
                                    selectedChatPartner = target
                                    viewModel.selectChatWithUser(target)
                                    navigateTab(Routes.MESSAGES)
                                },
                                onFriendRequestClick = { viewModel.sendFriendRequest(target.userId) },
                                onOpenWallet = { navController.navigate(Routes.WALLET) { launchSingleTop = true } },
                                onOpenStore = { navController.navigate(Routes.STORE) },
                                onOpenAgency = { hubInitialSection = 0; navigateTab(Routes.HUB) },
                                onOpenFamily = { hubInitialSection = 1; navigateTab(Routes.HUB) },
                                onOpenAdmin = { navController.navigate(Routes.ADMIN) },
                                onEquipItem = {},
                                onLaunchZoneRoom = {},
                                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
                            )
                        }

                        composable(Routes.STORE) {
                            StoreAndVehicleScreen(
                                account = account,
                                catalog = catalog,
                                inventory = inventory,
                                onBack = { navController.popBackStack() },
                                onPurchaseItem = { viewModel.purchaseCatalogItem(it) },
                                onEquipItem = { viewModel.equipItem(it) }
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                isDemoMode = isDemoMode,
                                currentProfile = profile,
                                detectedCountry = detectedCountry,
                                isAdmin = isAdmin,
                                onBack = { navController.popBackStack() },
                                onSwitchDemoPersona = { newUid -> onSwitchDemoPersona(newUid) },
                                onRegisterNewUser = { nickname, country, gender ->
                                    viewModel.registerNewUserAndLogin(nickname, country, gender) { newProfile ->
                                        onSwitchDemoPersona(newProfile.userId)
                                    }
                                },
                                onSelectCountry = { country -> viewModel.updateUserCountry(country) },
                                onResetDemoData = { viewModel.resetDemoData() },
                                onOpenAdminPanel = { navController.navigate(Routes.ADMIN) },
                                onOpenWallet = { navController.navigate(Routes.WALLET) { launchSingleTop = true } },
                                onOpenStore = { navController.navigate(Routes.STORE) }
                            )
                        }

                        composable(Routes.VOICE_ROOM) {
                            val room = activeRoom
                            if (room == null) {
                                LaunchedEffect(activeRoomId) {
                                    if (activeRoomId == null) {
                                        navController.popBackStack(Routes.VOICE_ROOM, inclusive = true)
                                    }
                                }
                                PartyStayBackdrop {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = GoldPrimary)
                                    }
                                }
                            } else {
                                VoiceRoomScreen(
                                    room = room,
                                    seats = activeRoomSeats,
                                    messages = activeRoomMessages,
                                    participants = activeRoomParticipants,
                                    allProfiles = allProfiles,
                                    currentProfile = profile,
                                    account = account,
                                    catalog = catalog,
                                    inventory = inventory,
                                    latestGiftBurst = latestGiftBurst,
                                    latestEntranceEvent = latestEntranceEvent,
                                    announcements = activeRoomAnnouncements,
                                    kickLogs = activeRoomKickLogs,
                                    bans = activeRoomBans,
                                    inspectedProfileLookupState = inspectedProfileLookupState,
                                    isSystemAdmin = isAdmin,
                                    audioEngine = viewModel.audioEngine,
                                    agoraVoiceState = agoraVoiceState,
                                    onMicPermissionResult = { granted -> viewModel.onMicPermissionResult(granted) },
                                    onToggleSpeakerMute = { viewModel.toggleSpeakerAudio() },
                                    onRetryVoiceConnection = { viewModel.retryVoiceConnection() },
                                    onClearGiftBurst = { viewModel.clearGiftBurst() },
                                    onClearEntranceBanner = { viewModel.clearEntranceEvent() },
                                    onMinimizeRoom = {
                                        viewModel.minimizeActiveRoom()
                                        navController.popBackStack(Routes.VOICE_ROOM, inclusive = true)
                                    },
                                    onLeaveRoom = {
                                        viewModel.leaveActiveRoom()
                                        navController.popBackStack(Routes.VOICE_ROOM, inclusive = true)
                                    },
                                    onCloseRoom = {
                                        viewModel.closeActiveRoom {
                                            navController.popBackStack(Routes.VOICE_ROOM, inclusive = true)
                                        }
                                    },
                                    onTakeSeat = { seatId -> viewModel.takeMicSeat(seatId) },
                                    onLeaveSeat = { seatId -> viewModel.removeFromSeat(seatId) },
                                    onToggleMute = { seatId, muted -> viewModel.toggleSeatMute(seatId, muted) },
                                    onToggleLock = { seatId, locked -> viewModel.toggleSeatLock(seatId, locked) },
                                    onInviteToSeat = { seatId, targetUser -> viewModel.inviteToSeat(seatId, targetUser) },
                                    onBlockUser = { uid -> viewModel.blockUserInRoom(uid) },
                                    onKickUserWithReason = { uid, reason -> viewModel.kickUserWithReason(uid, reason) },
                                    onUnkickUser = { uid -> viewModel.unkickUser(uid) },
                                    onSetRoomAdmin = { targetUid, assign -> viewModel.setRoomAdmin(targetUid, assign) },
                                    onSetRoomSuperAdmin = { targetUid, assign -> viewModel.setRoomSuperAdmin(targetUid, assign) },
                                    onSetRoomModerator = { targetUid, assign -> viewModel.setRoomModerator(targetUid, assign) },
                                    onSetRoomCoHost = { targetUid, assign -> viewModel.setRoomCoHost(targetUid, assign) },
                                    onSaveRoomAnnouncement = { existingId, msg -> viewModel.saveRoomAnnouncement(existingId, msg) },
                                    onDeleteRoomAnnouncement = { id -> viewModel.deleteRoomAnnouncement(id) },
                                    onClearRoomKickLogs = { viewModel.clearRoomKickLogs() },
                                    onUpdateRoomFullInfo = { title, ann, dpUri, coverUri, bgTheme, seatCount, pass, adminCanEdit ->
                                        viewModel.updateRoomFullInfo(
                                            title = title,
                                            announcement = ann,
                                            roomAvatarUri = dpUri,
                                            roomCoverUri = coverUri,
                                            backgroundTheme = bgTheme,
                                            seatCount = seatCount,
                                            password = pass,
                                            adminCanEditInfo = adminCanEdit
                                        )
                                    },
                                    onUpdateRoomSettings = { title, ann, dpUri, coverUri, bgTheme, pass, adminCanEdit, discoverable ->
                                        viewModel.updateRoomFullInfo(
                                            title = title,
                                            announcement = ann,
                                            roomAvatarUri = dpUri,
                                            roomCoverUri = coverUri,
                                            backgroundTheme = bgTheme,
                                            seatCount = 40,
                                            password = pass,
                                            adminCanEditInfo = adminCanEdit,
                                            discoverable = discoverable
                                        )
                                    },
                                    onSendMessage = { viewModel.sendRoomMessage(it) },
                                    onPlayGamePoints = { pts -> viewModel.recordGamePoints(pts) },
                                    onSendGift = { recUid, recName, gift, qty, fromBackpack ->
                                        viewModel.sendGift(recUid, recName, gift, qty, fromBackpack)
                                    },
                                    onFollowUser = { viewModel.toggleFollow(it) },
                                    onChatUser = { targetUser ->
                                        viewModel.minimizeActiveRoom()
                                        selectedChatPartner = targetUser
                                        viewModel.selectChatWithUser(targetUser)
                                        navigateTab(Routes.MESSAGES)
                                    },
                                    onOpenUserProfile = { targetUser ->
                                        inspectedProfile = targetUser
                                        viewModel.recordVisit(targetUser.userId)
                                        navController.navigate(Routes.USER_PROFILE)
                                    },
                                    onLookupProfileById = { id, onResolved ->
                                        viewModel.lookupProfileByIdOrPartyId(id, onResolved)
                                    },
                                    onClearProfileLookup = { viewModel.clearInspectedProfileLookup() },
                                    onSubmitRoomReport = { reason, details ->
                                        viewModel.submitReport(room.ownerId, room.id, reason, details)
                                    },
                                    onReportUser = { targetUid, roomId ->
                                        reportTarget = targetUid to roomId
                                    }
                                )
                            }
                        }

                        composable(Routes.ADMIN) {
                            AdminPanelScreen(
                                isAdmin = isAdmin,
                                isMotherAdmin = isMotherAdmin,
                                currentUserId = profile.userId,
                                currentAssignedRoles = profile.assignedRoles,
                                users = adminUsers,
                                allProfiles = allProfiles,
                                walletRequests = adminWalletRequests,
                                diamondTransactions = adminDiamondTransactions,
                                diamondAuditLogs = diamondAuditLogs,
                                offlineSellers = adminOfflineSellers,
                                agencies = agencies,
                                agencyWithdrawals = allAgencyWithdrawalsAdmin,
                                agencyTransfers = allAgencyTransfersAdmin,
                                families = families,
                                catalog = catalog,
                                reports = adminReports,
                                appConfig = appConfig,
                                onBack = { navController.popBackStack() },
                                onAssignUserRoles = { uid, roles -> viewModel.assignUserRoles(uid, roles) },
                                onUpdateUser = { uid, role, banned, coinsDelta, diamondsDelta ->
                                    viewModel.adminUpdateUser(uid, role, banned, coinsDelta, diamondsDelta)
                                },
                                onSetUserPremium = { uid, active -> viewModel.adminSetUserPremium(uid, active) },
                                onProcessWalletRequest = { req, approve ->
                                    viewModel.adminProcessWalletRequest(req, approve)
                                },
                                onApproveDiamondTransaction = { txId, note ->
                                    viewModel.adminApproveDiamondTransaction(txId, note)
                                },
                                onRejectOrFailDiamondTransaction = { txId, status, reason ->
                                    viewModel.adminRejectOrFailDiamondTransaction(txId, status, reason)
                                },
                                onRefundDiamondTransaction = { txId, reason ->
                                    viewModel.adminRefundDiamondTransaction(txId, reason)
                                },
                                onDirectDiamondAdjustment = { targetUid, delta, reason ->
                                    viewModel.adminDirectDiamondAdjustment(targetUid, delta, reason)
                                },
                                onSaveOfflineSeller = { seller -> viewModel.adminSaveOfflineSeller(seller) },
                                onDeleteOfflineSeller = { sellerId -> viewModel.adminDeleteOfflineSeller(sellerId) },
                                onVerifyAgency = { id, verified -> viewModel.adminVerifyAgency(id, verified) },
                                onReviewAgencyWithdrawal = { req, approve -> viewModel.reviewAgencyWithdrawal(req, approve) },
                                onReviewAgencyTransfer = { tr, approve -> viewModel.reviewAgencyHostTransfer(tr, approve) },
                                onHideFamily = { id -> viewModel.adminRemoveFamily(id) },
                                onSaveCatalogItem = { item -> viewModel.adminSaveCatalogItem(item) },
                                onSeedCatalog = { viewModel.adminSeedCatalog() },
                                onResolveReport = { id, status, note -> viewModel.adminResolveReport(id, status, note) },
                                onSaveConfig = { cfg -> viewModel.adminSaveConfig(cfg) }
                            )
                        }

                        composable(Routes.AGENCY_DASHBOARD) {
                            AgencyDashboardScreen(
                                currentProfile = profile,
                                allAgencies = agencies,
                                activeAgencyHosts = allAgencyHosts,
                                agencyInvitations = agencyInvitations,
                                myInvitations = myAgencyInvitations,
                                hostRequests = agencyHostRequests,
                                withdrawals = agencyWithdrawals,
                                earnings = agencyEarnings,
                                transfers = agencyTransfers,
                                removals = agencyRemovals,
                                notices = agencyNotices,
                                commissionBreakdown = commissionBreakdown,
                                candidateState = agencyCandidateState,
                                appConfig = appConfig,
                                onClose = { navController.popBackStack() },
                                onOpenRankings = { navController.navigate(Routes.RANKING) },
                                onSelectAgency = { viewModel.selectAgency(it) },
                                onCreateAgency = { viewModel.createAgency(it) },
                                onUpdateAgencyProfile = { agId, name, key, uri, contact ->
                                    viewModel.updateAgencyProfile(agId, name, key, uri, contact)
                                },
                                onLookupCandidate = { pid -> viewModel.lookupAgencyHostCandidate(pid) },
                                onSendInvitation = { ag, pid, note -> viewModel.sendAgencyInvitation(ag, pid, note) },
                                onRespondInvitation = { invId, accept -> viewModel.respondToAgencyInvitation(invId, accept) },
                                onAddHostDirectly = { ag, pid -> viewModel.addAgencyHostDirectly(ag, pid) },
                                onSubmitJoinRequest = { ag, msg -> viewModel.submitHostJoinRequest(ag, msg) },
                                onReviewHostRequest = { req, approve -> viewModel.reviewAgencyHostRequest(req, approve) },
                                onSubmitOwnerWithdrawal = { ag, cents, method, dest, note ->
                                    viewModel.submitAgencyOwnerWithdrawal(ag, cents, method, dest, note)
                                },
                                onRequestHostTransfer = { ag, host, dest, reason ->
                                    viewModel.requestAgencyHostTransfer(ag, host, dest, reason)
                                },
                                onRemoveHost = { ag, host, reason -> viewModel.removeAgencyHost(ag, host, reason) },
                                onSaveNotice = { ag, id, title, content, pinned ->
                                    viewModel.saveAgencyNotice(ag, id, title, content, pinned)
                                },
                                onDeleteNotice = { agId, nId -> viewModel.deleteAgencyNotice(agId, nId) }
                            )
                        }
                    }

                    // Floating Neon Mini-Player Overlay when Room is Minimized (keeps live audio active)
                    val minimizedRoom = activeRoom
                    androidx.compose.animation.AnimatedVisibility(
                        visible = minimizedRoom != null && isRoomMinimized && currentRoute != Routes.VOICE_ROOM,
                        enter = slideInVertically(initialOffsetY = { it }),
                        exit = slideOutVertically(targetOffsetY = { it }),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        minimizedRoom?.let { liveRoom ->
                            val mySeat = activeRoomSeats.firstOrNull { it.occupantUid == profile.userId }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.Transparent,
                                border = BorderStroke(1.8.dp, NeonBlueGlow),
                                shadowElevation = 10.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        viewModel.restoreActiveRoom()
                                        navController.navigate(Routes.VOICE_ROOM) {
                                            launchSingleTop = true
                                        }
                                    }
                                    .testTag("minimized_room_miniplayer")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xEE180854), Color(0xEE35128A), Color(0xEE0B175E))
                                            )
                                        )
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        FramedAvatar(
                                            avatarUri = liveRoom.roomAvatarUri,
                                            avatarKey = liveRoom.ownerAvatarKey,
                                            frameId = "frame_royal_gold",
                                            vipLevel = liveRoom.roomLevel,
                                            size = 38.dp,
                                            isSpeaking = true
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = liveRoom.title,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = TextPrimary,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                val miniTint = when (agoraVoiceState.connectionStatus) {
                                                    AgoraConnectionStatus.CONNECTED -> EmeraldLive
                                                    AgoraConnectionStatus.RECONNECTING, AgoraConnectionStatus.CONNECTING -> GoldBright
                                                    else -> MagentaGlow
                                                }
                                                Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = miniTint, modifier = Modifier.size(13.dp))
                                                Text(
                                                    text = "${agoraVoiceState.statusDetail} • Tap to restore",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = miniTint,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (mySeat != null) {
                                            IconButton(
                                                onClick = { viewModel.toggleSeatMute(mySeat.id.ifBlank { "seat_${mySeat.seatNumber}" }, mySeat.muted) },
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(NeonBlue.copy(alpha = 0.4f))
                                            ) {
                                                Icon(
                                                    imageVector = if (mySeat.muted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                                    contentDescription = "Toggle Mic",
                                                    tint = if (mySeat.muted) MagentaGlow else EmeraldLive,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(4.dp))
                                        }
                                        IconButton(
                                            onClick = { viewModel.leaveActiveRoom() },
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(MagentaGlow.copy(alpha = 0.25f))
                                                .testTag("miniplayer_close_button")
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = "Leave Room", tint = MagentaGlow, modifier = Modifier.size(17.dp))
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

    if (reportTarget != null) {
        val (targetUid, roomId) = reportTarget!!
        var reason by remember { mutableStateOf("Harassment") }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            containerColor = RoyalVelvet,
            title = { Text("Report & Moderation", color = MagentaGlow) },
            text = {
                SafeImeCleanup()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select violation reason:", color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Harassment", "Spam", "Audio Abuse").forEach { r ->
                            FilterChip(selected = reason == r, onClick = { reason = r }, label = { Text(r) })
                        }
                    }
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it.take(300) },
                        label = { Text("Additional Details") },
                        maxLines = 3,
                        colors = partyFieldColors()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitReport(targetUid, roomId, reason, details)
                        reportTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MagentaGlow)
                ) { Text("Submit Report") }
            },
            dismissButton = {
                TextButton(onClick = { reportTarget = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    val activeWelcomeProgress = welcomeProgress
    if (isWelcomePopupOpen && activeWelcomeProgress != null && activeWelcomeProgress.eligible) {
        WelcomeRewardPopupDialog(
            progress = activeWelcomeProgress,
            rewardsConfig = appConfig.welcomeRewards,
            isClaiming = isClaimingWelcomeReward,
            recentClaim = recentWelcomeClaim,
            onClaimClick = { viewModel.claimWelcomeReward() },
            onDismissRecentClaim = { viewModel.clearRecentWelcomeClaim() },
            onClose = { viewModel.dismissWelcomePopup() }
        )
    }
}
