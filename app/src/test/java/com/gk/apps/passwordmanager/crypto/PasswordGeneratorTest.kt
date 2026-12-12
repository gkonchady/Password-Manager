package com.gk.apps.passwordmanager.crypto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordGeneratorTest {

    @Test
    fun `default configuration generates 16 character password with all categories represented`() {
        val config = PasswordGeneratorConfig()
        val password = PasswordGenerator.generate(config)

        assertEquals(16, password.length)
        assertTrue(password.any { it.isUpperCase() })
        assertTrue(password.any { it.isLowerCase() })
        assertTrue(password.any { it.isDigit() })
        assertTrue(password.any { "!@#$%^&*()_+-=[]{}|;:,.<>?".contains(it) })
    }

    @Test
    fun `length boundaries 8 and 64 are enforced`() {
        val shortConfig = PasswordGeneratorConfig(length = 4)
        val shortPassword = PasswordGenerator.generate(shortConfig)
        assertEquals(8, shortPassword.length)

        val longConfig = PasswordGeneratorConfig(length = 100)
        val longPassword = PasswordGenerator.generate(longConfig)
        assertEquals(64, longPassword.length)
    }

    @Test
    fun `only enabled categories appear in generated password`() {
        val config = PasswordGeneratorConfig(
            length = 20,
            includeUppercase = false,
            includeLowercase = true,
            includeNumbers = true,
            includeSymbols = false
        )
        val password = PasswordGenerator.generate(config)

        assertEquals(20, password.length)
        assertFalse(password.any { it.isUpperCase() })
        assertFalse(password.any { "!@#$%^&*()_+-=[]{}|;:,.<>?".contains(it) })
        assertTrue(password.all { it.isLowerCase() || it.isDigit() })
    }

    private fun assertFalse(condition: Boolean) {
        org.junit.Assert.assertFalse(condition)
    }
}
