package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.GlobalCountryCatalog
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.CyanDiamond
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.MagentaGlow
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.RoyalVelvet
import com.example.ui.theme.TextPrimary

@Composable
fun PartyStayBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepNavyBg, MidnightPlum, RoyalVelvet, DeepNavyBg)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(RoyalPurple.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.12f),
                    radius = size.width * 0.7f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.12f),
                radius = size.width * 0.7f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GoldPrimary.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.78f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.15f, size.height * 0.78f),
                radius = size.width * 0.65f
            )
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    borderColor: Color = GlassBorder,
    containerColor: Color = GlassSurface.copy(alpha = 0.72f),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 4.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun PartyStayLogoMark(
    size: Dp = 44.dp,
    showTitle: Boolean = true
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(id = R.drawable.img_party_stay_fox_icon_1796667990725),
            contentDescription = "Party Stay Fox Logo",
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(12.dp))
                .border(1.5.dp, GoldPrimary, RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
        if (showTitle) {
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "PARTY STAY",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    ),
                    color = GoldPrimary
                )
                Text(
                    text = "SOCIAL VOICE CLUB",
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricViolet
                )
            }
        }
    }
}

@Composable
fun FramedAvatar(
    avatarUri: String,
    avatarKey: String,
    frameId: String,
    vipLevel: Int,
    size: Dp = 56.dp,
    isSpeaking: Boolean = false,
    contentDescription: String = "User avatar"
) {
    val transition = rememberInfiniteTransition(label = "speaking_pulse")
    val pulseScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val frameBrush = when {
        vipLevel >= 5 || frameId == "frame_royal_gold" -> Brush.sweepGradient(
            listOf(GoldPrimary, MagentaGlow, GoldBright, RoyalPurple, GoldPrimary)
        )
        vipLevel >= 1 || frameId == "frame_neon_fox" -> Brush.sweepGradient(
            listOf(RoyalPurple, CyanDiamond, MagentaGlow, RoyalPurple)
        )
        else -> Brush.linearGradient(listOf(GlassBorder, ElectricViolet.copy(alpha = 0.6f)))
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size + 10.dp)
    ) {
        if (isSpeaking) {
            Box(
                modifier = Modifier
                    .size((size.value * pulseScale).dp)
                    .clip(CircleShape)
                    .background(EmeraldLive.copy(alpha = 0.28f))
                    .border(2.dp, EmeraldLive, CircleShape)
            )
        }
        Box(
            modifier = Modifier
                .size(size + 6.dp)
                .clip(CircleShape)
                .border(2.5.dp, frameBrush, CircleShape)
                .padding(3.dp),
            contentAlignment = Alignment.Center
        ) {
            if (avatarUri.isNotBlank()) {
                AsyncImage(
                    model = avatarUri,
                    contentDescription = contentDescription,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                val resId = when (avatarKey) {
                    "royal_castle" -> R.drawable.img_room_bg_royal_castle_1796668009142
                    "neon_lounge" -> R.drawable.img_room_bg_neon_lounge_1796668010653
                    else -> R.drawable.img_party_stay_fox_icon_1796667990725
                }
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = contentDescription,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Composable
fun VipBadgeChip(vipLevel: Int) {
    if (vipLevel <= 0) return
    Surface(
        shape = RoundedCornerShape(50),
        color = GoldPrimary.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, GoldBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.WorkspacePremium,
                contentDescription = "VIP $vipLevel",
                tint = GoldPrimary,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = "VIP $vipLevel",
                style = MaterialTheme.typography.labelSmall,
                color = GoldBright,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun OfficialBadgeChip(badgeText: String) {
    if (badgeText.isBlank()) return
    Surface(
        shape = RoundedCornerShape(50),
        color = RoyalPurple.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, ElectricViolet)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = badgeText,
                tint = CyanDiamond,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = TextPrimary
            )
        }
    }
}

@Composable
fun LevelChip(prefix: String, level: Int, accentColor: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = accentColor.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f))
    ) {
        Text(
            text = "$prefix $level",
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CatalogItemIcon(iconKey: String, modifier: Modifier = Modifier.size(34.dp)) {
    val (icon, tint) = when {
        iconKey.contains("rose") -> Icons.Filled.LocalFlorist to MagentaGlow
        iconKey.contains("crown") || iconKey.contains("vip") -> Icons.Filled.WorkspacePremium to GoldPrimary
        iconKey.contains("trophy") || iconKey.contains("feast") -> Icons.Filled.EmojiEvents to GoldBright
        iconKey.contains("ring") || iconKey.contains("diamond") -> Icons.Filled.Diamond to CyanDiamond
        iconKey.contains("heart") -> Icons.Filled.Favorite to MagentaGlow
        iconKey.contains("packet") -> Icons.Filled.Redeem to GoldPrimary
        iconKey.contains("flag") -> Icons.Filled.Flag to EmeraldLive
        iconKey.contains("car") -> Icons.Filled.DirectionsCar to GoldPrimary
        iconKey.contains("moto") -> Icons.Filled.TwoWheeler to CyanDiamond
        iconKey.contains("jet") -> Icons.Filled.Flight to ElectricViolet
        iconKey.contains("badge") -> Icons.Filled.MilitaryTech to GoldBright
        iconKey.contains("frame") -> Icons.Filled.AutoAwesome to ElectricViolet
        else -> Icons.Filled.CardGiftcard to GoldPrimary
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.linearGradient(
                    listOf(tint.copy(alpha = 0.25f), RoyalVelvet.copy(alpha = 0.85f))
                )
            )
            .border(1.dp, tint.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = iconKey,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun SafeImeCleanup() {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    DisposableEffect(Unit) {
        onDispose {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
        }
    }
}

@Composable
fun CountryFlagGraphic(
    countryName: String,
    fallbackEmoji: String = "🏳️",
    isoCode: String = "",
    shape: Shape = RoundedCornerShape(4.dp),
    modifier: Modifier = Modifier
        .size(width = 30.dp, height = 20.dp)
) {
    val resolvedCountry = GlobalCountryCatalog.detectCountry(
        countryName = countryName,
        countryCode = isoCode,
        countryFlag = fallbackEmoji
    )
    val resolvedFlag = GlobalCountryCatalog.flagForCountry(
        countryName = countryName,
        countryCode = isoCode,
        fallbackFlag = fallbackEmoji
    )
    val normalized = resolvedCountry.name.trim().lowercase()
    val supportedCanvas = setOf(
        "bangladesh", "china", "india", "pakistan", "nepal",
        "united arab emirates", "saudi arabia", "qatar",
        "indonesia", "malaysia", "canada", "united kingdom", "united states",
        "france", "germany", "italy", "spain", "japan", "south korea",
        "turkey", "brazil", "russia"
    )
    if (normalized !in supportedCanvas) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(Color(0xFF0A2472))
                .border(0.9.dp, Color.White.copy(alpha = 0.65f), shape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = resolvedFlag.ifBlank { "🌐" },
                fontSize = if (shape == CircleShape) 16.sp else 14.sp,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    Canvas(
        modifier = modifier
            .clip(shape)
            .border(0.9.dp, Color.White.copy(alpha = 0.72f), shape)
    ) {
        val w = size.width
        val h = size.height
        when (normalized) {
            "bangladesh" -> {
                drawRect(Color(0xFF006A4E))
                drawCircle(
                    color = Color(0xFFF42A41),
                    radius = h * 0.31f,
                    center = Offset(w * 0.46f, h * 0.5f)
                )
            }
            "china" -> {
                drawRect(Color(0xFFDE2910))
                drawCircle(Color(0xFFFFDE00), radius = h * 0.16f, center = Offset(w * 0.22f, h * 0.32f))
                drawCircle(Color(0xFFFFDE00), radius = h * 0.06f, center = Offset(w * 0.39f, h * 0.18f))
                drawCircle(Color(0xFFFFDE00), radius = h * 0.06f, center = Offset(w * 0.44f, h * 0.29f))
                drawCircle(Color(0xFFFFDE00), radius = h * 0.06f, center = Offset(w * 0.44f, h * 0.42f))
                drawCircle(Color(0xFFFFDE00), radius = h * 0.06f, center = Offset(w * 0.39f, h * 0.52f))
            }
            "india" -> {
                drawRect(Color(0xFFFF9933), size = Size(w, h / 3f))
                drawRect(Color.White, topLeft = Offset(0f, h / 3f), size = Size(w, h / 3f))
                drawRect(Color(0xFF138808), topLeft = Offset(0f, 2f * h / 3f), size = Size(w, h / 3f))
                drawCircle(
                    color = Color(0xFF000080),
                    radius = h * 0.13f,
                    center = Offset(w * 0.5f, h * 0.5f),
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(Color(0xFF000080), radius = h * 0.03f, center = Offset(w * 0.5f, h * 0.5f))
            }
            "pakistan" -> {
                drawRect(Color(0xFF01411C))
                drawRect(Color.White, size = Size(w * 0.27f, h))
                drawCircle(Color.White, radius = h * 0.25f, center = Offset(w * 0.62f, h * 0.5f))
                drawCircle(Color(0xFF01411C), radius = h * 0.21f, center = Offset(w * 0.67f, h * 0.46f))
                drawCircle(Color.White, radius = h * 0.07f, center = Offset(w * 0.72f, h * 0.38f))
            }
            "nepal" -> {
                drawRect(Color(0xFF031454))
                val pennant = Path().apply {
                    moveTo(w * 0.14f, h * 0.08f)
                    lineTo(w * 0.86f, h * 0.46f)
                    lineTo(w * 0.48f, h * 0.46f)
                    lineTo(w * 0.88f, h * 0.92f)
                    lineTo(w * 0.14f, h * 0.92f)
                    close()
                }
                drawPath(pennant, Color(0xFFDC143C))
                drawPath(pennant, Color(0xFF003893), style = Stroke(width = 1.6.dp.toPx()))
                drawCircle(Color.White, radius = h * 0.09f, center = Offset(w * 0.34f, h * 0.33f))
                drawCircle(Color.White, radius = h * 0.11f, center = Offset(w * 0.36f, h * 0.72f))
            }
            "indonesia" -> {
                drawRect(Color(0xFFCE1126), size = Size(w, h / 2f))
                drawRect(Color.White, topLeft = Offset(0f, h / 2f), size = Size(w, h / 2f))
            }
            "malaysia" -> {
                for (i in 0 until 7) {
                    val c = if (i % 2 == 0) Color(0xFFCC0001) else Color.White
                    drawRect(c, topLeft = Offset(0f, i * (h / 7f)), size = Size(w, h / 7f + 0.5f))
                }
                drawRect(Color(0xFF010066), size = Size(w * 0.5f, h * 0.57f))
                drawCircle(Color(0xFFFFCC00), radius = h * 0.15f, center = Offset(w * 0.22f, h * 0.28f))
            }
            "united arab emirates" -> {
                drawRect(Color(0xFF00732F), size = Size(w, h / 3f))
                drawRect(Color.White, topLeft = Offset(0f, h / 3f), size = Size(w, h / 3f))
                drawRect(Color.Black, topLeft = Offset(0f, 2f * h / 3f), size = Size(w, h / 3f))
                drawRect(Color(0xFFFF0000), size = Size(w * 0.26f, h))
            }
            "saudi arabia" -> {
                drawRect(Color(0xFF006C35))
                drawRect(Color.White, topLeft = Offset(w * 0.2f, h * 0.62f), size = Size(w * 0.6f, h * 0.09f))
                drawCircle(Color.White, radius = h * 0.12f, center = Offset(w * 0.5f, h * 0.38f))
            }
            "qatar" -> {
                drawRect(Color(0xFF8A1538))
                drawRect(Color.White, size = Size(w * 0.32f, h))
            }
            "canada" -> {
                drawRect(Color(0xFFD80621), size = Size(w * 0.25f, h))
                drawRect(Color.White, topLeft = Offset(w * 0.25f, 0f), size = Size(w * 0.5f, h))
                drawRect(Color(0xFFD80621), topLeft = Offset(w * 0.75f, 0f), size = Size(w * 0.25f, h))
                drawCircle(Color(0xFFD80621), radius = h * 0.2f, center = Offset(w * 0.5f, h * 0.5f))
            }
            "united kingdom" -> {
                drawRect(Color(0xFF012169))
                drawRect(Color.White, topLeft = Offset(0f, h * 0.38f), size = Size(w, h * 0.24f))
                drawRect(Color.White, topLeft = Offset(w * 0.41f, 0f), size = Size(w * 0.18f, h))
                drawRect(Color(0xFFC8102E), topLeft = Offset(0f, h * 0.43f), size = Size(w, h * 0.14f))
                drawRect(Color(0xFFC8102E), topLeft = Offset(w * 0.45f, 0f), size = Size(w * 0.1f, h))
            }
            "france" -> {
                drawRect(Color(0xFF0055A4), size = Size(w / 3f, h))
                drawRect(Color.White, topLeft = Offset(w / 3f, 0f), size = Size(w / 3f, h))
                drawRect(Color(0xFFEF4135), topLeft = Offset(2f * w / 3f, 0f), size = Size(w / 3f, h))
            }
            "germany" -> {
                drawRect(Color(0xFF111111), size = Size(w, h / 3f))
                drawRect(Color(0xFFDD0000), topLeft = Offset(0f, h / 3f), size = Size(w, h / 3f))
                drawRect(Color(0xFFFFCE00), topLeft = Offset(0f, 2f * h / 3f), size = Size(w, h / 3f))
            }
            "italy" -> {
                drawRect(Color(0xFF009246), size = Size(w / 3f, h))
                drawRect(Color.White, topLeft = Offset(w / 3f, 0f), size = Size(w / 3f, h))
                drawRect(Color(0xFFCE2B37), topLeft = Offset(2f * w / 3f, 0f), size = Size(w / 3f, h))
            }
            "spain" -> {
                drawRect(Color(0xFFAA151B), size = Size(w, h * 0.25f))
                drawRect(Color(0xFFF1BF00), topLeft = Offset(0f, h * 0.25f), size = Size(w, h * 0.5f))
                drawRect(Color(0xFFAA151B), topLeft = Offset(0f, h * 0.75f), size = Size(w, h * 0.25f))
            }
            "japan" -> {
                drawRect(Color.White)
                drawCircle(Color(0xFFBC002D), radius = h * 0.28f, center = Offset(w * 0.5f, h * 0.5f))
            }
            "south korea" -> {
                drawRect(Color.White)
                drawCircle(Color(0xFFCD2E3A), radius = h * 0.24f, center = Offset(w * 0.5f, h * 0.45f))
                drawCircle(Color(0xFF0047A0), radius = h * 0.24f, center = Offset(w * 0.5f, h * 0.56f))
            }
            "turkey" -> {
                drawRect(Color(0xFFE30A17))
                drawCircle(Color.White, radius = h * 0.26f, center = Offset(w * 0.42f, h * 0.5f))
                drawCircle(Color(0xFFE30A17), radius = h * 0.20f, center = Offset(w * 0.48f, h * 0.5f))
                drawCircle(Color.White, radius = h * 0.08f, center = Offset(w * 0.65f, h * 0.5f))
            }
            "brazil" -> {
                drawRect(Color(0xFF009B3A))
                val diamond = Path().apply {
                    moveTo(w * 0.5f, h * 0.14f)
                    lineTo(w * 0.86f, h * 0.5f)
                    lineTo(w * 0.5f, h * 0.86f)
                    lineTo(w * 0.14f, h * 0.5f)
                    close()
                }
                drawPath(diamond, Color(0xFFFEDF00))
                drawCircle(Color(0xFF002776), radius = h * 0.19f, center = Offset(w * 0.5f, h * 0.5f))
            }
            "russia" -> {
                drawRect(Color.White, size = Size(w, h / 3f))
                drawRect(Color(0xFF0039A6), topLeft = Offset(0f, h / 3f), size = Size(w, h / 3f))
                drawRect(Color(0xFFD52B1E), topLeft = Offset(0f, 2f * h / 3f), size = Size(w, h / 3f))
            }
            else -> { // United States
                for (i in 0 until 7) {
                    val c = if (i % 2 == 0) Color(0xFFB22234) else Color.White
                    drawRect(c, topLeft = Offset(0f, i * (h / 7f)), size = Size(w, h / 7f + 0.5f))
                }
                drawRect(Color(0xFF3C3B6E), size = Size(w * 0.46f, h * 0.57f))
            }
        }
    }
}

/**
 * Custom Blue-Gold Shield Checkmark Badge displayed strictly before assigned Room Admins' usernames.
 */
@Composable
fun RoomAdminShieldBadge(
    modifier: Modifier = Modifier,
    size: Dp = 15.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val shield = Path().apply {
            moveTo(w * 0.50f, h * 0.05f)
            lineTo(w * 0.90f, h * 0.22f)
            lineTo(w * 0.86f, h * 0.60f)
            quadraticTo(w * 0.78f, h * 0.84f, w * 0.50f, h * 0.96f)
            quadraticTo(w * 0.22f, h * 0.84f, w * 0.14f, h * 0.60f)
            lineTo(w * 0.10f, h * 0.22f)
            close()
        }
        // Royal blue fill
        drawPath(
            path = shield,
            brush = Brush.verticalGradient(
                listOf(Color(0xFF32A2FF), Color(0xFF0057D8), Color(0xFF002E8A))
            )
        )
        // Golden border
        drawPath(
            path = shield,
            brush = Brush.linearGradient(
                listOf(Color(0xFFFFEE75), Color(0xFFFFB300), Color(0xFFFFE45E))
            ),
            style = Stroke(width = (w * 0.12f).coerceAtLeast(1.4f))
        )
        // White crisp checkmark
        val check = Path().apply {
            moveTo(w * 0.30f, h * 0.52f)
            lineTo(w * 0.45f, h * 0.68f)
            lineTo(w * 0.73f, h * 0.36f)
        }
        drawPath(
            path = check,
            color = Color.White,
            style = Stroke(
                width = (w * 0.14f).coerceAtLeast(1.6f),
                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                join = androidx.compose.ui.graphics.StrokeJoin.Round
            )
        )
    }
}

/**
 * Subtle animated pulsing LIVE indicator badge for active room cards on the Home feed.
 */
@Composable
fun LivePulseBadge(
    modifier: Modifier = Modifier,
    label: String = "LIVE",
    accentColor: Color = Color(0xFF00FFB2)
) {
    val transition = rememberInfiniteTransition(label = "live_badge_pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )
    val pulseRadius by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_scale"
    )
    Surface(
        shape = RoundedCornerShape(50),
        color = DeepNavyBg.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.75f * pulseAlpha)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier.size(9.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size((7.dp.value * pulseRadius).dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.35f * pulseAlpha))
                )
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    letterSpacing = 0.5.sp
                ),
                color = accentColor,
                fontWeight = FontWeight.Black
            )
        }
    }
}



