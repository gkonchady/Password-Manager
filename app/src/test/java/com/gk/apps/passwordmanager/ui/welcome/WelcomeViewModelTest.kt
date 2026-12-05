package com.gk.apps.passwordmanager.ui.welcome

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WelcomeViewModelTest {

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
    fun `initial uiState has default values`() = runTest {
        val viewModel = WelcomeViewModel()
        assertEquals(WelcomeUiState(), viewModel.uiState.value)
    }

    @Test
    fun `OnGetStartedClicked emits NavigateToBiometricSetup side effect`() = runTest {
        val viewModel = WelcomeViewModel()

        viewModel.sideEffect.test {
            viewModel.onEvent(WelcomeEvent.OnGetStartedClicked)
            assertEquals(WelcomeSideEffect.NavigateToBiometricSetup, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
