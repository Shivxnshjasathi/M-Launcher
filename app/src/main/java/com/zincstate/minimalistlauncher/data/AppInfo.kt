package com.zincstate.minimalistlauncher.data

import android.graphics.drawable.Drawable

// A simple data class to hold app information
data class AppInfo(
    val label: String,
    val packageName: String,
    val icon: Drawable?
)