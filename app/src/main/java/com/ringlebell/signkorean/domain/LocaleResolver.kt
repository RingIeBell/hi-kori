package com.ringlebell.signkorean.domain

/** Picks the closest available content locale and always returns a valid catalog locale. */
object LocaleResolver {
    fun resolve(
        requested: LocaleTag,
        available: Set<LocaleTag>,
        defaultLocale: LocaleTag,
    ): LocaleTag {
        require(available.isNotEmpty()) { "At least one localized catalog entry is required." }

        return available.firstOrNull { it == requested }
            ?: bestLanguageMatch(requested, available)
            ?: available.firstOrNull { it == defaultLocale }
            ?: bestLanguageMatch(defaultLocale, available)
            ?: available.sortedBy(LocaleTag::value).first()
    }

    private fun bestLanguageMatch(locale: LocaleTag, available: Set<LocaleTag>): LocaleTag? =
        available
            .asSequence()
            .filter { it.language == locale.language }
            .sortedWith(compareBy<LocaleTag>({ it.value != it.language }, LocaleTag::value))
            .firstOrNull()
}
