package com.ardatuncay.focusassist

/**
 * GERÇEK, ücretli/kotalı bir dış API'ye (ör. Gemini) karşı çalışan enstrümantasyon testlerini
 * işaretler — sıradan `./gradlew connectedDebugAndroidTest` çalıştırmasının bunları FARKINA VARMADAN
 * çalıştırmaması için (bkz. TESTING.md "Gemini Gerçek API Testleri").
 *
 * Bu projede henüz CI'da `connectedAndroidTest` çalıştırılmıyor (bkz. `.github/workflows/ci.yml`),
 * bu yüzden bugün otomatik bir maliyet riski yok — ama biri ileride ekleyecek olursa şu argümanla
 * bu sınıfları HARİÇ TUTMASI gerekiyor:
 * ```
 * ./gradlew connectedDebugAndroidTest \
 *   -Pandroid.testInstrumentationRunnerArguments.notAnnotation=com.ardatuncay.focusassist.RealApiTest
 * ```
 */
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS)
annotation class RealApiTest
