package com.ardatuncay.focusassist.domain.breakdown

import java.util.Locale

/**
 * İnternet yokken veya bulut çağrısı başarısız olduğunda devreye giren, kalıp-tabanlı offline
 * fallback (roadmap.md Faz 2). Basit anahtar kelime eşleştirmesiyle görevi 6 kategoriden birine
 * yönlendirir; hiçbiri eşleşmezse güvenli, genel bir 3 adımlı şablona düşer. Asla exception fırlatmaz.
 */
object LocalRuleBreakdownProvider : TaskBreakdownProvider {

    override suspend fun breakDown(taskTitle: String): TaskBreakdownResult {
        val category = categorize(taskTitle)
        val steps = TEMPLATES.getValue(category)
            .mapIndexed { index, text -> MicroStep(order = index + 1, text = text) }
        return TaskBreakdownResult(steps = steps, source = BreakdownSource.LOCAL)
    }

    private fun categorize(taskTitle: String): Category {
        val normalized = taskTitle.lowercase(Locale.getDefault())
        return Category.entries.firstOrNull { category ->
            category.keywords.any { keyword -> normalized.contains(keyword) }
        } ?: Category.GENERIC
    }

    private enum class Category(val keywords: List<String>) {
        CLEANING(listOf("temizlik", "temizle", "süpür", "bulaşık", "çamaşır", "toz al", "ev işi", "oda topla")),
        EMAIL(listOf("e-posta", "eposta", "mail", "e posta")),
        CALL(listOf("ara", "telefon", "randevu", "arama yap")),
        SHOPPING(listOf("alışveriş", "market", "satın al", "alışveriş listesi")),
        PAPERWORK(listOf("evrak", "belge", "form", "başvuru", "fatura", "vergi")),

        // Hiçbir kategoriyle eşleşmeyen görevler için güvenli varsayılan — her zaman en son kontrol edilir.
        GENERIC(emptyList())
    }

    private val TEMPLATES: Map<Category, List<String>> = mapOf(
        Category.CLEANING to listOf(
            "Odaya gir ve en dağınık köşeyi seç",
            "5 dakikalık bir zamanlayıcı kur",
            "Sadece o köşedeki eşyaları topla",
            "Çöpü/kirli bulaşığı ilgili yere götür",
            "Bitirince kendine küçük bir mola ver"
        ),
        Category.EMAIL to listOf(
            "Kime yazacağını ve konusunu tek cümleyle not et",
            "Sadece konu satırını yaz",
            "2-3 cümlelik ana mesajı yaz, mükemmel olmasın",
            "Gözden geçirmeden gönder tuşuna bas"
        ),
        Category.CALL to listOf(
            "Aranacak kişinin adını ve numarasını hazır et",
            "Ne söyleyeceğini 1-2 madde halinde not al",
            "Numarayı çevir, çalmasını bekle",
            "Konuşmayı bitirdiğinde küçük bir işaret koy"
        ),
        Category.SHOPPING to listOf(
            "Evdeki dolabı/buzdolabını hızlıca kontrol et",
            "Eksik olanları tek tek yaz",
            "Listeyi kategoriye göre sırala",
            "Listeyi telefonuna veya kağıda kaydet"
        ),
        Category.PAPERWORK to listOf(
            "Gereken belgeleri tek bir yere topla",
            "Formun ilk bölümünü doldur",
            "5 dakika ara ver",
            "Kalan bölümleri doldur ve tekrar kontrol et",
            "Gönder veya teslim et"
        ),
        Category.GENERIC to listOf(
            "Göreve başlamak için gereken tek bir şeyi hazırla",
            "İlk 2 dakikayı sadece başlamaya ayır",
            "Devam edip etmeyeceğine 2 dakika sonra karar ver"
        )
    )
}
