package com.ringlebell.signkorean.domain

import com.ringlebell.signkorean.domain.catalog.CatalogPack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DownloadablePackTest {
    private val titles = mapOf(LocaleTag.from("en") to "Street food", LocaleTag.from("ja") to "屋台料理")

    @Test
    fun acceptsHttpsReleaseWithRequiredLanguagesAndIntegrityMetadata() {
        val release = DownloadablePack(
            pack = CatalogPack(ContentPackId.from("street-food"), "1.0", listOf(SignCardId.from("hotteok")), 1024),
            archiveUrl = "https://cdn.example.test/street-food.zip",
            archiveSha256 = "a".repeat(64),
            downloadSizeBytes = 512,
            titles = titles,
        )
        assertEquals("street-food", release.pack.id.value)
    }

    @Test
    fun rejectsInsecureUrlsAndOversizedArchiveBeforeDownload() {
        assertThrows(IllegalArgumentException::class.java) {
            DownloadablePack(
                CatalogPack(ContentPackId.from("street-food"), "1.0", listOf(SignCardId.from("hotteok"))),
                "http://cdn.example.test/pack.zip", "a".repeat(64), 512, titles,
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            DownloadablePack(
                CatalogPack(ContentPackId.from("street-food"), "1.0", listOf(SignCardId.from("hotteok"))),
                "https://cdn.example.test/pack.zip", "a".repeat(64), 100L * 1024 * 1024 + 1, titles,
            )
        }
    }

    @Test
    fun rejectsDuplicateCardIdsAndMissingJapaneseTitle() {
        assertThrows(IllegalArgumentException::class.java) {
            DownloadablePack(
                CatalogPack(ContentPackId.from("street-food"), "1.0", listOf(SignCardId.from("hotteok"), SignCardId.from("hotteok"))),
                "https://cdn.example.test/pack.zip", "a".repeat(64), 512, titles,
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            DownloadablePack(
                CatalogPack(ContentPackId.from("street-food"), "1.0", listOf(SignCardId.from("hotteok"))),
                "https://cdn.example.test/pack.zip", "a".repeat(64), 512,
                mapOf(LocaleTag.from("en") to "Street food"),
            )
        }
    }
}
