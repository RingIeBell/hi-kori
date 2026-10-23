package com.ringlebell.signkorean.designsystem

import android.content.res.Configuration
import android.os.Build

@Suppress("DEPRECATION")
fun Configuration.primaryLanguageCode(): String {
    val language = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        locales.get(0)?.language
    } else {
        locale?.language
    }
    return language?.takeIf(String::isNotBlank) ?: "en"
}
