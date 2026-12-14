package com.example.ui.screens.agency

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Announcement
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Agency
import com.example.data.model.AgencyCommissionRecord
import com.example.data.model.AgencyEarningsRecord
import com.example.data.model.AgencyHost
import com.example.data.model.AgencyHostRemoval
import com.example.data.model.AgencyHostRequest
import com.example.data.model.AgencyHostTransfer
import com.example.data.model.AgencyInvitation
import com.example.data.model.AgencyNotice
import com.example.data.model.AgencyWithdrawalRequest
import com.example.data.model.AppConfig
import com.example.data.model.UserPublicProfile
import com.example.ui.components.SafeImeCleanup
import com.example.ui.screens.partyFieldColors
import com.example.ui.viewmodel.PartyViewModel.AgencyCandidateState

enum class AgencyMenuKey(
    val key: String,
    val title: String,
    val icon: ImageVector,
    val accent: Color
) {
    INVITE_HOST("invite_host", "Invite Host", Icons.Filled.PersonAdd, AgencyColors.RoyalGold),
    HOST_REQUEST("host_request", "Host Request", Icons.Filled.HowToReg, AgencyColors.CyanAccent),
    COMMISSION_DETAILS("commission_details", "Commission Details", Icons.Filled.Percent, AgencyColors.NeonPurpleGlow),
    WITHDRAWAL("withdrawal", "Withdrawal", Icons.Filled.AccountBalanceWallet, AgencyColors.RoyalGold),
    HOST_MANAGEMENT("host_management", "Host Management", Icons.Filled.Groups, AgencyColors.NeonPurple),
    AGENCY_EARNINGS("agency_earnings", "Agency Earnings", Icons.Filled.MonetizationOn, AgencyColors.EmeraldOnline),
    SALARY_TARGETS("salary_targets", "Salary Targets", Icons.Filled.Payments, AgencyColors.GoldText),
    TRANSFER_HOST("transfer_host", "Transfer Host", Icons.Filled.SwapHoriz, AgencyColors.CyanAccent),
    REMOVE_HOST("remove_host", "Remove Host", Icons.Filled.PersonRemove, AgencyColors.CrimsonAlert),
    NOTICE_BOARD("notice_board", "Notice Board", Icons.Filled.Announcement, AgencyColors.RoyalGold),
    GUIDE("guide", "Guide", Icons.AutoMirrored.Filled.HelpOutline, AgencyColors.NeonPurpleGlow)
}

