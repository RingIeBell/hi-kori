package com.ringlebell.signkorean.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DomainModelTest {
    @Test
    fun emptyCardId_isRejectedAndValidIdIsNormalized() {
        assertEquals("exit-sign", SignCardId.from(" exit-sign ").value)
        assertThrows(IllegalArgumentException::class.java) { SignCardId.from(" ") }
    }

    @Test
    fun blankMeaning_isRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            LocalizedMeaning(LocaleTag.from("en"), " ", "A useful context")
        }
        assertThrows(IllegalArgumentException::class.java) {
            LocalizedMeaning(LocaleTag.from("ja"), "出口", " ")
        }
    }

    @Test
    fun signCard_acceptsLocalizedMeaningsAndRejectsMismatchedLocale() {
        val english = LocaleTag.from("en_US")
        val japanese = LocaleTag.from("ja-JP")
        assertEquals("en-US", english.value)
        assertEquals("zh-Hans-CN-u-nu-hanidec", LocaleTag.from("zh-Hans-CN-u-nu-hanidec").value)
        assertThrows(IllegalArgumentException::class.java) { LocaleTag.from("en--US") }
        SignCard(
            id = SignCardId.from("exit-sign"),
            order = 0,
            koreanText = "출구",
            romanizedPronunciation = "chul-gu",
            imageReference = "images/exit-sign.webp",
            meanings = mapOf(
                english to LocalizedMeaning(english, "Exit", "Follow this sign to leave the station."),
                japanese to LocalizedMeaning(japanese, "出口", "駅から外へ出る方向を示す表示です。"),
            ),
        )
        assertThrows(IllegalArgumentException::class.java) {
            SignCard(
                id = SignCardId.from("bathroom"), order = 1, koreanText = "화장실",
                romanizedPronunciation = "hwa-jang-sil", imageReference = "images/bathroom.webp",
                meanings = mapOf(english to LocalizedMeaning(japanese, "トイレ", "施設内のトイレを示す表示です。")),
            )
        }
    }

    @Test
    fun duplicateSessionCards_andInvalidSessionIndex_areRejected() {
        val first = SignCardId.from("exit")
        val second = SignCardId.from("toilet")
        assertThrows(IllegalArgumentException::class.java) {
            LearningSession(SessionId.from("session-1"), listOf(first, first))
        }
        assertThrows(IllegalArgumentException::class.java) {
            LearningSession(SessionId.from("session-2"), listOf(first, second), currentIndex = 2)
        }
    }

    @Test
    fun completedSessionPointsPastLastCard() {
        val cards = listOf(SignCardId.from("exit"))
        val session = LearningSession(SessionId.from("session-3"), cards, currentIndex = 1, isCompleted = true)
        assertEquals(1, session.currentIndex)
        assertThrows(IllegalArgumentException::class.java) {
            LearningSession(SessionId.from("session-4"), cards, currentIndex = 0, isCompleted = true)
        }
    }

    @Test
    fun favorite_rejectsNegativeFavoriteTimestamp() {
        assertThrows(IllegalArgumentException::class.java) {
            Favorite(SignCardId.from("market"), addedAtEpochMillis = -1)
        }
    }

    @Test
    fun duplicatePackCards_andBlankVersion_areRejected() {
        val card = SignCardId.from("cafe")
        assertThrows(IllegalArgumentException::class.java) {
            ContentPack(ContentPackId.from("starter"), version = " ", cardIds = listOf(card))
        }
        assertThrows(IllegalArgumentException::class.java) {
            ContentPack(ContentPackId.from("starter"), version = "1", cardIds = listOf(card, card))
        }
    }
}
