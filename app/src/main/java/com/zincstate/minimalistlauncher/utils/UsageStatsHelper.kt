package com.zincstate.minimalistlauncher.utils

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import com.zincstate.minimalistlauncher.data.AppInfo
import java.util.*

class UsageStatsHelper(private val context: Context) {

    fun checkUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun requestUsageStatsPermission() {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
    }

    fun getFrequentApps(pm: PackageManager, count: Int): List<AppInfo> {
        if (!checkUsageStatsPermission()) {
            return emptyList()
        }

        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -7) // Look at usage over the last 7 days
        val endTime = System.currentTimeMillis()
        val startTime = cal.timeInMillis

        val usageStatsList = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY, startTime, endTime
        )

        if (usageStatsList.isNullOrEmpty()) {
            return emptyList()
        }

        val appUsageMap = mutableMapOf<String, Long>()
        for (stat in usageStatsList) {
            val totalTime = appUsageMap.getOrDefault(stat.packageName, 0)
            appUsageMap[stat.packageName] = totalTime + stat.totalTimeInForeground
        }

        val sortedApps = appUsageMap.toList()
            .sortedByDescending { (_, value) -> value }

        val frequentApps = mutableListOf<AppInfo>()

        for ((packageName, _) in sortedApps) {
            if (frequentApps.size >= count) {
                break
            }

            try {
                val launchIntent = pm.getLaunchIntentForPackage(packageName)
                if (launchIntent != null) {
                    val app = pm.getApplicationInfo(packageName, 0)
                    frequentApps.add(
                        AppInfo(
                            label = app.loadLabel(pm).toString(),
                            packageName = packageName,
                            icon = app.loadIcon(pm)
                        )
                    )
                }
            } catch (e: PackageManager.NameNotFoundException) {
                // App might have been uninstalled
            }
        }

        return frequentApps
    }
}