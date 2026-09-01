package com.ardatuncay.focusassist.service

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings

/**
 * PACKAGE_USAGE_STATS normal bir runtime izin değildir; kullanıcı Ayarlar'dan manuel vermelidir.
 * Bu yüzden burada AppOpsManager üzerinden fiilen izin verilip verilmediği kontrol edilir.
 */
object UsageAccessPermission {

    // unsafeCheckOpNoThrow API 29+ gerektirir (minSdk 26 için altta eski checkOpNoThrow'a düşülüyor);
    // Kotlin derleyicisi platformdaki her iki overload'u da farklı API seviyelerinde deprecated
    // işaretliyor, bu yüzden fonksiyon seviyesinde bastırıldı.
    @Suppress("DEPRECATION")
    fun isGranted(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun buildSettingsIntent(): Intent =
        Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
}
