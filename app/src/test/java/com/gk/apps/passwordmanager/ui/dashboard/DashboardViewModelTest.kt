package com.gk.apps.passwordmanager.ui.dashboard

import app.cash.turbine.test
import com.gk.apps.passwordmanager.session.DefaultSessionManager
import com.gk.apps.passwordmanager.session.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var sessionManager: SessionManager

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        sessionManager = DefaultSessionManager()
        sessionManager.unlockSession(ByteArray(32))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state defaults to VAULT tab and unlocked session`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager)
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(DashboardTab.VAULT, state.selectedTab)
        assertTrue(state.isSessionUnlocked)
        assertFalse(state.isCurrentTabDirty)
        assertNull(state.pendingTabSwitch)
    }

    @Test
    fun `selecting tab updates selectedTab when dirty is false`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(DashboardEvent.SelectTab(DashboardTab.ADD_TO_VAULT))
        assertEquals(DashboardTab.ADD_TO_VAULT, viewModel.uiState.value.selectedTab)

        viewModel.onEvent(DashboardEvent.SelectTab(DashboardTab.IMPORT))
        assertEquals(DashboardTab.IMPORT, viewModel.uiState.value.selectedTab)
    }

    @Test
    fun `selecting tab sets pendingTabSwitch when current tab is dirty`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(DashboardEvent.SetTabDirty(true))
        viewModel.onEvent(DashboardEvent.SelectTab(DashboardTab.IMPORT))

        val state = viewModel.uiState.value
        assertEquals(DashboardTab.VAULT, state.selectedTab)
        assertEquals(DashboardTab.IMPORT, state.pendingTabSwitch)
    }

    @Test
    fun `confirming tab switch updates selectedTab and resets dirty state`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(DashboardEvent.SetTabDirty(true))
        viewModel.onEvent(DashboardEvent.SelectTab(DashboardTab.IMPORT))
        viewModel.onEvent(DashboardEvent.ConfirmTabSwitch)

        val state = viewModel.uiState.value
        assertEquals(DashboardTab.IMPORT, state.selectedTab)
        assertFalse(state.isCurrentTabDirty)
        assertNull(state.pendingTabSwitch)
    }

    @Test
    fun `dismissing tab switch dialog clears pendingTabSwitch`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(DashboardEvent.SetTabDirty(true))
        viewModel.onEvent(DashboardEvent.SelectTab(DashboardTab.IMPORT))
        viewModel.onEvent(DashboardEvent.DismissTabSwitchDialog)

        val state = viewModel.uiState.value
        assertEquals(DashboardTab.VAULT, state.selectedTab)
        assertTrue(state.isCurrentTabDirty)
        assertNull(state.pendingTabSwitch)
    }

    @Test
    fun `session lock transition updates uiState and emits NavigateToLogin side effect`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager)

        viewModel.sideEffects.test {
            testScheduler.advanceUntilIdle()

            sessionManager.lockSession()
            testScheduler.advanceUntilIdle()

            assertFalse(viewModel.uiState.value.isSessionUnlocked)
            assertEquals(DashboardSideEffect.NavigateToLogin, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
