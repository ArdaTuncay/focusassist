package com.ardatuncay.focusassist.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * design-reference/'teki HTML'den çıkarılan köşe yarıçapı hiyerarşisi (3 seviye + pill) —
 * "her şeyi aynı yuvarlaklıkta kart yapma" ilkesi (claude-design-prompt.md "Şekil ve Yerleşim").
 * - Nested seçilebilir satır (ör. Ayarlar > Görünüm içindeki Açık/Koyu satırı): 10dp
 * - Standart kart/liste öğesi (görev satırı, ayar grubu konteyneri): 14dp
 * - "An" konteyneri (kutlama modalı gibi tek seferlik özel anlar): 20dp
 * - Birincil aksiyon butonları/chip/toggle: tam pill (CircleShape ile aynı, kenar yarıçapı
 *   kısa kenarın yarısı — herhangi bir boyutta gerçek "stadium" şekli garanti eder)
 */
val FocusAssistShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = CircleShape
)
