package com.example

import android.Manifest
import android.app.Application
import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ApplicationProvider
import com.example.auth.AuthConfig
import com.example.core.agora.AgoraConnectionStatus
import com.example.core.agora.AgoraRtcVoiceController
import com.example.core.agora.AgoraTokenClient
import com.example.core.agora.AgoraTokenFetcher
import com.example.core.agora.AgoraTokenResponse
import com.example.core.agora.InProcessMultiUserVoiceTransport
import com.example.core.agora.VoiceRoomRole
import com.example.data.demo.DemoPartyRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AgoraVoiceIntegrationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private lateinit var appContext: Application

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext()
        InProcessMultiUserVoiceTransport.clearAllChannels()
        shadowOf(appContext).grantPermissions(Manifest.permission.RECORD_AUDIO)
    }

    @After
    fun tearDown() {
        InProcessMultiUserVoiceTransport.clearAllChannels()
    }

    private fun fakeFetcher(
        configured: Boolean = true,
        failWith: Throwable? = null,
        onFetch: ((channel: String, uid: String, role: VoiceRoomRole, renewal: Boolean) -> Unit)? = null
    ): AgoraTokenFetcher = object : AgoraTokenFetcher {
        override val isBackendConfigured: Boolean = configured

        override suspend fun fetchToken(
            channelName: String,
            userId: String,
            role: VoiceRoomRole,
            isRenewal: Boolean
        ): Result<AgoraTokenResponse> {
            onFetch?.invoke(channelName, userId, role, isRenewal)
            if (failWith != null) return Result.failure(failWith)
            return Result.success(
                AgoraTokenResponse(
                    token = "agora_test_token_${channelName}_${if (isRenewal) "renew" else "init"}",
                    channelName = channelName,
                    uid = AgoraTokenClient.computeAgoraUid(userId),
                    partyRole = role,
                    rtcRole = if (role.canBroadcast) "PUBLISHER" else "SUBSCRIBER",
                    expiresAtEpochSec = (System.currentTimeMillis() / 1000L) + 3600L,
                    activeConcurrentUsers = 2,
                    maxConcurrentUsers = 1000
                )
            )
        }

        override suspend fun notifyDisconnect(channelName: String, userId: String) = Unit
    }

    @Test
    fun `two or more concurrent devices join same audio room with channel isolation and live speaker detection`() {
        runBlocking {
        val hostController = AgoraRtcVoiceController(
            context = appContext,
            tokenFetcher = fakeFetcher(),
            transportFactory = { _, _ -> InProcessMultiUserVoiceTransport() },
            observeConnectivity = false
        )
        val speakerController = AgoraRtcVoiceController(
            context = appContext,
            tokenFetcher = fakeFetcher(),
            transportFactory = { _, _ -> InProcessMultiUserVoiceTransport() },
            observeConnectivity = false
        )
        val otherRoomController = AgoraRtcVoiceController(
            context = appContext,
            tokenFetcher = fakeFetcher(),
            transportFactory = { _, _ -> InProcessMultiUserVoiceTransport() },
            observeConnectivity = false
        )

        val hostRtcUid = AgoraTokenClient.computeAgoraUid("demo_host_tanim")
        val speakerRtcUid = AgoraTokenClient.computeAgoraUid("demo_user_riya")
        val outsiderRtcUid = AgoraTokenClient.computeAgoraUid("demo_user_mahira")

        hostController.joinRoomChannel("room_alpha", "demo_host_tanim", VoiceRoomRole.HOST, seatMuted = false, isDemoMode = false)
        speakerController.joinRoomChannel("room_alpha", "demo_user_riya", VoiceRoomRole.SPEAKER, seatMuted = false, isDemoMode = false)
        otherRoomController.joinRoomChannel("room_beta", "demo_user_mahira", VoiceRoomRole.HOST, seatMuted = false, isDemoMode = false)

        delay(120)

        // Both devices connected to room_alpha see each other and NEVER leak room_beta
        assertEquals(AgoraConnectionStatus.CONNECTED, hostController.state.value.connectionStatus)
        assertEquals(AgoraConnectionStatus.CONNECTED, speakerController.state.value.connectionStatus)
        assertTrue(speakerRtcUid in hostController.state.value.remoteAudioUids)
        assertTrue(hostRtcUid in speakerController.state.value.remoteAudioUids)
        assertFalse(outsiderRtcUid in hostController.state.value.remoteAudioUids)
        assertTrue(otherRoomController.state.value.remoteAudioUids.isEmpty())

        // Speaker active voice shows up in host's activeSpeakerUids, disappears when speaker mutes mic
        assertTrue(speakerRtcUid in hostController.state.value.activeSpeakerUids)
        speakerController.setMicMuted(true)
        delay(60)
        assertTrue(speakerController.state.value.isMicMuted)
        assertFalse(speakerRtcUid in hostController.state.value.activeSpeakerUids)

        // When host mutes speaker audio output, active remote audio stream alerts clear locally
        hostController.setSpeakerMuted(true)
        assertTrue(hostController.state.value.isSpeakerMuted)

        hostController.release()
        speakerController.release()
        otherRoomController.release()
        }
    }

    @Test
    fun `mic permission gating, role transitions, disconnect reconnect, token renewal, and capacity errors`() {
        runBlocking {
        // 1. Revoke permission first -> mic remains muted even when seated
        shadowOf(appContext).denyPermissions(Manifest.permission.RECORD_AUDIO)

        var renewalCalled = false
        val fetcher = fakeFetcher(configured = true) { _, _, _, renewal ->
            if (renewal) renewalCalled = true
        }
        val controller = AgoraRtcVoiceController(
            context = appContext,
            tokenFetcher = fetcher,
            transportFactory = { _, _ -> InProcessMultiUserVoiceTransport() },
            appIdProvider = { "valid_test_app_id" },
            observeConnectivity = false
        )

        controller.joinRoomChannel("room_stage", "demo_user_riya", VoiceRoomRole.AUDIENCE, seatMuted = true, isDemoMode = false)
        delay(80)
        assertEquals(VoiceRoomRole.AUDIENCE, controller.state.value.role)
        assertTrue(controller.state.value.isMicMuted)
        assertFalse(controller.state.value.hasMicPermission)

        // Promoted to Speaker on unmuted seat while permission still denied -> stays muted
        controller.syncRoomRoleAndMic(VoiceRoomRole.SPEAKER, seatMuted = false)
        assertTrue(controller.state.value.isMicMuted)

        // Grant permission dynamically -> mic unmutes automatically
        shadowOf(appContext).grantPermissions(Manifest.permission.RECORD_AUDIO)
        controller.refreshMicPermission(true)
        assertTrue(controller.state.value.hasMicPermission)
        assertFalse(controller.state.value.isMicMuted)

        // Promoted to Co-Host
        controller.syncRoomRoleAndMic(VoiceRoomRole.CO_HOST, seatMuted = false)
        assertEquals(VoiceRoomRole.CO_HOST, controller.state.value.role)

        // Network drop -> Reconnecting -> Recovered
        val transport = controller.currentTransportForTest() as InProcessMultiUserVoiceTransport
        transport.simulateNetworkLost()
        assertEquals(AgoraConnectionStatus.CONNECTION_LOST, controller.state.value.connectionStatus)
        assertNotNull(controller.state.value.lastError)

        transport.simulateNetworkReconnecting()
        assertEquals(AgoraConnectionStatus.RECONNECTING, controller.state.value.connectionStatus)

        transport.simulateNetworkRecovered()
        assertEquals(AgoraConnectionStatus.CONNECTED, controller.state.value.connectionStatus)

        // Token expiry renewal
        transport.simulateTokenWillExpire()
        delay(80)
        assertTrue(renewalCalled)

        // Capacity / Token Error propagation
        val failingController = AgoraRtcVoiceController(
            context = appContext,
            tokenFetcher = fakeFetcher(
                configured = true,
                failWith = IllegalStateException("Voice server reached concurrent capacity (1000 users).")
            ),
            transportFactory = { _, _ -> InProcessMultiUserVoiceTransport() },
            observeConnectivity = false
        )
        failingController.joinRoomChannel("room_full", "demo_user_riya", VoiceRoomRole.AUDIENCE, seatMuted = true, isDemoMode = false)
        delay(80)
        assertEquals(AgoraConnectionStatus.ERROR, failingController.state.value.connectionStatus)
        assertTrue(failingController.state.value.lastError?.message?.contains("1000") == true)

        controller.release()
        failingController.release()
        }
    }

    @Test
    fun `repository and UI verify voice status indicator, speaker toggle, and Co-Host assignment`() {
        runBlocking {
        // Verify Co-Host persistence in Room repository (owner allowed, non-owner denied)
        val repo = DemoPartyRepository(appContext)
        repo.ensureSeeded()
        val roomId = "demo_room_royal"
        val nonOwnerAttempt = repo.setRoomCoHost(roomId, actorUid = "demo_user_fatema", targetUid = "demo_user_pakhi", assign = true)
        assertTrue(nonOwnerAttempt.isFailure)

        val ownerAssign = repo.setRoomCoHost(roomId, actorUid = AuthConfig.DEMO_HOST_UID, targetUid = "demo_user_pakhi", assign = true)
        assertTrue(ownerAssign.isSuccess)
        val updatedRoom = repo.observeRoom(roomId).first()
        assertTrue("demo_user_pakhi" in updatedRoom?.coHostIds.orEmpty())

        // Reset back so UI test assigns Co-Host interactively inside VoiceRoomScreen
        repo.setRoomCoHost(roomId, actorUid = AuthConfig.DEMO_HOST_UID, targetUid = "demo_user_pakhi", assign = false)

        // Enter room in UI
        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithText("Bangladesh Rooms (Your Country)").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("home_list").performScrollToIndex(4)
        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithTag("room_card_demo_room_royal").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("room_card_demo_room_royal").performClick()

        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithTag("room_audio_status_pill").fetchSemanticsNodes().isNotEmpty()
        }

        // Verify live audio status pill and speaker mute toggle
        composeRule.onNodeWithTag("room_audio_status_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("room_audio_status_pill").assertTextContains("Host", substring = true)

        composeRule.onNodeWithTag("room_speaker_toggle").performClick()
        composeRule.waitForIdle()

        // Open Online Participants sheet and assign Co-Host
        composeRule.onNodeWithTag("room_online_count_pill").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("online_toggle_cohost_demo_user_pakhi").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("online_role_badge_${AuthConfig.DEMO_HOST_UID}", useUnmergedTree = true)
            .assertTextContains("HOST", substring = true)
        composeRule.onNodeWithTag("online_toggle_cohost_demo_user_pakhi").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("online_role_badge_demo_user_pakhi", useUnmergedTree = true)
                .fetchSemanticsNodes()
                .any { node ->
                    node.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }
                        .any { it.text.contains("CO-HOST") }
                }
        }
        composeRule.onNodeWithTag("online_role_badge_demo_user_pakhi", useUnmergedTree = true)
            .assertTextContains("CO-HOST", substring = true)
        composeRule.onNodeWithTag("online_toggle_cohost_demo_user_pakhi")
            .assertTextContains("Remove Co-Host", substring = true)
        }
    }
}
