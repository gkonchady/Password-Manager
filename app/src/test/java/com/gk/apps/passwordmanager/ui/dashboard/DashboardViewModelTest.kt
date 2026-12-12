package com.gk.apps.passwordmanager.ui.dashboard

import app.cash.turbine.test
import com.gk.apps.passwordmanager.crypto.NativeCryptoManager
import com.gk.apps.passwordmanager.data.credential.Credential
import com.gk.apps.passwordmanager.data.credential.CredentialRepository
import com.gk.apps.passwordmanager.data.credential.CredentialRepositoryImpl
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
    private lateinit var credentialRepository: CredentialRepository
    private val sampleCredentials = listOf(
        Credential(id = "1", name = "Google Drive", username = "user@gmail.com", password = "secretPassword"),
        Credential(id = "2", name = "Google", username = "user@gmail.com", password = "secretPassword"),
        Credential(id = "3", name = "Google Photos", username = "user@gmail.com", password = "secretPassword"),
        Credential(id = "4", name = "Amazon", username = "buyer@amazon.com", password = "secretPassword"),
        Credential(id = "5", name = "GitHub", username = "dev@github.com", password = "secretPassword")
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        sessionManager = DefaultSessionManager()
        sessionManager.unlockSession(ByteArray(32))

        val cryptoManager = NativeCryptoManager(dispatcher = testDispatcher)
        credentialRepository = CredentialRepositoryImpl(
            cryptoManager = cryptoManager,
            getActiveVek = { ByteArray(32) },
            initialCredentials = sampleCredentials
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state defaults to VAULT tab, sorted credentials, and unlocked session`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager, credentialRepository)
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(DashboardTab.VAULT, state.selectedTab)
        assertTrue(state.isSessionUnlocked)
        assertFalse(state.isCurrentTabDirty)
        assertNull(state.pendingTabSwitch)
        assertFalse(state.isEmptyVault)
        assertFalse(state.isNoMatch)

        // Alphabetical sort check
        assertEquals(
            listOf("Amazon", "GitHub", "Google", "Google Drive", "Google Photos"),
            state.credentials.map { it.name }
        )
    }

    @Test
    fun `search filter goo matches Google, Google Drive, and Google Photos case-insensitively`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager, credentialRepository)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(DashboardEvent.UpdateSearchQuery("goo"))
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("goo", state.searchQuery)
        assertEquals(
            listOf("Google", "Google Drive", "Google Photos"),
            state.credentials.map { it.name }
        )
        assertFalse(state.isEmptyVault)
        assertFalse(state.isNoMatch)
    }

    @Test
    fun `search matches only name, not username or password`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager, credentialRepository)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(DashboardEvent.UpdateSearchQuery("secretPassword"))
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.credentials.isEmpty())
        assertFalse(state.isEmptyVault)
        assertTrue(state.isNoMatch)
    }

    @Test
    fun `clearing search restores full sorted credential list`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager, credentialRepository)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(DashboardEvent.UpdateSearchQuery("goo"))
        testScheduler.advanceUntilIdle()
        assertEquals(3, viewModel.uiState.value.credentials.size)

        viewModel.onEvent(DashboardEvent.ClearSearchQuery)
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("", state.searchQuery)
        assertEquals(5, state.credentials.size)
        assertEquals(
            listOf("Amazon", "GitHub", "Google", "Google Drive", "Google Photos"),
            state.credentials.map { it.name }
        )
    }

    @Test
    fun `empty repository sets isEmptyVault flag`() = runTest(testDispatcher) {
        val cryptoManager = NativeCryptoManager(dispatcher = testDispatcher)
        val emptyRepo = CredentialRepositoryImpl(cryptoManager) { ByteArray(32) }
        val viewModel = DashboardViewModel(sessionManager, emptyRepo)
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.credentials.isEmpty())
        assertTrue(state.isEmptyVault)
        assertFalse(state.isNoMatch)
    }

    @Test
    fun `clicking credential emits NavigateToCredentialDetails side effect`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager, credentialRepository)

        viewModel.sideEffects.test {
            testScheduler.advanceUntilIdle()

            viewModel.onEvent(DashboardEvent.ClickCredential("3"))
            testScheduler.advanceUntilIdle()

            assertEquals(DashboardSideEffect.NavigateToCredentialDetails("3"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `add form validation updates isAddFormValid and isCurrentTabDirty`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager, credentialRepository)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(DashboardEvent.UpdateAddName("Netflix"))
        viewModel.onEvent(DashboardEvent.UpdateAddUsername("user@example.com"))

        val stateMid = viewModel.uiState.value
        assertFalse(stateMid.isAddFormValid)
        assertTrue(stateMid.isCurrentTabDirty)

        viewModel.onEvent(DashboardEvent.UpdateAddPassword("SecretPass123!"))

        val stateFinal = viewModel.uiState.value
        assertTrue(stateFinal.isAddFormValid)
        assertTrue(stateFinal.isCurrentTabDirty)
    }

    @Test
    fun `SaveCredential creates credential, clears form, resets dirty state, and switches to Vault tab`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager, credentialRepository)

        viewModel.sideEffects.test {
            testScheduler.advanceUntilIdle()

            viewModel.onEvent(DashboardEvent.UpdateAddName("Netflix"))
            viewModel.onEvent(DashboardEvent.UpdateAddUsername("user@example.com"))
            viewModel.onEvent(DashboardEvent.UpdateAddPassword("SecretPass123!"))
            viewModel.onEvent(DashboardEvent.SaveCredential)
            testScheduler.advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(DashboardTab.VAULT, state.selectedTab)
            assertEquals("", state.addName)
            assertEquals("", state.addUsername)
            assertEquals("", state.addPassword)
            assertFalse(state.isCurrentTabDirty)
            assertTrue(state.credentials.any { it.name == "Netflix" })

            assertEquals(DashboardSideEffect.ShowSnackbar("Credential saved to Vault"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `receiving generated password updates addPassword and marks form dirty`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager, credentialRepository)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(DashboardEvent.OnGeneratedPasswordSelected("GenPass999!"))
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("GenPass999!", state.addPassword)
        assertTrue(state.isCurrentTabDirty)
    }

    @Test
    fun `selecting tab updates selectedTab when dirty is false`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager, credentialRepository)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(DashboardEvent.SelectTab(DashboardTab.ADD_TO_VAULT))
        assertEquals(DashboardTab.ADD_TO_VAULT, viewModel.uiState.value.selectedTab)

        viewModel.onEvent(DashboardEvent.SelectTab(DashboardTab.IMPORT))
        assertEquals(DashboardTab.IMPORT, viewModel.uiState.value.selectedTab)
    }

    @Test
    fun `selecting tab sets pendingTabSwitch when current tab is dirty`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager, credentialRepository)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(DashboardEvent.SetTabDirty(true))
        viewModel.onEvent(DashboardEvent.SelectTab(DashboardTab.IMPORT))

        val state = viewModel.uiState.value
        assertEquals(DashboardTab.VAULT, state.selectedTab)
        assertEquals(DashboardTab.IMPORT, state.pendingTabSwitch)
    }

    @Test
    fun `confirming tab switch updates selectedTab and resets dirty state`() = runTest(testDispatcher) {
        val viewModel = DashboardViewModel(sessionManager, credentialRepository)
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
        val viewModel = DashboardViewModel(sessionManager, credentialRepository)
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
        val viewModel = DashboardViewModel(sessionManager, credentialRepository)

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
