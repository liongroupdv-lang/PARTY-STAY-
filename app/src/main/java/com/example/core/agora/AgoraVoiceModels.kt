package com.example.core.agora

enum class VoiceRoomRole(val label: String) {
    HOST("Host"),
    CO_HOST("Co-Host"),
    SPEAKER("Speaker"),
    AUDIENCE("Audience");

    val canBroadcast: Boolean
        get() = this == HOST || this == CO_HOST || this == SPEAKER
}

enum class AgoraConnectionStatus(val label: String) {
    DISCONNECTED("Disconnected"),
    FETCHING_TOKEN("Securing Token"),
    CONNECTING("Connecting"),
    CONNECTED("Live Audio"),
    RECONNECTING("Reconnecting"),
    CONNECTION_LOST("Connection Lost"),
    ERROR("Audio Error")
}

data class AgoraTokenResponse(
    val token: String,
    val channelName: String,
    val uid: Int,
    val partyRole: VoiceRoomRole,
    val rtcRole: String,
    val expiresAtEpochSec: Long,
    val activeConcurrentUsers: Int = 0,
    val maxConcurrentUsers: Int = 1000
)

data class AgoraAudioError(
    val code: Int,
    val message: String,
    val recoverable: Boolean = true
)

data class AgoraVoiceState(
    val channelId: String? = null,
    val localRtcUid: Int = 0,
    val role: VoiceRoomRole = VoiceRoomRole.AUDIENCE,
    val connectionStatus: AgoraConnectionStatus = AgoraConnectionStatus.DISCONNECTED,
    val isMicMuted: Boolean = true,
    val isSpeakerMuted: Boolean = false,
    val hasMicPermission: Boolean = false,
    val isNetworkAvailable: Boolean = true,
    val usingFallbackEngine: Boolean = false,
    val remoteAudioUids: Set<Int> = emptySet(),
    val activeSpeakerUids: Set<Int> = emptySet(),
    val localVolumeLevel: Int = 0,
    val activeConcurrentUsers: Int = 0,
    val maxConcurrentUsers: Int = 1000,
    val statusDetail: String = "Standby",
    val lastError: AgoraAudioError? = null
) {
    val isInChannel: Boolean
        get() = !channelId.isNullOrBlank() &&
            (connectionStatus == AgoraConnectionStatus.CONNECTED ||
                connectionStatus == AgoraConnectionStatus.RECONNECTING ||
                connectionStatus == AgoraConnectionStatus.CONNECTING)
}
