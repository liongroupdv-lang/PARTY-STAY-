package com.example.core.agora

import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

interface AgoraTokenFetcher {
    val isBackendConfigured: Boolean
    suspend fun fetchToken(
        channelName: String,
        userId: String,
        role: VoiceRoomRole,
        isRenewal: Boolean = false
    ): Result<AgoraTokenResponse>

    suspend fun notifyDisconnect(channelName: String, userId: String)
}

/**
 * Fetches short-lived Agora RTC tokens from the secure backend token server.
 * Security: AGORA_APP_CERTIFICATE never exists on Android — only AGORA_APP_ID and AGORA_TOKEN_SERVER_URL.
 */
class AgoraTokenClient(
    private val httpClient: OkHttpClient = defaultHttpClient(),
    private val tokenServerBaseUrl: String = BuildConfig.AGORA_TOKEN_SERVER_URL.trim(),
    private val appIdProvider: () -> String = { BuildConfig.AGORA_APP_ID.trim() },
    private val firebaseIdTokenProvider: suspend () -> String? = { defaultFirebaseIdToken() }
) : AgoraTokenFetcher {

    companion object {
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        private fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()

        private suspend fun defaultFirebaseIdToken(): String? = runCatching {
            Firebase.auth.currentUser?.getIdToken(false)?.await()?.token
        }.getOrNull()

        /**
         * Deterministic positive non-zero 31-bit Agora numeric UID derived from Firebase/Party userId.
         * Matches backend computeAgoraUid(firebaseUid) in backend/agora-token-server/src/index.ts.
         */
        fun computeAgoraUid(userId: String): Int {
            var hash = 2166136261u
            for (ch in userId) {
                hash = hash xor ch.code.toUInt()
                hash *= 16777619u
            }
            val masked = (hash and 0x7fffffffu).toInt()
            return if (masked == 0) 1 else masked
        }
        fun isValidConfiguredValue(value: String): Boolean {
            val clean = value.trim()
            return clean.isNotBlank() &&
                !clean.contains("YOUR_AGORA_APP_ID", ignoreCase = true) &&
                !clean.contains("YOUR_AGORA_TOKEN_SERVER", ignoreCase = true)
        }
    }

    override val isBackendConfigured: Boolean
        get() = isValidConfiguredValue(appIdProvider()) && isValidConfiguredValue(tokenServerBaseUrl)

    override suspend fun fetchToken(
        channelName: String,
        userId: String,
        role: VoiceRoomRole,
        isRenewal: Boolean
    ): Result<AgoraTokenResponse> = withContext(Dispatchers.IO) {
        val baseUrl = tokenServerBaseUrl.trimEnd('/')
        if (!isValidConfiguredValue(baseUrl)) {
            return@withContext Result.failure(
                IllegalStateException("AGORA_TOKEN_SERVER_URL is not configured in Secrets.")
            )
        }
        val idToken = firebaseIdTokenProvider()
        if (idToken.isNullOrBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Authenticated Firebase session is required to obtain a voice token.")
            )
        }

        val endpoint = if (isRenewal) "$baseUrl/api/agora/renew" else "$baseUrl/api/agora/token"
        val payload = JSONObject().apply {
            put("channelName", channelName)
            put("role", role.name)
            put("requestedRole", if (role.canBroadcast) "PUBLISHER" else "SUBSCRIBER")
        }.toString()

        val request = Request.Builder()
            .url(endpoint)
            .addHeader("Authorization", "Bearer $idToken")
            .post(payload.toRequestBody(JSON_MEDIA_TYPE))
            .build()

        try {
            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val errorMsg = runCatching { JSONObject(rawBody).optString("error") }
                        .getOrNull()
                        .orEmpty()
                        .ifBlank { "Token request failed (${response.code})" }
                    return@withContext Result.failure(IOException(errorMsg))
                }
                val json = JSONObject(rawBody)
                val token = json.optString("token")
                if (token.isBlank()) {
                    return@withContext Result.failure(IOException("Backend returned an empty Agora token."))
                }
                val resolvedUid = json.optInt("uid", computeAgoraUid(userId))
                val resolvedRole = runCatching {
                    VoiceRoomRole.valueOf(json.optString("partyRole", role.name))
                }.getOrDefault(role)
                Result.success(
                    AgoraTokenResponse(
                        token = token,
                        channelName = json.optString("channelName", channelName),
                        uid = resolvedUid,
                        partyRole = resolvedRole,
                        rtcRole = json.optString("rtcRole", if (role.canBroadcast) "PUBLISHER" else "SUBSCRIBER"),
                        expiresAtEpochSec = json.optLong("expiresAtEpochSec", 0L),
                        activeConcurrentUsers = json.optInt("activeConcurrentUsers", 0),
                        maxConcurrentUsers = json.optInt("maxConcurrentUsers", 1000)
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun notifyDisconnect(channelName: String, userId: String) {
        val baseUrl = tokenServerBaseUrl.trimEnd('/')
        if (baseUrl.isBlank()) return
        val idToken = firebaseIdTokenProvider() ?: return
        withContext(Dispatchers.IO) {
            runCatching {
                val body = JSONObject().apply {
                    put("channelName", channelName)
                }.toString().toRequestBody(JSON_MEDIA_TYPE)
                val request = Request.Builder()
                    .url("$baseUrl/api/agora/disconnect")
                    .addHeader("Authorization", "Bearer $idToken")
                    .post(body)
                    .build()
                httpClient.newCall(request).execute().close()
            }
        }
    }
}
