package com.example.passwordmanager.navigation

// Defining simple navigation routes
sealed class Route {
    object Welcome : Route()
    object BiometricSetup : Route()
    object MasterPassword : Route()
}
