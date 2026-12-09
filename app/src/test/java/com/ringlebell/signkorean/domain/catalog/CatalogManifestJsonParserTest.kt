package com.ringlebell.signkorean.domain.catalog

import com.ringlebell.signkorean.data.catalog.CatalogManifestJsonParser
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogManifestJsonParserTest {
    @Test
    fun bundledCatalog_containsAllRegionalCardsInEditorialOrder() {
        val json = File("src/main/assets/catalog/manifest.v1.json").readText()
        val manifest = CatalogManifestJsonParser.parse(json)

        assertEquals(
            listOf("호떡", "화장실", "명동역", "홍대입구역", "시장", "광화문역", "성수역", "여의도역", "핫도그", "출구", "환전", "약국", "택시", "카페", "삼겹살", "치킨", "한복"),
            manifest.cards.sortedBy { it.order }.take(17).map { it.koreanText },
        )
        assertEquals(101, manifest.cards.size)
        assertEquals("대전광역시청", manifest.cards.maxBy { it.order }.koreanText)
        assertTrue(manifest.cards.all { "en" in it.meanings.keys.map { tag -> tag.value } && "ja" in it.meanings.keys.map { tag -> tag.value } })
        val orderedCards = manifest.cards.sortedBy { it.order }
        assertEquals((0 until 101).toList(), orderedCards.map { it.order })
        assertEquals(orderedCards.map { it.id }, manifest.packs.single { it.id.value == "core" }.cardIds)
        assertTrue(orderedCards.all { card ->
            card.koreanText.isNotBlank() && card.romanizedPronunciation.isNotBlank() &&
                listOf("en", "ja").all { locale ->
                    val meaning = card.meanings.entries.single { it.key.value == locale }.value
                    meaning.label.isNotBlank() && meaning.context.isNotBlank()
                }
        })
        assertFalse(manifest.cards.any { it.koreanText == "포장" })
        assertEquals(101, manifest.packs.single { it.id.value == "core" }.cardIds.size)
        assertEquals(54949904L, manifest.packs.single { it.id.value == "core" }.sizeBytes)
        assertTrue(manifest.cards.filter { it.id.value.startsWith("busan-") }.all { "busan" in it.regions })
        assertTrue(manifest.cards.filter { it.id.value.startsWith("jeju-") }.all { "jeju" in it.regions })
        assertTrue(listOf("busan", "jeju", "jeonju", "daejeon").all { region ->
            manifest.cards.count { region in it.regions } >= 5
        })
        assertEquals(setOf("seoul", "busan", "jeju", "jeonju", "daejeon"), manifest.cards.flatMap { it.regions }.toSet())
        assertTrue(manifest.cards.filter { it.isShared }.any { it.koreanText == "화장실" })
        val validation = CatalogManifestValidator.validate(manifest, catalogMediaFiles())
        assertTrue(validation.isValid)
        assertTrue(validation.isReleaseReady)
        assertTrue(validation.rightsReviewRequired.isEmpty())
        assertEquals(manifest.cards.filter { it.source.rightsStatus == MediaRightsStatus.REVIEW_REQUIRED }.map { it.id }.toSet(), validation.rightsReviewRequired)
    }

    @Test
    fun parserMapsManifestFieldsAndRightsStatus() {
        val parsed = CatalogManifestJsonParser.parse("""
            {"schemaVersion":1,"defaultLocale":"en","cards":[{"id":"exit","order":0,"koreanText":"출구","romanizedPronunciation":"chul-gu","meanings":{"en":{"label":"Exit","context":"Follow this sign."},"ja":{"label":"出口","context":"この表示に従います。"}},"image":{"reference":"images/exit.jpg","altText":"station exit sign","focalPoint":[0.6,0.4]},"source":{"creator":"Author","sourceUrl":"https://example.org/photo","licenseId":"Public Domain","rightsStatus":"VERIFIED"},"regions":["busan"],"isShared":true}],"packs":[{"id":"core","version":"1","sizeBytes":1234,"cardIds":["exit"]}]}
        """.trimIndent())
        val card = parsed.cards.single()
        assertEquals(0.6, card.image.focalX, 0.0001)
        assertEquals(MediaRightsStatus.VERIFIED, card.source.rightsStatus)
        assertEquals(setOf("busan"), card.regions)
        assertTrue(card.isShared)
        assertEquals(1234L, parsed.packs.single().sizeBytes)
        assertTrue(CatalogManifestValidator.validate(parsed, setOf("images/exit.jpg")).isReleaseReady)
    }

    @Test
    fun parserRejectsFocalPointWithMissingCoordinate() {
        val malformed = """
            {"schemaVersion":1,"defaultLocale":"en","cards":[{"id":"exit","order":0,"koreanText":"출구","romanizedPronunciation":"chul-gu","meanings":{"en":{"label":"Exit","context":"Follow this sign."},"ja":{"label":"出口","context":"この表示に従います。"}},"image":{"reference":"images/exit.jpg","altText":"station exit sign","focalPoint":[0.6]},"source":{"creator":"Author","sourceUrl":"https://example.org/photo","licenseId":"Public Domain","rightsStatus":"VERIFIED"}}],"packs":[{"id":"core","version":"1","cardIds":["exit"]}]}
        """.trimIndent()
        val error = runCatching { CatalogManifestJsonParser.parse(malformed) }.exceptionOrNull()
        assertTrue(error is IllegalArgumentException)
    }

    private fun catalogMediaFiles(): Set<String> = File("src/main/assets/catalog")
        .walkTopDown().filter(File::isFile).map { it.relativeTo(File("src/main/assets/catalog")).invariantSeparatorsPath }
        .filter { it.startsWith("images/") || it.startsWith("audio/") }.toSet()
}
