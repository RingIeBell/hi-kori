package com.ringlebell.signkorean.data.catalog

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AssetWordCatalogTest {
    @Test
    fun loadsManifestThroughInjectedTextReader() {
        var requestedPath = ""
        val fakeReader = CatalogTextReader { path ->
            requestedPath = path
            File("src/main/assets/$path").readText()
        }
        val manifest = AssetWordCatalog(fakeReader).load()
        assertEquals("catalog/manifest.v1.json", requestedPath)
        assertEquals(80, manifest.cards.size)
        assertTrue(manifest.cards.first().koreanText == "호떡")
        assertEquals("종각", manifest.cards.last().koreanText)
        assertEquals(80, manifest.packs.single { it.id.value == "core" }.cardIds.size)
    }

    @Test
    fun packagedCatalogHasAllImagesAndOnlyKnownReviewRequiredRights() {
        val catalogDirectory = File("src/main/assets/catalog")
        val fakeReader = CatalogTextReader { path -> File("src/main/assets/$path").readText() }
        val manifest = AssetWordCatalog(fakeReader).load()
        val availableMedia = catalogDirectory.walkTopDown().filter(File::isFile).map { file ->
            file.relativeTo(catalogDirectory).invariantSeparatorsPath
        }.toSet()

        val result = com.ringlebell.signkorean.domain.catalog.CatalogManifestValidator.validate(manifest, availableMedia)

        assertTrue("Catalog issues: ${result.issues}", result.isValid)
        assertEquals(10, result.rightsReviewRequired.size)
    }
}
