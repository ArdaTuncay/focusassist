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

android {
    namespace = "com.ardatuncay.focusassist"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ardatuncay.focusassist"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "ANTHROPIC_API_KEY", "\"$anthropicApiKey\"")
        buildConfigField("String", "REVENUECAT_API_KEY", "\"$revenueCatApiKey\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
    androidTestImplementation(platform(libs.androidx.compose.bom))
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