@Composable
fun AgencyDashboardScreen(
    currentProfile: UserPublicProfile,
    allAgencies: List<Agency>,
    activeAgencyHosts: List<AgencyHost>,
    agencyInvitations: List<AgencyInvitation>,
    myInvitations: List<AgencyInvitation>,
    hostRequests: List<AgencyHostRequest>,
    withdrawals: List<AgencyWithdrawalRequest>,
    earnings: List<AgencyEarningsRecord>,
    transfers: List<AgencyHostTransfer>,
    removals: List<AgencyHostRemoval>,
    notices: List<AgencyNotice>,
    commissionBreakdown: List<AgencyCommissionRecord>,
    candidateState: AgencyCandidateState,
    appConfig: AppConfig,
    onClose: () -> Unit,
    onOpenRankings: () -> Unit,
    onSelectAgency: (String) -> Unit,
    onCreateAgency: (String) -> Unit,
    onUpdateAgencyProfile: (agencyId: String, newName: String, avatarKey: String, avatarUri: String, ownerContact: String) -> Unit,
    onLookupCandidate: (String) -> Unit,
    onSendInvitation: (Agency, targetPartyId: String, note: String) -> Unit,
    onRespondInvitation: (inviteId: String, accept: Boolean) -> Unit,
    onAddHostDirectly: (Agency, targetPartyId: String) -> Unit,
    onSubmitJoinRequest: (Agency, message: String) -> Unit,
    onReviewHostRequest: (AgencyHostRequest, Boolean) -> Unit,
    onSubmitOwnerWithdrawal: (Agency, amountUsdCents: Long, method: String, destination: String, note: String) -> Unit,
    onRequestHostTransfer: (Agency, AgencyHost, destCodeOrId: String, reason: String) -> Unit,
    onRemoveHost: (Agency, AgencyHost, reason: String) -> Unit,
    onSaveNotice: (Agency, existingId: String, title: String, content: String, pinned: Boolean) -> Unit,
    onDeleteNotice: (agencyId: String, noticeId: String) -> Unit
) {
    val context = LocalContext.current
    var activeSubPage by remember { mutableStateOf<AgencyMenuKey?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showEditAgencyDialog by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }

    val ownOrMemberAgency = remember(allAgencies, currentProfile) {
        allAgencies.firstOrNull { it.ownerUid == currentProfile.userId }
            ?: allAgencies.firstOrNull { it.id == currentProfile.agencyId && currentProfile.agencyId.isNotBlank() }
    }
    val isOwner = ownOrMemberAgency?.ownerUid == currentProfile.userId
    val isHostMember = ownOrMemberAgency != null && !isOwner

    LaunchedEffect(ownOrMemberAgency?.id) {
        ownOrMemberAgency?.let { onSelectAgency(it.id) }
    }

    BackHandler(enabled = activeSubPage != null) {
        activeSubPage = null
    }
    SafeImeCleanup()

    AgencyNeonBackdrop {
        if (activeSubPage != null) {
            when (activeSubPage!!) {
                AgencyMenuKey.INVITE_HOST -> AgencyInviteHostPage(
                    agency = ownOrMemberAgency,
                    isOwner = isOwner,
                    candidateState = candidateState,
                    invitations = agencyInvitations,
                    onBack = { activeSubPage = null },
                    onLookupCandidate = onLookupCandidate,
                    onSendInvitation = onSendInvitation,
                    onAddHostDirectly = onAddHostDirectly
                )
                AgencyMenuKey.HOST_REQUEST -> AgencyHostRequestPage(
                    agency = ownOrMemberAgency,
                    allAgencies = allAgencies,
                    isOwner = isOwner,
                    isHostMember = isHostMember,
                    requests = hostRequests,
                    onBack = { activeSubPage = null },
                    onReviewRequest = onReviewHostRequest,
                    onSubmitJoinRequest = onSubmitJoinRequest
                )
                AgencyMenuKey.COMMISSION_DETAILS -> AgencyCommissionDetailsPage(
                    appConfig = appConfig,
                    commissionBreakdown = commissionBreakdown,
                    onBack = { activeSubPage = null }
                )
                AgencyMenuKey.WITHDRAWAL -> AgencyWithdrawalPage(
                    agency = ownOrMemberAgency,
                    isOwner = isOwner,
                    appConfig = appConfig,
                    withdrawals = withdrawals,
                    onBack = { activeSubPage = null },
                    onSubmitOwnerWithdrawal = onSubmitOwnerWithdrawal
                )
                AgencyMenuKey.HOST_MANAGEMENT -> AgencyHostManagementPage(
                    hosts = activeAgencyHosts,
                    onBack = { activeSubPage = null }
                )
                AgencyMenuKey.AGENCY_EARNINGS -> AgencyEarningsPage(
                    agency = ownOrMemberAgency,
                    earnings = earnings,
                    onBack = { activeSubPage = null }
                )
                AgencyMenuKey.SALARY_TARGETS -> AgencySalaryTargetsBlankPage(
                    onBack = { activeSubPage = null }
                )
                AgencyMenuKey.TRANSFER_HOST -> AgencyTransferHostPage(
                    agency = ownOrMemberAgency,
                    isOwner = isOwner,
                    hosts = activeAgencyHosts,
                    transfers = transfers,
                    onBack = { activeSubPage = null },
                    onRequestTransfer = onRequestHostTransfer
                )
                AgencyMenuKey.REMOVE_HOST -> AgencyRemoveHostPage(
                    agency = ownOrMemberAgency,
                    isOwner = isOwner,
                    hosts = activeAgencyHosts,
                    removals = removals,
                    onBack = { activeSubPage = null },
                    onRemoveHost = onRemoveHost
                )
                AgencyMenuKey.NOTICE_BOARD -> AgencyNoticeBoardPage(
                    agency = ownOrMemberAgency,
                    isOwner = isOwner,
                    notices = notices,
                    onBack = { activeSubPage = null },
                    onSaveNotice = onSaveNotice,
                    onDeleteNotice = onDeleteNotice
                )
                AgencyMenuKey.GUIDE -> AgencyGuidePage(
                    onBack = { activeSubPage = null }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("agency_dashboard_scroll"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(AgencyColors.DeepPurple.copy(alpha = 0.85f))
                                    .border(1.dp, AgencyColors.RoyalGold.copy(alpha = 0.7f), CircleShape)
                                    .testTag("agency_close_button")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Close Agency", tint = AgencyColors.RoyalGold)
                            }
                            Spacer(Modifier.width(10.dp))
                            AgencyMascotCrest(size = 42.dp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "PARTY STAY AGENCY",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = AgencyColors.RoyalGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = ownOrMemberAgency?.let { "ID: ${it.agencyCode}" } ?: "Official Partner Hub",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AgencyColors.GoldText,
                                    modifier = Modifier.clickable(enabled = ownOrMemberAgency != null) {
                                        ownOrMemberAgency?.let { ag ->
                                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cb.setPrimaryClip(ClipData.newPlainText("Agency Code", ag.agencyCode))
                                            Toast.makeText(context, "Copied ID ${ag.agencyCode}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = { showSearchDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(AgencyColors.DeepPurple.copy(alpha = 0.75f))
                                    .testTag("agency_search_button")
                            ) {
                                Icon(Icons.Filled.Search, contentDescription = "Search Agency", tint = AgencyColors.TextPrimary)
                            }
                            IconButton(
                                onClick = onOpenRankings,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(AgencyColors.DeepPurple.copy(alpha = 0.75f))
                                    .testTag("agency_trophy_button")
                            ) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = "Agency Rankings", tint = AgencyColors.RoyalGold)
                            }
                        }
                    }
                }

                // Incoming Host Invitations
                val pendingMyInvites = myInvitations.filter { it.status == "pending" }
                if (pendingMyInvites.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            pendingMyInvites.forEach { invite ->
                                AgencyGoldenCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    borderColor = AgencyColors.NeonPurpleGlow
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "Agency Invitation: ${invite.agencyName}",
                                            color = AgencyColors.RoyalGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Code: ${invite.agencyCode} • ${invite.note}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AgencyColors.TextPrimary
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            Button(
                                                onClick = { onRespondInvitation(invite.id, true) },
                                                colors = ButtonDefaults.buttonColors(containerColor = AgencyColors.EmeraldOnline, contentColor = AgencyColors.PureBlack),
                                                modifier = Modifier.weight(1f).height(48.dp).testTag("agency_accept_invite_${invite.id}")
                                            ) { Text("Accept", fontWeight = FontWeight.Bold) }
                                            OutlinedButton(
                                                onClick = { onRespondInvitation(invite.id, false) },
                                                border = BorderStroke(1.dp, AgencyColors.CrimsonAlert),
                                                modifier = Modifier.weight(1f).height(48.dp).testTag("agency_decline_invite_${invite.id}")
                                            ) { Text("Decline", color = AgencyColors.CrimsonAlert, fontWeight = FontWeight.Bold) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Agency Hero Banner Card OR Launch Agency CTA
                item {
                    if (ownOrMemberAgency != null) {
                        val ag = ownOrMemberAgency
                        AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        AgencyMascotCrest(size = 52.dp)
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(ag.name, style = MaterialTheme.typography.titleLarge, color = AgencyColors.TextPrimary, fontWeight = FontWeight.ExtraBold)
                                                if (ag.verified) {
                                                    Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = AgencyColors.CyanAccent, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.clickable {
                                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    cb.setPrimaryClip(ClipData.newPlainText("Agency Code", ag.agencyCode))
                                                    Toast.makeText(context, "Copied ID ${ag.agencyCode}", Toast.LENGTH_SHORT).show()
                                                }
                                            ) {
                                                Text(
                                                    text = "ID: ${ag.agencyCode}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = AgencyColors.RoyalGold,
                                                    modifier = Modifier.testTag("agency_header_code")
                                                )
                                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Agency ID", tint = AgencyColors.RoyalGold, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                    }
                                    if (isOwner) {
                                        IconButton(
                                            onClick = { showEditAgencyDialog = true },
                                            modifier = Modifier.size(48.dp).testTag("agency_edit_profile_button")
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = "Edit Agency Profile", tint = AgencyColors.RoyalGold)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AgencyStatTile("Hosts", "${activeAgencyHosts.count { it.active && it.status != "removed" }.coerceAtLeast(ag.hostCount)}", Modifier.weight(1f))
                                    AgencyStatTile("Available USD", formatUsdCents(ag.availableBalanceUsdCents), Modifier.weight(1f))
                                    AgencyStatTile("Total Earned", formatUsdCents(ag.totalCommissionEarnedUsdCents), Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Business, contentDescription = null, tint = AgencyColors.RoyalGold, modifier = Modifier.size(40.dp))
                                Text("Join or Launch Your Official Agency", style = MaterialTheme.typography.titleMedium, color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold)
                                Text(
                                    "Create a verified Party Stay Agency to manage live hosts, commissions, and USD payouts, or apply via Host Request.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AgencyColors.TextMuted,
                                    textAlign = TextAlign.Center
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { showCreateDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = AgencyColors.RoyalGold, contentColor = AgencyColors.PureBlack),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("agency_create_button")
                                    ) { Text("Create Agency", fontWeight = FontWeight.Bold) }
                                    OutlinedButton(
                                        onClick = { activeSubPage = AgencyMenuKey.HOST_REQUEST },
                                        border = BorderStroke(1.dp, AgencyColors.NeonPurple),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("agency_apply_host_button")
                                    ) { Text("Apply Host", color = AgencyColors.TextPrimary, fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                    }
                }

                // EXACT 11-Card Menu Grid (NO Dashboard card!)
                item {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val columns = if (maxWidth >= 560.dp) 3 else 2
                        val rows = AgencyMenuKey.entries.chunked(columns)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rows.forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowItems.forEach { menu ->
                                        AgencyMenuCard(
                                            menu = menu,
                                            modifier = Modifier.weight(1f),
                                            onClick = { activeSubPage = menu }
                                        )
                                    }
                                    repeat(columns - rowItems.size) {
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

    if (showCreateDialog) {
        var newName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = AgencyColors.DeepPurple,
            title = { Text("Create Official Agency", color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold) },
            text = {
                SafeImeCleanup()
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it.take(50) },
                    label = { Text("Agency Name") },
                    singleLine = true,
                    colors = partyFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("agency_create_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onCreateAgency(newName.trim())
                            showCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AgencyColors.RoyalGold, contentColor = AgencyColors.PureBlack)
                ) { Text("Create", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel", color = AgencyColors.TextMuted) }
            }
        )
    }

    if (showEditAgencyDialog && ownOrMemberAgency != null) {
        val ag = ownOrMemberAgency
        var name by remember(ag) { mutableStateOf(ag.name) }
        var contact by remember(ag) { mutableStateOf(ag.ownerContact) }
        AlertDialog(
            onDismissRequest = { showEditAgencyDialog = false },
            containerColor = AgencyColors.DeepPurple,
            title = { Text("Edit Agency Profile", color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold) },
            text = {
                SafeImeCleanup()
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(50) },
                        label = { Text("Agency Name") },
                        singleLine = true,
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("agency_edit_name_input")
                    )
                    OutlinedTextField(
                        value = contact,
                        onValueChange = { contact = it.take(80) },
                        label = { Text("Owner Contact") },
                        singleLine = true,
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("agency_edit_contact_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onUpdateAgencyProfile(ag.id, name.trim(), ag.avatarKey, ag.avatarUri, contact.trim())
                            showEditAgencyDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AgencyColors.RoyalGold, contentColor = AgencyColors.PureBlack)
                ) { Text("Save", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showEditAgencyDialog = false }) { Text("Cancel", color = AgencyColors.TextMuted) }
            }
        )
    }

    if (showSearchDialog) {
        var query by remember { mutableStateOf("") }
        val matches = remember(allAgencies, query) {
            allAgencies.filter {
                query.isBlank() || it.name.contains(query, ignoreCase = true) || it.agencyCode.contains(query, ignoreCase = true)
            }
        }
        AlertDialog(
            onDismissRequest = { showSearchDialog = false },
            containerColor = AgencyColors.DeepPurple,
            title = { Text("Agency Directory", color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it.take(40) },
                        label = { Text("Search name or Agency Code") },
                        singleLine = true,
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    matches.take(5).forEach { ag ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AgencyColors.PureBlack.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, AgencyColors.NeonPurple.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${ag.countryFlag} ${ag.name}", color = AgencyColors.TextPrimary, fontWeight = FontWeight.Bold)
                                Text("ID: ${ag.agencyCode} • ${ag.hostCount} hosts", style = MaterialTheme.typography.labelSmall, color = AgencyColors.GoldText)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSearchDialog = false }) { Text("Close", color = AgencyColors.RoyalGold) }
            }
        )
    }
}

@Composable
private fun AgencyStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = AgencyColors.PureBlack.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, AgencyColors.NeonPurple.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = AgencyColors.RoyalGold, fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium, maxLines = 1)
            Text(label, color = AgencyColors.TextMuted, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

@Composable
private fun AgencyMenuCard(
    menu: AgencyMenuKey,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, AgencyColors.RoyalGold.copy(alpha = 0.72f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .testTag("agency_menu_${menu.key}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(AgencyColors.DeepPurple.copy(alpha = 0.92f), AgencyColors.PureBlack.copy(alpha = 0.95f))
                    )
                )
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(menu.accent.copy(alpha = 0.16f))
                    .border(1.dp, menu.accent.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = menu.icon,
                    contentDescription = menu.title,
                    tint = menu.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = menu.title,
                style = MaterialTheme.typography.labelLarge,
                color = AgencyColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}
