package com.gk.apps.passwordmanager.ui.generator

sealed interface PasswordGeneratorEvent {
    data class UpdateLength(val length: Int) : PasswordGeneratorEvent
    object ToggleUppercase : PasswordGeneratorEvent
    object ToggleLowercase : PasswordGeneratorEvent
    object ToggleNumbers : PasswordGeneratorEvent
    object ToggleSymbols : PasswordGeneratorEvent
    object RegeneratePassword : PasswordGeneratorEvent
    object UsePassword : PasswordGeneratorEvent
    object CopyPassword : PasswordGeneratorEvent
}
