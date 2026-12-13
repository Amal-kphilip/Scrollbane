package com.amalkphilip.scrollbane.core.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.amalkphilip.scrollbane.core.domain.model.InstalledApp
import com.amalkphilip.scrollbane.core.domain.repository.InstalledAppRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidInstalledAppRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : InstalledAppRepository {
        override suspend fun getLaunchableApps(includeSystemApps: Boolean): List<InstalledApp> =
            withContext(Dispatchers.IO) {
                val pm = context.packageManager
                val launcherIntent =
                    Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_LAUNCHER)
                    }
                val resolveInfos =
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.queryIntentActivities(
                            launcherIntent,
                            PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong()),
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
                    }

                val selfPackage = context.packageName
                resolveInfos
                    .asSequence()
                    .mapNotNull { info ->
                        val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                        if (pkg == selfPackage) return@mapNotNull null
                        val appInfo = info.activityInfo.applicationInfo
                        val isSystem =
                            (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                                (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                        if (!includeSystemApps && isSystem) return@mapNotNull null
                        val label =
                            info
                                .loadLabel(pm)
                                ?.toString()
                                ?.trim()
                                .orEmpty()
                        InstalledApp(
                            packageName = pkg,
                            label = label.ifEmpty { pkg },
                            isSystemApp = isSystem,
                        )
                    }.distinctBy { it.packageName }
                    .sortedBy { it.label.lowercase() }
                    .toList()
            }
    }
