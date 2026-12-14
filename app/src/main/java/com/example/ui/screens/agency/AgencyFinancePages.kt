package com.example.ui.screens.agency

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.Agency
import com.example.data.model.AgencyCommissionRecord
import com.example.data.model.AgencyEarningsRecord
import com.example.data.model.AgencyWithdrawalRequest
import com.example.data.model.AppConfig
import com.example.data.model.PartyStayCatalogDefaults
import com.example.ui.screens.partyFieldColors
import kotlin.math.roundToLong

@Composable
fun AgencyCommissionDetailsPage(
    appConfig: AppConfig,
    commissionBreakdown: List<AgencyCommissionRecord>,
    onBack: () -> Unit
) {
    val tiers = appConfig.agencyCommissionTiers.ifEmpty { PartyStayCatalogDefaults.defaultAgencyCommissionTiers }

    Column(modifier = Modifier.fillMaxSize()) {
        AgencySubPageTopBar(title = "Commission Details", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Admin Commission Tiers",
                            style = MaterialTheme.typography.titleMedium,
                            color = AgencyColors.RoyalGold,
                            fontWeight = FontWeight.Bold
                        )
                        tiers.forEach { tier ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${tier.tierName} (${formatCompactCoins(tier.minEarnedCoins)}+ coins)",
                                    color = AgencyColors.TextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                                AgencyStatusPill("${tier.commissionPct}% Agency", AgencyColors.RoyalGold)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Per-Host Commission Breakdown (${commissionBreakdown.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = AgencyColors.RoyalGold,
                    fontWeight = FontWeight.Bold
                )
            }

            if (commissionBreakdown.isEmpty()) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No host commission records yet.", color = AgencyColors.TextMuted, modifier = Modifier.padding(16.dp))
                    }
                }
            } else {
                items(commissionBreakdown, key = { it.hostUserId }) { rec ->
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${rec.hostName} (ID: ${rec.hostPartyId})", color = AgencyColors.TextPrimary, fontWeight = FontWeight.Bold)
                                AgencyStatusPill("${rec.applicableCommissionPct}% Rate", AgencyColors.NeonPurple)
                            }
                            Text(
                                text = "Earned: ${formatCompactCoins(rec.earnedCoins)} • Target Completion: ${rec.completionPct}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = AgencyColors.TextMuted
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Host Salary: ${formatUsdCents(rec.hostSalaryUsdCents)}", style = MaterialTheme.typography.labelMedium, color = AgencyColors.CyanAccent)
                                Text("Agency Commission: ${formatUsdCents(rec.agencyCommissionUsdCents)}", style = MaterialTheme.typography.labelMedium, color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgencyWithdrawalPage(
    agency: Agency?,
    isOwner: Boolean,
    appConfig: AppConfig,
    withdrawals: List<AgencyWithdrawalRequest>,
    onBack: () -> Unit,
    onSubmitOwnerWithdrawal: (Agency, amountUsdCents: Long, method: String, destination: String, note: String) -> Unit
) {
    val minCents = appConfig.agencyMinWithdrawalUsdCents.coerceAtLeast(100L)
    var amountUsdInput by remember { mutableStateOf((minCents / 100).coerceAtLeast(10).toString()) }
    var payoutMethod by remember { mutableStateOf("USDT") }
    var destination by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        AgencySubPageTopBar(title = "Withdrawal", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (agency != null) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = AgencyColors.RoyalGold)
                                Text("Available Agency USD Balance", color = AgencyColors.TextMuted, style = MaterialTheme.typography.labelLarge)
                            }
                            Text(
                                text = formatUsdCents(agency.availableBalanceUsdCents),
                                style = MaterialTheme.typography.headlineMedium,
                                color = AgencyColors.RoyalGold,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.testTag("agency_available_usd_text")
                            )
                            Text(
                                text = "Minimum payout: ${formatUsdCents(minCents)} • Admin verified settlement",
                                style = MaterialTheme.typography.labelSmall,
                                color = AgencyColors.CyanAccent
                            )
                        }
                    }
                }
            }

            if (agency != null && isOwner) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Request USD Withdrawal", style = MaterialTheme.typography.titleMedium, color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = amountUsdInput,
                                onValueChange = {
                                    amountUsdInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(10)
                                    validationError = null
                                },
                                label = { Text("Amount (USD)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                colors = partyFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("agency_withdrawal_amount_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf("USDT", "Bank", "bKash", "Nagad").forEach { method ->
                                    FilterChip(
                                        selected = payoutMethod == method,
                                        onClick = { payoutMethod = method },
                                        label = { Text(method) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = AgencyColors.RoyalGold,
                                            selectedLabelColor = AgencyColors.PureBlack
                                        )
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = destination,
                                onValueChange = {
                                    destination = it.take(120)
                                    validationError = null
                                },
                                label = { Text("$payoutMethod Address / Account") },
                                singleLine = true,
                                colors = partyFieldColors(),
                                modifier = Modifier.fillMaxWidth().testTag("agency_withdrawal_dest_input")
                            )
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it.take(140) },
                                label = { Text("Note (Optional)") },
                                singleLine = true,
                                colors = partyFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (validationError != null) {
                                Text(validationError!!, color = AgencyColors.CrimsonAlert, style = MaterialTheme.typography.labelMedium)
                            }
                            Button(
                                onClick = {
                                    val parsedDollars = amountUsdInput.toDoubleOrNull()
                                    val cents = parsedDollars?.let { (it * 100.0).roundToLong() } ?: 0L
                                    when {
                                        cents < minCents -> validationError = "Minimum withdrawal is ${formatUsdCents(minCents)}."
                                        cents > agency.availableBalanceUsdCents -> validationError = "Insufficient agency USD balance."
                                        destination.isBlank() -> validationError = "Please enter your $payoutMethod destination."
                                        else -> {
                                            validationError = null
                                            onSubmitOwnerWithdrawal(agency, cents, payoutMethod, destination.trim(), note.trim())
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AgencyColors.RoyalGold, contentColor = AgencyColors.PureBlack),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("agency_submit_withdrawal_button")
                            ) {
                                Text("Submit Withdrawal Request", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Text("Withdrawal History (${withdrawals.size})", style = MaterialTheme.typography.titleMedium, color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold)
            }
            if (withdrawals.isEmpty()) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No withdrawal requests recorded.", color = AgencyColors.TextMuted, modifier = Modifier.padding(16.dp))
                    }
                }
            } else {
                items(withdrawals, key = { it.id }) { req ->
                    val statusColor = when (req.status) {
                        "approved" -> AgencyColors.EmeraldOnline
                        "rejected" -> AgencyColors.CrimsonAlert
                        else -> AgencyColors.RoyalGold
                    }
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${formatUsdCents(req.amountUsdCents)} via ${req.payoutMethod}", color = AgencyColors.TextPrimary, fontWeight = FontWeight.Bold)
                                Text("${req.requesterName} • ${req.payoutDestination}", style = MaterialTheme.typography.labelSmall, color = AgencyColors.TextMuted)
                            }
                            AgencyStatusPill(req.status, statusColor)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgencyEarningsPage(
    agency: Agency?,
    earnings: List<AgencyEarningsRecord>,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AgencySubPageTopBar(title = "Agency Earnings", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (agency != null) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = AgencyColors.RoyalGold)
                                Text("Total Lifetime Agency Commission", color = AgencyColors.TextMuted, style = MaterialTheme.typography.labelLarge)
                            }
                            Text(
                                text = formatUsdCents(agency.totalCommissionEarnedUsdCents),
                                style = MaterialTheme.typography.headlineMedium,
                                color = AgencyColors.RoyalGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Available: ${formatUsdCents(agency.availableBalanceUsdCents)} • Monthly Glory: ${agency.monthlyGlory}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AgencyColors.CyanAccent
                            )
                        }
                    }
                }
            }
            item {
                Text("Earnings Ledger (${earnings.size})", style = MaterialTheme.typography.titleMedium, color = AgencyColors.RoyalGold, fontWeight = FontWeight.Bold)
            }
            if (earnings.isEmpty()) {
                item {
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No agency commission entries recorded yet.", color = AgencyColors.TextMuted, modifier = Modifier.padding(16.dp))
                    }
                }
            } else {
                items(earnings, key = { it.id }) { rec ->
                    AgencyGoldenCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${rec.sourceHostName} (ID: ${rec.sourceHostPartyId})", color = AgencyColors.TextPrimary, fontWeight = FontWeight.Bold)
                                Text("${rec.periodLabel} • ${rec.commissionPctApplied}% Commission", style = MaterialTheme.typography.labelSmall, color = AgencyColors.TextMuted)
                            }
                            Text(
                                text = "+${formatUsdCents(rec.amountUsdCents)}",
                                color = AgencyColors.EmeraldOnline,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}
