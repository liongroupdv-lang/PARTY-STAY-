package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Podcasts
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PartyRole
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow

data class RoleVisualStyle(
    val roleName: String,
    val displayUpper: String,
    val icon: ImageVector,
    val accentColor: Color,
    val secondaryColor: Color,
    val description: String
)

fun roleVisualStyleFor(roleName: String): RoleVisualStyle = when (roleName) {
    PartyRole.SELLER -> RoleVisualStyle(
        roleName = PartyRole.SELLER,
        displayUpper = "Seller",
        icon = Icons.Filled.Diamond,
        accentColor = GoldPrimary,
        secondaryColor = Color(0xFFFF6D00),
        description = "Authorized Diamond & Coin Merchant for Party Stay users."
    )
    PartyRole.AGENCY -> RoleVisualStyle(
        roleName = PartyRole.AGENCY,
        displayUpper = "AGENCY",
        icon = Icons.Filled.Business,
        accentColor = ElectricViolet,
        secondaryColor = MagentaGlow,
        description = "Official Agency management, host recruitment & commission rebates."
    )
    PartyRole.HOST -> RoleVisualStyle(
        roleName = PartyRole.HOST,
        displayUpper = "HOST",
        icon = Icons.Filled.Podcasts,
        accentColor = CyanDiamond,
        secondaryColor = Color(0xFF007BFF),
        description = "Verified Live Voice Room Host with priority room discovery."
    )
    PartyRole.MANAGER -> RoleVisualStyle(
        roleName = PartyRole.MANAGER,
        displayUpper = "MANAGER",
        icon = Icons.Filled.VerifiedUser,
        accentColor = EmeraldLive,
        secondaryColor = Color(0xFF009688),
        description = "Regional community & host performance operations manager."
    )
    PartyRole.SUPER_ADMIN -> RoleVisualStyle(
        roleName = PartyRole.SUPER_ADMIN,
        displayUpper = "SUPER ADMIN",
        icon = Icons.Filled.WorkspacePremium,
        accentColor = Color(0xFFFF406E),
        secondaryColor = GoldBright,
        description = "Senior platform governance with full user, catalog & admin controls."
    )
    PartyRole.BD -> RoleVisualStyle(
        roleName = PartyRole.BD,
        displayUpper = "BD",
        icon = Icons.Filled.Badge,
        accentColor = GoldBright,
        secondaryColor = Color(0xFFFF8F00),
        description = "Business Development partner expanding regional agencies & events."
    )
    PartyRole.ADMIN -> RoleVisualStyle(
        roleName = PartyRole.ADMIN,
        displayUpper = "ADMIN",
        icon = Icons.Filled.Security,
        accentColor = Color(0xFF448AFF),
        secondaryColor = ElectricViolet,
        description = "Authorized Platform Admin for moderation, requests & role support."
    )
    PartyRole.ASSISTANT -> RoleVisualStyle(
        roleName = PartyRole.ASSISTANT,
        displayUpper = "ASSISTANT",
        icon = Icons.Filled.AdminPanelSettings,
        accentColor = Color(0xFF00E676),
        secondaryColor = CyanDiamond,
        description = "Official Operations Assistant supporting hosts & community events."
    )
    else -> RoleVisualStyle(
        roleName = PartyRole.CS,
        displayUpper = "CS",
        icon = Icons.Filled.SupportAgent,
        accentColor = Color(0xFF29B6F6),
        secondaryColor = Color(0xFF1565C0),
        description = "Customer Support specialist assisting users with rooms & account help."
    )
}

