package com.ardatuncay.focusassist.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FocusAssistTypography,
        shapes = FocusAssistShapes,
        content = content
    )
}
