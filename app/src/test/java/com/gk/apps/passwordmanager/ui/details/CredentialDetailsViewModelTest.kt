package com.gk.apps.passwordmanager.ui.details

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.gk.apps.passwordmanager.crypto.CryptoManagerImpl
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
class CredentialDetailsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var sessionManager: SessionManager
    private lateinit var credentialRepository: CredentialRepository
    private val targetCredential = Credential(
        id = "1",
        name = "Google",
        username = "user@gmail.com",
        password = "secretPassword123"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        sessionManager = DefaultSessionManager()
        sessionManager.unlockSession(ByteArray(32))

        val cryptoManager = CryptoManagerImpl(dispatcher = testDispatcher)
        credentialRepository = CredentialRepositoryImpl(
            cryptoManager = cryptoManager,
            initialCredentials = listOf(targetCredential),
            getActiveVek = { ByteArray(32) }
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loading credential by ID populates state fields`() = runTest(testDispatcher) {
        val savedStateHandle = SavedStateHandle(mapOf("credentialId" to "1"))
        val viewModel = CredentialDetailsViewModel(savedStateHandle, credentialRepository, sessionManager)
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("1", state.credentialId)
        assertEquals("Google", state.editName)
        assertEquals("user@gmail.com", state.editUsername)
        assertEquals("secretPassword123", state.editPassword)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertFalse(state.isEditMode)
        assertFalse(state.isDirty)
    }

    @Test
    fun `copying fields emits CopyToClipboard and ShowSnackbar side effects`() = runTest(testDispatcher) {
        val savedStateHandle = SavedStateHandle(mapOf("credentialId" to "1"))
        val viewModel = CredentialDetailsViewModel(savedStateHandle, credentialRepository, sessionManager)
        testScheduler.advanceUntilIdle()

        viewModel.sideEffects.test {
            viewModel.onEvent(CredentialDetailsEvent.CopyName)
            testScheduler.advanceUntilIdle()

            assertEquals(CredentialDetailsSideEffect.CopyToClipboard("Google", "Name"), awaitItem())
            assertEquals(CredentialDetailsSideEffect.ShowSnackbar("Name copied to clipboard"), awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `toggling edit mode enables editing and tracks isDirty`() = runTest(testDispatcher) {
        val savedStateHandle = SavedStateHandle(mapOf("credentialId" to "1"))
        val viewModel = CredentialDetailsViewModel(savedStateHandle, credentialRepository, sessionManager)
        testScheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isEditMode)

        viewModel.onEvent(CredentialDetailsEvent.ToggleEditMode)
        assertTrue(viewModel.uiState.value.isEditMode)
        assertFalse(viewModel.uiState.value.isDirty)

        viewModel.onEvent(CredentialDetailsEvent.UpdateName("Google Workspace"))
        assertTrue(viewModel.uiState.value.isDirty)
        assertTrue(viewModel.uiState.value.isValid)
    }

    @Test
    fun `blank name renders form invalid`() = runTest(testDispatcher) {
        val savedStateHandle = SavedStateHandle(mapOf("credentialId" to "1"))
        val viewModel = CredentialDetailsViewModel(savedStateHandle, credentialRepository, sessionManager)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(CredentialDetailsEvent.ToggleEditMode)
        viewModel.onEvent(CredentialDetailsEvent.UpdateName(""))

        assertFalse(viewModel.uiState.value.isValid)
    }

    @Test
    fun `SaveCredential updates repository, resets isEditMode to false, and updates initialCredential`() = runTest(testDispatcher) {
        val savedStateHandle = SavedStateHandle(mapOf("credentialId" to "1"))
        val viewModel = CredentialDetailsViewModel(savedStateHandle, credentialRepository, sessionManager)
        testScheduler.advanceUntilIdle()

        viewModel.sideEffects.test {
            viewModel.onEvent(CredentialDetailsEvent.ToggleEditMode)
            viewModel.onEvent(CredentialDetailsEvent.UpdateName("Google Workspace"))
            viewModel.onEvent(CredentialDetailsEvent.SaveCredential)
            testScheduler.advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isEditMode)
            assertFalse(state.isDirty)
            assertEquals("Google Workspace", state.initialCredential?.name)
            assertEquals("Google Workspace", state.editName)

            assertEquals(CredentialDetailsSideEffect.ShowSnackbar("Credential updated"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `OnBackClicked with unsaved changes displays discard confirmation dialog`() = runTest(testDispatcher) {
        val savedStateHandle = SavedStateHandle(mapOf("credentialId" to "1"))
        val viewModel = CredentialDetailsViewModel(savedStateHandle, credentialRepository, sessionManager)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(CredentialDetailsEvent.ToggleEditMode)
        viewModel.onEvent(CredentialDetailsEvent.UpdateName("Google Workspace"))
        viewModel.onEvent(CredentialDetailsEvent.OnBackClicked)

        assertTrue(viewModel.uiState.value.hasUnsavedChangesDialog)
    }

    @Test
    fun `ConfirmDiscardChanges resets edit fields and emits NavigateBack side effect`() = runTest(testDispatcher) {
        val savedStateHandle = SavedStateHandle(mapOf("credentialId" to "1"))
        val viewModel = CredentialDetailsViewModel(savedStateHandle, credentialRepository, sessionManager)
        testScheduler.advanceUntilIdle()

        viewModel.sideEffects.test {
            viewModel.onEvent(CredentialDetailsEvent.ToggleEditMode)
            viewModel.onEvent(CredentialDetailsEvent.UpdateName("Google Workspace"))
            viewModel.onEvent(CredentialDetailsEvent.OnBackClicked)
            viewModel.onEvent(CredentialDetailsEvent.ConfirmDiscardChanges)
            testScheduler.advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.hasUnsavedChangesDialog)
            assertFalse(state.isEditMode)
            assertEquals("Google", state.editName)

            assertEquals(CredentialDetailsSideEffect.NavigateBack, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `ClickDeleteCredential displays delete confirmation dialog`() = runTest(testDispatcher) {
        val savedStateHandle = SavedStateHandle(mapOf("credentialId" to "1"))
        val viewModel = CredentialDetailsViewModel(savedStateHandle, credentialRepository, sessionManager)
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(CredentialDetailsEvent.ClickDeleteCredential)
        assertTrue(viewModel.uiState.value.hasDeleteConfirmationDialog)
    }

    @Test
    fun `ConfirmDeleteCredential deletes item and emits NavigateBackWithSnackbar`() = runTest(testDispatcher) {
        val savedStateHandle = SavedStateHandle(mapOf("credentialId" to "1"))
        val viewModel = CredentialDetailsViewModel(savedStateHandle, credentialRepository, sessionManager)
        testScheduler.advanceUntilIdle()

        viewModel.sideEffects.test {
            viewModel.onEvent(CredentialDetailsEvent.ClickDeleteCredential)
            viewModel.onEvent(CredentialDetailsEvent.ConfirmDeleteCredential)
            testScheduler.advanceUntilIdle()

            assertFalse(viewModel.uiState.value.hasDeleteConfirmationDialog)
            assertFalse(viewModel.uiState.value.isDeleting)

            assertEquals(CredentialDetailsSideEffect.NavigateBackWithSnackbar("Credential deleted"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
