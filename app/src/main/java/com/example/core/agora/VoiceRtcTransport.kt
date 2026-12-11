package com.example.core.agora

import android.content.Context
import io.agora.rtc2.ChannelMediaOptions
import io.agora.rtc2.Constants
import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine
import io.agora.rtc2.RtcEngineConfig
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArraySet

interface VoiceTransportListener {
    fun onJoinChannelSuccess(channel: String, uid: Int)
    fun onLeaveChannel()
    fun onUserJoined(uid: Int)
    fun onUserOffline(uid: Int, reason: Int)
    fun onConnectionStateChanged(status: AgoraConnectionStatus, reasonCode: Int)
    fun onAudioVolumeIndication(localVolume: Int, speakingRemoteUids: Set<Int>)
    fun onTokenPrivilegeWillExpire()
    fun onRequestToken()
    fun onError(code: Int, message: String)
}

interface VoiceRtcTransport {
    val isFallbackMode: Boolean
    fun initialize(appId: String, listener: VoiceTransportListener): Result<Unit>
    fun joinChannel(token: String?, channelId: String, uid: Int, role: VoiceRoomRole): Int
    fun leaveChannel(): Int
    fun updateRole(role: VoiceRoomRole, publishMic: Boolean): Int
    fun muteLocalAudio(muted: Boolean): Int
    fun muteAllRemoteAudio(muted: Boolean): Int
    fun renewToken(token: String): Int
    fun destroy()
}

/**
 * Production Voice-Only Agora RTC SDK transport (`io.agora.rtc:voice-sdk` / `io.agora.rtc2.*`).
 * Strictly audio-only: video modules and camera tracks are never enabled or published.
 */
