package com.example.core.agora

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AgoraRtcVoiceController(
    private val context: Context,
    private val tokenFetcher: AgoraTokenFetcher = AgoraTokenClient(),
    private val transportFactory: (Context, Boolean) -> VoiceRtcTransport = { ctx, useRealSdk ->
        if (useRealSdk) AgoraSdkVoiceTransport(ctx) else InProcessMultiUserVoiceTransport()
    },
    private val appIdProvider: () -> String = { BuildConfig.AGORA_APP_ID.trim() },
    private val observeConnectivity: Boolean = true
) : VoiceTransportListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(
        AgoraVoiceState(
            hasMicPermission = checkMicPermission()
        )
    )
    val state: StateFlow<AgoraVoiceState> = _state.asStateFlow()

    private var activeTransport: VoiceRtcTransport? = null
    private var desiredChannelId: String? = null
    private var desiredUserId: String = ""
    private var desiredRole: VoiceRoomRole = VoiceRoomRole.AUDIENCE
    private var desiredSeatMuted: Boolean = true
    private var lastIsDemoMode: Boolean = true
    private var lastJoinedToken: String? = null
    private var connectivityCallback: ConnectivityManager.NetworkCallback? = null

    init {
        if (observeConnectivity) {
            registerNetworkCallback()
        }
    }

    private fun checkMicPermission(): Boolean = runCatching {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun refreshMicPermission(granted: Boolean? = null) {
        val hasPerm = granted ?: checkMicPermission()
        _state.update {
            it.copy(
                hasMicPermission = hasPerm,
                isMicMuted = !desiredRole.canBroadcast || desiredSeatMuted || !hasPerm
            )
        }
        if (desiredChannelId != null) {
            applyRoleAndMuteToTransport()
        }
    }

    fun joinRoomChannel(
        channelId: String,
        userId: String,
        role: VoiceRoomRole,
        seatMuted: Boolean,
        isDemoMode: Boolean
    ) {
        val cleanChannel = channelId.trim()
        if (cleanChannel.isBlank() || userId.isBlank()) return

        val previousChannel = desiredChannelId
        desiredChannelId = cleanChannel
        desiredUserId = userId
        desiredRole = role
        desiredSeatMuted = seatMuted
        lastIsDemoMode = isDemoMode

        val hasPerm = checkMicPermission()
        val numericUid = AgoraTokenClient.computeAgoraUid(userId)

        if (previousChannel == cleanChannel &&
            _state.value.localRtcUid == numericUid &&
            activeTransport != null &&
            (_state.value.connectionStatus == AgoraConnectionStatus.CONNECTED ||
                _state.value.connectionStatus == AgoraConnectionStatus.CONNECTING)
        ) {
            syncRoomRoleAndMic(role = role, seatMuted = seatMuted)
            return
        }

        if (previousChannel != null && previousChannel != cleanChannel) {
            activeTransport?.leaveChannel()
        }

        _state.update {
            it.copy(
                channelId = cleanChannel,
                localRtcUid = numericUid,
                role = role,
                hasMicPermission = hasPerm,
                isMicMuted = !role.canBroadcast || seatMuted || !hasPerm,
                remoteAudioUids = emptySet(),
                activeSpeakerUids = emptySet(),
                connectionStatus = AgoraConnectionStatus.FETCHING_TOKEN,
                statusDetail = "Preparing voice session...",
                lastError = null
            )
        }

        scope.launch {
            val appId = appIdProvider()
            val hasConfiguredAppId = AgoraTokenClient.isValidConfiguredValue(appId)
            val hasConfiguredTokenServer = tokenFetcher.isBackendConfigured
            val canUseRealSdk = hasConfiguredAppId && (!isDemoMode || hasConfiguredTokenServer)

            val tokenResponse = if (hasConfiguredTokenServer && !isDemoMode) {
                tokenFetcher.fetchToken(cleanChannel, userId, role, isRenewal = false)
            } else {
                Result.success(
                    AgoraTokenResponse(
                        token = "",
                        channelName = cleanChannel,
                        uid = numericUid,
                        partyRole = role,
                        rtcRole = if (role.canBroadcast) "PUBLISHER" else "SUBSCRIBER",
                        expiresAtEpochSec = 0L
                    )
                )
            }

            if (desiredChannelId != cleanChannel) return@launch

            tokenResponse.onFailure { err ->
                _state.update {
                    it.copy(
                        connectionStatus = AgoraConnectionStatus.ERROR,
                        statusDetail = err.localizedMessage ?: "Token fetch failed",
                        lastError = AgoraAudioError(
                            code = -401,
                            message = err.localizedMessage ?: "Unable to obtain voice room token",
                            recoverable = true
                        )
                    )
                }
                return@launch
            }

            val resolvedToken = tokenResponse.getOrThrow()
            lastJoinedToken = resolvedToken.token
            val transport = obtainOrInitTransport(appId, useRealSdk = canUseRealSdk)
            _state.update {
                it.copy(
                    connectionStatus = AgoraConnectionStatus.CONNECTING,
                    usingFallbackEngine = transport.isFallbackMode,
                    activeConcurrentUsers = resolvedToken.activeConcurrentUsers,
                    maxConcurrentUsers = resolvedToken.maxConcurrentUsers,
                    statusDetail = if (transport.isFallbackMode) "Local Voice Engine" else "Connecting to Agora Voice"
                )
            }

            val rc = transport.joinChannel(
                token = resolvedToken.token.ifBlank { null },
                channelId = cleanChannel,
                uid = resolvedToken.uid,
                role = role
            )
            if (rc != 0) {
                _state.update {
                    it.copy(
                        connectionStatus = AgoraConnectionStatus.ERROR,
                        statusDetail = "Agora join failed ($rc)",
                        lastError = AgoraAudioError(rc, "Agora joinChannel returned $rc", recoverable = true)
                    )
                }
            } else {
                applyRoleAndMuteToTransport()
            }
        }
    }

    private fun obtainOrInitTransport(appId: String, useRealSdk: Boolean): VoiceRtcTransport {
        activeTransport?.let { existing ->
            if (existing.isFallbackMode == !useRealSdk) {
                return existing
            }
            existing.destroy()
            activeTransport = null
        }

        val primary = transportFactory(context, useRealSdk)
        val initRes = primary.initialize(appId.ifBlank { "party_stay_local_demo" }, this)
        if (initRes.isSuccess) {
            activeTransport = primary
            return primary
        }

        Log.w("AgoraVoice", "Primary voice transport unavailable (${initRes.exceptionOrNull()?.message}); using fallback router.")
        val fallback = transportFactory(context, false)
        fallback.initialize(appId.ifBlank { "party_stay_local_demo" }, this)
        activeTransport = fallback
        return fallback
    }

    fun syncRoomRoleAndMic(role: VoiceRoomRole, seatMuted: Boolean) {
        desiredRole = role
        desiredSeatMuted = seatMuted
        val hasPerm = checkMicPermission()
        _state.update {
            it.copy(
                role = role,
                hasMicPermission = hasPerm,
                isMicMuted = !role.canBroadcast || seatMuted || !hasPerm
            )
        }
        applyRoleAndMuteToTransport()
    }

    fun setMicMuted(muted: Boolean) {
        desiredSeatMuted = muted
        val hasPerm = checkMicPermission()
        val effectiveMuted = muted || !desiredRole.canBroadcast || !hasPerm
        _state.update {
            it.copy(
                isMicMuted = effectiveMuted,
                hasMicPermission = hasPerm
            )
        }
        applyRoleAndMuteToTransport()
    }

    fun setSpeakerMuted(muted: Boolean) {
        _state.update { it.copy(isSpeakerMuted = muted) }
        activeTransport?.muteAllRemoteAudio(muted)
    }

    private fun applyRoleAndMuteToTransport() {
        val transport = activeTransport ?: return
        val hasPerm = _state.value.hasMicPermission
        val publishMic = desiredRole.canBroadcast && !desiredSeatMuted && hasPerm
        transport.updateRole(desiredRole, publishMic)
        transport.muteLocalAudio(!publishMic)
        transport.muteAllRemoteAudio(_state.value.isSpeakerMuted)
    }

    fun reconnect() {
        val channelId = desiredChannelId ?: return
        val userId = desiredUserId.ifBlank { return }
        _state.update {
            it.copy(
                connectionStatus = AgoraConnectionStatus.RECONNECTING,
                statusDetail = "Reconnecting audio...",
                lastError = null
            )
        }
        activeTransport?.leaveChannel()
        joinRoomChannel(
            channelId = channelId,
            userId = userId,
            role = desiredRole,
            seatMuted = desiredSeatMuted,
            isDemoMode = lastIsDemoMode
        )
    }

    fun leaveRoomChannel() {
        val departingChannel = desiredChannelId
        val departingUser = desiredUserId
        desiredChannelId = null
        lastJoinedToken = null
        activeTransport?.leaveChannel()
        if (!departingChannel.isNullOrBlank() && departingUser.isNotBlank() && !lastIsDemoMode) {
            scope.launch {
                tokenFetcher.notifyDisconnect(departingChannel, departingUser)
            }
        }
        _state.update {
            AgoraVoiceState(
                hasMicPermission = it.hasMicPermission,
                isNetworkAvailable = it.isNetworkAvailable,
                isSpeakerMuted = it.isSpeakerMuted
            )
        }
    }

    fun currentTransportForTest(): VoiceRtcTransport? = activeTransport

    // --- VoiceTransportListener Callbacks ---

    override fun onJoinChannelSuccess(channel: String, uid: Int) {
        _state.update {
            it.copy(
                channelId = channel,
                localRtcUid = uid,
                connectionStatus = AgoraConnectionStatus.CONNECTED,
                statusDetail = if (it.usingFallbackEngine) "Live Audio (Local)" else "Live HD Voice",
                lastError = null
            )
        }
    }

    override fun onLeaveChannel() {
        if (desiredChannelId == null) {
            _state.update {
                it.copy(
                    channelId = null,
                    connectionStatus = AgoraConnectionStatus.DISCONNECTED,
                    remoteAudioUids = emptySet(),
                    activeSpeakerUids = emptySet(),
                    statusDetail = "Standby"
                )
            }
        }
    }

    override fun onUserJoined(uid: Int) {
        _state.update { it.copy(remoteAudioUids = it.remoteAudioUids + uid) }
    }

    override fun onUserOffline(uid: Int, reason: Int) {
        _state.update {
            it.copy(
                remoteAudioUids = it.remoteAudioUids - uid,
                activeSpeakerUids = it.activeSpeakerUids - uid
            )
        }
    }

    override fun onConnectionStateChanged(status: AgoraConnectionStatus, reasonCode: Int) {
        _state.update { prev ->
            val detail = when (status) {
                AgoraConnectionStatus.CONNECTED -> if (prev.usingFallbackEngine) "Live Audio (Local)" else "Live HD Voice"
                AgoraConnectionStatus.CONNECTING -> "Connecting voice..."
                AgoraConnectionStatus.RECONNECTING -> "Reconnecting audio..."
                AgoraConnectionStatus.CONNECTION_LOST -> "Network dropped • Reconnecting"
                AgoraConnectionStatus.DISCONNECTED -> "Disconnected"
                AgoraConnectionStatus.FETCHING_TOKEN -> "Securing token..."
                AgoraConnectionStatus.ERROR -> prev.statusDetail
            }
            val err = if (status == AgoraConnectionStatus.CONNECTION_LOST) {
                AgoraAudioError(reasonCode, "Audio connection interrupted (reason $reasonCode)", recoverable = true)
            } else if (status == AgoraConnectionStatus.CONNECTED) {
                null
            } else {
                prev.lastError
            }
            prev.copy(connectionStatus = status, statusDetail = detail, lastError = err)
        }
    }

    override fun onAudioVolumeIndication(localVolume: Int, speakingRemoteUids: Set<Int>) {
        _state.update {
            it.copy(
                localVolumeLevel = localVolume,
                activeSpeakerUids = speakingRemoteUids
            )
        }
    }

    override fun onTokenPrivilegeWillExpire() {
        renewActiveToken()
    }

    override fun onRequestToken() {
        renewActiveToken()
    }

    private fun renewActiveToken() {
        val channelId = desiredChannelId ?: return
        val userId = desiredUserId.ifBlank { return }
        if (lastIsDemoMode || !tokenFetcher.isBackendConfigured) return
        scope.launch {
            tokenFetcher.fetchToken(channelId, userId, desiredRole, isRenewal = true)
                .onSuccess { res ->
                    lastJoinedToken = res.token
                    activeTransport?.renewToken(res.token)
                    _state.update {
                        it.copy(
                            activeConcurrentUsers = res.activeConcurrentUsers,
                            maxConcurrentUsers = res.maxConcurrentUsers
                        )
                    }
                }
                .onFailure { err ->
                    _state.update {
                        it.copy(
                            lastError = AgoraAudioError(
                                code = -403,
                                message = err.localizedMessage ?: "Token refresh failed",
                                recoverable = true
                            )
                        )
                    }
                }
        }
    }

    override fun onError(code: Int, message: String) {
        _state.update {
            it.copy(
                connectionStatus = AgoraConnectionStatus.ERROR,
                statusDetail = message,
                lastError = AgoraAudioError(code = code, message = message, recoverable = true)
            )
        }
    }

    private fun registerNetworkCallback() {
        runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    val wasOffline = !_state.value.isNetworkAvailable
                    _state.update { it.copy(isNetworkAvailable = true) }
                    if (wasOffline && desiredChannelId != null &&
                        (_state.value.connectionStatus == AgoraConnectionStatus.CONNECTION_LOST ||
                            _state.value.connectionStatus == AgoraConnectionStatus.ERROR ||
                            _state.value.connectionStatus == AgoraConnectionStatus.DISCONNECTED)
                    ) {
                        scope.launch { reconnect() }
                    }
                }

                override fun onLost(network: Network) {
                    val active = cm.activeNetwork?.let { cm.getNetworkCapabilities(it) }
                    val stillOnline = active?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
                    if (!stillOnline) {
                        _state.update {
                            it.copy(
                                isNetworkAvailable = false,
                                connectionStatus = if (desiredChannelId != null) AgoraConnectionStatus.CONNECTION_LOST else it.connectionStatus,
                                statusDetail = if (desiredChannelId != null) "Waiting for network..." else it.statusDetail
                            )
                        }
                    }
                }
            }
            cm.registerDefaultNetworkCallback(callback)
            connectivityCallback = callback
        }
    }

    fun release() {
        leaveRoomChannel()
        activeTransport?.destroy()
        activeTransport = null
        connectivityCallback?.let { cb ->
            runCatching {
                val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                cm?.unregisterNetworkCallback(cb)
            }
        }
        connectivityCallback = null
        scope.cancel()
    }
}
