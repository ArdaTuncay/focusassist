import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// RevenueCat anahtarında olduğu gibi (billing/RevenueCatInitializer.kt) gerçek Anthropic API
// anahtarı kaynağa YAZILMAZ. local.properties (gitignore'da) içine `anthropic.api.key=...`
// eklenirse BuildConfig.ANTHROPIC_API_KEY üzerinden okunur; yoksa boş string kalır ve
// TaskBreakdownRepository otomatik olarak yerel kural motoruna düşer.
val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { load(it) }
    }
}
val anthropicApiKey: String = localProperties.getProperty("anthropic.api.key") ?: ""
// Faz 5: RevenueCatInitializer'daki eski hardcoded "TODO_..." sabiti yerine, Anthropic anahtarıyla
// AYNI desen kullanılıyor artık — local.properties -> BuildConfig, asla kaynağa gömülmez.
val revenueCatApiKey: String = localProperties.getProperty("revenuecat.api.key") ?: ""
// GeminiTaskBreakdownProvider için AYNI güvenli desen — local.properties -> BuildConfig, asla
// kaynağa/git'e gömülmez. bkz. README "AI Görev Parçalama" ve data/remote/CloudProviderConfig.kt.
val geminiApiKey: String = localProperties.getProperty("gemini.api.key") ?: ""

// Faz 6: gerçek release keystore'u da AYNI desen — local.properties'e (gitignore'da) girilir,
// asla kaynağa/git'e gömülmez. Dördü de doluysa gerçek imzalama config'i kullanılır; biri bile
// eksikse `signingConfig` hiç atanmaz ve AGP imzasız bir release APK üretir (app-release-unsigned.apk)
// — gerçek keystore eklenene kadar beklenen, derlemeyi bozmayan durum budur. Nasıl keystore
// oluşturulacağı için README "Release İmzalama (Keystore)" bölümüne bak.
val releaseStoreFile: String? = localProperties.getProperty("release.store.file")
val releaseStorePassword: String? = localProperties.getProperty("release.store.password")
val releaseKeyAlias: String? = localProperties.getProperty("release.key.alias")
val releaseKeyPassword: String? = localProperties.getProperty("release.key.password")
val hasReleaseSigningConfig: Boolean = !releaseStoreFile.isNullOrBlank() &&
    !releaseStorePassword.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPassword.isNullOrBlank()

// Versiyonlama şeması (Faz 6): versionName TEK doğruluk kaynağı (semver MAJOR.MINOR.PATCH,
// bkz. CHANGELOG.md — her sürüm orada da bir giriş olarak tutulmalı). versionCode ondan türetiliyor
// (major*10_000 + minor*100 + patch) — Play Console her yüklemede kesinlikle artan bir versionCode
// istiyor; bu şema MINOR/PATCH artışlarında elle senkronize etmeyi gerektirmeden doğru sırayı
// garanti ediyor (ör. 0.2.0 -> 10200, 0.1.1 -> 10101 gibi hatalara düşmeden — MINOR/PATCH her biri
// 0-99 aralığında kalmalı, aksi halde versionCode çakışabilir).
val appVersionName = "0.1.0"
fun versionCodeFor(versionName: String): Int {
    val parts = versionName.split(".").map { it.toInt() }
    val (major, minor, patch) = Triple(parts[0], parts[1], parts[2])
    return major * 10_000 + minor * 100 + patch
}

android {
    namespace = "com.ardatuncay.focusassist"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ardatuncay.focusassist"
        minSdk = 26
        targetSdk = 36
        versionCode = versionCodeFor(appVersionName)
        versionName = appVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "ANTHROPIC_API_KEY", "\"$anthropicApiKey\"")
        buildConfigField("String", "REVENUECAT_API_KEY", "\"$revenueCatApiKey\"")
        buildConfigField("String", "GEMINI_API_KEY", "\"$geminiApiKey\"")
    }

    signingConfigs {
        if (hasReleaseSigningConfig) {
            create("release") {
                storeFile = file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasReleaseSigningConfig) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests {
            // android.util.Log gibi Android SDK stub'ları JVM unit testlerinde varsayılan olarak
            // exception fırlatır; Log çağrıları test edilen davranışın parçası değil (sessiz no-op
            // olmaları yeterli), bu yüzden varsayılan değer dönmeleri sağlandı.
            isReturnDefaultValues = true
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    lint {
        // mipmap-anydpi-v26 standart adaptive icon konvansiyonudur (Android Studio şablonuyla aynı);
        // "-v26" olmadan AAPT kaynağı çözemiyor, bu yüzden bu nitpick kasıtlı olarak kapatıldı.
        disable += "ObsoleteSdkInt"
        // Türkçede bu formatın plural karşılığı yok ("1 dakikada" / "5 dakikada" aynı yapıda);
        // plurals.xml eklemek gereksiz karmaşıklık katardı.
        disable += "PluralsCandidate"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    // MainActivity'nin registerForActivityResult (POST_NOTIFICATIONS izni) kullanabilmesi için
    // lint'in gerektirdiği minimum sürüm (1.3.0) — transitive olarak gelen 1.1.0 yetersizdi.
    implementation(libs.androidx.fragment.ktx)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.revenuecat.purchases)
    implementation(libs.okhttp)
    implementation(libs.androidx.work.runtime.ktx)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    // Android'in kendi org.json'u (android.jar) JVM unit testlerinde no-op bir stub'tır (bkz. Faz 2
    // notu, CLAUDE.md) — bu yüzden ClaudeTaskBreakdownProvider'ın JSON parse mantığı hiç test
    // edilememişti. GeminiTaskBreakdownProviderTest'in gerçek parse mantığını (org.json.JSONObject
    // üzerinden) doğrulayabilmesi için sadece test classpath'ine json.org'un GERÇEK referans
    // implementasyonu ekleniyor — ana kod hâlâ Android SDK'nın org.json'unu kullanıyor, sadece test
    // çalışma zamanında gerçek bir implementasyon devreye giriyor.
    testImplementation(libs.json.org)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    // Daha önce sadece espresso-core üzerinden TRANSITİF olarak geliyordu (1.7.0) — "Failed to
    // instantiate test runner class androidx.test.internal.runner.junit4.AndroidJUnit4ClassRunner"
    // hatasının standart/önerilen düzeltmesi olarak (bkz. CLAUDE.md) artık AÇIKÇA da bildiriliyor,
    // implicit transitive çözümlemeye bağımlı kalınmasın diye. Sürüm zaten öncesinde de 1.7.0'a
    // çözümleniyordu — yeni bir versiyon eklemedi, sadece netleştirdi.
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.work.testing)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}
