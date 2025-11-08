package com.zincstate.minimalistlauncher.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.zincstate.minimalistlauncher.data.AppInfo
import com.zincstate.minimalistlauncher.ui.composables.HomeAppItem
import com.zincstate.minimalistlauncher.utils.UsageStatsHelper
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    usageStatsHelper: UsageStatsHelper
) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(usageStatsHelper.checkUsageStatsPermission()) }
    var frequentApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }

    // Load apps when permission state changes
    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            frequentApps = usageStatsHelper.getFrequentApps(context.packageManager, 6)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 32.dp, end = 32.dp),
        verticalArrangement = Arrangement.Center
    ) {
        // The big clock
        Clock()

        Spacer(modifier = Modifier.height(48.dp))

        // Frequent apps list
        if (hasPermission) {
            LazyColumn {
                items(frequentApps) { app ->
                    HomeAppItem(app = app)
                }
            }
        } else {
            // Show permission request button
            Button(onClick = {
                usageStatsHelper.requestUsageStatsPermission()
                Toast.makeText(context, "Please grant permission", Toast.LENGTH_SHORT).show()
                // Check again after a delay
                // In a real app, you'd use ActivityResultLauncher
                // For simplicity, we just check again
                hasPermission = usageStatsHelper.checkUsageStatsPermission()
            }) {
                Text("Grant Usage Permission")
            }
        }
    }
}

@Composable
fun Clock() {
    var currentTime by remember { mutableStateOf(System.currentTimeMillis()) }

    // Update time every second
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = System.currentTimeMillis()
            delay(1000)
        }
    }

    val timeFormat = SimpleDateFormat("h:mm", Locale.getDefault())
    Text(
        text = timeFormat.format(Date(currentTime)),
        style = androidx.compose.material3.MaterialTheme.typography.displayLarge
    )
}