@Composable
fun DynamicRolePill(
    roleName: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val style = roleVisualStyleFor(roleName)
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(1.3.dp, style.accentColor),
        modifier = modifier
            .height(28.dp)
            .clip(RoundedCornerShape(50))
            .clickable { onClick() }
            .testTag("profile_role_pill_$roleName")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            style.secondaryColor.copy(alpha = 0.42f),
                            DeepNavyBg.copy(alpha = 0.88f)
                        )
                    )
                )
                .padding(horizontal = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = roleName,
                tint = style.accentColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = roleName,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DynamicRoleCard(
    roleName: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val style = roleVisualStyleFor(roleName)
    Box(
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        style.accentColor.copy(alpha = 0.16f),
                        Color(0xFF0A0B3D).copy(alpha = 0.94f),
                        style.secondaryColor.copy(alpha = 0.20f)
                    )
                )
            )
            .border(
                width = 1.6.dp,
                brush = Brush.linearGradient(listOf(style.accentColor, style.secondaryColor)),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 8.dp)
            .testTag("profile_role_card_$roleName"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = style.icon,
                contentDescription = roleName,
                tint = style.accentColor,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = style.displayUpper,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

enum class WingedBadgeStyle {
    FIRE_GOLD,
    ICE_CYAN,
    PURPLE_CROWN,
    BLUE_S_SHIELD,
    GOLD_STAR
}

@Composable
fun WingedBadgeArtwork(
    label: String,
    style: WingedBadgeStyle,
    modifier: Modifier = Modifier
) {
    val (wingPrimary, wingSecondary, shieldTop, shieldBottom) = when (style) {
        WingedBadgeStyle.FIRE_GOLD -> listOf(
            Color(0xFFFFD54F), Color(0xFFFF3D00), Color(0xFFFF5252), Color(0xFFB71C1C)
        )
        WingedBadgeStyle.ICE_CYAN -> listOf(
            Color(0xFF80F8FF), Color(0xFF007BFF), Color(0xFF00E5FF), Color(0xFF01579B)
        )
        WingedBadgeStyle.PURPLE_CROWN -> listOf(
            Color(0xFFF48FB1), Color(0xFFAA00FF), Color(0xFFE040FB), Color(0xFF4A148C)
        )
        WingedBadgeStyle.BLUE_S_SHIELD -> listOf(
            Color(0xFF64FFDA), Color(0xFF2979FF), Color(0xFF29B6F6), Color(0xFF0D47A1)
        )
        WingedBadgeStyle.GOLD_STAR -> listOf(
            Color(0xFFFFF176), Color(0xFFFFAB00), Color(0xFF2979FF), Color(0xFFFF6D00)
        )
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
            val w = size.width
            val h = size.height

            // Left Wing
            val leftWing = Path().apply {
                moveTo(w * 0.36f, h * 0.45f)
                lineTo(w * 0.04f, h * 0.14f)
                lineTo(w * 0.14f, h * 0.40f)
                lineTo(w * 0.06f, h * 0.48f)
                lineTo(w * 0.18f, h * 0.56f)
                lineTo(w * 0.12f, h * 0.66f)
                lineTo(w * 0.38f, h * 0.68f)
                close()
            }
            // Right Wing
            val rightWing = Path().apply {
                moveTo(w * 0.64f, h * 0.45f)
                lineTo(w * 0.96f, h * 0.14f)
                lineTo(w * 0.86f, h * 0.40f)
                lineTo(w * 0.94f, h * 0.48f)
                lineTo(w * 0.82f, h * 0.56f)
                lineTo(w * 0.88f, h * 0.66f)
                lineTo(w * 0.62f, h * 0.68f)
                close()
            }
            val wingBrush = Brush.verticalGradient(listOf(wingPrimary, wingSecondary))
            drawPath(leftWing, brush = wingBrush)
            drawPath(rightWing, brush = wingBrush)

            // Central Crest Shield
            val shield = Path().apply {
                moveTo(w * 0.50f, h * 0.16f)
                lineTo(w * 0.72f, h * 0.30f)
                lineTo(w * 0.68f, h * 0.64f)
                lineTo(w * 0.50f, h * 0.78f)
                lineTo(w * 0.32f, h * 0.64f)
                lineTo(w * 0.28f, h * 0.30f)
                close()
            }
            drawPath(
                shield,
                brush = Brush.verticalGradient(listOf(shieldTop, shieldBottom))
            )
            drawPath(
                shield,
                color = GoldBright,
                style = Stroke(width = 2.dp.toPx())
            )

            // Crown / Star top accent
            val crown = Path().apply {
                moveTo(w * 0.36f, h * 0.24f)
                lineTo(w * 0.40f, h * 0.08f)
                lineTo(w * 0.46f, h * 0.18f)
                lineTo(w * 0.50f, h * 0.05f)
                lineTo(w * 0.54f, h * 0.18f)
                lineTo(w * 0.60f, h * 0.08f)
                lineTo(w * 0.64f, h * 0.24f)
                close()
            }
            drawPath(crown, color = GoldBright)

            // Inner Star gem
            drawCircle(
                color = GoldBright,
                radius = w * 0.09f,
                center = Offset(w * 0.50f, h * 0.47f)
            )
        }

        // Bottom crisp level/crest banner matching Screenshot 2
        if (label.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = when (style) {
                    WingedBadgeStyle.ICE_CYAN -> Color(0xFF0051A8)
                    WingedBadgeStyle.GOLD_STAR -> Color(0xFF1A1F5A)
                    else -> Color(0xFF9C0A18)
                },
                border = BorderStroke(1.dp, GoldBright),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
            ) {
                Text(
                    text = label,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ShowcaseVehicleArtwork(
    iconKey: String,
    itemId: String,
    modifier: Modifier = Modifier
) {
    val isMoto = iconKey.contains("moto", ignoreCase = true) || itemId.contains("moto", ignoreCase = true)
    val (bodyPrimary, bodyDark, glowColor) = when {
        itemId.contains("royal") || iconKey.contains("jet") || iconKey.contains("cyan") -> listOf(
            Color(0xFF00E5FF), Color(0xFF0052CC), Color(0xFF40C4FF)
        )
        iconKey.contains("gold") && itemId.contains("phantom") -> listOf(
            Color(0xFFFF2A4B), Color(0xFF8B0018), Color(0xFFFF5252)
        )
        iconKey.contains("yellow") || iconKey.contains("car_purple") || itemId.contains("nebula") -> listOf(
            Color(0xFFFFE042), Color(0xFFFF8F00), Color(0xFFFFEA00)
        )
        isMoto -> listOf(
            Color(0xFFD500F9), Color(0xFF4A0080), Color(0xFFEA80FC)
        )
        else -> listOf(
            Color(0xFFFF2A4B), Color(0xFF8B0018), Color(0xFFFF5252)
        )
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Neon underglow shadow
        drawOval(
            brush = Brush.radialGradient(
                listOf(glowColor.copy(alpha = 0.55f), Color.Transparent)
            ),
            topLeft = Offset(w * 0.08f, h * 0.64f),
            size = Size(w * 0.84f, h * 0.24f)
        )

        if (isMoto) {
            // Futuristic Neon Cyber Motorcycle
            drawCircle(
                color = Color(0xFF101028),
                radius = w * 0.16f,
                center = Offset(w * 0.24f, h * 0.66f)
            )
            drawCircle(
                color = glowColor,
                radius = w * 0.16f,
                center = Offset(w * 0.24f, h * 0.66f),
                style = Stroke(width = 2.5.dp.toPx())
            )
            drawCircle(
                color = Color(0xFF101028),
                radius = w * 0.17f,
                center = Offset(w * 0.76f, h * 0.66f)
            )
            drawCircle(
                color = CyanDiamond,
                radius = w * 0.17f,
                center = Offset(w * 0.76f, h * 0.66f),
                style = Stroke(width = 2.5.dp.toPx())
            )
            val frame = Path().apply {
                moveTo(w * 0.20f, h * 0.54f)
                lineTo(w * 0.42f, h * 0.34f)
                lineTo(w * 0.66f, h * 0.28f)
                lineTo(w * 0.84f, h * 0.46f)
                lineTo(w * 0.64f, h * 0.64f)
                lineTo(w * 0.32f, h * 0.64f)
                close()
            }
            drawPath(frame, brush = Brush.linearGradient(listOf(bodyPrimary, bodyDark)))
            drawLine(
                color = CyanDiamond,
                start = Offset(w * 0.64f, h * 0.28f),
                end = Offset(w * 0.76f, h * 0.66f),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        } else {
            // Sleek Exotic Luxury Supercar
            val body = Path().apply {
                moveTo(w * 0.08f, h * 0.62f)
                lineTo(w * 0.14f, h * 0.46f)
                lineTo(w * 0.34f, h * 0.40f)
                lineTo(w * 0.52f, h * 0.26f)
                lineTo(w * 0.78f, h * 0.30f)
                lineTo(w * 0.92f, h * 0.48f)
                lineTo(w * 0.92f, h * 0.66f)
                lineTo(w * 0.12f, h * 0.68f)
                close()
            }
            drawPath(body, brush = Brush.linearGradient(listOf(bodyPrimary, bodyDark)))
            drawPath(body, color = Color.White.copy(alpha = 0.45f), style = Stroke(width = 1.2.dp.toPx()))

            // Tinted Windshield
            val cabin = Path().apply {
                moveTo(w * 0.37f, h * 0.40f)
                lineTo(w * 0.53f, h * 0.29f)
                lineTo(w * 0.73f, h * 0.32f)
                lineTo(w * 0.76f, h * 0.42f)
                close()
            }
            drawPath(cabin, color = Color(0xFF0A1438))

            // Glowing Headlights
            drawRoundRect(
                color = Color(0xFFE0FFFF),
                topLeft = Offset(w * 0.14f, h * 0.51f),
                size = Size(w * 0.12f, h * 0.05f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color(0xFFE0FFFF),
                topLeft = Offset(w * 0.35f, h * 0.54f),
                size = Size(w * 0.12f, h * 0.05f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Alloy Wheels
            listOf(Offset(w * 0.27f, h * 0.67f), Offset(w * 0.76f, h * 0.65f)).forEach { c ->
                drawCircle(color = Color(0xFF0C0F24), radius = w * 0.105f, center = c)
                drawCircle(color = Color(0xFFD6E4FF), radius = w * 0.06f, center = c, style = Stroke(width = 1.8.dp.toPx()))
                drawCircle(color = glowColor, radius = w * 0.025f, center = c)
            }
        }
    }
}
