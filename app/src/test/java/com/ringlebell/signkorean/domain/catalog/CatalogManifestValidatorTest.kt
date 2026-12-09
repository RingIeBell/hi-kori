package com.ringlebell.signkorean.domain.catalog

import com.ringlebell.signkorean.domain.ContentPackId
import com.ringlebell.signkorean.domain.LocaleTag
import com.ringlebell.signkorean.domain.LocalizedMeaning
import com.ringlebell.signkorean.domain.SignCardId
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogManifestValidatorTest {
    private val availableMedia = setOf("images/exit.webp", "audio/exit.mp3")

    @Test
    fun validManifest_hasNoIssues() {
        val result = CatalogManifestValidator.validate(
            manifest(cards = listOf(card("exit", 0)), packs = listOf(pack("core", "exit"))),
            availableMedia,
        )
        assertTrue(result.isValid)
        assertTrue(result.issues.isEmpty())
    }

    @Test
    fun unknownLearningRegionIsRejected() {
        val regionalCard = card("exit", 0).copy(regions = setOf("somewhere"))
        val result = CatalogManifestValidator.validate(
            manifest(cards = listOf(regionalCard), packs = listOf(pack("core", "exit"))),
            availableMedia,
        )

        assertTrue(result.issues.any { it.code == CatalogIssueCode.UNKNOWN_CARD_REGION })
    }

    @Test
    fun duplicateCardIds_andDuplicateOrder_areRejected() {
        val duplicateId = card("exit", 0)
        val result = CatalogManifestValidator.validate(
            manifest(cards = listOf(duplicateId, duplicateId.copy(order = 1, id = SignCardId.from("exit"))), packs = emptyList()),
            availableMedia,
        )
        assertTrue(result.issues.any { it.code == CatalogIssueCode.DUPLICATE_CARD_ID })
        val duplicateOrder = CatalogManifestValidator.validate(
            manifest(cards = listOf(card("exit", 0), card("toilet", 0)), packs = emptyList()),
            availableMedia + "images/toilet.webp",
        )
        assertTrue(duplicateOrder.issues.any { it.code == CatalogIssueCode.DUPLICATE_ORDER })
    }

    @Test
    fun missingLocale_isRejected() {
        val result = CatalogManifestValidator.validate(
            manifest(cards = listOf(card("exit", 0).copy(meanings = mapOf(LocaleTag.from("en") to meaning("en", "Exit")))), packs = emptyList()),
            availableMedia,
        )
        assertTrue(result.issues.any { it.code == CatalogIssueCode.REQUIRED_LOCALE_MISSING })
    }

    @Test
    fun missingMediaFile_andUnsafeMediaPath_areRejected() {
        val missingFile = CatalogManifestValidator.validate(
            manifest(cards = listOf(card("exit", 0)), packs = emptyList()),
            emptySet(),
        )
        assertTrue(missingFile.issues.any { it.code == CatalogIssueCode.MEDIA_FILE_MISSING })
        val unsafePath = CatalogManifestValidator.validate(
            manifest(cards = listOf(card("exit", 0).copy(image = CatalogImage("../private.webp", "exit sign"))), packs = emptyList()),
            emptySet(),
        )
        assertTrue(unsafePath.issues.any { it.code == CatalogIssueCode.UNSAFE_MEDIA_PATH })
        val invalidAudio = CatalogManifestValidator.validate(
            manifest(cards = listOf(card("exit", 0).copy(audioReference = "audio/exit.exe")), packs = emptyList()),
            availableMedia,
        )
        assertTrue(invalidAudio.issues.any { it.code == CatalogIssueCode.INVALID_AUDIO_PATH })
    }

    @Test
    fun missingLicense_andInvalidFocalPoint_areRejected() {
        val result = CatalogManifestValidator.validate(
            manifest(cards = listOf(card("exit", 0).copy(source = SourceAttribution("", "", ""), image = CatalogImage("images/exit.webp", "exit sign", focalX = 1.1))), packs = emptyList()),
            availableMedia,
        )
        assertTrue(result.issues.any { it.code == CatalogIssueCode.MISSING_LICENSE })
        assertTrue(result.issues.any { it.code == CatalogIssueCode.INVALID_FOCAL_POINT })
    }

    @Test
    fun packRejectsUnknownOrRepeatedCards() {
        val repeated = CatalogPack(ContentPackId.from("starter"), "1", listOf(SignCardId.from("exit"), SignCardId.from("exit")))
        val result = CatalogManifestValidator.validate(manifest(cards = listOf(card("exit", 0)), packs = listOf(repeated)), availableMedia)
        assertTrue(result.issues.any { it.code == CatalogIssueCode.DUPLICATE_PACK_CARD })
        val unknown = CatalogManifestValidator.validate(
            manifest(cards = listOf(card("exit", 0)), packs = listOf(pack("starter", "unknown"))), availableMedia,
        )
        assertTrue(unknown.issues.any { it.code == CatalogIssueCode.UNKNOWN_PACK_CARD })
    }

    @Test
    fun packRejectsNegativeSizeMetadata() {
        val result = CatalogManifestValidator.validate(
            manifest(
                cards = listOf(card("exit", 0)),
                packs = listOf(CatalogPack(ContentPackId.from("core"), "1", listOf(SignCardId.from("exit")), -1L)),
            ),
            availableMedia,
        )
        assertTrue(result.issues.any { it.code == CatalogIssueCode.INVALID_PACK })
    }

    private fun manifest(cards: List<CatalogCard>, packs: List<CatalogPack>) = CatalogManifest(
        schemaVersion = 1,
        defaultLocale = LocaleTag.from("en"),
        cards = cards,
        packs = packs,
    )

    private fun card(id: String, order: Int) = CatalogCard(
        id = SignCardId.from(id),
        order = order,
        koreanText = if (id == "exit") "출구" else "화장실",
        romanizedPronunciation = if (id == "exit") "chul-gu" else "hwa-jang-sil",
        meanings = mapOf(LocaleTag.from("en") to meaning("en", "Exit"), LocaleTag.from("ja") to meaning("ja", "出口")),
        image = CatalogImage("images/$id.webp", "Korean $id sign"),
        audioReference = "audio/$id.mp3",
        source = SourceAttribution("Photographer", "https://example.org/$id", "CC-BY-4.0"),
    )

    private fun meaning(locale: String, label: String) = LocalizedMeaning(
        LocaleTag.from(locale), label, if (locale == "ja") "行き先を示す表示です。" else "A sign that shows where to go.",
    )

    private fun pack(id: String, vararg cardIds: String) = CatalogPack(
        ContentPackId.from(id), "1", cardIds.map(SignCardId::from),
    )
}
