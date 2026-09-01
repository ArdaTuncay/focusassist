package com.ardatuncay.focusassist.billing

import android.content.Context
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
 *   3. Anahtarı BuildConfig üzerinden enjekte et (local.properties -> buildConfigField),
 *      asla kaynak koduna gömme / git'e commit etme.
 */
object RevenueCatInitializer {

    // Gerçek anahtar gelene kadar SDK'yı hiç configure etmiyoruz; boş/placeholder anahtarla
    // configure etmek RevenueCat sunucusuna anlamsız istekler atar ve crash'e sebep olabilir.
    private const val PLACEHOLDER_API_KEY = "TODO_REVENUECAT_PUBLIC_SDK_KEY"

    fun initializeIfConfigured(context: Context) {
        if (PLACEHOLDER_API_KEY.startsWith("TODO_")) {
            return
        }
        Purchases.logLevel = LogLevel.DEBUG
        Purchases.configure(
            PurchasesConfiguration.Builder(context, PLACEHOLDER_API_KEY).build()
        )
    }
}
