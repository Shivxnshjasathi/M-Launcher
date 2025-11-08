package com.zincstate.minimalistlauncher.ui.screens


import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.zincstate.minimalistlauncher.data.QuickSettingItem
import com.zincstate.minimalistlauncher.ui.composables.QuickSettingsGrid

@Composable
fun QuickSettingsScreen(
    onClose: () -> Unit
) {
    val settingsList = listOf(
        QuickSettingItem("Wi-Fi", Icons.Default.Wifi, Settings.ACTION_WIFI_SETTINGS),
        QuickSettingItem("Bluetooth", Icons.Default.Bluetooth, Settings.ACTION_BLUETOOTH_SETTINGS),
        QuickSettingItem("Location", Icons.Default.LocationOn, Settings.ACTION_LOCATION_SOURCE_SETTINGS),
        QuickSettingItem("Do not disturb", Icons.Default.DoNotDisturbOn, Settings.ACTION_SOUND_SETTINGS),
        QuickSettingItem("Battery Saver", Icons.Default.BatterySaver, Settings.ACTION_BATTERY_SAVER_SETTINGS),
        QuickSettingItem("Mobile Data", Icons.Default.DataUsage, Settings.ACTION_DATA_ROAMING_SETTINGS),
        QuickSettingItem("Airplane", Icons.Default.AirplanemodeActive, Settings.ACTION_AIRPLANE_MODE_SETTINGS),
        QuickSettingItem("Night Light", Icons.Default.BrightnessMedium, Settings.ACTION_DISPLAY_SETTINGS),
        QuickSettingItem("Lantern", Icons.Default.FlashlightOn, Settings.ACTION_SETTINGS)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xD92C2C2C)) // Semi-transparent dark gray
            .padding(bottom = 32.dp)
            .pointerInput(Unit) {
                // Swipe up to close
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    if (dragAmount < -50) { // Simple swipe up check
                        onClose()
                    }
                }
            }
    ) {
        // Swipe handle
        Box(
            modifier = Modifier
                .padding(vertical = 16.dp)
                .width(40.dp)
                .height(4.dp)
                .background(Color(0x80FFFFFF), shape = MaterialTheme.shapes.extraSmall)
                .align(Alignment.CenterHorizontally)
        )

        QuickSettingsGrid(items = settingsList)
    }
}