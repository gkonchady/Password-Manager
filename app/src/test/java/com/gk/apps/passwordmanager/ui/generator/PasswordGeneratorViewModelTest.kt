package com.gk.apps.passwordmanager.ui.generator

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PasswordGeneratorViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initialization generates password of length 16`() = runTest(testDispatcher) {
        val viewModel = PasswordGeneratorViewModel()
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(16, state.config.length)
        assertEquals(16, state.generatedPassword.length)
    }

    @Test
    fun `updating length regenerates password of new length`() = runTest(testDispatcher) {
        val viewModel = PasswordGeneratorViewModel()
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(PasswordGeneratorEvent.UpdateLength(24))
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(24, state.config.length)
        assertEquals(24, state.generatedPassword.length)
    }

    @Test
    fun `toggling category updates config and regenerates password`() = runTest(testDispatcher) {
        val viewModel = PasswordGeneratorViewModel()
        testScheduler.advanceUntilIdle()

        viewModel.onEvent(PasswordGeneratorEvent.ToggleSymbols)
        testScheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.config.includeSymbols)
    }

    @Test
    fun `prevent turning off the last remaining category`() = runTest(testDispatcher) {
        val viewModel = PasswordGeneratorViewModel()
        testScheduler.advanceUntilIdle()

        // Turn off 3 categories, leaving only symbols
        viewModel.onEvent(PasswordGeneratorEvent.ToggleUppercase)
        viewModel.onEvent(PasswordGeneratorEvent.ToggleLowercase)
        viewModel.onEvent(PasswordGeneratorEvent.ToggleNumbers)
        testScheduler.advanceUntilIdle()

        val stateWithOneLeft = viewModel.uiState.value
        assertTrue(stateWithOneLeft.config.includeSymbols)

        // Try turning off the last remaining category
        viewModel.onEvent(PasswordGeneratorEvent.ToggleSymbols)
        testScheduler.advanceUntilIdle()

        // Must still be true
        assertTrue(viewModel.uiState.value.config.includeSymbols)
    }

    @Test
    fun `UsePassword emits PasswordSelected side effect`() = runTest(testDispatcher) {
        val viewModel = PasswordGeneratorViewModel()
        testScheduler.advanceUntilIdle()

        viewModel.sideEffects.test {
            val expectedPassword = viewModel.uiState.value.generatedPassword
            viewModel.onEvent(PasswordGeneratorEvent.UsePassword)

            assertEquals(PasswordGeneratorSideEffect.PasswordSelected(expectedPassword), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `CopyPassword emits CopyToClipboard side effect`() = runTest(testDispatcher) {
        val viewModel = PasswordGeneratorViewModel()
        testScheduler.advanceUntilIdle()

        viewModel.sideEffects.test {
            val expectedPassword = viewModel.uiState.value.generatedPassword
            viewModel.onEvent(PasswordGeneratorEvent.CopyPassword)

            assertEquals(PasswordGeneratorSideEffect.CopyToClipboard(expectedPassword), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
