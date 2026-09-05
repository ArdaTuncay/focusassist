package com.ardatuncay.focusassist.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.ardatuncay.focusassist.domain.theme.ThemePreference
import com.ardatuncay.focusassist.domain.theme.resolveDarkTheme

/**
 * design-reference/'teki Claude Design çıktısından (FocusAssist Screens.dc.html) çıkarılan
 * marka renk sistemi — "alarm değil, şafak": odak=amber, mola=toz mavisi. Material You'nun
 * varsayılan dinamik (lavanta/mor) rengi KASITLI OLARAK KALDIRILDI — dynamicColor artık
 * varsayılan olarak false (design brief'in "Material You'nun mevcut varsayılan moru tamamen
 * kaldırılsın" gereksinimi).
 *
 * Rol eşlemesi (CircularTimerView gibi mevcut composable'lar ZATEN colorScheme.primary /
 * .tertiary / .surfaceVariant kullanıyordu — bu yüzden kod değişmeden, sadece bu rollerin
 * karşılık geldiği renkler değişerek odak/mola halkaları otomatik doğru renklere kavuştu):
 * primary=odak amber, tertiary=mola periwinkle, secondary=mola periwinkle (ikincil aksiyonlar).
 */
private val LightColors = lightColorScheme(
    primary = LightFocusAccent,
    onPrimary = LightOnBackground,
    primaryContainer = LightFocusAccent,
    onPrimaryContainer = LightOnBackground,
    secondary = LightBreakAccent,
    onSecondary = LightOnBackground,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnBackground,
    tertiary = LightBreakAccent,
    onTertiary = LightOnBackground,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightBackground,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurface,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightWaiting,
    scrim = LightScrim,
    // GÖREV 2 denetimi (bkz. CLAUDE.md tablo): `error` PaywallScreen'de gerçekten kullanılıyordu
    // ama tanımsızdı — M3'ün varsayılan alarm kırmızısına düşüyordu (design-reference brief'inin
    // "kırmızı/turuncu-alarm hiçbir yerde kullanılmasın" kuralını ihlal). Marka paletine uyan kil
    // tonuna sabitlendi.
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    // NavigationBar'ın containerColor'ı dahil, "surfaceContainer ailesi" hiçbir yerde belirtilmezse
    // M3'ün varsayılan mor "Baseline" paletine düşüyordu — hepsi nötr kart tonuna sabitlendi.
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerLow = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainer,
    surfaceContainerLowest = LightBackground,
    surfaceContainerHighest = LightSurfaceContainer
)

private val DarkColors = darkColorScheme(
    primary = DarkFocusAccent,
    onPrimary = DarkBackground,
    primaryContainer = DarkFocusAccent,
    onPrimaryContainer = DarkBackground,
    secondary = DarkBreakAccent,
    onSecondary = DarkBackground,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnBackground,
    tertiary = DarkBreakAccent,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkBackground,
    onSurface = DarkOnBackground,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkWaiting,
    scrim = DarkScrim,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerLow = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainer,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerHighest = DarkSurfaceContainer
)

/**
 * Maskot vector drawable'ları eskiden `drawable-night/` qualifier'ıyla ayrılıyordu — bu, Android'in
 * GERÇEK sistem koyu mod ayarına göre seçim yapması demekti, uygulamanın kendi ThemePreference
 * override'ına göre DEĞİL. Sonuç: sistem koyu + uygulama içi "Açık" zorlanmışken (veya tersi)
 * maskot yanlış tondan render ediliyordu — cihazda piksel örneklemesiyle KANITLANDI (design-mockup
 * karşılaştırma turu, 2026-09-05). Düzeltme: `-night` qualifier'ı tamamen kaldırıldı (dosyalar
 * `_dark` son ekiyle tek bir `drawable/` klasörüne taşındı), seçim artık burada, GERÇEK etkin
 * temaya (`resolveDarkTheme()`'in döndürdüğü değer, sistem qualifier'ı değil) bakan bu
 * CompositionLocal üzerinden composable içinde yapılıyor.
 */
val LocalDarkTheme = staticCompositionLocalOf { false }

