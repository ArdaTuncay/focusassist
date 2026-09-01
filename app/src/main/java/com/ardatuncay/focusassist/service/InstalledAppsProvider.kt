package com.ardatuncay.focusassist.service

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: Bitmap?
)

/**
 * "Dağıtıcı uygulamalar" seçim ekranı için cihazda yüklü, launcher'ı olan uygulamaları listeler
 * (roadmap.md Faz 3 — Faz 0'daki sabit paket adı listesinin yerini alan kullanıcı seçimi).
 * FocusAssist'in kendisi listeden hariç tutuluyor (kendi kendini "dağıtıcı" işaretlemenin anlamı yok).
 */
object InstalledAppsProvider {

    suspend fun listLaunchableApps(context: Context): List<InstalledApp> = withContext(Dispatchers.IO) {
        val packageManager = context.packageManager
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val selfPackage = context.packageName

        packageManager.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
            .mapNotNull { it.activityInfo?.applicationInfo }
            .distinctBy { it.packageName }
            .filter { it.packageName != selfPackage }
            .map { appInfo -> appInfo.toInstalledApp(packageManager) }
            .sortedBy { it.label.lowercase() }
    }

    private fun ApplicationInfo.toInstalledApp(packageManager: PackageManager): InstalledApp {
        val label = loadLabel(packageManager).toString()
        val icon = runCatching { loadIcon(packageManager).toBitmap() }.getOrNull()
        return InstalledApp(packageName = packageName, label = label, icon = icon)
    }
}
