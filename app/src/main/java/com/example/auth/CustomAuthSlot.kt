package com.example.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassCard
import com.example.ui.components.PartyStayBackdrop
import com.example.ui.components.PartyStayLogoMark
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.TextSecondary

/**
 * Plug-in entry point for your future custom Login & Registration UI.
 * Never displayed while [AuthConfig.DEMO_MODE_ACTIVE] is true.
 */
@Composable
fun CustomAuthSlotScreen(
    onContinueInDemo: () -> Unit
) {
    PartyStayBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = GoldBorder) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PartyStayLogoMark(size = 56.dp, showTitle = true)
                    Text(
                        text = "Custom Login Module Slot",
                        style = MaterialTheme.typography.titleLarge,
                        color = GoldPrimary
                    )
                    Text(
                        text = "Integrate your custom registration & sign-in UI here when ready.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Button(
                        onClick = onContinueInDemo,
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = DeepNavyBg),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Enter Demo Mode", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
