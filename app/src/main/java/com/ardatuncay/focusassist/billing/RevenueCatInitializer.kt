package com.ardatuncay.focusassist.billing

import android.content.Context
import com.ardatuncay.focusassist.BuildConfig
import com.revenuecat.purchases.LogLevel
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration

/**
 * RevenueCat + Google Play Billing entegrasyonu (roadmap.md Faz 1 — erken kurulum,
 * "sona ertelenmeyecek" kararı). Play Billing bağımlılığı ayrıca eklenmedi çünkü RevenueCat'in
 * "purchases" SDK'sı Play Billing Library'yi kendi içinde transitive bağımlılık olarak getirir
 * ve doğrudan Play Billing çağrısı yapmamak, RevenueCat'in resmi önerdiği entegrasyon şeklidir.
 *
 * TODO(ardatuncay05@gmail.com): Gerçek RevenueCat API anahtarını buraya GİRME. Bunun yerine:
 *   1. RevenueCat hesabı aç (https://app.revenuecat.com), bir proje ve Android app oluştur.
 *   2. Play Console'da uygulamayı oluştur, RevenueCat'e Play Console servis hesabı bağla.
 *   3. `local.properties`'e `revenuecat.api.key=...` ekle — `BuildConfig.REVENUECAT_API_KEY`
 *      üzerinden okunur (Faz 2'deki Anthropic anahtarıyla AYNI desen, bkz. app/build.gradle.kts).
 */
object RevenueCatInitializer {

    fun isConfigured(): Boolean = BuildConfig.REVENUECAT_API_KEY.isNotBlank()

    fun initializeIfConfigured(context: Context) {
        if (!isConfigured()) return
        Purchases.logLevel = LogLevel.DEBUG
        Purchases.configure(
            PurchasesConfiguration.Builder(context, BuildConfig.REVENUECAT_API_KEY).build()
        )
    }
}
