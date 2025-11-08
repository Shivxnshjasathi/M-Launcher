package com.zincstate.minimalistlauncher.utils

import android.content.Intent
import android.content.pm.PackageManager
import com.zincstate.minimalistlauncher.data.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

object AppLoader {
    fun loadApps(pm: PackageManager): Flow<List<AppInfo>> = flow {
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val apps = pm.queryIntentActivities(mainIntent, 0)

        val appList = apps.map { app ->
            AppInfo(
                label = app.loadLabel(pm).toString(),
                packageName = app.activityInfo.packageName,
                icon = app.loadIcon(pm)
            )
        }.sortedBy { it.label.lowercase() }

        emit(appList)
    }.flowOn(Dispatchers.IO) // Perform this work on a background thread
}