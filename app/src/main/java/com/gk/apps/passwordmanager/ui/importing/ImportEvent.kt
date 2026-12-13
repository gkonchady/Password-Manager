package com.gk.apps.passwordmanager.ui.importing

import android.net.Uri

sealed interface ImportEvent {
    data class StartImport(val uri: Uri) : ImportEvent
    object DismissNotification : ImportEvent
}
