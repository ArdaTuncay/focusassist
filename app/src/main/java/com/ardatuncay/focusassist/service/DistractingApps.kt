package com.ardatuncay.focusassist.service

/**
 * v1 spike için sabit "dağıtıcı uygulama" paket adı listesi.
 * Kullanıcı tanımlı/ayarlanabilir liste v1 spike kapsamında değil (roadmap.md Faz 0).
 */
object DistractingApps {
    val PACKAGE_NAMES: Set<String> = setOf(
        "com.instagram.android",
        "com.zhiliaoapp.musically", // TikTok (uluslararası paket adı)
        "com.ss.android.ugc.trill", // TikTok (bazı bölgeler)
        "com.google.android.youtube",
        "com.twitter.android", // X / Twitter
        "com.facebook.katana",
        "com.reddit.frontpage",
        "com.snapchat.android",
        "com.pinterest"
    )

    fun labelFor(packageName: String): String = when (packageName) {
        "com.instagram.android" -> "Instagram"
        "com.zhiliaoapp.musically", "com.ss.android.ugc.trill" -> "TikTok"
        "com.google.android.youtube" -> "YouTube"
        "com.twitter.android" -> "X (Twitter)"
        "com.facebook.katana" -> "Facebook"
        "com.reddit.frontpage" -> "Reddit"
        "com.snapchat.android" -> "Snapchat"
        "com.pinterest" -> "Pinterest"
        else -> packageName
    }
}
