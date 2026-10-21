package com.ringlebell.signkorean.domain

data class AppSettings(
    val language: LocaleTag = LocaleTag.from("en"),
    val autoPlayPronunciation: Boolean = false,
    val soundEffects: Boolean = true,
    val reduceMotion: Boolean = false,
    val textSize: TextSizeOption = TextSizeOption.NORMAL,
)

enum class TextSizeOption { NORMAL, LARGE, EXTRA_LARGE }
