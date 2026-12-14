package com.example.ui.screens.agency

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Agency
import com.example.data.model.AgencyHost
import com.example.data.model.AgencyHostRemoval
import com.example.data.model.AgencyHostRequest
import com.example.data.model.AgencyHostTransfer
import com.example.data.model.AgencyInvitation
import com.example.ui.components.FramedAvatar
import com.example.ui.screens.partyFieldColors
import com.example.ui.viewmodel.PartyViewModel.AgencyCandidateState

@Composable
fun AgencyInviteHostPage(
    agency: Agency?,
    isOwner: Boolean,
    candidateState: AgencyCandidateState,
    invitations: List<AgencyInvitation>,
    onBack: () -> Unit,
    onLookupCandidate: (String) -> Unit,
    onSendInvitation: (Agency, targetPartyId: String, note: String) -> Unit,
    onAddHostDirectly: (Agency, targetPartyId: String) -> Unit
) {
    var partyIdInput by remember { mutableStateOf("") }
    var inviteNote by remember { mutableStateOf("Join our official Party Stay Agency!") }

    Column(modifier = Modifier.fillMaxSize()) {
        AgencySubPageTopBar(title = "Invite Host", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (agency == null || !isOwner) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Only verified Agency Owners can invite or recruit hosts by Party ID.",
                            color = AgencyColors.TextMuted,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Lookup Candidate by Exact Party ID",
                                style = MaterialTheme.typography.titleMedium,
                                color = AgencyColors.RoyalGold,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedTextField(
                                value = partyIdInput,
                                onValueChange = { partyIdInput = it.take(24) },
                                label = { Text("Host Party ID (e.g. 55443322)") },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = AgencyColors.RoyalGold) },
                                colors = partyFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("agency_invite_party_id_input")
                            )
                            Button(
                                onClick = { onLookupCandidate(partyIdInput) },
                                colors = ButtonDefaults.buttonColors(containerColor = AgencyColors.NeonPurple, contentColor = AgencyColors.TextPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("agency_lookup_candidate_button")
                            ) {
                                Text("Search Host Profile", fontWeight = FontWeight.Bold)
                            }

                            when (candidateState) {
                                AgencyCandidateState.Idle -> Unit
                                AgencyCandidateState.Searching -> {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator(color = AgencyColors.RoyalGold, modifier = Modifier.size(28.dp))
                                    }
                                }
                                is AgencyCandidateState.ResultState -> {
                                    val found = candidateState.profile
                                    if (found != null) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = AgencyColors.DeepPurple.copy(alpha = 0.7f),
                                            border = BorderStroke(1.dp, AgencyColors.NeonPurple),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                FramedAvatar(found.avatarUri, found.avatarKey, found.equippedFrameId, found.vipLevel, size = 44.dp)
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${found.countryFlag} ${found.nickname}", color = AgencyColors.TextPrimary, fontWeight = FontWeight.Bold)
                                                    Text("ID: ${found.partyId} • Charm Lv.${found.charmLevel}", style = MaterialTheme.typography.labelSmall, color = AgencyColors.GoldText)
                                                }
                                            }
                                        }
                                    }
                                    if (candidateState.eligibilityError != null) {
                                        Text(candidateState.eligibilityError, color = AgencyColors.CrimsonAlert, style = MaterialTheme.typography.labelMedium)
                                    } else if (found != null) {
                                        OutlinedTextField(
                                            value = inviteNote,
                                            onValueChange = { inviteNote = it.take(160) },
                                            label = { Text("Invitation Message") },
                                            colors = partyFieldColors(),
                                            modifier = Modifier.fillMaxWidth().testTag("agency_invite_note_input")
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            Button(
                                                onClick = { onSendInvitation(agency, found.partyId, inviteNote) },
                                                colors = ButtonDefaults.buttonColors(containerColor = AgencyColors.RoyalGold, contentColor = AgencyColors.PureBlack),
                                                modifier = Modifier.weight(1f).height(48.dp).testTag("agency_send_invite_button")
                                            ) {
                                                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Send Invite", fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = { onAddHostDirectly(agency, found.partyId) },
                                                border = BorderStroke(1.dp, AgencyColors.NeonPurple),
                                                modifier = Modifier.weight(1f).height(48.dp).testTag("agency_add_direct_button")
                                            ) {
                                                Text("Add Direct", color = AgencyColors.TextPrimary, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Sent Invitations (${invitations.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = AgencyColors.RoyalGold,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (invitations.isEmpty()) {
                    item {
                        AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                            Text("No invitations sent yet.", color = AgencyColors.TextMuted, modifier = Modifier.padding(16.dp))
                        }
                    }
                } else {
                    items(invitations, key = { it.id }) { inv ->
                        val statusColor = when (inv.status) {
                            "accepted" -> AgencyColors.EmeraldOnline
                            "rejected" -> AgencyColors.CrimsonAlert
                            else -> AgencyColors.RoyalGold
                        }
                        AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${inv.targetName} (ID: ${inv.targetPartyId})", color = AgencyColors.TextPrimary, fontWeight = FontWeight.Bold)
                                    if (inv.note.isNotBlank()) {
                                        Text(inv.note, style = MaterialTheme.typography.labelSmall, color = AgencyColors.TextMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                AgencyStatusPill(inv.status, statusColor)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgencyHostRequestPage(
    agency: Agency?,
    allAgencies: List<Agency>,
    isOwner: Boolean,
    isHostMember: Boolean,
    requests: List<AgencyHostRequest>,
    onBack: () -> Unit,
    onReviewRequest: (AgencyHostRequest, Boolean) -> Unit,
    onSubmitJoinRequest: (Agency, message: String) -> Unit
) {
    var selectedApplyAgency by remember(allAgencies) { mutableStateOf(agency ?: allAgencies.firstOrNull()) }
    var joinMessage by remember { mutableStateOf("I host daily voice rooms and would love to join.") }

    Column(modifier = Modifier.fillMaxSize()) {
        AgencySubPageTopBar(title = "Host Request", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isOwner && agency != null) {
                item {
                    Text(
                        text = "Incoming Host Requests (${requests.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = AgencyColors.RoyalGold,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (requests.isEmpty()) {
                    item {
                        AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                            Text("No host applications pending review.", color = AgencyColors.TextMuted, modifier = Modifier.padding(16.dp))
                        }
                    }
                } else {
                    items(requests, key = { it.id }) { req ->
                        val statusColor = when (req.status) {
                            "approved" -> AgencyColors.EmeraldOnline
                            "rejected" -> AgencyColors.CrimsonAlert
                            else -> AgencyColors.RoyalGold
                        }
                        AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(req.applicantName, color = AgencyColors.TextPrimary, fontWeight = FontWeight.Bold)
                                        Text("ID: ${req.applicantPartyId} • Charm Lv.${req.applicantLevel}", style = MaterialTheme.typography.labelSmall, color = AgencyColors.GoldText)
                                    }
                                    AgencyStatusPill(req.status, statusColor)
                                }
                                if (req.message.isNotBlank()) {
                                    Text(req.message, style = MaterialTheme.typography.bodySmall, color = AgencyColors.TextMuted)
                                }
                                if (req.status == "pending") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Button(
                                            onClick = { onReviewRequest(req, true) },
                                            colors = ButtonDefaults.buttonColors(containerColor = AgencyColors.EmeraldOnline, contentColor = AgencyColors.PureBlack),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("agency_approve_req_${req.id}")
                                        ) {
                                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Approve", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { onReviewRequest(req, false) },
                                            border = BorderStroke(1.dp, AgencyColors.CrimsonAlert),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("agency_reject_req_${req.id}")
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = null, tint = AgencyColors.CrimsonAlert, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Reject", color = AgencyColors.CrimsonAlert, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (!isHostMember) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Apply to Join an Official Agency", style = MaterialTheme.typography.titleMedium, color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold)
                            allAgencies.forEach { ag ->
                                val selected = selectedApplyAgency?.id == ag.id
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) AgencyColors.NeonPurple.copy(alpha = 0.25f) else AgencyColors.PureBlack.copy(alpha = 0.5f),
                                    border = BorderStroke(1.dp, if (selected) AgencyColors.RoyalGold else AgencyColors.NeonPurple.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth().clickable { selectedApplyAgency = ag }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("${ag.countryFlag} ${ag.name}", color = AgencyColors.TextPrimary, fontWeight = FontWeight.Bold)
                                            Text("Code: ${ag.agencyCode} • ${ag.hostCount} hosts", style = MaterialTheme.typography.labelSmall, color = AgencyColors.TextMuted)
                                        }
                                        if (selected) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = AgencyColors.RoyalGold)
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = joinMessage,
                                onValueChange = { joinMessage = it.take(180) },
                                label = { Text("Application Note") },
                                colors = partyFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("agency_join_request_note")
                            )
                            Button(
                                onClick = { selectedApplyAgency?.let { onSubmitJoinRequest(it, joinMessage) } },
                                enabled = selectedApplyAgency != null,
                                colors = ButtonDefaults.buttonColors(containerColor = AgencyColors.RoyalGold, contentColor = AgencyColors.PureBlack),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("agency_submit_join_request_button")
                            ) {
                                Text("Submit Host Request", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Text("You are already an active Host in ${agency?.name.orEmpty()}.", color = AgencyColors.TextMuted, modifier = Modifier.padding(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AgencyHostManagementPage(
    hosts: List<AgencyHost>,
    onBack: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var filterMode by remember { mutableIntStateOf(0) } // 0=Active, 1=All, 2=Removed

    val filtered = remember(hosts, search, filterMode) {
        hosts.filter { h ->
            val modeOk = when (filterMode) {
                0 -> h.active && h.status != "removed"
                2 -> !h.active || h.status == "removed"
                else -> true
            }
            val queryOk = search.isBlank() ||
                h.displayName.contains(search, ignoreCase = true) ||
                h.partyId.contains(search, ignoreCase = true)
            modeOk && queryOk
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AgencySubPageTopBar(title = "Host Management", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Search host name or Party ID") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = AgencyColors.RoyalGold) },
                    colors = partyFieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("agency_host_search_input")
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Active", "All", "Removed").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = filterMode == idx,
                            onClick = { filterMode = idx },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AgencyColors.RoyalGold,
                                selectedLabelColor = AgencyColors.PureBlack
                            )
                        )
                    }
                }
            }
            if (filtered.isEmpty()) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No matching hosts found.", color = AgencyColors.TextMuted, modifier = Modifier.padding(16.dp))
                    }
                }
            } else {
                items(filtered, key = { it.id.ifBlank { it.userId } }) { host ->
                    val isActiveHost = host.active && host.status != "removed"
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box {
                                FramedAvatar(host.avatarUri, host.avatarKey, "frame_royal_gold", host.hostLevel, size = 46.dp)
                                if (host.online && isActiveHost) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(AgencyColors.EmeraldOnline)
                                            .border(1.5.dp, AgencyColors.PureBlack, CircleShape)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(host.displayName, color = AgencyColors.TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("ID: ${host.partyId} • Lv.${host.hostLevel}", style = MaterialTheme.typography.labelSmall, color = AgencyColors.GoldText)
                                Text(
                                    text = "Earned: ${formatCompactCoins(host.earnedCoins)} • ${host.liveHours}h live",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AgencyColors.TextMuted
                                )
                            }
                            AgencyStatusPill(
                                label = if (isActiveHost) "Active" else "Removed",
                                color = if (isActiveHost) AgencyColors.EmeraldOnline else AgencyColors.CrimsonAlert
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgencyTransferHostPage(
    agency: Agency?,
    isOwner: Boolean,
    hosts: List<AgencyHost>,
    transfers: List<AgencyHostTransfer>,
    onBack: () -> Unit,
    onRequestTransfer: (Agency, AgencyHost, destinationCodeOrId: String, reason: String) -> Unit
) {
    val activeHosts = remember(hosts) { hosts.filter { it.active && it.status != "removed" } }
    var selectedHost by remember(activeHosts) { mutableStateOf(activeHosts.firstOrNull()) }
    var destAgencyCode by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("Career rotation approved by agency") }

    Column(modifier = Modifier.fillMaxSize()) {
        AgencySubPageTopBar(title = "Transfer Host", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (agency != null && isOwner) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Request Host Transfer to Another Agency", style = MaterialTheme.typography.titleMedium, color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold)
                            if (activeHosts.isEmpty()) {
                                Text("No active hosts available to transfer.", color = AgencyColors.TextMuted)
                            } else {
                                activeHosts.forEach { host ->
                                    val sel = selectedHost?.userId == host.userId
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (sel) AgencyColors.NeonPurple.copy(alpha = 0.25f) else AgencyColors.PureBlack.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, if (sel) AgencyColors.RoyalGold else AgencyColors.NeonPurple.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth().clickable { selectedHost = host }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${host.displayName} (ID: ${host.partyId})", color = AgencyColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                                            if (sel) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = AgencyColors.RoyalGold)
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = destAgencyCode,
                                    onValueChange = { destAgencyCode = it.take(30) },
                                    label = { Text("Destination Agency Code or ID") },
                                    singleLine = true,
                                    colors = partyFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("agency_transfer_dest_input")
                                )
                                OutlinedTextField(
                                    value = reason,
                                    onValueChange = { reason = it.take(160) },
                                    label = { Text("Transfer Reason") },
                                    colors = partyFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("agency_transfer_reason_input")
                                )
                                Button(
                                    onClick = {
                                        selectedHost?.let { host ->
                                            if (destAgencyCode.isNotBlank()) {
                                                onRequestTransfer(agency, host, destAgencyCode.trim(), reason.trim())
                                            }
                                        }
                                    },
                                    enabled = selectedHost != null && destAgencyCode.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = AgencyColors.RoyalGold, contentColor = AgencyColors.PureBlack),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("agency_submit_transfer_button")
                                ) {
                                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Submit Transfer Request", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Text("Transfer Requests (${transfers.size})", style = MaterialTheme.typography.titleMedium, color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold)
            }
            if (transfers.isEmpty()) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No transfer records yet.", color = AgencyColors.TextMuted, modifier = Modifier.padding(16.dp))
                    }
                }
            } else {
                items(transfers, key = { it.id }) { tr ->
                    val statusColor = when (tr.status) {
                        "approved" -> AgencyColors.EmeraldOnline
                        "rejected" -> AgencyColors.CrimsonAlert
                        else -> AgencyColors.RoyalGold
                    }
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${tr.hostName} -> ${tr.toAgencyName}", color = AgencyColors.TextPrimary, fontWeight = FontWeight.Bold)
                                Text("Target Code: ${tr.toAgencyCode} • ${tr.reason}", style = MaterialTheme.typography.labelSmall, color = AgencyColors.TextMuted)
                            }
                            AgencyStatusPill(tr.status, statusColor)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgencyRemoveHostPage(
    agency: Agency?,
    isOwner: Boolean,
    hosts: List<AgencyHost>,
    removals: List<AgencyHostRemoval>,
    onBack: () -> Unit,
    onRemoveHost: (Agency, AgencyHost, reason: String) -> Unit
) {
    val activeHosts = remember(hosts) { hosts.filter { it.active && it.status != "removed" } }
    var selectedHost by remember(activeHosts) { mutableStateOf(activeHosts.firstOrNull()) }
    var reason by remember { mutableStateOf("Inactive schedule / mutual release") }

    Column(modifier = Modifier.fillMaxSize()) {
        AgencySubPageTopBar(title = "Remove Host", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (agency != null && isOwner) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Remove Host (Preserves Historical Earnings)", style = MaterialTheme.typography.titleMedium, color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold)
                            if (activeHosts.isEmpty()) {
                                Text("No active hosts in roster.", color = AgencyColors.TextMuted)
                            } else {
                                activeHosts.forEach { host ->
                                    val sel = selectedHost?.userId == host.userId
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (sel) AgencyColors.CrimsonAlert.copy(alpha = 0.2f) else AgencyColors.PureBlack.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, if (sel) AgencyColors.CrimsonAlert else AgencyColors.NeonPurple.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth().clickable { selectedHost = host }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${host.displayName} • Preserved ${formatCompactCoins(host.earnedCoins)}", color = AgencyColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                                            if (sel) Icon(Icons.Filled.Check, contentDescription = "Selected", tint = AgencyColors.CrimsonAlert)
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = reason,
                                    onValueChange = { reason = it.take(160) },
                                    label = { Text("Removal Reason") },
                                    colors = partyFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("agency_remove_reason_input")
                                )
                                Button(
                                    onClick = { selectedHost?.let { onRemoveHost(agency, it, reason.trim()) } },
                                    enabled = selectedHost != null,
                                    colors = ButtonDefaults.buttonColors(containerColor = AgencyColors.CrimsonAlert, contentColor = AgencyColors.TextPrimary),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("agency_confirm_remove_button")
                                ) {
                                    Icon(Icons.Filled.PersonRemove, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Confirm Remove Host", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Text("Removal History (${removals.size})", style = MaterialTheme.typography.titleMedium, color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold)
            }
            if (removals.isEmpty()) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No host removals logged.", color = AgencyColors.TextMuted, modifier = Modifier.padding(16.dp))
                    }
                }
            } else {
                items(removals, key = { it.id }) { rem ->
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${rem.hostName} (ID: ${rem.hostPartyId})", color = AgencyColors.TextPrimary, fontWeight = FontWeight.Bold)
                                Text(rem.reason, style = MaterialTheme.typography.labelSmall, color = AgencyColors.TextMuted)
                            }
                            Text(
                                text = "Preserved ${formatCompactCoins(rem.preservedEarningsCoins)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = AgencyColors.GoldText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
