package com.gk.apps.passwordmanager.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SessionManagerTest {

    private lateinit var testTimeProvider: TestTimeProvider
    private lateinit var sessionManager: DefaultSessionManager
    private val sampleVek = ByteArray(32) { (it + 1).toByte() }

    @Before
    fun setUp() {
        testTimeProvider = TestTimeProvider(currentTime = 1_000_000L)
        sessionManager = DefaultSessionManager(
            timeProvider = testTimeProvider,
            inactivityTimeoutMillis = 15 * 60 * 1000L, // 15 mins
            backgroundGracePeriodMillis = 15 * 60 * 1000L // 15 mins
        )
    }

    @Test
    fun `initial session state is LOCKED`() {
        assertEquals(SessionState.LOCKED, sessionManager.sessionState.value)
        assertNull(sessionManager.activeVek)
    }

    @Test
    fun `unlockSession transitions state to UNLOCKED and retains VEK copy`() {
        sessionManager.unlockSession(sampleVek)

        assertEquals(SessionState.UNLOCKED, sessionManager.sessionState.value)
        assertTrue(sampleVek.contentEquals(sessionManager.activeVek))
    }

    @Test
    fun `lockSession transitions state to LOCKED and wipes active VEK`() {
        sessionManager.unlockSession(sampleVek)
        val activeVekRef = sessionManager.activeVek

        sessionManager.lockSession()

        assertEquals(SessionState.LOCKED, sessionManager.sessionState.value)
        assertNull(sessionManager.activeVek)
        // Verify VEK memory wiping
        activeVekRef?.forEach { byte ->
            assertEquals(0.toByte(), byte)
        }
    }

    @Test
    fun `15 minutes inactivity locks vault`() {
        sessionManager.unlockSession(sampleVek)

        // Advance time by 14 minutes
        testTimeProvider.advanceTimeBy(14 * 60 * 1000L)
        assertFalse(sessionManager.checkAutoLock())
        assertEquals(SessionState.UNLOCKED, sessionManager.sessionState.value)

        // Advance time by another 1 minute (total 15 minutes)
        testTimeProvider.advanceTimeBy(1 * 60 * 1000L)
        assertTrue(sessionManager.checkAutoLock())
        assertEquals(SessionState.LOCKED, sessionManager.sessionState.value)
    }

    @Test
    fun `user activity resets inactivity timer`() {
        sessionManager.unlockSession(sampleVek)

        // Advance 10 mins, record activity
        testTimeProvider.advanceTimeBy(10 * 60 * 1000L)
        sessionManager.onUserActivity()

        // Advance another 10 mins (total 20 mins since unlock, but 10 mins since activity)
        testTimeProvider.advanceTimeBy(10 * 60 * 1000L)
        assertFalse(sessionManager.checkAutoLock())
        assertEquals(SessionState.UNLOCKED, sessionManager.sessionState.value)
    }

    @Test
    fun `background threshold enforced on resume`() {
        sessionManager.unlockSession(sampleVek)

        sessionManager.onAppBackgrounded()

        // Advance time in background by 16 minutes (beyond 15 min threshold)
        testTimeProvider.advanceTimeBy(16 * 60 * 1000L)
        sessionManager.onAppResumed()

        assertEquals(SessionState.LOCKED, sessionManager.sessionState.value)
    }
}
