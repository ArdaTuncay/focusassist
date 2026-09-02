package com.ardatuncay.focusassist.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * `design-reference/` altındaki Claude Design çıktısından (FocusAssist Screens.dc.html) BİREBİR
 * çıkarılan renk değerleri — tahmin edilmedi, gerçek CSS'teki hex/rgba değerleri kopyalandı.
 * Marka ilkesi (bkz. design-reference/uploads/claude-design-prompt.md): "alarm değil, şafak" —
 * odak = amber (bulutları yaran güneş), mola = toz mavisi (durulan gökyüzü). KIRMIZI/mor
 * (Material You varsayılanı) hiçbir yerde kullanılmaz.
 */

// ---- Açık tema ----
val LightBackground = Color(0xFFFAFAF7) // zemin
val LightSurface = Color(0xFFF3F2EE) // kart/yüzey
val LightOnBackground = Color(0xFF2B2825) // birincil metin (sıcak antrasit, saf siyah değil)
val LightOnSurfaceVariant = Color(0xFF6F6A62) // ikincil metin
val LightFocusAccent = Color(0xFFD9A441) // Odak fazı / birincil aksiyon (amber)
val LightBreakAccent = Color(0xFF7C87AC) // Mola fazı / ikincil aksiyon (toz mavisi)
val LightWaiting = Color(0xFFA8A296) // nötr "bekliyor" durumu — KIRMIZI DEĞİL (guilt-free)
val LightFocusBadgeText = Color(0xFFB9822E) // Odak rozeti üzerindeki metin (amber tint zemin üstünde)
val LightBreakBadgeText = Color(0xFF4F5A80) // Mola rozeti üzerindeki metin (periwinkle tint zemin üstünde)
val LightToggleTrackOff = Color(0xFFDAD7D0)
val LightScrim = Color(0x592B2825) // görev tamamlama modalinin arkaplan karartması (35% #2B2825)
// Yumuşatılmış periwinkle (LightBreakAccent'in ~%35 zemin üstü blend'i, solid) — NavigationBar
// seçili sekme indicator'ı ve "Bulut önerisi" gibi rozet zeminleri için. Tam dolgun periwinkle
// yerine bu kullanılıyor çünkü brief "Canlılık Dengesi": günlük/fonksiyonel yüzeyler düşük
// doygunlukta kalmalı, canlı ton sadece maskot/kutlama gibi özel anlarda.
val LightSecondaryContainer = Color(0xFFCED2DD)

// M3'ün colorScheme() builder'ı sadece EXPLICIT verilen rolleri değiştirir — verilmeyen roller
// (surfaceContainer/-Low/-High/-Highest/-Lowest) M3'ün kendi VARSAYILAN "Baseline" (mor tabanlı)
// paletinden geliyordu. NavigationBar'ın containerColor'ı tam olarak bu role bakıyor — bu yüzden
// gerçek cihazda (özellikle açık temada) belirgin bir MOR/lavanta alt navigasyon çubuğu görüldü.
// Bu sabitler o sızıntıyı kapatmak için: hepsi LightSurface'e (kart tonu) sabitlendi.
val LightSurfaceContainer = LightSurface

// ---- Koyu tema ----
val DarkBackground = Color(0xFF211E1A) // zemin (sıcak kömür, saf siyah DEĞİL)
val DarkSurface = Color(0xFF2A2622) // kart/yüzey
val DarkOnBackground = Color(0xFFF3F0EB) // birincil metin
val DarkOnSurfaceVariant = Color(0xFFA79E92) // ikincil metin
val DarkFocusAccent = Color(0xFFE3B15C) // Odak fazı (aynı amber, koyu zeminde parlatılmış)
val DarkBreakAccent = Color(0xFF95A0C4) // Mola fazı (aynı periwinkle, koyu zeminde parlatılmış)
val DarkWaiting = Color(0xFFB8B2A6) // nötr "bekliyor" durumu
val DarkToggleTrackOff = Color(0xFF3A352F)
val DarkScrim = Color(0x80000000) // görev tamamlama modalinin arkaplan karartması (50% siyah)
val DarkSecondaryContainer = Color(0xFF4F515B) // yumuşatılmış periwinkle (DarkBreakAccent'in ~%35 blend'i)
val DarkSurfaceContainer = DarkSurface

// ---- Maskot "Kütük" — kutlama anındaki anten parıltısı (tema başına farklı ton) ----
val MascotCelebrationGlowLight = Color(0xFFF0CC85)
val MascotCelebrationGlowDark = Color(0xFFF0C978)
