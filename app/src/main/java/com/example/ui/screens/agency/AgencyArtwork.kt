package com.example.ui.screens.agency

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import java.util.Locale

object AgencyColors {
    val PureBlack = Color(0xFF05020A)
    val DeepPurple = Color(0xFF1B0638)
    val CardPurple = Color(0xFF140529)
    val NeonPurple = Color(0xFFA855F7)
    val NeonPurpleGlow = Color(0xFFD946EF)
    val RoyalGold = Color(0xFFFACC15)
    val DeepGold = Color(0xFFD97706)
    val GoldText = Color(0xFFFDE047)
    val EmeraldOnline = Color(0xFF22C55E)
    val CyanAccent = Color(0xFF22D3EE)
    val CrimsonAlert = Color(0xFFF43F5E)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextMuted = Color(0xFFCBD5E1)
}

fun formatUsdCents(cents: Long): String {
    val dollars = cents / 100.0
    return String.format(Locale.US, "$%.2f", dollars)
}

fun formatCompactCoins(value: Long): String = when {
    value >= 1_000_000L -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
    value >= 1_000L -> String.format(Locale.US, "%.1fK", value / 1_000.0)
    else -> value.toString()
}

@Composable
fun AgencyNeonBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        AgencyColors.PureBlack,
                        AgencyColors.DeepPurple,
                        AgencyColors.PureBlack
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
                brush = Brush.linearGradient(
                    listOf(
                        Color.Transparent,
                        AgencyColors.NeonPurple.copy(alpha = 0.28f),
                        Color.Transparent
                    )
                ),
                start = Offset(0f, size.height * 0.22f),
                end = Offset(size.width, size.height * 0.05f),
                strokeWidth = 110f
            )
            drawLine(
                brush = Brush.linearGradient(
                    listOf(
                        Color.Transparent,
                        AgencyColors.NeonPurpleGlow.copy(alpha = 0.16f),
                        Color.Transparent
                    )
                ),
                start = Offset(0f, size.height * 0.78f),
                end = Offset(size.width, size.height * 0.56f),
                strokeWidth = 140f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AgencyColors.RoyalGold.copy(alpha = 0.11f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.12f),
                    radius = size.width * 0.6f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.12f),
                radius = size.width * 0.6f
            )
        }
        content()
    }
}

@Composable
fun AgencyGoldenCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    borderColor: Color = AgencyColors.RoyalGold.copy(alpha = 0.7f),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = AgencyColors.CardPurple.copy(alpha = 0.9f),
        border = BorderStroke(1.2.dp, borderColor),
        shadowElevation = 6.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun AgencyMascotCrest(size: Dp = 44.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(AgencyColors.RoyalGold.copy(alpha = 0.35f), AgencyColors.DeepPurple)
                )
            )
            .border(1.8.dp, AgencyColors.RoyalGold, CircleShape)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_party_stay_fox_icon_1796667990725),
            contentDescription = "Party Stay Mascot",
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun AgencySubPageTopBar(
    title: String,
    onBack: () -> Unit,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(AgencyColors.DeepPurple.copy(alpha = 0.85f))
                    .border(1.dp, AgencyColors.RoyalGold.copy(alpha = 0.65f), CircleShape)
                    .testTag("agency_subpage_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = AgencyColors.RoyalGold
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = AgencyColors.RoyalGold,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailing()
    }
}

@Composable
fun AgencyStatusPill(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.7f))
    ) {
        Text(
            text = label.uppercase(Locale.US),
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}
