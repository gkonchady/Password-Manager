package com.gk.apps.passwordmanager.data.onboarding

import app.cash.turbine.test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SyntheticOnboardingRepositoryTest {

    @Test
    fun `fresh install initializes onboarding as not completed`() = runTest {
        val repository = SyntheticOnboardingRepository(initialCompleted = false)
        assertFalse(repository.isOnboardingCompleted.value)
    }

    @Test
    fun `completed onboarding initializes as completed`() = runTest {
        val repository = SyntheticOnboardingRepository(initialCompleted = true)
        assertTrue(repository.isOnboardingCompleted.value)
    }

    @Test
    fun `setOnboardingCompleted updates state flow`() = runTest {
        val repository = SyntheticOnboardingRepository(initialCompleted = false)

        repository.isOnboardingCompleted.test {
            assertEquals(false, awaitItem())

            repository.setOnboardingCompleted(true)
            assertEquals(true, awaitItem())

            repository.setOnboardingCompleted(false)
            assertEquals(false, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }
}