/** Bir mascot composable'ının `painterResource`'a geçeceği kaynağı, GERÇEK etkin temaya göre seçer. */
@Composable
fun mascotDrawable(@DrawableRes light: Int, @DrawableRes dark: Int): Int =
    if (LocalDarkTheme.current) dark else light

/**
 * GÖREV 2: design-reference'ten çıkarılmış ama hiç bağlanmamış `LightToggleTrackOff`/
 * `DarkToggleTrackOff` token'ları — Switch'in "off" track rengine bağlandı (M3 varsayılanı yerine).
 */
@Composable
fun focusAssistSwitchColors() = androidx.compose.material3.SwitchDefaults.colors(
    uncheckedTrackColor = if (LocalDarkTheme.current) DarkToggleTrackOff else LightToggleTrackOff
)

/**
 * GÖREV 2: design-reference'ten çıkarılmış ama hiç bağlanmamış `LightFocusBadgeText`/
 * `LightBreakBadgeText` — FocusScreen'deki faz rozetinin metin rengine bağlandı (ham
 * `colorScheme.primary`/`tertiary` yerine). Koyu tema için ayrı bir rozet-metin tonu HTML'den hiç
 * çıkarılmamıştı (sadece açık tema değerleri vardı) — mockup'ın koyu tema rozet piksellerini
 * örnekleyince zaten `DarkFocusAccent`e (~#E2B162 vs #E3B15C, pratikte aynı) çok yakın çıktı, bu
 * yüzden koyu temada mevcut `colorScheme.primary`/`tertiary` davranışı DEĞİŞTİRİLMEDİ — sadece açık
 * temada özel çıkarılmış token'lar kullanılıyor.
 */
@Composable
fun focusBadgeTextColor() = if (LocalDarkTheme.current) null else LightFocusBadgeText

@Composable
fun breakBadgeTextColor() = if (LocalDarkTheme.current) null else LightBreakBadgeText

/**
 * GÖREV 3: Ayarlar'daki seçim satırları (Ton/Bildirim sıklığı/Görünüm — hepsi aynı
 * RadioButton+Row deseni) için mockup'taki gibi seçili satırın etrafına amber/toprak tonlu bir
 * vurgu arka planı. Seçili değilken tamamen şeffaf (grup kartının kendi zeminini gösterir).
 */
@Composable
fun selectableRowHighlight() =
    if (LocalDarkTheme.current) DarkFocusAccent.copy(alpha = 0.18f) else LightFocusAccent.copy(alpha = 0.18f)

/**
 * GÖREV 5: Görev Tamamlandı modalindeki "Kapat" butonu mockup'ta diğer amber CTA'lardan
 * (Başla/Duraklat) KASITLI OLARAK farklı — ters kontrast (açık temada siyah zemin + beyaz metin,
 * koyu temada beyaz/krem zemin + koyu metin). `colorScheme.inverseSurface/inverseOnSurface`
 * BİLEREK kullanılmadı (M3 Baseline'ın kendi ters rengi bu projenin markasıyla ilgisiz, mor
 * tabanlı bir ton üretir) — bunun yerine `onBackground`/`background`'ın kendisi ters çevrilerek
 * marka paletiyle tutarlı, gerçek bir "invert" elde edildi.
 */
@Composable
fun inverseButtonContainerColor() = if (LocalDarkTheme.current) DarkOnBackground else LightOnBackground

@Composable
fun inverseButtonContentColor() = if (LocalDarkTheme.current) DarkBackground else LightBackground

/**
 * GÖREV 1 (Ayarlar > Görünüm): `themePreference` SYSTEM ise mevcut `isSystemInDarkTheme()`
 * davranışı korunuyor; LIGHT/DARK ise sistem temasını görmezden gelip zorluyor. Room'daki
 * tercih değiştiğinde (bkz. SettingsViewModel.setThemePreference) bu composable'ı çağıran
 * MainActivity'deki state de değişip anında recomposition tetikliyor — uygulamayı yeniden
 * başlatmaya gerek yok.
 */
@Composable
fun FocusAssistTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = resolveDarkTheme(themePreference, systemInDarkTheme = isSystemInDarkTheme())
    val colorScheme = if (darkTheme) DarkColors else LightColors

    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FocusAssistTypography,
            shapes = FocusAssistShapes,
            content = content
        )
    }
}
