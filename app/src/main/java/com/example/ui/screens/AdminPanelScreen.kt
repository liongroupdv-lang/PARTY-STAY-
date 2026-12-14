package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.auth.AuthConfig
import com.example.data.model.Agency
import com.example.data.model.AgencyCommissionTier
import com.example.data.model.AgencyHostTransfer
import com.example.data.model.AgencyWithdrawalRequest
import com.example.data.model.AppConfig
import com.example.data.model.CountryOption
import com.example.data.model.DiamondAuditLog
import com.example.data.model.DiamondTransaction
import com.example.data.model.DiamondTransactionStatus
import com.example.data.model.DiamondTransactionType
import com.example.data.model.Family
import com.example.data.model.GlobalCountryCatalog
import com.example.data.model.ModerationReport
import com.example.data.model.OfflineSeller
import com.example.data.model.PartyRole
import com.example.data.model.StoreCatalogItem
import com.example.data.model.UserAccount
import com.example.data.model.UserPublicProfile
import com.example.data.model.WalletRequest
import com.example.ui.components.GlassCard
import com.example.ui.components.PartyStayBackdrop
import com.example.ui.components.SafeImeCleanup
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricViolet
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
import java.util.Locale
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    isMotherAdmin: Boolean = false,
    currentUserId: String = "",
    currentAssignedRoles: List<String> = emptyList(),
    users: List<UserAccount>,
    allProfiles: List<UserPublicProfile>,
    walletRequests: List<WalletRequest>,
    diamondTransactions: List<DiamondTransaction> = emptyList(),
    diamondAuditLogs: List<DiamondAuditLog> = emptyList(),
    offlineSellers: List<OfflineSeller> = emptyList(),
    agencies: List<Agency>,
    agencyWithdrawals: List<AgencyWithdrawalRequest> = emptyList(),
    agencyTransfers: List<AgencyHostTransfer> = emptyList(),
    families: List<Family>,
    catalog: List<StoreCatalogItem>,
    reports: List<ModerationReport>,
    appConfig: AppConfig,
    onBack: () -> Unit,
    onAssignUserRoles: (targetUid: String, roles: List<String>) -> Unit = { _, _ -> },
    onSetUserPremium: (targetUid: String, premiumActive: Boolean) -> Unit = { _, _ -> },
    onUpdateUser: (targetUid: String, role: String, banned: Boolean, coinsDelta: Long, diamondsDelta: Long) -> Unit,
    onProcessWalletRequest: (WalletRequest, Boolean) -> Unit,
    onApproveDiamondTransaction: (txId: String, note: String) -> Unit = { _, _ -> },
    onRejectOrFailDiamondTransaction: (txId: String, status: String, reason: String) -> Unit = { _, _, _ -> },
    onRefundDiamondTransaction: (txId: String, reason: String) -> Unit = { _, _ -> },
    onDirectDiamondAdjustment: (targetUid: String, deltaDiamonds: Long, reason: String) -> Unit = { _, _, _ -> },
    onSaveOfflineSeller: (OfflineSeller) -> Unit = {},
    onDeleteOfflineSeller: (String) -> Unit = {},
    onVerifyAgency: (String, Boolean) -> Unit,
    onReviewAgencyWithdrawal: (AgencyWithdrawalRequest, Boolean) -> Unit = { _, _ -> },
    onReviewAgencyTransfer: (AgencyHostTransfer, Boolean) -> Unit = { _, _ -> },
    onHideFamily: (String) -> Unit,
    onSaveCatalogItem: (StoreCatalogItem) -> Unit,
    onSeedCatalog: () -> Unit,
    onResolveReport: (String, String, String) -> Unit,
    onSaveConfig: (AppConfig) -> Unit
) {
    if (!isAdmin) {
        PartyStayBackdrop {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Restricted Admin Access", style = MaterialTheme.typography.headlineSmall, color = MagentaGlow)
                Spacer(Modifier.height(8.dp))
                Text("Only verified administrators can access Party Stay command tools.", color = TextSecondary)
                Spacer(Modifier.height(16.dp))
                Button(onClick = onBack) { Text("Back") }
            }
        }
        return
    }

    val adminTabs = listOf("Users", "Diamond Txns", "Sellers", "Agencies & Families", "Catalog", "Reports", "Config")
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingUser by remember { mutableStateOf<UserAccount?>(null) }
    var showAddCatalogDialog by remember { mutableStateOf(false) }
    var editingSeller by remember { mutableStateOf<OfflineSeller?>(null) }
    var showDirectDiamondDialog by remember { mutableStateOf(false) }
    var dtxFilter by remember { mutableStateOf("ALL") }

    SafeImeCleanup()

    PartyStayBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = GoldPrimary)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isMotherAdmin) "Mother Admin Panel" else "Admin Command Center",
                            style = MaterialTheme.typography.titleLarge,
                            color = GoldPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isMotherAdmin) "Full Role & Permission Control" else "Authorized Admin Console",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyanDiamond
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isMotherAdmin) GoldPrimary.copy(alpha = 0.22f) else ElectricViolet.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, if (isMotherAdmin) GoldPrimary else ElectricViolet)
                ) {
                    Text(
                        text = if (isMotherAdmin) "MOTHER ADMIN" else "ADMIN",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isMotherAdmin) GoldBright else TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = GoldPrimary,
                edgePadding = 12.dp
            ) {
                adminTabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        modifier = Modifier.testTag("admin_tab_$idx"),
                        text = { Text(label) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("admin_lazy_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        // Users, Dynamic Role Assignment & Wallet Management
                        items(users, key = { it.userId }) { user ->
                            val pub = allProfiles.firstOrNull { it.userId == user.userId }
                            val assigned = pub?.assignedRoles.orEmpty()
                            val isSelf = user.userId == currentUserId
                            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = if (user.banned) MagentaGlow else GoldBorder) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${pub?.nickname ?: user.email} (ID ${pub?.partyId ?: "-"})", color = TextPrimary, fontWeight = FontWeight.Bold)
                                            Text("Coins: ${user.coins} • 💎 ${user.diamonds}", style = MaterialTheme.typography.bodyMedium, color = GoldBright)
                                            if (user.banned) Text("BANNED", color = MagentaGlow, style = MaterialTheme.typography.labelSmall)
                                        }
                                        Button(
                                            onClick = { editingUser = user },
                                            colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                            modifier = Modifier.testTag("admin_manage_user_${user.userId}")
                                        ) { Text(if (isSelf) "Balance" else "Roles & Edit") }
                                    }
                                    if (assigned.isEmpty()) {
                                        Text(
                                            text = "Assigned Roles: None",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    } else {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            assigned.forEach { roleName ->
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = RoyalPurple.copy(alpha = 0.45f),
                                                    border = BorderStroke(1.dp, CyanDiamond.copy(alpha = 0.7f))
                                                ) {
                                                    Text(
                                                        text = roleName,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = CyanDiamond,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        // Diamond Transactions, Gateway Approvals, Refunds & Direct Adjustments
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Diamond Transactions (${diamondTransactions.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Button(
                                        onClick = { showDirectDiamondDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                                        modifier = Modifier.testTag("admin_direct_diamond_btn")
                                    ) {
                                        Icon(Icons.Filled.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("+ Credit / Deduct", fontWeight = FontWeight.Bold)
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "ALL" to "All",
                                        DiamondTransactionStatus.PENDING to "Pending",
                                        DiamondTransactionType.ONLINE_RECHARGE to "Online",
                                        DiamondTransactionType.OFFLINE_SELLER_PURCHASE to "Offline Seller",
                                        DiamondTransactionStatus.SUCCESSFUL to "Successful"
                                    ).forEach { (key, label) ->
                                        FilterChip(
                                            selected = dtxFilter == key,
                                            onClick = { dtxFilter = key },
                                            label = { Text(label) }
                                        )
                                    }
                                }
                            }
                        }

                        val shownDtx = when (dtxFilter) {
                            "ALL" -> diamondTransactions
                            DiamondTransactionStatus.PENDING, DiamondTransactionStatus.SUCCESSFUL ->
                                diamondTransactions.filter { it.status == dtxFilter }
                            else -> diamondTransactions.filter { it.txType == dtxFilter }
                        }

                        if (shownDtx.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text("No Diamond transactions match this filter.", color = TextSecondary, modifier = Modifier.padding(16.dp))
                                }
                            }
                        } else {
                            items(shownDtx, key = { it.id }) { tx ->
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth().testTag("admin_dtx_card_${tx.id}"),
                                    borderColor = when (tx.status) {
                                        DiamondTransactionStatus.SUCCESSFUL -> EmeraldLive.copy(alpha = 0.6f)
                                        DiamondTransactionStatus.FAILED, DiamondTransactionStatus.CANCELLED -> MagentaGlow.copy(alpha = 0.6f)
                                        else -> GoldBorder
                                    }
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${tx.userName} (ID ${tx.partyId.ifBlank { "-" }})", color = TextPrimary, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = tx.status.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = when (tx.status) {
                                                    DiamondTransactionStatus.SUCCESSFUL -> EmeraldLive
                                                    DiamondTransactionStatus.FAILED, DiamondTransactionStatus.CANCELLED -> MagentaGlow
                                                    else -> GoldBright
                                                },
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text("${tx.txType} • ${tx.paymentMethod}", color = CyanDiamond, style = MaterialTheme.typography.labelMedium)
                                        Text(
                                            text = "💎 ${tx.diamondAmount} + Bonus ${tx.bonusDiamonds} = ${tx.totalDiamonds} Diamonds" +
                                                if (tx.bdtAmount > 0L) " • BDT ${tx.bdtAmount}" else "",
                                            color = GoldBright,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text("TX ID: ${tx.id}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                        if (tx.sellerName.isNotBlank()) {
                                            Text("Seller: ${tx.sellerName}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                        }
                                        if (tx.referenceNote.isNotBlank()) {
                                            Text("Reference: ${tx.referenceNote}", color = TextPrimary, style = MaterialTheme.typography.labelSmall)
                                        }
                                        if (!tx.credited && tx.status == DiamondTransactionStatus.PENDING) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onApproveDiamondTransaction(tx.id, "Verified by Admin") },
                                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = DeepNavyBg),
                                                    modifier = Modifier.weight(1f).testTag("admin_approve_dtx_${tx.id}")
                                                ) { Text("Verify & Credit", fontWeight = FontWeight.Bold) }
                                                OutlinedButton(
                                                    onClick = { onRejectOrFailDiamondTransaction(tx.id, DiamondTransactionStatus.FAILED, "Verification failed") },
                                                    border = BorderStroke(1.dp, MagentaGlow),
                                                    modifier = Modifier.weight(0.8f).testTag("admin_fail_dtx_${tx.id}")
                                                ) { Text("Fail", color = MagentaGlow) }
                                            }
                                        } else if (tx.credited && tx.status == DiamondTransactionStatus.SUCCESSFUL && tx.txType != DiamondTransactionType.REFUND) {
                                            OutlinedButton(
                                                onClick = { onRefundDiamondTransaction(tx.id, "Admin refund processed") },
                                                border = BorderStroke(1.dp, MagentaGlow),
                                                modifier = Modifier.testTag("admin_refund_dtx_${tx.id}")
                                            ) { Text("Refund Transaction", color = MagentaGlow) }
                                        }
                                    }
                                }
                            }
                        }

                        if (diamondAuditLogs.isNotEmpty()) {
                            item {
                                Text("Diamond Balance Audit Logs (${diamondAuditLogs.size})", style = MaterialTheme.typography.titleSmall, color = CyanDiamond, fontWeight = FontWeight.Bold)
                            }
                            items(diamondAuditLogs.take(25), key = { it.id }) { log ->
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("${log.action} • Delta: ${if (log.deltaDiamonds >= 0) "+" else ""}${log.deltaDiamonds} Diamonds", color = GoldBright, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text("Balance: ${log.previousDiamonds} → ${log.newDiamonds} • TX ${log.txId}", color = TextPrimary, style = MaterialTheme.typography.labelSmall)
                                        Text("Actor: ${log.actorUid} • ${log.reason}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }

                        if (walletRequests.isNotEmpty()) {
                            item {
                                Text("Legacy Wallet Requests (${walletRequests.size})", style = MaterialTheme.typography.titleSmall, color = GoldPrimary)
                            }
                            items(walletRequests, key = { it.id }) { req ->
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("${req.userName} (ID ${req.partyId}) — ${req.requestType}", color = TextPrimary, fontWeight = FontWeight.Bold)
                                        Text("Amount: ${req.amount} • Status: ${req.status.uppercase()}", color = GoldBright)
                                        if (req.referenceNote.isNotBlank()) {
                                            Text("Note: ${req.referenceNote}", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                                        }
                                        if (req.status == "pending") {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onProcessWalletRequest(req, true) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = DeepNavyBg),
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Approve", fontWeight = FontWeight.Bold) }
                                                OutlinedButton(
                                                    onClick = { onProcessWalletRequest(req, false) },
                                                    border = BorderStroke(1.dp, MagentaGlow),
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Reject", color = MagentaGlow) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    2 -> {
                        // Offline Diamond Sellers Management (CRUD + Photo Picker + Verify + Online + Badges)
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Official Offline Sellers (${offlineSellers.size})", style = MaterialTheme.typography.titleMedium, color = GoldPrimary, fontWeight = FontWeight.Bold)
                                    Text("${offlineSellers.count { it.online && it.active && it.approvalStatus == "approved" }} Online & Approved", style = MaterialTheme.typography.labelSmall, color = EmeraldLive)
                                }
                                Button(
                                    onClick = { editingSeller = OfflineSeller(countryCode = "BD", countryName = "Bangladesh", countryFlag = "🇧🇩", verified = true, online = true, active = true, approvalStatus = "approved") },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                                    modifier = Modifier.testTag("admin_add_seller_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Add Seller", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        if (offlineSellers.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text("No offline sellers configured yet.", color = TextSecondary, modifier = Modifier.padding(16.dp))
                                }
                            }
                        } else {
                            items(offlineSellers, key = { it.id }) { seller ->
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth().testTag("admin_seller_card_${seller.id}"),
                                    borderColor = if (seller.active && seller.approvalStatus == "approved") GoldBorder else MagentaGlow.copy(alpha = 0.6f)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(CircleShape)
                                                        .border(1.5.dp, GoldPrimary, CircleShape)
                                                ) {
                                                    if (seller.avatarUri.isNotBlank()) {
                                                        AsyncImage(
                                                            model = seller.avatarUri,
                                                            contentDescription = seller.fullName,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                                                        )
                                                    } else {
                                                        Image(
                                                            painter = painterResource(id = R.drawable.img_party_stay_fox_icon_1796667990725),
                                                            contentDescription = seller.fullName,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                                                        )
                                                    }
                                                }
                                                Column {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                        Text(seller.fullName, color = TextPrimary, fontWeight = FontWeight.Bold)
                                                        if (seller.verified) {
                                                            Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = CyanDiamond, modifier = Modifier.size(15.dp))
                                                        }
                                                    }
                                                    Text("ID: ${seller.sellerCode} • ${seller.countryFlag} ${seller.countryName}", color = GoldBright, style = MaterialTheme.typography.labelSmall)
                                                    Text("WhatsApp: ${seller.whatsappNumber.ifBlank { "Not set" }} • Status: ${seller.approvalStatus.uppercase()}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                            Row {
                                                IconButton(
                                                    onClick = { editingSeller = seller },
                                                    modifier = Modifier.testTag("admin_seller_edit_${seller.id}")
                                                ) {
                                                    Icon(Icons.Filled.Edit, contentDescription = "Edit Seller", tint = CyanDiamond)
                                                }
                                                IconButton(
                                                    onClick = { onDeleteOfflineSeller(seller.id) },
                                                    modifier = Modifier.testTag("admin_seller_delete_${seller.id}")
                                                ) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Delete Seller", tint = MagentaGlow)
                                                }
                                            }
                                        }

                                        if (seller.badges.isNotEmpty()) {
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                seller.badges.forEach { badge ->
                                                    Surface(shape = RoundedCornerShape(6.dp), color = RoyalPurple.copy(alpha = 0.45f), border = BorderStroke(0.8.dp, GoldBorder)) {
                                                        Text(badge, style = MaterialTheme.typography.labelSmall, color = GoldBright, modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp))
                                                    }
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text("Online", style = MaterialTheme.typography.labelSmall, color = if (seller.online) EmeraldLive else TextSecondary)
                                                Switch(
                                                    checked = seller.online,
                                                    onCheckedChange = { onSaveOfflineSeller(seller.copy(online = it)) },
                                                    modifier = Modifier.testTag("admin_seller_online_${seller.id}")
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text("Verified", style = MaterialTheme.typography.labelSmall, color = CyanDiamond)
                                                Switch(
                                                    checked = seller.verified,
                                                    onCheckedChange = { onSaveOfflineSeller(seller.copy(verified = it)) },
                                                    modifier = Modifier.testTag("admin_seller_verified_${seller.id}")
                                                )
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text("Active", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                                                Switch(
                                                    checked = seller.active,
                                                    onCheckedChange = { onSaveOfflineSeller(seller.copy(active = it)) },
                                                    modifier = Modifier.testTag("admin_seller_active_${seller.id}")
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    3 -> {
                        // Agencies & Families
                        item { Text("Agencies (${agencies.size})", style = MaterialTheme.typography.titleMedium, color = GoldPrimary) }
                        items(agencies, key = { it.id }) { agency ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(agency.name, color = TextPrimary, fontWeight = FontWeight.Bold)
                                        Text("Owner: ${agency.ownerName} • Code ${agency.agencyCode}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Button(
                                        onClick = { onVerifyAgency(agency.id, !agency.verified) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (agency.verified) EmeraldLive else GoldPrimary,
                                            contentColor = DeepNavyBg
                                        )
                                    ) {
                                        Text(if (agency.verified) "Verified" else "Verify")
                                    }
                                }
                            }
                        }
                        item { Text("Agency USD Withdrawals (${agencyWithdrawals.size})", style = MaterialTheme.typography.titleMedium, color = EmeraldLive) }
                        if (agencyWithdrawals.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text("No agency withdrawal requests.", color = TextSecondary, modifier = Modifier.padding(14.dp))
                                }
                            }
                        } else {
                            items(agencyWithdrawals, key = { it.id }) { wd ->
                                val usdStr = String.format(Locale.US, "$%.2f", wd.amountUsdCents / 100.0)
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth().testTag("admin_awd_card_${wd.id}"),
                                    borderColor = if (wd.status == "pending") GoldBorder else GlassBorder
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${wd.agencyName} • ${wd.requesterName}", color = TextPrimary, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = wd.status.uppercase(),
                                                color = when (wd.status) {
                                                    "approved" -> EmeraldLive
                                                    "rejected" -> MagentaGlow
                                                    else -> GoldBright
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text("$usdStr USD • ${wd.payoutMethod} (${wd.payoutDestination})", color = GoldBright, fontWeight = FontWeight.SemiBold)
                                        if (wd.note.isNotBlank()) {
                                            Text("Note: ${wd.note}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                        }
                                        if (wd.status == "pending") {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onReviewAgencyWithdrawal(wd, true) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = DeepNavyBg),
                                                    modifier = Modifier.weight(1f).testTag("admin_approve_awd_${wd.id}")
                                                ) { Text("Approve USD", fontWeight = FontWeight.Bold) }
                                                OutlinedButton(
                                                    onClick = { onReviewAgencyWithdrawal(wd, false) },
                                                    border = BorderStroke(1.dp, MagentaGlow),
                                                    modifier = Modifier.weight(1f).testTag("admin_reject_awd_${wd.id}")
                                                ) { Text("Reject", color = MagentaGlow) }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item { Text("Agency Host Transfers (${agencyTransfers.size})", style = MaterialTheme.typography.titleMedium, color = CyanDiamond) }
                        if (agencyTransfers.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text("No host transfer requests.", color = TextSecondary, modifier = Modifier.padding(14.dp))
                                }
                            }
                        } else {
                            items(agencyTransfers, key = { it.id }) { xfr ->
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth().testTag("admin_xfr_card_${xfr.id}"),
                                    borderColor = if (xfr.status == "pending") CyanDiamond.copy(alpha = 0.65f) else GlassBorder
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${xfr.hostName} (ID ${xfr.hostPartyId})", color = TextPrimary, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = xfr.status.uppercase(),
                                                color = when (xfr.status) {
                                                    "approved" -> EmeraldLive
                                                    "rejected" -> MagentaGlow
                                                    else -> GoldBright
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text("${xfr.fromAgencyName} → ${xfr.toAgencyName} (${xfr.toAgencyCode})", color = CyanDiamond, style = MaterialTheme.typography.labelMedium)
                                        if (xfr.reason.isNotBlank()) {
                                            Text("Reason: ${xfr.reason}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                        }
                                        if (xfr.status == "pending") {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onReviewAgencyTransfer(xfr, true) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = DeepNavyBg),
                                                    modifier = Modifier.weight(1f).testTag("admin_approve_xfr_${xfr.id}")
                                                ) { Text("Approve Transfer", fontWeight = FontWeight.Bold) }
                                                OutlinedButton(
                                                    onClick = { onReviewAgencyTransfer(xfr, false) },
                                                    border = BorderStroke(1.dp, MagentaGlow),
                                                    modifier = Modifier.weight(1f).testTag("admin_reject_xfr_${xfr.id}")
                                                ) { Text("Reject", color = MagentaGlow) }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item { Text("Families (${families.size})", style = MaterialTheme.typography.titleMedium, color = CyanDiamond) }
                        items(families, key = { it.id }) { fam ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(fam.name, color = TextPrimary, fontWeight = FontWeight.Bold)
                                        Text("${fam.memberCount} Members • Glory ${fam.totalGlory}", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(onClick = { onHideFamily(fam.id) }) {
                                        Text("Hide", color = MagentaGlow)
                                    }
                                }
                            }
                        }
                    }
                    4 -> {
                        // Gift / Vehicle / VIP / Badge Catalog Management
                        item {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onSeedCatalog,
                                    colors = ButtonDefaults.buttonColors(containerColor = CyanDiamond, contentColor = DeepNavyBg),
                                    modifier = Modifier.weight(1f).testTag("admin_seed_catalog_button")
                                ) {
                                    Icon(Icons.Filled.Sync, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Sync Official Catalog", fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { showAddCatalogDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                                    modifier = Modifier.weight(1f).testTag("admin_add_catalog_button")
                                ) {
                                    Text("+ Add Item", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        items(catalog, key = { it.id }) { item ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(item.name, color = TextPrimary, fontWeight = FontWeight.Bold)
                                        Text("${item.category} / ${item.subCategory} • 🪙 ${item.priceCoins} • 💎 ${item.priceDiamonds}", color = GoldBright, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Switch(
                                        checked = item.active,
                                        onCheckedChange = { onSaveCatalogItem(item.copy(active = it)) }
                                    )
                                }
                            }
                        }
                    }
                    5 -> {
                        // Reports & Moderation
                        if (reports.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Text("No open moderation reports.", color = TextSecondary, modifier = Modifier.padding(16.dp))
                                }
                            }
                        } else {
                            items(reports, key = { it.id }) { rep ->
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("Reason: ${rep.reason} (${rep.status.uppercase()})", color = GoldBright, fontWeight = FontWeight.Bold)
                                        Text("Target UID: ${rep.targetUid}", color = TextPrimary, style = MaterialTheme.typography.labelSmall)
                                        if (rep.details.isNotBlank()) Text(rep.details, color = TextSecondary)
                                        if (rep.status == "open") {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Button(
                                                    onClick = { onResolveReport(rep.id, "resolved", "Reviewed & actioned by Admin") },
                                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = DeepNavyBg),
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Resolve") }
                                                OutlinedButton(
                                                    onClick = { onResolveReport(rep.id, "dismissed", "No policy violation") },
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Dismiss", color = TextSecondary) }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        // Global App Configuration, BDT-to-USD Exchange Rate & Configurable 7-Day Welcome Rewards
                        item {
                            var rate by remember(appConfig) { mutableStateOf(appConfig.diamondRatePerUsd.toString()) }
                            var bdtRateInput by remember(appConfig) {
                                mutableStateOf(String.format(Locale.US, "%.2f", appConfig.bdtPerUsdCents / 100.0))
                            }
                            var hostPct by remember(appConfig) { mutableStateOf(appConfig.agencyHostCommissionPct.toString()) }
                            var invitePct by remember(appConfig) { mutableStateOf(appConfig.agencyInviteCommissionPct.toString()) }
                            var minWdUsdInput by remember(appConfig) {
                                mutableStateOf(String.format(Locale.US, "%.2f", appConfig.agencyMinWithdrawalUsdCents / 100.0))
                            }
                            var minHostLevelInput by remember(appConfig) { mutableStateOf(appConfig.agencyHostEligibilityMinLevel.toString()) }
                            var editableTiers by remember(appConfig) { mutableStateOf(appConfig.agencyCommissionTiers) }
                            var annTitle by remember(appConfig) { mutableStateOf(appConfig.announcementTitle) }
                            var annBody by remember(appConfig) { mutableStateOf(appConfig.announcementBody) }
                            var maintenance by remember(appConfig) { mutableStateOf(appConfig.maintenanceMode) }
                            var editableRewards by remember(appConfig) { mutableStateOf(appConfig.welcomeRewards) }

                            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = GoldBorder) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("Global Economy & Events Config", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                                    OutlinedTextField(value = rate, onValueChange = { rate = it.filter(Char::isDigit) }, label = { Text("Diamonds per $1 USD") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = partyFieldColors())
                                    OutlinedTextField(
                                        value = bdtRateInput,
                                        onValueChange = { bdtRateInput = it.filter { c -> c.isDigit() || c == '.' } },
                                        label = { Text("BDT per $1 USD (Wallet Exchange Rate)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        colors = partyFieldColors(),
                                        modifier = Modifier.fillMaxWidth().testTag("admin_bdt_rate_input")
                                    )
                                    OutlinedTextField(value = hostPct, onValueChange = { hostPct = it.filter(Char::isDigit) }, label = { Text("Default Agency Host Commission %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = partyFieldColors())
                                    OutlinedTextField(value = invitePct, onValueChange = { invitePct = it.filter(Char::isDigit) }, label = { Text("Agency Invite Commission %") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = partyFieldColors())
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = minWdUsdInput,
                                            onValueChange = { minWdUsdInput = it.filter { c -> c.isDigit() || c == '.' } },
                                            label = { Text("Min Agency Withdrawal ($)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            colors = partyFieldColors(),
                                            modifier = Modifier.weight(1f).testTag("admin_min_wd_input")
                                        )
                                        OutlinedTextField(
                                            value = minHostLevelInput,
                                            onValueChange = { minHostLevelInput = it.filter(Char::isDigit) },
                                            label = { Text("Host Min Charm Lv") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            colors = partyFieldColors(),
                                            modifier = Modifier.weight(1f).testTag("admin_host_min_lvl_input")
                                        )
                                    }

                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Agency Commission Tiers", style = MaterialTheme.typography.titleMedium, color = GoldBright, fontWeight = FontWeight.Bold)
                                        OutlinedButton(
                                            onClick = {
                                                val nextMin = (editableTiers.maxOfOrNull { it.minEarnedCoins } ?: 0L) + 10_000L
                                                val nextPct = ((editableTiers.maxOfOrNull { it.commissionPct } ?: 4) + 2).coerceIn(1, 100)
                                                editableTiers = editableTiers + AgencyCommissionTier(
                                                    tierName = "Tier ${editableTiers.size + 1}",
                                                    minEarnedCoins = nextMin,
                                                    commissionPct = nextPct
                                                )
                                            },
                                            modifier = Modifier.testTag("admin_add_commission_tier_button")
                                        ) { Text("+ Tier", color = CyanDiamond) }
                                    }
                                    editableTiers.forEachIndexed { tIdx, tier ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedTextField(
                                                value = tier.tierName,
                                                onValueChange = { name ->
                                                    editableTiers = editableTiers.toMutableList().apply { this[tIdx] = tier.copy(tierName = name.take(20)) }
                                                },
                                                label = { Text("Tier") },
                                                singleLine = true,
                                                colors = partyFieldColors(),
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = tier.minEarnedCoins.toString(),
                                                onValueChange = { raw ->
                                                    val v = raw.filter(Char::isDigit).toLongOrNull() ?: 0L
                                                    editableTiers = editableTiers.toMutableList().apply { this[tIdx] = tier.copy(minEarnedCoins = v) }
                                                },
                                                label = { Text("Min Coins") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                colors = partyFieldColors(),
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = tier.commissionPct.toString(),
                                                onValueChange = { raw ->
                                                    val v = (raw.filter(Char::isDigit).toIntOrNull() ?: 1).coerceIn(1, 100)
                                                    editableTiers = editableTiers.toMutableList().apply { this[tIdx] = tier.copy(commissionPct = v) }
                                                },
                                                label = { Text("%") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                colors = partyFieldColors(),
                                                modifier = Modifier.weight(0.6f)
                                            )
                                            if (editableTiers.size > 1) {
                                                IconButton(
                                                    onClick = {
                                                        editableTiers = editableTiers.toMutableList().apply { removeAt(tIdx) }
                                                    }
                                                ) {
                                                    Icon(Icons.Filled.Delete, contentDescription = "Remove tier", tint = MagentaGlow)
                                                }
                                            }
                                        }
                                    }

                                    OutlinedTextField(value = annTitle, onValueChange = { annTitle = it }, label = { Text("Home Event Title") }, colors = partyFieldColors())
                                    OutlinedTextField(value = annBody, onValueChange = { annBody = it }, label = { Text("Home Event Announcement") }, maxLines = 3, colors = partyFieldColors())
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Maintenance Mode", color = TextPrimary)
                                        Switch(checked = maintenance, onCheckedChange = { maintenance = it })
                                    }

                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "7-Day New User Welcome Rewards Config",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CyanDiamond,
                                        fontWeight = FontWeight.Bold
                                    )
                                    editableRewards.forEachIndexed { idx, tier ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(DeepNavyBg.copy(alpha = 0.55f))
                                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                                                .padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Day ${tier.dayNumber}: ${tier.title} (${tier.badgeLabel})",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = GoldBright,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                OutlinedTextField(
                                                    value = tier.coinsAmount.toString(),
                                                    onValueChange = { raw ->
                                                        val v = raw.filter(Char::isDigit).toLongOrNull() ?: 0L
                                                        editableRewards = editableRewards.toMutableList().apply {
                                                            this[idx] = tier.copy(coinsAmount = v)
                                                        }
                                                    },
                                                    label = { Text("Coins") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    colors = partyFieldColors(),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                OutlinedTextField(
                                                    value = tier.diamondsAmount.toString(),
                                                    onValueChange = { raw ->
                                                        val v = raw.filter(Char::isDigit).toLongOrNull() ?: 0L
                                                        editableRewards = editableRewards.toMutableList().apply {
                                                            this[idx] = tier.copy(diamondsAmount = v)
                                                        }
                                                    },
                                                    label = { Text("Diamonds") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    colors = partyFieldColors(),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                OutlinedTextField(
                                                    value = tier.durationDays.toString(),
                                                    onValueChange = { raw ->
                                                        val d = raw.filter(Char::isDigit).toIntOrNull() ?: 0
                                                        val newBadge = if (d > 0) "x$d Days" else tier.badgeLabel
                                                        editableRewards = editableRewards.toMutableList().apply {
                                                            this[idx] = tier.copy(durationDays = d, badgeLabel = newBadge)
                                                        }
                                                    },
                                                    label = { Text("Days") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    colors = partyFieldColors(),
                                                    modifier = Modifier.weight(0.8f)
                                                )
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            val bdtCentsParsed = ((bdtRateInput.toDoubleOrNull() ?: 117.65) * 100.0)
                                                .roundToLong()
                                                .coerceAtLeast(100L)
                                            val minWdCents = ((minWdUsdInput.toDoubleOrNull() ?: 10.0) * 100.0)
                                                .roundToLong()
                                                .coerceAtLeast(100L)
                                            onSaveConfig(
                                                appConfig.copy(
                                                    diamondRatePerUsd = rate.toIntOrNull() ?: 860,
                                                    bdtPerUsdCents = bdtCentsParsed,
                                                    agencyHostCommissionPct = hostPct.toIntOrNull() ?: 4,
                                                    agencyInviteCommissionPct = invitePct.toIntOrNull() ?: 4,
                                                    agencyMinWithdrawalUsdCents = minWdCents,
                                                    agencyHostEligibilityMinLevel = (minHostLevelInput.toIntOrNull() ?: 1).coerceAtLeast(1),
                                                    agencyCommissionTiers = editableTiers.sortedBy { it.minEarnedCoins },
                                                    announcementTitle = annTitle,
                                                    announcementBody = annBody,
                                                    maintenanceMode = maintenance,
                                                    welcomeRewards = editableRewards
                                                )
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("admin_save_config_button")
                                    ) {
                                        Text("Save Global Configuration", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingUser != null) {
        val target = editingUser!!
        val targetProfile = allProfiles.firstOrNull { it.userId == target.userId }
        val initialAssigned = remember(target.userId, targetProfile?.assignedRoles) {
            targetProfile?.assignedRoles.orEmpty()
        }
        var selectedRoles by remember(target.userId) { mutableStateOf(initialAssigned) }
        var premiumActive by remember(target.userId) { mutableStateOf(targetProfile?.premiumActive ?: false) }
        var banned by remember(target.userId) { mutableStateOf(target.banned) }
        var coinsDelta by remember(target.userId) { mutableStateOf("0") }
        var diamondsDelta by remember(target.userId) { mutableStateOf("0") }

        val isSelfTarget = target.userId == currentUserId
        val targetIsMother = PartyRole.isMotherAdminAccount(target.userId, target.email, target.role, AuthConfig.DEMO_ADMIN_UID)
        val canManagePrivileged = isMotherAdmin || PartyRole.SUPER_ADMIN in currentAssignedRoles
        val canEditAnyRoles = !isSelfTarget && (!targetIsMother || isMotherAdmin)

        AlertDialog(
            onDismissRequest = { editingUser = null },
            containerColor = RoyalVelvet,
            title = {
                Text(
                    text = "Manage ${targetProfile?.nickname ?: target.email}",
                    color = GoldPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                SafeImeCleanup()
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Party ID: ${targetProfile?.partyId ?: "-"} • UID: ${target.userId}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )

                    Text(
                        text = "Assign Profile Roles (Real-Time Sync)",
                        style = MaterialTheme.typography.labelLarge,
                        color = CyanDiamond,
                        fontWeight = FontWeight.Bold
                    )
                    if (isSelfTarget) {
                        Text(
                            text = "Security policy: You cannot assign or modify your own roles.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MagentaGlow
                        )
                    } else if (targetIsMother && !isMotherAdmin) {
                        Text(
                            text = "Only Mother Admin can manage Mother Admin permissions.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MagentaGlow
                        )
                    }

                    // 3x3 Grid for all 9 assignable roles
                    PartyRole.ALL_ROLES.chunked(3).forEach { rowRoles ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowRoles.forEach { roleName ->
                                val isChecked = roleName in selectedRoles
                                val isPrivileged = roleName in PartyRole.PRIVILEGED_ROLES
                                val roleEnabled = canEditAnyRoles && (!isPrivileged || canManagePrivileged)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = when {
                                        isChecked -> GoldPrimary.copy(alpha = 0.24f)
                                        else -> DeepNavyBg.copy(alpha = 0.72f)
                                    },
                                    border = BorderStroke(
                                        width = if (isChecked) 1.5.dp else 1.dp,
                                        color = when {
                                            !roleEnabled -> GlassBorder.copy(alpha = 0.4f)
                                            isChecked -> GoldPrimary
                                            else -> CyanDiamond.copy(alpha = 0.45f)
                                        }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(enabled = roleEnabled) {
                                            selectedRoles = if (isChecked) {
                                                selectedRoles - roleName
                                            } else {
                                                PartyRole.sanitize(selectedRoles + roleName)
                                            }
                                        }
                                        .testTag("admin_role_toggle_$roleName")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        if (isChecked) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = GoldBright,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                        } else if (!roleEnabled) {
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = null,
                                                tint = TextSecondary,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                        }
                                        Text(
                                            text = roleName,
                                            fontSize = 11.sp,
                                            fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Medium,
                                            color = when {
                                                !roleEnabled -> TextSecondary.copy(alpha = 0.6f)
                                                isChecked -> GoldBright
                                                else -> TextPrimary
                                            },
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = coinsDelta,
                        onValueChange = { coinsDelta = it },
                        label = { Text("Coins +/- Adjustment") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = partyFieldColors()
                    )
                    OutlinedTextField(
                        value = diamondsDelta,
                        onValueChange = { diamondsDelta = it },
                        label = { Text("Diamonds +/- Adjustment") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = partyFieldColors()
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Premium Membership (★ PREMIUM)", color = GoldBright, fontWeight = FontWeight.Bold)
                        Switch(
                            checked = premiumActive,
                            onCheckedChange = { premiumActive = it },
                            modifier = Modifier.testTag("admin_user_premium_switch")
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ban Account", color = MagentaGlow)
                        Switch(checked = banned, enabled = !isSelfTarget, onCheckedChange = { banned = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (canEditAnyRoles) {
                            onAssignUserRoles(target.userId, selectedRoles)
                        }
                        if (premiumActive != (targetProfile?.premiumActive ?: false)) {
                            onSetUserPremium(target.userId, premiumActive)
                        }
                        val derivedRole = when {
                            PartyRole.SUPER_ADMIN in selectedRoles || PartyRole.ADMIN in selectedRoles -> "admin"
                            PartyRole.AGENCY in selectedRoles -> "agency_owner"
                            PartyRole.HOST in selectedRoles -> "host"
                            else -> "user"
                        }
                        onUpdateUser(
                            target.userId,
                            if (isSelfTarget) target.role else derivedRole,
                            banned,
                            coinsDelta.toLongOrNull() ?: 0L,
                            diamondsDelta.toLongOrNull() ?: 0L
                        )
                        editingUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                    modifier = Modifier.testTag("admin_manage_apply_button")
                ) { Text("Apply", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { editingUser = null }) { Text("Cancel", color = TextSecondary) } }
        )
    }

    if (showAddCatalogDialog) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("gift") }
        var subCategory by remember { mutableStateOf("Hot") }
        var coins by remember { mutableStateOf("0") }
        var diamonds by remember { mutableStateOf("100") }
        AlertDialog(
            onDismissRequest = { showAddCatalogDialog = false },
            containerColor = RoyalVelvet,
            title = { Text("Add Store / Gift Item", color = GoldPrimary) },
            text = {
                SafeImeCleanup()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Item Name") }, colors = partyFieldColors())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("gift", "vehicle", "vip", "badge", "frame").forEach { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = subCategory, onValueChange = { subCategory = it }, label = { Text("Sub-category (Hot/Event/Luxury Car)") }, colors = partyFieldColors())
                    OutlinedTextField(value = coins, onValueChange = { coins = it.filter(Char::isDigit) }, label = { Text("Price Coins") }, colors = partyFieldColors())
                    OutlinedTextField(value = diamonds, onValueChange = { diamonds = it.filter(Char::isDigit) }, label = { Text("Price Diamonds") }, colors = partyFieldColors())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onSaveCatalogItem(
                                StoreCatalogItem(
                                    name = name.trim(),
                                    category = category,
                                    subCategory = subCategory.trim(),
                                    priceCoins = coins.toLongOrNull() ?: 0L,
                                    priceDiamonds = diamonds.toLongOrNull() ?: 0L,
                                    iconKey = if (category == "vehicle") "car_gold" else if (category == "vip") "vip_3" else "rose",
                                    rarity = "Special",
                                    active = true
                                )
                            )
                            showAddCatalogDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg)
                ) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showAddCatalogDialog = false }) { Text("Cancel", color = TextSecondary) } }
        )
    }

    // Add / Edit Offline Seller Dialog (Photo Picker + GlobalCountryCatalog + Badges + Approval)
    if (editingSeller != null) {
        val base = editingSeller!!
        var fullName by remember(base.id) { mutableStateOf(base.fullName) }
        var sellerCode by remember(base.id) { mutableStateOf(base.sellerCode.ifBlank { (10000000 + kotlin.math.abs(System.currentTimeMillis().hashCode()) % 89999999).toString() }) }
        var avatarUri by remember(base.id) { mutableStateOf(base.avatarUri) }
        var country by remember(base.id) {
            mutableStateOf(
                GlobalCountryCatalog.detectCountry(
                    countryName = base.countryName,
                    countryCode = base.countryCode,
                    countryFlag = base.countryFlag
                )
            )
        }
        var whatsapp by remember(base.id) { mutableStateOf(base.whatsappNumber) }
        var badges by remember(base.id) { mutableStateOf(base.badges.ifEmpty { listOf("Verified Merchant") }) }
        var approvalStatus by remember(base.id) { mutableStateOf(base.approvalStatus) }
        var verified by remember(base.id) { mutableStateOf(base.verified) }
        var online by remember(base.id) { mutableStateOf(base.online) }
        var active by remember(base.id) { mutableStateOf(base.active) }
        var showSellerCountryPicker by remember { mutableStateOf(false) }

        val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
            if (uri != null) {
                avatarUri = uri.toString()
            }
        }

        AlertDialog(
            onDismissRequest = { editingSeller = null },
            containerColor = RoyalVelvet,
            title = { Text(if (base.id.isBlank()) "Add Offline Diamond Seller" else "Edit Offline Seller", color = GoldPrimary, fontWeight = FontWeight.Bold) },
            text = {
                SafeImeCleanup()
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .border(2.dp, GoldPrimary, CircleShape)
                        ) {
                            if (avatarUri.isNotBlank()) {
                                AsyncImage(model = avatarUri, contentDescription = "Seller Photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                            } else {
                                Image(painter = painterResource(id = R.drawable.img_party_stay_fox_icon_1796667990725), contentDescription = "Default Avatar", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = CyanDiamond, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Choose Photo", color = CyanDiamond)
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it.take(64) },
                        label = { Text("Seller Full Name") },
                        singleLine = true,
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("seller_form_name_input")
                    )
                    OutlinedTextField(
                        value = sellerCode,
                        onValueChange = { sellerCode = it.take(24) },
                        label = { Text("Seller ID") },
                        singleLine = true,
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("seller_form_code_input")
                    )
                    OutlinedButton(
                        onClick = { showSellerCountryPicker = true },
                        border = BorderStroke(1.dp, CyanDiamond.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth().testTag("seller_form_country_button")
                    ) {
                        Icon(Icons.Filled.Public, contentDescription = null, tint = CyanDiamond, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                    Text("Country: ${country.flag} ${country.name} (${country.isoCode.ifBlank { country.code }})", color = TextPrimary)
                    }
                    OutlinedTextField(
                        value = whatsapp,
                        onValueChange = { whatsapp = it.take(24) },
                        label = { Text("WhatsApp Number (+880...)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("seller_form_whatsapp_input")
                    )

                    Text("Admin Badges", style = MaterialTheme.typography.labelMedium, color = GoldBright, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OfflineSeller.AVAILABLE_BADGES.forEach { badge ->
                            val selected = badge in badges
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    badges = if (selected) badges - badge else (badges + badge).distinct()
                                },
                                label = { Text(badge) }
                            )
                        }
                    }

                    Text("Approval Status", style = MaterialTheme.typography.labelMedium, color = CyanDiamond)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("approved", "pending", "rejected").forEach { st ->
                            FilterChip(
                                selected = approvalStatus == st,
                                onClick = { approvalStatus = st },
                                label = { Text(st.replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Verified Shield Badge", color = TextPrimary)
                        Switch(checked = verified, onCheckedChange = { verified = it }, modifier = Modifier.testTag("seller_form_verified_switch"))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Online Status", color = EmeraldLive)
                        Switch(checked = online, onCheckedChange = { online = it }, modifier = Modifier.testTag("seller_form_online_switch"))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Active Listing", color = TextPrimary)
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveOfflineSeller(
                            base.copy(
                                fullName = fullName.trim(),
                                sellerCode = sellerCode.trim(),
                                avatarUri = avatarUri,
                                countryCode = country.isoCode.ifBlank { country.code },
                                countryName = country.name,
                                countryFlag = country.flag,
                                whatsappNumber = whatsapp.trim(),
                                badges = badges,
                                approvalStatus = approvalStatus,
                                verified = verified,
                                online = online,
                                active = active
                            )
                        )
                        editingSeller = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                    modifier = Modifier.testTag("seller_form_save_button")
                ) { Text("Save Seller", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { editingSeller = null }) { Text("Cancel", color = TextSecondary) }
            }
        )

        if (showSellerCountryPicker) {
            var q by remember { mutableStateOf("") }
            val filtered: List<CountryOption> = remember(q) {
                val query = q.trim()
                if (query.isEmpty()) {
                    GlobalCountryCatalog.allCountries
                } else {
                    GlobalCountryCatalog.allCountries.filter { opt ->
                        opt.name.contains(query, ignoreCase = true) ||
                            opt.isoCode.contains(query, ignoreCase = true) ||
                            opt.code.contains(query, ignoreCase = true)
                    }
                }
            }
            AlertDialog(
                onDismissRequest = { showSellerCountryPicker = false },
                containerColor = RoyalVelvet,
                title = { Text("Select Seller Country", color = GoldPrimary) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = q,
                            onValueChange = { q = it },
                            label = { Text("Search country") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            singleLine = true,
                            colors = partyFieldColors()
                        )
                        LazyColumn(modifier = Modifier.heightIn(max = 260.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(filtered, key = { it.isoCode.ifBlank { it.code } }) { option ->
                                val iso = option.isoCode.ifBlank { option.code }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = DeepNavyBg,
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        country = option
                                        showSellerCountryPicker = false
                                    }
                                ) {
                                    Text("${option.flag} ${option.name} ($iso)", color = TextPrimary, modifier = Modifier.padding(10.dp))
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSellerCountryPicker = false }) { Text("Close", color = GoldPrimary) }
                }
            )
        }
    }

    // Direct Admin Credit / Deduction Dialog (with audit reason)
    if (showDirectDiamondDialog) {
        var selectedUserId by remember { mutableStateOf(users.firstOrNull()?.userId.orEmpty()) }
        var deltaText by remember { mutableStateOf("10000") }
        var reasonText by remember { mutableStateOf("Admin manual Diamond credit") }
        AlertDialog(
            onDismissRequest = { showDirectDiamondDialog = false },
            containerColor = RoyalVelvet,
            title = { Text("Credit or Deduct Diamonds", color = GoldPrimary, fontWeight = FontWeight.Bold) },
            text = {
                SafeImeCleanup()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select User:", style = MaterialTheme.typography.labelMedium, color = CyanDiamond)
                    LazyColumn(modifier = Modifier.heightIn(max = 150.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(users, key = { it.userId }) { u ->
                            val p = allProfiles.firstOrNull { it.userId == u.userId }
                            val isSel = selectedUserId == u.userId
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSel) GoldPrimary.copy(alpha = 0.25f) else DeepNavyBg,
                                border = BorderStroke(1.dp, if (isSel) GoldPrimary else GlassBorder),
                                modifier = Modifier.fillMaxWidth().clickable { selectedUserId = u.userId }
                            ) {
                                Text(
                                    text = "${p?.nickname ?: u.email} (ID ${p?.partyId ?: "-"}) • 💎 ${u.diamonds}",
                                    color = if (isSel) GoldBright else TextPrimary,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = deltaText,
                        onValueChange = { deltaText = it },
                        label = { Text("Diamonds (+/- e.g. 10000 or -5000)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_direct_delta_input")
                    )
                    OutlinedTextField(
                        value = reasonText,
                        onValueChange = { reasonText = it.take(160) },
                        label = { Text("Audit Reason") },
                        singleLine = true,
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("admin_direct_reason_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val delta = deltaText.trim().toLongOrNull() ?: 0L
                        if (selectedUserId.isNotBlank() && delta != 0L) {
                            onDirectDiamondAdjustment(selectedUserId, delta, reasonText)
                            showDirectDiamondDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                    modifier = Modifier.testTag("admin_direct_apply_button")
                ) { Text("Apply Adjustment", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDirectDiamondDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}
