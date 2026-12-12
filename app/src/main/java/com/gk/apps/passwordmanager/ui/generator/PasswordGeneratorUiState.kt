package com.gk.apps.passwordmanager.ui.generator

import com.gk.apps.passwordmanager.crypto.PasswordGeneratorConfig

data class PasswordGeneratorUiState(
    val config: PasswordGeneratorConfig = PasswordGeneratorConfig(),
    val generatedPassword: String = ""
)
