package com.gk.apps.passwordmanager.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Arrays

interface SessionManager {
    val sessionState: StateFlow<SessionState>
    val activeVek: ByteArray?

    fun unlockSession(vek: ByteArray)
    fun lockSession()
    fun onUserActivity()
    fun onAppBackgrounded()
    fun onAppResumed()
    fun checkAutoLock(): Boolean
}

class DefaultSessionManager(
    private val timeProvider: TimeProvider = SystemTimeProvider(),
    private val inactivityTimeoutMillis: Long = 15 * 60 * 1000L, // 15 minutes
    private val backgroundGracePeriodMillis: Long = 15 * 60 * 1000L // 15 minutes
) : SessionManager {

    private val _sessionState = MutableStateFlow(SessionState.LOCKED)
    override val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private var _activeVek: ByteArray? = null
    override val activeVek: ByteArray? get() = _activeVek

    private var lastActivityTimeMillis: Long = 0L
    private var backgroundedTimeMillis: Long = 0L
    private var isBackgrounded: Boolean = false

    override fun unlockSession(vek: ByteArray) {
        val now = timeProvider.getMonotonicTimeMillis()
        _activeVek = vek.clone()
        lastActivityTimeMillis = now
        _sessionState.value = SessionState.UNLOCKED
    }

    override fun lockSession() {
        _activeVek?.let { Arrays.fill(it, 0.toByte()) }
        _activeVek = null
        _sessionState.value = SessionState.LOCKED
    }

    override fun onUserActivity() {
        if (_sessionState.value == SessionState.UNLOCKED) {
            lastActivityTimeMillis = timeProvider.getMonotonicTimeMillis()
        }
    }

    override fun onAppBackgrounded() {
        if (_sessionState.value == SessionState.UNLOCKED) {
            isBackgrounded = true
            backgroundedTimeMillis = timeProvider.getMonotonicTimeMillis()
        }
    }

    override fun onAppResumed() {
        if (_sessionState.value == SessionState.UNLOCKED) {
            val now = timeProvider.getMonotonicTimeMillis()
            val backgroundDuration = now - backgroundedTimeMillis
            val inactivityDuration = now - lastActivityTimeMillis

            if (isBackgrounded && backgroundDuration >= backgroundGracePeriodMillis) {
                lockSession()
            } else if (inactivityDuration >= inactivityTimeoutMillis) {
                lockSession()
            } else {
                lastActivityTimeMillis = now
            }
            isBackgrounded = false
        }
    }

    override fun checkAutoLock(): Boolean {
        if (_sessionState.value != SessionState.UNLOCKED) return true

        val now = timeProvider.getMonotonicTimeMillis()
        val inactivityDuration = now - lastActivityTimeMillis
        if (inactivityDuration >= inactivityTimeoutMillis) {
            lockSession()
            return true
        }
        return false
    }
}
