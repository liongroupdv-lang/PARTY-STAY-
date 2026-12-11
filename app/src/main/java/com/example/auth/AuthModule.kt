package com.example.auth

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Isolated Authentication & Session Contract for PARTY STAY.
 *
 * Currently configured with [DemoSessionGateway] so the app opens directly on the
 * Home Screen in Demo Mode with no Gmail, Google Sign-In, or Phone/OTP login wall.
 *
 * FUTURE CUSTOM AUTH INTEGRATION:
 * Replace or extend [SessionGateway] with your custom login/registration repository
 * and set [requireAuthGate] = true. No feature screens or navigation modules need to be rebuilt.
 */
object AuthConfig {
    const val DEMO_MODE_ACTIVE: Boolean = true
    const val DEMO_HOST_UID: String = "demo_user_self"
    const val DEMO_AGENCY_UID: String = "demo_user_koko"
    const val DEMO_ADMIN_UID: String = "demo_user_admin"
}

sealed interface AuthSessionState {
    data class DemoSession(val activeDemoUid: String) : AuthSessionState
    data class AuthenticatedSession(val userId: String) : AuthSessionState
    data object Unauthenticated : AuthSessionState
}

interface SessionGateway {
    val isDemoMode: Boolean
    val sessionState: StateFlow<AuthSessionState>
    fun switchDemoPersona(demoUid: String)
    fun onCustomLoginSuccess(userId: String)
    fun signOut()
}

class DemoSessionGateway : SessionGateway {
    override val isDemoMode: Boolean = AuthConfig.DEMO_MODE_ACTIVE

    private val _sessionState = MutableStateFlow<AuthSessionState>(
        if (AuthConfig.DEMO_MODE_ACTIVE) {
            AuthSessionState.DemoSession(AuthConfig.DEMO_HOST_UID)
        } else {
            AuthSessionState.Unauthenticated
        }
    )
    override val sessionState: StateFlow<AuthSessionState> = _sessionState.asStateFlow()

    override fun switchDemoPersona(demoUid: String) {
        _sessionState.value = AuthSessionState.DemoSession(demoUid)
    }

    override fun onCustomLoginSuccess(userId: String) {
        _sessionState.value = AuthSessionState.AuthenticatedSession(userId)
    }

    override fun signOut() {
        // In Demo Mode, signing out resets cleanly to the default demo session
        // rather than trapping the user behind an external login gate.
        _sessionState.value = if (AuthConfig.DEMO_MODE_ACTIVE) {
            AuthSessionState.DemoSession(AuthConfig.DEMO_HOST_UID)
        } else {
            AuthSessionState.Unauthenticated
        }
    }
}
