package com.gk.apps.passwordmanager.ui.importing

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.util.Log
import com.gk.apps.passwordmanager.crypto.CryptoManagerImpl
import com.gk.apps.passwordmanager.data.credential.CredentialRepository
import com.gk.apps.passwordmanager.data.credential.CredentialRepositoryImpl
import com.gk.apps.passwordmanager.session.DefaultSessionManager
import com.gk.apps.passwordmanager.session.SessionManager
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.ByteArrayInputStream

@OptIn(ExperimentalCoroutinesApi::class)
class ImportViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var sessionManager: SessionManager
    private lateinit var credentialRepository: CredentialRepository
    private lateinit var context: Context
    private lateinit var contentResolver: ContentResolver

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockkStatic(Log::class)
        every { Log.e(any(), any()) } returns 0
        every { Log.e(any(), any(), any()) } returns 0

        sessionManager = DefaultSessionManager()
        sessionManager.unlockSession(ByteArray(32))

        val cryptoManager = CryptoManagerImpl(dispatcher = testDispatcher)
        credentialRepository = CredentialRepositoryImpl(
            cryptoManager = cryptoManager,
            getActiveVek = { ByteArray(32) }
        )

        context = mockk(relaxed = true)
        contentResolver = mockk(relaxed = true)
        every { context.contentResolver } returns contentResolver
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
        Dispatchers.resetMain()
    }

    @Test
    fun `initial uiState is idle with no results`() = runTest(testDispatcher) {
        val viewModel = ImportViewModel(credentialRepository, context, testDispatcher)
        val state = viewModel.uiState.value

        assertFalse(state.isImporting)
        assertNull(state.successCount)
        assertNull(state.failureReason)
    }

    @Test
    fun `valid CSV import processes successfully and sets successCount`() = runTest(testDispatcher) {
        val validCsv = """
            name,username,password
            Google,user@gmail.com,Pass123!
            Amazon,buyer@amazon.com,Pass456!
        """.trimIndent()

        val mockUri = mockk<Uri>()
        every { contentResolver.openInputStream(mockUri) } returns ByteArrayInputStream(validCsv.toByteArray(Charsets.UTF_8))

        val viewModel = ImportViewModel(credentialRepository, context, testDispatcher)
        viewModel.onEvent(ImportEvent.StartImport(mockUri))
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isImporting)
        assertEquals(2, state.successCount)
        assertNull(state.failureReason)
    }

    @Test
    fun `invalid CSV import fails and sets failureReason`() = runTest(testDispatcher) {
        val invalidCsv = """
            title,user,pass
            Google,user@gmail.com,Pass123!
        """.trimIndent()

        val mockUri = mockk<Uri>()
        every { contentResolver.openInputStream(mockUri) } returns ByteArrayInputStream(invalidCsv.toByteArray(Charsets.UTF_8))

        val viewModel = ImportViewModel(credentialRepository, context, testDispatcher)
        viewModel.onEvent(ImportEvent.StartImport(mockUri))
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isImporting)
        assertNull(state.successCount)
        assertNotNull(state.failureReason)
    }

    @Test
    fun `dismissNotification clears success and failure results`() = runTest(testDispatcher) {
        val validCsv = """
            name,username,password
            Google,user@gmail.com,Pass123!
        """.trimIndent()

        val mockUri = mockk<Uri>()
        every { contentResolver.openInputStream(mockUri) } returns ByteArrayInputStream(validCsv.toByteArray(Charsets.UTF_8))

        val viewModel = ImportViewModel(credentialRepository, context, testDispatcher)
        viewModel.onEvent(ImportEvent.StartImport(mockUri))
        testScheduler.advanceUntilIdle()

        assertEquals(1, viewModel.uiState.value.successCount)

        viewModel.onEvent(ImportEvent.DismissNotification)
        assertNull(viewModel.uiState.value.successCount)
        assertNull(viewModel.uiState.value.failureReason)
    }
}
