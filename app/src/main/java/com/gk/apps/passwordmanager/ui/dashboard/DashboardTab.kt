package com.gk.apps.passwordmanager.ui.dashboard

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Upload
import androidx.compose.ui.graphics.vector.ImageVector
import com.gk.apps.passwordmanager.R

enum class DashboardTab(
    @StringRes val titleRes: Int,
    val icon: ImageVector
) {
    VAULT(
        titleRes = R.string.dashboard_tab_vault,
        icon = Icons.Default.Lock
    ),
    ADD_TO_VAULT(
        titleRes = R.string.dashboard_tab_add_to_vault,
        icon = Icons.Default.AddCircleOutline
    ),
    IMPORT(
        titleRes = R.string.dashboard_tab_import,
        icon = Icons.Default.Upload
    )
}
