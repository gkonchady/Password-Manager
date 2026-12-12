package com.gk.apps.passwordmanager.crypto

import java.security.SecureRandom

data class PasswordGeneratorConfig(
    val length: Int = 16,
    val includeUppercase: Boolean = true,
    val includeLowercase: Boolean = true,
    val includeNumbers: Boolean = true,
    val includeSymbols: Boolean = true
) {
    val enabledCategoriesCount: Int
        get() = (if (includeUppercase) 1 else 0) +
                (if (includeLowercase) 1 else 0) +
                (if (includeNumbers) 1 else 0) +
                (if (includeSymbols) 1 else 0)
}

object PasswordGenerator {

    private const val UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
    private const val NUMBERS = "0123456789"
    private const val SYMBOLS = "!@#$%^&*()_+-=[]{}|;:,.<>?"

    private val random = SecureRandom()

    fun generate(config: PasswordGeneratorConfig): String {
        val targetLength = config.length.coerceIn(8, 64)

        // Ensure at least one category is enabled; fallback to lowercase if all false
        val uppercase = config.includeUppercase
        val lowercase = config.includeLowercase || (!uppercase && !config.includeNumbers && !config.includeSymbols)
        val numbers = config.includeNumbers
        val symbols = config.includeSymbols

        val enabledSets = mutableListOf<String>()
        if (uppercase) enabledSets.add(UPPERCASE)
        if (lowercase) enabledSets.add(LOWERCASE)
        if (numbers) enabledSets.add(NUMBERS)
        if (symbols) enabledSets.add(SYMBOLS)

        val fullPool = enabledSets.joinToString("")
        if (fullPool.isEmpty()) return ""

        val resultChars = mutableListOf<Char>()

        // Ensure at least one character from each enabled set is included
        for (charSet in enabledSets) {
            val charIndex = random.nextInt(charSet.length)
            resultChars.add(charSet[charIndex])
        }

        // Fill remaining length with random selections from the combined pool
        val remainingLength = targetLength - resultChars.size
        for (i in 0 until remainingLength) {
            val charIndex = random.nextInt(fullPool.length)
            resultChars.add(fullPool[charIndex])
        }

        // Shuffle the characters securely
        for (i in resultChars.indices.reversed()) {
            val j = random.nextInt(i + 1)
            val temp = resultChars[i]
            resultChars[i] = resultChars[j]
            resultChars[j] = temp
        }

        return resultChars.joinToString("")
    }
}
