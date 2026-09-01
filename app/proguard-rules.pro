# Add project specific ProGuard rules here.
# https://developer.android.com/studio/build/shrinker

# Faz 6: release build type artık minifyEnabled + shrinkResources ile derleniyor (bkz. app/build.gradle.kts).
# `./gradlew assembleRelease` bu haliyle sorunsuz derlendi (R8 "missing classes" hatası vermedi) —
# Room, Compose, OkHttp, RevenueCat, WorkManager gibi kütüphaneler kendi consumer-rules.pro'larını
# AAR'larıyla birlikte getiriyor, ayrıca -keep kuralı eklemeye GEREK KALMADI. Release APK'nın gerçek
# bir cihazda ÇALIŞTIĞI (sadece derlendiği değil) bu oturumda test EDİLEMEDİ — bkz.
# docs/launch-checklist.md. Runtime'da bir ClassNotFoundException/NoSuchMethodError görülürse önce
# hangi kütüphaneden geldiğine bakıp o kütüphane için özel bir -keep kuralı eklenmeli.
