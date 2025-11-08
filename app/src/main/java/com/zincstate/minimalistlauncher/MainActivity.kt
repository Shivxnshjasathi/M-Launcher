package com.zincstate.minimalistlauncher

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.zincstate.minimalistlauncher.ui.screens.AppDrawerScreen
import com.zincstate.minimalistlauncher.ui.screens.HomeScreen
import com.zincstate.minimalistlauncher.ui.screens.QuickSettingsScreen
import com.zincstate.minimalistlauncher.ui.theme.MinimalistLauncherTheme
import com.zincstate.minimalistlauncher.utils.AppLoader
import com.zincstate.minimalistlauncher.utils.UsageStatsHelper
import kotlin.math.abs

class MainActivity : ComponentActivity() {

    private lateinit var usageStatsHelper: UsageStatsHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // We remove the enableEdgeToEdge() and Scaffold from the template,
        // as our custom theme and root composable handle the full-screen layout.
        usageStatsHelper = UsageStatsHelper(this)

        setContent {
            // Your theme name from the template was MinimalistlauncherTheme (lowercase L)
            MinimalistLauncherTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val allApps by AppLoader.loadApps(packageManager).collectAsState(emptyList())
                    LauncherApp(
                        allApps = allApps,
                        usageStatsHelper = usageStatsHelper
                    )
                }
            }
        }
    }

    // This prevents the "back" button from closing the launcher
    @SuppressLint("GestureBackNavigation")
    override fun onBackPressed() {
        super.onBackPressed()
        // Do nothing
    }
}

@Composable
fun LauncherApp(
    allApps: List<com.zincstate.minimalistlauncher.data.AppInfo>, // Adjusted package
    usageStatsHelper: UsageStatsHelper
) {
    var showAppDrawer by remember { mutableStateOf(false) }
    var showQuickSettings by remember { mutableStateOf(false) }

    val swipeThreshold = 200f
    var dragOffsetY by remember { mutableStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragOffsetY = 0f },
                    onDragEnd = {
                        // Check for swipe up
                        if (dragOffsetY < -swipeThreshold) {
                            if (!showQuickSettings) showAppDrawer = true
                        }
                        // Check for swipe down
                        if (dragOffsetY > swipeThreshold) {
                            if (!showAppDrawer) showQuickSettings = true
                        }
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        dragOffsetY += dragAmount
                    }
                )
            }
    ) {
        HomeScreen(usageStatsHelper = usageStatsHelper)

        // Animated App Drawer
        AnimatedVisibility(
            visible = showAppDrawer,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            AppDrawerScreen(allApps = allApps) {
                showAppDrawer = false // Close gesture
            }
        }

        // Animated Quick Settings
        AnimatedVisibility(
            visible = showQuickSettings,
            enter = slideInVertically(initialOffsetY = { -it }),
            exit = slideOutVertically(targetOffsetY = { -it })
        ) {
            QuickSettingsScreen {
                showQuickSettings = false // Close gesture
            }
        }
    }
}