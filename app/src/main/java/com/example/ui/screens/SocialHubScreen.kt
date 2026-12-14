package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Agency
import com.example.data.model.AgencyHost
import com.example.data.model.Family
import com.example.data.model.FamilyMember
import com.example.data.model.UserPublicProfile
import com.example.ui.components.FramedAvatar
import com.example.ui.components.GlassCard
import com.example.ui.components.LevelChip
import com.example.ui.components.PartyStayBackdrop
import com.example.ui.components.SafeImeCleanup
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalVelvet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SocialHubScreen(
    currentProfile: UserPublicProfile,
    allProfiles: List<UserPublicProfile>,
    agencies: List<Agency>,
    activeAgencyHosts: List<AgencyHost>,
    families: List<Family>,
    activeFamilyMembers: List<FamilyMember>,
    initialSection: Int = 0, // 0 = Agency Center, 1 = Families
    onBack: (() -> Unit)? = null,
    onSelectAgency: (String) -> Unit,
    onCreateAgency: (String) -> Unit,
    onAddHostToAgency: (Agency, UserPublicProfile) -> Unit,
    onSelectFamily: (String) -> Unit,
    onCreateFamily: (name: String, tagline: String) -> Unit,
    onJoinFamily: (Family) -> Unit,
    onOpenStore: () -> Unit,
    onOpenUserProfile: (UserPublicProfile) -> Unit,
    onOpenAgencyDashboard: () -> Unit = {}
) {
    var topSection by remember(initialSection) { mutableIntStateOf(initialSection) }
    var agencySubTab by remember { mutableIntStateOf(0) } // Overview, Host, Invite Agency, Myself
    var showCreateAgencyDialog by remember { mutableStateOf(false) }
    var showCreateFamilyDialog by remember { mutableStateOf(false) }
    var showAddHostDialog by remember { mutableStateOf<Agency?>(null) }
    var inspectedFamily by remember { mutableStateOf<Family?>(null) }

    val ownAgency = agencies.firstOrNull { it.ownerUid == currentProfile.userId }
        ?: agencies.firstOrNull { it.id == currentProfile.agencyId }
        ?: agencies.firstOrNull()

    LaunchedEffect(ownAgency?.id) {
        ownAgency?.let { onSelectAgency(it.id) }
    }

    LaunchedEffect(inspectedFamily?.id, currentProfile.familyId) {
        val famId = inspectedFamily?.id ?: currentProfile.familyId
        if (famId.isNotBlank()) onSelectFamily(famId)
    }

    SafeImeCleanup()

    PartyStayBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar + Quick Store Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                    }
                    Text("Social Hub", style = MaterialTheme.typography.headlineSmall, color = GoldPrimary)
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = GoldPrimary.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier
                        .clickable { onOpenStore() }
                        .testTag("hub_open_store_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Filled.Storefront, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                        Text("Store & Cars", style = MaterialTheme.typography.labelLarge, color = GoldBright)
                    }
                }
            }

            // Primary Switcher: Agency Center | Families
            Surface(
                shape = RoundedCornerShape(50),
                color = GlassSurface,
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    listOf("Agency Center", "Families & Glory").forEachIndexed { idx, label ->
                        val selected = topSection == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) GoldPrimary else Color.Transparent)
                                .clickable { topSection = idx }
                                .padding(vertical = 10.dp)
                                .testTag("hub_section_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) DeepNavyBg else TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (topSection == 0) {
                // AGENCY CENTER (Screenshot 1)
                val agencyTabs = listOf("Overview", "Host", "Invite Agency", "Myself")
                TabRow(selectedTabIndex = agencySubTab, containerColor = Color.Transparent, contentColor = GoldPrimary) {
                    agencyTabs.forEachIndexed { i, title ->
                        Tab(
                            selected = agencySubTab == i,
                            onClick = { agencySubTab = i },
                            modifier = Modifier.testTag("agency_tab_$i"),
                            text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (ownAgency == null) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = GoldBorder) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.Business, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(44.dp))
                                    Text("Launch Your Official Agency", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                                    Text(
                                        "Recruit live hosts, earn 4% Host & Invite Agency commission, and climb the Party Stay Agency Rankings.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    Button(
                                        onClick = { showCreateAgencyDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                                        modifier = Modifier.fillMaxWidth().testTag("create_agency_button")
                                    ) {
                                        Text("Create Agency", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        when (agencySubTab) {
                            0 -> {
                                // Overview Tab matching Screenshot 1
                                item {
                                    Button(
                                        onClick = onOpenAgencyDashboard,
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("hub_open_agency_dashboard_button")
                                    ) {
                                        Icon(Icons.Filled.Business, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Open PARTY STAY Agency Dashboard", fontWeight = FontWeight.Bold)
                                    }
                                }
                                item {
                                    AgencyHeaderCard(
                                        agency = ownAgency,
                                        isOwner = ownAgency.ownerUid == currentProfile.userId,
                                        hostCount = activeAgencyHosts.size.coerceAtLeast(ownAgency.hostCount),
                                        onAddHost = { showAddHostDialog = ownAgency },
                                        onCreateOwn = { showCreateAgencyDialog = true }
                                    )
                                }
                                item {
                                    TotalBonusAndRewardsSection(
                                        agency = ownAgency,
                                        hostTotalCoins = activeAgencyHosts.sumOf { it.earnedCoins }
                                    )
                                }
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Agency Leaderboard (${agencies.size})", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                                        TextButton(onClick = { showCreateAgencyDialog = true }) {
                                            Text("+ New Agency", color = CyanDiamond)
                                        }
                                    }
                                }
                                itemsIndexed(agencies.sortedByDescending { it.monthlyGlory }, key = { _, a -> a.id }) { idx, agency ->
                                    AgencyRankRow(rank = idx + 1, agency = agency, onClick = { onSelectAgency(agency.id) })
                                }
                            }
                            1 -> {
                                // Host Management Tab
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Agency Hosts (${activeAgencyHosts.size})", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                                        if (ownAgency.ownerUid == currentProfile.userId) {
                                            Button(
                                                onClick = { showAddHostDialog = ownAgency },
                                                colors = ButtonDefaults.buttonColors(containerColor = MagentaGlow)
                                            ) {
                                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Add Host")
                                            }
                                        }
                                    }
                                }
                                if (activeAgencyHosts.isEmpty()) {
                                    item {
                                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                                            Text("No hosts recruited yet. Tap Add Host to invite performers!", color = TextSecondary, modifier = Modifier.padding(18.dp))
                                        }
                                    }
                                } else {
                                    items(activeAgencyHosts, key = { it.userId }) { host ->
                                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(host.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                                    Text("ID ${host.partyId} • Level ${host.hostLevel}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                                }
                                                Text("${host.earnedCoins} Coins", style = MaterialTheme.typography.labelLarge, color = GoldBright, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                            2 -> {
                                // Invite Agency Tab
                                item {
                                    val context = LocalContext.current
                                    GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = CyanDiamond.copy(alpha = 0.5f)) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Text("Invite Sub-Agency Partner", style = MaterialTheme.typography.titleMedium, color = CyanDiamond)
                                            Text("Share your Agency Code to earn ${ownAgency.inviteCommissionRate}% lifetime rebate on invited agency earnings.", color = TextSecondary)
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = RoyalVelvet,
                                                border = BorderStroke(1.dp, GoldBorder),
                                                modifier = Modifier.fillMaxWidth().clickable {
                                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    cb.setPrimaryClip(ClipData.newPlainText("Agency Code", ownAgency.agencyCode))
                                                    Toast.makeText(context, "Copied code ${ownAgency.agencyCode}", Toast.LENGTH_SHORT).show()
                                                }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(14.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("Agency Code: ${ownAgency.agencyCode}", color = GoldBright, fontWeight = FontWeight.Bold)
                                                    Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = GoldPrimary)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            else -> {
                                // Myself Earnings & Status
                                item {
                                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("My Agency Standing", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                                            Text("Agency: ${ownAgency.name} (Code ${ownAgency.agencyCode})", color = TextPrimary)
                                            Text("Verification: ${if (ownAgency.verified) "Verified Partner" else "Pending Admin Verification"}", color = if (ownAgency.verified) EmeraldLive else GoldBright)
                                            Text("Accumulated Bonus: ${ownAgency.totalBonusCoins} Coins", color = CyanDiamond, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // FAMILIES & GLORY RANKINGS
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Family Rankings (${families.size})", style = MaterialTheme.typography.titleLarge, color = GoldPrimary)
                            Button(
                                onClick = { showCreateFamilyDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                                modifier = Modifier.testTag("create_family_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Create", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (families.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Filled.Groups, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(40.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text("No Families Created Yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text("Start the first Party Stay Family and unlock exclusive banners!", color = TextSecondary)
                                }
                            }
                        }
                    } else {
                        itemsIndexed(families.sortedByDescending { it.totalGlory }, key = { _, f -> f.id }) { idx, family ->
                            val isMember = currentProfile.familyId == family.id
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        inspectedFamily = family
                                        onSelectFamily(family.id)
                                    },
                                borderColor = if (isMember) GoldPrimary else GlassBorder
                            ) {
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(74.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_banner_party_event_1796668010125),
                                            contentDescription = "Family Banner",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(DeepNavyBg.copy(alpha = 0.88f), DeepNavyBg.copy(alpha = 0.45f))
                                                    )
                                                )
                                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        LevelChip("#", idx + 1, GoldPrimary)
                                                        Text(family.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                                    }
                                                    Text(family.tagline, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, maxLines = 1)
                                                }
                                                if (!isMember) {
                                                    Button(
                                                        onClick = { onJoinFamily(family) },
                                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                                                        modifier = Modifier.testTag("join_family_${family.id}")
                                                    ) {
                                                        Text("Join", fontWeight = FontWeight.Bold)
                                                    }
                                                } else {
                                                    Surface(shape = RoundedCornerShape(50), color = EmeraldLive.copy(alpha = 0.25f)) {
                                                        Text("Joined", color = EmeraldLive, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Leader: ${family.leaderName}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                        Text("${family.memberCount} Members • 🏆 ${family.totalGlory}", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                                    }
                                }
                            }
                        }
                    }

                    if (inspectedFamily != null || currentProfile.familyId.isNotBlank()) {
                        item {
                            val titleName = inspectedFamily?.name ?: currentProfile.familyName
                            Text("Members of $titleName (${activeFamilyMembers.size})", style = MaterialTheme.typography.titleMedium, color = CyanDiamond)
                        }
                        items(activeFamilyMembers, key = { it.userId }) { member ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(member.displayName, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                        Text("${member.role.uppercase()} • ID ${member.partyId}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                    Text("${member.contributionPoints} Glory", color = GoldBright, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateAgencyDialog) {
        var agencyName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateAgencyDialog = false },
            containerColor = RoyalVelvet,
            title = { Text("Create Agency", color = GoldPrimary) },
            text = {
                SafeImeCleanup()
                OutlinedTextField(
                    value = agencyName,
                    onValueChange = { agencyName = it.take(50) },
                    label = { Text("Agency Name (e.g. Royal Fox Agency)") },
                    singleLine = true,
                    colors = partyFieldColors(),
                    modifier = Modifier.testTag("create_agency_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (agencyName.isNotBlank()) {
                            onCreateAgency(agencyName.trim())
                            showCreateAgencyDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                    modifier = Modifier.testTag("confirm_create_agency_button")
                ) { Text("Create", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateAgencyDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    if (showCreateFamilyDialog) {
        var famName by remember { mutableStateOf("") }
        var famTagline by remember { mutableStateOf("United Voices • Crowned in Glory") }
        AlertDialog(
            onDismissRequest = { showCreateFamilyDialog = false },
            containerColor = RoyalVelvet,
            title = { Text("Create Family", color = GoldPrimary) },
            text = {
                SafeImeCleanup()
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = famName,
                        onValueChange = { famName = it.take(40) },
                        label = { Text("Family Name") },
                        singleLine = true,
                        colors = partyFieldColors(),
                        modifier = Modifier.testTag("create_family_name_input")
                    )
                    OutlinedTextField(
                        value = famTagline,
                        onValueChange = { famTagline = it.take(80) },
                        label = { Text("Family Banner Motto") },
                        colors = partyFieldColors()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (famName.isNotBlank()) {
                            onCreateFamily(famName.trim(), famTagline.trim())
                            showCreateFamilyDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                    modifier = Modifier.testTag("confirm_create_family_button")
                ) { Text("Create", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFamilyDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }

    if (showAddHostDialog != null) {
        val targetAgency = showAddHostDialog!!
        val candidates = allProfiles.filter { it.userId != currentProfile.userId }
        AlertDialog(
            onDismissRequest = { showAddHostDialog = null },
            containerColor = RoyalVelvet,
            title = { Text("Recruit Host to ${targetAgency.name}", color = GoldPrimary) },
            text = {
                if (candidates.isEmpty()) {
                    Text("No other registered users found yet.", color = TextSecondary)
                } else {
                    LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(candidates, key = { it.userId }) { user ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GlassSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAddHostToAgency(targetAgency, user)
                                        showAddHostDialog = null
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    FramedAvatar(user.avatarUri, user.avatarKey, user.equippedFrameId, user.vipLevel, size = 36.dp)
                                    Column {
                                        Text("${user.countryFlag} ${user.nickname}", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                        Text("ID ${user.partyId}", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAddHostDialog = null }) { Text("Close", color = GoldPrimary) }
            }
        )
    }
}

@Composable
private fun AgencyHeaderCard(
    agency: Agency,
    isOwner: Boolean,
    hostCount: Int,
    onAddHost: () -> Unit,
    onCreateOwn: () -> Unit
) {
    val context = LocalContext.current
    GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = GoldBorder) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(RoyalPurple, GoldPrimary))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(agency.name.take(1).uppercase(), style = MaterialTheme.typography.headlineSmall, color = DeepNavyBg, fontWeight = FontWeight.Bold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(agency.name, style = MaterialTheme.typography.titleLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Surface(shape = RoundedCornerShape(50), color = ElectricViolet.copy(alpha = 0.25f)) {
                            Text("Agency", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.clickable {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("Agency Code", agency.agencyCode))
                            Toast.makeText(context, "Copied ID ${agency.agencyCode}", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text("ID: ${agency.agencyCode}", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = GoldBright, modifier = Modifier.size(13.dp))
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = GlassSurface) {
                    Text("Admin: ${agency.ownerName}", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                }
                Surface(shape = RoundedCornerShape(50), color = if (agency.verified) EmeraldLive.copy(alpha = 0.2f) else GoldPrimary.copy(alpha = 0.16f)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Filled.Verified, contentDescription = null, tint = if (agency.verified) EmeraldLive else GoldPrimary, modifier = Modifier.size(13.dp))
                        Text(if (agency.verified) "Verified Agency" else "Pending Verification", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Number of hosts >", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text("$hostCount", style = MaterialTheme.typography.headlineSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Invited agencies >", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text("${agency.subAgencyCount}", style = MaterialTheme.typography.headlineSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { if (isOwner) onAddHost() else onCreateOwn() },
                    colors = ButtonDefaults.buttonColors(containerColor = MagentaGlow),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isOwner) "Add Host" else "Start Own Agency", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cb.setPrimaryClip(ClipData.newPlainText("Invite", agency.agencyCode))
                        Toast.makeText(context, "Invite code ${agency.agencyCode} copied!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanDiamond, contentColor = DeepNavyBg),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Invite Agency", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TotalBonusAndRewardsSection(agency: Agency, hostTotalCoins: Long) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total Bonus: 🪙 ${agency.totalBonusCoins + hostTotalCoins}", style = MaterialTheme.typography.titleMedium, color = GoldBright, fontWeight = FontWeight.Bold)
                Text("Details >", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RewardCard(
                    tag = "Reward 1",
                    title = "Host Commission",
                    line1 = "Rebate ${agency.hostCommissionRate}%",
                    line2 = "Commission 🪙 $hostTotalCoins",
                    accent = MagentaGlow,
                    modifier = Modifier.weight(1f)
                )
                RewardCard(
                    tag = "Reward 2",
                    title = "Invite Agency",
                    line1 = "Rebate ${agency.inviteCommissionRate}%",
                    line2 = "Sub-Agencies ${agency.subAgencyCount}",
                    accent = CyanDiamond,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RewardCard(
                    tag = "Reward 3",
                    title = "Gift Bonus (Myself)",
                    line1 = "Status Active",
                    line2 = "Bonus 🪙 ${agency.totalBonusCoins}",
                    accent = EmeraldLive,
                    modifier = Modifier.weight(1f)
                )
                RewardCard(
                    tag = "Reward 4",
                    title = "Shareholder Bonus",
                    line1 = "Glory Pool",
                    line2 = "🏆 ${agency.monthlyGlory}",
                    accent = GoldPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RewardCard(
    tag: String,
    title: String,
    line1: String,
    line2: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(tag, style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelLarge, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(line1, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Text(line2, style = MaterialTheme.typography.labelLarge, color = GoldBright, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AgencyRankRow(rank: Int, agency: Agency, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LevelChip("#", rank, GoldPrimary)
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(agency.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                        if (agency.verified) {
                            Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = CyanDiamond, modifier = Modifier.size(15.dp))
                        }
                    }
                    Text("Owner: ${agency.ownerName} • ${agency.hostCount} hosts", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                Text("${agency.monthlyGlory}", color = GoldBright, fontWeight = FontWeight.Bold)
            }
        }
    }
}
