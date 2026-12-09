package com.ringlebell.signkorean.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LearningDeckBuilderTest {
    private val editorialOrder = listOf("hotteok", "toilet", "market", "cafe", "taxi").map(SignCardId::from)

    @Test
    fun combinesInstalledPacksOnceInEditorialOrderAndSkipsEmptyPack() {
        val packs = listOf(
            listOf(id("taxi"), id("hotteok")),
            emptyList(),
            listOf(id("cafe"), id("market"), id("hotteok")),
        )
        assertEquals(listOf("hotteok", "market", "cafe", "taxi"), LearningDeckBuilder.combine(packs, editorialOrder).map { it.value })
    }

    @Test
    fun emptyInstalledPacksProduceEmptyDeck() {
        assertEquals(emptyList<SignCardId>(), LearningDeckBuilder.combine(emptyList(), editorialOrder))
        assertEquals(emptyList<SignCardId>(), LearningDeckBuilder.combine(listOf(emptyList()), editorialOrder))
    }

    @Test
    fun duplicateEditorialIdsAndUnknownInstalledIdsAreRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            LearningDeckBuilder.combine(listOf(listOf(id("market"))), editorialOrder + id("market"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            LearningDeckBuilder.combine(listOf(listOf(id("unknown"))), editorialOrder)
        }
    }

    private fun id(value: String) = SignCardId.from(value)
}
