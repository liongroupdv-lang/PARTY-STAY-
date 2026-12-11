package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.PartyStayCatalogDefaults
import com.example.data.model.WelcomeRewardClaimRecord
import com.example.data.model.WelcomeRewardProgress
import com.example.data.model.WelcomeRewardTier
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow
import com.example.ui.theme.NeonBlueGlow
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WelcomeRewardPopupDialog(
    progress: WelcomeRewardProgress,
    rewardsConfig: List<WelcomeRewardTier>,
    isClaiming: Boolean,
    recentClaim: WelcomeRewardClaimRecord?,
    onClaimClick: () -> Unit,
    onDismissRecentClaim: () -> Unit,
    onClose: () -> Unit
) {
    val tiers = if (rewardsConfig.size == 7) rewardsConfig.sortedBy { it.dayNumber }
    else PartyStayCatalogDefaults.defaultWelcomeRewards

    val nowMillis = System.currentTimeMillis()
    val unlockedUpTo = progress.unlockedUpToDay(nowMillis)
    val nextClaimableDay = progress.nextClaimableDay(nowMillis)
    val claimedSet = progress.claimedDays.toSet()

    val pulseTransition = rememberInfiniteTransition(label = "welcome_reward_pulse")
    val glowPulse by pulseTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val celebrationScale by animateFloatAsState(
        targetValue = if (recentClaim != null) 1f else 0.9f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "claim_pop_scale"
    )

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color(0xFFFF66E5).copy(alpha = glowPulse),
                            Color(0xFF7B3EFF),
                            GoldBright.copy(alpha = glowPulse)
                        )
                    )
                ),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .testTag("welcome_reward_popup")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF230A4D),
                                    Color(0xFF2B0E5F),
                                    Color(0xFF170736)
                                )
                            )
                        )
                ) {
                    // Ambient confetti & radiant spotlight
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x88FF47C7), Color.Transparent),
                                center = Offset(size.width * 0.5f, size.height * 0.12f),
                                radius = size.width * 0.55f
                            ),
                            center = Offset(size.width * 0.5f, size.height * 0.12f),
                            radius = size.width * 0.55f
                        )
                        val confettiSpots = listOf(
                            Offset(0.12f, 0.10f) to Color(0xFFFFD84D),
                            Offset(0.86f, 0.18f) to Color(0xFFFF5CE0),
                            Offset(0.24f, 0.22f) to Color(0xFF3BF5FF),
                            Offset(0.75f, 0.08f) to Color(0xFFFFB300),
                            Offset(0.92f, 0.30f) to Color(0xFF9F7BFF),
                            Offset(0.06f, 0.28f) to Color(0xFFFF5CE0)
                        )
                        confettiSpots.forEach { (norm, color) ->
                            drawCircle(
                                color = color.copy(alpha = 0.72f * glowPulse),
                                radius = 4.dp.toPx(),
                                center = Offset(size.width * norm.x, size.height * norm.y)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top Header Bar: Party Stay Branding + Gift Box + Close X
                        Box(modifier = Modifier.fillMaxWidth()) {
                            // Top-left Party Stay emblem
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF3E1286).copy(alpha = 0.9f),
                                border = BorderStroke(1.5.dp, GoldBright.copy(alpha = 0.85f)),
                                modifier = Modifier.align(Alignment.TopStart)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.WorkspacePremium,
                                        contentDescription = "Party Stay",
                                        tint = GoldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Party Stay",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontStyle = FontStyle.Italic
                                    )
                                }
                            }

                            // Center Red/Gold Gift Box Icon
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 2.dp)
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0xFFFF5A5F), Color(0xFF9E0B38))
                                        )
                                    )
                                    .border(2.dp, GoldBright, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CardGiftcard,
                                    contentDescription = "Daily Reward Gift",
                                    tint = GoldBright,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            // Top-right Close (X) Button
                            IconButton(
                                onClick = onClose,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                                    .testTag("welcome_reward_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Close Daily Reward",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Golden Title + Purple Ribbon
                        Text(
                            text = "Daily Reward",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 30.sp,
                                shadow = Shadow(
                                    color = Color(0xFF3E0075),
                                    offset = Offset(0f, 4f),
                                    blurRadius = 6f
                                )
                            ),
                            color = GoldBright,
                            textAlign = TextAlign.Center
                        )

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.2.dp, Color(0xFFFF79EA)),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF7B16C9), Color(0xFFC31FEF), Color(0xFF7B16C9))
                                        )
                                    )
                                    .padding(horizontal = 18.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Sign in for 7 days for rich rewards",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Row 1: Days 1 - 4
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            tiers.take(4).forEach { tier ->
                                val isClaimed = tier.dayNumber in claimedSet
                                val isClaimable = tier.dayNumber == nextClaimableDay
                                val isUnlocked = tier.dayNumber <= unlockedUpTo
                                WelcomeRewardDayCard(
                                    tier = tier,
                                    isClaimed = isClaimed,
                                    isClaimable = isClaimable,
                                    isUnlocked = isUnlocked,
                                    isWideFeatured = false,
                                    glowAlpha = glowPulse,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Row 2: Day 5 (1f), Day 6 (1f), Day 7 Wide Featured (2f)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            val day5 = tiers.getOrNull(4)
                            val day6 = tiers.getOrNull(5)
                            val day7 = tiers.getOrNull(6)

                            if (day5 != null) {
                                WelcomeRewardDayCard(
                                    tier = day5,
                                    isClaimed = day5.dayNumber in claimedSet,
                                    isClaimable = day5.dayNumber == nextClaimableDay,
                                    isUnlocked = day5.dayNumber <= unlockedUpTo,
                                    isWideFeatured = false,
                                    glowAlpha = glowPulse,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (day6 != null) {
                                WelcomeRewardDayCard(
                                    tier = day6,
                                    isClaimed = day6.dayNumber in claimedSet,
                                    isClaimable = day6.dayNumber == nextClaimableDay,
                                    isUnlocked = day6.dayNumber <= unlockedUpTo,
                                    isWideFeatured = false,
                                    glowAlpha = glowPulse,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (day7 != null) {
                                WelcomeRewardDayCard(
                                    tier = day7,
                                    isClaimed = day7.dayNumber in claimedSet,
                                    isClaimable = day7.dayNumber == nextClaimableDay,
                                    isUnlocked = day7.dayNumber <= unlockedUpTo,
                                    isWideFeatured = true,
                                    glowAlpha = glowPulse,
                                    modifier = Modifier.weight(2f)
                                )
                            }
                        }

                        // Claim Celebration Banner (animated when user just claimed a day)
                        AnimatedVisibility(
                            visible = recentClaim != null,
                            enter = scaleIn(initialScale = 0.8f) + fadeIn(),
                            exit = fadeOut()
                        ) {
                            recentClaim?.let { claimed ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = EmeraldLive.copy(alpha = 0.18f),
                                    border = BorderStroke(1.5.dp, GoldBright),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .scale(celebrationScale)
                                        .testTag("welcome_claim_celebration")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Stars,
                                                contentDescription = null,
                                                tint = GoldBright,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = "Day ${claimed.dayNumber} Reward Claimed!",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = GoldBright,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                                Text(
                                                    text = claimed.rewardSummary,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    maxLines = 2
                                                )
                                            }
                                        }
                                        IconButton(onClick = onDismissRecentClaim, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Filled.Close, contentDescription = "Dismiss reward banner", tint = Color.White, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }

                        // Bottom Bar: Gift + Prompt + Golden "Sign In" Button
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.2.dp, Color(0xFF9F5CFF).copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF3E1582), Color(0xFF4F1CA3), Color(0xFF361072))
                                        )
                                    )
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFFF86DF).copy(alpha = 0.2f))
                                        .border(1.dp, Color(0xFFFF86DF), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CardGiftcard,
                                        contentDescription = null,
                                        tint = Color(0xFFFF9CF0),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Text(
                                    text = if (progress.completed) {
                                        "All 7 welcome rewards claimed!"
                                    } else {
                                        "Keep signing in daily and get more rewards!"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 2
                                )

                                val canClaim = nextClaimableDay != null && !progress.completed && !isClaiming
                                Button(
                                    onClick = onClaimClick,
                                    enabled = canClaim,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GoldBright,
                                        contentColor = Color(0xFF2B1300),
                                        disabledContainerColor = Color(0xFF5D468A),
                                        disabledContentColor = Color.White.copy(alpha = 0.7f)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .height(46.dp)
                                        .testTag("welcome_reward_claim_button")
                                ) {
                                    if (isClaiming) {
                                        CircularProgressIndicator(
                                            color = DeepNavyBg,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (canClaim) Icons.Filled.EventAvailable else Icons.Filled.Check,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = when {
                                                progress.completed -> "Completed"
                                                canClaim -> "Sign In"
                                                else -> "Claimed"
                                            },
                                            fontWeight = FontWeight.Black,
                                            fontSize = 14.sp,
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

@Composable
private fun WelcomeRewardDayCard(
    tier: WelcomeRewardTier,
    isClaimed: Boolean,
    isClaimable: Boolean,
    isUnlocked: Boolean,
    isWideFeatured: Boolean,
    glowAlpha: Float,
    modifier: Modifier = Modifier
) {
    val activeGold = isClaimable || isWideFeatured
    val borderBrush = when {
        isClaimable -> Brush.verticalGradient(listOf(GoldBright, Color(0xFFFF9800)))
        isClaimed -> Brush.verticalGradient(listOf(EmeraldLive, Color(0xFF009B5A)))
        isWideFeatured -> Brush.verticalGradient(listOf(GoldBright.copy(alpha = glowAlpha), Color(0xFFFF7A00)))
        else -> Brush.verticalGradient(listOf(Color(0xFF8348FF), Color(0xFF5124A8)))
    }
    val headerBg = when {
        isClaimable || isWideFeatured -> Brush.horizontalGradient(listOf(Color(0xFFFFE04B), Color(0xFFFFAA00)))
        isClaimed -> Brush.horizontalGradient(listOf(EmeraldLive, Color(0xFF00B66B)))
        else -> Brush.horizontalGradient(listOf(Color(0xFF6B32CD), Color(0xFF5322A8)))
    }
    val cardHeight = 128.dp

    Box(modifier = modifier.height(cardHeight)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.Transparent,
            border = BorderStroke(if (activeGold) 2.dp else 1.2.dp, borderBrush),
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
                .testTag("welcome_day_card_${tier.dayNumber}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            if (isWideFeatured) {
                                listOf(Color(0xFF5D1396), Color(0xFF3E0B68))
                            } else {
                                listOf(Color(0xFF471B8E), Color(0xFF311168))
                            }
                        )
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Day Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBg)
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Day ${tier.dayNumber}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (activeGold || isClaimed) Color(0xFF281100) else Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                // Reward Graphic
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    WelcomeRewardItemArt(
                        tier = tier,
                        isWideFeatured = isWideFeatured,
                        modifier = Modifier.size(if (isWideFeatured) 64.dp else 44.dp)
                    )
                    if (!isUnlocked && !isClaimed) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(DeepNavyBg.copy(alpha = 0.78f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Locked",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }

                // Title & Quantity Pill
                Text(
                    text = tier.title,
                    fontSize = 11.sp,
                    color = if (isWideFeatured) GoldBright else Color.White,
                    fontWeight = if (isWideFeatured) FontWeight.ExtraBold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 3.dp)
                )
                Spacer(Modifier.height(2.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFF240B52),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier.padding(bottom = 5.dp)
                ) {
                    Text(
                        text = tier.badgeLabel.ifBlank {
                            if (tier.durationDays > 0) "x${tier.durationDays} Days" else "x${tier.coinsAmount}"
                        },
                        fontSize = 10.sp,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                    )
                }
            }
        }

        // Orange/Green Checkmark Badge when Claimed
        if (isClaimed) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 3.dp, end = 3.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF8800))
                    .border(1.5.dp, Color.White, CircleShape)
                    .testTag("welcome_day_claimed_${tier.dayNumber}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Day ${tier.dayNumber} Claimed",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun WelcomeRewardItemArt(
    tier: WelcomeRewardTier,
    isWideFeatured: Boolean,
    modifier: Modifier = Modifier
) {
    when {
        tier.rewardType == "coins" -> {
            Canvas(modifier = modifier) {
                val r = size.minDimension * 0.25f
                val cx = size.width * 0.42f
                // Coin stack
                for (i in 2 downTo 0) {
                    val cy = size.height * (0.68f - i * 0.14f)
                    drawCircle(color = GoldDeep, radius = r, center = Offset(cx, cy + 2f))
                    drawCircle(
                        brush = Brush.radialGradient(listOf(GoldBright, GoldPrimary)),
                        radius = r,
                        center = Offset(cx, cy)
                    )
                }
                // Front star coin
                val fx = size.width * 0.66f
                val fy = size.height * 0.64f
                drawCircle(color = GoldDeep, radius = r * 1.05f, center = Offset(fx, fy + 2f))
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFFF59D), GoldPrimary)),
                    radius = r * 1.05f,
                    center = Offset(fx, fy)
                )
                drawCircle(
                    color = GoldDeep,
                    radius = r * 0.6f,
                    center = Offset(fx, fy),
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }
        }
        tier.rewardType == "frame" -> {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = size.minDimension * 0.36f
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(CyanDiamond, MagentaGlow, GoldBright, NeonBlueGlow, CyanDiamond)
                        ),
                        radius = radius,
                        center = Offset(cx, cy),
                        style = Stroke(width = 4.5.dp.toPx())
                    )
                    // Feathered outer spikes
                    for (angle in listOf(-35, 35, 145, 215)) {
                        val rad = Math.toRadians(angle.toDouble())
                        val sx = cx + (radius * 0.9f * cos(rad)).toFloat()
                        val sy = cy + (radius * 0.9f * sin(rad)).toFloat()
                        val ex = cx + (radius * 1.32f * cos(rad)).toFloat()
                        val ey = cy + (radius * 1.32f * sin(rad)).toFloat()
                        drawLine(CyanDiamond, Offset(sx, sy), Offset(ex, ey), strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    }
                }
                Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        tier.rewardType == "gift_box" -> {
            Canvas(modifier = modifier) {
                val w = size.width * 0.66f
                val h = size.height * 0.56f
                val left = (size.width - w) / 2f
                val top = size.height * 0.30f
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFFB54CFF), Color(0xFF6B18C9))),
                    topLeft = Offset(left, top),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(6.dp.toPx())
                )
                // Lid
                drawRoundRect(
                    color = Color(0xFFD075FF),
                    topLeft = Offset(left - 2.dp.toPx(), top - 4.dp.toPx()),
                    size = Size(w + 4.dp.toPx(), h * 0.28f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                // Gold vertical & horizontal ribbon
                drawRect(
                    color = GoldBright,
                    topLeft = Offset(size.width / 2f - 2.5.dp.toPx(), top - 4.dp.toPx()),
                    size = Size(5.dp.toPx(), h + 4.dp.toPx())
                )
                drawCircle(
                    color = GoldBright,
                    radius = 5.dp.toPx(),
                    center = Offset(size.width / 2f, top - 5.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
        tier.rewardType == "vip" -> {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(GoldBright.copy(alpha = 0.45f), Color.Transparent)),
                        radius = size.minDimension * 0.48f
                    )
                }
                Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = "VIP Entry",
                    tint = GoldBright,
                    modifier = Modifier.size(36.dp)
                )
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFF4A1800)
                ) {
                    Text(
                        text = "VIP",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = GoldBright,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }
        tier.iconKey == "welcome_car" || tier.itemId == "veh_phantom_gt" -> {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0x88FF2D55), Color.Transparent)),
                        radius = size.minDimension * 0.48f
                    )
                }
                Icon(
                    imageVector = Icons.Filled.DirectionsCar,
                    contentDescription = "Luxury Car",
                    tint = Color(0xFFFF385C),
                    modifier = Modifier.size(38.dp)
                )
            }
        }
        tier.iconKey == "welcome_moto" || tier.itemId == "veh_cyber_moto" -> {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(listOf(MagentaGlow.copy(alpha = 0.45f), Color.Transparent)),
                        radius = size.minDimension * 0.48f
                    )
                }
                Icon(
                    imageVector = Icons.Filled.TwoWheeler,
                    contentDescription = "Motorcycle",
                    tint = Color(0xFFEA4DFF),
                    modifier = Modifier.size(38.dp)
                )
            }
        }
        else -> {
            // Day 7 Big Reward: Golden Treasure Chest + Diamonds + Laurel Rays
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    drawCircle(
                        brush = Brush.radialGradient(listOf(GoldBright.copy(alpha = 0.6f), Color.Transparent)),
                        radius = size.minDimension * 0.55f
                    )
                    // Chest base
                    val w = size.width * 0.56f
                    val h = size.height * 0.40f
                    val left = cx - w / 2f
                    val top = cy - h * 0.1f
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFFB36818), Color(0xFF6B3407))),
                        topLeft = Offset(left, top),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                    drawRoundRect(
                        color = GoldBright,
                        topLeft = Offset(left, top),
                        size = Size(w, h),
                        cornerRadius = CornerRadius(6.dp.toPx()),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    // Overflowing diamonds
                    val diamondPath = Path().apply {
                        moveTo(cx, top - 12.dp.toPx())
                        lineTo(cx + 10.dp.toPx(), top)
                        lineTo(cx - 10.dp.toPx(), top)
                        close()
                    }
                    drawPath(diamondPath, color = CyanDiamond)
                    drawCircle(color = CyanDiamond, radius = 5.dp.toPx(), center = Offset(cx - 10.dp.toPx(), top - 3.dp.toPx()))
                    drawCircle(color = Color(0xFF9DF6FF), radius = 4.dp.toPx(), center = Offset(cx + 10.dp.toPx(), top - 2.dp.toPx()))
                }
                if (isWideFeatured) {
                    Icon(
                        imageVector = Icons.Filled.MonetizationOn,
                        contentDescription = "Big Reward",
                        tint = GoldBright,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 6.dp, bottom = 4.dp)
                            .size(18.dp)
                    )
                }
            }
        }
    }
}