class AgoraSdkVoiceTransport(
    private val context: Context
) : VoiceRtcTransport {

    override val isFallbackMode: Boolean = false
    private var rtcEngine: RtcEngine? = null
    private var listener: VoiceTransportListener? = null

    private val eventHandler = object : IRtcEngineEventHandler() {
        override fun onJoinChannelSuccess(channel: String?, uid: Int, elapsed: Int) {
            listener?.onJoinChannelSuccess(channel.orEmpty(), uid)
        }

        override fun onLeaveChannel(stats: RtcStats?) {
            listener?.onLeaveChannel()
        }

        override fun onUserJoined(uid: Int, elapsed: Int) {
            listener?.onUserJoined(uid)
        }

        override fun onUserOffline(uid: Int, reason: Int) {
            listener?.onUserOffline(uid, reason)
        }

        override fun onConnectionStateChanged(state: Int, reason: Int) {
            val mapped = when (state) {
                Constants.CONNECTION_STATE_DISCONNECTED -> AgoraConnectionStatus.DISCONNECTED
                Constants.CONNECTION_STATE_CONNECTING -> AgoraConnectionStatus.CONNECTING
                Constants.CONNECTION_STATE_CONNECTED -> AgoraConnectionStatus.CONNECTED
                Constants.CONNECTION_STATE_RECONNECTING -> AgoraConnectionStatus.RECONNECTING
                Constants.CONNECTION_STATE_FAILED -> AgoraConnectionStatus.CONNECTION_LOST
                else -> AgoraConnectionStatus.CONNECTION_LOST
            }
            listener?.onConnectionStateChanged(mapped, reason)
        }

        override fun onAudioVolumeIndication(speakers: Array<out AudioVolumeInfo>?, totalVolume: Int) {
            var localVol = 0
            val remoteSpeakers = mutableSetOf<Int>()
            speakers?.forEach { info ->
                if (info.uid == 0) {
                    localVol = info.volume
                } else if (info.volume >= 12) {
                    remoteSpeakers.add(info.uid)
                }
            }
            listener?.onAudioVolumeIndication(localVol, remoteSpeakers)
        }

        override fun onTokenPrivilegeWillExpire(token: String?) {
            listener?.onTokenPrivilegeWillExpire()
        }

        override fun onRequestToken() {
            listener?.onRequestToken()
        }

        override fun onError(err: Int) {
            listener?.onError(err, "Agora Voice SDK error code $err")
        }
    }

    override fun initialize(appId: String, listener: VoiceTransportListener): Result<Unit> {
        this.listener = listener
        if (rtcEngine != null) return Result.success(Unit)
        return try {
            val config = RtcEngineConfig().apply {
                mContext = context.applicationContext
                mAppId = appId
                mEventHandler = eventHandler
                mChannelProfile = Constants.CHANNEL_PROFILE_LIVE_BROADCASTING
            }
            val engine = RtcEngine.create(config)
                ?: return Result.failure(IllegalStateException("RtcEngine.create returned null"))
            engine.setChannelProfile(Constants.CHANNEL_PROFILE_LIVE_BROADCASTING)
            engine.enableAudio()
            engine.setAudioProfile(
                Constants.AUDIO_PROFILE_MUSIC_STANDARD,
                Constants.AUDIO_SCENARIO_CHATROOM
            )
            engine.setDefaultAudioRoutetoSpeakerphone(true)
            engine.enableAudioVolumeIndication(220, 3, true)
            rtcEngine = engine
            Result.success(Unit)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    override fun joinChannel(token: String?, channelId: String, uid: Int, role: VoiceRoomRole): Int {
        val engine = rtcEngine ?: return -1
        val canSpeak = role.canBroadcast
        engine.setClientRole(
            if (canSpeak) Constants.CLIENT_ROLE_BROADCASTER else Constants.CLIENT_ROLE_AUDIENCE
        )
        val options = ChannelMediaOptions().apply {
            channelProfile = Constants.CHANNEL_PROFILE_LIVE_BROADCASTING
            clientRoleType = if (canSpeak) {
                Constants.CLIENT_ROLE_BROADCASTER
            } else {
                Constants.CLIENT_ROLE_AUDIENCE
            }
            autoSubscribeAudio = true
            publishMicrophoneTrack = canSpeak
        }
        return engine.joinChannel(token.orEmpty(), channelId, uid, options)
    }

    override fun leaveChannel(): Int {
        return rtcEngine?.leaveChannel() ?: 0
    }

    override fun updateRole(role: VoiceRoomRole, publishMic: Boolean): Int {
        val engine = rtcEngine ?: return -1
        val canBroadcast = role.canBroadcast
        val rtcRole = if (canBroadcast) {
            Constants.CLIENT_ROLE_BROADCASTER
        } else {
            Constants.CLIENT_ROLE_AUDIENCE
        }
        engine.setClientRole(rtcRole)
        val options = ChannelMediaOptions().apply {
            clientRoleType = rtcRole
            autoSubscribeAudio = true
            publishMicrophoneTrack = canBroadcast && publishMic
        }
        return engine.updateChannelMediaOptions(options)
    }

    override fun muteLocalAudio(muted: Boolean): Int {
        return rtcEngine?.muteLocalAudioStream(muted) ?: -1
    }

    override fun muteAllRemoteAudio(muted: Boolean): Int {
        return rtcEngine?.muteAllRemoteAudioStreams(muted) ?: -1
    }

    override fun renewToken(token: String): Int {
        return rtcEngine?.renewToken(token) ?: -1
    }

    override fun destroy() {
        runCatching { rtcEngine?.leaveChannel() }
        rtcEngine = null
        runCatching { RtcEngine.destroy() }
        listener = null
    }
}

/**
 * Deterministic multi-user voice channel router used when:
 * 1) Native libagora-rtc-sdk.so binaries cannot load on JVM (Robolectric tests), or
 * 2) Demo Mode runs locally without an AGORA_APP_ID / remote token server configured.
 * Supports multiple concurrent clients joining the same channelId, broadcasting role switches,
 * mute states, and simulated network disconnects/reconnections across clients.
 */
class InProcessMultiUserVoiceTransport : VoiceRtcTransport {

    override val isFallbackMode: Boolean = true

    data class ChannelPeer(
        val uid: Int,
        val role: VoiceRoomRole,
        val micMuted: Boolean,
        val speakerMuted: Boolean,
        val transport: InProcessMultiUserVoiceTransport
    )

    companion object {
        private val channels = ConcurrentHashMap<String, ConcurrentHashMap<Int, ChannelPeer>>()

        fun clearAllChannels() {
            channels.clear()
        }

        fun getChannelPeers(channelId: String): List<ChannelPeer> {
            return channels[channelId]?.values?.toList().orEmpty()
        }
    }

    private var listener: VoiceTransportListener? = null
    private var currentChannelId: String? = null
    private var currentUid: Int = 0
    private var currentRole: VoiceRoomRole = VoiceRoomRole.AUDIENCE
    private var localMuted: Boolean = true
    private var remoteAudioMuted: Boolean = false
    private val knownRemoteUids = CopyOnWriteArraySet<Int>()

    override fun initialize(appId: String, listener: VoiceTransportListener): Result<Unit> {
        this.listener = listener
        return Result.success(Unit)
    }

    override fun joinChannel(token: String?, channelId: String, uid: Int, role: VoiceRoomRole): Int {
        if (channelId != currentChannelId && currentChannelId != null) {
            leaveChannel()
        }
        currentChannelId = channelId
        currentUid = uid
        currentRole = role
        localMuted = !role.canBroadcast
        val roomMap = channels.getOrPut(channelId) { ConcurrentHashMap() }
        val existingPeers = roomMap.values.filter { it.uid != uid }
        roomMap[uid] = ChannelPeer(uid, role, localMuted, remoteAudioMuted, this)

        listener?.onConnectionStateChanged(AgoraConnectionStatus.CONNECTING, 0)
        listener?.onJoinChannelSuccess(channelId, uid)
        listener?.onConnectionStateChanged(AgoraConnectionStatus.CONNECTED, 0)

        existingPeers.forEach { peer ->
            knownRemoteUids.add(peer.uid)
            listener?.onUserJoined(peer.uid)
            peer.transport.notifyRemoteJoined(uid)
        }
        return 0
    }

    private fun notifyRemoteJoined(uid: Int) {
        if (uid == currentUid) return
        knownRemoteUids.add(uid)
        listener?.onUserJoined(uid)
        emitCurrentSpeakingSnapshot()
    }

    private fun notifyRemoteLeft(uid: Int) {
        knownRemoteUids.remove(uid)
        listener?.onUserOffline(uid, 0)
        emitCurrentSpeakingSnapshot()
    }

    private fun emitCurrentSpeakingSnapshot() {
        val chId = currentChannelId ?: return
        val roomMap = channels[chId] ?: return
        val speakingRemotes = if (remoteAudioMuted) {
            emptySet()
        } else {
            roomMap.values
                .filter { it.uid != currentUid && it.role.canBroadcast && !it.micMuted }
                .map { it.uid }
                .toSet()
        }
        val localVol = if (currentRole.canBroadcast && !localMuted) 95 else 0
        listener?.onAudioVolumeIndication(localVol, speakingRemotes)
    }

    override fun leaveChannel(): Int {
        val chId = currentChannelId ?: return 0
        val uid = currentUid
        val roomMap = channels[chId]
        roomMap?.remove(uid)
        roomMap?.values?.forEach { peer ->
            peer.transport.notifyRemoteLeft(uid)
        }
        if (roomMap?.isEmpty() == true) {
            channels.remove(chId)
        }
        currentChannelId = null
        knownRemoteUids.clear()
        listener?.onConnectionStateChanged(AgoraConnectionStatus.DISCONNECTED, 0)
        listener?.onLeaveChannel()
        return 0
    }

    override fun updateRole(role: VoiceRoomRole, publishMic: Boolean): Int {
        currentRole = role
        localMuted = !role.canBroadcast || !publishMic
        val chId = currentChannelId ?: return 0
        channels[chId]?.let { roomMap ->
            roomMap[currentUid] = ChannelPeer(currentUid, role, localMuted, remoteAudioMuted, this)
            roomMap.values.forEach { it.transport.emitCurrentSpeakingSnapshot() }
        }
        return 0
    }

    override fun muteLocalAudio(muted: Boolean): Int {
        localMuted = muted
        val chId = currentChannelId ?: return 0
        channels[chId]?.let { roomMap ->
            roomMap[currentUid] = ChannelPeer(currentUid, currentRole, localMuted, remoteAudioMuted, this)
            roomMap.values.forEach { it.transport.emitCurrentSpeakingSnapshot() }
        }
        return 0
    }

    override fun muteAllRemoteAudio(muted: Boolean): Int {
        remoteAudioMuted = muted
        val chId = currentChannelId ?: return 0
        channels[chId]?.let { roomMap ->
            roomMap[currentUid] = ChannelPeer(currentUid, currentRole, localMuted, remoteAudioMuted, this)
        }
        emitCurrentSpeakingSnapshot()
        return 0
    }

    override fun renewToken(token: String): Int = 0

    fun simulateNetworkLost() {
        listener?.onConnectionStateChanged(AgoraConnectionStatus.CONNECTION_LOST, 9)
    }

    fun simulateNetworkReconnecting() {
        listener?.onConnectionStateChanged(AgoraConnectionStatus.RECONNECTING, 1)
    }

    fun simulateNetworkRecovered() {
        listener?.onConnectionStateChanged(AgoraConnectionStatus.CONNECTED, 0)
        emitCurrentSpeakingSnapshot()
    }

    fun simulateTokenWillExpire() {
        listener?.onTokenPrivilegeWillExpire()
    }

    override fun destroy() {
        leaveChannel()
        listener = null
    }
}
