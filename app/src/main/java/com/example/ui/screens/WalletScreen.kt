package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppConfig
import com.example.data.model.CountryCurrencyInfo
import com.example.data.model.CountryOption
import com.example.data.model.DiamondPackage
import com.example.data.model.DiamondTransaction
import com.example.data.model.DiamondTransactionStatus
import com.example.data.model.DiamondTransactionType
import com.example.data.model.GlobalCountryCatalog
import com.example.data.model.OfflineSeller
import com.example.data.model.PartyStayCatalogDefaults
import com.example.data.model.RechargePaymentMethod
import com.example.data.model.UserAccount
import com.example.data.model.UserPublicProfile
import com.example.data.model.WalletRequest
import com.example.data.model.WalletTransaction
import com.example.ui.components.CountryFlagGraphic
import com.example.ui.components.GlassCard
import com.example.ui.components.PartyStayBackdrop
import com.example.ui.components.SafeImeCleanup
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepBlueBg
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalVelvet
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val WalletCardSurface = Color(0xFF10182B)
private val WalletCardInner = Color(0xFF0B1222)
private val WalletGoldSoft = Color(0xFF2B2214)
private val AllCountriesOption = CountryOption(
    name = "All Countries",
    code = "ALL",
    flag = "🌐",
    isoCode = "ALL"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WalletScreen(
    account: UserAccount,
    currentProfile: UserPublicProfile,
    allProfiles: List<UserPublicProfile>,
    diamondPackages: List<DiamondPackage>,
    offlineSellers: List<OfflineSeller>,
    diamondTransactions: List<DiamondTransaction>,
    legacyTransactions: List<WalletTransaction>,
    walletRequests: List<WalletRequest>,
    appConfig: AppConfig,
    latestCreatedTx: DiamondTransaction? = null,
    onDismissLatestCreatedTx: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    onCreateOnlineRecharge: (DiamondPackage, RechargePaymentMethod, String, String) -> Unit = { _, _, _, _ -> },
    onCreateOfflinePurchaseRequest: (OfflineSeller, Long, DiamondPackage?, String, String) -> Unit = { _, _, _, _, _ -> },
    onUpdatePendingReference: (txId: String, referenceNote: String) -> Unit = { _, _ -> },
    onCancelPendingOrder: (txId: String) -> Unit = {},
    onOpenChatWithSeller: (OfflineSeller) -> Unit = {},
    onExchangeToSelf: (usdCents: Long) -> Unit,
    onTransferDiamonds: (diamonds: Long, recipient: UserPublicProfile) -> Unit,
    onSubmitRequest: (type: String, amount: Long, note: String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val activePackages = remember(diamondPackages) {
        diamondPackages.filter { it.active }.sortedBy { it.sortOrder }
            .ifEmpty { PartyStayCatalogDefaults.defaultDiamondPackages }
    }

    var selectedMainTab by remember { mutableIntStateOf(0) } // 0 = Online Recharge (default), 1 = Offline Sellers
    var selectedPackageId by remember(activePackages) {
        mutableStateOf(activePackages.firstOrNull()?.id ?: "pkg_10k")
    }
    val selectedPackage = remember(activePackages, selectedPackageId) {
        activePackages.firstOrNull { it.id == selectedPackageId } ?: activePackages.first()
    }
    val detectedUserCountry = remember(account.countryName, account.countryCode, currentProfile.countryName, currentProfile.countryCode, currentProfile.countryFlag) {
        GlobalCountryCatalog.detectCountry(
            countryName = currentProfile.countryName.ifBlank { account.countryName },
            countryCode = currentProfile.countryCode.ifBlank { account.countryCode },
            countryFlag = currentProfile.countryFlag
        )
    }
    var onlineRechargeCountry by remember(detectedUserCountry.isoCode) { mutableStateOf(detectedUserCountry) }
    var showOnlineCurrencyPicker by remember { mutableStateOf(false) }

    var selectedMethod by remember(detectedUserCountry.isoCode) {
        mutableStateOf(
            if (detectedUserCountry.isoCode.equals("BD", ignoreCase = true)) {
                RechargePaymentMethod.BKASH
            } else {
                RechargePaymentMethod.CARD
            }
        )
    }

    val activeCurrency: CountryCurrencyInfo = remember(selectedMethod, onlineRechargeCountry, appConfig.bdtPerUsdCents) {
        when (selectedMethod) {
            RechargePaymentMethod.BKASH,
            RechargePaymentMethod.NAGAD,
            RechargePaymentMethod.ROCKET -> CountryCurrencyInfo(
                currencyCode = "BDT",
                symbol = "BDT ",
                unitsPerUsd = (appConfig.bdtPerUsdCents.coerceAtLeast(100L)) / 100.0,
                wholeUnitsOnly = true
            )
            RechargePaymentMethod.USDT -> CountryCurrencyInfo(
                currencyCode = "USDT",
                symbol = "",
                unitsPerUsd = 1.0,
                wholeUnitsOnly = false
            )
            RechargePaymentMethod.CARD -> GlobalCountryCatalog.currencyForCountry(
                country = onlineRechargeCountry,
                bdtPerUsdCents = appConfig.bdtPerUsdCents
            )
        }
    }

    // Offline Sellers Country Filter (defaults to user's country or ALL)
    val initialCountry = remember(detectedUserCountry) {
        if (detectedUserCountry.isoCode == "ALL" || detectedUserCountry.name.isBlank()) AllCountriesOption else detectedUserCountry
    }
    var selectedSellerCountry by remember { mutableStateOf(initialCountry) }
    var showCountryPicker by remember { mutableStateOf(false) }

    // Transaction history filter
    var txFilterType by remember { mutableStateOf("ALL") }

    // Earnings Exchange & P2P Transfer panel (Diamonds-only)
    var showEarningsSection by remember { mutableStateOf(false) }
    var exchangeModeIndex by remember { mutableIntStateOf(0) } // 0 = To myself, 1 = To others
    var usdInput by remember { mutableStateOf("1.00") }
    var targetPartyId by remember { mutableStateOf("") }
    var transferDiamondsInput by remember { mutableStateOf("100") }
    var confirmedRecipient by remember { mutableStateOf<UserPublicProfile?>(null) }
    var lookupError by remember { mutableStateOf<String?>(null) }
    var showTipsConfirmDialog by remember { mutableStateOf(false) }
    var showRequestDialog by remember { mutableStateOf(false) }

    val rate = appConfig.diamondRatePerUsd.coerceAtLeast(100)
    val usdCents = remember(usdInput) {
        val parsed = usdInput.toDoubleOrNull() ?: 0.0
        (parsed * 100.0).toLong().coerceAtLeast(0L)
    }
    val selfDiamondsPreview = (usdCents * rate) / 100L
    val transferDiamondsLong = transferDiamondsInput.toLongOrNull() ?: 0L

    // Approved & active sellers filtered by selected country
    val visibleSellers = remember(offlineSellers, selectedSellerCountry) {
        offlineSellers
            .filter { it.active && it.approvalStatus.equals("approved", ignoreCase = true) }
            .filter { seller ->
                val filterIso = selectedSellerCountry.isoCode.ifBlank { selectedSellerCountry.code }
                if (filterIso == "ALL") {
                    true
                } else {
                    seller.countryCode.equals(filterIso, ignoreCase = true) ||
                        seller.countryName.equals(selectedSellerCountry.name, ignoreCase = true)
                }
            }
            .sortedWith(compareByDescending<OfflineSeller> { it.online }.thenByDescending { it.verified }.thenBy { it.createdAtMillis })
    }
    val onlineSellerCount = remember(visibleSellers) { visibleSellers.count { it.online } }

    val filteredTransactions = remember(diamondTransactions, txFilterType) {
        if (txFilterType == "ALL") diamondTransactions
        else diamondTransactions.filter { it.txType == txFilterType }
    }

    SafeImeCleanup()

    PartyStayBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 640.dp
            val packageColumns = if (maxWidth >= 330.dp) 3 else 2

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 880.dp)
                    .align(Alignment.TopCenter)
                    .testTag("wallet_lazy_list"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header: Wallet [Official] + Subtitle + Close X
                item {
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
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(WalletGoldSoft)
                                    .border(1.2.dp, GoldPrimary.copy(alpha = 0.7f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountBalanceWallet,
                                    contentDescription = "Wallet",
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Wallet",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = WalletGoldSoft,
                                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.75f))
                                    ) {
                                        Text(
                                            text = "Official",
                                            color = GoldBright,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Diamond Recharge & Official Offline Sellers",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (onBack != null) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("wallet_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close Wallet",
                                    tint = TextSecondary
                                )
                            }
                        }
                    }
                }

                // MY DIAMONDS Card (Matches Reference Image 1 & 2)
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = WalletCardSurface,
                        border = BorderStroke(1.2.dp, GoldBorder.copy(alpha = 0.75f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF18151B), WalletCardSurface, Color(0xFF131B2E))
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(WalletGoldSoft)
                                        .border(1.dp, GoldPrimary.copy(alpha = 0.65f), RoundedCornerShape(13.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Diamond,
                                        contentDescription = "Diamonds",
                                        tint = GoldBright,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "MY DIAMONDS",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    )
                                    Text(
                                        text = formatNumber(account.diamonds),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = GoldBright,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.testTag("wallet_my_diamonds_balance")
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = WalletGoldSoft,
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.65f)),
                                modifier = Modifier.testTag("wallet_available_diamonds_badge")
                            ) {
                                Text(
                                    text = "Available Diamonds",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // 2-Tab Pill Switcher: Online Recharge (Default) | Offline Sellers
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = WalletCardSurface,
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                Triple(0, "Online Recharge", Icons.Filled.CreditCard),
                                Triple(1, "Offline Sellers", Icons.Filled.Public)
                            ).forEach { (idx, label, icon) ->
                                val selected = selectedMainTab == idx
                                Surface(
                                    shape = RoundedCornerShape(13.dp),
                                    color = if (selected) GoldPrimary else Color.Transparent,
                                    border = if (selected) BorderStroke(1.dp, GoldBright) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .clickable { selectedMainTab = idx }
                                        .testTag(if (idx == 0) "wallet_tab_online" else "wallet_tab_offline")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (selected) DeepNavyBg else TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) DeepNavyBg else TextSecondary,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (selectedMainTab == 0) {
                    // ==================== TAB 1: ONLINE RECHARGE ====================
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "SELECT DIAMOND PACKAGE",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = WalletCardSurface,
                                    border = BorderStroke(1.dp, CyanDiamond.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { showOnlineCurrencyPicker = true }
                                        .testTag("wallet_online_currency_pill")
                                ) {
                                    val pillFlag = when (selectedMethod) {
                                        RechargePaymentMethod.BKASH,
                                        RechargePaymentMethod.NAGAD,
                                        RechargePaymentMethod.ROCKET -> "🇧🇩"
                                        RechargePaymentMethod.USDT -> "🪙"
                                        RechargePaymentMethod.CARD -> onlineRechargeCountry.flag
                                    }
                                    Text(
                                        text = "$pillFlag ${activeCurrency.currencyCode} ▾",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CyanDiamond,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Instant",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 6 Diamond Packages Grid (10K .. 5M)
                    val packageRows = activePackages.chunked(packageColumns)
                    items(packageRows) { rowPackages ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPackages.forEach { pkg ->
                                val isSelected = pkg.id == selectedPackage.id
                                val usdCentsPkg = appConfig.bdtToUsdCents(pkg.bdtPrice)
                                val primaryPrice = GlobalCountryCatalog.formatLocalPrice(
                                    usdCents = usdCentsPkg,
                                    currency = activeCurrency,
                                    bdtPriceOverride = pkg.bdtPrice
                                )
                                val secondaryPrice = if (activeCurrency.currencyCode == "USD") {
                                    "${onlineRechargeCountry.flag} ${onlineRechargeCountry.isoCode}"
                                } else {
                                    formatUsdCents(usdCentsPkg)
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    DiamondPackageCard(
                                        pkg = pkg,
                                        primaryPriceLabel = primaryPrice,
                                        secondaryPriceLabel = secondaryPrice,
                                        selected = isSelected,
                                        onClick = { selectedPackageId = pkg.id }
                                    )
                                }
                            }
                            repeat((packageColumns - rowPackages.size).coerceAtLeast(0)) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    // PAYMENT METHOD Section
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PAYMENT METHOD",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp
                            )
                            Text(
                                text = when (selectedMethod) {
                                    RechargePaymentMethod.BKASH,
                                    RechargePaymentMethod.NAGAD,
                                    RechargePaymentMethod.ROCKET -> "Currency: BDT (Bangladesh)"
                                    RechargePaymentMethod.USDT -> "Currency: USDT (USD)"
                                    RechargePaymentMethod.CARD -> "Currency: ${activeCurrency.currencyCode} (${onlineRechargeCountry.name})"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanDiamond,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("wallet_active_currency_label")
                            )
                        }
                    }

                    item {
                        val methods = RechargePaymentMethod.ONLINE_DISPLAY_METHODS
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            methods.forEach { method ->
                                Box(modifier = Modifier.weight(1f)) {
                                    PaymentMethodCard(
                                        method = method,
                                        selected = selectedMethod == method,
                                        onClick = { selectedMethod = method }
                                    )
                                }
                            }
                        }
                    }

                    // Order Summary Card
                    item {
                        val pkgUsdCents = appConfig.bdtToUsdCents(selectedPackage.bdtPrice)
                        val totalDiamonds = selectedPackage.diamondsAmount + selectedPackage.bonusDiamonds
                        val displayPrice = GlobalCountryCatalog.formatLocalPrice(
                            usdCents = pkgUsdCents,
                            currency = activeCurrency,
                            bdtPriceOverride = selectedPackage.bdtPrice
                        )
                        val priceWithUsd = if (activeCurrency.currencyCode == "USD") {
                            displayPrice
                        } else {
                            "$displayPrice (${formatUsdCents(pkgUsdCents)})"
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = WalletCardSurface,
                            border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wallet_order_summary")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text(
                                    text = "RECHARGE SUMMARY",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                SummaryRow("Selected Package", "${selectedPackage.shortLabel} Diamonds (${formatNumber(selectedPackage.diamondsAmount)})")
                                SummaryRow("Package Price", priceWithUsd)
                                SummaryRow(
                                    "Bonus Diamonds",
                                    if (selectedPackage.bonusDiamonds > 0L) "+${formatNumber(selectedPackage.bonusDiamonds)} Diamonds" else "0 Diamonds",
                                    valueColor = if (selectedPackage.bonusDiamonds > 0L) EmeraldLive else TextSecondary
                                )
                                SummaryRow(
                                    "Total Diamonds to Receive",
                                    "${formatNumber(totalDiamonds)} Diamonds",
                                    valueColor = GoldBright,
                                    bold = true
                                )
                                SummaryRow("Payment Method", "${selectedMethod.label} (${activeCurrency.currencyCode})")
                                HorizontalDivider(color = GlassBorder)
                                SummaryRow(
                                    "Final Amount",
                                    priceWithUsd,
                                    valueColor = TextPrimary,
                                    bold = true
                                )
                            }
                        }
                    }

                    // Primary Gold CTA Button: RECHARGE DIAMONDS
                    item {
                        val pkgUsdCents = appConfig.bdtToUsdCents(selectedPackage.bdtPrice)
                        val ctaPrice = GlobalCountryCatalog.formatLocalPrice(
                            usdCents = pkgUsdCents,
                            currency = activeCurrency,
                            bdtPriceOverride = selectedPackage.bdtPrice
                        )
                        val ctaLabel = if (activeCurrency.currencyCode == "USD") {
                            "RECHARGE DIAMONDS • $ctaPrice"
                        } else {
                            "RECHARGE DIAMONDS • $ctaPrice (${formatUsdCents(pkgUsdCents)})"
                        }
                        Button(
                            onClick = {
                                val idemKey = "on_${selectedPackage.id}_${selectedMethod.id}_${UUID.randomUUID().toString().take(8)}"
                                onCreateOnlineRecharge(selectedPackage, selectedMethod, "", idemKey)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = DeepNavyBg
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("wallet_recharge_button")
                        ) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = ctaLabel,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Diamond Transaction History
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wallet_tx_history_section"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.History, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Diamond Transaction History (${diamondTransactions.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GoldPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    item {
                        val filterOptions = listOf(
                            "ALL" to "All",
                            DiamondTransactionType.ONLINE_RECHARGE to "Online Recharge",
                            DiamondTransactionType.OFFLINE_SELLER_PURCHASE to "Offline Seller",
                            DiamondTransactionType.ADMIN_CREDIT to "Admin Credit",
                            DiamondTransactionType.ADMIN_DEDUCTION to "Admin Deduction",
                            DiamondTransactionType.REFUND to "Refund"
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            filterOptions.forEach { (key, label) ->
                                FilterChip(
                                    selected = txFilterType == key,
                                    onClick = { txFilterType = key },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = GoldPrimary,
                                        selectedLabelColor = DeepNavyBg,
                                        containerColor = WalletCardSurface,
                                        labelColor = TextSecondary
                                    )
                                )
                            }
                        }
                    }

                    if (filteredTransactions.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = WalletCardSurface,
                                border = BorderStroke(1.dp, GlassBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "No Diamond transactions recorded yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(filteredTransactions, key = { it.id }) { tx ->
                            DiamondTransactionRowCard(
                                tx = tx,
                                onCancelPending = { onCancelPendingOrder(tx.id) }
                            )
                        }
                    }

                    // Earnings USD -> Diamonds Exchange & P2P Diamond Transfer (preserved, Diamonds-only)
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = WalletCardSurface,
                            border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { showEarningsSection = !showEarningsSection }
                                        .testTag("wallet_earnings_toggle"),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Gift Earnings & Diamond Transfer",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = GoldBright,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Earnings: ${formatUsdCents(account.earningsUsdCents)} • Exchange to Diamonds or transfer to friends",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                    Icon(
                                        imageVector = if (showEarningsSection) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = "Toggle Gift Earnings",
                                        tint = GoldPrimary
                                    )
                                }

                                AnimatedVisibility(visible = showEarningsSection) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf("To myself", "To others").forEachIndexed { idx, lbl ->
                                                val sel = exchangeModeIndex == idx
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = if (sel) GoldPrimary else WalletCardInner,
                                                    border = BorderStroke(1.dp, if (sel) GoldBright else GlassBorder),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(44.dp)
                                                        .clip(RoundedCornerShape(50))
                                                        .clickable { exchangeModeIndex = idx }
                                                        .testTag("wallet_mode_$idx")
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = lbl,
                                                            color = if (sel) DeepNavyBg else TextSecondary,
                                                            fontWeight = FontWeight.Bold,
                                                            style = MaterialTheme.typography.labelMedium
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (exchangeModeIndex == 0) {
                                            OutlinedTextField(
                                                value = usdInput,
                                                onValueChange = { usdInput = it.filter { c -> c.isDigit() || c == '.' } },
                                                label = { Text("USD Amount to Exchange") },
                                                leadingIcon = { Icon(Icons.Filled.AttachMoney, contentDescription = null, tint = EmeraldLive) },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth().testTag("wallet_usd_input"),
                                                colors = partyFieldColors()
                                            )
                                            Text(
                                                text = "Can be exchanged for ${formatNumber(selfDiamondsPreview)} Diamonds ($1 = $rate Diamonds)",
                                                color = GoldBright,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                            Button(
                                                onClick = { showTipsConfirmDialog = true },
                                                enabled = usdCents in 100..account.earningsUsdCents && selfDiamondsPreview > 0,
                                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("wallet_exchange_button")
                                            ) {
                                                Text("Exchange for Diamonds", fontWeight = FontWeight.Bold)
                                            }
                                        } else {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                OutlinedTextField(
                                                    value = targetPartyId,
                                                    onValueChange = { targetPartyId = it.trim(); confirmedRecipient = null; lookupError = null },
                                                    label = { Text("Recipient Party ID") },
                                                    singleLine = true,
                                                    modifier = Modifier.weight(1f).testTag("wallet_recipient_id_input"),
                                                    colors = partyFieldColors()
                                                )
                                                Button(
                                                    onClick = {
                                                        val match = allProfiles.firstOrNull {
                                                            it.partyId.equals(targetPartyId, ignoreCase = true) && it.userId != currentProfile.userId
                                                        }
                                                        if (match != null) {
                                                            confirmedRecipient = match
                                                            lookupError = null
                                                        } else {
                                                            confirmedRecipient = null
                                                            lookupError = "No user found with Party ID \"$targetPartyId\""
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                                                    modifier = Modifier.height(54.dp).testTag("wallet_lookup_user_button")
                                                ) { Text("Verify") }
                                            }
                                            if (confirmedRecipient != null) {
                                                Text(
                                                    text = "Verified: ${confirmedRecipient!!.countryFlag} ${confirmedRecipient!!.nickname} (ID: ${confirmedRecipient!!.partyId})",
                                                    color = EmeraldLive,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            } else if (lookupError != null) {
                                                Text(lookupError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                            }
                                            OutlinedTextField(
                                                value = transferDiamondsInput,
                                                onValueChange = { transferDiamondsInput = it.filter(Char::isDigit) },
                                                label = { Text("Diamonds to Send") },
                                                leadingIcon = { Icon(Icons.Filled.Diamond, contentDescription = null, tint = CyanDiamond) },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth().testTag("wallet_transfer_amount_input"),
                                                colors = partyFieldColors()
                                            )
                                            Button(
                                                onClick = { showTipsConfirmDialog = true },
                                                enabled = confirmedRecipient != null && transferDiamondsLong in 1..account.diamonds,
                                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("wallet_transfer_button")
                                            ) {
                                                Icon(Icons.Filled.SwapHoriz, contentDescription = null)
                                                Spacer(Modifier.width(6.dp))
                                                Text("Transfer Diamonds", fontWeight = FontWeight.Bold)
                                            }
                                        }

                                        OutlinedButton(
                                            onClick = { showRequestDialog = true },
                                            border = BorderStroke(1.dp, CyanDiamond),
                                            modifier = Modifier.fillMaxWidth().testTag("wallet_request_topup_button")
                                        ) {
                                            Text("Request Diamond Top-Up / Payout (Admin Approval)", color = CyanDiamond)
                                        }

                                        if (walletRequests.isNotEmpty()) {
                                            walletRequests.forEach { req ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(WalletCardInner)
                                                        .padding(10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "${if (req.requestType == "payout_usd") "USD Payout" else "Diamond Request"} • ${req.amount}",
                                                            color = TextPrimary,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(req.referenceNote.ifBlank { "Awaiting review" }, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                                    }
                                                    StatusPill(req.status.replaceFirstChar { it.uppercase() })
                                                }
                                            }
                                        }
                                        if (legacyTransactions.isNotEmpty()) {
                                            Text("Recent Activity (${legacyTransactions.size})", style = MaterialTheme.typography.labelMedium, color = GoldPrimary)
                                            legacyTransactions.take(5).forEach { ltx ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(WalletCardInner)
                                                        .padding(10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(ltx.note.ifBlank { ltx.type }, color = TextSecondary, style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                                                    Text("${ltx.amount} Diamonds", color = CyanDiamond, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // ==================== TAB 2: OFFLINE SELLERS ====================
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Public,
                                    contentDescription = null,
                                    tint = CyanDiamond,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "OFFLINE SELLERS (${selectedSellerCountry.name.uppercase()})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (selectedSellerCountry.isoCode != "ALL") {
                                    CountryFlagGraphic(
                                        countryName = selectedSellerCountry.name,
                                        fallbackEmoji = selectedSellerCountry.flag,
                                        isoCode = selectedSellerCountry.isoCode,
                                        modifier = Modifier.size(width = 24.dp, height = 16.dp)
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = EmeraldLive.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.6f)),
                                    modifier = Modifier.testTag("offline_online_count_badge")
                                ) {
                                    Text(
                                        text = "$onlineSellerCount Online",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldLive,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = WalletCardSurface,
                                    border = BorderStroke(1.dp, CyanDiamond.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { showCountryPicker = true }
                                        .testTag("offline_country_filter_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Filled.FilterList, contentDescription = "Filter Country", tint = CyanDiamond, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = selectedSellerCountry.isoCode.ifBlank { selectedSellerCountry.code },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanDiamond,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Verified Offline Sellers Banner (Matches Reference Image 2)
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF0C2229),
                            border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(CyanDiamond.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = "Verified Offline Sellers",
                                        tint = Color(0xFF38BDF8),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Verified Offline Sellers",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Contact our verified sellers through WhatsApp or in-app chat to purchase Diamonds safely.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    if (visibleSellers.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = WalletCardSurface,
                                border = BorderStroke(1.dp, GlassBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "No verified sellers listed in ${selectedSellerCountry.name}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    OutlinedButton(onClick = { selectedSellerCountry = AllCountriesOption }) {
                                        Text("Show All Countries", color = GoldPrimary)
                                    }
                                }
                            }
                        }
                    } else if (isWide) {
                        val rows = visibleSellers.chunked(2)
                        items(rows) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { seller ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        OfflineSellerCard(
                                            seller = seller,
                                            onCopyId = {
                                                clipboard.setText(AnnotatedString(seller.sellerCode))
                                                Toast.makeText(context, "Copied ID: ${seller.sellerCode}", Toast.LENGTH_SHORT).show()
                                            },
                                            onWhatsAppClick = { openSellerWhatsApp(context, seller) },
                                            onChatClick = { onOpenChatWithSeller(seller) }
                                        )
                                    }
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    } else {
                        items(visibleSellers, key = { it.id }) { seller ->
                            OfflineSellerCard(
                                seller = seller,
                                onCopyId = {
                                    clipboard.setText(AnnotatedString(seller.sellerCode))
                                    Toast.makeText(context, "Copied ID: ${seller.sellerCode}", Toast.LENGTH_SHORT).show()
                                },
                                onWhatsAppClick = { openSellerWhatsApp(context, seller) },
                                onChatClick = { onOpenChatWithSeller(seller) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Gateway / Verification Order Dialog (never auto-credits client-side)
    if (latestCreatedTx != null) {
        val currentTx = diamondTransactions.firstOrNull { it.id == latestCreatedTx.id } ?: latestCreatedTx
        var trxRefInput by remember(currentTx.id) { mutableStateOf(currentTx.referenceNote) }
        AlertDialog(
            onDismissRequest = onDismissLatestCreatedTx,
            containerColor = RoyalVelvet,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Diamond, contentDescription = null, tint = GoldBright)
                    Text(
                        text = if (currentTx.txType == DiamondTransactionType.OFFLINE_SELLER_PURCHASE) {
                            "Offline Diamond Purchase"
                        } else {
                            "Payment Verification"
                        },
                        color = GoldPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                SafeImeCleanup()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(currentTx.status)
                    Text("Order ID: ${currentTx.id}", color = CyanDiamond, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Text("Package: ${currentTx.packageLabel}", color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                    Text("Diamonds: ${formatNumber(currentTx.diamondAmount)} + Bonus ${formatNumber(currentTx.bonusDiamonds)} = ${formatNumber(currentTx.totalDiamonds)} Diamonds", color = GoldBright, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text("Method: ${currentTx.paymentMethod}", color = TextSecondary, style = MaterialTheme.typography.labelMedium)
                    if (currentTx.bdtAmount > 0L) {
                        Text(
                            text = "Amount Due: BDT ${formatNumber(currentTx.bdtAmount)} (${formatUsdCents(currentTx.usdAmountCents)})",
                            color = TextPrimary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WalletCardInner,
                        border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = if (currentTx.credited && currentTx.status == DiamondTransactionStatus.SUCCESSFUL) {
                                "Verified and credited to your Diamond balance."
                            } else {
                                "Diamonds are credited ONLY after payment gateway / Admin verification confirms this order."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    if (!currentTx.credited && currentTx.status == DiamondTransactionStatus.PENDING) {
                        OutlinedTextField(
                            value = trxRefInput,
                            onValueChange = { trxRefInput = it.take(160) },
                            label = { Text("Payment TrxID / Reference Note") },
                            singleLine = true,
                            colors = partyFieldColors(),
                            modifier = Modifier.fillMaxWidth().testTag("wallet_pending_ref_input")
                        )
                    }
                }
            },
            confirmButton = {
                if (!currentTx.credited && currentTx.status == DiamondTransactionStatus.PENDING) {
                    Button(
                        onClick = {
                            if (trxRefInput.isNotBlank()) {
                                onUpdatePendingReference(currentTx.id, trxRefInput)
                            }
                            onDismissLatestCreatedTx()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                        modifier = Modifier.testTag("wallet_submit_payment_ref_button")
                    ) { Text(if (trxRefInput.isNotBlank()) "Submit Reference" else "Done", fontWeight = FontWeight.Bold) }
                } else {
                    Button(onClick = onDismissLatestCreatedTx) { Text("Close") }
                }
            },
            dismissButton = {
                if (!currentTx.credited && currentTx.status == DiamondTransactionStatus.PENDING) {
                    TextButton(
                        onClick = { onCancelPendingOrder(currentTx.id) },
                        modifier = Modifier.testTag("wallet_cancel_pending_button")
                    ) {
                        Text("Cancel Order", color = MagentaGlow)
                    }
                }
            }
        )
    }

    // Searchable Country Currency Picker Dialog for Online Recharge
    if (showOnlineCurrencyPicker) {
        var currencySearch by remember { mutableStateOf("") }
        val currencyCountries: List<CountryOption> = remember(currencySearch) {
            val q = currencySearch.trim()
            if (q.isEmpty()) GlobalCountryCatalog.allCountries
            else GlobalCountryCatalog.searchCountries(q)
        }
        AlertDialog(
            onDismissRequest = { showOnlineCurrencyPicker = false },
            containerColor = RoyalVelvet,
            title = { Text("Select Country & Currency", color = GoldPrimary, fontWeight = FontWeight.Bold) },
            text = {
                SafeImeCleanup()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = currencySearch,
                        onValueChange = { currencySearch = it },
                        label = { Text("Search country or ISO code") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CyanDiamond) },
                        singleLine = true,
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("online_currency_search_input")
                    )
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(currencyCountries, key = { it.isoCode }) { option ->
                            val cInfo = GlobalCountryCatalog.currencyForCountry(option, appConfig.bdtPerUsdCents)
                            val isSel = option.isoCode == onlineRechargeCountry.isoCode
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) GoldPrimary.copy(alpha = 0.22f) else WalletCardInner,
                                border = BorderStroke(1.dp, if (isSel) GoldPrimary else GlassBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onlineRechargeCountry = option
                                        if (!option.isoCode.equals("BD", ignoreCase = true) &&
                                            selectedMethod in setOf(
                                                RechargePaymentMethod.BKASH,
                                                RechargePaymentMethod.NAGAD,
                                                RechargePaymentMethod.ROCKET
                                            )
                                        ) {
                                            selectedMethod = RechargePaymentMethod.CARD
                                        }
                                        showOnlineCurrencyPicker = false
                                    }
                                    .testTag("online_currency_option_${option.isoCode}")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(option.flag, fontSize = 18.sp)
                                    Text(
                                        text = "${option.name} (${cInfo.currencyCode})",
                                        color = if (isSel) GoldBright else TextPrimary,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSel) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showOnlineCurrencyPicker = false }) { Text("Close", color = GoldPrimary) }
            }
        )
    }

    // Searchable Country Filter Dialog for Offline Sellers
    if (showCountryPicker) {
        var searchQuery by remember { mutableStateOf("") }
        val pickerCountries: List<CountryOption> = remember(searchQuery) {
            val allList = listOf(AllCountriesOption) + GlobalCountryCatalog.allCountries
            val q = searchQuery.trim()
            if (q.isEmpty()) {
                allList
            } else {
                allList.filter { option ->
                    option.name.contains(q, ignoreCase = true) ||
                        option.isoCode.contains(q, ignoreCase = true) ||
                        option.code.contains(q, ignoreCase = true)
                }
            }
        }
        AlertDialog(
            onDismissRequest = { showCountryPicker = false },
            containerColor = RoyalVelvet,
            title = { Text("Filter Offline Sellers by Country", color = GoldPrimary, fontWeight = FontWeight.Bold) },
            text = {
                SafeImeCleanup()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("Search country or ISO code") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = CyanDiamond) },
                        singleLine = true,
                        colors = partyFieldColors(),
                        modifier = Modifier.fillMaxWidth().testTag("offline_country_search_input")
                    )
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(pickerCountries, key = { it.isoCode.ifBlank { it.code } }) { option ->
                            val optionIso = option.isoCode.ifBlank { option.code }
                            val selectedIso = selectedSellerCountry.isoCode.ifBlank { selectedSellerCountry.code }
                            val isSel = optionIso == selectedIso
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) GoldPrimary.copy(alpha = 0.22f) else WalletCardInner,
                                border = BorderStroke(1.dp, if (isSel) GoldPrimary else GlassBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedSellerCountry = option
                                        showCountryPicker = false
                                    }
                                    .testTag("offline_country_option_$optionIso")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(option.flag, fontSize = 18.sp)
                                    Text(
                                        text = "${option.name} ($optionIso)",
                                        color = if (isSel) GoldBright else TextPrimary,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSel) {
                                        Icon(Icons.Filled.Check, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCountryPicker = false }) { Text("Close", color = GoldPrimary) }
            }
        )
    }

    // Tips Confirmation Dialog (Diamonds-only)
    if (showTipsConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showTipsConfirmDialog = false },
            containerColor = RoyalPurple,
            title = { Text("Confirm Diamond Action", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                if (exchangeModeIndex == 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Exchange to ID: ${currentProfile.partyId}", color = TextPrimary)
                        Text("Nickname: ${currentProfile.nickname}", color = TextPrimary)
                        Text("Amount: 💎 ${formatNumber(selfDiamondsPreview)} Diamonds", color = GoldBright, fontWeight = FontWeight.Bold)
                    }
                } else {
                    val rec = confirmedRecipient
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Transfer to ID: ${rec?.partyId ?: ""}", color = TextPrimary)
                        Text("Nickname: ${rec?.nickname ?: ""}", color = TextPrimary)
                        Text("Amount: 💎 ${formatNumber(transferDiamondsLong)} Diamonds", color = GoldBright, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showTipsConfirmDialog = false
                        if (exchangeModeIndex == 0) onExchangeToSelf(usdCents)
                        else confirmedRecipient?.let { onTransferDiamonds(transferDiamondsLong, it) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                    modifier = Modifier.testTag("wallet_tips_confirm_button")
                ) { Text("Confirm", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                Button(
                    onClick = { showTipsConfirmDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanDiamond, contentColor = DeepNavyBg)
                ) { Text("Cancel", fontWeight = FontWeight.Bold) }
            }
        )
    }

    if (showRequestDialog) {
        var reqType by remember { mutableStateOf("topup_diamonds") }
        var amountText by remember { mutableStateOf("1000") }
        var noteText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showRequestDialog = false },
            containerColor = RoyalVelvet,
            title = { Text("Submit Diamond / Payout Request", color = GoldPrimary) },
            text = {
                SafeImeCleanup()
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("topup_diamonds" to "Diamonds", "payout_usd" to "USD Payout").forEach { (k, lbl) ->
                            FilterChip(selected = reqType == k, onClick = { reqType = k }, label = { Text(lbl) })
                        }
                    }
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit) },
                        label = { Text(if (reqType == "payout_usd") "Amount (USD Cents)" else "Diamonds Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = partyFieldColors()
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it.take(160) },
                        label = { Text("Payment Reference / Note") },
                        colors = partyFieldColors()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountText.toLongOrNull() ?: 0L
                        if (amt > 0) {
                            onSubmitRequest(reqType, amt, noteText)
                            showRequestDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg)
                ) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { showRequestDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun DiamondPackageCard(
    pkg: DiamondPackage,
    primaryPriceLabel: String,
    secondaryPriceLabel: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) WalletGoldSoft else WalletCardSurface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) GoldPrimary else GlassBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 112.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("wallet_package_${pkg.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 10.dp)) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(GoldPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selected",
                        tint = DeepNavyBg,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Diamond,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = pkg.shortLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldBright,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
                Text(
                    text = primaryPriceLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = secondaryPriceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
                if (pkg.bonusDiamonds > 0L) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = EmeraldLive.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, EmeraldLive.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "+${formatNumber(pkg.bonusDiamonds)} Bonus Diamonds",
                            fontSize = 9.sp,
                            lineHeight = 11.sp,
                            color = EmeraldLive,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodCard(
    method: RechargePaymentMethod,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) WalletGoldSoft else WalletCardSurface,
        border = BorderStroke(
            width = if (selected) 1.8.dp else 1.dp,
            color = if (selected) GoldPrimary else GlassBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("wallet_payment_${method.id}")
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            PaymentMethodIcon(method = method, modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(5.dp))
            Text(
                text = method.label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) GoldBright else TextSecondary,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PaymentMethodIcon(method: RechargePaymentMethod, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (method) {
            RechargePaymentMethod.CARD -> {
                drawRoundRect(
                    color = Color(0xFF2563EB),
                    topLeft = Offset(w * 0.06f, h * 0.16f),
                    size = Size(w * 0.88f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
                )
                drawRect(
                    color = GoldBright,
                    topLeft = Offset(w * 0.06f, h * 0.34f),
                    size = Size(w * 0.88f, h * 0.14f)
                )
                drawCircle(color = Color(0xFFF97316), radius = w * 0.09f, center = Offset(w * 0.70f, h * 0.66f))
                drawCircle(color = GoldPrimary, radius = w * 0.09f, center = Offset(w * 0.79f, h * 0.66f))
            }
            RechargePaymentMethod.BKASH -> {
                drawRoundRect(
                    color = Color(0xFFE11D48),
                    topLeft = Offset(w * 0.08f, h * 0.16f),
                    size = Size(w * 0.84f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
                )
                drawRect(
                    color = Color(0xFFFDE047),
                    topLeft = Offset(w * 0.08f, h * 0.34f),
                    size = Size(w * 0.84f, h * 0.14f)
                )
            }
            RechargePaymentMethod.NAGAD -> {
                drawRoundRect(
                    color = Color(0xFFF97316),
                    topLeft = Offset(w * 0.22f, h * 0.08f),
                    size = Size(w * 0.56f, h * 0.84f),
                    cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                )
                drawRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(w * 0.28f, h * 0.2f),
                    size = Size(w * 0.44f, h * 0.54f)
                )
                drawCircle(color = GoldBright, radius = w * 0.07f, center = Offset(w * 0.5f, h * 0.82f))
            }
            RechargePaymentMethod.ROCKET -> {
                val rocket = Path().apply {
                    moveTo(w * 0.78f, h * 0.14f)
                    lineTo(w * 0.84f, h * 0.52f)
                    lineTo(w * 0.48f, h * 0.86f)
                    lineTo(w * 0.16f, h * 0.54f)
                    lineTo(w * 0.48f, h * 0.18f)
                    close()
                }
                drawPath(rocket, Color(0xFFEC4899))
                drawCircle(color = Color(0xFF38BDF8), radius = w * 0.12f, center = Offset(w * 0.56f, h * 0.44f))
            }
            RechargePaymentMethod.USDT -> {
                val diamond = Path().apply {
                    moveTo(w * 0.24f, h * 0.18f)
                    lineTo(w * 0.76f, h * 0.18f)
                    lineTo(w * 0.92f, h * 0.42f)
                    lineTo(w * 0.50f, h * 0.86f)
                    lineTo(w * 0.08f, h * 0.42f)
                    close()
                }
                drawPath(diamond, Color(0xFF22D3EE))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OfflineSellerCard(
    seller: OfflineSeller,
    onCopyId: () -> Unit,
    onWhatsAppClick: () -> Unit,
    onChatClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = WalletCardSurface,
        border = BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("seller_card_${seller.id}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Avatar with Gold Ring + Online/Offline Dot
                Box(modifier = Modifier.size(54.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .border(2.dp, GoldPrimary, CircleShape)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(RoyalVelvet)
                    ) {
                        if (seller.avatarUri.isNotBlank()) {
                            AsyncImage(
                                model = seller.avatarUri,
                                contentDescription = seller.fullName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        } else {
                            val resId = when (seller.avatarKey) {
                                "royal_castle" -> R.drawable.img_room_bg_royal_castle_1796668009142
                                "neon_lounge" -> R.drawable.img_room_bg_neon_lounge_1796668010653
                                else -> R.drawable.img_party_stay_fox_icon_1796667990725
                            }
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = seller.fullName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .align(Alignment.BottomEnd)
                            .clip(CircleShape)
                            .background(if (seller.online) EmeraldLive else Color(0xFF64748B))
                            .border(2.dp, WalletCardSurface, CircleShape)
                            .testTag("seller_status_dot_${seller.id}")
                    )
                }

                // Seller Info: Full Name, Country Flag & Name, Verified Shield, Badges, ID + Copy
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = seller.fullName,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        CountryFlagGraphic(
                            countryName = seller.countryName,
                            fallbackEmoji = seller.countryFlag,
                            isoCode = seller.countryCode,
                            modifier = Modifier.size(width = 20.dp, height = 14.dp)
                        )
                        if (seller.verified) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified Seller",
                                tint = CyanDiamond,
                                modifier = Modifier
                                    .size(16.dp)
                                    .testTag("seller_verified_badge_${seller.id}")
                            )
                        }
                    }

                    Text(
                        text = "${seller.countryFlag} ${seller.countryName} • ${if (seller.online) "Online" else "Offline"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (seller.online) EmeraldLive else TextSecondary
                    )

                    if (seller.badges.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            seller.badges.forEach { badge ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = WalletGoldSoft,
                                    border = BorderStroke(0.8.dp, GoldPrimary.copy(alpha = 0.65f))
                                ) {
                                    Text(
                                        text = badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = WalletGoldSoft.copy(alpha = 0.75f),
                            border = BorderStroke(0.8.dp, GoldBorder.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "ID: ${seller.sellerCode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = WalletCardInner,
                            border = BorderStroke(0.8.dp, GlassBorder),
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .clickable(onClick = onCopyId)
                                .testTag("seller_copy_id_${seller.id}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy Seller ID",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Action Buttons: WhatsApp + Gold Chat ONLY (Matches Reference Image 2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF16A34A),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .semantics { contentDescription = "WhatsApp ${seller.fullName}" }
                        .clickable(onClick = onWhatsAppClick)
                        .testTag("seller_whatsapp_${seller.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(22.dp)) {
                            val w = size.width
                            val h = size.height
                            drawCircle(
                                color = Color.White,
                                radius = w * 0.40f,
                                center = Offset(w * 0.52f, h * 0.48f),
                                style = Stroke(width = w * 0.11f)
                            )
                            val tail = Path().apply {
                                moveTo(w * 0.24f, h * 0.72f)
                                lineTo(w * 0.14f, h * 0.90f)
                                lineTo(w * 0.36f, h * 0.82f)
                                close()
                            }
                            drawPath(tail, Color.White)
                            val handset = Path().apply {
                                moveTo(w * 0.40f, h * 0.34f)
                                lineTo(w * 0.46f, h * 0.42f)
                                lineTo(w * 0.44f, h * 0.49f)
                                quadraticTo(w * 0.50f, h * 0.56f, w * 0.58f, h * 0.58f)
                                lineTo(w * 0.64f, h * 0.55f)
                                lineTo(w * 0.70f, h * 0.61f)
                            }
                            drawPath(
                                path = handset,
                                color = Color.White,
                                style = Stroke(
                                    width = w * 0.095f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }

                Button(
                    onClick = onChatClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = DeepNavyBg
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("seller_chat_${seller.id}")
                ) {
                    Icon(Icons.Filled.ChatBubble, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Chat", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun DiamondTransactionRowCard(
    tx: DiamondTransaction,
    onCancelPending: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = WalletCardSurface,
        border = BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wallet_tx_card_${tx.id}")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${tx.txType} • ${tx.paymentMethod}",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                StatusPill(tx.status)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val sign = if (tx.txType == DiamondTransactionType.ADMIN_DEDUCTION || tx.txType == DiamondTransactionType.REFUND) "-" else "+"
                Text(
                    text = "$sign${formatNumber(tx.diamondAmount)} Diamonds" +
                        if (tx.bonusDiamonds > 0L) " (+${formatNumber(tx.bonusDiamonds)} Bonus)" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (sign == "-") MagentaGlow else GoldBright,
                    fontWeight = FontWeight.ExtraBold
                )
                if (tx.bdtAmount > 0L) {
                    Text(
                        text = "BDT ${formatNumber(tx.bdtAmount)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanDiamond
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TX: ${tx.id} • ${formatTimestamp(tx.createdAtMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                if (!tx.credited && tx.status == DiamondTransactionStatus.PENDING) {
                    TextButton(
                        onClick = onCancelPending,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("Cancel", color = MagentaGlow, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            if (tx.referenceNote.isNotBlank()) {
                Text(
                    text = "Note: ${tx.referenceNote}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = valueColor,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold
        )
    }
}

@Composable
private fun StatusPill(status: String) {
    val (bg, fg) = when (status.lowercase()) {
        "successful", "approved" -> EmeraldLive.copy(alpha = 0.16f) to EmeraldLive
        "failed", "rejected" -> MagentaGlow.copy(alpha = 0.18f) to MagentaGlow
        "cancelled" -> Color(0xFF475569).copy(alpha = 0.35f) to TextSecondary
        else -> GoldPrimary.copy(alpha = 0.18f) to GoldBright
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(0.8.dp, fg.copy(alpha = 0.5f))
    ) {
        Text(
            text = status,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

private fun openSellerWhatsApp(context: android.content.Context, seller: OfflineSeller) {
    val digits = OfflineSeller.normalizeWhatsAppDigits(seller.whatsappNumber)
    if (digits.isBlank()) {
        Toast.makeText(context, "WhatsApp contact is unavailable for ${seller.fullName}", Toast.LENGTH_SHORT).show()
        return
    }
    val message = Uri.encode("Hello ${seller.fullName} (ID: ${seller.sellerCode}), I want to buy Party Stay Diamonds.")
    val uri = Uri.parse("https://wa.me/$digits?text=$message")
    val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "WhatsApp is not installed on this device.", Toast.LENGTH_SHORT).show()
    }
}

private fun formatNumber(value: Long): String =
    NumberFormat.getNumberInstance(Locale.US).format(value)

private fun formatUsdCents(cents: Long): String {
    val safe = cents.coerceAtLeast(0L)
    val dollars = safe / 100L
    val rem = safe % 100L
    return String.format(Locale.US, "$%d.%02d USD", dollars, rem)
}

private fun formatTimestamp(millis: Long): String {
    if (millis <= 0L) return "-"
    return SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date(millis))
}
