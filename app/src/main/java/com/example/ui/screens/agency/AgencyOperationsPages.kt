package com.example.ui.screens.agency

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Agency
import com.example.data.model.AgencyNotice
import com.example.ui.components.SafeImeCleanup
import com.example.ui.screens.partyFieldColors

/**
 * Intentionally 100% BLANK Salary Targets page per specification:
 * Renders ONLY the minimal top bar (Back + Title) and an empty black/deep-purple canvas.
 */
@Composable
fun AgencySalaryTargetsBlankPage(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("agency_salary_targets_blank_page")
    ) {
        AgencySubPageTopBar(title = "Salary Targets", onBack = onBack)
        Box(modifier = Modifier.fillMaxSize())
    }
}

@Composable
fun AgencyNoticeBoardPage(
    agency: Agency?,
    isOwner: Boolean,
    notices: List<AgencyNotice>,
    onBack: () -> Unit,
    onSaveNotice: (Agency, existingId: String, title: String, content: String, pinned: Boolean) -> Unit,
    onDeleteNotice: (agencyId: String, noticeId: String) -> Unit
) {
    var editingNotice by remember { mutableStateOf<AgencyNotice?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        AgencySubPageTopBar(
            title = "Notice Board",
            onBack = onBack,
            trailing = {
                if (isOwner && agency != null) {
                    Button(
                        onClick = { showCreateDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = AgencyColors.RoyalGold, contentColor = AgencyColors.PureBlack),
                        modifier = Modifier.height(44.dp).testTag("agency_new_notice_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Post Notice", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Post", fontWeight = FontWeight.Bold)
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (agency == null) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Join or create an Agency to view your agency's private Notice Board.",
                            color = AgencyColors.TextMuted,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                val isolated = notices.filter { it.agencyId == agency.id }
                if (isolated.isEmpty()) {
                    item {
                        AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No notices posted for ${agency.name} yet.",
                                color = AgencyColors.TextMuted,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(isolated, key = { it.id }) { notice ->
                        AgencyGoldenCard(
                            modifier = Modifier.fillMaxWidth().testTag("agency_notice_card_${notice.id}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (notice.pinned) {
                                            Icon(Icons.Filled.PushPin, contentDescription = "Pinned", tint = AgencyColors.RoyalGold, modifier = Modifier.size(16.dp))
                                        }
                                        Text(notice.title, color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    }
                                    if (isOwner) {
                                        Row {
                                            IconButton(onClick = { editingNotice = notice }) {
                                                Icon(Icons.Filled.Edit, contentDescription = "Edit Notice", tint = AgencyColors.CyanAccent, modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(onClick = { onDeleteNotice(agency.id, notice.id) }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Delete Notice", tint = AgencyColors.CrimsonAlert, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                                Text(notice.content, color = AgencyColors.TextPrimary, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = "By ${notice.authorName} • Agency ID ${agency.agencyCode}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AgencyColors.TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if ((showCreateDialog || editingNotice != null) && agency != null) {
        val existing = editingNotice
        var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
        var content by remember(existing) { mutableStateOf(existing?.content.orEmpty()) }
        var pinned by remember(existing) { mutableStateOf(existing?.pinned ?: false) }

        AlertDialog(
            onDismissRequest = {
                showCreateDialog = false
                editingNotice = null
            },
            containerColor = AgencyColors.DeepPurple,
            title = { Text(if (existing == null) "Post Agency Notice" else "Edit Notice", color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold) },
            text = {
                SafeImeCleanup()
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it.take(80) },
                        label = { Text("Notice Title") },
                        singleLine = true,
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("agency_notice_title_input")
                    )
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it.take(400) },
                        label = { Text("Notice Message") },
                        maxLines = 4,
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("agency_notice_content_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pin to top of Notice Board", color = AgencyColors.TextPrimary)
                        Switch(checked = pinned, onCheckedChange = { pinned = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && content.isNotBlank()) {
                            onSaveNotice(agency, existing?.id.orEmpty(), title.trim(), content.trim(), pinned)
                            showCreateDialog = false
                            editingNotice = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AgencyColors.RoyalGold, contentColor = AgencyColors.PureBlack),
                    modifier = Modifier.testTag("agency_save_notice_button")
                ) { Text("Publish", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false; editingNotice = null }) {
                    Text("Cancel", color = AgencyColors.TextMuted)
                }
            }
        )
    }
}

@Composable
fun AgencyGuidePage(onBack: () -> Unit) {
    val sections = remember {
        listOf(
            "1. Recruiting Verified Hosts" to "Use Invite Host with an exact Party ID to verify host eligibility before sending invitations or approving join requests.",
            "2. Agency Commission Tiers" to "Agency owner commission rates are calculated automatically from active monthly host earnings using Admin-configured tiers.",
            "3. USD Withdrawals" to "Submit agency USD payout requests via USDT, Bank, bKash, or Nagad once your available USD balance meets the Admin minimum threshold.",
            "4. Transfers & Removals" to "Host transfers require destination Agency Code verification and Admin approval. Removing a host preserves all historical earnings.",
            "5. Private Notice Board" to "Every notice published inside Notice Board is strictly isolated to your agency's verified members only."
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AgencySubPageTopBar(title = "Agency Guide", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(sections) { (title, body) ->
                AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.MenuBook, contentDescription = null, tint = AgencyColors.RoyalGold, modifier = Modifier.size(18.dp))
                            Text(title, color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold)
                        }
                        Text(body, color = AgencyColors.TextPrimary, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
