package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.InventoryItem
import com.example.data.model.StoreCatalogItem
import com.example.data.model.UserAccount
import com.example.ui.components.CatalogItemIcon
import com.example.ui.components.GlassCard
import com.example.ui.components.PartyStayBackdrop
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StoreAndVehicleScreen(
    account: UserAccount,
    catalog: List<StoreCatalogItem>,
    inventory: List<InventoryItem>,
    onBack: (() -> Unit)? = null,
    onPurchaseItem: (StoreCatalogItem) -> Unit,
    onEquipItem: (InventoryItem) -> Unit
) {
    val tabs = listOf("Gifts", "Vehicles", "VIP", "Decor", "Backpack")
    var selectedTab by remember { mutableIntStateOf(0) }
    var giftSubFilter by remember { mutableStateOf("All") }

    PartyStayBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                        }
                    }
                    Text("Glory Store & Garage", style = MaterialTheme.typography.headlineSmall, color = GoldPrimary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
                        Text("${account.coins}", color = GoldBright, style = MaterialTheme.typography.labelLarge)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Filled.Diamond, contentDescription = null, tint = CyanDiamond, modifier = Modifier.size(16.dp))
                        Text("${account.diamonds}", color = CyanDiamond, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            TabRow(selectedTabIndex = selectedTab, containerColor = Color.Transparent, contentColor = GoldPrimary) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        modifier = Modifier.testTag("store_tab_$idx"),
                        text = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            if (selectedTab == 0) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(listOf("All", "Hot", "Event", "National Flag", "Lucky")) { sub ->
                        FilterChip(
                            selected = giftSubFilter == sub,
                            onClick = { giftSubFilter = sub },
                            label = { Text(sub) }
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (selectedTab == 4) {
                    // Backpack
                    if (inventory.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Your Backpack is empty. Purchase gifts, vehicles, or VIP frames!", color = TextSecondary, modifier = Modifier.padding(18.dp))
                            }
                        }
                    } else {
                        items(inventory, key = { it.itemId }) { item ->
                            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = if (item.equipped) GoldBorder else GlassBorder) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        CatalogItemIcon(item.iconKey, Modifier.size(46.dp))
                                        Column {
                                            Text(item.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                            Text("${item.category.uppercase()} • Qty ${item.quantity}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        }
                                    }
                                    if (item.category in listOf("vehicle", "frame")) {
                                        Button(
                                            onClick = { onEquipItem(item) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (item.equipped) EmeraldLive else GoldPrimary,
                                                contentColor = DeepNavyBg
                                            )
                                        ) {
                                            Text(if (item.equipped) "Equipped" else "Equip", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val filtered = when (selectedTab) {
                        0 -> catalog.filter {
                            it.category == "gift" && (giftSubFilter == "All" || it.subCategory.equals(giftSubFilter, ignoreCase = true))
                        }
                        1 -> catalog.filter { it.category == "vehicle" }
                        2 -> catalog.filter { it.category == "vip" }
                        else -> catalog.filter { it.category in listOf("badge", "frame") }
                    }
                    items(filtered, key = { it.id }) { item ->
                        val owned = inventory.any { it.itemId == item.id }
                        GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = if (owned) GoldBorder else GlassBorder) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    CatalogItemIcon(item.iconKey, Modifier.size(48.dp))
                                    Column {
                                        Text(item.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                        Text("${item.subCategory} • ${item.rarity}", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                                        Spacer(Modifier.height(2.dp))
                                        val priceStr = if (item.priceCoins > 0) "${item.priceCoins} Coins" else "${item.priceDiamonds} Diamonds"
                                        Text(priceStr, style = MaterialTheme.typography.labelLarge, color = CyanDiamond)
                                    }
                                }
                                Button(
                                    onClick = { onPurchaseItem(item) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (item.priceCoins > 0) GoldPrimary else RoyalPurple,
                                        contentColor = if (item.priceCoins > 0) DeepNavyBg else TextPrimary
                                    ),
                                    modifier = Modifier.testTag("buy_item_${item.id}")
                                ) {
                                    Text(if (owned && item.category != "gift") "Owned" else "Buy", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
