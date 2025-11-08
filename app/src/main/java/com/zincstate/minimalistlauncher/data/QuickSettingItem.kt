package com.zincstate.minimalistlauncher.data

import androidx.compose.ui.graphics.vector.ImageVector

// Data class for the Quick Settings grid
data class QuickSettingItem(
    val label: String,
    val icon: ImageVector,
    val action: String, // We'll use this to store the Intent action
    val stateKey: String? = null // <-- ADD THIS
)