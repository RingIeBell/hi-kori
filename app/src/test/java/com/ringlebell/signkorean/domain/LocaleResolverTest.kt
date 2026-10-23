package com.ringlebell.signkorean.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LocaleResolverTest {
    private val english = LocaleTag.from("en")
    private val japanese = LocaleTag.from("ja")

    @Test
    fun resolvesExactLocaleThenLanguageMatch() {
        val available = setOf(english, japanese)

        assertEquals(japanese, LocaleResolver.resolve(LocaleTag.from("ja-JP"), available, english))
        assertEquals(english, LocaleResolver.resolve(LocaleTag.from("en-US"), available, english))
    }

    @Test
    fun unsupportedLanguageUsesCatalogDefaultAndNeverReturnsBlank() {
        val result = LocaleResolver.resolve(LocaleTag.from("fr-FR"), setOf(english, japanese), japanese)

        assertEquals(japanese, result)
        assertEquals(false, result.value.isBlank())
    }

    @Test
    fun defaultCanFallBackByLanguageAndEmptyCatalogIsRejected() {
        assertEquals(
            LocaleTag.from("en-GB"),
            LocaleResolver.resolve(LocaleTag.from("ko"), setOf(LocaleTag.from("en-GB")), english),
        )
        assertThrows(IllegalArgumentException::class.java) {
            LocaleResolver.resolve(english, emptySet(), english)
        }
    }

    @Test
    fun languageMatchAndLastResortFallbackAreDeterministic() {
        val englishGb = LocaleTag.from("en-GB")
        val englishUs = LocaleTag.from("en-US")
        val japanese = LocaleTag.from("ja")
        val available = linkedSetOf(japanese, englishUs, englishGb)

        assertEquals(englishGb, LocaleResolver.resolve(LocaleTag.from("en-AU"), available, japanese))
        assertEquals(englishGb, LocaleResolver.resolve(LocaleTag.from("fr-FR"), available, LocaleTag.from("ko")))
    }
}
