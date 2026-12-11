package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.auth.DemoSessionGateway
import com.example.data.demo.DemoPartyRepository
import com.example.ui.navigation.PartyStayApp
import com.example.ui.theme.PartyStayTheme

class MainActivity : ComponentActivity() {
    private var pendingDeepLinkRoomId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        pendingDeepLinkRoomId = extractDeepLinkRoomId(intent)
        val sessionGateway = DemoSessionGateway()
        val demoRepository = DemoPartyRepository(applicationContext)
        setContent {
            PartyStayTheme {
                PartyStayApp(
                    sessionGateway = sessionGateway,
                    demoRepository = demoRepository,
                    deepLinkRoomId = pendingDeepLinkRoomId,
                    onDeepLinkConsumed = { pendingDeepLinkRoomId = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractDeepLinkRoomId(intent)?.let { roomId ->
            pendingDeepLinkRoomId = roomId
        }
    }

    private fun extractDeepLinkRoomId(intent: Intent?): String? {
        val data = intent?.data ?: return null
        val scheme = data.scheme?.lowercase() ?: return null
        return when (scheme) {
            "partystay" -> {
                if (data.host.equals("room", ignoreCase = true)) {
                    data.pathSegments.firstOrNull()?.takeIf { it.isNotBlank() }
                } else null
            }
            "https", "http" -> {
                val segments = data.pathSegments
                if (data.host.equals("partystay.app", ignoreCase = true) && segments.size >= 2 && segments[0] == "room") {
                    segments[1].takeIf { it.isNotBlank() }
                } else null
            }
            else -> null
        }
    }
}
